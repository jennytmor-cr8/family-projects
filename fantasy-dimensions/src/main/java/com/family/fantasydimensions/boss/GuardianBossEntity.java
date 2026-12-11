package com.family.fantasydimensions.boss;

import com.family.fantasydimensions.block.CrystalColor;
import com.family.fantasydimensions.combat.Magic;
import com.family.fantasydimensions.combat.ModCombat;
import com.family.fantasydimensions.combat.SpellBoltEntity;
import com.family.fantasydimensions.combat.SpellElement;
import com.family.fantasydimensions.combat.SpiritMinionEntity;
import com.family.fantasydimensions.creature.ModCreatures;
import com.family.fantasydimensions.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The two guardian bosses.
 *
 * <p><b>Crystal Colossus</b> (Crystal Isles): a towering crystal giant. Phase 1 ground slams that launch players;
 * phase 2 adds rings of crystal shards; phase 3 raises Crystal Golems to help and slams far more often.
 *
 * <p><b>Archmage Veyl</b> (Shadow Wilds): a floating sorcerer. Phase 1 fires homing arcane orbs and blinks away
 * when struck; phase 2 summons shadow spirits; phase 3 casts a shadow nova and fires barrages.
 */
public class GuardianBossEntity extends Monster {
	public enum Kind {
		CRYSTAL_COLOSSUS, ARCHMAGE
	}

	private final Kind kind;
	private final BossBar bar;
	private int attackTimer = 60;
	private int specialTimer = 200;
	private int summonTimer = 120;

	public GuardianBossEntity(EntityType<? extends GuardianBossEntity> type, Level level, Kind kind) {
		super(type, level);
		this.kind = kind;
		this.bar = new BossBar(this, kind == Kind.ARCHMAGE ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.PINK);
		if (kind == Kind.ARCHMAGE) {
			this.moveControl = new FlyingMoveControl(this, 10, true);
			setNoGravity(true);
		}
		setPersistenceRequired();
		xpReward = 400;
	}

	public Kind kind() {
		return kind;
	}

	public static AttributeSupplier.Builder attributes(Kind kind) {
		return kind == Kind.CRYSTAL_COLOSSUS
			? Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.ATTACK_DAMAGE, 18)
				.add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.ARMOR, 16).add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 2.0).add(Attributes.SCALE, 3.0)
			: Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 260).add(Attributes.ATTACK_DAMAGE, 8)
				.add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.4).add(Attributes.ARMOR, 8)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.SCALE, 1.4);
	}

	@Override
	protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
		if (kind == Kind.ARCHMAGE) {
			var nav = new net.minecraft.world.entity.ai.navigation.FlyingPathNavigation(this, level);
			nav.setCanFloat(true);
			return nav;
		}
		return super.createNavigation(level);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		if (kind == Kind.CRYSTAL_COLOSSUS) {
			goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
			goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
		}
		goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24F));
		goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (bar.tick() > 0) {
			playSound(kind == Kind.ARCHMAGE ? com.family.fantasydimensions.registry.ModSounds.ARCHMAGE_CAST : com.family.fantasydimensions.registry.ModSounds.CRYSTAL_COLOSSUS_ROAR, 3F, 1F);
			SpellElement.burst(level, position().add(0, getBbHeight() / 2, 0), element(), 100, 2);
		}
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) {
			return;
		}
		int phase = bar.phase();
		if (kind == Kind.ARCHMAGE) {
			archmage(level, target, phase);
		} else {
			colossus(level, target, phase);
		}
	}

	private SpellElement element() {
		return kind == Kind.ARCHMAGE ? SpellElement.ARCANE : SpellElement.ARCANE;
	}

	private void colossus(ServerLevel level, LivingEntity target, int phase) {
		if (--attackTimer <= 0 && distanceTo(target) < 9) {
			// ground slam: shockwave that launches everyone near
			for (LivingEntity e : Magic.foesAround(level, this, position(), 7)) {
				e.hurtServer(level, damageSources().mobAttack(this), 10F);
				Vec3 away = e.position().subtract(position()).normalize();
				e.push(away.x * 1.6, 1.0, away.z * 1.6);
				e.hurtMarked = true;
			}
			for (int r = 2; r <= 7; r += 1) {
				Magic.ring(level, position(), r, SpellElement.ARCANE, 10 * r);
			}
			level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,
				level.getBlockState(blockPosition().below())), getX(), getY() + 0.2, getZ(), 120, 4, 0.2, 4, 0.2);
			playSound(com.family.fantasydimensions.registry.ModSounds.CRYSTAL_COLOSSUS_SLAM, 3F, 1F);
			attackTimer = phase == 3 ? 50 : 90;
		}
		if (phase >= 2 && --specialTimer <= 0) {
			// ring of crystal shards flying outward
			for (int i = 0; i < 16; i++) {
				double a = i * Math.PI / 8;
				SpellBoltEntity shard = SpellBoltEntity.create(level, this, SpellElement.ARCANE, 7F, 0.4F);
				shard.setPos(getX() + Math.cos(a) * 2, getY() + 3, getZ() + Math.sin(a) * 2);
				shard.shoot(Math.cos(a), 0.05, Math.sin(a), 0.9F, 0F);
				level.addFreshEntity(shard);
			}
			playSound(com.family.fantasydimensions.registry.ModSounds.CRYSTAL_GOLEM_DEATH, 3F, 0.8F);
			specialTimer = phase == 3 ? 100 : 160;
		}
		if (phase == 3 && --summonTimer <= 0) {
			for (int i = 0; i < 2; i++) {
				var golem = ModCreatures.CRYSTAL_GOLEM.create(level, EntitySpawnReason.MOB_SUMMONED);
				if (golem != null) {
					golem.snapTo(getX() + random.nextInt(7) - 3, getY(), getZ() + random.nextInt(7) - 3, 0, 0);
					golem.setTarget(target);
					level.addFreshEntity(golem);
				}
			}
			summonTimer = 500;
		}
	}

	private void archmage(ServerLevel level, LivingEntity target, int phase) {
		// hover around the target at a safe distance
		Vec3 offset = position().subtract(target.position()).multiply(1, 0, 1);
		if (offset.lengthSqr() < 1) {
			offset = new Vec3(1, 0, 0);
		}
		Vec3 want = target.position().add(offset.normalize().scale(9)).add(0, 4 + Math.sin(tickCount * 0.05), 0);
		moveControl.setWantedPosition(want.x, want.y, want.z, 1.0);
		getLookControl().setLookAt(target, 30F, 30F);
		if (--attackTimer <= 0) {
			int n = phase == 3 ? 4 : phase == 2 ? 3 : 2;
			for (int i = 0; i < n; i++) {
				SpellBoltEntity orb = SpellBoltEntity.create(level, this, i % 2 == 0 ? SpellElement.ARCANE : SpellElement.SHADOW, 6F, 0.45F).homing();
				Vec3 d = target.getEyePosition().subtract(getEyePosition()).add(0, 2 + i, 0);
				orb.shoot(d.x, d.y, d.z, 0.7F, 10F);
				level.addFreshEntity(orb);
			}
			playSound(com.family.fantasydimensions.registry.ModSounds.ARCHMAGE_CAST, 2F, 1.1F);
			attackTimer = phase == 3 ? 30 : 50;
		}
		if (phase >= 2 && --summonTimer <= 0) {
			for (int i = 0; i < phase; i++) {
				SpiritMinionEntity.summon(level, this, SpellElement.SHADOW, 5F, 500);
			}
			playSound(com.family.fantasydimensions.registry.ModSounds.STAFF_SUMMON, 2F, 0.8F);
			summonTimer = 400;
		}
		if (phase == 3 && --specialTimer <= 0) {
			// shadow nova
			Magic.areaAttack(level, this, target.position(), 6, 10F, SpellElement.SHADOW, 1.5F);
			for (int r = 1; r <= 6; r++) {
				Magic.ring(level, target.position(), r, SpellElement.SHADOW, 12 * r);
			}
			playSound(com.family.fantasydimensions.registry.ModSounds.BOSS_PHASE, 2F, 1.4F);
			specialTimer = 160;
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt && kind == Kind.ARCHMAGE && isAlive() && random.nextInt(3) == 0) {
			// blink away from danger
			for (int i = 0; i < 10; i++) {
				Vec3 p = position().add((random.nextDouble() - 0.5) * 16, random.nextDouble() * 4, (random.nextDouble() - 0.5) * 16);
				if (level.noCollision(this, getDimensions(getPose()).makeBoundingBox(p))) {
					SpellElement.burst(level, position().add(0, 1, 0), SpellElement.SHADOW, 30, 0.5);
					teleportTo(p.x, p.y, p.z);
					playSound(com.family.fantasydimensions.registry.ModSounds.MAGIC_TELEPORT, 1.5F, 0.8F);
					break;
				}
			}
		}
		return hurt;
	}

	@Override
	public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
		return source.is(net.minecraft.tags.DamageTypeTags.IS_FALL) || source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)
			|| (source.getEntity() instanceof SpiritMinionEntity m && m.isAlliedTo(this))
			|| (kind == Kind.CRYSTAL_COLOSSUS && source.getEntity() != null && source.getEntity().getType() == ModCreatures.CRYSTAL_GOLEM)
			|| super.isInvulnerableTo(level, source);
	}

	@Override
	public boolean removeWhenFarAway(double dist) {
		return false;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && kind == Kind.CRYSTAL_COLOSSUS) {
			target.push(0, 0.6, 0);
		}
		return hit;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (level().isClientSide()) {
			var p = kind == Kind.ARCHMAGE ? ParticleTypes.WITCH : ParticleTypes.END_ROD;
			if (random.nextInt(2) == 0) {
				level().addParticle(p, getRandomX(0.8), getRandomY(), getRandomZ(0.8), 0, 0.02, 0);
			}
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bar.add(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bar.remove(player);
	}

	@Override
	public void setCustomName(net.minecraft.network.chat.@Nullable Component name) {
		super.setCustomName(name);
		if (bar != null) {
			bar.setName(getDisplayName());
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		bar.setName(getDisplayName());
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		bar.finish();
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean killedByPlayer) {
		super.dropCustomDeathLoot(level, source, killedByPlayer);
		if (kind == Kind.CRYSTAL_COLOSSUS) {
			for (CrystalColor c : CrystalColor.values()) {
				spawnAtLocation(level, new ItemStack(ModItems.CRYSTAL_SHARDS.get(c), 4 + random.nextInt(5)));
			}
			spawnAtLocation(level, new ItemStack(ModItems.CELESTIUM_INGOT, 4));
			spawnAtLocation(level, new ItemStack(ModCombat.SKYSHATTER));
			spawnAtLocation(level, new ItemStack(ModCombat.staff(com.family.fantasydimensions.combat.StaffFamily.RUNEFRAME, "white")));
		} else {
			spawnAtLocation(level, new ItemStack(ModItems.UMBRITE_INGOT, 6));
			spawnAtLocation(level, new ItemStack(ModCombat.BONECALLER_SCEPTER));
			spawnAtLocation(level, new ItemStack(ModCombat.staff(com.family.fantasydimensions.combat.StaffFamily.WINGSTONE, "gold")));
			spawnAtLocation(level, new ItemStack(ModCombat.staff(com.family.fantasydimensions.combat.StaffFamily.ORBIT, "purple")));
		}
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return kind == Kind.ARCHMAGE ? com.family.fantasydimensions.registry.ModSounds.ARCHMAGE_AMBIENT : com.family.fantasydimensions.registry.ModSounds.CRYSTAL_COLOSSUS_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return kind == Kind.ARCHMAGE ? com.family.fantasydimensions.registry.ModSounds.ARCHMAGE_HURT : com.family.fantasydimensions.registry.ModSounds.CRYSTAL_COLOSSUS_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return kind == Kind.ARCHMAGE ? com.family.fantasydimensions.registry.ModSounds.ARCHMAGE_DEATH : com.family.fantasydimensions.registry.ModSounds.CRYSTAL_COLOSSUS_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return kind == Kind.ARCHMAGE ? 0.8F : 0.5F;
	}

	/** Current fight phase (1-3), shown on the boss bar. */
	public int bossPhase() {
		return bar.phase();
	}

	/** Players currently shown this boss's health bar. */
	public int bossBarViewers() {
		return bar.viewers();
	}
}
