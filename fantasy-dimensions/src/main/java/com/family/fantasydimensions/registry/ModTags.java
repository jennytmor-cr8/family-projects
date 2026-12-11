package com.family.fantasydimensions.registry;

import com.family.fantasydimensions.FantasyDimensions;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public final class ModTags {
	private ModTags() {
	}

	/** Food dragons eat to heal and grow. */
	public static final TagKey<Item> DRAGON_FOOD = TagKey.create(Registries.ITEM, FantasyDimensions.id("dragon_food"));
}
