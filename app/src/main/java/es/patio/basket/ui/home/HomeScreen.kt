package es.patio.basket.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import es.patio.basket.R
import es.patio.basket.game.club
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.match.courtSlots
import es.patio.basket.game.match.lineupScore
import es.patio.basket.game.model.World
import es.patio.basket.game.nextRoundToPlay
import es.patio.basket.game.nextUserFixture
import es.patio.basket.game.seasonOver
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.clubCrest
import es.patio.basket.pixel.jerseyNumber
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.PixelAsset
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.pixel.PortraitWithMarks
import es.patio.basket.ui.scoreColor
import es.patio.basket.ui.toEuros
import kotlinx.coroutines.launch

private val Pixel = FontFamily(Font(R.font.silkscreen_regular))
private val Navy = Color(0xFF12243F)
private val Cream = Color(0xFFFFF6E4)
private val Orange = Color(0xFFE07020)
private val Wood = Color(0xFFC4894F)
private val Ink = Color(0xFF1A1208)

@Composable
fun HomeScreen(
    world: World,
    onTap: () -> Unit,
    onPlay: () -> Unit,
    onCloseSeason: () -> Unit,
    onTicket: (Int) -> Unit,
    onAnchor: (String, androidx.compose.ui.geometry.Rect) -> Unit = { _, _ -> },
    onBalls: () -> Unit = {},
) {
    val club = world.userClub()
    val tier = world.userTier()
    val colors = remember(club.id, world.colorPreset) { TeamPalettes.resolve(club.id, world.colorPreset) }
    val crest = remember(club.id, world.colorPreset) { clubCrest(club.id, colors) }
    val perTap = eurosPerTap(
        club.players,
        tier.index,
        SkillTree.tapMultiplier(world.coach),
        club.facilityLevel("tienda"),
    )
    val five = courtSlots(club)
    val score = lineupScore(world.userClub())
    val fixture = world.nextUserFixture()
    val round = world.nextRoundToPlay()
    Column(Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ClubShield(club.shortName, crest, Modifier.width(132.dp))
        TapBall(
            amount = perTap,
            haptics = world.haptics,
            ballId = world.equippedBall,
            onTap = onTap,
            modifier = Modifier.onGloballyPositioned { onAnchor("ball", it.boundsInRoot()) },
        )
        androidx.compose.material3.Button(
            onClick = onBalls,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1E3A5F),
                contentColor = Color.White,
            ),
        ) {
            Text("Balones", color = Color.White, fontSize = 15.sp)
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Wood)
                .padding(4.dp)
                .onGloballyPositioned { onAnchor("lineup", it.boundsInRoot()) },
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Navy)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("◆", color = Orange, fontSize = 14.sp)
                    Text(
                        "  Quinteto  ",
                        color = Cream,
                        fontSize = 16.sp,
                    )
                    Text("◆", color = Orange, fontSize = 14.sp)
                    Text(
                        "  $score",
                        color = scoreColor(score),
                        fontSize = 16.sp,
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    five.forEach { slot ->
                        val portrait = remember(slot.player.id, club.id) { playerPortrait(slot.player.id, colors) }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF1A2C4E)),
                            ) {
                                PortraitWithMarks(slot.player, portrait, Modifier.fillMaxSize())
                            }
                            Text(
                                jerseyNumber(slot.player.id).toString(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Orange)
                                    .padding(vertical = 2.dp),
                                color = Color.White,
                                fontSize = 18.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
        if (fixture != null) {
            val opponentId = if (fixture.homeClubId == club.id) fixture.awayClubId else fixture.homeClubId
            val opponent = tier.club(opponentId)
            val opponentCrest = remember(opponent.id) { clubCrest(opponent.id) }
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Wood)
                    .padding(4.dp),
            ) {
                Text(
                    "Próximo partido:",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Navy)
                        .padding(vertical = 8.dp),
                    color = Cream,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Navy)
                        .padding(vertical = 12.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text("vs", color = Color.White, fontSize = 18.sp)
                    PixelImage(opponentCrest, Modifier.padding(horizontal = 10.dp).size(48.dp), opponent.shortName)
                    Text(opponent.shortName, color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center)
                }
                Box(Modifier.fillMaxWidth().background(Navy).padding(horizontal = 12.dp, vertical = 8.dp)) {
                    TicketStepper(world, onTicket, light = false)
                }
            }
        }
        val goal = world.board.objectives.firstOrNull()?.description ?: "Cumple el objetivo de la directiva."
        Text(
            "Objetivo: $goal",
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Navy)
                .padding(12.dp)
                .onGloballyPositioned { onAnchor("goal", it.boundsInRoot()) },
            color = Color.White,
            fontSize = 15.sp,
        )
    }
        if (round != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .height(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF8A3A08))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Orange)
                    .clickable(onClick = onPlay)
                    .onGloballyPositioned { onAnchor("play", it.boundsInRoot()) },
                contentAlignment = Alignment.Center,
            ) {
                Text("▶  JUGAR JORNADA  ◀", color = Cream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        } else if (world.seasonOver()) {
            Button(
                onClick = onCloseSeason,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Ink),
            ) {
                Text("CERRAR TEMPORADA", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun ClubShield(name: String, crest: es.patio.basket.pixel.PixelGrid, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val path = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.96f)
                lineTo(size.width * 0.08f, size.height * 0.62f)
                lineTo(size.width * 0.08f, size.height * 0.16f)
                lineTo(size.width * 0.5f, size.height * 0.04f)
                lineTo(size.width * 0.92f, size.height * 0.16f)
                lineTo(size.width * 0.92f, size.height * 0.62f)
                close()
            }
            drawPath(path, Color(0xFFE07020))
            val inner = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.88f)
                lineTo(size.width * 0.16f, size.height * 0.60f)
                lineTo(size.width * 0.16f, size.height * 0.22f)
                lineTo(size.width * 0.5f, size.height * 0.12f)
                lineTo(size.width * 0.84f, size.height * 0.22f)
                lineTo(size.width * 0.84f, size.height * 0.60f)
                close()
            }
            drawPath(inner, Color(0xFF12243F))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("★  ★  ★", color = Color(0xFFFFC44D), fontSize = 10.sp)
            Text("CB", color = Cream, fontSize = 20.sp)
            PixelImage(crest, Modifier.size(36.dp), null)
        }
    }
        Text(
            name.uppercase(),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun Sparkles() {
    Canvas(Modifier.size(width = 160.dp, height = 18.dp)) {
        val spots = listOf(0.15f to 0.4f, 0.32f to 0.8f, 0.5f to 0.2f, 0.68f to 0.7f, 0.84f to 0.35f)
        spots.forEach { (x, y) ->
            drawCircle(Color(0xFFFFE08A), radius = 3f, center = Offset(size.width * x, size.height * y))
        }
    }
}

@Composable
private fun TapBall(amount: Long, haptics: Boolean, ballId: String, onTap: () -> Unit, modifier: Modifier = Modifier) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(1f) }
    val floaters = remember { mutableStateListOf<Int>() }
    var nextId by remember { mutableIntStateOf(0) }
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(156.dp)
                .scale(scale.value)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (haptics) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onTap()
                        floaters += nextId
                        nextId += 1
                        scope.launch {
                            scale.snapTo(0.9f)
                            scale.animateTo(1.06f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                            scale.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                        }
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            es.patio.basket.ui.balls.BallImage(ballId, Modifier.fillMaxSize(), "Balón para sumar al presupuesto")
        }
        floaters.forEach { id ->
            Floater(amount, onDone = { floaters.remove(id) })
        }
    }
}

@Composable
private fun Floater(amount: Long, onDone: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(700))
        onDone()
    }
    Text(
        "+${amount.toEuros()}",
        modifier = Modifier.offset(y = (-20 - 56 * progress.value).dp),
        color = Color(0xFFFFC44D),
        fontSize = 18.sp,
        textAlign = TextAlign.Center,
    )
}
