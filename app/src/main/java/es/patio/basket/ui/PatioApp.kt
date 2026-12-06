package es.patio.basket.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.patio.basket.game.league.SeasonReport
import es.patio.basket.game.league.UserMove
import es.patio.basket.ui.home.HomeScreen
import es.patio.basket.ui.league.LeagueScreen
import es.patio.basket.ui.market.MarketScreen
import es.patio.basket.ui.roster.RosterScreen

private enum class Destination(val label: String, val icon: ImageVector) {
    INICIO("Inicio", Icons.Filled.SportsBasketball),
    PLANTILLA("Plantilla", Icons.Filled.Groups),
    LIGA("Liga", Icons.Filled.EmojiEvents),
    MERCADO("Mercado", Icons.Filled.Storefront),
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Destination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = destination == item,
                        onClick = { destinationName = item.name },
                        icon = { Icon(item.icon, contentDescription = item.label) },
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
                Destination.INICIO -> HomeScreen(world = world, onTap = viewModel::tap)
                Destination.PLANTILLA -> RosterScreen(world = world)
                Destination.LIGA -> LeagueScreen(
                    world = world,
                    onPlayRound = viewModel::playRound,
                    onCloseSeason = viewModel::closeSeason,
                    onTactics = viewModel::setTactics,
                )
                Destination.MERCADO -> MarketScreen(world = world)
            }
        }
    }
    state.seasonReport?.let { report ->
        SeasonDialog(report = report, onDismiss = viewModel::dismissReport)
    }
}

@Composable
private fun LoadingCourt() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Preparando la pista…",
                modifier = Modifier.padding(top = 16.dp),
                color = MaterialTheme.colorScheme.onBackground,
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
