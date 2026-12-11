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

		// ---------------------------------------------------------------- dragons
		for (String[] e : new String[][] {{"fire", "Fire"}, {"ice", "Ice"}, {"lightning", "Lightning"}, {"water", "Water"}}) {
			out.accept("entity.fantasydimensions." + e[0] + "_dragon", e[1] + " Dragon");
			out.accept("dragon_element.fantasydimensions." + e[0], e[1]);
		}
		out.accept("dragon_stage.fantasydimensions.hatchling", "Hatchling");
		out.accept("dragon_stage.fantasydimensions.juvenile", "Juvenile");
		out.accept("dragon_stage.fantasydimensions.adolescent", "Adolescent");
		out.accept("dragon_stage.fantasydimensions.adult", "Adult");
		out.accept("dragon_order.fantasydimensions.follow", "Follow");
		out.accept("dragon_order.fantasydimensions.follow.desc", "Follows you, flies after you, and fights whatever attacks you.");
		out.accept("dragon_order.fantasydimensions.sit", "Stay");
		out.accept("dragon_order.fantasydimensions.sit.desc", "Sits and waits right here.");
		out.accept("dragon_order.fantasydimensions.guard", "Guard");
		out.accept("dragon_order.fantasydimensions.guard.desc", "Guards this spot and attacks hostile monsters that come close.");
		out.accept("dragon_order.fantasydimensions.gather", "Gather");
		out.accept("dragon_order.fantasydimensions.gather.desc", "Collects dropped items nearby and delivers them to the chest linked with a Dragon Whistle.");
		out.accept("dragon_order.fantasydimensions.wander", "Roam");
		out.accept("dragon_order.fantasydimensions.wander.desc", "Roams freely around this spot. Adults sometimes circle in the sky.");
		out.accept("message.fantasydimensions.dragon_level_up", "%s reached level %s!");
		out.accept("message.fantasydimensions.dragon_grew", "%s grew into a %s!");
		out.accept("message.fantasydimensions.dragon_order", "%s: %s");
		out.accept("message.fantasydimensions.ability_locked", "Your dragon learns its special ability at level %s.");
		out.accept("message.fantasydimensions.ability_cooldown", "The special ability is still recharging.");
		out.accept("message.fantasydimensions.egg_progress", "Hatching: %s%% (%s)");
		out.accept("message.fantasydimensions.egg_cold", "too cold - put it on a Dragon Incubator, a Dragon Nest, or near fire");
		out.accept("message.fantasydimensions.egg_warm", "warm");
		out.accept("message.fantasydimensions.egg_incubator", "incubating");
		out.accept("message.fantasydimensions.whistle_bound", "Whistle bonded to %s");
		out.accept("message.fantasydimensions.whistle_no_dragon", "No bonded dragon nearby. Use the whistle on your dragon first.");
		out.accept("message.fantasydimensions.whistle_chest", "%s will gather items here and deliver them to this chest");
		out.accept("message.fantasydimensions.whistle_called", "%s is coming!");
		out.accept("tooltip.fantasydimensions.egg_unknown", "A mysterious egg");
		out.accept("tooltip.fantasydimensions.egg_hint", "Keep it warm to hatch it: Dragon Incubator, Dragon Nest or fire");
		out.accept("tooltip.fantasydimensions.gene.vitality", "Vitality %s%%");
		out.accept("tooltip.fantasydimensions.gene.strength", "Strength %s%%");
		out.accept("tooltip.fantasydimensions.gene.agility", "Agility %s%%");
		out.accept("tooltip.fantasydimensions.gene.power", "Breath power %s%%");
		out.accept("tooltip.fantasydimensions.dragon_armor", "+%s dragon armor");
		out.accept("tooltip.fantasydimensions.whistle_unbound", "Not bonded - use it on your dragon");
		out.accept("tooltip.fantasydimensions.whistle_bound", "Bonded to %s");
		out.accept("tooltip.fantasydimensions.whistle_help", "Use: call  |  Sneak-use: change order  |  Use on chest: gather & deliver");
		out.accept("screen.fantasydimensions.ability", "Skill");
		out.accept("screen.fantasydimensions.ability.desc", "Use the dragon's elemental special ability (unlocked at level %s)");
		out.accept("screen.fantasydimensions.name", "Name");
		out.accept("screen.fantasydimensions.name_hint", "Name your dragon...");
		out.accept("screen.fantasydimensions.dragon_line1", "%s Dragon - %s - Level %s");
		out.accept("screen.fantasydimensions.dragon_line2", "Health %s/%s  Bite %s  Breath %s  Armor %s");
		out.accept("screen.fantasydimensions.dragon_line3", "Genes %s  Growth %s%%  XP %s/%s");
		out.accept("screen.fantasydimensions.dragon_line3_adult", "Genes %s  Fully grown  XP %s/%s");
		out.accept("key.category.fantasydimensions.dragons", "Fantasy Dimensions: Dragons");
		out.accept("key.fantasydimensions.dragon_breath", "Dragon breath (hold while riding)");
		out.accept("key.fantasydimensions.dragon_ability", "Dragon special ability");

		// ---------------------------------------------------------------- weapons & magic
		out.accept("entity.fantasydimensions.spell_bolt", "Spell");
		out.accept("entity.fantasydimensions.spirit_minion", "Summoned Spirit");
		out.accept("tooltip.fantasydimensions.right_click_ability", "Right-click to use its power");
		out.accept("tooltip.fantasydimensions.set_bonus", "Full set bonus:");
		for (com.family.fantasydimensions.combat.WeaponAbility a : com.family.fantasydimensions.combat.WeaponAbility.values()) {
			out.accept("ability.fantasydimensions." + a.name().toLowerCase(), a.description());
		}
		for (com.family.fantasydimensions.combat.StaffFamily f : com.family.fantasydimensions.combat.StaffFamily.values()) {
			out.accept("staff.fantasydimensions." + f.id(), f.description());
		}
		for (com.family.fantasydimensions.combat.SpellElement e : com.family.fantasydimensions.combat.SpellElement.values()) {
			String n = e.name().charAt(0) + e.name().substring(1).toLowerCase();
			out.accept("element.fantasydimensions." + e.name().toLowerCase(), n + " magic");
		}
		for (com.family.fantasydimensions.combat.ArmorSet set : com.family.fantasydimensions.combat.ArmorSet.values()) {
			out.accept("set_bonus.fantasydimensions." + set.id(), set.bonus());
		}

		// ---------------------------------------------------------------- bosses
		out.accept("boss.fantasydimensions.phase2", "%s grows furious! (Phase 2)");
		out.accept("boss.fantasydimensions.phase3", "%s unleashes its full power! (Final phase)");
		out.accept("message.fantasydimensions.altar_busy", "A guardian is already awake nearby.");
		out.accept("container.fantasydimensions.arcane_infuser", "Arcane Infuser");
		out.accept("container.fantasydimensions.runic_coffer", "Runic Coffer");
		out.accept("tooltip.fantasydimensions.arcane_infuser", "Infuses an item with a catalyst, powered by crystal shards");
		out.accept("tooltip.fantasydimensions.runic_coffer", "A huge rune-locked chest (54 slots)");
		out.accept("tooltip.fantasydimensions.sigil", "Summons: %s");
		out.accept("tooltip.fantasydimensions.sigil_help", "Use on an Ancient Altar");

		// ---------------------------------------------------------------- paintings
		out.accept("painting.fantasydimensions.moonlit_stag.title", "Moonlit Stag");
		out.accept("painting.fantasydimensions.moonlit_stag.author", "A Lumifawn elder");
		out.accept("painting.fantasydimensions.wizard.title", "The Starweaver");
		out.accept("painting.fantasydimensions.wizard.author", "Archivist of the Spire");
		out.accept("painting.fantasydimensions.archer.title", "Glimmerwood Ranger");
		out.accept("painting.fantasydimensions.archer.author", "Unknown hand");
		out.accept("painting.fantasydimensions.sky_dragon.title", "Wings over the Isles");
		out.accept("painting.fantasydimensions.sky_dragon.author", "A dragon rider");
		out.accept("painting.fantasydimensions.floating_isles.title", "The Floating Isles");
		out.accept("painting.fantasydimensions.floating_isles.author", "A traveller");
		out.accept("painting.fantasydimensions.crystal_grotto.title", "Crystal Grotto");
		out.accept("painting.fantasydimensions.crystal_grotto.author", "A lost miner");
	}
}
