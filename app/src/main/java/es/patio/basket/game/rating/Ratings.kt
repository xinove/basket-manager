package es.patio.basket.game.rating

import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import kotlin.math.roundToInt

data class SkillWeights(
    val shooting: Double,
    val playmaking: Double,
    val defense: Double,
    val rebounding: Double,
    val athleticism: Double,
)

fun weightsFor(position: Position): SkillWeights = when (position) {
    Position.BASE -> SkillWeights(0.16, 0.34, 0.18, 0.08, 0.24)
    Position.ESCOLTA -> SkillWeights(0.30, 0.16, 0.20, 0.10, 0.24)
    Position.ALERO -> SkillWeights(0.24, 0.14, 0.22, 0.16, 0.24)
    Position.ALA_PIVOT -> SkillWeights(0.18, 0.12, 0.22, 0.26, 0.22)
    Position.PIVOT -> SkillWeights(0.16, 0.08, 0.22, 0.32, 0.22)
}

fun overallOf(player: Player): Int {
    val weights = weightsFor(player.position)
    val raw = player.shooting * weights.shooting +
        player.playmaking * weights.playmaking +
        player.defense * weights.defense +
        player.rebounding * weights.rebounding +
        player.athleticism * weights.athleticism
    return raw.roundToInt().coerceIn(1, 99)
}

fun offensiveSkill(player: Player): Double =
    player.shooting * 0.42 +
        player.playmaking * 0.28 +
        player.athleticism * 0.20 +
        player.rebounding * 0.10

fun defensiveSkill(player: Player): Double =
    player.defense * 0.62 +
        player.rebounding * 0.23 +
        player.athleticism * 0.15

fun tapWeight(position: Position): Double = when (position) {
    Position.BASE -> 1.18
    Position.ESCOLTA -> 1.10
    Position.ALERO -> 1.00
    Position.ALA_PIVOT -> 1.06
    Position.PIVOT -> 1.14
}

fun marketValueEuros(overall: Int, age: Int): Long {
    val ageFactor = when {
        age <= 21 -> 1.35
        age <= 25 -> 1.20
        age <= 29 -> 1.05
        age <= 33 -> 0.85
        else -> 0.55
    }
    val raw = overall.toDouble() * overall.toDouble() * 22.0 * ageFactor
    return raw.toLong().coerceAtLeast(1_000L)
}

fun salaryEurosPerSeason(overall: Int): Long =
    (overall.toLong() * overall.toLong() * 9L).coerceAtLeast(4_000L)

fun withMarket(player: Player): Player {
    val overall = overallOf(player)
    return player.copy(
        valueEuros = marketValueEuros(overall, player.age),
        salaryEuros = salaryEurosPerSeason(overall),
    )
}
