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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import es.patio.basket.game.career.Gate
import es.patio.basket.game.career.Unlocks
import es.patio.basket.ui.shell.EventCard
import es.patio.basket.ui.shell.LockNote
import es.patio.basket.ui.shell.StartScreen
import es.patio.basket.ui.shell.TutorialOverlay
import es.patio.basket.ui.shell.UnlockCard

private enum class Destination(val label: String, val icon: ImageVector) {
    INICIO("Inicio", Icons.Filled.Home),
    PLANTILLA("Plantilla", Icons.Filled.Groups),
    LIGA("Liga", Icons.Filled.EmojiEvents),
    MERCADO("Mercado", Icons.Filled.Storefront),
    INSTALACIONES("Obras", Icons.Filled.Apartment),
    ENTRENADOR("Míster", Icons.Filled.SportsBasketball),
    BALONES("Balones", Icons.Filled.SportsBasketball),
    BANDEJA("Bandeja", Icons.Filled.Home),
    PERFIL("Perfil", Icons.Filled.Home),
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
    var lock by remember { mutableStateOf<Gate?>(null) }
    if (state.atTitle) {
        StartScreen(
            canContinue = true,
            haptics = world.haptics,
            ballId = world.equippedBall,
            onContinue = viewModel::continueGame,
            onNewGame = viewModel::startCareer,
            onProfile = {
                destinationName = Destination.PERFIL.name
                viewModel.continueGame()
            },
            onHaptics = viewModel::setHaptics,
            onReplay = viewModel::replayTutorial,
            onReset = { viewModel.startCareer("Jesús", "CB Patio Sur", 0, 0) },
        )
        return
    }
    val destination = Destination.valueOf(destinationName)
    val tabGate = mapOf(
        Destination.MERCADO to Gate.MERCADO,
        Destination.INSTALACIONES to Gate.OBRAS,
        Destination.ENTRENADOR to Gate.STAFF,
    )
    val anchors = remember { mutableStateMapOf<String, androidx.compose.ui.geometry.Rect>() }
    Box(Modifier.fillMaxSize().background(Color(0xFF0E1A33))) {
        CourtFloor(Modifier.fillMaxWidth().height(10.dp).align(Alignment.BottomCenter).alpha(0.28f))
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            StatusStrip(
                world = world,
                onInbox = {
                    if (Unlocks.allows(world, Gate.BANDEJA)) destinationName = Destination.BANDEJA.name
                    else lock = Gate.BANDEJA
                },
                onProfile = { destinationName = Destination.PERFIL.name },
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
                    val gate = tabGate[item]
                    val locked = gate != null && !Unlocks.allows(world, gate)
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected && !locked) Color(0xFFE07020) else Color.Transparent)
                            .clickable {
                                if (locked && gate != null) lock = gate else destinationName = item.name
                            }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = if (locked) Icons.Filled.Lock else item.icon,
                            contentDescription = if (locked) "Bloqueado" else item.label,
                            tint = if (selected && !locked) Color(0xFF1A1208) else Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            item.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 11.sp,
                            color = if (selected && !locked) Color(0xFF1A1208) else Color.White,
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
                    onTicket = viewModel::setTicket,
                    onAnchor = { key, rect -> anchors[key] = rect },
                    onBalls = { destinationName = Destination.BALONES.name },
                )
                Destination.PLANTILLA -> RosterScreen(
                    world = world,
                    onList = viewModel::listPlayer,
                    onWithdraw = viewModel::withdrawPlayer,
                    onRest = viewModel::setResting,
                    onLineup = viewModel::setLineup,
                    onRelease = viewModel::releasePlayer,
                    onRenew = viewModel::renewPlayer,
                    onSuggest = viewModel::suggestLineup,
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
                    onProfile = { destinationName = Destination.PERFIL.name },
                    onHire = viewModel::hireAide,
                    onBack = { destinationName = Destination.INICIO.name },
                )
                Destination.BALONES -> es.patio.basket.ui.balls.BallScreen(
                    world = world,
                    onEquip = viewModel::equipBall,
                    onBack = { destinationName = Destination.INICIO.name },
                )
                Destination.PERFIL -> es.patio.basket.ui.coach.ProfileScreen(
                    world = world,
                    onBack = { destinationName = Destination.ENTRENADOR.name },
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
                    onChooseEvent = viewModel::chooseEvent,
                )
            }
        }
    }
    }
    world.lastLedger?.let { ledger ->
        es.patio.basket.ui.result.MatchResultScreen(
            world = world,
            ledger = ledger,
            onDismiss = viewModel::dismissLedger,
            onTicket = viewModel::setTicket,
            tutorial = !world.tutorialDone && world.tutorialStep == 3,
            onTutorialNext = {
                viewModel.advanceTutorial()
                viewModel.dismissLedger()
            },
            onTutorialSkip = viewModel::skipTutorial,
        )
    }
    world.toast?.let { text ->
        Box(Modifier.fillMaxSize().padding(top = 80.dp), contentAlignment = Alignment.TopCenter) {
            Text(
                text,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE07020))
                    .clickable { viewModel.dismissToast() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                color = Color(0xFF1A1208),
            )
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
    if (world.lastLedger == null && !world.tutorialDone) {
        val key = when (world.tutorialStep) {
            0 -> "ball"
            1 -> "lineup"
            2 -> "play"
            4 -> "goal"
            else -> "ball"
        }
        TutorialOverlay(
            step = world.tutorialStep,
            target = anchors[key],
            onNext = viewModel::advanceTutorial,
            onSkip = viewModel::skipTutorial,
        )
    }
    if (world.lastLedger == null) world.unlockNotice?.let { id ->
        val gate = Gate.entries.firstOrNull { it.name == id }
        if (gate != null) {
            UnlockCard(
                gate = gate,
                onGo = {
                    viewModel.acknowledgeUnlock()
                    destinationName = when (gate) {
                        Gate.MERCADO, Gate.SUBASTAS, Gate.CANJES -> Destination.MERCADO.name
                        Gate.OBRAS, Gate.OBRAS_MAS -> Destination.INSTALACIONES.name
                        Gate.STAFF, Gate.ARBOL -> Destination.ENTRENADOR.name
                        Gate.BANDEJA, Gate.BANQUILLOS -> Destination.BANDEJA.name
                        Gate.ENTRADAS -> Destination.INICIO.name
                    }
                },
                onLater = viewModel::acknowledgeUnlock,
            )
        }
    }
    val shownEvent = if (world.lastLedger != null) null else world.events.firstOrNull { it.id == world.pendingEventId }
        ?: if (world.lastLedger != null) null else world.events.firstOrNull { !it.read && world.unlockNotice == null && world.tutorialDone }
    shownEvent?.let { notice ->
        EventCard(
            notice = notice,
            onChoice = { option -> viewModel.chooseEvent(notice.id, option) },
            onDismiss = { viewModel.dismissEvent(notice.id) },
        )
    }
    val ballNotices = es.patio.basket.game.career.Balls.pending(world)
    if (world.lastLedger == null && world.unlockNotice == null && ballNotices.isNotEmpty()) {
        es.patio.basket.ui.balls.BallUnlockCard(
            ballIds = ballNotices,
            manual = world.ballManual,
            onEquip = { viewModel.acknowledgeBall(true) },
            onKeep = { viewModel.acknowledgeBall(false) },
        )
    }
    lock?.let { gate ->
        LockNote(gate.title, gate.level) { lock = null }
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
