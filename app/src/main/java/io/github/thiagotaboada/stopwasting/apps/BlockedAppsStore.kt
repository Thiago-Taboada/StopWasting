package io.github.thiagotaboada.stopwasting.apps

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.rules.BlockList
import io.github.thiagotaboada.stopwasting.rules.BlockListRules
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The apps the user chose to block and the releases waiting for the next day. */
class BlockedAppsStore(private val context: Context) {

    val state: Flow<BlockList> = context.settings.data.map(::read)

    /** Apps in the list today, for screens. The service checks the day by itself to notice midnight. */
    val blocked: Flow<Set<String>> = context.settings.data.map { BlockListRules.inForce(read(it), today(it)) }

    suspend fun block(packageName: String) = change { list, today -> BlockListRules.block(list, packageName, today) }

    suspend fun release(packageName: String) = change { list, today -> BlockListRules.release(list, packageName, today) }

    suspend fun undoBlock(packageName: String) = change { list, _ -> BlockListRules.undoBlock(list, packageName) }

    private suspend fun change(edit: (BlockList, Long) -> BlockList) {
        context.settings.edit { prefs ->
            val list = edit(read(prefs), today(prefs))
            prefs[appsKey] = list.apps
            prefs[releasesKey] = list.releases.mapTo(mutableSetOf()) { (app, day) -> "$app$SEPARATOR$day" }
        }
    }

    private fun today(prefs: Preferences) = UnlockRules.today(UnlockStore.read(prefs), UnlockStore.now(context))

    private companion object {
        const val SEPARATOR = '|' // Never part of a package name.
        val appsKey = stringSetPreferencesKey("blocked_packages")
        val releasesKey = stringSetPreferencesKey("blocked_releases")

        fun read(prefs: Preferences) = BlockList(
            apps = prefs[appsKey].orEmpty(),
            releases = prefs[releasesKey].orEmpty().associate {
                it.substringBefore(SEPARATOR) to it.substringAfter(SEPARATOR).toLong()
            },
        )
    }
}
