package es.patio.basket.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.R
import es.patio.basket.game.economy.attendance
import es.patio.basket.game.economy.fairTicket
import es.patio.basket.game.economy.pavilionCapacity
import es.patio.basket.game.economy.ticketPriceOf
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.model.World
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier

private val Pixel = FontFamily(Font(R.font.silkscreen_regular))

@Composable
fun TicketStepper(world: World, onTicket: (Int) -> Unit, light: Boolean = false) {
    val club = world.userClub()
    val tier = world.userTier().index
    val pavilion = club.facilityLevel("pabellon")
    val price = ticketPriceOf(club.ticketEuros, tier, pavilion)
    val fair = fairTicket(tier, pavilion)
    val capacity = pavilionCapacity(pavilion)
    val morale = club.players.map { it.morale }.average().toInt()
    val crowd = attendance(capacity, price, fair, morale, club.fans)
    val ink = if (light) Color(0xFF1A1208) else Color.White
    if (!es.patio.basket.game.career.Unlocks.allows(world, es.patio.basket.game.career.Gate.ENTRADAS)) {
        Text("Entrada · Nivel 2", color = ink, fontSize = 15.sp)
        return
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { onTicket(price - 1) }) { Text("−") }
        Text("$price €", color = ink, fontSize = 16.sp)
        Button(onClick = { onTicket(price + 1) }) { Text("+") }
        Text("$crowd/$capacity · ${crowd * price} €", color = ink, fontSize = 14.sp, modifier = Modifier.padding(start = 4.dp))
    }
}
