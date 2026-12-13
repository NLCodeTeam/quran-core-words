package app.qurancorewords.data

import androidx.room.RoomDatabase
import app.qurancorewords.data.db.AppDatabase
import app.qurancorewords.data.db.DailyStatEntity
import app.qurancorewords.data.db.WordEntity
import app.qurancorewords.data.db.WordProgressEntity
import app.qurancorewords.domain.Grade
import app.qurancorewords.domain.DayLoad
import app.qurancorewords.domain.LearningStatistics
import app.qurancorewords.domain.QuranVerseReference
import app.qurancorewords.domain.SrsScheduler
import app.qurancorewords.domain.SrsState
import app.qurancorewords.domain.WordEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import quran_core_words.composeapp.generated.resources.Res
import kotlin.time.ExperimentalTime

private const val CURRENT_CONTENT_VERSION = 4

sealed interface ImportState {
    data object Loading : ImportState
    data object Ready : ImportState
    data class Error(val message: String) : ImportState
}

class WordRepository(
    private val db: AppDatabase,
    private val json: kotlinx.serialization.json.Json,
    private val now: () -> Long,
    private val settingsRepository: SettingsRepository,
    private val jsonLoader: suspend () -> String,
) {
    private val dao = db.wordDao()
    private var referenceCache: Map<Int, List<String>>? = null
    private var verseCache: Map<String, String>? = null

    private val _importState = MutableStateFlow<ImportState>(ImportState.Loading)
    val importState: StateFlow<ImportState> = _importState

    suspend fun ensureImported() {
        if (_importState.value is ImportState.Ready) return
        try {
            val count = dao.wordCount()
            val storedVersion = settingsRepository.settings.first().contentVersion
            if (count == 500 && storedVersion >= CURRENT_CONTENT_VERSION) {
                _importState.value = ImportState.Ready
                return
            }
            val file = json.decodeFromString(WordsFile.serializer(), jsonLoader())
            validate(file)
            val entities = file.words.map { WordEntity(it.id, it.arabic, it.russian, it.sourcePage) }
            dao.insertWords(entities)
            settingsRepository.setContentVersion(file.version)
            _importState.value = ImportState.Ready
        } catch (e: Exception) {
            _importState.value = ImportState.Error(
                "Не удалось загрузить словарь: ${e.message ?: "ошибка файла контента"}"
            )
        }
    }

    private fun validate(file: WordsFile) {
        require(file.version == CURRENT_CONTENT_VERSION) { "неподдерживаемая версия словаря" }
        val ids = file.words.map { it.id }
        require(file.words.size == 500) { "в файле ${file.words.size} слов вместо 500" }
        require(ids.toSet() == (1..500).toSet()) { "пропущены или продублированы номера слов" }
        file.words.forEach { w ->
            require(w.arabic.isNotBlank() && w.russian.isNotBlank()) { "пустая запись №${w.id}" }
            require('�' !in w.arabic) { "повреждённый текст записи №${w.id}" }
            require(!w.arabic.contains(Regex("[َُِ]ْ"))) { "лишний сукун после гласной в записи №${w.id}" }
        }
    }

    fun observeCatalog(): Flow<List<WordEntry>> =
        combine(dao.observeWords(), dao.observeAllProgress()) { words, progress ->
            val byId = progress.associateBy { it.wordId }
            words.map { WordEntry.from(it, byId[it.id]) }
        }

    suspend fun wordEntry(id: Int): WordEntry? {
        val word = dao.wordById(id) ?: return null
        return WordEntry.from(word, dao.progressById(id))
    }

    suspend fun wordReferences(id: Int): List<QuranVerseReference> = withContext(Dispatchers.Default) {
        val references = referenceCache ?: run {
            val words = json.decodeFromString(WordsFile.serializer(), jsonLoader())
            words.words.associate { it.id to it.references }.also { referenceCache = it }
        }
        val verses = verseCache ?: run {
            val bytes = Res.readBytes("files/quran_verses.json").decodeToString()
            json.decodeFromString(QuranVersesFile.serializer(), bytes).verses.also { verseCache = it }
        }
        references[id].orEmpty().mapNotNull { key ->
            verses[key]?.let { QuranVerseReference(key, it) }
        }
    }

    /** Просроченные и наступившие карточки по возрастанию dueAt, затем по id. */
    suspend fun dueCards(limit: Int): List<WordEntity> = dao.dueWords(now(), limit)

    /** Новые слова по возрастанию id, не больше limit. */
    suspend fun newCards(limit: Int): List<WordEntity> = dao.newWords(limit)

    suspend fun dueCount(): Int = dao.dueCount(now())

    suspend fun todayStat(): DailyStatEntity {
        val today = localDateString()
        return dao.dailyStat(today) ?: DailyStatEntity(today, 0, 0)
    }

    fun observeTodayStat(): Flow<DailyStatEntity> = combine(
        dao.observeDailyStats(),
        kotlinx.coroutines.flow.flowOf(Unit),
    ) { stats, _ ->
        val today = localDateString()
        stats.firstOrNull { it.date == today } ?: DailyStatEntity(today, 0, 0)
    }

    /** Сохраняет оценку до перехода к следующей карточке. */
    suspend fun applyGrade(wordId: Int, grade: Grade) {
        val current = dao.progressById(wordId)
        val wasNew = current == null
        val state = current?.let {
            SrsState(it.repetitions, it.easiness, it.intervalDays, it.dueAt, it.lastReviewedAt, it.lapses)
        } ?: SrsState.INITIAL
        val next = SrsScheduler.grade(state, grade, now())
        dao.upsertProgress(
            WordProgressEntity(
                wordId = wordId,
                repetitions = next.repetitions,
                easiness = next.easiness,
                intervalDays = next.intervalDays,
                dueAt = next.dueAt,
                lastReviewedAt = next.lastReviewedAt,
                lapses = next.lapses,
            )
        )
        val today = localDateString()
        val stat = dao.dailyStat(today) ?: DailyStatEntity(today, 0, 0)
        dao.upsertDailyStat(
            stat.copy(
                newIntroduced = stat.newIntroduced + if (wasNew) 1 else 0,
                reviewed = stat.reviewed + 1,
            )
        )
    }

    suspend fun backupSnapshot(): BackupWordData = BackupWordData(
        progress = dao.observeAllProgress().first().map {
            BackupProgress(
                wordId = it.wordId,
                repetitions = it.repetitions,
                easiness = it.easiness,
                intervalDays = it.intervalDays,
                dueAt = it.dueAt,
                lastReviewedAt = it.lastReviewedAt,
                lapses = it.lapses,
            )
        },
        dailyStats = dao.observeDailyStats().first().map {
            BackupDailyStat(it.date, it.newIntroduced, it.reviewed)
        },
    )

    suspend fun restoreBackup(backup: BackupWordData) {
        dao.restoreProgress(
            backup.progress.map {
                WordProgressEntity(
                    wordId = it.wordId,
                    repetitions = it.repetitions,
                    easiness = it.easiness,
                    intervalDays = it.intervalDays,
                    dueAt = it.dueAt,
                    lastReviewedAt = it.lastReviewedAt,
                    lapses = it.lapses,
                )
            },
            backup.dailyStats.map { DailyStatEntity(it.date, it.newIntroduced, it.reviewed) },
        )
    }

    @OptIn(ExperimentalTime::class)
    suspend fun statistics(): LearningStatistics {
        val stats = dao.observeDailyStats().first()
        val progress = dao.observeAllProgress().first()
        val zone = TimeZone.currentSystemDefault()
        val today = kotlin.time.Instant.fromEpochMilliseconds(now())
            .toLocalDateTime(zone).date
        val activeDates = stats.filter { it.reviewed > 0 }.mapNotNull {
            runCatching { LocalDate.parse(it.date) }.getOrNull()
        }.distinct().sorted()
        val activeSet = activeDates.toSet()

        var cursor = today
        if (cursor !in activeSet) cursor = cursor.minus(DatePeriod(days = 1))
        var currentStreak = 0
        while (cursor in activeSet) {
            currentStreak++
            cursor = cursor.minus(DatePeriod(days = 1))
        }

        var bestStreak = 0
        var runningStreak = 0
        var previous: LocalDate? = null
        activeDates.forEach { date ->
            runningStreak = if (previous?.plus(DatePeriod(days = 1)) == date) runningStreak + 1 else 1
            bestStreak = maxOf(bestStreak, runningStreak)
            previous = date
        }

        val statsByDate = stats.associateBy { it.date }
        val activity = (6 downTo 0).map { offset ->
            val date = today.minus(DatePeriod(days = offset))
            DayLoad(date, statsByDate[date.toString()]?.reviewed ?: 0)
        }
        val dueDates = progress.map {
            kotlin.time.Instant.fromEpochMilliseconds(it.dueAt).toLocalDateTime(zone).date
        }
        val forecast = (0..6).map { offset ->
            val date = today.plus(DatePeriod(days = offset))
            val count = if (offset == 0) {
                dueDates.count { it <= date }
            } else {
                dueDates.count { it == date }
            }
            DayLoad(date, count)
        }
        return LearningStatistics(
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            totalReviews = stats.sumOf { it.reviewed },
            activity = activity,
            forecast = forecast,
        )
    }

    suspend fun resetProgress() {
        dao.clearProgress()
        dao.clearDailyStats()
    }

    @OptIn(ExperimentalTime::class)
    private fun localDateString(): String {
        val instant = kotlin.time.Instant.fromEpochMilliseconds(now())
        return instant.toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()
    }
}
