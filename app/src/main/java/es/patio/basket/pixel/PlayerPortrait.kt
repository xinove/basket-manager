package es.patio.basket.pixel

private data class Skin(val base: Int, val shadow: Int, val highlight: Int)

private val skins = listOf(
    Skin(argb(244, 214, 184), argb(214, 170, 136), argb(255, 232, 210)),
    Skin(argb(224, 176, 138), argb(186, 132, 96), argb(240, 198, 164)),
    Skin(argb(196, 140, 98), argb(156, 100, 66), argb(214, 162, 120)),
    Skin(argb(160, 104, 72), argb(122, 74, 48), argb(184, 128, 92)),
    Skin(argb(124, 78, 52), argb(90, 52, 34), argb(150, 98, 68)),
    Skin(argb(86, 54, 38), argb(58, 34, 24), argb(112, 74, 52)),
)

private val hairColors = intArrayOf(
    argb(28, 22, 20),
    argb(62, 40, 28),
    argb(112, 72, 40),
    argb(168, 122, 64),
    argb(186, 92, 48),
    argb(92, 92, 98),
    argb(210, 186, 96),
    argb(48, 32, 72),
)

private const val OUTLINE = 0xFF0B1220.toInt()
private const val NUMBER = 0xFFF6E7C8.toInt()
private const val EYE = 0xFF1A120C.toInt()
private val EYE_WHITE = argb(255, 248, 244, 230)

fun jerseyNumber(playerId: String): Int {
    val rng = PixelRng(pixelSeed(playerId))
    rng.next(6)
    rng.next(8)
    rng.next(8)
    rng.next(5)
    rng.next(4)
    rng.next(2)
    rng.next(3)
    return rng.next(99) + 1
}

fun playerPortrait(playerId: String, team: TeamColors): PixelGrid {
    val rng = PixelRng(pixelSeed(playerId))
    val skin = skins[rng.next(skins.size)]
    val hair = hairColors[rng.next(hairColors.size)]
    val hairStyle = rng.next(8)
    val facialHair = rng.next(5)
    val headband = rng.next(4)
    val eyeStyle = rng.next(2)
    val mouth = rng.next(3)
    val number = rng.next(99) + 1
    val canvas = PixelCanvas(32, 32)
    paintBackHair(canvas, hairStyle, hair)
    paintHead(canvas, skin)
    paintFrontHair(canvas, hairStyle, hair)
    paintHeadband(canvas, headband, team.trim)
    paintBeard(canvas, facialHair, shade(hair, -12))
    paintFace(canvas, skin, hair, eyeStyle, mouth)
    paintJersey(canvas, team, skin.base)
    paintNumber(canvas, number)
    canvas.outline(OUTLINE)
    return canvas.toGrid()
}

private fun paintBackHair(canvas: PixelCanvas, style: Int, hair: Int) {
    when (style) {
        4 -> fillEllipse(canvas, 15.5, 9.0, 9.2, 8.6, hair)
        6 -> {
            canvas.fill(7, 8, 3, 16, hair)
            canvas.fill(22, 8, 3, 16, hair)
        }
        else -> Unit
    }
}

private fun paintHead(canvas: PixelCanvas, skin: Skin) {
    for (y in 2..17) {
        for (x in 8..23) {
            if (!inEllipse(x, y, 15.5, 9.2, 6.4, 7.1)) continue
            val tone = when {
                x < 13 -> skin.shadow
                x > 19 && y < 8 -> skin.highlight
                else -> skin.base
            }
            canvas.plot(x, y, tone)
        }
    }
    canvas.fill(7, 9, 2, 3, skin.shadow)
    canvas.fill(23, 9, 2, 3, skin.base)
    canvas.fill(14, 16, 4, 3, skin.shadow)
}

private fun paintFrontHair(canvas: PixelCanvas, style: Int, hair: Int) {
    when (style) {
        0 -> {
            canvas.plot(18, 5, shade(hair, 80))
            canvas.plot(19, 6, shade(hair, 40))
        }
        1 -> coverHead(canvas, hair) { _, y -> y <= 5 }
        2 -> {
            coverHead(canvas, hair) { _, y -> y <= 6 }
            coverHead(canvas, hair) { x, y -> y in 7..12 && (x <= 10 || x >= 21) }
        }
        3 -> {
            coverHead(canvas, hair) { _, y -> y <= 6 }
            coverHead(canvas, hair) { x, y -> y in 6..10 && x <= 12 }
            canvas.plot(11, 11, hair)
            canvas.plot(10, 10, hair)
        }
        4 -> coverHead(canvas, hair) { _, y -> y <= 5 }
        5 -> {
            canvas.fill(14, 1, 4, 7, hair)
            canvas.fill(13, 2, 6, 2, hair)
            canvas.plot(15, 0, hair)
            canvas.plot(16, 0, hair)
        }
        6 -> coverHead(canvas, hair) { _, y -> y <= 6 }
        else -> {
            coverHead(canvas, hair) { _, y -> y <= 6 }
            val bumps = intArrayOf(10, 12, 14, 16, 18, 20)
            for (x in bumps) {
                canvas.plot(x, 3, hair)
                canvas.plot(x, 2, hair)
            }
        }
    }
}

private fun coverHead(canvas: PixelCanvas, color: Int, include: (x: Int, y: Int) -> Boolean) {
    for (y in 2..16) {
        for (x in 8..23) {
            if (canvas.at(x, y) == 0) continue
            if (include(x, y)) canvas.plot(x, y, color)
        }
    }
}

private fun paintHeadband(canvas: PixelCanvas, style: Int, trim: Int) {
    if (style == 0) return
    val rows = if (style == 2) intArrayOf(6, 7) else intArrayOf(7)
    for (y in rows) {
        for (x in 9..22) {
            if (canvas.at(x, y) != 0) canvas.plot(x, y, trim)
        }
    }
    if (style == 3) {
        canvas.plot(23, 7, trim)
        canvas.plot(24, 8, trim)
        canvas.plot(23, 8, shade(trim, -30))
    }
}

private fun paintBeard(canvas: PixelCanvas, style: Int, color: Int) {
    when (style) {
        0 -> Unit
        1 -> {
            for (y in 13..16) {
                for (x in 12..19) {
                    if (((x + y) % 2 == 0) && canvas.at(x, y) != 0) canvas.plot(x, y, color)
                }
            }
        }
        2 -> canvas.fill(13, 13, 6, 1, color)
        3 -> {
            canvas.fill(13, 13, 6, 1, color)
            canvas.fill(14, 15, 4, 2, color)
        }
        else -> {
            for (y in 13..16) {
                for (x in 11..20) {
                    if (canvas.at(x, y) != 0 && !(y == 14 && x in 14..17)) {
                        canvas.plot(x, y, color)
                    }
                }
            }
        }
    }
}

private fun paintFace(canvas: PixelCanvas, skin: Skin, hair: Int, eyeStyle: Int, mouth: Int) {
    val brow = shade(hair, -8)
    canvas.fill(11, 8, 3, 1, brow)
    canvas.fill(18, 8, 3, 1, brow)
    val pupilShift = if (eyeStyle == 0) 0 else 1
    canvas.fill(11, 10, 3, 2, EYE_WHITE)
    canvas.fill(18, 10, 3, 2, EYE_WHITE)
    canvas.plot(12 + pupilShift, 10, EYE)
    canvas.plot(12 + pupilShift, 11, EYE)
    canvas.plot(19 + pupilShift, 10, EYE)
    canvas.plot(19 + pupilShift, 11, EYE)
    canvas.plot(11, 10, argb(255, 255, 255, 255))
    canvas.plot(18, 10, argb(255, 255, 255, 255))
    canvas.plot(15, 12, skin.shadow)
    canvas.plot(16, 12, skin.shadow)
    when (mouth) {
        0 -> {
            canvas.plot(13, 14, EYE)
            canvas.fill(14, 15, 4, 1, EYE)
            canvas.plot(18, 14, EYE)
        }
        1 -> canvas.fill(14, 14, 4, 1, EYE)
        else -> {
            canvas.fill(14, 14, 4, 2, EYE)
            canvas.fill(15, 14, 2, 1, skin.highlight)
        }
    }
}

private fun paintJersey(canvas: PixelCanvas, team: TeamColors, neck: Int) {
    canvas.fill(4, 19, 5, 5, team.trim)
    canvas.fill(23, 19, 5, 5, team.trim)
    for (y in 19..30) {
        val inset = if (y >= 29) y - 28 else 0
        canvas.fill(6 + inset, y, 20 - inset * 2, 1, team.jersey)
    }
    canvas.fill(8, 19, 1, 12, team.trim)
    canvas.fill(23, 19, 1, 12, team.trim)
    canvas.plot(15, 19, neck)
    canvas.plot(16, 19, neck)
    canvas.plot(14, 20, neck)
    canvas.plot(17, 20, neck)
    canvas.plot(15, 20, shade(team.jersey, -28))
    canvas.plot(16, 20, shade(team.jersey, -28))
}

private fun paintNumber(canvas: PixelCanvas, number: Int) {
    val shadow = shade(NUMBER, -50)
    if (number >= 10) {
        stampDigit(canvas, number / 10, 12, 22, shadow)
        stampDigit(canvas, number / 10, 11, 21, NUMBER)
        stampDigit(canvas, number % 10, 17, 22, shadow)
        stampDigit(canvas, number % 10, 16, 21, NUMBER)
    } else {
        stampDigit(canvas, number, 15, 22, shadow)
        stampDigit(canvas, number, 14, 21, NUMBER)
    }
}

private fun stampDigit(canvas: PixelCanvas, digit: Int, x: Int, y: Int, color: Int) {
    canvas.glyph(digitGlyphs[digit], x, y, color)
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
