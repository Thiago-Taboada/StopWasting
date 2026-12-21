package io.github.thiagotaboada.stopwasting.ui.theme

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.thiagotaboada.stopwasting.data.settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class ThemeStore(private val context: Context) {

    val mode: Flow<ThemeMode> = context.settings.data.map { prefs ->
        ThemeMode.entries.firstOrNull { it.name == prefs[key] } ?: ThemeMode.SYSTEM
    }

    suspend fun save(mode: ThemeMode) {
        context.settings.edit { it[key] = mode.name }
    }

    private companion object {
        val key = stringPreferencesKey("theme_mode")
    }
}
