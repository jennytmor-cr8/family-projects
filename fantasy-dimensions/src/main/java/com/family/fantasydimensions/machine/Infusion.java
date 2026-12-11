package com.family.fantasydimensions.machine;

import com.family.fantasydimensions.combat.ModCombat;
import com.family.fantasydimensions.dragon.DragonEggItem;
import com.family.fantasydimensions.dragon.DragonGenes;
import com.family.fantasydimensions.dragon.ModDragons;
import com.family.fantasydimensions.registry.ModItems;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * Arcane Infuser recipes: an input and a catalyst, charged with crystal shards, become something new.
 * Kept in code because several results depend on the input (egg genes, random enchantments).
 */
public record Infusion(String id, Predicate<ItemStack> input, Predicate<ItemStack> catalyst, int time,
	BiFunction<ItemStack, ServerLevel, ItemStack> result) {

	public static final List<Infusion> ALL = List.of(
		new Infusion("empowered_egg", s -> s.getItem() instanceof DragonEggItem, s -> s.is(ModItems.CELESTIUM_FRAGMENT), 400,
			(in, level) -> {
				ItemStack out = in.copyWithCount(1);
				DragonGenes g = in.get(ModDragons.GENES);
				if (g == null) {
					g = DragonGenes.random(((com.family.fantasydimensions.dragon.DragonEggBlock) ((DragonEggItem) in.getItem()).getBlock()).element(),
						level.getRandom());
				}
				out.set(ModDragons.GENES, g.empowered());
				return out;
			}),
		new Infusion("enchanted_book", s -> s.is(Items.BOOK), Infusion::isCrystal, 160,
			(in, level) -> EnchantmentHelper.enchantItem(level.getRandom(), new ItemStack(Items.BOOK), 20, level.registryAccess(),
				level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.IN_ENCHANTING_TABLE))),
		new Infusion("enchanted_golden_apple", s -> s.is(Items.GOLDEN_APPLE), s -> s.is(ModItems.CELESTIUM_FRAGMENT), 300,
			(in, level) -> new ItemStack(Items.ENCHANTED_GOLDEN_APPLE)),
		new Infusion("dragonsteel", s -> s.is(ModItems.MAGMITE_INGOT), s -> s.is(ModCombat.DRAGON_SCALE), 200,
			(in, level) -> new ItemStack(ModItems.DRAGONSTEEL_INGOT, 2)),
		new Infusion("charged_stormium", s -> s.is(ModItems.RAW_STORMIUM), s -> s.is(Items.GLOWSTONE_DUST), 120,
			(in, level) -> new ItemStack(ModItems.CHARGED_STORMIUM, 2)),
		new Infusion("celestium", s -> s.is(ModItems.CELESTIUM_FRAGMENT), s -> s.is(Items.AMETHYST_SHARD), 240,
			(in, level) -> new ItemStack(ModItems.CELESTIUM_INGOT)),
		new Infusion("dragon_scale", s -> s.is(com.family.fantasydimensions.dragon.ModDragons.DRAGON_TREAT), s -> s.is(Items.GOLD_INGOT), 200,
			(in, level) -> new ItemStack(ModCombat.DRAGON_SCALE, 2))
	);

	public static Infusion find(ItemStack input, ItemStack catalyst) {
		if (input.isEmpty() || catalyst.isEmpty()) {
			return null;
		}
		for (Infusion i : ALL) {
			if (i.input.test(input) && i.catalyst.test(catalyst)) {
				return i;
			}
		}
		return null;
	}

	public static boolean isCrystal(ItemStack s) {
		return ModItems.CRYSTAL_SHARDS.containsValue(s.getItem());
	}

	public static boolean isInput(ItemStack s) {
		return ALL.stream().anyMatch(i -> i.input.test(s));
	}

	public static boolean isCatalyst(ItemStack s) {
		return ALL.stream().anyMatch(i -> i.catalyst.test(s));
	}
}
