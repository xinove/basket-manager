package es.patio.basket.game.market

import es.patio.basket.game.clubById
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.marketValue
import es.patio.basket.game.economy.salaryCap
import es.patio.basket.game.economy.wageBill
import es.patio.basket.game.economy.wageFor
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.model.AuctionLot
import es.patio.basket.game.model.Club
import es.patio.basket.game.model.OfferStatus
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.TransferOffer
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.tierOf
import es.patio.basket.game.userClub
import es.patio.basket.game.windowOpen

enum class DealKind { ACEPTAR, RECHAZAR, CONTRAOFERTA }

data class DealVerdict(
    val kind: DealKind,
    val fee: Long,
    val salary: Long,
    val years: Int,
    val reason: String,
)

object Negotiation {
    fun judge(
        player: Player,
        tierIndex: Int,
        fee: Long,
        salary: Long,
        years: Int,
        bargain: Double = 0.0,
        salaryFlex: Double = 0.0,
    ): DealVerdict {
        if (years !in 1..5) {
            return DealVerdict(DealKind.RECHAZAR, fee, salary, years, "El contrato tiene que durar entre 1 y 5 años.")
        }
        val ask = marketValue(player, tierIndex)
        val expected = (wageFor(overallOf(player), tierIndex) * (1.0 - salaryFlex)).toLong().coerceAtLeast(1_200L)
        val acceptFee = (ask * (1.0 - bargain)).toLong()
        if (fee >= acceptFee && salary >= expected) {
            return DealVerdict(DealKind.ACEPTAR, fee, salary, years, "Aceptan la oferta.")
        }
        val counterFloor = (ask * (0.82 - bargain / 2)).toLong()
        if (fee >= counterFloor && salary >= (expected * 0.85).toLong()) {
            return DealVerdict(
                DealKind.CONTRAOFERTA,
                ask,
                expected,
                years.coerceAtLeast(2),
                "Piden ${ask} € y un sueldo de $expected €.",
            )
        }
        return DealVerdict(DealKind.RECHAZAR, fee, salary, years, "La oferta se queda corta.")
    }
}

sealed class MarketResult {
    data class Ok(val world: World, val note: String) : MarketResult()
    data class Blocked(val reason: String) : MarketResult()
}

object Market {
    fun buy(world: World, playerId: String, fee: Long, salary: Long, years: Int): MarketResult {
        if (!world.windowOpen()) return MarketResult.Blocked("El mercado está cerrado.")
        if (world.mustTakeJob) return MarketResult.Blocked("Primero tienes que aceptar un banquillo.")
        val located = findPlayer(world, playerId) ?: return MarketResult.Blocked("Ese jugador no está en el mercado.")
        if (located.clubId == world.userClubId) return MarketResult.Blocked("Ya es de tu plantilla.")
        val tier = world.tierOf(located.clubId ?: return MarketResult.Blocked("No tiene club de origen.")).index
        val verdict = Negotiation.judge(
            player = located.player,
            tierIndex = tier,
            fee = fee,
            salary = salary,
            years = years,
            bargain = SkillTree.bargain(world.coach),
            salaryFlex = SkillTree.salaryFlex(world.coach),
        )
        return when (verdict.kind) {
            DealKind.RECHAZAR -> MarketResult.Blocked(verdict.reason)
            DealKind.CONTRAOFERTA -> MarketResult.Blocked(
                "Contraoferta: ${verdict.fee} € de traspaso y ${verdict.salary} € de ficha.",
            )
            DealKind.ACEPTAR -> sign(
                world = world,
                player = located.player,
                fromClubId = located.clubId,
                toClubId = world.userClubId,
                fee = verdict.fee,
                salary = verdict.salary,
                years = verdict.years,
            )
        }
    }

    fun signFreeAgent(world: World, playerId: String, salary: Long, years: Int): MarketResult {
        if (!world.windowOpen()) return MarketResult.Blocked("El mercado está cerrado.")
        val player = world.freeAgents.firstOrNull { it.id == playerId }
            ?: return MarketResult.Blocked("Ese agente libre ya no está.")
        val expected = (wageFor(overallOf(player), world.tierOf(world.userClubId).index) * (1.0 - SkillTree.salaryFlex(world.coach))).toLong()
        if (salary < expected || years !in 1..5) {
            return MarketResult.Blocked("Pide al menos $expected € y un contrato de 1 a 5 años.")
        }
        return sign(world, player, null, world.userClubId, 0, salary, years)
    }

    fun respondToOffer(world: World, offerId: String, accept: Boolean): MarketResult {
        val offer = world.offers.firstOrNull { it.id == offerId && it.status == OfferStatus.PENDIENTE }
            ?: return MarketResult.Blocked("Esa oferta ya no está pendiente.")
        if (accept && !offer.id.startsWith("forzado") && !world.windowOpen()) {
            return MarketResult.Blocked("La venta se firma cuando el mercado está abierto.")
        }
        if (!accept) {
            return MarketResult.Ok(
                world.copy(offers = world.offers.map { if (it.id == offerId) it.copy(status = OfferStatus.RECHAZADA) else it }),
                "Rechazas la oferta.",
            )
        }
        if (offer.tradePlayerId != null) {
            return trade(world, offer.playerId, offer.tradePlayerId, offer.fee, offer.bidderClubId)
        }
        val player = world.userClub().players.firstOrNull { it.id == offer.playerId }
            ?: return MarketResult.Blocked("El jugador ya no está en la plantilla.")
        return sign(world, player, world.userClubId, offer.bidderClubId, offer.fee, offer.salaryPerSeason, offer.years)
    }

    fun counterOffer(world: World, offerId: String): MarketResult {
        val offer = world.offers.firstOrNull { it.id == offerId && it.status == OfferStatus.PENDIENTE }
            ?: return MarketResult.Blocked("Esa oferta ya no está pendiente.")
        val player = world.userClub().players.firstOrNull { it.id == offer.playerId }
            ?: return MarketResult.Blocked("El jugador ya no está.")
        val ask = marketValue(player, world.tierOf(world.userClubId).index)
        val counterFee = (ask * 1.12).toLong()
        if (offer.fee >= counterFee) {
            return respondToOffer(world, offerId, accept = true)
        }
        val updated = offer.copy(
            status = OfferStatus.CONTRAOFERTA,
            counterFee = counterFee,
            counterSalary = player.salaryEuros,
        )
        val bidder = world.clubById(offer.bidderClubId)
        val accepts = bidder != null && bidder.budgetEuros >= counterFee && offer.fee >= (counterFee * 0.9).toLong()
        return if (accepts) {
            sign(world, player, world.userClubId, offer.bidderClubId, counterFee, player.salaryEuros, offer.years)
        } else {
            MarketResult.Ok(
                world.copy(offers = world.offers.map { if (it.id == offerId) updated else it }),
                "Pides $counterFee €. El otro club se lo piensa.",
            )
        }
    }

    fun trade(world: World, userPlayerId: String, theirPlayerId: String, cashFromUser: Long, otherClubId: String? = null): MarketResult {
        if (!world.windowOpen()) return MarketResult.Blocked("El mercado está cerrado.")
        val mine = world.userClub().players.firstOrNull { it.id == userPlayerId }
            ?: return MarketResult.Blocked("Ese jugador no es tuyo.")
        val theirsLocated = findPlayer(world, theirPlayerId) ?: return MarketResult.Blocked("No encuentro al otro jugador.")
        val seller = otherClubId ?: theirsLocated.clubId ?: return MarketResult.Blocked("No tiene club.")
        if (seller == world.userClubId) return MarketResult.Blocked("Los dos son de tu plantilla.")
        val tier = world.tierOf(seller).index
        val myTier = world.tierOf(world.userClubId).index
        val gap = marketValue(theirsLocated.player, tier) - marketValue(mine, myTier)
        val needed = gap.coerceAtLeast(0)
        if (cashFromUser < needed) {
            return MarketResult.Blocked("Para el canje piden $needed € además del jugador.")
        }
        val afterGive = sign(world, mine, world.userClubId, seller, 0, mine.salaryEuros, mine.contractYears.coerceAtLeast(1))
        val mid = when (afterGive) {
            is MarketResult.Blocked -> return afterGive
            is MarketResult.Ok -> afterGive.world
        }
        return sign(mid, theirsLocated.player, seller, world.userClubId, cashFromUser, theirsLocated.player.salaryEuros, theirsLocated.player.contractYears.coerceAtLeast(1))
    }

    fun placeBid(world: World, auctionId: String, amount: Long, bidderClubId: String = world.userClubId): MarketResult {
        if (!world.windowOpen()) return MarketResult.Blocked("El mercado está cerrado.")
        val lot = world.auctions.firstOrNull { it.id == auctionId }
            ?: return MarketResult.Blocked("Esa subasta ha terminado.")
        if (lot.roundsLeft <= 0) return MarketResult.Blocked("La puja está cerrada.")
        val minimum = if (lot.leaderClubId == null) lot.incrementEuros else lot.bidEuros + lot.incrementEuros
        if (amount < minimum) return MarketResult.Blocked("Hay que pujar al menos $minimum €.")
        val bidder = world.clubById(bidderClubId) ?: return MarketResult.Blocked("El pujador no existe.")
        val cash = if (bidderClubId == world.userClubId) world.moneyEuros else bidder.budgetEuros
        if (cash < amount) return MarketResult.Blocked("No hay presupuesto para esa puja.")
        if (!capAllows(bidder, lot.player, world.tierOf(bidderClubId).index)) {
            return MarketResult.Blocked("El tope salarial no da para ese fichaje.")
        }
        val raised = lot.copy(bidEuros = amount, leaderClubId = bidderClubId)
        val withBid = world.copy(auctions = world.auctions.map { if (it.id == auctionId) raised else it })
        val countered = if (bidderClubId == world.userClubId) counterBid(withBid, auctionId) else withBid
        return MarketResult.Ok(countered, "Puja de $amount € registrada.")
    }

    fun tickAuctions(world: World): World {
        if (!world.windowOpen()) return world
        var current = world
        current.auctions.filter { it.roundsLeft > 0 }.forEach { lot ->
            current = counterBid(current, lot.id)
        }
        val ticked = current.auctions.map { lot ->
            if (lot.roundsLeft <= 0) lot else lot.copy(roundsLeft = lot.roundsLeft - 1)
        }
        var resolved = current.copy(auctions = ticked)
        ticked.filter { it.roundsLeft <= 0 }.forEach { lot ->
            resolved = closeLot(resolved, lot)
        }
        return resolved.copy(auctions = resolved.auctions.filter { it.roundsLeft > 0 })
    }

    fun listPlayer(world: World, playerId: String, askingPrice: Long, auction: Boolean): MarketResult {
        val club = world.userClub()
        val player = club.players.firstOrNull { it.id == playerId }
            ?: return MarketResult.Blocked("Ese jugador no está en tu plantilla.")
        if (club.players.size <= Pyramid.MIN_SQUAD) {
            return MarketResult.Blocked("No puedes bajar de ${Pyramid.MIN_SQUAD} jugadores.")
        }
        if (world.listings.any { it.playerId == playerId }) {
            return MarketResult.Blocked("Ya está en el escaparate.")
        }
        val listing = es.patio.basket.game.model.SaleListing(playerId, askingPrice.coerceAtLeast(500L), auction)
        val noted = world.copy(
            listings = world.listings + listing,
            messages = listOf("${player.fullName} sale al mercado por ${listing.askingPrice} €.") + world.messages,
        )
        if (!auction) return MarketResult.Ok(noted, "En el escaparate. La venta se cierra con el mercado abierto.")
        val lot = AuctionLot(
            id = "subasta-propia-${player.id}",
            player = player,
            sellerClubId = club.id,
            reserveEuros = listing.askingPrice,
            incrementEuros = (listing.askingPrice / 8).coerceAtLeast(400L),
            roundsLeft = 2,
            held = true,
        )
        return MarketResult.Ok(
            noted.copy(auctions = noted.auctions + lot),
            "Entra en subasta. Sigue jugando hasta que se cierre.",
        )
    }

    fun withdrawListing(world: World, playerId: String): World {
        return world.copy(
            listings = world.listings.filter { it.playerId != playerId },
            auctions = world.auctions.filter { !(it.held && it.player.id == playerId) },
            messages = listOf("Retiras al jugador del mercado.") + world.messages,
        )
    }

    fun chaseListings(world: World): World {
        if (!world.windowOpen()) return world
        var next = world
        for (listing in world.listings.filter { !it.asAuction }) {
            if (next.offers.any { it.playerId == listing.playerId && it.status == OfferStatus.PENDIENTE }) continue
            val buyer = next.tiers.flatMap { it.clubs }
                .filter { it.id != next.userClubId && it.budgetEuros >= (listing.askingPrice * 0.9).toLong() && it.players.size < Pyramid.MAX_SQUAD }
                .maxByOrNull { it.budgetEuros }
                ?: continue
            next = next.copy(
                offers = next.offers + TransferOffer(
                    id = "compra-${listing.playerId}-${next.seasonYear}-${next.offers.size}",
                    bidderClubId = buyer.id,
                    ownerClubId = next.userClubId,
                    playerId = listing.playerId,
                    fee = listing.askingPrice,
                    salaryPerSeason = next.userClub().players.first { it.id == listing.playerId }.salaryEuros,
                    years = 2,
                    roundsLeft = 3,
                ),
            )
        }
        return next
    }

    fun seedAuctions(world: World, random: kotlin.random.Random): World {
        if (world.auctions.isNotEmpty()) return world
        val donors = world.tiers.flatMap { it.clubs }
            .filter { it.id != world.userClubId && it.players.size > Pyramid.MIN_SQUAD }
        val lots = donors.shuffled(random).take(4).mapIndexed { index, club ->
            val player = club.players.minBy { marketValue(it, world.tierOf(club.id).index) }
            val tier = world.tierOf(club.id).index
            val value = marketValue(player, tier)
            AuctionLot(
                id = "subasta-${world.seasonYear}-$index-${player.id}",
                player = player,
                sellerClubId = club.id,
                reserveEuros = (value * 0.85).toLong(),
                incrementEuros = (value * 0.08).toLong().coerceAtLeast(500L),
                roundsLeft = 2,
            )
        }
        val stripped = removePlayers(world, lots.map { it.player.id }.toSet())
        return stripped.copy(auctions = lots)
    }

    private fun closeLot(world: World, lot: AuctionLot): World {
        val leader = lot.leaderClubId
        if (leader == null || lot.bidEuros < lot.reserveEuros) {
            val cleared = world.copy(listings = world.listings.filter { it.playerId != lot.player.id })
            if (lot.held) return cleared
            val back = lot.sellerClubId
            return if (back == null) {
                cleared.copy(freeAgents = cleared.freeAgents + lot.player)
            } else {
                addToClub(cleared, back, lot.player)
            }
        }
        val fromClub = if (lot.held) lot.sellerClubId else null
        return when (val deal = sign(world, lot.player, fromClub, leader, lot.bidEuros, lot.player.salaryEuros, lot.player.contractYears.coerceAtLeast(1))) {
            is MarketResult.Ok -> deal.world.copy(
                messages = listOf("${lot.player.fullName} se va por ${lot.bidEuros} €.") + deal.world.messages,
                coach = if (leader == world.userClubId) deal.world.coach.copy(auctionWon = true) else deal.world.coach,
            )
            is MarketResult.Blocked -> world.copy(freeAgents = world.freeAgents + lot.player)
        }
    }

    private fun counterBid(world: World, auctionId: String): World {
        val lot = world.auctions.firstOrNull { it.id == auctionId } ?: return world
        val next = if (lot.leaderClubId == null) lot.incrementEuros else lot.bidEuros + lot.incrementEuros
        val rival = world.tiers.flatMap { it.clubs }
            .filter { it.id != world.userClubId && it.id != lot.leaderClubId && it.id != lot.sellerClubId }
            .sortedByDescending { it.budgetEuros }
            .firstOrNull { club ->
                val tier = world.tierOf(club.id).index
                val wish = (marketValue(lot.player, tier) * 0.95).toLong()
                club.budgetEuros >= next && wish >= next && capAllows(club, lot.player, tier)
            } ?: return world
        val raised = lot.copy(bidEuros = next, leaderClubId = rival.id)
        return world.copy(auctions = world.auctions.map { if (it.id == auctionId) raised else it })
    }

    private fun sign(
        world: World,
        player: Player,
        fromClubId: String?,
        toClubId: String,
        fee: Long,
        salary: Long,
        years: Int,
    ): MarketResult {
        val buyer = world.clubById(toClubId) ?: return MarketResult.Blocked("El club de destino no existe.")
        val tier = world.tierOf(toClubId).index
        if (buyer.players.size >= Pyramid.MAX_SQUAD) return MarketResult.Blocked("La plantilla está llena.")
        if (fromClubId != null && fromClubId != toClubId) {
            val seller = world.clubById(fromClubId)
            if (seller != null && seller.players.size <= Pyramid.MIN_SQUAD && seller.players.any { it.id == player.id }) {
                return MarketResult.Blocked("No pueden quedarse con menos de ${Pyramid.MIN_SQUAD} jugadores.")
            }
        }
        val hired = player.copy(salaryEuros = salary, contractYears = years, valueEuros = marketValue(player, tier))
        if (!capAllows(buyer, hired, tier)) return MarketResult.Blocked("Supera el tope salarial.")
        val cash = if (toClubId == world.userClubId) world.moneyEuros else buyer.budgetEuros
        if (cash < fee) return MarketResult.Blocked("No hay presupuesto para el traspaso.")
        var next = removePlayers(world, setOf(player.id))
        next = credit(next, fromClubId, fee)
        next = debit(next, toClubId, fee)
        next = addToClub(next, toClubId, hired)
        val favourite = fromClubId == world.userClubId &&
            es.patio.basket.game.rating.overallOf(player) >= 58 &&
            player.morale >= 70
        next = next.copy(
            offers = next.offers.filter { it.playerId != player.id },
            listings = next.listings.filter { it.playerId != player.id },
        )
        if (favourite) {
            next = next.copy(
                tiers = next.tiers.map { tier ->
                    tier.copy(
                        clubs = tier.clubs.map { club ->
                            if (club.id == fromClubId) club.copy(fans = (club.fans - 8).coerceAtLeast(0)) else club
                        },
                    )
                },
            )
        }
        val star = toClubId == world.userClubId && es.patio.basket.game.rating.matchMedia(hired) >= 90
        val sale = fromClubId == world.userClubId && fee >= 12_000
        val flagged = if (star || sale) {
            next.copy(
                coach = next.coach.copy(
                    starSigned = next.coach.starSigned || star,
                    bigSale = next.coach.bigSale || sale,
                ),
            )
        } else {
            next
        }
        return MarketResult.Ok(flagged, "${hired.fullName} ficha por $salary €, $years años.")
    }

    private fun capAllows(club: Club, arrival: Player, tierIndex: Int): Boolean {
        val without = club.players.filter { it.id != arrival.id }
        return wageBill(without) + arrival.salaryEuros <= salaryCap(tierIndex)
    }

    private fun removePlayers(world: World, ids: Set<String>): World {
        return world.copy(
            freeAgents = world.freeAgents.filter { it.id !in ids },
            tiers = world.tiers.map { tier ->
                tier.copy(clubs = tier.clubs.map { club -> club.copy(players = club.players.filter { it.id !in ids }) })
            },
        )
    }

    private fun addToClub(world: World, clubId: String, player: Player): World {
        return world.copy(
            tiers = world.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { club ->
                        if (club.id == clubId) club.copy(players = club.players + player) else club
                    },
                )
            },
        )
    }

    private fun credit(world: World, clubId: String?, amount: Long): World {
        if (clubId == null || amount == 0L) return world
        return if (clubId == world.userClubId) {
            world.setUserBudget(world.moneyEuros + amount)
        } else {
            adjustAi(world, clubId, amount)
        }
    }

    private fun debit(world: World, clubId: String, amount: Long): World {
        if (amount == 0L) return world
        return if (clubId == world.userClubId) {
            world.setUserBudget(world.moneyEuros - amount)
        } else {
            adjustAi(world, clubId, -amount)
        }
    }

    private fun adjustAi(world: World, clubId: String, delta: Long): World {
        return world.copy(
            tiers = world.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { club ->
                        if (club.id == clubId) club.copy(budgetEuros = club.budgetEuros + delta) else club
                    },
                )
            },
        )
    }

    private data class Located(val player: Player, val clubId: String?)

    private fun findPlayer(world: World, playerId: String): Located? {
        world.freeAgents.firstOrNull { it.id == playerId }?.let { return Located(it, null) }
        world.tiers.flatMap { it.clubs }.forEach { club ->
            club.players.firstOrNull { it.id == playerId }?.let { return Located(it, club.id) }
        }
        world.auctions.firstOrNull { it.player.id == playerId }?.let { return Located(it.player, it.sellerClubId) }
        return null
    }
}
