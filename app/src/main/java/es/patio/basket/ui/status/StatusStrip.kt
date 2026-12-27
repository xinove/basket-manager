package es.patio.basket.ui.status

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.game.league.standings
import es.patio.basket.game.market.inboxCount
import es.patio.basket.game.model.World
import es.patio.basket.game.nextRoundToPlay
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import java.text.NumberFormat
import java.util.Locale

private val Navy = Color(0xFF0E1A33)

@Composable
fun StatusStrip(world: World, onInbox: () -> Unit, onProfile: () -> Unit = {}, modifier: Modifier = Modifier) {
    val club = world.userClub()
    val tier = world.userTier()
    val position = standings(tier).indexOfFirst { it.clubId == club.id } + 1
    val round = world.nextRoundToPlay()
    val seasonNumber = (world.coach.seasons + 1).coerceAtLeast(1)
    val badge = world.inboxCount()
    val money = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-ES")).format(world.moneyEuros)
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .background(Navy)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Stat(Icons.Filled.Payments, "€ $money", Modifier.weight(1.2f))
            Stat(Icons.Filled.CalendarMonth, if (round == null) "Fin" else "T$seasonNumber · J$round", Modifier.weight(1f))
            Mailbox(badge, onInbox)
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Stat(Icons.Filled.Shield, "${tier.name} · ${position}º", Modifier.weight(1.4f))
            Stat(Icons.Filled.Favorite, "Afición ${club.fans}", Modifier.weight(1f))
            Stat(Icons.Filled.Star, "Rep ${world.coach.reputation}", Modifier.weight(0.8f).clickable(onClick = onProfile))
        }
    }
}

@Composable
private fun Stat(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFFFFC46B), modifier = Modifier.size(18.dp))
        Text(
            text,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Mailbox(badge: Int, onInbox: () -> Unit) {
    Box(Modifier.clickable(onClick = onInbox).padding(4.dp)) {
        Icon(Icons.Filled.Mail, contentDescription = "Bandeja", tint = Color.White, modifier = Modifier.size(22.dp))
        if (badge > 0) {
            Text(
                text = badge.coerceAtMost(9).toString(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(Color(0xFFE23B2F))
                    .padding(horizontal = 4.dp),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }
    }
}
