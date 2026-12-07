package es.patio.basket.game.facilities

import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.model.Club
import es.patio.basket.game.model.FacilityLevel
import es.patio.basket.game.model.World
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier

data class FacilityKind(
    val id: String,
    val name: String,
    val effect: String,
)

sealed class UpgradeResult {
    data class Done(val world: World) : UpgradeResult()
    data class Blocked(val reason: String) : UpgradeResult()
}

object Facilities {
    const val MAX_LEVEL: Int = 5

    val kinds: List<FacilityKind> = listOf(
        FacilityKind("pabellon", "Pabellón", "Más aforo, más taquilla y más ventaja de campo."),
        FacilityKind("vestuarios", "Vestuarios", "Recuperan físico y aguantan mejor la moral."),
        FacilityKind("gimnasio", "Gimnasio", "Mejor progresión y menos lesiones."),
        FacilityKind("cantera", "Cantera", "Juveniles de más nivel cada verano."),
        FacilityKind("medico", "Servicios médicos", "Las lesiones duran menos."),
        FacilityKind("tienda", "Tienda", "El toque y la recaudación suben."),
        FacilityKind("ojeadores", "Ojeadores", "Mejor información de potencial y reservas."),
    )

    fun level(club: Club, id: String): Int = site(club, id).level

    fun site(club: Club, id: String): FacilityLevel =
        club.facilities.firstOrNull { it.id == id } ?: FacilityLevel(id)

    fun costFor(tierIndex: Int, nextLevel: Int): Long {
        require(nextLevel in 1..MAX_LEVEL)
        val base = when (nextLevel) {
            1 -> 4_500L
            2 -> 9_500L
            3 -> 18_000L
            4 -> 34_000L
            else -> 58_000L
        }
        return (base * Pyramid.profile(tierIndex).facilityScale).toLong()
    }

    fun upkeep(club: Club, tierIndex: Int): Long {
        val levels = kinds.sumOf { level(club, it.id) }
        if (levels == 0) return 0L
        val scale = Pyramid.profile(tierIndex).facilityScale
        return (levels * 70.0 * scale).toLong()
    }

    fun buildTime(nextLevel: Int): Int = if (nextLevel >= 3) 2 else 0

    fun upgrade(world: World, facilityId: String): UpgradeResult {
        if (kinds.none { it.id == facilityId }) return UpgradeResult.Blocked("Instalación desconocida.")
        val club = world.userClub()
        val current = site(club, facilityId)
        if (current.matchdaysLeft > 0) return UpgradeResult.Blocked("Esa obra ya está en marcha.")
        val next = current.level + 1
        if (next > MAX_LEVEL) return UpgradeResult.Blocked("Ya está al máximo.")
        val tier = world.userTier().index
        val cost = costFor(tier, next)
        if (world.moneyEuros < cost) return UpgradeResult.Blocked("El presupuesto no llega.")
        if (world.board.facilityBudgetLeft < cost) {
            return UpgradeResult.Blocked("El consejo ya no autoriza más obra esta temporada.")
        }
        val wait = buildTime(next)
        val updated = if (wait == 0) {
            current.copy(level = next)
        } else {
            current.copy(pendingLevel = next, matchdaysLeft = wait)
        }
        val facilities = replace(club.facilities, updated)
        val spent = world.setUserBudget(world.moneyEuros - cost).updateUser { it.copy(facilities = facilities) }
        return UpgradeResult.Done(
            spent.copy(
                board = spent.board.copy(facilityBudgetLeft = spent.board.facilityBudgetLeft - cost),
                messages = listOf("${kindName(facilityId)}: obra hacia el nivel $next.") + spent.messages,
            ),
        )
    }

    fun tick(club: Club): Club {
        val next = club.facilities.map { site ->
            if (site.matchdaysLeft <= 0) {
                site
            } else if (site.matchdaysLeft == 1) {
                site.copy(level = site.pendingLevel, pendingLevel = 0, matchdaysLeft = 0)
            } else {
                site.copy(matchdaysLeft = site.matchdaysLeft - 1)
            }
        }
        return club.copy(facilities = next)
    }

    fun starter(tierIndex: Int): List<FacilityLevel> {
        val base = ((5 - tierIndex) / 2).coerceIn(0, 3)
        return kinds.map { kind ->
            val level = when (kind.id) {
                "pabellon" -> base
                "vestuarios", "medico" -> (base - 1).coerceAtLeast(0)
                else -> (base - 2).coerceAtLeast(0)
            }
            FacilityLevel(kind.id, level = level)
        }
    }

    private fun replace(list: List<FacilityLevel>, site: FacilityLevel): List<FacilityLevel> {
        val without = list.filter { it.id != site.id }
        return without + site
    }

    private fun kindName(id: String): String = kinds.first { it.id == id }.name
}

fun Club.facilityLevel(id: String): Int = Facilities.level(this, id)

fun World.updateUser(transform: (Club) -> Club): World {
    return copy(
        tiers = tiers.map { tier ->
            tier.copy(
                clubs = tier.clubs.map { club ->
                    if (club.id == userClubId) transform(club) else club
                },
            )
        },
    )
}
