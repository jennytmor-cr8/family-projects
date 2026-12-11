package com.family.fantasydimensions.dragon;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class DragonEggItem extends BlockItem {
	public DragonEggItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
		DragonGenes genes = stack.get(ModDragons.GENES);
		if (genes == null) {
			out.accept(Component.translatable("tooltip.fantasydimensions.egg_unknown").withStyle(ChatFormatting.GRAY));
		} else {
			out.accept(Component.literal("★".repeat(genes.stars()) + "☆".repeat(5 - genes.stars())).withStyle(ChatFormatting.GOLD));
			out.accept(stat("vitality", genes.vitality()));
			out.accept(stat("strength", genes.strength()));
			out.accept(stat("agility", genes.agility()));
			out.accept(stat("power", genes.power()));
		}
		out.accept(Component.translatable("tooltip.fantasydimensions.egg_hint").withStyle(ChatFormatting.DARK_AQUA));
	}

	private static Component stat(String name, float value) {
		return Component.translatable("tooltip.fantasydimensions.gene." + name, Math.round(value * 100)).withStyle(ChatFormatting.GRAY);
	}
}
