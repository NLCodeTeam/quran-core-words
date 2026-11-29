package app.qurancorewords.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.Direction
import app.qurancorewords.domain.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import app.qurancorewords.data.AppSettings

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<AppSettings> = container.settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setSessionSize(value: Int) {
        viewModelScope.launch { container.settingsRepository.setSessionSize(value) }
    }

    fun setDailyNewLimit(value: Int) {
        viewModelScope.launch { container.settingsRepository.setDailyNewLimit(value) }
    }

    fun setDirection(value: Direction) {
        viewModelScope.launch { container.settingsRepository.setDirection(value) }
    }

    fun setTheme(value: ThemeMode) {
        viewModelScope.launch { container.settingsRepository.setTheme(value) }
    }

    fun resetProgress() {
        viewModelScope.launch { container.wordRepository.resetProgress() }
    }
}
