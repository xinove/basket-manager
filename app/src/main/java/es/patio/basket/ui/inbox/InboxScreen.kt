package es.patio.basket.ui.inbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.patio.basket.game.model.OfferStatus
import es.patio.basket.game.model.SponsorClause
import es.patio.basket.game.model.SponsorSlot
import es.patio.basket.game.model.World
import es.patio.basket.pixel.sponsorLogo
import es.patio.basket.ui.pixel.PixelImage
import es.patio.basket.ui.theme.arcadeCard
import es.patio.basket.ui.toEuros

@Composable
fun InboxScreen(
    world: World,
    onBack: () -> Unit,
    onAcceptJob: (String) -> Unit,
    onAcceptOffer: (String) -> Unit,
    onRejectOffer: (String) -> Unit,
    onCounter: (String) -> Unit,
    onAcceptSponsor: (String) -> Unit,
    onRejectSponsor: (String) -> Unit,
    onNegotiateSponsor: (String) -> Unit,
    onMarkRead: () -> Unit,
    onChooseEvent: (String, Int) -> Unit = { _, _ -> },
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TextButton(onClick = onBack) { Text("Volver") }
        Text("Bandeja", style = MaterialTheme.typography.headlineMedium)
        Text("Retiradas", style = MaterialTheme.typography.titleMedium)
        val notes = world.retirements.take(8)
        if (notes.isEmpty()) Text("Nadie ha anunciado el adiós.")
        notes.forEach { note ->
            val crestColors = remember(note.clubId) { es.patio.basket.pixel.TeamPalettes.of(note.clubId) }
            val portrait = remember(note.playerId) { es.patio.basket.pixel.playerPortrait(note.playerId, crestColors) }
            Row(Modifier.fillMaxWidth().arcadeCard().padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                es.patio.basket.ui.pixel.PixelImage(portrait, Modifier.size(48.dp), note.playerName)
                Column {
                    Text(if (note.announced) "Anuncia retirada" else "Retirada", style = MaterialTheme.typography.titleSmall)
                    Text("${note.playerName}, ${note.age} · ${note.clubName}")
                    if (note.idol) Text("La afición se despide.")
                }
            }
        }
        Text("Avisos", style = MaterialTheme.typography.titleMedium)
        if (world.events.isEmpty()) Text("Todavía no ha pasado nada fuera de la pista.")
        world.events.forEach { notice ->
            Column(Modifier.fillMaxWidth().arcadeCard().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(notice.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(notice.body, color = Color.White)
                if (!notice.resolved && notice.choiceA != null && notice.choiceB != null) {
                    Button(onClick = { onChooseEvent(notice.id, 0) }) { Text(notice.choiceA) }
                    Button(onClick = { onChooseEvent(notice.id, 1) }) { Text(notice.choiceB) }
                }
            }
        }
        Text("Parte semanal", style = MaterialTheme.typography.titleMedium)
        if (world.weeklyReports.isEmpty()) Text("El cuerpo técnico aún no ha entregado el parte.")
        world.weeklyReports.forEach { report ->
            Column(Modifier.fillMaxWidth().arcadeCard().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Parte semanal · J${report.round}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (report.read) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                )
                if (report.injuries.isEmpty()) {
                    Text("Sin lesiones nuevas.")
                }
                report.injuries.forEach { line ->
                    Text("${line.playerName}: ${line.kindLabel} ${line.severityLabel.lowercase()}, ${line.matchdays} jornadas.")
                    Text(line.because, style = MaterialTheme.typography.bodySmall)
                }
                if (report.recoveries.isNotEmpty()) {
                    Text("Altas: ${report.recoveries.joinToString(", ")}")
                }
                report.rises.forEach { line ->
                    Text("${line.playerName} sube de ${line.mediaBefore} a ${line.mediaAfter} (${line.reason}).")
                }
                report.drops.forEach { line ->
                    Text("${line.playerName} baja de ${line.mediaBefore} a ${line.mediaAfter} (${line.reason}).")
                }
                report.warnings.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                report.notices.forEach { Text(it, color = Color.White) }
                if (!report.read) {
                    TextButton(onClick = onMarkRead) { Text("Marcar leídos") }
                }
            }
        }
        Text("Ofertas de banquillo", style = MaterialTheme.typography.titleMedium)
        if (world.jobOffers.isEmpty()) Text("Sin llamadas de otros clubes.")
        world.jobOffers.forEach { offer ->
            Column(Modifier.fillMaxWidth().arcadeCard().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${offer.clubName} · ${offer.tierName}", style = MaterialTheme.typography.titleMedium)
                Text("Caduca en ${offer.roundsLeft} jornadas.", style = MaterialTheme.typography.bodySmall)
                offer.objectives.forEach { Text(it.description, style = MaterialTheme.typography.bodySmall) }
                Button(onClick = { onAcceptJob(offer.id) }) { Text("Aceptar banquillo") }
            }
        }
        Text("Ofertas por tus jugadores", style = MaterialTheme.typography.titleMedium)
        val bids = world.offers.filter { it.ownerClubId == world.userClubId && it.status == OfferStatus.PENDIENTE }
        if (bids.isEmpty()) Text("Nadie puja por la plantilla.")
        bids.forEach { offer ->
            val name = world.userClubSafe(offer.playerId)
            Column(Modifier.fillMaxWidth().arcadeCard().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$name · ${offer.fee.toEuros()}", style = MaterialTheme.typography.titleMedium)
                Text("Ficha ${offer.salaryPerSeason.toEuros()} · ${offer.years} años · ${offer.roundsLeft} jornadas")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onAcceptOffer(offer.id) }) { Text("Aceptar") }
                    Button(onClick = { onCounter(offer.id) }) { Text("Contraoferta") }
                    Button(onClick = { onRejectOffer(offer.id) }) { Text("Rechazar") }
                }
            }
        }
        Text("Patrocinios", style = MaterialTheme.typography.titleMedium)
        if (world.sponsorOffers.isEmpty()) Text("Ninguna marca llama.")
        world.sponsorOffers.forEach { offer ->
            val logo = remember(offer.brand) { sponsorLogo(offer.brand) }
            Column(Modifier.fillMaxWidth().arcadeCard().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelImage(logo, Modifier.size(48.dp), offer.brand)
                    Column {
                        Text(offer.brand, style = MaterialTheme.typography.titleMedium)
                        Text("${offer.slot.etiqueta()} · ${offer.perMatchday.toEuros()}/jornada")
                        Text("${offer.clause.etiqueta()} · ${offer.seasons} temporadas · caduca en ${offer.roundsLeft} jornadas")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onAcceptSponsor(offer.id) }) { Text("Firmar") }
                    Button(onClick = { onNegotiateSponsor(offer.id) }) { Text("Negociar") }
                    Button(onClick = { onRejectSponsor(offer.id) }) { Text("No") }
                }
            }
        }
        Text("Consejo", style = MaterialTheme.typography.titleMedium)
        world.messages.take(6).forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}

private fun SponsorSlot.etiqueta(): String = when (this) {
    SponsorSlot.CAMISETA -> "Camiseta"
    SponsorSlot.VALLAS -> "Vallas"
    SponsorSlot.NAMING -> "Nombre del pabellón"
}

private fun SponsorClause.etiqueta(): String = when (this) {
    SponsorClause.NINGUNA -> "Sin cláusula"
    SponsorClause.TOP_4 -> "Acabar entre los cuatro primeros"
    SponsorClause.ASCENSO -> "Ascender"
}

private fun World.userClubSafe(playerId: String): String =
    tiers.flatMap { it.clubs }.flatMap { it.players }.firstOrNull { it.id == playerId }?.fullName ?: playerId
