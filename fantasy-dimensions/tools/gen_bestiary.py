#!/usr/bin/env python3
"""Realm Bestiary art: the book item and the open-book screen. Original pixel art.

Run from the project root:  python3 tools/gen_bestiary.py
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from texlib import *  # noqa
import texlib


def _c(c):
    return hexrgb(c) if isinstance(c, str) else c


def px(img, x, y, c):  # noqa: F811  (accepts hex strings)
    texlib.px(img, x, y, _c(c))


def mix(a, b, t):  # noqa: F811
    return texlib.mix(_c(a), _c(b), t)

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions", "textures")


def book_item():
    img = new(16, 16)
    cover = ramp("#4a2a80", 4)
    # pages (right edge), cover, spine
    for y in range(2, 15):
        for x in range(3, 14):
            px(img, x, y, cover[2] if x > 4 else cover[1])
    for y in range(3, 14):
        px(img, 13, y, "#f4ead0")
        px(img, 14, y, "#d8c8a0" if y % 2 else "#f4ead0")
    for y in range(2, 15):
        px(img, 3, y, cover[0])
        px(img, 4, y, "#d8a840" if y in (4, 12) else cover[1])
    # gold corners and border
    for x in range(5, 13):
        px(img, x, 3, "#d8a840")
        px(img, x, 13, "#d8a840")
    # emblem: glowing pink dragon eye
    for y in range(6, 11):
        for x in range(6, 12):
            d = ((x - 8.5) / 3.0) ** 2 + ((y - 8) / 1.8) ** 2
            if d <= 1:
                px(img, x, y, "#ff5ad8" if abs(x - 8.5) > 0.6 else "#1a0820")
    px(img, 7, 7, "#ffd0f4")
    img = outline(img, hexrgb("#140a24"))
    save(img, os.path.join(ROOT, "item", "realm_bestiary.png"))


def book_screen():
    """256x256 sheet: open book spread 240x180 at (0,0); arrow sprites at (0,184) 18x10 (next) and (20,184) (prev)."""
    img = new(256, 256)
    W, H = 240, 180
    leather = ramp("#3a1e68", 5)
    noise = value_noise(W, H, 12, seed=11)
    for y in range(H):
        for x in range(W):
            n = noise[y, x]
            px(img, x, y, leather[1 + (n > 0.45) + (n > 0.7)])
    # gold edge
    for x in range(W):
        for y in (1, H - 2):
            px(img, x, y, "#c89030")
    for y in range(H):
        for x in (1, W - 2):
            px(img, x, y, "#c89030")
    # two pages
    paper = ramp("#ece0c0", 5, spread=0.3)
    pn = value_noise(W, H, 20, seed=5)
    for page_x0, page_x1 in ((8, 118), (122, 232)):
        for y in range(8, H - 8):
            for x in range(page_x0, page_x1):
                edge = min(x - page_x0, page_x1 - 1 - x, y - 8, H - 9 - y)
                shade = 4 if edge > 3 else 2 + (edge > 0)
                # darken toward the spine
                spine = abs(x - 120)
                if spine < 10:
                    shade = max(0, shade - (10 - spine) // 3)
                if pn[y, x] > 0.75 and shade > 2:
                    shade -= 1
                px(img, x, y, paper[shade])
    # spine stitches
    for y in range(10, H - 10, 6):
        px(img, 119, y, "#6a4a30")
        px(img, 120, y + 1, "#6a4a30")
    # decorative corner runes on the pages
    for cx, cy in ((14, 14), (111, 14), (128, 14), (225, 14), (14, 165), (111, 165), (128, 165), (225, 165)):
        for a in range(8):
            ang = a * math.pi / 4
            px(img, cx + round(math.cos(ang) * 3), cy + round(math.sin(ang) * 3), "#b07ad8")
        px(img, cx, cy, "#ff5ad8")
    # portrait frame on the left page
    for x in range(20, 107):
        for y in (22, 23, 110, 111):
            px(img, x, y, "#a07848")
    for y in range(22, 112):
        for x in (20, 21, 105, 106):
            px(img, x, y, "#a07848")
    for y in range(24, 110):
        for x in range(22, 105):
            d = math.hypot(x - 63, y - 70) / 60
            px(img, x, y, mix("#f6ead0", "#d8c0f0", max(0.0, 1 - d)))
    # arrows
    for i, flip in ((0, False), (1, True)):
        ox = i * 20
        for y in range(10):
            for x in range(18):
                xx = 17 - x if flip else x
                if (xx < 11 and 3 <= y <= 6) or (xx >= 9 and abs(y - 4.5) <= (17 - xx) * 0.6):
                    px(img, ox + x, 184 + y, "#7a3ab8")
        # hover variant just below
        for y in range(10):
            for x in range(18):
                xx = 17 - x if flip else x
                if (xx < 11 and 3 <= y <= 6) or (xx >= 9 and abs(y - 4.5) <= (17 - xx) * 0.6):
                    px(img, ox + x, 196 + y, "#ff5ad8")
    save(img, os.path.join(ROOT, "gui", "bestiary.png"))


if __name__ == "__main__":
    book_item()
    book_screen()
    print("bestiary art written")
