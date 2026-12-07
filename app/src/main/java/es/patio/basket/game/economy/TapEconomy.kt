package es.patio.basket.game.economy

import es.patio.basket.game.club.PlayerRanks
import es.patio.basket.game.model.Player
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.rating.tapWeight
import kotlin.math.roundToLong

/**
 * El toque base es pequeño. Cada jugador lo multiplica según su media y su puesto:
 * un base o un pívot de la misma media empuja un poco más el ingreso que un alero.
 */
fun eurosPerTap(players: List<Player>): Long {
    if (players.isEmpty()) return 1L
    val quality = players.sumOf { player ->
        overallOf(player) * tapWeight(player.position) * PlayerRanks.multiplier(player.rank)
    }
    return (2.0 + quality / 13.0).roundToLong().coerceAtLeast(1L)
}
