#!/usr/bin/env python3
"""Generates the Sky Realm's dimension, biome and feature JSON.

Run from the project root:  python3 tools/gen_worldgen.py
Output goes to src/main/resources/data/fantasydimensions (overwritten every run).
"""
import json
import os
import shutil

NS = "fantasydimensions"
ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "data", NS)
WG = os.path.join(ROOT, "worldgen")


def write(rel, obj):
    path = os.path.join(ROOT, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def ns(x):
    return x if ":" in x else f"{NS}:{x}"


def state(name, **props):
    s = {"Name": ns(name)}
    if props:
        s["Properties"] = {k: str(v).lower() for k, v in props.items()}
    return s


def simple(name, **props):
    return {"type": "minecraft:simple_state_provider", "state": state(name, **props)}


CRYSTALS = ["red", "orange", "yellow", "lime", "cyan", "blue", "purple", "pink"]

configured = {}
placed = {}


def cf(name, ftype, config):
    configured[name] = {"type": ftype, "config": config}


def pf(name, feature, placement):
    placed[name] = {"feature": ns(feature), "placement": placement}


# keeps trees, plants and spires off structure footprints (see NotNearStructureFilter)
NOT_NEAR_STRUCTURE = {"type": f"{NS}:not_near_structure"}


def surface(count, extra=None):
    p = [{"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
         {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"}, {"type": "minecraft:biome"},
         NOT_NEAR_STRUCTURE]
    return p + (extra or [])


def rarity(chance):
    return {"type": "minecraft:rarity_filter", "chance": chance}


def height(lo, hi, kind="uniform"):
    return {"type": "minecraft:height_range",
            "height": {"type": f"minecraft:{kind}", "min_inclusive": {"absolute": lo}, "max_inclusive": {"absolute": hi}}}


def survives(block):
    return {"type": "minecraft:block_predicate_filter",
            "predicate": {"type": "minecraft:would_survive", "state": state(block)}}


def patch(count, spread=6, y_spread=2):
    """Scatter: N attempts around an anchor (26.x style; replaces random_patch)."""
    return [{"type": "minecraft:count", "count": count},
            {"type": "minecraft:random_offset",
             "xz_spread": {"type": "minecraft:trapezoid", "min": -spread, "max": spread, "plateau": 0},
             "y_spread": {"type": "minecraft:trapezoid", "min": -y_spread, "max": y_spread, "plateau": 0}},
            {"type": "minecraft:block_predicate_filter",
             "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}},
            NOT_NEAR_STRUCTURE]


# ----------------------------------------------------------------------------- trees
BELOW_TRUNK = {"type": "minecraft:rule_based_state_provider", "rules": [{
    "if_true": {"type": "minecraft:not", "predicate": {"type": "minecraft:matching_block_tag",
                                                          "tag": "minecraft:cannot_replace_below_tree_trunk"}},
    "then": simple("sky_dirt")}]}

cf("lumiblossom_tree", "minecraft:tree", {
    "below_trunk_provider": BELOW_TRUNK,
    "decorators": [{
        "type": "minecraft:attached_to_leaves", "probability": 0.22, "exclusion_radius_xz": 1, "exclusion_radius_y": 0,
        "required_empty_blocks": 1, "directions": ["down"], "block_provider": simple("lumi_lantern")}],
    "foliage_placer": {"type": "minecraft:cherry_foliage_placer", "corner_hole_chance": 0.25,
                       "hanging_leaves_chance": 0.2, "hanging_leaves_extension_chance": 0.4, "height": 5,
                       "offset": 0, "radius": 4, "wide_bottom_layer_hole_chance": 0.25},
    "foliage_provider": simple("lumiblossom_leaves", distance=7, persistent=False, waterlogged=False),
    "ignore_vines": True,
    "minimum_size": {"type": "minecraft:two_layers_feature_size", "upper_size": 2},
    "trunk_placer": {"type": "minecraft:cherry_trunk_placer", "base_height": 7,
                     "branch_count": {"type": "minecraft:weighted_list", "distribution": [
                         {"data": 1, "weight": 1}, {"data": 2, "weight": 2}, {"data": 3, "weight": 1}]},
                     "branch_end_offset_from_top": {"type": "minecraft:uniform", "min_inclusive": -1, "max_inclusive": 0},
                     "branch_horizontal_length": {"type": "minecraft:uniform", "min_inclusive": 2, "max_inclusive": 4},
                     "branch_start_offset_from_top": {"min_inclusive": -4, "max_inclusive": -3},
                     "height_rand_a": 2, "height_rand_b": 0},
    "trunk_provider": simple("lumiblossom_log", axis="y"),
})

cf("glimmerwood_tree", "minecraft:tree", {
    "below_trunk_provider": BELOW_TRUNK,
    "decorators": [],
    "foliage_placer": {"type": "minecraft:fancy_foliage_placer", "height": 4, "offset": 4, "radius": 2},
    "foliage_provider": simple("glimmerwood_leaves", distance=7, persistent=False, waterlogged=False),
    "ignore_vines": True,
    "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 0, "min_clipped_height": 4, "upper_size": 0},
    "trunk_placer": {"type": "minecraft:fancy_trunk_placer", "base_height": 5, "height_rand_a": 9, "height_rand_b": 0},
    "trunk_provider": simple("glimmerwood_log", axis="y"),
})

for tree, sapling in [("lumiblossom_tree", "lumiblossom_sapling"), ("glimmerwood_tree", "glimmerwood_sapling")]:
    for density, name in [(1, "sparse"), (3, "normal"), (8, "dense")]:
        pf(f"{tree}_{name}", tree, surface(density, [survives(sapling)]))
    pf(f"{tree}_rare", tree, [rarity(3)] + surface(1, [survives(sapling)]))

# ----------------------------------------------------------------------------- plants
for plant in ["glimmer_bloom", "sky_fern", "duskcap", "frostbell", "emberbloom"]:
    cf(plant, "minecraft:simple_block", {"to_place": simple(plant)})
for plant, n, tries in [("glimmer_bloom", 2, 12), ("sky_fern", 3, 24), ("duskcap", 3, 16), ("frostbell", 2, 12),
                        ("emberbloom", 2, 12)]:
    pf(f"patch_{plant}", plant, surface(n) + patch(tries) + [survives(plant)])

cf("short_grass", "minecraft:simple_block", {"to_place": simple("minecraft:short_grass")})
pf("patch_short_grass", "short_grass", surface(4) + patch(24) + [survives("minecraft:short_grass")])

# ----------------------------------------------------------------------------- ores
STONES = "fantasydimensions:sky_ore_replaceables"


def ore(name, block, size, count, lo=30, hi=230, air=0.0):
    cf(name, "minecraft:ore", {"discard_chance_on_air_exposure": air, "size": size, "targets": [
        {"state": state(block), "target": {"predicate_type": "minecraft:tag_match", "tag": STONES}}]})
    pf(name, name, [{"type": "minecraft:count", "count": count}, {"type": "minecraft:in_square"},
                    height(lo, hi), {"type": "minecraft:biome"}])


ore("ore_moonsilver", "moonsilver_ore", 9, 14)
ore("ore_aquamarine", "aquamarine_ore", 6, 7)
ore("ore_frostite", "frostite_ore", 7, 9)
ore("ore_magmite", "magmite_ore", 7, 9)
ore("ore_stormium", "stormium_ore", 7, 9)
ore("ore_stormium_rare", "stormium_ore", 5, 3)
ore("ore_umbrite", "umbrite_ore", 5, 5, air=0.4)
ore("ore_celestium", "celestium_ore", 3, 2, air=0.6)
ore("ore_celestium_hidden", "celestium_ore", 4, 8, lo=190, hi=250)

# ----------------------------------------------------------------------------- spires & decorations


def weighted(names):
    return {"type": "minecraft:weighted_state_provider",
            "entries": [{"data": state(n), "weight": 1} for n in names]}


cf("crystal_spire", f"{NS}:spire", {"body": weighted([f"{c}_crystal_block" for c in CRYSTALS]),
                                     "height": {"type": "minecraft:uniform", "min_inclusive": 5, "max_inclusive": 14},
                                     "radius": {"type": "minecraft:uniform", "min_inclusive": 1, "max_inclusive": 2},
                                     "tilt": 4.0})
pf("crystal_spire", "crystal_spire", [rarity(2)] + surface(1))
cf("surface_crystal_cluster", "minecraft:simple_block",
   {"to_place": {"type": "minecraft:weighted_state_provider", "entries": [
       {"data": state(f"{c}_crystal_cluster", facing="up", waterlogged=False), "weight": 1} for c in CRYSTALS]}})
pf("surface_crystal_cluster", "surface_crystal_cluster", surface(3) + patch(6, 4, 1))
cf("cave_crystals", f"{NS}:cave_crystals", {})
pf("cave_crystals", "cave_crystals", [{"type": "minecraft:count", "count": 6}, height(40, 190), {"type": "minecraft:biome"}])

cf("ice_spire", f"{NS}:spire", {"body": weighted(["minecraft:packed_ice", "minecraft:blue_ice", "minecraft:packed_ice"]),
                                 "height": {"type": "minecraft:uniform", "min_inclusive": 6, "max_inclusive": 16},
                                 "radius": {"type": "minecraft:uniform", "min_inclusive": 1, "max_inclusive": 3},
                                 "tilt": 2.0})
pf("ice_spire", "ice_spire", [rarity(2)] + surface(1))
cf("shadow_spire", f"{NS}:spire", {"body": weighted(["shadowstone", "minecraft:obsidian", "minecraft:crying_obsidian"]),
                                    "height": {"type": "minecraft:uniform", "min_inclusive": 5, "max_inclusive": 13},
                                    "radius": {"type": "minecraft:uniform", "min_inclusive": 1, "max_inclusive": 2},
                                    "tilt": 5.0})
pf("shadow_spire", "shadow_spire", surface(1))
cf("storm_needle", f"{NS}:spire", {"body": weighted(["stormstone", "minecraft:tuff", "stormstone"]),
                                    "height": {"type": "minecraft:uniform", "min_inclusive": 8, "max_inclusive": 22},
                                    "radius": {"type": "minecraft:uniform", "min_inclusive": 1, "max_inclusive": 2},
                                    "tilt": 1.0})
pf("storm_needle", "storm_needle", surface(1))
cf("basalt_spire", f"{NS}:spire", {"body": weighted(["minecraft:basalt", "minecraft:blackstone", "emberstone"]),
                                    "height": {"type": "minecraft:uniform", "min_inclusive": 4, "max_inclusive": 10},
                                    "radius": {"type": "minecraft:uniform", "min_inclusive": 1, "max_inclusive": 3},
                                    "tilt": 3.0})
pf("basalt_spire", "basalt_spire", surface(1))
cf("rock_spire", f"{NS}:spire", {"body": weighted(["skystone", "minecraft:stone", "minecraft:andesite"]),
                                  "height": {"type": "minecraft:uniform", "min_inclusive": 6, "max_inclusive": 14},
                                  "radius": {"type": "minecraft:uniform", "min_inclusive": 2, "max_inclusive": 3},
                                  "tilt": 3.0})
pf("rock_spire", "rock_spire", [rarity(2)] + surface(1))
cf("hanging_island_spike", f"{NS}:spire", {"body": weighted(["skystone"]),
                                            "height": {"type": "minecraft:uniform", "min_inclusive": 4, "max_inclusive": 9},
                                            "radius": {"type": "minecraft:uniform", "min_inclusive": 1, "max_inclusive": 2},
                                            "hanging": True})

cf("ruins", f"{NS}:ruins", {})
pf("ruins", "ruins", surface(2))
pf("ruins_sparse", "ruins", [rarity(4)] + surface(1))

cf("magma_patch", "minecraft:simple_block", {"to_place": simple("minecraft:magma_block")})
pf("magma_patch", "magma_patch", surface(3) + [{"type": "minecraft:random_offset",
                                                  "xz_spread": 0, "y_spread": -1}])

# ----------------------------------------------------------------------------- biomes
STEPS = 11


def features(**by_step):
    order = ["raw_generation", "lakes", "local_modifications", "underground_structures", "surface_structures",
             "strongholds", "underground_ores", "underground_decoration", "fluid_springs", "vegetal_decoration",
             "top_layer_modification"]
    out = [[] for _ in range(STEPS)]
    for step, feats in by_step.items():
        # every biome must list shared features in one global order, otherwise the game finds an order cycle
        rank = {ns(n): i for i, n in enumerate(placed)}
        ids = [ns(f) if not f.startswith("minecraft:") else f for f in feats]
        out[order.index(step)] = sorted(ids, key=lambda f: rank.get(f, -1))
    return out


SPAWNS = {
    "heartland": {"creature": [("lumifawn", 8, 2, 4), ("sky_ray", 3, 1, 2)], "ambient": [("glimmer_moth", 6, 2, 4)]},
    "glimmerwood": {"creature": [("lumifawn", 10, 2, 4)], "ambient": [("glimmer_moth", 10, 3, 5)]},
    "crystal_isles": {"creature": [("crystal_golem", 4, 1, 1), ("sky_ray", 3, 1, 2)], "ambient": [("glimmer_moth", 4, 1, 3)]},
    "crystal_caverns": {"creature": [("crystal_golem", 6, 1, 2)], "monster": [("shade_wraith", 4, 1, 2)]},
    "ruined_expanse": {"monster": [("ruin_sentinel", 6, 1, 1), ("shade_wraith", 4, 1, 2)]},
    "cascade_isles": {"creature": [("water_dragon", 2, 1, 1), ("sky_ray", 6, 1, 3), ("lumifawn", 4, 2, 3)]},
    "dragon_peaks": {"creature": [("fire_dragon", 3, 1, 1), ("ice_dragon", 3, 1, 1), ("lightning_dragon", 3, 1, 1),
                                  ("water_dragon", 3, 1, 1)]},
    "shadow_wilds": {"monster": [("shade_wraith", 10, 1, 3), ("ember_imp", 2, 1, 2)]},
    "frost_isles": {"creature": [("ice_dragon", 2, 1, 1)], "monster": [("frost_wolf", 10, 2, 4)]},
    "ember_isles": {"creature": [("fire_dragon", 2, 1, 1)], "monster": [("ember_imp", 10, 2, 4)]},
    "storm_spires": {"creature": [("lightning_dragon", 2, 1, 1), ("sky_ray", 4, 1, 2)], "monster": [("ruin_sentinel", 3, 1, 1)]},
    "hidden_isles": {"creature": [("lumifawn", 6, 2, 3), ("crystal_golem", 2, 1, 1)], "ambient": [("glimmer_moth", 8, 2, 4)]},
}


# original tracks (tools/gen_music.py): calm and waltz, crystal, dark
REGION_MUSIC = {r: "fantasydimensions:music.realm_calm" for r in ["heartland", "glimmerwood", "cascade_isles", "hidden_isles"]}
REGION_MUSIC.update({r: "fantasydimensions:music.realm_crystal" for r in ["crystal_isles", "crystal_caverns", "frost_isles"]})
REGION_MUSIC.update({r: "fantasydimensions:music.realm_dark" for r in ["ruined_expanse", "dragon_peaks", "shadow_wilds",
                                                                       "ember_isles", "storm_spires"]})


def biome(name, sky, fog, grass, foliage, water="#3fd6ff", temp=0.7, downfall=0.5, precip=True,
          particles=None, music=None, light=None, **feats):
    spawns = SPAWNS.get(name)
    attrs = {
        "minecraft:visual/sky_color": sky,
        "minecraft:visual/fog_color": fog,
        "minecraft:visual/water_fog_color": "#1e7fbf",
    }
    if particles:
        attrs["minecraft:visual/ambient_particles"] = particles
    if light:
        attrs["minecraft:visual/ambient_light_color"] = light
    attrs["minecraft:audio/background_music"] = {"default": {
        "min_delay": 1200, "max_delay": 6000, "sound": music or REGION_MUSIC[name]}}
    write(f"worldgen/biome/{name}.json", {
        "attributes": attrs,
        "carvers": [],
        "downfall": downfall,
        "effects": {"grass_color": grass, "foliage_color": foliage, "water_color": water},
        "features": features(**feats),
        "has_precipitation": precip,
        "spawn_costs": {},
        "spawners": dict({k: [] for k in ["ambient", "axolotls", "creature", "misc", "monster",
                                          "underground_water_creature", "water_ambient", "water_creature"]},
                         **{cat: [{"type": ns(t), "weight": w, "minCount": a, "maxCount": b} for (t, w, a, b) in lst]
                            for cat, lst in (spawns or {}).items()}),
        "temperature": temp,
    })


SPARKLE = [{"particle": {"type": "minecraft:end_rod"}, "probability": 0.0008}]
COMMON_ORES = ["ore_moonsilver"]

biome("heartland", "#86b2ff", "#dccdff", "#5ee8a0", "#59d98f",
      particles=SPARKLE,
      underground_ores=COMMON_ORES,
      vegetal_decoration=["lumiblossom_tree_normal", "glimmerwood_tree_rare", "patch_glimmer_bloom",
                          "patch_sky_fern", "patch_short_grass"])
biome("glimmerwood", "#7aa0ff", "#b6f0e2", "#3fdcb4", "#2fc7a6",
      particles=[{"particle": {"type": "minecraft:end_rod"}, "probability": 0.002}],
      underground_ores=COMMON_ORES + ["ore_aquamarine"],
      vegetal_decoration=["glimmerwood_tree_dense", "lumiblossom_tree_sparse", "patch_glimmer_bloom",
                          "patch_sky_fern", "patch_short_grass"])
biome("crystal_isles", "#a090ff", "#e6cfff", "#9fffd0", "#8df0c0",
      particles=[{"particle": {"type": "minecraft:wax_off"}, "probability": 0.001}],
      underground_ores=COMMON_ORES + ["ore_stormium_rare"],
      local_modifications=["crystal_spire"],
      vegetal_decoration=["surface_crystal_cluster", "patch_glimmer_bloom", "patch_short_grass"])
biome("crystal_caverns", "#a090ff", "#3a1d58", "#9fffd0", "#8df0c0",
      particles=[{"particle": {"type": "minecraft:wax_off"}, "probability": 0.004}],
      underground_ores=COMMON_ORES + ["ore_stormium_rare"],
      underground_decoration=["cave_crystals"])
biome("ruined_expanse", "#9ab0d0", "#d8d0b8", "#8fcf70", "#7fbf60",
      underground_ores=COMMON_ORES + ["ore_celestium"],
      surface_structures=["ruins"],
      vegetal_decoration=["lumiblossom_tree_rare", "patch_short_grass", "patch_sky_fern"])
biome("cascade_isles", "#70b8ff", "#c4eaff", "#60e890", "#50d880", water="#30e0ff", downfall=0.9,
      underground_ores=COMMON_ORES + ["ore_aquamarine"],
      vegetal_decoration=["glimmerwood_tree_normal", "patch_glimmer_bloom", "patch_short_grass", "patch_sky_fern"])
biome("dragon_peaks", "#a0a8c8", "#c8c0d0", "#88b070", "#78a060", temp=0.5,
      underground_ores=COMMON_ORES + ["ore_aquamarine", "ore_stormium_rare"],
      local_modifications=["rock_spire"],
      vegetal_decoration=["patch_short_grass"])
biome("shadow_wilds", "#3a2458", "#24142e", "#7a40a0", "#6a3090", water="#4a2a7a",
      particles=[{"particle": {"type": "minecraft:portal"}, "probability": 0.004}],
      light="#2a1a3a",
      underground_ores=COMMON_ORES + ["ore_umbrite"],
      local_modifications=["shadow_spire"],
      vegetal_decoration=["patch_duskcap"])
biome("frost_isles", "#b8d8ff", "#eaf4ff", "#a0d8d0", "#90c8c0", water="#7fd4ff", temp=-0.5, downfall=0.6,
      particles=[{"particle": {"type": "minecraft:snowflake"}, "probability": 0.003}],
      underground_ores=COMMON_ORES + ["ore_frostite"],
      local_modifications=["ice_spire"],
      vegetal_decoration=["patch_frostbell"],
      top_layer_modification=["minecraft:freeze_top_layer"])
biome("ember_isles", "#c06040", "#5a2418", "#a07040", "#906030", temp=2.0, downfall=0.0, precip=False,
      particles=[{"particle": {"type": "minecraft:white_ash"}, "probability": 0.02},
                 {"particle": {"type": "minecraft:lava"}, "probability": 0.0004}],
      underground_ores=COMMON_ORES + ["ore_magmite"],
      local_modifications=["basalt_spire"],
      vegetal_decoration=["patch_emberbloom"])
biome("storm_spires", "#607090", "#8890a8", "#7f9a8a", "#6f8a7a", temp=0.6, downfall=1.0,
      particles=[{"particle": {"type": "minecraft:electric_spark"}, "probability": 0.004}],
      underground_ores=COMMON_ORES + ["ore_stormium"],
      local_modifications=["storm_needle"],
      vegetal_decoration=["patch_short_grass"])
biome("hidden_isles", "#c8b8ff", "#ffe8ff", "#7ff0b8", "#6fe0a8",
      particles=[{"particle": {"type": "minecraft:end_rod"}, "probability": 0.004}],
      underground_ores=["ore_celestium_hidden"],
      vegetal_decoration=["lumiblossom_tree_sparse", "patch_glimmer_bloom"])

# ----------------------------------------------------------------------------- dimension
write("dimension_type/sky_realm.json", {
    "ambient_light": 0.06,
    "attributes": {
        "minecraft:audio/ambient_sounds": {"mood": {"block_search_extent": 8, "offset": 2.0,
                                                    "sound": "minecraft:ambient.cave", "tick_delay": 6000}},
        "minecraft:gameplay/bed_rule": {"can_set_spawn": "always", "can_sleep": "when_dark",
                                        "error_message": {"translate": "block.minecraft.bed.no_sleep"}},
        "minecraft:gameplay/respawn_anchor_works": False,
        "minecraft:visual/cloud_color": "#ccfff4ff",
        "minecraft:visual/cloud_height": 66.0,
        "minecraft:visual/fog_color": "#d8c8ff",
        "minecraft:visual/sky_color": "#86b2ff",
    },
    "coordinate_scale": 1.0,
    "default_clock": "minecraft:overworld",
    "has_ceiling": False,
    "has_ender_dragon_fight": False,
    "has_skylight": True,
    "height": 320,
    "infiniburn": "#minecraft:infiniburn_overworld",
    "logical_height": 320,
    "min_y": 0,
    "monster_spawn_block_light_limit": 0,
    "monster_spawn_light_level": {"type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 7},
    "timelines": "#minecraft:in_overworld",
})

REGIONS = ["heartland", "glimmerwood", "crystal_isles", "ruined_expanse", "cascade_isles", "dragon_peaks",
           "shadow_wilds", "frost_isles", "ember_isles", "storm_spires"]
write("dimension/sky_realm.json", {
    "type": f"{NS}:sky_realm",
    "generator": {
        "type": f"{NS}:sky_realm",
        "biome_source": {
            "type": f"{NS}:sky_realm",
            "regions": {r: f"{NS}:{r}" for r in REGIONS},
            "crystal_caverns": f"{NS}:crystal_caverns",
            "hidden_isles": f"{NS}:hidden_isles",
        },
    },
})

write("tags/block/sky_ore_replaceables.json", {"values": [
    f"{NS}:skystone", f"{NS}:shadowstone", f"{NS}:rimestone", f"{NS}:emberstone", f"{NS}:stormstone",
    "minecraft:calcite", "minecraft:stone"]})
write("tags/worldgen/biome/sky_realm.json", {"values": [f"{NS}:{r}" for r in REGIONS] +
                                              [f"{NS}:crystal_caverns", f"{NS}:hidden_isles"]})

# ----------------------------------------------------------------------------- flush features
for sub in ["configured_feature", "placed_feature"]:
    shutil.rmtree(os.path.join(WG, sub), ignore_errors=True)
for name, obj in configured.items():
    write(f"worldgen/configured_feature/{name}.json", obj)
for name, obj in placed.items():
    write(f"worldgen/placed_feature/{name}.json", obj)

print(f"wrote {len(configured)} configured features, {len(placed)} placed features, 12 biomes, dimension")
