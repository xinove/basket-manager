package es.patio.basket.pixel

data class TeamColors(
    val jersey: Int,
    val trim: Int,
    val ink: Int,
)

object TeamPalettes {
    private val kits = listOf(
        TeamColors(argb(22, 48, 112), argb(242, 193, 78), argb(255, 244, 220)),
        TeamColors(argb(204, 78, 22), argb(244, 228, 196), argb(42, 18, 8)),
        TeamColors(argb(24, 96, 62), argb(232, 210, 150), argb(255, 248, 230)),
        TeamColors(argb(148, 28, 40), argb(232, 184, 74), argb(255, 236, 210)),
        TeamColors(argb(78, 44, 128), argb(198, 200, 216), argb(255, 255, 255)),
        TeamColors(argb(14, 96, 108), argb(232, 122, 42), argb(255, 236, 220)),
        TeamColors(argb(96, 24, 44), argb(236, 226, 210), argb(32, 12, 16)),
        TeamColors(argb(32, 74, 168), argb(240, 132, 36), argb(255, 244, 230)),
        TeamColors(argb(32, 34, 40), argb(214, 170, 64), argb(255, 236, 200)),
        TeamColors(argb(36, 78, 44), argb(176, 52, 44), argb(248, 232, 206)),
    )

    fun of(clubId: String): TeamColors = kits[pixelSeed(clubId).positiveMod(kits.size)]

    fun resolve(clubId: String, preset: Int): TeamColors {
        if (preset !in 0..2) return of(clubId)
        return kits[listOf(1, 2, 3)[preset]]
    }
}
