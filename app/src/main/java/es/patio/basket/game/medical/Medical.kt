package es.patio.basket.game.medical

import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.facilities.Facilities
import es.patio.basket.game.match.startingFive
import es.patio.basket.game.model.Club
import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.FormLine
import es.patio.basket.game.model.InjuryKind
import es.patio.basket.game.model.InjuryLine
import es.patio.basket.game.model.InjurySeverity
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.WeeklyReport
import es.patio.basket.game.rating.matchMedia
import kotlin.random.Random

data class RolledInjury(
    val kind: InjuryKind,
    val severity: InjurySeverity,
    val matchdays: Int,
    val because: String,
)

data class WeekResult(val club: Club, val report: WeeklyReport)

object Medical {
    fun chance(player: Player, minutes: Int, gym: Int, medical: Int): Double {
        if (!player.available || player.resting) return 0.0
        val load = minutes / 420.0
        val tired = if (player.fitness < 64) (64 - player.fitness) / 220.0 else 0.0
        val age = if (player.age >= 32) 0.025 else 0.0
        val cut = (1.0 - 0.11 * gym).coerceAtLeast(0.45) * (1.0 - 0.1 * medical).coerceAtLeast(0.5)
        return ((load + tired + age) * cut).coerceIn(0.0, 0.45)
    }

    fun daysOut(kind: InjuryKind, severity: InjurySeverity, medical: Int, gym: Int): Int {
        val base = when (kind) {
            InjuryKind.CONTRACTURA -> 1
            InjuryKind.SOBRECARGA -> 1
            InjuryKind.CONTUSION -> 2
            InjuryKind.ESGUINCE -> 2
            InjuryKind.ROTURA -> 4
        }
        val extra = when (severity) {
            InjurySeverity.LEVE -> 0
            InjurySeverity.MODERADA -> 1
            InjurySeverity.GRAVE -> 2
        }
        val care = (if (medical >= 2) 1 else 0) +
            (if (medical >= 4) 1 else 0) +
            (if (gym >= 3 && kind == InjuryKind.SOBRECARGA) 1 else 0)
        return (base + extra - care).coerceAtLeast(1)
    }

    fun prescribe(player: Player, random: Random, gym: Int, medical: Int, minutes: Int): RolledInjury {
        val roll = random.nextInt(100)
        val kind = when {
            player.fitness < 42 && roll < 22 -> InjuryKind.ROTURA
            player.fitness < 58 && roll < 48 -> InjuryKind.ESGUINCE
            player.fitness < 58 && roll < 78 -> InjuryKind.SOBRECARGA
            roll < 55 -> InjuryKind.CONTRACTURA
            else -> InjuryKind.CONTUSION
        }
        val severity = when (kind) {
            InjuryKind.ROTURA -> InjurySeverity.GRAVE
            InjuryKind.ESGUINCE -> InjurySeverity.MODERADA
            InjuryKind.SOBRECARGA -> if (player.fitness < 40) InjurySeverity.MODERADA else InjurySeverity.LEVE
            InjuryKind.CONTUSION -> InjurySeverity.LEVE
            InjuryKind.CONTRACTURA -> InjurySeverity.LEVE
        }
        return RolledInjury(
            kind = kind,
            severity = severity,
            matchdays = daysOut(kind, severity, medical, gym),
            because = cause(player, minutes, gym, medical),
        )
    }

    fun week(
        club: Club,
        won: Boolean,
        coach: Coach,
        seed: Long,
        round: Int,
        seasonYear: Int,
        gym: Int,
        medical: Int,
        lockers: Int,
        injuryScale: Double = 1.0,
    ): WeekResult {
        val random = Random(seed)
        val starters = startingFive(club).map { it.id }.toSet()
        val injuries = mutableListOf<InjuryLine>()
        val recoveries = mutableListOf<String>()
        val rises = mutableListOf<FormLine>()
        val drops = mutableListOf<FormLine>()
        val warnings = mutableListOf<String>()
        val players = club.players.map { player ->
            val beforeMedia = matchMedia(player)
            val minutes = when {
                player.id in starters && player.resting -> 12
                player.id in starters -> 28
                player.available && !player.resting -> 10
                else -> 0
            }
            var left = (player.injuryMatchdays - 1 - if (medical >= 2) 1 else 0).coerceAtLeast(0)
            var kind = player.injuryKind
            if (player.injuryMatchdays > 0 && left == 0) {
                recoveries += player.fullName
                kind = null
            }
            var suspended = (player.suspendedMatchdays - 1).coerceAtLeast(0)
            var fitness = (player.fitness + 4 + lockers).coerceAtMost(100)
            if (player.resting && player.id !in starters) {
                fitness = (fitness + 8 + gym).coerceAtMost(100)
            } else if (player.available) {
                val drain = if (player.id in starters) 9 else 3
                fitness -= (drain - gym.coerceAtMost(3)).coerceAtLeast(1)
            }
            fitness = fitness.coerceIn(35, 100)
            val healed = player.copy(
                injuryMatchdays = left,
                injuryKind = kind,
                suspendedMatchdays = suspended,
                fitness = fitness,
            )
            val rolled = if (healed.available && !healed.resting && random.nextDouble() < chance(healed, minutes, gym, medical) * injuryScale) {
                prescribe(healed, random, gym, medical, minutes)
            } else {
                null
            }
            if (rolled != null) {
                left = rolled.matchdays
                kind = rolled.kind
                injuries += InjuryLine(
                    playerName = player.fullName,
                    kindLabel = rolled.kind.label,
                    severityLabel = rolled.severity.label,
                    matchdays = rolled.matchdays,
                    because = rolled.because,
                )
            }
            if (suspended == 0 && left == 0 && !player.resting && player.morale < 28 && minutes >= 16 && random.nextDouble() < 0.08) {
                suspended = 1
                warnings += "${player.fullName} está sancionado 1 jornada."
            }
            var form = player.form
            if (minutes >= 16 && won) form += 2 else if (minutes > 0) form -= 1
            if (fitness < 55 && minutes >= 20) form -= 2
            if (player.age >= 33 && minutes >= 24) form -= 1
            if (won && player.morale >= 80 && minutes >= 16) form += 1
            form = form.coerceIn(20, 90)
            val mood = when {
                won && minutes >= 16 -> 5 + SkillTree.moraleTalk(coach)
                !won && minutes >= 16 -> -4 + SkillTree.lossShield(coach)
                else -> 0
            }
            val updated = healed.copy(
                injuryMatchdays = left,
                injuryKind = if (left == 0) null else kind,
                suspendedMatchdays = suspended,
                fitness = fitness,
                form = form,
                morale = (player.morale + mood + lockers / 2).coerceIn(15, 99),
                minutesLast = minutes,
            )
            val afterMedia = matchMedia(updated)
            val trend = (afterMedia - beforeMedia).coerceIn(-1, 1)
            val reason = reason(player, minutes, fitness, won)
            val line = FormLine(player.fullName, beforeMedia, afterMedia, reason)
            val formDelta = form - player.form
            when {
                afterMedia - beforeMedia >= 1 || formDelta >= 2 -> rises += line
                beforeMedia - afterMedia >= 1 || formDelta <= -2 -> drops += line
            }
            if (updated.fitness < 48) {
                warnings += "${player.fullName}: fatiga alta, riesgo de sobrecarga."
            }
            if (updated.suspendedMatchdays > 0 && warnings.none { it.startsWith(player.fullName) && "sancionado" in it }) {
                warnings += "${player.fullName} cumple sanción (${updated.suspendedMatchdays} j.)."
            }
            if (player.age >= 34 && minutes >= 28) {
                warnings += "${player.fullName}: minutos altos para su edad."
            }
            updated.copy(formTrend = if (trend == 0) 0 else trend)
        }
        val report = WeeklyReport(
            id = "parte-$seasonYear-$round-${club.id}",
            round = round,
            seasonYear = seasonYear,
            injuries = injuries,
            recoveries = recoveries,
            rises = rises,
            drops = drops,
            warnings = warnings,
        )
        return WeekResult(Facilities.tick(club.copy(players = players)), report)
    }

    private fun cause(player: Player, minutes: Int, gym: Int, medical: Int): String {
        val parts = mutableListOf<String>()
        if (player.fitness < 64) parts += "viene fatigado"
        if (minutes >= 24) parts += "minutos altos"
        if (player.age >= 32) parts += "la edad pesa"
        parts += "gimnasio nivel $gym"
        parts += "médicos nivel $medical"
        return parts.joinToString(". ").replaceFirstChar { it.titlecase() } + "."
    }

    private fun reason(player: Player, minutes: Int, fitness: Int, won: Boolean): String {
        val parts = mutableListOf<String>()
        if (minutes >= 24) parts += "minutos altos"
        else if (minutes in 1..12) parts += "pocos minutos"
        if (fitness < 64 || player.fitness < 64) parts += "fatiga"
        if (player.age >= 32 && minutes >= 20) parts += "edad"
        if (player.morale < 50) parts += "moral baja"
        if (won && player.morale >= 80) parts += "moral alta"
        if (player.resting) parts += "descanso"
        if (parts.isEmpty()) parts += if (won) "el partido le sentó bien" else "el partido le pesó"
        return parts.joinToString(", ")
    }
}
