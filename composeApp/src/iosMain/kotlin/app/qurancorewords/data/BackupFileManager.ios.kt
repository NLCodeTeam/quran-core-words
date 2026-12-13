package app.qurancorewords.data

import kotlin.coroutines.resume
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import okio.FileSystem
import okio.Path.Companion.toPath
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerMode
import platform.UIKit.UIDocumentPickerViewController
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
actual fun createBackupFileManager(): BackupFileManager = IosBackupFileManager

@OptIn(ExperimentalForeignApi::class)
private object IosBackupFileManager : BackupFileManager {
    override suspend fun export(content: String): Boolean = suspendCancellableCoroutine { continuation ->
        val path = (NSTemporaryDirectory() + "quran-core-words-backup.json").toPath()
        FileSystem.SYSTEM.write(path) { write(content.encodeToByteArray()) }
        val url = NSURL.fileURLWithPath(path.toString())
        val controller = UIActivityViewController(listOf(url), null)
        controller.completionWithItemsHandler = { _, completed, _, _ ->
            continuation.resume(completed)
        }
        rootController()?.presentViewController(controller, true, null) ?: continuation.resume(false)
    }

    override suspend fun import(): String? = suspendCancellableCoroutine { continuation ->
        val picker = UIDocumentPickerViewController(
            documentTypes = listOf("public.json"),
            inMode = UIDocumentPickerMode.UIDocumentPickerModeImport,
        )
        picker.delegate = object : NSObject(), UIDocumentPickerDelegateProtocol {
            override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
                val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
                val content = url?.path?.let { path ->
                    runCatching { FileSystem.SYSTEM.read(path.toPath()) { readUtf8() } }.getOrNull()
                }
                continuation.resume(content)
            }

            override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
                continuation.resume(null)
            }
        }
        rootController()?.presentViewController(picker, true, null) ?: continuation.resume(null)
    }

    private fun rootController() = UIApplication.sharedApplication.keyWindow?.rootViewController
}
