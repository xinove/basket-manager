package es.patio.basket.game.league

data class TierProfile(
    val index: Int,
    val name: String,
    val salaryCap: Long,
    val wageFactor: Long,
    val gate: Long,
    val travel: Long,
    val ratingMin: Int,
    val ratingMax: Int,
    val reputation: Int,
    val facilityScale: Double,
    val facilityGrant: Long,
    val tapMultiplier: Double,
    val winBonus: Long,
    val cupPrize: Long,
)

object Pyramid {
    const val TEAMS: Int = 10
    const val SAVE_VERSION: Int = 2
    const val MIN_SQUAD: Int = 8
    const val MAX_SQUAD: Int = 12

    val tiers: List<TierProfile> = listOf(
        TierProfile(0, "Liga Magna", 1_200_000, 420, 28_000, 2_600, 78, 92, 92, 6.5, 280_000, 1.90, 8_000, 80_000),
        TierProfile(1, "División de Oro", 520_000, 210, 14_000, 1_700, 70, 84, 74, 4.4, 140_000, 1.62, 4_000, 40_000),
        TierProfile(2, "División de Plata", 240_000, 120, 7_000, 1_050, 62, 76, 56, 3.0, 70_000, 1.40, 2_200, 22_000),
        TierProfile(3, "Primera Nacional", 110_000, 72, 3_400, 620, 54, 68, 38, 2.0, 36_000, 1.24, 1_200, 12_000),
        TierProfile(4, "Liga Autonómica", 62_000, 48, 1_800, 360, 46, 60, 22, 1.45, 18_000, 1.12, 700, 6_000),
        TierProfile(5, "Liga del Patio", 36_000, 32, 1_050, 180, 42, 56, 0, 1.0, 12_000, 1.0, 400, 3_000),
    )

    fun profile(index: Int): TierProfile = tiers[index.coerceIn(0, tiers.lastIndex)]

    fun objectives(index: Int, teams: Int): List<es.patio.basket.game.model.BoardObjective> {
        val target = when (index) {
            5 -> teams - 2
            4, 3 -> teams / 2
            else -> 4
        }.coerceIn(1, teams)
        return listOf(
            es.patio.basket.game.model.BoardObjective(
                description = "El consejo exige acabar $target.º o mejor.",
                maxPosition = target,
            ),
        )
    }
}
