package app.qurancorewords.data

import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

actual fun createBackupFileManager(): BackupFileManager = DesktopBackupFileManager

private object DesktopBackupFileManager : BackupFileManager {
    override suspend fun export(content: String): Boolean = withContext(Dispatchers.IO) {
        val dialog = FileDialog(null as Frame?, "Экспорт прогресса", FileDialog.SAVE).apply {
            file = "quran-core-words-backup.json"
        }
        dialog.isVisible = true
        val file = dialog.file?.let { File(dialog.directory, it) }
        if (file == null) return@withContext false
        runCatching { file.writeText(content) }.isSuccess
    }

    override suspend fun import(): String? = withContext(Dispatchers.IO) {
        val dialog = FileDialog(null as Frame?, "Импорт прогресса", FileDialog.LOAD)
        dialog.isVisible = true
        val file = dialog.file?.let { File(dialog.directory, it) }
        file?.let { runCatching { it.readText() }.getOrNull() }
    }
}
