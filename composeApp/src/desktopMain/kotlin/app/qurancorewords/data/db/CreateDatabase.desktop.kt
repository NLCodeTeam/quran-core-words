package app.qurancorewords.data.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import java.io.File
import kotlinx.coroutines.Dispatchers

actual fun createAppDatabase(): AppDatabase {
    val dir = File(System.getProperty("user.home"), ".quran-core-words")
    dir.mkdirs()
    return Room.databaseBuilder<AppDatabase>(name = File(dir, "qcw.db").absolutePath)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
