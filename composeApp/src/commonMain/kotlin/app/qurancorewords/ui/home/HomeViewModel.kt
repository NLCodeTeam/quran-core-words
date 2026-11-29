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
        val due = catalog.count { it.progress != null && it.progress!!.dueAt <= now }
        val remainingNew = (settings.dailyNewLimit - today.newIntroduced).coerceAtLeast(0)
        HomeUiState(
            learned = learned,
            learning = learning,
            newCount = fresh,
            dueCount = due,
            newIntroducedToday = today.newIntroduced,
            dailyNewLimit = settings.dailyNewLimit,
            hasCards = due > 0 || (fresh > 0 && remainingNew > 0),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
