package com.family.fantasydimensions.dragon;

import net.minecraft.world.item.ItemStack;

public final class DragonEggs {
	private DragonEggs() {
	}

	public static ItemStack eggFor(DragonGenes genes) {
		ItemStack stack = new ItemStack(ModDragons.eggItem(genes.element()));
		stack.set(ModDragons.GENES, genes);
		return stack;
	}
}
