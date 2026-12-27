package es.patio.basket.ui.roster

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import es.patio.basket.R
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.marketValue
import es.patio.basket.game.economy.tapWithout
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.market.SquadMoves
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.Glyph
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.pixel.PortraitWithMarks
import es.patio.basket.ui.toEuros

private val Pixel = FontFamily(Font(R.font.silkscreen_regular))
private val Navy = Color(0xFF12243F)
private val Cream = Color(0xFFFFF6E4)
private val Wood = Color(0xFFC4894F)
private val Orange = Color(0xFFE07020)

@Composable
fun PlayerSheet(
    player: Player,
    world: World,
    onDismiss: () -> Unit,
    onList: (String, Long, Boolean) -> Unit,
    onWithdraw: (String) -> Unit,
    onRest: (String, Boolean) -> Unit,
    onRelease: (String) -> Unit,
    onRenew: (String) -> Unit,
) {
    val club = world.userClub()
    val colors = remember(club.id, world.colorPreset) { TeamPalettes.resolve(club.id, world.colorPreset) }
    val portrait = remember(player.id, club.id) { playerPortrait(player.id, colors) }
    val listed = world.listings.any { it.playerId == player.id }
    val price = marketValue(player, world.userTier().index)
    val impact = tapWithout(
        club.players,
        player.id,
        world.userTier().index,
        SkillTree.tapMultiplier(world.coach),
        club.facilityLevel("tienda"),
    )
    val severance = SquadMoves.severance(player, world.coach)
    val renew = SquadMoves.renewCost(player)
    val canRelease = club.players.size > Pyramid.MIN_SQUAD && world.moneyEuros >= severance
    var confirmFire by remember { mutableStateOf(false) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Wood)
                    .padding(4.dp),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Navy)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.fillMaxWidth()) {
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(colors.trim.let { Color(it) }.copy(alpha = 0.35f)),
                        ) {
                            PortraitWithMarks(player, portrait, Modifier.fillMaxSize())
                        }
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF3A2416))
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) { Glyph("close", 22.dp) }
                    }
                    Text(player.fullName, color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    if (es.patio.basket.game.career.Staff.revealsPotential(world)) {
                        Text("Potencial ${player.potential}", color = Color.White, fontSize = 14.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Chip(player.position.label, "shield")
                        Text("${player.age}", color = Cream, fontSize = 16.sp)
                        Text("${matchMedia(player)}", color = Orange, fontSize = 28.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Chip(player.valueEuros.toEuros(), "coin")
                        Chip(player.salaryEuros.toEuros(), "tag")
                        Chip("${if (impact > 0) "−" else ""}${impact.toEuros()}/toque", "shot")
                    }
                    SkillRow("shot", player.shooting)
                    SkillRow("pass", player.playmaking)
                    SkillRow("shield", player.defense)
                    SkillRow("board", player.rebounding)
                    SkillRow("bolt", player.athleticism)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Action("bed", if (player.resting) "Rotación" else "Descanso", Modifier.weight(1f)) {
                            onRest(player.id, !player.resting)
                        }
                        Action(if (listed) "close" else "tag", if (listed) "Retirar" else "Vender", Modifier.weight(1f)) {
                            if (listed) onWithdraw(player.id) else onList(player.id, price, false)
                        }
                        Action("gavel", "Subasta", Modifier.weight(1f)) { onList(player.id, price, true) }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Action("door", "Despedir", Modifier.weight(1f), danger = true, enabled = canRelease) {
                            confirmFire = true
                        }
                        Action("pen", "Renovar", Modifier.weight(1f), enabled = player.contractYears < 4 && world.moneyEuros >= renew) {
                            onRenew(player.id)
                        }
                    }
                }
            }
        }
    }
    if (confirmFire) {
        Dialog(onDismissRequest = { confirmFire = false }) {
            Column(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Navy)
                    .border(3.dp, Color(0xFFE23B2F), RoundedCornerShape(12.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Glyph("door", 48.dp, danger = true)
                Text(severance.toEuros(), color = Cream, fontSize = 22.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Action("close", "No", Modifier.width(96.dp)) { confirmFire = false }
                    Action("door", "Sí", Modifier.width(96.dp), danger = true) {
                        confirmFire = false
                        onRelease(player.id)
                        onDismiss()
                    }
                }
            }
        }
    }
}

@Composable
private fun Chip(text: String, icon: String) {
    Row(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1A2C4E))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Glyph(icon, 16.dp)
        Text(text, color = Cream, fontSize = 13.sp)
    }
}

@Composable
private fun SkillRow(icon: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Glyph(icon, 18.dp)
        LinearProgressIndicator(
            progress = { (value / 99f).coerceIn(0f, 1f) },
            modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(6.dp)),
            color = Orange,
            trackColor = Color(0xFF1A2C4E),
        )
        Text(value.toString(), color = Cream, fontSize = 16.sp, modifier = Modifier.width(28.dp), textAlign = TextAlign.End)
    }
}

@Composable
private fun Action(
    icon: String,
    label: String,
    modifier: Modifier = Modifier,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .height(64.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (danger) Color(0xFF5A1814) else Color(0xFF1A2C4E))
            .border(2.dp, if (danger) Color(0xFFE23B2F) else Wood, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Glyph(icon, 22.dp, danger = danger)
        Text(label, color = if (enabled) Cream else Color(0xFF8A8070), fontSize = 14.sp, maxLines = 1)
    }
}
