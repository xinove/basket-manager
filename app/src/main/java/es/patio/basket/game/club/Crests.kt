package es.patio.basket.game.club

enum class CrestSymbol {
    SUN,
    TOWER,
    WAVE,
    LION,
    OAK,
    STAR,
    BALL,
    CROWN,
}

data class Crest(
    val id: String,
    val name: String,
    val blurb: String,
    val primary: Int,
    val secondary: Int,
    val symbol: CrestSymbol,
)

object Crests {
    val all: List<Crest> = listOf(
        Crest(
            id = "sol",
            name = "Sol de la era",
            blurb = "Un sol sobre el campo de tierra. El blasón con el que empezó el patio.",
            primary = 0xFFE8A317.toInt(),
            secondary = 0xFF1E3A2F.toInt(),
            symbol = CrestSymbol.SUN,
        ),
        Crest(
            id = "torre",
            name = "Torre del encinar",
            blurb = "La torre del pueblo, blanca sobre azul noche.",
            primary = 0xFF1B3A6B.toInt(),
            secondary = 0xFFF4F0E6.toInt(),
            symbol = CrestSymbol.TOWER,
        ),
        Crest(
            id = "ola",
            name = "Ola de marisma",
            blurb = "La marea que empuja cada contraataque.",
            primary = 0xFF0E6E78.toInt(),
            secondary = 0xFFD7F3F4.toInt(),
            symbol = CrestSymbol.WAVE,
        ),
        Crest(
            id = "leon",
            name = "León de peñalta",
            blurb = "Cabeza alta. Nadie entra a la pintura sin permiso.",
            primary = 0xFF7A1F2B.toInt(),
            secondary = 0xFFE6C56A.toInt(),
            symbol = CrestSymbol.LION,
        ),
        Crest(
            id = "roble",
            name = "Roble de sierra",
            blurb = "Raíz honda y copa ancha. El club no se mueve.",
            primary = 0xFF2F5D34.toInt(),
            secondary = 0xFFD8C3A5.toInt(),
            symbol = CrestSymbol.OAK,
        ),
        Crest(
            id = "estrella",
            name = "Estrella de puerto",
            blurb = "La que se ve desde el muelle cuando el partido se alarga.",
            primary = 0xFF1A2140.toInt(),
            secondary = 0xFFE8E4FF.toInt(),
            symbol = CrestSymbol.STAR,
        ),
        Crest(
            id = "brasa",
            name = "Balón de brasa",
            blurb = "Naranja sobre negro. Se ve desde la grada de enfrente.",
            primary = 0xFF1A120C.toInt(),
            secondary = 0xFFE86A17.toInt(),
            symbol = CrestSymbol.BALL,
        ),
        Crest(
            id = "corona",
            name = "Corona del norte",
            blurb = "Ambición de primera. Todavía hay que ganársela en la pista.",
            primary = 0xFF3D2463.toInt(),
            secondary = 0xFFF0D78C.toInt(),
            symbol = CrestSymbol.CROWN,
        ),
    )

    fun byId(id: String): Crest? = all.firstOrNull { it.id == id }

    fun resolve(crestId: String, clubId: String): Crest = byId(crestId) ?: forClub(clubId)

    fun forClub(clubId: String): Crest {
        val hash = clubId.fold(0) { acc, char -> acc * 31 + char.code }
        val index = (hash and Int.MAX_VALUE) % all.size
        return all[index]
    }
}
