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


def infuser_screen():
    """Arcane Infuser: input + catalyst, crystal charge, progress arrow sprite at (176, 0), charge pip at (176, 20)."""
    img = new(256, 256)
    panel(img, 0, 0, 175, 165, base="#2a2038", trim="#ff5ad8")
    slot(img, 38, 26)
    slot(img, 62, 26)
    slot(img, 50, 48)
    inset(img, 119, 30, 144, 55, "#3a1a3a")
    slot(img, 124, 35)
    # empty arrow + rune circle behind the slots
    for x in range(84, 112):
        for y in range(33, 41):
            if abs(y - 37) <= (112 - x) // 3 or (x < 104 and 35 <= y <= 39):
                img[y, x] = (70, 50, 90, 255)
    for y in range(3):
        for x in range(9):
            slot(img, 8 + x * 18, 84 + y * 18)
    for x in range(9):
        slot(img, 8 + x * 18, 142)
    # filled arrow sprite (glowing pink), 28x8 at (176, 0)
    for x in range(28):
        for y in range(8):
            if abs(y - 4) <= (28 - x) // 3 or (x < 20 and 2 <= y <= 6):
                img[y, 176 + x] = (255, 90 + x * 4, 216, 255)
    # charge pip sprite 6x6 at (176, 20)
    for x in range(6):
        for y in range(6):
            if (x - 2.5) ** 2 + (y - 2.5) ** 2 <= 7:
                img[20 + y, 176 + x] = (255, 170, 240, 255) if x + y < 5 else (220, 60, 200, 255)
    save(img, os.path.join(ASSETS, "arcane_infuser.png"))


if __name__ == "__main__":
    dragon_screen()
    infuser_screen()
    print("gui textures written")
