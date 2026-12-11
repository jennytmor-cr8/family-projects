package com.family.fantasydimensions.block;

import com.family.fantasydimensions.registry.ModSounds;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * A carved rune that wakes up when touched or powered: it blazes with light, chimes, gives off sparks, and the glow
 * ripples on through every rune block touching it. It falls asleep again a few seconds later (or when unpowered).
 */
public class RuneBlock extends Block {
	public static final MapCodec<RuneBlock> CODEC = simpleCodec(RuneBlock::new);
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final int AWAKE_TICKS = 80;
	private static final int RIPPLE_DELAY = 3;

	public RuneBlock(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(LIT, false));
	}

	@Override
	public MapCodec<RuneBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level instanceof ServerLevel server && !state.getValue(LIT)) {
			awaken(server, pos, state, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation,
			boolean movedByPiston) {
		if (level instanceof ServerLevel server && !state.getValue(LIT) && level.hasNeighborSignal(pos)) {
			awaken(server, pos, state, 1.0F);
		}
	}

	private void awaken(ServerLevel level, BlockPos pos, BlockState state, float pitch) {
		level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
		level.scheduleTick(pos, this, AWAKE_TICKS);
		level.playSound(null, pos, ModSounds.STAFF_SHIELD, SoundSource.BLOCKS, 0.5F, pitch + level.getRandom().nextFloat() * 0.2F);
		level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.4, 0.4, 0.4, 0.02);
		for (Direction d : Direction.values()) {
			BlockPos next = pos.relative(d);
			BlockState n = level.getBlockState(next);
			if (n.getBlock() instanceof RuneBlock && !n.getValue(LIT)) {
				level.scheduleTick(next, n.getBlock(), RIPPLE_DELAY);
			}
		}
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) {
			awaken(level, pos, state, 1.2F); // reached by a ripple
		} else if (level.hasNeighborSignal(pos)) {
			level.scheduleTick(pos, this, AWAKE_TICKS); // stays awake while powered
		} else {
			level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(LIT) && random.nextInt(2) == 0) {
			Direction d = Direction.getRandom(random);
			double x = pos.getX() + 0.5 + d.getStepX() * 0.55 + (random.nextDouble() - 0.5) * (d.getStepX() == 0 ? 0.9 : 0);
			double y = pos.getY() + 0.5 + d.getStepY() * 0.55 + (random.nextDouble() - 0.5) * (d.getStepY() == 0 ? 0.9 : 0);
			double z = pos.getZ() + 0.5 + d.getStepZ() * 0.55 + (random.nextDouble() - 0.5) * (d.getStepZ() == 0 ? 0.9 : 0);
			level.addParticle(ParticleTypes.ENCHANT, x, y, z, d.getStepX() * 0.3, 0.2, d.getStepZ() * 0.3);
		}
	}
}
