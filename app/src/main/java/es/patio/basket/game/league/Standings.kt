package es.patio.basket.game.league

import es.patio.basket.game.model.Tier

data class StandingRow(
    val clubId: String,
    val played: Int,
    val wins: Int,
    val losses: Int,
    val draws: Int,
    val pointsFor: Int,
    val pointsAgainst: Int,
) {
    val pointDifference: Int get() = pointsFor - pointsAgainst

    /** 2 puntos por victoria y 1 por empate, al estilo federativo. El simulador no deja empates. */
    val points: Int get() = wins * 2 + draws
}

fun standings(tier: Tier): List<StandingRow> {
    val rows = tier.clubs.associate { club ->
        club.id to Acc(club.id)
    }.toMutableMap()
    val fixtures = tier.fixtures.associateBy { it.id }
    val names = tier.clubs.associate { it.id to it.shortName }
    for (result in tier.results) {
        val fixture = fixtures[result.fixtureId] ?: continue
        val home = rows.getValue(fixture.homeClubId)
        val away = rows.getValue(fixture.awayClubId)
        home.played += 1
        away.played += 1
        home.pointsFor += result.homeScore
        home.pointsAgainst += result.awayScore
        away.pointsFor += result.awayScore
        away.pointsAgainst += result.homeScore
        when {
            result.homeScore > result.awayScore -> {
                home.wins += 1
                away.losses += 1
            }
            result.awayScore > result.homeScore -> {
                away.wins += 1
                home.losses += 1
            }
            else -> {
                home.draws += 1
                away.draws += 1
            }
        }
    }
    return rows.values
        .map { it.toRow() }
        .sortedWith(
            compareByDescending<StandingRow> { it.points }
                .thenByDescending { it.pointDifference }
                .thenByDescending { it.pointsFor }
                .thenBy { names[it.clubId] ?: it.clubId },
        )
}

private class Acc(val clubId: String) {
    var played: Int = 0
    var wins: Int = 0
    var losses: Int = 0
    var draws: Int = 0
    var pointsFor: Int = 0
    var pointsAgainst: Int = 0

    fun toRow(): StandingRow = StandingRow(
        clubId = clubId,
        played = played,
        wins = wins,
        losses = losses,
        draws = draws,
        pointsFor = pointsFor,
        pointsAgainst = pointsAgainst,
    )
}
