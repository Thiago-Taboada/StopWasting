package io.github.thiagotaboada.stopwasting.blocking

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.rules.BlockSwitch
import io.github.thiagotaboada.stopwasting.rules.EmergencyMethod
import io.github.thiagotaboada.stopwasting.rules.EmergencyMethods
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** What Settings controls about blocking: the main switch, the emergency methods and the notice. */
class ProtectionStore(private val context: Context) {

    val switch: Flow<BlockSwitch> = context.settings.data.map { BlockSwitch(it[offFromKey], it[backOnKey]) }

    val methods: Flow<EmergencyMethods> = context.settings.data.map(::readMethods)

    /** Whether to warn one minute before an unlock ends. */
    val notice: Flow<Boolean> = context.settings.data.map { it[noticeKey] ?: true }

    suspend fun turnOffTomorrow(onlyOneDay: Boolean) {
        context.settings.edit { save(it, BlockSwitch.offTomorrow(today(it), onlyOneDay)) }
    }

    suspend fun save(switch: BlockSwitch) {
        context.settings.edit { save(it, switch) }
    }

    suspend fun turnOff(method: EmergencyMethod) = changeMethods { methods, today -> methods.turnOff(method, today) }

    suspend fun turnOn(method: EmergencyMethod) = changeMethods { methods, today -> methods.turnOn(method, today) }

    suspend fun undoTurnOff(method: EmergencyMethod) = changeMethods { methods, _ -> methods.undoTurnOff(method) }

    suspend fun setNotice(on: Boolean) {
        context.settings.edit { it[noticeKey] = on }
    }

    private fun save(prefs: MutablePreferences, switch: BlockSwitch) {
        prefs.setOrRemove(offFromKey, switch.offFrom)
        prefs.setOrRemove(backOnKey, switch.backOn)
    }

    private suspend fun changeMethods(edit: (EmergencyMethods, Long) -> EmergencyMethods) {
        context.settings.edit { prefs ->
            val methods = edit(readMethods(prefs), today(prefs))
            EmergencyMethod.entries.forEach {
                prefs.setOrRemove(methodKey(it), if (it in methods.off) methods.off[it] ?: NEVER else null)
            }
        }
    }

    private fun today(prefs: Preferences) = UnlockRules.today(UnlockStore.read(prefs), UnlockStore.now(context))

    private companion object {
        val offFromKey = longPreferencesKey("block_off_from")
        val backOnKey = longPreferencesKey("block_back_on")
        val noticeKey = booleanPreferencesKey("notice_before_end")

        /** Saved for a method that is off with no day to come back. */
        const val NEVER = -1L

        fun methodKey(method: EmergencyMethod) = longPreferencesKey("emergency_off_${method.name}")

        fun readMethods(prefs: Preferences) = EmergencyMethods(
            EmergencyMethod.entries.mapNotNull { method ->
                prefs[methodKey(method)]?.let { day -> method to day.takeIf { it != NEVER } }
            }.toMap()
        )

        fun <T : Any> MutablePreferences.setOrRemove(key: Preferences.Key<T>, value: T?) {
            if (value == null) remove(key) else set(key, value)
        }
    }
}
