#!/usr/bin/env python3
"""Creature/boss item and block art: spawn eggs, boss sigils and the Ancient Altar (block model + textures).

Run from anywhere: python3 tools/gen_boss_assets.py
"""
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
from texlib import *  # noqa

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions")
BLOCK = os.path.join(ROOT, "textures", "block")
ITEM = os.path.join(ROOT, "textures", "item")
MODELS = os.path.join(ROOT, "models", "block")

# name: (shell colour, spot colour, spot style)
EGGS = {
    "lumifawn": ("#e8d8f0", "#ff8ad8", "dots"),
    "sky_ray": ("#4a7ac8", "#bfe8ff", "bands"),
    "glimmer_moth": ("#f0d890", "#9a7aff", "dots"),
    "crystal_golem": ("#7a6aa8", "#d8a8ff", "shards"),
    "ember_imp": ("#7a2418", "#ffa030", "dots"),
    "shade_wraith": ("#2a2038", "#b070ff", "swirl"),
    "frost_wolf": ("#cfe6f2", "#4a8ac8", "bands"),
    "ruin_sentinel": ("#8a8270", "#4ae8c8", "shards"),
    "crystal_colossus": ("#4a3a78", "#ff9aff", "shards"),
    "archmage_veyl": ("#1e1430", "#e84aff", "swirl"),
    "ancient_inferno": ("#3a1008", "#ff6a1e", "scales"),
    "ancient_glacier": ("#1a3a5a", "#bff4ff", "scales"),
    "ancient_tempest": ("#1a1a48", "#fff07a", "scales"),
    "ancient_abyss": ("#0a2a30", "#3affe0", "scales"),
}


def write_json(path, data):
    with open(path, "w") as f:
        json.dump(data, f, indent=2)


def egg(name, shell, spot, style, seed):
    pal = ramp(shell, 6, spread=0.5, sat_boost=0.1)
    sp = ramp(spot, 4, spread=0.3)
    img = new(16, 16)
    rng = np.random.default_rng(seed)
    dots = [(rng.uniform(4, 12), rng.uniform(3, 14), rng.uniform(0.8, 1.6)) for _ in range(6)]
    for y in range(16):
        for x in range(16):
            # egg outline: narrower at the top
            dy = (y - 8.6) / 6.9
            rx = 5.4 * (1 - 0.18 * max(0.0, -dy))
            dx = (x + 0.5 - 8) / rx
            if dx * dx + dy * dy > 1:
                continue
            light = 0.5 - 0.35 * dx - 0.3 * dy
            k = int(np.clip(round(1 + light * 4), 0, 5))
            c = pal[k]
            on = False
            if style == "dots":
                on = any((x - a) ** 2 + (y - b) ** 2 < r * r for a, b, r in dots)
            elif style == "bands":
                on = (y + int(1.5 * math.sin(x * 0.9))) % 5 == 0
            elif style == "shards":
                on = (abs((x - 8) * 2 - (y - 8)) % 7 == 0 and y > 4) or (x + y) % 9 == 0 and y > 6
            elif style == "swirl":
                ang = math.atan2(y - 9, x - 8)
                rr = math.hypot(x - 8, y - 9)
                on = int(rr * 1.3 + ang * 1.6) % 4 == 0
            elif style == "scales":
                on = ((x + (y // 2) % 2 * 2) % 4 == 0 and y % 2 == 0) or (y > 12 and x % 3 == 0)
            if on:
                c = sp[int(np.clip(1 + light * 2.5, 0, 3))]
            img[y, x] = (*c, 255)
    outline(img, shade(hexrgb(shell), 0.35))
    save(img, os.path.join(ITEM, name + "_spawn_egg.png"))


# Sigil rune glyphs: 7x7 masks drawn into the medallion centre.
GLYPHS = {
    "inferno": ["...#...", "..###..", ".##.##.", ".#...#.", "##.#.##", ".#####.", "..###.."],
    "glacier": ["#..#..#", ".#.#.#.", "..###..", "#######", "..###..", ".#.#.#.", "#..#..#"],
    "tempest": ["....##.", "...##..", "..##...", ".######", "...##..", "..##...", ".##...."],
    "abyss": [".#####.", "#.....#", "#.###.#", "#.#.#.#", "#.##..#", "#.....#", ".#####."],
    "crystal": ["...#...", "..#.#..", ".#.#.#.", "#.###.#", ".#.#.#.", "..#.#..", "...#..."],
    "shadow": ["##...##", "#.#.#.#", "..###..", ".##.##.", "..###..", "#.#.#.#", "##...##"],
}
SIGIL_COLORS = {
    "inferno": ("#5a2a1a", "#ff7a1e"),
    "glacier": ("#2a4a6a", "#bff4ff"),
    "tempest": ("#2a2a5a", "#fff07a"),
    "abyss": ("#14404a", "#3affe0"),
    "crystal": ("#3a2a5a", "#ff9aff"),
    "shadow": ("#1a1424", "#c070ff"),
}


def sigil(name):
    stone_hex, glow_hex = SIGIL_COLORS[name]
    stone = ramp(stone_hex, 5, spread=0.5)
    gold = ramp("#d8a83a", 4, spread=0.5)
    glow = ramp(glow_hex, 3, spread=0.3)
    img = new(16, 16)
    n = white_noise(16, 16, len(name) * 7)
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if r > 7.3:
                continue
            light = 0.5 - 0.08 * (x - 7.5) - 0.08 * (y - 7.5)
            if r > 6.0:
                c = gold[int(np.clip(round(light * 3), 0, 3))]
                if (x * 3 + y * 5) % 7 == 0:
                    c = glow[2]
            else:
                c = stone[int(np.clip(round(1 + light * 2.5 + (n[y, x] > 0.85) - (n[y, x] < 0.1)), 0, 4))]
            img[y, x] = (*c, 255)
    for gy, row in enumerate(GLYPHS[name]):
        for gx, ch in enumerate(row):
            if ch == "#":
                img[4 + gy, 4 + gx] = (*glow[1 + ((gx + gy) % 2)], 255)
    outline(img, (20, 14, 24))
    save(img, os.path.join(ITEM, name + "_sigil.png"))


def altar():
    stone = ramp("#3e3450", 6, spread=0.5)
    gold = ramp("#c89a3a", 4, spread=0.55)
    n = value_noise(16, 16, 4, 77, 3)
    w = white_noise(16, 16, 78)
    side = new(16, 16)
    for y in range(16):
        for x in range(16):
            k = 2 + (n[y, x] > 0.6) - (n[y, x] < 0.35) + (w[y, x] > 0.9)
            c = stone[int(np.clip(k, 0, 5))]
            if y % 8 == 7 or (x + (y // 8) * 8) % 16 == 0:
                c = stone[0]
            side[y, x] = (*c, 255)
    # rune band
    for x in range(16):
        for y in (9, 10, 11, 12):
            if [(x * 7) % 5 == 0, x % 3 == 1, (x + 1) % 4 == 0, x % 5 == 2][y - 9]:
                side[y, x] = (230, 120, 255, 255)
    save(side, os.path.join(BLOCK, "ancient_altar_side.png"))
    top = new(16, 16)
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if r < 4.5:
                t = 1 - r / 4.5
                top[y, x] = (int(150 + 100 * t), int(60 + 90 * t), 255, 255)
            elif r < 5.6:
                top[y, x] = (*gold[2 + (int(math.atan2(y - 7.5, x - 7.5) * 4) % 2)], 255)
            else:
                c = stone[3 + (w[y, x] > 0.8) - (n[y, x] < 0.35)]
                if x in (0, 15) or y in (0, 15):
                    c = gold[1]
                top[y, x] = (*c, 255)
    save(top, os.path.join(BLOCK, "ancient_altar_top.png"))
    trim = new(16, 16)
    for y in range(16):
        for x in range(16):
            trim[y, x] = (*gold[1 + ((x + y) % 5 == 0) + (y < 2)], 255)
    save(trim, os.path.join(BLOCK, "ancient_altar_trim.png"))

    def box(f, t, tex_side="#side", tex_top="#top", uv_side=None):
        faces = {}
        for d in ("north", "south", "east", "west"):
            face = {"texture": tex_side}
            if uv_side:
                face["uv"] = uv_side
            faces[d] = face
        faces["up"] = {"texture": tex_top}
        faces["down"] = {"texture": "#trim"}
        return {"from": f, "to": t, "faces": faces}

    write_json(os.path.join(MODELS, "ancient_altar.json"), {
        "parent": "minecraft:block/block",
        "textures": {
            "particle": "fantasydimensions:block/ancient_altar_side",
            "side": "fantasydimensions:block/ancient_altar_side",
            "top": "fantasydimensions:block/ancient_altar_top",
            "trim": "fantasydimensions:block/ancient_altar_trim",
        },
        "elements": [
            box([0, 0, 0], [16, 3, 16], "#trim", "#trim"),
            box([2, 3, 2], [14, 11, 14], "#side", "#trim", [2, 5, 14, 13]),
            box([1, 11, 1], [15, 14, 15], "#trim", "#top"),
            box([0, 14, 0], [3, 16, 3], "#trim", "#trim"),
            box([13, 14, 0], [16, 16, 3], "#trim", "#trim"),
            box([0, 14, 13], [3, 16, 16], "#trim", "#trim"),
            box([13, 14, 13], [16, 16, 16], "#trim", "#trim"),
        ],
    })


def main():
    for i, (name, (shell, spot, style)) in enumerate(EGGS.items()):
        egg(name, shell, spot, style, 100 + i)
    for name in GLYPHS:
        sigil(name)
    altar()
    print("wrote", len(EGGS), "spawn eggs,", len(GLYPHS), "sigils and the altar")


if __name__ == "__main__":
    main()
