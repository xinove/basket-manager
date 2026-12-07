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

fun World.setUserBudget(amount: Long): World {
    return copy(
        moneyEuros = amount,
        tiers = tiers.map { tier ->
            tier.copy(
                clubs = tier.clubs.map { club ->
                    if (club.id == userClubId) club.copy(budgetEuros = amount) else club
                },
            )
        },
    )
}

fun World.clubById(id: String): Club? =
    tiers.asSequence().flatMap { it.clubs.asSequence() }.firstOrNull { it.id == id }

fun World.tierOf(clubId: String): Tier =
    tiers.first { tier -> tier.clubs.any { it.id == clubId } }

fun World.transferWindow(): es.patio.basket.game.model.TransferWindow {
    val round = nextRoundToPlay()
    if (!seasonStarted || round == null) return es.patio.basket.game.model.TransferWindow.PRETEMPORADA
    val middle = roundsInSeason() / 2
    return if (round in (middle - 1)..(middle + 1)) {
        es.patio.basket.game.model.TransferWindow.INVIERNO
    } else {
        es.patio.basket.game.model.TransferWindow.CERRADO
    }
}

fun World.windowOpen(): Boolean =
    transferWindow() != es.patio.basket.game.model.TransferWindow.CERRADO
