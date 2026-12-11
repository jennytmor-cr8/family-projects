package com.family.fantasydimensions.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the floating islands of the Sky Realm from {@link SkyRealmLayout}.
 * Terrain is built column by column: stone body, region surface, lakes, waterfalls and caves.
 */
public class SkyRealmChunkGenerator extends ChunkGenerator {
	public static final MapCodec<SkyRealmChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)
	).apply(i, i.stable(SkyRealmChunkGenerator::new)));

	public static final int MIN_Y = 0;
	public static final int HEIGHT = 320;

	private volatile SkyRealmLayout layout = new SkyRealmLayout(0);

	public SkyRealmChunkGenerator(BiomeSource biomeSource) {
		super(biomeSource);
	}

	@Override
	protected MapCodec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	public SkyRealmLayout layout() {
		return layout;
	}

	@Override
	public ChunkGeneratorStructureState createState(HolderLookup<StructureSet> structureSets, RandomState randomState, long levelSeed) {
		// The world seed only reaches the generator here, so this is where the layout is created.
		this.layout = new SkyRealmLayout(levelSeed);
		if (this.biomeSource instanceof SkyRealmBiomeSource sky) {
			sky.setLayout(this.layout);
		}
		return super.createState(structureSets, randomState, levelSeed);
	}

	@Override
	public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunk) {
		ChunkPos pos = chunk.getPos();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		Heightmap oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
		Heightmap worldSurface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
		BlockState water = Blocks.WATER.defaultBlockState();
		int minY = chunk.getMinY();
		int maxY = chunk.getMaxY();

		for (int lx = 0; lx < 16; lx++) {
			for (int lz = 0; lz < 16; lz++) {
				int x = pos.getMinBlockX() + lx;
				int z = pos.getMinBlockZ() + lz;
				SkyRealmLayout.Column col = layout.column(x, z);
				if (col.hasTerrain()) {
					SkyRegion region = col.region;
					BlockState stone = region.stone();
					BlockState under = region.under();
					BlockState top = region.top();
					boolean underwater = col.water != SkyRealmLayout.NO_TERRAIN;
					if (underwater) {
						top = region == SkyRegion.FROST_ISLES ? Blocks.GRAVEL.defaultBlockState() : Blocks.SAND.defaultBlockState();
						under = Blocks.CLAY.defaultBlockState();
					}
					if (col.arena) {
						top = arenaFloor(region);
						under = stone;
					}
					int yTop = Math.min(col.top, maxY);
					for (int y = Math.max(col.bottom, minY); y <= yTop; y++) {
						BlockState state;
						int depth = col.top - y;
						if (depth == 0) {
							state = top;
						} else if (depth <= 3) {
							state = under;
						} else {
							state = stone;
						}
						if (depth > 3 && layout.isCave(col, x, y, z)) {
							continue;
						}
						m.set(lx, y, lz);
						chunk.setBlockState(m, state);
						oceanFloor.update(lx, y, lz, state);
						worldSurface.update(lx, y, lz, state);
					}
					if (underwater) {
						for (int y = col.top + 1; y <= Math.min(col.water, maxY); y++) {
							m.set(lx, y, lz);
							chunk.setBlockState(m, water);
							worldSurface.update(lx, y, lz, water);
						}
						// Water touching the open sky at an island rim must flow: that is a waterfall.
						if (col.edge > 0.8) {
							m.set(lx, col.water, lz);
							chunk.markPosForPostProcessing(m.immutable().offset(pos.getMinBlockX(), 0, pos.getMinBlockZ()));
						}
					}
				}
				if (col.hiddenTop != SkyRealmLayout.NO_TERRAIN) {
					for (int y = col.hiddenBottom; y <= Math.min(col.hiddenTop, maxY); y++) {
						int depth = col.hiddenTop - y;
						BlockState state = depth == 0 ? SkyRegion.HEARTLAND.top()
							: depth <= 2 ? SkyRegion.HEARTLAND.under() : SkyRegion.HEARTLAND.stone();
						m.set(lx, y, lz);
						chunk.setBlockState(m, state);
						oceanFloor.update(lx, y, lz, state);
						worldSurface.update(lx, y, lz, state);
					}
				}
			}
		}
		return CompletableFuture.completedFuture(chunk);
	}

	private static BlockState arenaFloor(SkyRegion region) {
		return switch (region) {
			case FROST_ISLES -> Blocks.PACKED_ICE.defaultBlockState();
			case EMBER_ISLES -> Blocks.POLISHED_BLACKSTONE.defaultBlockState();
			case SHADOW_WILDS -> com.family.fantasydimensions.registry.ModBlocks.SHADOWSTONE.defaultBlockState();
			case STORM_SPIRES -> com.family.fantasydimensions.registry.ModBlocks.STORMSTONE.defaultBlockState();
			case CRYSTAL_ISLES -> Blocks.CALCITE.defaultBlockState();
			default -> com.family.fantasydimensions.registry.ModBlocks.POLISHED_SKYSTONE.defaultBlockState();
		};
	}

	@Override
	public void applyBiomeDecoration(net.minecraft.world.level.WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
		super.applyBiomeDecoration(level, chunk, structureManager);
		try {
			com.family.fantasydimensions.world.structure.SkyStructures.decorate(level, chunk, layout);
		} catch (RuntimeException e) {
			// A broken structure must never stop the chunk (and the world) from loading.
			com.family.fantasydimensions.FantasyDimensions.LOGGER.error("Sky Realm structure failed in chunk {}", chunk.getPos(), e);
		}
	}

	@Override
	public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState randomState, ChunkAccess chunk) {
		// Surfaces are placed directly in fillFromNoise.
	}

	@Override
	public void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager,
			StructureManager structureManager, ChunkAccess chunk) {
		// Caves are carved by the layout in fillFromNoise.
	}

	@Override
	public void spawnOriginalMobs(WorldGenRegion region) {
		ChunkPos center = region.getCenter();
		Holder<Biome> biome = region.getBiome(center.getWorldPosition().atY(region.getMaxY()));
		WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
		random.setDecorationSeed(region.getSeed(), center.getMinBlockX(), center.getMinBlockZ());
		NaturalSpawner.spawnMobsForChunkGeneration(region, biome, center, random);
	}

	@Override
	public int getGenDepth() {
		return HEIGHT;
	}

	@Override
	public int getSeaLevel() {
		return MIN_Y - 1;
	}

	@Override
	public int getMinY() {
		return MIN_Y;
	}

	@Override
	public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor heightAccessor, RandomState randomState) {
		SkyRealmLayout.Column col = layout.column(x, z);
		if (col.hiddenTop != SkyRealmLayout.NO_TERRAIN) {
			return col.hiddenTop + 1;
		}
		if (!col.hasTerrain()) {
			return heightAccessor.getMinY();
		}
		int surface = col.top;
		if (col.water != SkyRealmLayout.NO_TERRAIN && !type.isOpaque().test(Blocks.WATER.defaultBlockState())) {
			surface = col.top;
		} else if (col.water != SkyRealmLayout.NO_TERRAIN) {
			surface = col.water;
		}
		return surface + 1;
	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) {
		SkyRealmLayout.Column col = layout.column(x, z);
		int minY = heightAccessor.getMinY();
		BlockState[] states = new BlockState[heightAccessor.getHeight()];
		for (int i = 0; i < states.length; i++) {
			int y = minY + i;
			BlockState s = Blocks.AIR.defaultBlockState();
			if (col.hasTerrain() && y >= col.bottom && y <= col.top) {
				s = col.region.stone();
			} else if (col.water != SkyRealmLayout.NO_TERRAIN && y > col.top && y <= col.water) {
				s = Blocks.WATER.defaultBlockState();
			} else if (col.hiddenTop != SkyRealmLayout.NO_TERRAIN && y >= col.hiddenBottom && y <= col.hiddenTop) {
				s = SkyRegion.HEARTLAND.stone();
			}
			states[i] = s;
		}
		return new NoiseColumn(minY, states);
	}

	@Override
	public void addDebugScreenInfo(List<String> result, RandomState randomState, BlockPos feetPos) {
		SkyRealmLayout.Column col = layout.column(feetPos.getX(), feetPos.getZ());
		result.add("Sky Realm region: " + col.region.id + (col.arena ? " (boss arena)" : ""));
	}
}
