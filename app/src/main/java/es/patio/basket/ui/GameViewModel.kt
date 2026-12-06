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
    val seasonReport: SeasonReport? = null,
)

class GameViewModel(private val repository: GameRepository) : ViewModel() {
    private val saveMutex = Mutex()
    private var latest: World? = null
    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val world = repository.loadOrCreate()
            latest = world
            _state.value = GameUiState(world = world, loading = false)
        }
    }

    fun tap() = update { world -> GameActions.tap(world) }

    fun playRound() = update { world -> GameActions.playNextRound(world) }

    fun setTactics(tactics: Tactics) = update { world -> GameActions.updateTactics(world, tactics) }

    fun closeSeason() {
        val current = latest ?: return
        if (!current.seasonOver()) return
        val closed = GameActions.closeSeason(current, Random(current.seasonYear * 7919L))
        latest = closed.world
        _state.value = GameUiState(
            world = closed.world,
            loading = false,
            seasonReport = closed.report,
        )
        persist()
    }

    fun dismissReport() {
        _state.value = _state.value.copy(seasonReport = null)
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
