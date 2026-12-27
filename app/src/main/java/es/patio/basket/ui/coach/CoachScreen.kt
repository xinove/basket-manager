package es.patio.basket.ui.coach

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.model.SkillBranch
import es.patio.basket.game.model.World
import es.patio.basket.ui.theme.arcadeCard

@Composable
fun CoachScreen(
    world: World,
    onLearn: (String) -> Unit,
    onAcceptJob: (String) -> Unit,
    onProfile: () -> Unit,
    onHire: (String) -> Unit,
    onBack: () -> Unit,
) {
    val coach = world.coach
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("Volver") }
        Text(text = "Entrenador", style = MaterialTheme.typography.headlineMedium)
        Button(onClick = onProfile) { Text("Perfil") }
        Text(text = coach.name, style = MaterialTheme.typography.titleLarge)
        Text(
            text = "Reputación ${coach.reputation} · Conocimiento ${coach.knowledge} · Temporadas ${coach.seasons}",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "Los puntos se quedan contigo si cambias de banquillo. El club, el presupuesto y las instalaciones, no.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(text = "Ayudantes", style = MaterialTheme.typography.titleLarge, color = Color.White)
        es.patio.basket.game.career.Aide.entries.forEach { aide ->
            val rank = es.patio.basket.game.career.Staff.rank(world, aide)
            val portrait = androidx.compose.runtime.remember(aide.id) {
                es.patio.basket.pixel.playerPortrait("staff-${aide.id}", es.patio.basket.pixel.TeamPalettes.of(aide.id))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                es.patio.basket.ui.pixel.PixelImage(portrait, Modifier.size(48.dp), aide.title)
                Column {
                    Text("${aide.title} · nivel $rank. ${aide.line}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    if (es.patio.basket.game.career.Unlocks.allows(world, aide.gate) && rank < 3) {
                        Button(onClick = { onHire(aide.id) }) { Text("Contratar") }
                    } else if (!es.patio.basket.game.career.Unlocks.allows(world, aide.gate)) {
                        Text("Nivel ${aide.gate.level}", color = Color.White)
                    }
                }
            }
        }
        if (es.patio.basket.game.career.Unlocks.allows(world, es.patio.basket.game.career.Gate.ARBOL)) {
        Text(text = "Árbol de conocimiento", style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SkillBranch.entries.forEach { branch ->
                Column(
                    modifier = Modifier
                        .width(168.dp)
                        .arcadeCard()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(text = branch.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    SkillTree.nodes.filter { it.branch == branch }.sortedBy { it.rank }.forEach { skill ->
                        val owned = skill.id in coach.unlocked
                        val ready = skill.requires == null || skill.requires in coach.unlocked
                        Text(text = skill.name, style = MaterialTheme.typography.titleSmall)
                        Text(text = skill.description, style = MaterialTheme.typography.bodySmall)
                        when {
                            owned -> Text(text = "Aprendido", color = MaterialTheme.colorScheme.primary)
                            ready -> Button(onClick = { onLearn(skill.id) }) { Text("${skill.cost} pts") }
                            else -> Text(text = "Bloqueado", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        }
        if (es.patio.basket.game.career.Unlocks.allows(world, es.patio.basket.game.career.Gate.BANQUILLOS)) {
        Text(text = "Ofertas de banquillo", style = MaterialTheme.typography.titleLarge)
        if (world.jobOffers.isEmpty()) {
            Text("Nadie llama ahora mismo. La reputación abre puertas más arriba.")
        }
        world.jobOffers.forEach { offer ->
            Column(
                modifier = Modifier.arcadeCard().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(text = offer.clubName, style = MaterialTheme.typography.titleMedium)
                Text(text = "${offer.tierName} · ${offer.years} años")
                offer.objectives.forEach { Text(it.description, style = MaterialTheme.typography.bodySmall) }
                Button(onClick = { onAcceptJob(offer.id) }) { Text("Aceptar banquillo") }
            }
        }
        }
    }
}
