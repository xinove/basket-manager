package es.patio.basket.game.calendar

import es.patio.basket.game.model.Fixture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarGeneratorTest {
    @Test
    fun doble_vuelta_con_ocho_equipos() {
        val ids = (1..8).map { "e$it" }
        val fixtures = CalendarGenerator.doubleRoundRobin(ids, "t0")
        assertValidDoubleRoundRobin(ids, fixtures)
    }

    @Test
    fun rechaza_un_numero_impar_de_equipos() {
        try {
            CalendarGenerator.doubleRoundRobin(listOf("a", "b", "c"), "t")
            throw AssertionError("Debería haber fallado")
        } catch (error: IllegalArgumentException) {
            assertTrue(error.message.orEmpty().isNotEmpty())
        }
    }

    @Test
    fun los_identificadores_de_partido_no_se_repiten() {
        val fixtures = CalendarGenerator.doubleRoundRobin(listOf("a", "b", "c", "d"), "liga")
        assertEquals(fixtures.size, fixtures.map { it.id }.distinct().size)
    }
}

internal fun assertValidDoubleRoundRobin(
    teamIds: List<String>,
    fixtures: List<Fixture>,
) {
    val teamCount = teamIds.size
    val rounds = (teamCount - 1) * 2
    assertEquals(rounds * teamCount / 2, fixtures.size)
    val byRound = fixtures.groupBy { it.round }
    assertEquals(rounds, byRound.size)
    byRound.forEach { (_, games) ->
        assertEquals(teamCount / 2, games.size)
        val appearing = games.flatMap { listOf(it.homeClubId, it.awayClubId) }
        assertEquals(teamCount, appearing.size)
        assertEquals(teamIds.toSet(), appearing.toSet())
    }
    fixtures.forEach { fixture ->
        assertNotEquals(fixture.homeClubId, fixture.awayClubId)
        assertTrue(fixture.homeClubId in teamIds)
        assertTrue(fixture.awayClubId in teamIds)
    }
    val directed = fixtures.groupingBy { it.homeClubId to it.awayClubId }.eachCount()
    assertTrue(directed.values.all { it == 1 })
    val undirected = fixtures.groupingBy { fixture ->
        listOf(fixture.homeClubId, fixture.awayClubId).sorted().let { it[0] to it[1] }
    }.eachCount()
    assertEquals(teamCount * (teamCount - 1) / 2, undirected.size)
    assertTrue(undirected.values.all { it == 2 })
    teamIds.forEach { id ->
        assertEquals((teamCount - 1), fixtures.count { it.homeClubId == id })
        assertEquals((teamCount - 1), fixtures.count { it.awayClubId == id })
    }
}
