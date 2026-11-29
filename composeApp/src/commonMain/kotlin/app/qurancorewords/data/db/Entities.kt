package app.qurancorewords.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val id: Int,
    val arabic: String,
    val russian: String,
    val sourcePage: Int,
)

@Entity(tableName = "word_progress")
data class WordProgressEntity(
    @PrimaryKey val wordId: Int,
    val repetitions: Int,
    /** коэффициент лёгкости ×100, старт 250 */
    val easiness: Int,
    val intervalDays: Int,
    /** epoch milliseconds UTC */
    val dueAt: Long,
    val lastReviewedAt: Long?,
    val lapses: Int,
)

@Entity(tableName = "daily_stat")
data class DailyStatEntity(
    /** локальная календарная дата YYYY-MM-DD */
    @PrimaryKey val date: String,
    val newIntroduced: Int,
    val reviewed: Int,
)
