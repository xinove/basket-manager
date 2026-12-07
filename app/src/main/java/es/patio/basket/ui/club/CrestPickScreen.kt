package es.patio.basket.ui.club

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.patio.basket.game.club.Crests
import es.patio.basket.ui.theme.PatioTheme

@Composable
fun CrestPickScreen(
    clubName: String,
    city: String,
    freshGame: Boolean,
    onChoose: (String) -> Unit,
) {
    var selectedId by rememberSaveable { mutableStateOf(Crests.all.first().id) }
    val selected = Crests.byId(selectedId) ?: Crests.all.first()
    PatioTheme(crest = selected) {
        Box(modifier = Modifier.fillMaxSize()) {
        CourtBackdrop()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (freshGame) "Primera Nacional" else "Tu partida sigue aquí",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Elige el escudo",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "$clubName de $city sale a pista con este blasón. El nivel, el pabellón y la publicidad vienen después.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = 6.dp)) {
                Canvas(modifier = Modifier.size(210.dp)) {
                    drawCircle(
                        color = Color(selected.primary).copy(alpha = 0.45f),
                        radius = size.minDimension * 0.42f,
                    )
                }
                ClubCrest(crest = selected, modifier = Modifier.size(168.dp))
            }
            Text(
                text = selected.name,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = selected.blurb,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Crests.all.chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        row.forEach { crest ->
                            val picked = crest.id == selected.id
                            Box(
                                modifier = Modifier
                                    .size(74.dp)
                                    .semantics { contentDescription = crest.name }
                                    .border(
                                        width = if (picked) 2.dp else 0.dp,
                                        color = if (picked) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(18.dp),
                                    )
                                    .clickable { selectedId = crest.id }
                                    .padding(4.dp),
                            ) {
                                ClubCrest(crest = crest, modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }
            Button(
                onClick = { onChoose(selected.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(52.dp),
            ) {
                Text(
                    text = "Este es mi escudo",
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        }
    }
}

@Composable
private fun CourtBackdrop() {
    val line = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    Canvas(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val paint = line
        val midY = size.height * 0.42f
        drawLine(paint, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 3f)
        drawCircle(
            color = paint,
            radius = size.width * 0.18f,
            center = Offset(size.width / 2f, midY),
            style = Stroke(width = 3f),
        )
        drawCircle(
            color = paint,
            radius = 8f,
            center = Offset(size.width / 2f, midY),
        )
    }
}
