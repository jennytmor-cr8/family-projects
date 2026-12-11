package com.family.fantasydimensions.creature;

import com.family.fantasydimensions.combat.SpellBoltEntity;
import com.family.fantasydimensions.combat.SpellElement;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The realm's monsters. One class, four kinds, so they share spawning and sound handling:
 * <ul>
 *   <li>Ember Imp: small, fast, fire-proof; throws fire bolts from a distance.</li>
 *   <li>Shade Wraith: floats through the air; its touch withers.</li>
 *   <li>Frost Wolf: hunts in packs; bites freeze and slow.</li>
 *   <li>Ruin Sentinel: a slow stone guardian; slams the ground and hurls players back.</li>
 * </ul>
 * The Crystal Golem is the neutral one: it only fights back when hit.
 */
public class RealmMonster extends Monster implements RangedAttackMob {
	public enum Kind {
		EMBER_IMP, SHADE_WRAITH, FROST_WOLF, RUIN_SENTINEL, CRYSTAL_GOLEM
	}

	private final Kind kind;

	public RealmMonster(EntityType<? extends RealmMonster> type, Level level, Kind kind) {
		super(type, level);
		this.kind = kind;
		if (kind == Kind.SHADE_WRAITH) {
			this.moveControl = new FlyingMoveControl(this, 12, true);
			setNoGravity(true);
		}
		xpReward = kind == Kind.RUIN_SENTINEL ? 15 : kind == Kind.CRYSTAL_GOLEM ? 10 : 6;
	}

	public Kind kind() {
		return kind;
	}

	public static AttributeSupplier.Builder attributes(Kind kind) {
		AttributeSupplier.Builder b = Monster.createMonsterAttributes();
		return switch (kind) {
			case EMBER_IMP -> b.add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 3)
				.add(Attributes.FOLLOW_RANGE, 24);
			case SHADE_WRAITH -> b.add(Attributes.MAX_HEALTH, 24).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.45)
				.add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 28);
			case FROST_WOLF -> b.add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.34).add(Attributes.ATTACK_DAMAGE, 5)
				.add(Attributes.FOLLOW_RANGE, 24);
			case RUIN_SENTINEL -> b.add(Attributes.MAX_HEALTH, 70).add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 11)
				.add(Attributes.ARMOR, 10).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.FOLLOW_RANGE, 20)
				.add(Attributes.STEP_HEIGHT, 1.0);
			case CRYSTAL_GOLEM -> b.add(Attributes.MAX_HEALTH, 50).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.ATTACK_DAMAGE, 8)
				.add(Attributes.ARMOR, 6).add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
		};
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return kind == Kind.SHADE_WRAITH ? Flight.navigation(this, level) : super.createNavigation(level);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		if (kind == Kind.EMBER_IMP) {
			goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 40, 14F));
		} else {
			goalSelector.addGoal(2, new MeleeAttackGoal(this, kind == Kind.FROST_WOLF ? 1.3 : 1.1, true));
		}
		goalSelector.addGoal(5, kind == Kind.SHADE_WRAITH ? new WaterAvoidingRandomFlyingGoal(this, 0.8)
			: new WaterAvoidingRandomStrollGoal(this, 0.8));
		goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10F));
		goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, kind == Kind.FROST_WOLF ? new HurtByTargetGoal(this).setAlertOthers() : new HurtByTargetGoal(this));
		if (kind != Kind.CRYSTAL_GOLEM) {
			targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
		}
	}

	@Override
	public void performRangedAttack(LivingEntity target, float power) {
		if (!(level() instanceof ServerLevel server)) {
			return;
		}
		SpellBoltEntity bolt = SpellBoltEntity.create(server, this, SpellElement.FIRE, 4F, 0.35F);
		Vec3 d = target.getEyePosition().subtract(bolt.position());
		bolt.shoot(d.x, d.y, d.z, 1.1F, 4F);
		server.addFreshEntity(bolt);
		playSound(SoundEvents.BLAZE_SHOOT, 0.8F, 1.6F);
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity t) {
			switch (kind) {
				case SHADE_WRAITH -> t.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0), this);
				case FROST_WOLF -> SpellElement.FROST.apply(t, this, 0.6F);
				case RUIN_SENTINEL -> {
					Vec3 away = t.position().subtract(position()).normalize();
					t.push(away.x * 1.4, 0.6, away.z * 1.4);
					t.hurtMarked = true;
					level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
						level.getBlockState(blockPosition().below())), getX(), getY() + 0.1, getZ(), 30, 1.2, 0.1, 1.2, 0.1);
				}
				default -> {
				}
			}
		}
		return hit;
	}

	@Override
	public boolean fireImmune() {
		return kind == Kind.EMBER_IMP || super.fireImmune();
	}

	@Override
	public boolean canFreeze() {
		return kind != Kind.FROST_WOLF && super.canFreeze();
	}

	@Override
	protected void checkFallDamage(double ya, boolean onGround, BlockState state, BlockPos pos) {
		if (kind != Kind.SHADE_WRAITH) {
			super.checkFallDamage(ya, onGround, state, pos);
		}
	}

	@Override
	public boolean causeFallDamage(double distance, float mult, DamageSource source) {
		return kind != Kind.SHADE_WRAITH && kind != Kind.EMBER_IMP && super.causeFallDamage(distance, mult, source);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (level().isClientSide()) {
			if (kind == Kind.EMBER_IMP && random.nextInt(6) == 0) {
				level().addParticle(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, getRandomX(0.4), getRandomY(), getRandomZ(0.4), 0, 0.01, 0);
			} else if (kind == Kind.SHADE_WRAITH && random.nextInt(3) == 0) {
				level().addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, getRandomX(0.5), getY() + 0.3, getRandomZ(0.5), 0, -0.02, 0);
			}
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return switch (kind) {
			case EMBER_IMP -> SoundEvents.BLAZE_AMBIENT;
			case SHADE_WRAITH -> SoundEvents.VEX_AMBIENT;
			case FROST_WOLF -> SoundEvents.POLAR_BEAR_WARNING;
			case RUIN_SENTINEL, CRYSTAL_GOLEM -> null;
		};
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return switch (kind) {
			case EMBER_IMP -> SoundEvents.BLAZE_HURT;
			case SHADE_WRAITH -> SoundEvents.VEX_HURT;
			case FROST_WOLF -> SoundEvents.POLAR_BEAR_HURT;
			case RUIN_SENTINEL -> SoundEvents.IRON_GOLEM_HURT;
			case CRYSTAL_GOLEM -> SoundEvents.AMETHYST_BLOCK_HIT;
		};
	}

	@Override
	protected SoundEvent getDeathSound() {
		return switch (kind) {
			case EMBER_IMP -> SoundEvents.BLAZE_DEATH;
			case SHADE_WRAITH -> SoundEvents.VEX_DEATH;
			case FROST_WOLF -> SoundEvents.POLAR_BEAR_DEATH;
			case RUIN_SENTINEL -> SoundEvents.IRON_GOLEM_DEATH;
			case CRYSTAL_GOLEM -> SoundEvents.AMETHYST_BLOCK_BREAK;
		};
	}

	@Override
	public float getVoicePitch() {
		return switch (kind) {
			case EMBER_IMP -> 1.5F;
			case RUIN_SENTINEL -> 0.6F;
			case FROST_WOLF -> 0.8F;
			default -> 1F;
		};
	}

	/** Monsters of the realm spawn in any light on its islands (it is always day up there), but not too often. */
	public static boolean canSpawn(EntityType<? extends RealmMonster> type, net.minecraft.world.level.ServerLevelAccessor level,
		net.minecraft.world.entity.EntitySpawnReason reason, BlockPos pos, net.minecraft.util.RandomSource random) {
		if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL && type != ModCreatures.CRYSTAL_GOLEM) {
			return false;
		}
		if (type == ModCreatures.SHADE_WRAITH) {
			return level.getBlockState(pos.below()).isSolidRender() && level.getRawBrightness(pos, 0) < 12;
		}
		return level.getBlockState(pos.below()).isValidSpawn(level, pos.below(), type);
	}
}
