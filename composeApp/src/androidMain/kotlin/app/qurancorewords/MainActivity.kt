package app.qurancorewords

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import app.qurancorewords.data.createPreferencesDataStore
import app.qurancorewords.data.db.createAppDatabase

object AndroidContextHolder {
    lateinit var appContext: Context
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidContextHolder.appContext = applicationContext
        val container = AppContainer.create(
            database = createAppDatabase(),
            dataStore = createPreferencesDataStore(),
        )
        setContent {
            App(container)
        }
    }
}
