package es.patio.basket.game.career

import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.World
import es.patio.basket.game.nextRoundToPlay
import es.patio.basket.game.roundsInSeason
import es.patio.basket.game.seasonOver
import es.patio.basket.game.userClub
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import es.patio.basket.game.testClub
import es.patio.basket.game.testPlayer
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CareerLifeTest {
    @Test
    fun los_veteranos_se_retiran_y_los_jovenes_siguen() {
        val old = veteran(39, 70)
        val young = veteran(22, 60)
        assertTrue(Retirement.retires(old, Random(1)))
        assertTrue(!Retirement.retires(young, Random(1)))
        var gone = 0
        repeat(40) { seed ->
            if (Retirement.retires(veteran(36, 45), Random(seed))) gone += 1
        }
        assertTrue(gone in 10..39)
        val club = testClub("retiro", 55).let { base ->
            base.copy(players = base.players.mapIndexed { index, player -> if (index == 0) player.copy(age = 39, morale = 90, shooting = 80, playmaking = 80, defense = 80, rebounding = 80, athleticism = 80) else player })
        }
        val fansBefore = 60
        val aged = ageClub(club.copy(fans = fansBefore), 5, Random(3), mutableSetOf(), 0.0, true, 2026) { clubId, position, tier, random, names, academy ->
            testPlayer(clubId, position, random.nextInt(1000), 40).copy(age = 17)
        }
        assertTrue(aged.retired.isNotEmpty())
        assertTrue(aged.club.players.none { it.age >= 39 })
        assertTrue(aged.club.fans < fansBefore)
    }

    @Test
    fun el_aviso_de_retirada_sale_al_final_de_la_liga() {
        val world = WorldGenerator.create(Random(7))
        val veteranId = world.userClub().players.first().id
        val aged = world.copy(
            tiers = world.tiers.map { tier ->
                tier.copy(clubs = tier.clubs.map { club ->
                    if (club.id != world.userClubId) club
                    else club.copy(players = club.players.map { if (it.id == veteranId) it.copy(age = 35) else it })
                })
            },
        )
        val quiet = Retirement.announce(aged.copy())
        assertTrue(quiet.retirements.none { it.announced && it.playerId == veteranId })
        val late = playUntilLate(aged)
        val noted = Retirement.announce(late)
        assertTrue(noted.retirements.any { it.announced && it.playerId == veteranId })
    }

    @Test
    fun la_experiencia_sube_de_nivel_y_un_logro_da_conocimiento() {
        assertEquals(1, CareerProgress.level(0))
        assertEquals(2, CareerProgress.level(20))
        assertTrue(CareerProgress.level(200) > 3)
        val coach = Coach(wins = 100, matches = 140)
        val world = WorldGenerator.create(Random(1)).copy(coach = coach)
        val synced = CareerProgress.sync(world)
        assertTrue(synced.coach.logros.any { it.startsWith("victorias-") })
        assertTrue(synced.coach.knowledge > coach.knowledge)
        assertTrue(synced.toast?.startsWith("Logro") == true)
        val again = CareerProgress.sync(synced.copy(toast = null))
        assertEquals(synced.coach.knowledge, again.coach.knowledge)
    }

    private fun veteran(age: Int, rating: Int): Player = testPlayer("v", Position.PIVOT, age, rating).copy(
        age = age,
        form = 50,
        fitness = 100,
        morale = 70,
    )

    private fun playUntilLate(world: World): World {
        var current = world
        repeat(16) {
            if (current.seasonOver()) return current
            current = es.patio.basket.game.GameActions.playNextRound(current)
        }
        return current
    }

}
