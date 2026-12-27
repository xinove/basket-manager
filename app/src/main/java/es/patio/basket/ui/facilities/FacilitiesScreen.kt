package es.patio.basket.ui.facilities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.patio.basket.game.facilities.Facilities
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.pixel.facilityIcon
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.theme.arcadeCard
import es.patio.basket.ui.toEuros

@Composable
fun FacilitiesScreen(world: es.patio.basket.game.model.World, onUpgrade: (String) -> Unit, onBack: () -> Unit) {
    val club = world.userClub()
    val tier = world.userTier().index
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("Volver") }
        Text(text = "Instalaciones", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Obra autorizada esta temporada: ${world.board.facilityBudgetLeft.toEuros()} de ${world.board.facilityBudgetGranted.toEuros()}. El presupuesto del club paga la obra.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Facilities.kinds.forEach { kind ->
            val basic = kind.id == "pabellon" || kind.id == "vestuarios"
            val gate = if (basic) es.patio.basket.game.career.Gate.OBRAS else es.patio.basket.game.career.Gate.OBRAS_MAS
            val open = es.patio.basket.game.career.Unlocks.allows(world, gate)
            val site = Facilities.site(club, kind.id)
            val next = site.level + 1
            val cost = if (next <= Facilities.MAX_LEVEL) Facilities.costFor(tier, next) else 0L
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .arcadeCard()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PixelImage(
                    grid = facilityIcon(kind.id),
                    modifier = Modifier.size(48.dp),
                    contentDescription = kind.name,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = kind.name, style = MaterialTheme.typography.titleMedium)
                    Text(text = "Nivel ${site.level}/${Facilities.MAX_LEVEL}. ${kind.effect}", style = MaterialTheme.typography.bodySmall)
                    if (site.matchdaysLeft > 0) {
                        Text(
                            text = "En obras hacia el nivel ${site.pendingLevel}. Faltan ${site.matchdaysLeft} jornadas.",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                if (!open) {
                    Text("Nivel ${gate.level}", color = Color.White)
                } else if (next <= Facilities.MAX_LEVEL && site.matchdaysLeft == 0) {
                    Button(onClick = { onUpgrade(kind.id) }) { Text(cost.toEuros()) }
                }
            }
        }
    }
}
