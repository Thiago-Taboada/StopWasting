package io.github.thiagotaboada.stopwasting.timer

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.TimerConfig
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import io.github.thiagotaboada.stopwasting.ui.InfoSheet
import io.github.thiagotaboada.stopwasting.ui.SubScreen
import kotlinx.coroutines.launch

@Composable
fun LimitsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { TimerConfigStore(context) }
    val unlockStore = remember { UnlockStore(context) }
    val stored by store.state.collectAsState(initial = null)
    val unlockState by unlockStore.state.collectAsState(initial = null)
    var draft by remember { mutableStateOf<TimerConfig?>(null) }
    var showInfo by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    SubScreen(
        title = stringResource(R.string.limits_title),
        onBack = onBack,
        modifier = modifier,
        onInfo = { showInfo = true },
        spacing = 8,
    ) {
        val configState = stored ?: return@SubScreen
        val today = UnlockRules.today(unlockState ?: return@SubScreen, UnlockStore.now(context))
        val current = ConfigRules.effective(configState, today)
        // What the user last asked for: the pending config if there is one.
        val saved = ConfigRules.upcoming(configState, today) ?: current
        val shown = draft ?: saved

        val minutes: @Composable (Int) -> String = { stringResource(R.string.timer_minutes, it) }
        Stepper(R.string.timer_unlock, shown.unlockMinutes, current.unlockMinutes, TimerConfig.UNLOCK_MINUTES, 1, minutes) {
            draft = shown.copy(unlockMinutes = it)
        }
        Stepper(
            R.string.timer_cooldown, shown.cooldownMinutes, current.cooldownMinutes, TimerConfig.COOLDOWN_MINUTES, 5, minutes,
        ) { draft = shown.copy(cooldownMinutes = it) }
        Stepper(R.string.timer_limit, shown.dailyLimit, current.dailyLimit, TimerConfig.DAILY_LIMIT, 1, { it.toString() }) {
            draft = shown.copy(dailyLimit = it)
        }
        Button(
            enabled = shown != saved,
            onClick = {
                scope.launch { store.change(shown) }
                draft = null
            },
            modifier = Modifier.padding(top = 8.dp),
        ) { Text(stringResource(R.string.timer_save)) }
    }

    if (showInfo) {
        InfoSheet(
            title = stringResource(R.string.limits_info_title),
            points = listOf(
                stringResource(R.string.limits_info_strict) to stringResource(R.string.limits_info_strict_body),
                stringResource(R.string.limits_info_relaxed) to stringResource(R.string.limits_info_relaxed_body),
            ),
            onDismiss = { showInfo = false },
        )
    }
}

/** [value] is what the user asked for; [current] is what applies today, shown only when it differs. */
@Composable
private fun Stepper(
    @StringRes label: Int,
    value: Int,
    current: Int,
    range: IntRange,
    step: Int,
    format: @Composable (Int) -> String,
    onChange: (Int) -> Unit,
) {
    val labelText = stringResource(label)
    // At large font sizes the controls move under the label instead of squeezing it.
    FlowRow(modifier = Modifier.fillMaxWidth(), itemVerticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).widthIn(min = with(LocalDensity.current) { 144.sp.toDp() })) {
            Text(labelText, style = MaterialTheme.typography.bodyLarge)
            if (current != value) {
                Text(
                    stringResource(R.string.timer_today, format(current)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
            val colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
            IconButton({ onChange((value - step).coerceIn(range)) }, enabled = value > range.first, colors = colors) {
                Icon(painterResource(R.drawable.ic_minus), stringResource(R.string.timer_decrease, labelText.lowercase()))
            }
            Text(
                format(value),
                style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = with(LocalDensity.current) { 64.sp.toDp() }),
            )
            IconButton({ onChange((value + step).coerceIn(range)) }, enabled = value < range.last, colors = colors) {
                Icon(painterResource(R.drawable.ic_plus), stringResource(R.string.timer_increase, labelText.lowercase()))
            }
        }
    }
}
