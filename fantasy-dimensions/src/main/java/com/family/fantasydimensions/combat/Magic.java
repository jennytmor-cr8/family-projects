package com.family.fantasydimensions.combat;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import org.jspecify.annotations.Nullable;

/** Shared helpers for spells and weapon abilities. */
public final class Magic {
	private Magic() {
	}

	/** Creatures a caster's magic may hurt: not the caster, not their pets or summons, not other players unless PvP allows it. */
	public static Predicate<LivingEntity> foesOf(LivingEntity caster) {
		return e -> e != caster && e.isAlive() && !caster.isAlliedTo(e) && !e.isAlliedTo(caster)
			&& !(e instanceof TamableAnimal t && t.isOwnedBy(caster))
			&& !(e instanceof SpiritMinionEntity m && m.isAlliedTo(caster))
			&& !(e instanceof Player p && caster instanceof Player cp && !cp.canHarmPlayer(p))
			&& !(e instanceof net.minecraft.world.entity.decoration.ArmorStand)
			&& e.getVehicle() != caster && caster.getVehicle() != e;
	}

	public static List<LivingEntity> foesAround(ServerLevel level, LivingEntity caster, Vec3 center, double radius) {
		return level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius),
			foesOf(caster).and(e -> e.position().distanceTo(center) <= radius + e.getBbWidth()));
	}

	/** Damages and applies the element to every foe in a radius. Returns how many were hit. */
	public static int areaAttack(ServerLevel level, LivingEntity caster, Vec3 center, double radius, float damage, SpellElement element,
		float strength) {
		int hits = 0;
		for (LivingEntity e : foesAround(level, caster, center, radius)) {
			if (e.hurtServer(level, level.damageSources().indirectMagic(caster, caster), damage)) {
				element.apply(e, caster, strength);
				hits++;
			}
		}
		return hits;
	}

	public static void ring(ServerLevel level, Vec3 c, double radius, SpellElement element, int points) {
		for (int i = 0; i < points; i++) {
			double a = i * Math.PI * 2 / points;
			level.sendParticles(element.particle(), c.x + Math.cos(a) * radius, c.y + 0.2, c.z + Math.sin(a) * radius, 1, 0.05, 0.1, 0.05, 0.01);
			level.sendParticles(element.dust(), c.x + Math.cos(a) * radius * 0.6, c.y + 0.4, c.z + Math.sin(a) * radius * 0.6, 1, 0.1, 0.1, 0.1, 0);
		}
	}

	public static void line(ServerLevel level, Vec3 a, Vec3 b, SpellElement element) {
		Vec3 d = b.subtract(a);
		int n = (int) Math.max(2, d.length() * 3);
		for (int i = 0; i <= n; i++) {
			Vec3 p = a.add(d.scale(i / (double) n));
			level.sendParticles(element.particle(), p.x, p.y, p.z, 1, 0.03, 0.03, 0.03, 0);
		}
	}

	public static void sound(ServerLevel level, Entity at, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, at.getX(), at.getY(), at.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
	}

	/** The first foe the caster is looking at within range, if any. */
	public static @Nullable LivingEntity lookTarget(LivingEntity caster, double range) {
		Vec3 eye = caster.getEyePosition();
		Vec3 end = eye.add(caster.getLookAngle().scale(range));
		BlockHitResult block = caster.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
		if (block.getType() != HitResult.Type.MISS) {
			end = block.getLocation();
		}
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(caster.level(), caster, eye, end,
			new AABB(eye, end).inflate(1.5), e -> e instanceof LivingEntity l && foesOf(caster).test(l), 0.6F);
		return hit != null && hit.getEntity() instanceof LivingEntity l ? l : null;
	}

	/** Where the caster is looking: the block hit, or the point at max range. */
	public static Vec3 lookPoint(LivingEntity caster, double range) {
		Vec3 eye = caster.getEyePosition();
		Vec3 end = eye.add(caster.getLookAngle().scale(range));
		BlockHitResult block = caster.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
		return block.getType() == HitResult.Type.MISS ? end : block.getLocation();
	}

	/** Safe teleport destination near a point: walks back along the look ray until there is room. */
	public static @Nullable Vec3 safeBlink(LivingEntity caster, double range) {
		Vec3 eye = caster.getEyePosition();
		Vec3 dir = caster.getLookAngle();
		BlockHitResult block = caster.level().clip(new ClipContext(eye, eye.add(dir.scale(range)), ClipContext.Block.COLLIDER,
			ClipContext.Fluid.NONE, caster));
		double dist = block.getType() == HitResult.Type.MISS ? range : block.getLocation().distanceTo(eye) - 0.8;
		for (double d = dist; d > 1.5; d -= 0.5) {
			Vec3 p = eye.add(dir.scale(d)).subtract(0, caster.getEyeHeight(), 0);
			AABB box = caster.getDimensions(caster.getPose()).makeBoundingBox(p);
			if (caster.level().noCollision(caster, box)) {
				return p;
			}
		}
		return null;
	}

	public static boolean isHostileTo(Mob mob, LivingEntity who) {
		return mob.getTarget() == who;
	}

	public static BlockPos below(Vec3 p) {
		return BlockPos.containing(p.x, p.y - 0.5, p.z);
	}
}
