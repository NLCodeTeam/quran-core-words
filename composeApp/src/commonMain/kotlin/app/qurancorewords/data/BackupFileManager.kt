package app.qurancorewords.data

interface BackupFileManager {
    suspend fun export(content: String): Boolean
    suspend fun import(): String?
}

expect fun createBackupFileManager(): BackupFileManager
