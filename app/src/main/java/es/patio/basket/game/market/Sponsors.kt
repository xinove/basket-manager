package es.patio.basket.game.market

import es.patio.basket.game.economy.sponsorMatchIncome
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.model.SponsorClause
import es.patio.basket.game.model.SponsorDeal
import es.patio.basket.game.model.SponsorOffer
import es.patio.basket.game.model.SponsorSlot
import es.patio.basket.game.model.World
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import kotlin.random.Random

object Sponsors {
    private val brands = listOf(
        "Naranja Fina",
        "Madera Vieja",
        "Patio Cola",
        "Canasta Sur",
        "Roble Radio",
        "Aro de Oro",
        "Cera del Banco",
        "Línea de Tres",
    )

    fun roll(world: World, random: Random): SponsorOffer? {
        val tier = world.userTier().index
        val pavilion = world.userClub().facilityLevel("pabellon")
        val shop = world.userClub().facilityLevel("tienda")
        val slot = when {
            tier <= 2 && random.nextInt(100) < 35 -> SponsorSlot.NAMING
            random.nextBoolean() -> SponsorSlot.CAMISETA
            else -> SponsorSlot.VALLAS
        }
        if (slot == SponsorSlot.NAMING && tier > 2 && pavilion < 4) return null
        val clause = when (random.nextInt(3)) {
            0 -> SponsorClause.TOP_4
            1 -> SponsorClause.ASCENSO
            else -> SponsorClause.NINGUNA
        }
        val pay = quote(tier, world.coach.reputation, pavilion, shop, slot, clause)
        val brand = brands[random.nextInt(brands.size)]
        if (world.userClub().sponsors.any { it.slot == slot }) return null
        if (world.sponsorOffers.any { it.slot == slot }) return null
        return SponsorOffer(
            id = "patrocinio-${world.seasonYear}-${world.nextStamp()}-${slot.name}",
            brand = brand,
            slot = slot,
            perMatchday = pay,
            winBonus = pay / 2,
            seasons = 2,
            clause = clause,
            roundsLeft = 4,
        )
    }

    fun quote(
        tierIndex: Int,
        reputation: Int,
        pavilion: Int,
        shop: Int,
        slot: SponsorSlot,
        clause: SponsorClause,
    ): Long {
        val base = longArrayOf(1_400L, 700L, 320L, 140L, 70L, 32L)[tierIndex.coerceIn(0, 5)]
        val fame = 1.0 + reputation.coerceIn(0, 100) / 140.0
        val marketing = 1.0 + shop * 0.1 + pavilion * 0.08
        val slotFactor = when (slot) {
            SponsorSlot.CAMISETA -> 1.0
            SponsorSlot.VALLAS -> 0.55
            SponsorSlot.NAMING -> 1.7
        }
        val clauseFactor = when (clause) {
            SponsorClause.NINGUNA -> 1.0
            SponsorClause.TOP_4 -> 1.22
            SponsorClause.ASCENSO -> 1.4
        }
        return (base * fame * marketing * slotFactor * clauseFactor).toLong().coerceAtLeast(24L)
    }

    fun accept(world: World, offerId: String): MarketResult {
        val offer = world.sponsorOffers.firstOrNull { it.id == offerId }
            ?: return MarketResult.Blocked("Esa oferta de patrocinio ya no está.")
        val deal = offer.toDeal()
        val club = world.userClub()
        if (club.sponsors.any { it.slot == deal.slot }) {
            return MarketResult.Blocked("Ese espacio publicitario ya está ocupado.")
        }
        return MarketResult.Ok(
            world.copy(
                sponsorOffers = world.sponsorOffers.filter { it.id != offerId },
                tiers = world.tiers.map { tier ->
                    tier.copy(
                        clubs = tier.clubs.map { current ->
                            if (current.id == world.userClubId) current.copy(sponsors = current.sponsors + deal) else current
                        },
                    )
                },
            ),
            "Cierras con ${offer.brand}.",
        )
    }

    fun reject(world: World, offerId: String): World =
        world.copy(sponsorOffers = world.sponsorOffers.filter { it.id != offerId })

    fun negotiate(world: World, offerId: String): MarketResult {
        val offer = world.sponsorOffers.firstOrNull { it.id == offerId }
            ?: return MarketResult.Blocked("Esa oferta ya no está.")
        val raised = (offer.perMatchday * 1.12).toLong()
        val accepts = world.coach.reputation >= 24 || world.userClub().facilityLevel("tienda") >= 2
        return if (accepts) {
            accept(world, offerId).let { result ->
                if (result is MarketResult.Ok) {
                    val patched = result.world.updateSponsorPay(offer.slot, raised)
                    MarketResult.Ok(patched, "${offer.brand} sube a $raised € por jornada.")
                } else {
                    result
                }
            }
        } else {
            MarketResult.Blocked("${offer.brand} no mejora la oferta.")
        }
    }

    fun income(world: World, won: Boolean): Long = sponsorMatchIncome(world.userClub().sponsors, won)

    fun settle(deals: List<SponsorDeal>, position: Int, promoted: Boolean): List<SponsorDeal> {
        return deals.mapNotNull { deal ->
            val kept = when (deal.clause) {
                SponsorClause.NINGUNA -> true
                SponsorClause.TOP_4 -> position in 1..4
                SponsorClause.ASCENSO -> promoted
            }
            if (!kept || deal.seasonsLeft <= 1) null else deal.copy(seasonsLeft = deal.seasonsLeft - 1)
        }
    }

    private fun SponsorOffer.toDeal(): SponsorDeal = SponsorDeal(
        brand = brand,
        slot = slot,
        perMatchday = perMatchday,
        winBonus = winBonus,
        seasonsLeft = seasons,
        clause = clause,
    )

    private fun World.updateSponsorPay(slot: SponsorSlot, pay: Long): World {
        return copy(
            tiers = tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { club ->
                        if (club.id != userClubId) {
                            club
                        } else {
                            club.copy(
                                sponsors = club.sponsors.map { deal ->
                                    if (deal.slot == slot) deal.copy(perMatchday = pay, winBonus = pay / 2) else deal
                                },
                            )
                        }
                    },
                )
            },
        )
    }

    private fun World.nextStamp(): Int = sponsorOffers.size + userClub().sponsors.size
}

fun World.inboxCount(): Int {
    val bids = offers.count { it.ownerClubId == userClubId && it.status == es.patio.basket.game.model.OfferStatus.PENDIENTE }
    val unread = weeklyReports.count { !it.read } + retirements.count { !it.read } + events.count { !it.read }
    return jobOffers.size + bids + sponsorOffers.size + unread
}
