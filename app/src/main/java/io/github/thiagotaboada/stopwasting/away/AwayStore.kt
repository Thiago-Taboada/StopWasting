package io.github.thiagotaboada.stopwasting.away

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.rules.AwayRules
import io.github.thiagotaboada.stopwasting.rules.AwayState
import io.github.thiagotaboada.stopwasting.rules.ClockMark
import io.github.thiagotaboada.stopwasting.rules.Home
import io.github.thiagotaboada.stopwasting.rules.Place
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Home, the apps that are free away from it and the last time the user was confirmed to be away. */
class AwayStore(private val context: Context) {

    val state: Flow<AwayState> = context.settings.data.map(::read)

    val pass: Flow<ClockMark?> = context.settings.data.map { prefs ->
        prefs[passBootKey]?.let { boot -> ClockMark(boot, prefs[passElapsedKey] ?: 0, 0) }
    }

    suspend fun setHome(place: Place) = change { state, today -> AwayRules.setHome(state, place, today) }

    suspend fun forgetHome() = change { _, _ -> AwayRules.forgetHome() }

    suspend fun free(app: String) = change { state, today -> AwayRules.free(state, app, today) }

    suspend fun unfree(app: String) = change { state, _ -> AwayRules.unfree(state, app) }

    suspend fun undoUnfree(app: String) = change { state, today -> AwayRules.undoUnfree(state, app, today) }

    /** The user is away: the free apps open until the pass runs out. */
    suspend fun startPass() {
        val now = UnlockStore.now(context)
        context.settings.edit {
            it[passBootKey] = now.bootCount
            it[passElapsedKey] = now.elapsedMs
        }
    }

    private suspend fun change(edit: (AwayState, Long) -> AwayState) {
        context.settings.edit { prefs ->
            val state = edit(read(prefs), UnlockRules.today(UnlockStore.read(prefs), UnlockStore.now(context)))
            state.home?.let { prefs[homeKey] = encode(it) } ?: prefs.remove(homeKey)
            state.next?.let { prefs[nextKey] = encode(it) } ?: prefs.remove(nextKey)
            prefs[appsKey] = state.apps.mapTo(mutableSetOf()) { (app, day) -> "$app|$day" }
        }
    }

    private companion object {
        val homeKey = stringPreferencesKey("away_home")
        val nextKey = stringPreferencesKey("away_next_home")
        val appsKey = stringSetPreferencesKey("away_apps")
        val passBootKey = intPreferencesKey("away_pass_boot")
        val passElapsedKey = longPreferencesKey("away_pass_elapsed")

        fun encode(home: Home) = home.place.run { "$latitude|$longitude|$errorM|${home.fromDay}" }

        fun decode(row: String): Home {
            val (latitude, longitude, error, day) = row.split('|')
            return Home(Place(latitude.toDouble(), longitude.toDouble(), error.toDouble()), day.toLong())
        }

        fun read(prefs: Preferences) = AwayState(
            home = prefs[homeKey]?.let(::decode),
            next = prefs[nextKey]?.let(::decode),
            apps = prefs[appsKey].orEmpty().associate { it.substringBefore('|') to it.substringAfter('|').toLong() },
        )
    }
}
