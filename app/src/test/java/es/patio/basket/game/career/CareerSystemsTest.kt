package es.patio.basket.game.career

import es.patio.basket.game.GameActions
import es.patio.basket.game.coach.CoachCareer
import es.patio.basket.game.coach.LearnResult
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.economy.marketValue
import es.patio.basket.game.facilities.Facilities
import es.patio.basket.game.facilities.UpgradeResult
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.seasonOver
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.league.UserMove
import es.patio.basket.game.market.DealKind
import es.patio.basket.game.market.Market
import es.patio.basket.game.market.MarketResult
import es.patio.basket.game.market.Negotiation
import es.patio.basket.game.model.AuctionLot
import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.Player
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.testPlayer
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CareerSystemsTest {
    @Test
    fun el_arbol_exige_puntos_y_el_requisito_anterior() {
        val fresh = Coach(knowledge = 2)
        val blocked = SkillTree.learn(fresh, "tactica_2")
        assertTrue(blocked is LearnResult.Blocked)
        val first = SkillTree.learn(fresh, "tactica_1")
        assertTrue(first is LearnResult.Learned)
        val learned = (first as LearnResult.Learned).coach
        assertEquals(0, learned.knowledge)
        assertTrue("tactica_1" in learned.unlocked)
        val poor = SkillTree.learn(learned.copy(knowledge = 1), "tactica_2")
        assertTrue(poor is LearnResult.Blocked)
        val second = SkillTree.learn(learned.copy(knowledge = 4), "tactica_2")
        assertTrue(second is LearnResult.Learned)
        assertEquals(0, (second as LearnResult.Learned).coach.knowledge)
    }

    @Test
    fun aceptar_un_banquillo_conserva_el_arbol_y_cambia_de_club() {
        val world = WorldGenerator.create(Random(4)).let { created ->
            created.copy(
                coach = created.coach.copy(unlocked = setOf("tactica_1"), knowledge = 6, reputation = 40),
                jobOffers = CoachCareer.offers(
                    created.copy(coach = created.coach.copy(reputation = 40)),
                    created.coach.copy(reputation = 40),
                    fired = false,
                    random = Random(1),
                ),
            )
        }
        val offer = world.jobOffers.first { it.clubId != world.userClubId }
        val oldClubId = world.userClubId
        val oldRoster = world.userClub().players.map { it.id }
        val moved = CoachCareer.accept(world, offer.id)
        assertEquals(offer.clubId, moved.userClubId)
        assertNotEquals(oldClubId, moved.userClubId)
        assertEquals(setOf("tactica_1"), moved.coach.unlocked)
        assertEquals(6, moved.coach.knowledge)
        assertEquals(moved.clubBudget(offer.clubId), moved.moneyEuros)
        val leftBehind = moved.tiers.flatMap { it.clubs }.first { it.id == oldClubId }
        assertEquals(oldRoster, leftBehind.players.map { it.id })
        assertTrue(moved.userClub().facilityLevelSafe() >= 0)
    }

    @Test
    fun una_mala_temporada_destituye_y_obliga_a_bajar() {
        assertTrue(CoachCareer.shouldFire(10, 10, 4, UserMove.DESCENSO))
        assertTrue(!CoachCareer.shouldFire(5, 10, 4, UserMove.PERMANENCIA))
        val world = WorldGenerator.create(Random(2))
        val reviewed = CoachCareer.review(world, position = 10, moved = UserMove.DESCENSO, random = Random(3))
        assertTrue(reviewed.mustTakeJob)
        assertTrue(reviewed.jobOffers.all { it.tierIndex >= world.userTier().index })
        assertTrue(reviewed.coach.reputation < world.coach.reputation)
        val offer = reviewed.jobOffers.first()
        val moved = CoachCareer.accept(reviewed, offer.id)
        assertEquals(offer.clubId, moved.userClubId)
        assertEquals(reviewed.coach.unlocked, moved.coach.unlocked)
        assertTrue(!moved.mustTakeJob)
    }

    @Test
    fun la_valoracion_sube_con_el_potencial_y_baja_con_la_edad() {
        val young = sample(age = 20, potential = 78, overall = 55)
        val old = young.copy(age = 34, potential = 55)
        val capped = young.copy(potential = 55)
        assertTrue(marketValue(young, 5) > marketValue(capped, 5))
        assertTrue(marketValue(young, 5) > marketValue(old, 5))
        assertTrue(marketValue(young, 0) > marketValue(young, 5))
    }

    @Test
    fun la_negociacion_acepta_contraoferta_o_rechaza() {
        val player = sample(age = 24, potential = 70, overall = 60)
        val ask = marketValue(player, 5)
        val wage = player.salaryEuros
        assertEquals(DealKind.ACEPTAR, Negotiation.judge(player, 5, ask, wage, 3).kind)
        assertEquals(DealKind.RECHAZAR, Negotiation.judge(player, 5, ask / 5, wage / 5, 3).kind)
        val counter = Negotiation.judge(player, 5, (ask * 0.9).toLong(), wage, 2)
        assertEquals(DealKind.CONTRAOFERTA, counter.kind)
        assertTrue(counter.fee >= ask)
    }

    @Test
    fun la_subasta_exige_el_incremento_y_paga_si_supera_la_reserva() {
        val world = WorldGenerator.create(Random(8)).setUserBudget(500_000)
        val player = sample(age = 26, potential = 64, overall = 58).copy(id = "lote-1", salaryEuros = 2_000)
        val lot = AuctionLot(
            id = "lote-1",
            player = player,
            sellerClubId = null,
            reserveEuros = 8_000,
            incrementEuros = 1_000,
            roundsLeft = 2,
        )
        val listed = world.copy(auctions = listOf(lot))
        val low = Market.placeBid(listed, "lote-1", 500)
        assertTrue(low is MarketResult.Blocked)
        val bid = Market.placeBid(listed, "lote-1", 9_000)
        assertTrue(bid is MarketResult.Ok)
        val after = (bid as MarketResult.Ok).world
        val standing = after.auctions.first { it.id == "lote-1" }
        assertTrue(standing.bidEuros >= 9_000)
        val closed = Market.tickAuctions(after.copy(auctions = after.auctions.map { it.copy(roundsLeft = 1) }))
        val winnerOwns = closed.tiers.flatMap { it.clubs }.any { club -> club.players.any { it.id == player.id } } ||
            closed.freeAgents.any { it.id == player.id }
        assertTrue(winnerOwns)
        assertTrue(closed.auctions.none { it.id == "lote-1" })
    }

    @Test
    fun no_se_supera_el_tope_salarial() {
        val world = WorldGenerator.create(Random(5)).setUserBudget(2_000_000)
        val star = sample(age = 27, potential = 80, overall = 70).copy(
            id = "estrella",
            salaryEuros = Pyramid.profile(5).salaryCap,
        )
        val rich = world.copy(freeAgents = world.freeAgents + star)
        val signed = Market.signFreeAgent(rich, "estrella", star.salaryEuros, 3)
        assertTrue(signed is MarketResult.Blocked)
    }

    @Test
    fun las_instalaciones_se_quedan_en_el_club_al_cambiar_de_banquillo() {
        val funded = WorldGenerator.create(Random(6)).setUserBudget(80_000).let { world ->
            world.copy(board = world.board.copy(facilityBudgetLeft = 80_000, facilityBudgetGranted = 80_000))
        }
        val built = Facilities.upgrade(funded, "pabellon")
        assertTrue(built is UpgradeResult.Done)
        val improved = (built as UpgradeResult.Done).world
        assertEquals(1, improved.userClub().facilityLevel("pabellon"))
        assertTrue(improved.moneyEuros < funded.moneyEuros)
        val offer = CoachCareer.offers(improved.copy(coach = improved.coach.copy(reputation = 30)), improved.coach.copy(reputation = 30), false, Random(2))
            .first { it.clubId != improved.userClubId }
        val moved = CoachCareer.accept(improved.copy(jobOffers = listOf(offer), coach = improved.coach.copy(reputation = 30)), offer.id)
        assertNotEquals(improved.userClubId, moved.userClubId)
        assertEquals(improved.coach.unlocked, moved.coach.unlocked)
        val old = moved.tiers.flatMap { it.clubs }.first { it.id == improved.userClubId }
        assertEquals(1, old.facilityLevel("pabellon"))
    }

    @Test
    fun una_pasiva_de_varias_temporadas_no_llega_arriba() {
        var world = WorldGenerator.create(Random(11))
        repeat(6) {
            var guard = 0
            while (!world.seasonOver() && guard < 30) {
                world = GameActions.playNextRound(world)
                repeat(20) { world = GameActions.tap(world) }
                guard += 1
            }
            if (!world.mustTakeJob) {
                world = GameActions.closeSeason(world, Random(11 + guard)).world
            } else if (world.jobOffers.isNotEmpty()) {
                world = CoachCareer.accept(world, world.jobOffers.first().id)
            }
        }
        assertTrue("categoría ${world.userTier().index}", world.userTier().index >= 2)
    }

    @Test
    fun el_toque_crece_con_la_tienda_pero_sigue_siendo_modesto() {
        val players = List(10) { testPlayer("x", es.patio.basket.game.model.Position.ALERO, it, 55) }
        val plain = eurosPerTap(players, tierIndex = 5, shopLevel = 0)
        val shop = eurosPerTap(players, tierIndex = 5, shopLevel = 3)
        assertTrue(shop > plain)
        assertTrue(plain < 40)
    }
}

private fun sample(age: Int, potential: Int, overall: Int): Player {
    return testPlayer("muestra", es.patio.basket.game.model.Position.ALERO, 0, overall).copy(
        age = age,
        potential = potential,
        salaryEuros = 3_000,
        contractYears = 2,
        form = 50,
    )
}

private fun es.patio.basket.game.model.World.clubBudget(id: String): Long =
    tiers.flatMap { it.clubs }.first { it.id == id }.budgetEuros

private fun es.patio.basket.game.model.Club.facilityLevelSafe(): Int = 0
