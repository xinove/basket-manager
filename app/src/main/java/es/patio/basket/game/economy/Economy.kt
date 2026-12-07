package es.patio.basket.game.economy

import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.model.Player
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.rating.tapWeight
import kotlin.math.pow
import kotlin.math.roundToLong

fun marketValue(player: Player, tierIndex: Int): Long {
    val overall = overallOf(player)
    val ageFactor = when {
        player.age <= 21 -> 1.45
        player.age <= 25 -> 1.22
        player.age <= 29 -> 1.0
        player.age <= 32 -> 0.78
        else -> 0.5
    }
    val growth = (player.potential - overall).coerceIn(0, 24)
    val potentialFactor = 1.0 + growth / 36.0
    val formFactor = 0.82 + player.form.coerceIn(0, 100) / 280.0
    val contractFactor = when {
        player.contractYears <= 1 -> 0.86
        player.contractYears >= 4 -> 1.08
        else -> 1.0
    }
    val scale = Pyramid.profile(tierIndex).facilityScale
    val raw = overall.toDouble() * overall.toDouble() * 4.2 * ageFactor * potentialFactor * formFactor * contractFactor * scale
    return raw.roundToLong().coerceAtLeast(1_500L)
}

fun wageFor(overall: Int, tierIndex: Int): Long {
    val factor = Pyramid.profile(tierIndex).wageFactor
    return (overall.toLong() * factor).coerceAtLeast(1_200L)
}

fun salaryCap(tierIndex: Int): Long = Pyramid.profile(tierIndex).salaryCap

fun wageBill(players: List<Player>): Long = players.sumOf { it.salaryEuros }

fun eurosPerTap(
    players: List<Player>,
    tierIndex: Int = 5,
    tapBonus: Double = 1.0,
    shopLevel: Int = 0,
): Long {
    if (players.isEmpty()) return 1L
    val quality = players.sumOf { player ->
        val readiness = 0.82 + 0.18 * (player.fitness.coerceIn(0, 100) / 100.0)
        overallOf(player) * tapWeight(player.position) * readiness
    }
    val softened = if (quality <= 240.0) quality else 240.0 + (quality - 240.0) * 0.32
    val tier = Pyramid.profile(tierIndex).tapMultiplier
    val shop = 1.0 + shopLevel.coerceAtLeast(0) * 0.08
    val amount = 2.0 + (softened / 12.0).pow(0.92) * tier * shop * tapBonus
    return amount.roundToLong().coerceAtLeast(1L)
}

fun homeGate(tierIndex: Int, pavilionLevel: Int): Long {
    val base = Pyramid.profile(tierIndex).gate
    return (base * (1.0 + pavilionLevel.coerceAtLeast(0) * 0.38)).roundToLong()
}

fun travelCost(tierIndex: Int): Long = Pyramid.profile(tierIndex).travel

fun winBonus(tierIndex: Int): Long = Pyramid.profile(tierIndex).winBonus
