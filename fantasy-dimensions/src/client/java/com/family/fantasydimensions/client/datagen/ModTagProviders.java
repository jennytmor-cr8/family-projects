package com.family.fantasydimensions.client.datagen;

import com.family.fantasydimensions.registry.BlockInfo;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;

import java.util.concurrent.CompletableFuture;

public final class ModTagProviders {
	private ModTagProviders() {}

	public static class Blocks extends FabricTagsProvider.BlockTagsProvider {
		public Blocks(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			for (BlockInfo info : BlockInfo.all()) {
				switch (info.tool) {
					case PICKAXE -> builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key(info.block));
					case AXE -> builder(BlockTags.MINEABLE_WITH_AXE).add(key(info.block));
					case SHOVEL -> builder(BlockTags.MINEABLE_WITH_SHOVEL).add(key(info.block));
					case HOE -> builder(BlockTags.MINEABLE_WITH_HOE).add(key(info.block));
					case NONE -> {}
				}
				switch (info.tier) {
					case STONE -> builder(BlockTags.NEEDS_STONE_TOOL).add(key(info.block));
					case IRON -> builder(BlockTags.NEEDS_IRON_TOOL).add(key(info.block));
					case DIAMOND -> builder(BlockTags.NEEDS_DIAMOND_TOOL).add(key(info.block));
					case NONE -> {}
				}
				for (String tag : info.tags) {
					builder(TagKey.create(Registries.BLOCK, Identifier.parse(tag))).add(key(info.block));
				}
			}
		}

		private static net.minecraft.resources.ResourceKey<Block> key(Block block) {
			return block.builtInRegistryHolder().key();
		}
	}

	public static class Items extends FabricTagsProvider.ItemTagsProvider {
		public Items(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries, Blocks blockTags) {
			super(output, registries, blockTags);
		}

		@Override
		protected void addTags(HolderLookup.Provider registries) {
			copy(BlockItemTags.LOGS.block(), BlockItemTags.LOGS.item());
			combatTags();
			copy(BlockItemTags.LOGS_THAT_BURN.block(), BlockItemTags.LOGS_THAT_BURN.item());
			copy(BlockItemTags.PLANKS.block(), BlockItemTags.PLANKS.item());
			copy(BlockItemTags.WOODEN_STAIRS.block(), BlockItemTags.WOODEN_STAIRS.item());
			copy(BlockItemTags.WOODEN_SLABS.block(), BlockItemTags.WOODEN_SLABS.item());
			copy(BlockItemTags.WOODEN_FENCES.block(), BlockItemTags.WOODEN_FENCES.item());
			copy(BlockItemTags.FENCE_GATES.block(), BlockItemTags.FENCE_GATES.item());
			copy(BlockItemTags.SAPLINGS.block(), BlockItemTags.SAPLINGS.item());
			copy(BlockItemTags.LEAVES.block(), BlockItemTags.LEAVES.item());
			copy(BlockItemTags.STAIRS.block(), BlockItemTags.STAIRS.item());
			copy(BlockItemTags.SLABS.block(), BlockItemTags.SLABS.item());
			copy(BlockItemTags.WALLS.block(), BlockItemTags.WALLS.item());
			copy(BlockItemTags.SMALL_FLOWERS.block(), BlockItemTags.SMALL_FLOWERS.item());
		}
	
		private void combatTags() {
			for (var e : com.family.fantasydimensions.combat.ModCombat.REPAIR_ITEMS.entrySet()) {
				builder(com.family.fantasydimensions.combat.ModCombat.repairTag(e.getKey()))
					.add(net.minecraft.resources.ResourceKey.create(Registries.ITEM, Identifier.parse(e.getValue())));
			}
			for (Item item : com.family.fantasydimensions.combat.ModCombat.HANDHELD) {
				weaponTag(item);
			}
			for (Item item : com.family.fantasydimensions.combat.ModCombat.LARGE) {
				weaponTag(item);
			}
			for (Item item : com.family.fantasydimensions.combat.ModCombat.SPEARS) {
				builder(ItemTags.SPEARS).add(ik(item));
			}
			for (Item item : com.family.fantasydimensions.combat.ModCombat.BOWS) {
				builder(ItemTags.BOW_ENCHANTABLE).add(ik(item));
				builder(ItemTags.DURABILITY_ENCHANTABLE).add(ik(item));
				builder(ItemTags.VANISHING_ENCHANTABLE).add(ik(item));
			}
			for (Item item : com.family.fantasydimensions.combat.ModCombat.STAFFS) {
				builder(ItemTags.DURABILITY_ENCHANTABLE).add(ik(item));
				builder(ItemTags.VANISHING_ENCHANTABLE).add(ik(item));
			}
			for (com.family.fantasydimensions.combat.ArmorSet set : com.family.fantasydimensions.combat.ArmorSet.values()) {
				set.pieces.forEach((type, item) -> {
					builder(switch (type) {
						case HELMET -> ItemTags.HEAD_ARMOR;
						case CHESTPLATE -> ItemTags.CHEST_ARMOR;
						case LEGGINGS -> ItemTags.LEG_ARMOR;
						default -> ItemTags.FOOT_ARMOR;
					}).add(ik(item));
					builder(ItemTags.TRIMMABLE_ARMOR).add(ik(item));
				});
			}
		}

		private void weaponTag(Item item) {
			String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath();
			if (id.endsWith("_axe") || id.endsWith("battleaxe")) {
				builder(ItemTags.AXES).add(ik(item));
			} else if (id.endsWith("pickaxe")) {
				builder(ItemTags.PICKAXES).add(ik(item));
			} else if (id.endsWith("hammer")) {
				builder(ItemTags.PICKAXES).add(ik(item));
				builder(ItemTags.SHARP_WEAPON_ENCHANTABLE).add(ik(item));
				builder(ItemTags.FIRE_ASPECT_ENCHANTABLE).add(ik(item));
			} else {
				builder(ItemTags.SWORDS).add(ik(item));
			}
		}

		private static net.minecraft.resources.ResourceKey<Item> ik(Item item) {
			return item.builtInRegistryHolder().key();
		}
}
}
