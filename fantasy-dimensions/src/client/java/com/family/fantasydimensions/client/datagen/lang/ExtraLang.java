package com.family.fantasydimensions.client.datagen.lang;

import java.util.function.BiConsumer;

/** Translations that are not block or item names. */
public final class ExtraLang {
	private ExtraLang() {}

	public static void add(BiConsumer<String, String> out) {
		out.accept("itemGroup.fantasydimensions.main", "Fantasy Dimensions");
		out.accept("biome.fantasydimensions.heartland", "Heartland");
		out.accept("biome.fantasydimensions.glimmerwood", "Glimmerwood");
		out.accept("biome.fantasydimensions.crystal_isles", "Crystal Isles");
		out.accept("biome.fantasydimensions.crystal_caverns", "Crystal Caverns");
		out.accept("biome.fantasydimensions.ruined_expanse", "Ruined Expanse");
		out.accept("biome.fantasydimensions.cascade_isles", "Cascade Isles");
		out.accept("biome.fantasydimensions.dragon_peaks", "Dragon Peaks");
		out.accept("biome.fantasydimensions.shadow_wilds", "Shadow Wilds");
		out.accept("biome.fantasydimensions.frost_isles", "Frost Isles");
		out.accept("biome.fantasydimensions.ember_isles", "Ember Isles");
		out.accept("biome.fantasydimensions.storm_spires", "Storm Spires");
		out.accept("biome.fantasydimensions.hidden_isles", "Hidden Isles");
		out.accept("dimension.fantasydimensions.sky_realm", "The Sky Realm");
	}
}
