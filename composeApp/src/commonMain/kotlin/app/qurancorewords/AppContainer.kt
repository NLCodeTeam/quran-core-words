package app.qurancorewords

import app.qurancorewords.audio.WordAudioPlayer
import app.qurancorewords.audio.createWordAudioPlayer
import app.qurancorewords.data.NamesRepository
import app.qurancorewords.data.BackupService
import app.qurancorewords.data.createBackupFileManager
import app.qurancorewords.data.SettingsRepository
import app.qurancorewords.data.WordRepository
import app.qurancorewords.data.db.AppDatabase
import app.qurancorewords.platform.createReminderScheduler
import app.qurancorewords.platform.isDesktop
import app.qurancorewords.platform.isTelevision
import kotlinx.serialization.json.Json
import quran_core_words.composeapp.generated.resources.Res

/** Ручная сборка зависимостей: БД, DataStore, репозитории и audio player. */
class AppContainer(
    database: AppDatabase,
    dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>,
    val audioPlayer: WordAudioPlayer,
    val isTv: Boolean,
    val isDesktopPlatform: Boolean,
) {
    val settingsRepository = SettingsRepository(dataStore)
    val namesRepository = NamesRepository(dataStore)
    val reminderScheduler = createReminderScheduler()
    @OptIn(kotlin.time.ExperimentalTime::class)
    val now: () -> Long = { kotlin.time.Clock.System.now().toEpochMilliseconds() }
    val wordRepository = WordRepository(
        db = database,
        json = Json { ignoreUnknownKeys = true },
        now = now,
        settingsRepository = settingsRepository,
        jsonLoader = { Res.readBytes("files/words_ru.json").decodeToString() },
    )
    val backupFileManager = createBackupFileManager()
    val backupService = BackupService(wordRepository, settingsRepository, namesRepository)

    companion object {
        fun create(
            database: AppDatabase,
            dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>,
        ): AppContainer = AppContainer(
            database = database,
            dataStore = dataStore,
            audioPlayer = createWordAudioPlayer(),
            isTv = isTelevision,
            isDesktopPlatform = isDesktop,
        )
    }
}
