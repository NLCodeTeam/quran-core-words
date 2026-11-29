package app.qurancorewords.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.WordEntry
import app.qurancorewords.domain.WordStatus
import app.qurancorewords.domain.normalizeArabic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CatalogFilter(val label: String) {
    ALL("Все"),
    NEW("Новые"),
    LEARNING("Изучаемые"),
    LEARNED("Изученные"),
}

data class CatalogUiState(
    val query: String = "",
    val filter: CatalogFilter = CatalogFilter.ALL,
    val words: List<WordEntry> = emptyList(),
)

class CatalogViewModel(private val container: AppContainer) : ViewModel() {

    var listIndex: Int = 0
    var listOffset: Int = 0

    private val _query = MutableStateFlow("")
    private val _filter = MutableStateFlow(CatalogFilter.ALL)

    val uiState: StateFlow<CatalogUiState> = combine(
        container.wordRepository.observeCatalog(),
        _query,
        _filter,
    ) { catalog, query, filter ->
        val filteredByStatus = when (filter) {
            CatalogFilter.ALL -> catalog
            CatalogFilter.NEW -> catalog.filter { it.status == WordStatus.NEW }
            CatalogFilter.LEARNING -> catalog.filter { it.status == WordStatus.LEARNING }
            CatalogFilter.LEARNED -> catalog.filter { it.status == WordStatus.LEARNED }
        }
        val q = query.trim()
        val words = if (q.isEmpty()) {
            filteredByStatus
        } else {
            val number = q.toIntOrNull()
            val arabicForm = normalizeArabic(q)
            filteredByStatus.filter { w ->
                (number != null && w.id == number) ||
                    w.russian.contains(q, ignoreCase = true) ||
                    normalizeArabic(w.arabic).contains(arabicForm)
            }
        }
        CatalogUiState(query = query, filter = filter, words = words)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CatalogUiState())

    fun setQuery(value: String) {
        _query.value = value
    }

    fun setFilter(value: CatalogFilter) {
        _filter.value = value
    }
}

class WordDetailViewModel(private val container: AppContainer) : ViewModel() {

    private val _entry = MutableStateFlow<WordEntry?>(null)
    val entry: StateFlow<WordEntry?> = _entry.asStateFlow()

    private val _audioError = MutableStateFlow(false)
    val audioError: StateFlow<Boolean> = _audioError.asStateFlow()

    fun load(id: Int) {
        viewModelScope.launch {
            container.audioPlayer.stop()
            _audioError.value = false
            _entry.value = container.wordRepository.wordEntry(id)
        }
    }

    fun playAudio(id: Int) {
        viewModelScope.launch {
            try {
                val bytes = quran_core_words.composeapp.generated.resources.Res
                    .readBytes("files/audio/word_${id.toString().padStart(3, '0')}.wav")
                container.audioPlayer.play(bytes) { _audioError.value = true }
            } catch (e: Exception) {
                _audioError.value = true
            }
        }
    }

    fun stopAudio() {
        container.audioPlayer.stop()
    }
}
