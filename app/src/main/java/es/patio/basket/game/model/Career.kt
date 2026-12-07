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

enum class SkillBranch(val label: String) {
    TACTICA("Táctica"),
    DESARROLLO("Desarrollo"),
    MERCADO("Mercado"),
    VESTUARIO("Vestuario"),
    ECONOMIA("Economía"),
}
