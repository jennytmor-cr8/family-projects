package com.family.fantasydimensions.combat;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** An armor piece that belongs to a set; the tooltip explains the full-set bonus. */
public class SetArmorItem extends Item {
	private final ArmorSet set;

	public SetArmorItem(ArmorSet set, Properties properties) {
		super(properties);
		this.set = set;
	}

	public ArmorSet set() {
		return set;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		out.accept(Component.translatable("tooltip.fantasydimensions.set_bonus").withStyle(ChatFormatting.GOLD));
		out.accept(Component.translatable("set_bonus.fantasydimensions." + set.id()).withStyle(ChatFormatting.YELLOW));
	}
}
