package es.patio.basket.game.club

import es.patio.basket.game.model.Player
import es.patio.basket.game.rating.overallOf

object PlayerRanks {
    const val MAX: Int = 8

    fun name(rank: Int): String = when (rank.coerceIn(1, MAX)) {
        1 -> "Cantera"
        2 -> "Provincial"
        3 -> "Nacional"
        4 -> "Federativo"
        5 -> "Honor"
        6 -> "Élite"
        7 -> "Estrella"
        else -> "Leyenda"
    }

    fun multiplier(rank: Int): Double = 1.0 + (rank.coerceIn(1, MAX) - 1) * 0.35

    fun cost(player: Player): Long? {
        if (player.rank >= MAX) return null
        val overall = overallOf(player)
        return (180L * player.rank * player.rank * overall / 35L).coerceAtLeast(250L)
    }

    fun squadRank(players: List<Player>): Int = players.sumOf { it.rank.coerceAtLeast(1) }
}
