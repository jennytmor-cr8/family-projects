package com.family.fantasydimensions.dragon;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The dragon screen: equipment (saddle + armour), the dragon's item bag, and order buttons
 * (sent through the vanilla menu-button packet; ids are {@link #BUTTON_ORDER_BASE} + order ordinal).
 */
public class DragonMenu extends AbstractContainerMenu {
	public static final int BUTTON_ORDER_BASE = 0;
	public static final int BUTTON_ABILITY = 20;
	public static final int BUTTON_CLEAR_CHEST = 21;
	private static final Identifier SADDLE_SPRITE = Identifier.withDefaultNamespace("container/slot/saddle");
	private static final Identifier ARMOR_SPRITE = Identifier.withDefaultNamespace("container/slot/horse_armor");

	private final @Nullable DragonEntity dragon;
	private final int dragonId;

	public DragonMenu(int containerId, Inventory inventory, Integer entityId) {
		this(containerId, inventory, inventory.player.level().getEntity(entityId) instanceof DragonEntity d ? d : null, entityId);
	}

	private DragonMenu(int containerId, Inventory inventory, @Nullable DragonEntity dragon, int entityId) {
		super(ModDragons.DRAGON_MENU, containerId);
		this.dragon = dragon;
		this.dragonId = entityId;
		Container bag = dragon != null ? dragon.bag() : new SimpleContainer(DragonEntity.BAG_SIZE);
		if (dragon != null) {
			addSlot(new ArmorSlot(dragon.createEquipmentSlotContainer(EquipmentSlot.SADDLE), dragon, EquipmentSlot.SADDLE, 0, 98, 18, SADDLE_SPRITE));
			addSlot(new ArmorSlot(dragon.createEquipmentSlotContainer(EquipmentSlot.BODY), dragon, EquipmentSlot.BODY, 0, 98, 36, ARMOR_SPRITE));
		} else {
			addSlot(new Slot(new SimpleContainer(1), 0, 98, 18));
			addSlot(new Slot(new SimpleContainer(1), 0, 98, 36));
		}
		for (int y = 0; y < 3; y++) {
			for (int x = 0; x < 6; x++) {
				addSlot(new Slot(bag, x + y * 6, 128 + x * 18, 18 + y * 18));
			}
		}
		addStandardInventorySlots(inventory, 44, 158);
	}

	public static void open(ServerPlayer player, DragonEntity dragon) {
		player.openMenu(new ExtendedMenuProvider<Integer>() {
			@Override
			public Integer getScreenOpeningData(ServerPlayer p) {
				return dragon.getId();
			}

			@Override
			public Component getDisplayName() {
				return dragon.getDisplayName();
			}

			@Override
			public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
				return new DragonMenu(id, inv, dragon, dragon.getId());
			}
		});
	}

	public @Nullable DragonEntity dragon() {
		return dragon;
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (dragon == null || !dragon.isOwnedBy(player)) {
			return false;
		}
		if (id >= BUTTON_ORDER_BASE && id < BUTTON_ORDER_BASE + DragonOrder.values().length) {
			dragon.setOrder(DragonOrder.byOrdinal(id - BUTTON_ORDER_BASE));
			return true;
		}
		if (id == BUTTON_ABILITY) {
			return dragon.useAbility();
		}
		if (id == BUTTON_CLEAR_CHEST) {
			dragon.setDeliveryPos(null);
			return true;
		}
		return false;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		int dragonSlots = 2 + DragonEntity.BAG_SIZE;
		if (index < dragonSlots) {
			if (!moveItemStackTo(stack, dragonSlots, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else {
			boolean moved = false;
			for (int i = 0; i < 2 && !moved; i++) {
				if (slots.get(i).mayPlace(stack) && !slots.get(i).hasItem()) {
					moved = moveItemStackTo(stack, i, i + 1, false);
				}
			}
			if (!moved && !moveItemStackTo(stack, 2, dragonSlots, false)) {
				return ItemStack.EMPTY;
			}
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return copy;
	}

	@Override
	public boolean stillValid(Player player) {
		Entity e = player.level().getEntity(dragonId);
		return e instanceof DragonEntity d && d.isAlive() && d.isOwnedBy(player) && player.distanceTo(d) < 12;
	}
}
