package es.patio.basket.game.career

import es.patio.basket.game.model.ClubNotice
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EventsTest {
    @Test
    fun el_mismo_seed_elige_el_mismo_evento() {
        val world = WorldGenerator.create(Random(4))
        val first = Events.pick(world, round = 2, won = false, Random(99))
        val second = Events.pick(world, round = 2, won = false, Random(99))
        assertEquals(first, second)
    }

    @Test
    fun un_evento_puede_repetirse_tras_el_enfriamiento_y_no_seguido() {
        var world = WorldGenerator.create(Random(5)).copy(nextEventIn = 1)
        world = Events.tick(world, round = 1, won = true, seed = 11)
        assertEquals(1, world.events.size)
        assertTrue(world.nextEventIn in 2..5)
        val kind = world.lastEventKind
        world = world.copy(nextEventIn = 1)
        val again = Events.tick(world, round = 2, won = false, seed = 11)
        assertNotEquals(kind, again.lastEventKind)
        val cooled = again.copy(
            nextEventIn = 1,
            lastEventKind = "otro",
            pendingEventId = null,
            events = again.events.map { it.copy(resolved = true) },
            eventCooldowns = again.eventCooldowns.mapValues { 0 },
        )
        val later = Events.tick(cooled, round = 12, won = true, seed = 21)
        assertTrue(later.events.size >= 3)
        assertTrue(later.events.first().effect.isNotBlank())
    }

    @Test
    fun la_multa_se_lleva_el_diez_por_ciento_y_la_eleccion_tiene_coste() {
        val onlyFine = EventKind.entries.filter { it != EventKind.MULTA }.associate { it.id to 999_999 }
        val world = WorldGenerator.create(Random(6)).copy(moneyEuros = 10_000, eventCooldowns = onlyFine, lastEventKind = null)
        val fined = Events.tick(world.copy(nextEventIn = 1), round = 3, won = false, seed = 3)
        assertEquals(EventKind.MULTA.id, fined.lastEventKind)
        assertEquals(9_000, fined.moneyEuros)
        assertEquals("−1000 €", fined.events.first().effect)

        val onlyMeal = EventKind.entries.filter { it != EventKind.MERIENDA }.associate { it.id to 999_999 }
        val choiceWorld = WorldGenerator.create(Random(7)).copy(
            moneyEuros = 5_000,
            nextEventIn = 1,
            eventCooldowns = onlyMeal,
        )
        val pending = Events.tick(choiceWorld, round = 4, won = true, seed = 8)
        val notice = pending.events.first()
        assertEquals(EventKind.MERIENDA.id, notice.kind)
        assertEquals(notice.id, pending.pendingEventId)
        val blocked = Events.tick(pending.copy(nextEventIn = 1), round = 5, won = true, seed = 9)
        assertEquals(notice.id, blocked.pendingEventId)
        val paid = Events.choose(pending, notice.id, 0)
        assertEquals(4_600, paid.moneyEuros)
        assertTrue(paid.userFans() > pending.userFans())
        val again = Events.choose(paid, notice.id, 0)
        assertEquals(paid.moneyEuros, again.moneyEuros)
    }

    @Test
    fun el_historial_conserva_la_eleccion_pendiente() {
        val pending = ClubNotice("pendiente", "merienda", "Merienda", "Elige", 1, 2026, "Pagar", "No", resolved = false)
        val old = (1..14).map { index ->
            ClubNotice("viejo$index", "viral", "Viral", "Afición", index, 2026)
        }
        val world = WorldGenerator.create(Random(8)).copy(
            events = listOf(pending) + old,
            pendingEventId = pending.id,
            nextEventIn = 1,
        )
        val after = Events.tick(world, round = 6, won = true, seed = 4)
        assertTrue(after.events.any { it.id == pending.id && !it.resolved })
        assertEquals(pending.id, after.pendingEventId)
    }
}

private fun es.patio.basket.game.model.World.userFans(): Int =
    tiers.flatMap { it.clubs }.first { it.id == userClubId }.fans
