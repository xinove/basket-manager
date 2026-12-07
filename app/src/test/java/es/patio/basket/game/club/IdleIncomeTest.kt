package es.patio.basket.game.club

import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IdleIncomeTest {
    @Test
    fun la_primera_apertura_no_paga() {
        val world = WorldGenerator.create(Random(1))
        val (next, payout) = IdleIncome.accrue(world, 1_000_000L, IdleIncome.DIALOG_AFTER_MS)
        assertNull(payout)
        assertEquals(world.moneyEuros, next.moneyEuros)
        assertEquals(1_000_000L, next.lastActiveAtEpochMs)
    }

    @Test
    fun cada_ocho_segundos_equivale_a_un_toque_y_a_un_punto() {
        val world = WorldGenerator.create(Random(1)).copy(lastActiveAtEpochMs = 5_000L)
        val away = 24_000L
        val (next, payout) = IdleIncome.accrue(world, 5_000L + away, IdleIncome.DIALOG_AFTER_MS)
        val steps = away / IdleIncome.STEP_MS
        assertEquals(world.moneyEuros + incomePerTap(world) * steps, next.moneyEuros)
        assertEquals(world.progress.xp + steps.toInt(), next.progress.xp)
        assertEquals(steps * incomePerTap(world), payout?.euros)
    }

    @Test
    fun por_debajo_de_ocho_segundos_no_suma() {
        val world = WorldGenerator.create(Random(3)).copy(lastActiveAtEpochMs = 10_000L)
        val (next, payout) = IdleIncome.accrue(world, 15_000L, 0L)
        assertNull(payout)
        assertEquals(world.moneyEuros, next.moneyEuros)
        assertEquals(10_000L, next.lastActiveAtEpochMs)
    }

    @Test
    fun el_tope_son_ocho_horas() {
        val world = WorldGenerator.create(Random(2)).copy(lastActiveAtEpochMs = 1_000L)
        val tenHours = 10L * 60L * 60L * 1000L
        val (next, payout) = IdleIncome.accrue(world, 1_000L + tenHours, 0L)
        val cappedSteps = IdleIncome.MAX_AWAY_MS / IdleIncome.STEP_MS
        assertEquals(world.moneyEuros + incomePerTap(world) * cappedSteps, next.moneyEuros)
        assertTrue(payout != null)
        assertTrue(cappedSteps < tenHours / IdleIncome.STEP_MS)
    }
}
