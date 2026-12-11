#!/usr/bin/env python3
"""Writes the Fantasy Dimensions advancement tree, its background texture, and the matching lang lines in ExtraLang.

Run from the project root:  python3 tools/gen_advancements.py
"""
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(__file__))
from texlib import *  # noqa

ROOT = os.path.join(os.path.dirname(__file__), "..")
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "fantasydimensions", "advancement")
TEX = os.path.join(ROOT, "src", "main", "resources", "assets", "fantasydimensions", "textures", "gui", "advancements",
                   "backgrounds")
LANG = os.path.join(ROOT, "src", "client", "java", "com", "family", "fantasydimensions", "client", "datagen", "lang",
                    "ExtraLang.java")
NS = "fantasydimensions"
ELEMENTS = ["fire", "ice", "lightning", "water"]
ANCIENT = ["ancient_inferno", "ancient_glacier", "ancient_tempest", "ancient_abyss"]


def has(*items):
    """inventory_changed: holding all of the given items at once."""
    return {"trigger": "minecraft:inventory_changed",
            "conditions": {"items": [{"items": i if ":" in i else f"{NS}:{i}"} for i in items]}}


def killed(entity):
    return {"trigger": "minecraft:player_killed_entity", "conditions": {"entity": [
        {"condition": "minecraft:entity_properties", "entity": "this",
         "predicate": {"minecraft:entity_type": f"{NS}:{entity}"}}]}}


def riding(entity):
    return {"trigger": "minecraft:started_riding", "conditions": {"player": [
        {"condition": "minecraft:entity_properties", "entity": "this",
         "predicate": {"minecraft:vehicle": {"minecraft:entity_type": f"{NS}:{entity}"}}}]}}


def tamed(entity):
    return {"trigger": "minecraft:tame_animal", "conditions": {"entity": [
        {"condition": "minecraft:entity_properties", "entity": "this",
         "predicate": {"minecraft:entity_type": f"{NS}:{entity}"}}]}}


def bred(entity):
    return {"trigger": "minecraft:bred_animals", "conditions": {"parent": [
        {"condition": "minecraft:entity_properties", "entity": "this",
         "predicate": {"minecraft:entity_type": f"{NS}:{entity}"}}]}}


IMPOSSIBLE = {"trigger": "minecraft:impossible"}  # granted from code (ModAdvancements.award)

# id, parent, icon, title, description, frame, criteria dict, any_of (True = any criterion completes it)
TREE = [
    ("root", None, "sky_gateway", "Fantasy Dimensions", "Floating islands, dragons and ancient magic await",
     "task", {"tick": {"trigger": "minecraft:tick"}}, True),
    ("enter_realm", "root", "sky_gateway", "Above the Clouds", "Step through a Sky Gateway into the Sky Realm",
     "task", {"entered": {"trigger": "minecraft:changed_dimension", "conditions": {"to": f"{NS}:sky_realm"}}}, True),
    ("bestiary", "enter_realm", "realm_bestiary", "Field Notes", "Craft a Realm Bestiary", "task",
     {"book": has("realm_bestiary")}, True),
    ("bestiary_half", "bestiary", "realm_bestiary", "Naturalist", "Discover 9 creatures in the Bestiary", "goal",
     {"code": IMPOSSIBLE}, True),
    ("bestiary_all", "bestiary_half", "realm_bestiary", "Keeper of the Bestiary",
     "Discover every creature, dragon and boss of the Sky Realm", "challenge", {"code": IMPOSSIBLE}, True),
    ("crystal", "enter_realm", "pink_crystal_shard", "Shiny!", "Collect a crystal shard", "task",
     {c: has(f"{c}_crystal_shard") for c in ["pink", "purple", "blue", "cyan", "lime", "yellow", "orange", "red"]}, True),
    ("moonsilver", "crystal", "moonsilver_ingot", "Silver Moonlight", "Smelt a Moonsilver Ingot", "task",
     {"ingot": has("moonsilver_ingot")}, True),
    ("elemental_ingots", "moonsilver", "magmite_ingot", "Fire and Frost", "Get a Magmite Ingot and a Frostite Ingot",
     "task", {"magmite": has("magmite_ingot"), "frostite": has("frostite_ingot")}, False),
    ("celestium", "elemental_ingots", "celestium_ingot", "Star Metal", "Get a Celestium Ingot", "goal",
     {"ingot": has("celestium_ingot")}, True),
    ("dragonsteel", "celestium", "dragonsteel_ingot", "Forged in Dragonfire", "Get a Dragonsteel Ingot", "goal",
     {"ingot": has("dragonsteel_ingot")}, True),
    ("infuser", "crystal", "arcane_infuser", "Arcane Arts", "Infuse an item in an Arcane Infuser", "task",
     {"code": IMPOSSIBLE}, True),
    ("staff", "crystal", "purple_orbit_staff", "Wizard in Training", "Get any magic staff", "task",
     {s: has(s) for s in ["blue_orbit_staff", "purple_orbit_staff", "red_orbit_staff", "pink_phial_staff",
                          "lime_phial_staff", "blue_phial_staff", "cyan_snowflake_staff", "white_snowflake_staff",
                          "violet_snowflake_staff", "green_gemwood_staff", "blue_gemwood_staff", "yellow_gemwood_staff",
                          "blue_lantern_staff", "green_lantern_staff", "purple_lantern_staff", "red_tidehook_staff",
                          "blue_tidehook_staff", "green_tidehook_staff", "white_runeframe_staff",
                          "lime_runeframe_staff", "yellow_runeframe_staff", "gold_wingstone_staff",
                          "silver_wingstone_staff", "bronze_wingstone_staff"]}, True),
    ("legendary", "moonsilver", "starfall_hammer", "Legend in the Making", "Get a legendary weapon", "goal",
     {w: has(w) for w in ["starfall_hammer", "frostbite_blade", "magma_cleaver", "stormrune_greatsword",
                          "tidecutter_greatsword", "galewind_katana", "nightspire_halberd", "skyshatter",
                          "bonecaller_scepter", "dragonsteel_sword"]}, True),
    ("armor_set", "moonsilver", "moonsilver_chestplate", "Suited Up", "Collect a full set of armor", "task",
     {s: has(f"{s}_helmet", f"{s}_chestplate", f"{s}_leggings", f"{s}_boots")
      for s in ["moonsilver", "infernal_knight", "frost_knight", "void_knight", "dragonscale"]}, True),
    ("dragonscale_set", "armor_set", "dragonscale_chestplate", "Scales of Legend", "Own a full Dragonscale armor set",
     "challenge", {"set": has("dragonscale_helmet", "dragonscale_chestplate", "dragonscale_leggings",
                              "dragonscale_boots")}, True),
    ("egg", "enter_realm", "fire_dragon_egg", "Egg Hunter", "Find a dragon egg", "task",
     {e: has(f"{e}_dragon_egg") for e in ELEMENTS}, True),
    ("hatch", "egg", "dragon_incubator", "It's Hatching!", "Hatch a dragon from an egg", "goal",
     {"code": IMPOSSIBLE}, True),
    ("ride", "hatch", "dragon_treat", "Dragon Rider", "Ride your dragon", "task",
     {e: riding(f"{e}_dragon") for e in ELEMENTS}, True),
    ("fly", "ride", "dragon_whistle", "Sky Dancer", "Fly through the sky on your dragon", "goal",
     {"code": IMPOSSIBLE}, True),
    ("adult", "hatch", "dragon_scale", "All Grown Up", "Raise a dragon to adulthood", "goal", {"code": IMPOSSIBLE}, True),
    ("breed", "adult", "dragon_treat", "A New Generation", "Breed two dragons", "goal",
     {e: bred(f"{e}_dragon") for e in ELEMENTS}, True),
    ("all_dragons", "hatch", "dragonscale_helmet", "Elemental Family", "Tame a dragon of every element", "challenge",
     {e: tamed(f"{e}_dragon") for e in ELEMENTS}, False),
    ("altar", "enter_realm", "ancient_altar", "The Summoning Stone", "Build an Ancient Altar", "task",
     {"altar": has("ancient_altar")}, True),
    ("crystal_colossus", "altar", "crystal_sigil", "Shattered Giant", "Defeat the Crystal Colossus", "goal",
     {"kill": killed("crystal_colossus")}, True),
    ("archmage_veyl", "altar", "shadow_sigil", "Spell Breaker", "Defeat Archmage Veyl", "goal",
     {"kill": killed("archmage_veyl")}, True),
    ("ancient_dragon", "altar", "inferno_sigil", "Dragonslayer", "Defeat an Ancient Dragon", "goal",
     {a: killed(a) for a in ANCIENT}, True),
    ("all_ancients", "ancient_dragon", "dragonsteel_dragon_armor", "Master of the Elements",
     "Defeat all four Ancient Dragons", "challenge", {a: killed(a) for a in ANCIENT}, False),
]


def write_tree():
    lang = {}
    for (aid, parent, icon, title, desc, frame, criteria, any_of) in TREE:
        key = f"advancements.{NS}.{aid}"
        display = {
            "icon": {"id": icon if ":" in icon else f"{NS}:{icon}"},
            "title": {"translate": key + ".title"},
            "description": {"translate": key + ".description"},
            "frame": frame,
        }
        if parent is None:
            display["background"] = f"{NS}:gui/advancements/backgrounds/sky_realm"
            display["show_toast"] = False
            display["announce_to_chat"] = False
        data = {"criteria": criteria, "display": display,
                "requirements": [list(criteria)] if any_of else [[c] for c in criteria]}
        if parent:
            data["parent"] = f"{NS}:{parent}"
        path = os.path.join(DATA, aid + ".json")
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w") as f:
            json.dump(data, f, indent=2)
        lang[key + ".title"] = title
        lang[key + ".description"] = desc
    # lang lines between markers in ExtraLang
    src = open(LANG).read()
    block = "\t\t// BEGIN ADVANCEMENTS (tools/gen_advancements.py)\n" + "".join(
        f'\t\tout.accept("{k}", "{v}");\n' for k, v in lang.items()) + "\t\t// END ADVANCEMENTS\n"
    if "// BEGIN ADVANCEMENTS" in src:
        src = re.sub(r"\t\t// BEGIN ADVANCEMENTS.*?// END ADVANCEMENTS\n", lambda m: block, src, flags=re.S)
    else:
        anchor = '\t\tout.accept("message.fantasydimensions.altar_busy"'
        src = src.replace(anchor, block + anchor, 1)
    open(LANG, "w").write(src)


def background():
    """16x16 tile: soft twilight sky with faint stars and a wisp of cloud."""
    img = new(16, 16)
    sky = ramp("#5a3a9a", 6, spread=0.35)
    n = value_noise(16, 16, 4, seed=3)
    for y in range(16):
        for x in range(16):
            px(img, x, y, sky[1 + min(3, int(n[y, x] * 2.2 + (y < 8)))])
    for (x, y) in ((3, 2), (11, 5), (6, 11), (14, 13), (1, 8)):
        px(img, x, y, (255, 230, 250))
    for x in range(4, 12):
        px(img, x, 14, mix(sky[4], (255, 255, 255), 0.4))
    os.makedirs(TEX, exist_ok=True)
    save(img, os.path.join(TEX, "sky_realm.png"))


if __name__ == "__main__":
    write_tree()
    background()
    print(f"{len(TREE)} advancements written")
