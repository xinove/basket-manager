package es.patio.basket.ui.club

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.patio.basket.game.club.Crests
import es.patio.basket.game.club.Facilities
import es.patio.basket.game.club.FacilityStep
import es.patio.basket.game.club.Lockers
import es.patio.basket.game.club.Pavilion
import es.patio.basket.game.club.PlayerRanks
import es.patio.basket.game.club.SponsorOffer
import es.patio.basket.game.club.Sponsors
import es.patio.basket.game.club.incomePerTap
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.model.World
import es.patio.basket.game.userClub
import es.patio.basket.ui.toEuros
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ClubScreen(
    world: World,
    onUpgradePavilion: () -> Unit,
    onUpgradeLockers: () -> Unit,
    onSignSponsor: (String) -> Unit,
) {
    val club = world.userClub()
    val crest = Crests.resolve(club.crestId, club.id)
    val progress = world.progress
    val squadRank = PlayerRanks.squadRank(club.players)
    val squad = eurosPerTap(club.players)
    val perTap = incomePerTap(world)
    val sponsor = Sponsors.byId(progress.sponsorId)
    val view = LocalView.current
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClubCrest(crest = crest, modifier = Modifier.size(84.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                Text(text = "El club", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(text = club.name, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = crest.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ClubLevelBar(xp = progress.xp)
            Text(
                text = "Caja ${world.moneyEuros.toEuros()} · toque ${perTap.toEuros()}",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = incomeBreakdown(squad, Facilities.tapMultiplier(progress), sponsor),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FacilityCard(
            title = "Pabellón",
            icon = Icons.Filled.Stadium,
            level = progress.pavilionLevel,
            steps = Pavilion.steps,
            money = world.moneyEuros,
            squadRank = squadRank,
            onUpgrade = {
                view.buzz()
                onUpgradePavilion()
            },
        )
        FacilityCard(
            title = "Vestuarios",
            icon = Icons.Filled.Checkroom,
            level = progress.lockerLevel,
            steps = Lockers.steps,
            money = world.moneyEuros,
            squadRank = squadRank,
            onUpgrade = {
                view.buzz()
                onUpgradeLockers()
            },
        )
        SponsorBlock(
            world = world,
            squadRank = squadRank,
            onSign = { id ->
                view.buzz()
                onSignSponsor(id)
            },
        )
    }
}

@Composable
private fun FacilityCard(
    title: String,
    icon: ImageVector,
    level: Int,
    steps: List<FacilityStep>,
    money: Long,
    squadRank: Int,
    onUpgrade: () -> Unit,
) {
    val current = steps[level.coerceIn(0, steps.lastIndex)]
    val next = steps.getOrNull(level + 1)
    val reason = upgradeReason(money, squadRank, next)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = "${level + 1}/${steps.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Pips(filled = level + 1, total = steps.size)
        Text(text = current.name, style = MaterialTheme.typography.titleLarge)
        Text(
            text = current.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "En el toque: ${current.tapMultiplier.toFactor()}",
            style = MaterialTheme.typography.bodyMedium,
        )
        if (next == null) {
            Text(
                text = "No queda nada más que mejorar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            Text(
                text = "Siguiente: ${next.name} · ${next.cost.toEuros()}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Button(
                onClick = onUpgrade,
                enabled = reason == null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (reason == null) "Mejorar" else "Aún no")
            }
            if (reason != null) {
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SponsorBlock(world: World, squadRank: Int, onSign: (String) -> Unit) {
    val currentTier = Sponsors.tierOf(world.progress.sponsorId)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(text = "Publicidad", style = MaterialTheme.typography.titleMedium)
        }
        Text(
            text = "Un solo patrocinador en la camiseta. El siguiente sustituye al de ahora.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Sponsors.all.forEachIndexed { index, offer ->
            SponsorRow(
                offer = offer,
                state = sponsorState(world, squadRank, index, currentTier),
                onSign = { onSign(offer.id) },
            )
        }
    }
}

private enum class SponsorState {
    WORSE,
    CURRENT,
    READY,
    LOCKED,
}

private fun sponsorState(world: World, squadRank: Int, index: Int, currentTier: Int): SponsorState {
    val offer = Sponsors.all[index]
    return when {
        index == currentTier -> SponsorState.CURRENT
        index < currentTier -> SponsorState.WORSE
        squadRank >= offer.requiredSquadRank &&
            world.progress.pavilionLevel >= offer.requiredPavilion &&
            world.moneyEuros >= offer.cost -> SponsorState.READY
        else -> SponsorState.LOCKED
    }
}

@Composable
private fun SponsorRow(offer: SponsorOffer, state: SponsorState, onSign: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (state == SponsorState.CURRENT) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = offer.name, style = MaterialTheme.typography.titleMedium)
        Text(
            text = offer.line,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "+${offer.perTap.toEuros()} por toque · ${if (offer.cost == 0L) "gratis" else offer.cost.toEuros()}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
        when (state) {
            SponsorState.CURRENT -> Text(
                text = "En la camiseta",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            SponsorState.READY -> Button(onClick = onSign, modifier = Modifier.fillMaxWidth()) {
                Text("Firmar")
            }
            SponsorState.WORSE -> Text(
                text = "Ya quedaste por encima.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SponsorState.LOCKED -> Text(
                text = sponsorLock(offer),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Pips(filled: Int, total: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { index ->
            val on = index < filled
            Box(
                modifier = Modifier
                    .size(if (on) 10.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    ),
            )
        }
    }
}

private fun upgradeReason(money: Long, squadRank: Int, next: FacilityStep?): String? {
    if (next == null) return null
    if (squadRank < next.requiredSquadRank) {
        return "La plantilla está en rango $squadRank. Hace falta ${next.requiredSquadRank}."
    }
    if (money < next.cost) {
        return "Faltan ${(next.cost - money).toEuros()} en caja."
    }
    return null
}

private fun sponsorLock(offer: SponsorOffer): String {
    val pavilion = Pavilion.steps[offer.requiredPavilion].name
    return "Pide rango de plantilla ${offer.requiredSquadRank} y el pabellón «$pavilion»."
}

private fun incomeBreakdown(squad: Long, multiplier: Double, sponsor: SponsorOffer?): String {
    val sponsorText = if (sponsor == null) {
        "sin publicidad"
    } else {
        "${sponsor.name} suma ${sponsor.perTap.toEuros()}"
    }
    return "La plantilla aporta ${squad.toEuros()}. Instalaciones ${multiplier.toFactor()}. $sponsorText."
}

private fun View.buzz() {
    val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        HapticFeedbackConstants.CONFIRM
    } else {
        HapticFeedbackConstants.LONG_PRESS
    }
    performHapticFeedback(code)
}

private fun Double.toFactor(): String {
    val text = String.format(Locale.forLanguageTag("es-ES"), "%.2f", this)
    val percent = ((this - 1.0) * 100).roundToInt()
    val extra = if (percent <= 0) "de base" else "+$percent %"
    return "×$text ($extra)"
}
