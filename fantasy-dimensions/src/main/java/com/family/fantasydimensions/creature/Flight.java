package com.family.fantasydimensions.creature;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;

/** Shared setup for creatures that fly freely through the sky. */
final class Flight {
	private Flight() {
	}

	static PathNavigation navigation(Mob mob, Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(mob, level);
		nav.setCanOpenDoors(false);
		nav.setCanFloat(true);
		return nav;
	}
}
