package app.qurancorewords.ui.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.Direction
import app.qurancorewords.domain.Grade
import app.qurancorewords.domain.WordEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import quran_core_words.composeapp.generated.resources.Res

data class StudyUiState(
    val started: Boolean = false,
    val finished: Boolean = false,
    val total: Int = 0,
    val graded: Int = 0,
    val currentIndex: Int = 0,
    val currentWord: WordEntry? = null,
    val revealed: Boolean = false,
    val direction: Direction = Direction.ARABIC_TO_RUSSIAN,
    val audioError: Boolean = false,
)

class StudyViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow(StudyUiState())
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    private val history = mutableListOf<Int>()
    private val requeuedAfterAgain = mutableSetOf<Int>()
    private var direction = Direction.ARABIC_TO_RUSSIAN
    private var started = false
    private var gradingInProgress = false

    fun start() {
        if (started) return
        started = true
        viewModelScope.launch {
            val settings = container.settingsRepository.settings.first()
            direction = settings.direction
            val due = container.wordRepository.dueCards(settings.sessionSize)
            val stat = container.wordRepository.todayStat()
            val remainingNew = (settings.dailyNewLimit - stat.newIntroduced).coerceAtLeast(0)
            val freeSlots = settings.sessionSize - due.size
            val fresh = if (freeSlots > 0 && remainingNew > 0) {
                container.wordRepository.newCards(minOf(freeSlots, remainingNew))
            } else {
                emptyList()
            }
            history += due.map { it.id } + fresh.map { it.id }
            if (history.isEmpty()) {
                _uiState.update { it.copy(started = true, finished = true, direction = direction) }
                return@launch
            }
            _uiState.update { it.copy(started = true, total = history.size, direction = direction) }
            loadCurrent()
        }
    }

    private suspend fun loadCurrent() {
        val state = _uiState.value
        val id = history[state.currentIndex]
        val word = container.wordRepository.wordEntry(id)
        container.audioPlayer.stop()
        _uiState.update {
            it.copy(currentWord = word, revealed = false, audioError = false)
        }
    }

    fun reveal() {
        _uiState.update { it.copy(revealed = true) }
    }

    fun playAudio() {
        val id = _uiState.value.currentWord?.id ?: return
        viewModelScope.launch {
            try {
                val bytes = Res.readBytes("files/audio/word_${id.toString().padStart(3, '0')}.wav")
                container.audioPlayer.play(bytes) {
                    _uiState.update { it.copy(audioError = true) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(audioError = true) }
            }
        }
    }

    fun previousWord() {
        val state = _uiState.value
        if (gradingInProgress || state.currentIndex <= 0) return
        viewModelScope.launch {
            _uiState.update { it.copy(currentIndex = it.currentIndex - 1) }
            loadCurrent()
        }
    }

    fun nextWord() {
        val state = _uiState.value
        if (gradingInProgress || state.currentIndex >= history.lastIndex) return
        viewModelScope.launch {
            _uiState.update { it.copy(currentIndex = it.currentIndex + 1) }
            loadCurrent()
        }
    }

    fun grade(grade: Grade) {
        if (gradingInProgress) return
        gradingInProgress = true
        viewModelScope.launch {
            val state = _uiState.value
            val word = state.currentWord
            if (word != null) {
                container.wordRepository.applyGrade(word.id, grade)
                if (grade == Grade.AGAIN && !requeuedAfterAgain.contains(word.id)) {
                    requeuedAfterAgain.add(word.id)
                    history.add(word.id)
                    _uiState.update { it.copy(total = history.size) }
                }
            }
            if (state.currentIndex >= history.lastIndex) {
                container.audioPlayer.stop()
                _uiState.update {
                    it.copy(finished = true, graded = it.graded + 1, currentWord = null)
                }
            } else {
                _uiState.update { it.copy(graded = it.graded + 1, currentIndex = it.currentIndex + 1) }
                loadCurrent()
            }
            gradingInProgress = false
        }
    }

    fun stopAudio() {
        container.audioPlayer.stop()
    }
}
