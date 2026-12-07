package es.patio.basket.game.market

import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.model.Coach
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.userClub
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SquadMovesTest {
    @Test
    fun despedir_paga_indemnizacion_y_deja_agente_libre() {
        val world = WorldGenerator.create(Random(2)).setUserBudget(80_000)
        val player = world.userClub().players.first { it.morale < 70 }
        val cost = SquadMoves.severance(player, world.coach)
        val result = SquadMoves.release(world, player.id)
        assertTrue(result is MarketResult.Ok)
        val next = (result as MarketResult.Ok).world
        assertEquals(world.moneyEuros - cost, next.moneyEuros)
        assertTrue(next.freeAgents.any { it.id == player.id })
        assertTrue(next.userClub().players.none { it.id == player.id })
    }

    @Test
    fun no_se_baja_del_minimo_y_negociar_abarata_el_despido() {
        var world = WorldGenerator.create(Random(3)).setUserBudget(200_000)
        while (world.userClub().players.size > Pyramid.MIN_SQUAD) {
            val id = world.userClub().players.first().id
            val released = SquadMoves.release(world, id)
            assertTrue(released is MarketResult.Ok)
            world = (released as MarketResult.Ok).world
        }
        val blocked = SquadMoves.release(world, world.userClub().players.first().id)
        assertTrue(blocked is MarketResult.Blocked)
        val sample = world.userClub().players.first()
        val full = SquadMoves.severance(sample, Coach())
        val cheap = SquadMoves.severance(sample, Coach(unlocked = setOf("mercado_1", "mercado_2")))
        assertTrue(cheap < full)
    }

    @Test
    fun un_titular_popular_baja_la_aficion() {
        val world = WorldGenerator.create(Random(4)).setUserBudget(100_000)
        val idol = world.userClub().players.first()
        val prepared = world.copy(
            tiers = world.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { club ->
                        if (club.id != world.userClubId) {
                            club
                        } else {
                            club.copy(
                                players = club.players.map { player ->
                                    if (player.id == idol.id) {
                                        player.copy(
                                            shooting = 80,
                                            playmaking = 80,
                                            defense = 80,
                                            rebounding = 80,
                                            athleticism = 80,
                                            morale = 90,
                                            form = 50,
                                            fitness = 100,
                                        )
                                    } else {
                                        player
                                    }
                                },
                            )
                        }
                    },
                )
            },
        )
        val before = prepared.userClub().fans
        val result = SquadMoves.release(prepared, idol.id) as MarketResult.Ok
        assertTrue(result.world.userClub().fans < before)
    }
}
