package es.patio.basket.game.career

import es.patio.basket.game.model.World
import es.patio.basket.game.userTier

enum class BallCategory(val label: String) {
    MATERIALES("Materiales"),
    MULTICOLOR("Multicolor"),
    ESPECIALES("Especiales"),
    LIGAS("Ligas"),
}

data class BallDef(
    val id: String,
    val title: String,
    val line: String,
    val requirement: String,
    val category: BallCategory,
    val level: Int = 1,
    val tier: Int? = null,
)

object Balls {
    const val STARTER = "parche"
    const val LEGACY_STARTER = "calle"

    val catalog: List<BallDef> = listOf(
        BallDef("parche", "Balón con parche", "Cuero gastado con un parche cosido a mano.", "Disponible desde el inicio", BallCategory.MATERIALES),
        BallDef("cinta", "Balón de cinta americana", "Sujeto con tiras de cinta plateada.", "Nivel 2", BallCategory.MATERIALES, level = 2),
        BallDef("remiendos", "Balón remendado", "Costuras rehechas y parches desiguales.", "Nivel 2", BallCategory.MATERIALES, level = 2),
        BallDef("calle", "Balón de calle", "Gastado, de cuero usado y costuras oscuras.", "Nivel 3", BallCategory.MATERIALES, level = 3),
        BallDef("descascarillado", "Balón descascarillado", "La pintura se cae a placas.", "Nivel 3", BallCategory.MATERIALES, level = 3),
        BallDef("barro", "Balón embarrado", "Manchado de tierra y partido de patio.", "Nivel 4", BallCategory.MATERIALES, level = 4),
        BallDef("viejo", "Balón del trastero", "Rojo y amarillo, olvidado y reseco.", "Nivel 4", BallCategory.MATERIALES, level = 4),
        BallDef("goma", "Balón de goma", "Exterior, mate y de goma naranja.", "Nivel 5", BallCategory.MATERIALES, level = 5),
        BallDef("composite", "Composite indoor", "Naranja limpio de pabellón.", "Nivel 7", BallCategory.MATERIALES, level = 7),
        BallDef("cuero", "Cuero premium", "Cuero oscuro con brillo de partido.", "Nivel 9", BallCategory.MATERIALES, level = 9),
        BallDef("retro", "Retro 90", "Paneles turquesa, naranja y amarillo.", "Nivel 6", BallCategory.MULTICOLOR, level = 6),
        BallDef("tricolor", "Tricolor", "Rojo, blanco y azul de competición.", "Nivel 8", BallCategory.MULTICOLOR, level = 8),
        BallDef("tropical", "Tropical", "Ondas verdes, amarillas y turquesa.", "Nivel 10", BallCategory.MULTICOLOR, level = 10),
        BallDef("grafiti", "Grafiti", "Negro con salpicaduras de pintura.", "Nivel 11", BallCategory.MULTICOLOR, level = 11),
        BallDef("neon", "Neón", "Negro con manchas flúor.", "Nivel 13", BallCategory.MULTICOLOR, level = 13),
        BallDef("arcoiris", "Arcoíris", "Gajos de todos los colores.", "Nivel 15", BallCategory.MULTICOLOR, level = 15),
        BallDef("madera", "Madera", "Vetas de madera barnizada.", "Nivel 7", BallCategory.ESPECIALES, level = 7),
        BallDef("cesped", "Césped", "Cubierto de hierba de campo.", "Nivel 9", BallCategory.ESPECIALES, level = 9),
        BallDef("hielo", "Hielo", "Cristal azul con grietas de escarcha.", "Nivel 12", BallCategory.ESPECIALES, level = 12),
        BallDef("lava", "Lava", "Roca negra con grietas encendidas.", "Nivel 14", BallCategory.ESPECIALES, level = 14),
        BallDef("galaxia", "Galaxia", "Cielo nocturno y polvo de estrellas.", "Nivel 16", BallCategory.ESPECIALES, level = 16),
        BallDef("dragon", "Dragón", "Escamas verdes y doradas.", "Nivel 18", BallCategory.ESPECIALES, level = 18),
        BallDef("patio", "Liga del Patio", "Mitad naranja y mitad azul marino.", "Juega en la Liga del Patio", BallCategory.LIGAS, tier = 5),
        BallDef("autonomica", "Liga Autonómica", "Blanco y verde de la autonómica.", "Asciende a Liga Autonómica", BallCategory.LIGAS, tier = 4),
        BallDef("nacional", "Primera Nacional", "Granate y crema de categoría.", "Asciende a Primera Nacional", BallCategory.LIGAS, tier = 3),
        BallDef("plata", "División de Plata", "Balón plateado con costuras azuladas.", "Asciende a División de Plata", BallCategory.LIGAS, tier = 2),
        BallDef("oro", "División de Oro", "Balón dorado de élite.", "Asciende a División de Oro", BallCategory.LIGAS, tier = 1),
        BallDef("magna", "Liga Magna", "Negro con costuras doradas y marcas de la cima.", "Llega a la Liga Magna", BallCategory.LIGAS, tier = 0),
    )

    fun def(id: String): BallDef = catalog.firstOrNull { it.id == id } ?: catalog.first()

    fun earned(world: World, ball: BallDef): Boolean {
        val levelOk = CareerProgress.level(world.coach.xp) >= ball.level
        val tierOk = ball.tier == null || world.userTier().index <= ball.tier || (world.coach.reachedMagna && ball.tier == 0)
        return levelOk && tierOk
    }

    fun unlocked(world: World, ball: BallDef): Boolean = ball.id in world.seenBalls || earned(world, ball)

    fun pending(world: World): List<String> =
        (world.ballNotices + listOfNotNull(world.ballNotice)).distinct().filter { id -> catalog.any { it.id == id } }

    fun sync(world: World, announce: Boolean): World {
        val owned = catalog.filter { unlocked(world, it) }
        val fresh = owned.filter { it.id !in world.seenBalls }
        val fallback = if (world.seenBalls.isEmpty() && world.equippedBall == LEGACY_STARTER) LEGACY_STARTER else STARTER
        val equipped = if (world.equippedBall.isBlank() || catalog.none { it.id == world.equippedBall }) fallback else world.equippedBall
        val seen = world.seenBalls + owned.map { it.id } + STARTER
        val announced = fresh.map { it.id }.filter { it != STARTER }
        val notices = if (announce) (pending(world) + announced).distinct() else pending(world)
        val nextEquip = if (!world.ballManual && announced.isNotEmpty() && announce) announced.last() else equipped
        return world.copy(
            equippedBall = if (world.ballManual) equipped else nextEquip,
            seenBalls = seen,
            ballNotice = notices.firstOrNull(),
            ballNotices = notices,
        )
    }

    fun migrate(world: World): World {
        val remembered = buildSet {
            addAll(world.seenBalls)
            if (catalog.any { it.id == world.equippedBall }) add(world.equippedBall)
            if (world.equippedBall == LEGACY_STARTER || LEGACY_STARTER in world.seenBalls) add(LEGACY_STARTER)
        }
        return sync(world.copy(seenBalls = remembered), announce = false)
    }

    fun equip(world: World, id: String): World {
        val ball = catalog.firstOrNull { it.id == id } ?: return world
        if (!unlocked(world, ball)) return world.copy(messages = listOf("${ball.title} · ${ball.requirement}") + world.messages)
        return world.copy(
            equippedBall = ball.id,
            ballManual = true,
            ballNotice = null,
            ballNotices = emptyList(),
            seenBalls = world.seenBalls + ball.id,
        )
    }

    fun acknowledge(world: World, equipNew: Boolean): World {
        val notices = pending(world)
        val id = notices.lastOrNull() ?: return world
        val equipped = if (equipNew) id else world.equippedBall
        return world.copy(
            equippedBall = equipped,
            ballManual = if (equipNew) true else world.ballManual,
            ballNotice = null,
            ballNotices = emptyList(),
        )
    }
}
