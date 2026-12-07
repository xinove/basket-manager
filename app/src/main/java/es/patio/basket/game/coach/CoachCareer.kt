package es.patio.basket.game.coach

import es.patio.basket.game.clubById
import es.patio.basket.game.career.CareerProgress
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.league.UserMove
import es.patio.basket.game.model.BoardDeal
import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.JobOffer
import es.patio.basket.game.model.World
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.tierOf
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import kotlin.random.Random

object CoachCareer {
    fun shouldFire(
        position: Int,
        teamCount: Int,
        maxPosition: Int,
        moved: UserMove,
        confidence: Int = 40,
        fans: Int = 40,
    ): Boolean {
        val missed = position > maxPosition
        val disaster = moved == UserMove.DESCENSO || position > teamCount - 2
        if (!missed || !disaster) return false
        val patient = confidence >= 62 && fans >= 70 && moved != UserMove.DESCENSO
        return !patient
    }

    fun settlePay(coach: Coach, met: Boolean, confidence: Int): Coach {
        val raised = met && confidence >= 60
        val cut = !met || confidence < 35
        val salary = when {
            raised -> (coach.salaryPerSeason * 112 / 100).coerceAtMost(90_000)
            cut -> (coach.salaryPerSeason * 88 / 100).coerceAtLeast(2_400)
            else -> coach.salaryPerSeason
        }
        val years = when {
            raised -> 2
            cut -> (coach.contractYears - 1).coerceAtLeast(0)
            else -> (coach.contractYears - 1).coerceAtLeast(0)
        }
        return coach.copy(
            salaryPerSeason = salary,
            contractYears = years,
            personalEuros = coach.personalEuros + salary,
        )
    }

    fun offeredSalary(tierIndex: Int, reputation: Int): Long {
        val base = longArrayOf(42_000L, 24_000L, 14_000L, 8_000L, 5_200L, 3_600L)
        return base[tierIndex.coerceIn(0, 5)] + reputation.coerceIn(0, 100) * 30L
    }

    fun review(world: World, position: Int, moved: UserMove, random: Random): World {
        val teams = world.userTier().clubs.size
        val goal = world.board.objectives.firstOrNull()?.maxPosition ?: teams
        val met = position <= goal
        val fired = shouldFire(position, teams, goal, moved, world.board.confidence, world.userClub().fans)
        var reputation = world.coach.reputation
        var knowledge = world.coach.knowledge
        if (moved == UserMove.ASCENSO) {
            reputation += 10
            knowledge += 8
        }
        if (moved == UserMove.DESCENSO) reputation -= 6
        if (met) {
            reputation += 4
            knowledge += 4
        } else {
            reputation -= 4
        }
        if (fired) reputation -= 10
        val paid = settlePay(world.coach, met, world.board.confidence)
        val newTier = world.userTier().index
        val oldTier = when (moved) {
            UserMove.ASCENSO -> (newTier + 1).coerceAtMost(5)
            UserMove.DESCENSO -> (newTier - 1).coerceAtLeast(0)
            UserMove.PERMANENCIA -> newTier
        }
        val progressed = CareerProgress.recordSeason(paid, moved, position, newTier, oldTier, fired)
        val coach = progressed.copy(
            reputation = reputation.coerceIn(0, 100),
            knowledge = knowledge,
            seasons = world.coach.seasons + 1,
        )
        val fans = (world.userClub().fans + if (moved == UserMove.ASCENSO) 10 else if (moved == UserMove.DESCENSO) -8 else 0)
            .coerceIn(0, 100)
        val confidence = (world.board.confidence + when {
            moved == UserMove.ASCENSO -> 8
            moved == UserMove.DESCENSO -> -18
            met -> 10
            else -> -12
        }).coerceIn(0, 100)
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
            board = world.board.copy(confidence = confidence),
            messages = listOf(note) + world.messages,
        ).let { updated ->
            updated.copy(
                tiers = updated.tiers.map { tier ->
                    tier.copy(
                        clubs = tier.clubs.map { club ->
                            if (club.id == updated.userClubId) club.copy(fans = fans) else club
                        },
                    )
                },
            )
        }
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
            coach = world.coach.copy(
                salaryPerSeason = offer.salaryPerSeason,
                contractYears = offer.years,
                clubsCoached = world.coach.clubsCoached + 1,
                survivedFiring = world.coach.survivedFiring || world.mustTakeJob,
            ),
            board = BoardDeal(
                yearsLeft = offer.years,
                objectives = offer.objectives,
                facilityBudgetLeft = Pyramid.profile(offer.tierIndex).facilityGrant,
                facilityBudgetGranted = Pyramid.profile(offer.tierIndex).facilityGrant,
                confidence = 55,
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
                    roundsLeft = 4,
                    salaryPerSeason = offeredSalary(tier.index, coach.reputation),
                )
            }
    }
}
