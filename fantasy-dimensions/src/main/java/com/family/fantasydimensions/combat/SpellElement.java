package com.family.fantasydimensions.combat;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** The flavour of a spell or weapon effect: decides particles, colour and what it does on hit. */
public enum SpellElement {
	FIRE(0xFF6A1E),
	FROST(0x9AF0FF),
	LIGHTNING(0xFFE14A),
	WATER(0x3CA8FF),
	NATURE(0x7CFF3A),
	ARCANE(0xC06BFF),
	SHADOW(0x7A2AB8),
	LIGHT(0xFFF6C8),
	BONE(0xEDE6D0);

	private final int color;

	SpellElement(int color) {
		this.color = color;
	}

	public int color() {
		return color;
	}

	public ParticleOptions particle() {
		return switch (this) {
			case FIRE -> ParticleTypes.FLAME;
			case FROST -> ParticleTypes.SNOWFLAKE;
			case LIGHTNING -> ParticleTypes.ELECTRIC_SPARK;
			case WATER -> ParticleTypes.SPLASH;
			case NATURE -> ParticleTypes.HAPPY_VILLAGER;
			case ARCANE -> ParticleTypes.WITCH;
			case SHADOW -> ParticleTypes.PORTAL;
			case LIGHT -> ParticleTypes.END_ROD;
			case BONE -> ParticleTypes.WHITE_ASH;
		};
	}

	public ParticleOptions dust() {
		return new DustParticleOptions(color, 1.2F);
	}

	/** Extra effect on a creature hit by this element. */
	public void apply(LivingEntity target, LivingEntity source, float strength) {
		int t = (int) (60 * strength);
		switch (this) {
			case FIRE -> target.igniteForSeconds(3 * strength);
			case FROST -> {
				target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t + 40, 2), source);
				target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + 80, target.getTicksFrozen() + t));
			}
			case LIGHTNING -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, t, 0), source);
			case WATER -> {
				Vec3 push = target.position().subtract(source.position()).normalize().scale(0.8 * strength);
				target.push(push.x, 0.3, push.z);
				target.clearFire();
			}
			case NATURE -> target.addEffect(new MobEffectInstance(MobEffects.POISON, t, 0), source);
			case ARCANE -> target.addEffect(new MobEffectInstance(MobEffects.GLOWING, t * 2, 0), source);
			case SHADOW -> target.addEffect(new MobEffectInstance(MobEffects.WITHER, t, 0), source);
			case LIGHT -> target.addEffect(new MobEffectInstance(MobEffects.GLOWING, t * 2, 0), source);
			case BONE -> target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t, 0), source);
		}
	}

	public static void burst(ServerLevel level, Vec3 pos, SpellElement e, int count, double spread) {
		level.sendParticles(e.particle(), pos.x, pos.y, pos.z, count, spread, spread, spread, 0.05);
		level.sendParticles(e.dust(), pos.x, pos.y, pos.z, count / 2, spread, spread, spread, 0.0);
	}
}
