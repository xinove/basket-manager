package es.patio.basket.game.coach

import es.patio.basket.game.clubById
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.league.UserMove
import es.patio.basket.game.model.BoardDeal
import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.JobOffer
import es.patio.basket.game.model.World
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.tierOf
import es.patio.basket.game.userTier
import kotlin.random.Random

object CoachCareer {
    fun shouldFire(position: Int, teamCount: Int, maxPosition: Int, moved: UserMove): Boolean {
        val missed = position > maxPosition
        val disaster = moved == UserMove.DESCENSO || position > teamCount - 2
        return missed && disaster
    }

    fun review(world: World, position: Int, moved: UserMove, random: Random): World {
        val teams = world.userTier().clubs.size
        val goal = world.board.objectives.firstOrNull()?.maxPosition ?: teams
        val fired = shouldFire(position, teams, goal, moved)
        var reputation = world.coach.reputation
        var knowledge = world.coach.knowledge
        if (moved == UserMove.ASCENSO) {
            reputation += 10
            knowledge += 8
        }
        if (moved == UserMove.DESCENSO) reputation -= 6
        if (position <= goal) {
            reputation += 4
            knowledge += 4
        } else {
            reputation -= 4
        }
        if (fired) reputation -= 10
        val coach = world.coach.copy(
            reputation = reputation.coerceIn(0, 100),
            knowledge = knowledge,
            xp = world.coach.xp + knowledge,
            seasons = world.coach.seasons + 1,
        )
        val offers = offers(world, coach, fired, random)
        val note = if (fired) {
            "El consejo te destituye. Hay que aceptar otro banquillo."
        } else {
            "Fin de contrato de la temporada. Reputación ${coach.reputation}."
        }
        return world.copy(
            coach = coach,
            jobOffers = offers,
            mustTakeJob = fired,
            messages = listOf(note) + world.messages,
        )
    }

    fun accept(world: World, offerId: String): World {
        val offer = world.jobOffers.first { it.id == offerId }
        if (world.mustTakeJob && offer.tierIndex < world.userTier().index) {
            return world.copy(messages = listOf("Tras la destitución solo puedes bajar o seguir en la misma categoría.") + world.messages)
        }
        val club = world.clubById(offer.clubId) ?: return world
        return world.copy(
            userClubId = club.id,
            moneyEuros = club.budgetEuros,
            mustTakeJob = false,
            jobOffers = emptyList(),
            board = BoardDeal(
                yearsLeft = offer.years,
                objectives = offer.objectives,
                facilityBudgetLeft = Pyramid.profile(offer.tierIndex).facilityGrant,
                facilityBudgetGranted = Pyramid.profile(offer.tierIndex).facilityGrant,
            ),
            seasonStarted = false,
            messages = listOf("Nuevo banquillo: ${offer.clubName} (${offer.tierName}).") + world.messages,
        )
    }

    fun rewardMatch(coach: Coach, won: Boolean): Coach {
        val gain = if (won) 3 else 1
        return coach.copy(knowledge = coach.knowledge + gain, xp = coach.xp + gain)
    }

    fun offers(world: World, coach: Coach, fired: Boolean, random: Random): List<JobOffer> {
        val current = world.tierOf(world.userClubId).index
        val candidates = world.tiers.flatMap { tier ->
            tier.clubs.filter { it.id != world.userClubId }.map { club -> tier to club }
        }.filter { (tier, _) ->
            val needed = Pyramid.profile(tier.index).reputation
            if (fired) {
                tier.index >= current && needed <= coach.reputation + 30
            } else {
                tier.index <= current && needed <= coach.reputation + 4
            }
        }
        return candidates.shuffled(random)
            .sortedBy { (tier, _) -> if (fired) tier.index else -tier.index }
            .take(3)
            .map { (tier, club) ->
                JobOffer(
                    id = "empleo-${world.seasonYear}-${club.id}",
                    clubId = club.id,
                    clubName = club.name,
                    tierIndex = tier.index,
                    tierName = tier.name,
                    years = 2,
                    objectives = Pyramid.objectives(tier.index, tier.clubs.size),
                )
            }
    }
}
