package com.family.fantasydimensions.client.datagen;

import com.family.fantasydimensions.block.CrystalColor;
import com.family.fantasydimensions.registry.BlockInfo;
import com.family.fantasydimensions.registry.ModBlocks;
import com.family.fantasydimensions.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModBlockLootProvider extends FabricBlockLootSubProvider {
	public ModBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		HolderLookup.RegistryLookup<net.minecraft.world.item.enchantment.Enchantment> enchantments =
			this.registries.lookupOrThrow(Registries.ENCHANTMENT);
		Map<Block, Item> ores = Map.of(
			ModBlocks.MOONSILVER_ORE, ModItems.RAW_MOONSILVER,
			ModBlocks.AQUAMARINE_ORE, ModItems.AQUAMARINE_SHARD,
			ModBlocks.FROSTITE_ORE, ModItems.FROST_SHARD,
			ModBlocks.MAGMITE_ORE, ModItems.MAGMITE_CHUNK,
			ModBlocks.STORMIUM_ORE, ModItems.RAW_STORMIUM,
			ModBlocks.UMBRITE_ORE, ModItems.UMBRITE_SHARD,
			ModBlocks.CELESTIUM_ORE, ModItems.CELESTIUM_FRAGMENT);

		for (BlockInfo info : BlockInfo.all()) {
			Block b = info.block;
			switch (info.drop) {
				case SELF -> dropSelf(b);
				case SLAB -> add(b, createSlabItemTable(b));
				case SILK_ONLY -> dropWhenSilkTouch(b);
				case LEAVES -> add(b, createLeavesDrops(b, info.leavesSapling.get(), 0.05f, 0.0625f, 0.083333336f, 0.1f));
				case ITEM, ITEM_FORTUNE -> add(b, createOreDrop(b, info.dropItem.get()));
				case NONE -> {}
				case CUSTOM -> {
					if (ores.containsKey(b)) {
						add(b, createOreDrop(b, ores.get(b)));
					} else if (b instanceof com.family.fantasydimensions.dragon.DragonEggBlock) {
						// eggs keep their genes when picked back up
						add(b, LootTable.lootTable().withPool(applyExplosionCondition(b, net.minecraft.world.level.storage.loot.LootPool.lootPool()
							.setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1))
							.add(LootItem.lootTableItem(b).apply(net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction
								.copyComponentsFromBlockEntity(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY)
								.include(com.family.fantasydimensions.dragon.ModDragons.GENES))))));
					}
				}
			}
		}
		// Skystone breaks into cobbled skystone, like stone.
		add(ModBlocks.SKYSTONE, createSingleItemTableWithSilkTouch(ModBlocks.SKYSTONE, ModBlocks.COBBLED_SKYSTONE));
		add(ModBlocks.SKY_GRASS_BLOCK, createSingleItemTableWithSilkTouch(ModBlocks.SKY_GRASS_BLOCK, ModBlocks.SKY_DIRT));
		add(ModBlocks.DUSK_GRASS_BLOCK, createSingleItemTableWithSilkTouch(ModBlocks.DUSK_GRASS_BLOCK, ModBlocks.SHADOW_SOIL));

		for (CrystalColor c : CrystalColor.values()) {
			Item shard = ModItems.CRYSTAL_SHARDS.get(c);
			Block cluster = ModBlocks.CRYSTAL_CLUSTERS.get(c);
			add(cluster, createSilkTouchDispatchTable(cluster, LootItem.lootTableItem(shard)
				.apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4)))
				.apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))));
			Block hanging = ModBlocks.HANGING_CRYSTALS.get(c);
			add(hanging, createSilkTouchDispatchTable(hanging, LootItem.lootTableItem(shard)
				.apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))));
		}
	}
}
