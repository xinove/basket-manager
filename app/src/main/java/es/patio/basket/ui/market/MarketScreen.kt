package es.patio.basket.ui.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.userClub
import es.patio.basket.ui.toEuros

@Composable
fun MarketScreen(world: World) {
    val club = world.userClub()
    val assets = club.players.sortedByDescending { it.valueEuros }.take(5)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(text = "Mercado", style = MaterialTheme.typography.headlineMedium)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "La ventanilla está cerrada",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "En esta entrega no se ficha ni se vende. El valor y la ficha de cada jugador ya están calculados: servirán para comprar, vender y, más adelante, pagar salarios.",
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Text(text = "Lo que ya mueve el dinero", style = MaterialTheme.typography.titleMedium)
        Text("Cada jugador multiplica el toque según su media y su puesto.")
        Text("Un base o un pívot de calidad rinde un poco más que un alero del mismo nivel.")
        Text("El estadio llegará después y sumará ingreso el día de partido y en el toque.")
        Text(text = "Activos de ${club.shortName}", style = MaterialTheme.typography.titleMedium)
        assets.forEach { player ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = player.fullName, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "${player.position.label} · media ${overallOf(player)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    text = player.valueEuros.toEuros(),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
