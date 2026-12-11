"""Entity model + texture pipeline.

A model is described here once (parts, pivots and cubes). This module
  * packs every cube's UV layout onto a texture sheet,
  * writes the model as JSON for the game (read by JsonModelLoader.java), and
  * paints a texture per variant by filling each cube face with a material pattern.

Coordinates use Minecraft's entity model space: 16 units = 1 block, +y is DOWN, -z is the front,
y = 24 is the ground under the entity.
"""
import json
import math
import os

import numpy as np

from texlib import ramp, px, new, save, hexrgb, mix, shade, value_noise, white_noise

ASSETS = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions")


class Cube:
    def __init__(self, origin, size, mat="skin", inflate=0.0, mirror=False, faces=None, uv=None):
        self.origin = origin
        self.size = size
        self.mat = mat
        self.inflate = inflate
        self.mirror = mirror
        self.faces = faces or {}  # face -> material override: up/down/north/south/east/west
        self.uv = uv


class Part:
    def __init__(self, name, parent, pivot, rot=(0, 0, 0)):
        self.name = name
        self.parent = parent
        self.pivot = pivot
        self.rot = rot
        self.cubes = []


class Model:
    def __init__(self, name, tex_w=128, tex_h=128):
        self.name = name
        self.tex_w = tex_w
        self.tex_h = tex_h
        self.parts = {}
        self.order = []

    def part(self, name, parent, pivot, rot=(0, 0, 0)):
        p = Part(name, parent, pivot, rot)
        self.parts[name] = p
        self.order.append(name)
        return p

    def cube(self, part, origin, size, mat="skin", **kw):
        c = Cube(origin, size, mat, **kw)
        self.parts[part].cubes.append(c)
        return c

    def mirror_part(self, src, dst, parent=None):
        """Creates a left/right mirrored copy of a part chain (x negated)."""
        s = self.parts[src]
        p = self.part(dst, parent or s.parent, (-s.pivot[0], s.pivot[1], s.pivot[2]), (s.rot[0], -s.rot[1], -s.rot[2]))
        for c in s.cubes:
            o, sz = c.origin, c.size
            p.cubes.append(Cube((-o[0] - sz[0], o[1], o[2]), sz, c.mat, c.inflate, not c.mirror, dict(c.faces)))
        return p

    # ------------------------------------------------------------------ uv packing
    def pack(self):
        cubes = [c for n in self.order for c in self.parts[n].cubes]
        def dims(c):
            w, h, d = [max(0, int(math.ceil(v - 1e-6))) for v in c.size]
            return 2 * (w + d), d + h
        order = sorted(cubes, key=lambda c: (-dims(c)[1], -dims(c)[0]))
        x = y = shelf = 0
        for c in order:
            cw, ch = dims(c)
            cw = max(cw, 1)
            ch = max(ch, 1)
            if x + cw > self.tex_w:
                x = 0
                y += shelf
                shelf = 0
            c.uv = (x, y)
            x += cw
            shelf = max(shelf, ch)
        needed = y + shelf
        while self.tex_h < needed:
            self.tex_h *= 2
        return self

    # ------------------------------------------------------------------ export
    def to_json(self):
        parts = []
        for n in self.order:
            p = self.parts[n]
            parts.append({
                "name": n, "parent": p.parent, "pivot": list(p.pivot), "rotation": [round(r, 4) for r in p.rot],
                "cubes": [{"uv": list(c.uv), "origin": list(c.origin), "size": list(c.size),
                           "inflate": c.inflate, "mirror": c.mirror} for c in p.cubes],
            })
        return {"texture_size": [self.tex_w, self.tex_h], "parts": parts}

    def write(self):
        path = os.path.join(ASSETS, "entity_models", self.name + ".json")
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w") as f:
            json.dump(self.to_json(), f, indent=1)

    # ------------------------------------------------------------------ painting
    def paint(self, materials, path, only=None, glow_path=None):
        """Paints every cube face. `only(part_name, cube_index, cube)` limits painting to some cubes
        (used for overlays like saddles and armour). Emissive material pixels also go to `glow_path`."""
        img = new(self.tex_w, self.tex_h)
        glow = new(self.tex_w, self.tex_h) if glow_path else None
        for n in self.order:
            for k, c in enumerate(self.parts[n].cubes):
                if only is None or only(n, k, c):
                    paint_cube(img, c, materials, glow)
        save(img, os.path.join(ASSETS, "textures", "entity", path + ".png"))
        if glow_path:
            save(glow, os.path.join(ASSETS, "textures", "entity", glow_path + ".png"))
        return img


def face_rects(c):
    """Texture rectangles of each cube face: name -> (x, y, w, h)."""
    u, v = c.uv
    w, h, d = [max(0, int(math.ceil(x - 1e-6))) for x in c.size]
    return {
        "up": (u + d, v, w, d),
        "down": (u + d + w, v, w, d),
        "east": (u, v + d, d, h),
        "north": (u + d, v + d, w, h),
        "west": (u + d + w, v + d, d, h),
        "south": (u + 2 * d + w, v + d, w, h),
    }


FACE_LIGHT = {"up": 0.16, "down": -0.22, "north": 0.04, "south": -0.04, "east": -0.06, "west": -0.06}


def paint_cube(img, c, materials, glow=None):
    rects = face_rects(c)
    for face, (x, y, w, h) in rects.items():
        if w <= 0 or h <= 0:
            continue
        mat_name = c.faces.get(face, c.mat)
        mat = materials.get(mat_name) or materials.get(mat_name.split(":")[0])
        if mat is None:
            raise KeyError(f"material {mat_name} missing")
        for j in range(h):
            for i in range(w):
                col = mat(i, j, w, h, face, c)
                if col is None:
                    continue
                if len(col) == 4 and col[3] == 0:
                    continue
                f = FACE_LIGHT[face]
                rgb = shade(col[:3], f) if f else col[:3]
                # rim darkening for definition
                if (i == 0 or j == 0 or i == w - 1 or j == h - 1) and w > 2 and h > 2 and not getattr(mat, "no_rim", False):
                    rgb = shade(rgb, -0.12)
                a = col[3] if len(col) == 4 else 255
                img[y + j, x + i] = (*rgb, a)
                em = getattr(mat, "emissive", None)
                if glow is not None and em and (em is True or em(i, j, w, h, face)):
                    glow[y + j, x + i] = (*col[:3], 255)


# ============================================================================ materials

def mat_scales(base, seed=0, size=4):
    """Overlapping rounded scales: each scale is lit at its top and outlined at its lower rim."""
    pal = ramp(base, 6, spread=0.5, sat_boost=0.12)
    noise = value_noise(64, 64, 8, seed, 2)
    hx, vy = 4, 3

    def f(i, j, w, h, face, c):
        n = noise[(j + int(c.origin[1] * 5)) % 64, (i + int(c.origin[2] * 5)) % 64]
        row = j // vy
        ox = (hx // 2) if row % 2 else 0
        lx = (i + ox) % hx
        ly = j % vy
        # distance from this scale's centre (lower middle of the cell)
        dx = lx - (hx - 1) / 2
        k = 3
        if ly == vy - 1:
            k = 1 if abs(dx) < 1.2 else 2
        elif ly == 0:
            k = 4 if abs(dx) < 1 else 3
        else:
            k = 3 if abs(dx) < 1.6 else 2
        if lx == 0 and ly != 0:
            k = 2
        if n > 0.74 and k >= 3:
            k += 1
        elif n < 0.24 and k <= 3:
            k -= 1
        return pal[max(0, min(5, k))]
    return f


def mat_belly(base):
    pal = ramp(base, 5, spread=0.45)

    def f(i, j, w, h, face, c):
        if j % 3 == 2:
            return pal[1]
        return pal[3 if j % 3 == 0 else 2]
    return f


def mat_solid(base, var=0.12, seed=0):
    pal = ramp(base, 5, spread=0.4)
    noise = white_noise(64, 64, seed)

    def f(i, j, w, h, face, c):
        n = noise[(j + int(c.origin[1] * 3)) % 64, (i + int(c.origin[0] * 3)) % 64]
        return pal[2 + (1 if n > 1 - var else -1 if n < var else 0)]
    return f


def mat_gradient(c1, c2, axis="len"):
    """Horns, claws and spikes: light root to dark tip along the longest face axis."""
    a, b = hexrgb(c1), hexrgb(c2)

    def f(i, j, w, h, face, c):
        t = (i / max(1, w - 1)) if w >= h else (j / max(1, h - 1))
        return mix(a, b, t)
    return f


def mat_membrane(base, vein, alpha=255):
    pal = ramp(base, 5, spread=0.5)
    vc = hexrgb(vein)

    def f(i, j, w, h, face, c):
        if face in ("up", "down"):
            # fan of veins radiating from the wing's root corner
            ang = math.atan2(j + 0.5, i + 0.5)
            k = (ang / (math.pi / 2)) * 5
            if abs(k - round(k)) < 0.09 * (1 + 4 / (1 + i + j)):
                return (*vc, 255)
            t = (i + j) / (w + h)
            col = pal[3] if t < 0.3 else pal[2] if t < 0.7 else pal[1]
            # scalloped trailing edge
            if j > h - 2 - int(1.5 * (1 + math.cos(i * 0.8))):
                return (0, 0, 0, 0)
            return (*col, alpha)
        return (*pal[1], 255)
    f.no_rim = True
    return f


def mat_eye_head(base, eye, pupil="#100808", seed=0):
    """Scales everywhere, but the sides of the skull get glowing eyes near the front."""
    sc = mat_scales(base, seed)
    ec, pc = hexrgb(eye), hexrgb(pupil)

    def f(i, j, w, h, face, c):
        if face in ("east", "west"):
            # east face runs from front (i=0) to back for the left side; west mirrored
            # the first side rect ("east") meets the front face on its right edge, the third on its left
            fi = w - 1 - i if face == "east" else i
            if 1 <= fi <= 3 and 1 <= j <= 2:
                return pc if fi == 2 and j == 2 else ec
            if fi in (0, 4) and j == 0:
                return shade(sc(i, j, w, h, face, c), -0.4)
        return sc(i, j, w, h, face, c)

    def is_eye(i, j, w, h, face):
        if face not in ("east", "west"):
            return False
        fi = w - 1 - i if face == "east" else i
        return 1 <= fi <= 3 and 1 <= j <= 2
    f.emissive = is_eye
    return f


def mat_teeth(base):
    gum = ramp(base, 4)

    def f(i, j, w, h, face, c):
        if face in ("north", "east", "west") and j == 0 and i % 2 == 0:
            return (245, 240, 225)
        return gum[1] if face != "up" else (130, 40, 50)
    return f


def mat_glow(base):
    pal = ramp(base, 5, spread=0.6, sat_boost=0.2)

    def f(i, j, w, h, face, c):
        return pal[4] if (i + j) % 3 else pal[3]
    f.emissive = True
    return f


def mat_fur(base, seed=0):
    pal = ramp(base, 5, spread=0.45)
    noise = white_noise(64, 64, seed)

    def f(i, j, w, h, face, c):
        n = noise[(j * 2 + int(c.origin[2] * 3)) % 64, (i + int(c.origin[0] * 3)) % 64]
        k = 2 + (1 if n > 0.7 else 0) - (1 if (i + j * 2) % 5 == 0 else 0)
        return pal[k]
    return f


def mat_crystal(base):
    pal = ramp(base, 6, spread=0.75, sat_boost=0.2)

    def f(i, j, w, h, face, c):
        band = ((i + j * 2) // 3) % 3
        return pal[[3, 4, 5][band]] if face != "down" else pal[2]
    return f


def mat_bark(base, moss=None, seed=0):
    pal = ramp(base, 5, spread=0.5)
    mp = ramp(moss, 4) if moss else None
    noise = white_noise(64, 64, seed)

    def f(i, j, w, h, face, c):
        n = noise[(j + int(c.origin[1] * 3)) % 64, (i * 3 + int(c.origin[0] * 7)) % 64]
        if mp and face == "up" and n > 0.4:
            return mp[2]
        return pal[1] if i % 3 == 0 else pal[2 + (n > 0.75)]
    return f


def mat_metal(base):
    pal = ramp(base, 5, spread=0.6)

    def f(i, j, w, h, face, c):
        if j == 0:
            return pal[4]
        if j == h - 1:
            return pal[1]
        return pal[3] if (i + j) % 7 else pal[4]
    return f


def mat_cloth(base, trim=None):
    pal = ramp(base, 5, spread=0.45)
    tc = hexrgb(trim) if trim else None

    def f(i, j, w, h, face, c):
        if tc and (j == h - 1 or j == 0) and face not in ("up", "down"):
            return tc
        return pal[2 + ((i // 2 + j) % 3 == 0)]
    return f


def mat_transparent():
    def f(i, j, w, h, face, c):
        return (0, 0, 0, 0)
    return f


def mirror_tree(model, root, a="left", b="right"):
    """Mirrors `root` and all its descendants, renaming a->b."""
    def walk(name, parent):
        new_name = name.replace(a, b)
        model.mirror_part(name, new_name, parent)
        for child in [n for n in list(model.order) if model.parts[n].parent == name]:
            walk(child, new_name)
    walk(root, model.parts[root].parent)
