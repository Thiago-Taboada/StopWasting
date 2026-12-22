package io.github.thiagotaboada.stopwasting.blocking

import android.content.Intent
import android.os.Bundle
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.apps.AppInfo
import io.github.thiagotaboada.stopwasting.apps.rememberAppInfo
import io.github.thiagotaboada.stopwasting.nfc.NfcScanEffect
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import io.github.thiagotaboada.stopwasting.nfc.openNfcSettings
import io.github.thiagotaboada.stopwasting.nfc.rememberNfcEnabled
import io.github.thiagotaboada.stopwasting.away.AwayStore
import io.github.thiagotaboada.stopwasting.away.Locator
import io.github.thiagotaboada.stopwasting.rules.AwayRules
import io.github.thiagotaboada.stopwasting.rules.Cheat
import io.github.thiagotaboada.stopwasting.rules.CheatType
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.StatEventType
import io.github.thiagotaboada.stopwasting.rules.StrictRules
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import io.github.thiagotaboada.stopwasting.rules.UnlockStatus
import io.github.thiagotaboada.stopwasting.rules.Whereabouts
import io.github.thiagotaboada.stopwasting.stats.StatsRepository
import io.github.thiagotaboada.stopwasting.timer.TimerConfigStore
import io.github.thiagotaboada.stopwasting.ui.CountdownFrame
import io.github.thiagotaboada.stopwasting.ui.FocusHeadline
import io.github.thiagotaboada.stopwasting.ui.FocusScreen
import io.github.thiagotaboada.stopwasting.ui.HeroScanFrame
import io.github.thiagotaboada.stopwasting.ui.SegmentMeter
import io.github.thiagotaboada.stopwasting.ui.theme.StopWastingTheme
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BlockActivity : ComponentActivity() {

    // The blocked app, for the stats. singleTask reuses the activity, so it also comes in onNewIntent.
    private var blocked by mutableStateOf<Blocked?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        blocked = read(intent, isNew = savedInstanceState == null)
        onBackPressedDispatcher.addCallback(this) { goHome() }
        setContent {
            StopWastingTheme {
                BlockScreen(blocked, onGoHome = ::goHome, onUnlocked = ::finish)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        blocked = read(intent, isNew = true)
    }

    private fun read(intent: Intent, isNew: Boolean) = Blocked(
        packageName = intent.getStringExtra(EXTRA_PACKAGE),
        logAttempt = isNew && intent.getBooleanExtra(EXTRA_LOG_ATTEMPT, false),
    )

    // Back would return to the blocked app, so both paths go to the launcher.
    private fun goHome() {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        finish()
    }

    companion object {
        const val EXTRA_PACKAGE = "package"

        /** Log the attempt here, once it is known that the user isn't away from home. */
        const val EXTRA_LOG_ATTEMPT = "log_attempt"
    }
}

/** What the service blocked. Not a data class: blocking the same app again is a new event. */
private class Blocked(val packageName: String?, val logAttempt: Boolean)

@Composable
private fun BlockScreen(blocked: Blocked?, onGoHome: () -> Unit, onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val blockedPackage = blocked?.packageName
    val tagStore = remember { TagStore(context) }
    val unlockStore = remember { UnlockStore(context) }
    val configStore = remember { TimerConfigStore(context) }
    val stats = remember { StatsRepository(context) }
    val paired by tagStore.paired.collectAsState(initial = null)
    val unlockState by unlockStore.state.collectAsState(initial = null)
    val configState by configStore.state.collectAsState(initial = null)
    val emergencyMethods by remember { ProtectionStore(context).methods }.collectAsState(initial = null)
    var wrongTag by remember { mutableStateOf(false) }
    var emergency by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Ticks once a second so the cooldown countdown stays current.
    var now by remember { mutableStateOf(UnlockStore.now(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            now = UnlockStore.now(context)
        }
    }
    val cheats by remember { StrictStore(context).cheats }.collectAsState(initial = null)
    val today = unlockState?.let { UnlockRules.today(it, now) }
    val limits = today?.let { day -> configState?.let { ConfigRules.effective(it, day) } }
    val strictLimits = limits?.let { config -> cheats?.let { StrictRules.apply(config, it, today) } }
    val status = unlockState?.let { state -> strictLimits?.let { UnlockRules.status(state, it, now) } }

    var place by remember { mutableStateOf<PlaceCheck?>(null) }
    LaunchedEffect(blocked) {
        if (blocked == null) return@LaunchedEffect
        val awayStore = AwayStore(context)
        val locator = Locator(context)
        var isAway = false
        try {
            place = null
            val state = awayStore.state.first()
            val day = UnlockRules.today(unlockStore.state.first(), UnlockStore.now(context))
            val home = AwayRules.home(state, day)
            if (home == null || blocked.packageName !in AwayRules.freeApps(state, day) || !locator.hasPermission()) {
                return@LaunchedEffect
            }
            if (!locator.isEnabled()) {
                place = PlaceCheck.LOCATION_OFF
                return@LaunchedEffect
            }
            place = PlaceCheck.CHECKING
            if (locator.whereabouts(home.place) == Whereabouts.AWAY) {
                isAway = true
                awayStore.startPass()
                onUnlocked()
            }
            place = null
        } finally {
            // Also when the user leaves before the answer.
            if (blocked.logAttempt && !isAway) {
                withContext(NonCancellable) { stats.log(StatEventType.BLOCKED_ATTEMPT, blocked.packageName) }
            }
        }
    }

    // Without tags nothing is blocked: the lost ones were just confirmed in the app.
    LaunchedEffect(paired) { if (paired?.isEmpty() == true) onUnlocked() }

    // Reader mode stays on even when unlocking isn't allowed, so the system tag viewer never opens.
    NfcScanEffect(enabled = !paired.isNullOrEmpty()) { uid ->
        if (uid in paired.orEmpty()) {
            wrongTag = false
            scope.launch {
                tagStore.cancelRecovery()
                if (unlockStore.startUnlock()) {
                    stats.log(StatEventType.UNLOCK, blockedPackage)
                    onUnlocked()
                }
            }
        } else {
            wrongTag = true
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        val methods = unlockState?.let { emergencyMethods?.available(UnlockRules.today(it, now)) }
        if (emergency && methods != null) {
            EmergencyScreen(
                methods = methods,
                onBack = { emergency = false },
                onEarned = {
                    scope.launch {
                        if (unlockStore.startEmergency()) {
                            stats.log(StatEventType.EMERGENCY, blockedPackage)
                            onUnlocked()
                        }
                    }
                },
            )
        } else if (status != null) {
            LockedScreen(
                app = rememberAppInfo(blockedPackage),
                place = place,
                status = status,
                penalty = if (limits != null && today != null) {
                    penaltyText(limits.dailyLimit - status.dailyLimit, StrictRules.penalties(cheats.orEmpty(), today))
                } else {
                    null
                },
                wrongTag = wrongTag,
                onGoHome = onGoHome,
                onEmergency = { emergency = true },
            )
        }
    }
}

private enum class PlaceCheck(@StringRes val text: Int) {
    CHECKING(R.string.block_checking),
    LOCATION_OFF(R.string.block_location_off),
}

/** Why there are fewer unlocks today, or null when none is missing. */
@Composable
private fun penaltyText(lost: Int, cheats: List<Cheat>): String? = when {
    lost == 0 -> null
    cheats.size > 1 -> pluralStringResource(R.plurals.block_penalty_many, lost, lost)
    else -> stringResource(
        when (cheats.single().type) {
            CheatType.FORCE_STOP -> R.string.block_penalty_force_stop
            CheatType.PERMISSION -> R.string.block_penalty_permission
            CheatType.CLOCK -> R.string.block_penalty_clock
        }
    )
}

@Composable
private fun LockedScreen(
    app: AppInfo?,
    place: PlaceCheck?,
    status: UnlockStatus,
    penalty: String?,
    wrongTag: Boolean,
    onGoHome: () -> Unit,
    onEmergency: () -> Unit,
) {
    val context = LocalContext.current
    val nfcEnabled = rememberNfcEnabled()
    FocusScreen(
        top = { if (app != null) BlockedApp(app, place) },
        bottom = {
            UsesMeter(status.usesToday, status.dailyLimit)
            if (penalty != null) {
                Text(
                    penalty,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(onClick = onGoHome, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.block_go_home))
            }
            TextButton(onClick = onEmergency, enabled = status.emergencyAvailable) {
                Text(stringResource(if (status.emergencyAvailable) R.string.block_emergency else R.string.block_emergency_used))
            }
        },
    ) {
        when {
            status.remainingUses == 0 -> {
                HeroScanFrame(lit = false)
                FocusHeadline(R.string.block_limit_title, R.string.block_limit_body)
            }
            status.cooldownRemainingMs > 0 -> {
                CountdownFrame(DateUtils.formatElapsedTime((status.cooldownRemainingMs + 999) / 1_000))
                FocusHeadline(R.string.block_cooldown)
            }
            !nfcEnabled -> {
                HeroScanFrame(lit = false)
                FocusHeadline(R.string.block_nfc_title)
                Button(onClick = { openNfcSettings(context) }) { Text(stringResource(R.string.nfc_open_settings)) }
            }
            else -> {
                HeroScanFrame(lit = true)
                FocusHeadline(R.string.block_message, R.string.block_wrong_tag.takeIf { wrongTag }, isError = true)
            }
        }
    }
}

@Composable
private fun BlockedApp(app: AppInfo, place: PlaceCheck?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(bitmap = app.icon, contentDescription = null, modifier = Modifier.size(32.dp))
        Column(Modifier.weight(1f, fill = false)) {
            Text(app.label, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(place?.text ?: R.string.block_title),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** One segment per unlock of the day. The text below says the same, so it doesn't depend on color. */
@Composable
private fun UsesMeter(used: Int, limit: Int) {
    SegmentMeter(used, limit, Modifier.fillMaxWidth())
    Text(
        pluralStringResource(R.plurals.block_uses_today, limit, used, limit),
        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
        textAlign = TextAlign.Center,
    )
}
