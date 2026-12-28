package es.patio.basket.game

import es.patio.basket.game.career.CareerProgress
import es.patio.basket.game.career.Events
import es.patio.basket.game.career.Gate
import es.patio.basket.game.career.Retirement
import es.patio.basket.game.career.Staff
import es.patio.basket.game.career.Unlocks
import es.patio.basket.game.coach.CoachCareer
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.economy.matchdayLedger
import es.patio.basket.game.economy.travelCost
import es.patio.basket.game.economy.wageBill
import es.patio.basket.game.facilities.Facilities
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.league.Season
import es.patio.basket.game.league.SeasonClose
import es.patio.basket.game.market.Market
import es.patio.basket.game.market.MarketResult
import es.patio.basket.game.market.Sponsors
import es.patio.basket.game.market.SquadMoves
import es.patio.basket.game.match.assignSlot
import es.patio.basket.game.model.Position
import es.patio.basket.game.match.MatchSimulator
import es.patio.basket.game.medical.Medical
import es.patio.basket.game.model.WeeklyReport
import es.patio.basket.game.model.Club
import es.patio.basket.game.model.MatchResult
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.model.World
import kotlin.random.Random

object GameActions {
    fun tap(world: World): World {
        val club = world.userClub()
        val gain = eurosPerTap(
            players = club.players,
            tierIndex = world.userTier().index,
            tapBonus = SkillTree.tapMultiplier(world.coach),
            shopLevel = club.facilityLevel("tienda"),
        )
        val before = world.coach.xp
        val tapped = CareerProgress.recordTap(world.setUserBudget(world.moneyEuros + gain))
        return CareerProgress.sync(Unlocks.announce(before, tapped))
    }

    fun updateTactics(world: World, tactics: Tactics): World = world.updateClub(world.userClubId) { it.copy(tactics = tactics) }

    fun learn(world: World, skillId: String): World {
        if (!Unlocks.allows(world, Gate.ARBOL)) {
            return world.copy(messages = listOf("${Gate.ARBOL.title} · Nivel ${Gate.ARBOL.level}") + world.messages)
        }
        return when (val result = SkillTree.learn(world.coach, skillId)) {
            is es.patio.basket.game.coach.LearnResult.Learned -> world.copy(
                coach = result.coach,
                messages = listOf("Aprendes ${SkillTree.node(skillId).name}.") + world.messages,
            )
            is es.patio.basket.game.coach.LearnResult.Blocked -> world.copy(messages = listOf(result.reason) + world.messages)
        }
    }

    fun upgradeFacility(world: World, facilityId: String): World {
        val gate = if (facilityId == "pabellon" || facilityId == "vestuarios") Gate.OBRAS else Gate.OBRAS_MAS
        if (!Unlocks.allows(world, gate)) {
            return world.copy(messages = listOf("${gate.title} · Nivel ${gate.level}") + world.messages)
        }
        return when (val result = Facilities.upgrade(world, facilityId)) {
            is es.patio.basket.game.facilities.UpgradeResult.Done -> result.world
            is es.patio.basket.game.facilities.UpgradeResult.Blocked -> world.copy(messages = listOf(result.reason) + world.messages)
        }
    }

    fun buy(world: World, playerId: String, fee: Long, salary: Long, years: Int): World =
        gated(world, Gate.MERCADO) { applyMarket(it) { Market.buy(it, playerId, fee, salary, years) } }

    fun signFreeAgent(world: World, playerId: String, salary: Long, years: Int): World =
        gated(world, Gate.MERCADO) { applyMarket(it) { Market.signFreeAgent(it, playerId, salary, years) } }

    fun respondOffer(world: World, offerId: String, accept: Boolean): World = applyMarket(world) {
        Market.respondToOffer(it, offerId, accept)
    }

    fun counterOffer(world: World, offerId: String): World = applyMarket(world) { Market.counterOffer(it, offerId) }

    fun trade(world: World, userPlayerId: String, theirPlayerId: String, cash: Long): World =
        gated(world, Gate.CANJES) { applyMarket(it) { Market.trade(it, userPlayerId, theirPlayerId, cash) } }

    fun bid(world: World, auctionId: String): World = gated(world, Gate.SUBASTAS) { current ->
        val lot = current.auctions.firstOrNull { it.id == auctionId } ?: return@gated current
        val amount = if (lot.leaderClubId == null) lot.incrementEuros else lot.bidEuros + lot.incrementEuros
        applyMarket(current) { Market.placeBid(it, auctionId, amount) }
    }

    fun acceptJob(world: World, offerId: String): World =
        es.patio.basket.game.career.Balls.sync(CoachCareer.accept(world, offerId), announce = true)

    fun playNextRound(world: World, simulator: MatchSimulator = MatchSimulator()): World {
        val round = world.nextRoundToPlay() ?: return world
        val beforeXp = world.coach.xp
        var working = world
        val tactic = SkillTree.tacticPower(working.coach)
        val tiers = working.tiers.map { tier ->
            val played = working.playedFixtureIds(tier)
            val clubs = tier.clubs.associateBy { it.id }
            val added = tier.fixtures
                .filter { it.round == round && it.id !in played }
                .map { fixture ->
                    val home = clubs.getValue(fixture.homeClubId)
                    val away = clubs.getValue(fixture.awayClubId)
                    val homeIsUser = home.id == working.userClubId
                    val awayIsUser = away.id == working.userClubId
                    val score = simulator.simulate(
                        home = home,
                        away = away,
                        seed = matchSeed(working.seasonYear, fixture.id),
                        homeTactic = if (homeIsUser) tactic else 0.0,
                        awayTactic = if (awayIsUser) tactic else 0.0,
                        homeCourt = 0.003 * home.facilityLevel("pabellon") + home.fans.coerceIn(0, 100) / 100.0 * 0.004,
                    )
                    MatchResult(fixture.id, score.home, score.away)
                }
            tier.copy(results = tier.results + added)
        }
        working = working.copy(tiers = tiers, seasonStarted = true)
        working = applyMatchday(working, round, simulator)
        working = Market.tickAuctions(working)
        if (Unlocks.allows(working, Gate.BANQUILLOS) &&
            working.transferWindow() == es.patio.basket.game.model.TransferWindow.INVIERNO &&
            working.midSeasonOfferYear != working.seasonYear &&
            working.userPosition() <= 3
        ) {
            val offers = CoachCareer.offers(working, working.coach, fired = false, Random(matchSeed(working.seasonYear, "invierno")))
            working = working.copy(jobOffers = offers.ifEmpty { working.jobOffers }, midSeasonOfferYear = working.seasonYear)
        }
        if (Unlocks.allows(working, Gate.SUBASTAS) && working.marketStamp != marketKey(working) && working.windowOpen()) {
            working = Market.seedAuctions(working, Random(matchSeed(working.seasonYear, marketKey(working))))
                .copy(marketStamp = marketKey(working))
        }
        working = Market.chaseListings(working)
        working = expirePaper(working)
        if (Unlocks.allows(working, Gate.BANQUILLOS) && round % 4 == 0 && working.jobOffers.size < 2) {
            val known = working.jobOffers.map { it.clubId }.toSet()
            val extra = CoachCareer.offers(working, working.coach, fired = false, Random(matchSeed(working.seasonYear, "empleo$round")))
                .filter { it.clubId !in known }
                .take(1)
                .map { it.copy(roundsLeft = 4) }
            working = working.copy(jobOffers = working.jobOffers + extra)
        }
        if (Unlocks.allows(working, Gate.BANDEJA) && round % 5 == 0) {
            val offer = Sponsors.roll(working, Random(matchSeed(working.seasonYear, "publi$round")))
            if (offer != null) working = working.copy(sponsorOffers = working.sponsorOffers + offer)
        }
        val won = working.lastLedger?.won == true
        val lineup = es.patio.basket.game.match.lineupScore(working.userClub())
        working = CareerProgress.recordMatch(working, won, lineup)
        working = Staff.afterMatch(working, won, working.lastLedger?.atHome == true)
        working = Events.tick(working, round, won, matchSeed(working.seasonYear, "evento$round"))
        working = Unlocks.announce(beforeXp, working)
        working = es.patio.basket.game.career.Balls.sync(working, announce = true)
        working = Retirement.announce(working)
        return CareerProgress.sync(working)
    }

    private fun gated(world: World, gate: Gate, block: (World) -> World): World {
        if (!Unlocks.allows(world, gate)) {
            return world.copy(messages = listOf("${gate.title} · Nivel ${gate.level}") + world.messages)
        }
        return block(world)
    }

    fun closeSeason(world: World, random: Random): SeasonClose {
        val closed = Season.close(world, random)
        return closed.copy(world = CareerProgress.sync(es.patio.basket.game.career.Balls.sync(closed.world, announce = true)))
    }

    fun dismissToast(world: World): World = world.copy(toast = null)

    fun listPlayer(world: World, playerId: String, asking: Long, auction: Boolean): World {
        val gate = if (auction) Gate.SUBASTAS else Gate.MERCADO
        return gated(world, gate) { applyMarket(it) { Market.listPlayer(it, playerId, asking, auction) } }
    }

    fun withdrawPlayer(world: World, playerId: String): World = Market.withdrawListing(world, playerId)

    fun setTicket(world: World, price: Int): World = gated(world, Gate.ENTRADAS) { current ->
        val clamped = price.coerceIn(1, 80)
        current.updateClub(current.userClubId) { it.copy(ticketEuros = clamped) }
    }

    fun hireAide(world: World, aideId: String): World {
        val aide = es.patio.basket.game.career.Aide.entries.firstOrNull { it.id == aideId } ?: return world
        return Staff.hire(world, aide)
    }

    fun suggestLineup(world: World): World {
        if (Staff.rank(world, es.patio.basket.game.career.Aide.SEGUNDO) < 1) return world
        val suggested = Staff.suggest(world.userClub())
        return world.updateClub(world.userClubId) { suggested }
    }

    fun acknowledgeUnlock(world: World): World {
        val id = world.unlockNotice ?: return world
        return Unlocks.acknowledge(world, id)
    }

    fun advanceTutorial(world: World): World {
        val step = world.tutorialStep + 1
        return if (step >= 5) world.copy(tutorialDone = true, tutorialStep = 5) else world.copy(tutorialStep = step)
    }

    fun skipTutorial(world: World): World = world.copy(tutorialDone = true)

    fun replayTutorial(world: World): World = world.copy(tutorialDone = false, tutorialStep = 0)

    fun setHaptics(world: World, enabled: Boolean): World = world.copy(haptics = enabled)

    fun equipBall(world: World, id: String): World = es.patio.basket.game.career.Balls.equip(world, id)

    fun acknowledgeBall(world: World, equipNew: Boolean): World = es.patio.basket.game.career.Balls.acknowledge(world, equipNew)

    fun chooseEvent(world: World, eventId: String, option: Int): World = Events.choose(world, eventId, option)

    fun dismissEvent(world: World, eventId: String): World = Events.dismiss(world, eventId)

    fun acceptSponsor(world: World, offerId: String): World = applyMarket(world) { Sponsors.accept(it, offerId) }

    fun rejectSponsor(world: World, offerId: String): World = Sponsors.reject(world, offerId)

    fun negotiateSponsor(world: World, offerId: String): World = applyMarket(world) { Sponsors.negotiate(it, offerId) }

    fun dismissLedger(world: World): World = world.copy(lastLedger = null)

    fun setLineup(world: World, roleName: String, playerId: String): World {
        val role = Position.entries.firstOrNull { it.name == roleName } ?: return world
        return world.updateClub(world.userClubId) { assignSlot(it, role, playerId) }
    }

    fun releasePlayer(world: World, playerId: String): World =
        applyMarket(world) { SquadMoves.release(it, playerId) }

    fun renewPlayer(world: World, playerId: String): World =
        applyMarket(world) { SquadMoves.renew(it, playerId) }

    fun setResting(world: World, playerId: String, resting: Boolean): World =
        world.updateClub(world.userClubId) { club ->
            club.copy(players = club.players.map { if (it.id == playerId) it.copy(resting = resting) else it })
        }

    fun markReportsRead(world: World): World =
        world.copy(
            weeklyReports = world.weeklyReports.map { it.copy(read = true) },
            retirements = world.retirements.map { it.copy(read = true) },
            events = world.events.map { if (it.resolved) it.copy(read = true) else it },
        )

    private fun expirePaper(world: World): World {
        return world.copy(
            offers = world.offers.map { it.copy(roundsLeft = it.roundsLeft - 1) }
                .filter { it.roundsLeft > 0 || it.status != es.patio.basket.game.model.OfferStatus.PENDIENTE },
            jobOffers = world.jobOffers.map { it.copy(roundsLeft = it.roundsLeft - 1) }.filter { it.roundsLeft > 0 },
            sponsorOffers = world.sponsorOffers.map { it.copy(roundsLeft = it.roundsLeft - 1) }.filter { it.roundsLeft > 0 },
        )
    }

    private fun applyMarket(world: World, block: (World) -> MarketResult): World {
        return when (val result = block(world)) {
            is MarketResult.Ok -> result.world.copy(messages = listOf(result.note) + result.world.messages.take(12))
            is MarketResult.Blocked -> world.copy(messages = listOf(result.reason) + world.messages.take(12))
        }
    }

    private fun applyMatchday(world: World, round: Int, simulator: MatchSimulator): World {
        var next = world
        val userTier = next.userTier()
        val userFixture = userTier.fixtures.firstOrNull {
            it.round == round && (it.homeClubId == next.userClubId || it.awayClubId == next.userClubId)
        }
        val userResult = userFixture?.let { fixture -> userTier.results.firstOrNull { it.fixtureId == fixture.id } }
        val won = when {
            userFixture == null || userResult == null -> false
            userFixture.homeClubId == next.userClubId -> userResult.homeScore > userResult.awayScore
            else -> userResult.awayScore > userResult.homeScore
        }
        next = next.copy(coach = CoachCareer.rewardMatch(next.coach, won))
        val reports = mutableListOf<WeeklyReport>()
        next = next.copy(
            tiers = next.tiers.map { tier ->
                tier.copy(
                    clubs = tier.clubs.map { club ->
                        val fixture = tier.fixtures.firstOrNull {
                            it.round == round && (it.homeClubId == club.id || it.awayClubId == club.id)
                        }
                        val result = fixture?.let { played -> tier.results.firstOrNull { it.fixtureId == played.id } }
                        val clubWon = when {
                            fixture == null || result == null -> false
                            fixture.homeClubId == club.id -> result.homeScore > result.awayScore
                            else -> result.awayScore > result.homeScore
                        }
                        val coachForClub = if (club.id == next.userClubId) {
                            next.coach
                        } else {
                            es.patio.basket.game.model.Coach()
                        }
                        val week = Medical.week(
                            club = club,
                            won = clubWon,
                            coach = coachForClub,
                            seed = matchSeed(next.seasonYear, club.id + round),
                            round = round,
                            seasonYear = next.seasonYear,
                            gym = club.facilityLevel("gimnasio"),
                            medical = club.facilityLevel("medico"),
                            lockers = club.facilityLevel("vestuarios"),
                            injuryScale = if (club.id == world.userClubId) Staff.injuryScale(world) else 1.0,
                        )
                        if (club.id == next.userClubId) reports += week.report
                        val tired = week.club
                        if (club.id == next.userClubId) {
                            tired
                        } else {
                            val rounds = next.roundsInSeason().coerceAtLeast(1)
                            val cost = wageBill(tired.players) / rounds + travelCost(tier.index) / 2
                            tired.copy(budgetEuros = (tired.budgetEuros - cost).coerceAtLeast(0))
                        }
                    },
                )
            },
        )
        if (reports.isNotEmpty()) {
            next = next.copy(weeklyReports = (reports + next.weeklyReports).take(8))
        }
        if (userFixture != null && userResult != null) {
            val club = next.userClub()
            val tierIndex = next.userTier().index
            val rounds = next.roundsInSeason().coerceAtLeast(1)
            val opponentId = if (userFixture.homeClubId == next.userClubId) userFixture.awayClubId else userFixture.homeClubId
            val opponent = next.userTier().clubs.first { it.id == opponentId }.shortName
            val ledger = matchdayLedger(
                round = round,
                opponent = opponent,
                atHome = userFixture.homeClubId == next.userClubId,
                pointsFor = if (userFixture.homeClubId == next.userClubId) userResult.homeScore else userResult.awayScore,
                pointsAgainst = if (userFixture.homeClubId == next.userClubId) userResult.awayScore else userResult.homeScore,
                won = won,
                tierIndex = tierIndex,
                pavilionLevel = club.facilityLevel("pabellon"),
                shopLevel = club.facilityLevel("tienda"),
                ticketEuros = club.ticketEuros,
                morale = club.players.map { it.morale }.average().toInt(),
                fans = club.fans,
                wagesPerRound = wageBill(club.players) / rounds,
                upkeep = Facilities.upkeep(club, tierIndex),
                sponsor = Sponsors.income(next, won),
            )
            val price = ledger.ticketPrice
            val fair = es.patio.basket.game.economy.fairTicket(next.userTier().index, club.facilityLevel("pabellon"))
            var fans = club.fans + if (won) 3 else -2
            if (ledger.atHome) {
                fans += if (price > fair * 1.35) -4 else 1
            }
            val confidence = (next.board.confidence + if (won) 2 else -2).coerceIn(0, 100)
            next = next.setUserBudget(next.moneyEuros + ledger.net).copy(
                lastLedger = ledger,
                board = next.board.copy(confidence = confidence),
            ).updateClub(next.userClubId) { it.copy(fans = fans.coerceIn(0, 100)) }
        }
        if (next.moneyEuros < 0) {
            next = next.updateClub(next.userClubId) { club ->
                club.copy(players = club.players.map { it.copy(morale = (it.morale - 8).coerceAtLeast(15)) })
            }
            next = next.copy(messages = listOf("El presupuesto está en números rojos. El vestuario se resiente.") + next.messages)
        }
        if (next.moneyEuros < -12_000) {
            next = forcedSale(next)
        }
        return next
    }

    private fun forcedSale(world: World): World {
        val club = world.userClub()
        if (club.players.size <= Pyramid.MIN_SQUAD) return world
        val victim = club.players.maxBy { it.valueEuros }
        val buyer = world.tiers.flatMap { it.clubs }
            .filter { it.id != world.userClubId && it.budgetEuros >= victim.valueEuros / 2 && it.players.size < Pyramid.MAX_SQUAD }
            .maxByOrNull { it.budgetEuros } ?: return world
        val fee = victim.valueEuros / 2
        return when (val sold = Market.respondToOffer(
            world.copy(
                offers = world.offers + es.patio.basket.game.model.TransferOffer(
                    id = "forzado-${victim.id}",
                    bidderClubId = buyer.id,
                    ownerClubId = world.userClubId,
                    playerId = victim.id,
                    fee = fee,
                    salaryPerSeason = victim.salaryEuros,
                    years = 2,
                ),
            ),
            "forzado-${victim.id}",
            accept = true,
        )) {
            is MarketResult.Ok -> sold.world.copy(messages = listOf("El consejo obliga a vender a ${victim.fullName}.") + sold.world.messages)
            is MarketResult.Blocked -> world
        }
    }

    private fun marketKey(world: World): String {
        val window = world.transferWindow().name
        return "${world.seasonYear}-$window"
    }

    private fun matchSeed(seasonYear: Int, fixtureId: String): Long {
        var hash = seasonYear.toLong() * 0x9E3779B97F4A7C15UL.toLong()
        fixtureId.forEach { char ->
            hash = hash * 1315423911L + char.code
        }
        return hash
    }
}

private fun World.userPosition(): Int {
    val table = es.patio.basket.game.league.standings(userTier())
    return table.indexOfFirst { it.clubId == userClubId } + 1
}

private fun World.updateClub(clubId: String, transform: (Club) -> Club): World {
    return copy(
        tiers = tiers.map { tier ->
            tier.copy(clubs = tier.clubs.map { club -> if (club.id == clubId) transform(club) else club })
        },
    )
}
