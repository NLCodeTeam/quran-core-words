package app.qurancorewords

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import app.qurancorewords.data.createPreferencesDataStore
import app.qurancorewords.data.AndroidBackupBridge
import app.qurancorewords.data.db.createAppDatabase
import app.qurancorewords.platform.AndroidNotificationPermissionBridge

object AndroidContextHolder {
    lateinit var appContext: Context
}

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        AndroidNotificationPermissionBridge.complete(granted)
    }
    private val exportBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> AndroidBackupBridge.completeExport(uri) }
    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> AndroidBackupBridge.completeImport(uri) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidContextHolder.appContext = applicationContext
        AndroidNotificationPermissionBridge.requester = {
            if (Build.VERSION.SDK_INT >= 33) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        AndroidBackupBridge.exportLauncher = {
            exportBackupLauncher.launch("quran-core-words-backup.json")
        }
        AndroidBackupBridge.importLauncher = {
            importBackupLauncher.launch(arrayOf("application/json", "text/plain"))
        }
        val container = AppContainer.create(
            database = createAppDatabase(),
            dataStore = createPreferencesDataStore(),
        )
        setContent {
            App(container)
        }
    }
}
