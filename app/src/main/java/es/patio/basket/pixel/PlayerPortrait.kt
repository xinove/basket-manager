package es.patio.basket.pixel

private data class Skin(val base: Int, val shadow: Int, val highlight: Int, val blush: Int)

private val skins = listOf(
    Skin(argb(255, 224, 198), argb(226, 178, 148), argb(255, 242, 226), argb(232, 148, 130)),
    Skin(argb(242, 198, 156), argb(208, 152, 114), argb(255, 222, 188), argb(214, 126, 102)),
    Skin(argb(216, 160, 114), argb(176, 116, 78), argb(234, 186, 142), argb(188, 102, 80)),
    Skin(argb(178, 120, 84), argb(138, 84, 56), argb(200, 144, 106), argb(156, 84, 66)),
    Skin(argb(140, 90, 62), argb(102, 60, 40), argb(166, 112, 80), argb(128, 68, 52)),
    Skin(argb(106, 68, 48), argb(74, 44, 30), argb(134, 90, 64), argb(112, 60, 46)),
    Skin(argb(80, 52, 38), argb(52, 32, 22), argb(106, 72, 52), argb(92, 50, 38)),
    Skin(argb(234, 188, 152), argb(198, 142, 110), argb(250, 216, 186), argb(220, 138, 118)),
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

private val eyeColors = intArrayOf(
    argb(62, 42, 28),
    argb(48, 78, 52),
    argb(52, 78, 120),
    argb(90, 62, 36),
)

private const val OUTLINE = 0xFF0B1220.toInt()
private const val NUMBER = 0xFFF6E7C8.toInt()
private val EYE_WHITE = argb(255, 250, 244)

fun jerseyNumber(playerId: String): Int = pixelSeed("dorsal:$playerId").positiveMod(99) + 1

fun playerPortrait(playerId: String, team: TeamColors): PixelGrid {
    val rng = PixelRng(pixelSeed(playerId))
    val skin = skins[rng.next(skins.size)]
    val hair = hairColors[rng.next(hairColors.size)]
    val hairStyle = rng.next(12)
    val facialHair = rng.next(6)
    val headband = rng.next(4)
    val eye = eyeColors[rng.next(eyeColors.size)]
    val mouth = rng.next(4)
    val brow = rng.next(3)
    val number = jerseyNumber(playerId)
    val canvas = PixelCanvas(64, 64)
    paintBackHair(canvas, hairStyle, hair)
    paintHead(canvas, skin)
    paintEars(canvas, skin)
    paintFrontHair(canvas, hairStyle, hair)
    paintHeadband(canvas, headband, team.trim)
    paintBeard(canvas, facialHair, shade(hair, -8))
    paintFace(canvas, skin, hair, eye, mouth, brow)
    paintJersey(canvas, team, skin)
    paintNumber(canvas, number, team.ink)
    canvas.outline(OUTLINE)
    return canvas.toGrid()
}

private fun paintBackHair(canvas: PixelCanvas, style: Int, hair: Int) {
    when (style) {
        4, 8 -> fillEllipse(canvas, 31.5, 18.0, 18.0, 16.5, hair)
        6, 10 -> {
            canvas.fill(13, 16, 7, 32, hair)
            canvas.fill(44, 16, 7, 32, hair)
        }
        11 -> fillEllipse(canvas, 31.5, 16.0, 19.0, 11.0, hair)
        else -> Unit
    }
}

private fun paintHead(canvas: PixelCanvas, skin: Skin) {
    for (y in 6..38) {
        for (x in 16..47) {
            if (!inEllipse(x, y, 31.5, 21.0, 13.6, 14.4)) continue
            val tone = when {
                x < 24 -> skin.shadow
                x > 39 && y < 18 -> skin.highlight
                y > 30 -> skin.shadow
                else -> skin.base
            }
            canvas.plot(x, y, tone)
        }
    }
    canvas.fill(28, 36, 8, 6, skin.shadow)
    canvas.fill(27, 40, 10, 3, skin.base)
    canvas.plot(22, 27, skin.blush)
    canvas.plot(23, 28, skin.blush)
    canvas.plot(40, 27, skin.blush)
    canvas.plot(41, 28, skin.blush)
}

private fun paintEars(canvas: PixelCanvas, skin: Skin) {
    canvas.fill(13, 20, 4, 7, skin.shadow)
    canvas.fill(47, 20, 4, 7, skin.base)
    canvas.fill(14, 22, 2, 3, skin.base)
    canvas.fill(48, 22, 2, 3, skin.highlight)
}

private fun paintFrontHair(canvas: PixelCanvas, style: Int, hair: Int) {
    val shine = shade(hair, 42)
    when (style) {
        0 -> {
            canvas.fill(36, 10, 3, 2, shine)
            canvas.plot(38, 12, hair)
        }
        1 -> coverHead(canvas, hair) { _, y -> y <= 13 }
        2 -> {
            coverHead(canvas, hair) { _, y -> y <= 14 }
            coverHead(canvas, hair) { x, y -> y in 15..24 && (x <= 20 || x >= 43) }
        }
        3 -> {
            coverHead(canvas, hair) { _, y -> y <= 14 }
            coverHead(canvas, hair) { x, y -> y in 14..22 && x <= 24 }
            canvas.fill(20, 22, 3, 3, hair)
        }
        4 -> coverHead(canvas, hair) { _, y -> y <= 13 }
        5 -> {
            canvas.fill(28, 1, 8, 14, hair)
            canvas.fill(26, 3, 12, 4, hair)
            canvas.fill(30, 0, 4, 2, shine)
        }
        6 -> coverHead(canvas, hair) { _, y -> y <= 14 }
        7 -> {
            coverHead(canvas, hair) { _, y -> y <= 14 }
            intArrayOf(20, 24, 28, 32, 36, 40).forEach { x ->
                canvas.fill(x, 6, 2, 4, hair)
                canvas.plot(x, 5, shine)
            }
        }
        8 -> {
            coverHead(canvas, hair) { _, y -> y <= 13 }
            canvas.fill(18, 14, 4, 12, hair)
        }
        9 -> {
            coverHead(canvas, hair) { _, y -> y <= 12 }
            canvas.fill(26, 9, 12, 2, shine)
        }
        10 -> {
            coverHead(canvas, hair) { _, y -> y <= 14 }
            canvas.fill(15, 20, 5, 16, hair)
            canvas.fill(44, 20, 5, 16, hair)
        }
        else -> {
            coverHead(canvas, hair) { _, y -> y <= 15 }
            canvas.fill(24, 11, 16, 2, shine)
        }
    }
}

private fun coverHead(canvas: PixelCanvas, color: Int, include: (x: Int, y: Int) -> Boolean) {
    for (y in 4..34) {
        for (x in 14..49) {
            if (canvas.at(x, y) == 0) continue
            if (include(x, y)) canvas.plot(x, y, color)
        }
    }
}

private fun paintHeadband(canvas: PixelCanvas, style: Int, trim: Int) {
    if (style == 0) return
    val rows = if (style == 2) intArrayOf(15, 16, 17) else intArrayOf(16, 17)
    for (y in rows) {
        for (x in 18..45) {
            if (canvas.at(x, y) != 0) canvas.plot(x, y, trim)
        }
    }
    if (style == 3) {
        canvas.fill(46, 16, 3, 2, trim)
        canvas.plot(48, 18, shade(trim, -28))
    }
}

private fun paintBeard(canvas: PixelCanvas, style: Int, color: Int) {
    when (style) {
        0 -> Unit
        1 -> {
            for (y in 29..34) {
                for (x in 24..39) {
                    if ((x + y) % 2 == 0 && canvas.at(x, y) != 0) canvas.plot(x, y, color)
                }
            }
        }
        2 -> canvas.fill(26, 29, 12, 2, color)
        3 -> {
            canvas.fill(26, 29, 12, 2, color)
            canvas.fill(28, 33, 8, 4, color)
        }
        4 -> {
            canvas.fill(25, 30, 3, 4, color)
            canvas.fill(36, 30, 3, 4, color)
        }
        else -> {
            for (y in 28..36) {
                for (x in 22..41) {
                    if (canvas.at(x, y) != 0 && !(y in 31..33 && x in 28..35)) canvas.plot(x, y, color)
                }
            }
        }
    }
}

private fun paintFace(canvas: PixelCanvas, skin: Skin, hair: Int, eye: Int, mouth: Int, browStyle: Int) {
    val brow = shade(hair, -6)
    val browY = if (browStyle == 0) 18 else 17
    canvas.fill(21, browY, 7, 2, brow)
    canvas.fill(36, browY, 7, 2, brow)
    if (browStyle == 2) {
        canvas.plot(21, browY + 2, brow)
        canvas.plot(42, browY + 2, brow)
    }
    canvas.fill(20, 21, 8, 5, EYE_WHITE)
    canvas.fill(36, 21, 8, 5, EYE_WHITE)
    canvas.fill(23, 22, 4, 4, eye)
    canvas.fill(39, 22, 4, 4, eye)
    canvas.fill(24, 23, 2, 2, argb(18, 12, 10))
    canvas.fill(40, 23, 2, 2, argb(18, 12, 10))
    canvas.plot(23, 22, argb(255, 255, 255))
    canvas.plot(39, 22, argb(255, 255, 255))
    canvas.plot(21, 21, shade(skin.shadow, -10))
    canvas.plot(43, 21, shade(skin.shadow, -10))
    canvas.fill(30, 26, 2, 3, skin.shadow)
    canvas.plot(31, 28, skin.highlight)
    canvas.plot(29, 28, skin.shadow)
    when (mouth) {
        0 -> {
            canvas.plot(25, 32, shade(skin.shadow, -24))
            canvas.fill(26, 33, 12, 2, shade(skin.shadow, -36))
            canvas.plot(38, 32, shade(skin.shadow, -24))
            canvas.fill(28, 33, 8, 1, argb(236, 168, 150))
        }
        1 -> canvas.fill(28, 32, 8, 1, shade(skin.shadow, -24))
        2 -> {
            canvas.fill(28, 32, 8, 2, argb(92, 42, 40))
            canvas.fill(29, 32, 6, 1, argb(232, 236, 230))
        }
        else -> {
            canvas.fill(29, 32, 6, 1, shade(skin.shadow, -20))
            canvas.plot(28, 33, skin.shadow)
            canvas.plot(35, 33, skin.shadow)
        }
    }
}

private fun paintJersey(canvas: PixelCanvas, team: TeamColors, skin: Skin) {
    canvas.fill(6, 42, 12, 10, team.trim)
    canvas.fill(46, 42, 12, 10, team.trim)
    canvas.fill(8, 44, 8, 8, shade(team.trim, -18))
    for (y in 42..62) {
        val inset = if (y >= 59) y - 58 else 0
        canvas.fill(12 + inset, y, 40 - inset * 2, 1, team.jersey)
        canvas.fill(13 + inset, y, 2, 1, shade(team.jersey, -28))
        canvas.fill(48 - inset, y, 2, 1, shade(team.jersey, 16))
    }
    canvas.fill(16, 42, 3, 20, team.trim)
    canvas.fill(45, 42, 3, 20, team.trim)
    canvas.fill(28, 42, 8, 2, skin.base)
    canvas.fill(27, 44, 10, 2, shade(team.jersey, -34))
    canvas.plot(31, 43, skin.shadow)
    canvas.plot(32, 43, skin.shadow)
}

private fun paintNumber(canvas: PixelCanvas, number: Int, ink: Int) {
    val shadow = shade(ink, -20)
    if (number >= 10) {
        stampDigit(canvas, number / 10, 22, 50, shadow)
        stampDigit(canvas, number / 10, 21, 49, NUMBER)
        stampDigit(canvas, number % 10, 34, 50, shadow)
        stampDigit(canvas, number % 10, 33, 49, NUMBER)
    } else {
        stampDigit(canvas, number, 29, 50, shadow)
        stampDigit(canvas, number, 28, 49, NUMBER)
    }
}

private fun stampDigit(canvas: PixelCanvas, digit: Int, x: Int, y: Int, color: Int) {
    val rows = digitGlyphs[digit]
    rows.forEachIndexed { row, bits ->
        for (column in 0 until 3) {
            val on = (bits shr (2 - column)) and 1 == 1
            if (on) canvas.fill(x + column * 2, y + row * 2, 2, 2, color)
        }
    }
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
