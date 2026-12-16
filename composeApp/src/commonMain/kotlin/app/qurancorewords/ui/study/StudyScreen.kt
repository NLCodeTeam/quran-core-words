package app.qurancorewords.ui.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.Direction
import app.qurancorewords.domain.Grade
import app.qurancorewords.ui.components.ArabicText
import app.qurancorewords.ui.components.QcwButton

@Composable
fun StudyScreen(
    container: AppContainer,
    onBackHome: () -> Unit,
) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { StudyViewModel(container) }
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.start() }
    DisposableEffect(Unit) {
        onDispose { viewModel.stopAudio() }
    }

    val arabicSize = if (container.isTv || container.isDesktopPlatform) 52.sp else 40.sp
    val largeMode = container.isTv || container.isDesktopPlatform

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (!state.finished && state.started) {
            Text(
                text = "${state.currentIndex + 1} / ${state.total}",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (state.finished) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "Сессия завершена",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Оценено карточек: ${state.graded}",
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
                QcwButton(
                    onClick = onBackHome,
                    requestFocus = largeMode,
                    modifier = Modifier.padding(top = 32.dp),
                ) {
                    Text("На главную", fontSize = 18.sp)
                }
            }
        } else if (!state.started || state.currentWord == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Загрузка…", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            val word = state.currentWord!!
            val showArabicFirst = state.direction == Direction.ARABIC_TO_RUSSIAN
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 24.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (showArabicFirst) {
                        ArabicText(word.arabic, fontSize = arabicSize)
                        if (state.revealed) {
                            Text(
                                text = word.russian,
                                modifier = Modifier.padding(top = 24.dp),
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                    } else {
                        Text(
                            text = word.russian,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        if (state.revealed) {
                            ArabicText(
                                word.arabic,
                                fontSize = arabicSize,
                                modifier = Modifier.padding(top = 24.dp),
                            )
                        }
                    }
                }
            }

            if (!state.revealed) {
                QcwButton(
                    onClick = { viewModel.reveal() },
                    requestFocus = largeMode,
                    focusToken = state.currentIndex,
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                ) {
                    Text("Показать ответ", fontSize = 18.sp)
                }
            } else {
                if (state.audioError) {
                    Text(
                        text = "Не удалось воспроизвести аудио",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                QcwButton(
                    onClick = { viewModel.playAudio() },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                ) {
                    Text("Прослушать", fontSize = 18.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GradeButton("Снова", Grade.AGAIN, viewModel, Modifier.weight(1f))
                    GradeButton("Трудно", Grade.HARD, viewModel, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GradeButton("Хорошо", Grade.GOOD, viewModel, Modifier.weight(1f), requestFocus = largeMode, focusToken = state.currentIndex)
                    GradeButton("Легко", Grade.EASY, viewModel, Modifier.weight(1f))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QcwButton(
                    onClick = viewModel::previousWord,
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Назад", fontSize = 18.sp)
                }
                QcwButton(
                    onClick = viewModel::nextWord,
                    enabled = state.currentIndex < state.total - 1,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Вперёд", fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun GradeButton(
    label: String,
    grade: Grade,
    viewModel: StudyViewModel,
    modifier: Modifier,
    requestFocus: Boolean = false,
    focusToken: Int = 0,
) {
    QcwButton(
        onClick = { viewModel.grade(grade) },
        requestFocus = requestFocus,
        focusToken = focusToken,
        modifier = modifier,
    ) {
        Text(label, fontSize = 14.sp, maxLines = 1)
    }
}
