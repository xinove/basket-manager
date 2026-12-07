package es.patio.basket.game.medical

import es.patio.basket.game.GameActions
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.market.inboxCount
import es.patio.basket.game.match.MatchSimulator
import es.patio.basket.game.match.startingFive
import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.InjuryKind
import es.patio.basket.game.model.InjurySeverity
import es.patio.basket.game.model.Position
import es.patio.basket.game.model.WeeklyReport
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.testClub
import es.patio.basket.game.testPlayer
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalTest {
    @Test
    fun un_agotado_se_lesiona_y_el_medico_acorta_la_baja() {
        val tired = testPlayer("c", Position.PIVOT, 0, 60).copy(fitness = 36, age = 33, form = 40)
        var bare = 0
        var cared = 0
        repeat(200) { seed ->
            val random = Random(seed.toLong())
            if (random.nextDouble() < Medical.chance(tired, minutes = 28, gym = 0, medical = 0)) bare += 1
            val again = Random(seed.toLong())
            if (again.nextDouble() < Medical.chance(tired, minutes = 28, gym = 5, medical = 5)) cared += 1
        }
        assertTrue("sin servicios $bare", bare >= 25)
        assertTrue("con servicios $cared frente a $bare", cared < bare)
        val open = Medical.daysOut(InjuryKind.ROTURA, InjurySeverity.GRAVE, medical = 0, gym = 0)
        val short = Medical.daysOut(InjuryKind.ROTURA, InjurySeverity.GRAVE, medical = 4, gym = 3)
        assertTrue("$short frente a $open", short < open)
        val rolled = Medical.prescribe(tired, Random(4), gym = 0, medical = 1, minutes = 28)
        assertTrue(rolled.matchdays >= 1)
        assertTrue(rolled.because.contains("gimnasio"))
        assertTrue(rolled.because.contains("médicos"))
        assertTrue(rolled.because.contains("fatig") || rolled.because.contains("minutos") || rolled.because.contains("edad"))
    }

    @Test
    fun la_baja_de_una_jornada_se_cura_al_pasar_el_parte() {
        val club = testClub("med", 62)
        val hurtId = club.players.first().id
        val injured = club.copy(
            players = club.players.map { player ->
                if (player.id == hurtId) {
                    player.copy(injuryMatchdays = 1, injuryKind = InjuryKind.ESGUINCE, fitness = 80)
                } else {
                    player
                }
            },
        )
        val healed = Medical.week(injured, won = true, coach = Coach(), seed = 3, round = 2, seasonYear = 2026, gym = 0, medical = 0, lockers = 0)
        val back = healed.club.players.first { it.id == hurtId }
        assertEquals(0, back.injuryMatchdays)
        assertNull(back.injuryKind)
        assertTrue(healed.report.recoveries.contains(back.fullName))

        val longer = injured.copy(
            players = injured.players.map { if (it.id == hurtId) it.copy(injuryMatchdays = 2) else it },
        )
        val still = Medical.week(longer, won = false, coach = Coach(), seed = 5, round = 3, seasonYear = 2026, gym = 0, medical = 0, lockers = 0)
        assertEquals(1, still.club.players.first { it.id == hurtId }.injuryMatchdays)
        assertEquals(InjuryKind.ESGUINCE, still.club.players.first { it.id == hurtId }.injuryKind)
    }

    @Test
    fun la_lesion_baja_la_fuerza_y_el_toque_y_el_descanso_recupera() {
        val club = testClub("fuerza", 70)
        val simulator = MatchSimulator()
        val star = startingFive(club).first()
        val boosted = club.copy(
            players = club.players.map { player ->
                if (player.id == star.id) {
                    player.copy(shooting = 90, playmaking = 90, defense = 90, rebounding = 90, athleticism = 90)
                } else {
                    player
                }
            },
        )
        val hurt = boosted.copy(
            players = boosted.players.map { player ->
                if (player.id == star.id) player.copy(injuryMatchdays = 3, injuryKind = InjuryKind.ROTURA) else player
            },
        )
        assertTrue(startingFive(hurt).none { it.id == star.id })
        assertTrue(simulator.strength(hurt) < simulator.strength(boosted))
        val fresh = testPlayer("tap", Position.ALERO, 0, 70)
        val cold = fresh.copy(form = 30, fitness = 40, injuryMatchdays = 2, injuryKind = InjuryKind.SOBRECARGA)
        assertTrue(matchMedia(cold) < matchMedia(fresh))
        assertTrue(eurosPerTap(listOf(cold)) < eurosPerTap(listOf(fresh)))

        val id = club.players.first().id
        val resting = club.copy(
            players = club.players.map { if (it.id == id) it.copy(fitness = 42, resting = true) else it },
        )
        assertTrue(startingFive(resting).none { it.id == id })
        val week = Medical.week(resting, won = false, coach = Coach(), seed = 9, round = 4, seasonYear = 2026, gym = 2, medical = 1, lockers = 0)
        val after = week.club.players.first { it.id == id }
        assertTrue(after.fitness > 42)
        assertEquals(0, after.injuryMatchdays)
    }

    @Test
    fun cada_jornada_deja_un_parte_sin_leer_en_la_bandeja() {
        val world = WorldGenerator.create(Random(3))
        val after = GameActions.playNextRound(world)
        assertEquals(1, after.weeklyReports.size)
        assertTrue(!after.weeklyReports.first().read)
        assertEquals(after.inboxCount() - 1, GameActions.markReportsRead(after).inboxCount())
        val base = world.inboxCount()
        val flagged = world.copy(
            weeklyReports = listOf(
                WeeklyReport(id = "parte-test", round = 1, seasonYear = world.seasonYear, read = false),
            ),
        )
        assertEquals(base + 1, flagged.inboxCount())
        assertEquals(base, GameActions.markReportsRead(flagged).inboxCount())
        assertNotNull(after.weeklyReports.first().id)
    }
}
