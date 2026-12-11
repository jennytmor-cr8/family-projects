package com.family.fantasydimensions.dragon;

import com.family.fantasydimensions.registry.ModTags;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * A tameable elemental dragon. One entity type exists per element; they all share this class.
 *
 * <p>Persistent data: genes (individual stats), growth points, level and experience, current order,
 * guard/home position, linked delivery chest and the carried item bag. Equipment (saddle, armour) uses the
 * vanilla SADDLE and BODY equipment slots so it is saved and synced automatically.
 */
public class DragonEntity extends TamableAnimal {
	private static final EntityDataAccessor<Integer> DATA_GROWTH = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_ORDER = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_LEVEL = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_XP = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_FLYING = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_BREATHING = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_STAMINA = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_ABILITY_COOLDOWN = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> DATA_GENE_VITALITY = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DATA_GENE_STRENGTH = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DATA_GENE_AGILITY = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> DATA_GENE_POWER = SynchedEntityData.defineId(DragonEntity.class, EntityDataSerializers.FLOAT);

	public static final int MAX_LEVEL = 20;
	public static final int MAX_STAMINA = 200;
	public static final int ABILITY_LEVEL = 5;
	public static final int BAG_SIZE = 18;

	private final DragonElement element;
	private final SimpleContainer bag = new SimpleContainer(BAG_SIZE);
	private @Nullable BlockPos deliveryPos;
	private DragonStage lastStage = DragonStage.HATCHLING;
	private int airTicks;
	private int breathTargetTicks;
	private @Nullable Vec3 flightTarget;
	private int flightCooldown;

	// client-side, set while a player rides and flies
	private boolean riderWantsFlight;

	public DragonEntity(EntityType<? extends DragonEntity> type, Level level, DragonElement element) {
		super(type, level);
		this.element = element;
		this.setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.FIRE, element == DragonElement.FIRE ? 0F : 16F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
			.add(Attributes.MAX_HEALTH, 14.0)
			.add(Attributes.MOVEMENT_SPEED, 0.28)
			.add(Attributes.FLYING_SPEED, 0.12)
			.add(Attributes.ATTACK_DAMAGE, 2.0)
			.add(Attributes.ARMOR, 2.0)
			.add(Attributes.FOLLOW_RANGE, 32.0)
			.add(Attributes.STEP_HEIGHT, 1.1)
			.add(Attributes.SAFE_FALL_DISTANCE, 12.0)
			.add(Attributes.CAMERA_DISTANCE, 4.0);
	}

	// ------------------------------------------------------------------ synced data

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_GROWTH, 0);
		builder.define(DATA_ORDER, DragonOrder.FOLLOW.ordinal());
		builder.define(DATA_LEVEL, 1);
		builder.define(DATA_XP, 0);
		builder.define(DATA_FLYING, false);
		builder.define(DATA_BREATHING, false);
		builder.define(DATA_STAMINA, MAX_STAMINA);
		builder.define(DATA_ABILITY_COOLDOWN, 0);
		builder.define(DATA_GENE_VITALITY, 1F);
		builder.define(DATA_GENE_STRENGTH, 1F);
		builder.define(DATA_GENE_AGILITY, 1F);
		builder.define(DATA_GENE_POWER, 1F);
	}

	public DragonElement element() {
		return element;
	}

	public DragonGenes genes() {
		return new DragonGenes(element, entityData.get(DATA_GENE_VITALITY), entityData.get(DATA_GENE_STRENGTH),
			entityData.get(DATA_GENE_AGILITY), entityData.get(DATA_GENE_POWER));
	}

	public void setGenes(DragonGenes genes) {
		entityData.set(DATA_GENE_VITALITY, genes.vitality());
		entityData.set(DATA_GENE_STRENGTH, genes.strength());
		entityData.set(DATA_GENE_AGILITY, genes.agility());
		entityData.set(DATA_GENE_POWER, genes.power());
		refreshStats(true);
	}

	public int growth() {
		return entityData.get(DATA_GROWTH);
	}

	public void setGrowth(int growth) {
		entityData.set(DATA_GROWTH, Mth.clamp(growth, 0, DragonStage.ADULT.growthNeeded()));
	}

	public DragonStage stage() {
		return DragonStage.forGrowth(growth());
	}

	/** 0..1 progress towards the next stage. */
	public float stageProgress() {
		DragonStage s = stage();
		if (s == DragonStage.ADULT) {
			return 1F;
		}
		int from = s.growthNeeded();
		int to = s.next().growthNeeded();
		return (growth() - from) / (float) (to - from);
	}

	public DragonOrder order() {
		return DragonOrder.byOrdinal(entityData.get(DATA_ORDER));
	}

	public void setOrder(DragonOrder order) {
		entityData.set(DATA_ORDER, order.ordinal());
		setOrderedToSit(order == DragonOrder.SIT);
		setInSittingPose(order == DragonOrder.SIT);
		if (order == DragonOrder.GUARD || order == DragonOrder.GATHER || order == DragonOrder.WANDER) {
			setHomeTo(blockPosition(), order == DragonOrder.WANDER ? 24 : 14);
		} else {
			clearHome();
		}
		getNavigation().stop();
		setTarget(null);
	}

	public int dragonLevel() {
		return entityData.get(DATA_LEVEL);
	}

	public int experience() {
		return entityData.get(DATA_XP);
	}

	public static int xpForNextLevel(int level) {
		return (int) (30 * Math.pow(level, 1.5));
	}

	public void addExperience(int amount) {
		if (dragonLevel() >= MAX_LEVEL) {
			return;
		}
		int xp = experience() + amount;
		int level = dragonLevel();
		boolean leveled = false;
		while (level < MAX_LEVEL && xp >= xpForNextLevel(level)) {
			xp -= xpForNextLevel(level);
			level++;
			leveled = true;
		}
		entityData.set(DATA_XP, xp);
		entityData.set(DATA_LEVEL, level);
		if (leveled) {
			refreshStats(true);
			level().broadcastEntityEvent(this, (byte) 70);
			playSound(SoundEvents.PLAYER_LEVELUP, 0.8F, 0.6F);
			if (getOwner() instanceof ServerPlayer owner) {
				owner.sendOverlayMessage(Component.translatable("message.fantasydimensions.dragon_level_up", getDisplayName(), level));
			}
		}
	}

	public boolean isFlying() {
		return entityData.get(DATA_FLYING);
	}

	public void setFlying(boolean flying) {
		entityData.set(DATA_FLYING, flying);
	}

	public boolean isBreathing() {
		return entityData.get(DATA_BREATHING);
	}

	public void setBreathing(boolean breathing) {
		entityData.set(DATA_BREATHING, breathing && stamina() > 10);
	}

	public int stamina() {
		return entityData.get(DATA_STAMINA);
	}

	public int abilityCooldown() {
		return entityData.get(DATA_ABILITY_COOLDOWN);
	}

	public Container bag() {
		return bag;
	}

	public @Nullable BlockPos deliveryPos() {
		return deliveryPos;
	}

	public void setDeliveryPos(@Nullable BlockPos pos) {
		this.deliveryPos = pos;
	}

	// ------------------------------------------------------------------ stats

	protected void refreshStats(boolean heal) {
		DragonStage s = stage();
		DragonGenes g = genes();
		float levelMult = 1F + 0.04F * (dragonLevel() - 1);
		double[] hp = {14, 32, 60, 110};
		double[] dmg = {2, 4.5, 7.5, 12};
		double[] speed = {0.27, 0.3, 0.31, 0.32};
		double[] scale = {s.scale(), s.scale(), s.scale(), s.scale()};
		int i = s.ordinal();
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(hp[i] * g.vitality() * levelMult);
		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(dmg[i] * g.strength() * levelMult);
		getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed[i] * (0.85 + 0.15 * g.agility()));
		getAttribute(Attributes.FLYING_SPEED).setBaseValue(0.1 * g.agility() * (0.9 + 0.01 * dragonLevel()));
		getAttribute(Attributes.ARMOR).setBaseValue(2 + 3 * i + armorBonus());
		getAttribute(Attributes.SCALE).setBaseValue(scale[i]);
		getAttribute(Attributes.CAMERA_DISTANCE).setBaseValue(4 + 4 * i);
		getAttribute(Attributes.STEP_HEIGHT).setBaseValue(i >= 2 ? 1.6 : 1.1);
		if (heal || getHealth() > getMaxHealth()) {
			setHealth(getMaxHealth());
		}
	}

	private double armorBonus() {
		ItemStack armor = getItemBySlot(EquipmentSlot.BODY);
		return armor.getItem() instanceof DragonArmorItem a ? a.protection() : 0;
	}

	public float breathDamage() {
		float[] base = {1.5F, 2.5F, 4F, 6F};
		return base[stage().ordinal()] * genes().power() * (1F + 0.04F * (dragonLevel() - 1));
	}

	public float breathRange() {
		return 4F + 3F * stage().ordinal();
	}

	// ------------------------------------------------------------------ AI

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
		goalSelector.addGoal(2, new DragonGoals.BreathAttackGoal(this));
		goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
		goalSelector.addGoal(4, new DragonGoals.FlyToOwnerGoal(this));
		goalSelector.addGoal(5, new DragonGoals.OrderedFollowOwnerGoal(this, 1.1, 10F, 3F));
		goalSelector.addGoal(6, new DragonGoals.GatherItemsGoal(this));
		goalSelector.addGoal(6, new DragonGoals.DeliverItemsGoal(this));
		goalSelector.addGoal(7, new DragonGoals.SkyRoamGoal(this));
		goalSelector.addGoal(8, new DragonGoals.HomeStrollGoal(this, 0.9));
		goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 10F));
		goalSelector.addGoal(10, new RandomLookAroundGoal(this));

		targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
		targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
		targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, true,
			(target, level) -> isTame() && order() == DragonOrder.GUARD && target instanceof Enemy));
	}

	@Override
	public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
		if (target instanceof TamableAnimal t && t.isTame() && t.getOwner() == owner) {
			return false;
		}
		return !(target instanceof Player p && owner instanceof Player o && !o.canHarmPlayer(p));
	}

	// ------------------------------------------------------------------ ticking

	@Override
	public void aiStep() {
		super.aiStep();
		Level level = level();
		if (!level.isClientSide()) {
			ServerLevel server = (ServerLevel) level;
			if (isTame() && stage() != DragonStage.ADULT && tickCount % 20 == 0) {
				setGrowth(growth() + 20);
			}
			// grown dragons shed a scale now and then (about once every 15 minutes)
			if (isTame() && stage().canBeRidden() && random.nextInt(18000) == 0) {
				spawnAtLocation(server, new net.minecraft.world.item.ItemStack(com.family.fantasydimensions.combat.ModCombat.DRAGON_SCALE));
			}
			if (isFlying() && tickCount % 16 == 0) {
				playSound(com.family.fantasydimensions.registry.ModSounds.DRAGON_FLAP, 0.5F + 0.25F * stage().ordinal(), getVoicePitch());
			}
			if (isTame() && tickCount % 40 == 0) {
				if (stage() == DragonStage.ADULT && getOwner() instanceof ServerPlayer owner) {
					com.family.fantasydimensions.registry.ModAdvancements.award(owner, "adult");
				}
				if (isFlying() && getControllingPassenger() instanceof ServerPlayer rider) {
					com.family.fantasydimensions.registry.ModAdvancements.award(rider, "fly");
				}
			}
			DragonStage now = stage();
			if (now != lastStage) {
				lastStage = now;
				refreshStats(true);
				refreshDimensions();
				level.broadcastEntityEvent(this, (byte) 71);
				if (getOwner() instanceof ServerPlayer owner && tickCount > 40) {
					owner.sendSystemMessage(Component.translatable("message.fantasydimensions.dragon_grew", getDisplayName(),
						Component.translatable("dragon_stage.fantasydimensions." + now.name().toLowerCase())));
				}
			}

			// flight state for animation: a ridden or AI-flying dragon counts as flying once it has been airborne a moment
			boolean airborne = !onGround() && !isInWater();
			airTicks = airborne ? airTicks + 1 : 0;
			if (getControllingPassenger() != null) {
				setFlying(stage().canFly() && airTicks > 4);
			} else if (isFlying() && onGround() && flightTarget == null) {
				setFlying(false);
			}

			// breath and stamina
			if (isBreathing()) {
				if (stamina() <= 0) {
					setBreathing(false);
				} else {
					entityData.set(DATA_STAMINA, stamina() - 2);
					breathTick(server);
				}
			} else if (stamina() < MAX_STAMINA && tickCount % 2 == 0) {
				entityData.set(DATA_STAMINA, stamina() + 1);
			}
			if (abilityCooldown() > 0) {
				entityData.set(DATA_ABILITY_COOLDOWN, abilityCooldown() - 1);
			}
			if (breathTargetTicks > 0 && --breathTargetTicks == 0 && getControllingPassenger() == null) {
				setBreathing(false);
			}

			// element passives
			if (element == DragonElement.FIRE && isOnFire()) {
				clearFire();
			}
			if (element == DragonElement.WATER && isInWater() && tickCount % 40 == 0) {
				heal(1F);
			}
			if (flightCooldown > 0) {
				flightCooldown--;
			}
		} else {
			if (isBreathing()) {
				spawnBreathParticles();
			}
			if (element == DragonElement.FIRE && random.nextInt(30) == 0) {
				Vec3 m = mouthPosition();
				level.addParticle(ParticleTypes.SMOKE, m.x, m.y, m.z, 0, 0.02, 0);
			}
		}
	}

	@Override
	public void travel(Vec3 input) {
		if (isFlying() || (getControllingPassenger() == null && flightTarget != null)) {
			if (getControllingPassenger() == null && flightTarget != null) {
				flyTowardsTarget();
				return;
			}
			float speed = (float) getAttributeValue(Attributes.FLYING_SPEED);
			travelFlying(input, speed * 0.4F, speed * 0.4F, speed);
			return;
		}
		super.travel(input);
	}

	private void flyTowardsTarget() {
		Vec3 target = flightTarget;
		Vec3 diff = target.subtract(position());
		double dist = diff.length();
		double speed = getAttributeValue(Attributes.FLYING_SPEED) * 5.5;
		Vec3 desired = dist > 0.01 ? diff.scale(Math.min(speed, dist * 0.3) / dist) : Vec3.ZERO;
		Vec3 motion = getDeltaMovement().lerp(desired, 0.12);
		setDeltaMovement(motion);
		move(MoverType.SELF, motion);
		if (motion.horizontalDistanceSqr() > 0.002) {
			float yaw = (float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90F;
			setYRot(Mth.approachDegrees(getYRot(), yaw, 8F));
			yBodyRot = yHeadRot = getYRot();
		}
		setXRot((float) Mth.clamp(-motion.y * 60, -30, 30));
	}

	public void setFlightTarget(@Nullable Vec3 target) {
		if (target != null && !stage().canFly()) {
			return;
		}
		this.flightTarget = target;
		if (target != null) {
			setFlying(true);
			setNoGravity(true);
		} else {
			setNoGravity(false);
		}
	}

	public @Nullable Vec3 flightTarget() {
		return flightTarget;
	}

	public boolean flightOnCooldown() {
		return flightCooldown > 0;
	}

	public void startFlightCooldown(int ticks) {
		flightCooldown = ticks;
	}

	@Override
	protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
		if (!stage().canFly()) {
			super.checkFallDamage(ya, onGround, onState, pos);
		}
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource damageSource) {
		return stage().canFly() ? false : super.causeFallDamage(fallDistance, damageModifier, damageSource);
	}

	// ------------------------------------------------------------------ riding

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		if (isSaddled() && stage().canBeRidden() && getFirstPassenger() instanceof Player player && isOwnedBy(player)) {
			return player;
		}
		return super.getControllingPassenger();
	}

	@Override
	protected Vec3 getRiddenInput(Player controller, Vec3 selfInput) {
		if (isFlying()) {
			float strafe = controller.xxa * 0.6F;
			float forward = 0F;
			float up = 0F;
			if (controller.zza != 0F) {
				float pitch = controller.getXRot() * Mth.DEG_TO_RAD;
				forward = Mth.cos(pitch);
				up = -Mth.sin(pitch);
				if (controller.zza < 0F) {
					forward *= -0.4F;
					up *= -0.4F;
				}
			}
			if (controller.isJumping()) {
				up += 0.6F;
			}
			return new Vec3(strafe, up, forward).scale(4.5);
		}
		float forward = controller.zza <= 0F ? controller.zza * 0.4F : controller.zza;
		return new Vec3(controller.xxa * 0.5F, 0, forward);
	}

	@Override
	protected void tickRidden(Player controller, Vec3 riddenInput) {
		super.tickRidden(controller, riddenInput);
		float yRot = getYRot() + Mth.wrapDegrees(controller.getYRot() - getYRot()) * (isFlying() ? 0.25F : 0.5F);
		setRot(yRot, isFlying() ? controller.getXRot() * 0.5F : 0F);
		yRotO = yBodyRot = yHeadRot = yRot;

		if (level().isClientSide()) {
			boolean jumping = controller.isJumping();
			if (stage().canFly()) {
				if (jumping && onGround()) {
					// take off
					setDeltaMovement(getDeltaMovement().add(0, 0.7, 0));
					riderWantsFlight = true;
				} else if (jumping && !onGround()) {
					riderWantsFlight = true;
				} else if (onGround()) {
					riderWantsFlight = false;
				}
				if (riderWantsFlight && !onGround()) {
					entityData.set(DATA_FLYING, true);
				} else if (onGround()) {
					entityData.set(DATA_FLYING, false);
				}
			} else if (jumping && onGround()) {
				setDeltaMovement(getDeltaMovement().add(0, 0.42 + 0.1 * stage().ordinal(), 0));
			}
		}
	}

	@Override
	protected float getRiddenSpeed(Player controller) {
		return (float) getAttributeValue(Attributes.MOVEMENT_SPEED) * (isFlying() ? 1F : 0.9F);
	}

	@Override
	public boolean isFlyingVehicle() {
		return isFlying();
	}

	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity passenger, net.minecraft.world.entity.EntityDimensions dimensions, float scale) {
		return new Vec3(0, dimensions.height() * 0.78, -0.05 * dimensions.width());
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return getPassengers().size() < (stage() == DragonStage.ADULT ? 2 : 1);
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		Vec3 side = getLookAngle().yRot(Mth.HALF_PI).scale(getBbWidth() * 0.7);
		return position().add(side).add(0, 0.2, 0);
	}

	// ------------------------------------------------------------------ breath & abilities

	public Vec3 mouthPosition() {
		float s = getScale();
		Vec3 look = Vec3.directionFromRotation(getXRot(), yHeadRot);
		return position().add(0, getBbHeight() * 0.85, 0).add(look.scale(2.0 * s + 0.4));
	}

	public Vec3 breathDirection() {
		LivingEntity controller = getControllingPassenger();
		if (controller != null) {
			return controller.getLookAngle();
		}
		LivingEntity target = getTarget();
		if (target != null) {
			return target.getEyePosition().subtract(mouthPosition()).normalize();
		}
		return getLookAngle();
	}

	/** Called while the breath key is held (rider) or by the breath attack goal. */
	public void startBreath(int ticks) {
		setBreathing(true);
		breathTargetTicks = ticks;
	}

	private void breathTick(ServerLevel level) {
		Vec3 mouth = mouthPosition();
		Vec3 dir = breathDirection();
		float range = breathRange();
		if (tickCount % 4 == 0) {
			playSound(breathSound(), 0.6F, 0.8F + random.nextFloat() * 0.4F);
		}
		AABB box = new AABB(mouth, mouth.add(dir.scale(range))).inflate(1.5 + range * 0.2);
		List<LivingEntity> hit = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive()
			&& !isAlliedTo(e) && !(getOwner() != null && (e == getOwner() || e.isPassengerOfSameVehicle(this) || e.getVehicle() == this)));
		for (LivingEntity e : hit) {
			Vec3 to = e.getBoundingBox().getCenter().subtract(mouth);
			double along = to.dot(dir);
			if (along < 0 || along > range) {
				continue;
			}
			double off = to.subtract(dir.scale(along)).length();
			if (off > 1.0 + along * 0.35) {
				continue;
			}
			if (tickCount % 5 == 0) {
				DamageSource src = damageSources().mobAttack(this);
				if (e.hurtServer(level, src, breathDamage())) {
					applyElementEffect(level, e, false);
					if (!e.isAlive() && isTame()) {
						addExperience(Math.max(2, (int) e.getMaxHealth() / 2));
					}
				}
			}
		}
		// fire breath sets blocks alight at the end of the stream, ice freezes water
		if (tickCount % 10 == 0) {
			BlockPos end = BlockPos.containing(mouth.add(dir.scale(range * 0.9)));
			if (element == DragonElement.FIRE && level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING)
				&& level.isEmptyBlock(end) && net.minecraft.world.level.block.BaseFireBlock.canBePlacedAt(level, end, net.minecraft.core.Direction.UP)) {
				level.setBlockAndUpdate(end, net.minecraft.world.level.block.BaseFireBlock.getState(level, end));
			} else if (element == DragonElement.ICE) {
				for (BlockPos p : BlockPos.betweenClosed(end.offset(-1, -2, -1), end.offset(1, 0, 1))) {
					if (level.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER) && level.getFluidState(p).isSource()
						&& level.getBlockState(p.above()).isAir()) {
						level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.FROSTED_ICE.defaultBlockState());
					}
				}
			}
		}
	}

	private SoundEvent breathSound() {
		return switch (element) {
			case FIRE -> com.family.fantasydimensions.registry.ModSounds.DRAGON_BREATH_FIRE;
			case ICE -> com.family.fantasydimensions.registry.ModSounds.DRAGON_BREATH_ICE;
			case LIGHTNING -> com.family.fantasydimensions.registry.ModSounds.DRAGON_BREATH_LIGHTNING;
			case WATER -> com.family.fantasydimensions.registry.ModSounds.DRAGON_BREATH_WATER;
		};
	}

	private void applyElementEffect(ServerLevel level, LivingEntity e, boolean strong) {
		int amp = strong ? 2 : 0;
		switch (element) {
			case FIRE -> e.igniteForSeconds(strong ? 8 : 4);
			case ICE -> {
				e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, strong ? 140 : 60, strong ? 3 : 1), this);
				e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 60, e.getTicksFrozen() + (strong ? 200 : 40)));
			}
			case LIGHTNING -> {
				e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, amp), this);
				if (strong || random.nextInt(8) == 0) {
					LightningBolt bolt = net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
					if (bolt != null) {
						bolt.snapTo(e.getX(), e.getY(), e.getZ());
						bolt.setVisualOnly(true);
						level.addFreshEntity(bolt);
					}
				}
			}
			case WATER -> {
				Vec3 push = e.position().subtract(position()).normalize().scale(strong ? 1.6 : 0.5);
				e.push(push.x, 0.25, push.z);
				e.clearFire();
			}
		}
	}

	/** Element special ability (unlocked at level 5). */
	public boolean useAbility() {
		if (!(level() instanceof ServerLevel level) || abilityCooldown() > 0 || dragonLevel() < ABILITY_LEVEL) {
			return false;
		}
		float radius = 4F + 2F * stage().ordinal();
		List<LivingEntity> near = level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius),
			e -> e != this && e.isAlive() && !isAlliedTo(e) && e != getOwner() && e.getVehicle() != this);
		for (LivingEntity e : near) {
			if (e instanceof Enemy || e == getTarget() || (e instanceof Mob m && m.getTarget() == getOwner())) {
				e.hurtServer(level, damageSources().mobAttack(this), breathDamage() * 2.5F);
				applyElementEffect(level, e, true);
			}
		}
		ParticleOptions particle = element.particle();
		for (int i = 0; i < 80; i++) {
			double a = i / 80.0 * Mth.TWO_PI;
			level.sendParticles(particle, getX() + Math.cos(a) * radius, getY() + 0.5, getZ() + Math.sin(a) * radius, 2, 0.2, 0.3, 0.2, 0.02);
		}
		if (element == DragonElement.WATER) {
			if (getOwner() != null) {
				getOwner().heal(6F);
			}
			heal(10F);
		}
		playSound(element == DragonElement.LIGHTNING ? SoundEvents.LIGHTNING_BOLT_THUNDER : com.family.fantasydimensions.registry.ModSounds.DRAGON_ROAR, 1.5F, 1.0F);
		entityData.set(DATA_ABILITY_COOLDOWN, 400);
		return true;
	}

	private void spawnBreathParticles() {
		Vec3 mouth = mouthPosition();
		Vec3 dir = getControllingPassenger() != null ? getControllingPassenger().getLookAngle() : Vec3.directionFromRotation(getXRot(), yHeadRot);
		float range = breathRange();
		for (int i = 0; i < 6; i++) {
			double spread = 0.12;
			Vec3 v = dir.add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread)
				.scale(range * (0.06 + random.nextFloat() * 0.05));
			level().addParticle(element.particle(), mouth.x, mouth.y, mouth.z, v.x, v.y, v.z);
		}
		if (element == DragonElement.LIGHTNING && random.nextInt(3) == 0) {
			Vec3 p = mouth.add(dir.scale(random.nextFloat() * range));
			level().addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 0, 0, 0);
		}
	}

	// ------------------------------------------------------------------ interaction

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModTags.DRAGON_FOOD);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		Level level = level();

		// taming wild young dragons with treats
		if (!isTame()) {
			if (stack.is(ModDragons.DRAGON_TREAT) && stage().ordinal() <= DragonStage.JUVENILE.ordinal()) {
				usePlayerItem(player, hand, stack);
				if (!level.isClientSide()) {
					if (random.nextInt(3) == 0) {
						tame(player);
						setOrder(DragonOrder.FOLLOW);
						level.broadcastEntityEvent(this, (byte) 7);
					} else {
						level.broadcastEntityEvent(this, (byte) 6);
					}
				}
				return InteractionResult.SUCCESS;
			}
			return super.mobInteract(player, hand);
		}

		if (!isOwnedBy(player)) {
			return InteractionResult.PASS;
		}

		// feeding heals and speeds up growth
		if (isFood(stack) && (getHealth() < getMaxHealth() || stage() != DragonStage.ADULT)) {
			usePlayerItem(player, hand, stack);
			heal(4F);
			setGrowth(growth() + 1800);
			addExperience(1);
			playSound(SoundEvents.GENERIC_EAT.value(), 1F, 0.8F);
			if (level.isClientSide()) {
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.SUCCESS_SERVER;
		}
		// treats: love mode for adults (breeding), training xp for others
		if (stack.is(ModDragons.DRAGON_TREAT)) {
			if (stage() == DragonStage.ADULT && canFallInLove() && !level.isClientSide()) {
				usePlayerItem(player, hand, stack);
				setInLove(player);
				return InteractionResult.SUCCESS_SERVER;
			}
			if (stage() != DragonStage.ADULT) {
				usePlayerItem(player, hand, stack);
				addExperience(15);
				setGrowth(growth() + 600);
				return InteractionResult.SUCCESS;
			}
		}
		// saddle
		if (stack.is(Items.SADDLE) && !isSaddled() && stage().canBeRidden()) {
			if (!level.isClientSide()) {
				setItemSlot(EquipmentSlot.SADDLE, stack.split(1));
				setGuaranteedDrop(EquipmentSlot.SADDLE);
				playSound(SoundEvents.HORSE_SADDLE.value(), 1F, 0.8F);
			}
			return InteractionResult.SUCCESS;
		}
		// dragon armour
		if (stack.getItem() instanceof DragonArmorItem && getItemBySlot(EquipmentSlot.BODY).isEmpty()) {
			if (!level.isClientSide()) {
				setItemSlot(EquipmentSlot.BODY, stack.split(1));
				setGuaranteedDrop(EquipmentSlot.BODY);
				refreshStats(false);
				playSound(SoundEvents.ARMOR_EQUIP_NETHERITE.value(), 1F, 0.8F);
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.getItem() instanceof DragonWhistleItem) {
			return InteractionResult.PASS; // handled by the whistle
		}
		// sneak + empty hand: open the dragon screen
		if (player.isSecondaryUseActive()) {
			if (player instanceof ServerPlayer sp) {
				DragonMenu.open(sp, this);
			}
			return InteractionResult.SUCCESS;
		}
		// ride
		if (isSaddled() && stage().canBeRidden() && !isVehicle() && stack.isEmpty()) {
			if (!level.isClientSide()) {
				setOrder(DragonOrder.FOLLOW);
				player.startRiding(this);
			}
			return InteractionResult.SUCCESS;
		}
		// otherwise: toggle sit / follow
		if (stack.isEmpty()) {
			if (!level.isClientSide()) {
				setOrder(order() == DragonOrder.SIT ? DragonOrder.FOLLOW : DragonOrder.SIT);
				player.sendOverlayMessage(Component.translatable("message.fantasydimensions.dragon_order", getDisplayName(),
					Component.translatable("dragon_order.fantasydimensions." + order().name().toLowerCase())));
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public boolean canMate(Animal partner) {
		return partner instanceof DragonEntity d && d != this && isTame() && d.isTame() && stage() == DragonStage.ADULT
			&& d.stage() == DragonStage.ADULT && isInLove() && d.isInLove();
	}

	/** Dragons lay an egg instead of giving live birth. */
	@Override
	public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
		if (!(partner instanceof DragonEntity other)) {
			return;
		}
		DragonGenes child = DragonGenes.breed(genes(), other.genes(), random);
		ItemStack egg = DragonEggs.eggFor(child);
		ItemEntity item = new ItemEntity(level, getX(), getY() + 0.5, getZ(), egg);
		item.setDefaultPickUpDelay();
		level.addFreshEntity(item);
		finalizeSpawnChildFromBreeding(level, partner, null);
		playSound(SoundEvents.SNIFFER_EGG_PLOP, 1.2F, 0.7F);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return null;
	}

	@Override
	public boolean canUseSlot(EquipmentSlot slot) {
		return slot == EquipmentSlot.SADDLE || slot == EquipmentSlot.BODY || super.canUseSlot(slot);
	}

	@Override
	public boolean isEquippableInSlot(ItemStack stack, EquipmentSlot slot) {
		if (slot == EquipmentSlot.SADDLE) {
			return stack.is(Items.SADDLE);
		}
		if (slot == EquipmentSlot.BODY) {
			return stack.getItem() instanceof DragonArmorItem;
		}
		return super.isEquippableInSlot(stack, slot);
	}

	@Override
	public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
		super.setItemSlot(slot, stack);
		if (slot == EquipmentSlot.BODY && !level().isClientSide()) {
			refreshStats(false);
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity living) {
			if (random.nextInt(3) == 0) {
				applyElementEffect(level, living, false);
			}
			if (!living.isAlive() && isTame()) {
				addExperience(Math.max(2, (int) living.getMaxHealth() / 2));
			}
		}
		return hit;
	}

	@Override
	public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
		if (element == DragonElement.FIRE && source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
			return true;
		}
		if (element == DragonElement.ICE && source.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING)) {
			return true;
		}
		if (element == DragonElement.LIGHTNING && source.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING)) {
			return true;
		}
		if (element == DragonElement.WATER && source.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)) {
			return true;
		}
		return super.isInvulnerableTo(level, source);
	}

	@Override
	public boolean canFreeze() {
		return element != DragonElement.ICE && super.canFreeze();
	}

	@Override
	public boolean canBreatheUnderwater() {
		return element == DragonElement.WATER;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 70 || id == 71) {
			for (int i = 0; i < (id == 71 ? 40 : 20); i++) {
				level().addParticle(id == 71 ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.HAPPY_VILLAGER,
					getRandomX(1.0), getRandomY(), getRandomZ(1.0), 0, 0.1, 0);
			}
			if (id == 71) {
				refreshDimensions();
			}
			return;
		}
		super.handleEntityEvent(id);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (DATA_GROWTH.equals(accessor)) {
			refreshDimensions();
		}
	}

	@Override
	protected void dropEquipment(ServerLevel level) {
		super.dropEquipment(level);
		for (int i = 0; i < bag.getContainerSize(); i++) {
			ItemStack s = bag.getItem(i);
			if (!s.isEmpty()) {
				spawnAtLocation(level, s);
			}
		}
		bag.clearContent();
	}

	// ------------------------------------------------------------------ sounds

	@Override
	protected SoundEvent getAmbientSound() {
		return stage() == DragonStage.HATCHLING ? com.family.fantasydimensions.registry.ModSounds.DRAGON_HATCHLING : com.family.fantasydimensions.registry.ModSounds.DRAGON_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return stage() == DragonStage.HATCHLING ? com.family.fantasydimensions.registry.ModSounds.DRAGON_HATCHLING : com.family.fantasydimensions.registry.ModSounds.DRAGON_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return com.family.fantasydimensions.registry.ModSounds.DRAGON_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * (1.9F - 0.3F * stage().ordinal());
	}

	@Override
	protected float getSoundVolume() {
		return 0.3F + 0.25F * stage().ordinal();
	}

	@Override
	public int getAmbientSoundInterval() {
		return 400;
	}

	@Override
	public SoundSource getSoundSource() {
		return SoundSource.NEUTRAL;
	}

	// ------------------------------------------------------------------ persistence

	@Override
	protected void addAdditionalSaveData(ValueOutput out) {
		super.addAdditionalSaveData(out);
		out.store("Genes", DragonGenes.CODEC, genes());
		out.putInt("Growth", growth());
		out.putInt("Order", order().ordinal());
		out.putInt("DragonLevel", dragonLevel());
		out.putInt("DragonXp", experience());
		out.putInt("Stamina", stamina());
		out.putBoolean("Flying", isFlying());
		if (deliveryPos != null) {
			out.store("DeliveryPos", BlockPos.CODEC, deliveryPos);
		}
		if (hasHome()) {
			out.store("HomePos", BlockPos.CODEC, getHomePosition());
			out.putInt("HomeRadius", (int) getHomeRadius());
		}
		bag.storeAsItemList(out.list("Bag", ItemStack.OPTIONAL_CODEC));
	}

	@Override
	protected void readAdditionalSaveData(ValueInput in) {
		super.readAdditionalSaveData(in);
		in.read("Genes", DragonGenes.CODEC).ifPresent(g -> {
			entityData.set(DATA_GENE_VITALITY, g.vitality());
			entityData.set(DATA_GENE_STRENGTH, g.strength());
			entityData.set(DATA_GENE_AGILITY, g.agility());
			entityData.set(DATA_GENE_POWER, g.power());
		});
		setGrowth(in.getIntOr("Growth", 0));
		entityData.set(DATA_ORDER, in.getIntOr("Order", DragonOrder.FOLLOW.ordinal()));
		entityData.set(DATA_LEVEL, in.getIntOr("DragonLevel", 1));
		entityData.set(DATA_XP, in.getIntOr("DragonXp", 0));
		entityData.set(DATA_STAMINA, in.getIntOr("Stamina", MAX_STAMINA));
		setFlying(in.getBooleanOr("Flying", false));
		setOrderedToSit(order() == DragonOrder.SIT);
		setInSittingPose(order() == DragonOrder.SIT);
		deliveryPos = in.read("DeliveryPos", BlockPos.CODEC).orElse(null);
		Optional<BlockPos> home = in.read("HomePos", BlockPos.CODEC);
		home.ifPresent(p -> setHomeTo(p, in.getIntOr("HomeRadius", 14)));
		in.list("Bag", ItemStack.OPTIONAL_CODEC).ifPresent(bag::fromItemList);
		lastStage = stage();
		float health = getHealth();
		refreshStats(false);
		setHealth(health);
		refreshDimensions();
	}

	/** Called when a dragon hatches from an egg. */
	public void initFromEgg(DragonGenes genes, @Nullable Player owner) {
		setGenes(genes);
		setGrowth(0);
		lastStage = DragonStage.HATCHLING;
		if (owner != null) {
			tame(owner);
			setOrder(DragonOrder.FOLLOW);
		}
		refreshStats(true);
	}

	@Override
	public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
			net.minecraft.world.DifficultyInstance difficulty, EntitySpawnReason reason, net.minecraft.world.entity.@Nullable SpawnGroupData data) {
		DragonGenes g = DragonGenes.random(element, random);
		entityData.set(DATA_GENE_VITALITY, g.vitality());
		entityData.set(DATA_GENE_STRENGTH, g.strength());
		entityData.set(DATA_GENE_AGILITY, g.agility());
		entityData.set(DATA_GENE_POWER, g.power());
		if (reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.STRUCTURE || reason == EntitySpawnReason.CHUNK_GENERATION) {
			setGrowth(random.nextInt(3) == 0 ? DragonStage.ADULT.growthNeeded() : DragonStage.JUVENILE.growthNeeded() + random.nextInt(20000));
		}
		lastStage = stage();
		refreshStats(true);
		return super.finalizeSpawn(level, difficulty, reason, data);
	}

	public static boolean isDeliveryTarget(Level level, BlockPos pos) {
		BlockEntity be = level.getBlockEntity(pos);
		return be instanceof Container;
	}
}
