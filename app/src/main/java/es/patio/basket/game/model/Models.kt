package es.patio.basket.game.model

import kotlinx.serialization.Serializable

@Serializable
enum class Position(val label: String) {
    BASE("Base"),
    ESCOLTA("Escolta"),
    ALERO("Alero"),
    ALA_PIVOT("Ala-pívot"),
    PIVOT("Pívot"),
}

@Serializable
enum class Pace(val label: String) {
    LENTO("Lento"),
    MEDIO("Medio"),
    RAPIDO("Rápido"),
}

@Serializable
enum class DefenseStyle(val label: String) {
    INDIVIDUAL("Individual"),
    ZONA("Zona"),
}

@Serializable
enum class KeyPlay(val label: String) {
    BLOQUEO_DIRECTO("Bloqueo directo"),
    TRANSICION("Transición"),
    TIRO_EXTERIOR("Tiro exterior"),
    JUEGO_INTERIOR("Juego interior"),
}

@Serializable
data class Tactics(
    val pace: Pace = Pace.MEDIO,
    val defense: DefenseStyle = DefenseStyle.INDIVIDUAL,
    val keyPlay: KeyPlay = KeyPlay.BLOQUEO_DIRECTO,
)

@Serializable
data class Player(
    val id: String,
    val firstName: String,
    val lastName: String,
    val position: Position,
    val age: Int,
    val shooting: Int,
    val playmaking: Int,
    val defense: Int,
    val rebounding: Int,
    val athleticism: Int,
    val valueEuros: Long,
    val salaryEuros: Long,
    val rank: Int = 1,
) {
    val fullName: String get() = "$firstName $lastName"
}

@Serializable
data class Club(
    val id: String,
    val name: String,
    val shortName: String,
    val city: String,
    val players: List<Player>,
    val tactics: Tactics = Tactics(),
    val crestId: String = "",
)

@Serializable
data class ClubProgress(
    val xp: Int = 0,
    val pavilionLevel: Int = 0,
    val lockerLevel: Int = 0,
    val sponsorId: String = "",
)

@Serializable
data class Fixture(
    val id: String,
    val round: Int,
    val homeClubId: String,
    val awayClubId: String,
)

@Serializable
data class MatchResult(
    val fixtureId: String,
    val homeScore: Int,
    val awayScore: Int,
)

@Serializable
data class Tier(
    val index: Int,
    val name: String,
    val clubs: List<Club>,
    val fixtures: List<Fixture>,
    val results: List<MatchResult> = emptyList(),
)

@Serializable
data class World(
    val seasonYear: Int,
    val moneyEuros: Long,
    val userClubId: String,
    val tiers: List<Tier>,
    val progress: ClubProgress = ClubProgress(),
    val crestChosen: Boolean = false,
    val lastActiveAtEpochMs: Long = 0L,
)
