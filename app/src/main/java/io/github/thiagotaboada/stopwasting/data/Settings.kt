package io.github.thiagotaboada.stopwasting.data

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

// DataStore allows a single instance per file and process, so every store shares this one.
val Context.settings by preferencesDataStore(name = "settings")
