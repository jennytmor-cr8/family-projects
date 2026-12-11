# Progress

| # | Milestone | Status | Notes |
| --- | --- | --- | --- |
| 1 | Fabric project set up and tested | ✅ done | Builds a jar; client launches headless (Xvfb + Mesa GL 4.5) |
| 2 | Dimension + world generation | ✅ done | Sky Realm: 12 regions of floating islands; `VisualTourTest` screenshots each region |
| 3 | Blocks, ores, materials | ✅ done | 8 ores, alloys, crystals, rune blocks, woods, stones; recipes + loot by datagen |
| 4 | Basic creatures | ✅ done | 8 original mobs (Lumifawn, Sky Ray, Glimmer Moth, Crystal Golem, Ember Imp, Shade Wraith, Frost Wolf, Ruin Sentinel): own models, animations, glow, sounds, loot, spawn eggs, biome spawns; `CreatureTest` |
| 5 | Dragons + models | ✅ done | 4 elements, 4 growth stages, own models/animations; `DragonShowcaseTest` |
| 6 | Dragon riding, flight, combat | ✅ done | Ride, fly, breath (R), ability (G), orders, guard/gather; `DragonGameplayTest` |
| 7 | Breeding + growth | ✅ done | Eggs, incubator, genes + mutation, growth, levels, management screen |
| 8 | Weapons, armor, magic | ✅ done | 10 legendary weapons with powers, 24 staffs (8 kinds), 2 bows, spear/tools, 5 armor sets with set bonuses; `CombatTest` |
| 9 | Structures + bosses | ⏳ | Bosses done: 4 Ancient Dragons, Crystal Colossus, Archmage Veyl. Each has a boss bar, 3 phases, special attacks and rewards, and is summoned with a sigil on an Ancient Altar (`CreatureTest`). Structures still to do |
| 10 | Interfaces, sounds, effects | ⏳ | Dragon screen done; encyclopedia, sounds, music to do |
| 11 | Multiplayer + persistence tests | ⏳ | Dragon data save/load round-trip tested |
| 12 | Final JAR | ⬜ | |

## Running the checks

```
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
./gradlew runDatagen                       # regenerate models, recipes, tags, lang
FD_TESTS=combat,gameplay xvfb-run -a ./gradlew runClientGameTest
```

`FD_TESTS` picks tests by name (`tour`, `dragons`, `gameplay`, `combat`, `creatures`); empty runs all. Screenshots land in
`build/run/clientGameTest/screenshots`.

## Getting the combat items in survival

| Item | How |
| --- | --- |
| Dragon Scale | Dropped by wild dragons; tamed adolescent/adult dragons shed one now and then |
| Dragonsteel Ingot | 4 Dragon Scales + Magmite Ingot (shapeless) |
| Legendary weapons | Crafted from the realm's metals + a crystal shard (see recipe book) |
| Staffs | Stick + coloured crystal shard (+ a core item per staff kind: lantern, glass bottle, aquamarine, frost shard, umbrite shard, metal ingot, celestium ingot) |
| Armor sets | Usual armor shapes from Moonsilver, Magmite (Infernal Knight), Frostite (Frost Knight), Umbrite (Void Knight) or Dragon Scales |

## Creatures and bosses

| Creature | Where | Behaviour | Drops |
| --- | --- | --- | --- |
| Lumifawn | Heartland, Glimmerwood, Cascade, Hidden Isles | Peaceful; breed with glow/sweet berries | Leather, glow berries, pink crystal |
| Sky Ray | Heartland, Crystal Isles, Cascade, Storm Spires | Peaceful glider | Phantom membrane, aquamarine |
| Glimmer Moth | Glimmerwood, Heartland, Crystal/Hidden Isles | Ambient | Glowstone dust, yellow crystal |
| Crystal Golem | Crystal Isles/Caverns | Neutral: fights back when hit | Purple crystal, celestium fragment |
| Ember Imp | Ember Isles, Shadow Wilds | Hostile, throws fire bolts | Magmite chunk, blaze powder |
| Shade Wraith | Shadow Wilds, Ruins, Caverns | Hostile in the dark; its touch withers | Umbrite shard, ender pearl |
| Frost Wolf | Frost Isles | Hostile in packs, slows | Frost shard, leather, bone |
| Ruin Sentinel | Ruined Expanse, Storm Spires | Hostile; ground-slam knockback | Moonsilver nuggets, iron, raw stormium |

| Boss | Sigil recipe (gold ingots in the corners) | Rewards |
| --- | --- | --- |
| Ancient Inferno / Glacier / Tempest / Abyss Dragon | 4 Dragon Scales around a Magmite Ingot / Frostite Ingot / Charged Stormium / Polished Aquamarine | Dragon egg with excellent genes, 10–16 scales, celestium, element weapon |
| Crystal Colossus | 4 purple crystal shards around a Celestium Fragment | Shards of every colour, celestium, Skyshatter, white runeframe staff |
| Archmage Veyl | 4 Umbrite Shards around an Eye of Ender | Umbrite, Bonecaller Scepter, gold wingstone and purple orbit staffs |

The Ancient Altar is crafted from Celestium Fragments, a Star Rune Block, an Eye of Ender and Polished Skystone.
Use a sigil on it to summon that boss. Only one boss can be awake within 64 blocks of the altar.
