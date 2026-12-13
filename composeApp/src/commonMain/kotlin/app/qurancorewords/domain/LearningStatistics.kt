package app.qurancorewords.domain

import kotlinx.datetime.LocalDate

data class DayLoad(
    val date: LocalDate,
    val count: Int,
)

data class LearningStatistics(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalReviews: Int,
    val activity: List<DayLoad>,
    val forecast: List<DayLoad>,
)
