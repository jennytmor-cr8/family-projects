#!/usr/bin/env python3
"""Mod icon (128x128): a floating island with a pink lumiblossom tree and crystals, a dragon in a twilight sky.

Drawn as 32x32 pixel art, then scaled 4x.  Run from the project root:  python3 tools/gen_icon.py
"""
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
import texlib
from texlib import hexrgb, new, save, upscale, value_noise, mix

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions", "icon.png")
N = 32


def px(img, x, y, c):
    texlib.px(img, int(x), int(y), hexrgb(c) if isinstance(c, str) else c)


def main():
    img = new(N, N)
    # rounded-square twilight sky
    top, bottom = hexrgb("#2a1a5e"), hexrgb("#ff8ac8")
    for y in range(N):
        for x in range(N):
            cx, cy = min(x, N - 1 - x), min(y, N - 1 - y)
            if cx < 3 and cy < 3 and (3 - cx) ** 2 + (3 - cy) ** 2 > 10:
                continue
            t = (y / (N - 1)) ** 1.4
            px(img, x, y, mix(top, bottom, t))
    for (x, y) in ((4, 4), (11, 2), (25, 5), (28, 11), (7, 9), (19, 3)):
        px(img, x, y, "#fff4ff")
    # moon
    for y in range(3, 9):
        for x in range(22, 28):
            if (x - 24.5) ** 2 + (y - 5.5) ** 2 <= 6.5 and (x - 25.8) ** 2 + (y - 4.8) ** 2 > 4:
                px(img, x, y, "#fff0c8")
    # distant small island
    for x in range(3, 9):
        px(img, x, 15, "#6ad890")
        if 4 <= x <= 7:
            px(img, x, 16, "#7a6a9a")
    px(img, 5, 17, "#5a4a7a")
    # main island: grass cap and a rocky cone
    for x in range(8, 27):
        px(img, x, 21, "#5ee8a0" if x % 3 else "#8affc0")
        px(img, x, 22, "#3fb87a")
    for row, (a, b) in enumerate([(8, 26), (9, 25), (10, 24), (11, 23), (12, 22), (13, 20), (15, 19), (16, 18)]):
        for x in range(a, b + 1):
            shade = "#8a78b8" if x < (a + b) / 2 else "#5a4a8a"
            px(img, x, 23 + row, shade)
    # crystals on the island edge
    for (x, h, c) in ((10, 3, "#b45bff"), (11, 2, "#ff5ad8"), (24, 3, "#5ab8ff"), (25, 2, "#b45bff")):
        for k in range(h):
            px(img, x, 20 - k, c)
        px(img, x, 20 - h, "#ffffff")
    # glow drip under the island
    for y in range(31 - 1, 31):
        px(img, 17, y, "#ff9ae8")
    # lumiblossom tree
    for y in range(15, 21):
        px(img, 17, y, "#6a4a3a")
    px(img, 16, 18, "#6a4a3a")
    px(img, 18, 17, "#6a4a3a")
    canopy = [(17, 12, 4.2), (14, 14, 3.0), (20, 14, 3.0)]
    for y in range(7, 18):
        for x in range(9, 26):
            d = min(((x - cx) ** 2 + (y - cy) ** 2) / r ** 2 for cx, cy, r in canopy)
            if d <= 1:
                light = (x - 17) * -0.05 + (y - 12) * -0.07
                c = "#ffd0f0" if light > 0.25 else "#ff8ad8" if light > -0.1 else "#d85ab8"
                px(img, x, y, c)
    for (x, y) in ((15, 11), (19, 10), (21, 13), (13, 13), (17, 9)):
        px(img, x, y, "#fff4ff")
    # dragon silhouette gliding across the sky (upper left)
    dragon = [
        "......X.........",
        ".....XXX........",
        "XX..XXXXX.....XX",
        ".XXXXXXXXXXXXXX.",
        "..XXXXXXXXXXXX..",
        "....XXXXXXXX....",
        "......XXXX..X...",
        ".......XX....X..",
    ]
    ox, oy = 3, 2
    for j, row in enumerate(dragon):
        for i, ch in enumerate(row):
            if ch == "X":
                px(img, ox + i, oy + j, "#1a0e36")
    px(img, ox + 6, oy + 1, "#ff5ad8")  # eye glint
    save(upscale(img, 4), OUT)
    print("icon written")


if __name__ == "__main__":
    main()
