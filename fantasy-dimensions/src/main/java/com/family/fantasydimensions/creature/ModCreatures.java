package com.family.fantasydimensions.creature;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.registry.ModItems;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

/** The realm's creatures: friendly, neutral and hostile. */
public final class ModCreatures {
	private ModCreatures() {
	}

	/** Spawn egg colours (base, spots) per entity id, used by the texture generator and creative tab. */
	public static final Map<EntityType<?>, Item> SPAWN_EGGS = new LinkedHashMap<>();
	public static final Map<EntityType<?>, String> NAMES = new LinkedHashMap<>();

	public static final EntityType<LumifawnEntity> LUMIFAWN = register("lumifawn", "Lumifawn",
		EntityType.Builder.of(LumifawnEntity::new, MobCategory.CREATURE).sized(0.9F, 1.5F).eyeHeight(1.4F).clientTrackingRange(10));
	public static final EntityType<SkyFlyer> SKY_RAY = register("sky_ray", "Sky Ray",
		EntityType.Builder.<SkyFlyer>of((t, l) -> new SkyFlyer(t, l, true), MobCategory.CREATURE).sized(2.4F, 0.6F).clientTrackingRange(10));
	public static final EntityType<SkyFlyer> GLIMMER_MOTH = register("glimmer_moth", "Glimmer Moth",
		EntityType.Builder.<SkyFlyer>of((t, l) -> new SkyFlyer(t, l, false), MobCategory.AMBIENT).sized(0.5F, 0.4F).clientTrackingRange(6));
	public static final EntityType<RealmMonster> CRYSTAL_GOLEM = monster("crystal_golem", "Crystal Golem", RealmMonster.Kind.CRYSTAL_GOLEM,
		1.2F, 2.6F, MobCategory.CREATURE);
	public static final EntityType<RealmMonster> EMBER_IMP = monster("ember_imp", "Ember Imp", RealmMonster.Kind.EMBER_IMP, 0.6F, 1.0F,
		MobCategory.MONSTER);
	public static final EntityType<RealmMonster> SHADE_WRAITH = monster("shade_wraith", "Shade Wraith", RealmMonster.Kind.SHADE_WRAITH,
		0.7F, 1.9F, MobCategory.MONSTER);
	public static final EntityType<RealmMonster> FROST_WOLF = monster("frost_wolf", "Frost Wolf", RealmMonster.Kind.FROST_WOLF, 0.8F, 1.0F,
		MobCategory.MONSTER);
	public static final EntityType<RealmMonster> RUIN_SENTINEL = monster("ruin_sentinel", "Ruin Sentinel", RealmMonster.Kind.RUIN_SENTINEL,
		1.4F, 2.9F, MobCategory.MONSTER);

	private static EntityType<RealmMonster> monster(String id, String name, RealmMonster.Kind kind, float w, float h, MobCategory cat) {
		var b = EntityType.Builder.<RealmMonster>of((t, l) -> new RealmMonster(t, l, kind), cat).sized(w, h).clientTrackingRange(10);
		if (kind == RealmMonster.Kind.EMBER_IMP) {
			b.fireImmune();
		}
		return register(id, name, b);
	}


	public static <T extends Mob> EntityType<T> register(String id, String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FantasyDimensions.id(id));
		EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
		NAMES.put(type, name);
		Item egg = ModItems.register(id + "_spawn_egg", name + " Spawn Egg", SpawnEggItem::new, new Item.Properties().spawnEgg(type));
		SPAWN_EGGS.put(type, egg);
		return type;
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(LUMIFAWN, LumifawnEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SKY_RAY, SkyFlyer.rayAttributes());
		FabricDefaultAttributeRegistry.register(GLIMMER_MOTH, SkyFlyer.mothAttributes());
		for (var e : new Object[][] {{CRYSTAL_GOLEM, RealmMonster.Kind.CRYSTAL_GOLEM}, {EMBER_IMP, RealmMonster.Kind.EMBER_IMP},
			{SHADE_WRAITH, RealmMonster.Kind.SHADE_WRAITH}, {FROST_WOLF, RealmMonster.Kind.FROST_WOLF},
			{RUIN_SENTINEL, RealmMonster.Kind.RUIN_SENTINEL}}) {
			@SuppressWarnings("unchecked")
			EntityType<RealmMonster> type = (EntityType<RealmMonster>) e[0];
			FabricDefaultAttributeRegistry.register(type, RealmMonster.attributes((RealmMonster.Kind) e[1]));
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RealmMonster::canSpawn);
		}
		SpawnPlacements.register(LUMIFAWN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			(type, level, reason, pos, random) -> level.getBlockState(pos.below()).isSolidRender() && level.getRawBrightness(pos, 0) > 8);
		SpawnPlacements.register(SKY_RAY, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SkyFlyer::canSpawn);
		SpawnPlacements.register(GLIMMER_MOTH, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SkyFlyer::canSpawn);
	}
}
