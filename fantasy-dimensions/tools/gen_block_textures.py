#!/usr/bin/env python3
"""Generates all block textures for Fantasy Dimensions (original pixel art).

Run from the project root:  python3 tools/gen_block_textures.py
"""
import json
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
from texlib import *  # noqa

OUT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions", "textures", "block")
S = 16
written = []


def out(name, img, frames=None, frametime=None, interpolate=False):
    save(img, os.path.join(OUT, name + ".png"))
    written.append(name)
    if frames:
        meta = {"animation": {"frametime": frametime or 2}}
        if interpolate:
            meta["animation"]["interpolate"] = True
        with open(os.path.join(OUT, name + ".png.mcmeta"), "w") as f:
            json.dump(meta, f, indent=2)


def seed_of(name):
    return abs(hash(name)) % (2 ** 31) if False else sum(ord(c) * (i + 7) for i, c in enumerate(name)) * 7919


# ----------------------------------------------------------------------------- stone-like materials

def stone(name, base, cells=4, spread=0.5, cracks=0, crack_color=None, veins=None, seed=None, dither=0.4):
    sd = seed if seed is not None else seed_of(name)
    pal = ramp(base, 5, spread=spread)
    f = value_noise(S, S, cells, sd, octaves=3) * 0.75 + white_noise(S, S, sd + 1) * 0.25
    img = from_field(f, pal, dither)
    rng = np.random.default_rng(sd + 2)
    for _ in range(cracks):
        x, y = rng.integers(0, S, 2)
        for _ in range(rng.integers(2, 5)):
            c = crack_color or pal[0]
            px(img, x % S, y % S, c)
            x += rng.integers(-1, 2)
            y += rng.integers(0, 2)
    if veins:
        vc, n = veins
        for _ in range(n):
            x, y = rng.integers(0, S, 2)
            length = rng.integers(3, 7)
            dx = rng.choice([-1, 1])
            for i in range(length):
                px(img, x % S, y % S, vc)
                if rng.random() < 0.6:
                    x += dx
                else:
                    y += 1
    return img


def cobble(name, base, n=9):
    sd = seed_of(name)
    pal = ramp(base, 5, spread=0.55)
    ids, d1, d2 = voronoi(S, S, n, sd)
    edge = (d2 - d1) < 1.05
    rng = np.random.default_rng(sd)
    tone = rng.random(n) * 0.5 + 0.35
    f = tone[ids] + value_noise(S, S, 4, sd, 2) * 0.25 - 0.12
    # light from top-left: darken lower-right of each stone near its edge
    img = from_field(np.clip(f, 0, 1), pal[1:], 0.3)
    for y in range(S):
        for x in range(S):
            if edge[y, x]:
                px(img, x, y, pal[0])
    return img


def bricks(name, base, mortar, rows=4, offset=True, seed=None, worn=0.0, moss=None, cracked=False):
    sd = seed if seed is not None else seed_of(name)
    pal = ramp(base, 5, spread=0.42)
    rng = np.random.default_rng(sd)
    img = new(S, S)
    bh = S // rows
    noise = value_noise(S, S, 4, sd, 2)
    for r in range(rows):
        y0 = r * bh
        shift = (S // 4) if (offset and r % 2) else 0
        bw = S // 2
        for b in range(-1, 3):
            x0 = b * bw + shift
            tone = rng.random() * 0.35 + 0.35
            for y in range(y0, y0 + bh):
                for x in range(x0, x0 + bw):
                    xx = x % S
                    if y == y0 + bh - 1 or x == x0 + bw - 1:
                        px(img, xx, y, mortar)
                        continue
                    t = tone + (noise[y, xx] - 0.5) * 0.4
                    if y == y0:
                        t += 0.25
                    if x == x0:
                        t += 0.15
                    if y == y0 + bh - 2:
                        t -= 0.18
                    idx = int(np.clip(round(t * 4), 0, 4))
                    px(img, xx, y, pal[idx])
    if worn:
        wn = white_noise(S, S, sd + 5)
        for y in range(S):
            for x in range(S):
                if wn[y, x] < worn:
                    px(img, x, y, pal[1])
    if cracked:
        for _ in range(3):
            x, y = rng.integers(0, S, 2)
            for _ in range(rng.integers(3, 6)):
                px(img, x % S, y % S, shade(mortar, -0.2))
                x += rng.integers(-1, 2)
                y += 1
    if moss:
        mpal = ramp(moss, 4, spread=0.4)
        mn = value_noise(S, S, 3, sd + 9, 2)
        for y in range(S):
            for x in range(S):
                v = mn[y, x] - y / S * 0.35
                if v > 0.48:
                    px(img, x, y, mpal[min(3, int((v - 0.48) * 14))])
    return img


def polished(name, base):
    pal = ramp(base, 5, spread=0.4)
    f = value_noise(S, S, 2, seed_of(name), 2) * 0.35 + 0.45
    img = from_field(f, pal[1:4], 0.25)
    bevel(img, pal[4], pal[0])
    bevel(img, pal[3], pal[1], 1, 1, S - 2, S - 2)
    return img


# ----------------------------------------------------------------------------- soil & grass

def soil(name, base, specks=None):
    img = stone(name, base, cells=4, spread=0.42, dither=0.5)
    if specks:
        rng = np.random.default_rng(seed_of(name) + 3)
        for _ in range(7):
            x, y = rng.integers(0, S, 2)
            px(img, x, y, specks)
    return img


def grass_top(name, base, flowers=None):
    sd = seed_of(name)
    pal = ramp(base, 5, spread=0.4)
    f = value_noise(S, S, 4, sd, 2) * 0.6 + white_noise(S, S, sd + 1) * 0.4
    img = from_field(f, pal, 0.5)
    if flowers:
        rng = np.random.default_rng(sd + 2)
        for _ in range(3):
            x, y = rng.integers(0, S, 2)
            px(img, x, y, flowers)
    return img


def grass_side(name, dirt_img, grass_base):
    sd = seed_of(name)
    pal = ramp(grass_base, 5, spread=0.4)
    img = dirt_img.copy()
    rng = np.random.default_rng(sd)
    for x in range(S):
        depth = 3 + rng.integers(0, 3) + (1 if rng.random() < 0.25 else 0)
        for y in range(depth):
            idx = 4 - min(3, y) if y < 2 else 2 - (y > 3)
            px(img, x, y, pal[max(0, min(4, idx - rng.integers(0, 2)))])
        px(img, x, depth, pal[0])
    return img


# ----------------------------------------------------------------------------- wood

def log_side(name, bark, accent=None, glow=None):
    sd = seed_of(name)
    pal = ramp(bark, 5, spread=0.5)
    rng = np.random.default_rng(sd)
    f = np.zeros((S, S))
    stripes = rng.random(S)
    n = value_noise(S, S, 4, sd, 2)
    for x in range(S):
        f[:, x] = stripes[x] * 0.5 + 0.25
    f += (n - 0.5) * 0.35
    img = from_field(np.clip(f, 0, 1), pal, 0.2)
    # vertical bark grooves
    for x in range(0, S, 4):
        xx = (x + rng.integers(0, 2)) % S
        for y in range(S):
            if rng.random() < 0.8:
                px(img, xx, y, pal[0])
    if accent:
        for _ in range(5):
            x, y = rng.integers(0, S, 2)
            px(img, x, y, accent)
            px(img, x, (y + 1) % S, accent)
    if glow:
        for _ in range(4):
            x, y = rng.integers(0, S, 2)
            px(img, x, y, glow)
    return img


def log_top(name, wood, bark):
    pal = ramp(wood, 5, spread=0.38)
    bpal = ramp(bark, 4, spread=0.4)
    r, _ = polar(S, S)
    f = (np.sin(r * 1.7) * 0.5 + 0.5) * 0.6 + value_noise(S, S, 4, seed_of(name), 2) * 0.3
    img = from_field(np.clip(f, 0, 1), pal[1:], 0.2)
    for i in range(S):
        for j in (0, S - 1):
            px(img, i, j, bpal[1])
            px(img, j, i, bpal[1])
    for i in range(1, S - 1):
        px(img, i, 1, bpal[2])
        px(img, 1, i, bpal[2])
        px(img, i, S - 2, bpal[0])
        px(img, S - 2, i, bpal[0])
    return img


def planks(name, base):
    sd = seed_of(name)
    pal = ramp(base, 5, spread=0.38)
    rng = np.random.default_rng(sd)
    img = new(S, S)
    n = value_noise(S, S, 8, sd, 2)
    for r in range(4):
        y0 = r * 4
        seam = rng.integers(3, 13)
        tone = rng.random() * 0.3 + 0.45
        for y in range(y0, y0 + 4):
            for x in range(S):
                t = tone + (n[y, x] - 0.5) * 0.45
                if y == y0:
                    t += 0.15
                if y == y0 + 3:
                    img[y, x] = (*pal[0], 255)
                    continue
                if x == seam:
                    img[y, x] = (*pal[1], 255)
                    continue
                img[y, x] = (*pal[int(np.clip(round(t * 4), 1, 4))], 255)
    return img


def leaves(name, base, highlight, holes=0.18, sparkle=None):
    sd = seed_of(name)
    pal = ramp(base, 5, spread=0.5)
    f = value_noise(S, S, 4, sd, 2) * 0.55 + white_noise(S, S, sd + 1) * 0.45
    img = from_field(f, pal, 0.5)
    wn = white_noise(S, S, sd + 2)
    rng = np.random.default_rng(sd + 3)
    # leaf clumps: small bright tips
    for _ in range(10):
        x, y = rng.integers(0, S, 2)
        px(img, x, y, highlight)
        px(img, (x + 1) % S, y, pal[3])
        px(img, x, (y + 1) % S, pal[1])
    img[wn < holes, 3] = 0
    if sparkle:
        for _ in range(4):
            x, y = rng.integers(0, S, 2)
            px(img, x, y, sparkle)
    return img


# ----------------------------------------------------------------------------- ores & metals

def ore(name, stone_img, ore_color, style="nugget", seed=None):
    sd = seed if seed is not None else seed_of(name)
    img = stone_img.copy()
    pal = ramp(ore_color, 5, spread=0.6, sat_boost=0.2)
    rng = np.random.default_rng(sd)
    spots = [(3, 3), (10, 4), (5, 10), (11, 11), (8, 7)]
    rng.shuffle(spots)
    for i, (cx, cy) in enumerate(spots[:4 + (style == "gem")]):
        cx += rng.integers(-1, 2)
        cy += rng.integers(-1, 2)
        if style == "gem":
            # small diamond-shaped crystals
            pts = [(0, -1), (-1, 0), (0, 0), (1, 0), (0, 1)]
            for dx, dy in pts:
                px(img, cx + dx, cy + dy, pal[2])
            px(img, cx, cy - 1, pal[4])
            px(img, cx - 1, cy, pal[3])
            px(img, cx + 1, cy, pal[1])
            px(img, cx, cy + 1, pal[0])
            px(img, cx, cy, pal[3])
        else:
            shape = [(0, 0), (1, 0), (0, 1), (1, 1)]
            if rng.random() < 0.6:
                shape += [(2, 1)] if rng.random() < 0.5 else [(-1, 0)]
            for dx, dy in shape:
                px(img, cx + dx, cy + dy, pal[2])
            px(img, cx, cy, pal[4])
            px(img, cx + 1, cy, pal[3])
            px(img, cx + 1, cy + 1, pal[1])
            px(img, cx, cy + 2 if (0, 2) in shape else cy + 1, pal[1])
    return img


def metal_block(name, base, motif=None):
    pal = ramp(base, 6, spread=0.6, sat_boost=0.15)
    f = value_noise(S, S, 2, seed_of(name), 2) * 0.3 + 0.4
    img = from_field(f, pal[2:5], 0.25)
    bevel(img, pal[5], pal[0])
    bevel(img, pal[4], pal[1], 1, 1, S - 2, S - 2)
    # rivets
    for x, y in [(2, 2), (13, 2), (2, 13), (13, 13)]:
        px(img, x, y, pal[5])
        px(img, x + 1, y + 1, pal[1])
    if motif == "gem":
        for y in range(4, 12):
            w = 4 - abs(y - 7.5)
            for x in range(int(8 - w), int(8 + w)):
                px(img, x, y, pal[3 if x < 8 else 2])
        line(img, 8, 4, 8, 11, pal[5])
    elif motif == "flame":
        for (x, y) in [(7, 5), (8, 4), (8, 6), (7, 7), (9, 7), (8, 8), (7, 9), (9, 9), (6, 10), (8, 10), (10, 10)]:
            px(img, x, y, pal[5])
    elif motif == "bolt":
        for (x, y) in [(9, 3), (8, 4), (8, 5), (7, 6), (7, 7), (8, 7), (9, 7), (9, 8), (8, 9), (8, 10), (7, 11), (7, 12)]:
            px(img, x, y, pal[5])
    elif motif == "star":
        for i in range(-3, 4):
            px(img, 8 + i, 8, pal[5])
            px(img, 8, 8 + i, pal[5])
        for i in (-1, 1):
            px(img, 8 + i, 8 + i, pal[4])
            px(img, 8 + i, 8 - i, pal[4])
    elif motif == "snow":
        for i in range(-3, 4):
            px(img, 8 + i, 8, pal[5])
            px(img, 8, 8 + i, pal[5])
            if abs(i) < 3:
                px(img, 8 + i, 8 + i, pal[4])
                px(img, 8 + i, 8 - i, pal[4])
    elif motif == "eye":
        for x in range(4, 12):
            px(img, x, 8 - (1 if 5 < x < 10 else 0), pal[5])
            px(img, x, 8 + (1 if 5 < x < 10 else 0), pal[5])
        disc(img, 8, 8, 1.5, pal[0])
    elif motif == "scale":
        for y in range(3, 13, 3):
            for x in range(3 + (y // 3) % 2 * 2, 13, 4):
                px(img, x, y, pal[5])
                px(img, x + 1, y + 1, pal[1])
    return img


# ----------------------------------------------------------------------------- crystals

CRYSTALS = {
    "red": "#ff3b4e", "orange": "#ff9a2e", "yellow": "#ffe83b", "lime": "#7cff3a",
    "cyan": "#3bffe0", "blue": "#3b6bff", "purple": "#a63bff", "pink": "#ff3bc8",
}


def crystal_block(name, color):
    pal = ramp(color, 6, spread=0.75, sat_boost=0.2)
    sd = seed_of(name)
    img = new(S, S)
    # facets: diagonal bands
    for y in range(S):
        for x in range(S):
            band = ((x + y * 2) // 5 + (x // 6)) % 4
            t = [2, 3, 4, 2][band]
            img[y, x] = (*pal[t], 205)
    rng = np.random.default_rng(sd)
    for _ in range(4):
        x = rng.integers(0, S)
        line(img, x, 0, (x + 7) % S, 15, (*pal[5], 230))
    for x in range(S):
        px(img, x, 0, (*pal[5], 235))
        px(img, x, S - 1, (*pal[1], 235))
        px(img, 0, x, (*pal[5], 235))
        px(img, S - 1, x, (*pal[1], 235))
    for _ in range(3):
        x, y = rng.integers(2, S - 2, 2)
        px(img, x, y, (255, 255, 255, 255))
    return img


def crystal_cluster(name, color):
    pal = ramp(color, 6, spread=0.75, sat_boost=0.2)
    img = new(S, S)
    # several pointed shards growing upwards from the bottom middle
    shards = [(8, 15, 3, 12, 0), (4, 15, 2, 8, -2), (12, 15, 2, 9, 2), (6, 15, 2, 6, -1), (11, 15, 1, 6, 1)]
    for (bx, by, hw, hgt, lean) in shards:
        for i in range(hgt):
            y = by - i
            t = i / hgt
            cx = bx + lean * t
            w = max(0.5, hw * (1 - t * 0.8))
            for x in range(int(cx - w), int(cx + w) + 1):
                rel = (x - (cx - w)) / max(1, 2 * w)
                c = pal[4] if rel < 0.35 else (pal[3] if rel < 0.7 else pal[2])
                if i == hgt - 1:
                    c = pal[5]
                px(img, x, y, c)
    return outline(img, pal[0])


def hanging_body(name, color):
    pal = ramp(color, 6, spread=0.75, sat_boost=0.2)
    img = new(S, S)
    for y in range(S):
        wob = int(round(math.sin(y * 0.6) * 0.6))
        for x in range(5, 11):
            rel = (x - 5) / 6
            c = pal[5] if rel < 0.2 else pal[4] if rel < 0.45 else pal[3] if rel < 0.75 else pal[2]
            px(img, x + wob, y, c)
        if y % 5 == 2:
            px(img, 7 + wob, y, (255, 255, 255))
    # inner glow line
    for y in range(S):
        px(img, 7, y, pal[5])
    img2 = outline(img, pal[1])
    return img2


def hanging_tip(name, color):
    pal = ramp(color, 6, spread=0.75, sat_boost=0.2)
    img = new(S, S)
    for y in range(S):
        w = max(0, 3 - y / 4.2)
        for x in range(int(8 - w) - 0, int(8 + w)):
            rel = (x - (8 - w)) / max(1, 2 * w)
            c = pal[5] if rel < 0.3 else pal[4] if rel < 0.55 else pal[3]
            px(img, x, y, c)
    px(img, 7, 14, pal[5])
    px(img, 7, 15, (255, 255, 255))
    return outline(img, pal[1])


# ----------------------------------------------------------------------------- runes & arcane

def dark_slab(name, base):
    pal = ramp(base, 5, spread=0.35)
    f = value_noise(S, S, 4, seed_of(name), 2) * 0.5 + 0.25
    img = from_field(f, pal[:3], 0.3)
    bevel(img, pal[3], pal[0])
    return img


def swirl_frame(t, base_dark="#1a2350", c1="#3b7bff", c2="#bfe6ff", arms=3):
    img = dark_slab("swirl", base_dark)
    p1 = ramp(c1, 5, spread=0.6)
    r, a = polar(S, S)
    for y in range(S):
        for x in range(S):
            rr = r[y, x]
            if rr > 7.2:
                continue
            v = math.sin(a[y, x] * arms + rr * 0.95 - t * 2 * math.pi)
            if v > 0.25:
                k = 4 if v > 0.8 else 3 if v > 0.55 else 2
                if rr < 2:
                    k = 4
                px(img, x, y, p1[k])
            elif v > 0.0:
                px(img, x, y, p1[1])
    disc(img, 7.5, 7.5, 1.2, hexrgb(c2))
    return img


def sun_rune():
    img = dark_slab("sun_rune", "#2a1c10")
    gold = ramp("#ffc83b", 5, spread=0.6, sat_boost=0.2)
    r, a = polar(S, S)
    for y in range(S):
        for x in range(S):
            rr = r[y, x]
            ray = (math.cos(a[y, x] * 8) + 1) / 2
            if rr < 3.2:
                px(img, x, y, gold[4] if rr < 2 else gold[3])
            elif rr < 6.8 and ray > 0.72:
                px(img, x, y, gold[3] if rr < 5 else gold[2])
            elif 3.2 <= rr < 3.9:
                px(img, x, y, gold[1])
    for i in range(16):
        px(img, i, 1, gold[1])
        px(img, i, 14, gold[1])
    return img


def tree_rune():
    img = dark_slab("tree_rune", "#28303a")
    w = ramp("#e9f2ff", 4, spread=0.35)
    # trunk
    for y in range(8, 14):
        px(img, 7, y, w[2])
        px(img, 8, y, w[3])
    # roots
    for (x, y) in [(6, 13), (5, 14), (9, 13), (10, 14), (4, 14), (11, 14)]:
        px(img, x, y, w[2])
    # branches & canopy circle
    disc_pts = []
    r, a = polar(S, S, 7.5, 6.0)
    for y in range(S):
        for x in range(S):
            if 4.2 < r[y, x] < 5.2 and y < 11:
                px(img, x, y, w[3])
    for (x0, y0, x1, y1) in [(7, 8, 4, 4), (8, 8, 11, 4), (7, 7, 6, 3), (8, 7, 9, 3), (7, 8, 3, 7), (8, 8, 12, 7)]:
        line(img, x0, y0, x1, y1, w[2])
    for (x, y) in [(4, 4), (11, 4), (6, 3), (9, 3), (3, 7), (12, 7)]:
        px(img, x, y, (140, 255, 190))
    return img


def knot_rune():
    img = dark_slab("knot_rune", "#0e1a1c")
    t = ramp("#3bd6c8", 5, spread=0.6)
    # interlaced square knot: two overlapping rotated loops
    r, a = polar(S, S)
    for y in range(S):
        for x in range(S):
            dx, dy = x - 7.5, y - 7.5
            d1 = abs(abs(dx) + abs(dy) - 5.5)
            d2 = max(abs(dx), abs(dy))
            if d1 < 0.8:
                over = ((x + y) // 3) % 2 == 0
                px(img, x, y, t[4] if over else t[3])
            elif abs(d2 - 4.5) < 0.6:
                px(img, x, y, t[2])
    for (x, y) in [(7, 7), (8, 8), (7, 8), (8, 7)]:
        px(img, x, y, t[4])
    return img


def star_rune():
    img = dark_slab("star_rune", "#1a0e2a")
    p = ramp("#b45bff", 5, spread=0.65)
    r, a = polar(S, S)
    for y in range(S):
        for x in range(S):
            star = 3 + 3.8 * (math.cos(a[y, x] * 4) + 1) / 2 ** 1.4
            if r[y, x] < star:
                px(img, x, y, p[4] if r[y, x] < 1.8 else p[3] if r[y, x] < 3.5 else p[2])
    for (x, y) in [(2, 2), (13, 3), (3, 12), (12, 13)]:
        px(img, x, y, p[4])
    return img


def eye_rune():
    img = dark_slab("eye_rune", "#200a0e")
    p = ramp("#ff3b4e", 5, spread=0.6)
    for x in range(2, 14):
        o = round(3.4 * math.sin((x - 2) / 11 * math.pi))
        px(img, x, 8 - o, p[3])
        px(img, x, 8 + o, p[3])
    disc(img, 8, 8, 2.6, p[2])
    disc(img, 8, 8, 1.3, (20, 0, 4))
    px(img, 7, 7, (255, 220, 200))
    for (x, y) in [(8, 2), (8, 14), (2, 3), (13, 3), (2, 13), (13, 13)]:
        px(img, x, y, p[1])
    return img


def arcane_pillar_side():
    img = dark_slab("arcane_pillar", "#1e2a5a")
    pal = ramp("#2a3a7a", 5, spread=0.4)
    glow = ramp("#3bd6ff", 4, spread=0.5)
    for y in range(S):
        px(img, 2, y, pal[3])
        px(img, 13, y, pal[0])
        if y % 4 != 3:
            px(img, 7, y, glow[2 + (y % 4 == 1)])
            px(img, 8, y, glow[1 + (y % 4 == 1)])
    for (x, y) in [(5, 2), (10, 6), (5, 10), (10, 13)]:
        px(img, x, y, glow[3])
    return img


def arcane_pillar_top():
    img = dark_slab("arcane_pillar_top", "#1e2a5a")
    glow = ramp("#3bd6ff", 4, spread=0.5)
    r, a = polar(S, S)
    for y in range(S):
        for x in range(S):
            if 5 < r[y, x] < 6.3:
                px(img, x, y, glow[2])
            if r[y, x] < 1.6:
                px(img, x, y, glow[3])
    for k in range(6):
        ang = k * math.pi / 3
        px(img, int(round(7.5 + math.cos(ang) * 3.3)), int(round(7.5 + math.sin(ang) * 3.3)), glow[3])
    return img


def arcane_lamp():
    pal = ramp("#3bd6ff", 6, spread=0.7)
    r, a = polar(S, S)
    f = 1 - np.clip(r / 9, 0, 1)
    img = from_field(f * 0.8 + value_noise(S, S, 4, 77, 2) * 0.2, pal[1:], 0.4)
    frame = ramp("#2a3a7a", 4, spread=0.4)
    for i in range(S):
        for j in (0, S - 1):
            px(img, i, j, frame[1])
            px(img, j, i, frame[1])
    for i in (0, 15):
        for j in (0, 15):
            px(img, i, j, frame[3])
    line(img, 1, 1, 14, 14, (*frame[2], 255))
    line(img, 14, 1, 1, 14, (*frame[2], 255))
    disc(img, 7.5, 7.5, 2.2, (235, 255, 255))
    return img


def arcane_lamp_off():
    """The lamp switched off: a dim, cool glass with the rune lines still visible."""
    pal = ramp("#2a4a78", 6, spread=0.45)
    r, a = polar(S, S)
    f = 1 - np.clip(r / 9, 0, 1)
    img = from_field(f * 0.4 + value_noise(S, S, 4, 77, 2) * 0.3, pal[0:4], 0.4)
    frame = ramp("#2a3a7a", 4, spread=0.4)
    for i in range(S):
        for j in (0, S - 1):
            px(img, i, j, frame[1])
            px(img, j, i, frame[1])
    for i in (0, 15):
        for j in (0, 15):
            px(img, i, j, frame[3])
    line(img, 1, 1, 14, 14, (*frame[2], 255))
    line(img, 14, 1, 1, 14, (*frame[2], 255))
    disc(img, 7.5, 7.5, 2.2, (90, 120, 160))
    return img


def rune_glass(name, frame_col, glass_col):
    img = new(S, S)
    fr = ramp(frame_col, 4, spread=0.4)
    gl = ramp(glass_col, 4, spread=0.5)
    r, a = polar(S, S)
    for y in range(S):
        for x in range(S):
            img[y, x] = (*gl[1], 80)
            if 5.6 < r[y, x] < 6.6 or 2.0 < r[y, x] < 2.8:
                img[y, x] = (*gl[3], 200)
    for k in range(4):
        ang = k * math.pi / 2 + math.pi / 4
        for t in np.linspace(2.8, 5.6, 6):
            px(img, int(round(7.5 + math.cos(ang) * t)), int(round(7.5 + math.sin(ang) * t)), (*gl[2], 190))
    for i in range(S):
        for j in (0, S - 1):
            img[j, i] = (*fr[2 if j == 0 else 1], 255)
            img[i, j] = (*fr[2 if j == 0 else 1], 255)
    return img


def pane_top(frame_col):
    img = new(S, S)
    fr = ramp(frame_col, 4, spread=0.4)
    for y in range(S):
        for x in range(7, 9):
            img[y, x] = (*fr[2], 255)
    return img


# ----------------------------------------------------------------------------- plants

def plant_sprite(kind):
    img = new(S, S)
    if kind == "glimmer_bloom":
        stem = ramp("#3fb88a", 4)
        pet = ramp("#7fd6ff", 5, spread=0.6)
        line(img, 8, 15, 8, 8, stem[2])
        line(img, 8, 12, 5, 10, stem[1])
        line(img, 8, 13, 11, 11, stem[2])
        for (dx, dy) in [(0, -2), (-2, 0), (2, 0), (0, 2), (-1, -1), (1, -1), (-1, 1), (1, 1)]:
            px(img, 8 + dx, 6 + dy, pet[3])
        for (dx, dy) in [(0, -3), (-3, 0), (3, 0)]:
            px(img, 8 + dx, 6 + dy, pet[2])
        px(img, 8, 6, (255, 255, 230))
        px(img, 5, 9, pet[4])
        px(img, 11, 10, pet[4])
    elif kind == "sky_fern":
        g = ramp("#3fdcb4", 5, spread=0.5)
        for (x0, y0, x1, y1, c) in [(8, 15, 3, 5, 2), (8, 15, 13, 5, 3), (8, 15, 8, 2, 4), (8, 15, 1, 10, 1), (8, 15, 15, 10, 2)]:
            line(img, x0, y0, x1, y1, g[c])
        for (x, y) in [(4, 7), (12, 7), (8, 4), (2, 10), (14, 10), (6, 9), (10, 9)]:
            px(img, x, y, g[4])
            px(img, x + 1, y, g[3])
    elif kind == "duskcap":
        cap = ramp("#b45bff", 5, spread=0.6)
        stem = ramp("#d8c8e8", 3)
        for (cx, cy, r, sh) in [(6, 9, 3.2, 12), (11, 11, 2.2, 13)]:
            line(img, int(cx), int(cy), int(cx), 15, stem[1])
            for y in range(int(cy - r), int(cy) + 1):
                for x in range(int(cx - r), int(cx + r) + 1):
                    if (x - cx) ** 2 + ((y - cy) * 1.6) ** 2 <= r * r:
                        px(img, x, y, cap[3] if x < cx else cap[2])
            px(img, int(cx - 1), int(cy - 1), (255, 220, 255))
    elif kind == "frostbell":
        stem = ramp("#7fc8c0", 4)
        bell = ramp("#eaf6ff", 4, spread=0.3)
        line(img, 8, 15, 8, 4, stem[2])
        line(img, 8, 6, 11, 4, stem[1])
        line(img, 8, 8, 5, 6, stem[1])
        for (cx, cy) in [(11, 5), (5, 7), (8, 4)]:
            rect(img, cx - 1, cy, cx + 1, cy + 2, bell[2])
            px(img, cx - 1, cy + 2, bell[3])
            px(img, cx, cy + 3, (140, 220, 255))
    elif kind == "emberbloom":
        stem = ramp("#7a4a30", 4)
        fl = ramp("#ff8a2e", 5, spread=0.6, sat_boost=0.2)
        line(img, 8, 15, 8, 8, stem[2])
        line(img, 8, 12, 11, 10, stem[1])
        for (dx, dy, c) in [(0, -3, 4), (-1, -2, 3), (1, -2, 3), (-2, -1, 2), (2, -1, 2), (0, -1, 4), (-1, 0, 2),
                            (1, 0, 2), (0, 0, 3), (-2, -3, 1), (2, -4, 1)]:
            px(img, 8 + dx, 7 + dy, fl[c])
        px(img, 8, 5, (255, 250, 200))
    elif kind in ("lumiblossom_sapling", "glimmerwood_sapling"):
        trunk = ramp("#7a4a5a" if kind.startswith("lumi") else "#2a5a5a", 4)
        leaf = ramp("#ff7ad0" if kind.startswith("lumi") else "#3fdcb4", 5, spread=0.5)
        line(img, 8, 15, 8, 8, trunk[2])
        line(img, 8, 11, 5, 9, trunk[1])
        for (cx, cy, r) in [(8, 6, 3.2), (5, 8, 2.0), (11, 8, 2.2)]:
            disc(img, cx, cy, r, leaf[2])
            px(img, int(cx - 1), int(cy - 1), leaf[4])
        img = outline(img, leaf[0])
    return img


# ----------------------------------------------------------------------------- dragon blocks

def scale_pattern(base, hx=8, vy=4, radius=4.6, seed=0, sparkle=True):
    """Overlapping fish scales: rows are drawn bottom-first so each scale shows a rounded lower edge."""
    pal = ramp(base, 6, spread=0.7, sat_boost=0.15)
    img = new(S, S, (*pal[0], 255))
    for row in range(S // vy + 2, -3, -1):
        cy = row * vy
        for col in range(-1, S // hx + 2):
            cx = col * hx + (hx // 2 if row % 2 else 0) + 3.5
            for y in range(int(cy - radius) - 1, int(cy + radius) + 2):
                for x in range(int(cx - radius) - 1, int(cx + radius) + 2):
                    d = math.hypot(x - cx, (y - cy) * 1.15)
                    if d > radius:
                        continue
                    if d > radius - 1.0 and y >= cy:
                        c = pal[1]
                    else:
                        lx = (x - cx) / radius
                        ly = (y - cy) / radius
                        light = 0.55 - ly * 0.5 - lx * 0.25
                        c = pal[2] if light < 0.35 else pal[3] if light < 0.65 else pal[4] if light < 0.95 else pal[5]
                    px(img, x % S, y % S, c)
    if sparkle:
        rng = np.random.default_rng(seed)
        for _ in range(2):
            x, y = rng.integers(0, S, 2)
            px(img, x, y, pal[5])
    return img


def scales(name, base):
    return scale_pattern(base, seed=seed_of(name))


def nest():
    pal = ramp("#b08a4a", 5, spread=0.5)
    img = new(S, S, (*pal[1], 255))
    rng = np.random.default_rng(42)
    for _ in range(26):
        x, y = rng.integers(0, S, 2)
        dx = rng.choice([-1, 1])
        ln = rng.integers(3, 7)
        c = pal[rng.integers(2, 5)]
        for i in range(ln):
            px(img, (x + i * dx) % S, (y + i // 2) % S, c)
    for _ in range(6):
        x, y = rng.integers(0, S, 2)
        px(img, x, y, pal[0])
    return img


def bone_side():
    pal = ramp("#e8dcc0", 5, spread=0.35)
    img = from_field(value_noise(S, S, 2, 5, 2) * 0.3 + 0.5, pal[1:], 0.3)
    for x in (0, 1, 14, 15):
        for y in range(S):
            px(img, x, y, pal[2] if x in (1, 14) else pal[1])
    for y in (3, 4, 11, 12):
        for x in range(2, 14):
            px(img, x, y, pal[2] if y in (3, 11) else pal[4])
    return img


def bone_top():
    pal = ramp("#e8dcc0", 5, spread=0.35)
    img = from_field(value_noise(S, S, 2, 6, 2) * 0.3 + 0.5, pal[2:], 0.3)
    for (cx, cy) in [(4, 4), (11, 4), (4, 11), (11, 11)]:
        disc(img, cx, cy, 2.2, pal[1])
        disc(img, cx, cy, 1.0, pal[0])
    bevel(img, pal[4], pal[0])
    return img


# ----------------------------------------------------------------------------- sky gateway & lantern

def gateway_frames():
    frames = []
    for i in range(16):
        f = swirl_frame(i / 16, base_dark="#141030", c1="#8a5bff", c2="#fff0ff", arms=2)
        frames.append(f)
    return np.concatenate(frames, axis=0)


def gateway_side():
    img = polished("gateway_side", "#9fb4d8")
    pal = ramp("#3bd6ff", 4, spread=0.6)
    gold = ramp("#ffc83b", 4, spread=0.5)
    for x in range(2, 14):
        px(img, x, 3, gold[2])
        px(img, x, 12, gold[1])
    for (x, y) in [(5, 7), (8, 6), (11, 7), (6, 9), (10, 9), (8, 10)]:
        px(img, x, y, pal[3])
    line(img, 5, 7, 8, 6, pal[2])
    line(img, 8, 6, 11, 7, pal[2])
    return img


def lumi_lantern():
    pink = ramp("#ff7ad0", 6, spread=0.6, sat_boost=0.15)
    gold = ramp("#ffc83b", 4, spread=0.5)
    img = new(S, S)
    r, a = polar(S, S)
    f = 1 - np.clip(r / 10, 0, 1)
    glow = from_field(f, pink[2:], 0.5)
    img = glow
    for i in range(S):
        px(img, i, 0, gold[2])
        px(img, i, 15, gold[1])
        px(img, 0, i, gold[2])
        px(img, 15, i, gold[1])
    disc(img, 7.5, 7.5, 2.0, (255, 245, 250))
    return img


# ============================================================================= build all

def main():
    os.makedirs(OUT, exist_ok=True)
    # --- terrain
    skystone = stone("skystone", "#8a9cc0", cracks=3, spread=0.45)
    out("skystone", skystone)
    out("cobbled_skystone", cobble("cobbled_skystone", "#8a9cc0"))
    out("polished_skystone", polished("polished_skystone", "#93a6c8"))
    out("skystone_bricks", bricks("skystone_bricks", "#93a6c8", hexrgb("#3c4766")))
    sky_dirt = soil("sky_dirt", "#7a5a6a", specks=hexrgb("#a88aa0"))
    out("sky_dirt", sky_dirt)
    out("sky_grass_block_top", grass_top("sky_grass_block_top", "#3fd6a0", flowers=hexrgb("#c8fff0")))
    out("sky_grass_block_side", grass_side("sky_grass_block_side", sky_dirt, "#3fd6a0"))
    shadow_soil = soil("shadow_soil", "#3a2a48", specks=hexrgb("#7a4aa0"))
    out("shadow_soil", shadow_soil)
    out("dusk_grass_block_top", grass_top("dusk_grass_block_top", "#7a40a8", flowers=hexrgb("#e0a0ff")))
    out("dusk_grass_block_side", grass_side("dusk_grass_block_side", shadow_soil, "#7a40a8"))
    shadowstone = stone("shadowstone", "#3a2c4e", veins=(hexrgb("#8a4ad8"), 2), spread=0.38)
    out("shadowstone", shadowstone)
    rimestone = stone("rimestone", "#cfe6ff", veins=(hexrgb("#ffffff"), 3), spread=0.35)
    out("rimestone", rimestone)
    emberstone = stone("emberstone", "#4a2a2a", veins=(hexrgb("#ff8a2e"), 4), spread=0.4)
    out("emberstone", emberstone)
    stormstone = stone("stormstone", "#5a6478", veins=(hexrgb("#e8f080"), 2), spread=0.4)
    out("stormstone", stormstone)

    # --- temple
    out("sunstone", stone("sunstone", "#e8d6a8", cells=2, spread=0.25, dither=0.3))
    out("sunstone_bricks", bricks("sunstone_bricks", "#e8d6a8", hexrgb("#9a8458")))
    pillar = new(S, S)
    sp = ramp("#e8d6a8", 5, spread=0.35)
    for x in range(S):
        c = sp[[1, 3, 4, 3, 2, 3, 4, 3, 2, 3, 4, 3, 2, 3, 4, 1][x]]
        for y in range(S):
            pillar[y, x] = (*c, 255)
    for x in range(S):
        pillar[0, x] = (*sp[4], 255)
        pillar[15, x] = (*sp[0], 255)
    out("sunstone_pillar", pillar)
    ptop = polished("sunstone_pillar_top", "#e8d6a8")
    r, a = polar(S, S)
    for y in range(S):
        for x in range(S):
            if 4.5 < r[y, x] < 5.5:
                px(ptop, x, y, sp[1])
    out("sunstone_pillar_top", ptop)
    chis = polished("chiseled_sunstone", "#e8d6a8")
    gold = ramp("#ffc83b", 4, spread=0.5)
    for y in range(S):
        for x in range(S):
            if 2.5 < r[y, x] < 3.6:
                px(chis, x, y, gold[2])
            elif r[y, x] < 1.5:
                px(chis, x, y, gold[3])
            elif 4.5 < r[y, x] < 6 and (math.cos(a[y, x] * 8) > 0.6):
                px(chis, x, y, gold[1])
    out("chiseled_sunstone", chis)
    vt = scale_pattern("#3a9a6a", sparkle=False)
    out("verdant_tiles", vt)
    out("ruined_bricks", bricks("ruined_bricks", "#8a8478", hexrgb("#3a362e"), worn=0.06))
    out("cracked_ruined_bricks", bricks("ruined_bricks", "#8a8478", hexrgb("#3a362e"), worn=0.06, cracked=True))
    out("mossy_ruined_bricks", bricks("ruined_bricks", "#8a8478", hexrgb("#3a362e"), worn=0.06, moss="#4aa860"))

    # --- wood
    out("lumiblossom_log", log_side("lumiblossom_log", "#6a3a4e", accent=hexrgb("#ff9ad8")))
    out("lumiblossom_log_top", log_top("lumiblossom_log_top", "#f0b8c8", "#6a3a4e"))
    out("lumiblossom_planks", planks("lumiblossom_planks", "#f0b8c0"))
    out("lumiblossom_leaves", leaves("lumiblossom_leaves", "#ff6ac0", hexrgb("#ffd6f0"), sparkle=hexrgb("#ffffff")))
    out("glimmerwood_log", log_side("glimmerwood_log", "#24484e", glow=hexrgb("#6affe8")))
    out("glimmerwood_log_top", log_top("glimmerwood_log_top", "#5ac8b8", "#24484e"))
    out("glimmerwood_planks", planks("glimmerwood_planks", "#4aa8a0"))
    out("glimmerwood_leaves", leaves("glimmerwood_leaves", "#22c8a8", hexrgb("#a8fff0"), holes=0.2, sparkle=hexrgb("#e8fff8")))
    out("lumiblossom_sapling", plant_sprite("lumiblossom_sapling"))
    out("glimmerwood_sapling", plant_sprite("glimmerwood_sapling"))
    for p in ["glimmer_bloom", "sky_fern", "duskcap", "frostbell", "emberbloom"]:
        out(p, plant_sprite(p))

    # --- ores
    out("moonsilver_ore", ore("moonsilver_ore", skystone, "#dfe8ff"))
    out("aquamarine_ore", ore("aquamarine_ore", skystone, "#3bf0e0", "gem"))
    out("frostite_ore", ore("frostite_ore", rimestone, "#5ab8ff", "gem"))
    out("magmite_ore", ore("magmite_ore", emberstone, "#ff6a1e"))
    out("stormium_ore", ore("stormium_ore", stormstone, "#ffe83b"))
    out("umbrite_ore", ore("umbrite_ore", shadowstone, "#c06aff", "gem"))
    out("celestium_ore", ore("celestium_ore", skystone, "#fff6d8", "gem"))
    out("moonsilver_block", metal_block("moonsilver_block", "#c8d4f0", "star"))
    out("aquamarine_block", metal_block("aquamarine_block", "#3bd6c8", "gem"))
    out("frostite_block", metal_block("frostite_block", "#8ac8ff", "snow"))
    out("magmite_block", metal_block("magmite_block", "#e85a1e", "flame"))
    out("stormium_block", metal_block("stormium_block", "#f0d83b", "bolt"))
    out("umbrite_block", metal_block("umbrite_block", "#6a3aa8", "eye"))
    out("dragonsteel_block", metal_block("dragonsteel_block", "#a82a3a", "scale"))
    out("celestium_block", metal_block("celestium_block", "#fff0c8", "star"))

    # --- crystals
    for c, col in CRYSTALS.items():
        out(f"{c}_crystal_block", crystal_block(f"{c}_crystal_block", col))
        out(f"{c}_crystal_cluster", crystal_cluster(f"{c}_crystal_cluster", col))
        out(f"{c}_hanging_crystal_body", hanging_body(c, col))
        out(f"{c}_hanging_crystal_tip", hanging_tip(c, col))

    # --- runes (swirl and vortex are animated)
    out("swirl_rune_block", np.concatenate([swirl_frame(i / 16) for i in range(16)], axis=0), frames=True, frametime=3)
    out("vortex_block", np.concatenate([swirl_frame(i / 12, "#0a1830", "#3bd6ff", "#ffffff", arms=4) for i in range(12)], axis=0),
        frames=True, frametime=2)
    out("sun_rune_block", sun_rune())
    out("tree_rune_block", tree_rune())
    out("knot_rune_block", knot_rune())
    out("star_rune_block", star_rune())
    out("eye_rune_block", eye_rune())
    out("arcane_pillar", arcane_pillar_side())
    out("arcane_pillar_top", arcane_pillar_top())
    out("arcane_lamp", arcane_lamp())
    out("arcane_lamp_off", arcane_lamp_off())
    out("rune_glass", rune_glass("rune_glass", "#2a3a7a", "#5ab8ff"))
    out("rune_glass_pane_top", pane_top("#2a3a7a"))
    out("shadow_rune_glass", rune_glass("shadow_rune_glass", "#2a1a3a", "#b45bff"))
    out("shadow_rune_glass_pane_top", pane_top("#2a1a3a"))

    # --- dragon blocks
    out("dragon_nest", nest())
    out("dragon_bone_block", bone_side())
    out("dragon_bone_block_top", bone_top())
    out("fire_scale_block", scales("fire_scale_block", "#d8302a"))
    out("ice_scale_block", scales("ice_scale_block", "#8ad8ff"))
    out("lightning_scale_block", scales("lightning_scale_block", "#f0c83b"))
    out("water_scale_block", scales("water_scale_block", "#2a7ad8"))

    # --- custom models
    out("sky_gateway_top", gateway_frames(), frames=True, frametime=2)
    out("sky_gateway_side", gateway_side())
    out("lumi_lantern", lumi_lantern())
    print(f"wrote {len(written)} block textures")


if __name__ == "__main__":
    main()
