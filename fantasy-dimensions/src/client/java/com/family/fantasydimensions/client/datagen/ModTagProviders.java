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
	}
}
