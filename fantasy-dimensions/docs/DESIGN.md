# Fantasy Dimensions — Design

Target: **Minecraft Java 26.2**, **Fabric**. Verified toolchain (Dec 2026):

| Component | Version | Source |
| --- | --- | --- |
| Minecraft | 26.2 (release 2026-06-16) | piston-meta.mojang.com |
| Java | 25 (required by 26.2's `javaVersion`) | 26.2 version json |
| Fabric Loader | 0.20.1 | meta.fabricmc.net |
| Fabric API | 0.161.1+26.2 | maven.fabricmc.net |
| Fabric Loom | 1.20.1 (plugin id `net.fabricmc.fabric-loom`, no remapping: 26.x ships unobfuscated) | maven.fabricmc.net |
| Gradle | 9.9.4 (Loom 1.20.1 needs ≥ 9.9.0) | services.gradle.org |

Mod id: `fantasydimensions`. Package: `com.family.fantasydimensions`.

## How the player gets in (survival)

1. Craft a **Sky Gateway** in the Overworld (obsidian, amethyst shards, ender pearl, diamond).
2. Place it and right-click → travel to **the Sky Realm**. A return gateway is built where you land.
3. Everything else (ores, crystals, eggs, weapons, staffs, armor, blocks, paintings) is obtained inside the Realm by mining, crafting, the Arcane Infuser, loot chests and bosses.

## The Sky Realm (dimension `fantasydimensions:sky_realm`)

Custom chunk generator (`SkyRealmChunkGenerator`) + custom biome source driven by one shared layout
(`SkyRealmLayout`), so terrain, biome and structures always agree.

* A **giant central island** (radius ≈ 170) at the origin: the Heartland.
* Around it, large **regions** (Voronoi cells, ≈ 420 blocks), each a different region type.
* Each region is filled with **floating islands** (cells ≈ 72 blocks) with region-specific shape,
  top block, stone, ores, features, creatures and structures.

| Region (biome) | Look | Resources | Creatures | Structures (boss arena sigil) |
| --- | --- | --- | --- | --- |
| Heartland (central island) | sky grass, pink glowing lumiblossom trees (ref. image 4) | moonsilver | Lumifawn, Sky Ray, Glimmer Moth | Grand Sky Temple, village, tower and dungeon at the centre; temples, villages, towers |
| Glimmerwood | dense magic forest, glowing flora | moonsilver, aquamarine | Lumifawn, Glimmer Moth | magic towers, villages, temples (crystal) |
| Crystal Isles | crystal spires and crystal caves (ref. image 6) | all 8 crystals, stormium | Crystal Golem, Sky Ray | towers, treasure chambers (crystal) |
| Crystal Caverns | glowing crystal caves under islands | crystals | Crystal Golem, Shade Wraith | — |
| Ruined Expanse | broken pillars, ancient ruins | celestium (rare), moonsilver | Ruin Sentinel, Shade Wraith | temples, abandoned villages, dungeons (shadow) |
| Cascade Isles | lakes and waterfalls pouring off islands | aquamarine | Water Dragon, Sky Ray, Lumifawn | temples, water dragon nests (abyss) |
| Dragon Peaks | tall jagged spires | all ores | wild dragons of every element | dragon nests (a random Ancient Dragon) |
| Shadow Wilds (monster territory) | dark soil, purple fungus | umbrite | Shade Wraith, Ember Imp | dungeons, towers (shadow) |
| Frost Isles | snow, ice, rimestone | frostite | Frost Wolf, Ice Dragon | ice nests, dungeons (glacier) |
| Ember Isles | emberstone, magma | magmite | Ember Imp, Fire Dragon | fire nests, dungeons (inferno) |
| Storm Spires | high stormstone towers | stormium | Lightning Dragon, Sky Ray, Ruin Sentinel | towers, lightning nests (tempest) |
| Hidden Isles (secret) | small islands very high up | celestium, loot | Lumifawn, Glimmer Moth, Crystal Golem | a treasure chamber on every one |

Every outer region has a **boss arena** at its centre: a rune circle with an Ancient Altar and a chest holding that
region's boss sigil. Bosses: Ancient Inferno / Glacier / Tempest / Abyss Dragons, Crystal Colossus, Archmage Veyl.

## Materials (ore → raw → processed)

| Tier | Material | Ore found in | Raw drop | Processed | Used for |
| --- | --- | --- | --- | --- | --- |
| 1 | Moonsilver | skystone everywhere | raw moonsilver | moonsilver ingot | basic tools, armor, apprentice staffs, saddles |
| 2 | Aquamarine | Cascade, Glimmerwood | aquamarine shard | polished aquamarine | water weapons, water dragon armor |
| 2 | Glimmer crystals (8 colors) | Crystal Isles | crystal shards | — | staff gems, lamps, decorative |
| 3 | Frostite | Frost Isles | frost shard | frostite ingot | Frost Knight armor, frost weapons/staffs |
| 3 | Magmite | Ember Isles | magmite chunk | magmite ingot | Infernal armor, fire weapons |
| 3 | Stormium | Storm Spires, Crystal Isles | raw stormium | charged stormium | lightning weapons/staffs |
| 4 | Umbrite | Shadow Wilds (deep) | umbrite shard | umbrite ingot | Void armor, dark staffs, spear |
| 5 | Dragonsteel | alloy (infuser) | — | dragonsteel ingot | dragon armor, legendary weapons |
| 6 | Celestium | rare in ruins / hidden isles | celestium fragment | celestium ingot | legendary weapons |

Plus dragon scales (shed by grown dragons, dropped by Ancient Dragons) and boss sigils.

## Reference image → in-game content (all obtainable in survival)

1. **Weapons** — Frostbite Blade, Tidecutter Greatsword, Magma Cleaver, Skyshatter (legendary white
   greatsword with red gem), Nightspire Halberd (dark spiked spear), Galewind Katana, Stormrune
   Greatsword, Bonecaller Scepter (gold skull staff), Moonsilver Battleaxe, Starfall Hammer.
2. **Staffs (24)** — 8 families × 3 colors, each family has its own spell, each color its own element:
   lantern-cube, bottle-lantern, serpent-hook, snowflake, orbit, winged-gem, rune-frame, apprentice.
3. **Armor** — Infernal (black/gold), Void (purple), Frost Knight (white with blue crystal plumes);
   plus Moonsilver and Dragonscale sets.
4. **Floating islands** — the dimension itself; lumiblossom trees; Sky Temple; spire towers.
5. **Rune blocks** — swirl/sun/tree/knot/star/eye rune blocks (they wake and ripple when touched), rune glass +
   panes, six original paintings (Moonlit Stag, The Starweaver wizard, Glimmerwood Ranger archer and more),
   the Arcane Infuser (dark machine with pink sparks), the Vortex Block (crystal cube).
6. **Crystal caves** — glowing crystal clusters and hanging crystals in 8 colors.

## Systems

* **Dragons** — eggs (nests, bosses, breeding), incubator, 4 growth stages, genes, levels, orders, riding and
  flight, breath and element abilities, saddle and armor, carrying bag and chest delivery, management screen.
* **Magic and combat** — legendary weapons with powers, 24 staffs, bows, 5 armor sets with set bonuses.
* **Arcane Infuser** — crystal-powered infusions (dragonsteel, empowered eggs, enchanted books ...).
* **Realm Bestiary** — encyclopedia filled in by seeing creatures; 27 advancements.
* **Sound** — every creature, dragon, boss and spell voice and all music are original, synthesized by the tools in
  `tools/`.
* **Multiplayer** — all state lives on the server and syncs to clients (entity data, menus, attachments).

## Milestones

See `docs/PROGRESS.md` for status. A feature is only "done" when it compiles, works in game, and has
real (non-placeholder) assets.
