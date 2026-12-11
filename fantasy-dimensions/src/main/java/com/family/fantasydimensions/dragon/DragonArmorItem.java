package com.family.fantasydimensions.dragon;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** Barding for dragons. Worn in the dragon's body slot; adds armour and is drawn over its scales. */
public class DragonArmorItem extends Item {
	private final String material;
	private final int protection;

	public DragonArmorItem(String material, int protection, Properties properties) {
		super(properties.stacksTo(1));
		this.material = material;
		this.protection = protection;
	}

	public String material() {
		return material;
	}

	public int protection() {
		return protection;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		out.accept(Component.translatable("tooltip.fantasydimensions.dragon_armor", protection).withStyle(ChatFormatting.BLUE));
	}
}
