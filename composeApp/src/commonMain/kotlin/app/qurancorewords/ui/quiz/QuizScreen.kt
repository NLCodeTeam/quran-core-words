package app.qurancorewords.ui.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qurancorewords.AppContainer
import app.qurancorewords.ui.components.ArabicText
import app.qurancorewords.ui.components.QcwButton

@Composable
fun QuizScreen(container: AppContainer) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { QuizViewModel(container) }
    val state by viewModel.uiState.collectAsState()
    val largeMode = container.isTv || container.isDesktopPlatform

    DisposableEffect(Unit) {
        onDispose { viewModel.stopAudio() }
    }
    LaunchedEffect(state.currentIndex, state.started, state.finished, state.topic) {
        if (state.started && !state.finished && state.topic == QuizTopic.LISTENING) {
            viewModel.playAudio()
        }
    }

    when {
        state.loading -> Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator()
        }
        !state.started -> QuizStartScreen(
            state = state,
            onStart = viewModel::startNewQuiz,
            onTopic = viewModel::setTopic,
            requestFocus = largeMode,
        )
        state.finished -> QuizResult(
            state = state,
            onFinish = viewModel::returnToStart,
            requestFocus = largeMode,
        )
        else -> QuizQuestionContent(
            state = state,
            largeMode = largeMode,
            onSelectAnswer = viewModel::selectAnswer,
            onSubmit = viewModel::submitAnswer,
            onAdvance = viewModel::advanceQuestion,
            onPlayAudio = viewModel::playAudio,
        )
    }
}

private val QuizTopic.description: String
    get() = when (this) {
        QuizTopic.WORDS -> "Перевод и арабское написание 500 основных слов"
        QuizTopic.NAMES -> "Значения и названия 99 имён Аллаха"
        QuizTopic.LISTENING -> "Узнайте слово на слух и выберите арабское написание"
    }

private enum class QuizOptionState {
    DEFAULT,
    SELECTED,
    CORRECT,
    WRONG_SELECTED,
    MUTED,
}

@Composable
private fun QuizStartScreen(
    state: QuizUiState,
    onStart: () -> Unit,
    onTopic: (QuizTopic) -> Unit,
    requestFocus: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Проверьте свои знания",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "20 вопросов • без таймера",
            modifier = Modifier.padding(top = 10.dp),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Выберите ответ, проверьте его сразу и разберите ошибки в конце.",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Тема опроса",
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        Column(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuizTopic.entries.forEach { topic ->
                TopicOption(
                    topic = topic,
                    selected = state.topic == topic,
                    onClick = { onTopic(topic) },
                )
            }
        }
        if (state.answers.isNotEmpty()) {
            val percent = if (state.answers.isEmpty()) {
                0
            } else {
                (state.score * 100f / state.answers.size).toInt()
            }
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Последний результат",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Правильно ${state.score} из ${state.answers.size}",
                            modifier = Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        QcwButton(
            onClick = onStart,
            requestFocus = requestFocus,
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        ) {
            Text("Начать опрос", fontSize = 20.sp)
        }
    }
}

@Composable
private fun TopicOption(
    topic: QuizTopic,
    selected: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = MaterialTheme.shapes.medium
    Surface(
        shape = shape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .then(
                if (focused) {
                    Modifier.border(3.dp, MaterialTheme.colorScheme.tertiary, shape)
                } else {
                    Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
                }
            )
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = null)
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(
                    text = topic.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                Text(
                    text = topic.description,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
private fun QuizQuestionContent(
    state: QuizUiState,
    largeMode: Boolean,
    onSelectAnswer: (String) -> Unit,
    onSubmit: () -> Unit,
    onAdvance: () -> Unit,
    onPlayAudio: () -> Unit,
) {
    val question = state.currentQuestion ?: return
    val feedback = state.feedback
    val scrollState = rememberScrollState()
    LaunchedEffect(state.currentIndex) {
        scrollState.scrollTo(0)
    }
    LaunchedEffect(feedback) {
        if (feedback != null) {
            withFrameNanos { }
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Вопрос ${state.currentIndex + 1} из ${state.questions.size}",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = "Верно: ${state.score}",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        LinearProgressIndicator(
            progress = {
                if (state.questions.isNotEmpty()) {
                    (state.currentIndex + 1).toFloat() / state.questions.size
                } else {
                    0f
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(6.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
        )
        Text(
            text = questionPrompt(question, state.topic),
            modifier = Modifier.padding(top = 18.dp),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (question.type) {
                    QuizQuestionType.ARABIC_TO_RUSSIAN -> ArabicText(
                        text = question.item.arabic,
                        fontSize = if (largeMode) 52.sp else 42.sp,
                        style = TextStyle(textAlign = TextAlign.Center),
                    )
                    QuizQuestionType.RUSSIAN_TO_ARABIC -> Text(
                        text = question.item.russian,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    QuizQuestionType.TRUE_FALSE -> {
                        ArabicText(
                            text = question.item.arabic,
                            fontSize = if (largeMode) 48.sp else 38.sp,
                            style = TextStyle(textAlign = TextAlign.Center),
                        )
                        Text(
                            text = question.displayedRussian,
                            modifier = Modifier.padding(top = 16.dp),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                    QuizQuestionType.AUDIO_TO_ARABIC -> {
                        QcwButton(
                            onClick = onPlayAudio,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Прослушать снова", fontSize = 18.sp)
                        }
                        if (state.audioError) {
                            Text(
                                text = "Не удалось воспроизвести аудио",
                                modifier = Modifier.padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }

        question.options.forEachIndexed { index, option ->
            QuizOptionButton(
                option = option,
                isArabic = question.type == QuizQuestionType.RUSSIAN_TO_ARABIC ||
                    question.type == QuizQuestionType.AUDIO_TO_ARABIC,
                selected = state.selectedAnswer == option,
                feedback = feedback,
                requestFocus = largeMode && index == 0,
                focusToken = state.currentIndex,
                onClick = { onSelectAnswer(option) },
            )
        }

        feedback?.let {
            FeedbackBanner(feedback = it)
        }

        val isLast = state.currentIndex == state.questions.lastIndex
        QcwButton(
            onClick = {
                if (feedback == null) {
                    onSubmit()
                } else {
                    onAdvance()
                }
            },
            enabled = feedback != null || state.selectedAnswer != null,
            requestFocus = largeMode && feedback != null,
            focusToken = state.currentIndex,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            Text(
                text = when {
                    feedback == null -> "Проверить ответ"
                    isLast -> "Показать результат"
                    else -> "Следующий вопрос"
                },
                fontSize = 18.sp,
            )
        }
    }
}

private fun questionPrompt(question: QuizQuestion, topic: QuizTopic): String =
    when (question.type) {
        QuizQuestionType.ARABIC_TO_RUSSIAN -> if (topic == QuizTopic.NAMES) {
            "Выберите значение имени"
        } else {
            "Выберите перевод"
        }
        QuizQuestionType.RUSSIAN_TO_ARABIC -> if (topic == QuizTopic.NAMES) {
            "Выберите имя Аллаха"
        } else {
            "Выберите арабское слово"
        }
        QuizQuestionType.TRUE_FALSE -> "Верна ли эта пара?"
        QuizQuestionType.AUDIO_TO_ARABIC -> "Выберите слово по аудио"
    }

@Composable
private fun QuizOptionButton(
    option: String,
    isArabic: Boolean,
    selected: Boolean,
    feedback: QuizAnswer?,
    requestFocus: Boolean,
    focusToken: Int,
    onClick: () -> Unit,
) {
    val isCorrectOption = feedback != null && option == feedback.correctAnswer
    val isWrongSelected = feedback != null && !feedback.isCorrect && option == feedback.answer
    val state = when {
        feedback == null && selected -> QuizOptionState.SELECTED
        feedback != null && isCorrectOption -> QuizOptionState.CORRECT
        feedback != null && isWrongSelected -> QuizOptionState.WRONG_SELECTED
        feedback != null -> QuizOptionState.MUTED
        else -> QuizOptionState.DEFAULT
    }
    val (containerColor, contentColor) = when (state) {
        QuizOptionState.SELECTED -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        QuizOptionState.CORRECT -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        QuizOptionState.WRONG_SELECTED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        QuizOptionState.MUTED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        QuizOptionState.DEFAULT -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon: ImageVector? = when (state) {
        QuizOptionState.SELECTED, QuizOptionState.CORRECT -> Icons.Filled.CheckCircle
        QuizOptionState.WRONG_SELECTED -> Icons.Filled.Cancel
        else -> null
    }
    QcwButton(
        onClick = onClick,
        enabled = feedback == null,
        requestFocus = requestFocus,
        focusToken = focusToken,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor,
        ),
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            val textModifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = if (icon == null) 8.dp else 28.dp)
            if (isArabic) {
                ArabicText(
                    text = option,
                    modifier = textModifier,
                    fontSize = 26.sp,
                    style = TextStyle(textAlign = TextAlign.Center),
                )
            } else {
                Text(
                    text = option,
                    modifier = textModifier,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
            icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.CenterStart).size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun FeedbackBanner(feedback: QuizAnswer) {
    val containerColor = if (feedback.isCorrect) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = if (feedback.isCorrect) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }
    val answerIsArabic = feedback.question.type == QuizQuestionType.RUSSIAN_TO_ARABIC ||
        feedback.question.type == QuizQuestionType.AUDIO_TO_ARABIC
    Surface(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (feedback.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                contentDescription = null,
                tint = contentColor,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (feedback.isCorrect) "Верно!" else "Неверно",
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor,
                    fontWeight = FontWeight.SemiBold,
                )
                if (!feedback.isCorrect) {
                    Row(
                        modifier = Modifier.padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Правильный ответ:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = contentColor,
                        )
                        if (answerIsArabic) {
                            ArabicText(
                                text = feedback.correctAnswer,
                                modifier = Modifier.padding(start = 8.dp),
                                fontSize = 24.sp,
                                color = contentColor,
                            )
                        } else {
                            Text(
                                text = " ${feedback.correctAnswer}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = contentColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizResult(
    state: QuizUiState,
    onFinish: () -> Unit,
    requestFocus: Boolean,
) {
    val total = state.answers.size
    val ratio = if (total == 0) 0f else state.score.toFloat() / total
    val percent = (ratio * 100).toInt()
    val message = when {
        percent >= 90 -> "Отличный результат!"
        percent >= 70 -> "Хорошо! Осталось немного закрепить."
        percent >= 50 -> "Неплохо. Повторите ошибки ниже."
        else -> "Есть над чем поработать. Разберите ошибки ниже."
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Опрос завершён", style = MaterialTheme.typography.headlineMedium)
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                )
                Text(
                    text = "Правильно: ${state.score} из $total",
                    modifier = Modifier.padding(top = 10.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = message,
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (state.mistakes.isNotEmpty()) {
            Text(
                text = "Ошибки: ${state.mistakes.size}",
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
                style = MaterialTheme.typography.titleMedium,
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(state.mistakes) { _, mistake ->
                    val questionNumber = state.answers.indexOf(mistake) + 1
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(
                                text = "Вопрос $questionNumber",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            ArabicText(
                                text = mistake.question.item.arabic,
                                modifier = Modifier.padding(top = 8.dp),
                                fontSize = 30.sp,
                            )
                            Text(
                                text = if (state.topic == QuizTopic.NAMES) {
                                    "Значение: ${mistake.question.item.russian}"
                                } else {
                                    "Перевод: ${mistake.question.item.russian}"
                                },
                                modifier = Modifier.padding(top = 4.dp),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                text = "Ваш ответ: ${mistake.answer}",
                                modifier = Modifier.padding(top = 8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = "Правильный ответ: ${mistake.correctAnswer}",
                                modifier = Modifier.padding(top = 4.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 16.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "Ошибок нет",
                        modifier = Modifier.padding(top = 10.dp),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        QcwButton(
            onClick = onFinish,
            requestFocus = requestFocus,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            Text("Вернуться к началу", fontSize = 18.sp)
        }
    }
}
