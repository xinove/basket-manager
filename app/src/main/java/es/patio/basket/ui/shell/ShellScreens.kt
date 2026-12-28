package es.patio.basket.ui.shell

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.R
import es.patio.basket.game.career.Gate
import es.patio.basket.game.model.ClubNotice
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.PixelAsset
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.theme.CourtFloor

private val Ink = Color(0xFF102033)
private val White = Color.White

@Composable
fun StartScreen(
    canContinue: Boolean,
    haptics: Boolean,
    ballId: String,
    onContinue: () -> Unit,
    onNewGame: (String, String, Int, Int) -> Unit,
    onProfile: () -> Unit,
    onHaptics: (Boolean) -> Unit,
    onReplay: () -> Unit,
    onReset: () -> Unit,
) {
    var panel by remember { mutableStateOf(Panel.MENU) }
    var name by remember { mutableStateOf("Jesús") }
    var club by remember { mutableStateOf("CB Patio Sur") }
    var preset by remember { mutableIntStateOf(0) }
    var avatar by remember { mutableIntStateOf(0) }
    var confirm by remember { mutableStateOf(false) }
    val bounce by rememberInfiniteTransition(label = "ball").animateFloat(
        initialValue = 0f,
        targetValue = -18f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "bounce",
    )
    Box(Modifier.fillMaxSize().background(Color(0xFF0E1A33))) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 700.dp
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(if (compact) 16.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("PATIO BASKET", color = White, fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            TitleCourt(if (compact) 156.dp else 220.dp, if (compact) 72.dp else 96.dp)
            es.patio.basket.ui.balls.BallImage(
                ballId,
                Modifier.size(if (compact) 92.dp else 120.dp).offset(y = bounce.dp),
                "Balón",
            )
            when (panel) {
                Panel.MENU -> {
                    TitleButton("Continuar", onContinue, enabled = canContinue, primary = true)
                    TitleButton("Nueva partida", { confirm = true })
                    TitleButton("Perfil y logros", onProfile)
                    TitleButton("Ajustes", { panel = Panel.AJUSTES })
                }
                Panel.NUEVA -> {
                    Text("Entrenador", color = White, fontWeight = FontWeight.SemiBold)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Jesús", "Ana", "Lucía", "Marc").forEach { option ->
                            FilledTonalButton(onClick = { name = option }) { Text(option, maxLines = 1) }
                        }
                    }
                    Text("Club", color = White)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("CB Patio Sur", "CB Encina", "CB Roble").forEach { option ->
                            FilledTonalButton(onClick = { club = option }) {
                                Text(option, fontWeight = if (club == option) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
                            }
                        }
                    }
                    Text("Colores", color = White)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Naranja", "Verde", "Granate").forEachIndexed { index, label ->
                            FilledTonalButton(onClick = { preset = index }) {
                                Text(label, fontWeight = if (preset == index) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                    Text("Avatar", color = White)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(4) { index ->
                            val portrait = remember(index, preset) {
                                playerPortrait("avatar-$index", TeamPalettes.resolve("avatar", preset))
                            }
                            Box(
                                Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (avatar == index) Color(0xFFE07020) else Ink)
                                    .clickable { avatar = index },
                            ) {
                                PixelImage(portrait, Modifier.fillMaxSize(), "Avatar $index")
                            }
                        }
                    }
                    Button(onClick = { onNewGame(name, club, preset, avatar) }, modifier = Modifier.fillMaxWidth()) { Text("Empezar") }
                    TextButton(onClick = { panel = Panel.MENU }) { Text("Volver", color = White) }
                }
                Panel.AJUSTES -> {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Vibración", color = White, fontSize = 16.sp)
                        Switch(checked = haptics, onCheckedChange = onHaptics)
                    }
                    TitleButton("Repetir tutorial", onReplay)
                    TitleButton("Borrar partida", onReset)
                    TextButton(onClick = { panel = Panel.MENU }) { Text("Volver", color = White) }
                }
            }
        }
        }
        if (confirm) {
            Column(
                Modifier.align(Alignment.Center).clip(RoundedCornerShape(16.dp)).background(Ink).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("¿Empezar de cero?", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("La partida guardada se sustituye.", color = White, fontSize = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { confirm = false }) { Text("No", color = White) }
                    Button(onClick = { confirm = false; panel = Panel.NUEVA }) { Text("Sí") }
                }
            }
        }
    }
}

@Composable
fun TutorialOverlay(
    step: Int,
    target: androidx.compose.ui.geometry.Rect?,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val lines = listOf(
        "Toca el balón. Cada toque suma un poco al presupuesto del club.",
        "Este es tu quinteto. En Plantilla verás quién sale a la pista.",
        "Pulsa Jugar jornada para disputar el partido de la semana.",
        "El resultado enseña el marcador y el dinero de la jornada.",
        "La directiva te ha marcado un puesto. Cumple y seguirás en el banquillo.",
    )
    val portrait = remember { playerPortrait("mentor", TeamPalettes.of("mentor")) }
    Box(Modifier.fillMaxSize()) {
        Canvas(
            Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            drawRect(Color(0xCC000000))
            if (target != null) {
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(target.left - 8f, target.top - 8f),
                    size = Size(target.width + 16f, target.height + 16f),
                    cornerRadius = CornerRadius(18f, 18f),
                    blendMode = BlendMode.Clear,
                )
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF12243F)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PixelImage(portrait, Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)), "Mentor")
                Text(lines[step.coerceIn(0, lines.lastIndex)], color = White, fontSize = 16.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onSkip) { Text("Saltar", color = White) }
                Button(onClick = onNext) { Text("Siguiente") }
            }
        }
    }
}

@Composable
fun UnlockCard(gate: Gate, onGo: () -> Unit, onLater: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0x99000000)), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(24.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF12243F)).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Nuevo: ${gate.title}", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(gate.line, color = White, fontSize = 16.sp, textAlign = TextAlign.Center)
            Button(onClick = onGo, modifier = Modifier.fillMaxWidth()) { Text("Ir") }
            TextButton(onClick = onLater) { Text("Ahora no", color = White) }
        }
    }
}

@Composable
fun EventCard(notice: ClubNotice, onChoice: (Int) -> Unit, onDismiss: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0x99000000)), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(24.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF12243F)).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (notice.good) Icons.Filled.ThumbUp else Icons.Filled.Warning,
                    contentDescription = if (notice.good) "Bueno" else "Malo",
                    tint = if (notice.good) Color(0xFF7DDEA0) else Color(0xFFFFB4AB),
                )
                Text("Aviso: ${notice.title}", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Text(notice.body, color = White, fontSize = 16.sp)
            if (notice.effect.isNotBlank()) {
                Text(notice.effect, color = if (notice.good) Color(0xFF7DDEA0) else Color(0xFFFFC46B), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            if (!notice.resolved && notice.choiceA != null && notice.choiceB != null) {
                Button(onClick = { onChoice(0) }, modifier = Modifier.fillMaxWidth()) { Text("${notice.choiceA} · ${notice.effect}") }
                Button(onClick = { onChoice(1) }, modifier = Modifier.fillMaxWidth()) { Text("${notice.choiceB} · ${notice.effectB}") }
            } else {
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Entendido") }
            }
        }
    }
}

@Composable
fun LockNote(title: String, level: Int, onDismiss: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0x66000000)).clickable(onClick = onDismiss), contentAlignment = Alignment.Center) {
        Column(
            Modifier.padding(32.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFF12243F)).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Nivel $level", color = White, fontSize = 16.sp)
            Button(onClick = onDismiss) { Text("Entendido") }
        }
    }
}

@Composable
private fun TitleCourt(height: Dp, character: Dp) {
    val left = remember { playerPortrait("titulo-base", TeamPalettes.resolve("patio-sur", 0)) }
    val right = remember { playerPortrait("titulo-pivot", TeamPalettes.resolve("patio-sur", 2)) }
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp)),
    ) {
        PixelAsset(
            R.drawable.bg_media_pista,
            Modifier.fillMaxSize(),
            "Media pista",
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
        )
        PixelImage(left, Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 8.dp).size(character), "Base", fit = true)
        PixelImage(right, Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 8.dp).size(character), "Pívot", fit = true)
    }
}

@Composable
private fun TitleButton(label: String, onClick: () -> Unit, enabled: Boolean = true, primary: Boolean = false) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) Color(0xFFE07020) else Color(0xFF16304F),
            contentColor = Color.White,
            disabledContainerColor = Color(0xFF1E3A5F),
            disabledContentColor = Color(0xFFE8EEF7),
        ),
    ) { Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
}

private enum class Panel { MENU, NUEVA, AJUSTES }
