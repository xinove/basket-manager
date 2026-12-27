package es.patio.basket.pixel

private val symbols = listOf(
    listOf(
        "..####..",
        ".#....#.",
        "#.#..#.#",
        "#..##..#",
        "#.#..#.#",
        "#..##..#",
        ".#....#.",
        "..####..",
    ),
    listOf(
        "...##...",
        "...##...",
        "..####..",
        "########",
        "..####..",
        "...##...",
        "...##...",
        "..####..",
    ),
    listOf(
        "........",
        "..#..#..",
        ".######.",
        "#.#..#.#",
        ".#....#.",
        "..#..#..",
        "...##...",
        "........",
    ),
    listOf(
        "...##...",
        "..####..",
        ".######.",
        "...##...",
        "...##...",
        "...##...",
        "..####..",
        ".######.",
    ),
    listOf(
        "........",
        ".##..##.",
        "########",
        ".######.",
        "..####..",
        "...##...",
        "........",
        "........",
    ),
    listOf(
        "..#.##..",
        ".##..##.",
        "#...#..#",
        "....#...",
        "...#....",
        "..#...#.",
        ".##..##.",
        "..##.#..",
    ),
)

fun clubCrest(clubId: String, colors: TeamColors = TeamPalettes.of(clubId)): PixelGrid {
    val team = colors
    val canvas = PixelCanvas(32, 32)
    val rng = PixelRng(pixelSeed("crest:$clubId"))
    val symbol = symbols[rng.next(symbols.size)]
    for (y in 4..26) {
        val inset = when {
            y < 8 -> 8 - y
            y > 18 -> (y - 18) / 1
            else -> 0
        }
        val extra = if (y > 22) (y - 22) else 0
        val left = 6 + inset + extra
        val right = 25 - inset - extra
        if (left > right) continue
        for (x in left..right) {
            canvas.plot(x, y, team.jersey)
        }
    }
    for (x in 8..23) {
        canvas.plot(x, 6, team.trim)
        canvas.plot(x, 7, team.trim)
    }
    val originX = 12
    val originY = 12
    symbol.forEachIndexed { row, line ->
        line.forEachIndexed { column, char ->
            if (char == '#') canvas.plot(originX + column, originY + row, team.trim)
        }
    }
    canvas.outline(argb(8, 12, 24))
    return canvas.toGrid()
}
