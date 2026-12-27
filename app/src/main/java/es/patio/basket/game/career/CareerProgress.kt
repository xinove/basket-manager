package es.patio.basket.game.career

import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.league.UserMove
import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.World
import es.patio.basket.game.userTier

data class LogroDef(
    val id: String,
    val title: String,
    val medal: String,
    val target: Long,
    val knowledge: Int,
    val read: (Coach) -> Long,
)

object CareerProgress {
    val logros: List<LogroDef> = buildList {
        addAll(step("ligas", "Ligas disputadas", listOf(10L to "bronce", 50L to "plata", 100L to "oro")) { it.leaguesPlayed.toLong() })
        addAll(step("victorias", "Victorias", listOf(100L to "bronce", 500L to "plata", 1000L to "oro")) { it.wins.toLong() })
        addAll(step("toques", "Toques", listOf(1_000L to "bronce", 100_000L to "plata", 1_000_000L to "oro")) { it.taps })
        add(LogroDef("ascenso", "Primer ascenso", "bronce", 1, 2) { it.promotions.toLong() })
        add(LogroDef("magna", "Llegar a la Liga Magna", "oro", 1, 3) { if (it.reachedMagna) 1 else 0 })
        add(LogroDef("estrella", "Fichar una estrella", "plata", 1, 2) { if (it.starSigned) 1 else 0 })
        add(LogroDef("subasta", "Ganar una subasta", "bronce", 1, 1) { if (it.auctionWon) 1 else 0 })
        add(LogroDef("venta", "Venta grande", "plata", 1, 2) { if (it.bigSale) 1 else 0 })
        add(LogroDef("quinteto", "Quinteto por encima de 100", "oro", 100, 3) { it.bestLineup.toLong() })
        add(LogroDef("cantera", "Debut de un canterano", "bronce", 1, 1) { if (it.youthDebut) 1 else 0 })
        add(LogroDef("destitucion", "Sobrevivir a una destitución", "plata", 1, 2) { if (it.survivedFiring) 1 else 0 })
        Pyramid.tiers.forEach { tier ->
            add(LogroDef("campeon-${tier.index}", "Campeón de ${tier.name}", "oro", 1, 3) {
                if (tier.index in it.championTiers) 1 else 0
            })
        }
    }

    fun level(xp: Int): Int {
        var rank = 1
        var need = 2
        var left = xp.coerceAtLeast(0)
        while (left >= need && rank < 60) {
            left -= need
            rank += 1
            need += 6
        }
        return rank
    }

    fun xpForLevel(target: Int): Int {
        if (target <= 1) return 0
        var xp = 0
        var need = 2
        var rank = 1
        while (rank < target) {
            xp += need
            rank += 1
            need += 6
        }
        return xp
    }

    fun levelSpan(xp: Int): Pair<Int, Int> {
        var rank = 1
        var need = 2
        var left = xp.coerceAtLeast(0)
        while (left >= need && rank < 60) {
            left -= need
            rank += 1
            need += 6
        }
        return left to need
    }

    fun recordMatch(world: World, won: Boolean, lineup: Int): World {
        val coach = world.coach
        return world.copy(
            coach = coach.copy(
                matches = coach.matches + 1,
                wins = coach.wins + if (won) 1 else 0,
                xp = coach.xp + if (won) 6 else 2,
                bestLineup = maxOf(coach.bestLineup, lineup),
            ),
        )
    }

    fun recordTap(world: World): World = world.copy(coach = world.coach.copy(taps = world.coach.taps + 1))

    fun recordSeason(coach: Coach, moved: UserMove, position: Int, newTier: Int, oldTier: Int, fired: Boolean): Coach {
        val champion = position == 1
        return coach.copy(
            xp = coach.xp + 8 + (if (moved == UserMove.ASCENSO) 30 else 0) + (if (champion) 40 else 0),
            promotions = coach.promotions + if (moved == UserMove.ASCENSO) 1 else 0,
            titles = coach.titles + if (champion) 1 else 0,
            leaguesPlayed = coach.leaguesPlayed + 1,
            firings = coach.firings + if (fired) 1 else 0,
            reachedMagna = coach.reachedMagna || newTier == 0,
            championTiers = if (champion) coach.championTiers + oldTier else coach.championTiers,
        )
    }

    fun sync(world: World): World {
        val fresh = logros.filter { logro -> logro.id !in world.coach.logros && logro.read(world.coach) >= logro.target }
        if (fresh.isEmpty()) return world
        val knowledge = fresh.sumOf { it.knowledge }
        return world.copy(
            coach = world.coach.copy(
                logros = world.coach.logros + fresh.map { it.id },
                knowledge = world.coach.knowledge + knowledge,
            ),
            toast = "Logro: ${fresh.first().title}",
            messages = listOf("Logro desbloqueado: ${fresh.joinToString { it.title }}.") + world.messages,
        )
    }

    private fun step(prefix: String, title: String, steps: List<Pair<Long, String>>, read: (Coach) -> Long): List<LogroDef> {
        return steps.map { (target, medal) ->
            val knowledge = when (medal) {
                "oro" -> 3
                "plata" -> 2
                else -> 1
            }
            LogroDef("${prefix}-$target", "$title $target", medal, target, knowledge, read)
        }
    }
}
