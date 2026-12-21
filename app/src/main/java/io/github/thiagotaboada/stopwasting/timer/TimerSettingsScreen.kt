package io.github.thiagotaboada.stopwasting.timer

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.TimerConfig
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import kotlinx.coroutines.launch

@Composable
fun TimerSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { TimerConfigStore(context) }
    val unlockStore = remember { UnlockStore(context) }
    val stored by store.state.collectAsState(initial = null)
    val unlockState by unlockStore.state.collectAsState(initial = null)
    var draft by remember { mutableStateOf<TimerConfig?>(null) }
    val scope = rememberCoroutineScope()

    val configState = stored ?: return
    val today = UnlockRules.today(unlockState ?: return, UnlockStore.now(context))
    val upcoming = ConfigRules.upcoming(configState, today)
    // What the user last asked for: the pending config if there is one.
    val saved = upcoming ?: ConfigRules.effective(configState, today)
    val shown = draft ?: saved

    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Stepper(R.string.timer_unlock, stringResource(R.string.timer_minutes, shown.unlockMinutes),
            shown.unlockMinutes, TimerConfig.UNLOCK_MINUTES, step = 1) { draft = shown.copy(unlockMinutes = it) }
        Stepper(R.string.timer_cooldown, stringResource(R.string.timer_minutes, shown.cooldownMinutes),
            shown.cooldownMinutes, TimerConfig.COOLDOWN_MINUTES, step = 5) { draft = shown.copy(cooldownMinutes = it) }
        Stepper(R.string.timer_limit, shown.dailyLimit.toString(),
            shown.dailyLimit, TimerConfig.DAILY_LIMIT, step = 1) { draft = shown.copy(dailyLimit = it) }

        Text(stringResource(R.string.timer_rule_hint), style = MaterialTheme.typography.bodyMedium)
        if (upcoming != null) {
            Text(
                stringResource(R.string.timer_pending, upcoming.unlockMinutes, upcoming.cooldownMinutes, upcoming.dailyLimit),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Button(
            enabled = shown != saved,
            onClick = {
                scope.launch { store.change(shown) }
                draft = null
            },
        ) {
            Text(stringResource(R.string.timer_save))
        }
    }
}

@Composable
private fun Stepper(
    @StringRes label: Int,
    valueText: String,
    value: Int,
    range: IntRange,
    step: Int,
    onChange: (Int) -> Unit,
) {
    val labelText = stringResource(label)
    val decrease = stringResource(R.string.timer_decrease, labelText)
    val increase = stringResource(R.string.timer_increase, labelText)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(labelText, modifier = Modifier.weight(1f))
        TextButton(
            onClick = { onChange((value - step).coerceIn(range)) },
            enabled = value > range.first,
            modifier = Modifier.semantics { contentDescription = decrease },
        ) { Text(stringResource(R.string.timer_minus)) }
        Text(valueText)
        TextButton(
            onClick = { onChange((value + step).coerceIn(range)) },
            enabled = value < range.last,
            modifier = Modifier.semantics { contentDescription = increase },
        ) { Text(stringResource(R.string.timer_plus)) }
    }
}
