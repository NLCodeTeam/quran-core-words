package app.qurancorewords.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.Direction
import app.qurancorewords.domain.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import app.qurancorewords.data.AppSettings

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    val settings: StateFlow<AppSettings> = container.settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())
    val permissionDenied = MutableStateFlow(false)
    val backupMessage = MutableStateFlow<String?>(null)
    val pendingImport = MutableStateFlow<String?>(null)

    fun setSessionSize(value: Int) {
        viewModelScope.launch { container.settingsRepository.setSessionSize(value) }
    }

    fun setNamesSessionSize(value: Int) {
        viewModelScope.launch { container.settingsRepository.setNamesSessionSize(value) }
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

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            if (!enabled) {
                container.settingsRepository.setRemindersEnabled(false)
                container.reminderScheduler.cancel()
                return@launch
            }
            val granted = container.reminderScheduler.requestPermission()
            permissionDenied.value = !granted
            if (granted) {
                container.settingsRepository.setRemindersEnabled(true)
                val current = settings.value
                container.reminderScheduler.scheduleDaily(current.reminderHour, current.reminderMinute)
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            container.settingsRepository.setReminderTime(hour, minute)
            if (settings.value.remindersEnabled) {
                container.reminderScheduler.scheduleDaily(hour, minute)
            }
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            backupMessage.value = try {
                val content = container.backupService.export()
                if (container.backupFileManager.export(content)) "Резервная копия сохранена" else null
            } catch (e: Exception) {
                "Не удалось сохранить копию: ${e.message}"
            }
        }
    }

    fun importBackup() {
        viewModelScope.launch {
            try {
                pendingImport.value = container.backupFileManager.import()
            } catch (e: Exception) {
                backupMessage.value = "Не удалось открыть копию: ${e.message}"
            }
        }
    }

    fun confirmImport() {
        val content = pendingImport.value ?: return
        pendingImport.value = null
        viewModelScope.launch {
            backupMessage.value = try {
                container.backupService.import(content)
                "Прогресс восстановлен"
            } catch (e: Exception) {
                "Не удалось восстановить прогресс: ${e.message}"
            }
        }
    }
}
