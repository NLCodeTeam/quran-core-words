package app.qurancorewords.desktop

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import app.qurancorewords.App
import app.qurancorewords.AppContainer
import app.qurancorewords.data.createPreferencesDataStore
import app.qurancorewords.data.db.createAppDatabase

fun main() = application {
    val container = remember {
        AppContainer.create(
            database = createAppDatabase(),
            dataStore = createPreferencesDataStore(),
        )
    }
    Window(
        onCloseRequest = ::exitApplication,
        title = "Quran Core Words",
        state = rememberWindowState(size = DpSize(1280.dp, 800.dp)),
    ) {
        App(container)
    }
}
