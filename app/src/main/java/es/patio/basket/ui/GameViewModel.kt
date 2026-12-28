package es.patio.basket.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import es.patio.basket.data.GameRepository
import es.patio.basket.game.GameActions
import es.patio.basket.game.league.SeasonReport
import es.patio.basket.game.seasonOver
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.model.World
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class GameUiState(
    val world: World? = null,
    val loading: Boolean = true,
    val atTitle: Boolean = true,
    val seasonReport: SeasonReport? = null,
    val notice: String? = null,
)

class GameViewModel(private val repository: GameRepository) : ViewModel() {
    private val saveMutex = Mutex()
    private var latest: World? = null
    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.loadOrCreate()
            latest = loaded.world
            _state.value = GameUiState(world = loaded.world, loading = false, notice = loaded.resetNotice)
        }
    }

    fun tap() = update { world -> GameActions.tap(world) }

    fun playRound() = update { world ->
        val played = GameActions.playNextRound(world)
        if (!world.tutorialDone && world.tutorialStep == 2) played.copy(tutorialStep = 3) else played
    }

    fun setTactics(tactics: Tactics) = update { world -> GameActions.updateTactics(world, tactics) }

    fun closeSeason() {
        val current = latest ?: return
        if (!current.seasonOver()) return
        val closed = GameActions.closeSeason(current, Random(current.seasonYear * 7919L))
        latest = closed.world
        _state.value = GameUiState(
            world = closed.world,
            loading = false,
            atTitle = false,
            seasonReport = closed.report,
        )
        persist()
    }

    fun dismissReport() {
        _state.value = _state.value.copy(seasonReport = null)
    }

    fun dismissNotice() {
        _state.value = _state.value.copy(notice = null)
    }

    fun learn(skillId: String) = update { GameActions.learn(it, skillId) }

    fun upgrade(facilityId: String) = update { GameActions.upgradeFacility(it, facilityId) }

    fun bid(auctionId: String) = update { GameActions.bid(it, auctionId) }

    fun buy(playerId: String, fee: Long, salary: Long, years: Int) = update {
        GameActions.buy(it, playerId, fee, salary, years)
    }

    fun signFree(playerId: String, salary: Long, years: Int) = update {
        GameActions.signFreeAgent(it, playerId, salary, years)
    }

    fun acceptOffer(offerId: String) = update { GameActions.respondOffer(it, offerId, true) }

    fun rejectOffer(offerId: String) = update { GameActions.respondOffer(it, offerId, false) }

    fun counterOffer(offerId: String) = update { GameActions.counterOffer(it, offerId) }

    fun acceptJob(offerId: String) = update { GameActions.acceptJob(it, offerId) }

    fun listPlayer(playerId: String, asking: Long, auction: Boolean) = update {
        GameActions.listPlayer(it, playerId, asking, auction)
    }

    fun withdrawPlayer(playerId: String) = update { GameActions.withdrawPlayer(it, playerId) }

    fun setTicket(price: Int) = update { GameActions.setTicket(it, price) }

    fun acceptSponsor(offerId: String) = update { GameActions.acceptSponsor(it, offerId) }

    fun rejectSponsor(offerId: String) = update { GameActions.rejectSponsor(it, offerId) }

    fun negotiateSponsor(offerId: String) = update { GameActions.negotiateSponsor(it, offerId) }

    fun dismissLedger() = update { GameActions.dismissLedger(it) }

    fun setResting(playerId: String, resting: Boolean) = update { GameActions.setResting(it, playerId, resting) }

    fun setLineup(roleName: String, playerId: String) = update { GameActions.setLineup(it, roleName, playerId) }

    fun releasePlayer(playerId: String) = update { GameActions.releasePlayer(it, playerId) }

    fun renewPlayer(playerId: String) = update { GameActions.renewPlayer(it, playerId) }

    fun markReportsRead() = update { GameActions.markReportsRead(it) }

    fun dismissToast() = update { GameActions.dismissToast(it) }

    fun continueGame() {
        _state.value = _state.value.copy(atTitle = false)
    }

    fun startCareer(coachName: String, clubName: String, preset: Int, avatar: Int) {
        val created = es.patio.basket.game.world.WorldGenerator.create(Random(System.currentTimeMillis())).let { world ->
            val title = clubName.ifBlank { "CB Patio Sur" }
            world.copy(
                coach = world.coach.copy(name = coachName.ifBlank { "Jesús" }),
                colorPreset = preset.coerceIn(0, 2),
                avatarSeed = avatar.coerceIn(0, 5),
                tutorialDone = false,
                tutorialStep = 0,
                tiers = world.tiers.map { tier ->
                    tier.copy(
                        clubs = tier.clubs.map { club ->
                            if (club.id != world.userClubId) club
                            else club.copy(name = title, shortName = title.removePrefix("CB ").ifBlank { "Patio Sur" })
                        },
                    )
                },
            )
        }
        val ready = es.patio.basket.game.career.Balls.migrate(created)
        latest = ready
        _state.value = GameUiState(world = ready, loading = false, atTitle = false)
        persist()
    }

    fun hireAide(id: String) = update { GameActions.hireAide(it, id) }

    fun suggestLineup() = update { GameActions.suggestLineup(it) }

    fun acknowledgeUnlock() = update { GameActions.acknowledgeUnlock(it) }

    fun advanceTutorial() = update { GameActions.advanceTutorial(it) }

    fun skipTutorial() = update { GameActions.skipTutorial(it) }

    fun replayTutorial() {
        update { GameActions.replayTutorial(it) }
        _state.value = _state.value.copy(atTitle = false)
    }

    fun setHaptics(enabled: Boolean) = update { GameActions.setHaptics(it, enabled) }

    fun chooseEvent(id: String, option: Int) = update { GameActions.chooseEvent(it, id, option) }

    fun equipBall(id: String) = update { GameActions.equipBall(it, id) }

    fun acknowledgeBall(equipNew: Boolean) = update { GameActions.acknowledgeBall(it, equipNew) }

    fun dismissEvent(id: String) = update { GameActions.dismissEvent(it, id) }

    fun trade(userPlayerId: String, theirPlayerId: String, cash: Long) = update {
        GameActions.trade(it, userPlayerId, theirPlayerId, cash)
    }

    private fun update(transform: (World) -> World) {
        val current = latest ?: return
        latest = transform(current)
        _state.value = _state.value.copy(world = latest, loading = false)
        persist()
    }

    private fun persist() {
        viewModelScope.launch {
            saveMutex.withLock {
                val snapshot = latest ?: return@withLock
                repository.save(snapshot)
            }
        }
    }

    companion object {
        fun factory(repository: GameRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                    if (!modelClass.isAssignableFrom(GameViewModel::class.java)) {
                        throw IllegalArgumentException("ViewModel no soportado: ${modelClass.name}")
                    }
                    return GameViewModel(repository) as T
                }
            }
    }
}
