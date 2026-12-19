package app.qurancorewords.ui.progress

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.WordStatus
import app.qurancorewords.ui.components.ArabicText
import kotlin.math.roundToInt

@Composable
fun CardProgressScreen(container: AppContainer) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { CardProgressViewModel(container) }
    val state by viewModel.uiState.collectAsState()
    val allWords = state.cards.flatMap { it.words }
    val learned = allWords.count { it.status == WordStatus.LEARNED }
    val learning = allWords.count { it.status == WordStatus.LEARNING }
    val fresh = allWords.count { it.status == WordStatus.NEW }
    val allCompleted = state.cards.isNotEmpty() && state.cards.all { it.learned == it.words.size }
    val currentCardIndex = state.cards.indexOfFirst { it.learned < it.words.size }
        .let { if (it < 0) state.cards.lastIndex else it }
    var selectedCard by remember { mutableStateOf<SessionCardItem?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ProgressGroup.entries.forEach { group ->
                FilterChip(
                    selected = state.group == group,
                    onClick = { viewModel.setGroup(group) },
                    label = { Text(group.label) },
                )
            }
        }
        if (allWords.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            SummaryCard(
                subtitle = when (state.group) {
                    ProgressGroup.WORDS -> "Наборов: ${state.cards.size} • по ${state.sessionSize} слов"
                    ProgressGroup.NAMES -> "Наборов: ${state.cards.size} • по ${state.sessionSize} имён"
                },
                learned = learned,
                learning = learning,
                fresh = fresh,
                total = allWords.size,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 152.dp),
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(state.cards, key = { it.index }) { card ->
                    SessionCard(
                        card = card,
                        isCurrent = !allCompleted && card.index == currentCardIndex,
                        onClick = { selectedCard = card },
                    )
                }
            }
        }
    }

    selectedCard?.let { card ->
        SessionDetails(card = card, onDismiss = { selectedCard = null })
    }
}

@Composable
private fun SummaryCard(
    subtitle: String,
    learned: Int,
    learning: Int,
    fresh: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val percent = if (total == 0) 0 else (learned * 100f / total).roundToInt()
    val totalFloat = total.coerceAtLeast(1).toFloat()
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Общий прогресс",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = subtitle,
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            SegmentedProgressBar(
                learned = learned / totalFloat,
                learning = learning / totalFloat,
                remaining = fresh / totalFloat,
                modifier = Modifier.padding(top = 12.dp),
                height = 8.dp,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LegendStat(
                    label = "Выучено",
                    count = learned,
                    dotColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                LegendStat(
                    label = "В работе",
                    count = learning,
                    dotColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
                LegendStat(
                    label = "Осталось",
                    count = fresh,
                    dotColor = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LegendStat(
    label: String,
    count: Int,
    dotColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Text(
            text = count.toString(),
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun SessionCard(
    card: SessionCardItem,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = MaterialTheme.shapes.large
    val range = if (card.words.isEmpty()) {
        ""
    } else {
        "${card.words.first().id}–${card.words.last().id}"
    }
    val size = card.words.size.coerceAtLeast(1)
    val percent = if (card.words.isEmpty()) 0 else (card.learned * 100f / card.words.size).roundToInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .border(
                width = if (focused) 3.dp else 1.dp,
                color = if (focused) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
                shape = shape,
            )
            .clickable(onClick = onClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (focused) 4.dp else 1.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Набор ${card.index + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = "№ $range",
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isCurrent) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "Сейчас",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
            SegmentedProgressBar(
                learned = card.learned / size.toFloat(),
                learning = card.learning / size.toFloat(),
                remaining = card.fresh / size.toFloat(),
                modifier = Modifier.padding(top = 12.dp),
                height = 8.dp,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$percent% изучено",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Выучено ${card.learned} • В работе ${card.learning} • Осталось ${card.fresh}",
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun SegmentedProgressBar(
    learned: Float,
    learning: Float,
    remaining: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        if (learned > 0f) {
            Box(
                modifier = Modifier
                    .weight(learned)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        if (learning > 0f) {
            Box(
                modifier = Modifier
                    .weight(learning)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.tertiary),
            )
        }
        if (remaining > 0f) {
            Box(
                modifier = Modifier
                    .weight(remaining)
                    .fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun SessionDetails(card: SessionCardItem, onDismiss: () -> Unit) {
    val size = card.words.size.coerceAtLeast(1).toFloat()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Набор ${card.index + 1}") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Выучено ${card.learned} из ${card.words.size} • В работе ${card.learning}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SegmentedProgressBar(
                    learned = card.learned / size,
                    learning = card.learning / size,
                    remaining = card.fresh / size,
                    modifier = Modifier.padding(top = 8.dp),
                    height = 6.dp,
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp).heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(card.words.size) { index ->
                        val word = card.words[index]
                        WordProgressRow(word)
                        if (index < card.words.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Закрыть") }
        },
    )
}

@Composable
private fun WordProgressRow(word: CardProgressItem) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${word.id}.",
                modifier = Modifier.width(32.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ArabicText(text = word.arabic, fontSize = 24.sp)
            Spacer(Modifier.weight(1f))
            StatusPill(word.status)
        }
        Text(
            text = word.meaning,
            modifier = Modifier.padding(top = 4.dp, start = 32.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun StatusPill(status: WordStatus) {
    val label = when (status) {
        WordStatus.NEW -> "Новое"
        WordStatus.LEARNING -> "В работе"
        WordStatus.LEARNED -> "Выучено"
    }
    val container = when (status) {
        WordStatus.NEW -> MaterialTheme.colorScheme.surfaceVariant
        WordStatus.LEARNING -> MaterialTheme.colorScheme.tertiaryContainer
        WordStatus.LEARNED -> MaterialTheme.colorScheme.primaryContainer
    }
    val content = when (status) {
        WordStatus.NEW -> MaterialTheme.colorScheme.onSurfaceVariant
        WordStatus.LEARNING -> MaterialTheme.colorScheme.onTertiaryContainer
        WordStatus.LEARNED -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    Surface(shape = RoundedCornerShape(50), color = container) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = content,
            maxLines = 1,
        )
    }
}
