package es.patio.basket.game.match

import es.patio.basket.game.model.Club
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import es.patio.basket.game.rating.overallOf

fun startingFive(club: Club): List<Player> {
    val healthy = club.players.filter { it.available }
    val pool = if (healthy.size >= 5) healthy else club.players
    val remaining = pool.toMutableList()
    val chosen = mutableListOf<Player>()
    for (position in Position.entries) {
        val best = remaining
            .filter { it.position == position }
            .maxByOrNull { overallOf(it) }
        if (best != null) {
            chosen += best
            remaining.remove(best)
        }
    }
    if (chosen.size < 5) {
        chosen += remaining.sortedByDescending { overallOf(it) }.take(5 - chosen.size)
    }
    return chosen.take(5)
}
