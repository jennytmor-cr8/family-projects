"""GUI textures (original): dragon screen background."""
import os
from texlib import new, rect, ramp, hexrgb, save, line, px

ASSETS = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "fantasydimensions", "textures", "gui")


def panel(img, x0, y0, x1, y1, base="#3a2c58", trim="#d8b25a"):
    pal = ramp(base, 5, spread=0.4)
    t = hexrgb(trim)
    rect(img, x0, y0, x1, y1, (*pal[2], 255))
    # subtle diagonal rune texture
    for y in range(y0 + 3, y1 - 3):
        for x in range(x0 + 3, x1 - 3):
            if (x * 3 + y * 5) % 37 == 0:
                img[y, x] = (*pal[3], 255)
    rect(img, x0, y0, x1, y0, (*t, 255))
    rect(img, x0, y1, x1, y1, (*t, 255))
    rect(img, x0, y0, x0, y1, (*t, 255))
    rect(img, x1, y0, x1, y1, (*t, 255))
    rect(img, x0 + 1, y0 + 1, x1 - 1, y0 + 1, (*pal[4], 255))
    rect(img, x0 + 1, y1 - 1, x1 - 1, y1 - 1, (*pal[0], 255))
    for cx, cy in ((x0, y0), (x1, y0), (x0, y1), (x1, y1)):
        for d in range(-2, 3):
            px(img, cx + d, cy, (*t, 255))
            px(img, cx, cy + d, (*t, 255))


def inset(img, x0, y0, x1, y1, color="#1c1430"):
    c = hexrgb(color)
    rect(img, x0, y0, x1, y1, (*c, 255))
    rect(img, x0, y0, x1, y0, (10, 6, 20, 255))
    rect(img, x0, y0, x0, y1, (10, 6, 20, 255))
    rect(img, x0, y1, x1, y1, (110, 90, 150, 255))
    rect(img, x1, y0, x1, y1, (110, 90, 150, 255))


def slot(img, x, y):
    inset(img, x - 1, y - 1, x + 16, y + 16, "#2a2142")


def dragon_screen():
    img = new(256, 256)
    W, H = 248, 240
    panel(img, 0, 0, W - 1, H - 1)
    inset(img, 7, 17, 89, 89, "#151026")  # dragon preview
    slot(img, 98, 18)
    slot(img, 98, 36)
    for y in range(3):
        for x in range(6):
            slot(img, 128 + x * 18, 18 + y * 18)
    inset(img, 7, 112, 240, 144, "#241a3a")  # stats
    for y in range(3):
        for x in range(9):
            slot(img, 44 + x * 18, 158 + y * 18)
    for x in range(9):
        slot(img, 44 + x * 18, 216)
    save(img, os.path.join(ASSETS, "dragon.png"))


if __name__ == "__main__":
    dragon_screen()
    print("gui textures written")
