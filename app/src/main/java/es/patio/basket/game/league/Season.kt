package es.patio.basket.game.league

import es.patio.basket.game.calendar.CalendarGenerator
import es.patio.basket.game.coach.CoachCareer
import es.patio.basket.game.coach.SkillTree
import es.patio.basket.game.facilities.facilityLevel
import es.patio.basket.game.market.Sponsors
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
import es.patio.basket.game.rating.overallOf
import es.patio.basket.game.rating.withMarket
import es.patio.basket.game.seasonOver
import es.patio.basket.game.userTier
import kotlin.random.Random

const val TEAMS_MOVING: Int = 2

enum class UserMove {
    ASCENSO,
    DESCENSO,
    PERMANENCIA,
}

data class SeasonReport(
    val seasonYear: Int,
    val userPosition: Int,
    val userLeague: String,
    val newLeague: String,
    val userMoved: UserMove,
    val champions: List<String>,
    val promoted: List<String>,
    val relegated: List<String>,
)

data class SeasonClose(
    val world: World,
    val report: SeasonReport,
)

object Season {
    fun close(world: World, random: Random): SeasonClose {
        require(world.seasonOver()) { "La temporada todavía tiene partidos pendientes." }
        val tiers = world.tiers.sortedBy { it.index }
        require(tiers.map { it.index } == tiers.indices.toList()) {
            "Las divisiones tienen que ir seguidas, de la más alta a la más baja."
        }
        val tables = tiers.map { tier -> standings(tier) }
        val report = report(world, tiers, tables)
        val nextClubs = MutableList(tiers.size) { mutableListOf<Club>() }
        tiers.forEachIndexed { index, tier ->
            val ordered = tables[index].map { row -> tier.clubs.first { it.id == row.clubId } }
            val promote = if (index > 0) TEAMS_MOVING else 0
            val relegate = if (index < tiers.lastIndex) TEAMS_MOVING else 0
            require(ordered.size > promote + relegate) {
                "No hay equipos suficientes para ascender y descender."
            }
            val goingUp = ordered.take(promote)
            val goingDown = ordered.takeLast(relegate)
            val staying = ordered.drop(promote).dropLast(relegate)
            if (promote > 0) nextClubs[index - 1] += goingUp
            nextClubs[index] += staying
            if (relegate > 0) nextClubs[index + 1] += goingDown
        }
        val usedNames = world.tiers
            .flatMap { tier -> tier.clubs.flatMap { club -> club.players.map { it.fullName } } }
            .toMutableSet()
        val renewed = tiers.mapIndexed { index, tier ->
            val clubs = nextClubs[index].map { club ->
                val isUser = club.id == world.userClubId
                val growth = (if (isUser) SkillTree.growthBias(world.coach) else 0.08) +
                    club.facilityLevel("gimnasio") * 0.06
                develop(club, index, random, usedNames, growth, isUser).copy(
                    tactics = if (isUser) club.tactics else randomTactics(random),
                )
            }
            tier.copy(
                clubs = clubs,
                fixtures = CalendarGenerator.doubleRoundRobin(clubs.map { it.id }, "t$index"),
                results = emptyList(),
            )
        }
        val advanced = world.copy(
            seasonYear = world.seasonYear + 1,
            tiers = renewed,
            seasonStarted = false,
            auctions = emptyList(),
            marketStamp = "",
        )
        val reviewed = CoachCareer.review(advanced, report.userPosition, report.userMoved, random)
        val grant = Pyramid.profile(reviewed.userTier().index).facilityGrant
        val promoted = report.userMoved == UserMove.ASCENSO
        return SeasonClose(
            world = reviewed.copy(
                board = reviewed.board.copy(
                    facilityBudgetLeft = grant,
                    facilityBudgetGranted = grant,
                    yearsLeft = (reviewed.board.yearsLeft - 1).coerceAtLeast(1),
                ),
                tiers = reviewed.tiers.map { tier ->
                    tier.copy(
                        clubs = tier.clubs.map { club ->
                            if (club.id != reviewed.userClubId) {
                                club
                            } else {
                                club.copy(sponsors = Sponsors.settle(club.sponsors, report.userPosition, promoted))
                            }
                        },
                    )
                },
            ),
            report = report,
        )
    }

    private fun report(
        world: World,
        tiers: List<Tier>,
        tables: List<List<StandingRow>>,
    ): SeasonReport {
        val userTier = world.userTier()
        val userTable = tables[userTier.index]
        val position = userTable.indexOfFirst { it.clubId == world.userClubId } + 1
        val move = when {
            userTier.index > 0 && position <= TEAMS_MOVING -> UserMove.ASCENSO
            userTier.index < tiers.lastIndex && position > userTable.size - TEAMS_MOVING -> UserMove.DESCENSO
            else -> UserMove.PERMANENCIA
        }
        val newLeague = when (move) {
            UserMove.ASCENSO -> tiers[userTier.index - 1].name
            UserMove.DESCENSO -> tiers[userTier.index + 1].name
            UserMove.PERMANENCIA -> userTier.name
        }
        val champions = tiers.mapIndexed { index, tier ->
            val winner = tier.clubs.first { it.id == tables[index].first().clubId }
            "${tier.name}: ${winner.shortName}"
        }
        val promoted = mutableListOf<String>()
        val relegated = mutableListOf<String>()
        tiers.forEachIndexed { index, tier ->
            val ordered = tables[index]
            if (index > 0) {
                promoted += ordered.take(TEAMS_MOVING).map { row ->
                    tier.clubs.first { it.id == row.clubId }.shortName
                }
            }
            if (index < tiers.lastIndex) {
                relegated += ordered.takeLast(TEAMS_MOVING).map { row ->
                    tier.clubs.first { it.id == row.clubId }.shortName
                }
            }
        }
        return SeasonReport(
            seasonYear = world.seasonYear,
            userPosition = position,
            userLeague = userTier.name,
            newLeague = newLeague,
            userMoved = move,
            champions = champions,
            promoted = promoted,
            relegated = relegated,
        )
    }

    private fun develop(
        club: Club,
        tierIndex: Int,
        random: Random,
        usedNames: MutableSet<String>,
        growth: Double,
        isUser: Boolean,
    ): Club {
        val aged = club.players.map { player ->
            val age = player.age + 1
            if (age >= 38) {
                youth(club.id, player.position, tierIndex, random, usedNames, club.facilityLevel("cantera"))
            } else {
                val gap = player.potential - overallOf(player)
                val bias = when {
                    age <= 23 -> 0.55 + growth + if (gap > 0) 0.15 else 0.0
                    age >= 32 -> -0.42
                    else -> 0.05 + growth / 3
                }
                val years = (player.contractYears - 1).coerceAtLeast(1)
                withMarket(
                    player.copy(
                        age = age,
                        contractYears = years,
                        shooting = drift(player.shooting, bias, random),
                        playmaking = drift(player.playmaking, bias, random),
                        defense = drift(player.defense, bias, random),
                        rebounding = drift(player.rebounding, bias, random),
                        athleticism = drift(player.athleticism, bias, random),
                        fitness = 100,
                        injuryMatchdays = 0,
                        injuryKind = null,
                        suspendedMatchdays = 0,
                        resting = false,
                        minutesLast = 0,
                        formTrend = 0,
                    ),
                    tierIndex,
                )
            }
        }.toMutableList()
        val arrivals = if (isUser && club.facilityLevel("cantera") >= 2) 2 else 1
        repeat(arrivals) {
            if (aged.size < Pyramid.MAX_SQUAD) {
                val spot = Position.entries[random.nextInt(Position.entries.size)]
                aged += youth(club.id, spot, tierIndex, random, usedNames, club.facilityLevel("cantera"))
            }
        }
        return club.copy(players = aged)
    }

    private fun drift(value: Int, bias: Double, random: Random): Int {
        val roll = random.nextDouble()
        val downCutoff = (0.25 - bias * 0.10).coerceIn(0.05, 0.45)
        val upCutoff = (0.62 - bias * 0.20).coerceIn(downCutoff + 0.05, 0.90)
        val delta = when {
            roll < downCutoff -> -1
            roll > upCutoff -> 1
            else -> 0
        }
        return (value + delta).coerceIn(30, 95)
    }

    private fun youth(
        clubId: String,
        position: Position,
        tierIndex: Int,
        random: Random,
        usedNames: MutableSet<String>,
        academy: Int,
    ): Player {
        val floor = (Pyramid.profile(tierIndex).ratingMin - 8 + academy * 2).coerceIn(32, 70)
        val (first, last) = NameTables.randomName(random, usedNames)
        fun skill(): Int = random.nextInt(floor, floor + 12)
        val born = Player(
            id = "$clubId-cantera-${random.nextInt(100_000, 999_999)}",
            firstName = first,
            lastName = last,
            position = position,
            age = 17,
            shooting = skill(),
            playmaking = skill(),
            defense = skill(),
            rebounding = skill(),
            athleticism = skill(),
            valueEuros = 0,
            salaryEuros = 0,
            potential = (floor + 18 + academy * 2).coerceAtMost(90),
            contractYears = 3,
            morale = 75,
            fitness = 100,
            form = 50,
        )
        return withMarket(born, tierIndex)
    }

    private fun randomTactics(random: Random): Tactics = Tactics(
        pace = Pace.entries.random(random),
        defense = DefenseStyle.entries.random(random),
        keyPlay = KeyPlay.entries.random(random),
    )
}
