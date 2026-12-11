package com.family.fantasydimensions.dragon;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.registry.BlockInfo;
import com.family.fantasydimensions.registry.ModBlocks;
import com.family.fantasydimensions.registry.ModItems;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Registers everything about tameable dragons. */
public final class ModDragons {
	private ModDragons() {
	}

	// ------------------------------------------------------------------ data component
	public static final DataComponentType<DragonGenes> GENES = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
		FantasyDimensions.id("dragon_genes"),
		DataComponentType.<DragonGenes>builder().persistent(DragonGenes.CODEC).networkSynchronized(DragonGenes.STREAM_CODEC).build());

	// ------------------------------------------------------------------ entities
	public static final Map<DragonElement, EntityType<DragonEntity>> TYPES = new EnumMap<>(DragonElement.class);
	public static final EntityType<DragonEntity> FIRE_DRAGON = dragon(DragonElement.FIRE);
	public static final EntityType<DragonEntity> ICE_DRAGON = dragon(DragonElement.ICE);
	public static final EntityType<DragonEntity> LIGHTNING_DRAGON = dragon(DragonElement.LIGHTNING);
	public static final EntityType<DragonEntity> WATER_DRAGON = dragon(DragonElement.WATER);

	private static EntityType<DragonEntity> dragon(DragonElement element) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FantasyDimensions.id(element.id() + "_dragon"));
		EntityType<DragonEntity> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
			EntityType.Builder.<DragonEntity>of((t, level) -> new DragonEntity(t, level, element), MobCategory.CREATURE)
				.sized(1.9F, 1.7F).eyeHeight(1.5F).clientTrackingRange(10).fireImmune().build(key));
		TYPES.put(element, type);
		return type;
	}

	public static EntityType<DragonEntity> typeFor(DragonElement element) {
		return TYPES.get(element);
	}

	// ------------------------------------------------------------------ blocks
	public static final Map<DragonElement, Block> EGG_BLOCKS = new EnumMap<>(DragonElement.class);
	public static final Map<DragonElement, Item> EGG_ITEMS = new EnumMap<>(DragonElement.class);

	static {
		for (DragonElement e : DragonElement.values()) {
			BlockInfo info = ModBlocks.register(e.id() + "_dragon_egg", e.displayName() + " Dragon Egg", p -> new DragonEggBlock(e, p),
				BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5F, 9F).sound(SoundType.DECORATED_POT)
					.lightLevel(s -> 5).noOcclusion().pushReaction(PushReaction.DESTROY))
				.model(BlockInfo.Model.EGG).drop(BlockInfo.Drop.CUSTOM).tool(BlockInfo.Tool.NONE).noItem();
			EGG_BLOCKS.put(e, info.block);
		}
	}

	public static final Block DRAGON_INCUBATOR = ModBlocks.register("dragon_incubator", "Dragon Incubator", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.5F, 6F).sound(SoundType.COPPER)
			.lightLevel(s -> 12).requiresCorrectToolForDrops().noOcclusion()).model(BlockInfo.Model.CUSTOM).block;

	public static final BlockEntityType<DragonEggBlockEntity> DRAGON_EGG_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
		FantasyDimensions.id("dragon_egg"), new BlockEntityType<>(DragonEggBlockEntity::new, Set.copyOf(EGG_BLOCKS.values())));

	// ------------------------------------------------------------------ items
	static {
		for (DragonElement e : DragonElement.values()) {
			Item egg = ModItems.register(e.id() + "_dragon_egg", e.displayName() + " Dragon Egg",
				p -> new DragonEggItem(EGG_BLOCKS.get(e), p), new Item.Properties().stacksTo(1).rarity(Rarity.RARE).useBlockDescriptionPrefix());
			EGG_ITEMS.put(e, egg);
			ModItems.NAMES.remove(egg); // shares the egg block's name
		}
	}

	public static final Item DRAGON_TREAT = flat("dragon_treat", "Dragon Treat", Item::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item DRAGON_WHISTLE = flat("dragon_whistle", "Dragon Whistle", DragonWhistleItem::new, new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item MOONSILVER_DRAGON_ARMOR = flat("moonsilver_dragon_armor", "Moonsilver Dragon Armor",
		p -> new DragonArmorItem("moonsilver", 6, p), new Item.Properties().rarity(Rarity.UNCOMMON));
	public static final Item DRAGONSTEEL_DRAGON_ARMOR = flat("dragonsteel_dragon_armor", "Dragonsteel Dragon Armor",
		p -> new DragonArmorItem("dragonsteel", 11, p), new Item.Properties().rarity(Rarity.RARE).fireResistant());
	public static final Item CELESTIUM_DRAGON_ARMOR = flat("celestium_dragon_armor", "Celestium Dragon Armor",
		p -> new DragonArmorItem("celestium", 16, p), new Item.Properties().rarity(Rarity.EPIC).fireResistant());

	private static Item flat(String id, String name, java.util.function.Function<Item.Properties, Item> f, Item.Properties p) {
		Item item = ModItems.register(id, name, f, p);
		ModItems.FLAT.add(item);
		return item;
	}

	public static Item eggItem(DragonElement element) {
		return EGG_ITEMS.get(element);
	}

	// ------------------------------------------------------------------ menu
	public static final ExtendedMenuType<DragonMenu, Integer> DRAGON_MENU = Registry.register(BuiltInRegistries.MENU,
		FantasyDimensions.id("dragon"), new ExtendedMenuType<>(DragonMenu::new, ByteBufCodecs.VAR_INT));

	// ------------------------------------------------------------------ networking

	/** Rider controls: 0 = start breath, 1 = stop breath, 2 = special ability. */
	public record DragonControlPayload(int action) implements CustomPacketPayload {
		public static final Type<DragonControlPayload> TYPE = new Type<>(FantasyDimensions.id("dragon_control"));
		public static final StreamCodec<RegistryFriendlyByteBuf, DragonControlPayload> CODEC =
			StreamCodec.composite(ByteBufCodecs.VAR_INT, DragonControlPayload::action, DragonControlPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record RenameDragonPayload(int entityId, String name) implements CustomPacketPayload {
		public static final Type<RenameDragonPayload> TYPE = new Type<>(FantasyDimensions.id("rename_dragon"));
		public static final StreamCodec<RegistryFriendlyByteBuf, RenameDragonPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, RenameDragonPayload::entityId, ByteBufCodecs.stringUtf8(32), RenameDragonPayload::name, RenameDragonPayload::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public static void init() {
		for (EntityType<DragonEntity> type : TYPES.values()) {
			FabricDefaultAttributeRegistry.register(type, DragonEntity.createAttributes());
			net.minecraft.world.entity.SpawnPlacements.register(type, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
				net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(t, level, reason, pos, random) -> level.getBlockState(pos.below()).isSolid() && level.getRawBrightness(pos, 0) > 7);
		}
		PayloadTypeRegistry.serverboundPlay().register(DragonControlPayload.TYPE, DragonControlPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(RenameDragonPayload.TYPE, RenameDragonPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(DragonControlPayload.TYPE, (payload, context) -> {
			var player = context.player();
			if (player.getVehicle() instanceof DragonEntity dragon && dragon.getControllingPassenger() == player) {
				switch (payload.action()) {
					case 0 -> dragon.startBreath(200);
					case 1 -> dragon.setBreathing(false);
					case 2 -> {
						if (!dragon.useAbility()) {
							player.sendOverlayMessage(Component.translatable(dragon.dragonLevel() < DragonEntity.ABILITY_LEVEL
								? "message.fantasydimensions.ability_locked" : "message.fantasydimensions.ability_cooldown",
								DragonEntity.ABILITY_LEVEL));
						}
					}
					default -> {
					}
				}
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(RenameDragonPayload.TYPE, (payload, context) -> {
			var player = context.player();
			if (player.level().getEntity(payload.entityId()) instanceof DragonEntity dragon && dragon.isOwnedBy(player)
				&& player.distanceTo(dragon) < 12) {
				String name = StringUtil.filterText(payload.name()).trim();
				dragon.setCustomName(name.isEmpty() ? null : Component.literal(name));
			}
		});
	}
}
