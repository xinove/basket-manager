package es.patio.basket.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import es.patio.basket.data.GameRepository
import es.patio.basket.game.GameActions
import es.patio.basket.game.club.ClubLevel
import es.patio.basket.game.club.IdleIncome
import es.patio.basket.game.club.IdlePayout
import es.patio.basket.game.league.SeasonReport
import es.patio.basket.game.model.Tactics
import es.patio.basket.game.model.World
import es.patio.basket.game.seasonOver
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class GameUiState(
    val world: World? = null,
    val loading: Boolean = true,
    val seasonReport: SeasonReport? = null,
    val levelReached: Int? = null,
    val idlePayout: IdlePayout? = null,
)

class GameViewModel(private val repository: GameRepository) : ViewModel() {
    private val saveMutex = Mutex()
    private val gate = Mutex()
    private var tickerJob: Job? = null
    private var latest: World? = null
    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val loaded = repository.loadOrCreate()
            gate.withLock {
                val (settled, payout) = IdleIncome.accrue(
                    loaded,
                    System.currentTimeMillis(),
                    IdleIncome.DIALOG_AFTER_MS,
                )
                latest = loaded
                publish(settled, payout)
            }
            startTicker()
        }
    }

    fun onAppForeground() {
        viewModelScope.launch {
            gate.withLock {
                val current = latest ?: return@withLock
                val (next, payout) = IdleIncome.accrue(
                    current,
                    System.currentTimeMillis(),
                    IdleIncome.DIALOG_AFTER_MS,
                )
                if (next != current) publish(next, payout)
            }
            startTicker()
        }
    }

    fun onAppBackground() {
        tickerJob?.cancel()
        tickerJob = null
        viewModelScope.launch {
            gate.withLock {
                val current = latest ?: return@withLock
                val stamped = current.copy(lastActiveAtEpochMs = System.currentTimeMillis())
                latest = stamped
                _state.value = _state.value.copy(world = stamped)
                repository.save(stamped)
            }
        }
    }

    fun tap() = update { world -> GameActions.tap(world) }

    fun chooseCrest(crestId: String) = update { world -> GameActions.chooseCrest(world, crestId) }

    fun upgradePavilion() = update { world -> GameActions.upgradePavilion(world) }

    fun upgradeLockers() = update { world -> GameActions.upgradeLockers(world) }

    fun signSponsor(sponsorId: String) = update { world -> GameActions.signSponsor(world, sponsorId) }

    fun raiseRank(playerId: String) = update { world -> GameActions.raiseRank(world, playerId) }

    fun playRound() = update { world -> GameActions.playNextRound(world) }

    fun setTactics(tactics: Tactics) = update { world -> GameActions.updateTactics(world, tactics) }

    fun closeSeason() {
        val current = latest ?: return
        if (!current.seasonOver()) return
        val before = ClubLevel.of(current.progress.xp)
        val closed = GameActions.closeSeason(current, Random(current.seasonYear * 7919L))
        val after = ClubLevel.of(closed.world.progress.xp)
        latest = closed.world
        _state.value = GameUiState(
            world = closed.world,
            loading = false,
            seasonReport = closed.report,
            levelReached = if (after > before) after else null,
        )
        persist()
    }

    fun dismissReport() {
        _state.value = _state.value.copy(seasonReport = null)
    }

    fun dismissLevel() {
        _state.value = _state.value.copy(levelReached = null)
    }

    fun dismissIdle() {
        _state.value = _state.value.copy(idlePayout = null)
    }

    private fun update(transform: (World) -> World) {
        viewModelScope.launch {
            gate.withLock {
                val current = latest ?: return@withLock
                publish(transform(current), idle = null)
            }
        }
    }

    private fun publish(next: World, idle: IdlePayout?) {
        val before = ClubLevel.of(latest?.progress?.xp ?: next.progress.xp)
        val after = ClubLevel.of(next.progress.xp)
        latest = next
        _state.value = _state.value.copy(
            world = next,
            loading = false,
            levelReached = if (after > before) after else _state.value.levelReached,
            idlePayout = idle ?: _state.value.idlePayout,
        )
        persist()
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(IdleIncome.STEP_MS)
                gate.withLock {
                    val current = latest ?: return@withLock
                    val (next, _) = IdleIncome.accrue(current, System.currentTimeMillis(), Long.MAX_VALUE)
                    if (next.moneyEuros != current.moneyEuros || next.progress.xp != current.progress.xp) {
                        publish(next, idle = null)
                    }
                }
            }
        }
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
