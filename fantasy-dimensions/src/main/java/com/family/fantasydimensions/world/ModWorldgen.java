package com.family.fantasydimensions.world;

import com.family.fantasydimensions.FantasyDimensions;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModWorldgen {
	private ModWorldgen() {}

	public static void init() {
		com.family.fantasydimensions.world.feature.ModFeatures.init();
		com.family.fantasydimensions.world.feature.NotNearStructureFilter.init();
		Registry.register(BuiltInRegistries.CHUNK_GENERATOR, FantasyDimensions.id("sky_realm"), SkyRealmChunkGenerator.CODEC);
		Registry.register(BuiltInRegistries.BIOME_SOURCE, FantasyDimensions.id("sky_realm"), SkyRealmBiomeSource.CODEC);
	}
}
