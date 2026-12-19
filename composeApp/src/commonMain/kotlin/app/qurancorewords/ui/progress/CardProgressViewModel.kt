package app.qurancorewords.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.WordStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class ProgressGroup(val label: String) {
    WORDS("500 слов"),
    NAMES("99 имён"),
}

data class CardProgressItem(
    val id: Int,
    val arabic: String,
    val meaning: String,
    val status: WordStatus,
    val repetitions: Int? = null,
    val intervalDays: Int? = null,
    val easiness: Int? = null,
    val dueAt: Long? = null,
)

data class SessionCardItem(
    val index: Int,
    val words: List<CardProgressItem>,
) {
    val learned: Int = words.count { it.status == WordStatus.LEARNED }
    val learning: Int = words.count { it.status == WordStatus.LEARNING }
    val fresh: Int = words.count { it.status == WordStatus.NEW }
    val progress: Float = if (words.isEmpty()) 0f else learned.toFloat() / words.size
}

data class CardProgressUiState(
    val group: ProgressGroup = ProgressGroup.WORDS,
    val sessionSize: Int = 20,
    val cards: List<SessionCardItem> = emptyList(),
)

class CardProgressViewModel(private val container: AppContainer) : ViewModel() {
    private val group = MutableStateFlow(ProgressGroup.WORDS)

    val uiState: StateFlow<CardProgressUiState> = combine(
        container.wordRepository.observeCatalog(),
        container.namesRepository.learnedIds,
        container.settingsRepository.settings,
        group,
    ) { words, learnedNames, settings, selectedGroup ->
        val wordsWithProgress = when (selectedGroup) {
            ProgressGroup.WORDS -> words.map { word ->
                CardProgressItem(
                    id = word.id,
                    arabic = word.arabic,
                    meaning = word.russian,
                    status = word.status,
                    repetitions = word.progress?.repetitions,
                    intervalDays = word.progress?.intervalDays,
                    easiness = word.progress?.easiness,
                    dueAt = word.progress?.dueAt,
                )
            }
            ProgressGroup.NAMES -> container.namesRepository.names().map { name ->
                CardProgressItem(
                    id = name.id,
                    arabic = name.arabic,
                    meaning = name.meaning,
                    status = if (name.id in learnedNames) WordStatus.LEARNED else WordStatus.NEW,
                )
            }
        }
        val selectedSize = when (selectedGroup) {
            ProgressGroup.WORDS -> settings.sessionSize
            ProgressGroup.NAMES -> settings.namesSessionSize
        }
        CardProgressUiState(
            group = selectedGroup,
            sessionSize = selectedSize,
            cards = wordsWithProgress.chunked(selectedSize).mapIndexed { index, chunk ->
                SessionCardItem(index = index, words = chunk)
            },
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CardProgressUiState(),
    )

    fun setGroup(value: ProgressGroup) {
        group.value = value
    }
}
