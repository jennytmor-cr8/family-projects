package com.family.fantasydimensions.world.structure;

import com.family.fantasydimensions.block.CrystalColor;
import com.family.fantasydimensions.registry.ModBlocks;
import com.family.fantasydimensions.world.SkyRegion;
import java.util.function.Function;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** The building materials a region's structures are made of. */
record Palette(Function<RandomSource, BlockState> wall, BlockState floor, BlockState pillar, BlockState accent,
	BlockState roof, BlockState light, BlockState glass, BlockState rune) {

	private static Function<RandomSource, BlockState> one(Block b) {
		BlockState s = b.defaultBlockState();
		return r -> s;
	}

	private static Function<RandomSource, BlockState> mix(Block main, Block... others) {
		return r -> r.nextInt(3) > 0 ? main.defaultBlockState() : others[r.nextInt(others.length)].defaultBlockState();
	}

	static Palette of(SkyRegion region) {
		return switch (region) {
			case HEARTLAND, CASCADE_ISLES -> new Palette(one(ModBlocks.SUNSTONE_BRICKS), ModBlocks.VERDANT_TILES.defaultBlockState(),
				ModBlocks.SUNSTONE_PILLAR.defaultBlockState(), ModBlocks.CHISELED_SUNSTONE.defaultBlockState(),
				ModBlocks.LUMIBLOSSOM_PLANKS.defaultBlockState(), ModBlocks.LUMI_LANTERN.defaultBlockState(),
				ModBlocks.RUNE_GLASS.defaultBlockState(), ModBlocks.SUN_RUNE_BLOCK.defaultBlockState());
			case GLIMMERWOOD -> new Palette(one(ModBlocks.SKYSTONE_BRICKS), ModBlocks.GLIMMERWOOD_PLANKS.defaultBlockState(),
				ModBlocks.GLIMMERWOOD_LOG.defaultBlockState(), ModBlocks.POLISHED_SKYSTONE.defaultBlockState(),
				ModBlocks.GLIMMERWOOD_PLANKS.defaultBlockState(), ModBlocks.ARCANE_LAMP.defaultBlockState(),
				ModBlocks.RUNE_GLASS.defaultBlockState(), ModBlocks.TREE_RUNE_BLOCK.defaultBlockState());
			case CRYSTAL_ISLES -> new Palette(one(ModBlocks.POLISHED_SKYSTONE), Blocks.CALCITE.defaultBlockState(),
				ModBlocks.ARCANE_PILLAR.defaultBlockState(), ModBlocks.CRYSTAL_BLOCKS.get(CrystalColor.PURPLE).defaultBlockState(),
				ModBlocks.SKYSTONE_BRICKS.defaultBlockState(), ModBlocks.ARCANE_LAMP.defaultBlockState(),
				ModBlocks.RUNE_GLASS.defaultBlockState(), ModBlocks.STAR_RUNE_BLOCK.defaultBlockState());
			case RUINED_EXPANSE, DRAGON_PEAKS -> new Palette(mix(ModBlocks.RUINED_BRICKS, ModBlocks.MOSSY_RUINED_BRICKS,
				ModBlocks.CRACKED_RUINED_BRICKS), ModBlocks.SUNSTONE_BRICKS.defaultBlockState(), ModBlocks.SUNSTONE_PILLAR.defaultBlockState(),
				ModBlocks.CHISELED_SUNSTONE.defaultBlockState(), ModBlocks.RUINED_BRICKS.defaultBlockState(),
				ModBlocks.LUMI_LANTERN.defaultBlockState(), ModBlocks.RUNE_GLASS.defaultBlockState(), ModBlocks.KNOT_RUNE_BLOCK.defaultBlockState());
			case SHADOW_WILDS -> new Palette(mix(ModBlocks.SHADOWSTONE, ModBlocks.UMBRITE_BLOCK), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
				ModBlocks.SHADOWSTONE.defaultBlockState(), ModBlocks.EYE_RUNE_BLOCK.defaultBlockState(),
				Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.SOUL_LANTERN.defaultBlockState(),
				ModBlocks.SHADOW_RUNE_GLASS.defaultBlockState(), ModBlocks.EYE_RUNE_BLOCK.defaultBlockState());
			case FROST_ISLES -> new Palette(mix(ModBlocks.RIMESTONE, Blocks.PACKED_ICE), Blocks.PACKED_ICE.defaultBlockState(),
				ModBlocks.RIMESTONE.defaultBlockState(), ModBlocks.FROSTITE_BLOCK.defaultBlockState(), Blocks.SNOW_BLOCK.defaultBlockState(),
				ModBlocks.CRYSTAL_BLOCKS.get(CrystalColor.CYAN).defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState(),
				ModBlocks.KNOT_RUNE_BLOCK.defaultBlockState());
			case EMBER_ISLES -> new Palette(mix(ModBlocks.EMBERSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS), Blocks.POLISHED_BASALT.defaultBlockState(),
				Blocks.POLISHED_BLACKSTONE.defaultBlockState(), ModBlocks.MAGMITE_BLOCK.defaultBlockState(),
				Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState(),
				ModBlocks.RUNE_GLASS.defaultBlockState(), ModBlocks.EYE_RUNE_BLOCK.defaultBlockState());
			case STORM_SPIRES -> new Palette(one(ModBlocks.STORMSTONE), ModBlocks.POLISHED_SKYSTONE.defaultBlockState(),
				ModBlocks.ARCANE_PILLAR.defaultBlockState(), ModBlocks.STORMIUM_BLOCK.defaultBlockState(),
				ModBlocks.SKYSTONE_BRICKS.defaultBlockState(), ModBlocks.ARCANE_LAMP.defaultBlockState(),
				ModBlocks.RUNE_GLASS.defaultBlockState(), ModBlocks.SWIRL_RUNE_BLOCK.defaultBlockState());
		};
	}
}
