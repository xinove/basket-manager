package es.patio.basket.ui.result

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import es.patio.basket.game.match.courtSlots
import es.patio.basket.game.match.lineupScore
import es.patio.basket.game.model.MatchdayLedger
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.userClub
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.clubCrest
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.home.TicketStepper
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.scoreColor
import es.patio.basket.ui.toEuros

private val Pixel = FontFamily(Font(R.font.silkscreen_regular))
private val Navy = Color(0xFF12243F)
private val Cream = Color(0xFFFFF6E4)
private val Wood = Color(0xFFC4894F)
private val Green = Color(0xFF1F8A4C)
private val Red = Color(0xFFB42323)
private val Income = Color(0xFF3DDB7A)
private val Expense = Color(0xFFFF6B6B)

@Composable
fun MatchResultScreen(
    world: World,
    ledger: MatchdayLedger,
    onDismiss: () -> Unit,
    onTicket: (Int) -> Unit,
    tutorial: Boolean = false,
    onTutorialNext: () -> Unit = {},
    onTutorialSkip: () -> Unit = {},
) {
    val user = world.userClub()
    val foe = world.tiers.flatMap { it.clubs }.firstOrNull { it.shortName == ledger.opponent }
    val homeName = if (ledger.atHome) user.shortName else ledger.opponent
    val awayName = if (ledger.atHome) ledger.opponent else user.shortName
    val homeScore = if (ledger.atHome) ledger.pointsFor else ledger.pointsAgainst
    val awayScore = if (ledger.atHome) ledger.pointsAgainst else ledger.pointsFor
    val homeId = if (ledger.atHome) user.id else foe?.id ?: user.id
    val awayId = if (ledger.atHome) foe?.id ?: user.id else user.id
    val homeCrest = remember(homeId) { clubCrest(homeId) }
    val awayCrest = remember(awayId) { clubCrest(awayId) }
    val figura = courtSlots(user).maxByOrNull { matchMedia(it.player) }
    val colors = remember(user.id) { TeamPalettes.of(user.id) }
    val portrait = figura?.let { remember(it.player.id) { playerPortrait(it.player.id, colors) } }
    val score = lineupScore(user)
    val parte = world.weeklyReports.firstOrNull { it.round == ledger.round }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xE6120C08))
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp),
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Wood)
                    .padding(4.dp),
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Navy)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        if (ledger.won) "VICTORIA" else "DERROTA",
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(if (ledger.won) Green else Red).padding(vertical = 8.dp),
                        color = Cream,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center,
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                        Side(homeCrest, homeName)
                        Text("$homeScore — $awayScore", color = Cream, fontSize = 28.sp)
                        Side(awayCrest, awayName)
                    }
                    if (figura != null && portrait != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PixelImage(portrait, Modifier.size(48.dp), figura.player.fullName)
                            Column {
                                Text("Figura", color = Color(0xFFFFC44D), fontSize = 12.sp)
                                Text(figura.player.fullName, color = Cream, fontSize = 16.sp)
                            }
                            Text("Quinteto $score", color = scoreColor(score), fontSize = 14.sp)
                        }
                    }
                    Text("Economía de la jornada", color = Cream, fontSize = 14.sp)
                    MoneyRow("Taquilla", ledger.tickets, true)
                    MoneyRow("Tienda", ledger.merch, true)
                    MoneyRow("Prima", ledger.prize, true)
                    MoneyRow("Patrocinio", ledger.sponsor, true)
                    MoneyRow("Fichas", ledger.wages, false)
                    MoneyRow("Viaje", ledger.travel, false)
                    MoneyRow("Mantenimiento", ledger.upkeep, false)
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Wood))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Balance", color = Cream, fontSize = 16.sp)
                        Text(ledger.net.toEuros(), color = if (ledger.net >= 0) Income else Expense, fontSize = 18.sp)
                    }
                    if (ledger.atHome) {
                        Text("Entrada ${ledger.ticketPrice} €", color = Cream, fontSize = 14.sp)
                        LinearProgressIndicator(
                            progress = { if (ledger.capacity == 0) 0f else ledger.attendance / ledger.capacity.toFloat() },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
                            color = Color(0xFFE07020),
                            trackColor = Color(0xFF1A2C4E),
                        )
                        Text("${ledger.attendance}/${ledger.capacity}", color = Cream, fontSize = 13.sp)
                    }
                    Text("Próxima entrada", color = Cream, fontSize = 12.sp)
                    TicketStepper(world, onTicket)
                    if (parte != null && (parte.injuries.isNotEmpty() || parte.drops.isNotEmpty() || parte.rises.isNotEmpty())) {
                        Text("Parte", color = Cream, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (parte.injuries.isNotEmpty()) Chip("${parte.injuries.size} bajas")
                            if (parte.drops.isNotEmpty()) Chip("${parte.drops.size} bajas de forma")
                            if (parte.rises.isNotEmpty()) Chip("${parte.rises.size} suben")
                        }
                    }
                }
            }
            Box(
                Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF8A3A08))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFE07020))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Text("CONTINUAR", color = Cream, fontSize = 18.sp, textAlign = TextAlign.Center)
            }
        }
        if (tutorial) {
            es.patio.basket.ui.shell.TutorialOverlay(
                step = 3,
                target = null,
                onNext = onTutorialNext,
                onSkip = onTutorialSkip,
            )
        }
    }
}

@Composable
private fun Side(crest: es.patio.basket.pixel.PixelGrid, name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        PixelImage(crest, Modifier.size(48.dp), name)
        Text(name, color = Cream, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun MoneyRow(label: String, amount: Long, income: Boolean) {
    if (amount == 0L) return
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Cream, fontSize = 15.sp)
        Text((if (income) "" else "−") + amount.toEuros(), color = if (income) Income else Expense, fontSize = 15.sp)
    }
}

@Composable
private fun Chip(text: String) {
    Text(text, modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF1A2C4E)).padding(horizontal = 8.dp, vertical = 4.dp), color = Cream, fontSize = 12.sp)
}
