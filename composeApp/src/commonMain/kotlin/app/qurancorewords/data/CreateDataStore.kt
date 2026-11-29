package app.qurancorewords.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

expect fun createPreferencesDataStore(): DataStore<Preferences>
