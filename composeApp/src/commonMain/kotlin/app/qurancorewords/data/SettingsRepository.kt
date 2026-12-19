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
    val namesSessionSize: Int = 20,
    val dailyNewLimit: Int = 10,
    val direction: Direction = Direction.ARABIC_TO_RUSSIAN,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val contentVersion: Int = 1,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val sessionSize = intPreferencesKey("sessionSize")
        val namesSessionSize = intPreferencesKey("namesSessionSize")
        val dailyNewLimit = intPreferencesKey("dailyNewLimit")
        val direction = stringPreferencesKey("direction")
        val theme = stringPreferencesKey("theme")
        val contentVersion = intPreferencesKey("contentVersion")
        val remindersEnabled = booleanPreferencesKey("remindersEnabled")
        val reminderHour = intPreferencesKey("reminderHour")
        val reminderMinute = intPreferencesKey("reminderMinute")
    }

    val settings: Flow<AppSettings> = dataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            AppSettings(
                sessionSize = prefs[Keys.sessionSize] ?: 20,
                namesSessionSize = prefs[Keys.namesSessionSize] ?: 20,
                dailyNewLimit = prefs[Keys.dailyNewLimit] ?: 10,
                direction = prefs[Keys.direction]?.let {
                    runCatching { Direction.valueOf(it) }.getOrNull()
                } ?: Direction.ARABIC_TO_RUSSIAN,
                theme = prefs[Keys.theme]?.let {
                    runCatching { ThemeMode.valueOf(it) }.getOrNull()
                } ?: ThemeMode.SYSTEM,
                contentVersion = prefs[Keys.contentVersion] ?: 1,
                remindersEnabled = prefs[Keys.remindersEnabled] ?: false,
                reminderHour = prefs[Keys.reminderHour] ?: 20,
                reminderMinute = prefs[Keys.reminderMinute] ?: 0,
            )
        }

    suspend fun setSessionSize(value: Int) {
        dataStore.edit { it[Keys.sessionSize] = value }
    }

    suspend fun setNamesSessionSize(value: Int) {
        dataStore.edit { it[Keys.namesSessionSize] = value }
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

    suspend fun setRemindersEnabled(value: Boolean) {
        dataStore.edit { it[Keys.remindersEnabled] = value }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        dataStore.edit {
            it[Keys.reminderHour] = hour
            it[Keys.reminderMinute] = minute
        }
    }

    suspend fun restoreStudySettings(settings: BackupSettings) {
        dataStore.edit {
            it[Keys.sessionSize] = settings.sessionSize
            it[Keys.namesSessionSize] = settings.namesSessionSize
            it[Keys.dailyNewLimit] = settings.dailyNewLimit
            it[Keys.direction] = settings.direction.name
            it[Keys.theme] = settings.theme.name
        }
    }
}
