package es.patio.basket.game.career

import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventsTest {
    @Test
    fun el_mismo_seed_elige_el_mismo_evento() {
        val world = WorldGenerator.create(Random(4)).copy(seenEvents = emptySet())
        val first = Events.pick(world, won = false, Random(99))
        val second = Events.pick(world, won = false, Random(99))
        assertEquals(first, second)
    }

    @Test
    fun un_evento_no_se_repite_y_el_intervalo_queda_entre_dos_y_cinco() {
        var world = WorldGenerator.create(Random(5)).copy(nextEventIn = 1, seenEvents = emptySet())
        world = Events.tick(world, round = 1, won = true, seed = 11)
        assertEquals(1, world.seenEvents.size)
        assertTrue(world.nextEventIn in 2..5)
        val kind = world.seenEvents.first()
        world = world.copy(nextEventIn = 1)
        val again = Events.tick(world, round = 2, won = false, seed = 11)
        assertTrue(kind in again.seenEvents)
        assertEquals(2, again.seenEvents.size)
        assertNotEquals(kind, again.seenEvents.first { it != kind })
    }

    @Test
    fun la_multa_se_lleva_el_diez_por_ciento_y_la_eleccion_tiene_coste() {
        val world = WorldGenerator.create(Random(6)).copy(moneyEuros = 10_000, seenEvents = EventKind.entries.map { it.id }.toSet() - EventKind.MULTA.id)
        val fined = Events.tick(world.copy(nextEventIn = 1), round = 3, won = false, seed = 3)
        assertEquals(9_000, fined.moneyEuros)
        assertTrue(fined.weeklyReports.isEmpty() || fined.events.isNotEmpty())

        val choiceWorld = WorldGenerator.create(Random(7)).copy(
            moneyEuros = 5_000,
            nextEventIn = 1,
            seenEvents = EventKind.entries.map { it.id }.toSet() - EventKind.MERIENDA.id,
        )
        val pending = Events.tick(choiceWorld, round = 4, won = true, seed = 8)
        val notice = pending.events.first()
        assertEquals(EventKind.MERIENDA.id, notice.kind)
        assertEquals(notice.id, pending.pendingEventId)
        val paid = Events.choose(pending, notice.id, 0)
        assertEquals(4_600, paid.moneyEuros)
        assertTrue(paid.userFans() > pending.userFans())
        val again = Events.choose(paid, notice.id, 0)
        assertEquals(paid.moneyEuros, again.moneyEuros)
    }
}

private fun es.patio.basket.game.model.World.userFans(): Int =
    tiers.flatMap { it.clubs }.first { it.id == userClubId }.fans
