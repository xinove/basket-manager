package es.patio.basket.ui.coach

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.R
import es.patio.basket.game.career.CareerProgress
import es.patio.basket.game.model.World
import es.patio.basket.game.userClub
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.PixelImage

private val Pixel = FontFamily(Font(R.font.silkscreen_regular))
private val Navy = Color(0xFF12243F)
private val Cream = Color(0xFFFFF6E4)

@Composable
fun ProfileScreen(world: World, onBack: () -> Unit) {
    val coach = world.coach
    val colors = remember(world.userClubId) { TeamPalettes.of(world.userClubId) }
    val portrait = remember(coach.name) { playerPortrait("entrenador-${coach.name}", colors) }
    val rank = CareerProgress.level(coach.xp)
    val (into, need) = CareerProgress.levelSpan(coach.xp)
    val wins = if (coach.matches == 0) 0 else coach.wins * 100 / coach.matches
    Column(
        Modifier.fillMaxSize().background(Color(0xFF102033)).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TextButton(onClick = onBack) { Text("Volver") }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PixelImage(portrait, Modifier.size(84.dp).clip(RoundedCornerShape(8.dp)).background(Navy), coach.name)
            Column {
                Text(coach.name, color = Cream, fontFamily = Pixel, fontSize = 18.sp)
                Text("Nivel $rank", color = Color(0xFFFFC44D), fontFamily = Pixel, fontSize = 14.sp)
                Text("${world.userClub().shortName}", color = Cream, fontSize = 14.sp)
            }
        }
        LinearProgressIndicator(
            progress = { (into / need.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
            color = Color(0xFFE07020),
            trackColor = Navy,
        )
        Text("$into / $need XP", color = Cream, fontSize = 13.sp)
        Stat("Temporadas", coach.seasons.toString())
        Stat("Ligas", coach.leaguesPlayed.toString())
        Stat("Partidos", coach.matches.toString())
        Stat("Victorias", "$wins %")
        Stat("Ascensos", coach.promotions.toString())
        Stat("Títulos", coach.titles.toString())
        Stat("Clubes", coach.clubsCoached.toString())
        Stat("Destituciones", coach.firings.toString())
        Stat("Nómina cobrada", "${coach.personalEuros} €")
        Stat("Toques", coach.taps.toString())
        Stat("Mejor quinteto", coach.bestLineup.toString())
        Text("Logros", color = Cream, fontFamily = Pixel, fontSize = 16.sp)
        CareerProgress.logros.forEach { logro ->
            val value = logro.read(coach)
            val unlocked = logro.id in coach.logros
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Navy).padding(8.dp)) {
                Text("${logro.medal.uppercase()}  ${logro.title}", color = if (unlocked) Color(0xFFFFC44D) else Cream, fontSize = 14.sp)
                LinearProgressIndicator(
                    progress = { (value / logro.target.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = medalColor(logro.medal),
                    trackColor = Color(0xFF1A2C4E),
                )
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color(0xFFE4CBA6), fontSize = 15.sp)
        Text(value, color = Cream, fontSize = 15.sp)
    }
}

private fun medalColor(medal: String): Color = when (medal) {
    "oro" -> Color(0xFFFFC44D)
    "plata" -> Color(0xFFD5D8DE)
    else -> Color(0xFFC4894F)
}
