package app.qurancorewords.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.qurancorewords.domain.NameOfAllah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import quran_core_words.composeapp.generated.resources.Res

@Serializable
private data class NamesFile(
    val version: Int,
    val source: String,
    val names: List<NameDto>,
)

@Serializable
private data class NameDto(
    val id: Int,
    val arabic: String,
    val russianName: String,
    val meaning: String,
)

class NamesRepository(
    private val dataStore: DataStore<Preferences>,
) {
    private val learnedNamesKey = stringPreferencesKey("learnedNames")
    private var cache: List<NameOfAllah>? = null

    val learnedIds: Flow<Set<Int>> = dataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { preferences ->
            preferences[learnedNamesKey]
                .orEmpty()
                .split(',')
                .mapNotNull { it.toIntOrNull() }
                .toSet()
        }

    suspend fun names(): List<NameOfAllah> = withContext(Dispatchers.Default) {
        cache ?: run {
            val bytes = Res.readBytes("files/names_of_allah.json").decodeToString()
            val file = Json.decodeFromString(NamesFile.serializer(), bytes)
            require(file.names.size == 99)
            file.names.map { NameOfAllah(it.id, it.arabic, it.russianName, it.meaning) }
                .also { cache = it }
        }
    }

    suspend fun replaceLearned(ids: Set<Int>) {
        dataStore.edit { preferences ->
            preferences[learnedNamesKey] = ids.sorted().joinToString(",")
        }
    }

    suspend fun setLearned(id: Int, learned: Boolean) {
        dataStore.edit { preferences ->
            val current = preferences[learnedNamesKey]
                .orEmpty()
                .split(',')
                .mapNotNull { it.toIntOrNull() }
                .toMutableSet()
            if (learned) current += id else current -= id
            preferences[learnedNamesKey] = current.sorted().joinToString(",")
        }
    }
}
