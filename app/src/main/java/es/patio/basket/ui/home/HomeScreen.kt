package es.patio.basket.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.patio.basket.game.club
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.league.standings
import es.patio.basket.game.model.World
import es.patio.basket.game.nextUserFixture
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.pixel.PixelGrid
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.clubCrest
import es.patio.basket.pixel.pixelBasketball
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.pixel.asComposeColor
import es.patio.basket.ui.theme.arcadeCard
import es.patio.basket.ui.toEuros
import es.patio.basket.ui.toOrdinalEs
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    world: World,
    onTap: () -> Unit,
    onFacilities: () -> Unit,
    onCoach: () -> Unit,
) {
    val club = world.userClub()
    val tier = world.userTier()
    val table = standings(tier)
    val row = table.first { it.clubId == club.id }
    val position = table.indexOfFirst { it.clubId == club.id } + 1
    val perTap = eurosPerTap(club.players)
    val fixture = world.nextUserFixture()
    val colors = remember(club.id) { TeamPalettes.of(club.id) }
    val star = remember(club.players) { club.players.maxBy { overallOf(it) } }
    val starPortrait = remember(star.id, club.id) { playerPortrait(star.id, colors) }
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Temporada ${world.seasonYear} · Entrenador ${world.coach.name}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = world.board.objectives.firstOrNull()?.description ?: "Sin objetivo del consejo.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onFacilities, modifier = Modifier.weight(1f)) { Text("Instalaciones") }
            Button(onClick = onCoach, modifier = Modifier.weight(1f)) { Text("Entrenador") }
        }
        Text(text = "${club.name} · ${tier.name}", style = MaterialTheme.typography.bodyLarge)
        Text(
            text = if (row.played == 0) {
                "La liga todavía no ha empezado"
            } else {
                "${position.toOrdinalEs()} · ${row.wins} victorias y ${row.losses} derrotas · ${tableZone(position, table.size, tier.index, world.tiers.size)}"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .arcadeCard()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.trim.asComposeColor().copy(alpha = 0.35f)),
            ) {
                PixelImage(
                    grid = starPortrait,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = "Retrato de ${star.fullName}",
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Figura",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(text = star.fullName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${star.position.label} · media ${overallOf(star)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        TapButton(
            amount = perTap,
            onTap = onTap,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Text(
            text = "Cada toque suma ${perTap.toEuros()}",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (fixture != null) {
            val atHome = fixture.homeClubId == club.id
            val opponentId = if (atHome) fixture.awayClubId else fixture.homeClubId
            val opponent = tier.club(opponentId)
            val homeCrest = remember(fixture.homeClubId) { clubCrest(fixture.homeClubId) }
            val awayCrest = remember(fixture.awayClubId) { clubCrest(fixture.awayClubId) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .arcadeCard()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Jornada ${fixture.round}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    CrestName(homeCrest, tier.club(fixture.homeClubId).shortName)
                    Text(text = "vs", style = MaterialTheme.typography.titleLarge)
                    CrestName(awayCrest, tier.club(fixture.awayClubId).shortName)
                }
                Text(
                    text = if (atHome) "Juegas en casa contra ${opponent.name}" else "Sales a domicilio contra ${opponent.name}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        } else {
            Text(
                text = "Temporada terminada. En Liga puedes cerrarla y aplicar ascensos y descensos.",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun CrestName(crest: PixelGrid, name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PixelImage(grid = crest, modifier = Modifier.size(52.dp), contentDescription = "Escudo de $name")
        Text(text = name, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
}

private fun tableZone(position: Int, teams: Int, tierIndex: Int, tierCount: Int): String = when {
    tierIndex > 0 && position <= 2 -> "puesto de ascenso"
    tierIndex < tierCount - 1 && position > teams - 2 -> "puesto de descenso"
    else -> "zona media"
}

@Composable
private fun TapButton(amount: Long, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val ball = remember { pixelBasketball() }
    val scale = remember { Animatable(1f) }
    val floaters = remember { mutableStateListOf<Int>() }
    var nextId by remember { mutableIntStateOf(0) }
    val interaction = remember { MutableInteractionSource() }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(196.dp)
                    .scale(scale.value)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interaction,
                        indication = ripple(bounded = false, radius = 120.dp, color = Color(0xFFFF8A1F)),
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onTap()
                            floaters += nextId
                            nextId += 1
                            scope.launch {
                                scale.snapTo(0.84f)
                                scale.animateTo(
                                    1.08f,
                                    spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                )
                                scale.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                PixelImage(grid = ball, modifier = Modifier.fillMaxSize(), contentDescription = "Balón para sumar dinero")
                Text(
                    text = "TOCA",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF1A1208),
                )
            }
        }
        Row(modifier = Modifier.align(Alignment.TopCenter)) {
            floaters.forEach { id ->
                MoneyFloater(amount = amount, onDone = { floaters.remove(id) })
            }
        }
    }
}

@Composable
private fun MoneyFloater(amount: Long, onDone: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 720))
        onDone()
    }
    Text(
        text = "+${amount.toEuros()}",
        modifier = Modifier.offset(y = (-36 - 56 * progress.value).dp),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleLarge,
    )
}
