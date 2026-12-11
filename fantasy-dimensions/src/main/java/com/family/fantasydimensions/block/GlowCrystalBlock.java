package com.family.fantasydimensions.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** A translucent glowing crystal block that gives off a soft sparkle of its own color. */
public class GlowCrystalBlock extends Block {
	public static final MapCodec<GlowCrystalBlock> CODEC = simpleCodec(GlowCrystalBlock::new);

	public GlowCrystalBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(6) == 0) {
			int rgb = state.getMapColor(level, pos).col;
			level.addParticle(new DustParticleOptions(rgb, 0.6f),
				pos.getX() + random.nextDouble(), pos.getY() + 1.05, pos.getZ() + random.nextDouble(), 0, 0.02, 0);
		}
	}
}
