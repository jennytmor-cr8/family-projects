package com.family.fantasydimensions.world;

import com.family.fantasydimensions.FantasyDimensions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

public final class ModTreeGrowers {
	private ModTreeGrowers() {}

	public static final ResourceKey<ConfiguredFeature<?, ?>> LUMIBLOSSOM_TREE = key("lumiblossom_tree");
	public static final ResourceKey<ConfiguredFeature<?, ?>> GLIMMERWOOD_TREE = key("glimmerwood_tree");

	public static final TreeGrower LUMIBLOSSOM = new TreeGrower("fantasydimensions_lumiblossom",
		Optional.empty(), Optional.of(LUMIBLOSSOM_TREE), Optional.empty());
	public static final TreeGrower GLIMMERWOOD = new TreeGrower("fantasydimensions_glimmerwood",
		Optional.empty(), Optional.of(GLIMMERWOOD_TREE), Optional.empty());

	private static ResourceKey<ConfiguredFeature<?, ?>> key(String id) {
		return ResourceKey.create(Registries.CONFIGURED_FEATURE, FantasyDimensions.id(id));
	}
}
