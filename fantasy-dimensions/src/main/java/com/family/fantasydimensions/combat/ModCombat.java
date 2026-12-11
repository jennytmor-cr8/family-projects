package com.family.fantasydimensions.combat;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.registry.ModItems;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.equipment.ArmorType;

/** Registers everything for weapons, armor and magic. */
public final class ModCombat {
	private ModCombat() {
	}

	// ------------------------------------------------------------------ entities
	public static final EntityType<SpellBoltEntity> SPELL_BOLT = entity("spell_bolt",
		EntityType.Builder.<SpellBoltEntity>of(SpellBoltEntity::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(2)
			.noLootTable());
	public static final EntityType<SpiritMinionEntity> SPIRIT_MINION = entity("spirit_minion",
		EntityType.Builder.<SpiritMinionEntity>of(SpiritMinionEntity::new, MobCategory.MISC).sized(0.6F, 0.7F).clientTrackingRange(8)
			.fireImmune().noLootTable());

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> entity(String id, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FantasyDimensions.id(id));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	// ------------------------------------------------------------------ materials
	public static final Item DRAGON_SCALE = ModItems.register("dragon_scale", "Dragon Scale", Item::new, new Item.Properties().rarity(Rarity.RARE));

	static {
		ModItems.FLAT.add(DRAGON_SCALE);
	}

	public static TagKey<Item> repairTag(String name) {
		return TagKey.create(Registries.ITEM, FantasyDimensions.id(name + "_repair"));
	}

	public static final ToolMaterial MOONSILVER = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 420, 6.5F, 2.0F, 18, repairTag("moonsilver"));
	public static final ToolMaterial AQUAMARINE = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 520, 7.0F, 2.5F, 16, repairTag("aquamarine"));
	public static final ToolMaterial FROSTITE = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 900, 7.5F, 3.0F, 12, repairTag("frostite"));
	public static final ToolMaterial MAGMITE = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 900, 7.5F, 3.0F, 12, repairTag("magmite"));
	public static final ToolMaterial STORMIUM = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1100, 8.0F, 3.0F, 12, repairTag("stormium"));
	public static final ToolMaterial UMBRITE = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1400, 8.5F, 3.5F, 14, repairTag("umbrite"));
	public static final ToolMaterial DRAGONSTEEL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2400, 9.0F, 4.0F, 15, repairTag("dragonsteel"));
	public static final ToolMaterial CELESTIUM = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2800, 10.0F, 4.5F, 22, repairTag("celestium"));

	/** Repair tag name → item id that repairs it (datagen writes the tag files). */
	public static final Map<String, String> REPAIR_ITEMS = new LinkedHashMap<>();

	static {
		REPAIR_ITEMS.put("moonsilver", "fantasydimensions:moonsilver_ingot");
		REPAIR_ITEMS.put("aquamarine", "fantasydimensions:polished_aquamarine");
		REPAIR_ITEMS.put("frostite", "fantasydimensions:frostite_ingot");
		REPAIR_ITEMS.put("magmite", "fantasydimensions:magmite_ingot");
		REPAIR_ITEMS.put("stormium", "fantasydimensions:charged_stormium");
		REPAIR_ITEMS.put("umbrite", "fantasydimensions:umbrite_ingot");
		REPAIR_ITEMS.put("dragonsteel", "fantasydimensions:dragonsteel_ingot");
		REPAIR_ITEMS.put("celestium", "fantasydimensions:celestium_ingot");
		REPAIR_ITEMS.put("infernal_knight", "fantasydimensions:magmite_ingot");
		REPAIR_ITEMS.put("frost_knight", "fantasydimensions:frostite_ingot");
		REPAIR_ITEMS.put("void_knight", "fantasydimensions:umbrite_ingot");
		REPAIR_ITEMS.put("dragonscale", "fantasydimensions:dragon_scale");
		REPAIR_ITEMS.put("glimmerwood", "fantasydimensions:glimmerwood_planks");
		REPAIR_ITEMS.put("staff", "fantasydimensions:moonsilver_nugget");
	}

	// ------------------------------------------------------------------ item lists for datagen
	/** Normal-size handheld weapons. */
	public static final List<Item> HANDHELD = new ArrayList<>();
	/** Large weapons drawn with a 32×32 sprite and a bigger in-hand model. */
	public static final List<Item> LARGE = new ArrayList<>();
	public static final List<Item> STAFFS = new ArrayList<>();
	public static final List<Item> BOWS = new ArrayList<>();
	public static final List<Item> ARMOR = new ArrayList<>();
	public static final List<Item> SPEARS = new ArrayList<>();

	private static Item item(String id, String name, Function<Item.Properties, Item> f, Item.Properties p, List<Item> list) {
		Item item = ModItems.register(id, name, f, p);
		list.add(item);
		return item;
	}

	private static Item named(String id, String name, WeaponAbility ability, float power, Item.Properties props, boolean large) {
		return item(id, name, p -> new AbilityWeaponItem(ability, power, p), props, large ? LARGE : HANDHELD);
	}

	private static Item.Properties sword(ToolMaterial m, float dmg, float speed, Rarity r) {
		return new Item.Properties().sword(m, dmg, speed).rarity(r);
	}

	// ------------------------------------------------------------------ basic moonsilver weapons
	public static final Item MOONSILVER_SWORD = item("moonsilver_sword", "Moonsilver Sword", Item::new,
		new Item.Properties().sword(MOONSILVER, 3F, -2.4F), HANDHELD);
	public static final Item MOONSILVER_AXE = item("moonsilver_axe", "Moonsilver Axe", Item::new,
		new Item.Properties().axe(MOONSILVER, 6F, -3.1F), HANDHELD);
	public static final Item MOONSILVER_PICKAXE = item("moonsilver_pickaxe", "Moonsilver Pickaxe", Item::new,
		new Item.Properties().pickaxe(MOONSILVER, 1F, -2.8F), HANDHELD);
	public static final Item MOONSILVER_SPEAR = item("moonsilver_spear", "Moonsilver Spear", Item::new,
		new Item.Properties().spear(MOONSILVER, 0.95F, 0.95F, 0.6F, 3.0F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F), SPEARS);
	public static final Item DRAGONSTEEL_SWORD = item("dragonsteel_sword", "Dragonsteel Sword", Item::new,
		new Item.Properties().sword(DRAGONSTEEL, 3F, -2.4F).fireResistant().rarity(Rarity.RARE), HANDHELD);
	public static final Item DRAGONSTEEL_PICKAXE = item("dragonsteel_pickaxe", "Dragonsteel Pickaxe", Item::new,
		new Item.Properties().pickaxe(DRAGONSTEEL, 1F, -2.8F).fireResistant().rarity(Rarity.RARE), HANDHELD);

	// ------------------------------------------------------------------ legendary weapons (photo 1)
	public static final Item FROSTBITE_BLADE = named("frostbite_blade", "Frostbite Blade", WeaponAbility.FROST_NOVA, 1.2F,
		sword(FROSTITE, 3F, -2.4F, Rarity.RARE), false);
	public static final Item TIDECUTTER_GREATSWORD = named("tidecutter_greatsword", "Tidecutter Greatsword", WeaponAbility.TIDAL_WAVE, 1.3F,
		sword(AQUAMARINE, 6F, -2.9F, Rarity.RARE), true);
	public static final Item MAGMA_CLEAVER = named("magma_cleaver", "Magma Cleaver", WeaponAbility.MAGMA_BURST, 1.3F,
		sword(MAGMITE, 4F, -2.6F, Rarity.RARE).fireResistant(), false);
	public static final Item SKYSHATTER = named("skyshatter", "Skyshatter", WeaponAbility.STAR_STRIKE, 1.6F,
		sword(CELESTIUM, 6F, -3.0F, Rarity.EPIC).fireResistant(), true);
	public static final Item NIGHTSPIRE_HALBERD = named("nightspire_halberd", "Nightspire Halberd", WeaponAbility.VOID_LUNGE, 1.4F,
		sword(UMBRITE, 6F, -3.0F, Rarity.EPIC).component(DataComponents.ATTACK_RANGE, new AttackRange(0F, 4.5F, 0F, 6.5F, 0.125F, 0.5F)), true);
	public static final Item GALEWIND_KATANA = named("galewind_katana", "Galewind Katana", WeaponAbility.GALE_DASH, 1.0F,
		sword(MOONSILVER, 3F, -1.9F, Rarity.UNCOMMON), false);
	public static final Item STORMRUNE_GREATSWORD = named("stormrune_greatsword", "Stormrune Greatsword", WeaponAbility.STORM_CALL, 1.4F,
		sword(STORMIUM, 6F, -3.0F, Rarity.EPIC), true);
	public static final Item BONECALLER_SCEPTER = named("bonecaller_scepter", "Bonecaller Scepter", WeaponAbility.BONE_SUMMON, 1.3F,
		sword(UMBRITE, 2F, -2.2F, Rarity.EPIC), false);
	public static final Item MOONSILVER_BATTLEAXE = named("moonsilver_battleaxe", "Moonsilver Battleaxe", WeaponAbility.EARTH_SLAM, 1.1F,
		new Item.Properties().axe(MOONSILVER, 7F, -3.2F).rarity(Rarity.UNCOMMON), true);
	public static final Item STARFALL_HAMMER = named("starfall_hammer", "Starfall Hammer", WeaponAbility.STARFALL, 1.6F,
		new Item.Properties().pickaxe(DRAGONSTEEL, 8F, -3.3F).fireResistant().rarity(Rarity.EPIC), true);

	// ------------------------------------------------------------------ bows
	public static final Item GLIMMERWOOD_LONGBOW = item("glimmerwood_longbow", "Glimmerwood Longbow", p -> new MagicBowItem(1.3F, 1.0, false, p),
		new Item.Properties().durability(500).enchantable(1).repairable(repairTag("glimmerwood")).rarity(Rarity.UNCOMMON), BOWS);
	public static final Item DRAGONBONE_BOW = item("dragonbone_bow", "Dragonbone Bow", p -> new MagicBowItem(1.5F, 2.5, true, p),
		new Item.Properties().durability(1200).enchantable(1).repairable(repairTag("dragonscale")).fireResistant().rarity(Rarity.EPIC), BOWS);

	// ------------------------------------------------------------------ staffs (photo 2)
	public record StaffDef(StaffFamily family, String variant, SpellElement element, float power, int durability, Rarity rarity) {
		public String id() {
			return variant + "_" + family.id() + "_staff";
		}

		public String name() {
			return Character.toUpperCase(variant.charAt(0)) + variant.substring(1) + " " + family.displayName();
		}
	}

	public static final List<StaffDef> STAFF_DEFS = List.of(
		new StaffDef(StaffFamily.GEMWOOD, "yellow", SpellElement.LIGHT, 1.0F, 250, Rarity.COMMON),
		new StaffDef(StaffFamily.GEMWOOD, "green", SpellElement.NATURE, 1.0F, 250, Rarity.COMMON),
		new StaffDef(StaffFamily.GEMWOOD, "blue", SpellElement.WATER, 1.0F, 250, Rarity.COMMON),
		new StaffDef(StaffFamily.LANTERN, "green", SpellElement.NATURE, 1.1F, 400, Rarity.UNCOMMON),
		new StaffDef(StaffFamily.LANTERN, "blue", SpellElement.FROST, 1.1F, 400, Rarity.UNCOMMON),
		new StaffDef(StaffFamily.LANTERN, "purple", SpellElement.ARCANE, 1.2F, 400, Rarity.UNCOMMON),
		new StaffDef(StaffFamily.PHIAL, "lime", SpellElement.NATURE, 1.0F, 300, Rarity.UNCOMMON),
		new StaffDef(StaffFamily.PHIAL, "pink", SpellElement.LIGHT, 1.0F, 300, Rarity.UNCOMMON),
		new StaffDef(StaffFamily.PHIAL, "blue", SpellElement.WATER, 1.0F, 300, Rarity.UNCOMMON),
		new StaffDef(StaffFamily.TIDEHOOK, "green", SpellElement.NATURE, 1.2F, 500, Rarity.RARE),
		new StaffDef(StaffFamily.TIDEHOOK, "red", SpellElement.FIRE, 1.3F, 500, Rarity.RARE),
		new StaffDef(StaffFamily.TIDEHOOK, "blue", SpellElement.WATER, 1.3F, 500, Rarity.RARE),
		new StaffDef(StaffFamily.SNOWFLAKE, "cyan", SpellElement.FROST, 1.2F, 500, Rarity.RARE),
		new StaffDef(StaffFamily.SNOWFLAKE, "white", SpellElement.LIGHT, 1.2F, 500, Rarity.RARE),
		new StaffDef(StaffFamily.SNOWFLAKE, "violet", SpellElement.ARCANE, 1.3F, 500, Rarity.RARE),
		new StaffDef(StaffFamily.ORBIT, "red", SpellElement.FIRE, 1.2F, 400, Rarity.RARE),
		new StaffDef(StaffFamily.ORBIT, "purple", SpellElement.SHADOW, 1.3F, 400, Rarity.RARE),
		new StaffDef(StaffFamily.ORBIT, "blue", SpellElement.FROST, 1.2F, 400, Rarity.RARE),
		new StaffDef(StaffFamily.WINGSTONE, "bronze", SpellElement.FIRE, 0.7F, 300, Rarity.UNCOMMON),
		new StaffDef(StaffFamily.WINGSTONE, "silver", SpellElement.ARCANE, 1.0F, 450, Rarity.RARE),
		new StaffDef(StaffFamily.WINGSTONE, "gold", SpellElement.LIGHT, 1.4F, 700, Rarity.EPIC),
		new StaffDef(StaffFamily.RUNEFRAME, "white", SpellElement.LIGHT, 1.4F, 700, Rarity.EPIC),
		new StaffDef(StaffFamily.RUNEFRAME, "lime", SpellElement.NATURE, 1.4F, 700, Rarity.EPIC),
		new StaffDef(StaffFamily.RUNEFRAME, "yellow", SpellElement.LIGHTNING, 1.5F, 700, Rarity.EPIC));

	public static final Map<StaffDef, Item> STAFF_ITEMS = new LinkedHashMap<>();

	static {
		for (StaffDef d : STAFF_DEFS) {
			STAFF_ITEMS.put(d, item(d.id(), d.name(), p -> new StaffItem(d.family(), d.variant(), d.element(), d.power(), p),
				new Item.Properties().durability(d.durability()).repairable(repairTag("staff")).enchantable(20).rarity(d.rarity()), STAFFS));
		}
	}

	public static Item staff(StaffFamily family, String variant) {
		for (Map.Entry<StaffDef, Item> e : STAFF_ITEMS.entrySet()) {
			if (e.getKey().family() == family && e.getKey().variant().equals(variant)) {
				return e.getValue();
			}
		}
		throw new IllegalArgumentException(variant + " " + family);
	}

	// ------------------------------------------------------------------ armor (photo 3)
	static {
		String[] pieceNames = {"Helmet", "Chestplate", "Leggings", "Boots"};
		ArmorType[] types = {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS};
		for (ArmorSet set : ArmorSet.values()) {
			for (int i = 0; i < 4; i++) {
				ArmorType type = types[i];
				Item.Properties props = new Item.Properties().humanoidArmor(set.material(), type)
					.rarity(set == ArmorSet.MOONSILVER ? Rarity.UNCOMMON : set == ArmorSet.DRAGONSCALE ? Rarity.EPIC : Rarity.RARE);
				if (set != ArmorSet.MOONSILVER && set != ArmorSet.FROST) {
					props.fireResistant();
				}
				Item piece = item(set.id() + "_" + pieceNames[i].toLowerCase(), set.displayName() + " " + pieceNames[i],
					p -> new SetArmorItem(set, p), props, ARMOR);
				set.pieces.put(type, piece);
			}
		}
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(SPIRIT_MINION, SpiritMinionEntity.createAttributes());
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				ArmorSet set = ArmorSet.fullSet(player);
				if (set != null && player.isAlive()) {
					set.tick(player, player.level());
				}
			}
		});
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (entity instanceof ServerPlayer player && source.getEntity() instanceof LivingEntity attacker && attacker != player) {
				ArmorSet set = ArmorSet.fullSet(player);
				if (set != null) {
					set.onHurtBy(player, attacker);
				}
			}
		});
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (entity instanceof ServerPlayer player && source.is(net.minecraft.tags.DamageTypeTags.IS_FREEZING)
				&& ArmorSet.FROST.wornBy(player)) {
				return false;
			}
			return !(entity instanceof ServerPlayer player2 && source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)
				&& (ArmorSet.INFERNAL.wornBy(player2) || ArmorSet.DRAGONSCALE.wornBy(player2)));
		});
	}
}
