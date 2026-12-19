package app.qurancorewords.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.qurancorewords.AppContainer
import app.qurancorewords.domain.Direction
import app.qurancorewords.domain.ThemeMode
import app.qurancorewords.ui.components.QcwButton

@Composable
fun SettingsScreen(
    container: AppContainer,
    onOpenAbout: () -> Unit,
) {
    val viewModel = androidx.lifecycle.viewmodel.compose.viewModel { SettingsViewModel(container) }
    val settings by viewModel.settings.collectAsState()
    var showResetDialog by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var reminderHour by remember { mutableStateOf("20") }
    var reminderMinute by remember { mutableStateOf("00") }
    val permissionDenied by viewModel.permissionDenied.collectAsState()
    val backupMessage by viewModel.backupMessage.collectAsState()
    val pendingImport by viewModel.pendingImport.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        OptionGroup("Слов в наборе") {
            listOf(10, 20, 30, 50).forEach { size ->
                FilterChip(
                    selected = settings.sessionSize == size,
                    onClick = { viewModel.setSessionSize(size) },
                    label = { Text("$size") },
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }

        OptionGroup("Имён Аллаха в наборе") {
            listOf(10, 20, 30, 50).forEach { size ->
                FilterChip(
                    selected = settings.namesSessionSize == size,
                    onClick = { viewModel.setNamesSessionSize(size) },
                    label = { Text("$size") },
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }

        OptionGroup("Новых слов в день") {
            listOf(5, 10, 20, 50).forEach { limit ->
                FilterChip(
                    selected = settings.dailyNewLimit == limit,
                    onClick = { viewModel.setDailyNewLimit(limit) },
                    label = { Text("$limit") },
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }

        VerticalOptionGroup("Направление карточек") {
            Direction.entries.forEach { direction ->
                FilterChip(
                    selected = settings.direction == direction,
                    onClick = { viewModel.setDirection(direction) },
                    label = {
                        Text(
                            when (direction) {
                                Direction.ARABIC_TO_RUSSIAN -> "Арабский → русский"
                                Direction.RUSSIAN_TO_ARABIC -> "Русский → арабский"
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .padding(bottom = 8.dp),
                )
            }
        }

        OptionGroup("Тема") {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.theme == mode,
                    onClick = { viewModel.setTheme(mode) },
                    label = {
                        Text(
                            when (mode) {
                                ThemeMode.SYSTEM -> "Системная"
                                ThemeMode.LIGHT -> "Светлая"
                                ThemeMode.DARK -> "Тёмная"
                            }
                        )
                    },
                    modifier = Modifier.padding(end = 8.dp),
                )
            }
        }

        if (!container.isTv && !container.isDesktopPlatform) {
            Text(
                text = "Ежедневные напоминания",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            )
            FilterChip(
                selected = settings.remindersEnabled,
                onClick = { viewModel.setRemindersEnabled(!settings.remindersEnabled) },
                label = { Text(if (settings.remindersEnabled) "Напоминания включены" else "Включить напоминания") },
            )
            QcwButton(
                onClick = {
                    reminderHour = settings.reminderHour.toString()
                    reminderMinute = settings.reminderMinute.toString().padStart(2, '0')
                    showTimeDialog = true
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) {
                Text("Время: ${settings.reminderHour.toString().padStart(2, '0')}:${settings.reminderMinute.toString().padStart(2, '0')}")
            }
            if (permissionDenied) {
                Text(
                    text = "Разрешите уведомления в настройках системы",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        QcwButton(
            onClick = viewModel::exportBackup,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) {
            Text("Экспортировать прогресс", fontSize = 16.sp)
        }
        QcwButton(
            onClick = viewModel::importBackup,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) {
            Text("Импортировать прогресс", fontSize = 16.sp)
        }
        backupMessage?.let {
            Text(
                text = it,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodySmall,
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        QcwButton(
            onClick = { showResetDialog = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Сбросить прогресс", fontSize = 16.sp)
        }
        Text(
            text = "Слова и настройки останутся, прогресс и статистика будут удалены",
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodySmall,
        )

        QcwButton(
            onClick = onOpenAbout,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        ) {
            Text("О приложении и источнике", fontSize = 16.sp)
        }

        Spacer(Modifier.padding(bottom = 32.dp))
    }

    if (pendingImport != null) {
        AlertDialog(
            onDismissRequest = { viewModel.pendingImport.value = null },
            title = { Text("Восстановить прогресс?") },
            text = { Text("Текущий прогресс, статистика, настройки обучения и выученные имена будут заменены.") },
            confirmButton = {
                TextButton(onClick = viewModel::confirmImport) { Text("Восстановить") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.pendingImport.value = null }) { Text("Отмена") }
            },
        )
    }

    if (showTimeDialog) {
        AlertDialog(
            onDismissRequest = { showTimeDialog = false },
            title = { Text("Время напоминания") },
            text = {
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reminderHour,
                        onValueChange = { reminderHour = it.filter(Char::isDigit).take(2) },
                        label = { Text("Часы") },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = reminderMinute,
                        onValueChange = { reminderMinute = it.filter(Char::isDigit).take(2) },
                        label = { Text("Минуты") },
                        modifier = Modifier.weight(1f),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val hour = reminderHour.toIntOrNull()
                    val minute = reminderMinute.toIntOrNull()
                    if (hour != null && minute != null && hour in 0..23 && minute in 0..59) {
                        viewModel.setReminderTime(hour, minute)
                        showTimeDialog = false
                    }
                }) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimeDialog = false }) { Text("Отмена") }
            },
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Сброс прогресса") },
            text = { Text("Удалить весь прогресс и статистику? Слова и настройки сохранятся.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetProgress()
                    showResetDialog = false
                }) {
                    Text("Сбросить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Отмена")
                }
            },
        )
    }
}

@Composable
private fun VerticalOptionGroup(title: String, content: @Composable () -> Unit) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        content()
    }
}

@Composable
private fun OptionGroup(title: String, content: @Composable () -> Unit) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
    )
    Row(
        modifier = Modifier.horizontalScroll(
            androidx.compose.foundation.rememberScrollState()
        ),
    ) {
        content()
    }
}
