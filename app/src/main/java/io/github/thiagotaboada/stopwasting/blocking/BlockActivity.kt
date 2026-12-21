package io.github.thiagotaboada.stopwasting.blocking

import android.content.Intent
import android.os.Bundle
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.nfc.NfcDisabledWarning
import io.github.thiagotaboada.stopwasting.nfc.NfcScanEffect
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.StatEventType
import io.github.thiagotaboada.stopwasting.stats.StatsRepository
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import io.github.thiagotaboada.stopwasting.timer.TimerConfigStore
import io.github.thiagotaboada.stopwasting.ui.theme.StopWastingTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BlockActivity : ComponentActivity() {

    // The blocked app, for the stats. singleTask reuses the activity, so it also comes in onNewIntent.
    private var blockedPackage by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        blockedPackage = intent.getStringExtra(EXTRA_PACKAGE)
        onBackPressedDispatcher.addCallback(this) { goHome() }
        setContent {
            StopWastingTheme {
                BlockScreen(blockedPackage, onGoHome = ::goHome, onUnlocked = ::finish)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        blockedPackage = intent.getStringExtra(EXTRA_PACKAGE)
    }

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
    }
}

@Composable
private fun BlockScreen(blockedPackage: String?, onGoHome: () -> Unit, onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val tagStore = remember { TagStore(context) }
    val unlockStore = remember { UnlockStore(context) }
    val configStore = remember { TimerConfigStore(context) }
    val stats = remember { StatsRepository(context) }
    val paired by tagStore.paired.collectAsState(initial = null)
    val unlockState by unlockStore.state.collectAsState(initial = null)
    val configState by configStore.state.collectAsState(initial = null)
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
    val status = unlockState?.let { state ->
        configState?.let { config ->
            UnlockRules.status(state, ConfigRules.effective(config, UnlockRules.today(state, now)), now)
        }
    }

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
        if (emergency) {
            EmergencyScreen(
                available = status?.emergencyAvailable == true,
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
            return@Surface
        }
        Column(
            modifier = Modifier.padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.block_title), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            val message = when {
                paired?.isEmpty() == true -> stringResource(R.string.block_no_tags)
                wrongTag -> stringResource(R.string.block_wrong_tag)
                status?.remainingUses == 0 -> stringResource(R.string.block_limit_reached)
                status != null && status.cooldownRemainingMs > 0 -> stringResource(
                    R.string.block_cooldown,
                    DateUtils.formatElapsedTime((status.cooldownRemainingMs + 999) / 1_000),
                )
                else -> stringResource(R.string.block_message)
            }
            Text(message, style = MaterialTheme.typography.bodyLarge)
            if (status != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    stringResource(R.string.block_uses_today, status.usesToday, status.dailyLimit),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(16.dp))
            NfcDisabledWarning()
            Spacer(Modifier.height(32.dp))
            Button(onClick = onGoHome) {
                Text(stringResource(R.string.block_go_home))
            }
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { emergency = true }) {
                Text(stringResource(R.string.block_emergency))
            }
        }
    }
}
