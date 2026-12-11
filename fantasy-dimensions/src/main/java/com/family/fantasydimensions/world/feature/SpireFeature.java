package com.family.fantasydimensions.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** Tall pointed spires: crystal spires, ice spikes, shadow spikes, storm needles. */
public class SpireFeature extends Feature<SpireConfiguration> {
	public SpireFeature(Codec<SpireConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<SpireConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		SpireConfiguration cfg = ctx.config();
		BlockPos origin = ctx.origin();
		int dir = cfg.hanging() ? -1 : 1;
		BlockPos base = cfg.hanging() ? origin.above() : origin.below();
		if (level.getBlockState(base).isAir()) {
			return false;
		}
		BlockState state = cfg.body().getState(level, random, origin);
		int height = cfg.height().sample(random);
		int radius = Math.max(1, cfg.radius().sample(random));
		double leanX = (random.nextDouble() * 2 - 1) * cfg.tilt() / 10.0;
		double leanZ = (random.nextDouble() * 2 - 1) * cfg.tilt() / 10.0;
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		// sink the base a little so spires look rooted
		for (int h = -2; h < height; h++) {
			double t = Math.max(0, h) / (double) height;
			double r = radius * (1 - t) + 0.35;
			int cx = (int) Math.round(leanX * Math.max(0, h));
			int cz = (int) Math.round(leanZ * Math.max(0, h));
			int ir = (int) Math.ceil(r);
			for (int dx = -ir; dx <= ir; dx++) {
				for (int dz = -ir; dz <= ir; dz++) {
					if (dx * dx + dz * dz > r * r) {
						continue;
					}
					m.set(origin.getX() + cx + dx, origin.getY() + h * dir, origin.getZ() + cz + dz);
					BlockState existing = level.getBlockState(m);
					if (h < 0 ? !existing.isAir() || true : existing.isAir() || existing.canBeReplaced()) {
						if (h >= 0 || !existing.isAir()) {
							level.setBlock(m, state, 2);
						}
					}
				}
			}
		}
		return true;
	}
}
