package app.qurancorewords.data.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.qurancorewords.AndroidContextHolder
import kotlinx.coroutines.Dispatchers

actual fun createAppDatabase(): AppDatabase =
    Room.databaseBuilder<AppDatabase>(
        context = AndroidContextHolder.appContext,
        name = "qcw.db",
    )
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
