package app.qurancorewords

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import app.qurancorewords.data.createPreferencesDataStore
import app.qurancorewords.data.db.createAppDatabase

fun MainViewController() = ComposeUIViewController {
    val container = remember {
        AppContainer.create(
            database = createAppDatabase(),
            dataStore = createPreferencesDataStore(),
        )
    }
    App(container)
}
