package com.family.fantasydimensions.registry;

import com.family.fantasydimensions.FantasyDimensions;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
	private ModCreativeTabs() {}

	public static void init() {
		CreativeModeTab tab = FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.fantasydimensions.main"))
			.icon(() -> new ItemStack(ModBlocks.SKY_GATEWAY))
			.displayItems((params, output) -> {
				for (Item item : ModItems.TAB_ORDER) {
					output.accept(item);
				}
			})
			.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, FantasyDimensions.id("main"), tab);
	}
}
