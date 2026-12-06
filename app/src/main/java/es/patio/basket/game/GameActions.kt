package es.patio.basket.game

import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.league.Season
import es.patio.basket.game.league.SeasonClose
import es.patio.basket.game.match.MatchSimulator
import es.patio.basket.game.model.MatchResult
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.model.World
import kotlin.random.Random

object GameActions {
    fun tap(world: World): World {
        val gain = eurosPerTap(world.userClub().players)
        return world.copy(moneyEuros = world.moneyEuros + gain)
    }

    fun updateTactics(world: World, tactics: Tactics): World {
        return world.copy(
            tiers = world.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { club ->
                        if (club.id == world.userClubId) club.copy(tactics = tactics) else club
                    },
                )
            },
        )
    }

    fun playNextRound(world: World, simulator: MatchSimulator = MatchSimulator()): World {
        val round = world.nextRoundToPlay() ?: return world
        val tiers = world.tiers.map { tier ->
            val played = world.playedFixtureIds(tier)
            val clubs = tier.clubs.associateBy { it.id }
            val added = tier.fixtures
                .filter { it.round == round && it.id !in played }
                .map { fixture ->
                    val home = clubs.getValue(fixture.homeClubId)
                    val away = clubs.getValue(fixture.awayClubId)
                    val score = simulator.simulate(home, away, matchSeed(world.seasonYear, fixture.id))
                    MatchResult(
                        fixtureId = fixture.id,
                        homeScore = score.home,
                        awayScore = score.away,
                    )
                }
            tier.copy(results = tier.results + added)
        }
        return world.copy(tiers = tiers)
    }

    fun closeSeason(world: World, random: Random): SeasonClose = Season.close(world, random)

    private fun matchSeed(seasonYear: Int, fixtureId: String): Long {
        var hash = seasonYear.toLong() * 0x9E3779B97F4A7C15UL.toLong()
        fixtureId.forEach { char ->
            hash = hash * 1315423911L + char.code
        }
        return hash
    }
}
