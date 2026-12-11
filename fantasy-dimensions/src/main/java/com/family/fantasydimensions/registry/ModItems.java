package com.family.fantasydimensions.registry;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.block.CrystalColor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class ModItems {
	private ModItems() {}

	/** English names for the language file, collected at registration. */
	public static final Map<Item, String> NAMES = new LinkedHashMap<>();
	/** Items whose model is a plain flat sprite (datagen). */
	public static final List<Item> FLAT = new ArrayList<>();
	/** Items held like tools (datagen). */
	public static final List<Item> HANDHELD = new ArrayList<>();
	/** Ordered list for the creative tab. */
	public static final List<Item> TAB_ORDER = new ArrayList<>();

	// ------------------------------------------------------------------ materials
	public static final Item RAW_MOONSILVER = material("raw_moonsilver", "Raw Moonsilver", Rarity.COMMON);
	public static final Item MOONSILVER_INGOT = material("moonsilver_ingot", "Moonsilver Ingot", Rarity.COMMON);
	public static final Item MOONSILVER_NUGGET = material("moonsilver_nugget", "Moonsilver Nugget", Rarity.COMMON);
	public static final Item AQUAMARINE_SHARD = material("aquamarine_shard", "Aquamarine Shard", Rarity.COMMON);
	public static final Item POLISHED_AQUAMARINE = material("polished_aquamarine", "Polished Aquamarine", Rarity.UNCOMMON);
	public static final Item FROST_SHARD = material("frost_shard", "Frost Shard", Rarity.COMMON);
	public static final Item FROSTITE_INGOT = material("frostite_ingot", "Frostite Ingot", Rarity.UNCOMMON);
	public static final Item MAGMITE_CHUNK = material("magmite_chunk", "Magmite Chunk", Rarity.COMMON);
	public static final Item MAGMITE_INGOT = material("magmite_ingot", "Magmite Ingot", Rarity.UNCOMMON);
	public static final Item RAW_STORMIUM = material("raw_stormium", "Raw Stormium", Rarity.COMMON);
	public static final Item CHARGED_STORMIUM = material("charged_stormium", "Charged Stormium", Rarity.UNCOMMON);
	public static final Item UMBRITE_SHARD = material("umbrite_shard", "Umbrite Shard", Rarity.UNCOMMON);
	public static final Item UMBRITE_INGOT = material("umbrite_ingot", "Umbrite Ingot", Rarity.RARE);
	public static final Item CELESTIUM_FRAGMENT = material("celestium_fragment", "Celestium Fragment", Rarity.RARE);
	public static final Item CELESTIUM_INGOT = material("celestium_ingot", "Celestium Ingot", Rarity.EPIC);
	public static final Item DRAGONSTEEL_INGOT = material("dragonsteel_ingot", "Dragonsteel Ingot", Rarity.EPIC);

	public static final Map<CrystalColor, Item> CRYSTAL_SHARDS = new EnumMap<>(CrystalColor.class);

	static {
		for (CrystalColor c : CrystalColor.values()) {
			CRYSTAL_SHARDS.put(c, material(c.id() + "_crystal_shard", c.displayName() + " Crystal Shard", Rarity.COMMON));
		}
	}

	// ------------------------------------------------------------------ helpers

	public static Item register(String id, String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FantasyDimensions.id(id));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
		NAMES.put(item, name);
		TAB_ORDER.add(item);
		return item;
	}

	private static Item material(String id, String name, Rarity rarity) {
		Item item = register(id, name, Item::new, new Item.Properties().rarity(rarity));
		FLAT.add(item);
		return item;
	}

	private static void registerBlockItems() {
		for (BlockInfo info : BlockInfo.all()) {
			if (!info.hasItem) {
				continue;
			}
			ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FantasyDimensions.id(info.id));
			Item item = Registry.register(BuiltInRegistries.ITEM, key,
				new BlockItem(info.block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
			TAB_ORDER.add(item);
		}
	}

	public static void init() {
		registerBlockItems();
	}
}
