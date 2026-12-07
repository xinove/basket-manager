package es.patio.basket.game.market

import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.userClub
import kotlin.math.roundToLong

object SquadMoves {
    fun severance(player: Player, coach: es.patio.basket.game.model.Coach): Long {
        val years = player.contractYears.coerceAtLeast(1)
        val factor = SkillTree.severanceFactor(coach)
        return (player.salaryEuros * years * factor).roundToLong().coerceAtLeast(400L)
    }

    fun renewCost(player: Player): Long = (player.salaryEuros / 8).coerceAtLeast(300L)

    fun release(world: World, playerId: String): MarketResult {
        val club = world.userClub()
        val player = club.players.firstOrNull { it.id == playerId }
            ?: return MarketResult.Blocked("Ese jugador no está en la plantilla.")
        if (club.players.size <= Pyramid.MIN_SQUAD) {
            return MarketResult.Blocked("Mínimo ${Pyramid.MIN_SQUAD}.")
        }
        val cost = severance(player, world.coach)
        if (world.moneyEuros < cost) return MarketResult.Blocked("Indemnización $cost €.")
        val popular = matchMedia(player) >= 70 && player.morale >= 75
        val next = world.setUserBudget(world.moneyEuros - cost).copy(
            freeAgents = world.freeAgents + player.copy(resting = false),
            listings = world.listings.filter { it.playerId != playerId },
            offers = world.offers.filter { it.playerId != playerId },
            auctions = world.auctions.filter { !(it.held && it.player.id == playerId) },
            tiers = world.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { team ->
                        if (team.id != world.userClubId) {
                            team
                        } else {
                            team.copy(
                                players = team.players.filter { it.id != playerId }.map { mate ->
                                    if (popular) mate.copy(morale = (mate.morale - 3).coerceAtLeast(15)) else mate
                                },
                                fans = if (popular) (team.fans - 8).coerceAtLeast(0) else team.fans,
                                manualLineup = team.manualLineup.filter { it != playerId },
                            )
                        }
                    },
                )
            },
        )
        return MarketResult.Ok(next, "Rescindes a ${player.fullName} por $cost €.")
    }

    fun renew(world: World, playerId: String): MarketResult {
        val club = world.userClub()
        val player = club.players.firstOrNull { it.id == playerId }
            ?: return MarketResult.Blocked("Ese jugador no está en la plantilla.")
        if (player.contractYears >= 4) return MarketResult.Blocked("Contrato al máximo.")
        val cost = renewCost(player)
        if (world.moneyEuros < cost) return MarketResult.Blocked("Renovar cuesta $cost €.")
        val renewed = player.copy(
            contractYears = player.contractYears + 1,
            morale = (player.morale + 4).coerceAtMost(99),
        )
        val next = world.setUserBudget(world.moneyEuros - cost).copy(
            tiers = world.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { team ->
                        if (team.id != world.userClubId) {
                            team
                        } else {
                            team.copy(players = team.players.map { if (it.id == playerId) renewed else it })
                        }
                    },
                )
            },
        )
        return MarketResult.Ok(next, "Renovado ${renewed.contractYears} años.")
    }
}
