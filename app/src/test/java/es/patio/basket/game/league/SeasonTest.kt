package es.patio.basket.game.league

import es.patio.basket.game.GameActions
import es.patio.basket.game.calendar.CalendarGenerator
import es.patio.basket.game.calendar.assertValidDoubleRoundRobin
import es.patio.basket.game.model.Fixture
import es.patio.basket.game.model.MatchResult
import es.patio.basket.game.model.Tier
import es.patio.basket.game.model.World
import es.patio.basket.game.seasonOver
import es.patio.basket.game.testClub
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeasonTest {
    @Test
    fun ascienden_dos_y_descienden_dos_entre_categorias() {
        val world = finishedWorld(userClubId = "t2-0")
        val closed = GameActions.closeSeason(world, Random(11))
        assertEquals(UserMove.ASCENSO, closed.report.userMoved)
        assertEquals("Liga Federativa", closed.report.newLeague)
        assertEquals(1, closed.report.userPosition)
        assertEquals(
            setOf("t0-0", "t0-1", "t0-2", "t0-3", "t0-4", "t0-5", "t1-0", "t1-1"),
            ids(closed.world, 0),
        )
        assertEquals(
            setOf("t0-6", "t0-7", "t1-2", "t1-3", "t1-4", "t1-5", "t2-0", "t2-1"),
            ids(closed.world, 1),
        )
        assertEquals(
            setOf("t1-6", "t1-7", "t2-2", "t2-3", "t2-4", "t2-5", "t2-6", "t2-7"),
            ids(closed.world, 2),
        )
        assertEquals(world.moneyEuros, closed.world.moneyEuros)
        assertEquals(world.seasonYear + 1, closed.world.seasonYear)
        assertEquals(world.userClubId, closed.world.userClubId)
        closed.world.tiers.forEach { tier ->
            assertEquals(8, tier.clubs.size)
            assertTrue(tier.results.isEmpty())
            assertValidDoubleRoundRobin(tier.clubs.map { it.id }, tier.fixtures)
            tier.clubs.forEach { club -> assertTrue(club.players.size in 10..12) }
        }
        assertFalse(closed.world.seasonOver())
    }

    @Test
    fun el_ultimo_de_la_categoria_intermedia_desciende() {
        val world = finishedWorld(userClubId = "t1-7")
        val closed = GameActions.closeSeason(world, Random(3))
        assertEquals(UserMove.DESCENSO, closed.report.userMoved)
        assertEquals("Primera Nacional", closed.report.newLeague)
        assertTrue(closed.world.tiers.first { it.index == 2 }.clubs.any { it.id == "t1-7" })
    }

    @Test
    fun el_campeon_de_honor_no_puede_ascender_y_el_farolillo_nacional_no_desciende() {
        val world = finishedWorld(userClubId = "t0-0")
        val closed = GameActions.closeSeason(world, Random(5))
        assertEquals(UserMove.PERMANENCIA, closed.report.userMoved)
        assertTrue(ids(closed.world, 0).contains("t0-0"))
        assertTrue(ids(closed.world, 2).contains("t2-7"))
        assertEquals(3, closed.report.champions.size)
        assertEquals(4, closed.report.promoted.size)
        assertEquals(4, closed.report.relegated.size)
    }

    @Test
    fun no_se_cierra_la_temporada_con_partidos_pendientes() {
        val world = finishedWorld(userClubId = "t2-0").let { ready ->
            ready.copy(tiers = ready.tiers.map { it.copy(results = emptyList()) })
        }
        try {
            GameActions.closeSeason(world, Random(1))
            throw AssertionError("Debería haber fallado")
        } catch (error: IllegalArgumentException) {
            assertTrue(error.message.orEmpty().contains("pendientes"))
        }
    }

    @Test
    fun catorce_jornadas_completan_la_liga_y_la_siguiente_no_cambia_nada() {
        var world = WorldGenerator.create(Random(2))
        assertEquals(5, world.userTier().index)
        assertEquals("Liga del Patio", world.userTier().name)
        assertEquals("CB Patio Sur", world.userClub().name)
        repeat(18) {
            world = GameActions.playNextRound(world)
        }
        assertTrue(world.seasonOver())
        assertEquals(540, world.tiers.sumOf { it.results.size })
        assertEquals(world.tiers.sumOf { it.results.size }, GameActions.playNextRound(world).tiers.sumOf { it.results.size })
        val closed = GameActions.closeSeason(world, Random(9))
        assertEquals(world.seasonYear + 1, closed.world.seasonYear)
        assertEquals(0, closed.world.tiers.sumOf { it.results.size })
        assertEquals(60, closed.world.tiers.flatMap { it.clubs }.map { it.id }.distinct().size)
        assertTrue(closed.world.tiers.flatMap { it.clubs }.any { it.id == world.userClubId })
    }

    @Test
    fun a_igualdad_de_victorias_manda_la_diferencia() {
        val alpha = testClub("alfa")
        val beta = testClub("beta")
        val tier = Tier(
            index = 0,
            name = "Prueba",
            clubs = listOf(alpha, beta),
            fixtures = listOf(
                Fixture("1", 1, "alfa", "beta"),
                Fixture("2", 2, "beta", "alfa"),
            ),
            results = listOf(
                MatchResult("1", 90, 70),
                MatchResult("2", 80, 70),
            ),
        )
        val table = standings(tier)
        assertEquals("alfa", table[0].clubId)
        assertEquals(10, table[0].pointDifference)
        assertEquals(-10, table[1].pointDifference)
        assertEquals(table[0].points, table[1].points)
    }
}

private fun finishedWorld(userClubId: String): World {
    val names = listOf("División de Honor", "Liga Federativa", "Primera Nacional")
    val tiers = names.mapIndexed { index, name ->
        val clubs = (0 until 8).map { rank -> testClub("t$index-$rank", rating = 70 - rank) }
        val fixtures = CalendarGenerator.doubleRoundRobin(clubs.map { it.id }, "t$index")
        val rankOf = clubs.mapIndexed { rank, club -> club.id to rank }.toMap()
        val results = fixtures.map { fixture ->
            val homeRank = rankOf.getValue(fixture.homeClubId)
            val awayRank = rankOf.getValue(fixture.awayClubId)
            if (homeRank < awayRank) {
                MatchResult(fixture.id, 80, 70)
            } else {
                MatchResult(fixture.id, 70, 80)
            }
        }
        Tier(index = index, name = name, clubs = clubs, fixtures = fixtures, results = results)
    }
    return World(
        seasonYear = 2026,
        moneyEuros = 4_200,
        userClubId = userClubId,
        tiers = tiers,
    )
}

private fun ids(world: World, tierIndex: Int): Set<String> =
    world.tiers.first { it.index == tierIndex }.clubs.map { it.id }.toSet()
