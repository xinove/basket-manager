package es.patio.basket.game.career

import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.model.Club
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.RetirementNote
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.roundsInSeason
import es.patio.basket.game.nextRoundToPlay
import es.patio.basket.game.userClub
import kotlin.random.Random

object Retirement {
    fun retires(player: Player, random: Random): Boolean {
        val age = player.age
        if (age < 33) return false
        if (age >= 39) return true
        val base = when (age) {
            33 -> 0.10
            34 -> 0.22
            35 -> 0.40
            36 -> 0.58
            37 -> 0.78
            else -> 0.92
        }
        val media = matchMedia(player)
        val weak = when {
            media < 48 -> 0.14
            media < 58 -> 0.06
            else -> 0.0
        }
        val hurt = if (player.injuryMatchdays > 0 || player.fitness < 55) 0.08 else 0.0
        return random.nextDouble() < (base + weak + hurt).coerceAtMost(0.98)
    }

    fun idol(player: Player): Boolean = matchMedia(player) >= 70 && player.morale >= 75

    fun note(player: Player, club: Club, year: Int, announced: Boolean): RetirementNote {
        return RetirementNote(
            id = "retiro-$year-${player.id}-${if (announced) "aviso" else "fin"}",
            seasonYear = year,
            playerId = player.id,
            playerName = player.fullName,
            age = player.age,
            clubId = club.id,
            clubName = club.shortName,
            idol = idol(player),
            announced = announced,
        )
    }

    fun announce(world: World): World {
        val next = world.nextRoundToPlay() ?: return world
        val left = world.roundsInSeason() - next + 1
        if (left !in 1..3) return world
        val club = world.userClub()
        val already = world.retirements.filter { it.announced && it.seasonYear == world.seasonYear }.map { it.playerId }.toSet()
        val fresh = club.players.filter { it.age >= 33 && it.id !in already }.map { note(it, club, world.seasonYear, announced = true) }
        if (fresh.isEmpty()) return world
        return world.copy(
            retirements = (fresh + world.retirements).take(30),
            messages = listOf("Anuncia retirada: ${fresh.joinToString { it.playerName }}.") + world.messages,
        )
    }

    fun refillFreeAgents(world: World): World {
        val free = world.freeAgents.toMutableList()
        if (free.isEmpty()) return world
        val tiers = world.tiers.map { tier ->
            tier.copy(
                clubs = tier.clubs.map { club ->
                    if (club.id == world.userClubId || club.players.size >= 10 || free.isEmpty()) {
                        club
                    } else {
                        club.copy(players = club.players + free.removeAt(0))
                    }
                },
            )
        }
        return world.copy(tiers = tiers, freeAgents = free)
    }
}

data class AgedClub(val club: Club, val retired: List<RetirementNote>, val youthDebut: Boolean)

fun ageClub(
    club: Club,
    tierIndex: Int,
    random: Random,
    usedNames: MutableSet<String>,
    growth: Double,
    isUser: Boolean,
    year: Int,
    youth: (String, es.patio.basket.game.model.Position, Int, Random, MutableSet<String>, Int) -> Player,
): AgedClub {
    val kept = mutableListOf<Player>()
    val retired = mutableListOf<RetirementNote>()
    var fans = club.fans
    for (player in club.players) {
        val age = player.age + 1
        val aged = player.copy(age = age)
        if (Retirement.retires(aged, random)) {
            val idol = isUser && Retirement.idol(player)
            retired += Retirement.note(aged, club, year, announced = false).copy(idol = idol)
            if (idol) fans = (fans - 6).coerceAtLeast(0)
        } else {
            val gap = player.potential - es.patio.basket.game.rating.overallOf(player)
            val bias = when {
                age <= 23 -> 0.55 + growth + if (gap > 0) 0.15 else 0.0
                age >= 32 -> -0.42
                else -> 0.05 + growth / 3
            }
            kept += es.patio.basket.game.rating.withMarket(
                aged.copy(
                    contractYears = (player.contractYears - 1).coerceAtLeast(1),
                    shooting = driftSkill(player.shooting, bias, random),
                    playmaking = driftSkill(player.playmaking, bias, random),
                    defense = driftSkill(player.defense, bias, random),
                    rebounding = driftSkill(player.rebounding, bias, random),
                    athleticism = driftSkill(player.athleticism, bias, random),
                    fitness = 100,
                    injuryMatchdays = 0,
                    injuryKind = null,
                    suspendedMatchdays = 0,
                    resting = false,
                    minutesLast = 0,
                    formTrend = 0,
                ),
                tierIndex,
            )
        }
    }
    val academy = club.facilityLevelSafe(isUser)
    var debut = false
    val arrivals = (if (isUser && clubFacility(club, "cantera") >= 2) 2 else 1) + retired.size
    repeat(arrivals) {
        if (kept.size < Pyramid.MAX_SQUAD) {
            val spot = es.patio.basket.game.model.Position.entries[random.nextInt(5)]
            kept += youth(club.id, spot, tierIndex, random, usedNames, clubFacility(club, "cantera"))
            if (isUser) debut = true
        }
    }
    val alive = kept.map { it.id }.toSet()
    return AgedClub(
        club = club.copy(
            players = kept,
            fans = fans,
            manualLineup = club.manualLineup.filter { it in alive },
        ),
        retired = retired,
        youthDebut = debut,
    )
}

private fun driftSkill(value: Int, bias: Double, random: Random): Int {
    val roll = random.nextDouble()
    val downCutoff = (0.25 - bias * 0.10).coerceIn(0.05, 0.45)
    val upCutoff = (0.62 - bias * 0.20).coerceIn(downCutoff + 0.05, 0.90)
    val delta = when {
        roll < downCutoff -> -1
        roll > upCutoff -> 1
        else -> 0
    }
    return (value + delta).coerceIn(30, 95)
}

private fun clubFacility(club: Club, id: String): Int = club.facilities.firstOrNull { it.id == id }?.level ?: 0

private fun Club.facilityLevelSafe(isUser: Boolean): Int = if (isUser) 1 else 0
