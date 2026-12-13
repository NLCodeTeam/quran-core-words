package app.qurancorewords.ui.statistics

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.DayLoad
import app.qurancorewords.domain.LearningStatistics

@Composable
fun StatisticsScreen(container: AppContainer) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { StatisticsViewModel(container) }
    val state by viewModel.uiState.collectAsState()
    val statistics = state.statistics

    when {
        state.loading -> Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) { CircularProgressIndicator() }
        statistics != null -> Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard("Текущая серия", "${statistics.currentStreak} дн.", Modifier.weight(1f))
                SummaryCard("Лучшая серия", "${statistics.bestStreak} дн.", Modifier.weight(1f))
            }
            SummaryCard(
                title = "Всего повторений",
                value = statistics.totalReviews.toString(),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
            LoadSection("Активность за 7 дней", statistics.activity)
            LoadSection("Прогноз повторений", statistics.forecast)
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                value,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun LoadSection(title: String, days: List<DayLoad>) {
    Text(
        title,
        modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
        style = MaterialTheme.typography.titleLarge,
    )
    val maximum = days.maxOf { it.count }.coerceAtLeast(1)
    days.forEach { day ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(day.date.toString().substring(5), modifier = Modifier.weight(1f))
            LinearProgressIndicator(
                progress = { day.count.toFloat() / maximum },
                modifier = Modifier.weight(3f).padding(horizontal = 12.dp).height(8.dp),
            )
            Text(day.count.toString(), modifier = Modifier.weight(1f))
        }
    }
}
