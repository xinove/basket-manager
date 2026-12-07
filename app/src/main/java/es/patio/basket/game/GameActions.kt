package es.patio.basket.game

import es.patio.basket.game.club.ClubLevel
import es.patio.basket.game.club.Crests
import es.patio.basket.game.club.Lockers
import es.patio.basket.game.club.Pavilion
import es.patio.basket.game.club.PlayerRanks
import es.patio.basket.game.club.Sponsors
import es.patio.basket.game.club.incomePerTap
import es.patio.basket.game.league.Season
import es.patio.basket.game.league.SeasonClose
import es.patio.basket.game.match.MatchSimulator
import es.patio.basket.game.model.MatchResult
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.model.World
import es.patio.basket.game.userClub
import kotlin.random.Random

object GameActions {
    fun tap(world: World): World {
        val gain = incomePerTap(world)
        return world.copy(
            moneyEuros = world.moneyEuros + gain,
            progress = world.progress.copy(xp = world.progress.xp + ClubLevel.TAP),
        )
    }

    fun chooseCrest(world: World, crestId: String): World {
        if (Crests.byId(crestId) == null) return world
        return world.copy(
            crestChosen = true,
            tiers = world.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { club ->
                        if (club.id == world.userClubId) club.copy(crestId = crestId) else club
                    },
                )
            },
        )
    }

    fun upgradePavilion(world: World): World {
        val nextIndex = world.progress.pavilionLevel + 1
        val step = Pavilion.steps.getOrNull(nextIndex) ?: return world
        if (PlayerRanks.squadRank(world.userClub().players) < step.requiredSquadRank) return world
        if (world.moneyEuros < step.cost) return world
        return world.copy(
            moneyEuros = world.moneyEuros - step.cost,
            progress = world.progress.copy(pavilionLevel = nextIndex),
        )
    }

    fun upgradeLockers(world: World): World {
        val nextIndex = world.progress.lockerLevel + 1
        val step = Lockers.steps.getOrNull(nextIndex) ?: return world
        if (PlayerRanks.squadRank(world.userClub().players) < step.requiredSquadRank) return world
        if (world.moneyEuros < step.cost) return world
        return world.copy(
            moneyEuros = world.moneyEuros - step.cost,
            progress = world.progress.copy(lockerLevel = nextIndex),
        )
    }

    fun signSponsor(world: World, sponsorId: String): World {
        val offer = Sponsors.byId(sponsorId) ?: return world
        if (Sponsors.tierOf(sponsorId) <= Sponsors.tierOf(world.progress.sponsorId)) return world
        if (PlayerRanks.squadRank(world.userClub().players) < offer.requiredSquadRank) return world
        if (world.progress.pavilionLevel < offer.requiredPavilion) return world
        if (world.moneyEuros < offer.cost) return world
        return world.copy(
            moneyEuros = world.moneyEuros - offer.cost,
            progress = world.progress.copy(sponsorId = offer.id),
        )
    }

    fun raiseRank(world: World, playerId: String): World {
        val player = world.userClub().players.firstOrNull { it.id == playerId } ?: return world
        val cost = PlayerRanks.cost(player) ?: return world
        if (world.moneyEuros < cost) return world
        return world.copy(
            moneyEuros = world.moneyEuros - cost,
            tiers = world.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { club ->
                        if (club.id != world.userClubId) {
                            club
                        } else {
                            club.copy(
                                players = club.players.map { candidate ->
                                    if (candidate.id == playerId) {
                                        candidate.copy(rank = candidate.rank + 1)
                                    } else {
                                        candidate
                                    }
                                },
                            )
                        }
                    },
                )
            },
        )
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
        val updated = world.copy(tiers = tiers)
        return applyMatchReward(world, updated)
    }

    fun closeSeason(world: World, random: Random): SeasonClose {
        val closed = Season.close(world, random)
        val bonus = ClubLevel.seasonBonus(closed.report.userPosition)
        val progress = closed.world.progress
        return closed.copy(
            world = closed.world.copy(progress = progress.copy(xp = progress.xp + bonus)),
        )
    }

    private fun applyMatchReward(before: World, updated: World): World {
        val fixture = before.nextUserFixture() ?: return updated
        val result = updated.userTier().results.firstOrNull { it.fixtureId == fixture.id } ?: return updated
        val atHome = fixture.homeClubId == before.userClubId
        val userScore = if (atHome) result.homeScore else result.awayScore
        val opponentScore = if (atHome) result.awayScore else result.homeScore
        val won = userScore > opponentScore
        val gate = if (atHome) Pavilion.gate(before.progress.pavilionLevel, won) else 0L
        val xpGain = if (won) ClubLevel.WIN else ClubLevel.LOSS
        return updated.copy(
            moneyEuros = updated.moneyEuros + gate,
            progress = updated.progress.copy(xp = updated.progress.xp + xpGain),
        )
    }

    private fun matchSeed(seasonYear: Int, fixtureId: String): Long {
        var hash = seasonYear.toLong() * 0x9E3779B97F4A7C15UL.toLong()
        fixtureId.forEach { char ->
            hash = hash * 1315423911L + char.code
        }
        return hash
    }
}
