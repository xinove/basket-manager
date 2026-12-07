package es.patio.basket.ui.league

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.patio.basket.game.club
import es.patio.basket.game.club.Crests
import es.patio.basket.game.league.StandingRow
import es.patio.basket.game.league.standings
import es.patio.basket.game.model.DefenseStyle
import es.patio.basket.game.model.Fixture
import es.patio.basket.game.model.KeyPlay
import es.patio.basket.game.model.Pace
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.model.Tier
import es.patio.basket.game.model.World
import es.patio.basket.game.nextRoundToPlay
import es.patio.basket.game.playedFixtureIds
import es.patio.basket.game.userClub
import es.patio.basket.game.userTier
import es.patio.basket.ui.club.ClubCrest
import es.patio.basket.ui.toOrdinalEs

@Composable
fun LeagueScreen(
    world: World,
    onPlayRound: () -> Unit,
    onCloseSeason: () -> Unit,
    onTactics: (Tactics) -> Unit,
) {
    val userTier = world.userTier()
    var selectedIndex by remember(world.seasonYear, userTier.index) {
        mutableIntStateOf(userTier.index)
    }
    val tier = world.tiers.first { it.index == selectedIndex }
    val table = standings(tier)
    val user = world.userClub()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "Liga", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Temporada ${world.seasonYear}. Dos puntos por victoria. El desempate es la diferencia de tantos.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            world.tiers.sortedBy { it.index }.forEach { option ->
                FilterChip(
                    selected = option.index == selectedIndex,
                    onClick = { selectedIndex = option.index },
                    label = { Text(option.name) },
                )
            }
        }

        TacticsCard(tactics = user.tactics, onTactics = onTactics)

        val round = world.nextRoundToPlay()
        if (round != null) {
            Button(onClick = onPlayRound, modifier = Modifier.fillMaxWidth()) {
                Text("Simular jornada $round")
            }
            Text(
                text = "Se juegan a la vez las tres categorías.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = "La temporada ha terminado. Los dos primeros ascienden y los dos últimos descienden, salvo en los extremos.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = onCloseSeason, modifier = Modifier.fillMaxWidth()) {
                Text("Cerrar temporada")
            }
        }

        StandingsTable(tier = tier, rows = table, userClubId = world.userClubId)
        Text(text = "Calendario de ${user.shortName}", style = MaterialTheme.typography.titleMedium)
        userTier.fixtures
            .filter { it.homeClubId == user.id || it.awayClubId == user.id }
            .sortedBy { it.round }
            .forEach { fixture ->
                FixtureLine(
                    fixture = fixture,
                    tier = userTier,
                    userClubId = user.id,
                    played = world.playedFixtureIds(userTier),
                )
            }
    }
}

@Composable
private fun TacticsCard(tactics: Tactics, onTactics: (Tactics) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = "Plan de partido", style = MaterialTheme.typography.titleMedium)
        Text(
            text = "El ritmo cambia el número de posesiones. La defensa y la jugada se notan en el acierto.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ChipRow(label = "Ritmo") {
            Pace.entries.forEach { pace ->
                FilterChip(
                    selected = tactics.pace == pace,
                    onClick = { onTactics(tactics.copy(pace = pace)) },
                    label = { Text(pace.label) },
                )
            }
        }
        ChipRow(label = "Defensa") {
            DefenseStyle.entries.forEach { defense ->
                FilterChip(
                    selected = tactics.defense == defense,
                    onClick = { onTactics(tactics.copy(defense = defense)) },
                    label = { Text(defense.label) },
                )
            }
        }
        ChipRow(label = "Jugada") {
            KeyPlay.entries.forEach { play ->
                FilterChip(
                    selected = tactics.keyPlay == play,
                    onClick = { onTactics(tactics.copy(keyPlay = play)) },
                    label = { Text(play.label) },
                )
            }
        }
    }
}

@Composable
private fun ChipRow(label: String, chips: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            chips()
        }
    }
}

@Composable
private fun StandingsTable(tier: Tier, rows: List<StandingRow>, userClubId: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 8.dp),
    ) {
        Text(
            text = tier.name,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        HeaderRow()
        rows.forEachIndexed { index, row ->
            val club = tier.club(row.clubId)
            val highlight = row.clubId == userClubId
            StandingLine(
                position = index + 1,
                name = club.shortName,
                crestId = club.crestId,
                clubId = club.id,
                row = row,
                highlight = highlight,
            )
        }
    }
}

@Composable
private fun HeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cell("#", 28.dp, bold = true)
        Spacer(Modifier.width(22.dp))
        Text(
            text = "Equipo",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
        )
        Cell("G", 28.dp, bold = true)
        Cell("P", 28.dp, bold = true)
        Cell("+/-", 40.dp, bold = true)
        Cell("Pts", 36.dp, bold = true)
    }
}

@Composable
private fun StandingLine(
    position: Int,
    name: String,
    crestId: String,
    clubId: String,
    row: StandingRow,
    highlight: Boolean,
) {
    val background = if (highlight) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val diff = row.pointDifference
    val diffText = if (diff > 0) "+$diff" else diff.toString()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cell(position.toOrdinalEs(), 28.dp, bold = highlight)
        ClubCrest(
            crest = Crests.resolve(crestId, clubId),
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = name,
            modifier = Modifier
                .weight(1f)
                .padding(start = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Cell(row.wins.toString(), 28.dp, bold = highlight)
        Cell(row.losses.toString(), 28.dp, bold = highlight)
        Cell(diffText, 40.dp, bold = highlight)
        Cell(row.points.toString(), 36.dp, bold = highlight)
    }
}

@Composable
private fun Cell(text: String, width: Dp, bold: Boolean) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        textAlign = TextAlign.End,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    )
}

@Composable
private fun FixtureLine(fixture: Fixture, tier: Tier, userClubId: String, played: Set<String>) {
    val home = tier.club(fixture.homeClubId)
    val away = tier.club(fixture.awayClubId)
    val result = tier.results.firstOrNull { it.fixtureId == fixture.id }
    val score = if (fixture.id in played && result != null) {
        "${result.homeScore}–${result.awayScore}"
    } else {
        "por jugar"
    }
    val marker = if (fixture.homeClubId == userClubId) "casa" else "fuera"
    Text(
        text = "J${fixture.round} · $marker · ${home.shortName} – ${away.shortName} · $score",
        style = MaterialTheme.typography.bodyMedium,
    )
}
