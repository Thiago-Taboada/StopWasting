package io.github.thiagotaboada.stopwasting.nfc

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.rules.ClockMark
import io.github.thiagotaboada.stopwasting.rules.RecoveryRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** UIDs of the paired tags, in pairing order (the first one is the main tag). */
class TagStore(private val context: Context) {

    // A joined string keeps the order, which a string set would lose. UIDs are hex, never commas.
    private val key = stringPreferencesKey("paired_tags")

    // When the 24 h recovery for lost tags started, if it is running.
    private val recoveryBootKey = intPreferencesKey("recovery_boot_count")
    private val recoveryElapsedKey = longPreferencesKey("recovery_elapsed")
    private val recoveryWallKey = longPreferencesKey("recovery_wall")

    val paired: Flow<List<String>> = context.settings.data.map { prefs ->
        prefs[key]?.split(SEPARATOR)?.filter { it.isNotEmpty() }.orEmpty()
    }

    val recovery: Flow<ClockMark?> = context.settings.data.map { prefs ->
        val boot = prefs[recoveryBootKey]
        val elapsed = prefs[recoveryElapsedKey]
        val wall = prefs[recoveryWallKey]
        if (boot != null && elapsed != null && wall != null) ClockMark(boot, elapsed, wall) else null
    }

    suspend fun save(paired: List<String>) {
        context.settings.edit { it[key] = paired.joinToString(SEPARATOR) }
    }

    suspend fun startRecovery() {
        val mark = UnlockStore.now(context).mark()
        context.settings.edit {
            it[recoveryBootKey] = mark.bootCount
            it[recoveryElapsedKey] = mark.elapsedMs
            it[recoveryWallKey] = mark.wallMs
        }
    }

    /** Scanning a paired tag proves it isn't lost. */
    suspend fun cancelRecovery() {
        context.settings.edit { clearRecovery(it) }
    }

    /** Forgets every tag once the 24 h are over, so new ones pair without scanning. */
    suspend fun finishRecovery() {
        val mark = recovery.first() ?: return
        if (!RecoveryRules.isComplete(mark, UnlockStore.now(context))) return
        context.settings.edit {
            it.remove(key)
            clearRecovery(it)
        }
    }

    private fun clearRecovery(prefs: MutablePreferences) {
        prefs.remove(recoveryBootKey)
        prefs.remove(recoveryElapsedKey)
        prefs.remove(recoveryWallKey)
    }

    private companion object {
        const val SEPARATOR = ","
    }
}
