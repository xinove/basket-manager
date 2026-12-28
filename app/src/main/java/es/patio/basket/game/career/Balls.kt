package es.patio.basket.game.career

import es.patio.basket.game.model.World
import es.patio.basket.game.userTier

data class BallDef(
    val id: String,
    val title: String,
    val line: String,
    val requirement: String,
    val level: Int = 1,
    val tier: Int? = null,
)

object Balls {
    val catalog: List<BallDef> = listOf(
        BallDef("calle", "Balón de calle", "Gastado, de cuero usado y costuras oscuras.", "Disponible desde el inicio"),
        BallDef("goma", "Balón de goma", "Exterior, mate y de goma naranja.", "Nivel 3", level = 3),
        BallDef("composite", "Composite indoor", "Naranja limpio de pabellón.", "Nivel 5", level = 5),
        BallDef("cuero", "Cuero premium", "Cuero oscuro con brillo de partido.", "Nivel 8", level = 8),
        BallDef("patio", "Liga del Patio", "Mitad naranja y mitad azul marino.", "Juega en la Liga del Patio", tier = 5),
        BallDef("autonomica", "Liga Autonómica", "Blanco y verde de la autonómica.", "Asciende a Liga Autonómica", tier = 4),
        BallDef("nacional", "Primera Nacional", "Granate y crema de categoría.", "Asciende a Primera Nacional", tier = 3),
        BallDef("plata", "División de Plata", "Balón plateado con costuras azuladas.", "Asciende a División de Plata", tier = 2),
        BallDef("oro", "División de Oro", "Balón dorado de élite.", "Asciende a División de Oro", tier = 1),
        BallDef("magna", "Liga Magna", "Negro con costuras doradas y marcas de la cima.", "Llega a la Liga Magna", tier = 0),
    )

    fun def(id: String): BallDef = catalog.firstOrNull { it.id == id } ?: catalog.first()

    fun earned(world: World, ball: BallDef): Boolean {
        val levelOk = CareerProgress.level(world.coach.xp) >= ball.level
        val tierOk = ball.tier == null || world.userTier().index <= ball.tier || (world.coach.reachedMagna && ball.tier == 0)
        return levelOk && tierOk
    }

    fun unlocked(world: World, ball: BallDef): Boolean = ball.id in world.seenBalls || earned(world, ball)

    fun sync(world: World, announce: Boolean): World {
        val owned = catalog.filter { unlocked(world, it) }
        val fresh = owned.filter { it.id !in world.seenBalls }
        val equipped = if (world.equippedBall.isBlank() || catalog.none { it.id == world.equippedBall }) "calle" else world.equippedBall
        val seen = world.seenBalls + owned.map { it.id } + "calle"
        val notice = if (announce) fresh.firstOrNull { it.id != "calle" }?.id ?: world.ballNotice else world.ballNotice
        val nextEquip = if (!world.ballManual && fresh.isNotEmpty() && announce) fresh.last().id else equipped
        return world.copy(
            equippedBall = if (world.ballManual) equipped else nextEquip,
            seenBalls = seen,
            ballNotice = notice,
        )
    }

    fun migrate(world: World): World = sync(world, announce = false)

    fun equip(world: World, id: String): World {
        val ball = catalog.firstOrNull { it.id == id } ?: return world
        if (!unlocked(world, ball)) return world.copy(messages = listOf("${ball.title} · ${ball.requirement}") + world.messages)
        return world.copy(equippedBall = ball.id, ballManual = true, ballNotice = null, seenBalls = world.seenBalls + ball.id)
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
}
