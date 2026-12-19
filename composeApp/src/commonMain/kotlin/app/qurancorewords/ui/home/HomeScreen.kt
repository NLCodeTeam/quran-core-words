package app.qurancorewords.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qurancorewords.AppContainer
import app.qurancorewords.ui.components.QcwButton
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    container: AppContainer,
    onStartStudy: () -> Unit,
    onStartQuiz: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenCardProgress: () -> Unit,
) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { HomeViewModel(container) }
    val state by viewModel.uiState.collectAsState()
    val progress = if (state.setSize > 0) state.setStarted.toFloat() / state.setSize else 0f
    val percent = (progress * 100).roundToInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Quran Core Words",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Изучайте Коран по небольшим наборам",
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Текущий набор", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "Набор ${state.setNumber}",
                    modifier = Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Слова ${state.setRange}",
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(10.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                )
                Text(
                    text = "Начато ${state.setStarted} из ${state.setSize} слов",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.hasCards) {
                QcwButton(
                    onClick = onStartStudy,
                    requestFocus = container.isTv || container.isDesktopPlatform,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = if (state.setStarted == 0) "Начать" else "Далее",
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
            QcwButton(
                onClick = onStartQuiz,
                modifier = Modifier.weight(1f),
            ) {
                Text("Опрос", fontSize = 20.sp, textAlign = TextAlign.Center)
            }
        }
        Text(
            text = "Новые: ${state.setNew} • Изучаемые: ${state.setLearning} • Выучено: ${state.setLearned}",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "К повторению: ${state.dueCount} • Сегодня: ${state.newIntroducedToday}/${state.dailyNewLimit} • Всего начато: ${state.started}/${state.total}",
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (state.allSetsCompleted) {
            Text(
                text = "Все наборы завершены",
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        QcwButton(
            onClick = onOpenStatistics,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        ) {
            Text("Статистика и серия", fontSize = 18.sp)
        }
        QcwButton(
            onClick = onOpenCardProgress,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        ) {
            Text("Карточки и прогресс", fontSize = 18.sp)
        }
    }
}
