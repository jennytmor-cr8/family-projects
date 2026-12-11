package com.family.fantasydimensions.world.feature;

import com.family.fantasydimensions.FantasyDimensions;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ModFeatures {
	private ModFeatures() {}

	public static final Feature<SpireConfiguration> SPIRE = register("spire", new SpireFeature(SpireConfiguration.CODEC));
	public static final Feature<NoneFeatureConfiguration> CAVE_CRYSTALS = register("cave_crystals", new CaveCrystalsFeature(NoneFeatureConfiguration.CODEC));
	public static final Feature<NoneFeatureConfiguration> RUINS = register("ruins", new RuinsFeature(NoneFeatureConfiguration.CODEC));

	private static <F extends Feature<?>> F register(String id, F feature) {
		return Registry.register(BuiltInRegistries.FEATURE, FantasyDimensions.id(id), feature);
	}

	public static void init() {}
}
