package es.patio.basket.game.club

import es.patio.basket.game.economy.eurosPerTap
import es.patio.basket.game.model.ClubProgress
import es.patio.basket.game.model.World
import es.patio.basket.game.userClub
import kotlin.math.roundToLong

data class FacilityStep(
    val name: String,
    val summary: String,
    val cost: Long,
    val requiredSquadRank: Int,
    val tapMultiplier: Double,
)

data class SponsorOffer(
    val id: String,
    val name: String,
    val line: String,
    val perTap: Long,
    val cost: Long,
    val requiredSquadRank: Int,
    val requiredPavilion: Int,
)

object ClubLevel {
    const val MAX: Int = 20
    const val TAP: Int = 1
    const val WIN: Int = 35
    const val LOSS: Int = 12

    private val startXp = intArrayOf(
        0, 30, 90, 190, 340, 560, 860, 1_260, 1_780, 2_450,
        3_300, 4_300, 5_500, 6_900, 8_500, 10_400, 12_600, 15_100, 18_000, 21_400,
    )

    fun of(xp: Int): Int {
        var level = 1
        for (index in startXp.indices) {
            if (xp >= startXp[index]) level = index + 1
        }
        return level
    }

    fun startOf(level: Int): Int = startXp[(level - 1).coerceIn(0, startXp.lastIndex)]

    fun nextStart(xp: Int): Int? {
        val level = of(xp)
        if (level >= MAX) return null
        return startXp[level]
    }

    fun fraction(xp: Int): Float {
        val start = startOf(of(xp))
        val next = nextStart(xp) ?: return 1f
        if (next <= start) return 1f
        return ((xp - start).toFloat() / (next - start)).coerceIn(0f, 1f)
    }

    fun rank(level: Int): String = when (level) {
        1 -> "Aprendiz de patio"
        in 2..3 -> "Club del barrio"
        in 4..5 -> "Equipo de la comarca"
        in 6..8 -> "Nombre en la provincia"
        in 9..11 -> "Proyecto serio"
        in 12..14 -> "Club de ciudad"
        in 15..17 -> "Ambición de honor"
        else -> "Institución"
    }

    fun seasonBonus(position: Int): Int = (9 - position).coerceIn(1, 8) * 28
}

object Pavilion {
    val steps: List<FacilityStep> = listOf(
        FacilityStep(
            name = "Patio de tierra",
            summary = "80 plazas de pie y una canasta que baila. La taquilla es calderilla.",
            cost = 0,
            requiredSquadRank = 10,
            tapMultiplier = 1.0,
        ),
        FacilityStep(
            name = "Pista municipal",
            summary = "400 asientos, marcador y una valla. El pueblo ya cabe.",
            cost = 900,
            requiredSquadRank = 10,
            tapMultiplier = 1.12,
        ),
        FacilityStep(
            name = "Polideportivo",
            summary = "1.200 localidades y grada cubierta en un lateral.",
            cost = 4_500,
            requiredSquadRank = 16,
            tapMultiplier = 1.28,
        ),
        FacilityStep(
            name = "Pabellón cubierto",
            summary = "3.500 butacas, vestíbulo y un marcador que se lee desde el fondo.",
            cost = 18_000,
            requiredSquadRank = 26,
            tapMultiplier = 1.50,
        ),
        FacilityStep(
            name = "Palacio del basket",
            summary = "8.000 localidades. La carretera se llena los sábados.",
            cost = 75_000,
            requiredSquadRank = 38,
            tapMultiplier = 1.85,
        ),
    )

    private val gateEuros = longArrayOf(80, 280, 950, 3_200, 9_000)

    fun gate(level: Int, won: Boolean): Long {
        val base = gateEuros[level.coerceIn(0, gateEuros.lastIndex)]
        return if (won) base * 5 / 4 else base
    }
}

object Lockers {
    val steps: List<FacilityStep> = listOf(
        FacilityStep(
            name = "Taquillas del insti",
            summary = "Una ducha para todos y el petate en el suelo.",
            cost = 0,
            requiredSquadRank = 10,
            tapMultiplier = 1.0,
        ),
        FacilityStep(
            name = "Vestuario compartido",
            summary = "Perchas, un banco y agua caliente que a veces llega.",
            cost = 600,
            requiredSquadRank = 10,
            tapMultiplier = 1.06,
        ),
        FacilityStep(
            name = "Vestuario propio",
            summary = "Taquilla con nombre y una pizarra para la charla.",
            cost = 2_800,
            requiredSquadRank = 16,
            tapMultiplier = 1.14,
        ),
        FacilityStep(
            name = "Vestuario profesional",
            summary = "Recuperación, hielo y un pasillo que no huele a humedad.",
            cost = 12_000,
            requiredSquadRank = 26,
            tapMultiplier = 1.24,
        ),
        FacilityStep(
            name = "Suite del primer equipo",
            summary = "Butacas, pantalla y el silencio de antes del salto inicial.",
            cost = 48_000,
            requiredSquadRank = 36,
            tapMultiplier = 1.38,
        ),
    )
}

object Sponsors {
    val all: List<SponsorOffer> = listOf(
        SponsorOffer(
            id = "espiga",
            name = "Panadería La Espiga",
            line = "El olor a pan llega al banquillo. Pagan poco, pero pagan ya.",
            perTap = 3,
            cost = 0,
            requiredSquadRank = 10,
            requiredPavilion = 0,
        ),
        SponsorOffer(
            id = "robles",
            name = "Ferretería Robles",
            line = "Tornillos, redes y una valla nueva con su nombre.",
            perTap = 8,
            cost = 250,
            requiredSquadRank = 14,
            requiredPavilion = 0,
        ),
        SponsorOffer(
            id = "valle",
            name = "Radio Valle",
            line = "El partido se oye en toda la comarca.",
            perTap = 18,
            cost = 1_600,
            requiredSquadRank = 20,
            requiredPavilion = 1,
        ),
        SponsorOffer(
            id = "sierra",
            name = "Agua Sierra",
            line = "Botellas en el banquillo y el nombre en la camiseta.",
            perTap = 40,
            cost = 7_500,
            requiredSquadRank = 28,
            requiredPavilion = 2,
        ),
        SponsorOffer(
            id = "encinar",
            name = "Banco del Encinar",
            line = "La caja deja de temblar los lunes.",
            perTap = 90,
            cost = 28_000,
            requiredSquadRank = 36,
            requiredPavilion = 3,
        ),
        SponsorOffer(
            id = "norte",
            name = "Grupo Norte",
            line = "La grada lleva su logo. El club ya es un escaparate.",
            perTap = 180,
            cost = 90_000,
            requiredSquadRank = 44,
            requiredPavilion = 4,
        ),
    )

    fun byId(id: String): SponsorOffer? = all.firstOrNull { it.id == id }

    fun tierOf(id: String): Int = all.indexOfFirst { it.id == id }

    fun perTap(id: String): Long = byId(id)?.perTap ?: 0L
}

object Facilities {
    fun tapMultiplier(progress: ClubProgress): Double {
        val pavilion = Pavilion.steps[progress.pavilionLevel.coerceIn(0, Pavilion.steps.lastIndex)]
        val lockers = Lockers.steps[progress.lockerLevel.coerceIn(0, Lockers.steps.lastIndex)]
        return pavilion.tapMultiplier * lockers.tapMultiplier
    }
}

fun incomePerTap(world: World): Long {
    val squad = eurosPerTap(world.userClub().players)
    val multiplied = (squad * Facilities.tapMultiplier(world.progress)).roundToLong().coerceAtLeast(1L)
    return multiplied + Sponsors.perTap(world.progress.sponsorId)
}
