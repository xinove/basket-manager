package es.patio.basket.ui.status

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.R
import es.patio.basket.game.league.standings
import es.patio.basket.game.market.inboxCount
import es.patio.basket.game.model.World
import es.patio.basket.game.nextRoundToPlay
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.pixel.argb
import es.patio.basket.pixel.clubCrest
import es.patio.basket.pixel.statusGlyph
import es.patio.basket.pixel.tintMarks
import es.patio.basket.ui.pixel.PixelImage

private val Pixel = FontFamily(Font(R.font.silkscreen_regular))
private val Strip = TextStyle(fontFamily = Pixel, fontSize = 8.sp, lineHeight = 11.sp, color = Color(0xFFFFF3DE))
private val Navy = Color(0xFF0E1A33)

@Composable
fun StatusStrip(world: World, onInbox: () -> Unit) {
    val club = world.userClub()
    val tier = world.userTier()
    val position = standings(tier).indexOfFirst { it.clubId == club.id } + 1
    val round = world.nextRoundToPlay()
    val seasonNumber = (world.coach.seasons + 1).coerceAtLeast(1)
    val badge = world.inboxCount()
    val crest = remember(club.id) { clubCrest(club.id) }
    Row(
        modifier = Modifier
            .background(Navy)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Glyph("euro")
        Text("€ ${world.moneyEuros.toStrip()}", style = Strip)
        PixelImage(crest, Modifier.size(16.dp), club.shortName)
        Text("${tier.name} $position.º", style = Strip, modifier = Modifier.weight(1f, fill = false))
        Glyph("calendar")
        Text("Temp. $seasonNumber · ${if (round == null) "Fin" else "J$round"}", style = Strip)
        Glyph("heart")
        Text("Afición ${club.fans}", style = Strip)
        Glyph("star")
        Text("Rep ${world.coach.reputation}", style = Strip)
        TextButton(onClick = onInbox, modifier = Modifier.padding(0.dp)) {
            Box {
                Glyph("mail")
                if (badge > 0) {
                    Text(
                        text = badge.coerceAtMost(9).toString(),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color(0xFFE23B2F))
                            .padding(horizontal = 3.dp),
                        style = Strip.copy(fontSize = 7.sp, color = Color.White),
                    )
                }
            }
        }
    }
}

@Composable
private fun Glyph(kind: String) {
    val grid = remember(kind) { statusGlyph(kind).tintMarks(argb(255, 243, 222), argb(255, 138, 31)) }
    PixelImage(grid, Modifier.size(12.dp), null)
}

private fun Long.toStrip(): String {
    val format = java.text.NumberFormat.getIntegerInstance(java.util.Locale.forLanguageTag("es-ES"))
    return format.format(this)
}
