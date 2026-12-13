package app.qurancorewords.ui.quiz

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
            onPlayAudio = viewModel::playAudio,
        )
    }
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
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (state.answers.isEmpty()) Arrangement.Center else Arrangement.Top,
    ) {
        Text(
            text = "Проверьте свои знания",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "20 вопросов • без таймера",
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Выбор перевода, арабского слова и проверка пар. В конце вы увидите все ошибки.",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Тема опроса",
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        Row(
            modifier = Modifier.padding(top = 8.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            QuizTopic.entries.forEach { topic ->
                FilterChip(
                    selected = state.topic == topic,
                    onClick = { onTopic(topic) },
                    label = { Text(topic.label) },
                )
            }
        }
        if (state.answers.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Последний результат", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${state.score} из ${state.answers.size}",
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        QcwButton(
            onClick = onStart,
            requestFocus = requestFocus,
            modifier = Modifier.fillMaxWidth().padding(top = 28.dp),
        ) {
            Text("Начать опрос", fontSize = 20.sp)
        }
    }
}

@Composable
private fun QuizQuestionContent(
    state: QuizUiState,
    largeMode: Boolean,
    onSelectAnswer: (String) -> Unit,
    onSubmit: () -> Unit,
    onPlayAudio: () -> Unit,
) {
    val question = state.currentQuestion ?: return
    val scrollState = rememberScrollState()
    LaunchedEffect(state.currentIndex) {
        scrollState.scrollTo(0)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Вопрос ${state.currentIndex + 1} из ${state.questions.size}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = when (question.type) {
                QuizQuestionType.ARABIC_TO_RUSSIAN -> if (state.topic == QuizTopic.NAMES) {
                    "Выберите значение имени"
                } else {
                    "Выберите перевод"
                }
                QuizQuestionType.RUSSIAN_TO_ARABIC -> if (state.topic == QuizTopic.NAMES) {
                    "Выберите имя Аллаха"
                } else {
                    "Выберите арабское слово"
                }
                QuizQuestionType.TRUE_FALSE -> "Верна ли эта пара?"
                QuizQuestionType.AUDIO_TO_ARABIC -> "Выберите слово по аудио"
            },
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (question.type) {
                    QuizQuestionType.ARABIC_TO_RUSSIAN -> ArabicText(
                        text = question.item.arabic,
                        fontSize = if (largeMode) 52.sp else 42.sp,
                    )
                    QuizQuestionType.RUSSIAN_TO_ARABIC -> Text(
                        text = question.item.russian,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    QuizQuestionType.TRUE_FALSE -> {
                        ArabicText(
                            text = question.item.arabic,
                            fontSize = if (largeMode) 48.sp else 38.sp,
                        )
                        Text(
                            text = question.displayedRussian,
                            modifier = Modifier.padding(top = 16.dp),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                    QuizQuestionType.AUDIO_TO_ARABIC -> {
                        QcwButton(onClick = onPlayAudio) {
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

        question.options.forEach { option ->
            val selected = state.selectedAnswer == option
            QcwButton(
                onClick = { onSelectAnswer(option) },
                requestFocus = largeMode && option == question.options.first(),
                focusToken = state.currentIndex,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            ) {
                if (question.type == QuizQuestionType.RUSSIAN_TO_ARABIC || question.type == QuizQuestionType.AUDIO_TO_ARABIC) {
                    ArabicText(option, fontSize = 28.sp)
                } else {
                    Text(option, fontSize = 17.sp, textAlign = TextAlign.Center)
                }
            }
        }

        QcwButton(
            onClick = onSubmit,
            enabled = state.selectedAnswer != null,
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
        ) {
            Text(
                text = if (state.currentIndex == state.questions.lastIndex) "Завершить" else "Далее",
                fontSize = 18.sp,
            )
        }
    }
}

@Composable
private fun QuizResult(
    state: QuizUiState,
    onFinish: () -> Unit,
    requestFocus: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Опрос завершён", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Правильно: ${state.score} из ${state.answers.size}",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = if (state.mistakes.isEmpty()) "Ошибок нет" else "Ошибки: ${state.mistakes.size}",
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        if (state.mistakes.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                itemsIndexed(state.mistakes) { _, mistake ->
                    val questionNumber = state.answers.indexOf(mistake) + 1
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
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
                                    "Правильный перевод: ${mistake.question.item.russian}"
                                },
                                modifier = Modifier.padding(top = 4.dp),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                text = "Ваш ответ: ${mistake.answer}",
                                modifier = Modifier.padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                text = "Правильный ответ: ${mistake.correctAnswer}",
                                modifier = Modifier.padding(top = 4.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
        QcwButton(
            onClick = onFinish,
            requestFocus = requestFocus,
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
        ) {
            Text("Вернуться к началу", fontSize = 18.sp)
        }
    }
}
