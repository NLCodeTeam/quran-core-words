package app.qurancorewords.domain

import kotlin.math.roundToInt

/** Набор полей прогресса одного слова, как в WordProgressEntity. */
data class SrsState(
    val repetitions: Int,
    /** коэффициент лёгкости ×100, старт 250 */
    val easiness: Int,
    val intervalDays: Int,
    val dueAt: Long,
    val lastReviewedAt: Long?,
    val lapses: Int,
) {
    companion object {
        val INITIAL = SrsState(
            repetitions = 0,
            easiness = 250,
            intervalDays = 0,
            dueAt = 0,
            lastReviewedAt = null,
            lapses = 0,
        )
    }
}

object SrsScheduler {
    const val AGAIN_DELAY_MS = 10L * 60L * 1000L
    const val DAY_MS = 24L * 60L * 60L * 1000L

    private fun minEasiness(e: Int): Int = maxOf(130, e)

    /**
     * Чистый переход SRS из спецификации. Возвращает новое состояние;
     * `dueAt` выставляется от `now`. Все интервалы — минимум 1 день.
     */
    fun grade(state: SrsState, grade: Grade, now: Long): SrsState {
        val ef = state.easiness / 100.0
        val interval = state.intervalDays
        val repetitions = state.repetitions
        return when (grade) {
            Grade.AGAIN -> state.copy(
                repetitions = 0,
                easiness = minEasiness(state.easiness - 20),
                intervalDays = 0,
                dueAt = now + AGAIN_DELAY_MS,
                lastReviewedAt = now,
                lapses = state.lapses + 1,
            )
            Grade.HARD -> state.copy(
                repetitions = repetitions + 1,
                easiness = minEasiness(state.easiness - 15),
                intervalDays = if (repetitions == 0) 1 else maxOf(1, (interval * 1.2).roundToInt()),
                dueAt = now + (if (repetitions == 0) 1 else maxOf(1, (interval * 1.2).roundToInt())) * DAY_MS,
                lastReviewedAt = now,
            )
            Grade.GOOD -> {
                val days = when (repetitions) {
                    0 -> 1
                    1 -> 3
                    else -> maxOf(1, (interval * ef).roundToInt())
                }
                state.copy(
                    repetitions = repetitions + 1,
                    intervalDays = days,
                    dueAt = now + days * DAY_MS,
                    lastReviewedAt = now,
                )
            }
            Grade.EASY -> {
                val days = if (repetitions == 0) 4 else maxOf(1, (interval * ef * 1.3).roundToInt())
                state.copy(
                    repetitions = repetitions + 1,
                    easiness = state.easiness + 15,
                    intervalDays = days,
                    dueAt = now + days * DAY_MS,
                    lastReviewedAt = now,
                )
            }
        }
    }
}
