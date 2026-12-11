package com.family.fantasydimensions.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * A pointed spire: one block state is picked per spire from {@code body}; {@code tilt} is the maximum
 * sideways lean in blocks per 10 blocks of height; {@code hanging} spires point downwards.
 */
public record SpireConfiguration(BlockStateProvider body, IntProvider height, IntProvider radius, float tilt, boolean hanging)
		implements FeatureConfiguration {
	public static final Codec<SpireConfiguration> CODEC = RecordCodecBuilder.create(i -> i.group(
		BlockStateProvider.CODEC.fieldOf("body").forGetter(SpireConfiguration::body),
		net.minecraft.util.valueproviders.IntProviders.CODEC.fieldOf("height").forGetter(SpireConfiguration::height),
		net.minecraft.util.valueproviders.IntProviders.CODEC.fieldOf("radius").forGetter(SpireConfiguration::radius),
		Codec.FLOAT.optionalFieldOf("tilt", 0f).forGetter(SpireConfiguration::tilt),
		Codec.BOOL.optionalFieldOf("hanging", false).forGetter(SpireConfiguration::hanging)
	).apply(i, SpireConfiguration::new));
}
