package com.family.fantasydimensions.registry;

import com.family.fantasydimensions.FantasyDimensions;
import com.family.fantasydimensions.bestiary.Bestiary;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;

/**
 * Awards the advancements that vanilla triggers cannot detect (they use a "minecraft:impossible" criterion named
 * "code"). The tree itself is data: data/fantasydimensions/advancement, written by tools/gen_advancements.py.
 */
public final class ModAdvancements {
	private ModAdvancements() {}

	public static void award(ServerPlayer player, String id) {
		AdvancementHolder holder = player.level().getServer().getAdvancements().get(FantasyDimensions.id(id));
		if (holder != null) {
			player.getAdvancements().award(holder, "code");
		}
	}

	public static void init() {
		Bestiary.BestiaryEvents.DISCOVERED.add((player, count) -> {
			if (count >= 9) {
				award(player, "bestiary_half");
			}
			if (count >= Bestiary.ENTRIES.size()) {
				award(player, "bestiary_all");
			}
		});
	}
}
