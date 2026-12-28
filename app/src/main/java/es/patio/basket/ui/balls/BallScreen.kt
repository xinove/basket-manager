package es.patio.basket.ui.balls

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.game.career.BallCategory
import es.patio.basket.game.career.Balls
import es.patio.basket.game.model.World
import es.patio.basket.ui.theme.arcadeCard

@Composable
fun BallScreen(world: World, onEquip: (String) -> Unit, onBack: () -> Unit) {
    var category by remember { mutableStateOf<BallCategory?>(null) }
    val visible = Balls.catalog.filter { category == null || it.category == category }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TextButton(onClick = onBack) { Text("Volver", color = Color.White) }
        Text("Balones", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Elige un balón desbloqueado. Los cerrados muestran cómo conseguirlos.", color = Color(0xFFE8EEF7), fontSize = 14.sp)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = category == null, onClick = { category = null }, label = { Text("Todos") })
                FilterChip(
                    selected = category == BallCategory.MATERIALES,
                    onClick = { category = BallCategory.MATERIALES },
                    label = { Text(BallCategory.MATERIALES.label) },
                )
                FilterChip(
                    selected = category == BallCategory.MULTICOLOR,
                    onClick = { category = BallCategory.MULTICOLOR },
                    label = { Text(BallCategory.MULTICOLOR.label) },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = category == BallCategory.ESPECIALES,
                    onClick = { category = BallCategory.ESPECIALES },
                    label = { Text(BallCategory.ESPECIALES.label) },
                )
                FilterChip(
                    selected = category == BallCategory.LIGAS,
                    onClick = { category = BallCategory.LIGAS },
                    label = { Text(BallCategory.LIGAS.label) },
                )
            }
        }
        visible.forEach { ball ->
            val open = Balls.unlocked(world, ball)
            Row(
                Modifier.fillMaxWidth().arcadeCard().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BallImage(ball.id, Modifier.size(88.dp).alpha(if (open) 1f else 0.72f), ball.title)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(ball.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(ball.line, color = Color(0xFFE8EEF7), fontSize = 13.sp)
                    Text(if (open) "Desbloqueado" else ball.requirement, color = if (open) Color(0xFF7DDEA0) else Color(0xFFFFC46B), fontSize = 13.sp)
                }
                when {
                    world.equippedBall == ball.id -> Text("En uso", color = Color.White, fontSize = 13.sp)
                    open -> Button(onClick = { onEquip(ball.id) }) { Text("Usar") }
                    else -> Text("Cerrado", color = Color.White, fontSize = 13.sp)
                }
            }
        }
        Spacer(
            Modifier
                .fillMaxWidth()
                .height(28.dp)
                .semantics { contentDescription = "Fin de la colección" },
        )
    }
}

@Composable
fun BallUnlockCard(ballIds: List<String>, manual: Boolean, onEquip: () -> Unit, onKeep: () -> Unit) {
    val balls = ballIds.map { Balls.def(it) }
    val featured = balls.last()
    androidx.compose.foundation.layout.Box(
        Modifier.fillMaxSize().background(Color(0x99000000)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(24.dp).arcadeCard().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (balls.size == 1) {
                BallImage(featured.id, Modifier.size(112.dp), featured.title)
                Text("Nuevo balón: ${featured.title}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(featured.line, color = Color.White, fontSize = 15.sp)
            } else {
                Text("Nuevos balones", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    balls.take(4).forEach { ball ->
                        BallImage(ball.id, Modifier.size(64.dp), ball.title)
                    }
                }
                Text(balls.joinToString(" · ") { it.title }, color = Color.White, fontSize = 15.sp)
            }
            if (manual) {
                Button(onClick = onEquip, modifier = Modifier.fillMaxWidth()) {
                    Text(if (balls.size == 1) "Usar este balón" else "Usar ${featured.title}")
                }
                TextButton(onClick = onKeep) { Text("Seguir con el actual", color = Color.White) }
            } else {
                Button(onClick = onKeep, modifier = Modifier.fillMaxWidth()) { Text("Seguir") }
            }
        }
    }
}
