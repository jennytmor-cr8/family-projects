"""Generates original entity models (JSON) and their painted textures.

Run: python3 tools/gen_entities.py
"""
import math

from entitylib import (Model, mirror_tree, mat_scales, mat_belly, mat_gradient, mat_membrane, mat_eye_head,
                       mat_teeth, mat_glow, mat_solid, mat_fur, mat_crystal, mat_bark, mat_metal, mat_cloth,
                       mat_transparent)

# ============================================================================ dragons

DRAGON_STYLES = {
    # scales, belly, horn root, horn tip, membrane, vein, eye, glow (breath sacs / crystals)
    "fire": dict(scales="#b8282a", belly="#f0a23a", horn="#3a2420", tip="#d8c8a8", membrane="#e8642a",
                 vein="#7a1810", eye="#ffd23a", glow="#ff8a1e"),
    "ice": dict(scales="#78c4e8", belly="#e6f6ff", horn="#eef8ff", tip="#5aa8d8", membrane="#b4e6ff",
                vein="#4a8ec0", eye="#3affff", glow="#aef4ff"),
    "lightning": dict(scales="#3b3a9a", belly="#ffd84a", horn="#1c1a40", tip="#ffe98a", membrane="#6a5cf0",
                      vein="#ffe14a", eye="#fff26a", glow="#ffe14a"),
    "water": dict(scales="#167f8e", belly="#9ae6c8", horn="#0c4a5a", tip="#c8fff0", membrane="#38c2c6",
                  vein="#0c5a68", eye="#7affd8", glow="#5affe8"),
    # ancient boss dragons share the frame but carry heavier armour plates and extra horns
    "ancient_inferno": dict(scales="#5a1416", belly="#ff6a1e", horn="#18100e", tip="#ff9a3a", membrane="#a8241a",
                            vein="#ff7a1e", eye="#ffea4a", glow="#ff5a12"),
    "ancient_glacier": dict(scales="#3c6aa8", belly="#cfefff", horn="#f0fbff", tip="#6ad8ff", membrane="#7ab8e8",
                            vein="#e8fbff", eye="#9afcff", glow="#8af0ff"),
    "ancient_tempest": dict(scales="#24204e", belly="#b48aff", horn="#0e0c22", tip="#e8d4ff", membrane="#4a36a8",
                            vein="#d8b4ff", eye="#f0e0ff", glow="#c89aff"),
    "ancient_abyss": dict(scales="#0e3a3e", belly="#3affc8", horn="#061c20", tip="#8afff0", membrane="#0e6a6a",
                          vein="#3affd8", eye="#d4fff4", glow="#2affc0"),
}


def dragon_model(kind):
    """kind = element (fire/ice/lightning/water); ancient variants add extra features."""
    element = kind.replace("ancient_", "")
    element = {"inferno": "fire", "glacier": "ice", "tempest": "lightning", "abyss": "water"}.get(element, element)
    ancient = kind.startswith("ancient_")
    m = Model("dragon_" + kind, 256, 128)
    belly = {"down": "belly"}

    # ---------------------------------------------------------------- body
    m.part("body", None, (0, 10, 0))
    m.cube("body", (-6, -5, -12), (12, 10, 24), "scales", faces=belly)
    m.cube("body", (-5, -6, -10), (10, 2, 18), "scales")  # back ridge muscles
    for z in range(-10, 10, 4):
        m.cube("body", (-0.5, -9, z), (1, 3, 3), "spike")
    if element == "ice":
        for z in (-8, -2, 4):
            m.cube("body", (-3.5, -9, z), (2, 3, 2), "glow")
            m.cube("body", (1.5, -9, z + 1), (2, 3, 2), "glow")
    if ancient:
        m.cube("body", (-7, -6, -11), (14, 3, 8), "plate")
        m.cube("body", (-7, -6, -1), (14, 3, 8), "plate")

    # ---------------------------------------------------------------- neck + head
    m.part("neck", "body", (0, -2, -11), (-0.75, 0, 0))
    m.cube("neck", (-3.5, -3.5, -9), (7, 7, 10), "scales", faces=belly)
    m.cube("neck", (-0.5, -6, -8), (1, 3, 3), "spike")
    m.cube("neck", (-0.5, -6, -3), (1, 3, 3), "spike")
    m.part("neck2", "neck", (0, 0, -8), (0.25, 0, 0))
    m.cube("neck2", (-2.5, -2.5, -8), (5, 5, 9), "scales", faces=belly)
    m.cube("neck2", (-0.5, -5, -6), (1, 3, 3), "spike")

    m.part("head", "neck2", (0, 0, -7), (0.5, 0, 0))
    m.cube("head", (-4, -4, -7), (8, 7, 8), "head", faces=belly)
    m.cube("head", (-3, -2, -15), (6, 4, 8), "scales", faces={"down": "belly", "up": "scales"})
    m.cube("head", (-2, -3, -14), (1, 1, 2), "horn")  # nostril ridges
    m.cube("head", (1, -3, -14), (1, 1, 2), "horn")
    m.cube("head", (-4.5, -5, -6), (2, 2, 5), "scales")  # brow ridges
    m.cube("head", (2.5, -5, -6), (2, 2, 5), "scales")
    m.part("jaw", "head", (0, 2, -6), (0.08, 0, 0))
    m.cube("jaw", (-2.5, 0, -9), (5, 2, 9), "jaw", faces={"down": "belly"})

    # horns
    m.part("horn_left", "head", (3, -3, -1), (0.55, 0.25, 0))
    m.cube("horn_left", (-1, -1, 0), (2, 2, 6), "horn")
    m.part("horn_left_tip", "horn_left", (0, 0, 6), (-0.35, 0, 0))
    m.cube("horn_left_tip", (-0.5, -0.5, 0), (1, 1, 5), "horn")
    if element == "lightning" or ancient:
        # antler forks
        m.part("horn_left_fork", "horn_left", (0, 0, 3), (0.9, 0.5, 0))
        m.cube("horn_left_fork", (-0.5, -0.5, -0.5), (1, 1, 4), "horn")
    if element == "fire":
        m.cube("head", (-0.5, -4, -13), (1, 2, 2), "horn")  # nose horn
    if element == "water":
        m.part("fin_left", "head", (4, -1, -3), (0, 0.5, -0.3))
        m.cube("fin_left", (0, -3, 0), (0, 5, 7), "membrane")
    if element == "ice":
        m.part("frill_left", "head", (4, -3, 0), (0.4, 0.6, 0))
        m.cube("frill_left", (-0.5, -0.5, 0), (1, 1, 4), "glow")
    if ancient:
        m.part("crown_left", "head", (2, -4, -4), (0.9, 0.15, 0))
        m.cube("crown_left", (-0.5, -0.5, 0), (1, 1, 5), "horn")

    # ---------------------------------------------------------------- legs
    m.part("front_left_leg", "body", (5, 2, -8))
    m.cube("front_left_leg", (-2, -2, -2.5), (4, 9, 5), "scales")
    m.part("front_left_shin", "front_left_leg", (0, 7, 0))
    m.cube("front_left_shin", (-1.5, 0, -1.5), (3, 3, 3), "scales")
    m.cube("front_left_shin", (-2, 3, -4), (4, 2, 6), "scales", faces={"down": "belly"})
    m.cube("front_left_shin", (-2, 4, -5), (1, 1, 1), "claw")
    m.cube("front_left_shin", (1, 4, -5), (1, 1, 1), "claw")
    m.cube("front_left_shin", (-0.5, 4, -5), (1, 1, 1), "claw")

    m.part("back_left_leg", "body", (5, 1, 8))
    m.cube("back_left_leg", (-2.5, -2, -3), (5, 9, 7), "scales")
    m.part("back_left_shin", "back_left_leg", (0, 6, 1))
    m.cube("back_left_shin", (-1.5, 0, -1.5), (3, 5, 3), "scales")
    m.cube("back_left_shin", (-2, 5, -4.5), (4, 2, 6), "scales", faces={"down": "belly"})
    m.cube("back_left_shin", (-2, 6, -5.5), (1, 1, 1), "claw")
    m.cube("back_left_shin", (1, 6, -5.5), (1, 1, 1), "claw")
    m.cube("back_left_shin", (-0.5, 6, -5.5), (1, 1, 1), "claw")

    # ---------------------------------------------------------------- tail
    parent, widths = "body", [7, 6, 5, 4, 3, 2]
    for i, w in enumerate(widths):
        name = f"tail{i}"
        pivot = (0, -1, 11) if i == 0 else (0, 0, 8)
        m.part(name, parent, pivot, (-0.12 if i == 0 else 0.06, 0, 0))
        m.cube(name, (-w / 2, -w / 2, 0), (w, w, 9), "scales", faces=belly)
        if w >= 3:
            m.cube(name, (-0.5, -w / 2 - 2, 2), (1, 2, 3), "spike")
        parent = name
    tip = parent
    if element == "fire" or ancient:
        m.cube(tip, (-2.5, -0.5, 6), (5, 1, 6), "horn")  # spade
    elif element == "ice":
        m.cube(tip, (-1, -3, 6), (2, 6, 5), "glow")  # crystal shard
    elif element == "lightning":
        m.cube(tip, (-0.5, -3, 4), (1, 6, 6), "glow")  # bolt blade
    else:
        m.cube(tip, (0, -4, 3), (0, 8, 9), "membrane")  # tail fin

    # ---------------------------------------------------------------- wings
    m.part("wing_left", "body", (5, -4, -7), (0, 0, -0.15))
    m.cube("wing_left", (0, -1, -1), (14, 2, 2), "scales")
    m.cube("wing_left", (0, 0, 1), (14, 0, 15), "membrane")
    m.part("wing_left_tip", "wing_left", (14, 0, 0), (0, 0, 0.25))
    m.cube("wing_left_tip", (0, -0.5, -0.5), (16, 1, 1), "scales")
    m.cube("wing_left_tip", (0, 0, 0.5), (16, 0, 17), "membrane")
    m.cube("wing_left_tip", (15, -1, -1.5), (2, 2, 2), "claw")

    # mirror every left part onto the right side
    for root in [n for n in list(m.order) if "left" in n and "left" not in (m.parts[n].parent or "")]:
        mirror_tree(m, root)
    return m.pack()


def dragon_materials(kind):
    s = DRAGON_STYLES[kind]
    return {
        "scales": mat_scales(s["scales"], seed=sum(map(ord, kind)) % 100),
        "head": mat_eye_head(s["scales"], s["eye"]),
        "belly": mat_belly(s["belly"]),
        "spike": mat_gradient(s["horn"], s["tip"]),
        "horn": mat_gradient(s["horn"], s["tip"]),
        "claw": mat_gradient(s["tip"], s["horn"]),
        "membrane": mat_membrane(s["membrane"], s["vein"]),
        "jaw": mat_teeth(s["scales"]),
        "glow": mat_glow(s["glow"]),
        "plate": mat_metal(s["horn"]),
    }


# ============================================================================ dragon egg (held / placed entity)

def egg_model():
    m = Model("dragon_egg", 64, 32)
    m.part("egg", None, (0, 24, 0))
    m.cube("egg", (-3, -9, -3), (6, 9, 6), "shell")
    m.cube("egg", (-2, -11, -2), (4, 2, 4), "shell")
    m.cube("egg", (-4, -6, -4), (8, 5, 8), "shell")
    return m.pack()


# ============================================================================ saddle & armour overlays

from texlib import hexrgb as _hex, shade as _shade, ramp


def saddle_materials():
    leather = ramp("#7a4422", 5, spread=0.45)
    gold = _hex("#e8c050")

    def body(i, j, w, h, face, c):
        if face == "up":
            # saddle seat across the front half of the back
            if 3 <= i <= w - 4 and 4 <= j <= 11:
                if i in (3, w - 4) or j in (4, 11):
                    return leather[1]
                return leather[3] if (i + j) % 4 else leather[2]
            if j in (7, 8):
                return leather[2]  # girth strap over the back
            return (0, 0, 0, 0)
        if face in ("east", "west"):
            if face == "east":
                fi = w - 1 - i
            else:
                fi = i
            if 7 <= fi <= 8:
                return gold if j == h // 2 else leather[2]
            return (0, 0, 0, 0)
        if face == "down":
            fi = j
            return leather[1] if 7 <= fi <= 8 else (0, 0, 0, 0)
        return (0, 0, 0, 0)
    body.no_rim = True

    def neck_strap(i, j, w, h, face, c):
        if face in ("north", "south", "up", "down"):
            return (0, 0, 0, 0)
        fi = w - 1 - i if face == "east" else i
        return leather[2] if fi in (1, 2) else (0, 0, 0, 0)
    neck_strap.no_rim = True
    return {"saddle_body": body, "saddle_neck": neck_strap}


def saddle_only(part, k, c):
    return (part == "body" and k == 0) or (part == "neck" and k == 0)


def armor_materials(metal, trim):
    pal = ramp(metal, 6, spread=0.6)
    tc = _hex(trim)

    def plate(i, j, w, h, face, c):
        if face == "down" and h > 2:
            return (0, 0, 0, 0)
        if (i + 2 * j) % 11 == 0:
            return tc  # rivets / inlays
        if j == 0 or i == 0:
            return pal[5]
        band = (j // 3) % 2
        return pal[3 + band] if (i % 4) else pal[2]
    plate.no_rim = False
    return {"armor": plate}


def armor_only(part, k, c):
    if part == "body":
        return k == 0
    if part in ("neck", "neck2", "head"):
        return k == 0
    if part in ("tail0", "tail1"):
        return k == 0
    if part.startswith(("front_", "back_")) and not part.endswith("shin"):
        return True
    return False


ARMORS = {"moonsilver": ("#c8d4e8", "#6ad8ff"), "dragonsteel": ("#5a2a2a", "#ffb040"), "celestium": ("#f2e6ff", "#ff7af0")}


# ============================================================================ main

def main():
    for kind in DRAGON_STYLES:
        m = dragon_model(kind)
        m.write()
        m.paint(dragon_materials(kind), "dragon/" + kind, glow_path="dragon/" + kind + "_glow")
        print("dragon", kind, m.tex_w, "x", m.tex_h, sum(len(p.cubes) for p in m.parts.values()), "cubes")
        if kind.startswith("ancient_"):
            continue
        sm = saddle_materials()
        for part in m.parts.values():
            for k, c in enumerate(part.cubes):
                c._orig_mat = c.mat
                c.mat = "saddle_body" if part.name == "body" else "saddle_neck"
                c._orig_faces, c.faces = c.faces, {}
        m.paint(sm, "dragon/saddle_" + kind, only=saddle_only)
        for metal, (base, trim) in ARMORS.items():
            for part in m.parts.values():
                for c in part.cubes:
                    c.mat = "armor"
            m.paint(armor_materials(base, trim), f"dragon/armor_{metal}_{kind}", only=armor_only)


if __name__ == "__main__":
    main()
