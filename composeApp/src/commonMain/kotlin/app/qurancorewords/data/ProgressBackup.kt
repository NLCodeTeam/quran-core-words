package app.qurancorewords.data

import app.qurancorewords.domain.Direction
import app.qurancorewords.domain.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BackupProgress(
    val wordId: Int,
    val repetitions: Int,
    val easiness: Int,
    val intervalDays: Int,
    val dueAt: Long,
    val lastReviewedAt: Long? = null,
    val lapses: Int,
)

@Serializable
data class BackupDailyStat(
    val date: String,
    val newIntroduced: Int,
    val reviewed: Int,
)

@Serializable
data class BackupSettings(
    val sessionSize: Int,
    val namesSessionSize: Int = 20,
    val dailyNewLimit: Int,
    val direction: Direction,
    val theme: ThemeMode,
)

@Serializable
data class BackupWordData(
    val progress: List<BackupProgress>,
    val dailyStats: List<BackupDailyStat>,
)

@Serializable
data class ProgressBackup(
    val version: Int = 1,
    val words: BackupWordData,
    val learnedNames: List<Int>,
    val settings: BackupSettings,
)

class BackupService(
    private val wordRepository: WordRepository,
    private val settingsRepository: SettingsRepository,
    private val namesRepository: NamesRepository,
) {
    private val json = Json { prettyPrint = true }

    suspend fun export(): String {
        val settings = settingsRepository.settings.first()
        return json.encodeToString(
            ProgressBackup.serializer(),
            ProgressBackup(
                words = wordRepository.backupSnapshot(),
                learnedNames = namesRepository.learnedIds.first().sorted(),
                settings = BackupSettings(
                    sessionSize = settings.sessionSize,
                    namesSessionSize = settings.namesSessionSize,
                    dailyNewLimit = settings.dailyNewLimit,
                    direction = settings.direction,
                    theme = settings.theme,
                ),
            ),
        )
    }

    suspend fun import(content: String) {
        val backup = json.decodeFromString(ProgressBackup.serializer(), content)
        require(backup.version == 1) { "Неподдерживаемая версия резервной копии" }
        require(backup.words.progress.all { it.wordId in 1..500 })
        require(backup.learnedNames.all { it in 1..99 })
        wordRepository.restoreBackup(backup.words)
        namesRepository.replaceLearned(backup.learnedNames.toSet())
        settingsRepository.restoreStudySettings(backup.settings)
    }
}
