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
    val potential: Int = 60,
    val form: Int = 50,
    val morale: Int = 100,
    val fitness: Int = 100,
    val injuryMatchdays: Int = 0,
    val contractYears: Int = 2,
) {
    val fullName: String get() = "$firstName $lastName"
    val available: Boolean get() = injuryMatchdays <= 0
}

@Serializable
data class Club(
    val id: String,
    val name: String,
    val shortName: String,
    val city: String,
    val players: List<Player>,
    val tactics: Tactics = Tactics(),
    val budgetEuros: Long = 0,
    val facilities: List<FacilityLevel> = emptyList(),
    val ticketEuros: Int = 0,
    val sponsors: List<SponsorDeal> = emptyList(),
    val fans: Int = 46,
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
    val saveVersion: Int = 1,
    val seasonStarted: Boolean = false,
    val coach: Coach = Coach(),
    val board: BoardDeal = BoardDeal(),
    val freeAgents: List<Player> = emptyList(),
    val offers: List<TransferOffer> = emptyList(),
    val auctions: List<AuctionLot> = emptyList(),
    val jobOffers: List<JobOffer> = emptyList(),
    val cups: List<TierCup> = emptyList(),
    val messages: List<String> = emptyList(),
    val mustTakeJob: Boolean = false,
    val midSeasonOfferYear: Int = -1,
    val marketStamp: String = "",
    val listings: List<SaleListing> = emptyList(),
    val sponsorOffers: List<SponsorOffer> = emptyList(),
    val lastLedger: MatchdayLedger? = null,
)
