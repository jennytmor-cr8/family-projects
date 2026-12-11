package com.family.fantasydimensions.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Long glowing crystals hanging from cave ceilings (reference image 6). They stack downward:
 * every segment except the lowest uses the "body" texture, the lowest one is the pointed tip.
 */
public class HangingCrystalBlock extends Block {
	public static final MapCodec<HangingCrystalBlock> CODEC = simpleCodec(HangingCrystalBlock::new);
	public static final BooleanProperty TIP = BooleanProperty.create("tip");
	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 16, 13);

	public HangingCrystalBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(TIP, true));
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(TIP);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos above = pos.above();
		BlockState aboveState = level.getBlockState(above);
		return aboveState.is(this) || aboveState.isFaceSturdy(level, above, Direction.DOWN);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = this.defaultBlockState();
		if (!state.canSurvive(context.getLevel(), context.getClickedPos())) {
			return null;
		}
		return state.setValue(TIP, !context.getLevel().getBlockState(context.getClickedPos().below()).is(this));
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
			Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
		if (direction == Direction.UP && !state.canSurvive(level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		if (direction == Direction.DOWN) {
			return state.setValue(TIP, !neighbourState.is(this));
		}
		return state;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(TIP) && random.nextInt(4) == 0) {
			int rgb = state.getMapColor(level, pos).col;
			level.addParticle(new DustParticleOptions(rgb, 0.7f),
				pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, 0, -0.03, 0);
		}
	}
}
