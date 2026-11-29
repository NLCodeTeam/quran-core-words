package app.qurancorewords.ui.names

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import app.qurancorewords.domain.NameOfAllah
import app.qurancorewords.ui.components.ArabicText
import app.qurancorewords.ui.components.QcwButton

@Composable
fun NamesScreen(container: AppContainer) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { NamesViewModel(container) }
    val state by viewModel.uiState.collectAsState()

    if (state.loading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(
                selected = state.mode == NamesMode.STUDY,
                onClick = { viewModel.setMode(NamesMode.STUDY) },
                label = { Text("Карточки") },
            )
            FilterChip(
                selected = state.mode == NamesMode.CATALOG,
                onClick = { viewModel.setMode(NamesMode.CATALOG) },
                label = { Text("Все имена") },
            )
        }
        Text(
            text = "Выучено ${state.learnedIds.size} из ${state.names.size}",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        LinearProgressIndicator(
            progress = { state.learnedIds.size.toFloat() / state.names.size },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(8.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
        )

        when {
            state.mode == NamesMode.CATALOG -> NamesCatalog(
                names = state.names,
                learnedIds = state.learnedIds,
                onOpenName = viewModel::openName,
            )
            state.finished -> NamesFinished(
                onRestart = viewModel::restart,
                onCatalog = { viewModel.setMode(NamesMode.CATALOG) },
            )
            else -> NameStudy(
                state = state,
                onReveal = viewModel::reveal,
                onAdvance = viewModel::advance,
            )
        }
    }
}

@Composable
private fun NameStudy(
    state: NamesUiState,
    onReveal: () -> Unit,
    onAdvance: (Boolean) -> Unit,
) {
    val name = state.currentName ?: return
    val scrollState = rememberScrollState()
    LaunchedEffect(name.id) { scrollState.scrollTo(0) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Имя ${name.id} из ${state.names.size}",
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ArabicText(text = name.arabic, fontSize = 48.sp)
                Text(
                    text = name.russianName,
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (state.revealed) {
                    Text(
                        text = name.meaning,
                        modifier = Modifier.padding(top = 20.dp),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        if (!state.revealed) {
            QcwButton(
                onClick = onReveal,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
            ) {
                Text("Показать значение", fontSize = 18.sp)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QcwButton(
                    onClick = { onAdvance(false) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Ещё раз", fontSize = 18.sp)
                }
                QcwButton(
                    onClick = { onAdvance(true) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = if (name.id in state.learnedIds) "Далее" else "Выучил",
                        fontSize = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun NamesCatalog(
    names: List<NameOfAllah>,
    learnedIds: Set<Int>,
    onOpenName: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(names, key = { it.id }) { name ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpenName(name.id) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${name.id}.",
                            modifier = Modifier.padding(end = 12.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        ArabicText(text = name.arabic, fontSize = 28.sp)
                        Text(
                            text = name.russianName,
                            modifier = Modifier.weight(1f).padding(start = 16.dp),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        text = name.meaning,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                    )
                    if (name.id in learnedIds) {
                        Text(
                            text = "Выучено",
                            modifier = Modifier.padding(top = 4.dp),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NamesFinished(onRestart: () -> Unit, onCatalog: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Все 99 имён просмотрены", style = MaterialTheme.typography.headlineSmall)
        QcwButton(
            onClick = onCatalog,
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        ) {
            Text("Открыть список", fontSize = 18.sp)
        }
        QcwButton(
            onClick = onRestart,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        ) {
            Text("Начать заново", fontSize = 18.sp)
        }
    }
}
