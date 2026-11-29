package app.qurancorewords.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.QuranVerseReference
import app.qurancorewords.domain.WordEntry
import app.qurancorewords.ui.components.ArabicText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WordReferencesUiState(
    val loading: Boolean = true,
    val word: WordEntry? = null,
    val references: List<QuranVerseReference> = emptyList(),
)

class WordReferencesViewModel(
    container: AppContainer,
    wordId: Int,
) : ViewModel() {
    private val _uiState = MutableStateFlow(WordReferencesUiState())
    val uiState: StateFlow<WordReferencesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val word = container.wordRepository.wordEntry(wordId)
            val references = container.wordRepository.wordReferences(wordId)
            _uiState.value = WordReferencesUiState(
                loading = false,
                word = word,
                references = references,
            )
        }
    }
}

@Composable
fun WordReferencesScreen(container: AppContainer, wordId: Int) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel {
        WordReferencesViewModel(container, wordId)
    }
    val state by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp)) {
        state.word?.let { word ->
            ArabicText(
                text = word.arabic,
                fontSize = 34.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Text(
                text = word.russian,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        when {
            state.loading -> Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator()
            }
            state.references.isEmpty() -> Text(
                text = "Точных совпадений в кораническом тексте не найдено",
                modifier = Modifier.padding(top = 24.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
            else -> {
                Text(
                    text = "Найдено аятов: ${state.references.size}",
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.references, key = { it.key }) { reference ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(
                                    text = reference.key,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                ArabicText(
                                    text = reference.arabicText,
                                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                                    fontSize = 24.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
