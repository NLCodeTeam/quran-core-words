package app.qurancorewords.ui.catalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.WordStatus
import app.qurancorewords.ui.components.ArabicText

@Composable
fun CatalogScreen(
    container: AppContainer,
    onOpenWord: (Int) -> Unit,
) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { CatalogViewModel(container) }
    val state by viewModel.uiState.collectAsState()
    val listState = remember(viewModel) {
        LazyListState(viewModel.listIndex, viewModel.listOffset)
    }
    DisposableEffect(viewModel) {
        onDispose {
            viewModel.listIndex = listState.firstVisibleItemIndex
            viewModel.listOffset = listState.firstVisibleItemScrollOffset
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Text(
            text = "Словарь",
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.headlineSmall,
        )
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::setQuery,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            placeholder = { Text("Поиск: русский, арабский или номер") },
            shape = MaterialTheme.shapes.medium,
            singleLine = true,
        )
        Row(
            modifier = Modifier
                .padding(top = 8.dp)
                .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        ) {
            CatalogFilter.entries.forEach { filter ->
                FilterChip(
                    selected = state.filter == filter,
                    onClick = { viewModel.setFilter(filter) },
                    label = { Text(filter.label) },
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp),
        ) {
            items(state.words, key = { it.id }) { word ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenWord(word.id) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${word.id}.",
                        modifier = Modifier.padding(end = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    ArabicText(word.arabic, fontSize = 24.sp)
                    Text(
                        text = word.russian,
                        modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = when (word.status) {
                            WordStatus.NEW -> "Новое"
                            WordStatus.LEARNING -> "Изучаемое"
                            WordStatus.LEARNED -> "Изучено"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = when (word.status) {
                            WordStatus.NEW -> MaterialTheme.colorScheme.outline
                            WordStatus.LEARNING -> MaterialTheme.colorScheme.tertiary
                            WordStatus.LEARNED -> MaterialTheme.colorScheme.primary
                        },
                    )
                }
            }
        }
    }
}
