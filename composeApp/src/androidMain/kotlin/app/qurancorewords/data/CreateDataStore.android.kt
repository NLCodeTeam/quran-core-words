package app.qurancorewords.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import app.qurancorewords.AndroidContextHolder
import okio.Path.Companion.toPath

actual fun createPreferencesDataStore(): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(
        produceFile = {
            AndroidContextHolder.appContext.filesDir
                .resolve("qcw_settings.preferences_pb")
                .absolutePath
                .toPath()
        },
    )
