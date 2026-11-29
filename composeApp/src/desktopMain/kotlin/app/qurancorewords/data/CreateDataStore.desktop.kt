package app.qurancorewords.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.io.File
import okio.Path.Companion.toPath

actual fun createPreferencesDataStore(): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        produceFile = {
            File(
                System.getProperty("user.home"),
                ".quran-core-words/qcw_settings.preferences_pb",
            ).absolutePath.toPath()
        },
    )
