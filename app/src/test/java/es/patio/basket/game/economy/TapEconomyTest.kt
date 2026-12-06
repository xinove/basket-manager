package es.patio.basket.game.economy

import es.patio.basket.game.GameActions
import es.patio.basket.game.model.DefenseStyle
import es.patio.basket.game.model.KeyPlay
import es.patio.basket.game.model.Pace
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.model.World
import es.patio.basket.game.testPlayer
import es.patio.basket.game.userClub
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TapEconomyTest {
    @Test
    fun una_plantilla_mejor_paga_mas_por_toque() {
        val poor = squad(40)
        val rich = squad(80)
        assertTrue(eurosPerTap(rich) > eurosPerTap(poor))
        assertTrue(eurosPerTap(emptyList()) >= 1L)
    }

    @Test
    fun el_puesto_cambia_el_ingreso_con_la_misma_media() {
        val base = listOf(testPlayer("c", Position.BASE, 0, 70))
        val wing = listOf(testPlayer("c", Position.ALERO, 0, 70))
        assertTrue(eurosPerTap(base) > eurosPerTap(wing))
    }

    @Test
    fun el_toque_suma_exactamente_el_valor_de_la_plantilla() {
        val world = WorldGenerator.create(Random(1))
        val tapped = GameActions.tap(world)
        val expected = eurosPerTap(world.userClub().players)
        assertEquals(world.moneyEuros + expected, tapped.moneyEuros)
        assertTrue(expected > 1L)
    }

    @Test
    fun las_tacticas_solo_cambian_en_el_club_del_usuario() {
        val world = WorldGenerator.create(Random(4))
        val before = world.tiers.flatMap { it.clubs }
            .filter { it.id != world.userClubId }
            .associate { it.id to it.tactics }
        val tactics = Tactics(Pace.RAPIDO, DefenseStyle.ZONA, KeyPlay.TIRO_EXTERIOR)
        val updated = GameActions.updateTactics(world, tactics)
        assertEquals(tactics, updated.userClub().tactics)
        val after = updated.tiers.flatMap { it.clubs }
            .filter { it.id != world.userClubId }
            .associate { it.id to it.tactics }
        assertEquals(before, after)
    }

    @Test
    fun la_partida_sobrevive_al_json_de_la_caja() {
        val world = GameActions.tap(WorldGenerator.create(Random(3)))
        val json = Json { encodeDefaults = true }
        val restored = json.decodeFromString<World>(json.encodeToString(world))
        assertEquals(world, restored)
    }

    private fun squad(rating: Int): List<Player> =
        Position.entries.flatMap { position ->
            (0 until 2).map { index -> testPlayer("x", position, index, rating) }
        }
}
