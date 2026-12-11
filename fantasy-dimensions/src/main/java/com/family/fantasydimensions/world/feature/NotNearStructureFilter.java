package com.family.fantasydimensions.world.feature;

import com.family.fantasydimensions.world.SkyRealmChunkGenerator;
import com.family.fantasydimensions.world.structure.SkyStructures;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/** Keeps trees and plants off the footprints of Sky Realm structures. */
public class NotNearStructureFilter extends PlacementFilter {
	public static final NotNearStructureFilter INSTANCE = new NotNearStructureFilter();
	public static final MapCodec<NotNearStructureFilter> CODEC = MapCodec.unit(() -> INSTANCE);
	public static final PlacementModifierType<NotNearStructureFilter> TYPE = Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE,
		com.family.fantasydimensions.FantasyDimensions.id("not_near_structure"), () -> CODEC);

	@Override
	protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos origin) {
		if (context.generator() instanceof SkyRealmChunkGenerator sky) {
			return !SkyStructures.occupied(sky.layout(), origin.getX(), origin.getZ());
		}
		return true;
	}

	@Override
	public PlacementModifierType<?> type() {
		return TYPE;
	}

	public static void init() {
		// class load registers the type
	}
}
