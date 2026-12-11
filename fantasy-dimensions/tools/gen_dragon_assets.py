#!/usr/bin/env python3
"""Dragon-related block and item art: eggs (with crack stages), incubator, treat, whistle, dragon armour.

Run from anywhere: python3 tools/gen_dragon_assets.py
"""
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
from texlib import *  # noqa
from gen_item_textures import shaded_shape  # noqa

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions")
BLOCK = os.path.join(ROOT, "textures", "block")
ITEM = os.path.join(ROOT, "textures", "item")
MODELS = os.path.join(ROOT, "models", "block")

EGGS = {
    "fire": ("#c8321e", "#ffb03a", "#ff7a1e"),
    "ice": ("#a8e4ff", "#ffffff", "#3ac8ff"),
    "lightning": ("#3a3aa8", "#ffe14a", "#fff27a"),
    "water": ("#1a8a96", "#8affd8", "#3affe8"),
}


def egg_texture(base, spot, glow, cracks, seed):
    pal = ramp(base, 6, spread=0.55, sat_boost=0.15)
    sp = ramp(spot, 4, spread=0.35)
    n = value_noise(16, 16, 4, seed, 2)
    img = new(16, 16)
    rng = np.random.default_rng(seed)
    spots = [(rng.integers(1, 15), rng.integers(1, 15), rng.integers(1, 3)) for _ in range(7)]
    for y in range(16):
        for x in range(16):
            t = y / 15
            k = 4 - int(t * 3.2) + (1 if n[y, x] > 0.6 else 0) - (1 if n[y, x] < 0.3 else 0)
            c = pal[max(0, min(5, k))]
            for sx, sy, r in spots:
                if (x - sx) ** 2 + (y - sy) ** 2 <= r * r:
                    c = sp[2] if (x + y) % 3 else sp[3]
            img[y, x] = (*c, 255)
    if cracks:
        g = hexrgb(glow)
        paths = [[(8, 0), (7, 3), (9, 5), (8, 8)], [(2, 4), (4, 6), (3, 9)], [(13, 2), (12, 5), (14, 8), (12, 11)]]
        for path in paths[:1 + cracks]:
            for (x0, y0), (x1, y1) in zip(path, path[1:]):
                line(img, x0, y0, x1, y1, (*g, 255))
    return img


def egg_models():
    tmpl = {
        "parent": "minecraft:block/block",
        "ambientocclusion": False,
        "textures": {"particle": "#egg"},
        "elements": [
            {"from": [5, 0, 5], "to": [11, 1, 11], "faces": face_all("#egg", [5, 15, 11, 16])},
            {"from": [4, 1, 4], "to": [12, 7, 12], "faces": face_all("#egg", [4, 9, 12, 15])},
            {"from": [3.5, 3, 3.5], "to": [12.5, 9, 12.5], "faces": face_all("#egg", [3, 5, 13, 11])},
            {"from": [4.5, 9, 4.5], "to": [11.5, 12, 11.5], "faces": face_all("#egg", [4, 2, 12, 5])},
            {"from": [5.5, 12, 5.5], "to": [10.5, 14, 10.5], "faces": face_all("#egg", [5, 0, 11, 2])},
        ],
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, 1.5, 0], "scale": [0.85, 0.85, 0.85]},
            "ground": {"translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
            "fixed": {"scale": [0.8, 0.8, 0.8]},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.5, 0.5, 0.5]},
            "firstperson_righthand": {"rotation": [0, 45, 0], "scale": [0.5, 0.5, 0.5]},
        },
    }
    write_json(os.path.join(MODELS, "dragon_egg_template.json"), tmpl)
    for e in EGGS:
        for c in range(3):
            suffix = "" if c == 0 else f"_cracked{c}"
            write_json(os.path.join(MODELS, f"{e}_dragon_egg{suffix}.json"), {
                "parent": "fantasydimensions:block/dragon_egg_template",
                "textures": {"egg": f"fantasydimensions:block/{e}_dragon_egg{suffix}"},
            })


def face_all(tex, uv):
    return {d: {"uv": uv, "texture": tex} for d in ("north", "south", "east", "west", "up", "down")}


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)


def incubator():
    stone = ramp("#4a3a5a", 5, spread=0.45)
    copper = ramp("#c87a3a", 5, spread=0.6)
    n = white_noise(16, 16, 9)
    side = new(16, 16)
    for y in range(16):
        for x in range(16):
            c = stone[2 + (n[y, x] > 0.8) - (n[y, x] < 0.15)]
            if y in (0, 1) or y in (9, 10):
                c = copper[3 if y in (0, 9) else 1]
            if x in (0, 15) and y < 11:
                c = copper[2]
            side[y, x] = (*c, 255)
    # glowing rune window
    for y in range(3, 8):
        for x in range(5, 11):
            side[y, x] = (255, 140 + (x * 13 + y * 7) % 60, 40, 255) if (x + y) % 2 else (200, 80, 30, 255)
    save(side, os.path.join(BLOCK, "dragon_incubator_side.png"))
    top = new(16, 16)
    for y in range(16):
        for x in range(16):
            top[y, x] = (*copper[2 + ((x + y) % 4 == 0)], 255)
    save(top, os.path.join(BLOCK, "dragon_incubator_rim.png"))
    coals = new(16, 16)
    rng = np.random.default_rng(4)
    for y in range(16):
        for x in range(16):
            v = rng.random()
            coals[y, x] = (255, int(80 + 140 * v), int(20 + 40 * v), 255) if v > 0.35 else (90, 30, 20, 255)
    save(coals, os.path.join(BLOCK, "dragon_incubator_coals.png"))
    write_json(os.path.join(MODELS, "dragon_incubator.json"), {
        "parent": "minecraft:block/block",
        "textures": {"particle": "fantasydimensions:block/dragon_incubator_side",
                     "side": "fantasydimensions:block/dragon_incubator_side",
                     "rim": "fantasydimensions:block/dragon_incubator_rim",
                     "coals": "fantasydimensions:block/dragon_incubator_coals"},
        "elements": [
            {"from": [0, 0, 0], "to": [16, 11, 16], "faces": {
                "north": {"uv": [0, 5, 16, 16], "texture": "#side"}, "south": {"uv": [0, 5, 16, 16], "texture": "#side"},
                "east": {"uv": [0, 5, 16, 16], "texture": "#side"}, "west": {"uv": [0, 5, 16, 16], "texture": "#side"},
                "down": {"texture": "#rim", "cullface": "down"}, "up": {"texture": "#rim"}}},
            rim([0, 11, 0], [16, 16, 2]), rim([0, 11, 14], [16, 16, 16]), rim([0, 11, 2], [2, 16, 14]), rim([14, 11, 2], [16, 16, 14]),
            {"from": [2, 11, 2], "to": [14, 14, 14], "light_emission": 13,
             "faces": {"up": {"texture": "#coals"}}},
        ],
    })


def rim(a, b):
    return {"from": a, "to": b, "faces": {d: {"texture": "#rim"} for d in ("north", "south", "east", "west", "up", "down")}}


# ---------------------------------------------------------------------------- items

def treat():
    pal = ramp("#c86a3a", 5, spread=0.55)
    m = np.zeros((16, 16), bool)
    for y in range(16):
        for x in range(16):
            if (x - 8) ** 2 / 36 + (y - 9) ** 2 / 20 <= 1:
                m[y, x] = True
    img = shaded_shape(m, pal)
    # glowing crystal sprinkles
    for (x, y, c) in ((6, 8, "#ff3bc8"), (9, 7, "#3bffe0"), (11, 10, "#ffe83b"), (5, 11, "#7cff3a")):
        px(img, x, y, hexrgb(c))
    # bone handle
    bone = ramp("#efe6cf", 4)
    line(img, 2, 4, 5, 7, bone[2])
    px(img, 1, 3, bone[3]); px(img, 2, 3, bone[3]); px(img, 1, 4, bone[3])
    return img


def whistle():
    horn = ramp("#d8c8a0", 5, spread=0.5)
    gold = ramp("#e8b83a", 4, spread=0.5)
    img = new(16, 16)
    # curved horn whistle from bottom-left to top-right
    for i in range(12):
        x = 2 + i
        y = int(12 - i * 0.7 - 2 * math.sin(i / 11 * math.pi))
        r = 1 if i < 7 else 2
        for dy in range(-r, r + 1):
            px(img, x, y + dy, horn[3 if dy < 0 else 2 if dy == 0 else 1])
    line(img, 6, 8, 6, 10, gold[2])
    line(img, 10, 5, 10, 8, gold[2])
    px(img, 4, 10, (40, 30, 20)); px(img, 8, 8, (40, 30, 20))
    # cord
    for i in range(4):
        px(img, 1 + i // 2, 13 + i % 2, (180, 40, 60))
    return outline(img, (30, 20, 20))


def dragon_armor(base, trim):
    pal = ramp(base, 6, spread=0.6)
    t = hexrgb(trim)
    m = np.zeros((16, 16), bool)
    # a curved scale-plate barding piece with a crest
    for y in range(3, 14):
        for x in range(1, 15):
            if (x - 8) ** 2 / 49 + (y - 9) ** 2 / 25 <= 1 and not (y > 11 and 5 < x < 11):
                m[y, x] = True
    for y in range(1, 4):
        m[y, 7:9] = True
    img = shaded_shape(m, pal)
    for y in range(5, 12, 3):
        for x in range(3 + (y % 2), 14, 3):
            if m[y, x]:
                px(img, x, y, pal[1])
                px(img, x, y - 1, pal[4])
    px(img, 8, 6, t); px(img, 7, 6, t); px(img, 8, 5, t)
    px(img, 4, 9, t); px(img, 12, 9, t)
    return img


def main():
    for e, (base, spot, glow) in EGGS.items():
        for c in range(3):
            suffix = "" if c == 0 else f"_cracked{c}"
            save(egg_texture(base, spot, glow, c, seed=len(e) * 7 + 1), os.path.join(BLOCK, f"{e}_dragon_egg{suffix}.png"))
    egg_models()
    incubator()
    save(treat(), os.path.join(ITEM, "dragon_treat.png"))
    save(whistle(), os.path.join(ITEM, "dragon_whistle.png"))
    for name, (base, trim) in {"moonsilver": ("#c8d4e8", "#6ad8ff"), "dragonsteel": ("#7a2a2a", "#ffb040"),
                               "celestium": ("#f2e6ff", "#ff7af0")}.items():
        save(dragon_armor(base, trim), os.path.join(ITEM, f"{name}_dragon_armor.png"))
    print("dragon assets written")


if __name__ == "__main__":
    main()
