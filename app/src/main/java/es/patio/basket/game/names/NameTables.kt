package es.patio.basket.game.names

import kotlin.random.Random

object NameTables {
    val firstNames: List<String> = listOf(
        "Mario", "Hugo", "Martín", "Lucas", "Pablo", "Alejandro", "Daniel", "Álvaro",
        "Diego", "Adrián", "David", "Javier", "Sergio", "Carlos", "Miguel", "Andrés",
        "Nicolás", "Iker", "Marcos", "Jorge", "Raúl", "Iván", "Rubén", "Gonzalo",
        "Héctor", "Óscar", "Bruno", "Unai", "Aitor", "Marc", "Oriol", "Iago",
        "Mikel", "Asier", "Pol", "Jan",
    )

    val lastNames: List<String> = listOf(
        "García", "Rodríguez", "González", "Fernández", "López", "Martínez", "Sánchez",
        "Pérez", "Gómez", "Martín", "Jiménez", "Ruiz", "Hernández", "Díaz", "Moreno",
        "Álvarez", "Romero", "Alonso", "Gutiérrez", "Navarro", "Torres", "Domínguez",
        "Ramos", "Gil", "Serrano", "Molina", "Ortega", "Delgado", "Castro", "Ortiz",
        "Iglesias", "Medina", "Guerrero", "Prieto", "Méndez", "Flores", "Herrera",
        "Vega", "Fuentes", "Soler",
    )

    fun randomName(random: Random, used: MutableSet<String>): Pair<String, String> {
        repeat(48) {
            val first = firstNames.random(random)
            val last = lastNames.random(random)
            if (used.add("$first $last")) return first to last
        }
        val first = firstNames.random(random)
        val last = lastNames.random(random)
        val second = lastNames.random(random)
        val compound = if (second == last) last else "$last $second"
        used.add("$first $compound")
        return first to compound
    }
}
