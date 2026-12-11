#!/usr/bin/env python3
"""Item and armor textures for weapons, bows, staffs and armor sets (original pixel art).

Weapons are drawn in "blade space": t runs along the diagonal from the pommel (bottom-left, t=0)
to the tip (top-right, t=1); s is the signed distance across it in diagonal pixels (negative = the
lit upper-left side). Every weapon is a function (t, s) -> colour, then shaded and outlined.

Run: python3 tools/gen_combat_textures.py
"""
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
from texlib import *  # noqa

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions")
ITEM = os.path.join(ROOT, "textures", "item")
written = []


def out(name, img):
    save(img, os.path.join(ITEM, name + ".png"))
    written.append(name)


def C(h):
    return hexrgb(h) if isinstance(h, str) else h


def diag(N, fn, outline_col="#140f1e"):
    img = new(N, N)
    L = 2 * (N - 1)
    for y in range(N):
        for x in range(N):
            tl = x + (N - 1 - y)
            s = x + y - (N - 1)
            c = fn(tl / L, s, tl)
            if c is not None:
                img[y, x] = (*C(c)[:3], 255) if len(C(c)) == 3 else C(c)
    return outline(img, C(outline_col))


def at(N, t, s=0):
    L = 2 * (N - 1)
    tl = t * L
    return int(round((tl + s) / 2)), int(round(N - 1 - (tl - s) / 2))


def edge_shade(pal, s, k):
    """Classic blade shading: bright edge on the lit side, a ridge, darker far side."""
    n = len(pal)
    if s <= -k:
        return pal[n - 1]
    if s >= k:
        return pal[1]
    if s == 0:
        return pal[n - 2]
    return pal[n - 3] if s < 0 else pal[2]


def round_shade(pal, s, k):
    if k <= 0:
        return pal[len(pal) // 2]
    f = (s + k) / (2 * k)  # 0 lit .. 1 dark
    i = int(round((1 - f) * (len(pal) - 2))) + 1
    return pal[max(0, min(len(pal) - 1, i))]


def gem(img, cx, cy, r, base):
    pal = ramp(base, 5, spread=0.7, sat_boost=0.2)
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if d <= r:
                lit = (x + 0.5 - cx) + (y + 0.5 - cy) < 0
                px(img, x, y, pal[3] if lit else pal[1])
    px(img, int(cx - r * 0.4), int(cy - r * 0.4), (255, 255, 255))
    if r >= 2:
        px(img, int(cx - r * 0.4) + 1, int(cy - r * 0.4), pal[4])


def grip_wrap(pal, s, tl, k=1):
    if (tl // 2) % 2 == 0:
        return pal[1] if s > 0 else pal[2]
    return pal[3] if s < 0 else pal[2]


# ============================================================================ named weapons

def frostbite_blade():
    N = 32
    ice = ramp("#7fe6ff", 6, spread=0.7)
    steel = ramp("#b8c4d8", 5)
    grip = ramp("#2a4a9a", 4)

    def f(t, s, tl):
        if t < 0.07:
            return steel[3] if abs(s) <= 2 else None
        if t < 0.24:
            return grip_wrap(grip, s, tl) if abs(s) <= 1 else None
        if t < 0.30:  # crossguard with icy spikes
            if abs(s) <= 6 - (1 if tl % 2 else 0):
                return round_shade(steel, s, 6)
            return None
        k = 3 if t < 0.85 else max(0, int(3 - (t - 0.85) * 22))
        # jagged crystal edge: little teeth on both sides
        tooth = 1 if (tl % 6) in (0, 1) and t < 0.85 else 0
        if abs(s) <= k + tooth:
            if (tl + 2 * s) % 9 == 0 and abs(s) < k:
                return (240, 255, 255)
            return edge_shade(ice, s, k + tooth)
        return None
    img = diag(N, f, "#0e2440")
    x, y = at(N, 0.27)
    gem(img, x, y, 1.6, "#3a8aff")
    out("frostbite_blade", img)


def tidecutter_greatsword():
    N = 32
    blade = ramp("#3ad8e0", 6, spread=0.7)
    gold = ramp("#e8b83a", 5, spread=0.6)
    grip = ramp("#5a3a24", 4)

    def f(t, s, tl):
        if t < 0.05:
            return gold[3] if abs(s) <= 2 else None
        if t < 0.2:
            return grip_wrap(grip, s, tl) if abs(s) <= 1 else None
        if t < 0.27:
            w = 7 if t > 0.22 else 5
            return round_shade(gold, s, w) if abs(s) <= w else None
        k = 4 if t < 0.88 else max(0, int(4 - (t - 0.88) * 36))
        serr = 2 if (tl % 5) < 2 and s > 0 and t < 0.88 else 0  # serrated back edge
        if -k <= s <= k + serr:
            if s == -k + 1 and t < 0.88:
                return gold[3]  # gilded fuller line
            return edge_shade(blade, s, k + (serr if s > 0 else 0))
        return None
    img = diag(N, f, "#0c2830")
    x, y = at(N, 0.235)
    gem(img, x, y, 2.2, "#3aff6a")
    out("tidecutter_greatsword", img)


def magma_cleaver():
    N = 32
    rock = ramp("#3a2a2e", 6, spread=0.45)
    lava = ramp("#ff7a1e", 5, spread=0.5, sat_boost=0.3)
    grip = ramp("#2a1a14", 4)
    noise = value_noise(32, 32, 5, 7, 2)

    def f(t, s, tl):
        if t < 0.06:
            return lava[2] if abs(s) <= 2 else None
        if t < 0.22:
            return grip_wrap(grip, s, tl) if abs(s) <= 1 else None
        if t < 0.28:
            return round_shade(rock, s, 5) if abs(s) <= 5 else None
        k = 5 if t < 0.8 else max(0, int(5 - (t - 0.8) * 30))
        if -k <= s <= k - (1 if s > 0 and tl % 3 == 0 else 0):
            n = noise[(tl // 2) % 32, (s + 16) % 32]
            if 0.47 < n < 0.55 or (s == 0 and tl % 4 != 1):
                return lava[4] if abs(n - 0.51) < 0.02 else lava[3]
            if s <= -k:
                return lava[2]
            return edge_shade(rock, s, k)
        return None
    out("magma_cleaver", diag(N, f, "#1a0806"))


def skyshatter():
    N = 32
    blade = ramp("#f4f2ea", 6, spread=0.45)
    gold = ramp("#e8c04a", 5)
    grip = ramp("#7a1a24", 4)

    def f(t, s, tl):
        if t < 0.06:
            return gold[3] if abs(s) <= 2 else None
        if t < 0.2:
            return grip_wrap(grip, s, tl) if abs(s) <= 1 else None
        if t < 0.28:
            w = 7 - abs(int((t - 0.24) * 60))
            return round_shade(gold, s, 7) if abs(s) <= max(3, w) else None
        k = 5 if t < 0.86 else max(0, int(5 - (t - 0.86) * 40))
        if abs(s) <= k:
            if abs(s) == k - 1 and t < 0.86:
                return gold[2] if s > 0 else gold[3]
            return edge_shade(blade, s, k)
        return None
    img = diag(N, f, "#2a2430")
    x, y = at(N, 0.24)
    gem(img, x, y, 2.4, "#ff2a3a")
    out("skyshatter", img)


def nightspire_halberd():
    N = 32
    shaft = ramp("#b0242a", 5)
    dark = ramp("#2a2438", 6, spread=0.5)
    edge = ramp("#8a7ab0", 4)

    def f(t, s, tl):
        if t < 0.04:
            return dark[3] if abs(s) <= 1 else None
        if t < 0.66:
            if (tl // 3) % 6 == 0:
                return dark[3] if abs(s) <= 1 else None  # metal bands
            return round_shade(shaft, s, 1) if abs(s) <= 1 else None
        # head: spike + axe blade on the far side + hook on the lit side
        if t < 0.98:
            spike = max(0, int(2 - (t - 0.88) * 30)) if t > 0.88 else 2
            if abs(s) <= spike:
                return edge_shade(dark, s, spike)
            if 0.68 < t < 0.84 and 0 < s <= 4 + int((t - 0.68) * 40):
                return edge[3] if s >= 3 + int((t - 0.68) * 40) else round_shade(dark, s, 8)
            if 0.7 < t < 0.78 and -5 <= s < 0:
                return dark[4] if s == -5 else dark[3]
        return None
    img = diag(N, f, "#0c0814")
    x, y = at(N, 0.7)
    gem(img, x, y, 1.2, "#ff2a3a")
    out("nightspire_halberd", img)


def galewind_katana():
    N = 32
    steel = ramp("#a8b0bc", 6, spread=0.55)
    grip = ramp("#3aa84a", 4)
    tsuba = ramp("#3a3a44", 4)

    def f(t, s, tl):
        if t < 0.05:
            return tsuba[2] if abs(s) <= 1 else None
        if t < 0.3:
            if abs(s) <= 1:
                return (240, 230, 200) if (tl % 4 == 0 and s == 0) else grip_wrap(grip, s, tl)
            return None
        if t < 0.33:
            return round_shade(tsuba, s, 3) if abs(s) <= 3 else None
        curve = int(round(((t - 0.33) / 0.67) ** 2 * 2))  # gentle curve towards the back
        k = 1 if t < 0.93 else 0
        ss = s + curve
        if -k <= ss <= k + 1:
            if ss == -k:
                return steel[5]
            return steel[3] if ss <= 0 else steel[1]
        return None
    out("galewind_katana", diag(N, f, "#16181e"))


def stormrune_greatsword():
    N = 32
    blade = ramp("#24242c", 6, spread=0.35)
    rune = ramp("#3ae8ff", 4, spread=0.5)
    grip = ramp("#1a1a22", 4)

    def f(t, s, tl):
        if t < 0.06:
            return rune[2] if abs(s) <= 2 else None
        if t < 0.2:
            return grip_wrap(grip, s, tl) if abs(s) <= 1 else None
        if t < 0.28:
            return round_shade(blade, s, 6) if abs(s) <= (6 if t > 0.22 else 3) else None
        k = 5 if t < 0.86 else max(0, int(5 - (t - 0.86) * 40))
        if abs(s) <= k:
            if s <= -k:
                return rune[2]
            # runes: short glyph strokes down the middle
            g = (tl // 5) % 4
            if t < 0.84 and abs(s) <= 2 and ((g == 0 and s == 0) or (g == 1 and abs(s) == 1 and tl % 5 < 3)
                                              or (g == 2 and tl % 5 == 2) or (g == 3 and s == -1 + (tl % 3))):
                return rune[3] if tl % 5 != 4 else rune[2]
            return edge_shade(blade, s, k)
        return None
    img = diag(N, f, "#08080c")
    x, y = at(N, 0.24)
    gem(img, x, y, 1.8, "#3ae8ff")
    out("stormrune_greatsword", img)


def bonecaller_scepter():
    N = 32
    gold = ramp("#e8b43a", 5)
    bone = ramp("#efe6cc", 5, spread=0.45)

    def f(t, s, tl):
        if t < 0.05:
            return gold[3] if abs(s) <= 2 else None
        if t < 0.66:
            if (tl // 2) % 7 == 0:
                return gold[4] if abs(s) <= 2 else None
            return round_shade(gold, s, 1) if abs(s) <= 1 else None
        if t < 0.7:
            return round_shade(gold, s, 4) if abs(s) <= 4 else None
        return None
    img = diag(N, f, "#2a1a0a")
    # skull at the top, drawn upright in screen space
    cx, cy = at(N, 0.83)
    sk = new(N, N)
    disc(sk, cx, cy - 1, 4.6, bone[3])
    rect(sk, cx - 2, cy + 2, cx + 2, cy + 4, bone[2])
    for dx in (-2, 1):
        rect(sk, cx + dx, cy - 1, cx + dx + 1, cy, (40, 10, 14))
        px(sk, cx + dx, cy - 1, (255, 60, 60))
    px(sk, cx, cy + 1, (60, 30, 30))
    for x in range(cx - 2, cx + 3, 2):
        px(sk, x, cy + 4, (60, 40, 30))
    for y in range(cy - 5, cy + 1):
        px(sk, cx - 4, y, bone[4]) if sk[y, cx - 4, 3] else None
    sk = outline(sk, (42, 26, 12))
    img = overlay(img, sk)
    gem(img, *at(N, 0.68), 1.4, "#3aff7a")
    out("bonecaller_scepter", img)


def moonsilver_battleaxe():
    N = 32
    stone = ramp("#8a90a0", 6, spread=0.5)
    wood = ramp("#7a5232", 4)

    def f(t, s, tl):
        if t < 0.05:
            return stone[3] if abs(s) <= 1 else None
        if t < 0.98:
            if 0.62 < t < 0.92:
                c = (t - 0.77) / 0.15  # -1..1 across the head height
                w = int(11 - 4 * c * c)
                if 2 <= abs(s) <= w:
                    if abs(s) >= w - 1:
                        return stone[5] if s < 0 else stone[2]
                    return round_shade(stone, s, w)
            if abs(s) <= 1:
                if t > 0.92:
                    return stone[3]
                return round_shade(wood, s, 1) if (tl // 2) % 8 else stone[2]
        return None
    img = diag(N, f, "#14141c")
    gem(img, *at(N, 0.77), 2.0, "#3aff6a")
    out("moonsilver_battleaxe", img)


def starfall_hammer():
    N = 32
    white = ramp("#e8ecf4", 6, spread=0.45)
    gold = ramp("#e8b83a", 5)
    shaft = ramp("#3a3448", 4)

    def f(t, s, tl):
        if t < 0.05:
            return gold[3] if abs(s) <= 2 else None
        if t < 0.62:
            if (tl // 2) % 6 == 0:
                return gold[3] if abs(s) <= 1 else None
            return round_shade(shaft, s, 1) if abs(s) <= 1 else None
        if t < 0.94:
            k = 6
            spike = 2 if (tl % 6) < 2 else 0
            if abs(s) <= k + spike:
                if abs(s) > k:
                    return white[5] if s < 0 else white[2]
                if (tl // 2) % 5 == 0 or abs(s) == 3:
                    return gold[3] if s <= 0 else gold[2]
                return round_shade(white, s, k)
        if t < 0.99:
            return white[4] if abs(s) <= 1 else None
        return None
    img = diag(N, f, "#1c1a26")
    gem(img, *at(N, 0.78), 1.8, "#ffe84a")
    out("starfall_hammer", img)


# ============================================================================ basic tools (16px)

def basic_sword(name, base, grip_c="#5a3a24", N=16):
    blade = ramp(base, 6, spread=0.6)
    grip = ramp(grip_c, 4)

    def f(t, s, tl):
        if t < 0.08:
            return blade[2] if abs(s) <= 1 else None
        if t < 0.25:
            return grip_wrap(grip, s, tl) if s == 0 else None
        if t < 0.32:
            return round_shade(blade, s, 3) if abs(s) <= 3 else None
        k = 1 if t < 0.92 else 0
        return edge_shade(blade, s, k) if abs(s) <= k else None
    out(name, diag(N, f))


def basic_axe(name, base, N=16):
    head = ramp(base, 6, spread=0.6)
    wood = ramp("#7a5232", 4)
    img = new(N, N)

    def f(t, s, tl):
        if 0.58 < t < 0.9 and -5 <= s <= -1:
            w = int(5 - abs(t - 0.74) * 20)
            if -w <= s:
                return head[5] if s == -w else round_shade(head, s, 5)
        if t < 0.96 and s == 0:
            return round_shade(wood, s, 1) if t < 0.88 else head[3]
        return None
    out(name, diag(N, f))


def basic_pickaxe(name, base, N=16):
    head = ramp(base, 6, spread=0.6)
    wood = ramp("#7a5232", 4)

    def f(t, s, tl):
        if t < 0.86 and s == 0:
            return round_shade(wood, s, 1)
        return None
    img = diag(N, f)
    h = new(N, N)
    # crescent head: an arc around the handle's top, thick in the middle, pointed at both ends
    for a in np.linspace(-math.pi * 0.95, -math.pi * 0.05, 120):
        x, y = 3.5 + math.cos(a + math.pi / 4) * 10.5, 12.5 + math.sin(a + math.pi / 4) * 10.5
        k = abs((a + math.pi / 2) / (math.pi * 0.45))
        th = 2 if k < 0.55 else 1
        for d in range(th):
            px(h, int(x - d * 0.7), int(y + d * 0.7), head[4 - d * 2])
    h = outline(h, (20, 16, 24))
    out(name, overlay(img, h))


def spear_textures(name, base):
    head = ramp(base, 6, spread=0.6)
    wood = ramp("#7a5232", 4)

    def f(t, s, tl):
        if t > 0.72:
            k = max(0, int(3 - (t - 0.72) * 12))
            if abs(s) <= k:
                return edge_shade(head, s, k)
            return None
        if abs(s) <= (1 if t > 0.1 else 0):
            return round_shade(wood, s, 1) if (tl // 3) % 5 else head[2]
        return None
    out(name, diag(16, f))
    big = diag(32, f)
    out(name + "_in_hand", flip_h(big))


# ============================================================================ bows

def bow_frames(name, wood_c, string_c, accent_c, flaming=False):
    N = 32
    wood = ramp(wood_c, 5)
    acc = ramp(accent_c, 4)
    for pull in (None, 0, 1, 2):
        img = new(N, N)
        cx, cy, r = 31, 31, 27
        ends = []
        for a in np.linspace(math.pi, 1.5 * math.pi, 220):
            x, y = cx + math.cos(a) * r, cy + math.sin(a) * r
            k = (a - math.pi) / (0.5 * math.pi)
            th = 2 if 0.25 < k < 0.75 else 1
            for d in range(th + 1):
                px(img, int(x + d * 0.7), int(y + d * 0.7), wood[3 - d] if d < 3 else wood[1])
        # grip and limb tips
        gx, gy = int(cx + math.cos(1.25 * math.pi) * r), int(cy + math.sin(1.25 * math.pi) * r)
        rect(img, gx, gy, gx + 2, gy + 2, acc[2])
        px(img, gx, gy, acc[3])
        tip1 = (int(cx - r), int(cy - 1))
        tip2 = (int(cx - 1), int(cy - r))
        for (tx, ty) in (tip1, tip2):
            rect(img, tx, ty - 1 if tx < 10 else ty, tx + 1, ty + (0 if tx < 10 else 1), acc[3])
        sc = C(string_c)
        if pull is None:
            line(img, tip1[0] + 1, tip1[1] - 2, tip2[0] - 2, tip2[1] + 1, sc)
        else:
            d = [3, 5, 7][pull]
            nx, ny = (tip1[0] + tip2[0]) // 2 + d, (tip1[1] + tip2[1]) // 2 + d
            line(img, tip1[0] + 1, tip1[1] - 2, nx, ny, sc)
            line(img, tip2[0] - 2, tip2[1] + 1, nx, ny, sc)
            # arrow from the nock towards the upper-left
            hx, hy = gx - 4 + (2 - pull), gy - 4 + (2 - pull)
            line(img, nx, ny, hx, hy, (150, 110, 70))
            for k in range(3):
                px(img, hx - k, hy, (200, 205, 215))
                px(img, hx, hy - k, (200, 205, 215))
            px(img, nx, ny - 1, (230, 230, 230))
            px(img, nx - 1, ny, (230, 230, 230))
            if flaming:
                px(img, hx - 1, hy - 1, (255, 170, 40))
                px(img, hx - 2, hy - 1, (255, 90, 20))
        img = outline(img, (24, 14, 20))
        out(name + ("" if pull is None else f"_pulling_{pull}"), img)


# ============================================================================ staffs

STAFF_COLORS = {
    "green": "#3ae86a", "blue": "#3a8aff", "purple": "#b44aff", "lime": "#9aff3a", "pink": "#ff6ad0",
    "red": "#ff3a3a", "cyan": "#5af0ff", "white": "#f4f8ff", "violet": "#c88aff", "silver": "#c8d0e0",
    "gold": "#ffd03a", "bronze": "#d08a4a", "yellow": "#ffe83a",
}


def staff_shaft(N, wood_c, top_t, band_c=None, s_width=1):
    wood = ramp(wood_c, 4)
    band = ramp(band_c, 4) if band_c else None

    def f(t, s, tl):
        if t < top_t and abs(s) <= s_width:
            if t < 0.04:
                return band[2] if band else wood[1]
            if band and (tl // 2) % 9 == 0:
                return band[2 + (s < 0)]
            return round_shade(wood, s, s_width)
        return None
    return diag(N, f, "#160e10")


def glow_disc(img, cx, cy, r, base):
    pal = ramp(base, 5, spread=0.7, sat_boost=0.25)
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy) / r
            if d <= 1:
                px(img, x, y, pal[4] if d < 0.35 else pal[3] if d < 0.7 else pal[2])


def head_layer(N):
    return new(N, N)


def staff_lantern(color):
    N = 32
    img = staff_shaft(N, "#3a2a2a", 0.66, "#8a8a9a")
    h = head_layer(N)
    cx, cy = 22, 9
    iron = ramp("#3a3a4a", 4)
    glow_disc(h, cx + 0.5, cy + 0.5, 4.2, STAFF_COLORS[color])
    for i in range(-5, 6):
        for (x, y) in ((cx + i, cy - 5), (cx + i, cy + 5), (cx - 5, cy + i), (cx + 5, cy + i)):
            px(h, x, y, iron[2] if (x + y) % 2 else iron[3])
    for (x, y) in ((cx - 5, cy - 5), (cx + 5, cy - 5), (cx - 5, cy + 5), (cx + 5, cy + 5)):
        px(h, x, y, iron[3])
    line(h, cx - 2, cy - 6, cx + 2, cy - 6, iron[2])
    px(h, cx, cy - 7, iron[3])
    px(h, cx - 1, cy - 8, iron[2]); px(h, cx + 1, cy - 8, iron[2]); px(h, cx, cy - 9, iron[2])
    h = outline(h, (14, 12, 20))
    return overlay(img, h)


def staff_phial(color):
    N = 32
    img = staff_shaft(N, "#6a4a2a", 0.62, "#d0a84a")
    h = head_layer(N)
    cx, cy = 21, 10
    glass = (200, 230, 240, 150)
    liquid = ramp(STAFF_COLORS[color], 5, spread=0.6)
    disc(h, cx, cy + 1, 5.2, glass)
    for y in range(cy - 1, cy + 7):
        for x in range(cx - 6, cx + 6):
            if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy - 1) ** 2 <= 4.4 ** 2:
                px(h, x, y, liquid[3] if (x + y) % 5 else liquid[4])
    rect(h, cx - 1, cy - 6, cx, cy - 4, (200, 230, 240, 170))
    rect(h, cx - 2, cy - 8, cx + 1, cy - 7, (150, 100, 60))
    px(h, cx - 3, cy - 1, (255, 255, 255)); px(h, cx - 3, cy, (255, 255, 255))
    # hook from the shaft holding the phial
    gold = ramp("#d0a84a", 4)
    for (x, y) in ((cx + 3, cy - 9), (cx + 4, cy - 9), (cx + 5, cy - 8), (cx + 5, cy - 7), (cx + 4, cy - 6),
                   (cx + 2, cy - 9), (cx + 1, cy - 9)):
        px(h, x, y, gold[2])
    h = outline(h, (16, 20, 30))
    return overlay(img, h)


def staff_tidehook(color):
    N = 32
    img = staff_shaft(N, "#2a6a6a", 0.64, "#c8b06a")
    h = head_layer(N)
    body = ramp("#3ab0a8" if color != "red" else "#c85a3a", 5) if color != "green" else ramp("#4ab05a", 5)
    cx, cy = 21, 10
    # spiral hook like a curled seahorse tail
    pts = []
    for a in np.linspace(0, 3.6 * math.pi, 160):
        r = 7.5 - a * 0.55
        if r < 1:
            break
        pts.append((cx + math.cos(a - 0.8) * r, cy + math.sin(a - 0.8) * r, r))
    for (x, y, r) in pts:
        th = 1.6 if r > 4 else 1.0
        disc(h, x, y, th, body[3] if r > 3 else body[2])
    # head-like crest with a gem eye
    disc(h, cx + 5, cy - 6, 2.4, body[3])
    h = outline(h, (10, 24, 26))
    gem(h, cx + 0.5, cy + 0.5, 1.8, STAFF_COLORS[color])
    gem(h, cx + 5, cy - 6, 1.0, STAFF_COLORS[color])
    return overlay(img, h)


def staff_snowflake(color):
    N = 32
    img = staff_shaft(N, "#c8d8e8", 0.64, "#5a7aa8")
    h = head_layer(N)
    ice = ramp(STAFF_COLORS[color], 5, spread=0.55)
    cx, cy = 22.5, 9.5
    for k in range(6):
        a = k * math.pi / 3 + math.pi / 6
        for d in np.linspace(0, 7, 30):
            x, y = cx + math.cos(a) * d, cy + math.sin(a) * d
            px(h, int(x), int(y), ice[3] if d < 5 else ice[4])
        for side in (-1, 1):
            b = a + side * 0.7
            bx, by = cx + math.cos(a) * 4, cy + math.sin(a) * 4
            for d in np.linspace(0, 2.5, 10):
                px(h, int(bx + math.cos(b) * d), int(by + math.sin(b) * d), ice[2])
    glow_disc(h, cx, cy, 2.0, STAFF_COLORS[color])
    h = outline(h, (20, 30, 50))
    return overlay(img, h)


def staff_orbit(color):
    N = 32
    img = staff_shaft(N, "#1e1a26", 0.64, "#5a5070")
    h = head_layer(N)
    cx, cy = 21.5, 10.5
    dark = ramp("#2a2236", 5)
    for y in range(N):
        for x in range(N):
            d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
            if d < 4.2:
                px(h, x, y, dark[3] if (x - cx) + (y - cy) < -1 else dark[1])
    h = outline(h, (8, 6, 12))
    col = ramp(STAFF_COLORS[color], 4, spread=0.5)
    for a in np.linspace(0, 2 * math.pi, 200):
        x = cx + math.cos(a) * 8
        y = cy + math.sin(a) * 3.2
        xr = cx + (x - cx) * math.cos(-0.6) - (y - cy) * math.sin(-0.6)
        yr = cy + (x - cx) * math.sin(-0.6) + (y - cy) * math.cos(-0.6)
        if not (math.sin(a) < 0 and math.hypot(xr - cx, yr - cy) < 4.2):
            px(h, int(xr), int(yr), col[2])
    for a in (0.6, 2.8, 4.6):
        x = cx + math.cos(a) * 8
        y = cy + math.sin(a) * 3.2
        xr = cx + (x - cx) * math.cos(-0.6) - (y - cy) * math.sin(-0.6)
        yr = cy + (x - cx) * math.sin(-0.6) + (y - cy) * math.cos(-0.6)
        glow_disc(h, xr, yr, 1.4, STAFF_COLORS[color])
    px(h, int(cx - 1), int(cy - 2), col[3])
    return overlay(img, h)


def staff_wingstone(color):
    N = 32
    metal = STAFF_COLORS[color]
    img = staff_shaft(N, "#4a3a3a", 0.66, metal)
    h = head_layer(N)
    m = ramp(metal, 5, spread=0.6)
    cx, cy = 22, 9
    for side in (-1, 1):
        for i in range(6):
            # three feather rows per wing
            for j in range(4 - i // 2):
                x = cx + side * (3 + i)
                y = cy - 2 + j - (i // 2) + (i % 2)
                px(h, x, y, m[4] if j == 0 else m[3] if j == 1 else m[2])
    rect(h, cx - 2, cy + 2, cx + 2, cy + 3, m[2])
    h = outline(h, (24, 20, 20))
    gem_col = {"silver": "#7a6aff", "gold": "#ff4a6a", "bronze": "#4affc8"}[color]
    gem(h, cx + 0.5, cy + 0.5, 2.6, gem_col)
    return overlay(img, h)


def staff_runeframe(color):
    N = 32
    img = staff_shaft(N, "#e8e4dc", 0.64, "#8a8070")
    h = head_layer(N)
    stone = ramp("#d8d4cc", 4)
    rune = ramp(STAFF_COLORS[color], 4, spread=0.5)
    cx, cy = 22, 9
    for y in range(-7, 8):
        for x in range(-7, 8):
            d = abs(x) + abs(y)
            if 5 <= d <= 7:
                px(h, cx + x, cy + y, stone[3] if x + y < 0 else stone[1])
    # rune glyph inside: a vertical stroke with two branches
    for y in range(-3, 4):
        px(h, cx, cy + y, rune[3])
    for k in range(1, 3):
        px(h, cx - k, cy - k, rune[2]); px(h, cx + k, cy - 1 + k, rune[2])
    px(h, cx, cy - 4, rune[3]); px(h, cx, cy + 4, rune[3])
    h = outline(h, (30, 26, 22))
    return overlay(img, h)


def staff_gemwood(color):
    N = 32
    img = staff_shaft(N, "#8a5a32", 0.7)
    h = head_layer(N)
    wood = ramp("#8a5a32", 4)
    cx, cy = 21, 10
    # forked prongs cradling the gem
    for k in range(5):
        px(h, cx - 3 - k // 2, cy + 3 - k, wood[2])
        px(h, cx + 3 - k // 3, cy + 3 - k, wood[1])
        px(h, cx - 2 + k, cy + 4 - k // 3, wood[2])
    h = outline(h, (24, 14, 8))
    gem(h, cx, cy, 2.8, STAFF_COLORS[color])
    return overlay(img, h)


STAFF_DRAW = {"lantern": staff_lantern, "phial": staff_phial, "tidehook": staff_tidehook, "snowflake": staff_snowflake,
              "orbit": staff_orbit, "wingstone": staff_wingstone, "runeframe": staff_runeframe, "gemwood": staff_gemwood}
STAFFS = [("gemwood", ["yellow", "green", "blue"]), ("lantern", ["green", "blue", "purple"]),
          ("phial", ["lime", "pink", "blue"]), ("tidehook", ["green", "red", "blue"]),
          ("snowflake", ["cyan", "white", "violet"]), ("orbit", ["red", "purple", "blue"]),
          ("wingstone", ["bronze", "silver", "gold"]), ("runeframe", ["white", "lime", "yellow"])]


# ============================================================================ armor

ARMOR_STYLES = {
    # base, trim, accent (gems/plumes), glow
    "moonsilver": ("#c8d0e0", "#7a8aa8", "#9ad8ff", None),
    "infernal_knight": ("#26222a", "#e8b43a", "#ff6a1e", "#ffa03a"),
    "frost_knight": ("#eef4fa", "#6a9ad8", "#5ad8ff", "#9af4ff"),
    "void_knight": ("#3a1e5a", "#b46aff", "#e08aff", "#d89aff"),
    "dragonscale": ("#8a2a2a", "#e8c04a", "#3affc8", None),
}


def armor_icon(set_id, piece):
    base, trim, acc, glow = ARMOR_STYLES[set_id]
    p = ramp(base, 6, spread=0.55)
    t = ramp(trim, 4, spread=0.5)
    a = ramp(acc, 4, spread=0.5)
    img = new(16, 16)
    masks = {
        "helmet": ["....######....", "...########...", "..##########..", "..##########..", "..###....###..",
                   "..##......##..", "..##......##..", "...#......#..."],
        "chestplate": ["..###....###..", ".############.", ".############.", ".############.", "..##########..",
                       "...########...", "...########...", "...########...", "...########...", "....######...."],
        "leggings": ["..##########..", "..##########..", "..####..####..", "..###....###..", "..###....###..",
                     "..###....###..", "..###....###..", "..###....###.."],
        "boots": ["...###..###...", "...###..###...", "...###..###...", "..####..####..", ".#####..#####.",
                  ".#####..#####."],
    }
    m = masks[piece]
    oy = (16 - len(m)) // 2
    for y, row in enumerate(m):
        for x, ch in enumerate(row):
            if ch == "#":
                X, Y = x + 1, y + oy
                lit = (x < 7)
                c = p[4] if lit else p[2]
                if y == 0 or (piece == "chestplate" and x in (6, 7) and y > 1):
                    c = t[2 + lit]
                if piece == "boots" and y >= len(m) - 2:
                    c = t[2]
                if piece == "leggings" and y == 0:
                    c = t[2 + lit]
                px(img, X, Y, c)
    if piece == "helmet":
        # crest or plume
        if set_id == "frost_knight":
            for y in range(0, oy + 1):
                px(img, 7, y, a[3]); px(img, 8, y + 1, a[2])
        elif set_id == "infernal_knight":
            px(img, 3, oy - 1, t[3]); px(img, 12, oy - 1, t[3]); px(img, 2, oy - 2, t[2]); px(img, 13, oy - 2, t[2])
        elif set_id == "void_knight":
            for x in range(6, 10):
                px(img, x, oy + 4, a[3])
        elif set_id == "dragonscale":
            px(img, 4, oy - 1, t[3]); px(img, 11, oy - 1, t[3])
        px(img, 7, oy + 2, a[3])
    if piece == "chestplate":
        px(img, 7, oy + 3, a[3]); px(img, 8, oy + 3, a[2]); px(img, 7, oy + 4, a[2]); px(img, 8, oy + 4, a[1])
    out(f"{set_id}_{piece}", outline(img, (16, 12, 20)))


def armor_layers(set_id):
    """64x32 humanoid armour textures (standard biped UV layout)."""
    base, trim, acc, glow = ARMOR_STYLES[set_id]
    p = ramp(base, 6, spread=0.5)
    t = ramp(trim, 4, spread=0.5)
    a = ramp(acc, 4, spread=0.55)
    noise = white_noise(64, 32, len(set_id))

    def fill(img, x0, y0, w, h, d, kind):
        # box UV: top (x0+d, y0, w, d), bottom (x0+d+w, y0), sides row at y0+d
        regions = [(x0 + d, y0, w, d, "up"), (x0 + d + w, y0, w, d, "down"), (x0, y0 + d, d, h, "east"),
                   (x0 + d, y0 + d, w, h, "front"), (x0 + d + w, y0 + d, d, h, "west"), (x0 + 2 * d + w, y0 + d, w, h, "back")]
        for rx, ry, rw, rh, face in regions:
            for j in range(rh):
                for i in range(rw):
                    n = noise[(ry + j) % 32, (rx + i) % 64]
                    edge = i == 0 or j == 0 or i == rw - 1 or j == rh - 1
                    c = p[3] if n > 0.15 else p[2]
                    if face in ("west", "back"):
                        c = p[2] if n > 0.15 else p[1]
                    if face == "up":
                        c = p[4]
                    if edge:
                        c = t[2] if face != "back" else t[1]
                    # set-specific decoration
                    if kind == "head" and face == "front":
                        if 2 <= j <= 4 and 1 <= i <= rw - 2 and set_id != "moonsilver":
                            c = (20, 14, 26) if j == 3 else c  # visor slit
                        if j == 3 and 1 <= i <= rw - 2:
                            c = (20, 14, 26) if set_id != "void_knight" else a[3]
                        if i in (rw // 2 - 1, rw // 2) and j <= 2:
                            c = t[3]
                    if kind == "body" and face == "front":
                        if i in (rw // 2 - 1, rw // 2):
                            c = t[3] if j % 4 else t[2]
                        if 3 <= j <= 5 and rw // 2 - 2 <= i <= rw // 2 + 1:
                            c = a[3] if (i + j) % 2 else a[2]
                    if kind in ("arm", "leg") and j in (0, 1):
                        c = t[3 if face == "front" else 2]
                    if set_id == "dragonscale" and not edge and face in ("front", "east", "west", "back"):
                        if (i + (j // 2) % 2 * 2) % 4 == 0 and j % 2 == 1:
                            c = p[1]
                    if set_id == "frost_knight" and kind == "head" and face == "up" and i in (rw // 2 - 1, rw // 2):
                        c = a[3]
                    if set_id == "infernal_knight" and not edge and n > 0.93:
                        c = a[2]
                    if set_id == "void_knight" and not edge and n > 0.95:
                        c = a[3]
                    px(img, rx + i, ry + j, c)

    l1 = new(64, 32)
    fill(l1, 0, 0, 8, 8, 8, "head")
    fill(l1, 16, 16, 8, 12, 4, "body")
    fill(l1, 40, 16, 4, 12, 4, "arm")
    fill(l1, 0, 16, 4, 12, 4, "leg")  # boots use the leg box on layer 1
    l2 = new(64, 32)
    fill(l2, 16, 16, 8, 12, 4, "body")
    fill(l2, 0, 16, 4, 12, 4, "leg")
    eq = os.path.join(ROOT, "textures", "entity", "equipment")
    save(l1, os.path.join(eq, "humanoid", set_id + ".png"))
    save(l2, os.path.join(eq, "humanoid_leggings", set_id + ".png"))
    import json
    os.makedirs(os.path.join(ROOT, "equipment"), exist_ok=True)
    with open(os.path.join(ROOT, "equipment", set_id + ".json"), "w") as f:
        json.dump({"layers": {"humanoid": [{"texture": "fantasydimensions:" + set_id}],
                              "humanoid_leggings": [{"texture": "fantasydimensions:" + set_id}]}}, f, indent=2)


def dragon_scale():
    img = new(16, 16)
    p = ramp("#c83a3a", 6, spread=0.6)
    for y in range(16):
        for x in range(16):
            # a pointed teardrop scale, rounded at the top
            dx = (x - 7.5) / (5.5 * (1 - max(0, y - 7) / 9.5))
            dy = (y - 6.5) / 5.5
            if (dx * dx + (dy * dy if y < 7 else 0) <= 1) and 2 <= y <= 15:
                k = 4 if dx < -0.25 else 3 if dx < 0.3 else 2
                if abs(x - 7.5) < 0.6:
                    k = 5 if y < 11 else 3
                if y in (6, 10) and abs(dx) > 0.2:
                    k -= 1  # growth ridges
                px(img, x, y, p[max(0, k)])
    px(img, 5, 4, (255, 230, 220))
    out("dragon_scale", outline(img, (30, 8, 10)))


def main():
    for fn in (frostbite_blade, tidecutter_greatsword, magma_cleaver, skyshatter, nightspire_halberd, galewind_katana,
               stormrune_greatsword, bonecaller_scepter, moonsilver_battleaxe, starfall_hammer):
        fn()
    basic_sword("moonsilver_sword", "#c8d0e0")
    basic_sword("dragonsteel_sword", "#b83a2a", "#2a1a1a")
    basic_axe("moonsilver_axe", "#c8d0e0")
    basic_pickaxe("moonsilver_pickaxe", "#c8d0e0")
    basic_pickaxe("dragonsteel_pickaxe", "#b83a2a")
    spear_textures("moonsilver_spear", "#c8d0e0")
    bow_frames("glimmerwood_longbow", "#2ab8c8", "#e8faff", "#e8f0ff")
    bow_frames("dragonbone_bow", "#efe6cc", "#ff8a3a", "#b8282a", flaming=True)
    for fam, colors in STAFFS:
        for c in colors:
            out(f"{c}_{fam}_staff", STAFF_DRAW[fam](c))
    for sid in ARMOR_STYLES:
        for piece in ("helmet", "chestplate", "leggings", "boots"):
            armor_icon(sid, piece)
        armor_layers(sid)
    dragon_scale()
    print(len(written), "item textures")


if __name__ == "__main__":
    main()
