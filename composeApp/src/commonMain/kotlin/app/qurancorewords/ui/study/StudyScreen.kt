package app.qurancorewords.ui.study

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.Direction
import app.qurancorewords.domain.Grade
import app.qurancorewords.ui.components.ArabicText
import app.qurancorewords.ui.components.QcwButton
import app.qurancorewords.ui.components.QcwIconButton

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

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            state.finished -> StudyFinishedState(
                graded = state.graded,
                largeMode = largeMode,
                onBackHome = onBackHome,
            )
            !state.started || state.currentWord == null -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CircularProgressIndicator()
                Text("Загрузка…", style = MaterialTheme.typography.titleMedium)
            }
            else -> {
                val word = state.currentWord!!
                val showArabicFirst = state.direction == Direction.ARABIC_TO_RUSSIAN
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        QcwIconButton(
                            onClick = viewModel::previousWord,
                            enabled = state.currentIndex > 0,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Предыдущее слово",
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Карточка ${state.currentIndex + 1} из ${state.total}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            LinearProgressIndicator(
                                progress = {
                                    if (state.total > 0) {
                                        (state.currentIndex + 1).toFloat() / state.total
                                    } else {
                                        0f
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .height(6.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round,
                            )
                        }
                        QcwIconButton(
                            onClick = viewModel::nextWord,
                            enabled = state.currentIndex < state.total - 1,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Следующее слово",
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(top = 16.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            if (showArabicFirst) {
                                ArabicText(
                                    text = word.arabic,
                                    fontSize = arabicSize,
                                    style = TextStyle(textAlign = TextAlign.Center),
                                )
                                if (state.revealed) {
                                    Text(
                                        text = "Перевод",
                                        modifier = Modifier.padding(top = 24.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = word.russian,
                                        modifier = Modifier.padding(top = 4.dp),
                                        style = MaterialTheme.typography.titleLarge,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            } else {
                                Text(
                                    text = word.russian,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                )
                                if (state.revealed) {
                                    Text(
                                        text = "Арабский",
                                        modifier = Modifier.padding(top = 24.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    ArabicText(
                                        text = word.arabic,
                                        fontSize = arabicSize,
                                        modifier = Modifier.padding(top = 4.dp),
                                        style = TextStyle(textAlign = TextAlign.Center),
                                    )
                                }
                            }
                        }
                    }

                    if (!state.revealed) {
                        Text(
                            text = "Вспомните значение, затем откройте ответ",
                            modifier = Modifier.padding(top = 14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        QcwButton(
                            onClick = { viewModel.reveal() },
                            requestFocus = largeMode,
                            focusToken = state.currentIndex,
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        ) {
                            Text("Показать ответ", fontSize = 18.sp)
                        }
                    } else {
                        if (state.audioError) {
                            Text(
                                text = "Не удалось воспроизвести аудио",
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 8.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                        QcwButton(
                            onClick = { viewModel.playAudio() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Прослушать", fontSize = 18.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GradeButton(
                                label = "Снова",
                                hint = state.gradeHints[Grade.AGAIN].orEmpty(),
                                grade = Grade.AGAIN,
                                viewModel = viewModel,
                                modifier = Modifier.weight(1f),
                            )
                            GradeButton(
                                label = "Трудно",
                                hint = state.gradeHints[Grade.HARD].orEmpty(),
                                grade = Grade.HARD,
                                viewModel = viewModel,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            GradeButton(
                                label = "Хорошо",
                                hint = state.gradeHints[Grade.GOOD].orEmpty(),
                                grade = Grade.GOOD,
                                viewModel = viewModel,
                                modifier = Modifier.weight(1f),
                                requestFocus = largeMode,
                                focusToken = state.currentIndex,
                            )
                            GradeButton(
                                label = "Легко",
                                hint = state.gradeHints[Grade.EASY].orEmpty(),
                                grade = Grade.EASY,
                                viewModel = viewModel,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyFinishedState(
    graded: Int,
    largeMode: Boolean,
    onBackHome: () -> Unit,
) {
    val nothingDue = graded == 0
    Card(
        modifier = Modifier
            .padding(24.dp)
            .widthIn(max = 520.dp)
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.padding(16.dp).size(40.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Text(
                text = if (nothingDue) "На сегодня всё" else "Сессия завершена",
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (nothingDue) {
                    "Карточек к повторению пока нет. Загляните в словарь или вернитесь позже."
                } else {
                    "Оценено карточек: $graded"
                },
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (nothingDue) {
                Text(
                    text = "Оценено карточек: 0",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            QcwButton(
                onClick = onBackHome,
                requestFocus = largeMode,
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            ) {
                Text("На главную", fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun GradeButton(
    label: String,
    hint: String,
    grade: Grade,
    viewModel: StudyViewModel,
    modifier: Modifier,
    requestFocus: Boolean = false,
    focusToken: Int = 0,
) {
    val colors = when (grade) {
        Grade.AGAIN -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer,
        )
        Grade.HARD -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Grade.GOOD -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        )
        Grade.EASY -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
    QcwButton(
        onClick = { viewModel.grade(grade) },
        requestFocus = requestFocus,
        focusToken = focusToken,
        colors = colors,
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            if (hint.isNotEmpty()) {
                Text(
                    text = hint,
                    fontSize = 12.sp,
                    maxLines = 1,
                )
            }
        }
    }
}
