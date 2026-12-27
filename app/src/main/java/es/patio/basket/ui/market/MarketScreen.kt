package es.patio.basket.ui.market

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.marketValue
import es.patio.basket.game.economy.wageFor
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.model.OfferStatus
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.TransferWindow
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.tierOf
import es.patio.basket.game.transferWindow
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.game.windowOpen
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.closedShop
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.theme.arcadeCard
import es.patio.basket.ui.toEuros

private fun sectionsFor(world: World): List<String> = buildList {
    if (es.patio.basket.game.career.Unlocks.allows(world, es.patio.basket.game.career.Gate.SUBASTAS)) add("Subastas")
    add("Comprar")
    add("Ofertas")
    add("Libres")
}

@Composable
fun MarketScreen(
    world: World,
    onBid: (String) -> Unit,
    onBuy: (String, Long, Long, Int) -> Unit,
    onSignFree: (String, Long, Int) -> Unit,
    onAcceptOffer: (String) -> Unit,
    onRejectOffer: (String) -> Unit,
    onCounter: (String) -> Unit,
    onTrade: (String, String, Long) -> Unit,
) {
    var section by remember { mutableIntStateOf(0) }
    val window = world.transferWindow()
    val open = world.windowOpen()
    val sections = sectionsFor(world)
    val scout = SkillTree.seesPotential(world.coach) ||
        world.userClub().facilityLevel("ojeadores") >= 2 ||
        es.patio.basket.game.career.Staff.revealsPotential(world)
    val reserve = SkillTree.seesReserve(world.coach) || world.userClub().facilityLevel("ojeadores") >= 3
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(text = "Mercado", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = when (window) {
                TransferWindow.PRETEMPORADA -> "Ventana de pretemporada abierta."
                TransferWindow.INVIERNO -> "Mercado de invierno abierto."
                TransferWindow.CERRADO -> "Mercado cerrado. Vuelve en pretemporada o a mitad de liga."
            },
            color = if (open) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!open) {
            PixelImage(grid = closedShop(), modifier = Modifier.fillMaxWidth().size(120.dp), contentDescription = "Persiana bajada")
        }
        world.messages.firstOrNull()?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            sections.forEachIndexed { index, label ->
                FilterChip(selected = section == index, onClick = { section = index }, label = { Text(label) })
            }
        }
        when (sections.getOrNull(section)) {
            "Subastas" -> world.auctions.forEach { lot ->
                val minimum = if (lot.leaderClubId == null) lot.incrementEuros else lot.bidEuros + lot.incrementEuros
                MarketCard(lot.player, world, scout) {
                    Text("Puja ${lot.bidEuros.toEuros()} · sube ${lot.incrementEuros.toEuros()}")
                    Text(if (reserve) "Reserva ${lot.reserveEuros.toEuros()}" else "Reserva oculta")
                    Text("Cierra en ${lot.roundsLeft} jornadas.")
                    if (open) Button(onClick = { onBid(lot.id) }) { Text("Pujar ${minimum.toEuros()}") }
                }
            }
            "Comprar" -> world.tiers.flatMap { it.clubs }
                .filter { it.id != world.userClubId }
                .flatMap { club -> club.players.map { club to it } }
                .sortedByDescending { marketValue(it.second, world.tierOf(it.first.id).index) }
                .take(12)
                .forEach { (club, player) ->
                    val tier = world.tierOf(club.id).index
                    val price = marketValue(player, tier)
                    val wage = wageFor(overallOf(player), world.userTier().index)
                    MarketCard(player, world, scout) {
                        Text("${club.shortName} · ${price.toEuros()}")
                        if (open) {
                            Button(onClick = { onBuy(player.id, price, wage, 3) }) { Text("Oferta de mercado") }
                            Button(onClick = { onBuy(player.id, (price * 0.8).toLong(), wage, 2) }) { Text("Oferta baja") }
                            val mine = world.userClub().players.minByOrNull { it.valueEuros }
                            if (mine != null && es.patio.basket.game.career.Unlocks.allows(world, es.patio.basket.game.career.Gate.CANJES)) {
                                val gap = (price - marketValue(mine, world.userTier().index)).coerceAtLeast(0)
                                Button(onClick = { onTrade(mine.id, player.id, gap) }) {
                                    Text("Canje + ${gap.toEuros()}")
                                }
                            }
                        }
                    }
                }
            "Ofertas" -> world.offers.filter { it.status == OfferStatus.PENDIENTE || it.status == OfferStatus.CONTRAOFERTA }.forEach { offer ->
                val player = world.userClub().players.firstOrNull { it.id == offer.playerId }
                Text(player?.fullName ?: offer.playerId, style = MaterialTheme.typography.titleMedium)
                Text("${offer.fee.toEuros()} · ficha ${offer.salaryPerSeason.toEuros()} · ${offer.years} años · ${offer.status.name.lowercase()}")
                if (offer.status == OfferStatus.PENDIENTE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onAcceptOffer(offer.id) }) { Text("Aceptar") }
                        Button(onClick = { onCounter(offer.id) }) { Text("Contraoferta") }
                        Button(onClick = { onRejectOffer(offer.id) }) { Text("Rechazar") }
                    }
                }
            }
            else -> world.freeAgents.forEach { player ->
                val wage = wageFor(overallOf(player), world.userTier().index)
                MarketCard(player, world, scout) {
                    if (open) Button(onClick = { onSignFree(player.id, wage, 2) }) { Text("Fichar por ${wage.toEuros()}") }
                }
            }
        }
    }
}

@Composable
private fun MarketCard(player: Player, world: World, scout: Boolean, extra: @Composable () -> Unit) {
    val colors = remember(world.userClubId) { TeamPalettes.of(world.userClubId) }
    val portrait = remember(player.id) { playerPortraitSafe(player, colors) }
    Column(
        modifier = Modifier.fillMaxWidth().arcadeCard().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PixelImage(grid = portrait, modifier = Modifier.size(48.dp), contentDescription = player.fullName)
            Column {
                Text(player.fullName, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${player.position.label} · ${player.age} años · media ${overallOf(player)}" +
                        if (scout) " · potencial ${player.potential}" else " · potencial ??",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        extra()
    }
}

private fun playerPortraitSafe(player: Player, colors: es.patio.basket.pixel.TeamColors) =
    es.patio.basket.pixel.playerPortrait(player.id, colors)
