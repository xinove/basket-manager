package es.patio.basket.game.economy

import es.patio.basket.game.GameActions
import es.patio.basket.game.coach.CoachCareer
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.market.Market
import es.patio.basket.game.market.MarketResult
import es.patio.basket.game.model.Club
import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.JobOffer
import es.patio.basket.game.model.SponsorClause
import es.patio.basket.game.model.SponsorDeal
import es.patio.basket.game.model.SponsorOffer
import es.patio.basket.game.model.SponsorSlot
import es.patio.basket.game.model.World
import es.patio.basket.game.league.UserMove
import es.patio.basket.game.seasonOver
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchdayBalanceTest {
    @Test
    fun la_entrada_del_patio_deja_en_positivo_una_victoria_en_casa() {
        assertEquals(8, fairTicket(5, 0))
        assertTrue(fairTicket(0, 0) > fairTicket(5, 0))
        val ledger = matchdayLedger(
            round = 1,
            opponent = "Rayo",
            atHome = true,
            pointsFor = 78,
            pointsAgainst = 70,
            won = true,
            tierIndex = 5,
            pavilionLevel = 0,
            shopLevel = 0,
            ticketEuros = 0,
            morale = 72,
            fans = 50,
            wagesPerRound = 800,
            upkeep = 0,
            sponsor = 0,
        )
        assertEquals(8, ledger.ticketPrice)
        assertTrue(ledger.net > 0)
    }

    @Test
    fun el_precio_de_la_entrada_baja_el_aforo_sin_pasarse_del_pabellon() {
        val capacity = pavilionCapacity(0)
        val fair = fairTicket(5, 0)
        val just = attendance(capacity, fair, fair, 70, 46)
        val dear = attendance(capacity, fair * 3, fair, 70, 46)
        assertTrue(dear < just)
        assertTrue(just <= capacity)
        assertTrue(dear <= capacity)
        val packed = attendance(capacity, 1, fair, 100, 100)
        assertTrue(packed <= capacity)
    }

    @Test
    fun la_aficion_mueve_el_aforo_poco() {
        val capacity = pavilionCapacity(0)
        val fair = fairTicket(5, 0)
        val cold = attendance(capacity, fair, fair, 70, 0)
        val hot = attendance(capacity, fair, fair, 70, 100)
        assertTrue(hot > cold)
        assertTrue(hot <= (cold * 1.25).toInt().coerceAtLeast(cold + 1))
        assertTrue(hot <= capacity)
    }

    @Test
    fun el_balance_de_la_jornada_es_el_unico_cambio_de_presupuesto() {
        val world = WorldGenerator.create(Random(21))
        val before = world.moneyEuros
        val after = GameActions.playNextRound(world)
        val ledger = after.lastLedger!!
        assertEquals(ledger.net, after.moneyEuros - before)
        assertEquals(ledger.income - ledger.costs, ledger.net)
        assertTrue(ledger.attendance <= ledger.capacity)
    }

    @Test
    fun el_patrocinio_entra_en_el_desglose_y_sigue_siendo_corto() {
        val world = WorldGenerator.create(Random(22)).withClub { club ->
            club.copy(
                sponsors = listOf(
                    SponsorDeal("Naranja Fina", SponsorSlot.CAMISETA, 40, 12, 2, SponsorClause.NINGUNA),
                ),
            )
        }
        val after = GameActions.playNextRound(world)
        val ledger = after.lastLedger!!
        assertTrue(ledger.sponsor >= 40)
        assertTrue(ledger.sponsor <= 52)
        assertTrue(SponsorsQuote.patio() < 80)
    }

    @Test
    fun las_ofertas_caducan_al_pasar_una_jornada() {
        val world = WorldGenerator.create(Random(23))
        val job = JobOffer(
            id = "empleo-test",
            clubId = "otro",
            clubName = "Rayo Norte",
            tierIndex = 5,
            tierName = "Liga del Patio",
            years = 2,
            objectives = emptyList(),
            roundsLeft = 1,
            salaryPerSeason = 3_600,
        )
        val sponsor = SponsorOffer(
            id = "publi-test",
            brand = "Madera Vieja",
            slot = SponsorSlot.VALLAS,
            perMatchday = 20,
            winBonus = 8,
            seasons = 1,
            clause = SponsorClause.NINGUNA,
            roundsLeft = 1,
        )
        val seeded = world.copy(jobOffers = listOf(job), sponsorOffers = listOf(sponsor))
        val after = GameActions.playNextRound(seeded)
        assertTrue(after.jobOffers.none { it.id == job.id })
        assertTrue(after.sponsorOffers.none { it.id == sponsor.id })
    }

    @Test
    fun poner_a_la_venta_no_quita_el_toque_y_se_puede_retirar() {
        val world = WorldGenerator.create(Random(24))
        val player = world.userClub().players.first()
        val before = eurosPerTap(
            world.userClub().players,
            world.userTier().index,
            SkillTree.tapMultiplier(world.coach),
            0,
        )
        val listed = Market.listPlayer(world, player.id, 5_000, false)
        assertTrue(listed is MarketResult.Ok)
        val onSale = (listed as MarketResult.Ok).world
        assertTrue(onSale.userClub().players.any { it.id == player.id })
        val during = eurosPerTap(
            onSale.userClub().players,
            onSale.userTier().index,
            SkillTree.tapMultiplier(onSale.coach),
            0,
        )
        assertEquals(before, during)
        val back = Market.withdrawListing(onSale, player.id)
        assertTrue(back.listings.none { it.playerId == player.id })
    }

    @Test
    fun la_nomina_sube_si_se_cumple_y_baja_si_se_falla() {
        val coach = Coach(salaryPerSeason = 4_000, personalEuros = 100, contractYears = 2)
        val raised = CoachCareer.settlePay(coach, met = true, confidence = 70)
        assertTrue(raised.salaryPerSeason > coach.salaryPerSeason)
        assertEquals(coach.personalEuros + raised.salaryPerSeason, raised.personalEuros)
        assertEquals(2, raised.contractYears)
        val cut = CoachCareer.settlePay(coach, met = false, confidence = 20)
        assertTrue(cut.salaryPerSeason < coach.salaryPerSeason)
        assertTrue(cut.contractYears < coach.contractYears)
    }

    @Test
    fun la_directiva_paciente_aguanta_un_puesto_malo_pero_no_el_descenso() {
        assertTrue(!CoachCareer.shouldFire(9, 10, 4, UserMove.PERMANENCIA, confidence = 70, fans = 80))
        assertTrue(CoachCareer.shouldFire(10, 10, 4, UserMove.DESCENSO, confidence = 90, fans = 90))
    }

    @Test
    fun patrocinio_y_taquilla_no_acortan_la_subida() {
        var world = WorldGenerator.create(Random(25))
        repeat(6) {
            var guard = 0
            while (!world.seasonOver() && guard < 30) {
                world.sponsorOffers.firstOrNull()?.let { offer ->
                    val accepted = es.patio.basket.game.market.Sponsors.accept(world, offer.id)
                    if (accepted is MarketResult.Ok) world = accepted.world
                }
                world = GameActions.playNextRound(world)
                repeat(12) { world = GameActions.tap(world) }
                guard += 1
            }
            if (!world.mustTakeJob) {
                world = GameActions.closeSeason(world, Random(25 + guard)).world
            } else if (world.jobOffers.isNotEmpty()) {
                world = CoachCareer.accept(world, world.jobOffers.first().id)
            }
        }
        assertTrue("categoría ${world.userTier().index}", world.userTier().index >= 3)
    }
}

private object SponsorsQuote {
    fun patio(): Long = es.patio.basket.game.market.Sponsors.quote(
        tierIndex = 5,
        reputation = 8,
        pavilion = 0,
        shop = 0,
        slot = SponsorSlot.CAMISETA,
        clause = SponsorClause.NINGUNA,
    )
}

private fun World.withClub(transform: (Club) -> Club): World = copy(
    tiers = tiers.map { tier ->
        tier.copy(clubs = tier.clubs.map { club -> if (club.id == userClubId) transform(club) else club })
    },
)
