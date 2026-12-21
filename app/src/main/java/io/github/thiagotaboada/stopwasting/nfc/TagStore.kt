package io.github.thiagotaboada.stopwasting.nfc

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.thiagotaboada.stopwasting.data.settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** UIDs of the paired tags, in pairing order (the first one is the main tag). */
class TagStore(private val context: Context) {

    // A joined string keeps the order, which a string set would lose. UIDs are hex, never commas.
    private val key = stringPreferencesKey("paired_tags")

    val paired: Flow<List<String>> = context.settings.data.map { prefs ->
        prefs[key]?.split(SEPARATOR)?.filter { it.isNotEmpty() }.orEmpty()
    }

    suspend fun save(paired: List<String>) {
        context.settings.edit { it[key] = paired.joinToString(SEPARATOR) }
    }

    private companion object {
        const val SEPARATOR = ","
    }
}
