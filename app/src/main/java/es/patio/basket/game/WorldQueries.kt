package es.patio.basket.game

import es.patio.basket.game.model.Club
import es.patio.basket.game.model.Fixture
import es.patio.basket.game.model.Tier
import es.patio.basket.game.model.World

fun World.userClub(): Club =
    tiers.asSequence().flatMap { it.clubs.asSequence() }.first { it.id == userClubId }

fun World.userTier(): Tier =
    tiers.first { tier -> tier.clubs.any { it.id == userClubId } }

fun World.roundsInSeason(): Int =
    tiers.first().fixtures.maxOf { it.round }

fun World.playedFixtureIds(tier: Tier): Set<String> =
    tier.results.map { it.fixtureId }.toSet()

fun World.nextRoundToPlay(): Int? {
    val pending = tiers.flatMap { tier ->
        val played = playedFixtureIds(tier)
        tier.fixtures.filter { it.id !in played }
    }
    return pending.minOfOrNull { it.round }
}

fun World.seasonOver(): Boolean = nextRoundToPlay() == null

fun World.nextUserFixture(): Fixture? {
    val round = nextRoundToPlay() ?: return null
    val tier = userTier()
    return tier.fixtures.firstOrNull { fixture ->
        fixture.round == round &&
            (fixture.homeClubId == userClubId || fixture.awayClubId == userClubId)
    }
}

fun Tier.club(id: String): Club = clubs.first { it.id == id }
