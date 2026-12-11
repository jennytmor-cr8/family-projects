"""Original creature and boss models (JSON) with painted textures.

Part names follow a convention the game's CreatureModel animates automatically:
head, body, leg_fl/leg_fr/leg_bl/leg_br (four legs), leg_left/leg_right (two legs), arm_left/arm_right,
wing_left/wing_right (+ *_tip), tail/tail2, jaw.

Run: python3 tools/gen_creatures.py
"""
import math

from entitylib import (Model, mirror_tree, mat_fur, mat_solid, mat_crystal, mat_glow, mat_cloth, mat_metal,
                       mat_membrane, mat_bark, mat_gradient)
from texlib import hexrgb, ramp


def mat_face(base, eyes, eye_col, pupil=None, glow=True, mouth=None, mouth_col="#200808"):
    """Wraps a material; on the front (north) face draws eyes at (i, j) positions and an optional mouth."""
    ec = hexrgb(eye_col)
    pc = hexrgb(pupil) if pupil else None
    mc = hexrgb(mouth_col)
    eyeset = set(eyes)
    mouthset = set(mouth or [])

    def f(i, j, w, h, face, c):
        if face == "north":
            if (i, j) in eyeset:
                return pc if pc and (i - 1, j) in eyeset and (i + 1, j) not in eyeset and i < w // 2 else ec
            if (i, j) in mouthset:
                return mc
        return base(i, j, w, h, face, c)
    if glow:
        f.emissive = lambda i, j, w, h, face: face == "north" and (i, j) in eyeset
    if hasattr(base, "no_rim"):
        f.no_rim = True
    return f


def eyes_pair(w, y, gap=1, size=1):
    """Two eyes symmetric on a face of width w."""
    out = []
    cx = (w - 1) / 2
    for side in (-1, 1):
        x0 = int(round(cx + side * (gap / 2 + size / 2 + 0.25)))
        for dx in range(size):
            out.append((x0 + (dx if side > 0 else -dx), y))
    return out


# ============================================================================ creatures

def lumifawn():
    m = Model("lumifawn", 64, 64)
    m.part("body", None, (0, 11, 0))
    m.cube("body", (-3.5, -3, -7), (7, 7, 14), "fur", faces={"down": "belly"})
    m.part("neck", "body", (0, -1, -6), (0.35, 0, 0))
    m.cube("neck", (-1.5, -7, -2), (3, 8, 3), "fur")
    m.part("head", "neck", (0, -7, -0.5))
    m.cube("head", (-2, -3, -4), (4, 4, 5), "face")
    m.cube("head", (-1.5, -1.5, -7), (3, 2.5, 3), "snout")
    m.part("ear_left", "head", (2, -2.5, 0), (0, 0, -0.6))
    m.cube("ear_left", (0, -1, -0.5), (3, 1.5, 1), "fur")
    m.part("antler_left", "head", (1.2, -3, -1), (-0.3, 0, 0.3))
    m.cube("antler_left", (-0.5, -6, -0.5), (1, 6, 1), "antler")
    m.cube("antler_left", (0.5, -4, -0.5), (2, 1, 1), "antler")
    m.cube("antler_left", (0.5, -7, -0.5), (1, 2, 1), "antler")
    m.cube("antler_left", (-0.5, -8, -2.5), (1, 1, 3), "antler")
    for name, x, z in (("leg_fl", 2, -5), ("leg_bl", 2, 5)):
        m.part(name, None, (x, 15, z))
        m.cube(name, (-1, 0, -1), (2, 9, 2), "leg")
    m.mirror_part("leg_fl", "leg_fr")
    m.mirror_part("leg_bl", "leg_br")
    mirror_tree(m, "ear_left")
    mirror_tree(m, "antler_left")
    m.part("tail", "body", (0, -2, 7), (0.7, 0, 0))
    m.cube("tail", (-1, 0, 0), (2, 3, 2), "tailfur")
    m.pack()
    fur = mat_fur("#c88a52", 1)
    mats = {"fur": fur, "belly": mat_fur("#f0dcc0", 2), "leg": mat_fur("#a86a3a", 3), "tailfur": mat_fur("#fff4e8", 4),
            "face": mat_face(fur, [(0, 1), (3, 1)], "#2a1a40", glow=False), "snout": mat_fur("#5a3a2a", 5),
            "antler": mat_glow("#7affe8")}
    # pale spots on the back
    base = mats["fur"]

    def spotted(i, j, w, h, face, c):
        if face == "up" and (i * 7 + j * 3) % 11 == 0:
            return (250, 240, 220)
        return base(i, j, w, h, face, c)
    mats["fur"] = spotted
    m.write()
    m.paint(mats, "creature/lumifawn", glow_path="creature/lumifawn_glow")


def glimmer_moth():
    m = Model("glimmer_moth", 32, 32)
    m.part("body", None, (0, 20, 0))
    m.cube("body", (-1, -1, -1), (2, 2, 5), "body")
    m.part("head", "body", (0, 0, -1))
    m.cube("head", (-1, -1, -2), (2, 2, 2), "face")
    m.cube("head", (-1, -3, -2), (0, 2, 1), "glow")
    m.cube("head", (1, -3, -2), (0, 2, 1), "glow")
    m.part("wing_left", "body", (1, -1, 0), (0, 0, -0.2))
    m.cube("wing_left", (0, 0, -3), (7, 0, 7), "wing")
    mirror_tree(m, "wing_left")
    m.pack()
    mats = {"body": mat_fur("#5a4a7a", 1), "face": mat_face(mat_fur("#5a4a7a", 2), [(0, 0), (1, 0)], "#fff4a0"),
            "glow": mat_glow("#fff08a"), "wing": wing_pattern("#8aeaff", "#ff8af0")}
    m.write()
    m.paint(mats, "creature/glimmer_moth", glow_path="creature/glimmer_moth_glow")


def wing_pattern(c1, c2):
    a, b = ramp(c1, 5, spread=0.5), ramp(c2, 5, spread=0.5)

    def f(i, j, w, h, face, c):
        if face in ("up", "down"):
            d = math.hypot(i - w * 0.55, j - h * 0.5) / (w * 0.5)
            if d > 1.05 and (i + j) % 2:
                return (0, 0, 0, 0)
            if 0.35 < d < 0.55:
                return (*b[4], 255)
            return (*a[3 if d < 0.35 else 2], 230)
        return (0, 0, 0, 0)
    f.no_rim = True
    f.emissive = lambda i, j, w, h, face: face in ("up", "down") and 0.35 < math.hypot(i - w * 0.55, j - h * 0.5) / (w * 0.5) < 0.55
    return f


def sky_ray():
    m = Model("sky_ray", 128, 64)
    m.part("body", None, (0, 16, 0))
    m.cube("body", (-5, -1.5, -8), (10, 3, 15), "skin", faces={"down": "belly"})
    m.cube("body", (-3, -2.5, -6), (6, 1, 10), "skin")
    m.part("head", "body", (0, 0, -8))
    m.cube("head", (-4, -1, -3), (8, 2.5, 3), "face")
    m.cube("head", (-4, -0.5, -6), (2, 1.5, 3), "fin")
    m.cube("head", (2, -0.5, -6), (2, 1.5, 3), "fin")
    m.part("wing_left", "body", (5, 0, 0))
    m.cube("wing_left", (0, -1, -7), (10, 1.5, 12), "skin", faces={"down": "belly"})
    m.part("wing_left_tip", "wing_left", (10, 0, -1))
    m.cube("wing_left_tip", (0, -0.5, -5), (7, 1, 8), "skin", faces={"down": "belly"})
    mirror_tree(m, "wing_left")
    m.part("tail", "body", (0, 0, 7))
    m.cube("tail", (-0.5, -0.5, 0), (1, 1, 10), "skin")
    m.part("tail2", "tail", (0, 0, 10))
    m.cube("tail2", (-0.5, -0.5, 0), (1, 1, 8), "glow")
    m.pack()
    skin = mat_solid("#3a6ad8", 0.15, 3)

    def stripes(i, j, w, h, face, c):
        if face == "up" and (i + j) % 7 == 0:
            return (150, 230, 255)
        return skin(i, j, w, h, face, c)
    stripes.emissive = lambda i, j, w, h, face: face == "up" and (i + j) % 7 == 0
    mats = {"skin": stripes, "belly": mat_solid("#e8f4ff", 0.1, 4),
            "face": mat_face(stripes, [(1, 0), (6, 0)], "#fffaa0"), "fin": mat_solid("#2a4aa8"), "glow": mat_glow("#8af0ff")}
    m.write()
    m.paint(mats, "creature/sky_ray", glow_path="creature/sky_ray_glow")


def crystal_golem(name="crystal_golem", stone="#7a8aa8", crystal="#c87aff", big=False):
    m = Model(name, 128 if big else 64, 128 if big else 64)
    k = 1.0
    m.part("body", None, (0, 8, 0))
    m.cube("body", (-5, -6, -3), (10, 10, 6), "stone")
    m.cube("body", (-3, 4, -2), (6, 2, 4), "stone")
    crystals = [(-3, -9, 0, 2, 4), (0.5, -11, -1, 2, 6), (2.5, -8, 1, 2, 3), (-4.5, -7, 1.5, 1.5, 2)]
    if big:
        crystals += [(-1, -13, 1, 2, 8), (3.5, -10, -1, 2, 5), (-5.5, -10, -0.5, 2, 5)]
    for (x, y, z, s, h) in crystals:
        m.cube("body", (x, y, z), (s, h, s), "crystal")
    m.part("head", "body", (0, -6, -1))
    m.cube("head", (-3, -6, -3.5), (6, 6, 6), "face")
    m.part("arm_left", "body", (5.5, -4, 0))
    m.cube("arm_left", (0, -1, -2), (3, 12, 4), "stone")
    m.cube("arm_left", (-0.5, 11, -2.5), (4, 4, 5), "crystal")
    if big:
        m.cube("arm_left", (1, -4, -1), (2, 3, 2), "crystal")
    mirror_tree(m, "arm_left")
    m.part("leg_left", None, (2.5, 12, 0))
    m.cube("leg_left", (-2, 0, -2), (4, 12, 4), "stone")
    mirror_tree(m, "leg_left")
    m.pack()
    st = mat_solid(stone, 0.18, 5)

    def cracked(i, j, w, h, face, c):
        if (i * 5 + j * 3) % 17 == 0:
            return ramp(crystal, 5)[3]
        return st(i, j, w, h, face, c)
    mats = {"stone": cracked, "crystal": glowing_crystal(crystal),
            "face": mat_face(st, [(1, 2), (4, 2)] if not big else [(1, 2), (4, 2), (1, 3), (4, 3)], crystal,
                             mouth=[(2, 4), (3, 4)])}
    m.write()
    m.paint(mats, "creature/" + name, glow_path="creature/" + name + "_glow")


def glowing_crystal(base):
    f = mat_crystal(base)
    f.emissive = True
    return f


def ember_imp():
    m = Model("ember_imp", 64, 64)
    m.part("body", None, (0, 10, 0))
    m.cube("body", (-3, 0, -2), (6, 7, 4), "skin")
    m.part("head", "body", (0, 0, 0))
    m.cube("head", (-3, -6, -3), (6, 6, 6), "face")
    m.cube("head", (-4, -8, -1), (1, 3, 1), "horn")
    m.cube("head", (3, -8, -1), (1, 3, 1), "horn")
    m.cube("head", (-1, -2, -4), (2, 1, 1), "skin")
    m.part("arm_left", "body", (4, 1, 0))
    m.cube("arm_left", (-1, 0, -1), (2, 7, 2), "skin")
    mirror_tree(m, "arm_left")
    m.part("leg_left", None, (1.5, 17, 0))
    m.cube("leg_left", (-1, 0, -1), (2, 7, 2), "dark")
    mirror_tree(m, "leg_left")
    m.part("wing_left", "body", (1.5, 1, 2), (0, 0.5, 0))
    m.cube("wing_left", (0, -4, 0), (0, 7, 7), "wing")
    mirror_tree(m, "wing_left")
    m.part("tail", "body", (0, 6, 2), (0.8, 0, 0))
    m.cube("tail", (-0.5, 0, 0), (1, 1, 7), "dark")
    m.cube("tail", (-1, -0.5, 6), (2, 2, 2), "glow")
    m.pack()
    skin = mat_solid("#c83a1e", 0.2, 6)
    mats = {"skin": skin, "dark": mat_solid("#5a1a14", 0.2, 7), "horn": mat_gradient("#2a1a14", "#ffb03a"),
            "face": mat_face(skin, [(1, 2), (4, 2)], "#ffe83a", mouth=[(1, 4), (2, 4), (3, 4), (4, 4)], mouth_col="#ff8a1e"),
            "wing": side_wing("#ff6a1e", "#5a1a14"), "glow": mat_glow("#ffb03a")}
    m.write()
    m.paint(mats, "creature/ember_imp", glow_path="creature/ember_imp_glow")


def side_wing(c, vein):
    pal = ramp(c, 5)
    vc = hexrgb(vein)

    def f(i, j, w, h, face, cube):
        if face in ("east", "west"):
            if j > h - 1 - (i // 2) or (i > w - 2 and j > 2):
                return (0, 0, 0, 0)
            if i == 0 or j == 0 or (i + j) % 4 == 0:
                return (*vc, 255)
            return (*pal[2], 220)
        return (0, 0, 0, 0)
    f.no_rim = True
    return f


def shade_wraith():
    m = Model("shade_wraith", 64, 64)
    m.part("body", None, (0, 4, 0))
    m.cube("body", (-4, 0, -2.5), (8, 10, 5), "robe")
    m.part("head", "body", (0, 0, 0))
    m.cube("head", (-4, -8, -4), (8, 8, 8), "hood")
    m.part("tail", "body", (0, 10, 0))
    m.cube("tail", (-3.5, 0, -2), (7, 6, 4), "robe")
    m.part("tail2", "tail", (0, 6, 0))
    m.cube("tail2", (-2.5, 0, -1.5), (5, 5, 3), "tatter")
    m.part("arm_left", "body", (5, 1, 0))
    m.cube("arm_left", (-1, 0, -1), (2, 11, 2), "arm")
    m.cube("arm_left", (-1.5, 11, -1.5), (3, 2, 3), "glow")
    mirror_tree(m, "arm_left")
    m.pack()
    robe = mat_cloth("#2a1a3a", "#7a3aa8")

    def tatter(i, j, w, h, face, c):
        if j >= h - 2 and (i % 3 == 0 or (j == h - 1 and i % 2)):
            return (0, 0, 0, 0)
        return robe(i, j, w, h, face, c)
    hood = mat_cloth("#1e1228")

    def hood_face(i, j, w, h, face, c):
        if face == "north" and 1 <= i <= w - 2 and j >= 1:
            if j == 4 and i in (2, 3, 4, 5):
                return (210, 120, 255) if i in (2, 5) else (10, 4, 16)
            return (10, 4, 16)
        return hood(i, j, w, h, face, c)
    hood_face.emissive = lambda i, j, w, h, face: face == "north" and j == 4 and i in (2, 5)
    mats = {"robe": robe, "tatter": tatter, "hood": hood_face, "arm": mat_solid("#3a2a4a", 0.2, 8), "glow": mat_glow("#c87aff")}
    m.write()
    m.paint(mats, "creature/shade_wraith", glow_path="creature/shade_wraith_glow")


def frost_wolf():
    m = Model("frost_wolf", 64, 64)
    m.part("body", None, (0, 13, 1))
    m.cube("body", (-3.5, -3, -6), (7, 7, 13), "fur", faces={"down": "belly"})
    m.cube("body", (-4, -3.5, -6), (8, 8, 5), "mane")
    for z in (-2, 1, 4):
        m.cube("body", (-0.5, -6, z), (1, 3, 2), "crystal")
    m.part("head", "body", (0, -1, -6))
    m.cube("head", (-3, -3, -5), (6, 6, 5), "face")
    m.cube("head", (-1.5, 0, -8), (3, 3, 3), "snout")
    m.cube("head", (-3, -5, -2), (2, 2, 1), "fur")
    m.cube("head", (1, -5, -2), (2, 2, 1), "fur")
    for name, x, z in (("leg_fl", 2.2, -4), ("leg_bl", 2.2, 5)):
        m.part(name, None, (x, 16, z + 1))
        m.cube(name, (-1, 0, -1), (2, 8, 2), "fur")
    m.mirror_part("leg_fl", "leg_fr")
    m.mirror_part("leg_bl", "leg_br")
    m.part("tail", "body", (0, -2, 7), (0.9, 0, 0))
    m.cube("tail", (-1, 0, -1), (2, 8, 2), "mane")
    m.pack()
    fur = mat_fur("#d8e8f4", 9)
    mats = {"fur": fur, "belly": mat_fur("#ffffff", 10), "mane": mat_fur("#a8c8e8", 11),
            "face": mat_face(fur, [(1, 2), (4, 2)], "#3ae8ff"), "snout": mat_fur("#e8f0f8", 12),
            "crystal": glowing_crystal("#7ae0ff")}
    m.write()
    m.paint(mats, "creature/frost_wolf", glow_path="creature/frost_wolf_glow")


def ruin_sentinel():
    m = Model("ruin_sentinel", 128, 64)
    m.part("body", None, (0, 12, 0))
    m.cube("body", (-7, -14, -4), (14, 14, 8), "stone")
    m.cube("body", (-8, -15, -3), (16, 3, 6), "moss")
    m.cube("body", (-2, -10, -4.5), (4, 6, 1), "rune")
    m.part("head", "body", (0, -14, -1))
    m.cube("head", (-3.5, -7, -3.5), (7, 7, 7), "face")
    m.part("arm_left", "body", (8, -12, 0))
    m.cube("arm_left", (0, -2, -3), (5, 18, 6), "stone")
    m.cube("arm_left", (0, -3, -3.5), (5, 4, 7), "moss")
    mirror_tree(m, "arm_left")
    m.part("leg_left", None, (3.5, 12, 0))
    m.cube("leg_left", (-2.5, 0, -2.5), (5, 12, 5), "stone")
    mirror_tree(m, "leg_left")
    m.pack()
    st = mat_solid("#b8a888", 0.2, 13)

    def bricks(i, j, w, h, face, c):
        if j % 4 == 3 or (i + (j // 4) * 3) % 6 == 0:
            return ramp("#b8a888", 5)[1]
        return st(i, j, w, h, face, c)

    def rune(i, j, w, h, face, c):
        if face == "north" and (i == w // 2 or j in (1, h - 2)):
            return (255, 210, 90)
        return bricks(i, j, w, h, face, c)
    rune.emissive = lambda i, j, w, h, face: face == "north" and (i == w // 2 or j in (1, h - 2))
    face_eye = [(2, 3), (3, 3), (4, 3), (3, 2), (3, 4)]
    mats = {"stone": bricks, "moss": mat_bark("#6a8a3a", "#8ab04a", 14), "rune": rune,
            "face": mat_face(bricks, face_eye, "#ffd25a")}
    m.write()
    m.paint(mats, "creature/ruin_sentinel", glow_path="creature/ruin_sentinel_glow")


def archmage():
    m = Model("archmage_veyl", 128, 64)
    m.part("body", None, (0, 2, 0))
    m.cube("body", (-4, 0, -2.5), (8, 12, 5), "robe")
    m.part("tail", "body", (0, 12, 0))
    m.cube("tail", (-5, 0, -3), (10, 9, 6), "robe")
    m.part("head", "body", (0, 0, 0))
    m.cube("head", (-4, -8, -4), (8, 8, 8), "face")
    m.cube("head", (-1, -2, -5), (2, 4, 1), "beard")
    m.cube("head", (-6, -10, -6), (12, 2, 12), "hat")
    m.cube("head", (-3.5, -16, -3.5), (7, 6, 7), "hat")
    m.cube("head", (-2, -20, -1), (4, 4, 4), "hat")
    m.cube("head", (-1, -22, 1), (2, 2, 3), "hat_tip")
    m.part("cape", "body", (0, 0, 2.5), (0.12, 0, 0))
    m.cube("cape", (-5, 0, 0), (10, 19, 1), "cape")
    m.part("arm_left", "body", (5, 1, 0))
    m.cube("arm_left", (-1, 0, -1.5), (3, 11, 3), "robe")
    m.part("arm_right", "body", (-5, 1, 0))
    m.cube("arm_right", (-2, 0, -1.5), (3, 11, 3), "robe")
    m.part("staff", "arm_right", (-0.5, 10, -1), (1.4, 0, 0))
    m.cube("staff", (-0.5, -18, -0.5), (1, 26, 1), "wood")
    m.cube("staff", (-1.5, -22, -1.5), (3, 4, 3), "orb")
    m.pack()
    robe = mat_cloth("#3a2a7a", "#e8c04a")
    face = mat_solid("#e8c0a0", 0.1, 15)

    def face_m(i, j, w, h, f, c):
        if f == "north":
            if j == 3 and i in (2, 5):
                return (120, 255, 240)
            if j >= 5:
                return (220, 220, 230)  # white beard
        if f in ("east", "west", "south") and j >= 5:
            return (200, 200, 210)
        return face(i, j, w, h, f, c)
    face_m.emissive = lambda i, j, w, h, f: f == "north" and j == 3 and i in (2, 5)
    hat = mat_cloth("#2a1e5a", "#e8c04a")

    def hat_m(i, j, w, h, f, c):
        if f != "down" and (i * 3 + j * 5) % 13 == 0:
            return (255, 240, 150)
        return hat(i, j, w, h, f, c)
    hat_m.emissive = lambda i, j, w, h, f: f != "down" and (i * 3 + j * 5) % 13 == 0
    mats = {"robe": robe, "face": face_m, "beard": mat_solid("#dcdce4", 0.1, 16), "hat": hat_m, "hat_tip": mat_glow("#ffe88a"),
            "cape": mat_cloth("#5a1a3a", "#e8c04a"), "wood": mat_bark("#4a2a1a", None, 17), "orb": mat_glow("#7af0ff")}
    m.write()
    m.paint(mats, "creature/archmage_veyl", glow_path="creature/archmage_veyl_glow")


def main():
    lumifawn()
    glimmer_moth()
    sky_ray()
    crystal_golem()
    crystal_golem("crystal_colossus", "#4a5a7a", "#ff5ad8", big=True)
    ember_imp()
    shade_wraith()
    frost_wolf()
    ruin_sentinel()
    archmage()
    print("creatures written")


if __name__ == "__main__":
    main()
