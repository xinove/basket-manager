package es.patio.basket.game.match

import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import es.patio.basket.game.testClub
import es.patio.basket.game.testPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LineupRatingTest {
    @Test
    fun la_nota_del_quinteto_cabe_entre_0_y_110() {
        val weak = testClub("bajo", 20)
        val stars = clubOf(99)
        assertTrue(lineupScore(weak) in 0..110)
        assertEquals(110, lineupScore(stars))
        assertTrue(lineupScore(stars) <= 110)
        assertTrue(benchScore(weak) in 0..100)
    }

    @Test
    fun una_estrella_suma_bonus_y_el_puesto_equivocado_resta() {
        val plain = clubOf(80)
        val withStar = clubOf(80).let { club ->
            val base = club.players.first { it.position == Position.BASE }
            club.copy(
                players = club.players.map { player ->
                    if (player.id == base.id) rated(player, 95) else player
                },
            )
        }
        assertTrue(lineupScore(withStar) > lineupScore(plain))
        val natural = CourtSlot(Position.BASE, rated(testPlayer("n", Position.BASE, 0, 80), 80))
        val moved = CourtSlot(Position.PIVOT, natural.player)
        val naturalScore = lineupScore(List(5) { natural })
        val movedScore = lineupScore(List(5) { moved.copy(role = Position.entries[it]) })
        assertTrue(naturalScore > movedScore)
    }

    @Test
    fun el_cambio_de_puesto_guarda_el_quinteto() {
        val club = testClub("orden", 60)
        val base = courtSlots(club).first { it.role == Position.BASE }.player
        val bench = club.players.first { it.position == Position.BASE && it.id != base.id }
        val moved = assignSlot(club, Position.BASE, bench.id)
        assertEquals(bench.id, courtSlots(moved).first { it.role == Position.BASE }.player.id)
        assertEquals(bench.id, moved.manualLineup.first())
        val wing = courtSlots(moved).first { it.role == Position.ESCOLTA }.player
        val swapped = assignSlot(moved, Position.BASE, wing.id)
        assertEquals(wing.id, courtSlots(swapped).first { it.role == Position.BASE }.player.id)
        assertEquals(bench.id, courtSlots(swapped).first { it.role == Position.ESCOLTA }.player.id)
    }

    private fun clubOf(rating: Int) = testClub("nota$rating", rating).let { club ->
        club.copy(players = club.players.map { rated(it, rating) })
    }

    private fun rated(player: Player, rating: Int) = player.copy(
        shooting = rating,
        playmaking = rating,
        defense = rating,
        rebounding = rating,
        athleticism = rating,
        form = 50,
        fitness = 100,
        morale = 100,
    )
}
