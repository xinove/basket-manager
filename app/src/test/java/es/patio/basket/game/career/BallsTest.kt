package es.patio.basket.game.career

import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BallsTest {
    @Test
    fun el_balon_de_calle_esta_abierto_y_el_de_cuero_pide_nivel() {
        val fresh = Balls.migrate(WorldGenerator.create(Random(1)))
        assertTrue(Balls.unlocked(fresh, Balls.def("calle")))
        assertTrue(Balls.unlocked(fresh, Balls.def("patio")))
        assertFalse(Balls.unlocked(fresh, Balls.def("cuero")))
        assertEquals("calle", fresh.equippedBall)
    }

    @Test
    fun equipar_a_mano_no_se_pisa_al_desbloquear_otro() {
        val ready = Balls.migrate(WorldGenerator.create(Random(2))).copy(
            coach = WorldGenerator.create(Random(2)).coach.copy(xp = CareerProgress.xpForLevel(3)),
        )
        val chosen = Balls.equip(ready, "calle")
        val later = Balls.sync(chosen.copy(coach = chosen.coach.copy(xp = CareerProgress.xpForLevel(5))), announce = true)
        assertEquals("calle", later.equippedBall)
        assertTrue(later.ballManual)
        assertEquals("goma", later.ballNotice)
        val kept = Balls.acknowledge(later, equipNew = false)
        assertEquals("calle", kept.equippedBall)
    }

    @Test
    fun cada_balon_genera_un_dibujo_distinto() {
        val first = Balls.grid("calle")
        val other = Balls.grid("magna")
        assertEquals(192, first.width)
        assertEquals(0, first.pixels[0] ushr 24)
        assertFalse(first.pixels.contentEquals(other.pixels))
        assertTrue(first.pixels.any { (it ushr 24) == 0 })
    }
}
