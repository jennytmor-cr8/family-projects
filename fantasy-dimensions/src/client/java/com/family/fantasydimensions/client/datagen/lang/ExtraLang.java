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
		out.accept("bestiary.fantasydimensions.lumifawn.desc", "A gentle deer of the floating meadows. Its antlers glow softly at dusk, and herds follow anyone who carries glow berries or sweet berries.");
		out.accept("bestiary.fantasydimensions.lumifawn.habitat", "Heartland, Glimmerwood, Cascade Isles and hidden islands");
		out.accept("bestiary.fantasydimensions.lumifawn.drops", "Leather, glow berries, pink crystal shards");
		out.accept("bestiary.fantasydimensions.glimmer_moth.desc", "A tiny moth whose wings scatter golden light. Swarms drift around pink trees on calm nights.");
		out.accept("bestiary.fantasydimensions.glimmer_moth.habitat", "Glimmerwood, Heartland, Crystal Isles and hidden islands");
		out.accept("bestiary.fantasydimensions.glimmer_moth.drops", "Glowstone dust, yellow crystal shards");
		out.accept("bestiary.fantasydimensions.sky_ray.desc", "A great gliding ray that swims through the air between islands, riding the warm winds.");
		out.accept("bestiary.fantasydimensions.sky_ray.habitat", "Heartland, Crystal Isles, Cascade Isles, Storm Spires");
		out.accept("bestiary.fantasydimensions.sky_ray.drops", "Phantom membrane, aquamarine");
		out.accept("bestiary.fantasydimensions.crystal_golem.desc", "A slow guardian grown from living crystal. It leaves travellers alone, but strikes back hard if attacked.");
		out.accept("bestiary.fantasydimensions.crystal_golem.habitat", "Crystal Isles and Crystal Caverns");
		out.accept("bestiary.fantasydimensions.crystal_golem.drops", "Purple crystal shards, celestium fragments");
		out.accept("bestiary.fantasydimensions.frost_wolf.desc", "Pale wolves that hunt in packs across the frozen isles. Their bite chills, slowing their prey.");
		out.accept("bestiary.fantasydimensions.frost_wolf.habitat", "Frost Isles");
		out.accept("bestiary.fantasydimensions.frost_wolf.drops", "Frost shards, leather, bones");
		out.accept("bestiary.fantasydimensions.ember_imp.desc", "A mischievous fire spirit that hurls bolts of flame from a distance, then cackles.");
		out.accept("bestiary.fantasydimensions.ember_imp.habitat", "Ember Isles and Shadow Wilds");
		out.accept("bestiary.fantasydimensions.ember_imp.drops", "Magmite chunks, blaze powder");
		out.accept("bestiary.fantasydimensions.shade_wraith.desc", "A drifting shadow that hates the light. Its touch withers the living. Keep torches close.");
		out.accept("bestiary.fantasydimensions.shade_wraith.habitat", "Shadow Wilds, Ruined Expanse, Crystal Caverns");
		out.accept("bestiary.fantasydimensions.shade_wraith.drops", "Umbrite shards, ender pearls");
		out.accept("bestiary.fantasydimensions.ruin_sentinel.desc", "An ancient stone warden still guarding fallen cities. It slams the ground to throw intruders back.");
		out.accept("bestiary.fantasydimensions.ruin_sentinel.habitat", "Ruined Expanse and Storm Spires");
		out.accept("bestiary.fantasydimensions.ruin_sentinel.drops", "Moonsilver nuggets, iron, raw stormium");
		out.accept("bestiary.fantasydimensions.fire_dragon.desc", "Born of volcano heat. Fire dragons breathe flame and grow fiercely loyal to the rider who hatched them.");
		out.accept("bestiary.fantasydimensions.fire_dragon.habitat", "Dragon Peaks, Ember Isles; eggs in fire nests");
		out.accept("bestiary.fantasydimensions.fire_dragon.drops", "Dragon scales");
		out.accept("bestiary.fantasydimensions.ice_dragon.desc", "A calm dragon with frost on its wings. Its breath freezes enemies in place.");
		out.accept("bestiary.fantasydimensions.ice_dragon.habitat", "Dragon Peaks, Frost Isles; eggs in ice nests");
		out.accept("bestiary.fantasydimensions.ice_dragon.drops", "Dragon scales");
		out.accept("bestiary.fantasydimensions.lightning_dragon.desc", "The fastest of dragons, crackling with storm power. Its breath calls down lightning.");
		out.accept("bestiary.fantasydimensions.lightning_dragon.habitat", "Dragon Peaks, Storm Spires; eggs in storm nests");
		out.accept("bestiary.fantasydimensions.lightning_dragon.drops", "Dragon scales");
		out.accept("bestiary.fantasydimensions.water_dragon.desc", "A sleek dragon of lakes and waterfalls. It swims as well as it flies and blasts foes with water.");
		out.accept("bestiary.fantasydimensions.water_dragon.habitat", "Dragon Peaks, Cascade Isles; eggs in water nests");
		out.accept("bestiary.fantasydimensions.water_dragon.drops", "Dragon scales");
		out.accept("bestiary.fantasydimensions.crystal_colossus.desc", "A giant awakened from the heart of the crystal islands. Its ground slams launch you into the air; later it fires rings of crystal shards and raises Crystal Golems.");
		out.accept("bestiary.fantasydimensions.crystal_colossus.habitat", "Summoned with a Crystal Sigil at an Ancient Altar");
		out.accept("bestiary.fantasydimensions.crystal_colossus.drops", "Crystal shards of every colour, Skyshatter, a runeframe staff");
		out.accept("bestiary.fantasydimensions.archmage_veyl.desc", "A sorcerer who wanted to rule the sky. Veyl fires homing arcane orbs, blinks away when struck, summons shadow spirits and finally casts a shadow nova.");
		out.accept("bestiary.fantasydimensions.archmage_veyl.habitat", "Summoned with a Shadow Sigil at an Ancient Altar");
		out.accept("bestiary.fantasydimensions.archmage_veyl.drops", "Umbrite, the Bonecaller Scepter, rare staffs");
		out.accept("bestiary.fantasydimensions.ancient_inferno.desc", "The oldest fire dragon. It fights on the ground, then takes to the sky and rains meteors. When enraged it calls fire spirits.");
		out.accept("bestiary.fantasydimensions.ancient_inferno.habitat", "Summoned with an Inferno Sigil at an Ancient Altar");
		out.accept("bestiary.fantasydimensions.ancient_inferno.drops", "A fire dragon egg with excellent genes, many scales, a fire weapon");
		out.accept("bestiary.fantasydimensions.ancient_glacier.desc", "An ancient ice dragon whose roar brings a blizzard that freezes everyone near. When enraged it calls frost spirits.");
		out.accept("bestiary.fantasydimensions.ancient_glacier.habitat", "Summoned with a Glacier Sigil at an Ancient Altar");
		out.accept("bestiary.fantasydimensions.ancient_glacier.drops", "An ice dragon egg with excellent genes, many scales, an ice weapon");
		out.accept("bestiary.fantasydimensions.ancient_tempest.desc", "A storm older than the islands. It circles high, calls down a storm of lightning strikes and dives like a thunderbolt.");
		out.accept("bestiary.fantasydimensions.ancient_tempest.habitat", "Summoned with a Tempest Sigil at an Ancient Altar");
		out.accept("bestiary.fantasydimensions.ancient_tempest.drops", "A lightning dragon egg with excellent genes, many scales, a storm weapon");
		out.accept("bestiary.fantasydimensions.ancient_abyss.desc", "The ancient water dragon of the deep falls. Its whirlpool drags you in, then a tidal blast throws you out.");
		out.accept("bestiary.fantasydimensions.ancient_abyss.habitat", "Summoned with an Abyss Sigil at an Ancient Altar");
		out.accept("bestiary.fantasydimensions.ancient_abyss.drops", "A water dragon egg with excellent genes, many scales, a water weapon");
		out.accept("bestiary.fantasydimensions.category.friendly", "Friendly");
		out.accept("bestiary.fantasydimensions.category.neutral", "Neutral");
		out.accept("bestiary.fantasydimensions.category.hostile", "Hostile");
		out.accept("bestiary.fantasydimensions.category.dragon", "Dragon");
		out.accept("bestiary.fantasydimensions.category.boss", "Boss");
		out.accept("bestiary.fantasydimensions.unknown", "Undiscovered");
		out.accept("bestiary.fantasydimensions.progress", "Discovered %s / %s");
		out.accept("bestiary.fantasydimensions.page", "Page %s of %s");
		out.accept("bestiary.fantasydimensions.stats", "Health %s  Attack %s");
		out.accept("bestiary.fantasydimensions.habitat", "Where to find it");
		out.accept("bestiary.fantasydimensions.drops", "Drops");
		out.accept("bestiary.fantasydimensions.next", "Next page");
		out.accept("bestiary.fantasydimensions.prev", "Previous page");
		out.accept("bestiary.fantasydimensions.undiscovered", "You have not seen this creature yet. Get a good look at one to fill in this page.");
		out.accept("message.fantasydimensions.bestiary_discovered", "New Bestiary entry: %s");
		// BEGIN SUBTITLES (tools/gen_sounds.py)
		out.accept("subtitles.fantasydimensions.dragon.ambient", "Dragon growls");
		out.accept("subtitles.fantasydimensions.dragon.hatchling", "Baby dragon chirps");
		out.accept("subtitles.fantasydimensions.dragon.hurt", "Dragon hurts");
		out.accept("subtitles.fantasydimensions.dragon.death", "Dragon dies");
		out.accept("subtitles.fantasydimensions.dragon.roar", "Dragon roars");
		out.accept("subtitles.fantasydimensions.dragon.breath.fire", "Dragon breathes fire");
		out.accept("subtitles.fantasydimensions.dragon.breath.ice", "Dragon breathes frost");
		out.accept("subtitles.fantasydimensions.dragon.breath.lightning", "Dragon breathes lightning");
		out.accept("subtitles.fantasydimensions.dragon.breath.water", "Dragon sprays water");
		out.accept("subtitles.fantasydimensions.dragon.flap", "Dragon wings flap");
		out.accept("subtitles.fantasydimensions.lumifawn.ambient", "Lumifawn calls");
		out.accept("subtitles.fantasydimensions.lumifawn.hurt", "Lumifawn hurts");
		out.accept("subtitles.fantasydimensions.lumifawn.death", "Lumifawn dies");
		out.accept("subtitles.fantasydimensions.sky_ray.ambient", "Sky Ray hums");
		out.accept("subtitles.fantasydimensions.glimmer_moth.ambient", "Glimmer Moth shimmers");
		out.accept("subtitles.fantasydimensions.crystal_golem.ambient", "Crystal Golem resonates");
		out.accept("subtitles.fantasydimensions.crystal_golem.hurt", "Crystal Golem cracks");
		out.accept("subtitles.fantasydimensions.crystal_golem.death", "Crystal Golem shatters");
		out.accept("subtitles.fantasydimensions.ember_imp.ambient", "Ember Imp cackles");
		out.accept("subtitles.fantasydimensions.ember_imp.hurt", "Ember Imp hurts");
		out.accept("subtitles.fantasydimensions.ember_imp.death", "Ember Imp dies");
		out.accept("subtitles.fantasydimensions.ember_imp.shoot", "Ember Imp hurls fire");
		out.accept("subtitles.fantasydimensions.shade_wraith.ambient", "Shade Wraith whispers");
		out.accept("subtitles.fantasydimensions.shade_wraith.hurt", "Shade Wraith shrieks");
		out.accept("subtitles.fantasydimensions.shade_wraith.death", "Shade Wraith fades");
		out.accept("subtitles.fantasydimensions.frost_wolf.ambient", "Frost Wolf growls");
		out.accept("subtitles.fantasydimensions.frost_wolf.hurt", "Frost Wolf yelps");
		out.accept("subtitles.fantasydimensions.frost_wolf.death", "Frost Wolf dies");
		out.accept("subtitles.fantasydimensions.ruin_sentinel.ambient", "Ruin Sentinel grinds");
		out.accept("subtitles.fantasydimensions.ruin_sentinel.hurt", "Ruin Sentinel cracks");
		out.accept("subtitles.fantasydimensions.ruin_sentinel.death", "Ruin Sentinel crumbles");
		out.accept("subtitles.fantasydimensions.ruin_sentinel.slam", "Ground slam");
		out.accept("subtitles.fantasydimensions.crystal_colossus.ambient", "Crystal Colossus hums");
		out.accept("subtitles.fantasydimensions.crystal_colossus.roar", "Crystal Colossus roars");
		out.accept("subtitles.fantasydimensions.crystal_colossus.hurt", "Crystal Colossus cracks");
		out.accept("subtitles.fantasydimensions.crystal_colossus.death", "Crystal Colossus shatters");
		out.accept("subtitles.fantasydimensions.crystal_colossus.slam", "Crystal Colossus slams");
		out.accept("subtitles.fantasydimensions.archmage.ambient", "Archmage Veyl chants");
		out.accept("subtitles.fantasydimensions.archmage.hurt", "Archmage Veyl hurts");
		out.accept("subtitles.fantasydimensions.archmage.death", "Archmage Veyl falls");
		out.accept("subtitles.fantasydimensions.archmage.cast", "Archmage Veyl casts a spell");
		out.accept("subtitles.fantasydimensions.magic.teleport", "Teleport");
		out.accept("subtitles.fantasydimensions.boss.phase", "The boss grows furious");
		out.accept("subtitles.fantasydimensions.ancient_dragon.roar", "Ancient Dragon roars");
		out.accept("subtitles.fantasydimensions.ancient_dragon.storm", "Ancient Dragon calls a storm");
		out.accept("subtitles.fantasydimensions.staff.cast", "Staff casts");
		out.accept("subtitles.fantasydimensions.staff.summon", "Spirits are summoned");
		out.accept("subtitles.fantasydimensions.staff.shield", "Magic shield hums");
		out.accept("subtitles.fantasydimensions.spell.impact", "Spell bursts");
		out.accept("subtitles.fantasydimensions.altar.summon", "The altar awakens a guardian");
		out.accept("subtitles.fantasydimensions.gateway.travel", "Sky Gateway hums");
		out.accept("subtitles.fantasydimensions.infuser.finish", "Infusion completes");
		out.accept("subtitles.fantasydimensions.dragon_egg.crack", "Dragon egg cracks");
		// END SUBTITLES
		// BEGIN ADVANCEMENTS (tools/gen_advancements.py)
		out.accept("advancements.fantasydimensions.root.title", "Fantasy Dimensions");
		out.accept("advancements.fantasydimensions.root.description", "Floating islands, dragons and ancient magic await");
		out.accept("advancements.fantasydimensions.enter_realm.title", "Above the Clouds");
		out.accept("advancements.fantasydimensions.enter_realm.description", "Step through a Sky Gateway into the Sky Realm");
		out.accept("advancements.fantasydimensions.bestiary.title", "Field Notes");
		out.accept("advancements.fantasydimensions.bestiary.description", "Craft a Realm Bestiary");
		out.accept("advancements.fantasydimensions.bestiary_half.title", "Naturalist");
		out.accept("advancements.fantasydimensions.bestiary_half.description", "Discover 9 creatures in the Bestiary");
		out.accept("advancements.fantasydimensions.bestiary_all.title", "Keeper of the Bestiary");
		out.accept("advancements.fantasydimensions.bestiary_all.description", "Discover every creature, dragon and boss of the Sky Realm");
		out.accept("advancements.fantasydimensions.crystal.title", "Shiny!");
		out.accept("advancements.fantasydimensions.crystal.description", "Collect a crystal shard");
		out.accept("advancements.fantasydimensions.moonsilver.title", "Silver Moonlight");
		out.accept("advancements.fantasydimensions.moonsilver.description", "Smelt a Moonsilver Ingot");
		out.accept("advancements.fantasydimensions.elemental_ingots.title", "Fire and Frost");
		out.accept("advancements.fantasydimensions.elemental_ingots.description", "Get a Magmite Ingot and a Frostite Ingot");
		out.accept("advancements.fantasydimensions.celestium.title", "Star Metal");
		out.accept("advancements.fantasydimensions.celestium.description", "Get a Celestium Ingot");
		out.accept("advancements.fantasydimensions.dragonsteel.title", "Forged in Dragonfire");
		out.accept("advancements.fantasydimensions.dragonsteel.description", "Get a Dragonsteel Ingot");
		out.accept("advancements.fantasydimensions.infuser.title", "Arcane Arts");
		out.accept("advancements.fantasydimensions.infuser.description", "Infuse an item in an Arcane Infuser");
		out.accept("advancements.fantasydimensions.staff.title", "Wizard in Training");
		out.accept("advancements.fantasydimensions.staff.description", "Get any magic staff");
		out.accept("advancements.fantasydimensions.legendary.title", "Legend in the Making");
		out.accept("advancements.fantasydimensions.legendary.description", "Get a legendary weapon");
		out.accept("advancements.fantasydimensions.armor_set.title", "Suited Up");
		out.accept("advancements.fantasydimensions.armor_set.description", "Collect a full set of armor");
		out.accept("advancements.fantasydimensions.dragonscale_set.title", "Scales of Legend");
		out.accept("advancements.fantasydimensions.dragonscale_set.description", "Own a full Dragonscale armor set");
		out.accept("advancements.fantasydimensions.egg.title", "Egg Hunter");
		out.accept("advancements.fantasydimensions.egg.description", "Find a dragon egg");
		out.accept("advancements.fantasydimensions.hatch.title", "It's Hatching!");
		out.accept("advancements.fantasydimensions.hatch.description", "Hatch a dragon from an egg");
		out.accept("advancements.fantasydimensions.ride.title", "Dragon Rider");
		out.accept("advancements.fantasydimensions.ride.description", "Ride your dragon");
		out.accept("advancements.fantasydimensions.fly.title", "Sky Dancer");
		out.accept("advancements.fantasydimensions.fly.description", "Fly through the sky on your dragon");
		out.accept("advancements.fantasydimensions.adult.title", "All Grown Up");
		out.accept("advancements.fantasydimensions.adult.description", "Raise a dragon to adulthood");
		out.accept("advancements.fantasydimensions.breed.title", "A New Generation");
		out.accept("advancements.fantasydimensions.breed.description", "Breed two dragons");
		out.accept("advancements.fantasydimensions.all_dragons.title", "Elemental Family");
		out.accept("advancements.fantasydimensions.all_dragons.description", "Tame a dragon of every element");
		out.accept("advancements.fantasydimensions.altar.title", "The Summoning Stone");
		out.accept("advancements.fantasydimensions.altar.description", "Build an Ancient Altar");
		out.accept("advancements.fantasydimensions.crystal_colossus.title", "Shattered Giant");
		out.accept("advancements.fantasydimensions.crystal_colossus.description", "Defeat the Crystal Colossus");
		out.accept("advancements.fantasydimensions.archmage_veyl.title", "Spell Breaker");
		out.accept("advancements.fantasydimensions.archmage_veyl.description", "Defeat Archmage Veyl");
		out.accept("advancements.fantasydimensions.ancient_dragon.title", "Dragonslayer");
		out.accept("advancements.fantasydimensions.ancient_dragon.description", "Defeat an Ancient Dragon");
		out.accept("advancements.fantasydimensions.all_ancients.title", "Master of the Elements");
		out.accept("advancements.fantasydimensions.all_ancients.description", "Defeat all four Ancient Dragons");
		// END ADVANCEMENTS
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
