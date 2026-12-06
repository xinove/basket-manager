package es.patio.basket.ui.market

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.userClub
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.closedShop
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.pixel.asComposeColor
import es.patio.basket.ui.theme.arcadeCard
import es.patio.basket.ui.toEuros

@Composable
fun MarketScreen(world: World) {
    val club = world.userClub()
    val colors = remember(club.id) { TeamPalettes.of(club.id) }
    val shop = remember { closedShop() }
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
                .arcadeCard()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PixelImage(
                grid = shop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentDescription = "Puesto del mercado con la persiana echada",
            )
            Text(
                text = "Persiana bajada",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "En esta entrega no se ficha ni se vende. El valor y la ficha ya están calculados: servirán para comprar, vender y, más adelante, pagar salarios.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
        Text(text = "Lo que ya mueve el dinero", style = MaterialTheme.typography.titleMedium)
        Text("Cada jugador multiplica el toque según su media y su puesto.")
        Text("Un base o un pívot de calidad rinde un poco más que un alero del mismo nivel.")
        Text("El estadio llegará después y sumará ingreso el día de partido y en el toque.")
        Text(text = "Activos de ${club.shortName}", style = MaterialTheme.typography.titleMedium)
        assets.forEach { player ->
            val portrait = remember(player.id, club.id) { playerPortrait(player.id, colors) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .arcadeCard()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.trim.asComposeColor().copy(alpha = 0.28f)),
                ) {
                    PixelImage(
                        grid = portrait,
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = null,
                    )
                }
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
