package com.family.fantasydimensions.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Small decorative plants and glowing flowers of the Sky Realm. */
public class SkyPlantBlock extends VegetationBlock {
	public static final MapCodec<SkyPlantBlock> CODEC = simpleCodec(SkyPlantBlock::new);
	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 12, 13);

	public SkyPlantBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends VegetationBlock> codec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		Vec3 offset = state.getOffset(pos);
		return SHAPE.move(offset.x, offset.y, offset.z);
	}
}
