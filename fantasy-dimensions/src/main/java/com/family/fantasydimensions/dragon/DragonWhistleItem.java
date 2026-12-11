package com.family.fantasydimensions.dragon;

import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Bond a dragon to the whistle by using it on the dragon. Then:
 * use on a chest/barrel to make the dragon gather items around it and deliver them there;
 * use in the air to call the dragon to you; sneak-use in the air to cycle its order.
 */
public class DragonWhistleItem extends Item {
	public DragonWhistleItem(Properties properties) {
		super(properties.stacksTo(1));
	}

	private static @Nullable UUID boundDragon(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) {
			return null;
		}
		return data.copyTag().read("Dragon", UUIDUtil.CODEC).orElse(null);
	}

	private static @Nullable DragonEntity find(Level level, ItemStack stack, Player player) {
		UUID id = boundDragon(stack);
		if (id == null || !(level instanceof ServerLevel server)) {
			return null;
		}
		Entity e = server.getEntity(id);
		return e instanceof DragonEntity d && d.isOwnedBy(player) ? d : null;
	}

	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
		if (target instanceof DragonEntity dragon && dragon.isOwnedBy(player)) {
			if (!player.level().isClientSide()) {
				ItemStack held = player.getItemInHand(hand);
				CompoundTag tag = new CompoundTag();
				tag.store("Dragon", UUIDUtil.CODEC, dragon.getUUID());
				tag.putString("Name", dragon.getDisplayName().getString());
				held.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
				player.sendOverlayMessage(Component.translatable("message.fantasydimensions.whistle_bound", dragon.getDisplayName()));
				player.playSound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 1F, 1.5F);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (player == null || !DragonEntity.isDeliveryTarget(level, pos)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		DragonEntity dragon = find(level, context.getItemInHand(), player);
		if (dragon == null) {
			player.sendOverlayMessage(Component.translatable("message.fantasydimensions.whistle_no_dragon"));
			return InteractionResult.FAIL;
		}
		dragon.setDeliveryPos(pos.immutable());
		dragon.setOrder(DragonOrder.GATHER);
		dragon.setHomeTo(pos, 14);
		player.sendOverlayMessage(Component.translatable("message.fantasydimensions.whistle_chest", dragon.getDisplayName()));
		player.playSound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 1F, 1.2F);
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		DragonEntity dragon = find(level, stack, player);
		if (dragon == null) {
			player.sendOverlayMessage(Component.translatable("message.fantasydimensions.whistle_no_dragon"));
			return InteractionResult.FAIL;
		}
		if (player.isSecondaryUseActive()) {
			DragonOrder next = DragonOrder.byOrdinal(dragon.order().ordinal() + 1);
			dragon.setOrder(next);
			player.sendOverlayMessage(Component.translatable("message.fantasydimensions.dragon_order", dragon.getDisplayName(),
				Component.translatable("dragon_order.fantasydimensions." + next.name().toLowerCase())));
		} else {
			dragon.setOrder(DragonOrder.FOLLOW);
			if (dragon.distanceTo(player) > 12) {
				dragon.tryToTeleportToOwner();
			}
			player.sendOverlayMessage(Component.translatable("message.fantasydimensions.whistle_called", dragon.getDisplayName()));
		}
		level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(), player.getSoundSource(), 1.5F, 2F);
		player.getCooldowns().addCooldown(stack, 20);
		return InteractionResult.SUCCESS;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		String name = data == null ? null : data.copyTag().getStringOr("Name", null);
		out.accept(name == null
			? Component.translatable("tooltip.fantasydimensions.whistle_unbound").withStyle(ChatFormatting.GRAY)
			: Component.translatable("tooltip.fantasydimensions.whistle_bound", name).withStyle(ChatFormatting.GOLD));
		out.accept(Component.translatable("tooltip.fantasydimensions.whistle_help").withStyle(ChatFormatting.DARK_GRAY));
	}
}
