package es.patio.basket.ui.pixel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.patio.basket.game.model.Player
import es.patio.basket.pixel.argb
import es.patio.basket.pixel.markDown
import es.patio.basket.pixel.markInjury
import es.patio.basket.pixel.markUp
import es.patio.basket.pixel.tintMarks

@Composable
fun ConditionMarks(player: Player, modifier: Modifier = Modifier) {
    val injured = player.injuryMatchdays > 0 || player.suspendedMatchdays > 0
    val cross = remember { markInjury().tintMarks(argb(226, 48, 42), argb(255, 236, 230)) }
    val up = remember { markUp().tintMarks(argb(46, 160, 74), argb(210, 245, 190)) }
    val down = remember { markDown().tintMarks(argb(232, 120, 32), argb(255, 214, 150)) }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (injured) {
            PixelImage(cross, Modifier.size(12.dp), "Lesión o sanción")
        }
        if (player.formTrend > 0) {
            PixelImage(up, Modifier.size(12.dp), "Media al alza")
        } else if (player.formTrend < 0) {
            PixelImage(down, Modifier.size(12.dp), "Media a la baja")
        }
    }
}

@Composable
fun PortraitWithMarks(
    player: Player,
    portrait: es.patio.basket.pixel.PixelGrid,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        PixelImage(portrait, Modifier.fillMaxSize(), player.fullName, fit = true)
        ConditionMarks(
            player,
            Modifier.align(Alignment.TopCenter),
        )
    }
}
