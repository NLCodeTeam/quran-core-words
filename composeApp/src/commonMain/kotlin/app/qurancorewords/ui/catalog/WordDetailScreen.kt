package app.qurancorewords.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.WordEntry
import app.qurancorewords.domain.WordStatus
import app.qurancorewords.ui.components.ArabicText
import app.qurancorewords.ui.components.QcwButton
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(kotlin.time.ExperimentalTime::class)
@Composable
fun WordDetailScreen(
    container: AppContainer,
    wordId: Int,
    onOpenReferences: (Int) -> Unit,
    onOpenWord: (Int) -> Unit,
) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { WordDetailViewModel(container) }
    val entry by viewModel.entry.collectAsState()
    val audioError by viewModel.audioError.collectAsState()

    LaunchedEffect(wordId) { viewModel.load(wordId) }
    DisposableEffect(Unit) {
        onDispose { viewModel.stopAudio() }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val word = entry
        if (word == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Загрузка…", style = MaterialTheme.typography.titleMedium)
            }
            return@Column
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "№${word.id} из 500",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ArabicText(
                text = word.arabic,
                fontSize = if (container.isTv || container.isDesktopPlatform) 52.sp else 40.sp,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                text = word.russian,
                modifier = Modifier.padding(top = 20.dp),
                style = MaterialTheme.typography.titleLarge,
            )

            if (audioError) {
                Text(
                    text = "Не удалось воспроизвести аудио",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            QcwButton(
                onClick = { viewModel.playAudio(word.id) },
                requestFocus = container.isTv || container.isDesktopPlatform,
                modifier = Modifier.padding(top = 16.dp),
            ) {
                Text("Прослушать", fontSize = 18.sp)
            }
            QcwButton(
                onClick = { onOpenReferences(word.id) },
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Text("Аяты со словом", fontSize = 17.sp)
            }

            Text(
                text = "Статус: " + when (word.status) {
                    WordStatus.NEW -> "Новое"
                    WordStatus.LEARNING -> "Изучаемое"
                    WordStatus.LEARNED -> "Изучено"
                },
                modifier = Modifier.padding(top = 20.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
            word.progress?.let { p ->
                Text(
                    text = "Интервал: ${p.intervalDays} дн.",
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
                val due = kotlin.time.Instant.fromEpochMilliseconds(p.dueAt)
                    .toLocalDateTime(TimeZone.currentSystemDefault())
                Text(
                    text = "Следующее повторение: ${due.date} ${due.hour.toString().padStart(2, '0')}:${due.minute.toString().padStart(2, '0')}",
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            QcwButton(
                onClick = { onOpenWord(word.id - 1) },
                enabled = word.id > 1,
                modifier = Modifier.weight(1f).semantics { contentDescription = "Предыдущее слово" },
            ) {
                Text("Назад", fontSize = 18.sp, maxLines = 1)
            }
            QcwButton(
                onClick = { onOpenWord(word.id + 1) },
                enabled = word.id < 500,
                modifier = Modifier.weight(1f).semantics { contentDescription = "Следующее слово" },
            ) {
                Text("Вперёд", fontSize = 18.sp, maxLines = 1)
            }
        }
    }
}
