package es.patio.basket.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.patio.basket.game.league.SeasonReport
import es.patio.basket.game.league.UserMove
import es.patio.basket.R
import es.patio.basket.ui.pixel.PixelAsset
import es.patio.basket.ui.coach.CoachScreen
import es.patio.basket.ui.inbox.InboxScreen
import es.patio.basket.ui.status.StatusStrip
import es.patio.basket.ui.theme.CourtFloor
import es.patio.basket.ui.facilities.FacilitiesScreen
import es.patio.basket.ui.home.HomeScreen
import es.patio.basket.ui.league.LeagueScreen
import es.patio.basket.ui.market.MarketScreen
import es.patio.basket.ui.roster.RosterScreen

private enum class Destination(val label: String, val icon: Int, val iconOff: Int) {
    INICIO("Inicio", R.drawable.ic_nav_inicio, R.drawable.ic_nav_inicio_off),
    PLANTILLA("Plantilla", R.drawable.ic_nav_plantilla, R.drawable.ic_nav_plantilla),
    LIGA("Liga", R.drawable.ic_nav_liga, R.drawable.ic_nav_liga),
    MERCADO("Mercado", R.drawable.ic_nav_mercado, R.drawable.ic_nav_mercado),
    INSTALACIONES("Obras", R.drawable.ic_nav_instalaciones, R.drawable.ic_nav_instalaciones),
    ENTRENADOR("Míster", R.drawable.ic_nav_entrenador, R.drawable.ic_nav_entrenador),
    BANDEJA("Bandeja", 0, 0),
}

@Composable
fun PatioApp(viewModel: GameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val world = state.world
    if (state.loading || world == null) {
        LoadingCourt()
        return
    }
    var destinationName by rememberSaveable { mutableStateOf(Destination.INICIO.name) }
    val destination = Destination.valueOf(destinationName)
    Box(Modifier.fillMaxSize()) {
        CourtFloor(Modifier.fillMaxSize())
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            StatusStrip(
                world = world,
                onInbox = { destinationName = Destination.BANDEJA.name },
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
            )
        },
        bottomBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0E1A33))
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(72.dp)
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(
                    Destination.INICIO,
                    Destination.PLANTILLA,
                    Destination.LIGA,
                    Destination.MERCADO,
                    Destination.INSTALACIONES,
                    Destination.ENTRENADOR,
                ).forEach { item ->
                    val selected = destination == item
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0xFFE07020) else Color.Transparent)
                            .clickable { destinationName = item.name }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PixelAsset(
                            id = if (selected) item.icon else item.iconOff,
                            modifier = Modifier.size(28.dp),
                            contentDescription = item.label,
                        )
                        Text(
                            item.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 11.sp,
                            color = if (selected) Color(0xFF1A1208) else Color(0xFFFFF3DE),
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (destination) {
                Destination.INICIO -> HomeScreen(
                    world = world,
                    onTap = viewModel::tap,
                    onPlay = viewModel::playRound,
                    onCloseSeason = viewModel::closeSeason,
                )
                Destination.PLANTILLA -> RosterScreen(
                    world = world,
                    onList = viewModel::listPlayer,
                    onWithdraw = viewModel::withdrawPlayer,
                    onRest = viewModel::setResting,
                    onLineup = viewModel::setLineup,
                    onRelease = viewModel::releasePlayer,
                    onRenew = viewModel::renewPlayer,
                )
                Destination.LIGA -> LeagueScreen(
                    world = world,
                    onPlayRound = viewModel::playRound,
                    onCloseSeason = viewModel::closeSeason,
                    onTactics = viewModel::setTactics,
                    onTicket = viewModel::setTicket,
                )
                Destination.MERCADO -> MarketScreen(
                    world = world,
                    onBid = viewModel::bid,
                    onBuy = viewModel::buy,
                    onSignFree = viewModel::signFree,
                    onAcceptOffer = viewModel::acceptOffer,
                    onRejectOffer = viewModel::rejectOffer,
                    onCounter = viewModel::counterOffer,
                    onTrade = viewModel::trade,
                )
                Destination.INSTALACIONES -> FacilitiesScreen(
                    world = world,
                    onUpgrade = viewModel::upgrade,
                    onBack = { destinationName = Destination.INICIO.name },
                )
                Destination.ENTRENADOR -> CoachScreen(
                    world = world,
                    onLearn = viewModel::learn,
                    onAcceptJob = viewModel::acceptJob,
                    onBack = { destinationName = Destination.INICIO.name },
                )
                Destination.BANDEJA -> InboxScreen(
                    world = world,
                    onBack = { destinationName = Destination.INICIO.name },
                    onAcceptJob = viewModel::acceptJob,
                    onAcceptOffer = viewModel::acceptOffer,
                    onRejectOffer = viewModel::rejectOffer,
                    onCounter = viewModel::counterOffer,
                    onAcceptSponsor = viewModel::acceptSponsor,
                    onRejectSponsor = viewModel::rejectSponsor,
                    onNegotiateSponsor = viewModel::negotiateSponsor,
                    onMarkRead = viewModel::markReportsRead,
                )
            }
        }
    }
    }
    world.lastLedger?.let { ledger ->
        MatchdayDialog(ledger, onDismiss = viewModel::dismissLedger)
    }
    state.seasonReport?.let { report ->
        SeasonDialog(report = report, onDismiss = viewModel::dismissReport)
    }
    state.notice?.let { text ->
        AlertDialog(
            onDismissRequest = viewModel::dismissNotice,
            confirmButton = { TextButton(onClick = viewModel::dismissNotice) { Text("Empezar") } },
            title = { Text("Nueva partida") },
            text = { Text(text) },
        )
    }
    if (world.mustTakeJob) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            title = { Text("Destituido") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("El consejo te ha cesado. Elige otro banquillo. El árbol de conocimiento se queda contigo.")
                    world.jobOffers.forEach { offer ->
                        TextButton(onClick = { viewModel.acceptJob(offer.id) }) {
                            Text("${offer.clubName} · ${offer.tierName}")
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun MatchdayDialog(ledger: es.patio.basket.game.model.MatchdayLedger, onDismiss: () -> Unit) {
    val score = if (ledger.atHome) {
        "${ledger.pointsFor}–${ledger.pointsAgainst}"
    } else {
        "${ledger.pointsAgainst}–${ledger.pointsFor}"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Seguir") } },
        title = { Text(if (ledger.won) "Victoria" else "Derrota") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${if (ledger.atHome) "Casa" else "Fuera"} vs ${ledger.opponent}")
                Text("Marcador $score", style = MaterialTheme.typography.titleLarge)
                Text("Entradas ${ledger.ticketPrice} € · ${ledger.attendance}/${ledger.capacity}")
                Text("Taquilla ${ledger.tickets.toEuros()}")
                Text("Tienda ${ledger.merch.toEuros()}")
                Text("Prima ${ledger.prize.toEuros()}")
                Text("Patrocinio ${ledger.sponsor.toEuros()}")
                Text("Fichas −${ledger.wages.toEuros()}")
                Text("Viaje −${ledger.travel.toEuros()}")
                Text("Mantenimiento −${ledger.upkeep.toEuros()}")
                Text(
                    "Balance ${ledger.net.toEuros()}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        },
    )
}

@Composable
private fun LoadingCourt() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1220)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color(0xFFFF8A1F))
            Text(
                text = "Preparando la pista…",
                modifier = Modifier.padding(top = 16.dp),
                color = Color(0xFFF4E7C8),
            )
        }
    }
}

@Composable
private fun SeasonDialog(report: SeasonReport, onDismiss: () -> Unit) {
    val movement = when (report.userMoved) {
        UserMove.ASCENSO -> "El club asciende a ${report.newLeague}."
        UserMove.DESCENSO -> "El club desciende a ${report.newLeague}."
        UserMove.PERMANENCIA -> "El club se mantiene en ${report.newLeague}."
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Seguir")
            }
        },
        title = { Text("Año ${report.seasonYear} cerrado") },
        text = {
            Column {
                Text("Has terminado ${report.userPosition.toOrdinalEs()} en ${report.userLeague}.")
                Text(movement, modifier = Modifier.padding(top = 8.dp))
                Text(
                    "Empieza el año ${report.seasonYear + 1}. El sueldo del entrenador se liquida al margen del presupuesto del club.",
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    text = "Campeones",
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                    fontWeight = FontWeight.SemiBold,
                )
                report.champions.forEach { line ->
                    Text(line)
                }
            }
        },
    )
}
