package com.family.fantasydimensions.boss;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** A summoning sigil: use it on an Ancient Altar to call the boss it names. */
public class SigilItem extends Item {
	private final java.util.function.Supplier<EntityType<?>> boss;

	public SigilItem(java.util.function.Supplier<EntityType<?>> boss, Properties properties) {
		super(properties);
		this.boss = boss;
	}

	public EntityType<?> boss() {
		return boss.get();
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		out.accept(Component.translatable("tooltip.fantasydimensions.sigil", boss().getDescription()).withStyle(ChatFormatting.GOLD));
		out.accept(Component.translatable("tooltip.fantasydimensions.sigil_help").withStyle(ChatFormatting.GRAY));
	}
}
