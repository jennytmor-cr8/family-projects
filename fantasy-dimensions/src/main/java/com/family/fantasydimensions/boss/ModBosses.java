package com.family.fantasydimensions.boss;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.creature.ModCreatures;
import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.registry.BlockInfo;
import com.family.fantasydimensions.registry.ModBlocks;
import com.family.fantasydimensions.registry.ModItems;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/** Boss entities, the Ancient Altar and the summoning sigils. */
public final class ModBosses {
	private ModBosses() {
	}

	public static final Map<DragonElement, EntityType<AncientDragonEntity>> ANCIENT_DRAGONS = new EnumMap<>(DragonElement.class);

	static {
		String[][] names = {{"ancient_inferno", "Ancient Inferno Dragon"}, {"ancient_glacier", "Ancient Glacier Dragon"},
			{"ancient_tempest", "Ancient Tempest Dragon"}, {"ancient_abyss", "Ancient Abyss Dragon"}};
		for (DragonElement e : DragonElement.values()) {
			String[] n = names[e.ordinal()];
			ANCIENT_DRAGONS.put(e, ModCreatures.register(n[0], n[1],
				EntityType.Builder.<AncientDragonEntity>of((t, l) -> new AncientDragonEntity(t, l, e), MobCategory.MONSTER)
					.sized(1.9F, 1.7F).fireImmune().clientTrackingRange(16)));
		}
	}

	public static final EntityType<GuardianBossEntity> CRYSTAL_COLOSSUS = ModCreatures.register("crystal_colossus", "Crystal Colossus",
		EntityType.Builder.<GuardianBossEntity>of((t, l) -> new GuardianBossEntity(t, l, GuardianBossEntity.Kind.CRYSTAL_COLOSSUS),
			MobCategory.MONSTER).sized(1.2F, 2.6F).clientTrackingRange(16));
	public static final EntityType<GuardianBossEntity> ARCHMAGE_VEYL = ModCreatures.register("archmage_veyl", "Archmage Veyl",
		EntityType.Builder.<GuardianBossEntity>of((t, l) -> new GuardianBossEntity(t, l, GuardianBossEntity.Kind.ARCHMAGE),
			MobCategory.MONSTER).sized(0.7F, 2.1F).fireImmune().clientTrackingRange(16));

	public static final Block ANCIENT_ALTAR = ModBlocks.register("ancient_altar", "Ancient Altar", AltarBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(50F, 1200F).sound(SoundType.DEEPSLATE_BRICKS)
			.lightLevel(s -> 10).requiresCorrectToolForDrops().noOcclusion()).model(BlockInfo.Model.CUSTOM).tier(BlockInfo.Tier.DIAMOND).block;

	public static final Map<String, Item> SIGILS = new LinkedHashMap<>();
	public static final Item INFERNO_SIGIL = sigil("inferno_sigil", "Inferno Sigil", () -> ANCIENT_DRAGONS.get(DragonElement.FIRE));
	public static final Item GLACIER_SIGIL = sigil("glacier_sigil", "Glacier Sigil", () -> ANCIENT_DRAGONS.get(DragonElement.ICE));
	public static final Item TEMPEST_SIGIL = sigil("tempest_sigil", "Tempest Sigil", () -> ANCIENT_DRAGONS.get(DragonElement.LIGHTNING));
	public static final Item ABYSS_SIGIL = sigil("abyss_sigil", "Abyss Sigil", () -> ANCIENT_DRAGONS.get(DragonElement.WATER));
	public static final Item CRYSTAL_SIGIL = sigil("crystal_sigil", "Crystal Sigil", () -> CRYSTAL_COLOSSUS);
	public static final Item SHADOW_SIGIL = sigil("shadow_sigil", "Shadow Sigil", () -> ARCHMAGE_VEYL);

	private static Item sigil(String id, String name, java.util.function.Supplier<EntityType<?>> boss) {
		Item item = ModItems.register(id, name, p -> new SigilItem(boss, p), new Item.Properties().stacksTo(16).rarity(Rarity.EPIC));
		ModItems.FLAT.add(item);
		SIGILS.put(id, item);
		return item;
	}

	public static void init() {
		for (EntityType<AncientDragonEntity> t : ANCIENT_DRAGONS.values()) {
			FabricDefaultAttributeRegistry.register(t, AncientDragonEntity.createBossAttributes());
		}
		FabricDefaultAttributeRegistry.register(CRYSTAL_COLOSSUS, GuardianBossEntity.attributes(GuardianBossEntity.Kind.CRYSTAL_COLOSSUS));
		FabricDefaultAttributeRegistry.register(ARCHMAGE_VEYL, GuardianBossEntity.attributes(GuardianBossEntity.Kind.ARCHMAGE));
	}
}
