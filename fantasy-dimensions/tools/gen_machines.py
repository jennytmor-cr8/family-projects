#!/usr/bin/env python3
"""Arcane Infuser (ref. image 5: dark machine with pink sparks) and Runic Coffer: textures + block models.

Run from anywhere: python3 tools/gen_machines.py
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
MODELS = os.path.join(ROOT, "models", "block")
NS = "fantasydimensions:block/"


def write_json(path, data):
    with open(path, "w") as f:
        json.dump(data, f, indent=2)


def stone(seed, base="#2a2236"):
    pal = ramp(base, 6, spread=0.35)
    n = value_noise(16, 16, 4, seed, 3)
    w = white_noise(16, 16, seed + 1)
    img = new(16, 16)
    for y in range(16):
        for x in range(16):
            k = 2 + (n[y, x] > 0.6) - (n[y, x] < 0.35) + (w[y, x] > 0.92)
            img[y, x] = (*pal[int(np.clip(k, 0, 5))], 255)
    return img, pal


def rune_lines(img, color, pattern):
    for x, y in pattern:
        if 0 <= x < 16 and 0 <= y < 16:
            img[y, x] = (*color, 255)


def infuser():
    pink = hexrgb("#ff5ad8")
    pink_l = hexrgb("#ffb0f0")
    side, pal = stone(31)
    for i in range(16):
        side[0, i] = side[15, i] = (*pal[0], 255)
    pattern = [(x, 4) for x in range(3, 13)] + [(3, y) for y in range(4, 12)] + [(12, y) for y in range(4, 12)] + \
              [(x, 11) for x in range(3, 13)] + [(7, 7), (8, 7), (7, 8), (8, 8), (5, 6), (10, 9)]
    rune_lines(side, pink, pattern)
    save(side, os.path.join(BLOCK, "arcane_infuser_side.png"))
    top, _ = stone(32)
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if 5.2 < r < 6.4:
                top[y, x] = (*pink, 255)
            elif r < 2:
                top[y, x] = (*pink_l, 255)
    save(top, os.path.join(BLOCK, "arcane_infuser_top.png"))
    # animated front: the rune window pulses (4 frames)
    frames = []
    for f in range(4):
        fr, _ = stone(33)
        glow = mix(pink, pink_l, [0.0, 0.4, 0.8, 0.4][f])
        for y in range(3, 13):
            for x in range(4, 12):
                fr[y, x] = (30, 10, 34, 255)
        for y in range(4, 12):
            for x in range(5, 11):
                d = abs(x - 7.5) + abs(y - 7.5)
                if d < 2 + f % 3:
                    fr[y, x] = (*glow, 255)
                elif (x + y + f) % 4 == 0:
                    fr[y, x] = (*mix((30, 10, 34), pink, 0.5), 255)
        frames.append(fr)
    save(np.concatenate(frames, axis=0), os.path.join(BLOCK, "arcane_infuser_front.png"))
    with open(os.path.join(BLOCK, "arcane_infuser_front.png.mcmeta"), "w") as f:
        json.dump({"animation": {"frametime": 6, "interpolate": True}}, f)
    crystal = new(16, 16)
    cp = ramp("#ff5ad8", 5, spread=0.55)
    for y in range(16):
        for x in range(16):
            k = 2 + (x < 8) - (y > 11) + ((x + y) % 7 == 0)
            crystal[y, x] = (*cp[int(np.clip(k, 0, 4))], 255)
    save(crystal, os.path.join(BLOCK, "arcane_infuser_crystal.png"))

    def box(f, t, tex, front=None, emission=None):
        faces = {d: {"texture": tex} for d in ("north", "south", "east", "west", "up", "down")}
        if front:
            faces["north"] = {"texture": front}
        el = {"from": f, "to": t, "faces": faces}
        if emission:
            el["light_emission"] = emission
        return el

    write_json(os.path.join(MODELS, "arcane_infuser.json"), {
        "parent": "minecraft:block/block",
        "textures": {"particle": NS + "arcane_infuser_side", "side": NS + "arcane_infuser_side",
                     "top": NS + "arcane_infuser_top", "front": NS + "arcane_infuser_front",
                     "crystal": NS + "arcane_infuser_crystal"},
        "elements": [
            {"from": [0, 0, 0], "to": [16, 4, 16], "faces": {
                "north": {"texture": "#side", "uv": [0, 12, 16, 16]}, "south": {"texture": "#side", "uv": [0, 12, 16, 16]},
                "east": {"texture": "#side", "uv": [0, 12, 16, 16]}, "west": {"texture": "#side", "uv": [0, 12, 16, 16]},
                "up": {"texture": "#top"}, "down": {"texture": "#side", "cullface": "down"}}},
            {"from": [2, 4, 2], "to": [14, 12, 14], "faces": {
                "north": {"texture": "#front", "uv": [2, 4, 14, 12]}, "south": {"texture": "#side", "uv": [2, 4, 14, 12]},
                "east": {"texture": "#side", "uv": [2, 4, 14, 12]}, "west": {"texture": "#side", "uv": [2, 4, 14, 12]},
                "up": {"texture": "#top"}, "down": {"texture": "#side"}}},
            {"from": [1, 12, 1], "to": [15, 14, 15], "faces": {
                "north": {"texture": "#side", "uv": [0, 0, 16, 2]}, "south": {"texture": "#side", "uv": [0, 0, 16, 2]},
                "east": {"texture": "#side", "uv": [0, 0, 16, 2]}, "west": {"texture": "#side", "uv": [0, 0, 16, 2]},
                "up": {"texture": "#top"}, "down": {"texture": "#side"}}},
            box([0, 4, 0], [2, 13, 2], "#side"), box([14, 4, 0], [16, 13, 2], "#side"),
            box([0, 4, 14], [2, 13, 16], "#side"), box([14, 4, 14], [16, 13, 16], "#side"),
            dict(box([6, 15, 6], [10, 20, 10], "#crystal", emission=15),
                 rotation={"angle": 45, "axis": "y", "origin": [8, 17, 8]}),
        ],
    })


def coffer():
    wood = ramp("#4a2e5a", 6, spread=0.4)
    gold = ramp("#d8a83a", 4, spread=0.5)
    n = value_noise(16, 16, 3, 41, 2)
    side = new(16, 16)
    for y in range(16):
        for x in range(16):
            k = 2 + (n[y, x] > 0.6) - (n[y, x] < 0.35) + (x % 4 == 0)
            side[y, x] = (*wood[int(np.clip(k, 0, 5))], 255)
    for x in range(16):
        side[0, x] = side[15, x] = (*gold[1], 255)
        side[5, x] = (*gold[2], 255)
    for y in range(16):
        side[y, 0] = side[y, 15] = (*gold[1], 255)
    front = side.copy()
    for y in range(4, 10):
        for x in range(6, 10):
            front[y, x] = (*gold[2 + (x == 6)], 255)
    front[6, 7] = front[6, 8] = (255, 90, 216, 255)
    front[7, 7] = front[7, 8] = (255, 170, 240, 255)
    top = new(16, 16)
    for y in range(16):
        for x in range(16):
            k = 2 + (n[x, y] > 0.6) - (n[x, y] < 0.35) + (y % 4 == 0)
            top[y, x] = (*wood[int(np.clip(k, 0, 5))], 255)
            if x in (0, 15) or y in (0, 15):
                top[y, x] = (*gold[1], 255)
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if 3.5 < r < 4.6:
                top[y, x] = (255, 90, 216, 255)
    save(side, os.path.join(BLOCK, "runic_coffer_side.png"))
    save(front, os.path.join(BLOCK, "runic_coffer_front.png"))
    save(top, os.path.join(BLOCK, "runic_coffer_top.png"))
    write_json(os.path.join(MODELS, "runic_coffer.json"), {
        "parent": "minecraft:block/orientable",
        "textures": {"top": NS + "runic_coffer_top", "front": NS + "runic_coffer_front", "side": NS + "runic_coffer_side"},
    })


if __name__ == "__main__":
    infuser()
    coffer()
    print("machine textures and models written")
