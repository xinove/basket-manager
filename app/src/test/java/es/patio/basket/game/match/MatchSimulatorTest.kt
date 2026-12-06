package es.patio.basket.game.match

import es.patio.basket.game.model.DefenseStyle
import es.patio.basket.game.model.KeyPlay
import es.patio.basket.game.model.Pace
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.testClub
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchSimulatorTest {
    private val simulator = MatchSimulator()

    @Test
    fun los_marcadores_caben_en_un_partido_de_baloncesto() {
        val home = testClub("local", 64)
        val away = testClub("visitante", 58)
        repeat(300) { seed ->
            val score = simulator.simulate(home, away, seed.toLong())
            assertInRange(score.home)
            assertInRange(score.away)
            assertTrue(score.home != score.away)
        }
    }

    @Test
    fun el_equipo_mejor_gana_con_mas_frecuencia() {
        val strong = testClub("fuerte", 78)
        val weak = testClub("flojo", 60)
        var wins = 0
        val samples = 300
        repeat(samples) { index ->
            val strongAtHome = index % 2 == 0
            val score = if (strongAtHome) {
                simulator.simulate(strong, weak, 1_000L + index)
            } else {
                simulator.simulate(weak, strong, 1_000L + index)
            }
            val strongScore = if (strongAtHome) score.home else score.away
            val weakScore = if (strongAtHome) score.away else score.home
            if (strongScore > weakScore) wins += 1
        }
        assertTrue("El favorito solo ganó $wins de $samples", wins >= 230)
    }

    @Test
    fun el_ritmo_rapido_produce_mas_puntos_que_el_lento() {
        val fast = averageTotal(Pace.RAPIDO)
        val slow = averageTotal(Pace.LENTO)
        assertTrue("rápido=$fast lento=$slow", fast > slow + 8.0)
    }

    @Test
    fun la_misma_semilla_repite_el_marcador() {
        val home = testClub("a", 66, Tactics(pace = Pace.RAPIDO, keyPlay = KeyPlay.TRANSICION))
        val away = testClub("b", 63, Tactics(defense = DefenseStyle.ZONA, keyPlay = KeyPlay.TIRO_EXTERIOR))
        assertEquals(simulator.simulate(home, away, 42L), simulator.simulate(home, away, 42L))
    }

    @Test
    fun todas_las_tacticas_dejan_un_marcador_valido() {
        Pace.entries.forEach { pace ->
            DefenseStyle.entries.forEach { defense ->
                KeyPlay.entries.forEach { play ->
                    val home = testClub("h", 64, Tactics(pace, defense, play))
                    val away = testClub("a", 61)
                    repeat(4) { seed ->
                        val score = simulator.simulate(home, away, seed.toLong() + pace.ordinal * 20L)
                        assertInRange(score.home)
                        assertInRange(score.away)
                        assertTrue(score.home != score.away)
                    }
                }
            }
        }
    }

    private fun averageTotal(pace: Pace): Double {
        val tactics = Tactics(pace = pace)
        val home = testClub("casa", 62, tactics)
        val away = testClub("fuera", 62, tactics)
        return (0 until 80).map { seed ->
            val score = simulator.simulate(home, away, 5_000L + seed + pace.ordinal * 1_000L)
            (score.home + score.away).toDouble()
        }.average()
    }

    private fun assertInRange(score: Int) {
        assertTrue("Marcador fuera de rango: $score", score in MatchSimulator.MIN_SCORE..MatchSimulator.MAX_SCORE)
    }
}
