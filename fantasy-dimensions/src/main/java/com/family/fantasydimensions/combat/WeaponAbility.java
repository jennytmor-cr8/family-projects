package com.family.fantasydimensions.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Special powers of the named weapons. Each has an on-hit effect and a right-click ability with a cooldown.
 */
public enum WeaponAbility {
	FROST_NOVA(SpellElement.FROST, 120, "Frost Nova: freezes every enemy around you"),
	TIDAL_WAVE(SpellElement.WATER, 140, "Tidal Wave: a crashing wave hurls enemies away"),
	MAGMA_BURST(SpellElement.FIRE, 140, "Magma Burst: erupts in a ring of fire"),
	STAR_STRIKE(SpellElement.LIGHT, 200, "Star Strike: calls a beam of starlight where you look"),
	VOID_LUNGE(SpellElement.SHADOW, 100, "Void Lunge: dash forward, piercing everything in your path"),
	GALE_DASH(SpellElement.NATURE, 60, "Gale Dash: teleport a short distance where you look"),
	STORM_CALL(SpellElement.LIGHTNING, 160, "Storm Call: lightning strikes your target and chains to others"),
	BONE_SUMMON(SpellElement.BONE, 400, "Raise Bone Spirits: summons three spirits that fight for you"),
	EARTH_SLAM(SpellElement.ARCANE, 120, "Earth Slam: smash the ground and launch enemies"),
	STARFALL(SpellElement.LIGHT, 240, "Starfall: a shockwave of falling stars around you");

	private final SpellElement element;
	private final int cooldown;
	private final String description;

	WeaponAbility(SpellElement element, int cooldown, String description) {
		this.element = element;
		this.cooldown = cooldown;
		this.description = description;
	}

	public SpellElement element() {
		return element;
	}

	public int cooldown() {
		return cooldown;
	}

	public String description() {
		return description;
	}

	/** Extra effect when the weapon hits something. */
	public void onHit(LivingEntity target, LivingEntity attacker) {
		switch (this) {
			case STORM_CALL -> {
				if (attacker.getRandom().nextInt(4) == 0 && attacker.level() instanceof ServerLevel level) {
					strike(level, target, attacker, 4F);
				}
			}
			case GALE_DASH -> attacker.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 1));
			case EARTH_SLAM, STARFALL -> target.push(0, 0.25, 0);
			default -> element.apply(target, attacker, 0.6F);
		}
	}

	/** Right-click power. Returns true if it did something (so cooldown and durability are spent). */
	public boolean use(ServerLevel level, Player player, float power) {
		Vec3 pos = player.position();
		switch (this) {
			case FROST_NOVA -> {
				Magic.areaAttack(level, player, pos, 5, 5 * power, element, 2F);
				Magic.ring(level, pos, 5, element, 48);
				Magic.ring(level, pos, 3, element, 32);
				Magic.sound(level, player, SoundEvents.GLASS_BREAK, 1F, 0.6F);
			}
			case TIDAL_WAVE -> {
				Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
				for (int step = 1; step <= 7; step++) {
					Vec3 c = pos.add(look.scale(step));
					Magic.ring(level, c, 1.2, element, 10);
					for (LivingEntity e : Magic.foesAround(level, player, c, 1.6)) {
						e.hurtServer(level, level.damageSources().indirectMagic(player, player), 4 * power);
						e.push(look.x * 1.6, 0.5, look.z * 1.6);
						e.clearFire();
					}
				}
				Magic.sound(level, player, SoundEvents.GENERIC_SPLASH, 1.2F, 0.8F);
			}
			case MAGMA_BURST -> {
				Magic.areaAttack(level, player, pos, 4.5, 6 * power, element, 2F);
				for (int r = 1; r <= 4; r++) {
					Magic.ring(level, pos, r, element, 12 * r);
				}
				level.sendParticles(net.minecraft.core.particles.ParticleTypes.LAVA, pos.x, pos.y + 0.5, pos.z, 20, 2, 0.2, 2, 0);
				Magic.sound(level, player, SoundEvents.BLAZE_SHOOT, 1F, 0.6F);
			}
			case STAR_STRIKE -> {
				Vec3 at = Magic.lookPoint(player, 32);
				for (int y = 0; y < 30; y++) {
					level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, at.x, at.y + y * 0.6, at.z, 2, 0.15, 0.1, 0.15, 0);
				}
				Magic.ring(level, at, 3, element, 36);
				Magic.areaAttack(level, player, at, 3.5, 14 * power, element, 1F);
				level.playSound(null, at.x, at.y, at.z, SoundEvents.BEACON_ACTIVATE, net.minecraft.sounds.SoundSource.PLAYERS, 1.5F, 1.6F);
			}
			case VOID_LUNGE -> {
				Vec3 look = player.getLookAngle();
				Vec3 start = player.position();
				Vec3 dest = Magic.safeBlink(player, 8);
				if (dest == null) {
					return false;
				}
				Magic.line(level, start.add(0, 1, 0), dest.add(0, 1, 0), element);
				for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
					new net.minecraft.world.phys.AABB(start, dest).inflate(1.2), Magic.foesOf(player))) {
					e.hurtServer(level, level.damageSources().playerAttack(player), 8 * power);
					element.apply(e, player, 1F);
				}
				player.teleportTo(dest.x, dest.y, dest.z);
				player.setDeltaMovement(look.scale(0.3));
				player.hurtMarked = true;
				player.resetFallDistance();
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.MAGIC_TELEPORT, 0.8F, 0.7F);
			}
			case GALE_DASH -> {
				Vec3 dest = Magic.safeBlink(player, 7);
				if (dest == null) {
					return false;
				}
				Magic.line(level, player.position().add(0, 1, 0), dest.add(0, 1, 0), SpellElement.NATURE);
				level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, player.getX(), player.getY() + 1, player.getZ(), 12, 0.3, 0.5, 0.3, 0.05);
				player.teleportTo(dest.x, dest.y, dest.z);
				player.resetFallDistance();
				Magic.sound(level, player, SoundEvents.BREEZE_JUMP, 1F, 1.3F);
			}
			case STORM_CALL -> {
				LivingEntity target = Magic.lookTarget(player, 28);
				if (target == null) {
					Vec3 at = Magic.lookPoint(player, 28);
					LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
					if (bolt != null) {
						bolt.snapTo(at.x, at.y, at.z);
						bolt.setVisualOnly(true);
						level.addFreshEntity(bolt);
					}
					Magic.areaAttack(level, player, at, 3, 8 * power, element, 1F);
					return true;
				}
				LivingEntity current = target;
				java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
				for (int i = 0; i < 4 && current != null; i++) {
					hit.add(current);
					strike(level, current, player, (i == 0 ? 10 : 6) * power);
					LivingEntity from = current;
					current = Magic.foesAround(level, player, from.position(), 7).stream().filter(e -> !hit.contains(e))
						.min(java.util.Comparator.comparingDouble(from::distanceToSqr)).orElse(null);
					if (current != null) {
						Magic.line(level, from.getBoundingBox().getCenter(), current.getBoundingBox().getCenter(), element);
					}
				}
			}
			case BONE_SUMMON -> {
				for (int i = 0; i < 3; i++) {
					SpiritMinionEntity.summon(level, player, SpellElement.BONE, 4 * power, 600);
				}
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.STAFF_SUMMON, 1F, 1F);
			}
			case EARTH_SLAM -> {
				for (LivingEntity e : Magic.foesAround(level, player, pos, 4)) {
					e.hurtServer(level, level.damageSources().playerAttack(player), 7 * power);
					e.push(0, 0.9, 0);
					e.hurtMarked = true;
				}
				Magic.ring(level, pos, 2, element, 20);
				Magic.ring(level, pos, 4, element, 36);
				level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK,
					level.getBlockState(Magic.below(pos))), pos.x, pos.y + 0.2, pos.z, 60, 2, 0.1, 2, 0.2);
				Magic.sound(level, player, SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.2F, 0.8F);
			}
			case STARFALL -> {
				for (int i = 0; i < 12; i++) {
					double a = i * Math.PI / 6;
					Vec3 at = pos.add(Math.cos(a) * 4, 0, Math.sin(a) * 4);
					for (int y = 0; y < 12; y++) {
						level.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, at.x, at.y + 6 - y * 0.5, at.z, 1, 0.05, 0.05, 0.05, 0);
					}
				}
				Magic.ring(level, pos, 6, element, 60);
				for (LivingEntity e : Magic.foesAround(level, player, pos, 6)) {
					e.hurtServer(level, level.damageSources().playerAttack(player), 12 * power);
					Vec3 away = e.position().subtract(pos).normalize();
					e.push(away.x * 1.4, 0.7, away.z * 1.4);
					e.hurtMarked = true;
					e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), player);
				}
				Magic.sound(level, player, com.family.fantasydimensions.registry.ModSounds.CRYSTAL_COLOSSUS_SLAM, 1.5F, 1.1F);
				Magic.sound(level, player, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.5F, 0.6F);
			}
		}
		return true;
	}

	static void strike(ServerLevel level, LivingEntity target, LivingEntity source, float damage) {
		LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
		if (bolt != null) {
			bolt.snapTo(target.getX(), target.getY(), target.getZ());
			bolt.setVisualOnly(true);
			level.addFreshEntity(bolt);
		}
		target.hurtServer(level, level.damageSources().indirectMagic(source, source), damage);
		SpellElement.LIGHTNING.apply(target, source, 1F);
	}
}
