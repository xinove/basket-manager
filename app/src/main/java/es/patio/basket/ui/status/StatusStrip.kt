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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.R
import es.patio.basket.game.league.standings
import es.patio.basket.game.market.inboxCount
import es.patio.basket.game.model.World
import es.patio.basket.game.nextRoundToPlay
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.ui.pixel.PixelAsset
import java.text.NumberFormat
import java.util.Locale

private val Value = TextStyle(fontSize = 15.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFF3DE))
private val Label = TextStyle(fontSize = 11.sp, lineHeight = 13.sp, color = Color(0xFFE4CBA6))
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
            .heightIn(min = 64.dp)
            .background(Navy)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Stat(R.drawable.ic_status_coin, "€ $money", null)
            Stat(R.drawable.ic_status_calendar, "Temp. $seasonNumber", if (round == null) "Fin" else "J$round")
            Mailbox(badge, onInbox)
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Stat(R.drawable.ic_status_shield, tier.name, "${position}º", Modifier.weight(1.6f))
            Stat(R.drawable.ic_status_heart, "Afición", club.fans.toString())
            Stat(R.drawable.ic_status_star, "Rep", world.coach.reputation.toString(), Modifier.clickable(onClick = onProfile))
        }
    }
}

@Composable
private fun Stat(icon: Int, title: String, detail: String?, modifier: Modifier = Modifier) {
    Row(
        modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PixelAsset(icon, Modifier.size(26.dp), null)
        Column {
            Text(title, style = if (detail == null) Value else Label, maxLines = 2, overflow = TextOverflow.Clip)
            if (detail != null) Text(detail, style = Value, maxLines = 1)
        }
    }
}

@Composable
private fun Mailbox(badge: Int, onInbox: () -> Unit) {
    TextButton(onClick = onInbox) {
        Box {
            PixelAsset(R.drawable.ic_status_mail, Modifier.size(28.dp), "Bandeja")
            if (badge > 0) {
                Text(
                    text = badge.coerceAtMost(9).toString(),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Color(0xFFE23B2F))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
