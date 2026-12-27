package es.patio.basket.pixel

private data class Skin(val base: Int, val shadow: Int, val highlight: Int, val blush: Int)

private val skins = listOf(
    Skin(argb(255, 224, 196), argb(224, 176, 146), argb(255, 240, 222), argb(232, 150, 132)),
    Skin(argb(241, 196, 154), argb(206, 150, 112), argb(255, 220, 186), argb(214, 128, 104)),
    Skin(argb(214, 158, 112), argb(176, 116, 78), argb(232, 184, 140), argb(188, 104, 82)),
    Skin(argb(176, 118, 82), argb(138, 84, 56), argb(198, 142, 104), argb(156, 86, 68)),
    Skin(argb(138, 88, 60), argb(102, 60, 40), argb(164, 110, 78), argb(128, 70, 54)),
    Skin(argb(104, 66, 46), argb(74, 44, 30), argb(132, 88, 62), argb(112, 62, 48)),
    Skin(argb(78, 50, 36), argb(52, 32, 22), argb(104, 70, 50), argb(92, 52, 40)),
    Skin(argb(232, 186, 150), argb(196, 140, 108), argb(248, 214, 184), argb(220, 140, 120)),
)

private val hairColors = intArrayOf(
    argb(28, 22, 20),
    argb(62, 40, 28),
    argb(112, 72, 40),
    argb(168, 122, 64),
    argb(196, 96, 48),
    argb(92, 92, 98),
    argb(214, 190, 104),
    argb(48, 32, 72),
    argb(168, 48, 42),
    argb(36, 64, 92),
)

private const val OUTLINE = 0xFF0B1220.toInt()
private const val NUMBER = 0xFFF6E7C8.toInt()
private const val EYE = 0xFF1A120C.toInt()
private val EYE_WHITE = argb(255, 248, 244, 230)

fun jerseyNumber(playerId: String): Int = pixelSeed("dorsal:$playerId").positiveMod(99) + 1

fun playerPortrait(playerId: String, team: TeamColors): PixelGrid {
    val rng = PixelRng(pixelSeed(playerId))
    val skin = skins[rng.next(skins.size)]
    val hair = hairColors[rng.next(hairColors.size)]
    val hairStyle = rng.next(12)
    val facialHair = rng.next(6)
    val headband = rng.next(4)
    val eyeStyle = rng.next(3)
    val mouth = rng.next(4)
    val brow = rng.next(3)
    val number = jerseyNumber(playerId)
    val canvas = PixelCanvas(48, 48)
    paintBackHair(canvas, hairStyle, hair)
    paintHead(canvas, skin)
    paintEars(canvas, skin)
    paintFrontHair(canvas, hairStyle, hair)
    paintHeadband(canvas, headband, team.trim)
    paintBeard(canvas, facialHair, shade(hair, -10))
    paintFace(canvas, skin, hair, eyeStyle, mouth, brow)
    paintJersey(canvas, team, skin)
    paintNumber(canvas, number)
    canvas.outline(OUTLINE)
    return canvas.toGrid()
}

private fun paintBackHair(canvas: PixelCanvas, style: Int, hair: Int) {
    when (style) {
        4, 8 -> fillEllipse(canvas, 23.5, 14.0, 13.5, 12.5, hair)
        6, 10 -> {
            canvas.fill(10, 12, 5, 24, hair)
            canvas.fill(33, 12, 5, 24, hair)
        }
        11 -> fillEllipse(canvas, 23.5, 12.0, 14.0, 8.0, hair)
        else -> Unit
    }
}

private fun paintHead(canvas: PixelCanvas, skin: Skin) {
    for (y in 4..28) {
        for (x in 12..35) {
            if (!inEllipse(x, y, 23.5, 15.5, 10.2, 11.0)) continue
            val tone = when {
                x < 18 -> skin.shadow
                x > 29 && y < 14 -> skin.highlight
                y > 22 -> skin.shadow
                else -> skin.base
            }
            canvas.plot(x, y, tone)
        }
    }
    canvas.fill(21, 26, 6, 5, skin.shadow)
    canvas.plot(17, 20, skin.blush)
    canvas.plot(30, 20, skin.blush)
}

private fun paintEars(canvas: PixelCanvas, skin: Skin) {
    canvas.fill(10, 15, 3, 5, skin.shadow)
    canvas.fill(35, 15, 3, 5, skin.base)
    canvas.plot(11, 17, skin.base)
    canvas.plot(36, 17, skin.highlight)
}

private fun paintFrontHair(canvas: PixelCanvas, style: Int, hair: Int) {
    val shine = shade(hair, 36)
    when (style) {
        0 -> {
            canvas.plot(28, 8, shine)
            canvas.plot(29, 9, hair)
        }
        1 -> coverHead(canvas, hair) { _, y -> y <= 9 }
        2 -> {
            coverHead(canvas, hair) { _, y -> y <= 10 }
            coverHead(canvas, hair) { x, y -> y in 11..18 && (x <= 15 || x >= 32) }
        }
        3 -> {
            coverHead(canvas, hair) { _, y -> y <= 10 }
            coverHead(canvas, hair) { x, y -> y in 10..16 && x <= 18 }
            canvas.plot(16, 17, hair)
        }
        4 -> coverHead(canvas, hair) { _, y -> y <= 9 }
        5 -> {
            canvas.fill(21, 1, 6, 10, hair)
            canvas.fill(19, 3, 10, 3, hair)
            canvas.plot(23, 0, hair)
            canvas.plot(24, 0, shine)
        }
        6 -> coverHead(canvas, hair) { _, y -> y <= 10 }
        7 -> {
            coverHead(canvas, hair) { _, y -> y <= 10 }
            intArrayOf(15, 18, 21, 24, 27, 30).forEach { x ->
                canvas.plot(x, 5, hair)
                canvas.plot(x, 4, shine)
            }
        }
        8 -> {
            coverHead(canvas, hair) { _, y -> y <= 9 }
            canvas.fill(14, 10, 3, 8, hair)
        }
        9 -> {
            coverHead(canvas, hair) { _, y -> y <= 8 }
            canvas.fill(20, 6, 8, 2, shine)
        }
        10 -> {
            coverHead(canvas, hair) { _, y -> y <= 10 }
            canvas.fill(12, 16, 4, 10, hair)
            canvas.fill(32, 16, 4, 10, hair)
        }
        else -> {
            coverHead(canvas, hair) { _, y -> y <= 11 }
            canvas.fill(18, 8, 12, 2, shine)
        }
    }
}

private fun coverHead(canvas: PixelCanvas, color: Int, include: (x: Int, y: Int) -> Boolean) {
    for (y in 3..26) {
        for (x in 11..36) {
            if (canvas.at(x, y) == 0) continue
            if (include(x, y)) canvas.plot(x, y, color)
        }
    }
}

private fun paintHeadband(canvas: PixelCanvas, style: Int, trim: Int) {
    if (style == 0) return
    val rows = if (style == 2) intArrayOf(11, 12) else intArrayOf(12)
    for (y in rows) {
        for (x in 14..33) {
            if (canvas.at(x, y) != 0) canvas.plot(x, y, trim)
        }
    }
    if (style == 3) {
        canvas.plot(35, 12, trim)
        canvas.plot(36, 13, trim)
        canvas.plot(35, 13, shade(trim, -30))
    }
}

private fun paintBeard(canvas: PixelCanvas, style: Int, color: Int) {
    when (style) {
        0 -> Unit
        1 -> {
            for (y in 21..25) {
                for (x in 18..29) {
                    if ((x + y) % 2 == 0 && canvas.at(x, y) != 0) canvas.plot(x, y, color)
                }
            }
        }
        2 -> canvas.fill(20, 21, 8, 1, color)
        3 -> {
            canvas.fill(20, 21, 8, 1, color)
            canvas.fill(21, 24, 6, 3, color)
        }
        4 -> {
            canvas.fill(19, 22, 2, 3, color)
            canvas.fill(27, 22, 2, 3, color)
        }
        else -> {
            for (y in 20..26) {
                for (x in 16..31) {
                    if (canvas.at(x, y) != 0 && !(y == 23 && x in 21..26)) canvas.plot(x, y, color)
                }
            }
        }
    }
}

private fun paintFace(canvas: PixelCanvas, skin: Skin, hair: Int, eyeStyle: Int, mouth: Int, browStyle: Int) {
    val brow = shade(hair, -8)
    val browY = if (browStyle == 0) 13 else 12
    canvas.fill(16, browY, 5, 1, brow)
    canvas.fill(27, browY, 5, 1, brow)
    if (browStyle == 2) {
        canvas.plot(16, browY + 1, brow)
        canvas.plot(31, browY + 1, brow)
    }
    val pupilShift = eyeStyle
    canvas.fill(16, 16, 5, 3, EYE_WHITE)
    canvas.fill(27, 16, 5, 3, EYE_WHITE)
    canvas.fill(18 + pupilShift.coerceAtMost(1), 16, 2, 3, EYE)
    canvas.fill(29 + pupilShift.coerceAtMost(1), 16, 2, 3, EYE)
    canvas.plot(16, 16, argb(255, 255, 255, 255))
    canvas.plot(27, 16, argb(255, 255, 255, 255))
    canvas.plot(23, 19, skin.shadow)
    canvas.plot(24, 20, skin.shadow)
    canvas.plot(23, 20, skin.highlight)
    when (mouth) {
        0 -> {
            canvas.plot(20, 23, EYE)
            canvas.fill(21, 24, 6, 1, EYE)
            canvas.plot(27, 23, EYE)
        }
        1 -> canvas.fill(21, 23, 6, 1, EYE)
        2 -> {
            canvas.fill(21, 23, 6, 2, EYE)
            canvas.fill(22, 23, 4, 1, skin.highlight)
        }
        else -> {
            canvas.fill(22, 23, 4, 1, EYE)
            canvas.plot(21, 24, skin.shadow)
            canvas.plot(26, 24, skin.shadow)
        }
    }
}

private fun paintJersey(canvas: PixelCanvas, team: TeamColors, skin: Skin) {
    canvas.fill(6, 30, 8, 8, team.trim)
    canvas.fill(34, 30, 8, 8, team.trim)
    for (y in 30..46) {
        val inset = if (y >= 44) y - 43 else 0
        canvas.fill(9 + inset, y, 30 - inset * 2, 1, team.jersey)
        canvas.plot(10 + inset, y, shade(team.jersey, -24))
        canvas.plot(36 - inset, y, shade(team.jersey, 18))
    }
    canvas.fill(12, 30, 2, 16, team.trim)
    canvas.fill(34, 30, 2, 16, team.trim)
    canvas.plot(23, 30, skin.base)
    canvas.plot(24, 30, skin.base)
    canvas.plot(22, 31, skin.shadow)
    canvas.plot(25, 31, skin.shadow)
    canvas.fill(22, 32, 4, 1, shade(team.jersey, -32))
}

private fun paintNumber(canvas: PixelCanvas, number: Int) {
    val shadow = shade(NUMBER, -50)
    if (number >= 10) {
        stampDigit(canvas, number / 10, 18, 36, shadow)
        stampDigit(canvas, number / 10, 17, 35, NUMBER)
        stampDigit(canvas, number % 10, 26, 36, shadow)
        stampDigit(canvas, number % 10, 25, 35, NUMBER)
    } else {
        stampDigit(canvas, number, 23, 36, shadow)
        stampDigit(canvas, number, 22, 35, NUMBER)
    }
}

private fun stampDigit(canvas: PixelCanvas, digit: Int, x: Int, y: Int, color: Int) {
    canvas.glyph(digitGlyphs[digit], x, y, color)
    canvas.glyph(digitGlyphs[digit], x + 3, y, color)
}

private fun inEllipse(x: Int, y: Int, cx: Double, cy: Double, rx: Double, ry: Double): Boolean {
    val dx = (x + 0.5 - cx) / rx
    val dy = (y + 0.5 - cy) / ry
    return dx * dx + dy * dy <= 1.0
}

private fun fillEllipse(canvas: PixelCanvas, cx: Double, cy: Double, rx: Double, ry: Double, color: Int) {
    val top = (cy - ry).toInt() - 1
    val bottom = (cy + ry).toInt() + 1
    val left = (cx - rx).toInt() - 1
    val right = (cx + rx).toInt() + 1
    for (y in top..bottom) {
        for (x in left..right) {
            if (inEllipse(x, y, cx, cy, rx, ry)) canvas.plot(x, y, color)
        }
    }
}
