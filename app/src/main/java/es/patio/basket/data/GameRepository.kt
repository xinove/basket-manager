package es.patio.basket.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import es.patio.basket.game.league.Pyramid
import es.patio.basket.game.model.World
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
data class SaveFile(val version: Int, val world: World)

private const val RESET_NOTICE =
    "La partida anterior no vale con esta versión. Empiezas de nuevo como entrenador del CB Patio Sur, en la Liga del Patio."

private val Context.partidaDataStore: DataStore<Preferences> by preferencesDataStore(name = "partida")

data class LoadedGame(val world: World, val resetNotice: String?)

class GameRepository(private val dataStore: DataStore<Preferences>) {
    suspend fun loadOrCreate(): LoadedGame {
        val raw = dataStore.data.first()[SAVE_KEY]
        if (raw.isNullOrBlank()) {
            return LoadedGame(persistNewGame(), null)
        }
        return try {
            val saved = json.decodeFromString<SaveFile>(raw)
            if (saved.version < Pyramid.SAVE_VERSION || saved.world.saveVersion < Pyramid.SAVE_VERSION) {
                LoadedGame(persistNewGame(), RESET_NOTICE)
            } else {
                LoadedGame(
                    es.patio.basket.game.career.Balls.migrate(
                        es.patio.basket.game.career.Events.migrate(
                            es.patio.basket.game.career.Unlocks.migrate(saved.world),
                        ),
                    ),
                    null,
                )
            }
        } catch (_: SerializationException) {
            LoadedGame(persistNewGame(), RESET_NOTICE)
        }
    }

    suspend fun save(world: World) {
        val encoded = json.encodeToString(SaveFile(Pyramid.SAVE_VERSION, world.copy(saveVersion = Pyramid.SAVE_VERSION)))
        dataStore.edit { prefs -> prefs[SAVE_KEY] = encoded }
    }

    private suspend fun persistNewGame(): World {
        val created = es.patio.basket.game.career.Balls.migrate(WorldGenerator.create(Random(System.currentTimeMillis())))
        save(created)
        return created
    }

    companion object {
        private val SAVE_KEY = stringPreferencesKey("world")
        private val json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

        fun from(context: Context): GameRepository = GameRepository(context.partidaDataStore)
    }
}
