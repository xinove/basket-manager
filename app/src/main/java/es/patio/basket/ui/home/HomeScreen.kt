package es.patio.basket.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import es.patio.basket.game.club
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.match.startingFive
import es.patio.basket.game.model.World
import es.patio.basket.game.nextRoundToPlay
import es.patio.basket.game.nextUserFixture
import es.patio.basket.game.seasonOver
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.clubCrest
import es.patio.basket.pixel.jerseyNumber
import es.patio.basket.R
import es.patio.basket.ui.pixel.PixelAsset
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.pixel.PortraitWithMarks
import es.patio.basket.ui.toEuros
import kotlinx.coroutines.launch

private val NavyCard = Color(0xFF0E1A33)
private val WoodFrame = Color(0xFFC4894F)

@Composable
fun HomeScreen(
    world: World,
    onTap: () -> Unit,
    onPlay: () -> Unit,
    onCloseSeason: () -> Unit,
) {
    val club = world.userClub()
    val tier = world.userTier()
    val colors = remember(club.id) { TeamPalettes.of(club.id) }
    val crest = remember(club.id) { clubCrest(club.id) }
    val perTap = eurosPerTap(
        club.players,
        tier.index,
        SkillTree.tapMultiplier(world.coach),
        club.facilityLevel("tienda"),
    )
    val five = startingFive(club)
    val fixture = world.nextUserFixture()
    val round = world.nextRoundToPlay()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PixelImage(crest, Modifier.size(84.dp), "Escudo de ${club.shortName}")
        TapBall(amount = perTap, onTap = onTap)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(WoodFrame)
                .padding(3.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(NavyCard)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Quinteto", color = Color(0xFFFFF3DE), style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    five.forEach { player ->
                        val portrait = remember(player.id, club.id) { playerPortrait(player.id, colors) }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Column(
                                Modifier
                                    .padding(horizontal = 2.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFFE6D2A2))
                                    .padding(2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .background(Color(0xFF1A2C4E)),
                                ) {
                                    PortraitWithMarks(player, portrait, Modifier.fillMaxSize())
                                }
                                Text(
                                    jerseyNumber(player.id).toString(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFE07020))
                                        .padding(vertical = 2.dp),
                                    color = Color(0xFFFFF6E4),
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (fixture != null) {
            val opponentId = if (fixture.homeClubId == club.id) fixture.awayClubId else fixture.homeClubId
            val opponent = tier.club(opponentId)
            val opponentCrest = remember(opponent.id) { clubCrest(opponent.id) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(WoodFrame)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(NavyCard)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Próximo partido: vs",
                    color = Color(0xFFFFF3DE),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                PixelImage(opponentCrest, Modifier.size(28.dp), opponent.shortName)
                Text(opponent.shortName, color = Color(0xFFFFF3DE), style = MaterialTheme.typography.titleSmall)
            }
        }
        if (round != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFE07020))
                    .clickable(onClick = onPlay)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("▶  JUGAR JORNADA  ◀", color = Color(0xFFFFF6E4), style = MaterialTheme.typography.titleLarge)
            }
        } else if (world.seasonOver()) {
            Button(
                onClick = onCloseSeason,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF8A1F), contentColor = Color(0xFF1A1208)),
            ) {
                Text("CERRAR TEMPORADA", style = MaterialTheme.typography.titleSmall)
            }
        }
        club.sponsors.firstOrNull { it.slot == es.patio.basket.game.model.SponsorSlot.CAMISETA }?.let { deal ->
            val logo = remember(deal.brand) { es.patio.basket.pixel.sponsorLogo(deal.brand) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PixelImage(logo, Modifier.size(36.dp), deal.brand)
                Text(deal.brand, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFF3DE))
            }
        }
    }
}

@Composable
private fun TapBall(amount: Long, onTap: () -> Unit) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val ball = R.drawable.ball_pixel
    val scale = remember { Animatable(1f) }
    val floaters = remember { mutableStateListOf<Int>() }
    var nextId by remember { mutableIntStateOf(0) }
    Box(contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(168.dp)
                .scale(scale.value)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onTap()
                        floaters += nextId
                        nextId += 1
                        scope.launch {
                            scale.snapTo(0.84f)
                            scale.animateTo(1.08f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                            scale.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                        }
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            PixelAsset(ball, Modifier.fillMaxSize(), "Balón para sumar al presupuesto")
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
        modifier = Modifier.offset(y = (-24 - 48 * progress.value).dp),
        color = Color(0xFFFF8A1F),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )
}
