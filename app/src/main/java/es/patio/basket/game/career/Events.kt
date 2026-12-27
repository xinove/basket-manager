package es.patio.basket.game.career

import es.patio.basket.game.model.ClubNotice
import es.patio.basket.game.model.InjuryKind
import es.patio.basket.game.model.World
import es.patio.basket.game.setUserBudget
import es.patio.basket.game.userClub
import kotlin.random.Random

enum class EventKind(
    val id: String,
    val title: String,
    val good: Boolean,
    val choiceA: String? = null,
    val choiceB: String? = null,
) {
    REPUTACION("reputacion", "El míster, en boca de todos", true),
    PREMIO("premio", "Premio del ayuntamiento", true),
    VIRAL("viral", "Vídeo viral", true),
    PATROCINIO_BONUS("patrocinio_bonus", "Bonus del patrocinador", true),
    MULTA("multa", "Multa federativa", false),
    IMPUESTO("impuesto", "Liquidación de impuestos", false),
    CALDERA("caldera", "La caldera se rompe", false),
    PATROCINIO_FUERA("patrocinio_fuera", "El patrocinador se va", false),
    ENFERMO("enfermo", "Un jugador cae enfermo", false),
    AFICION("aficion", "La grada protesta", false),
    PRENSA("prensa", "Rueda de prensa", false, "Hablar claro", "Pasar página"),
    MERIENDA("merienda", "La peña pide un gesto", false, "Pagar la merienda", "No ceder"),
    DESCANSO("descanso", "El vestuario pide aire", false, "Dar descanso", "Seguir igual"),
}

object Events {
    private const val COOLDOWN = 8

    fun stamp(world: World, round: Int): Int = world.seasonYear * 40 + round

    fun migrate(world: World): World {
        if (world.eventCooldowns.isNotEmpty() || world.seenEvents.isEmpty()) return world
        val stamp = stamp(world, world.coach.matches.coerceAtLeast(1))
        return world.copy(eventCooldowns = world.seenEvents.associateWith { stamp + 4 })
    }

    fun tick(world: World, round: Int, won: Boolean, seed: Long): World {
        if (world.pendingEventId != null && world.events.any { it.id == world.pendingEventId && !it.resolved }) {
            return world
        }
        val wait = if (world.nextEventIn <= 0) 3 else world.nextEventIn
        val left = wait - 1
        if (left > 0) return world.copy(nextEventIn = left)
        val random = Random(seed)
        val kind = pick(world, round, won, random) ?: return world.copy(nextEventIn = 2 + random.nextInt(4))
        val notice = build(world, kind, round, random)
        val applied = if (kind.choiceA == null) apply(world, kind, 0) else world
        val reportLine = "${notice.title}. ${notice.effect.ifBlank { notice.body }}"
        val reports = applied.weeklyReports.mapIndexed { index, report ->
            if (index == 0 && report.round == round) report.copy(notices = report.notices + reportLine, read = false) else report
        }
        val readyAt = stamp(world, round) + COOLDOWN
        return applied.copy(
            events = trim(listOf(notice) + applied.events, notice.id.takeIf { kind.choiceA != null }),
            seenEvents = applied.seenEvents + kind.id,
            eventCooldowns = applied.eventCooldowns + (kind.id to readyAt),
            lastEventKind = kind.id,
            nextEventIn = 2 + random.nextInt(4),
            pendingEventId = if (kind.choiceA != null) notice.id else applied.pendingEventId,
            weeklyReports = reports,
            messages = listOf(reportLine) + applied.messages,
        )
    }

    fun choose(world: World, eventId: String, option: Int): World {
        val notice = world.events.firstOrNull { it.id == eventId } ?: return world
        if (notice.resolved) return world
        val kind = EventKind.entries.firstOrNull { it.id == notice.kind } ?: return world
        val applied = apply(world, kind, option)
        val effect = if (option == 0) notice.effect else notice.effectB
        return applied.copy(
            events = applied.events.map {
                if (it.id == eventId) it.copy(resolved = true, read = true, effect = effect.ifBlank { it.effect }) else it
            },
            pendingEventId = null,
        )
    }

    fun dismiss(world: World, eventId: String): World {
        val notice = world.events.firstOrNull { it.id == eventId } ?: return world
        if (!notice.resolved) return world
        return world.copy(
            events = world.events.map { if (it.id == eventId) it.copy(read = true) else it },
            pendingEventId = if (world.pendingEventId == eventId) null else world.pendingEventId,
        )
    }

    internal fun pick(world: World, round: Int, won: Boolean, random: Random): EventKind? {
        val now = stamp(world, round)
        val open = EventKind.entries.filter { kind ->
            kind.id != world.lastEventKind &&
                (world.eventCooldowns[kind.id] ?: 0) <= now &&
                eligible(world, kind)
        }
        if (open.isEmpty()) return null
        val weighted = open.flatMap { kind -> List(weight(world, won, kind)) { kind } }
        return weighted[random.nextInt(weighted.size)]
    }

    private fun trim(events: List<ClubNotice>, pendingId: String?): List<ClubNotice> {
        val pending = events.filter { !it.resolved || it.id == pendingId }
        val rest = events.filter { it.resolved && it.id != pendingId }.take(12)
        return (pending + rest).distinctBy { it.id }
    }

    private fun eligible(world: World, kind: EventKind): Boolean = when (kind) {
        EventKind.PATROCINIO_BONUS, EventKind.PATROCINIO_FUERA -> world.userClub().sponsors.isNotEmpty()
        EventKind.ENFERMO, EventKind.DESCANSO -> world.userClub().players.any { it.available }
        EventKind.REPUTACION, EventKind.PREMIO, EventKind.VIRAL, EventKind.MULTA, EventKind.IMPUESTO,
        EventKind.CALDERA, EventKind.AFICION, EventKind.PRENSA, EventKind.MERIENDA,
        -> true
    }

    private fun weight(world: World, won: Boolean, kind: EventKind): Int {
        val confidence = world.board.confidence
        val fans = world.userClub().fans
        val goodBoost = (if (won) 2 else 0) + (if (confidence >= 60) 1 else 0) + (if (fans >= 60) 1 else 0)
        val badBoost = (if (!won) 2 else 0) + (if (confidence < 45) 2 else 0) + (if (fans < 40) 1 else 0)
        return if (kind.good) 1 + goodBoost else 1 + badBoost
    }

    private fun build(world: World, kind: EventKind, round: Int, random: Random): ClubNotice {
        val body = when (kind) {
            EventKind.REPUTACION -> "Un diario local destaca tu trabajo."
            EventKind.PREMIO -> "El ayuntamiento premia al club."
            EventKind.VIRAL -> "Un vídeo del último partido corre por el barrio."
            EventKind.PATROCINIO_BONUS -> "El patrocinador adelanta un bonus."
            EventKind.MULTA -> "La federación multa al club."
            EventKind.IMPUESTO -> "Llega una liquidación inesperada."
            EventKind.CALDERA -> "La caldera del pabellón se avería."
            EventKind.PATROCINIO_FUERA -> "Un patrocinador rompe el acuerdo."
            EventKind.ENFERMO -> "Un jugador cae con fiebre."
            EventKind.AFICION -> "Un grupo de socios se queja en la puerta."
            EventKind.PRENSA -> "La prensa pide una valoración."
            EventKind.MERIENDA -> "La peña pide una merienda."
            EventKind.DESCANSO -> "Un titular pide descanso."
        }
        val fine = world.moneyEuros / 10
        val effect = when (kind) {
            EventKind.REPUTACION -> "+3 reputación"
            EventKind.PREMIO -> "+1.200 €"
            EventKind.VIRAL -> "+6 afición"
            EventKind.PATROCINIO_BONUS -> "+900 €"
            EventKind.MULTA, EventKind.IMPUESTO, EventKind.CALDERA -> "−${fine} €"
            EventKind.PATROCINIO_FUERA -> "Se pierde un patrocinio"
            EventKind.ENFERMO -> "2 jornadas de baja"
            EventKind.AFICION -> "−8 afición"
            EventKind.PRENSA -> "+2 reputación, −3 afición"
            EventKind.MERIENDA -> "−400 €, +5 afición"
            EventKind.DESCANSO -> "Descanso y −2 de forma"
        }
        val effectB = when (kind) {
            EventKind.PRENSA -> "Sin cambios"
            EventKind.MERIENDA -> "−4 afición"
            EventKind.DESCANSO -> "Sin cambios"
            else -> ""
        }
        return ClubNotice(
            id = "${kind.id}-$round-${random.nextInt(1_000)}",
            kind = kind.id,
            title = kind.title,
            body = body,
            round = round,
            seasonYear = world.seasonYear,
            choiceA = kind.choiceA,
            choiceB = kind.choiceB,
            resolved = kind.choiceA == null,
            effect = effect,
            effectB = effectB,
            good = kind.good,
        )
    }

    private fun apply(world: World, kind: EventKind, option: Int): World = when (kind) {
        EventKind.REPUTACION -> world.copy(coach = world.coach.copy(reputation = (world.coach.reputation + 3).coerceAtMost(99)))
        EventKind.PREMIO -> world.setUserBudget(world.moneyEuros + 1_200)
        EventKind.VIRAL -> world.updateFans(6)
        EventKind.PATROCINIO_BONUS -> world.setUserBudget(world.moneyEuros + 900)
        EventKind.MULTA, EventKind.IMPUESTO, EventKind.CALDERA -> world.setUserBudget(world.moneyEuros - world.moneyEuros / 10)
        EventKind.PATROCINIO_FUERA -> world.updateClubSponsors()
        EventKind.ENFERMO -> world.makeIll()
        EventKind.AFICION -> world.updateFans(-8)
        EventKind.PRENSA -> if (option == 0) {
            world.copy(coach = world.coach.copy(reputation = (world.coach.reputation + 2).coerceAtMost(99))).updateFans(-3)
        } else {
            world
        }
        EventKind.MERIENDA -> if (option == 0) {
            world.setUserBudget(world.moneyEuros - 400).updateFans(5)
        } else {
            world.updateFans(-4)
        }
        EventKind.DESCANSO -> if (option == 0) world.restStar() else world
    }
}

private fun World.updateFans(delta: Int): World = copy(
    tiers = tiers.map { tier ->
        tier.copy(
            clubs = tier.clubs.map { club ->
                if (club.id == userClubId) club.copy(fans = (club.fans + delta).coerceIn(0, 100)) else club
            },
        )
    },
)

private fun World.updateClubSponsors(): World = copy(
    tiers = tiers.map { tier ->
        tier.copy(
            clubs = tier.clubs.map { club ->
                if (club.id == userClubId) club.copy(sponsors = club.sponsors.drop(1)) else club
            },
        )
    },
)

private fun World.makeIll(): World {
    val target = userClub().players.firstOrNull { it.available && !it.resting } ?: return this
    return copy(
        tiers = tiers.map { tier ->
            tier.copy(
                clubs = tier.clubs.map { club ->
                    if (club.id != userClubId) club
                    else club.copy(
                        players = club.players.map { player ->
                            if (player.id != target.id) player
                            else player.copy(injuryMatchdays = 2, injuryKind = InjuryKind.CONTUSION, fitness = (player.fitness - 12).coerceAtLeast(20))
                        },
                    )
                },
            )
        },
    )
}

private fun World.restStar(): World {
    val target = userClub().players.filter { it.available }.maxByOrNull { it.shooting + it.playmaking } ?: return this
    return copy(
        tiers = tiers.map { tier ->
            tier.copy(
                clubs = tier.clubs.map { club ->
                    if (club.id != userClubId) club
                    else club.copy(
                        players = club.players.map { player ->
                            if (player.id != target.id) player
                            else player.copy(resting = true, form = (player.form - 2).coerceAtLeast(20))
                        },
                    )
                },
            )
        },
    )
}
