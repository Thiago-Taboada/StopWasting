package io.github.thiagotaboada.stopwasting.blocking

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.rules.Cheat
import io.github.thiagotaboada.stopwasting.rules.CheatType
import io.github.thiagotaboada.stopwasting.rules.Now
import io.github.thiagotaboada.stopwasting.rules.PermissionWatch
import io.github.thiagotaboada.stopwasting.rules.StrictRules
import io.github.thiagotaboada.stopwasting.rules.StrictSwitch
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Strict mode and the cheats of the last days. They are kept next to the unlocks, and not with the
 * stats, because the limit of the day depends on them in the same transaction.
 */
class StrictStore(private val context: Context) {

    val switch: Flow<StrictSwitch> = context.settings.data.map(::readSwitch)

    val cheats: Flow<List<Cheat>> = context.settings.data.map(::readCheats)

    suspend fun turnOff() {
        context.settings.edit { save(it, readSwitch(it).turnOff(today(it, UnlockStore.now(context)))) }
    }

    suspend fun save(switch: StrictSwitch) {
        context.settings.edit { save(it, switch) }
    }

    /** Logs the cheat if taking a permission away has just become one. */
    suspend fun checkPermission(granted: Boolean, blocking: Boolean, now: Now) {
        context.settings.edit { prefs ->
            val watch = PermissionWatch(prefs[blockingKey] ?: false, prefs[missingSinceKey])
            val (next, cheated) = StrictRules.checkPermission(watch, granted, blocking, now.wallMs)
            prefs[blockingKey] = next.blocking
            next.missingSinceMs?.let { prefs[missingSinceKey] = it } ?: prefs.remove(missingSinceKey)
            if (cheated) add(prefs, CheatType.PERMISSION, now.wallMs, now)
        }
    }

    /**
     * Goes through the exits that are new since the last time, given from newest to oldest. The
     * first time there is nothing to compare with, so they are only marked as seen.
     */
    suspend fun checkExits(exitTimes: List<Long>, now: Now, isForceStop: (Long) -> Boolean) {
        val newest = exitTimes.firstOrNull() ?: 0
        context.settings.edit { prefs ->
            val seen = prefs[lastExitKey]
            prefs[lastExitKey] = newest
            if (seen == null || prefs[blockingKey] != true) return@edit
            // By position and not by date, which changes with the phone's clock.
            exitTimes.takeWhile { it != seen }.filter(isForceStop).forEach { add(prefs, CheatType.FORCE_STOP, it, now) }
        }
    }

    suspend fun addClockChange(now: Now) {
        context.settings.edit { prefs ->
            if (prefs[blockingKey] == true) add(prefs, CheatType.CLOCK, now.wallMs, now)
        }
    }

    private fun add(prefs: MutablePreferences, type: CheatType, wallMs: Long, now: Now) {
        prefs[cheatsKey] = StrictRules.add(readCheats(prefs), type, wallMs, today(prefs, now), readSwitch(prefs))
            .mapTo(mutableSetOf()) { "${it.type.name}|${it.wallMs}|${it.day}|${it.penalized}" }
    }

    private fun save(prefs: MutablePreferences, switch: StrictSwitch) {
        prefs[onKey] = switch.on
        switch.offFrom?.let { prefs[offFromKey] = it } ?: prefs.remove(offFromKey)
    }

    private fun today(prefs: Preferences, now: Now) = UnlockRules.today(UnlockStore.read(prefs), now)

    companion object {
        private val onKey = booleanPreferencesKey("strict_on")
        private val offFromKey = longPreferencesKey("strict_off_from")
        private val cheatsKey = stringSetPreferencesKey("strict_cheats")
        private val blockingKey = booleanPreferencesKey("strict_blocking")
        private val missingSinceKey = longPreferencesKey("strict_missing_since")
        private val lastExitKey = longPreferencesKey("strict_last_exit")

        private fun readSwitch(prefs: Preferences) = StrictSwitch(prefs[onKey] ?: false, prefs[offFromKey])

        fun readCheats(prefs: Preferences): List<Cheat> = prefs[cheatsKey].orEmpty().map { row ->
            val (type, wallMs, day, penalized) = row.split('|')
            Cheat(CheatType.valueOf(type), wallMs.toLong(), day.toLong(), penalized.toBoolean())
        }.sortedBy { it.wallMs }
    }
}
