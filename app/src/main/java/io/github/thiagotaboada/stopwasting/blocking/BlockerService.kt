package io.github.thiagotaboada.stopwasting.blocking

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.ServiceCompat
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.away.AwayStore
import io.github.thiagotaboada.stopwasting.onboarding.PermissionStatus
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import io.github.thiagotaboada.stopwasting.rules.AwayRules
import io.github.thiagotaboada.stopwasting.rules.AwayState
import io.github.thiagotaboada.stopwasting.rules.BlockList
import io.github.thiagotaboada.stopwasting.rules.BlockListRules
import io.github.thiagotaboada.stopwasting.rules.BlockSwitch
import io.github.thiagotaboada.stopwasting.rules.Cheat
import io.github.thiagotaboada.stopwasting.rules.ClockMark
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.ConfigState
import io.github.thiagotaboada.stopwasting.rules.NoticeRules
import io.github.thiagotaboada.stopwasting.rules.Now
import io.github.thiagotaboada.stopwasting.rules.StrictRules
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import io.github.thiagotaboada.stopwasting.rules.UnlockState
import io.github.thiagotaboada.stopwasting.rules.StatEventType
import io.github.thiagotaboada.stopwasting.rules.shouldShowBlock
import io.github.thiagotaboada.stopwasting.stats.StatsRepository
import io.github.thiagotaboada.stopwasting.timer.TimerConfigStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Watches the foreground app and shows [BlockActivity] when a blocked app comes to the front. */
class BlockerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var blockList = BlockList()

    @Volatile
    private var hasTags = false

    @Volatile
    private var switch = BlockSwitch.ON

    @Volatile
    private var noticeOn = true

    @Volatile
    private var away = AwayState()

    @Volatile
    private var awayPass: ClockMark? = null

    @Volatile
    private var unlockState = UnlockState()

    /** Null until it is read, so the notification never shows a wrong number. */
    @Volatile
    private var configState: ConfigState? = null

    @Volatile
    private var cheats = emptyList<Cheat>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, statusNotification(text = null), type)
        scope.launch { BlockedAppsStore(this@BlockerService).state.collect { blockList = it } }
        scope.launch { UnlockStore(this@BlockerService).state.collect { unlockState = it } }
        scope.launch { TagStore(this@BlockerService).paired.collect { hasTags = it.isNotEmpty() } }
        scope.launch { StrictStore(this@BlockerService).cheats.collect { cheats = it } }
        scope.launch { TimerConfigStore(this@BlockerService).state.collect { configState = it } }
        val awayStore = AwayStore(this)
        scope.launch { awayStore.state.collect { away = it } }
        scope.launch { awayStore.pass.collect { awayPass = it } }
        val protection = ProtectionStore(this)
        scope.launch { protection.switch.collect { switch = it } }
        scope.launch { protection.notice.collect { noticeOn = it } }
        scope.launch { watchForeground() }
        scope.launch { CheatWatcher(this@BlockerService).run() }
        scope.launch {
            val stats = StatsRepository(this@BlockerService)
            while (isActive) {
                runCatching { stats.snapshot() }
                delay(SNAPSHOT_EVERY_MS)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun watchForeground() {
        val usageStats = getSystemService(UsageStatsManager::class.java)
        val event = UsageEvents.Event()
        val bootCount = UnlockStore.bootCount(this)
        var previous: String? = null
        var wasAllowed = false
        var shownText: String? = null
        var noticeHandled = false
        while (scope.isActive) {
            val elapsed = SystemClock.elapsedRealtime()
            val unlocked = UnlockRules.isActive(unlockState.last, bootCount, elapsed)
            val now = System.currentTimeMillis()
            // The window overlaps between polls so late-logged events are not lost.
            val events = usageStats.queryEvents(now - WINDOW_MS, now)
            var current = previous
            while (events.getNextEvent(event)) {
                if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) current = event.packageName
            }
            val moment = UnlockStore.now(this)
            val today = UnlockRules.today(unlockState, moment)
            val freeAway = AwayRules.freeApps(away, today)
            val enforced = BlockListRules.enforced(blockList, hasTags, switch, today)
            val blocked = if (AwayRules.isPassActive(awayPass, moment)) enforced - freeAway else enforced
            if (shouldShowBlock(current, previous, blocked, unlocked, wasAllowed)) {
                // When the unlock ends with the app open, the user didn't try to open anything.
                val isAttempt = current != previous
                // Away from home it isn't an attempt either, and only the block screen can find that out.
                val mayBeAway = current in freeAway
                startActivity(
                    Intent(this, BlockActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        .putExtra(BlockActivity.EXTRA_PACKAGE, current)
                        .putExtra(BlockActivity.EXTRA_LOG_ATTEMPT, isAttempt && mayBeAway)
                )
                if (isAttempt && !mayBeAway) {
                    scope.launch { StatsRepository(this@BlockerService).log(StatEventType.BLOCKED_ATTEMPT, current) }
                }
            }

            // Decided once, when the last minute starts: it only matters if a blocked app is in use.
            val noticeDue = NoticeRules.isDue(unlockState.last, bootCount, elapsed)
            if (noticeDue && !noticeHandled && noticeOn && current in blocked) showNotice(current)
            noticeHandled = noticeDue

            val text = configState?.let { statusText(it, today, moment) }
            if (text != shownText) {
                getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, statusNotification(text))
            }
            shownText = text
            previous = current
            wasAllowed = unlocked || current !in blocked
            delay(POLL_MS)
        }
    }

    private fun showNotice(packageName: String?) {
        val manager = getSystemService(NotificationManager::class.java)
        // High importance, or it would arrive silently and be of no use.
        manager.createNotificationChannel(
            NotificationChannel(
                NOTICE_CHANNEL_ID,
                getString(R.string.notice_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            )
        )
        val label = packageName?.let {
            runCatching { packageManager.getApplicationInfo(it, 0).loadLabel(packageManager) }.getOrNull()
        }
        manager.notify(
            NOTICE_ID,
            Notification.Builder(this, NOTICE_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentTitle(getString(R.string.notice_one_minute))
                .setContentText(label)
                .setTimeoutAfter(NoticeRules.NOTICE_MS)
                .build(),
        )
    }

    private fun statusText(config: ConfigState, today: Long, now: Now): String {
        if (!hasTags || !switch.isOn(today)) return getString(R.string.service_notification_off)
        val limits = StrictRules.apply(ConfigRules.effective(config, today), cheats, today)
        val left = UnlockRules.status(unlockState, limits, now).remainingUses
        // Not a plural quantity: "zero" doesn't exist in these languages.
        if (left == 0) return getString(R.string.service_notification_none)
        return resources.getQuantityString(R.plurals.service_notification_uses, left, left)
    }

    private fun statusNotification(text: String?): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                getString(R.string.service_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            )
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentText(text)
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "blocker"
        private const val NOTIFICATION_ID = 1
        private const val NOTICE_CHANNEL_ID = "notice"
        private const val NOTICE_ID = 2
        private const val POLL_MS = 500L
        private const val WINDOW_MS = 5_000L
        private const val SNAPSHOT_EVERY_MS = 6 * 60 * 60_000L

        /** Starts the service if the permissions it needs are granted. Notifications are optional. */
        fun startIfAllowed(context: Context) {
            if (PermissionStatus.of(context).canBlock) {
                context.startForegroundService(Intent(context, BlockerService::class.java))
            }
        }
    }
}
