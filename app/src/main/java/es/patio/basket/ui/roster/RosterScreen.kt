package es.patio.basket.ui.roster

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.economy.marketValue
import es.patio.basket.game.economy.tapWithout
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.userTier
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.matchMedia
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.userClub
import es.patio.basket.pixel.TeamPalettes
import es.patio.basket.pixel.playerPortrait
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.pixel.PortraitWithMarks
import es.patio.basket.ui.pixel.asComposeColor
import es.patio.basket.ui.theme.arcadeCard
import es.patio.basket.ui.toEuros
import kotlin.math.roundToInt

@Composable
fun RosterScreen(
    world: World,
    onList: (String, Long, Boolean) -> Unit,
    onWithdraw: (String) -> Unit,
    onRest: (String, Boolean) -> Unit,
) {
    val club = world.userClub()
    val colors = remember(club.id) { TeamPalettes.of(club.id) }
    val players = club.players.sortedWith(
        compareByDescending<Player> { overallOf(it) }.thenBy { it.position.ordinal },
    )
    val average = players.map { overallOf(it) }.average().roundToInt()
    val value = players.sumOf { it.valueEuros }
    val perTap = eurosPerTap(players)
    var selectedId by remember { mutableStateOf<String?>(null) }
    val selected = players.firstOrNull { it.id == selectedId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(text = "Plantilla", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "Media $average · valor ${value.toEuros()}",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Toque actual: ${perTap.toEuros()}. La ficha es anual y todavía no se descuenta.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(players, key = { it.id }) { player ->
            PlayerRow(player = player, clubId = club.id, onClick = { selectedId = player.id })
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (selected != null) {
        PlayerDetail(
            player = selected,
            world = world,
            trim = colors.trim,
            onDismiss = { selectedId = null },
            onList = onList,
            onWithdraw = onWithdraw,
            onRest = onRest,
        )
    }
}

@Composable
private fun PlayerRow(player: Player, clubId: String, onClick: () -> Unit) {
    val colors = remember(clubId) { TeamPalettes.of(clubId) }
    val portrait = remember(player.id, clubId) { playerPortrait(player.id, colors) }
    val overall = matchMedia(player)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .arcadeCard()
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.trim.asComposeColor().copy(alpha = 0.28f)),
        ) {
            PortraitWithMarks(player, portrait, Modifier.fillMaxSize())
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = player.fullName, style = MaterialTheme.typography.titleMedium)
            Text(
                text = statusLine(player),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = overall.toString(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun PlayerDetail(
    player: Player,
    world: World,
    trim: Int,
    onDismiss: () -> Unit,
    onList: (String, Long, Boolean) -> Unit,
    onWithdraw: (String) -> Unit,
    onRest: (String, Boolean) -> Unit,
) {
    val clubId = world.userClubId
    val colors = remember(clubId) { TeamPalettes.of(clubId) }
    val portrait = remember(player.id, clubId) { playerPortrait(player.id, colors) }
    val listed = world.listings.any { it.playerId == player.id }
    val impact = tapWithout(
        world.userClub().players,
        player.id,
        world.userTier().index,
        SkillTree.tapMultiplier(world.coach),
        world.userClub().facilityLevel("tienda"),
    )
    val price = marketValue(player, world.userTier().index)
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(trim.asComposeColor().copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center,
                ) {
                    PixelImage(
                        grid = portrait,
                        modifier = Modifier.size(200.dp),
                        contentDescription = "Retrato grande de ${player.fullName}",
                    )
                }
                Text(text = player.fullName, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "${player.position.label} · ${player.age} años · media ${overallOf(player)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Valor ${player.valueEuros.toEuros()} · ficha ${player.salaryEuros.toEuros()}/temp",
                    style = MaterialTheme.typography.bodyMedium,
                )
                SkillBar("Tiro", player.shooting)
                SkillBar("Pase", player.playmaking)
                SkillBar("Defensa", player.defense)
                SkillBar("Rebote", player.rebounding)
                SkillBar("Físico", player.athleticism)
                Text(statusLine(player))
                Text("Si se va, cada toque baja ${impact.toEuros()}.")
                TextButton(onClick = { onRest(player.id, !player.resting) }) {
                    Text(if (player.resting) "Volver a la rotación" else "Descansar esta jornada")
                }
                if (listed) {
                    TextButton(onClick = { onWithdraw(player.id) }) { Text("Retirar del mercado") }
                } else {
                    TextButton(onClick = { onList(player.id, price, false) }) {
                        Text("Poner a la venta por ${price.toEuros()}")
                    }
                    TextButton(onClick = { onList(player.id, price, true) }) { Text("Subastar") }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Cerrar")
                }
            }
        }
    }
}

@Composable
private fun SkillBar(label: String, value: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, modifier = Modifier.width(64.dp), style = MaterialTheme.typography.labelMedium)
        LinearProgressIndicator(
            progress = { (value / 99f).coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(99.dp)),
            color = barColor(value),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Text(
            text = value.toString(),
            modifier = Modifier.width(24.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun statusLine(player: Player): String {
    val bits = mutableListOf("${player.position.label} · ${player.age} años")
    if (player.resting) bits += "descanso"
    player.injuryKind?.let { bits += "${it.label} ${player.injuryMatchdays} j." }
    if (player.suspendedMatchdays > 0) bits += "sanción ${player.suspendedMatchdays} j."
    if (player.fitness < 50) bits += "fatiga"
    return bits.joinToString(" · ")
}

@Composable
private fun barColor(value: Int) = when {
    value >= 75 -> MaterialTheme.colorScheme.primary
    value >= 60 -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}
