package es.patio.basket.game.model

import kotlinx.serialization.Serializable

@Serializable
enum class InjuryKind(val label: String) {
    CONTRACTURA("Contractura"),
    SOBRECARGA("Sobrecarga"),
    ESGUINCE("Esguince"),
    CONTUSION("Contusión"),
    ROTURA("Rotura"),
}

enum class InjurySeverity(val label: String) {
    LEVE("Leve"),
    MODERADA("Moderada"),
    GRAVE("Grave"),
}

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
    val injuryKind: InjuryKind? = null,
    val suspendedMatchdays: Int = 0,
    val resting: Boolean = false,
    val minutesLast: Int = 0,
    val formTrend: Int = 0,
    val contractYears: Int = 2,
) {
    val fullName: String get() = "$firstName $lastName"
    val available: Boolean get() = injuryMatchdays <= 0 && suspendedMatchdays <= 0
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
    val manualLineup: List<String> = emptyList(),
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
    val weeklyReports: List<WeeklyReport> = emptyList(),
    val retirements: List<RetirementNote> = emptyList(),
    val toast: String? = null,
    val haptics: Boolean = true,
    val tutorialStep: Int = 0,
    val tutorialDone: Boolean = false,
    val unlockNotice: String? = null,
    val seenUnlocks: Set<String> = emptySet(),
    val staff: Map<String, Int> = emptyMap(),
    val colorPreset: Int = -1,
    val avatarSeed: Int = 0,
    val events: List<ClubNotice> = emptyList(),
    val seenEvents: Set<String> = emptySet(),
    val nextEventIn: Int = 0,
    val pendingEventId: String? = null,
    val eventCooldowns: Map<String, Int> = emptyMap(),
    val lastEventKind: String? = null,
    val equippedBall: String = "calle",
    val ballManual: Boolean = false,
    val seenBalls: Set<String> = emptySet(),
    val ballNotice: String? = null,
    val ballNotices: List<String> = emptyList(),
)

@Serializable
data class ClubNotice(
    val id: String,
    val kind: String,
    val title: String,
    val body: String,
    val round: Int,
    val seasonYear: Int,
    val choiceA: String? = null,
    val choiceB: String? = null,
    val resolved: Boolean = true,
    val read: Boolean = false,
    val effect: String = "",
    val effectB: String = "",
    val good: Boolean = true,
)

@Serializable
data class RetirementNote(
    val id: String,
    val seasonYear: Int,
    val playerId: String,
    val playerName: String,
    val age: Int,
    val clubId: String,
    val clubName: String,
    val idol: Boolean = false,
    val announced: Boolean = false,
    val read: Boolean = false,
)

@Serializable
data class InjuryLine(
    val playerName: String,
    val kindLabel: String,
    val severityLabel: String,
    val matchdays: Int,
    val because: String,
)

@Serializable
data class FormLine(
    val playerName: String,
    val mediaBefore: Int,
    val mediaAfter: Int,
    val reason: String,
)

@Serializable
data class WeeklyReport(
    val id: String,
    val round: Int,
    val seasonYear: Int,
    val injuries: List<InjuryLine> = emptyList(),
    val recoveries: List<String> = emptyList(),
    val rises: List<FormLine> = emptyList(),
    val drops: List<FormLine> = emptyList(),
    val warnings: List<String> = emptyList(),
    val notices: List<String> = emptyList(),
    val read: Boolean = false,
)
