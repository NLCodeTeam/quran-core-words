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
    val progress = if (state.total > 0) state.learned.toFloat() / state.total else 0f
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
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Прогресс обучения", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "Изучено ${state.learned} из ${state.total}",
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(10.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    HomeStat("Новые", state.newCount, Modifier.weight(1f))
                    HomeStat("Изучаемые", state.learning, Modifier.weight(1f))
                    HomeStat("Повторение", state.dueCount, Modifier.weight(1f))
                }
                Text(
                    text = "Сегодня новых слов: ${state.newIntroducedToday} из ${state.dailyNewLimit}",
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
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
                    Text("Обучение", fontSize = 18.sp, textAlign = TextAlign.Center, maxLines = 1)
                }
            }
            QcwButton(
                onClick = onStartQuiz,
                modifier = Modifier.weight(1f),
            ) {
                Text("Опрос", fontSize = 20.sp, textAlign = TextAlign.Center)
            }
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

@Composable
private fun HomeStat(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}
