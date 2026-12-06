package es.patio.basket.game

import es.patio.basket.game.model.Club
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import es.patio.basket.game.model.Tactics

internal fun testPlayer(clubId: String, position: Position, index: Int, rating: Int): Player = Player(
    id = "$clubId-${position.name}-$index",
    firstName = "Hugo",
    lastName = "$clubId$index",
    position = position,
    age = 24,
    shooting = rating,
    playmaking = rating,
    defense = rating,
    rebounding = rating,
    athleticism = rating,
    valueEuros = 10_000,
    salaryEuros = 8_000,
)

internal fun testClub(id: String, rating: Int = 60, tactics: Tactics = Tactics()): Club {
    val players = Position.entries.flatMap { position ->
        (0 until 2).map { index -> testPlayer(id, position, index, rating) }
    }
    return Club(
        id = id,
        name = "Club $id",
        shortName = id,
        city = "Ciudad",
        players = players,
        tactics = tactics,
    )
}
