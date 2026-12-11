package com.family.fantasydimensions.combat;

import java.util.Comparator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A short-lived allied spirit summoned by the Bonecaller Scepter and the Orbit staves. It orbits its
 * summoner, hunts hostile creatures nearby and fades after its time is up.
 */
public class SpiritMinionEntity extends PathfinderMob {
	private static final EntityDataAccessor<Integer> DATA_ELEMENT = SynchedEntityData.defineId(SpiritMinionEntity.class, EntityDataSerializers.INT);

	private @Nullable UUID summoner;
	private int life = 600;
	private float power = 4F;
	private int attackCooldown;
	private double orbitPhase;

	public SpiritMinionEntity(EntityType<? extends SpiritMinionEntity> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl(this, 20, true);
		this.setNoGravity(true);
		this.orbitPhase = random.nextDouble() * Math.PI * 2;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 12)
			.add(Attributes.FLYING_SPEED, 0.6)
			.add(Attributes.MOVEMENT_SPEED, 0.35)
			.add(Attributes.ATTACK_DAMAGE, 4)
			.add(Attributes.FOLLOW_RANGE, 24);
	}

	public static SpiritMinionEntity summon(ServerLevel level, LivingEntity summoner, SpellElement element, float power, int lifeTicks) {
		SpiritMinionEntity e = new SpiritMinionEntity(ModCombat.SPIRIT_MINION, level);
		e.summoner = summoner.getUUID();
		e.entityData.set(DATA_ELEMENT, element.ordinal());
		e.power = power;
		e.life = lifeTicks;
		Vec3 p = summoner.position().add((level.getRandom().nextDouble() - 0.5) * 3, 1.5 + level.getRandom().nextDouble(), (level.getRandom().nextDouble() - 0.5) * 3);
		e.snapTo(p.x, p.y, p.z, summoner.getYRot(), 0F);
		level.addFreshEntity(e);
		SpellElement.burst(level, p, element, 20, 0.4);
		return e;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ELEMENT, SpellElement.BONE.ordinal());
	}

	public SpellElement element() {
		return SpellElement.values()[entityData.get(DATA_ELEMENT) % SpellElement.values().length];
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
		nav.setCanOpenDoors(false);
		nav.setCanFloat(true);
		return nav;
	}

	private @Nullable LivingEntity summonerEntity() {
		if (summoner == null || !(level() instanceof ServerLevel server)) {
			return null;
		}
		Entity e = server.getEntity(summoner);
		return e instanceof LivingEntity l && l.isAlive() ? l : null;
	}

	@Override
	protected boolean considersEntityAsAlly(Entity other) {
		if (summoner != null && (other.getUUID().equals(summoner)
			|| other instanceof SpiritMinionEntity m && summoner.equals(m.summoner))) {
			return true;
		}
		if (other instanceof net.minecraft.world.entity.TamableAnimal t && summoner != null && t.getOwnerReference() != null
			&& summoner.equals(t.getOwnerReference().getUUID())) {
			return true;
		}
		return super.considersEntityAsAlly(other);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (--life <= 0) {
			SpellElement.burst(level, position(), element(), 16, 0.3);
			discard();
			return;
		}
		LivingEntity owner = summonerEntity();
		if (owner == null || owner.level() != level()) {
			discard();
			return;
		}
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive() || target.distanceTo(owner) > 20) {
			target = level.getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(14),
					e -> e.isAlive() && !isAlliedTo(e) && (e instanceof Enemy
						|| (e instanceof Mob m && m.getTarget() == owner) || e == owner.getLastHurtByMob() || e == owner.getLastHurtMob()))
				.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
			setTarget(target);
		}
		if (target != null) {
			moveControl.setWantedPosition(target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 1.4);
			if (--attackCooldown <= 0 && distanceToSqr(target) < 4.5) {
				if (target.hurtServer(level, damageSources().indirectMagic(this, owner), power)) {
					element().apply(target, owner, 0.8F);
				}
				attackCooldown = 20;
				SpellElement.burst(level, target.getBoundingBox().getCenter(), element(), 8, 0.2);
			}
		} else {
			orbitPhase += 0.08;
			Vec3 p = owner.position().add(Math.cos(orbitPhase) * 2.2, 2.0 + Math.sin(orbitPhase * 2) * 0.3, Math.sin(orbitPhase) * 2.2);
			moveControl.setWantedPosition(p.x, p.y, p.z, 1.0);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide() && random.nextInt(2) == 0) {
			level().addParticle(element().particle(), getRandomX(0.4), getRandomY(), getRandomZ(0.4), 0, 0.01, 0);
		}
	}

	@Override
	protected void checkFallDamage(double ya, boolean onGround, BlockState state, BlockPos pos) {
	}

	@Override
	public boolean causeFallDamage(double distance, float mult, DamageSource source) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return com.family.fantasydimensions.registry.ModSounds.GLIMMER_MOTH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return com.family.fantasydimensions.registry.ModSounds.SPELL_IMPACT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return com.family.fantasydimensions.registry.ModSounds.STAFF_CAST;
	}

	@Override
	public boolean shouldDropExperience() {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		discard(); // summons do not survive a reload
	}
}
