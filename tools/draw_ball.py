#!/usr/bin/env python3
"""Balón de pixel con costuras curvas, sombra y brillo."""

from pathlib import Path
import math

from PIL import Image

size = 72
img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
px = img.load()
cx = cy = (size - 1) / 2
radius = 32


def seam_at(x: float, y: float) -> bool:
    dx = x - cx
    dy = y - cy
    if abs(dx - 7 * math.sin(dy / radius * math.pi)) < 1.15:
        return True
    if abs(dy - 5 * math.sin(dx / radius * math.pi)) < 1.15:
        return True
    left = (dx + 14) ** 2 / 18**2 + (dy ** 2) / 26**2
    right = (dx - 14) ** 2 / 18**2 + (dy ** 2) / 26**2
    if abs(left - 1) < 0.08 or abs(right - 1) < 0.08:
        return True
    return False


for y in range(size):
    for x in range(size):
        dx = x - cx
        dy = y - cy
        dist = math.hypot(dx, dy)
        if dist > radius:
            continue
        if seam_at(x, y):
            px[x, y] = (42, 22, 10, 255)
            continue
        light = (-dx * 0.55 - dy * 0.85) / radius
        if dx < -8 and dy < -10:
            color = (255, 186, 92, 255)
        elif light > 0.35:
            color = (242, 132, 48, 255)
        elif light > 0:
            color = (214, 102, 32, 255)
        else:
            color = (176, 72, 22, 255)
        px[x, y] = color

out = Path("/workspace/app/src/main/res/drawable-nodpi/ball_pixel.png")
img.save(out)
print(out, img.size)
