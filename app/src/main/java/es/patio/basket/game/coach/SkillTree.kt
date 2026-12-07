package es.patio.basket.game.coach

import es.patio.basket.game.model.Coach
import es.patio.basket.game.model.SkillBranch

data class SkillNode(
    val id: String,
    val branch: SkillBranch,
    val name: String,
    val description: String,
    val cost: Int,
    val requires: String?,
    val rank: Int,
)

sealed class LearnResult {
    data class Learned(val coach: Coach) : LearnResult()
    data class Blocked(val reason: String) : LearnResult()
}

object SkillTree {
    val nodes: List<SkillNode> = listOf(
        node("tactica_1", SkillBranch.TACTICA, "Pizarra", "Las jugadas rinden un poco más.", 2, null, 1),
        node("tactica_2", SkillBranch.TACTICA, "Defensa agresiva", "Individual y zona castigan más al rival.", 4, "tactica_1", 2),
        node("tactica_3", SkillBranch.TACTICA, "Jugada maestra", "El plan de partido pesa más en el marcador.", 7, "tactica_2", 3),
        node("tactica_4", SkillBranch.TACTICA, "Lectura", "Aún más peso de la táctica.", 10, "tactica_3", 4),
        node("desarrollo_1", SkillBranch.DESARROLLO, "Entrenamiento", "La plantilla progresa más en verano.", 2, null, 1),
        node("desarrollo_2", SkillBranch.DESARROLLO, "Cantera fina", "Llegan juveniles un punto mejores.", 4, "desarrollo_1", 2),
        node("desarrollo_3", SkillBranch.DESARROLLO, "Potencial", "Los jóvenes crecen más deprisa.", 7, "desarrollo_2", 3),
        node("desarrollo_4", SkillBranch.DESARROLLO, "Academia", "Segundo canterano de calidad.", 10, "desarrollo_3", 4),
        node("mercado_1", SkillBranch.MERCADO, "Ojeo", "Ves el potencial real.", 2, null, 1),
        node("mercado_2", SkillBranch.MERCADO, "Negociación", "Los clubes aceptan ofertas más bajas.", 4, "mercado_1", 2),
        node("mercado_3", SkillBranch.MERCADO, "Subasta", "Conoces el precio de reserva.", 7, "mercado_2", 3),
        node("mercado_4", SkillBranch.MERCADO, "Agente", "Aún más margen al negociar.", 10, "mercado_3", 4),
        node("vestuario_1", SkillBranch.VESTUARIO, "Charla", "La moral aguanta mejor los partidos.", 2, null, 1),
        node("vestuario_2", SkillBranch.VESTUARIO, "Liderazgo", "Menos caída de moral tras perder.", 4, "vestuario_1", 2),
        node("vestuario_3", SkillBranch.VESTUARIO, "Contratos", "Fichan por un sueldo algo menor.", 7, "vestuario_2", 3),
        node("vestuario_4", SkillBranch.VESTUARIO, "Vestuario", "La moral de salida es más alta.", 10, "vestuario_3", 4),
        node("economia_1", SkillBranch.ECONOMIA, "Taquilla", "El toque ingresa más.", 2, null, 1),
        node("economia_2", SkillBranch.ECONOMIA, "Abonos", "Otro empujón al toque.", 4, "economia_1", 2),
        node("economia_3", SkillBranch.ECONOMIA, "Patrocinio", "El toque escala mejor.", 7, "economia_2", 3),
        node("economia_4", SkillBranch.ECONOMIA, "Marca", "El máximo del árbol económico.", 10, "economia_3", 4),
    )

    fun node(id: String): SkillNode = nodes.first { it.id == id }

    fun learn(coach: Coach, id: String): LearnResult {
        val skill = nodes.firstOrNull { it.id == id }
            ?: return LearnResult.Blocked("Ese conocimiento no existe.")
        if (id in coach.unlocked) return LearnResult.Blocked("Ya lo has aprendido.")
        val required = skill.requires
        if (required != null && required !in coach.unlocked) {
            return LearnResult.Blocked("Antes necesitas ${node(required).name}.")
        }
        if (coach.knowledge < skill.cost) {
            return LearnResult.Blocked("Te faltan puntos de conocimiento.")
        }
        return LearnResult.Learned(
            coach.copy(
                knowledge = coach.knowledge - skill.cost,
                unlocked = coach.unlocked + id,
            ),
        )
    }

    fun has(coach: Coach, id: String): Boolean = id in coach.unlocked

    fun tacticPower(coach: Coach): Double {
        var power = 0.0
        if (has(coach, "tactica_1")) power += 0.6
        if (has(coach, "tactica_2")) power += 0.8
        if (has(coach, "tactica_3")) power += 1.1
        if (has(coach, "tactica_4")) power += 1.3
        return power
    }

    fun growthBias(coach: Coach): Double {
        var bias = 0.0
        if (has(coach, "desarrollo_1")) bias += 0.12
        if (has(coach, "desarrollo_3")) bias += 0.16
        return bias
    }

    fun extraYouth(coach: Coach): Int = if (has(coach, "desarrollo_4")) 1 else 0

    fun youthSkill(coach: Coach): Int = if (has(coach, "desarrollo_2")) 3 else 0

    fun severanceFactor(coach: Coach): Double {
        val discount = bargain(coach) * 1.35
        return (0.45 - discount).coerceAtLeast(0.22)
    }

    fun bargain(coach: Coach): Double {
        var slack = 0.0
        if (has(coach, "mercado_2")) slack += 0.08
        if (has(coach, "mercado_4")) slack += 0.07
        return slack
    }

    fun seesPotential(coach: Coach): Boolean = has(coach, "mercado_1")

    fun seesReserve(coach: Coach): Boolean = has(coach, "mercado_3")

    fun moraleTalk(coach: Coach): Int {
        var bonus = 0
        if (has(coach, "vestuario_1")) bonus += 3
        if (has(coach, "vestuario_4")) bonus += 4
        return bonus
    }

    fun lossShield(coach: Coach): Int = if (has(coach, "vestuario_2")) 2 else 0

    fun salaryFlex(coach: Coach): Double = if (has(coach, "vestuario_3")) 0.1 else 0.0

    fun tapMultiplier(coach: Coach): Double {
        var bonus = 1.0
        if (has(coach, "economia_1")) bonus += 0.12
        if (has(coach, "economia_2")) bonus += 0.12
        if (has(coach, "economia_3")) bonus += 0.14
        if (has(coach, "economia_4")) bonus += 0.16
        return bonus
    }

    private fun node(
        id: String,
        branch: SkillBranch,
        name: String,
        description: String,
        cost: Int,
        requires: String?,
        rank: Int,
    ): SkillNode = SkillNode(id, branch, name, description, cost, requires, rank)
}
