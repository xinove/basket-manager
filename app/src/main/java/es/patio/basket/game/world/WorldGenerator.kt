package es.patio.basket.game.world

import es.patio.basket.game.calendar.CalendarGenerator
import es.patio.basket.game.facilities.Facilities
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.market.Market
import es.patio.basket.game.model.BoardDeal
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
    const val STARTING_MONEY_EUROS: Long = 20_000L
    const val TEAMS_PER_TIER: Int = Pyramid.TEAMS
    const val OPENING_SEASON: Int = 2026

    private val towns = listOf(
        "Ribera Alta", "Monteclaro", "Puerto Luna", "Sierra Bermeja", "Vega Norte",
        "Olivares", "Peñalta", "Ríomanso", "Cerralba", "Fontaneda", "Robledal",
        "Marisma", "Encinar", "Torrealba", "Piedralba", "Miralrío", "Valverdejo",
        "Camporedondo", "Almendral", "Trespuentes", "Cantalobos", "Barrialto",
        "Hinojosa", "Quintanar", "Solana", "Pedregal", "Acebeda", "Fuentecilla",
        "Navafría", "Costanera", "Villahonda", "Arenales", "Zarzuela", "Cobreros",
        "Horcajo", "Cabezuela", "Sotomayor", "Boquilla", "Villarosa", "Palomar",
        "Monteagudo", "Llanos", "Barrialba", "Valdecerro", "Peñarrubia", "Olmeda",
        "Castillejo", "Ribagorda", "Fuenteálamo", "Torrecilla", "Ademuz", "Jarandilla",
        "Malpartida", "Cedillo", "Guadalerzas", "Almendros", "Valjunquera", "Pozuelo",
        "Carrascalejo", "Navamorcuende", "Oropesa", "Belvís", "Mejorada", "Cebolla",
        "Yepes", "Noblejas", "Ontígola", "Ciruelos", "Villaseca", "Añover",
    )

    fun create(random: Random, seasonYear: Int = OPENING_SEASON): World {
        val usedNames = mutableSetOf<String>()
        val shuffledTowns = towns.shuffled(random).toMutableList()
        val tiers = Pyramid.tiers.map { profile ->
            val index = profile.index
            val name = profile.name
            val clubs = mutableListOf<Club>()
            val slots = if (index == Pyramid.tiers.lastIndex) TEAMS_PER_TIER - 1 else TEAMS_PER_TIER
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
            if (index == Pyramid.tiers.lastIndex) {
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
        val bottom = Pyramid.tiers.last()
        val seeded = World(
            seasonYear = seasonYear,
            moneyEuros = STARTING_MONEY_EUROS,
            userClubId = USER_CLUB_ID,
            tiers = tiers,
            saveVersion = Pyramid.SAVE_VERSION,
            seasonStarted = false,
            board = BoardDeal(
                yearsLeft = 2,
                objectives = Pyramid.objectives(bottom.index, TEAMS_PER_TIER),
                facilityBudgetLeft = bottom.facilityGrant,
                facilityBudgetGranted = bottom.facilityGrant,
            ),
            freeAgents = List(6) { index ->
                freeAgent(index, random, usedNames)
            },
            nextEventIn = 2 + random.nextInt(4),
            equippedBall = "parche",
        )
        return Market.seedAuctions(seeded, random)
    }

    private fun userClub(random: Random, usedNames: MutableSet<String>): Club {
        return Club(
            id = USER_CLUB_ID,
            name = "CB Patio Sur",
            shortName = "Patio Sur",
            city = "Valdeolmos",
            players = squad(USER_CLUB_ID, 40, 52, random, usedNames, Pyramid.tiers.lastIndex),
            tactics = Tactics(),
            budgetEuros = STARTING_MONEY_EUROS,
            facilities = Facilities.starter(Pyramid.tiers.lastIndex),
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
        val profile = Pyramid.profile(tierIndex)
        return Club(
            id = id,
            name = name,
            shortName = shortName,
            city = town,
            players = squad(id, profile.ratingMin, profile.ratingMax, random, usedNames, tierIndex),
            tactics = randomTactics(random),
            budgetEuros = profile.salaryCap / 3,
            facilities = Facilities.starter(tierIndex),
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

    private fun squad(
        clubId: String,
        minRating: Int,
        maxRating: Int,
        random: Random,
        usedNames: MutableSet<String>,
        tierIndex: Int,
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
                            potential = random.nextInt(maxRating, (maxRating + 14).coerceAtMost(96)),
                            form = random.nextInt(42, 61),
                            morale = random.nextInt(64, 82),
                            fitness = random.nextInt(90, 101),
                            contractYears = random.nextInt(1, 4),
                        ),
                        tierIndex,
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

    private fun freeAgent(index: Int, random: Random, usedNames: MutableSet<String>): Player {
        val (first, last) = NameTables.randomName(random, usedNames)
        val position = Position.entries[index % Position.entries.size]
        val rating = random.nextInt(40, 58)
        return withMarket(
            Player(
                id = "libre-$index-$rating",
                firstName = first,
                lastName = last,
                position = position,
                age = random.nextInt(23, 33),
                shooting = rating,
                playmaking = rating,
                defense = rating,
                rebounding = rating,
                athleticism = rating,
                valueEuros = 0,
                salaryEuros = 0,
                potential = rating + random.nextInt(0, 8),
                contractYears = 2,
                morale = 70,
                fitness = 95,
                form = 48,
            ),
            Pyramid.tiers.lastIndex,
        )
    }

    private fun randomTactics(random: Random): Tactics = Tactics(
        pace = Pace.entries.random(random),
        defense = DefenseStyle.entries.random(random),
        keyPlay = KeyPlay.entries.random(random),
    )
}
