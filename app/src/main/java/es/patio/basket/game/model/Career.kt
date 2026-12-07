package es.patio.basket.game.model

import kotlinx.serialization.Serializable

@Serializable
data class FacilityLevel(
    val id: String,
    val level: Int = 0,
    val pendingLevel: Int = 0,
    val matchdaysLeft: Int = 0,
)

@Serializable
data class Coach(
    val name: String = "Jesús",
    val reputation: Int = 8,
    val xp: Int = 0,
    val knowledge: Int = 0,
    val unlocked: Set<String> = emptySet(),
    val seasons: Int = 0,
    val salaryPerSeason: Long = 4_200,
    val contractYears: Int = 2,
    val personalEuros: Long = 800,
    val matches: Int = 0,
    val wins: Int = 0,
    val promotions: Int = 0,
    val titles: Int = 0,
    val taps: Long = 0,
    val bestLineup: Int = 0,
    val leaguesPlayed: Int = 0,
    val clubsCoached: Int = 1,
    val firings: Int = 0,
    val survivedFiring: Boolean = false,
    val starSigned: Boolean = false,
    val auctionWon: Boolean = false,
    val bigSale: Boolean = false,
    val youthDebut: Boolean = false,
    val reachedMagna: Boolean = false,
    val championTiers: Set<Int> = emptySet(),
    val logros: Set<String> = emptySet(),
)

@Serializable
data class BoardObjective(
    val description: String,
    val maxPosition: Int,
)

@Serializable
data class BoardDeal(
    val yearsLeft: Int = 2,
    val objectives: List<BoardObjective> = emptyList(),
    val facilityBudgetLeft: Long = 0,
    val facilityBudgetGranted: Long = 0,
    val confidence: Int = 55,
)

@Serializable
enum class OfferStatus { PENDIENTE, CONTRAOFERTA, ACEPTADA, RECHAZADA }

@Serializable
data class TransferOffer(
    val id: String,
    val bidderClubId: String,
    val ownerClubId: String,
    val playerId: String,
    val fee: Long,
    val salaryPerSeason: Long,
    val years: Int,
    val tradePlayerId: String? = null,
    val status: OfferStatus = OfferStatus.PENDIENTE,
    val counterFee: Long? = null,
    val counterSalary: Long? = null,
    val roundsLeft: Int = 4,
)

@Serializable
data class AuctionLot(
    val id: String,
    val player: Player,
    val sellerClubId: String?,
    val reserveEuros: Long,
    val bidEuros: Long = 0,
    val leaderClubId: String? = null,
    val incrementEuros: Long,
    val roundsLeft: Int,
    val held: Boolean = false,
)

@Serializable
data class JobOffer(
    val id: String,
    val clubId: String,
    val clubName: String,
    val tierIndex: Int,
    val tierName: String,
    val years: Int,
    val objectives: List<BoardObjective>,
    val roundsLeft: Int = 4,
    val salaryPerSeason: Long = 4_200,
)

@Serializable
data class CupTie(
    val id: String,
    val round: Int,
    val homeClubId: String,
    val awayClubId: String,
    val homeScore: Int = -1,
    val awayScore: Int = -1,
)

@Serializable
data class TierCup(
    val tierIndex: Int,
    val ties: List<CupTie> = emptyList(),
    val currentRound: Int = 1,
    val championClubId: String? = null,
)

enum class TransferWindow { PRETEMPORADA, INVIERNO, CERRADO }

@Serializable
data class SaleListing(
    val playerId: String,
    val askingPrice: Long,
    val asAuction: Boolean = false,
)

@Serializable
enum class SponsorSlot { CAMISETA, VALLAS, NAMING }

@Serializable
enum class SponsorClause { NINGUNA, TOP_4, ASCENSO }

@Serializable
data class SponsorOffer(
    val id: String,
    val brand: String,
    val slot: SponsorSlot,
    val perMatchday: Long,
    val winBonus: Long,
    val seasons: Int,
    val clause: SponsorClause,
    val roundsLeft: Int = 4,
)

@Serializable
data class SponsorDeal(
    val brand: String,
    val slot: SponsorSlot,
    val perMatchday: Long,
    val winBonus: Long,
    val seasonsLeft: Int,
    val clause: SponsorClause,
)

@Serializable
data class MatchdayLedger(
    val round: Int,
    val opponent: String,
    val atHome: Boolean,
    val pointsFor: Int,
    val pointsAgainst: Int,
    val won: Boolean,
    val ticketPrice: Int,
    val attendance: Int,
    val capacity: Int,
    val tickets: Long,
    val merch: Long,
    val prize: Long,
    val sponsor: Long,
    val wages: Long,
    val travel: Long,
    val upkeep: Long,
) {
    val income: Long get() = tickets + merch + prize + sponsor
    val costs: Long get() = wages + travel + upkeep
    val net: Long get() = income - costs
}

enum class SkillBranch(val label: String) {
    TACTICA("Táctica"),
    DESARROLLO("Desarrollo"),
    MERCADO("Mercado"),
    VESTUARIO("Vestuario"),
    ECONOMIA("Economía"),
}
