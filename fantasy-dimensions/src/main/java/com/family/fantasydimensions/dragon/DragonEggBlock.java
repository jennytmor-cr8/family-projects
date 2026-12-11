package com.family.fantasydimensions.dragon;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A dragon egg. Placed eggs slowly hatch when kept warm: on a Dragon Incubator (fastest), on a Dragon Nest,
 * or next to fire, lava, magma or a campfire. Cracks appear as it gets close to hatching.
 */
public class DragonEggBlock extends BaseEntityBlock {
	public static final IntegerProperty CRACKS = IntegerProperty.create("cracks", 0, 2);
	private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 14, 13);

	private final DragonElement element;

	public DragonEggBlock(DragonElement element, Properties properties) {
		super(properties);
		this.element = element;
		registerDefaultState(stateDefinition.any().setValue(CRACKS, 0));
	}

	public DragonElement element() {
		return element;
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return simpleCodec(p -> new DragonEggBlock(element, p));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CRACKS);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DragonEggBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, ModDragons.DRAGON_EGG_BE, DragonEggBlockEntity::serverTick);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
		super.setPlacedBy(level, pos, state, by, stack);
		if (level.getBlockEntity(pos) instanceof DragonEggBlockEntity egg) {
			if (by instanceof Player player) {
				egg.setOwner(player.getUUID());
			}
			egg.ensureGenes(element, level.getRandom());
		}
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DragonEggBlockEntity egg) {
			int speed = DragonEggBlockEntity.warmth(level, pos);
			Component where = Component.translatable(speed == 0 ? "message.fantasydimensions.egg_cold"
				: speed >= 4 ? "message.fantasydimensions.egg_incubator" : "message.fantasydimensions.egg_warm");
			player.sendOverlayMessage(Component.translatable("message.fantasydimensions.egg_progress",
				Math.round(egg.progress() * 100), where));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(CRACKS) > 0 && random.nextInt(4) == 0) {
			level.addParticle(element.particle(), pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 0.9,
				pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0, 0.02, 0);
		}
		if (random.nextInt(10) == 0) {
			level.addParticle(ParticleTypes.END_ROD, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(),
				pos.getZ() + random.nextDouble(), 0, 0.01, 0);
		}
	}
}
