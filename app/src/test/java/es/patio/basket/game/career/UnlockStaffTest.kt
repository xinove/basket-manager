package es.patio.basket.game.career

import es.patio.basket.game.GameActions
import es.patio.basket.game.match.courtSlots
import es.patio.basket.game.testClub
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockStaffTest {
    @Test
    fun al_principio_el_mercado_esta_cerrado_y_el_nivel_2_abre_la_entrada() {
        val fresh = WorldGenerator.create(Random(1))
        assertEquals(1, CareerProgress.level(fresh.coach.xp))
        assertFalse(Unlocks.allows(fresh, Gate.MERCADO))
        assertFalse(Unlocks.allows(fresh, Gate.ENTRADAS))
        val after = GameActions.playNextRound(fresh)
        assertTrue(CareerProgress.level(after.coach.xp) >= 2)
        assertTrue(Unlocks.allows(after, Gate.ENTRADAS))
        assertEquals(Gate.ENTRADAS.name, after.unlockNotice)
    }

    @Test
    fun una_partida_avanzada_conserva_los_desbloqueos_de_su_nivel() {
        val played = WorldGenerator.create(Random(2)).let { world ->
            world.copy(coach = world.coach.copy(matches = 12, seasons = 1))
        }
        val migrated = Unlocks.migrate(played)
        assertTrue(CareerProgress.level(migrated.coach.xp) >= 6)
        assertTrue(Unlocks.allows(migrated, Gate.ARBOL))
        assertTrue(migrated.unlockNotice == null)
        assertTrue(migrated.tutorialDone)
    }

    @Test
    fun el_fisio_baja_el_riesgo_y_el_auto_toque_suma_al_simular() {
        val created = WorldGenerator.create(Random(3))
        val base = created.copy(coach = created.coach.copy(xp = CareerProgress.xpForLevel(4)))
        val bare = Staff.injuryScale(base)
        val hired = Staff.hire(base.copy(moneyEuros = 50_000), Aide.FISIO)
        assertEquals(1, hired.staff[Aide.FISIO.id])
        assertTrue(Staff.injuryScale(hired) < bare)
        val idle = hired.copy(staff = hired.staff + (Aide.AUTOTOQUE.id to 1))
        val before = idle.moneyEuros
        val after = Staff.afterMatch(idle, won = true, atHome = true)
        assertTrue(after.moneyEuros > before - Staff.salary(idle))
    }

    @Test
    fun el_segundo_coloca_a_cada_uno_en_su_puesto() {
        val club = testClub("staff", 60)
        val suggested = Staff.suggest(club)
        val slots = courtSlots(suggested)
        assertTrue(slots.all { it.player.position == it.role })
        assertEquals(5, slots.size)
    }
}
