package es.patio.basket.game.career

import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.match.assignSlot
import es.patio.basket.game.model.Club
import es.patio.basket.game.model.Position
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier

enum class Aide(val id: String, val title: String, val line: String, val gate: Gate) {
    SEGUNDO("segundo", "Segundo entrenador", "Sugiere el quinteto por puestos.", Gate.STAFF),
    FISIO("fisio", "Fisio", "Baja el riesgo de lesión.", Gate.STAFF),
    OJEADOR("ojeador", "Ojeador", "Muestra el potencial real.", Gate.BANDEJA),
    COMMUNITY("community", "Community manager", "Cuida la afición tras ganar en casa.", Gate.BANDEJA),
    DIRECTOR("director", "Director deportivo", "Avisa de contratos que acaban.", Gate.ARBOL),
    AUTOTOQUE("autotoque", "Auto-toque", "Suma un poco al simular la jornada.", Gate.MERCADO),
}

object Staff {
    const val MAX: Int = 3

    fun rank(world: World, aide: Aide): Int = world.staff[aide.id] ?: 0

    fun hireCost(next: Int): Long = 1_800L * next

    fun salary(world: World): Long = world.staff.values.sum().toLong() * 40L

    fun injuryScale(world: World): Double = when (rank(world, Aide.FISIO)) {
        0 -> 1.0
        1 -> 0.82
        2 -> 0.68
        else -> 0.55
    }

    fun idleTaps(world: World): Int = rank(world, Aide.AUTOTOQUE)

    fun revealsPotential(world: World): Boolean = rank(world, Aide.OJEADOR) >= 1

    fun suggest(club: Club): Club {
        var next = club
        val pool = club.players.toMutableList()
        Position.entries.forEach { role ->
            val best = pool.filter { it.position == role && it.available }.maxByOrNull { matchMedia(it) }
                ?: pool.filter { it.available }.maxByOrNull { matchMedia(it) }
            if (best != null) {
                next = assignSlot(next, role, best.id)
                pool.removeAll { it.id == best.id }
            }
        }
        return next
    }

    fun hire(world: World, aide: Aide): World {
        if (!Unlocks.allows(world, aide.gate)) {
            return world.copy(messages = listOf("${aide.title} · Nivel ${aide.gate.level}") + world.messages)
        }
        val next = rank(world, aide) + 1
        if (next > MAX) return world.copy(messages = listOf("${aide.title} está al máximo.") + world.messages)
        val cost = hireCost(next)
        if (world.moneyEuros < cost) return world.copy(messages = listOf("Contratar cuesta $cost €.") + world.messages)
        return world.setUserBudget(world.moneyEuros - cost).copy(
            staff = world.staff + (aide.id to next),
            messages = listOf("${aide.title} nivel $next.") + world.messages,
        )
    }

    fun afterMatch(world: World, won: Boolean, atHome: Boolean): World {
        var next = world
        val idle = idleTaps(next)
        if (idle > 0) {
            val tap = eurosPerTap(next.userClub().players, next.userTier().index)
            next = next.setUserBudget(next.moneyEuros + tap * idle)
        }
        val pay = salary(next)
        if (pay > 0) next = next.setUserBudget(next.moneyEuros - pay)
        val community = rank(next, Aide.COMMUNITY)
        if (community >= 1 && won && atHome) {
            next = next.updateFans(community)
        }
        if (rank(next, Aide.DIRECTOR) >= 1 && next.userClub().players.any { it.contractYears <= 1 }) {
            next = next.copy(messages = listOf("Hay contratos que acaban esta temporada.") + next.messages)
        }
        return next
    }
}

private fun World.updateFans(delta: Int): World = copy(
    tiers = tiers.map { tier ->
        tier.copy(
            clubs = tier.clubs.map { club ->
                if (club.id == userClubId) club.copy(fans = (club.fans + delta).coerceIn(0, 100)) else club
            },
        )
    },
)
