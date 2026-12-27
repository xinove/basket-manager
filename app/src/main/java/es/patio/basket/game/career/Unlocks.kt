package es.patio.basket.game.career

import es.patio.basket.game.model.World
import es.patio.basket.game.userClub

enum class Gate(val level: Int, val title: String, val line: String) {
    ENTRADAS(2, "Precio de entrada", "Ajusta la taquilla antes de cada partido."),
    MERCADO(3, "Mercado", "Ficha agentes libres y pon jugadores a la venta."),
    OBRAS(4, "Obras", "Mejora el pabellón y los vestuarios."),
    STAFF(4, "Ayudantes", "Contrata gente que te eche una mano."),
    BANDEJA(5, "Bandeja", "Ofertas y patrocinios llegan al buzón."),
    OBRAS_MAS(6, "Más instalaciones", "Gimnasio, médico, tienda, cantera y ojeadores."),
    ARBOL(6, "Árbol del míster", "Gasta el conocimiento en el árbol."),
    SUBASTAS(7, "Subastas", "Puja por jugadores en lote."),
    CANJES(8, "Canjes", "Negocia cambios con otros clubes."),
    BANQUILLOS(10, "Otros banquillos", "Te llaman de otros clubes."),
}

object Unlocks {
    fun allows(world: World, gate: Gate): Boolean = CareerProgress.level(world.coach.xp) >= gate.level

    fun announce(beforeXp: Int, world: World): World {
        val from = CareerProgress.level(beforeXp)
        val to = CareerProgress.level(world.coach.xp)
        if (to <= from) return world
        val next = Gate.entries
            .filter { it.level in (from + 1)..to && it.name !in world.seenUnlocks }
            .minByOrNull { it.level }
            ?: return world
        return world.copy(unlockNotice = next.name)
    }

    fun acknowledge(world: World, id: String): World {
        val seen = world.seenUnlocks + id
        val pending = Gate.entries
            .filter { it.level <= CareerProgress.level(world.coach.xp) && it.name !in seen }
            .minByOrNull { it.level }
        return world.copy(unlockNotice = pending?.name, seenUnlocks = seen)
    }

    fun migrate(world: World): World {
        var floor = CareerProgress.level(world.coach.xp)
        if (world.coach.matches >= 1) floor = maxOf(floor, 2)
        val built = world.userClub().facilities.any { it.level > 0 }
        if (built || world.listings.isNotEmpty()) floor = maxOf(floor, 4)
        if (world.userClub().sponsors.isNotEmpty() || world.sponsorOffers.isNotEmpty()) floor = maxOf(floor, 5)
        if (world.coach.seasons >= 1 || world.coach.matches >= 10) floor = maxOf(floor, 6)
        if (world.coach.matches >= 16) floor = maxOf(floor, 7)
        if (world.coach.matches >= 22) floor = maxOf(floor, 8)
        if (world.jobOffers.isNotEmpty() || world.coach.clubsCoached > 1 || world.coach.matches >= 28) {
            floor = maxOf(floor, 10)
        }
        val xp = maxOf(world.coach.xp, CareerProgress.xpForLevel(floor))
        val level = CareerProgress.level(xp)
        val seen = world.seenUnlocks + Gate.entries.filter { it.level <= level }.map { it.name }
        val tutorialDone = world.tutorialDone || world.coach.matches > 0 || world.coach.seasons > 0
        val wait = if (world.nextEventIn in 2..5) world.nextEventIn else 3
        return world.copy(
            coach = world.coach.copy(xp = xp),
            seenUnlocks = seen,
            unlockNotice = null,
            tutorialDone = tutorialDone,
            nextEventIn = wait,
        )
    }
}
