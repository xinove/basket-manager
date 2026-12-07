package es.patio.basket.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.patio.basket.R
import es.patio.basket.game.club.ClubLevel
import es.patio.basket.game.club.Crests
import es.patio.basket.game.club.IdleIncome
import es.patio.basket.game.club.Pavilion
import es.patio.basket.game.club.PlayerRanks
import es.patio.basket.game.club.incomePerTap
import es.patio.basket.game.model.World
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.ui.club.ClubCrest
import es.patio.basket.ui.club.ClubLevelBar
import es.patio.basket.ui.toEuros

@Composable
fun HomeScreen(
    world: World,
    onTap: () -> Unit,
    onOpenClub: () -> Unit,
    onOpenRoster: () -> Unit,
) {
    val club = world.userClub()
    val tier = world.userTier()
    val perTap = incomePerTap(world)
    val crest = Crests.resolve(club.crestId, club.id)
    val pavilion = Pavilion.steps[world.progress.pavilionLevel]
    val squadRank = PlayerRanks.squadRank(club.players)
    val level = ClubLevel.of(world.progress.xp)
    val nextXp = ClubLevel.nextStart(world.progress.xp)
    val xpLeft = if (nextXp == null) null else (nextXp - world.progress.xp).coerceAtLeast(0)
    val perMinute = IdleIncome.perMinute(perTap)
    val scroll = rememberScrollState()
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClubCrest(crest = crest, modifier = Modifier.size(64.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = club.name, style = MaterialTheme.typography.headlineMedium, maxLines = 2)
                Text(
                    text = "${club.city} · ${tier.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ClubLevelBar(xp = world.progress.xp)
            Text(
                text = if (xpLeft == null) {
                    "Nivel máximo."
                } else {
                    "Faltan $xpLeft para el nivel ${level + 1}. 1 por toque, o 1 cada 8 s en segundo plano."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Caja",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = world.moneyEuros.toEuros(),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatChip(label = "Por toque", value = perTap.toEuros(), modifier = Modifier.weight(1f))
                StatChip(
                    label = "En segundo plano",
                    value = "${perMinute.toEuros()}/min",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        TapButton(
            amount = perTap,
            onTap = onTap,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )

        ShortcutCard(
            title = "Casa del club",
            headline = pavilion.name,
            detail = "Rango de plantilla $squadRank. Aquí se abre el pabellón y la publicidad.",
            onClick = onOpenClub,
        )
        ShortcutCard(
            title = "Plantilla",
            headline = "Rango $squadRank",
            detail = "Sube jugadores de Cantera a Leyenda. Eso abre el pabellón y la publicidad.",
            onClick = onOpenRoster,
        )
    }
}

@Composable
private fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
        )
    }
}

@Composable
private fun ShortcutCard(title: String, headline: String, detail: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = headline, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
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
    var tokenId by remember { mutableIntStateOf(0) }
    var showToken by remember { mutableIntStateOf(0) }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .height(36.dp)
                .fillMaxWidth()
                .clipToBounds(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            if (showToken != 0) {
                MoneyFloater(
                    key = showToken,
                    amount = amount,
                    onDone = { showToken = 0 },
                )
            }
        }
        Box(
            modifier = Modifier
                .size(148.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(color = MaterialTheme.colorScheme.onPrimary),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onTap()
                        tokenId += 1
                        showToken = tokenId
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_fa_basketball),
                contentDescription = "Tocar el balón",
                modifier = Modifier.size(84.dp),
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Text(
            text = "Toca para ingresar",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun MoneyFloater(key: Int, amount: Long, onDone: () -> Unit) {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        progress.animateTo(1f, tween(durationMillis = 700))
        onDone()
    }
    Text(
        text = "+${amount.toEuros()}",
        modifier = Modifier
            .offset(y = (-32f * progress.value).dp)
            .alpha(1f - progress.value),
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
        maxLines = 1,
    )
}
