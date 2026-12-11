"""Small pixel-art toolkit used by the texture generators.

Everything is deterministic (seeded) so re-running the generators gives identical files.
Images are numpy uint8 arrays of shape (H, W, 4).
"""
import colorsys
import math
import os

import numpy as np
from PIL import Image

BAYER4 = np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]) / 16.0


# ----------------------------------------------------------------------------- colors

def hexrgb(h):
    h = h.lstrip("#")
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def ramp(base, n=6, spread=0.62, hue_shift=0.045, sat_boost=0.1):
    """A pixel-art color ramp from dark to light around `base`.

    Shadows drift towards blue/purple, highlights towards warm yellow, which keeps materials vivid.
    """
    r, g, b = [c / 255 for c in hexrgb(base)]
    h, l, s = colorsys.rgb_to_hls(r, g, b)
    out = []
    for i in range(n):
        t = i / (n - 1) - 0.5  # -0.5 .. 0.5
        li = min(0.96, max(0.04, l + t * spread))
        hi = (h - t * hue_shift * 2) % 1.0 if True else h
        # pull hue towards 0.66 (blue) for shadows and 0.15 (yellow) for lights, gently
        target = 0.68 if t < 0 else 0.14
        hi = _hue_toward(h, target, abs(t) * hue_shift * 2)
        si = min(1.0, max(0.0, s + sat_boost * (0.5 - abs(t))))
        rr, gg, bb = colorsys.hls_to_rgb(hi, li, si)
        out.append((int(rr * 255), int(gg * 255), int(bb * 255)))
    return out


def _hue_toward(h, target, amount):
    d = ((target - h + 0.5) % 1.0) - 0.5
    return (h + d * min(1.0, amount)) % 1.0


def mix(c1, c2, t):
    return tuple(int(round(a + (b - a) * t)) for a, b in zip(c1, c2))


def shade(c, f):
    """Lighten (f > 0) or darken (f < 0) an RGB color."""
    if f >= 0:
        return mix(c, (255, 255, 255), f)
    return mix(c, (10, 6, 30), -f)


# ----------------------------------------------------------------------------- noise

def value_noise(w, h, cells, seed, octaves=3, persistence=0.5):
    """Tileable fractal value noise in 0..1."""
    rng = np.random.default_rng(seed)
    total = np.zeros((h, w))
    amp, norm = 1.0, 0.0
    c = cells
    for _ in range(octaves):
        grid = rng.random((c, c))
        ys = np.arange(h) * c / h
        xs = np.arange(w) * c / w
        y0 = np.floor(ys).astype(int)
        x0 = np.floor(xs).astype(int)
        fy = ys - y0
        fx = xs - x0
        fy = fy * fy * (3 - 2 * fy)
        fx = fx * fx * (3 - 2 * fx)
        y1 = (y0 + 1) % c
        x1 = (x0 + 1) % c
        a = grid[np.ix_(y0 % c, x0 % c)]
        b = grid[np.ix_(y0 % c, x1)]
        cc = grid[np.ix_(y1, x0 % c)]
        d = grid[np.ix_(y1, x1)]
        top = a + (b - a) * fx[None, :]
        bot = cc + (d - cc) * fx[None, :]
        layer = top + (bot - top) * fy[:, None]
        total += layer * amp
        norm += amp
        amp *= persistence
        c *= 2
    return total / norm


def white_noise(w, h, seed):
    return np.random.default_rng(seed).random((h, w))


def voronoi(w, h, n, seed, wrap=True):
    """Returns (cell id, distance to nearest, distance to second nearest) arrays."""
    rng = np.random.default_rng(seed)
    pts = rng.random((n, 2)) * [w, h]
    yy, xx = np.mgrid[0:h, 0:w]
    best = np.full((h, w), 1e9)
    second = np.full((h, w), 1e9)
    ids = np.zeros((h, w), dtype=int)
    offsets = [(ox, oy) for ox in (-w, 0, w) for oy in (-h, 0, h)] if wrap else [(0, 0)]
    for i, (px, py) in enumerate(pts):
        for ox, oy in offsets:
            d = np.sqrt((xx + 0.5 - px - ox) ** 2 + (yy + 0.5 - py - oy) ** 2)
            closer = d < best
            second = np.where(closer, best, np.minimum(second, d))
            ids = np.where(closer, i, ids)
            best = np.where(closer, d, best)
    return ids, best, second


# ----------------------------------------------------------------------------- images

def new(w=16, h=16, color=(0, 0, 0, 0)):
    img = np.zeros((h, w, 4), dtype=np.uint8)
    img[:, :] = color if len(color) == 4 else (*color, 255)
    return img


def from_field(field, pal, dither=0.35, x0=0, y0=0):
    """Map a 0..1 field onto a palette with light ordered dithering."""
    h, w = field.shape
    n = len(pal)
    by = BAYER4[(np.arange(h)[:, None] + y0) % 4, (np.arange(w)[None, :] + x0) % 4]
    v = np.clip(field * (n - 1) + (by - 0.5) * dither, 0, n - 1)
    idx = np.clip(np.round(v).astype(int), 0, n - 1)
    img = new(w, h)
    arr = np.array(pal, dtype=np.uint8)
    img[:, :, :3] = arr[idx]
    img[:, :, 3] = 255
    return img


def px(img, x, y, c):
    h, w = img.shape[:2]
    if 0 <= x < w and 0 <= y < h:
        if len(c) == 3:
            img[y, x] = (*c, 255)
        else:
            if c[3] == 255 or img[y, x, 3] == 0:
                img[y, x] = c
            else:
                a = c[3] / 255
                img[y, x, :3] = (img[y, x, :3] * (1 - a) + np.array(c[:3]) * a).astype(np.uint8)
                img[y, x, 3] = max(img[y, x, 3], c[3])


def line(img, x0, y0, x1, y1, c):
    dx, dy = abs(x1 - x0), -abs(y1 - y0)
    sx, sy = (1 if x0 < x1 else -1), (1 if y0 < y1 else -1)
    err = dx + dy
    while True:
        px(img, x0, y0, c)
        if x0 == x1 and y0 == y1:
            break
        e2 = 2 * err
        if e2 >= dy:
            err += dy
            x0 += sx
        if e2 <= dx:
            err += dx
            y0 += sy


def rect(img, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            px(img, x, y, c)


def disc(img, cx, cy, r, c):
    for y in range(int(cy - r - 1), int(cy + r + 2)):
        for x in range(int(cx - r - 1), int(cx + r + 2)):
            if (x + 0.5 - cx) ** 2 + (y + 0.5 - cy) ** 2 <= r * r:
                px(img, x, y, c)


def outline(img, c, diagonal=False):
    """Draws an outline around all opaque pixels (outside them)."""
    a = img[:, :, 3] > 0
    h, w = a.shape
    out = img.copy()
    dirs = [(1, 0), (-1, 0), (0, 1), (0, -1)]
    if diagonal:
        dirs += [(1, 1), (1, -1), (-1, 1), (-1, -1)]
    for y in range(h):
        for x in range(w):
            if a[y, x]:
                continue
            for dx, dy in dirs:
                xx, yy = x + dx, y + dy
                if 0 <= xx < w and 0 <= yy < h and a[yy, xx]:
                    out[y, x] = (*c[:3], 255)
                    break
    return out


def overlay(base, top):
    out = base.copy()
    a = top[:, :, 3:4] / 255.0
    out[:, :, :3] = (base[:, :, :3] * (1 - a) + top[:, :, :3] * a).astype(np.uint8)
    out[:, :, 3] = np.maximum(base[:, :, 3], top[:, :, 3])
    return out


def bevel(img, light, dark, x0=0, y0=0, x1=None, y1=None):
    h, w = img.shape[:2]
    x1 = w - 1 if x1 is None else x1
    y1 = h - 1 if y1 is None else y1
    for x in range(x0, x1 + 1):
        px(img, x, y0, light)
        px(img, x, y1, dark)
    for y in range(y0, y1 + 1):
        px(img, x0, y, light)
        px(img, x1, y, dark)


def rotate_cw(img):
    return np.rot90(img, k=-1).copy()


def flip_h(img):
    return img[:, ::-1].copy()


def save(img, path):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    Image.fromarray(img, "RGBA").save(path)


def upscale(img, f):
    return np.repeat(np.repeat(img, f, axis=0), f, axis=1)


def polar(w, h, cx=None, cy=None):
    cx = (w - 1) / 2 if cx is None else cx
    cy = (h - 1) / 2 if cy is None else cy
    yy, xx = np.mgrid[0:h, 0:w]
    dx, dy = xx - cx, yy - cy
    return np.sqrt(dx * dx + dy * dy), np.arctan2(dy, dx)
