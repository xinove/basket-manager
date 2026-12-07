package es.patio.basket.game.match

import es.patio.basket.game.model.Club
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import es.patio.basket.game.rating.matchMedia
import kotlin.math.roundToInt

data class CourtSlot(val role: Position, val player: Player)

const val STAR_MEDIA = 90
const val STAR_BONUS = 6
const val OUT_OF_POSITION = 0.82

fun positionFactor(role: Position, player: Player): Double =
    if (player.position == role) 1.0 else OUT_OF_POSITION

fun courtSlots(club: Club): List<CourtSlot> {
    val byId = club.players.associateBy { it.id }
    val manual = club.manualLineup
    if (manual.size == Position.entries.size && manual.distinct().size == manual.size && manual.all { it in byId }) {
        return Position.entries.mapIndexed { index, role -> CourtSlot(role, byId.getValue(manual[index])) }
    }
    return autoSlots(club)
}

fun playingSlots(club: Club): List<CourtSlot> {
    val intended = courtSlots(club)
    val eligible = club.players.filter { it.available && !it.resting }.toMutableList()
    return intended.map { slot ->
        val keep = slot.player.available && !slot.player.resting && eligible.any { it.id == slot.player.id }
        val player = if (keep) {
            eligible.removeAll { it.id == slot.player.id }
            slot.player
        } else {
            val sub = eligible.filter { it.position == slot.role }.maxByOrNull { matchMedia(it) }
                ?: eligible.maxByOrNull { matchMedia(it) }
            if (sub != null) eligible.remove(sub)
            sub ?: slot.player
        }
        CourtSlot(slot.role, player)
    }
}

fun startingFive(club: Club): List<Player> = playingSlots(club).map { it.player }

fun lineupScore(slots: List<CourtSlot>): Int {
    if (slots.isEmpty()) return 0
    val average = slots.map { slot -> matchMedia(slot.player) * positionFactor(slot.role, slot.player) }.average()
    val bonus = slots.sumOf { slot ->
        if (matchMedia(slot.player) >= STAR_MEDIA) {
            if (slot.player.position == slot.role) STAR_BONUS else STAR_BONUS / 2
        } else {
            0
        }
    }
    return (average + bonus).roundToInt().coerceIn(0, 110)
}

fun lineupScore(club: Club): Int = lineupScore(playingSlots(club))

fun benchScore(club: Club): Int {
    val playing = playingSlots(club).map { it.player.id }.toSet()
    val bench = club.players.filter { it.id !in playing }
    if (bench.isEmpty()) return 0
    return bench.map { matchMedia(it) }.average().roundToInt().coerceIn(0, 100)
}

fun assignSlot(club: Club, role: Position, playerId: String): Club {
    if (club.players.none { it.id == playerId }) return club
    val ids = courtSlots(club).map { it.player.id }.toMutableList()
    if (ids.size < Position.entries.size) return club
    val index = role.ordinal
    val from = ids.indexOf(playerId)
    if (from == index) return club
    if (from >= 0) {
        val displaced = ids[index]
        ids[index] = playerId
        ids[from] = displaced
    } else {
        ids[index] = playerId
    }
    return club.copy(manualLineup = ids)
}

private fun autoSlots(club: Club): List<CourtSlot> {
    val eligible = club.players.filter { it.available && !it.resting }
    val pool = when {
        eligible.size >= 5 -> eligible
        club.players.any { it.available } -> club.players.filter { it.available }
        else -> club.players
    }.toMutableList()
    val chosen = mutableListOf<Player>()
    for (role in Position.entries) {
        val best = pool.filter { it.position == role }.maxByOrNull { matchMedia(it) }
            ?: pool.maxByOrNull { matchMedia(it) }
        if (best != null) {
            chosen += best
            pool.remove(best)
        }
    }
    return Position.entries.mapIndexedNotNull { index, role ->
        chosen.getOrNull(index)?.let { CourtSlot(role, it) }
    }
}
