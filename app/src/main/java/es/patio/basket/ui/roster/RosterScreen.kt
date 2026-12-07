package es.patio.basket.ui.roster

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import es.patio.basket.game.club.PlayerRanks
import es.patio.basket.game.club.incomePerTap
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.World
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.userClub
import es.patio.basket.ui.toEuros
import kotlin.math.roundToInt

@Composable
fun RosterScreen(world: World, onRaiseRank: (String) -> Unit) {
    val club = world.userClub()
    val players = club.players.sortedWith(
        compareByDescending<Player> { overallOf(it) }.thenBy { it.position.ordinal },
    )
    val average = players.map { overallOf(it) }.average().roundToInt()
    val squadRank = PlayerRanks.squadRank(players)
    val perTap = incomePerTap(world)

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
                    text = "${club.name} · media $average · rango de plantilla $squadRank",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = "Toque actual: ${perTap.toEuros()}. Subir un rango cuesta dinero y desbloquea la casa del club.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(players, key = { it.id }) { player ->
            PlayerCard(
                player = player,
                money = world.moneyEuros,
                onRaiseRank = { onRaiseRank(player.id) },
            )
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun PlayerCard(player: Player, money: Long, onRaiseRank: () -> Unit) {
    val overall = overallOf(player)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = overall.toString(),
                modifier = Modifier.width(40.dp),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = player.fullName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${player.position.label} · ${player.age} años · ${PlayerRanks.name(player.rank)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            text = "Valor ${player.valueEuros.toEuros()} · ficha ${player.salaryEuros.toEuros()}/temp",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        RankButton(player = player, money = money, onRaiseRank = onRaiseRank)
        SkillBar("Tiro", player.shooting)
        SkillBar("Pase", player.playmaking)
        SkillBar("Defensa", player.defense)
        SkillBar("Rebote", player.rebounding)
        SkillBar("Físico", player.athleticism)
    }
}

@Composable
private fun RankButton(player: Player, money: Long, onRaiseRank: () -> Unit) {
    val cost = PlayerRanks.cost(player)
    if (cost == null) {
        Text(
            text = "Rango ${PlayerRanks.name(player.rank)}. No queda más que subir.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        return
    }
    val next = PlayerRanks.name(player.rank + 1)
    val missing = if (money < cost) "Faltan ${(cost - money).toEuros()}." else null
    Button(
        onClick = onRaiseRank,
        enabled = missing == null,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Subir a $next · ${cost.toEuros()}")
    }
    if (missing != null) {
        Text(
            text = missing,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
        )
    }
}

@Composable
private fun barColor(value: Int) = when {
    value >= 75 -> MaterialTheme.colorScheme.primary
    value >= 60 -> MaterialTheme.colorScheme.secondary
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}
