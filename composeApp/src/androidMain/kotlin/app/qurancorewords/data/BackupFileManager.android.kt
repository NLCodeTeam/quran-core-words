package app.qurancorewords.data

import android.net.Uri
import app.qurancorewords.AndroidContextHolder
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

object AndroidBackupBridge {
    var exportLauncher: (() -> Unit)? = null
    var importLauncher: (() -> Unit)? = null
    private var exportCallback: ((Uri?) -> Unit)? = null
    private var importCallback: ((Uri?) -> Unit)? = null

    fun export(callback: (Uri?) -> Unit) {
        exportCallback = callback
        exportLauncher?.invoke() ?: callback(null)
    }

    fun import(callback: (Uri?) -> Unit) {
        importCallback = callback
        importLauncher?.invoke() ?: callback(null)
    }

    fun completeExport(uri: Uri?) {
        exportCallback?.invoke(uri)
        exportCallback = null
    }

    fun completeImport(uri: Uri?) {
        importCallback?.invoke(uri)
        importCallback = null
    }
}

actual fun createBackupFileManager(): BackupFileManager = AndroidBackupFileManager

private object AndroidBackupFileManager : BackupFileManager {
    override suspend fun export(content: String): Boolean = suspendCancellableCoroutine { continuation ->
        AndroidBackupBridge.export { uri ->
            val result = uri != null && runCatching {
                AndroidContextHolder.appContext.contentResolver.openOutputStream(uri)
                    ?.bufferedWriter()?.use { it.write(content) } ?: error("Cannot open file")
            }.isSuccess
            continuation.resume(result)
        }
    }

    override suspend fun import(): String? = suspendCancellableCoroutine { continuation ->
        AndroidBackupBridge.import { uri ->
            val content = uri?.let {
                runCatching {
                    AndroidContextHolder.appContext.contentResolver.openInputStream(it)
                        ?.bufferedReader()?.use { reader -> reader.readText() }
                }.getOrNull()
            }
            continuation.resume(content)
        }
    }
}
