package es.patio.basket.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Domain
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.patio.basket.game.club.ClubLevel
import es.patio.basket.game.club.Crests
import es.patio.basket.game.club.IdlePayout
import es.patio.basket.game.league.SeasonReport
import es.patio.basket.game.league.UserMove
import es.patio.basket.game.userClub
import es.patio.basket.game.world.WorldGenerator
import es.patio.basket.ui.club.ClubScreen
import es.patio.basket.ui.club.CrestPickScreen
import es.patio.basket.ui.home.HomeScreen
import es.patio.basket.ui.market.MarketScreen
import es.patio.basket.ui.roster.RosterScreen
import es.patio.basket.ui.theme.PatioTheme

private enum class Destination(val label: String, val icon: ImageVector) {
    INICIO("Inicio", Icons.Filled.SportsBasketball),
    PLANTILLA("Plantilla", Icons.Filled.Groups),
    CLUB("Club", Icons.Filled.Domain),
    MERCADO("Mercado", Icons.Filled.Storefront),
}

@Composable
fun PatioApp(viewModel: GameViewModel) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onAppForeground()
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            viewModel.onAppForeground()
        }
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val world = state.world
    if (state.loading || world == null) {
        LoadingCourt()
        return
    }
    if (!world.crestChosen) {
        val fresh = world.progress.xp == 0 &&
            world.moneyEuros == WorldGenerator.STARTING_MONEY_EUROS &&
            world.tiers.all { it.results.isEmpty() }
        val club = world.tiers.asSequence().flatMap { it.clubs.asSequence() }.first { it.id == world.userClubId }
        CrestPickScreen(
            clubName = club.name,
            city = club.city,
            freshGame = fresh,
            onChoose = viewModel::chooseCrest,
        )
        return
    }
    val crest = Crests.resolve(world.userClub().crestId, world.userClubId)
    PatioTheme(crest) {
        var destinationName by rememberSaveable { mutableStateOf(Destination.INICIO.name) }
        val destination = Destination.entries.firstOrNull { it.name == destinationName } ?: Destination.INICIO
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
                Destination.INICIO -> HomeScreen(
                    world = world,
                    onTap = viewModel::tap,
                    onOpenClub = { destinationName = Destination.CLUB.name },
                    onOpenRoster = { destinationName = Destination.PLANTILLA.name },
                )
                Destination.PLANTILLA -> RosterScreen(
                    world = world,
                    onRaiseRank = viewModel::raiseRank,
                )
                Destination.CLUB -> ClubScreen(
                    world = world,
                    onUpgradePavilion = viewModel::upgradePavilion,
                    onUpgradeLockers = viewModel::upgradeLockers,
                    onSignSponsor = viewModel::signSponsor,
                )
                Destination.MERCADO -> MarketScreen(world = world)
            }
        }
    }
    state.idlePayout?.let { payout ->
        IdleDialog(payout = payout, onDismiss = viewModel::dismissIdle)
    } ?: state.seasonReport?.let { report ->
        SeasonDialog(report = report, onDismiss = viewModel::dismissReport)
    } ?: state.levelReached?.let { level ->
        LevelDialog(level = level, onDismiss = viewModel::dismissLevel)
    }
    }
}

@Composable
private fun IdleDialog(payout: IdlePayout, onDismiss: () -> Unit) {
    val minutes = (payout.awayMillis / 60_000L).toInt()
    val away = if (minutes < 1) "menos de un minuto" else "$minutes min"
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Recoger")
            }
        },
        title = { Text("Ingresos en segundo plano") },
        text = {
            Text(
                "En $away el club ha sumado ${payout.euros.toEuros()} y ${payout.xp} de prestigio. " +
                    "El tope es de 8 horas.",
            )
        },
    )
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

@Composable
private fun LevelDialog(level: Int, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Seguir")
            }
        },
        title = { Text("Nivel $level · ${ClubLevel.rank(level)}") },
        text = {
            Text("Cada toque suma 1 de prestigio. En segundo plano también: 1 cada 8 segundos, hasta 8 horas.")
        },
    )
}
