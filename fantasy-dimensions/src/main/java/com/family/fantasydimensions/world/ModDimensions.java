package com.family.fantasydimensions.world;

import com.family.fantasydimensions.FantasyDimensions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public final class ModDimensions {
	private ModDimensions() {}

	public static final ResourceKey<Level> SKY_REALM = ResourceKey.create(Registries.DIMENSION, FantasyDimensions.id("sky_realm"));
}
