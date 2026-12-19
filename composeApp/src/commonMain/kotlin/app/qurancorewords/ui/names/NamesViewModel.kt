package app.qurancorewords.ui.names

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.NameOfAllah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class NamesMode {
    STUDY,
    CATALOG,
}

data class NamesUiState(
    val loading: Boolean = true,
    val names: List<NameOfAllah> = emptyList(),
    val sessionSize: Int = 20,
    val learnedIds: Set<Int> = emptySet(),
    val currentIndex: Int = 0,
    val revealed: Boolean = false,
    val mode: NamesMode = NamesMode.STUDY,
    val finished: Boolean = false,
) {
    val currentName: NameOfAllah? = names.getOrNull(currentIndex)
    val sessionStart: Int = if (names.isEmpty()) 0 else (currentIndex / sessionSize) * sessionSize
    val sessionEnd: Int = minOf(sessionStart + sessionSize - 1, names.lastIndex)
}

class NamesViewModel(container: AppContainer) : ViewModel() {
    private val repository = container.namesRepository
    private val _uiState = MutableStateFlow(NamesUiState())
    val uiState: StateFlow<NamesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val names = repository.names()
            val namesSessionSize = container.settingsRepository.settings.first().namesSessionSize
            _uiState.update { it.copy(loading = false, names = names, sessionSize = namesSessionSize) }
        }
        viewModelScope.launch {
            repository.learnedIds.collect { learned ->
                _uiState.update { it.copy(learnedIds = learned) }
            }
        }
    }

    fun setMode(mode: NamesMode) {
        _uiState.update { it.copy(mode = mode, revealed = false, finished = false) }
    }

    fun openName(id: Int) {
        _uiState.update {
            it.copy(
                currentIndex = (id - 1).coerceIn(0, it.names.lastIndex),
                revealed = false,
                mode = NamesMode.STUDY,
                finished = false,
            )
        }
    }

    fun reveal() {
        _uiState.update { it.copy(revealed = true) }
    }

    fun advance(markLearned: Boolean) {
        val state = _uiState.value
        val current = state.currentName ?: return
        if (markLearned) {
            viewModelScope.launch { repository.setLearned(current.id, true) }
        }
        if (state.currentIndex >= state.sessionEnd) {
            _uiState.update { it.copy(finished = true) }
        } else {
            _uiState.update { it.copy(currentIndex = it.currentIndex + 1, revealed = false) }
        }
    }

    fun restart() {
        _uiState.update {
            it.copy(currentIndex = it.sessionStart, revealed = false, finished = false, mode = NamesMode.STUDY)
        }
    }
}
