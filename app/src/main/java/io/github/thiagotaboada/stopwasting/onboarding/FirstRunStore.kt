package io.github.thiagotaboada.stopwasting.onboarding

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.data.settings
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import kotlinx.coroutines.flow.first

/** Remembers whether the first run was completed, so it is shown only once. */
class FirstRunStore(private val context: Context) {

    private val doneKey = booleanPreferencesKey("first_run_done")

    /**
     * Whether to show the first run. Who already had tags or apps before it existed doesn't need
     * it. The answer is saved at once: the first run itself pairs a tag, and closing the app
     * halfway must not count as finished.
     */
    suspend fun isPending(): Boolean {
        val saved = context.settings.data.first()[doneKey]
        if (saved != null) return !saved
        val alreadyUsed = TagStore(context).paired.first().isNotEmpty() ||
            BlockedAppsStore(context).state.first().apps.isNotEmpty()
        context.settings.edit { it[doneKey] = alreadyUsed }
        return !alreadyUsed
    }

    suspend fun finish() {
        context.settings.edit { it[doneKey] = true }
    }
}
