package es.patio.basket.game.career

import es.patio.basket.game.model.World
import es.patio.basket.game.userTier
import es.patio.basket.pixel.BallLook
import es.patio.basket.pixel.PixelGrid
import es.patio.basket.pixel.argb
import es.patio.basket.pixel.basketball

data class BallDef(
    val id: String,
    val title: String,
    val line: String,
    val requirement: String,
    val level: Int = 1,
    val tier: Int? = null,
    val look: BallLook,
)

object Balls {
    val catalog: List<BallDef> = listOf(
        BallDef("calle", "Balón de calle", "Gastado, con polvo y costuras oscuras.", "Disponible desde el inicio", look = BallLook(argb(156, 86, 42), argb(92, 48, 24), argb(188, 128, 78), argb(48, 28, 16), argb(118, 62, 30), wear = 0.55, shine = 0.18, rubber = 0.15)),
        BallDef("goma", "Balón de goma", "Exterior, mate y resistente.", "Nivel 3", level = 3, look = BallLook(argb(168, 72, 32), argb(108, 42, 18), argb(196, 108, 62), argb(42, 24, 14), argb(140, 58, 26), wear = 0.12, shine = 0.08, rubber = 0.85)),
        BallDef("composite", "Composite indoor", "Naranja limpio de pabellón.", "Nivel 5", level = 5, look = BallLook(argb(214, 102, 32), argb(148, 58, 16), argb(246, 164, 86), argb(28, 16, 10), argb(186, 82, 26), shine = 0.42, rubber = 0.2)),
        BallDef("cuero", "Cuero premium", "Brillo suave y tacto de partido.", "Nivel 8", level = 8, look = BallLook(argb(176, 78, 28), argb(112, 42, 14), argb(228, 142, 68), argb(32, 16, 10), argb(148, 62, 22), wear = 0.04, shine = 0.62)),
        BallDef("patio", "Liga del Patio", "El balón del barrio.", "Juega en la Liga del Patio", tier = 5, look = BallLook(argb(198, 92, 34), argb(132, 52, 18), argb(236, 148, 74), argb(28, 62, 148), argb(168, 74, 28), wear = 0.08, shine = 0.35, rubber = 0.1, accent = argb(36, 78, 168))),
        BallDef("autonomica", "Liga Autonómica", "Costuras verdes de la autonómica.", "Asciende a Liga Autonómica", tier = 4, look = BallLook(argb(192, 88, 32), argb(128, 50, 18), argb(230, 140, 70), argb(22, 112, 68), argb(164, 70, 26), wear = 0.05, shine = 0.38, rubber = 0.08, accent = argb(28, 128, 78))),
        BallDef("nacional", "Primera Nacional", "Costuras granates de categoría.", "Asciende a Primera Nacional", tier = 3, look = BallLook(argb(184, 74, 30), argb(120, 40, 16), argb(224, 126, 64), argb(148, 28, 42), argb(156, 60, 24), wear = 0.03, shine = 0.45, rubber = 0.05, accent = argb(156, 32, 46))),
        BallDef("plata", "División de Plata", "Costuras plateadas.", "Asciende a División de Plata", tier = 2, look = BallLook(argb(198, 104, 48), argb(140, 66, 28), argb(236, 164, 96), argb(198, 204, 214), argb(170, 86, 40), shine = 0.55, accent = argb(210, 216, 226))),
        BallDef("oro", "División de Oro", "Costuras doradas de élite.", "Asciende a División de Oro", tier = 1, look = BallLook(argb(176, 78, 26), argb(112, 42, 14), argb(226, 136, 62), argb(232, 184, 64), argb(150, 64, 22), shine = 0.7, accent = argb(236, 190, 72))),
        BallDef("magna", "Liga Magna", "El balón legendario de la cima.", "Llega a la Liga Magna", tier = 0, look = BallLook(argb(78, 36, 26), argb(36, 16, 12), argb(156, 84, 46), argb(242, 198, 78), argb(62, 28, 20), shine = 0.82, accent = argb(255, 214, 96), glow = argb(255, 196, 72))),
    )

    private val cache = mutableMapOf<String, PixelGrid>()

    fun def(id: String): BallDef = catalog.firstOrNull { it.id == id } ?: catalog.first()

    fun unlocked(world: World, ball: BallDef): Boolean {
        val levelOk = CareerProgress.level(world.coach.xp) >= ball.level
        val tierOk = ball.tier == null || world.userTier().index <= ball.tier || world.coach.reachedMagna && ball.tier == 0
        return levelOk && tierOk
    }

    fun sync(world: World, announce: Boolean): World {
        val open = catalog.filter { unlocked(world, it) }
        val fresh = open.filter { it.id !in world.seenBalls }
        val equipped = if (world.equippedBall.isBlank() || catalog.none { it.id == world.equippedBall }) "calle" else world.equippedBall
        val seen = world.seenBalls + open.map { it.id }
        val notice = if (announce) fresh.firstOrNull { it.id != "calle" }?.id else null
        val nextEquip = if (!world.ballManual && fresh.isNotEmpty() && announce) fresh.last().id else equipped
        return world.copy(
            equippedBall = if (world.ballManual) equipped else nextEquip,
            seenBalls = seen,
            ballNotice = notice ?: world.ballNotice,
        )
    }

    fun migrate(world: World): World {
        val synced = sync(world, announce = false)
        return synced.copy(ballNotice = null, seenBalls = catalog.filter { unlocked(synced, it) }.map { it.id }.toSet())
    }

    fun equip(world: World, id: String): World {
        val ball = catalog.firstOrNull { it.id == id } ?: return world
        if (!unlocked(world, ball)) return world.copy(messages = listOf("${ball.title} · ${ball.requirement}") + world.messages)
        return world.copy(equippedBall = ball.id, ballManual = true, ballNotice = null)
    }

    fun acknowledge(world: World, equipNew: Boolean): World {
        val id = world.ballNotice ?: return world
        val equipped = if (equipNew) id else world.equippedBall
        return world.copy(
            equippedBall = equipped,
            ballManual = if (equipNew) true else world.ballManual,
            ballNotice = null,
        )
    }

    fun grid(id: String) = cache.getOrPut(id) { basketball(def(id).look) }
}
