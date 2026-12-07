package es.patio.basket.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import es.patio.basket.game.userClub
import es.patio.basket.pixel.PixelGrid
import es.patio.basket.pixel.argb
import es.patio.basket.pixel.clubCrest
import es.patio.basket.pixel.navInicio
import es.patio.basket.pixel.navLiga
import es.patio.basket.pixel.navMercado
import es.patio.basket.pixel.navPlantilla
import es.patio.basket.pixel.tintMarks
import es.patio.basket.ui.coach.CoachScreen
import es.patio.basket.ui.facilities.FacilitiesScreen
import es.patio.basket.ui.home.HomeScreen
import es.patio.basket.ui.league.LeagueScreen
import es.patio.basket.ui.market.MarketScreen
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.roster.RosterScreen

private enum class Destination(val label: String, val icon: (() -> PixelGrid)?) {
    INICIO("Inicio", ::navInicio),
    PLANTILLA("Plantilla", ::navPlantilla),
    LIGA("Liga", ::navLiga),
    MERCADO("Mercado", ::navMercado),
    INSTALACIONES("Instalaciones", null),
    ENTRENADOR("Entrenador", null),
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
    val club = world.userClub()
    val crest = remember(club.id) { clubCrest(club.id) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PixelImage(
                    grid = crest,
                    modifier = Modifier.size(42.dp),
                    contentDescription = "Escudo de ${club.shortName}",
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = club.shortName, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = club.city,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Presupuesto",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = world.moneyEuros.toEuros(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                listOf(Destination.INICIO, Destination.PLANTILLA, Destination.LIGA, Destination.MERCADO).forEach { item ->
                    val selected = destination == item
                    NavigationBarItem(
                        selected = selected,
                        onClick = { destinationName = item.name },
                        icon = {
                            val icon = remember(item, selected) {
                                item.icon!!().tintMarks(
                                    mark = if (selected) argb(26, 18, 8) else argb(244, 231, 200),
                                    accent = if (selected) argb(26, 18, 8) else argb(255, 138, 31),
                                )
                            }
                            PixelImage(
                                grid = icon,
                                modifier = Modifier.size(26.dp),
                                contentDescription = item.label,
                            )
                        },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                    )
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
                    onFacilities = { destinationName = Destination.INSTALACIONES.name },
                    onCoach = { destinationName = Destination.ENTRENADOR.name },
                )
                Destination.PLANTILLA -> RosterScreen(world = world)
                Destination.LIGA -> LeagueScreen(
                    world = world,
                    onPlayRound = viewModel::playRound,
                    onCloseSeason = viewModel::closeSeason,
                    onTactics = viewModel::setTactics,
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
            }
        }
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
        title = { Text("Temporada ${report.seasonYear} cerrada") },
        text = {
            Column {
                Text("Has terminado ${report.userPosition.toOrdinalEs()} en ${report.userLeague}.")
                Text(movement, modifier = Modifier.padding(top = 8.dp))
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
