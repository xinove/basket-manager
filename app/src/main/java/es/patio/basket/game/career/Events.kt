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
    fun tick(world: World, round: Int, won: Boolean, seed: Long): World {
        val wait = if (world.nextEventIn <= 0) 3 else world.nextEventIn
        val left = wait - 1
        if (left > 0) return world.copy(nextEventIn = left)
        val random = Random(seed)
        val kind = pick(world, won, random) ?: return world.copy(nextEventIn = 2 + random.nextInt(4))
        val notice = build(world, kind, round, random)
        val applied = if (kind.choiceA == null) apply(world, kind, 0) else world
        val reportLine = "${notice.title}. ${notice.body}"
        val reports = applied.weeklyReports.mapIndexed { index, report ->
            if (index == 0 && report.round == round) report.copy(notices = report.notices + reportLine, read = false) else report
        }
        return applied.copy(
            events = (listOf(notice) + applied.events).take(12),
            seenEvents = applied.seenEvents + kind.id,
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
        return applied.copy(
            events = applied.events.map { if (it.id == eventId) it.copy(resolved = true, read = true) else it },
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

    internal fun pick(world: World, won: Boolean, random: Random): EventKind? {
        val open = EventKind.entries.filter { it.id !in world.seenEvents && eligible(world, it) }
        if (open.isEmpty()) return null
        val weighted = open.flatMap { kind -> List(weight(world, won, kind)) { kind } }
        return weighted[random.nextInt(weighted.size)]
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
            EventKind.REPUTACION -> "Un diario local destaca tu trabajo. La reputación sube."
            EventKind.PREMIO -> "El ayuntamiento premia al club con un ingreso extra."
            EventKind.VIRAL -> "Un vídeo del último partido corre por el barrio. La afición crece."
            EventKind.PATROCINIO_BONUS -> "El patrocinador adelanta un bonus por la imagen del club."
            EventKind.MULTA -> "La federación multa al club. Se va el 10% de la caja."
            EventKind.IMPUESTO -> "Llega una liquidación inesperada. Se va el 10% de la caja."
            EventKind.CALDERA -> "La caldera del pabellón se avería. La reparación se lleva el 10% de la caja."
            EventKind.PATROCINIO_FUERA -> "Un patrocinador rompe el acuerdo y deja de pagar."
            EventKind.ENFERMO -> "Un jugador cae con fiebre y no podrá jugar las próximas jornadas."
            EventKind.AFICION -> "Un grupo de socios se queja en la puerta. La afición baja."
            EventKind.PRENSA -> "La prensa pide una valoración. Hablar claro da reputación y enfada a parte de la grada."
            EventKind.MERIENDA -> "La peña pide una merienda. Pagarla calma; negarse enfría el ambiente."
            EventKind.DESCANSO -> "Un titular pide descanso. Dárselo baja su forma un poco y evita el desgaste; seguir igual mantiene el ritmo."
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
