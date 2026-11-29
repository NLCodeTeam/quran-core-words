package app.qurancorewords.domain

import app.qurancorewords.data.db.WordEntity
import app.qurancorewords.data.db.WordProgressEntity

data class QuranVerseReference(
    val key: String,
    val arabicText: String,
)

/** Слово с прогрессом, как его видит UI. */
data class WordEntry(
    val id: Int,
    val arabic: String,
    val russian: String,
    val sourcePage: Int,
    val progress: SrsState?,
) {
    val status: WordStatus
        get() = when {
            progress == null -> WordStatus.NEW
            progress.repetitions >= 4 && progress.intervalDays >= 21 -> WordStatus.LEARNED
            else -> WordStatus.LEARNING
        }

    companion object {
        fun from(word: WordEntity, progress: WordProgressEntity?) = WordEntry(
            id = word.id,
            arabic = word.arabic,
            russian = word.russian,
            sourcePage = word.sourcePage,
            progress = progress?.let {
                SrsState(it.repetitions, it.easiness, it.intervalDays, it.dueAt, it.lastReviewedAt, it.lapses)
            },
        )
    }
}
