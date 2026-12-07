package es.patio.basket.game.club

import es.patio.basket.game.GameActions
import es.patio.basket.game.model.ClubProgress
import es.patio.basket.game.nextUserFixture
import es.patio.basket.game.userClub
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionTest {
    @Test
    fun el_nivel_sube_en_los_umbrales_y_se_queda_en_el_techo() {
        assertEquals(1, ClubLevel.of(0))
        assertEquals(1, ClubLevel.of(29))
        assertEquals(2, ClubLevel.of(30))
        assertEquals(3, ClubLevel.of(90))
        assertEquals(ClubLevel.MAX, ClubLevel.of(100_000))
        assertNull(ClubLevel.nextStart(100_000))
        assertEquals(1f, ClubLevel.fraction(100_000))
    }

    @Test
    fun el_escudo_se_queda_en_el_club_del_usuario() {
        val world = WorldGenerator.create(Random(8))
        val chosen = GameActions.chooseCrest(world, "leon")
        assertTrue(chosen.crestChosen)
        assertEquals("leon", chosen.userClub().crestId)
        assertEquals(world.tiers.flatMap { it.clubs }.filter { it.id != world.userClubId }.map { it.crestId },
            chosen.tiers.flatMap { it.clubs }.filter { it.id != world.userClubId }.map { it.crestId })
        assertEquals(world, GameActions.chooseCrest(world, "no-existe"))
    }

    @Test
    fun el_pabellon_cobra_y_exige_nivel() {
        val rich = WorldGenerator.create(Random(1)).copy(moneyEuros = 100_000)
        val blocked = GameActions.upgradePavilion(
            rich.copy(progress = ClubProgress(xp = 0), moneyEuros = 100),
        )
        assertEquals(0, blocked.progress.pavilionLevel)
        val bought = GameActions.upgradePavilion(rich)
        assertEquals(1, bought.progress.pavilionLevel)
        assertEquals(rich.moneyEuros - Pavilion.steps[1].cost, bought.moneyEuros)
        val stillShort = GameActions.upgradePavilion(bought)
        assertEquals(1, stillShort.progress.pavilionLevel)
    }

    @Test
    fun el_patrocinio_no_baja_de_nivel_y_suma_en_el_toque() {
        val base = WorldGenerator.create(Random(2)).copy(moneyEuros = 50_000)
        val signed = GameActions.signSponsor(base, "espiga")
        assertEquals("espiga", signed.progress.sponsorId)
        assertEquals(base.moneyEuros, signed.moneyEuros)
        val kept = GameActions.signSponsor(signed, "espiga")
        assertEquals("espiga", kept.progress.sponsorId)
        val tooSoon = GameActions.signSponsor(signed, "valle")
        assertEquals("espiga", tooSoon.progress.sponsorId)
        assertTrue(incomePerTap(signed) == incomePerTap(base) + Sponsors.perTap("espiga"))
    }

    @Test
    fun vestuario_y_pabellon_multiplican_el_toque() {
        val world = WorldGenerator.create(Random(5)).copy(
            moneyEuros = 20_000,
            progress = ClubProgress(xp = ClubLevel.startOf(4)),
        )
        val dressed = GameActions.upgradeLockers(world)
        assertEquals(1, dressed.progress.lockerLevel)
        assertTrue(incomePerTap(dressed) > incomePerTap(world))
    }

    @Test
    fun subir_el_rango_cuesta_dinero_y_el_toque_crece() {
        val world = WorldGenerator.create(Random(6)).copy(moneyEuros = 50_000)
        val player = world.userClub().players.first()
        val raised = GameActions.raiseRank(world, player.id)
        val updated = raised.userClub().players.first { it.id == player.id }
        assertEquals(player.rank + 1, updated.rank)
        assertTrue(raised.moneyEuros < world.moneyEuros)
        assertTrue(incomePerTap(raised) > incomePerTap(world))
        val broke = GameActions.raiseRank(world.copy(moneyEuros = 1), player.id)
        assertEquals(player.rank, broke.userClub().players.first { it.id == player.id }.rank)
    }

    @Test
    fun la_jornada_da_experiencia_y_taquilla_solo_en_casa() {
        val world = WorldGenerator.create(Random(1))
        val fixture = world.nextUserFixture()
        assertTrue(fixture != null)
        val atHome = fixture!!.homeClubId == world.userClubId
        val played = GameActions.playNextRound(world)
        val xp = played.progress.xp
        assertTrue(xp == ClubLevel.WIN || xp == ClubLevel.LOSS)
        val won = xp == ClubLevel.WIN
        val expectedGate = if (atHome) Pavilion.gate(0, won) else 0L
        assertEquals(world.moneyEuros + expectedGate, played.moneyEuros)
    }
}
