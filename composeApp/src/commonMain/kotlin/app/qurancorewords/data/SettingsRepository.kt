package app.qurancorewords.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import app.qurancorewords.domain.Direction
import app.qurancorewords.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

data class AppSettings(
    val sessionSize: Int = 20,
    val dailyNewLimit: Int = 10,
    val direction: Direction = Direction.ARABIC_TO_RUSSIAN,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val contentVersion: Int = 1,
)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val sessionSize = intPreferencesKey("sessionSize")
        val dailyNewLimit = intPreferencesKey("dailyNewLimit")
        val direction = stringPreferencesKey("direction")
        val theme = stringPreferencesKey("theme")
        val contentVersion = intPreferencesKey("contentVersion")
    }

    val settings: Flow<AppSettings> = dataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            AppSettings(
                sessionSize = prefs[Keys.sessionSize] ?: 20,
                dailyNewLimit = prefs[Keys.dailyNewLimit] ?: 10,
                direction = prefs[Keys.direction]?.let {
                    runCatching { Direction.valueOf(it) }.getOrNull()
                } ?: Direction.ARABIC_TO_RUSSIAN,
                theme = prefs[Keys.theme]?.let {
                    runCatching { ThemeMode.valueOf(it) }.getOrNull()
                } ?: ThemeMode.SYSTEM,
                contentVersion = prefs[Keys.contentVersion] ?: 1,
            )
        }

    suspend fun setSessionSize(value: Int) {
        dataStore.edit { it[Keys.sessionSize] = value }
    }

    suspend fun setDailyNewLimit(value: Int) {
        dataStore.edit { it[Keys.dailyNewLimit] = value }
    }

    suspend fun setDirection(value: Direction) {
        dataStore.edit { it[Keys.direction] = value.name }
    }

    suspend fun setTheme(value: ThemeMode) {
        dataStore.edit { it[Keys.theme] = value.name }
    }

    suspend fun setContentVersion(value: Int) {
        dataStore.edit { it[Keys.contentVersion] = value }
    }
}
