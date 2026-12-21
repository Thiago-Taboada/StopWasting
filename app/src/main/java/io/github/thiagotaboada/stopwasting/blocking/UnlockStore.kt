package io.github.thiagotaboada.stopwasting.blocking

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import io.github.thiagotaboada.stopwasting.rules.UnlockSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Persists the current unlock window so it survives the process being killed. */
class UnlockStore(private val context: Context) {

    private val bootKey = intPreferencesKey("unlock_boot_count")
    private val endKey = longPreferencesKey("unlock_ends_at_elapsed")

    val session: Flow<UnlockSession?> = context.settings.data.map { prefs ->
        val boot = prefs[bootKey]
        val end = prefs[endKey]
        if (boot != null && end != null) UnlockSession(boot, end) else null
    }

    suspend fun startUnlock() {
        val session = UnlockRules.start(bootCount(context), SystemClock.elapsedRealtime())
        context.settings.edit {
            it[bootKey] = session.bootCount
            it[endKey] = session.endsAtElapsedMs
        }
    }

    companion object {
        fun bootCount(context: Context): Int =
            Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)
    }
}
