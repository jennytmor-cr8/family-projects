package com.family.fantasydimensions.boss;

import com.family.fantasydimensions.combat.Magic;
import com.family.fantasydimensions.combat.ModCombat;
import com.family.fantasydimensions.combat.SpellBoltEntity;
import com.family.fantasydimensions.combat.SpellElement;
import com.family.fantasydimensions.combat.SpiritMinionEntity;
import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.dragon.DragonEggs;
import com.family.fantasydimensions.dragon.DragonEntity;
import com.family.fantasydimensions.dragon.DragonGenes;
import com.family.fantasydimensions.dragon.DragonGoals;
import com.family.fantasydimensions.dragon.DragonStage;
import com.family.fantasydimensions.registry.ModItems;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * An Ancient Dragon: a huge boss version of an elemental dragon. It cannot be tamed.
 *
 * <ul>
 *   <li>Phase 1: fights on the ground with bites and its breath.</li>
 *   <li>Phase 2: takes to the air, circles its target and rains elemental volleys; uses its element power.</li>
 *   <li>Phase 3 (enraged): faster, summons elemental spirits and uses its power far more often.</li>
 * </ul>
 * Element powers: Inferno - meteor shower; Glacier - blizzard that freezes everyone near; Tempest - storm of
 * lightning strikes; Abyss - whirlpool that drags players in, then a tidal blast.
 * Rewards: an egg of its element with excellent genes, many dragon scales, celestium and a legendary weapon.
 */
public class AncientDragonEntity extends DragonEntity {
	private final BossBar bar;
	private int specialCooldown = 160;
	private int volleyCooldown = 60;
	private int summonCooldown = 0;
	private int airPhaseTicks;
	private double circleAngle;

	public AncientDragonEntity(EntityType<? extends AncientDragonEntity> type, Level level, DragonElement element) {
		super(type, level, element);
		bar = new BossBar(this, switch (element) {
			case FIRE -> BossEvent.BossBarColor.RED;
			case ICE -> BossEvent.BossBarColor.WHITE;
			case LIGHTNING -> BossEvent.BossBarColor.PURPLE;
			case WATER -> BossEvent.BossBarColor.BLUE;
		});
		setPersistenceRequired();
		xpReward = 500;
	}

	public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createBossAttributes() {
		return DragonEntity.createAttributes().add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64.0);
	}

	public String bossKind() {
		return switch (element()) {
			case FIRE -> "ancient_inferno";
			case ICE -> "ancient_glacier";
			case LIGHTNING -> "ancient_tempest";
			case WATER -> "ancient_abyss";
		};
	}

	private SpellElement spell() {
		return switch (element()) {
			case FIRE -> SpellElement.FIRE;
			case ICE -> SpellElement.FROST;
			case LIGHTNING -> SpellElement.LIGHTNING;
			case WATER -> SpellElement.WATER;
		};
	}

	@Override
	protected void refreshStats(boolean heal) {
		getAttribute(Attributes.MAX_HEALTH).setBaseValue(360);
		getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(15);
		getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(bar != null && bar.phase() == 3 ? 0.36 : 0.3);
		getAttribute(Attributes.FLYING_SPEED).setBaseValue(0.17);
		getAttribute(Attributes.ARMOR).setBaseValue(14);
		getAttribute(Attributes.SCALE).setBaseValue(2.3);
		getAttribute(Attributes.STEP_HEIGHT).setBaseValue(2.0);
		if (heal || getHealth() > getMaxHealth()) {
			setHealth(getMaxHealth());
		}
	}

	@Override
	public float breathDamage() {
		return bar != null && bar.phase() == 3 ? 9F : 7F;
	}

	@Override
	public float breathRange() {
		return 16F;
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(2, new DragonGoals.BreathAttackGoal(this));
		goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
		goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7));
		goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 24F));
		goalSelector.addGoal(9, new RandomLookAroundGoal(this));
		targetSelector.addGoal(1, new HurtByTargetGoal(this));
		targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason,
		@Nullable SpawnGroupData data) {
		SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
		setGrowth(DragonStage.ADULT.growthNeeded());
		refreshStats(true);
		return result;
	}

	// ------------------------------------------------------------------ fight

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		int changed = bar.tick();
		if (changed > 0) {
			refreshStats(false);
			roar(level);
			if (changed == 3) {
				summonCooldown = 0;
			}
		}
		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) {
			if (flightTarget() != null && onGround()) {
				setFlightTarget(null);
			}
			return;
		}
		int phase = bar.phase();
		if (phase >= 2) {
			aerial(level, target, phase);
		}
		if (--specialCooldown <= 0) {
			special(level, target, phase);
			specialCooldown = phase == 3 ? 120 : 200;
		}
		if (phase == 3 && --summonCooldown <= 0) {
			for (int i = 0; i < 3; i++) {
				SpiritMinionEntity.summon(level, this, spell(), 5F, 500);
			}
			summonCooldown = 600;
		}
	}

	/** Phase 2+: alternate between circling above the target (shooting volleys) and landing to fight. */
	private void aerial(ServerLevel level, LivingEntity target, int phase) {
		airPhaseTicks++;
		int cycle = airPhaseTicks % 400;
		if (cycle < 260) {
			circleAngle += phase == 3 ? 0.035 : 0.025;
			double r = 14;
			Vec3 p = target.position().add(Math.cos(circleAngle) * r, 12 + Math.sin(airPhaseTicks * 0.05) * 2, Math.sin(circleAngle) * r);
			setFlightTarget(p);
			getLookControl().setLookAt(target, 30F, 30F);
			if (--volleyCooldown <= 0) {
				Vec3 from = mouthPosition();
				for (int i = 0; i < (phase == 3 ? 3 : 2); i++) {
					SpellBoltEntity bolt = SpellBoltEntity.create(level, this, spell(), 8F, 0.7F).splash(2.5F);
					bolt.setPos(from.x, from.y, from.z);
					Vec3 d = target.position().add(0, 1, 0).subtract(from).add((random.nextDouble() - 0.5) * 3, 0, (random.nextDouble() - 0.5) * 3);
					bolt.shoot(d.x, d.y, d.z, 1.3F, 2F);
					level.addFreshEntity(bolt);
				}
				playSound(com.family.fantasydimensions.registry.ModSounds.DRAGON_ROAR, 2F, 0.7F);
				volleyCooldown = phase == 3 ? 30 : 50;
			}
		} else if (cycle < 300) {
			setFlightTarget(target.position().add(0, 1, 0)); // dive
		} else if (flightTarget() != null) {
			setFlightTarget(null);
		}
	}

	private void special(ServerLevel level, LivingEntity target, int phase) {
		Vec3 c = target.position();
		switch (element()) {
			case FIRE -> { // meteor shower
				for (int i = 0; i < 6 + phase * 2; i++) {
					Vec3 at = c.add((random.nextDouble() - 0.5) * 14, 0, (random.nextDouble() - 0.5) * 14);
					SpellBoltEntity meteor = SpellBoltEntity.create(level, this, SpellElement.FIRE, 10F, 1.0F).splash(3F);
					meteor.setPos(at.x + 4, at.y + 24 + random.nextInt(8), at.z);
					meteor.shoot(-0.15, -1, 0, 1.2F, 0F);
					level.addFreshEntity(meteor);
				}
				playSound(com.family.fantasydimensions.registry.ModSounds.DRAGON_BREATH_FIRE, 3F, 0.6F);
			}
			case ICE -> { // blizzard
				for (LivingEntity e : Magic.foesAround(level, this, c, 9)) {
					e.hurtServer(level, damageSources().freeze(), 6F);
					e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 3), this);
					e.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 100, 1), this);
					e.setTicksFrozen(e.getTicksRequiredToFreeze() + 100);
				}
				Magic.ring(level, c, 9, SpellElement.FROST, 90);
				level.sendParticles(ParticleTypes.SNOWFLAKE, c.x, c.y + 4, c.z, 300, 8, 3, 8, 0.05);
				playSound(com.family.fantasydimensions.registry.ModSounds.DRAGON_BREATH_ICE, 3F, 0.6F);
			}
			case LIGHTNING -> { // storm
				List<LivingEntity> foes = Magic.foesAround(level, this, c, 16);
				for (int i = 0; i < 3 + phase * 2; i++) {
					Vec3 at = !foes.isEmpty() && i < foes.size() ? foes.get(i).position()
						: c.add((random.nextDouble() - 0.5) * 12, 0, (random.nextDouble() - 0.5) * 12);
					LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
					if (bolt != null) {
						bolt.snapTo(at.x, at.y, at.z);
						bolt.setVisualOnly(true);
						level.addFreshEntity(bolt);
					}
					Magic.areaAttack(level, this, at, 2.5, 9F, SpellElement.LIGHTNING, 1F);
				}
			}
			case WATER -> { // whirlpool then tidal blast
				for (LivingEntity e : Magic.foesAround(level, this, position(), 20)) {
					Vec3 pull = position().subtract(e.position()).normalize().scale(1.2);
					e.push(pull.x, 0.3, pull.z);
					e.hurtMarked = true;
					e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
				}
				for (int r = 2; r <= 10; r += 2) {
					Magic.ring(level, position(), r, SpellElement.WATER, 12 * r);
				}
				playSound(com.family.fantasydimensions.registry.ModSounds.DRAGON_BREATH_WATER, 3F, 0.6F);
				useAbilityAsBoss(level);
			}
		}
	}

	private void useAbilityAsBoss(ServerLevel level) {
		for (LivingEntity e : Magic.foesAround(level, this, position(), 8)) {
			e.hurtServer(level, damageSources().mobAttack(this), 10F);
			Vec3 away = e.position().subtract(position()).normalize();
			e.push(away.x * 2, 0.8, away.z * 2);
			e.hurtMarked = true;
		}
	}

	private void roar(ServerLevel level) {
		playSound(com.family.fantasydimensions.registry.ModSounds.ANCIENT_DRAGON_ROAR, 4F, 1F);
		SpellElement.burst(level, position().add(0, 3, 0), spell(), 120, 3);
	}

	// ------------------------------------------------------------------ not a pet

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		return InteractionResult.PASS;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return false;
	}

	@Override
	public boolean canMate(Animal partner) {
		return false;
	}

	@Override
	public boolean isEquippableInSlot(ItemStack stack, EquipmentSlot slot) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double dist) {
		return false;
	}

	@Override
	public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
		return source.is(net.minecraft.tags.DamageTypeTags.IS_FALL) || source.getEntity() instanceof SpiritMinionEntity m && m.isAlliedTo(this)
			|| super.isInvulnerableTo(level, source);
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
		DragonGenes g = new DragonGenes(element(), 1.3F + random.nextFloat() * 0.2F, 1.3F + random.nextFloat() * 0.2F,
			1.3F + random.nextFloat() * 0.2F, 1.3F + random.nextFloat() * 0.2F);
		spawnAtLocation(level, DragonEggs.eggFor(g));
		spawnAtLocation(level, new ItemStack(ModCombat.DRAGON_SCALE, 10 + random.nextInt(7)));
		spawnAtLocation(level, new ItemStack(ModItems.CELESTIUM_INGOT, 3 + random.nextInt(3)));
		Item weapon = switch (element()) {
			case FIRE -> ModCombat.MAGMA_CLEAVER;
			case ICE -> ModCombat.FROSTBITE_BLADE;
			case LIGHTNING -> ModCombat.STORMRUNE_GREATSWORD;
			case WATER -> ModCombat.TIDECUTTER_GREATSWORD;
		};
		spawnAtLocation(level, new ItemStack(weapon));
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
