package es.patio.basket.game.rating

import es.patio.basket.game.economy.marketValue
import es.patio.basket.game.economy.wageFor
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

fun matchMedia(player: Player): Int {
    val formAdj = ((player.form - 50) / 5.0).roundToInt()
    val fitAdj = when {
        player.injuryMatchdays > 0 || player.suspendedMatchdays > 0 -> -8
        player.fitness < 50 -> -4
        player.fitness < 65 -> -2
        else -> 0
    }
    val ageAdj = if (player.age >= 33 && player.fitness < 70) -1 else 0
    return (overallOf(player) + formAdj + fitAdj + ageAdj).coerceIn(1, 99)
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

fun withMarket(player: Player, tierIndex: Int = 5): Player {
    val wage = if (player.salaryEuros > 0) player.salaryEuros else wageFor(overallOf(player), tierIndex)
    return player.copy(
        valueEuros = marketValue(player, tierIndex),
        salaryEuros = wage,
    )
}
