#!/usr/bin/env python3
"""Generate all pixel-art textures, models, language files and recipes for the Xianxia mod."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter
import json, math, random

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src" / "main" / "resources"
ASSETS = RES / "assets" / "xianxia"
DATA = RES / "data" / "xianxia"
TEX_ITEM = ASSETS / "textures" / "item"
TEX_ENTITY = ASSETS / "textures" / "entity"
MODELS = ASSETS / "models" / "item"
ITEMS = ASSETS / "items"
RECIPES = DATA / "recipe"
LANG = ASSETS / "lang"
for d in (TEX_ITEM, TEX_ENTITY, MODELS, ITEMS, RECIPES, LANG):
    d.mkdir(parents=True, exist_ok=True)


def save_rgba(img, path):
    img.save(path, "PNG")


def new16():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))


def put(img, x, y, color):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), color)


def star4(img, cx, cy, size, color, core=(255, 255, 255, 255)):
    for i in range(-size, size + 1):
        put(img, cx + i, cy, color)
        put(img, cx, cy + i, color)
    for dx, dy in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
        put(img, cx + dx, cy + dy, core if size >= 2 else color)
    put(img, cx, cy, core)


def material_textures():
    # Spirit dust: cyan and gold celestial motes.
    img = new16()
    star4(img, 8, 8, 4, (125, 249, 255, 255))
    star4(img, 4, 4, 2, (255, 216, 107, 255))
    star4(img, 12, 11, 2, (125, 249, 255, 255))
    for x, y, c in [(2, 9, (125, 249, 255, 200)), (13, 4, (255, 216, 107, 220)), (6, 13, (125, 249, 255, 160)), (10, 2, (255, 255, 255, 200))]:
        put(img, x, y, c)
    save_rgba(img, TEX_ITEM / "spirit_dust.png")

    # Wolf fang: curved ivory fang.
    img = new16()
    outline = (37, 39, 49, 255)
    pts = [(5, 2), (10, 2), (12, 4), (12, 7), (10, 10), (7, 13), (4, 14), (5, 10), (6, 6)]
    mask = Image.new("L", (16, 16), 0)
    ImageDraw.Draw(mask).polygon(pts, fill=255)
    for y in range(16):
        for x in range(16):
            if mask.getpixel((x, y)):
                shade = (245 - x * 4 - y * 2, 235 - x * 3 - y * 2, 205 - x * 2 - y, 255)
                put(img, x, y, shade)
    for y in range(16):
        for x in range(16):
            if mask.getpixel((x, y)):
                for dx, dy in ((1,0),(-1,0),(0,1),(0,-1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and not mask.getpixel((nx, ny)):
                        put(img, nx, ny, outline)
    put(img, 8, 5, (255, 255, 250, 255)); put(img, 7, 6, (255, 252, 235, 255)); put(img, 7, 9, (210, 190, 155, 220))
    save_rgba(img, TEX_ITEM / "wolf_fang.png")

    # Ironhide plate: riveted dark-metal shield.
    img = new16()
    for y in range(16):
        for x in range(16):
            if (x < 2 or x > 13 or y < 2 or y > 13): continue
            if y > 10 and abs(x - 7.5) > (14 - y) * 1.35: continue
            edge = x in (2, 13) or y == 2 or (y >= 11 and abs(x - 7.5) > (13 - y) * 1.35 - 2)
            if edge:
                put(img, x, y, (34, 35, 42, 255))
            else:
                n = ((x * 7 + y * 13) % 5) - 2
                put(img, x, y, (90 + n * 4, 87 + n * 4, 83 + n * 4, 255))
    for x, y in [(4,4),(11,4),(4,9),(11,9),(7,7)]:
        put(img, x, y, (125, 249, 255, 255)); put(img, x+1, y, (53, 133, 155, 255)); put(img, x, y+1, (41, 87, 105, 255))
    for x, y in [(5,7),(6,7),(7,7),(8,7),(9,7),(10,7)]:
        if x != 7: put(img, x, y, (62, 66, 74, 255))
    save_rgba(img, TEX_ITEM / "ironhide_plate.png")

    # Fox orb: magenta spirit flame in a pearl.
    img = new16()
    for y in range(16):
        for x in range(16):
            d = ((x - 8) / 5.2) ** 2 + ((y - 8.5) / 5.8) ** 2
            if d <= 1.0:
                if d > 0.76:
                    put(img, x, y, (66, 17, 86, 255))
                elif d < 0.22 or (x <= 7 and y <= 6):
                    put(img, x, y, (255, 226, 252, 255))
                elif d < 0.5:
                    put(img, x, y, (255, 126, 224, 255))
                else:
                    put(img, x, y, (201, 73, 221, 255))
    for x, y in [(8,1),(9,2),(4,3),(12,4),(2,10),(13,11),(6,14),(10,13)]:
        put(img, x, y, (255, 165, 241, 210 if (x+y) % 2 else 255))
    put(img, 7, 8, (255, 255, 255, 255)); put(img, 8, 9, (255, 225, 250, 255))
    save_rgba(img, TEX_ITEM / "fox_orb.png")

    # Demon core: crimson-violet beast core with faint spiral.
    img = new16()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) / 5.5) ** 2 + ((y - 8) / 5.5) ** 2
            if d <= 1.0:
                if d > 0.78:
                    put(img, x, y, (50, 13, 43, 255))
                elif d < 0.18 or (x <= 6 and y <= 5):
                    put(img, x, y, (255, 194, 198, 255))
                elif ((x + y) % 5 == 0) or (d < 0.46):
                    put(img, x, y, (230, 64, 113, 255))
                else:
                    put(img, x, y, (130, 32, 93, 255))
    for x, y in [(3,2),(12,2),(1,8),(14,7),(4,13),(11,13)]:
        put(img, x, y, (255, 107, 90, 230))
    put(img, 6, 7, (255, 95, 157, 255)); put(img, 7, 8, (255, 193, 123, 255)); put(img, 8, 8, (255, 95, 157, 255)); put(img, 9, 9, (177, 54, 128, 255))
    save_rgba(img, TEX_ITEM / "demon_core.png")


PILL_PALETTES = {
    "huanglong_dan": ((245, 166, 35), (255, 226, 122), (122, 62, 7), (255, 216, 107)),
    "jinsui_wan": ((232, 184, 74), (255, 243, 176), (123, 86, 22), (255, 240, 160)),
    "heqi_dan": ((41, 182, 168), (158, 245, 234), (12, 79, 75), (125, 249, 255)),
    "haoyuan_dan": ((124, 77, 255), (212, 181, 255), (50, 26, 120), (181, 140, 255)),
    "taiyi_dan": ((74, 168, 255), (214, 242, 255), (22, 69, 127), (158, 235, 255)),
    "daluo_dan": ((255, 122, 89), (255, 224, 163), (122, 35, 22), (255, 216, 107)),
    "zhuji_dan": ((79, 208, 122), (216, 255, 224), (22, 92, 45), (157, 255, 184)),
    "jiangchen_dan": ((217, 67, 95), (255, 194, 204), (103, 21, 37), (255, 143, 163)),
    "ningying_dan": ((94, 123, 255), (221, 230, 255), (32, 42, 120), (182, 199, 255)),
    "huashen_dan": ((180, 77, 255), (240, 200, 255), (74, 23, 111), (227, 166, 255)),
    "poxu_dan": ((57, 72, 184), (184, 194, 255), (21, 27, 86), (154, 168, 255)),
    "hedao_dan": ((227, 106, 168), (255, 211, 231), (112, 35, 71), (255, 194, 220)),
    "dacheng_dan": ((178, 138, 46), (255, 233, 168), (81, 59, 12), (255, 216, 107)),
    "dujie_dan": ((155, 44, 122), (255, 169, 224), (63, 13, 50), (255, 122, 89)),
    "feisheng_dan": ((255, 241, 184), (255, 255, 255), (160, 124, 50), (255, 224, 138)),
    "yansui_dan": ((255, 92, 42), (255, 210, 124), (104, 24, 12), (255, 170, 70)),
    "xuanbing_dan": ((86, 190, 235), (230, 252, 255), (22, 71, 110), (170, 242, 255)),
    "jiuxiao_dan": ((151, 110, 240), (247, 224, 130), (46, 28, 108), (255, 228, 120)),
    "senluo_dan": ((92, 48, 112), (226, 146, 255), (30, 14, 44), (246, 170, 92)),
}
BREAKTHROUGH_IDS = {"zhuji_dan", "jiangchen_dan", "ningying_dan", "huashen_dan", "poxu_dan", "hedao_dan", "dacheng_dan", "dujie_dan", "feisheng_dan"}


def pill_texture(name, palette, breakthrough):
    base, light, dark, aura = palette
    img = new16()
    rx, ry = (5.4, 5.4) if not breakthrough else (5.8, 5.0)
    cy = 8.2
    # Outer aura halo for breakthrough pills, sparkles for all.
    if breakthrough:
        for i in range(16):
            for j in range(16):
                d = ((i - 7.5) / 6.9) ** 2 + ((j - cy) / 6.0) ** 2
                if 0.82 < d <= 1.05 and (i + j) % 2 == 0:
                    put(img, i, j, (*aura, 150))
    for y in range(16):
        for x in range(16):
            dx = (x - 7.5) / rx
            dy = (y - cy) / ry
            d = dx * dx + dy * dy
            if d <= 1.0:
                if d > 0.78:
                    put(img, x, y, (*dark, 255))
                elif dx < -0.18 and dy < -0.12:
                    put(img, x, y, (*light, 255))
                elif dy > 0.38:
                    c = tuple(int(v * 0.74) for v in base)
                    put(img, x, y, (c if len(c) == 4 else (*c, 255)))
                else:
                    put(img, x, y, (*base, 255))
    # Specular highlight and sparkle.
    hl = (min(255, light[0] + 10), min(255, light[1] + 8), min(255, light[2] + 8), 255)
    put(img, 6, 6, hl); put(img, 7, 5, hl); put(img, 5, 8, light + (230,))
    sx, sy = (12, 3) if breakthrough else (12, 4)
    star4(img, sx, sy, 1, aura + (255,), core=(255, 255, 255, 255))
    put(img, 3, 12, aura + (220,)); put(img, 11, 13, aura + (180,))
    save_rgba(img, TEX_ITEM / f"{name}.png")


def manual_textures():
    manuals = {
        "changchun_manual": ((49, 143, 108), (196, 255, 214), (16, 69, 54), "leaf"),
        "qingyuan_manual": ((61, 105, 177), (198, 224, 255), (22, 43, 89), "sword"),
        "dayan_manual": ((132, 78, 187), (237, 205, 255), (57, 25, 94), "eye"),
    }
    for name, (base, light, dark, glyph) in manuals.items():
        img = new16()
        # Book body with gold rim and spine.
        for y in range(2, 14):
            for x in range(3, 13):
                if (x in (3, 12) or y in (2, 13)):
                    c = (46, 40, 46, 255) if not (x == 12 and y in (2, 13)) else (255, 216, 107, 255)
                    if x == 4 and y not in (2, 13): c = (255, 216, 107, 255)
                    put(img, x, y, c)
                else:
                    put(img, x, y, (*base, 255))
        # Page edge on the right.
        for y in range(4, 12):
            put(img, 11, y, (232, 222, 190, 255))
        # Corner glints.
        put(img, 12, 2, (255, 240, 170, 255)); put(img, 3, 2, (255, 216, 107, 255))
        if glyph == "leaf":
            for x, y in [(8,5),(7,6),(8,6),(9,6),(6,7),(8,7),(10,7),(7,8),(9,8),(8,9),(8,10),(8,11)]:
                put(img, x, y, (*light, 255))
            put(img, 8, 8, (255, 216, 107, 255))
        elif glyph == "sword":
            for y in range(4, 11): put(img, 8, y, (*light, 255))
            for x in range(6, 11): put(img, x, 10, (255, 216, 107, 255))
            put(img, 8, 11, (255, 216, 107, 255)); put(img, 8, 4, (255, 255, 255, 255))
            put(img, 7, 5, (255, 255, 255, 190))
        else:
            for x in range(5, 11):
                put(img, x, 6, (*light, 255)); put(img, x, 10, (*light, 255))
            for y in range(7, 10):
                put(img, 5, y, (*light, 255)); put(img, 10, y, (*light, 255))
            put(img, 8, 8, (255, 216, 107, 255)); put(img, 7, 8, (*light, 255)); put(img, 9, 8, (*light, 255))
        save_rgba(img, TEX_ITEM / f"{name}.png")


def mob_texture(name, base, light, dark, accent, eye, accent2, style):
    rnd = random.Random(name)
    img = Image.new("RGBA", (64, 64), (*dark, 255))
    px = img.load()
    # Base body/head/legs/tail sheet.
    for y in range(64):
        for x in range(64):
            if x < 56 and y < 24:
                t = y / 23.0
                c = tuple(int(base[i] * (1.12 - 0.28 * t) + light[i] * 0.08 * (1 - t)) for i in range(3))
                if style == "wolf" and (x + y * 2) % 11 in (0, 1, 2) and 3 < y < 21:
                    c = tuple(int(light[i] * 0.80 + base[i] * 0.20) for i in range(3))
                elif style == "rhino" and y in (5, 6, 15, 16) and 1 < x < 55:
                    c = tuple(int(dark[i] * 0.82 + base[i] * 0.18) for i in range(3))
                elif style == "rhino" and y in (7, 17) and 1 < x < 55:
                    c = tuple(min(255, int(c[i] * 1.22)) for i in range(3))
                elif style == "fox" and ((x * 3 + y * 5) % 17 in (0, 1)) and 2 < y < 22:
                    c = tuple(int(light[i] * 0.84 + base[i] * 0.16) for i in range(3))
                elif (x * 13 + y * 7 + rnd.randrange(3)) % 29 == 0:
                    c = tuple(min(255, int(v * 1.12)) for v in c)
                px[x, y] = (c if len(c) == 4 else (*c, 255))
            elif x < 24 and 24 <= y < 44:
                t = (y - 24) / 19.0
                c = tuple(int(dark[i] * (0.95 + 0.25 * (1 - t)) + base[i] * 0.15) for i in range(3))
                if y in (38, 39, 40):
                    c = tuple(int(dark[i] * 0.68) for i in range(3))
                px[x, y] = (c if len(c) == 4 else (*c, 255))
            elif 24 <= x < 44 and 24 <= y < 44:
                t = (x - 24) / 19.0
                mix = 0.25 + 0.55 * t if style != "rhino" else 0.15
                c = tuple(int(base[i] * (1 - mix) + light[i] * mix) for i in range(3))
                if ((x + y) % 7) == 0:
                    c = tuple(int(light[i] * 0.72 + accent[i] * 0.28) for i in range(3))
                px[x, y] = (c if len(c) == 4 else (*c, 255))
            elif 56 <= x < 64 and 0 <= y < 8:
                px[x, y] = (*eye, 255)
            elif 56 <= x < 64 and 8 <= y < 24:
                px[x, y] = (*accent2, 255)
            else:
                px[x, y] = (*dark, 255)
    # Eye slit / pupil variation inside the UV eye island.
    for y in range(2, 6):
        for x in range(58, 62):
            if (style == "wolf" and x in (59, 60)) or (style == "fox" and x == 60):
                px[x, y] = (18, 20, 28, 255)
    # Extra painted patches for the tail tip.
    for y in range(24, 44):
        for x in range(24, 44):
            if y > 37 or (x > 38 and y > 31):
                basec = px[x, y]
                px[x, y] = (min(255, int(basec[0]*0.55 + accent[i][0]*0.55 if False else basec[0])), basec[1], basec[2], 255)
    if style in ("lion", "bear"):
        for y in range(24, 44):
            for x in range(40, 64):
                if style == "lion":
                    t = (y - 24) / 19.0
                    c = (int(150 * (1 - t * 0.35)), int(52 + 22 * (1 - t)), int(20 + 12 * t), 255)
                    if (x * 3 + y * 2) % 7 in (0, 1):
                        c = (255, 186, 64, 255)
                    elif (x + y) % 9 == 0:
                        c = (255, 228, 142, 255)
                else:
                    c = (44 + (x % 3) * 4, 38 + (y % 4) * 3, 62 + (x % 5) * 3, 255)
                    if (x * 2 + y) % 8 in (0, 1):
                        c = (116, 92, 154, 255)
                px[x, y] = c
    save_rgba(img, TEX_ENTITY / f"{name}.png")


def new_material_textures():
    # Blaze lion mane tuft: outer dark red, molten orange, white-hot core.
    img = new16()
    for y in range(16):
        for x in range(16):
            dx = (x - 7.5) / 5.2
            taper = 1.0 - max(0.0, (11 - y) / 15.0) * 0.75
            width = 4.4 * taper
            if abs(x - 7.5) <= width and 2 <= y <= 14:
                edge = abs(x - 7.5) > width - 1.1 or y in (2, 14)
                if edge:
                    c = (94, 24, 16, 255)
                else:
                    t = (y - 2) / 12.0
                    c = (255, int(94 + 110 * (1 - t)), int(36 + 60 * (1 - t)), 255)
                    if abs(x - 7.5) < width * 0.45 and y > 5:
                        c = (255, 232, 140, 255)
                put(img, x, y, c)
            elif (x, y) in [(4, 2), (11, 2), (2, 6), (13, 7), (5, 1), (10, 1)]:
                put(img, x, y, (255, 190, 74, 230))
    put(img, 7, 8, (255, 248, 205, 255)); put(img, 8, 10, (255, 230, 150, 255))
    save_rgba(img, TEX_ITEM / "blaze_mane.png")

    # Frost crystal cluster.
    img = new16()
    points = [(8, 1), (11, 6), (12, 12), (8, 15), (4, 12), (5, 6)]
    mask = Image.new("L", (16, 16), 0)
    ImageDraw.Draw(mask).polygon(points, fill=255)
    for y in range(16):
        for x in range(16):
            if mask.getpixel((x, y)):
                if x <= 7 and y <= 8:
                    c = (225, 252, 255, 255)
                elif x >= 10 or y >= 12:
                    c = (77, 160, 210, 255) if (x + y) % 2 else (52, 120, 172, 255)
                else:
                    c = (128, 219, 245, 255)
                put(img, x, y, c)
    for y in range(16):
        for x in range(16):
            if mask.getpixel((x, y)):
                for dx, dy in ((1,0),(-1,0),(0,1),(0,-1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and not mask.getpixel((nx, ny)):
                        put(img, nx, ny, (26, 72, 112, 255))
    for x, y in [(8,3),(8,4),(8,5),(8,6),(8,7),(8,8),(8,9),(7,7),(6,8),(8,10),(8,11)]:
        put(img, x, y, (245, 255, 255, 255))
    star4(img, 12, 3, 1, (190, 246, 255, 255))
    save_rgba(img, TEX_ITEM / "frost_crystal.png")

    # Thunder roc feather: white-gold vane with a cyan lightning quill.
    img = new16()
    for i in range(11):
        x = 4 + i; y = 13 - i
        for w in range(-3, 4):
            yy = y + w
            if abs(w) <= (3 if 2 <= i <= 8 else 2) and 1 <= yy <= 14 and 1 <= x <= 14:
                edge = abs(w) == (3 if 2 <= i <= 8 else 2)
                if edge:
                    put(img, x, yy, (102, 76, 38, 255))
                elif w < 0:
                    put(img, x, yy, (255, 236, 160, 255))
                elif w == 0:
                    put(img, x, yy, (125, 233, 255, 255))
                else:
                    put(img, x, yy, (226, 240, 250, 255))
    for x, y in [(4,13),(5,12),(6,11),(7,10),(8,9),(9,8),(10,7),(11,6),(12,5),(13,4)]:
        put(img, x, y, (255, 249, 210, 255))
    star4(img, 12, 2, 1, (160, 242, 255, 255))
    save_rgba(img, TEX_ITEM / "thunder_feather.png")

    # Gloom bear claw: curved obsidian-violet talon.
    img = new16()
    pts = [(10, 1), (13, 3), (14, 8), (12, 12), (8, 15), (3, 14), (6, 12), (9, 9), (10, 6), (8, 4)]
    mask = Image.new("L", (16, 16), 0)
    ImageDraw.Draw(mask).polygon(pts, fill=255)
    for y in range(16):
        for x in range(16):
            if mask.getpixel((x, y)):
                if x + y > 21 or x <= 5:
                    c = (20, 14, 30, 255)
                elif x >= 11:
                    c = (105, 62, 160, 255) if (x + y) % 3 else (157, 99, 224, 255)
                else:
                    c = (58, 37, 88, 255)
                put(img, x, y, c)
    for x, y in [(12,3),(13,5),(13,7),(12,9),(11,11),(9,13)]:
        put(img, x, y, (197, 145, 255, 230))
    for x, y in [(10,4),(11,4),(9,6)]:
        put(img, x, y, (241, 213, 255, 255))
    save_rgba(img, TEX_ITEM / "gloom_claw.png")


def extra_item_textures():
    # Quest book: crimson and gold bound tome with a four-point seal.
    img = new16()
    base, light, dark = (142, 46, 65), (255, 202, 176), (57, 18, 36)
    for y in range(2, 14):
        for x in range(3, 13):
            if x in (3, 12) or y in (2, 13):
                c = (44, 34, 40, 255) if not (x == 12 and y in (2, 13)) else (255, 216, 107, 255)
                if x == 4 and y not in (2, 13):
                    c = (255, 216, 107, 255)
                put(img, x, y, c)
            else:
                put(img, x, y, (*base, 255))
    for y in range(4, 12):
        put(img, 11, y, (235, 222, 190, 255))
    put(img, 3, 2, (255, 216, 107, 255)); put(img, 12, 2, (255, 240, 170, 255))
    star4(img, 8, 8, 3, (255, 216, 107, 255), core=(255, 252, 225, 255))
    put(img, 6, 11, (255, 150, 110, 255)); put(img, 9, 11, (255, 150, 110, 255))
    save_rgba(img, TEX_ITEM / "quest_book.png")

    # Eyelid overlay for meditating player avatars.
    img = Image.new("RGBA", (16, 16), (30, 18, 14, 255))
    for x in range(16):
        for y in range(16):
            c = (42 + (x % 3) * 5, 25 + (y % 2) * 4, 20 + (x % 2) * 3, 255)
            if y == 0:
                c = (78, 48, 36, 255)
            elif y >= 14:
                c = (20, 12, 10, 255)
            put(img, x, y, c)
    save_rgba(img, TEX_ENTITY / "meditation_eyelids.png")


def frost_ape_texture():
    img = Image.new("RGBA", (64, 64), (24, 48, 76, 255))
    px = img.load()
    base, light, dark, pale, eye, ice = (82, 133, 178), (155, 205, 239), (30, 55, 88), (224, 246, 255), (145, 249, 255), (191, 243, 255)
    for y in range(64):
        for x in range(64):
            if x < 32 and y < 26:
                t = y / 25.0
                c = tuple(int(base[i] * (1.12 - 0.28 * t) + light[i] * 0.14) for i in range(3))
                if abs(x - 15) < 5 - max(0, y - 14) * 0.25 and y > 5:
                    c = tuple(int(pale[i] * 0.86 + light[i] * 0.14) for i in range(3))
                if x in (5, 6, 24, 25) and 4 < y < 22:
                    c = tuple(int(dark[i] * 0.8 + base[i] * 0.3) for i in range(3))
                px[x, y] = (c if len(c) == 4 else (*c, 255))
            elif 32 <= x < 56 and y < 24:
                c = (int(light[0] * (1.02 - y * 0.006)), int(light[1] * (1.04 - y * 0.007)), int(light[2] * (1.05 - y * 0.006)), 255)
                if y in (7, 8, 16, 17) and 34 <= x < 54:
                    c = (*base, 255)
                px[x, y] = c
            elif x < 24 and 24 <= y < 48:
                t = (y - 24) / 23.0
                c = tuple(int(base[i] * (0.72 + 0.2 * (1 - t)) + light[i] * 0.12) for i in range(3))
                if y in (27, 28, 40, 41):
                    c = (*pale, 255)
                px[x, y] = (c if len(c) == 4 else (*c, 255))
            elif 32 <= x < 56 and 24 <= y < 52:
                c = (int(dark[0] * 1.25), int(dark[1] * 1.25), int(dark[2] * 1.25), 255)
                if y in (24, 25, 43, 44):
                    c = (*base, 255)
                px[x, y] = c
            elif 56 <= x < 64 and 0 <= y < 8:
                px[x, y] = (*eye, 255)
            elif 56 <= x < 64 and 8 <= y < 24:
                px[x, y] = (*ice, 255)
            elif 40 <= x < 56 and 34 <= y < 46:
                px[x, y] = (181, 218, 240, 255)
            elif x < 24 and 26 <= y < 40:
                px[x, y] = (122, 171, 207, 255)
    for i in range(1, 8):
        put(img, 58 + (i % 2), 2 + i, (24, 96, 130, 255))
    save_rgba(img, TEX_ENTITY / "frost_ape.png")


def thunder_roc_texture():
    img = Image.new("RGBA", (64, 64), (35, 43, 72, 255))
    px = img.load()
    gold, pale, dark, blue, eye, orange = (214, 164, 58), (255, 246, 200), (91, 60, 29), (86, 202, 242), (125, 249, 255), (255, 143, 68)
    for y in range(64):
        for x in range(64):
            if x < 32 and y < 24:
                c = tuple(int(gold[i] * (0.86 + 0.18 * (1 - y / 24.0)) + pale[i] * 0.1) for i in range(3))
                if (x + y * 2) % 9 in (0, 1) and 3 < y < 22:
                    c = (*pale, 255)
                elif (x * 2 + y) % 11 == 0:
                    c = (*dark, 255)
                px[x, y] = (c if len(c) == 4 else (*c, 255))
            elif 32 <= x < 56 and y < 24:
                c = tuple(int(pale[i] * (0.86 + 0.1 * (1 - y / 24.0)) + gold[i] * 0.1) for i in range(3))
                if y in (6, 7) and 35 <= x < 53:
                    c = (*gold, 255)
                px[x, y] = (c if len(c) == 4 else (*c, 255))
            elif x < 32 and 24 <= y < 48:
                c = (int(gold[0] * (0.82 + 0.1 * ((x + y) % 3))), int(gold[1] * (0.82 + 0.08 * ((x + y) % 3))), int(gold[2] * (0.92 + 0.05 * (x % 4))), 255)
                if y in (35, 36, 37):
                    c = (*pale, 255)
                elif x in (24, 25, 26):
                    c = (*blue, 255)
                px[x, y] = (c if len(c) == 4 else (*c, 255))
            elif 32 <= x < 52 and 24 <= y < 42:
                c = tuple(int(pale[i] * 0.9 + gold[i] * 0.1 * ((x + y) % 3)) for i in range(3))
                if (x + y) % 6 == 0:
                    c = (*gold, 255)
                px[x, y] = c
            elif 56 <= x < 64 and 0 <= y < 8:
                px[x, y] = (*eye, 255)
            elif 56 <= x < 64 and 8 <= y < 24:
                px[x, y] = (255, 220, 92, 255)
            elif 48 <= x < 64 and 12 <= y < 24:
                px[x, y] = (*orange, 255)
            elif 48 <= x < 56 and 44 <= y < 52:
                px[x, y] = (*dark, 255)
            elif x < 24 and y < 24:
                px[x, y] = (int(gold[0] * 0.95), int(gold[1] * 0.95), int(gold[2] * 0.95 + 18), 255)
    for x, y in [(56, 14), (59, 16), (62, 18), (57, 19)]:
        put(img, x, y, (255, 221, 150, 255))
    save_rgba(img, TEX_ENTITY / "thunder_roc.png")


def make_icon():
    S = 4
    W = 128 * S
    img = Image.new("RGBA", (W, W), (9, 13, 28, 255))
    px = img.load()
    for y in range(W):
        for x in range(W):
            t = y / (W - 1)
            r = int(9 + 13 * t); g = int(13 + 15 * t); b = int(40 + 26 * (1 - t))
            dx = (x - W * 0.60) / W; dy = (y - W * 0.32) / W
            glow = max(0.0, 1.0 - (dx * dx + dy * dy) * 5.5)
            px[x, y] = (min(255, r + int(34 * glow)), min(255, g + int(28 * glow)), min(255, b + int(20 * glow)), 255)

    def overlay(draw_fn):
        nonlocal img
        layer = Image.new("RGBA", (W, W), (0, 0, 0, 0))
        draw_fn(ImageDraw.Draw(layer, "RGBA"))
        img = Image.alpha_composite(img, layer)

    # Stars.
    def stars(d):
        rnd = random.Random(77)
        for _ in range(80):
            x = rnd.randrange(W); y = rnd.randrange(int(W * 0.58)); r = rnd.choice([S, S, S, 2 * S])
            c = rnd.choice([(210, 240, 255, 190), (255, 233, 160, 210), (160, 245, 255, 180)])
            d.rectangle([x, y, x + r, y + r], fill=c)
    overlay(stars)

    # Halo behind the golden moon.
    cx, cy, R = int(W * 0.64), int(W * 0.30), int(W * 0.095)
    def halo(d):
        for i in range(18, 0, -1):
            rr = R + i * 4 * S
            d.ellipse([cx - rr, cy - rr, cx + rr, cy + rr], fill=(255, 190, 83, 9))
    overlay(halo)
    def moon(d):
        d.ellipse([cx - R, cy - R, cx + R, cy + R], fill=(255, 210, 106, 255))
        d.ellipse([cx - R * 0.72, cy - R * 0.75, cx + R * 0.70, cy + R * 0.28], fill=(255, 239, 174, 120))
        d.arc([cx - R, cy - R, cx + R, cy + R], 245, 75, fill=(255, 250, 226, 255), width=4 * S)
    overlay(moon)

    # Layered mountains.
    layers = [
        ([(0, int(W * 0.70)), (int(W * 0.17), int(W * 0.47)), (int(W * 0.34), int(W * 0.64)), (int(W * 0.50), int(W * 0.52)), (W, int(W * 0.73)), (W, W), (0, W)], (37, 52, 88, 255)),
        ([(0, int(W * 0.80)), (int(W * 0.24), int(W * 0.62)), (int(W * 0.42), int(W * 0.77)), (int(W * 0.67), int(W * 0.58)), (W, int(W * 0.80)), (W, W), (0, W)], (25, 78, 96, 255)),
        ([(0, int(W * 0.89)), (int(W * 0.30), int(W * 0.73)), (int(W * 0.53), int(W * 0.86)), (int(W * 0.79), int(W * 0.69)), (W, int(W * 0.88)), (W, W), (0, W)], (14, 46, 65, 255)),
    ]
    for pts, col in layers:
        overlay(lambda d, pts=pts, col=col: d.polygon(pts, fill=col))

    # Snow caps on the rear peaks.
    def snow(d):
        for pts in [[(int(W * 0.17), int(W * 0.47)), (int(W * 0.115), int(W * 0.535)), (int(W * 0.15), int(W * 0.52)), (int(W * 0.18), int(W * 0.55)), (int(W * 0.23), int(W * 0.54))],
                    [(int(W * 0.50), int(W * 0.52)), (int(W * 0.45), int(W * 0.585)), (int(W * 0.49), int(W * 0.565)), (int(W * 0.52), int(W * 0.60)), (int(W * 0.56), int(W * 0.58))]]:
            d.polygon(pts, fill=(178, 222, 242, 210))
    overlay(snow)

    # Mist bands.
    def mist(d):
        for i in range(5):
            yy = int(W * (0.715 + i * 0.045))
            d.ellipse([int(W * 0.00), yy, int(W * 0.64), yy + int(W * 0.05)], fill=(170, 238, 246, 16))
            d.ellipse([int(W * 0.44), yy - int(W * 0.02), W, yy + int(W * 0.04)], fill=(170, 238, 246, 13))
    overlay(mist)

    # River of spirit qi winding from the foreground toward the moon.
    beam = [(int(W * 0.38), W), (int(W * 0.50), int(W * 0.86)), (int(W * 0.45), int(W * 0.74)), (int(W * 0.57), int(W * 0.64)), (int(W * 0.54), int(W * 0.52)), (int(W * 0.63), int(W * 0.42)), (int(W * 0.64), int(W * 0.345))]
    for width, alpha, colbase in [(54, 24, (70, 214, 235)), (32, 46, (90, 236, 255)), (17, 115, (140, 250, 255)), (8, 235, (205, 252, 255)), (3, 255, (255, 255, 255))]:
        def flow(d, width=width, alpha=alpha, colbase=colbase):
            col = (*colbase, alpha)
            for i in range(len(beam) - 1):
                p1, p2 = beam[i], beam[i + 1]
                d.line([p1, p2], fill=col, width=width * S)
                rr = width * S // 2
                d.ellipse([p1[0] - rr, p1[1] - rr, p1[0] + rr, p1[1] + rr], fill=col)
        overlay(flow)

    # Meditating immortal silhouette on a golden lotus arc.
    sil_y = int(W * 0.755)
    def silhouette(d):
        d.ellipse([int(W * 0.355), sil_y - int(W * 0.075), int(W * 0.475), sil_y + int(W * 0.06)], fill=(7, 13, 27, 248))
        d.ellipse([int(W * 0.385), sil_y - int(W * 0.135), int(W * 0.455), sil_y - int(W * 0.05)], fill=(7, 13, 27, 248))
        d.ellipse([int(W * 0.350), sil_y - int(W * 0.030), int(W * 0.480), sil_y + int(W * 0.072)], fill=(9, 22, 40, 248))
        d.arc([int(W * 0.305), sil_y - int(W * 0.075), int(W * 0.525), sil_y + int(W * 0.110)], 188, 352, fill=(255, 216, 107, 245), width=4 * S)
        d.arc([int(W * 0.325), sil_y - int(W * 0.055), int(W * 0.505), sil_y + int(W * 0.090)], 190, 350, fill=(125, 249, 255, 200), width=2 * S)
    overlay(silhouette)

    # Golden and cyan sparks.
    def sparks(d):
        for x, y, size, col in [(0.19, 0.25, 6, (255, 228, 146)), (0.83, 0.54, 5, (255, 228, 146)), (0.29, 0.57, 4, (125, 249, 255)), (0.78, 0.19, 4, (255, 228, 146)), (0.15, 0.66, 3, (180, 250, 255)), (0.86, 0.66, 3, (255, 228, 146))]:
            cx2, cy2, s2 = int(W * x), int(W * y), size * S
            d.line([(cx2 - s2 * 2, cy2), (cx2 + s2 * 2, cy2)], fill=(*col, 220), width=max(2, s2 // 2))
            d.line([(cx2, cy2 - s2 * 2), (cx2, cy2 + s2 * 2)], fill=(*col, 220), width=max(2, s2 // 2))
            d.ellipse([cx2 - s2, cy2 - s2, cx2 + s2, cy2 + s2], fill=(255, 255, 245, 255))
    overlay(sparks)

    # Frame.
    def frame(d):
        d.rounded_rectangle([4 * S, 4 * S, W - 4 * S, W - 4 * S], radius=15 * S, outline=(255, 216, 107, 210), width=2 * S)
        d.rounded_rectangle([8 * S, 8 * S, W - 8 * S, W - 8 * S], radius=12 * S, outline=(125, 249, 255, 70), width=1 * S)
    overlay(frame)
    img = img.resize((128, 128), Image.Resampling.LANCZOS)
    save_rgba(img, ASSETS / "icon.png")

MATERIAL_NAMES = {
    "spirit_dust": ("灵尘", "Spirit Dust"),
    "wolf_fang": ("妖狼灵牙", "Spirit Wolf Fang"),
    "ironhide_plate": ("玄甲碎片", "Ironhide Plate"),
    "fox_orb": ("幽狐灵珠", "Phantom Fox Orb"),
    "demon_core": ("妖丹", "Demon Core"),
    "blaze_mane": ("炎狮鬃毛", "Blaze Lion Mane"),
    "frost_crystal": ("冰魄寒晶", "Frost Crystal"),
    "thunder_feather": ("雷鹏翎羽", "Thunder Roc Feather"),
    "gloom_claw": ("幽林魔爪", "Gloom Claw"),
}
PILL_NAMES = {
    "huanglong_dan": ("黄龙丹", "Huanglong Pill"),
    "jinsui_wan": ("金髓丸", "Jinsui Pill"),
    "heqi_dan": ("合气丹", "Heqi Pill"),
    "haoyuan_dan": ("昊元丹", "Haoyuan Pill"),
    "taiyi_dan": ("太乙丹", "Taiyi Pill"),
    "daluo_dan": ("大罗仙丹", "Daluo Immortal Pill"),
    "zhuji_dan": ("筑基丹", "Foundation Pill"),
    "jiangchen_dan": ("降尘丹", "Jiangchen Pill"),
    "ningying_dan": ("凝婴丹", "Nascent Soul Pill"),
    "huashen_dan": ("化神丹", "Spirit Deity Pill"),
    "poxu_dan": ("破虚丹", "Void-Breaking Pill"),
    "hedao_dan": ("合道丹", "Dao-Unity Pill"),
    "dacheng_dan": ("大乘丹", "Mahayana Pill"),
    "dujie_dan": ("渡劫丹", "Tribulation Pill"),
    "feisheng_dan": ("飞升丹", "Ascension Pill"),
    "yansui_dan": ("炎髓丹", "Blaze Marrow Pill"),
    "xuanbing_dan": ("玄冰玉丹", "Frost Jade Pill"),
    "jiuxiao_dan": ("九霄雷丹", "Nine Heavens Thunder Pill"),
    "senluo_dan": ("森罗造化丹", "Senluo Creation Pill"),
}
MANUAL_NAMES = {
    "changchun_manual": ("玉简·长春功", "Manual: Evergreen Art"),
    "qingyuan_manual": ("玉简·青元剑诀", "Manual: Qingyuan Sword Art"),
    "dayan_manual": ("玉简·大衍诀", "Manual: Great Derivation Art"),
}


def generate_item_json():
    all_ids = list(MATERIAL_NAMES) + list(PILL_NAMES) + list(MANUAL_NAMES) + ["quest_book"]
    for item_id in all_ids:
        (ITEMS / f"{item_id}.json").write_text(json.dumps({
            "model": {"type": "minecraft:model", "model": f"xianxia:item/{item_id}"}
        }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        (MODELS / f"{item_id}.json").write_text(json.dumps({
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"xianxia:item/{item_id}"}
        }, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    # Language files
    zh = {
        "item.xianxia.spirit_dust": "灵尘",
        "item.xianxia.wolf_fang": "妖狼灵牙",
        "item.xianxia.ironhide_plate": "玄甲碎片",
        "item.xianxia.fox_orb": "幽狐灵珠",
        "item.xianxia.demon_core": "妖丹",
        "item.xianxia.changchun_manual": "玉简·长春功",
        "item.xianxia.qingyuan_manual": "玉简·青元剑诀",
        "item.xianxia.dayan_manual": "玉简·大衍诀",
        "item.xianxia.quest_book": "任务书",
        "itemGroup.xianxia.main": "凡尘仙途",
        "entity.xianxia.spirit_wolf": "噬灵妖狼",
        "entity.xianxia.ironhide_rhino": "玄甲妖犀",
        "entity.xianxia.phantom_fox": "幽焰妖狐",
        "entity.xianxia.blazing_lion": "赤焰炎狮",
        "entity.xianxia.gloom_bear": "幽林魔熊",
        "entity.xianxia.frost_ape": "玄冰巨猿",
        "entity.xianxia.thunder_roc": "雷霆金雕",
        "key.categories.xianxia.general": "凡尘仙途",
        "key.xianxia.meditate": "打坐 / 收功",
        "key.xianxia.breakthrough": "尝试破境",
        "key.xianxia.technique": "施展当前功法",
        "key.xianxia.toggle_hud": "显示 / 隐藏修炼面板",
    }
    en = {
        "item.xianxia.spirit_dust": "Spirit Dust",
        "item.xianxia.wolf_fang": "Spirit Wolf Fang",
        "item.xianxia.ironhide_plate": "Ironhide Plate",
        "item.xianxia.fox_orb": "Phantom Fox Orb",
        "item.xianxia.demon_core": "Demon Core",
        "item.xianxia.changchun_manual": "Manual: Evergreen Art",
        "item.xianxia.qingyuan_manual": "Manual: Qingyuan Sword Art",
        "item.xianxia.dayan_manual": "Manual: Great Derivation Art",
        "item.xianxia.quest_book": "Quest Book",
        "itemGroup.xianxia.main": "Xianxia",
        "entity.xianxia.spirit_wolf": "Spirit Wolf",
        "entity.xianxia.ironhide_rhino": "Ironhide Rhino",
        "entity.xianxia.phantom_fox": "Phantom Fox",
        "entity.xianxia.blazing_lion": "Blazing Lion",
        "entity.xianxia.gloom_bear": "Gloom Bear",
        "entity.xianxia.frost_ape": "Frost Ape",
        "entity.xianxia.thunder_roc": "Thunder Roc",
        "key.categories.xianxia.general": "Xianxia",
        "key.xianxia.meditate": "Meditate / Stop",
        "key.xianxia.breakthrough": "Attempt Breakthrough",
        "key.xianxia.technique": "Cast Technique",
        "key.xianxia.toggle_hud": "Toggle Cultivation HUD",
    }
    for item_id, (cn, eng) in {**MATERIAL_NAMES, **PILL_NAMES, **MANUAL_NAMES}.items():
        zh[f"item.xianxia.{item_id}"] = cn
        en[f"item.xianxia.{item_id}"] = eng
    for lang, payload in (("zh_cn", zh), ("en_us", en)):
        (LANG / f"{lang}.json").write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def generate_recipes():
    shaped = {
        "heqi_dan": (["S S", "GDG", "SS "], {"S": "xianxia:spirit_dust", "G": "minecraft:glow_berries", "D": "xianxia:demon_core"}, 1),
        "haoyuan_dan": (["SGS", "DOD", "SGS"], {"S": "xianxia:spirit_dust", "G": "minecraft:gold_ingot", "D": "xianxia:demon_core", "O": "xianxia:fox_orb"}, 1),
        "taiyi_dan": (["SOS", "DKD", "SOS"], {"S": "xianxia:spirit_dust", "O": "xianxia:fox_orb", "D": "xianxia:demon_core", "K": "minecraft:diamond"}, 1),
        "daluo_dan": (["OPO", "PSP", "OPO"], {"O": "xianxia:fox_orb", "P": "xianxia:ironhide_plate", "S": "minecraft:nether_star"}, 1),
        "zhuji_dan": (["SAS", "GDG", "SAS"], {"S": "xianxia:spirit_dust", "A": "minecraft:amethyst_shard", "G": "minecraft:glow_berries", "D": "xianxia:demon_core"}, 1),
        "jiangchen_dan": (["SBS", "DOD", "SBS"], {"S": "xianxia:spirit_dust", "B": "minecraft:blaze_powder", "D": "xianxia:demon_core", "O": "xianxia:fox_orb"}, 1),
        "ningying_dan": (["DOD", "GTG", "DOD"], {"D": "xianxia:demon_core", "O": "xianxia:fox_orb", "G": "minecraft:diamond", "T": "minecraft:ghast_tear"}, 1),
        "huashen_dan": (["SOS", "ADA", "SOS"], {"S": "xianxia:spirit_dust", "O": "xianxia:fox_orb", "A": "minecraft:amethyst_cluster", "D": "xianxia:demon_core"}, 1),
        "poxu_dan": (["POP", "EDE", "PDP"], {"P": "xianxia:ironhide_plate", "O": "xianxia:fox_orb", "E": "minecraft:ender_pearl", "D": "xianxia:demon_core"}, 1),
        "hedao_dan": (["OPO", "PEP", "OEO"], {"O": "xianxia:fox_orb", "P": "xianxia:ironhide_plate", "E": "minecraft:ender_eye"}, 1),
        "dacheng_dan": (["SPS", "ONO", "SOS"], {"S": "xianxia:spirit_dust", "P": "xianxia:ironhide_plate", "O": "xianxia:fox_orb", "N": "minecraft:nether_star"}, 1),
        "dujie_dan": (["DOD", "PAP", "DOD"], {"D": "xianxia:demon_core", "O": "xianxia:fox_orb", "P": "xianxia:ironhide_plate", "A": "minecraft:amethyst_cluster"}, 1),
        "feisheng_dan": (["SOS", "PNP", "TOT"], {"S": "xianxia:spirit_dust", "O": "xianxia:fox_orb", "P": "xianxia:ironhide_plate", "N": "minecraft:nether_star", "T": "minecraft:ghast_tear"}, 1),
        "yansui_dan": (["BDB", "GOG", "BDB"], {"B": "xianxia:blaze_mane", "D": "xianxia:demon_core", "G": "minecraft:glow_berries", "O": "minecraft:gold_ingot"}, 1),
        "xuanbing_dan": (["CFC", "DKD", "CFC"], {"C": "xianxia:frost_crystal", "F": "xianxia:spirit_dust", "D": "xianxia:demon_core", "K": "minecraft:diamond"}, 1),
        "jiuxiao_dan": (["TFT", "DAD", "TFT"], {"T": "xianxia:thunder_feather", "F": "xianxia:spirit_dust", "D": "xianxia:demon_core", "A": "minecraft:amethyst_cluster"}, 1),
        "senluo_dan": (["GCG", "DND", "GCG"], {"G": "xianxia:gloom_claw", "C": "xianxia:spirit_dust", "D": "xianxia:demon_core", "N": "minecraft:nether_star"}, 1),
    }
    for name, (pattern, key, count) in shaped.items():
        payload = {
            "type": "minecraft:crafting_shaped",
            "category": "misc",
            "pattern": pattern,
            "key": key,
            "result": {"id": f"xianxia:{name}", "count": count},
        }
        (RECIPES / f"{name}.json").write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    shapeless = {
        "huanglong_dan": (["minecraft:wheat", "minecraft:wheat", "minecraft:wheat", "xianxia:spirit_dust", "xianxia:spirit_dust", "minecraft:gold_nugget"], 2),
        "jinsui_wan": (["minecraft:gold_nugget", "minecraft:gold_nugget", "minecraft:gold_nugget", "xianxia:spirit_dust", "xianxia:spirit_dust", "minecraft:wheat", "minecraft:wheat"], 1),
        "changchun_manual": (["minecraft:book", "minecraft:oak_sapling", "minecraft:oak_sapling", "xianxia:spirit_dust", "xianxia:spirit_dust"], 1),
        "qingyuan_manual": (["minecraft:book", "minecraft:iron_ingot", "minecraft:iron_ingot", "xianxia:wolf_fang", "xianxia:wolf_fang", "xianxia:spirit_dust", "xianxia:spirit_dust"], 1),
        "dayan_manual": (["minecraft:book", "minecraft:amethyst_shard", "minecraft:amethyst_shard", "minecraft:amethyst_shard", "xianxia:fox_orb", "xianxia:spirit_dust", "xianxia:spirit_dust"], 1),
        "quest_book": (["minecraft:book", "minecraft:gold_nugget", "minecraft:gold_nugget", "xianxia:spirit_dust", "xianxia:spirit_dust"], 1),
    }
    for name, (ingredients, count) in shapeless.items():
        payload = {
            "type": "minecraft:crafting_shapeless",
            "category": "misc",
            "ingredients": ingredients,
            "result": {"id": f"xianxia:{name}", "count": count},
        }
        (RECIPES / f"{name}.json").write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def main():
    material_textures()
    new_material_textures()
    extra_item_textures()
    for item_id, palette in PILL_PALETTES.items():
        pill_texture(item_id, palette, item_id in BREAKTHROUGH_IDS)
    manual_textures()
    mob_texture("spirit_wolf", (50, 82, 98), (114, 182, 190), (24, 41, 53), (125, 249, 255), (111, 249, 255), (225, 238, 245), "wolf")
    mob_texture("ironhide_rhino", (92, 84, 72), (166, 151, 126), (43, 38, 33), (255, 216, 107), (255, 206, 90), (232, 220, 198), "rhino")
    mob_texture("phantom_fox", (103, 51, 137), (218, 143, 255), (42, 20, 64), (255, 126, 224), (255, 206, 102), (255, 109, 222), "fox")
    mob_texture("blazing_lion", (155, 56, 24), (255, 182, 72), (56, 18, 20), (255, 216, 100), (255, 236, 150), (255, 176, 74), "lion")
    mob_texture("gloom_bear", (50, 42, 68), (112, 94, 142), (22, 18, 34), (132, 92, 202), (210, 140, 255), (176, 146, 218), "bear")
    frost_ape_texture()
    thunder_roc_texture()
    make_icon()
    generate_item_json()
    generate_recipes()
    print("Generated textures, models, language files, recipes and icon.")


if __name__ == "__main__":
    main()
