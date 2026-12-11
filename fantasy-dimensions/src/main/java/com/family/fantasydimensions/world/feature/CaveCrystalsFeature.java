package com.family.fantasydimensions.world.feature;

import com.family.fantasydimensions.block.CrystalColor;
import com.family.fantasydimensions.block.HangingCrystalBlock;
import com.family.fantasydimensions.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Decorates the crystal caverns: long glowing crystals hang from the ceilings and crystal clusters
 * grow on the floors, in color "zones" so neighbouring crystals share a color (reference image 6).
 */
public class CaveCrystalsFeature extends Feature<NoneFeatureConfiguration> {
	public CaveCrystalsFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	private static CrystalColor zoneColor(BlockPos pos, RandomSource random) {
		int zx = Math.floorDiv(pos.getX(), 11), zy = Math.floorDiv(pos.getY(), 9), zz = Math.floorDiv(pos.getZ(), 11);
		long h = zx * 341873128712L + zy * 132897987541L + zz * 49388291L;
		h ^= h >>> 17;
		int idx = (int) Math.floorMod(h, CrystalColor.values().length);
		if (random.nextInt(7) == 0) {
			idx = random.nextInt(CrystalColor.values().length);
		}
		return CrystalColor.values()[idx];
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos origin = ctx.origin();
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		boolean placed = false;
		for (int attempt = 0; attempt < 90; attempt++) {
			int x = origin.getX() + random.nextInt(16);
			int z = origin.getZ() + random.nextInt(16);
			int y = origin.getY() + random.nextInt(48) - 24;
			m.set(x, y, z);
			if (!level.getBlockState(m).isAir()) {
				continue;
			}
			if (random.nextBoolean()) {
				// walk up to the ceiling
				int steps = 0;
				while (level.getBlockState(m.above()).isAir() && steps++ < 16) {
					m.move(Direction.UP);
				}
				BlockPos ceiling = m.above();
				if (steps >= 16 || !level.getBlockState(ceiling).isFaceSturdy(level, ceiling, Direction.DOWN)) {
					continue;
				}
				CrystalColor color = zoneColor(m, random);
				BlockState hanging = ModBlocks.HANGING_CRYSTALS.get(color).defaultBlockState();
				int length = 1 + random.nextInt(random.nextInt(4) == 0 ? 6 : 3);
				int placedLen = 0;
				for (int i = 0; i < length; i++) {
					BlockPos p = m.below(i);
					if (!level.getBlockState(p).isAir()) {
						break;
					}
					placedLen++;
				}
				for (int i = 0; i < placedLen; i++) {
					level.setBlock(m.below(i), hanging.setValue(HangingCrystalBlock.TIP, i == placedLen - 1), 2);
				}
				if (placedLen > 0 && random.nextInt(3) == 0) {
					level.setBlock(ceiling, ModBlocks.CRYSTAL_BLOCKS.get(color).defaultBlockState(), 2);
				}
				placed |= placedLen > 0;
			} else {
				int steps = 0;
				while (level.getBlockState(m.below()).isAir() && steps++ < 16) {
					m.move(Direction.DOWN);
				}
				BlockPos floor = m.below();
				if (steps >= 16 || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) {
					continue;
				}
				CrystalColor color = zoneColor(m, random);
				level.setBlock(m, ModBlocks.CRYSTAL_CLUSTERS.get(color).defaultBlockState()
					.setValue(AmethystClusterBlock.FACING, Direction.UP), 2);
				if (random.nextInt(4) == 0) {
					level.setBlock(floor, ModBlocks.CRYSTAL_BLOCKS.get(color).defaultBlockState(), 2);
				}
				placed = true;
			}
		}
		return placed;
	}
}
