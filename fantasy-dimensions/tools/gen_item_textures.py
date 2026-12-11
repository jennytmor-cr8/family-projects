#!/usr/bin/env python3
"""Generates item textures for Fantasy Dimensions (original pixel art).

Run from the project root:  python3 tools/gen_item_textures.py
"""
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
from texlib import *  # noqa

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions", "textures", "item")
written = []


def out(name, img):
    save(img, os.path.join(OUT, name + ".png"))
    written.append(name)


def shaded_shape(mask, pal, light=(-1, -1)):
    """Fill a boolean mask with a 3-tone shading lit from the top-left, then outline it."""
    h, w = mask.shape
    img = new(w, h)
    for y in range(h):
        for x in range(w):
            if not mask[y, x]:
                continue
            up = y > 0 and mask[y - 1, x]
            left = x > 0 and mask[y, x - 1]
            down = y < h - 1 and mask[y + 1, x]
            right = x < w - 1 and mask[y, x + 1]
            if not up or not left:
                c = pal[-1]
            elif not down or not right:
                c = pal[1]
            else:
                c = pal[len(pal) // 2]
            px(img, x, y, c)
    return outline(img, pal[0])


def ingot(base):
    pal = ramp(base, 5, spread=0.62, sat_boost=0.15)
    m = np.zeros((16, 16), bool)
    for y in range(6, 12):
        x0 = 2 + (11 - y) // 2
        x1 = 13 - (y - 6) // 2
        m[y, x0:x1 + 1] = True
    img = shaded_shape(m, pal)
    line(img, 5, 7, 10, 7, pal[4])
    px(img, 11, 7, pal[3])
    return img


def nugget(base):
    pal = ramp(base, 5, spread=0.62)
    img = new()
    for (x, y, c) in [(6, 8, 3), (7, 8, 4), (8, 8, 3), (6, 9, 2), (7, 9, 3), (8, 9, 2), (9, 9, 2), (7, 10, 1), (8, 10, 1),
                      (10, 6, 3), (11, 6, 4), (10, 7, 2), (11, 7, 2), (5, 11, 3), (4, 11, 4)]:
        px(img, x, y, pal[c])
    return outline(img, pal[0])


def raw_chunk(base, seed):
    pal = ramp(base, 5, spread=0.6)
    rng = np.random.default_rng(seed)
    m = np.zeros((16, 16), bool)
    for (cx, cy, r) in [(7, 8, 4.2), (10, 7, 3.0), (5, 10, 2.8), (9, 11, 2.6)]:
        yy, xx = np.mgrid[0:16, 0:16]
        m |= (xx - cx) ** 2 + (yy - cy) ** 2 <= r * r * (0.8 + 0.4 * rng.random())
    img = shaded_shape(m, pal)
    for _ in range(5):
        x, y = rng.integers(4, 12, 2)
        if m[y, x]:
            px(img, x, y, pal[rng.integers(1, 5)])
    return img


def shard(base, seed=0):
    pal = ramp(base, 6, spread=0.75, sat_boost=0.2)
    img = new()
    # a tall faceted crystal shard leaning right, plus a small one
    for i in range(11):
        y = 13 - i
        w = 2.2 - i * 0.12 if i < 9 else 0.8
        cx = 6 + i * 0.35
        for x in range(int(cx - w), int(cx + w) + 1):
            rel = (x - (cx - w)) / (2 * w + 0.01)
            px(img, x, y, pal[5] if rel < 0.3 else pal[4] if rel < 0.6 else pal[2])
    for i in range(5):
        y = 13 - i
        cx = 11 + i * 0.2
        for x in range(int(cx - 1), int(cx + 1)):
            px(img, x, y, pal[3] if x < cx else pal[2])
    px(img, 9, 3, (255, 255, 255))
    return outline(img, pal[0])


def gem(base):
    pal = ramp(base, 6, spread=0.75, sat_boost=0.2)
    img = new()
    rows = [(3, 6, 9), (4, 5, 10), (5, 4, 11), (6, 3, 12), (7, 4, 11), (8, 5, 10), (9, 6, 9), (10, 7, 8)]
    for (y, x0, x1) in rows:
        for x in range(x0, x1 + 1):
            if y <= 5:
                c = pal[5] if x < 7 else pal[4]
            else:
                c = pal[3] if x < 7 else pal[2]
            px(img, x, y + 2, c)
    line(img, 3, 8, 12, 8, pal[1])
    px(img, 6, 5, (255, 255, 255))
    return outline(img, pal[0])


def charged(base):
    img = gem(base)
    bolt = [(8, 3), (7, 4), (7, 5), (6, 6), (7, 6), (8, 6), (8, 7), (7, 8), (7, 9)]
    for (x, y) in bolt:
        px(img, x, y + 2, (255, 255, 240))
    return img


CRYSTALS = {
    "red": "#ff3b4e", "orange": "#ff9a2e", "yellow": "#ffe83b", "lime": "#7cff3a",
    "cyan": "#3bffe0", "blue": "#3b6bff", "purple": "#a63bff", "pink": "#ff3bc8",
}


def main():
    out("raw_moonsilver", raw_chunk("#c8d4f0", 1))
    out("moonsilver_ingot", ingot("#cfdcff"))
    out("moonsilver_nugget", nugget("#cfdcff"))
    out("aquamarine_shard", shard("#3bf0e0", 2))
    out("polished_aquamarine", gem("#3bd6c8"))
    out("frost_shard", shard("#8ad8ff", 3))
    out("frostite_ingot", ingot("#8ac8ff"))
    out("magmite_chunk", raw_chunk("#e85a1e", 4))
    out("magmite_ingot", ingot("#ff6a2a"))
    out("raw_stormium", raw_chunk("#e8d040", 5))
    out("charged_stormium", charged("#f0d83b"))
    out("umbrite_shard", shard("#b45bff", 6))
    out("umbrite_ingot", ingot("#7a3ac8"))
    out("celestium_fragment", shard("#fff4d0", 7))
    out("celestium_ingot", ingot("#fff0c0"))
    out("dragonsteel_ingot", ingot("#c8303a"))
    for c, col in CRYSTALS.items():
        out(f"{c}_crystal_shard", shard(col, hash(c) % 100))
    print(f"wrote {len(written)} item textures")


if __name__ == "__main__":
    main()
