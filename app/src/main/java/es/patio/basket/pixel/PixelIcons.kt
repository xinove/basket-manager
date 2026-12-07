package es.patio.basket.pixel

import kotlin.math.abs

const val PIXEL_MARK: Int = 1
const val PIXEL_ACCENT: Int = 2

fun PixelGrid.tintMarks(mark: Int, accent: Int): PixelGrid {
    val copy = pixels.copyOf()
    for (index in copy.indices) {
        when (copy[index]) {
            PIXEL_MARK -> copy[index] = mark
            PIXEL_ACCENT -> copy[index] = accent
        }
    }
    return PixelGrid(width, height, copy)
}

fun navInicio(): PixelGrid = mask(
    listOf(
        "................",
        "................",
        ".....oooooo.....",
        "....oooooooo....",
        "...oooooooooo...",
        "...oooooooooo...",
        "...oooo##oooo...",
        "...##########...",
        "...oooo##oooo...",
        "...oooooooooo...",
        "....oooooooo....",
        ".....oooooo.....",
        "................",
        "................",
        "................",
        "................",
    ),
)

fun navPlantilla(): PixelGrid = mask(
    listOf(
        "................",
        "....###....###..",
        "...#ooo#..#ooo#.",
        "...#o#o#..#o#o#.",
        "...#ooo#..#ooo#.",
        "....###....###..",
        ".....#......#...",
        "....###....###..",
        "...#ooo#..#ooo#.",
        "...#####..#####.",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
    ),
)

fun navLiga(): PixelGrid = mask(
    listOf(
        "................",
        ".....oooooo.....",
        "....o######o....",
        "....o#oooo#o....",
        ".....o#oo#o.....",
        "......o##o......",
        "......#oo#......",
        ".....######.....",
        "....#oooooo#....",
        "...#oooooooo#...",
        "..############..",
        "................",
        "................",
        "................",
        "................",
        "................",
    ),
)

fun navMercado(): PixelGrid = mask(
    listOf(
        "................",
        "..############..",
        ".#o#o#o#o#o#o#o.",
        "..############..",
        "....#oooooo#....",
        "....#o####o#....",
        "....#o#oo#o#....",
        "....#o####o#....",
        "....#oooooo#....",
        "....########....",
        "...##########...",
        "................",
        "................",
        "................",
        "................",
        "................",
    ),
)

fun pixelBasketball(): PixelGrid {
    val canvas = PixelCanvas(32, 32)
    val orange = argb(232, 106, 23)
    val dark = argb(122, 48, 12)
    val ink = argb(42, 22, 8)
    for (y in 0 until 32) {
        for (x in 0 until 32) {
            val dx = x + 0.5 - 16.0
            val dy = y + 0.5 - 16.0
            val distance = dx * dx + dy * dy
            if (distance > 14.6 * 14.6) continue
            val tone = if (x < 12 && y < 14) shade(orange, 28) else if (x > 20) shade(orange, -18) else orange
            canvas.plot(x, y, tone)
            val edge = distance > 13.2 * 13.2
            val seam = x == 15 || x == 16 || y == 15 || y == 16
            val leftArc = 8 + (y - 16) * (y - 16) / 16
            val rightArc = 23 - (y - 16) * (y - 16) / 16
            val arc = abs(x - leftArc) == 0 || abs(x - rightArc) == 0
            if (edge || seam || arc) canvas.plot(x, y, if (edge) ink else dark)
        }
    }
    return canvas.toGrid()
}

fun closedShop(): PixelGrid {
    val canvas = PixelCanvas(64, 48)
    val navy = argb(11, 18, 32)
    val orange = argb(255, 138, 31)
    val wood = argb(146, 96, 52)
    val metal = argb(132, 142, 156)
    val dark = argb(28, 34, 48)
    canvas.fill(4, 6, 56, 8, orange)
    for (x in 4 until 60 step 8) {
        canvas.fill(x, 6, 4, 8, navy)
    }
    canvas.fill(6, 14, 52, 2, dark)
    canvas.fill(10, 16, 44, 20, metal)
    for (y in 16 until 36 step 3) {
        canvas.fill(10, y, 44, 1, dark)
    }
    canvas.fill(28, 22, 8, 8, argb(212, 168, 64))
    canvas.fill(31, 24, 2, 4, dark)
    canvas.fill(4, 36, 56, 6, wood)
    canvas.fill(4, 36, 56, 1, shade(wood, -30))
    canvas.fill(8, 40, 4, 6, shade(wood, -40))
    canvas.fill(52, 40, 4, 6, shade(wood, -40))
    return canvas.toGrid()
}

fun launcherHoop(): PixelGrid {
    val canvas = PixelCanvas(48, 48)
    val orange = argb(255, 122, 26)
    val ink = argb(32, 18, 10)
    val board = argb(236, 228, 214)
    val net = argb(214, 220, 230)
    canvas.fill(14, 4, 20, 14, board)
    canvas.fill(14, 4, 20, 2, ink)
    canvas.fill(14, 16, 20, 2, ink)
    canvas.fill(14, 4, 2, 14, ink)
    canvas.fill(32, 4, 2, 14, ink)
    canvas.fill(20, 8, 8, 6, shade(board, -28))
    for (x in 12..35) {
        val dx = x - 23.5
        if (dx * dx < 150) {
            canvas.plot(x, 20, orange)
            canvas.plot(x, 21, orange)
            canvas.plot(x, 22, shade(orange, -30))
        }
    }
    for (column in intArrayOf(14, 18, 22, 26, 30, 34)) {
        for (y in 22..34) {
            val bend = (y - 22) / 6
            val x = if (column < 24) column + bend else column - bend
            canvas.plot(x, y, net)
        }
    }
    for (y in 24..42) {
        for (x in 14..33) {
            val dx = x - 23.5
            val dy = y - 33.0
            if (dx * dx / 78 + dy * dy / 70 <= 1.0) {
                val tone = if (x < 20) shade(orange, 24) else orange
                canvas.plot(x, y, tone)
            }
        }
    }
    for (y in 26..40) {
        for (x in 16..31) {
            val dx = x - 23.5
            val dy = y - 33.0
            val inside = dx * dx / 70 + dy * dy / 62 <= 1.0
            val seam = inside && (abs(dx) < 1.2 || abs(dy) < 1.2)
            if (seam) canvas.plot(x, y, ink)
        }
    }
    return canvas.toGrid()
}

fun navInstalaciones(): PixelGrid = mask(
    listOf(
        "................",
        ".....oooooo.....",
        "....oooooooo....",
        "...oooooooooo...",
        "...ooo####ooo...",
        "...ooo#oo#ooo...",
        "...ooo####ooo...",
        "....oooooooo....",
        "......#oo#......",
        "......#oo#......",
        ".....######.....",
        "................",
        "................",
        "................",
        "................",
        "................",
    ),
)

fun navEntrenador(): PixelGrid = mask(
    listOf(
        "................",
        "......oooo......",
        ".....oooooo.....",
        ".....o#o#o......",
        ".....ooooo......",
        "......oooo......",
        "....########....",
        "...#oooooooo#...",
        "..############..",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
    ),
)

fun markInjury(): PixelGrid = mask(
    listOf(
        "#......#",
        ".#....#.",
        "..#..#..",
        "...##...",
        "...##...",
        "..#..#..",
        ".#....#.",
        "#......#",
    ),
)

fun markUp(): PixelGrid = mask(
    listOf(
        "...##...",
        "..####..",
        ".######.",
        "...##...",
        "...##...",
        "...##...",
        "...##...",
        "........",
    ),
)

fun markDown(): PixelGrid = mask(
    listOf(
        "...##...",
        "...##...",
        "...##...",
        "...##...",
        ".######.",
        "..####..",
        "...##...",
        "........",
    ),
)

fun uiGlyph(kind: String): PixelGrid = when (kind) {
    "bed" -> mask(listOf("............", "...######...", "..#oooooo#..", ".##oooooo##.", "############", "#oooooooooo#", "############", "............", "............", "............", "............", "............"))
    "whistle" -> mask(listOf("............", "....######..", "...##oooo#..", "..##o####o#.", ".####oooooo#", "..##oooooo#.", "...##oooo#..", "....####....", "............", "............", "............", "............"))
    "tag" -> mask(listOf("............", "..########..", ".#oo#ooooo#.", ".#oo#ooooo#.", ".#oooooooo#.", ".#oooooooo#.", "..########..", "............", "............", "............", "............", "............"))
    "gavel" -> mask(listOf("............", "....####....", "...######...", "..##oooo##..", "...######...", ".....##.....", ".....##.....", "..########..", "............", "............", "............", "............"))
    "door" -> mask(listOf("............", ".##########.", ".#oooooooo#.", ".#ooo##ooo#.", ".#ooo##o#o#.", ".#ooo##ooo#.", ".#oooooooo#.", ".##########.", "............", "............", "............", "............"))
    "pen" -> mask(listOf("............", "........###.", ".......##o#.", "......##o#..", ".....##o#...", "....##o#....", "...##o#.....", "..##o#......", ".###........", "............", "............", "............"))
    "close" -> mask(listOf("............", ".##......##.", "..##....##..", "...##..##...", "....####....", "....####....", "...##..##...", "..##....##..", ".##......##.", "............", "............", "............"))
    "shot" -> mask(listOf("............", ".....##.....", "...##oo##...", "..##oooo##..", "..##oooo##..", "...##oo##...", ".....##.....", "............", "............", "............", "............", "............"))
    "pass" -> mask(listOf("............", "..##....##..", ".####..####.", "##o##..##o##", ".####..####.", "..##....##..", "............", "............", "............", "............", "............", "............"))
    "shield" -> mask(listOf("............", ".##########.", ".##oooooo##.", ".##oooooo##.", ".##oooooo##.", "..##oooo##..", "...##oo##...", "....####....", "............", "............", "............", "............"))
    "board" -> mask(listOf("............", "############", "#oooooooooo#", "#oo##oo##oo#", "#oooooooooo#", "#oo##oo##oo#", "############", ".....##.....", "............", "............", "............", "............"))
    "bolt" -> mask(listOf("............", "....#####...", "...##ooo#...", "..##ooo#....", ".########...", "...##ooo##..", "..#ooo##....", ".#####......", "............", "............", "............", "............"))
    "coin" -> mask(listOf("............", "...######...", "..##oooo##..", ".##o####o##.", ".##oooooo##.", ".##o####o##.", "..##oooo##..", "...######...", "............", "............", "............", "............"))
    else -> mask(listOf("............", "....####....", "...##oo##...", "..##oooo##..", "..##oooo##..", "...##oo##...", "....####....", "............", "............", "............", "............", "............"))
}

fun statusGlyph(kind: String): PixelGrid = when (kind) {
    "euro" -> mask(listOf("########", "##oooo##", "#o####o#", "#oooooo#", "#o####o#", "##oooo##", "########", "........"))
    "heart" -> mask(listOf("........", ".oo..oo.", "oooooooo", "oooooooo", ".oooooo.", "..oooo..", "...oo...", "........"))
    "star" -> mask(listOf("...oo...", "..oooo..", "oooooooo", ".oooooo.", "..o..o..", ".oo..oo.", "o......o", "........"))
    "mail" -> mask(listOf("########", "#oooooo#", "#o#oo#o#", "#oo##oo#", "#oooooo#", "#oooooo#", "########", "........"))
    "calendar" -> mask(listOf("o##oo##o", "########", "#oooooo#", "#o#oo#o#", "#oooooo#", "#o#oo#o#", "########", "........"))
    "up" -> mask(listOf("...oo...", "..oooo..", ".oooooo.", "...oo...", "...oo...", "...oo...", "...oo...", "........"))
    else -> mask(listOf("...oo...", "...oo...", "...oo...", "...oo...", ".oooooo.", "..oooo..", "...oo...", "........"))
}

fun sponsorLogo(brand: String): PixelGrid {
    val canvas = PixelCanvas(16, 10)
    val random = PixelRng(pixelSeed(brand))
    canvas.fill(0, 0, 16, 10, argb(30 + random.next(160), 40 + random.next(90), 20 + random.next(40)))
    canvas.fill(2, 2, 4, 6, argb(255, 243, 222))
    canvas.fill(8, 2, 5, 6, argb(255, 243, 222))
    canvas.plot(4, 4, argb(20, 20, 20))
    canvas.plot(11, 4, argb(20, 20, 20))
    return canvas.toGrid()
}

fun facilityIcon(id: String): PixelGrid {
    val raw = when (id) {
    "pabellon" -> mask(listOf("....######....", "...#oooooo#...", "..#oooooooo#..", "..#oo####oo#..", "..#oo#oo#oo#..", "..#oo####oo#..", "...#oooooo#...", "....######....", ".....#oo#.....", ".....#oo#.....", "....#####.....", "..............", "..............", ".............."))
    "vestuarios" -> mask(listOf("..##########..", ".#oooooooooo#.", ".#o##o##o##o#.", ".#oooooooooo#.", ".#o##o##o##o#.", ".#oooooooooo#.", "..##########..", "..............", "..............", "..............", "..............", "..............", "..............", ".............."))
    "gimnasio" -> mask(listOf("......##......", "......##......", "....######....", "...#oooooo#...", "....######....", "......##......", ".....####.....", "....#oooo#....", "...########...", "..............", "..............", "..............", "..............", ".............."))
    "cantera" -> mask(listOf(".....####.....", "....#oooo#....", "....#o##o#....", "....#oooo#....", ".....####.....", "......##......", "....######....", "...#oooooo#...", "....######....", "..............", "..............", "..............", "..............", ".............."))
    "medico" -> mask(listOf("......##......", "......##......", "....######....", "....##oo##....", "....######....", "......##......", ".....####.....", "....######....", ".....####.....", "..............", "..............", "..............", "..............", ".............."))
    "tienda" -> mask(listOf("##############", "#o#o#o#o#o#o#o", "##############", "....#oooo#....", "....#o##o#....", "....#oooo#....", "....######....", "...########...", "..............", "..............", "..............", "..............", "..............", ".............."))
        else -> mask(listOf("....######....", "...#oooooo#...", "..#oo#oo#oo#..", "..#oooooooo#..", "..#oo#oo#oo#..", "...#oooooo#...", "....######....", "......##......", ".....####.....", "....######....", "..............", "..............", "..............", ".............."))
    }
    return raw.tintMarks(argb(244, 231, 200), argb(255, 138, 31))
}

private fun mask(rows: List<String>): PixelGrid {
    val height = rows.size
    val width = rows.first().length
    val pixels = IntArray(width * height)
    rows.forEachIndexed { y, row ->
        require(row.length == width)
        row.forEachIndexed { x, char ->
            pixels[y * width + x] = when (char) {
                '#' -> PIXEL_MARK
                'o' -> PIXEL_ACCENT
                else -> 0
            }
        }
    }
    return PixelGrid(width, height, pixels)
}
