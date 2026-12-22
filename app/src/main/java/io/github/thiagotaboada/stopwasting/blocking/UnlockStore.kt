package io.github.thiagotaboada.stopwasting.blocking

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.Now
import io.github.thiagotaboada.stopwasting.rules.StrictRules
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import io.github.thiagotaboada.stopwasting.rules.UnlockSession
import io.github.thiagotaboada.stopwasting.rules.UnlockState
import io.github.thiagotaboada.stopwasting.timer.TimerConfigStore
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Persists the last unlock and today's uses so they survive the process being killed. */
class UnlockStore(private val context: Context) {

    val state: Flow<UnlockState> = context.settings.data.map(::read)

    /** Starts an unlock if the timer rules allow it. Returns whether it started. */
    suspend fun startUnlock(): Boolean {
        var started = false
        // Read and write in one transaction so a double scan can't count twice.
        context.settings.edit { prefs ->
            val state = read(prefs)
            val now = now(context)
            val today = UnlockRules.today(state, now)
            val config = StrictRules.apply(
                ConfigRules.effective(TimerConfigStore.read(prefs), today), StrictStore.readCheats(prefs), today,
            )
            val next = UnlockRules.start(state, config, now) ?: return@edit
            write(prefs, next)
            started = true
        }
        return started
    }

    /** Starts the emergency unlock if it wasn't used today. Returns whether it started. */
    suspend fun startEmergency(): Boolean {
        var started = false
        context.settings.edit { prefs ->
            val next = UnlockRules.startEmergency(read(prefs), now(context)) ?: return@edit
            write(prefs, next)
            started = true
        }
        return started
    }

    private fun write(prefs: MutablePreferences, state: UnlockState) {
        val session = state.last!!
        prefs[bootKey] = session.bootCount
        prefs[startElapsedKey] = session.startElapsedMs
        prefs[startWallKey] = session.startWallMs
        prefs[durationKey] = session.durationMs
        prefs[dayKey] = state.day
        prefs[usesKey] = state.usesOnDay
        state.emergencyDay?.let { prefs[emergencyDayKey] = it }
    }

    companion object {
        private val bootKey = intPreferencesKey("unlock_boot_count")
        private val startElapsedKey = longPreferencesKey("unlock_start_elapsed")
        private val startWallKey = longPreferencesKey("unlock_start_wall")
        private val durationKey = longPreferencesKey("unlock_duration")
        private val dayKey = longPreferencesKey("uses_day")
        private val usesKey = intPreferencesKey("uses_count")
        private val emergencyDayKey = longPreferencesKey("emergency_day")

        fun read(prefs: Preferences): UnlockState {
            val boot = prefs[bootKey]
            val startElapsed = prefs[startElapsedKey]
            val startWall = prefs[startWallKey]
            val duration = prefs[durationKey]
            val last = if (boot != null && startElapsed != null && startWall != null && duration != null) {
                UnlockSession(boot, startElapsed, startWall, duration)
            } else {
                null
            }
            return UnlockState(last, prefs[dayKey] ?: 0, prefs[usesKey] ?: 0, prefs[emergencyDayKey])
        }

        fun bootCount(context: Context): Int =
            Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)

        fun now(context: Context) = Now(
            bootCount = bootCount(context),
            elapsedMs = SystemClock.elapsedRealtime(),
            wallMs = System.currentTimeMillis(),
            zone = ZoneId.systemDefault(),
        )
    }
}
