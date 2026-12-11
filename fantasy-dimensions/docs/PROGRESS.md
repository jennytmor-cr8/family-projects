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
| 9 | Structures + bosses | ✅ done | 6 bosses (4 Ancient Dragons, Crystal Colossus, Archmage Veyl) with boss bars, 3 phases, special attacks and rewards, summoned by sigils on an Ancient Altar (`CreatureTest`). 8 structure types generated per region with loot chests (`StructureTest`) |
| 10 | Interfaces, sounds, effects | ✅ done | Dragon screen, Arcane Infuser, Runic Coffer, 6 paintings (`MachineTest`); Realm Bestiary + 27 advancements (`BestiaryTest`); 53 original synthesized sound events + 5 original music tracks with region and boss music (`SoundTest`) |
| 11 | Multiplayer + persistence tests | ✅ done | `PersistenceTest`: save, quit and reopen a world (dragon genes, level, name, order, owner, saddle, armor, bag; Bestiary; machines; realm return point). `MultiplayerTest`: real dedicated server over the network (dragon sync, dragon screen, Bestiary sync, realm travel, boss bar). Client code is kept out of the common source set by Loom's split source sets |
| 12 | Final JAR | ✅ done | `./gradlew build` → `build/libs/fantasy-dimensions-1.0.0.jar` (8.8 MB, Fabric API is the only dependency); original mod icon; README with install steps and a survival guide; full client test suite passes (13 tests, 122 checks) |

## Running the checks

```
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
./gradlew runDatagen                       # regenerate models, recipes, tags, lang
FD_TESTS=combat,gameplay xvfb-run -a ./gradlew runClientGameTest
```

`FD_TESTS` picks tests by name (`tour`, `dragons`, `gameplay`, `combat`, `creatures`, `structures`, `machines`, `bestiary`, `sounds`, `persistence`, `multiplayer`); empty runs all. Screenshots land in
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

## Structures

Built by `SkyStructures` while chunks are decorated. Each island is decorated once, by the chunk holding its
center. Trees and plants are kept off structure footprints by the `not_near_structure` placement filter.
Operators can fly to the nearest one with `/fdrealm structure <kind>`.

| Structure | Where | Contents |
| --- | --- | --- |
| Grand Sky Temple | Central island, north of the arrival plaza | Two temple chests, rune blocks |
| Sky Temple | Heartland, Glimmerwood, Ruined Expanse, Cascade Isles | Pillared hall with stepped roof; staffs, crystals, celestium |
| Magic Tower | Glimmerwood, Crystal Isles, Shadow Wilds, Storm Spires, central island | Library, enchanting table, alchemy floor, wizard's chest with a guaranteed staff |
| Dungeon | Ruined Expanse, Shadow Wilds, Frost/Ember Isles, central island | Buried room with a region monster spawner and two chests (chance of a legendary weapon) |
| Abandoned Village | Heartland, Glimmerwood, Ruined Expanse, central island | Four crumbling houses around a well; village chests |
| Dragon Nest | Dragon Peaks (any element), Ember (fire), Frost (ice), Storm (lightning), Cascade (water) | 1–2 dragon eggs, scales, bones, nest chest with treats/saddle |
| Treasure Chamber | Every hidden island high in the sky, some Crystal Isles | Gold vault with three treasure chests (legendary weapon or master staff guaranteed) |
| Boss Arena | Center of every outer region | Rune circle, pillars, Ancient Altar and a chest holding that region's boss sigil |

## Magical machines and paintings

| Block | Recipe | Use |
| --- | --- | --- |
| Arcane Infuser | purple shard over star rune / enchanting table / star rune over 3 polished skystone | Input + catalyst + crystal shard charge (2 infusions per shard) |
| Runic Coffer | polished skystone, star rune, 2 chests, purple shard | 54-slot rune chest, comparator output |

| Infusion (input + catalyst) | Result |
| --- | --- |
| Dragon egg + celestium fragment | Empowered egg (all genes +0.06) |
| Book + any crystal shard | Enchanted book (level 20) |
| Golden apple + celestium fragment | Enchanted golden apple |
| Magmite ingot + dragon scale | 2 dragonsteel ingots |
| Raw stormium + glowstone dust | 2 charged stormium |
| Celestium fragment + amethyst shard | Celestium ingot |
| Dragon treat + gold ingot | 2 dragon scales |

Interactive blocks: click a rune block (or power it with redstone) and it wakes up: it glows brightly, chimes, sparkles,
and the glow ripples through every rune block touching it, then fades after a few seconds (powered runes stay awake).
The Arcane Lamp turns on and off with a click. Animated blocks: Arcane Infuser front, Sky Gateway, Swirl Rune, Vortex.

Paintings (Moonlit Stag, The Starweaver, Glimmerwood Ranger, Wings over the Isles, The Floating Isles, Crystal Grotto)
are in the vanilla `placeable` tag, so a plain painting item hung in survival can pick them.

## Realm Bestiary and advancements

The Realm Bestiary (book + purple crystal shard + feather) has a page for each of the 18 creatures, dragons and bosses.
A page fills in once you get a good look at that creature (within 16 blocks, in sight); until then it only says where
to look. Discoveries are saved on the player, kept through death and synced to their client.

The "Fantasy Dimensions" advancement tab has 27 advancements: exploring, ores up to Dragonsteel, staffs, legendary weapons,
armor sets, eggs, hatching, riding, flying, raising and breeding dragons, the Bestiary, the altar and every boss.
The tree is generated by `tools/gen_advancements.py`. Advancements no vanilla trigger can detect (hatching, flying,
adulthood, infusing, Bestiary progress) are awarded from code through `ModAdvancements.award`.

Test note: a client gametest that sets `/difficulty peaceful` deadlocks in the Fabric test harness while closing the
world, so the tests do not use it.

## Sounds and music

Every creature, dragon, boss, staff, gateway, altar, egg and infuser sound is original: synthesized from oscillators,
noise and filters by `tools/gen_sounds.py` (library: `tools/audiolib.py`), which also writes `sounds.json` and the
subtitles. Equipment, eating and UI clicks still use the vanilla sounds.

Music, composed and rendered by `tools/gen_music.py`:

| Track | Where it plays |
| --- | --- |
| Skyward, Glimmerwood Waltz | Heartland, Glimmerwood, Cascade Isles, hidden islands |
| Crystal Echoes | Crystal Isles, Crystal Caverns, Frost Isles |
| Ancient Embers | Ruined Expanse, Dragon Peaks, Shadow Wilds, Ember Isles, Storm Spires |
| Wings of the Ancients | Any boss fight in the Sky Realm (client mixin on situational music) |
