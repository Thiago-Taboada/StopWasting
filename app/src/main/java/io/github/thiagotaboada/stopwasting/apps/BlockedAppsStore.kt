package io.github.thiagotaboada.stopwasting.apps

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settings by preferencesDataStore(name = "settings")

/** Package names of the apps the user chose to block. */
class BlockedAppsStore(private val context: Context) {

    private val key = stringSetPreferencesKey("blocked_packages")

    val blocked: Flow<Set<String>> = context.settings.data.map { it[key].orEmpty() }

    suspend fun setBlocked(packageName: String, isBlocked: Boolean) {
        context.settings.edit {
            val current = it[key].orEmpty()
            it[key] = if (isBlocked) current + packageName else current - packageName
        }
    }
}
