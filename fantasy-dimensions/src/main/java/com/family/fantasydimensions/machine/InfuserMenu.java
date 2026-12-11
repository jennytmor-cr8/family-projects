package com.family.fantasydimensions.machine;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Arcane Infuser screen: input + catalyst on the left, crystal charge below, result on the right. */
public class InfuserMenu extends AbstractContainerMenu {
	private final Container container;
	private final ContainerData data;

	public InfuserMenu(int id, Inventory inventory) {
		this(id, inventory, new SimpleContainer(4), new SimpleContainerData(3));
	}

	public InfuserMenu(int id, Inventory inventory, Container container, ContainerData data) {
		super(ModMachines.INFUSER_MENU, id);
		checkContainerSize(container, 4);
		this.container = container;
		this.data = data;
		addSlot(new FilteredSlot(container, ArcaneInfuserBlockEntity.INPUT, 38, 26));
		addSlot(new FilteredSlot(container, ArcaneInfuserBlockEntity.CATALYST, 62, 26));
		addSlot(new FilteredSlot(container, ArcaneInfuserBlockEntity.FUEL, 50, 48));
		addSlot(new Slot(container, ArcaneInfuserBlockEntity.RESULT, 124, 35) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player player, ItemStack stack) {
				super.onTake(player, stack);
				if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
					com.family.fantasydimensions.registry.ModAdvancements.award(sp, "infuser");
				}
			}
		});
		addStandardInventorySlots(inventory, 8, 84);
		addDataSlots(data);
	}

	private static final class FilteredSlot extends Slot {
		FilteredSlot(Container c, int index, int x, int y) {
			super(c, index, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return container.canPlaceItem(getContainerSlot(), stack);
		}
	}

	public float progress() {
		int total = data.get(1);
		return total <= 0 ? 0 : (float) data.get(0) / total;
	}

	public int charge() {
		return data.get(2);
	}

	@Override
	public boolean stillValid(Player player) {
		return container.stillValid(player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (index < 4) {
			if (!moveItemStackTo(stack, 4, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else {
			boolean moved = false;
			for (int i = 0; i < 3 && !moved; i++) {
				if (slots.get(i).mayPlace(stack)) {
					moved = moveItemStackTo(stack, i, i + 1, false);
				}
			}
			if (!moved) {
				return ItemStack.EMPTY;
			}
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		if (stack.getCount() == copy.getCount()) {
			return ItemStack.EMPTY;
		}
		slot.onTake(player, stack);
		return copy;
	}
}
