package app.qurancorewords.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.normalizeArabic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random
import quran_core_words.composeapp.generated.resources.Res

private const val QUESTION_COUNT = 20

enum class QuizTopic(val label: String) {
    WORDS("500 слов"),
    NAMES("99 имён"),
    LISTENING("Аудио → слово"),
}

enum class QuizQuestionType {
    ARABIC_TO_RUSSIAN,
    RUSSIAN_TO_ARABIC,
    TRUE_FALSE,
    AUDIO_TO_ARABIC,
}

data class QuizItem(
    val id: Int,
    val arabic: String,
    val russian: String,
)

data class QuizQuestion(
    val item: QuizItem,
    val type: QuizQuestionType,
    val options: List<String> = emptyList(),
    val displayedRussian: String = item.russian,
    val expectedBoolean: Boolean? = null,
)

data class QuizAnswer(
    val question: QuizQuestion,
    val answer: String,
    val correctAnswer: String,
    val isCorrect: Boolean,
)

data class QuizUiState(
    val loading: Boolean = true,
    val started: Boolean = false,
    val topic: QuizTopic = QuizTopic.WORDS,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: String? = null,
    val feedback: QuizAnswer? = null,
    val answers: List<QuizAnswer> = emptyList(),
    val finished: Boolean = false,
    val audioError: Boolean = false,
) {
    val currentQuestion: QuizQuestion? = questions.getOrNull(currentIndex)
    val score: Int = answers.count { it.isCorrect }
    val mistakes: List<QuizAnswer> = answers.filterNot { it.isCorrect }
}

class QuizViewModel(private val container: AppContainer) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()
    private var words: List<QuizItem> = emptyList()
    private var names: List<QuizItem> = emptyList()

    init {
        viewModelScope.launch {
            words = container.wordRepository.observeCatalog().first()
                .map { QuizItem(it.id, it.arabic, it.russian) }
            names = container.namesRepository.names()
                .map { QuizItem(it.id, it.arabic, it.meaning) }
            _uiState.update { it.copy(loading = false) }
        }
    }

    fun setTopic(topic: QuizTopic) {
        if (_uiState.value.started) return
        _uiState.update {
            it.copy(
                topic = topic,
                selectedAnswer = null,
                feedback = null,
                answers = if (it.topic == topic) it.answers else emptyList(),
            )
        }
    }

    fun selectAnswer(answer: String) {
        if (_uiState.value.feedback != null) return
        _uiState.update { it.copy(selectedAnswer = answer) }
    }

    fun submitAnswer() {
        val state = _uiState.value
        if (state.feedback != null) return
        val question = state.currentQuestion ?: return
        val answer = state.selectedAnswer?.takeIf { it.isNotBlank() } ?: return

        val correctAnswer = when (question.type) {
            QuizQuestionType.ARABIC_TO_RUSSIAN -> question.item.russian
            QuizQuestionType.RUSSIAN_TO_ARABIC -> question.item.arabic
            QuizQuestionType.TRUE_FALSE -> if (question.expectedBoolean == true) "Верно" else "Неверно"
            QuizQuestionType.AUDIO_TO_ARABIC -> question.item.arabic
        }
        val isCorrect = answer == correctAnswer
        val result = QuizAnswer(question, answer, correctAnswer, isCorrect)

        _uiState.update {
            it.copy(
                answers = it.answers + result,
                feedback = result,
            )
        }
    }

    fun advanceQuestion() {
        val state = _uiState.value
        if (state.feedback == null) return
        val isLast = state.currentIndex == state.questions.lastIndex
        _uiState.update {
            it.copy(
                currentIndex = if (isLast) it.currentIndex else it.currentIndex + 1,
                selectedAnswer = null,
                feedback = null,
                audioError = false,
                finished = isLast,
            )
        }
    }

    fun startNewQuiz() {
        val topic = _uiState.value.topic
        val items = items(topic)
        if (items.size < QUESTION_COUNT) return
        val random = Random.Default
        val questionTypes = if (topic == QuizTopic.LISTENING) {
            List(QUESTION_COUNT) { QuizQuestionType.AUDIO_TO_ARABIC }
        } else {
            buildList {
                repeat(8) { add(QuizQuestionType.ARABIC_TO_RUSSIAN) }
                repeat(8) { add(QuizQuestionType.RUSSIAN_TO_ARABIC) }
                repeat(4) { add(QuizQuestionType.TRUE_FALSE) }
            }.shuffled(random)
        }
        val selectedItems = items.shuffled(random).take(QUESTION_COUNT)
        val questions = selectedItems.zip(questionTypes) { item, type ->
            createQuestion(item, type, random, items)
        }
        _uiState.value = QuizUiState(
            loading = false,
            started = true,
            topic = topic,
            questions = questions,
        )
    }

    fun returnToStart() {
        _uiState.update {
            it.copy(
                started = false,
                questions = emptyList(),
                currentIndex = 0,
                selectedAnswer = null,
                feedback = null,
                finished = false,
            )
        }
    }

    fun playAudio() {
        val id = _uiState.value.currentQuestion?.item?.id ?: return
        viewModelScope.launch {
            try {
                val bytes = Res.readBytes("files/audio/word_${id.toString().padStart(3, '0')}.wav")
                container.audioPlayer.play(bytes) {
                    _uiState.update { it.copy(audioError = true) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(audioError = true) }
            }
        }
    }

    fun stopAudio() {
        container.audioPlayer.stop()
    }

    private fun items(topic: QuizTopic): List<QuizItem> = when (topic) {
        QuizTopic.WORDS, QuizTopic.LISTENING -> words
        QuizTopic.NAMES -> names
    }

    private fun createQuestion(
        item: QuizItem,
        type: QuizQuestionType,
        random: Random,
        items: List<QuizItem>,
    ): QuizQuestion = when (type) {
        QuizQuestionType.ARABIC_TO_RUSSIAN -> QuizQuestion(
            item = item,
            type = type,
            options = russianOptions(item, items, random),
        )
        QuizQuestionType.RUSSIAN_TO_ARABIC, QuizQuestionType.AUDIO_TO_ARABIC -> QuizQuestion(
            item = item,
            type = type,
            options = arabicOptions(item, items, random),
        )
        QuizQuestionType.TRUE_FALSE -> {
            val expected = random.nextBoolean()
            QuizQuestion(
                item = item,
                type = type,
                options = listOf("Верно", "Неверно"),
                displayedRussian = if (expected) {
                    item.russian
                } else {
                    russianOptions(item, items, random).first { it != item.russian }
                },
                expectedBoolean = expected,
            )
        }
    }

    private fun russianOptions(
        item: QuizItem,
        items: List<QuizItem>,
        random: Random,
    ): List<String> {
        val distractors = items.asSequence()
            .filter { it.id != item.id && it.russian != item.russian }
            .map { it.russian }
            .distinct()
            .toList()
            .shuffled(random)
            .take(3)
        return (distractors + item.russian).shuffled(random)
    }

    private fun arabicOptions(
        item: QuizItem,
        items: List<QuizItem>,
        random: Random,
    ): List<String> {
        val answer = normalizeArabic(item.arabic)
        val distractors = items.asSequence()
            .filter { it.id != item.id && normalizeArabic(it.arabic) != answer }
            .distinctBy { normalizeArabic(it.arabic) }
            .map { it.arabic }
            .toList()
            .shuffled(random)
            .take(3)
        return (distractors + item.arabic).shuffled(random)
    }
}
