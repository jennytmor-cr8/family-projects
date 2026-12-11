package com.family.fantasydimensions.block;

import com.family.fantasydimensions.world.RealmTravel;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Right-click to travel to the Sky Realm. Used inside the Realm, it takes you back to where you came from.
 */
public class SkyGatewayBlock extends Block {
	public static final MapCodec<SkyGatewayBlock> CODEC = simpleCodec(SkyGatewayBlock::new);
	private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

	public SkyGatewayBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends Block> codec() {
		return CODEC;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (player instanceof ServerPlayer serverPlayer && !player.isPassenger()) {
			RealmTravel.useGateway(serverPlayer, pos);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		for (int i = 0; i < 3; i++) {
			double a = random.nextDouble() * Math.PI * 2;
			level.addParticle(ParticleTypes.PORTAL, pos.getX() + 0.5 + Math.cos(a) * 0.6, pos.getY() + 0.9,
				pos.getZ() + 0.5 + Math.sin(a) * 0.6, -Math.cos(a) * 0.3, 0.3, -Math.sin(a) * 0.3);
		}
		if (random.nextInt(3) == 0) {
			level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0, 0.05, 0);
		}
	}
}
