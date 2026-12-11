package com.family.fantasydimensions.creature;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Peaceful creatures that glide through the open sky: the huge Sky Ray and the little Glimmer Moth.
 * They wander between islands at their favourite height and never take fall damage.
 */
public class SkyFlyer extends PathfinderMob {
	private final boolean ray;

	public SkyFlyer(EntityType<? extends SkyFlyer> type, Level level, boolean ray) {
		super(type, level);
		this.ray = ray;
		this.moveControl = new FlyingMoveControl(this, ray ? 6 : 20, true);
		setNoGravity(true);
	}

	public static AttributeSupplier.Builder rayAttributes() {
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.FLYING_SPEED, 0.35)
			.add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FOLLOW_RANGE, 32);
	}

	public static AttributeSupplier.Builder mothAttributes() {
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 4).add(Attributes.FLYING_SPEED, 0.5)
			.add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	public boolean isRay() {
		return ray;
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return Flight.navigation(this, level);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		goalSelector.addGoal(2, new DriftGoal(this));
		goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8F));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (level().isClientSide() && !ray && random.nextInt(4) == 0) {
			level().addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, getX(), getY() + 0.1, getZ(), 0, -0.01, 0);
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
	public boolean removeWhenFarAway(double dist) {
		return !ray && dist > 64 * 64;
	}

	@Override
	protected net.minecraft.sounds.SoundEvent getAmbientSound() {
		return ray ? com.family.fantasydimensions.registry.ModSounds.SKY_RAY_AMBIENT : com.family.fantasydimensions.registry.ModSounds.GLIMMER_MOTH_AMBIENT;
	}

	@Override
	public float getVoicePitch() {
		return ray ? 0.5F : 1.6F;
	}

	/** Wanders to random points in the air, preferring to stay near its starting height. */
	static final class DriftGoal extends Goal {
		private final SkyFlyer mob;

		DriftGoal(SkyFlyer mob) {
			this.mob = mob;
			setFlags(java.util.EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return mob.getNavigation().isDone() && mob.getRandom().nextInt(mob.ray ? 20 : 8) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return mob.getNavigation().isInProgress();
		}

		@Override
		public void start() {
			int range = mob.ray ? 24 : 8;
			for (int tries = 0; tries < 10; tries++) {
				Vec3 p = mob.position().add((mob.getRandom().nextDouble() - 0.5) * 2 * range,
					(mob.getRandom().nextDouble() - 0.5) * (mob.ray ? 8 : 6), (mob.getRandom().nextDouble() - 0.5) * 2 * range);
				BlockPos bp = BlockPos.containing(p);
				if (mob.level().isEmptyBlock(bp) && bp.getY() > mob.level().getMinY() + 40) {
					mob.getNavigation().moveTo(p.x, p.y, p.z, 1.0);
					return;
				}
			}
		}
	}

	public static boolean canSpawn(EntityType<? extends SkyFlyer> type, net.minecraft.world.level.LevelAccessor level,
		net.minecraft.world.entity.EntitySpawnReason reason, BlockPos pos, net.minecraft.util.RandomSource random) {
		return level.getBlockState(pos).isAir() && level.getRawBrightness(pos, 0) > 6;
	}
}
