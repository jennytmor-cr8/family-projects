#!/usr/bin/env python3
"""Mystic paintings (ref. image 5): stag, wizard, archer and Sky Realm scenes. Original pixel art at 16 px per block.

Writes the textures plus the painting_variant JSON and adds them to the vanilla "placeable" tag, so an ordinary
painting placed in survival can turn out to be one of these.

Run from anywhere: python3 tools/gen_paintings.py
"""
import json
import math
import os
import random

from PIL import Image, ImageDraw

HERE = os.path.dirname(__file__)
RES = os.path.join(HERE, "..", "src", "main", "resources")
TEX = os.path.join(RES, "assets", "fantasydimensions", "textures", "painting")
DATA = os.path.join(RES, "data", "fantasydimensions", "painting_variant")
TAG = os.path.join(RES, "data", "minecraft", "tags", "painting_variant", "placeable.json")


def hx(h, a=255):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def lerp(c1, c2, t):
    return tuple(int(round(a + (b - a) * t)) for a, b in zip(c1, c2))


def sky(img, top, bottom, y0=0, y1=None):
    w, h = img.size
    y1 = h if y1 is None else y1
    px = img.load()
    for y in range(y0, y1):
        t = (y - y0) / max(1, y1 - y0 - 1)
        # ordered-dither between bands for a painted look
        for x in range(w):
            tt = min(1, max(0, t + ((x * 7 + y * 13) % 5 - 2) * 0.02))
            px[x, y] = lerp(top, bottom, tt)


def stars(img, n, seed, area=None, colors=((255, 255, 255, 255), (255, 220, 250, 255), (200, 230, 255, 255))):
    rnd = random.Random(seed)
    w, h = img.size
    x0, y0, x1, y1 = area or (0, 0, w, h)
    px = img.load()
    for _ in range(n):
        x, y = rnd.randrange(x0, x1), rnd.randrange(y0, y1)
        px[x, y] = rnd.choice(colors)


def frame(img, wood="#5a3a22", light="#8a5e36", dark="#2e1c10", gold="#d8a83a"):
    w, h = img.size
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, w - 1, h - 1], outline=hx(dark))
    d.line([1, 1, w - 2, 1], fill=hx(light))
    d.line([1, 1, 1, h - 2], fill=hx(light))
    d.line([1, h - 2, w - 2, h - 2], fill=hx(wood))
    d.line([w - 2, 1, w - 2, h - 2], fill=hx(wood))
    for x, y in ((1, 1), (w - 2, 1), (1, h - 2), (w - 2, h - 2)):
        img.putpixel((x, y), hx(gold))


def island(d, cx, top, half, depth, grass, dirt, stone):
    """A floating island: grass cap and a tapering rocky underside."""
    d.rectangle([cx - half, top, cx + half, top], fill=grass)
    d.rectangle([cx - half, top + 1, cx + half, top + 1], fill=dirt)
    d.polygon([(cx - half, top + 2), (cx + half, top + 2), (cx + 1, top + 2 + depth), (cx, top + 2 + depth)], fill=stone)


def save(img, name, w, h, title, author, color):
    os.makedirs(TEX, exist_ok=True)
    os.makedirs(DATA, exist_ok=True)
    assert img.size == (w * 16, h * 16), (name, img.size)
    img.save(os.path.join(TEX, name + ".png"))
    with open(os.path.join(DATA, name + ".json"), "w") as f:
        json.dump({"asset_id": "fantasydimensions:" + name, "width": w, "height": h,
                   "title": {"translate": f"painting.fantasydimensions.{name}.title", "color": color},
                   "author": {"translate": f"painting.fantasydimensions.{name}.author", "color": "gray"}}, f, indent=2)
    return name, title, author


# ----------------------------------------------------------------------------- the paintings

def moonlit_stag():
    img = Image.new("RGBA", (32, 32))
    sky(img, hx("#120c3a"), hx("#5a3a8a"), 0, 22)
    stars(img, 22, 1, (2, 2, 30, 14))
    d = ImageDraw.Draw(img)
    d.ellipse([21, 3, 27, 9], fill=hx("#fff4d8"))
    d.ellipse([22, 4, 25, 7], fill=hx("#ffffff"))
    img.putpixel((24, 7), hx("#e8dcc0"))
    island(d, 6, 12, 3, 4, hx("#3a8a6a"), hx("#4a3048"), hx("#2a2450"))
    d.ellipse([3, 8, 9, 12], fill=hx("#ff7ad0"))  # pink tree on the far island
    d.line([6, 12, 6, 11], fill=hx("#3a2030"))
    # rolling hills
    d.polygon([(0, 22), (8, 18), (16, 20), (24, 17), (32, 20), (32, 32), (0, 32)], fill=hx("#1e4a40"))
    d.polygon([(0, 26), (10, 23), (22, 25), (32, 23), (32, 32), (0, 32)], fill=hx("#163a34"))
    for x in (2, 27, 30):
        d.line([x, 24, x, 21], fill=hx("#3a2030"))
        d.ellipse([x - 2, 18, x + 2, 22], fill=hx("#e04ab8"))
        img.putpixel((x - 1, 19), hx("#ff9ae0"))
    # the stag (facing left): body, legs, neck, head, antlers
    body = hx("#dff6ff")
    shade_c = hx("#8ac8e8")
    glow = hx("#7af4ff")
    d.rectangle([12, 19, 20, 22], fill=body)
    d.line([12, 23, 20, 23], fill=shade_c)
    for x in (13, 14, 18, 19):
        d.line([x, 24, x, 27], fill=body if x in (13, 18) else shade_c)
    d.polygon([(12, 19), (10, 15), (12, 14), (14, 19)], fill=body)  # neck
    d.rectangle([8, 13, 11, 15], fill=body)  # head
    img.putpixel((8, 15), shade_c)
    img.putpixel((9, 14), hx("#203060"))  # eye
    d.line([21, 19, 22, 18], fill=body)  # tail
    for pts in ([(11, 13), (12, 9), (14, 6), (15, 3)], [(12, 10), (15, 9)], [(13, 7), (16, 6)], [(12, 9), (10, 6), (10, 3)],
                [(9, 13), (7, 10), (5, 7), (4, 4)], [(7, 10), (4, 10)], [(6, 8), (7, 5)]):
        d.line(pts, fill=glow)
    for p in ((15, 3), (15, 9), (16, 6), (10, 3), (4, 4), (4, 10), (7, 5)):
        img.putpixel(p, hx("#ffffff"))
    for p in ((16, 18), (14, 22), (19, 20), (10, 16)):
        img.putpixel(p, hx("#ffffff"))
    for p in ((22, 26), (6, 24), (25, 15), (17, 12)):
        img.putpixel(p, glow)
    frame(img)
    return save(img, "moonlit_stag", 2, 2, "Moonlit Stag", "A Lumifawn elder", "light_purple")


def wizard():
    img = Image.new("RGBA", (16, 32))
    sky(img, hx("#1a0e40"), hx("#40206a"))
    stars(img, 14, 2, (2, 2, 14, 18))
    d = ImageDraw.Draw(img)
    robe, robe_d, robe_l = hx("#3050c8"), hx("#1e2c80"), hx("#5a7aff")
    # hat
    d.polygon([(5, 9), (11, 9), (9, 2), (8, 2)], fill=robe)
    d.line([(9, 2), (11, 1)], fill=robe)
    d.line([4, 9, 12, 9], fill=robe_d)
    img.putpixel((8, 5), hx("#ffe14a"))
    img.putpixel((9, 7), hx("#ffe14a"))
    # face and beard
    d.rectangle([6, 10, 10, 12], fill=hx("#f0c8a0"))
    img.putpixel((7, 11), hx("#202040"))
    img.putpixel((9, 11), hx("#202040"))
    # robe
    d.polygon([(5, 13), (11, 13), (13, 29), (3, 29)], fill=robe)
    d.line([(5, 13), (3, 29)], fill=robe_l)
    d.line([(11, 13), (13, 29)], fill=robe_d)
    d.line([3, 29, 13, 29], fill=robe_d)
    for y in (22, 25):
        d.line([4, y, 12, y], fill=hx("#ffe14a")) if y == 25 else None
    img.putpixel((8, 21), hx("#ffe14a"))
    d.polygon([(6, 13), (10, 13), (9, 19), (8, 20), (7, 19)], fill=hx("#f4f4f8"))
    d.line([8, 14, 8, 18], fill=hx("#c8c8d8"))
    # arm and staff with a glowing orb
    d.line([(11, 15), (13, 17)], fill=robe)
    d.line([13, 8, 13, 29], fill=hx("#6a4428"))
    d.ellipse([11, 5, 15, 9], fill=hx("#ff6ad8"))
    img.putpixel((12, 6), hx("#ffffff"))
    for p in ((11, 4), (15, 5), (14, 10), (10, 8)):
        img.putpixel(p, hx("#ffb0f0"))
    d.rectangle([2, 29, 14, 30], fill=hx("#2a1a3a"))
    frame(img)
    return save(img, "wizard", 1, 2, "The Starweaver", "Archivist of the Spire", "aqua")


def archer():
    img = Image.new("RGBA", (16, 32))
    sky(img, hx("#7ac8e8"), hx("#d8f0d0"), 0, 20)
    d = ImageDraw.Draw(img)
    # forest behind
    for x, h in ((1, 8), (4, 11), (13, 9), (15, 12)):
        d.polygon([(x - 3, 22), (x, 22 - h), (x + 3, 22)], fill=hx("#2a7a50"))
        d.line([x, 22 - h + 2, x, 22], fill=hx("#1e5a3a"))
    d.rectangle([0, 22, 16, 32], fill=hx("#3a9a5a"))
    d.line([0, 22, 15, 22], fill=hx("#5ac878"))
    cloak, cloak_d = hx("#2e8a3a"), hx("#1e5a2a")
    # hood and face
    d.polygon([(6, 6), (10, 6), (11, 11), (5, 11)], fill=cloak)
    d.rectangle([6, 8, 9, 10], fill=hx("#f0c8a0"))
    img.putpixel((6, 9), hx("#203020"))
    # body and cloak
    d.polygon([(5, 11), (11, 11), (12, 24), (4, 24)], fill=cloak)
    d.line([(11, 11), (12, 24)], fill=cloak_d)
    d.rectangle([6, 15, 10, 16], fill=hx("#8a5a2a"))  # belt
    img.putpixel((8, 15), hx("#e8c04a"))
    d.line([6, 25, 6, 29], fill=hx("#5a3a22"))
    d.line([9, 25, 9, 29], fill=hx("#5a3a22"))
    # bow drawn to the left with an arrow
    d.arc([0, 8, 6, 22], 100, 260, fill=hx("#c88a3a"))
    d.line([3, 8, 3, 22], fill=hx("#f0f0f0"))
    d.line([(1, 15), (10, 12)], fill=hx("#e8e0c8"))
    img.putpixel((1, 15), hx("#c8d8ff"))
    d.line([(10, 12), (6, 13)], fill=cloak)  # arm
    # quiver
    d.line([11, 9, 13, 13], fill=hx("#7a4a2a"))
    img.putpixel((11, 8), hx("#ff4a4a"))
    img.putpixel((12, 8), hx("#ff4a4a"))
    frame(img)
    return save(img, "archer", 1, 2, "Glimmerwood Ranger", "Unknown hand", "green")


def sky_dragon():
    img = Image.new("RGBA", (64, 32))
    sky(img, hx("#3a2a8a"), hx("#ff9a6a"))
    d = ImageDraw.Draw(img)
    d.ellipse([44, 18, 56, 30], fill=hx("#ffd88a"))
    for i, (cx, top, half, depth) in enumerate(((8, 22, 6, 7), (30, 26, 4, 4), (56, 12, 4, 6), (20, 14, 2, 3))):
        island(d, cx, top, half, depth, hx("#5ac878"), hx("#6a4a3a"), hx("#4a3a6a"))
    d.ellipse([4, 17, 9, 22], fill=hx("#ff7ad0"))
    d.line([6, 22, 6, 21], fill=hx("#3a2030"))
    d.line([(52, 18), (52, 25)], fill=hx("#8ae0ff"))  # waterfall
    d.line([(53, 18), (53, 27)], fill=hx("#c8f4ff"))
    # the dragon in flight, facing left
    red, red_d, belly, wing = hx("#d8321e"), hx("#7a1a14"), hx("#ffb03a"), hx("#a82418")
    d.polygon([(34, 8), (26, 3), (22, 6), (30, 10)], fill=wing)  # far wing
    d.polygon([(24, 12), (40, 10), (44, 13), (30, 15)], fill=red)  # body
    d.line([(26, 14), (38, 13)], fill=belly)
    d.polygon([(43, 12), (54, 9), (60, 11), (54, 12)], fill=red)  # tail
    d.polygon([(58, 10), (62, 8), (61, 12)], fill=red_d)
    d.polygon([(24, 12), (18, 9), (15, 10), (19, 13), (25, 14)], fill=red)  # neck + head
    d.rectangle([12, 9, 16, 11], fill=red)
    img.putpixel((14, 9), hx("#ffe14a"))
    d.line([(15, 8), (18, 6)], fill=hx("#f0e8d0"))  # horn
    d.polygon([(30, 11), (36, 1), (44, 2), (40, 6), (46, 7), (38, 11)], fill=red)  # near wing
    d.line([(31, 11), (36, 1)], fill=red_d)
    d.line([(34, 11), (44, 2)], fill=red_d)
    d.line([(36, 11), (46, 7)], fill=red_d)
    for x in range(8, 13):
        img.putpixel((x, 10 + (x % 2)), hx("#ffb03a"))  # fire breath
    img.putpixel((7, 10), hx("#ffe14a"))
    img.putpixel((6, 11), hx("#ffe14a"))
    d.line([(28, 15), (27, 17)], fill=red_d)
    d.line([(36, 14), (35, 17)], fill=red_d)
    frame(img)
    return save(img, "sky_dragon", 4, 2, "Wings over the Isles", "A dragon rider", "red")


def floating_isles():
    img = Image.new("RGBA", (32, 16))
    sky(img, hx("#7aa8ff"), hx("#e8d8ff"))
    d = ImageDraw.Draw(img)
    d.ellipse([2, 2, 9, 5], fill=hx("#ffffff"))
    d.ellipse([20, 3, 29, 6], fill=hx("#f4f0ff"))
    island(d, 10, 7, 6, 5, hx("#5ae8a0"), hx("#6a4a3a"), hx("#5a5a8a"))
    island(d, 25, 10, 3, 3, hx("#5ae8a0"), hx("#6a4a3a"), hx("#5a5a8a"))
    d.ellipse([6, 2, 11, 6], fill=hx("#ff7ad0"))
    img.putpixel((7, 3), hx("#ffb8e8"))
    d.line([8, 7, 8, 6], fill=hx("#3a2030"))
    d.line([15, 8, 15, 14], fill=hx("#8ae0ff"))
    d.line([16, 8, 16, 13], fill=hx("#c8f4ff"))
    d.rectangle([11, 5, 13, 6], fill=hx("#f0e0b0"))  # tiny temple
    img.putpixel((12, 4), hx("#d8a83a"))
    frame(img)
    return save(img, "floating_isles", 2, 1, "The Floating Isles", "A traveller", "aqua")


def crystal_grotto():
    img = Image.new("RGBA", (32, 32))
    img.paste(hx("#1a1430"), [0, 0, 32, 32])
    d = ImageDraw.Draw(img)
    rnd = random.Random(7)
    for _ in range(90):
        x, y = rnd.randrange(32), rnd.randrange(32)
        img.putpixel((x, y), hx("#2a2048"))
    d.polygon([(0, 0), (32, 0), (32, 5), (24, 7), (16, 4), (8, 8), (0, 5)], fill=hx("#2e2650"))
    d.polygon([(0, 32), (0, 24), (9, 22), (18, 25), (26, 21), (32, 24), (32, 32)], fill=hx("#2e2650"))
    colors = ["#ff4a6a", "#ffa03a", "#ffe14a", "#8aff4a", "#3affe0", "#4a8aff", "#b04aff", "#ff6ad8"]

    def crystal(x, base, h, w, col, down=False):
        c, l, dk = hx(col), lerp(hx(col), (255, 255, 255, 255), 0.5), lerp(hx(col), (20, 10, 40, 255), 0.45)
        tip = base + h if down else base - h
        d.polygon([(x - w, base), (x + w, base), (x, tip)], fill=c)
        d.line([(x, base), (x, tip)], fill=l)
        d.line([(x + w, base), (x, tip)], fill=dk)

    for i, (x, h, w) in enumerate(((4, 9, 2), (10, 6, 1), (15, 11, 2), (21, 7, 1), (27, 10, 2))):
        crystal(x, 24 + (i % 2), h, w, colors[i * 2 % 8])
    for i, (x, h) in enumerate(((6, 5), (13, 4), (20, 6), (28, 4))):
        crystal(x, 5, h, 1, colors[(i * 3 + 1) % 8], down=True)
    for _ in range(14):
        x, y = rnd.randrange(2, 30), rnd.randrange(8, 20)
        img.putpixel((x, y), hx(rnd.choice(colors)))
    frame(img, wood="#3a3060", light="#6a5aa0", dark="#140e28", gold="#b04aff")
    return save(img, "crystal_grotto", 2, 2, "Crystal Grotto", "A lost miner", "light_purple")


def main():
    made = [moonlit_stag(), wizard(), archer(), sky_dragon(), floating_isles(), crystal_grotto()]
    os.makedirs(os.path.dirname(TAG), exist_ok=True)
    with open(TAG, "w") as f:
        json.dump({"replace": False, "values": ["fantasydimensions:" + m[0] for m in made]}, f, indent=2)
    # titles/authors are in client/datagen/lang/ExtraLang.java
    print("wrote", len(made), "paintings")


if __name__ == "__main__":
    main()
