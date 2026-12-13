package app.qurancorewords.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.LearningStatistics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StatisticsUiState(
    val loading: Boolean = true,
    val statistics: LearningStatistics? = null,
)

class StatisticsViewModel(container: AppContainer) : ViewModel() {
    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = StatisticsUiState(
                loading = false,
                statistics = container.wordRepository.statistics(),
            )
        }
    }
}
