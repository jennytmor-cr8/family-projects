package com.family.fantasydimensions.bestiary;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.boss.ModBosses;
import com.family.fantasydimensions.creature.ModCreatures;
import com.family.fantasydimensions.dragon.DragonElement;
import com.family.fantasydimensions.dragon.ModDragons;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * The Realm Bestiary: every creature, dragon and boss of the Sky Realm. A player discovers an entry by getting a
 * good look at it (within 16 blocks, in sight). Discoveries are saved on the player and synced to their client.
 */
public final class Bestiary {
	private Bestiary() {}

	public enum Category {
		FRIENDLY(0xFF7BE07B), NEUTRAL(0xFFE8D060), HOSTILE(0xFFFF6060), DRAGON(0xFFFFA040), BOSS(0xFFE060FF);

		public final int color;

		Category(int color) {
			this.color = color;
		}

		public String key() {
			return "bestiary.fantasydimensions.category." + name().toLowerCase();
		}
	}

	/** One page of the book. {@code id} keys the lang text: bestiary.fantasydimensions.<id>.desc / .habitat / .drops. */
	public record Entry(String id, EntityType<?> type, Category category) {
		public Component name() {
			return type.getDescription();
		}
	}

	public static final List<Entry> ENTRIES = new ArrayList<>();
	private static final Map<EntityType<?>, Entry> BY_TYPE = new LinkedHashMap<>();

	/** Discovered entry ids, saved with the player, kept through death, synced to that player only. */
	public static final AttachmentType<List<String>> DISCOVERED = AttachmentRegistry.<List<String>>builder()
		.persistent(Codec.STRING.listOf())
		.copyOnDeath()
		.initializer(List::of)
		.syncWith(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), AttachmentSyncPredicate.targetOnly())
		.buildAndRegister(FantasyDimensions.id("bestiary"));

	private static void add(EntityType<?> type, Category category) {
		Entry e = new Entry(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath(), type, category);
		ENTRIES.add(e);
		BY_TYPE.put(type, e);
	}

	public static net.minecraft.world.item.Item BOOK;

	public static void init() {
		BOOK = com.family.fantasydimensions.registry.ModItems.register("realm_bestiary", "Realm Bestiary", BestiaryItem::new,
			new net.minecraft.world.item.Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));
		com.family.fantasydimensions.registry.ModItems.FLAT.add(BOOK);
		add(ModCreatures.LUMIFAWN, Category.FRIENDLY);
		add(ModCreatures.GLIMMER_MOTH, Category.FRIENDLY);
		add(ModCreatures.SKY_RAY, Category.FRIENDLY);
		add(ModCreatures.CRYSTAL_GOLEM, Category.NEUTRAL);
		add(ModCreatures.FROST_WOLF, Category.HOSTILE);
		add(ModCreatures.EMBER_IMP, Category.HOSTILE);
		add(ModCreatures.SHADE_WRAITH, Category.HOSTILE);
		add(ModCreatures.RUIN_SENTINEL, Category.HOSTILE);
		for (DragonElement element : DragonElement.values()) {
			add(ModDragons.typeFor(element), Category.DRAGON);
		}
		add(ModBosses.CRYSTAL_COLOSSUS, Category.BOSS);
		add(ModBosses.ARCHMAGE_VEYL, Category.BOSS);
		for (DragonElement element : DragonElement.values()) {
			add(ModBosses.ANCIENT_DRAGONS.get(element), Category.BOSS);
		}
		ServerTickEvents.END_SERVER_TICK.register(Bestiary::tick);
	}

	public static List<String> discovered(net.minecraft.world.entity.player.Player player) {
		List<String> list = player.getAttached(DISCOVERED);
		return list == null ? List.of() : list;
	}

	public static boolean isDiscovered(net.minecraft.world.entity.player.Player player, Entry entry) {
		return discovered(player).contains(entry.id());
	}

	/** Records a discovery; tells the player and returns true the first time. */
	public static boolean discover(ServerPlayer player, EntityType<?> type) {
		Entry entry = BY_TYPE.get(type);
		if (entry == null || isDiscovered(player, entry)) {
			return false;
		}
		List<String> next = new ArrayList<>(discovered(player));
		next.add(entry.id());
		player.setAttached(DISCOVERED, List.copyOf(next));
		player.sendSystemMessage(Component.translatable("message.fantasydimensions.bestiary_discovered", entry.name())
			.withColor(entry.category().color & 0xFFFFFF), true);
		player.level().playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1F, 1.2F);
		BestiaryEvents.DISCOVERED.forEach(listener -> listener.accept(player, next.size()));
		return true;
	}

	private static void tick(MinecraftServer server) {
		if (server.getTickCount() % 20 != 0) {
			return;
		}
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) {
				continue;
			}
			for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(16),
					e -> e instanceof LivingEntity && BY_TYPE.containsKey(e.getType()))) {
				if (player.hasLineOfSight(e)) {
					discover(player, e.getType());
				}
			}
		}
	}

	/** Hooks other systems (advancements) listen to. */
	public static final class BestiaryEvents {
		private BestiaryEvents() {}

		public static final List<java.util.function.BiConsumer<ServerPlayer, Integer>> DISCOVERED = new ArrayList<>();
	}
}
