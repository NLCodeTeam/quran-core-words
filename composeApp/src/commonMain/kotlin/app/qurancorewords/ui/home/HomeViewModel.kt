package app.qurancorewords.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.WordStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val total: Int = 500,
    val learned: Int = 0,
    val learning: Int = 0,
    val newCount: Int = 0,
    val dueCount: Int = 0,
    val newIntroducedToday: Int = 0,
    val dailyNewLimit: Int = 10,
    val hasCards: Boolean = false,
    val started: Int = 0,
    val setNumber: Int = 1,
    val setRange: String = "1–20",
    val setStarted: Int = 0,
    val setSize: Int = 20,
    val setNew: Int = 20,
    val setLearning: Int = 0,
    val setLearned: Int = 0,
    val allSetsCompleted: Boolean = false,
)

class HomeViewModel(private val container: AppContainer) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        container.wordRepository.observeCatalog(),
        container.wordRepository.observeTodayStat(),
        container.settingsRepository.settings,
    ) { catalog, today, settings ->
        val now = container.now()
        val learned = catalog.count { it.status == WordStatus.LEARNED }
        val learning = catalog.count { it.status == WordStatus.LEARNING }
        val fresh = catalog.count { it.status == WordStatus.NEW }
        val due = catalog.count { it.progress?.dueAt?.let { value -> value <= now } == true }
        val remainingNew = (settings.dailyNewLimit - today.newIntroduced).coerceAtLeast(0)
        val sets = catalog.chunked(settings.sessionSize)
        val currentIndex = sets.indexOfFirst { set ->
            set.any { it.status != WordStatus.LEARNED }
        }.let { index -> if (index < 0) sets.lastIndex else index }
        val currentSet = sets.getOrNull(currentIndex).orEmpty()
        HomeUiState(
            learned = learned,
            learning = learning,
            newCount = fresh,
            dueCount = due,
            newIntroducedToday = today.newIntroduced,
            dailyNewLimit = settings.dailyNewLimit,
            hasCards = due > 0 || (fresh > 0 && remainingNew > 0),
            started = catalog.count { it.status != WordStatus.NEW },
            setNumber = currentIndex.coerceAtLeast(0) + 1,
            setRange = if (currentSet.isEmpty()) "" else "${currentSet.first().id}–${currentSet.last().id}",
            setStarted = currentSet.count { it.status != WordStatus.NEW },
            setSize = currentSet.size,
            setNew = currentSet.count { it.status == WordStatus.NEW },
            setLearning = currentSet.count { it.status == WordStatus.LEARNING },
            setLearned = currentSet.count { it.status == WordStatus.LEARNED },
            allSetsCompleted = currentIndex == sets.lastIndex && currentSet.all { it.status == WordStatus.LEARNED },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
