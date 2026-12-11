package com.family.fantasydimensions.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The Arcane Infuser's contents and work. Slots: 0 input, 1 catalyst, 2 crystal shard (charge), 3 result.
 * Each crystal shard gives two charges; each infusion uses one charge, the input and the catalyst.
 */
public class ArcaneInfuserBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
	public static final int INPUT = 0, CATALYST = 1, FUEL = 2, RESULT = 3;
	public static final int CHARGES_PER_SHARD = 2;
	private static final int[] TOP = {INPUT, CATALYST};
	private static final int[] SIDES = {FUEL, CATALYST};
	private static final int[] BOTTOM = {RESULT};

	private NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
	private int progress;
	private int total;
	private int charge;

	final ContainerData data = new ContainerData() {
		@Override
		public int get(int i) {
			return switch (i) {
				case 0 -> progress;
				case 1 -> total;
				case 2 -> charge;
				default -> 0;
			};
		}

		@Override
		public void set(int i, int v) {
			switch (i) {
				case 0 -> progress = v;
				case 1 -> total = v;
				case 2 -> charge = v;
				default -> {
				}
			}
		}

		@Override
		public int getCount() {
			return 3;
		}
	};

	public ArcaneInfuserBlockEntity(BlockPos pos, BlockState state) {
		super(ModMachines.ARCANE_INFUSER_BE, pos, state);
	}

	public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, ArcaneInfuserBlockEntity be) {
		Infusion infusion = Infusion.find(be.items.get(INPUT), be.items.get(CATALYST));
		if (infusion != null && be.charge <= 0 && Infusion.isCrystal(be.items.get(FUEL))) {
			be.items.get(FUEL).shrink(1);
			be.charge += CHARGES_PER_SHARD;
			be.setChanged();
		}
		boolean working = infusion != null && be.charge > 0 && be.canOutput(infusion, level);
		if (working) {
			be.total = infusion.time();
			be.progress++;
			if (be.progress >= be.total) {
				ItemStack result = infusion.result().apply(be.items.get(INPUT), level);
				ItemStack out = be.items.get(RESULT);
				if (out.isEmpty()) {
					be.items.set(RESULT, result);
				} else {
					out.grow(result.getCount());
				}
				be.items.get(INPUT).shrink(1);
				be.items.get(CATALYST).shrink(1);
				be.charge--;
				be.progress = 0;
				level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1F, 1.2F);
			}
			be.setChanged();
		} else if (be.progress > 0) {
			be.progress = Math.max(0, be.progress - 2);
		}
		if (state.getValue(ArcaneInfuserBlock.LIT) != working) {
			level.setBlock(pos, state.setValue(ArcaneInfuserBlock.LIT, working), 3);
		}
	}

	private boolean canOutput(Infusion infusion, ServerLevel level) {
		ItemStack out = items.get(RESULT);
		if (out.isEmpty()) {
			return true;
		}
		// predict the result's item without side effects for stackable results only
		ItemStack preview = infusion.result().apply(items.get(INPUT).copy(), level);
		return ItemStack.isSameItemSameComponents(out, preview) && out.getCount() + preview.getCount() <= out.getMaxStackSize();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
		progress = input.getIntOr("Progress", 0);
		total = input.getIntOr("Total", 0);
		charge = input.getIntOr("Charge", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
		output.putInt("Progress", progress);
		output.putInt("Total", total);
		output.putInt("Charge", charge);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("container.fantasydimensions.arcane_infuser");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return new InfuserMenu(id, inventory, this, data);
	}

	@Override
	public int getContainerSize() {
		return 4;
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return switch (slot) {
			case INPUT -> Infusion.isInput(stack);
			case CATALYST -> Infusion.isCatalyst(stack);
			case FUEL -> Infusion.isCrystal(stack);
			default -> false;
		};
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return side == Direction.UP ? TOP : side == Direction.DOWN ? BOTTOM : SIDES;
	}

	@Override
	public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
		return canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
		return slot == RESULT;
	}
}
