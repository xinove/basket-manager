#!/usr/bin/env python3
"""Recorta iconos del mockup de Inicio y limpia el fondo azul marino."""

from pathlib import Path
import shutil

from PIL import Image, ImageDraw, ImageFont

ROOT = Path("/workspace")
SRC = Path("/home/ubuntu/.cursor/projects/workspace/uploads/mockup-inicio_33b5.jpg")
DOCS = ROOT / "docs" / "design"
DRAW = ROOT / "app" / "src" / "main" / "res" / "drawable-nodpi"
FONT = ROOT / "app" / "src" / "main" / "res" / "font" / "silkscreen_regular.ttf"


def key_navy(img: Image.Image) -> Image.Image:
    img = img.convert("RGBA")
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if (b > r + 6 and r < 70 and g < 78 and b < 110) or (r < 24 and g < 28 and b < 48):
                px[x, y] = (0, 0, 0, 0)
    return img


def trim(img: Image.Image, pad: int = 0) -> Image.Image:
    bbox = img.getbbox()
    if bbox is None:
        return img
    x0, y0, x1, y1 = bbox
    x0 = max(0, x0 - pad)
    y0 = max(0, y0 - pad)
    x1 = min(img.width, x1 + pad)
    y1 = min(img.height, y1 + pad)
    return img.crop((x0, y0, x1, y1))


def drop_badge(img: Image.Image) -> Image.Image:
    img = img.convert("RGBA")
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a and r > 170 and g < 100 and b < 100 and x > w * 0.45 and y < h * 0.62:
                px[x, y] = (0, 0, 0, 0)
            elif a and r > 220 and g > 220 and b > 220 and x > w * 0.55 and y < h * 0.45:
                px[x, y] = (0, 0, 0, 0)
    return img


def to_silver(img: Image.Image) -> Image.Image:
    img = img.convert("RGBA")
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            lum = int(0.3 * r + 0.55 * g + 0.15 * b)
            px[x, y] = (lum, lum, min(255, lum + 8), a)
    return img


def paint(rows: list[str], palette: dict[str, tuple[int, int, int, int]]) -> Image.Image:
    height = len(rows)
    width = len(rows[0])
    img = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, char in enumerate(row):
            if char in palette:
                px[x, y] = palette[char]
    return img


def save_drawn(name: str, rows: list[str], palette: dict[str, tuple[int, int, int, int]]) -> None:
    paint(rows, palette).save(DRAW / f"{name}.png")


def redraw_icons() -> None:
    gold = {
        ".": (0, 0, 0, 0),
        "o": (255, 214, 74, 255),
        "O": (232, 164, 32, 255),
        "#": (120, 72, 12, 255),
        "e": (92, 52, 8, 255),
    }
    save_drawn("ic_status_coin", [
        "..######..",
        ".#oooooo#.",
        "#ooOOOOOo#",
        "#oO#ee#Oo#",
        "#oOeeeeOo#",
        "#oO#ee#Oo#",
        "#ooOOOOOo#",
        ".#oooooo#.",
        "..######..",
        "..........",
    ], gold)
    save_drawn("ic_status_calendar", [
        "..#....#..",
        ".########.",
        ".#rrrrrr#.",
        ".#oooooo#.",
        ".#o#oo#o#.",
        ".#oooooo#.",
        ".#o#oo#o#.",
        ".########.",
        "..........",
        "..........",
    ], {".": (0, 0, 0, 0), "#": (40, 28, 16, 255), "r": (214, 54, 36, 255), "o": (244, 236, 220, 255)})
    save_drawn("ic_status_heart", [
        "..........",
        ".rr....rr.",
        "rrrr..rrrr",
        "rrrrrrrrrr",
        ".rrrrrrrr.",
        "..rrrrrr..",
        "...rrrr...",
        "....rr....",
        "..........",
        "..........",
    ], {".": (0, 0, 0, 0), "r": (214, 40, 48, 255)})
    save_drawn("ic_status_star", [
        "....oo....",
        "...oooo...",
        "oooooooooo",
        ".oooooooo.",
        "..oooooo..",
        "..oo..oo..",
        ".oo....oo.",
        "o......o..",
        "..........",
        "..........",
    ], {".": (0, 0, 0, 0), "o": (255, 196, 48, 255)})
    save_drawn("ic_status_mail", [
        "##########",
        "#oooooooo#",
        "#o#oooo#o#",
        "#oo#oo#oo#",
        "#ooo##ooo#",
        "#oooooooo#",
        "#oooooooo#",
        "##########",
        "....##....",
        "....##....",
    ], {".": (0, 0, 0, 0), "#": (70, 74, 82, 255), "o": (214, 218, 224, 255)})
    orange = {".": (0, 0, 0, 0), "#": (176, 68, 8, 255), "o": (255, 138, 24, 255)}
    save_drawn("ic_nav_inicio", [
        "......oo......",
        ".....oooo.....",
        "....oooooo....",
        "...oooooooo...",
        "..oooooooooo..",
        ".oooooooooooo.",
        "......oo......",
        ".....oooo.....",
        "....oo##oo....",
        "...oo####oo...",
        "...oo#oo#oo...",
        "...oo#oo#oo...",
        "...oooooooo...",
        "..............",
    ], orange)
    silver = {".": (0, 0, 0, 0), "#": (90, 94, 102, 255), "o": (214, 216, 220, 255)}
    save_drawn("ic_nav_inicio_off", [
        "......oo......",
        ".....oooo.....",
        "....oooooo....",
        "...oooooooo...",
        "..oooooooooo..",
        ".oooooooooooo.",
        "......oo......",
        ".....oooo.....",
        "....oo##oo....",
        "...oo####oo...",
        "...oo#oo#oo...",
        "...oo#oo#oo...",
        "...oooooooo...",
        "..............",
    ], silver)
    save_drawn("ic_nav_plantilla", [
        "....oo....oo..",
        "...oooo..oooo.",
        "...oooo..oooo.",
        "....oo....oo..",
        "..oooooooooo..",
        ".oooooooooooo.",
        ".oooooooooooo.",
        "..oooooooooo..",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
    ], silver)
    save_drawn("ic_nav_liga", [
        "..oo......oo..",
        ".oooo....oooo.",
        ".o##o....o##o.",
        "..oo......oo..",
        ".....oooo.....",
        ".....o##o.....",
        ".....oooo.....",
        "....oooooo....",
        "...oooooooo...",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
    ], {".": (0, 0, 0, 0), "o": (236, 184, 48, 255), "#": (160, 104, 16, 255)})
    save_drawn("ic_nav_mercado", [
        "....o....o....",
        "....o....o....",
        "..oooooooooo..",
        ".o#o#o#o#o#o#.",
        ".o#o#o#o#o#o#.",
        ".o#o#o#o#o#o#.",
        "..oooooooooo..",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
    ], silver)
    save_drawn("ic_nav_instalaciones", [
        ".....oooo.....",
        "....oo##oo....",
        "....oo##oo....",
        "..oooo##oooo..",
        ".oo##o##o##oo.",
        ".oo##o##o##oo.",
        ".oooooooooooo.",
        ".....o##o.....",
        ".....oooo.....",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
    ], silver)
    save_drawn("ic_nav_entrenador", [
        "....oooooo....",
        "...oo####oo...",
        "..ooo####ooo..",
        ".oooo##oooooo.",
        "oooooooooooooo",
        ".ooooooooooo..",
        "..ooo####ooo..",
        "...oooooooo...",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
        "..............",
    ], silver)


def save_icon(src: Image.Image, box, name: str, badge: bool = False, silver: bool = False) -> None:
    icon = key_navy(src.crop(box))
    if badge:
        icon = drop_badge(icon)
    icon = trim(icon, 1)
    if silver:
        icon = to_silver(icon)
    icon.save(DRAW / f"{name}.png")


def parquet_tile(src: Image.Image) -> None:
    sample = src.crop((28, 168, 220, 340))
    colors = sample.resize((1, 8), Image.BOX).getdata()
    dark = (92, 52, 24, 255)
    mid = (148, 86, 36, 255)
    light = (186, 122, 58, 255)
    seam = (74, 42, 18, 255)
    tile = Image.new("RGBA", (96, 64), mid)
    px = tile.load()
    for y in range(64):
        for x in range(96):
            plank = (x // 16 + (0 if y < 32 else 1)) % 3
            base = (dark, mid, light)[plank]
            shade = -10 if (y % 8) in (0, 1) else 8 if (y % 8) == 4 else 0
            if x % 16 == 0:
                px[x, y] = seam
            else:
                px[x, y] = tuple(max(0, min(255, c + shade)) if i < 3 else 255 for i, c in enumerate(base))
    tile.save(DRAW / "bg_parquet.png")
    del colors


def ball_sprite(src: Image.Image) -> None:
    size = 48
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    px = img.load()
    cx = cy = (size - 1) / 2
    radius = 22
    for y in range(size):
        for x in range(size):
            dx = x - cx
            dy = y - cy
            if dx * dx + dy * dy > radius * radius:
                continue
            seam = abs(dx) < 1.2 or abs(dy) < 1.2 or abs(abs(dx) - abs(dy) * 0.15 - 10) < 1.1
            if seam:
                px[x, y] = (28, 16, 8, 255)
            elif dx < -6 and dy < -6:
                px[x, y] = (255, 168, 64, 255)
            else:
                px[x, y] = (232, 102, 28, 255)
    img.save(DRAW / "ball_pixel.png")
    del src


def paste_nearest(canvas: Image.Image, sprite: Image.Image, xy: tuple[int, int], scale: int) -> None:
    scaled = sprite.resize((sprite.width * scale, sprite.height * scale), Image.NEAREST)
    canvas.paste(scaled, xy, scaled)


def preview(src: Image.Image) -> None:
    game = src.crop((16, 74, 704, 1236)).convert("RGB")
    font = ImageFont.truetype(str(FONT), 18) if FONT.exists() else ImageFont.load_default()
    small = ImageFont.truetype(str(FONT), 11) if FONT.exists() else font
    canvas = Image.new("RGBA", (game.width, game.height), (20, 16, 12, 255))
    tile = Image.open(DRAW / "bg_parquet.png").convert("RGBA")
    scaled_tile = tile.resize((tile.width * 3, tile.height * 3), Image.NEAREST)
    for y in range(0, canvas.height, scaled_tile.height):
        for x in range(0, canvas.width, scaled_tile.width):
            canvas.paste(scaled_tile, (x, y))
    draw = ImageDraw.Draw(canvas)
    draw.line((canvas.width // 2, 56, canvas.width // 2, canvas.height - 70), fill=(244, 231, 200), width=4)
    draw.ellipse((canvas.width // 2 - 150, 250, canvas.width // 2 + 150, 550), outline=(244, 231, 200), width=4)
    draw.rectangle((0, 0, canvas.width, 58), fill=(14, 26, 51))
    icons = [
        ("ic_status_coin", "€ 18.450", None),
        ("ic_nav_liga", "Liga del Patio", "3º"),
        ("ic_status_calendar", "Temp.", "1 · J7"),
        ("ic_status_heart", "Afición", "62"),
        ("ic_status_star", "Rep", "14"),
    ]
    x = 8
    for name, title, detail in icons:
        sprite = Image.open(DRAW / f"{name}.png").convert("RGBA")
        paste_nearest(canvas, sprite, (x, 8), 2)
        draw.text((x + sprite.width * 2 + 4, 10), title, fill=(255, 243, 222), font=small)
        if detail:
            draw.text((x + sprite.width * 2 + 4, 28), detail, fill=(255, 243, 222), font=small)
        x += 128
    paste_nearest(canvas, Image.open(DRAW / "ic_status_mail.png").convert("RGBA"), (canvas.width - 48, 8), 3)
    draw.ellipse((canvas.width - 22, 4, canvas.width - 4, 22), fill=(226, 59, 47))
    draw.text((canvas.width - 18, 6), "3", fill=(255, 255, 255), font=small)
    ball = Image.open(DRAW / "ball_pixel.png").convert("RGBA")
    paste_nearest(canvas, ball, ((canvas.width - ball.width * 4) // 2, 250), 4)
    draw.text((canvas.width // 2 - 36, 210), "+18 €", fill=(255, 196, 64), font=font)
    draw.rounded_rectangle((24, 470, canvas.width - 24, 700), radius=10, fill=(196, 137, 79))
    draw.rounded_rectangle((30, 476, canvas.width - 30, 694), radius=8, fill=(18, 36, 63))
    draw.text((canvas.width // 2 - 54, 488), "Quinteto", fill=(255, 243, 222), font=font)
    for index, number in enumerate(("7", "23", "11", "4", "15")):
        left = 48 + index * 124
        draw.rounded_rectangle((left, 530, left + 100, 650), radius=4, fill=(230, 210, 162))
        draw.rectangle((left + 4, 610, left + 96, 646), fill=(224, 112, 32))
        draw.text((left + 36, 618), number, fill=(255, 246, 228), font=small)
    draw.rounded_rectangle((24, 712, canvas.width - 24, 840), radius=10, fill=(214, 176, 120))
    draw.rectangle((30, 718, canvas.width - 30, 760), fill=(18, 36, 63))
    draw.text((160, 728), "Próximo partido:", fill=(255, 243, 222), font=font)
    draw.text((150, 776), "vs    Rayo Norte", fill=(26, 18, 8), font=font)
    draw.rounded_rectangle((40, 860, canvas.width - 40, 930), radius=12, fill=(224, 112, 32))
    draw.text((150, 882), "JUGAR JORNADA", fill=(255, 246, 228), font=font)
    draw.rectangle((0, canvas.height - 72, canvas.width, canvas.height), fill=(14, 26, 51))
    nav = [
        ("ic_nav_inicio", "Inicio", (255, 138, 31)),
        ("ic_nav_plantilla", "Plantilla", (255, 243, 222)),
        ("ic_nav_liga", "Liga", (255, 243, 222)),
        ("ic_nav_mercado", "Mercado", (255, 243, 222)),
        ("ic_nav_instalaciones", "Instal.", (255, 243, 222)),
        ("ic_nav_entrenador", "Entr.", (255, 243, 222)),
    ]
    step = canvas.width // 6
    for index, (name, label, color) in enumerate(nav):
        sprite = Image.open(DRAW / f"{name}.png").convert("RGBA")
        paste_nearest(canvas, sprite, (index * step + 18, canvas.height - 66), 2)
        draw.text((index * step + 8, canvas.height - 22), label, fill=color, font=small)
    side = Image.new("RGB", (game.width * 2 + 16, game.height), (12, 12, 12))
    side.paste(game, (0, 0))
    side.paste(canvas.convert("RGB"), (game.width + 16, 0))
    out = Path("/opt/cursor/artifacts")
    out.mkdir(parents=True, exist_ok=True)
    side.save(out / "inicio-vs-mockup.png")
    side.resize((side.width // 2, side.height // 2), Image.BOX).save(DOCS / "inicio-vs-mockup.png")


def main() -> None:
    DOCS.mkdir(parents=True, exist_ok=True)
    DRAW.mkdir(parents=True, exist_ok=True)
    shutil.copy(SRC, DOCS / "mockup-inicio.jpg")
    src = Image.open(SRC).convert("RGBA")
    redraw_icons()
    parquet_tile(src)
    ball_sprite(src)
    preview(src)
    print("assets ok")


if __name__ == "__main__":
    main()
