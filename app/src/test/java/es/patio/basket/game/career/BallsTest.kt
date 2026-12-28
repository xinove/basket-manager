package es.patio.basket.game.career

import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BallsTest {
    @Test
    fun una_partida_nueva_empieza_con_el_balon_con_parche() {
        val fresh = Balls.migrate(WorldGenerator.create(Random(1)))
        assertEquals("parche", fresh.equippedBall)
        assertTrue(Balls.unlocked(fresh, Balls.def("parche")))
        assertTrue(Balls.unlocked(fresh, Balls.def("patio")))
        assertFalse(Balls.unlocked(fresh, Balls.def("cuero")))
        assertFalse(Balls.unlocked(fresh, Balls.def("dragon")))
    }

    @Test
    fun una_partida_antigua_conserva_el_balon_de_calle() {
        val legacy = WorldGenerator.create(Random(8)).copy(
            equippedBall = "calle",
            seenBalls = emptySet(),
            ballManual = false,
        )
        val loaded = Balls.migrate(legacy)
        assertEquals("calle", loaded.equippedBall)
        assertTrue(Balls.unlocked(loaded, Balls.def("calle")))
        assertTrue(Balls.unlocked(loaded, Balls.def("parche")))
    }

    @Test
    fun equipar_a_mano_no_se_pisa_al_desbloquear_otro() {
        val ready = Balls.migrate(WorldGenerator.create(Random(2))).copy(
            coach = WorldGenerator.create(Random(2)).coach.copy(xp = CareerProgress.xpForLevel(3)),
        )
        val chosen = Balls.equip(ready, "parche")
        val later = Balls.sync(chosen.copy(coach = chosen.coach.copy(xp = CareerProgress.xpForLevel(5))), announce = true)
        assertEquals("parche", later.equippedBall)
        assertTrue(later.ballManual)
        assertTrue(later.ballNotices.isNotEmpty())
        val kept = Balls.acknowledge(later, equipNew = false)
        assertEquals("parche", kept.equippedBall)
        assertTrue(kept.ballNotices.isEmpty())
    }

    @Test
    fun varios_desbloqueos_a_la_vez_quedan_en_un_solo_aviso() {
        val ready = Balls.migrate(WorldGenerator.create(Random(9))).copy(ballManual = true, equippedBall = "parche")
        val later = Balls.sync(ready.copy(coach = ready.coach.copy(xp = CareerProgress.xpForLevel(2))), announce = true)
        assertEquals(listOf("cinta", "remiendos"), later.ballNotices)
        assertEquals("cinta", later.ballNotice)
        val loaded = Balls.migrate(later)
        assertEquals(listOf("cinta", "remiendos"), loaded.ballNotices)
    }

    @Test
    fun un_balon_de_liga_sigue_abierto_tras_bajar_de_categoria() {
        val saved = Balls.migrate(WorldGenerator.create(Random(3))).copy(
            seenBalls = setOf("parche", "calle", "patio", "autonomica"),
            equippedBall = "autonomica",
            ballManual = true,
            ballNotice = "goma",
            ballNotices = listOf("goma"),
        )
        assertFalse(Balls.earned(saved, Balls.def("autonomica")))
        assertTrue(Balls.unlocked(saved, Balls.def("autonomica")))
        val loaded = Balls.migrate(saved)
        assertTrue("autonomica" in loaded.seenBalls)
        assertEquals("goma", loaded.ballNotice)
        assertEquals(listOf("goma"), loaded.ballNotices)
        assertEquals("autonomica", loaded.equippedBall)
    }

    @Test
    fun una_partida_antigua_conserva_el_balon_equipado_y_el_aviso() {
        val legacy = WorldGenerator.create(Random(4)).copy(
            seenBalls = emptySet(),
            equippedBall = "autonomica",
            ballManual = true,
            ballNotice = "goma",
        )
        val loaded = Balls.migrate(legacy)
        assertTrue(Balls.unlocked(loaded, Balls.def("autonomica")))
        assertTrue("autonomica" in loaded.seenBalls)
        assertEquals("goma", loaded.ballNotice)
        assertEquals("autonomica", loaded.equippedBall)
    }

    @Test
    fun la_coleccion_tiene_los_veintiocho_balones() {
        assertEquals(28, Balls.catalog.size)
        assertEquals(10, Balls.catalog.count { it.category == BallCategory.MATERIALES })
        assertEquals(6, Balls.catalog.count { it.category == BallCategory.MULTICOLOR })
        assertEquals(6, Balls.catalog.count { it.category == BallCategory.ESPECIALES })
        assertEquals(6, Balls.catalog.count { it.category == BallCategory.LIGAS })
    }
}
