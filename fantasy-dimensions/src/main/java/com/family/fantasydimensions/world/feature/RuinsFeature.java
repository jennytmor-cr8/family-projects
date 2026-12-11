package com.family.fantasydimensions.world.feature;

import com.family.fantasydimensions.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Broken pillars, toppled columns and crumbling wall fragments of the Ruined Expanse. */
public class RuinsFeature extends Feature<NoneFeatureConfiguration> {
	public RuinsFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	private static BlockState brick(RandomSource random) {
		int r = random.nextInt(10);
		if (r < 4) return ModBlocks.RUINED_BRICKS.defaultBlockState();
		if (r < 7) return ModBlocks.MOSSY_RUINED_BRICKS.defaultBlockState();
		if (r < 9) return ModBlocks.CRACKED_RUINED_BRICKS.defaultBlockState();
		return ModBlocks.SUNSTONE_BRICKS.defaultBlockState();
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos origin = ctx.origin();
		if (!level.getBlockState(origin.below()).isSolidRender()) {
			return false;
		}
		switch (random.nextInt(3)) {
			case 0 -> { // standing broken pillar
				int h = 3 + random.nextInt(6);
				for (int y = 0; y < h; y++) {
					level.setBlock(origin.above(y), ModBlocks.SUNSTONE_PILLAR.defaultBlockState(), 2);
				}
				if (random.nextBoolean()) {
					level.setBlock(origin.above(h), ModBlocks.CHISELED_SUNSTONE.defaultBlockState(), 2);
				}
			}
			case 1 -> { // toppled column lying on the grass
				Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
				int len = 3 + random.nextInt(5);
				for (int i = 0; i < len; i++) {
					BlockPos p = origin.relative(d, i);
					if (level.getBlockState(p).isAir() || level.getBlockState(p).canBeReplaced()) {
						level.setBlock(p, ModBlocks.SUNSTONE_PILLAR.defaultBlockState()
							.setValue(RotatedPillarBlock.AXIS, d.getAxis()), 2);
					}
				}
			}
			default -> { // crumbling wall fragment
				Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
				int len = 4 + random.nextInt(5);
				for (int i = 0; i < len; i++) {
					int h = Math.max(1, 4 - Math.abs(i - len / 2) - random.nextInt(2));
					for (int y = 0; y < h; y++) {
						BlockPos p = origin.relative(d, i).above(y);
						if (level.getBlockState(p).isAir() || level.getBlockState(p).canBeReplaced()) {
							level.setBlock(p, brick(random), 2);
						}
					}
					BlockPos below = origin.relative(d, i).below();
					if (level.getBlockState(below).isAir()) {
						level.setBlock(below, brick(random), 2);
					}
				}
				if (random.nextInt(3) == 0) {
					level.setBlock(origin.relative(d.getClockWise()), Blocks.MOSS_CARPET.defaultBlockState(), 2);
				}
			}
		}
		return true;
	}
}
