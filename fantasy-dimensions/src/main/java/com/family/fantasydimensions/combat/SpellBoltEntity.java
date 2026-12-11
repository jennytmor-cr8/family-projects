package com.family.fantasydimensions.combat;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A glowing magic bolt fired by staves and some weapons. Flies straight (optionally homing). */
public class SpellBoltEntity extends ThrowableProjectile {
	private static final EntityDataAccessor<Integer> DATA_ELEMENT = SynchedEntityData.defineId(SpellBoltEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> DATA_SIZE = SynchedEntityData.defineId(SpellBoltEntity.class, EntityDataSerializers.FLOAT);

	private float damage = 4F;
	private boolean homing;
	private float splash;

	public SpellBoltEntity(EntityType<? extends SpellBoltEntity> type, Level level) {
		super(type, level);
	}

	public static SpellBoltEntity create(Level level, LivingEntity owner, SpellElement element, float damage, float size) {
		SpellBoltEntity bolt = new SpellBoltEntity(ModCombat.SPELL_BOLT, level);
		bolt.setOwner(owner);
		bolt.setPos(owner.getX(), owner.getEyeY() - 0.15, owner.getZ());
		bolt.entityData.set(DATA_ELEMENT, element.ordinal());
		bolt.entityData.set(DATA_SIZE, size);
		bolt.damage = damage;
		return bolt;
	}

	public SpellBoltEntity homing() {
		this.homing = true;
		return this;
	}

	public SpellBoltEntity splash(float radius) {
		this.splash = radius;
		return this;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DATA_ELEMENT, 0);
		builder.define(DATA_SIZE, 0.5F);
	}

	public SpellElement element() {
		return SpellElement.values()[entityData.get(DATA_ELEMENT) % SpellElement.values().length];
	}

	public float size() {
		return entityData.get(DATA_SIZE);
	}

	@Override
	protected double getDefaultGravity() {
		return 0.0;
	}

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
			if (tickCount % 2 == 0) {
				level().addParticle(element().particle(), getX(), getY(), getZ(), 0, 0, 0);
			}
			return;
		}
		if (tickCount > 100) {
			discard();
			return;
		}
		if (homing && tickCount > 3 && getOwner() instanceof LivingEntity owner) {
			LivingEntity target = level().getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(10),
					e -> e != owner && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Enemy && hasLineOf(e))
				.stream().min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
			if (target != null) {
				Vec3 want = target.getBoundingBox().getCenter().subtract(position()).normalize().scale(getDeltaMovement().length());
				setDeltaMovement(getDeltaMovement().lerp(want, 0.18));
			}
		}
	}

	private boolean hasLineOf(Entity e) {
		return level().clip(new net.minecraft.world.level.ClipContext(position(), e.getEyePosition(),
			net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		if (level() instanceof ServerLevel server && hit.getEntity() instanceof LivingEntity target && target != getOwner()) {
			LivingEntity owner = getOwner() instanceof LivingEntity o ? o : null;
			if (target.hurtServer(server, damageSources().indirectMagic(this, owner), damage) && owner != null) {
				element().apply(target, owner, 1F);
			}
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (level() instanceof ServerLevel server) {
			SpellElement.burst(server, position(), element(), 12, 0.25);
			if (splash > 0 && getOwner() instanceof LivingEntity owner) {
				for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(splash),
					e -> e != owner && e.isAlive() && !owner.isAlliedTo(e))) {
					if (e.hurtServer(server, damageSources().indirectMagic(this, owner), damage * 0.6F)) {
						element().apply(e, owner, 0.7F);
					}
				}
			}
			playSound(com.family.fantasydimensions.registry.ModSounds.SPELL_IMPACT, 0.7F, 1F);
			discard();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hit) {
		super.onHitBlock(hit);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.putInt("Element", entityData.get(DATA_ELEMENT));
		out.putFloat("Damage", damage);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		entityData.set(DATA_ELEMENT, in.getIntOr("Element", 0));
		damage = in.getFloatOr("Damage", 4F);
	}
}
