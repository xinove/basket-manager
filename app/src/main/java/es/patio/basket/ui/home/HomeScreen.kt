package es.patio.basket.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.patio.basket.game.club
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.league.standings
import es.patio.basket.game.model.World
import es.patio.basket.game.nextUserFixture
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.ui.toEuros
import es.patio.basket.ui.toOrdinalEs

@Composable
fun HomeScreen(world: World, onTap: () -> Unit) {
    val club = world.userClub()
    val tier = world.userTier()
    val table = standings(tier)
    val row = table.first { it.clubId == club.id }
    val position = table.indexOfFirst { it.clubId == club.id } + 1
    val perTap = eurosPerTap(club.players)
    val fixture = world.nextUserFixture()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Temporada ${world.seasonYear} · Presidencia de Jesús",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = club.name, style = MaterialTheme.typography.headlineLarge)
            Text(
                text = "${club.city} · ${tier.name}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (row.played == 0) {
                    "La liga todavía no ha empezado"
                } else {
                    "${position.toOrdinalEs()} · ${row.wins} victorias y ${row.losses} derrotas · ${tableZone(position, table.size, tier.index, world.tiers.size)}"
                },
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Caja del club",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = world.moneyEuros.toEuros(),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Cada toque suma ${perTap.toEuros()}. La plantilla empuja ese ingreso.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        TapButton(
            amount = perTap,
            onTap = onTap,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 8.dp),
        )

        if (fixture != null) {
            val atHome = fixture.homeClubId == club.id
            val opponentId = if (atHome) fixture.awayClubId else fixture.homeClubId
            val opponent = tier.club(opponentId)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Próximo partido · Jornada ${fixture.round}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (atHome) "En casa contra ${opponent.name}" else "A domicilio contra ${opponent.name}",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "El ritmo, la defensa y la jugada se eligen en Liga.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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

private fun tableZone(position: Int, teams: Int, tierIndex: Int, tierCount: Int): String = when {
    tierIndex > 0 && position <= 2 -> "puesto de ascenso"
    tierIndex < tierCount - 1 && position > teams - 2 -> "puesto de descenso"
    else -> "zona media"
}

@Composable
private fun TapButton(amount: Long, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "balon",
    )
    val floaters = remember { mutableStateListOf<Int>() }
    var nextId by remember { mutableIntStateOf(0) }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(188.dp)
                    .scale(scale)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interaction,
                        indication = ripple(bounded = false, radius = 110.dp, color = Color(0xFFF5A524)),
                        onClick = {
                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            onTap()
                            floaters += nextId
                            nextId += 1
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Basketball(Modifier.fillMaxSize())
                Text(
                    text = "TOCA",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF2A1800),
                )
            }
            Text(
                text = "El balón mete dinero en caja",
                modifier = Modifier.padding(top = 10.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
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
        progress.animateTo(1f, tween(durationMillis = 700))
        onDone()
    }
    Text(
        text = "+${amount.toEuros()}",
        modifier = Modifier.offset(y = (-28 - 48 * progress.value).dp),
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun Basketball(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.padding(12.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = Color(0xFFE86A17), radius = radius, center = center)
        val stroke = Stroke(width = radius * 0.045f)
        val ink = Color(0xFF2A1800)
        drawCircle(color = ink, radius = radius, center = center, style = stroke)
        drawLine(ink, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), strokeWidth = radius * 0.04f)
        drawLine(ink, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), strokeWidth = radius * 0.04f)
        drawArc(
            color = ink,
            startAngle = -70f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.95f),
            size = Size(radius * 1.15f, radius * 1.9f),
            style = stroke,
        )
        drawArc(
            color = ink,
            startAngle = 110f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.42f, center.y - radius * 0.95f),
            size = Size(radius * 1.15f, radius * 1.9f),
            style = stroke,
        )
    }
}
