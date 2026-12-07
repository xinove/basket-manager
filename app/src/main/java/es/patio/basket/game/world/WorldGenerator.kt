package es.patio.basket.game.world

import es.patio.basket.game.calendar.CalendarGenerator
import es.patio.basket.game.club.Crests
import es.patio.basket.game.model.Club
import es.patio.basket.game.model.DefenseStyle
import es.patio.basket.game.model.KeyPlay
import es.patio.basket.game.model.Pace
import es.patio.basket.game.model.Player
import es.patio.basket.game.model.Position
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.model.Tier
import es.patio.basket.game.model.World
import es.patio.basket.game.names.NameTables
import es.patio.basket.game.rating.withMarket
import kotlin.random.Random

object WorldGenerator {
    const val USER_CLUB_ID: String = "patio-sur"
    const val STARTING_MONEY_EUROS: Long = 1_500L
    const val TEAMS_PER_TIER: Int = 8
    const val OPENING_SEASON: Int = 2026

    private val leagueNames = listOf(
        "División de Honor",
        "Liga Federativa",
        "Primera Nacional",
    )

    private val towns = listOf(
        "Ribera Alta", "Monteclaro", "Puerto Luna", "Sierra Bermeja", "Vega Norte",
        "Olivares", "Peñalta", "Ríomanso", "Cerralba", "Fontaneda", "Robledal",
        "Marisma", "Encinar", "Torrealba", "Piedralba", "Miralrío", "Valverdejo",
        "Camporedondo", "Almendral", "Trespuentes", "Cantalobos", "Barrialto",
        "Hinojosa", "Quintanar", "Solana", "Pedregal", "Acebeda", "Fuentecilla",
    )

    fun create(random: Random, seasonYear: Int = OPENING_SEASON): World {
        val usedNames = mutableSetOf<String>()
        val shuffledTowns = towns.shuffled(random).toMutableList()
        val tiers = leagueNames.mapIndexed { index, name ->
            val clubs = mutableListOf<Club>()
            val slots = if (index == leagueNames.lastIndex) TEAMS_PER_TIER - 1 else TEAMS_PER_TIER
            repeat(slots) { slot ->
                val town = shuffledTowns.removeAt(0)
                val id = "c-$index-$slot"
                clubs += club(
                    id = id,
                    town = town,
                    pattern = slot + index,
                    tierIndex = index,
                    random = random,
                    usedNames = usedNames,
                )
            }
            if (index == leagueNames.lastIndex) {
                clubs.add(
                    0,
                    userClub(random, usedNames),
                )
            }
            Tier(
                index = index,
                name = name,
                clubs = clubs,
                fixtures = CalendarGenerator.doubleRoundRobin(clubs.map { it.id }, "t$index"),
            )
        }
        return World(
            seasonYear = seasonYear,
            moneyEuros = STARTING_MONEY_EUROS,
            userClubId = USER_CLUB_ID,
            tiers = tiers,
        )
    }

    private fun userClub(random: Random, usedNames: MutableSet<String>): Club {
        return Club(
            id = USER_CLUB_ID,
            name = "CB Patio Sur",
            shortName = "Patio Sur",
            city = "Valdeolmos",
            players = squad(USER_CLUB_ID, 48, 64, random, usedNames),
            tactics = Tactics(),
        )
    }

    private fun club(
        id: String,
        town: String,
        pattern: Int,
        tierIndex: Int,
        random: Random,
        usedNames: MutableSet<String>,
    ): Club {
        val (name, shortName) = named(town, pattern)
        val band = band(tierIndex)
        return Club(
            id = id,
            name = name,
            shortName = shortName,
            city = town,
            players = squad(id, band.first, band.last, random, usedNames),
            tactics = randomTactics(random),
            crestId = Crests.forClub(id).id,
        )
    }

    private fun named(town: String, pattern: Int): Pair<String, String> {
        val full = when (pattern % 5) {
            0 -> "CB $town"
            1 -> "AD $town"
            2 -> "UD $town"
            3 -> "Baloncesto $town"
            else -> "Club $town"
        }
        return full to town
    }

    private fun band(tierIndex: Int): IntRange = when (tierIndex) {
        0 -> 70..86
        1 -> 56..73
        2 -> 44..63
        else -> error("División desconocida: $tierIndex")
    }

    private fun squad(
        clubId: String,
        minRating: Int,
        maxRating: Int,
        random: Random,
        usedNames: MutableSet<String>,
    ): List<Player> = buildList {
        Position.entries.forEach { position ->
            repeat(2) { copy ->
                val (first, last) = NameTables.randomName(random, usedNames)
                add(
                    withMarket(
                        Player(
                            id = "$clubId-${position.name.lowercase()}-$copy",
                            firstName = first,
                            lastName = last,
                            position = position,
                            age = age(random),
                            shooting = random.nextInt(minRating, maxRating + 1),
                            playmaking = random.nextInt(minRating, maxRating + 1),
                            defense = random.nextInt(minRating, maxRating + 1),
                            rebounding = random.nextInt(minRating, maxRating + 1),
                            athleticism = random.nextInt(minRating, maxRating + 1),
                            valueEuros = 0,
                            salaryEuros = 0,
                        ),
                    ),
                )
            }
        }
    }

    private fun age(random: Random): Int {
        val roll = random.nextInt(100)
        return when {
            roll < 20 -> random.nextInt(18, 22)
            roll < 75 -> random.nextInt(22, 30)
            roll < 92 -> random.nextInt(30, 34)
            else -> random.nextInt(34, 37)
        }
    }

    private fun randomTactics(random: Random): Tactics = Tactics(
        pace = Pace.entries.random(random),
        defense = DefenseStyle.entries.random(random),
        keyPlay = KeyPlay.entries.random(random),
    )
}
