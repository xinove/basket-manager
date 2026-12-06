package es.patio.basket.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import es.patio.basket.game.model.World
import es.patio.basket.game.world.WorldGenerator
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private val Context.partidaDataStore: DataStore<Preferences> by preferencesDataStore(name = "partida")

class GameRepository(private val dataStore: DataStore<Preferences>) {
    suspend fun loadOrCreate(): World {
        val raw = dataStore.data.first()[SAVE_KEY]
        if (raw.isNullOrBlank()) {
            return persistNewGame()
        }
        return try {
            json.decodeFromString<World>(raw)
        } catch (_: SerializationException) {
            persistNewGame()
        }
    }

    suspend fun save(world: World) {
        val encoded = json.encodeToString(world)
        dataStore.edit { prefs -> prefs[SAVE_KEY] = encoded }
    }

    private suspend fun persistNewGame(): World {
        val created = WorldGenerator.create(Random(System.currentTimeMillis()))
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
