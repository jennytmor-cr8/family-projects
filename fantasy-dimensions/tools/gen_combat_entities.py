"""Models and textures for magic creatures and effects: the summoned spirit and the spell orb.

Run: python3 tools/gen_combat_entities.py
"""
import math
import os

import numpy as np

from entitylib import Model, mirror_tree, mat_membrane, mat_glow, ASSETS
from texlib import ramp, hexrgb, new, save, value_noise


def mat_wisp(base, seed=0):
    """Soft, smoky spirit cloth: bright at the top, fading darker towards the hem."""
    pal = ramp(base, 6, spread=0.45)
    noise = value_noise(64, 64, 6, seed, 2)

    def f(i, j, w, h, face, c):
        n = noise[(j * 2 + int(c.origin[1] * 3)) % 64, (i * 2 + int(c.origin[0] * 3)) % 64]
        t = j / max(1, h - 1)
        k = 4 - int(t * 2.2 + (n - 0.5) * 1.6)
        if face == "up":
            k = 5
        elif face == "down":
            k = 1
        return pal[max(0, min(5, k))]
    return f


def mat_mask(base, eye):
    """Front of the hood: a dark void with two glowing eyes and a small rune between them."""
    cloth = mat_wisp(base, 3)
    dark = ramp("#1a1828", 4)
    ec = hexrgb(eye)

    def is_eye(i, j, w, h, face):
        if face != "north":
            return False
        return (j in (2, 3)) and (i in (1, 2, w - 3, w - 2)) or (j == 1 and i in (w // 2 - 1, w // 2))

    def f(i, j, w, h, face, c):
        if face == "north":
            if is_eye(i, j, w, h, face):
                return ec
            if i == 0 or i == w - 1 or j == 0:
                return cloth(i, j, w, h, face, c)
            return dark[1] if (i + j) % 4 else dark[2]
        return cloth(i, j, w, h, face, c)
    f.emissive = is_eye
    return f


def spirit_model():
    m = Model("spirit_minion", 64, 64)
    m.part("body", None, (0, 14, 0))
    m.cube("body", (-3, -3, -2.5), (6, 7, 5), "cloth")
    m.part("head", "body", (0, -3, 0))
    m.cube("head", (-3.5, -7, -3.5), (7, 7, 7), "hood")
    m.cube("head", (-1, -9, 1), (2, 2, 3), "cloth")          # hood tip curling back
    m.part("hem", "body", (0, 4, 0))
    m.cube("hem", (-2.5, 0, -2), (5, 4, 4), "cloth")
    m.part("tail", "hem", (0, 4, 0.5))
    m.cube("tail", (-1.5, 0, -1.5), (3, 4, 3), "cloth")
    m.part("tail_tip", "tail", (0, 4, 0))
    m.cube("tail_tip", (-0.5, 0, -0.5), (1, 3, 1), "glow")
    m.part("arm_left", "body", (3.5, -2, 0), (0, 0, -0.25))
    m.cube("arm_left", (-0.5, 0, -1), (2, 6, 2), "cloth")
    m.cube("arm_left", (0, 6, -0.5), (1, 1, 1), "glow")       # glowing claw tip
    m.part("wing_left", "body", (1.5, -2, 2.5), (0, -0.6, 0))
    m.cube("wing_left", (0, -2, 0), (0, 7, 7), "wing", faces={})
    m.part("halo", "head", (0, -9, 0))
    for k in range(6):
        a = k * math.pi / 3
        m.cube("halo", (math.cos(a) * 4 - 0.5, -0.5, math.sin(a) * 4 - 0.5), (1, 1, 1), "glow")
    mirror_tree(m, "arm_left")
    mirror_tree(m, "wing_left")
    m.pack()
    return m


def wing_mat(base):
    pal = ramp(base, 5, spread=0.5)

    def f(i, j, w, h, face, c):
        # wispy flame-shaped wing on the side faces, transparent elsewhere
        if face in ("east", "west"):
            edge = int(2 + 2 * math.sin(j * 0.9))
            if i > w - edge or j > h - 1 - (i // 3):
                return (0, 0, 0, 0)
            return (*pal[3 if (i + j) % 3 else 4], 200)
        return (0, 0, 0, 0)
    f.no_rim = True
    f.emissive = lambda i, j, w, h, face: face in ("east", "west") and (i + j) % 3 == 0
    return f


def spell_orb():
    """A soft white orb with a bright core and four sparkle rays; tinted per element in game."""
    s = 32
    img = np.zeros((s, s, 4), dtype=np.uint8)
    c = (s - 1) / 2
    for y in range(s):
        for x in range(s):
            dx, dy = x - c, y - c
            r = math.hypot(dx, dy) / c
            a = max(0.0, 1 - r) ** 1.6
            ray = max(0.0, 1 - abs(dx) / 1.6) * max(0.0, 1 - abs(dy) / c) + max(0.0, 1 - abs(dy) / 1.6) * max(0.0, 1 - abs(dx) / c)
            a = min(1.0, a + ray * 0.55)
            core = max(0.0, 1 - r * 2.6)
            v = int(200 + 55 * core)
            img[y, x] = (v, v, v, int(255 * a))
    path = os.path.join(ASSETS, "textures", "entity", "spell_orb.png")
    from PIL import Image
    Image.fromarray(img, "RGBA").save(path)


def main():
    m = spirit_model()
    m.write()
    mats = {"cloth": mat_wisp("#e8ecf4"), "hood": mat_mask("#f2f4fa", "#ffffff"), "glow": mat_glow("#ffffff"),
            "wing": wing_mat("#f4f6ff")}
    m.paint(mats, "spirit_minion", glow_path="spirit_minion_glow")
    spell_orb()
    print("spirit + orb written")


if __name__ == "__main__":
    main()
