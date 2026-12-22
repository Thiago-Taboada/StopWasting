package io.github.thiagotaboada.stopwasting.blocking

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import io.github.thiagotaboada.stopwasting.onboarding.PermissionStatus
import io.github.thiagotaboada.stopwasting.rules.BlockListRules
import io.github.thiagotaboada.stopwasting.rules.StrictRules
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/** Collects the facts that [StrictRules] needs to tell a cheat from something the phone did. */
class CheatWatcher(private val context: Context) {

    private val store = StrictStore(context)

    /** Runs while the service lives. The past exits go first, before the watch is updated. */
    suspend fun run() {
        checkExits()
        var reference: Long? = null
        while (true) {
            checkPermission()
            val now = UnlockStore.now(context)
            val automatic = Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME, 1) == 1
            val (next, moved) = StrictRules.checkClock(reference, now.wallMs - now.elapsedMs, automatic)
            // Logged with the time it was before the change, or the penalty would fall on another day.
            if (moved) reference?.let { store.addClockChange(now.copy(wallMs = it + now.elapsedMs)) }
            reference = next
            delay(CHECK_EVERY_MS)
        }
    }

    suspend fun checkPermission() {
        val now = UnlockStore.now(context)
        val blocked = BlockListRules.enforced(
            list = BlockedAppsStore(context).state.first(),
            hasTags = TagStore(context).paired.first().isNotEmpty(),
            switch = ProtectionStore(context).switch.first(),
            today = UnlockRules.today(UnlockStore(context).state.first(), now),
        )
        store.checkPermission(PermissionStatus.of(context).canBlock, blocked.isNotEmpty(), now)
    }

    private suspend fun checkExits() {
        val exits = context.getSystemService(ActivityManager::class.java)
            .getHistoricalProcessExitReasons(null, 0, 0)
        val settingsApp = Intent(Settings.ACTION_SETTINGS).resolveActivity(context.packageManager)?.packageName
        store.checkExits(exits.map { it.timestamp }, UnlockStore.now(context)) { time ->
            val exit = exits.first { it.timestamp == time }
            exit.reason == ApplicationExitInfo.REASON_USER_REQUESTED &&
                StrictRules.isForceStop(exit.description, context.packageName, appInFront(time), settingsApp)
        }
    }

    private fun appInFront(atMs: Long): String? {
        val events = context.getSystemService(UsageStatsManager::class.java).queryEvents(atMs - LOOK_BACK_MS, atMs)
        val event = UsageEvents.Event()
        var current: String? = null
        while (events.getNextEvent(event)) {
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) current = event.packageName
        }
        return current
    }

    private companion object {
        const val CHECK_EVERY_MS = 5_000L
        const val LOOK_BACK_MS = 60 * 60_000L
    }
}
