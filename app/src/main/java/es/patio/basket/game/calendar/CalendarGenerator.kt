package es.patio.basket.game.calendar

import es.patio.basket.game.model.Fixture

object CalendarGenerator {
    /**
     * Ida y vuelta por el método del círculo. Con un número par de equipos,
     * cada uno juega una vez por jornada, una vez en casa y otra fuera contra cada rival.
     */
    fun doubleRoundRobin(teamIds: List<String>, idPrefix: String): List<Fixture> {
        require(teamIds.size >= 2 && teamIds.size % 2 == 0) {
            "El calendario necesita un número par de equipos y al menos dos."
        }
        require(teamIds.distinct().size == teamIds.size) {
            "Hay identificadores de equipo repetidos."
        }
        val rotation = teamIds.toMutableList()
        val firstLeg = mutableListOf<List<Pair<String, String>>>()
        repeat(teamIds.size - 1) { roundIndex ->
            val pairings = mutableListOf<Pair<String, String>>()
            for (index in 0 until teamIds.size / 2) {
                val left = rotation[index]
                val right = rotation[teamIds.size - 1 - index]
                pairings += if ((roundIndex + index) % 2 == 0) {
                    left to right
                } else {
                    right to left
                }
            }
            firstLeg += pairings
            val fixed = rotation.first()
            val rest = rotation.drop(1).toMutableList()
            val carried = rest.removeAt(rest.lastIndex)
            rest.add(0, carried)
            rotation.clear()
            rotation += fixed
            rotation += rest
        }
        val fixtures = mutableListOf<Fixture>()
        firstLeg.forEachIndexed { roundIndex, pairings ->
            pairings.forEachIndexed { gameIndex, (home, away) ->
                fixtures += Fixture(
                    id = "$idPrefix-r${roundIndex + 1}-$gameIndex",
                    round = roundIndex + 1,
                    homeClubId = home,
                    awayClubId = away,
                )
            }
        }
        val offset = firstLeg.size
        firstLeg.forEachIndexed { roundIndex, pairings ->
            pairings.forEachIndexed { gameIndex, (home, away) ->
                fixtures += Fixture(
                    id = "$idPrefix-r${offset + roundIndex + 1}-$gameIndex",
                    round = offset + roundIndex + 1,
                    homeClubId = away,
                    awayClubId = home,
                )
            }
        }
        return fixtures
    }
}
