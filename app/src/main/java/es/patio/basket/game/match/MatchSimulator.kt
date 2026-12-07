package es.patio.basket.game.match

import es.patio.basket.game.model.Club
import es.patio.basket.game.model.DefenseStyle
import es.patio.basket.game.model.KeyPlay
import es.patio.basket.game.model.Pace
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.rating.defensiveSkill
import es.patio.basket.game.rating.offensiveSkill
import es.patio.basket.game.rating.overallOf
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

data class Scoreline(val home: Int, val away: Int)

class MatchSimulator {
    fun simulate(
        home: Club,
        away: Club,
        seed: Long,
        homeTactic: Double = 0.0,
        awayTactic: Double = 0.0,
        homeCourt: Double = 0.0,
    ): Scoreline {
        val random = Random(seed)
        val homeUnit = unit(home)
        val awayUnit = unit(away)
        val possessions = possessions(home.tactics, away.tactics)
        val homePpp = pointsPerPossession(
            offense = homeUnit.offense + homeTactic,
            opponentDefense = awayUnit.defense,
            isHome = true,
            attack = home.tactics,
            defense = away.tactics,
            homeCourt = homeCourt,
        )
        val awayPpp = pointsPerPossession(
            offense = awayUnit.offense + awayTactic,
            opponentDefense = homeUnit.defense,
            isHome = false,
            attack = away.tactics,
            defense = home.tactics,
            homeCourt = 0.0,
        )
        var homeScore = (possessions * homePpp + gaussian(random) * SCORE_NOISE)
            .roundToInt()
            .coerceIn(MIN_SCORE, MAX_SCORE)
        var awayScore = (possessions * awayPpp + gaussian(random) * SCORE_NOISE)
            .roundToInt()
            .coerceIn(MIN_SCORE, MAX_SCORE)
        if (homeScore == awayScore) {
            val extra = overtime(random, homePpp, awayPpp)
            homeScore = (homeScore + extra.first).coerceIn(MIN_SCORE, MAX_SCORE)
            awayScore = (awayScore + extra.second).coerceIn(MIN_SCORE, MAX_SCORE)
        }
        if (homeScore == awayScore) {
            if (random.nextBoolean()) {
                if (homeScore < MAX_SCORE) homeScore += 1 else awayScore -= 1
            } else if (awayScore < MAX_SCORE) {
                awayScore += 1
            } else {
                homeScore -= 1
            }
        }
        return Scoreline(homeScore, awayScore)
    }

    fun strength(club: Club): Double {
        val ratings = unit(club)
        return ratings.offense + ratings.defense
    }

    private data class UnitRatings(val offense: Double, val defense: Double)

    private fun unit(club: Club): UnitRatings {
        val slots = playingSlots(club)
        if (slots.isEmpty()) return UnitRatings(40.0, 40.0)
        val five = slots.map { it.player }
        val bench = club.players.filter { player ->
            five.none { it.id == player.id } && player.available && !player.resting
        }
        val benchBoost = if (bench.isEmpty()) {
            0.0
        } else {
            bench.map { overallOf(it).toDouble() }.average() * 0.05
        }
        return UnitRatings(
            offense = slots.map { slot ->
                offensiveSkill(slot.player) * readiness(slot.player) * positionFactor(slot.role, slot.player)
            }.average() + benchBoost + keyPlayBonus(five, club.tactics),
            defense = slots.map { slot ->
                defensiveSkill(slot.player) * readiness(slot.player) * positionFactor(slot.role, slot.player)
            }.average() + benchBoost * 0.4 + zoneAnchor(club.tactics),
        )
    }

    private fun readiness(player: Player): Double {
        val fit = 0.55 + 0.45 * (player.fitness.coerceIn(0, 100) / 100.0)
        val mood = 0.75 + 0.25 * (player.morale.coerceIn(0, 100) / 100.0)
        val hot = 1.0 + 0.12 * ((player.form.coerceIn(0, 100) - 50) / 50.0)
        val base = fit * mood * hot
        return if (player.available) base else base * 0.7
    }

    private fun zoneAnchor(tactics: Tactics): Double = when (tactics.defense) {
        DefenseStyle.ZONA -> 1.1
        DefenseStyle.INDIVIDUAL -> 0.0
    }

    private fun keyPlayBonus(five: List<Player>, tactics: Tactics): Double = when (tactics.keyPlay) {
        KeyPlay.BLOQUEO_DIRECTO -> {
            val guard = five.maxOf { it.playmaking }
            val big = five.maxOf { it.athleticism }
            (guard + big) / 200.0 * 3.2
        }
        KeyPlay.TRANSICION -> five.map { it.athleticism.toDouble() }.average() / 100.0 * 3.2
        KeyPlay.TIRO_EXTERIOR -> five.map { it.shooting.toDouble() }.average() / 100.0 * 3.2
        KeyPlay.JUEGO_INTERIOR -> five.map { (it.rebounding + it.shooting) / 2.0 }.average() / 100.0 * 3.2
    }

    private fun possessions(home: Tactics, away: Tactics): Int {
        val pace = (pacePossessions(home.pace) + pacePossessions(away.pace)) / 2.0
        val transition = listOf(home, away).count { it.keyPlay == KeyPlay.TRANSICION } * 2.0
        return (pace + transition).roundToInt()
    }

    private fun pacePossessions(pace: Pace): Int = when (pace) {
        Pace.LENTO -> 68
        Pace.MEDIO -> 78
        Pace.RAPIDO -> 90
    }

    private fun pointsPerPossession(
        offense: Double,
        opponentDefense: Double,
        isHome: Boolean,
        attack: Tactics,
        defense: Tactics,
        homeCourt: Double,
    ): Double {
        var rate = 0.985 + (offense - opponentDefense) * 0.0085
        if (isHome) rate += 0.028 + homeCourt
        rate += matchup(attack, defense)
        return rate.coerceIn(0.72, 1.32)
    }

    private fun matchup(attack: Tactics, defense: Tactics): Double = when (defense.defense) {
        DefenseStyle.ZONA -> when (attack.keyPlay) {
            KeyPlay.TIRO_EXTERIOR -> -0.034
            KeyPlay.JUEGO_INTERIOR -> 0.026
            KeyPlay.BLOQUEO_DIRECTO -> -0.012
            KeyPlay.TRANSICION -> 0.008
        }
        DefenseStyle.INDIVIDUAL -> when (attack.keyPlay) {
            KeyPlay.TIRO_EXTERIOR -> 0.012
            KeyPlay.JUEGO_INTERIOR -> -0.012
            KeyPlay.BLOQUEO_DIRECTO -> 0.014
            KeyPlay.TRANSICION -> -0.004
        }
    }

    private fun overtime(random: Random, homePpp: Double, awayPpp: Double): Pair<Int, Int> {
        val possessions = 8
        val home = (possessions * homePpp + gaussian(random) * 2.2).roundToInt().coerceIn(3, 16)
        val away = (possessions * awayPpp + gaussian(random) * 2.2).roundToInt().coerceIn(3, 16)
        return home to away
    }

    private fun gaussian(random: Random): Double {
        val u1 = random.nextDouble().coerceAtLeast(1e-12)
        val u2 = random.nextDouble()
        return sqrt(-2.0 * ln(u1)) * cos(2.0 * PI * u2)
    }

    companion object {
        const val SCORE_NOISE = 7.2
        const val MIN_SCORE = 48
        const val MAX_SCORE = 145
    }
}
