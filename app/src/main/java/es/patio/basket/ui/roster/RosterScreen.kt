package es.patio.basket.ui.roster

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import es.patio.basket.R
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.match.benchScore
import es.patio.basket.game.match.courtSlots
import es.patio.basket.game.match.lineupScore
import es.patio.basket.game.match.positionFactor
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.jerseyNumber
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.Glyph
import es.patio.basket.ui.pixel.PortraitWithMarks
import es.patio.basket.ui.scoreColor
import es.patio.basket.ui.toEuros

private val Pixel = FontFamily(Font(R.font.silkscreen_regular))
private val Navy = Color(0xFF102033)
private val Card = Color(0xFF12243F)
private val Cream = Color(0xFFFFF6E4)
private val Wood = Color(0xFFC4894F)
private val Orange = Color(0xFFE07020)

private val spotAnchor = mapOf(
    Position.BASE to (0.50f to 0.06f),
    Position.ESCOLTA to (0.80f to 0.38f),
    Position.ALERO to (0.18f to 0.38f),
    Position.ALA_PIVOT to (0.78f to 0.70f),
    Position.PIVOT to (0.34f to 0.70f),
)

@Composable
fun RosterScreen(
    world: World,
    onList: (String, Long, Boolean) -> Unit,
    onWithdraw: (String) -> Unit,
    onRest: (String, Boolean) -> Unit,
    onLineup: (String, String) -> Unit,
    onRelease: (String) -> Unit,
    onRenew: (String) -> Unit,
) {
    val club = world.userClub()
    val colors = remember(club.id) { TeamPalettes.of(club.id) }
    val slots = courtSlots(club)
    val starterIds = slots.map { it.player.id }.toSet()
    val score = lineupScore(club)
    val bench = benchScore(club)
    val perTap = eurosPerTap(club.players, world.userTier().index, SkillTree.tapMultiplier(world.coach), club.facilityLevel("tienda"))
    var selectedId by remember { mutableStateOf<String?>(null) }
    var swapping by remember { mutableStateOf<Position?>(null) }
    val selected = club.players.firstOrNull { it.id == selectedId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text("Plantilla", color = Cream, fontFamily = Pixel, fontSize = 18.sp, modifier = Modifier.padding(top = 12.dp))
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoChip("${score}", scoreColor(score))
                InfoChip(club.players.sumOf { it.valueEuros }.toEuros(), Cream)
                InfoChip(perTap.toEuros() + "/toque", Cream)
            }
            Text("Banquillo $bench", color = scoreColor(bench), fontSize = 14.sp)
        }
        item {
            HalfCourt(slots, colors, club.id) { swapping = it }
        }
        Position.entries.forEach { position ->
            val group = club.players.filter { it.position == position }.sortedByDescending { matchMedia(it) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Glyph(headerGlyph(position), 18.dp)
                    Text(header(position), color = Orange, fontFamily = Pixel, fontSize = 13.sp)
                }
            }
            items(group, key = { it.id }) { player ->
                PlayerRow(player, club.id, starterIds.contains(player.id)) { selectedId = player.id }
            }
        }
        item { Box(Modifier.height(16.dp)) }
    }

    if (selected != null) {
        PlayerSheet(
            player = selected,
            world = world,
            onDismiss = { selectedId = null },
            onList = onList,
            onWithdraw = onWithdraw,
            onRest = onRest,
            onRelease = onRelease,
            onRenew = onRenew,
        )
    }
    val role = swapping
    if (role != null) {
        val others = club.players.filter { it.id != slots.firstOrNull { slot -> slot.role == role }?.player?.id }
            .sortedBy { if (it.position == role) 0 else 1 }
        Dialog(onDismissRequest = { swapping = null }) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Card)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(role.label, color = Cream, fontFamily = Pixel, fontSize = 16.sp)
                others.forEach { player ->
                    val penalty = if (player.position == role) null else "−18%"
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Navy)
                            .clickable {
                                onLineup(role.name, player.id)
                                swapping = null
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(player.fullName, color = Cream, fontSize = 15.sp)
                        Text(penalty ?: "${matchMedia(player)}", color = if (penalty == null) Orange else Color(0xFFFFC857), fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HalfCourt(
    slots: List<es.patio.basket.game.match.CourtSlot>,
    colors: es.patio.basket.pixel.TeamColors,
    clubId: String,
    onSpot: (Position) -> Unit,
) {
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Wood)
            .padding(3.dp),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp)),
        ) {
            val courtWidth = this@BoxWithConstraints.maxWidth
        val courtHeight = this@BoxWithConstraints.maxHeight
        Canvas(Modifier.fillMaxSize()) {
                drawRect(Color(0xFF8A5A32))
                val line = Color(0xFFF7F1E4)
                val hoop = Offset(size.width / 2f, size.height * 0.12f)
                drawCircle(line, radius = size.minDimension * 0.22f, center = Offset(size.width / 2f, size.height * 0.55f), style = Stroke(3f))
                drawLine(line, Offset(size.width * 0.2f, hoop.y), Offset(size.width * 0.8f, hoop.y), strokeWidth = 3f)
                drawLine(line, Offset(size.width * 0.32f, hoop.y), Offset(size.width * 0.32f, size.height * 0.42f), strokeWidth = 3f)
                drawLine(line, Offset(size.width * 0.68f, hoop.y), Offset(size.width * 0.68f, size.height * 0.42f), strokeWidth = 3f)
            }
            slots.forEach { slot ->
                val (fx, fy) = spotAnchor[slot.role] ?: (0.5f to 0.5f)
                val portrait = remember(slot.player.id, clubId) { playerPortrait(slot.player.id, colors) }
                Column(
                    Modifier
                        .offset(x = courtWidth * fx - 32.dp, y = courtHeight * fy)
                        .width(64.dp)
                        .clickable { onSpot(slot.role) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(56.dp).clip(RoundedCornerShape(6.dp)).background(Card)) {
                        PortraitWithMarks(slot.player, portrait, Modifier.fillMaxSize())
                    }
                    Text(
                        jerseyNumber(slot.player.id).toString(),
                        modifier = Modifier.fillMaxWidth().background(Orange),
                        color = Color.White,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(slot.player.lastName, color = Cream, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        matchMedia(slot.player).toString(),
                        color = if (positionFactor(slot.role, slot.player) < 1.0) Color(0xFFFFC857) else Orange,
                        fontFamily = Pixel,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerRow(player: Player, clubId: String, starter: Boolean, onClick: () -> Unit) {
    val colors = remember(clubId) { TeamPalettes.of(clubId) }
    val portrait = remember(player.id, clubId) { playerPortrait(player.id, colors) }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Wood)
            .padding(3.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Card)
            .clickable(onClick = onClick)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF1A2C4E))) {
            PortraitWithMarks(player, portrait, Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f)) {
            Text(player.fullName, color = Cream, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${player.age} años", color = Color(0xFFE4CBA6), fontSize = 13.sp)
        }
        if (starter) Text("●", color = Orange, fontSize = 16.sp)
        Text(matchMedia(player).toString(), color = Orange, fontFamily = Pixel, fontSize = 22.sp)
    }
}

@Composable
private fun InfoChip(text: String, color: Color) {
    Text(
        text,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Card)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        color = color,
        fontSize = 14.sp,
    )
}

private fun header(position: Position): String = when (position) {
    Position.BASE -> "BASES"
    Position.ESCOLTA -> "ESCOLTAS"
    Position.ALERO -> "ALEROS"
    Position.ALA_PIVOT -> "ALA-PÍVOTS"
    Position.PIVOT -> "PÍVOTS"
}

private fun headerGlyph(position: Position): String = when (position) {
    Position.BASE -> "pass"
    Position.ESCOLTA -> "shot"
    Position.ALERO -> "bolt"
    Position.ALA_PIVOT -> "board"
    Position.PIVOT -> "shield"
}
