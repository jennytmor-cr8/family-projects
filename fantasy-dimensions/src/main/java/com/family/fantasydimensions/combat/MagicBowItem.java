package com.family.fantasydimensions.combat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BowItem;
import org.jspecify.annotations.Nullable;

/** A bow with stronger shots; the dragonbone bow also sets arrows alight. */
public class MagicBowItem extends BowItem {
	private final float velocity;
	private final double bonusDamage;
	private final boolean flaming;

	public MagicBowItem(float velocity, double bonusDamage, boolean flaming, Properties properties) {
		super(properties);
		this.velocity = velocity;
		this.bonusDamage = bonusDamage;
		this.flaming = flaming;
	}

	@Override
	protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float power, float uncertainty, float angle,
		@Nullable LivingEntity target) {
		if (projectile instanceof AbstractArrow arrow) {
			arrow.setBaseDamage(2.0 + bonusDamage);
			if (flaming) {
				arrow.igniteForSeconds(100);
			}
		}
		projectile.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot() + angle, 0.0F, power * velocity, uncertainty * 0.5F);
	}

	@Override
	public int getDefaultProjectileRange() {
		return 24;
	}
}
