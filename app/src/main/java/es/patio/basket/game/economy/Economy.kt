package es.patio.basket.game.economy

import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.model.Player
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.rating.tapWeight
import kotlin.math.pow
import kotlin.math.roundToInt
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
        matchMedia(player) * tapWeight(player.position) * readiness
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

fun pavilionCapacity(level: Int): Int = 160 + level.coerceAtLeast(0) * 120

fun fairTicket(tierIndex: Int, pavilionLevel: Int): Int {
    val base = intArrayOf(28, 22, 16, 12, 10, 8)[tierIndex.coerceIn(0, 5)]
    return base + pavilionLevel.coerceAtLeast(0)
}

fun ticketPriceOf(saved: Int, tierIndex: Int, pavilionLevel: Int): Int =
    if (saved > 0) saved else fairTicket(tierIndex, pavilionLevel)

fun attendance(capacity: Int, price: Int, fair: Int, morale: Int, fans: Int = 46): Int {
    val mood = 0.62 + 0.38 * (morale.coerceIn(0, 100) / 100.0)
    val support = 0.94 + fans.coerceIn(0, 100) / 700.0
    val ratio = fair.toDouble() / price.coerceAtLeast(1)
    val fill = (mood * ratio.pow(0.85) * support).coerceIn(0.08, 1.0)
    return (capacity * fill).roundToInt().coerceIn(0, capacity)
}

fun merchandising(crowd: Int, shopLevel: Int, tierIndex: Int, fans: Int = 46): Long {
    val scale = Pyramid.profile(tierIndex).tapMultiplier
    val support = 0.9 + fans.coerceIn(0, 100) / 500.0
    return (crowd * (1 + shopLevel.coerceAtLeast(0)) * scale * support / 16.0).roundToLong()
}

fun sponsorMatchIncome(deals: List<es.patio.basket.game.model.SponsorDeal>, won: Boolean): Long {
    return deals.sumOf { deal -> deal.perMatchday + if (won) deal.winBonus else 0L }
}

fun matchdayLedger(
    round: Int,
    opponent: String,
    atHome: Boolean,
    pointsFor: Int,
    pointsAgainst: Int,
    won: Boolean,
    tierIndex: Int,
    pavilionLevel: Int,
    shopLevel: Int,
    ticketEuros: Int,
    morale: Int,
    fans: Int = 46,
    wagesPerRound: Long,
    upkeep: Long,
    sponsor: Long,
): es.patio.basket.game.model.MatchdayLedger {
    val fair = fairTicket(tierIndex, pavilionLevel)
    val price = ticketPriceOf(ticketEuros, tierIndex, pavilionLevel)
    val capacity = pavilionCapacity(pavilionLevel)
    val crowd = if (atHome) attendance(capacity, price, fair, morale, fans) else 0
    val tickets = crowd.toLong() * price
    val merch = merchandising(if (atHome) crowd else 30, shopLevel, tierIndex, fans)
    val prize = if (won) winBonus(tierIndex) else 0L
    return es.patio.basket.game.model.MatchdayLedger(
        round = round,
        opponent = opponent,
        atHome = atHome,
        pointsFor = pointsFor,
        pointsAgainst = pointsAgainst,
        won = won,
        ticketPrice = price,
        attendance = crowd,
        capacity = capacity,
        tickets = tickets,
        merch = merch,
        prize = prize,
        sponsor = sponsor,
        wages = wagesPerRound,
        travel = travelCost(tierIndex),
        upkeep = upkeep,
    )
}

fun tapWithout(players: List<es.patio.basket.game.model.Player>, removedId: String, tierIndex: Int, tapBonus: Double, shopLevel: Int): Long {
    val before = eurosPerTap(players, tierIndex, tapBonus, shopLevel)
    val after = eurosPerTap(players.filter { it.id != removedId }, tierIndex, tapBonus, shopLevel)
    return before - after
}
