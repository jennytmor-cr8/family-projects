package com.family.fantasydimensions.world;

import com.family.fantasydimensions.registry.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/**
 * The regions of the Sky Realm. Each region has its own island shapes, surface blocks and biome
 * (which in turn carries its own features, ores, creatures and structures).
 */
public enum SkyRegion {
	//            id                 cell minR maxR top  topVar thick hills cave  lake  peak
	HEARTLAND("heartland",           70,  14,  26, 112, 14,  1.2,  5,  0.15, 0.20, 0,
		() -> ModBlocks.SKY_GRASS_BLOCK.defaultBlockState(), () -> ModBlocks.SKY_DIRT.defaultBlockState(), () -> ModBlocks.SKYSTONE.defaultBlockState()),
	GLIMMERWOOD("glimmerwood",       72,  18,  30, 104, 18,  1.2,  6,  0.20, 0.10, 0,
		() -> ModBlocks.SKY_GRASS_BLOCK.defaultBlockState(), () -> ModBlocks.SKY_DIRT.defaultBlockState(), () -> ModBlocks.SKYSTONE.defaultBlockState()),
	CRYSTAL_ISLES("crystal_isles",   80,  20,  32, 118, 24,  1.6,  4,  1.00, 0.00, 10,
		() -> ModBlocks.SKY_GRASS_BLOCK.defaultBlockState(), () -> Blocks.CALCITE.defaultBlockState(), () -> ModBlocks.SKYSTONE.defaultBlockState()),
	RUINED_EXPANSE("ruined_expanse", 70,  16,  28, 100, 16,  1.1,  4,  0.30, 0.05, 0,
		() -> ModBlocks.SKY_GRASS_BLOCK.defaultBlockState(), () -> ModBlocks.SKY_DIRT.defaultBlockState(), () -> ModBlocks.SKYSTONE.defaultBlockState()),
	CASCADE_ISLES("cascade_isles",   66,  16,  28, 110, 30,  1.1,  3,  0.10, 0.85, 0,
		() -> ModBlocks.SKY_GRASS_BLOCK.defaultBlockState(), () -> ModBlocks.SKY_DIRT.defaultBlockState(), () -> ModBlocks.SKYSTONE.defaultBlockState()),
	DRAGON_PEAKS("dragon_peaks",     76,  14,  24, 118, 20,  1.4,  7,  0.25, 0.00, 46,
		() -> Blocks.STONE.defaultBlockState(), () -> ModBlocks.SKYSTONE.defaultBlockState(), () -> ModBlocks.SKYSTONE.defaultBlockState()),
	SHADOW_WILDS("shadow_wilds",     68,  16,  30, 96,  14,  1.3,  6,  0.45, 0.00, 0,
		() -> ModBlocks.DUSK_GRASS_BLOCK.defaultBlockState(), () -> ModBlocks.SHADOW_SOIL.defaultBlockState(), () -> ModBlocks.SHADOWSTONE.defaultBlockState()),
	FROST_ISLES("frost_isles",       70,  16,  28, 112, 18,  1.2,  6,  0.25, 0.15, 14,
		() -> Blocks.SNOW_BLOCK.defaultBlockState(), () -> Blocks.PACKED_ICE.defaultBlockState(), () -> ModBlocks.RIMESTONE.defaultBlockState()),
	EMBER_ISLES("ember_isles",       70,  16,  28, 98,  14,  1.3,  5,  0.35, 0.00, 18,
		() -> Blocks.BASALT.defaultBlockState(), () -> ModBlocks.EMBERSTONE.defaultBlockState(), () -> ModBlocks.EMBERSTONE.defaultBlockState()),
	STORM_SPIRES("storm_spires",     74,  12,  22, 130, 26,  1.6,  6,  0.20, 0.00, 60,
		() -> ModBlocks.STORMSTONE.defaultBlockState(), () -> Blocks.GRAVEL.defaultBlockState(), () -> ModBlocks.STORMSTONE.defaultBlockState());

	/** Regions that can appear around the central island (everything but the Heartland itself). */
	public static final SkyRegion[] OUTER = {
		GLIMMERWOOD, CRYSTAL_ISLES, RUINED_EXPANSE, CASCADE_ISLES, DRAGON_PEAKS,
		SHADOW_WILDS, FROST_ISLES, EMBER_ISLES, STORM_SPIRES
	};

	public final String id;
	public final int cellSize, minRadius, maxRadius, baseTop, topVariation;
	public final double thickness;
	public final int hills;
	public final double caveChance, lakeChance;
	public final int peak;
	private final Supplier<BlockState> top, under, stone;

	SkyRegion(String id, int cellSize, int minRadius, int maxRadius, int baseTop, int topVariation, double thickness,
			int hills, double caveChance, double lakeChance, int peak,
			Supplier<BlockState> top, Supplier<BlockState> under, Supplier<BlockState> stone) {
		this.id = id;
		this.cellSize = cellSize;
		this.minRadius = minRadius;
		this.maxRadius = maxRadius;
		this.baseTop = baseTop;
		this.topVariation = topVariation;
		this.thickness = thickness;
		this.hills = hills;
		this.caveChance = caveChance;
		this.lakeChance = lakeChance;
		this.peak = peak;
		this.top = top;
		this.under = under;
		this.stone = stone;
	}

	public BlockState top() { return top.get(); }
	public BlockState under() { return under.get(); }
	public BlockState stone() { return stone.get(); }
}
