package io.github.thiagotaboada.stopwasting.timer

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.ConfigState
import io.github.thiagotaboada.stopwasting.rules.TimerConfig
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Persists the timer config and the relaxed config waiting for the next day. */
class TimerConfigStore(private val context: Context) {

    val state: Flow<ConfigState> = context.settings.data.map(::read)

    suspend fun change(requested: TimerConfig) {
        context.settings.edit { prefs ->
            val today = UnlockRules.today(UnlockStore.read(prefs), UnlockStore.now(context))
            val next = ConfigRules.change(read(prefs), requested, today)
            current.write(prefs, next.current)
            pending.write(prefs, next.pending)
            prefs[pendingDayKey] = next.pendingFromDay
        }
    }

    private class ConfigKeys(prefix: String) {
        val unlock = intPreferencesKey("${prefix}_unlock_minutes")
        val cooldown = intPreferencesKey("${prefix}_cooldown_minutes")
        val limit = intPreferencesKey("${prefix}_daily_limit")

        fun read(prefs: Preferences): TimerConfig? {
            val u = prefs[unlock] ?: return null
            val c = prefs[cooldown] ?: return null
            val l = prefs[limit] ?: return null
            return TimerConfig(u, c, l)
        }

        fun write(prefs: MutablePreferences, config: TimerConfig?) {
            if (config == null) {
                prefs.remove(unlock); prefs.remove(cooldown); prefs.remove(limit)
            } else {
                prefs[unlock] = config.unlockMinutes
                prefs[cooldown] = config.cooldownMinutes
                prefs[limit] = config.dailyLimit
            }
        }
    }

    companion object {
        private val current = ConfigKeys("timer")
        private val pending = ConfigKeys("timer_pending")
        private val pendingDayKey = longPreferencesKey("timer_pending_from_day")

        fun read(prefs: Preferences) = ConfigState(
            current = current.read(prefs) ?: TimerConfig(),
            pending = pending.read(prefs),
            pendingFromDay = prefs[pendingDayKey] ?: 0,
        )
    }
}
