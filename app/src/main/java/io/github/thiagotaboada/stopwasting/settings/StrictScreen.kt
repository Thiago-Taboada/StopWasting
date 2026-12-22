package io.github.thiagotaboada.stopwasting.settings

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.blocking.StrictStore
import io.github.thiagotaboada.stopwasting.rules.Cheat
import io.github.thiagotaboada.stopwasting.rules.CheatType
import io.github.thiagotaboada.stopwasting.rules.StrictRules
import io.github.thiagotaboada.stopwasting.rules.StrictSwitch
import io.github.thiagotaboada.stopwasting.ui.AppSheet
import io.github.thiagotaboada.stopwasting.ui.SubScreen
import io.github.thiagotaboada.stopwasting.ui.appLocale
import io.github.thiagotaboada.stopwasting.ui.rememberShortDate
import io.github.thiagotaboada.stopwasting.ui.rememberUndo
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@Composable
fun StrictScreen(snackbar: SnackbarHostState, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { StrictStore(context) }
    val stored by store.switch.collectAsState(initial = null)
    val cheats by store.cheats.collectAsState(initial = null)
    val today = currentDay()
    var showInfo by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val undo = rememberUndo(snackbar)
    val turnedOn = stringResource(R.string.undo_strict_on)

    SubScreen(stringResource(R.string.strict_title), onBack, modifier, onInfo = { showInfo = true }, spacing = 20) {
        val switch = stored
        val list = cheats
        if (switch == null || list == null || today == null) return@SubScreen
        val leaving = switch.isLeaving(today)
        SwitchRow(
            title = stringResource(R.string.strict_switch),
            detail = stringResource(if (leaving) R.string.strict_off_tomorrow else R.string.strict_switch_detail),
            checked = switch.isOn(today) && !leaving,
            margin = 0.dp,
        ) { on ->
            when {
                on -> {
                    scope.launch { store.save(StrictSwitch(on = true)) }
                    // Cancelling a turn-off that hasn't started changes nothing today.
                    if (!switch.isOn(today)) undo.show(UNDO_KEY, turnedOn) { store.save(switch) }
                }
                undo.isOpenFor(UNDO_KEY) -> undo.run()
                else -> scope.launch { store.turnOff() }
            }
        }
        Column {
            Text(
                stringResource(R.string.strict_log),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.semantics { heading() },
            )
            val recent = StrictRules.recent(list, today)
            if (recent.isEmpty()) {
                Text(
                    stringResource(R.string.strict_log_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            recent.asReversed().forEach { CheatRow(it, today) }
        }
    }

    if (showInfo) {
        AppSheet(stringResource(R.string.strict_info_title), onDismiss = { showInfo = false }) { close ->
            listOf(R.string.strict_info_permission, R.string.strict_info_force_stop, R.string.strict_info_clock).forEach {
                Text(stringResource(it), style = MaterialTheme.typography.bodyLarge)
            }
            Text(
                stringResource(R.string.strict_info_limit),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(onClick = close, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.info_close))
            }
        }
    }
}

private const val UNDO_KEY = "strict"

@Composable
private fun CheatRow(cheat: Cheat, today: Long) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val moment = Instant.ofEpochMilli(cheat.wallMs).atZone(ZoneId.systemDefault())
    val date = moment.toLocalDate()
    val day = when (date.toEpochDay()) {
        today -> stringResource(R.string.stats_today)
        today - 1 -> stringResource(R.string.stats_yesterday)
        else -> date.format(rememberShortDate())
    }
    val time = DateTimeFormatter.ofPattern(if (DateFormat.is24HourFormat(LocalContext.current)) "H:mm" else "h:mm a", appLocale())
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(cheat.type.label), style = MaterialTheme.typography.bodyLarge)
            Text(
                "$day, ${moment.format(time)}",
                style = MaterialTheme.typography.bodyMedium,
                color = muted,
            )
        }
        Text(
            stringResource(if (cheat.penalized) R.string.strict_penalty else R.string.strict_no_penalty),
            style = MaterialTheme.typography.bodyMedium,
            color = if (cheat.penalized) MaterialTheme.colorScheme.onSurface else muted,
        )
    }
}

@get:StringRes
private val CheatType.label
    get() = when (this) {
        CheatType.FORCE_STOP -> R.string.strict_force_stop
        CheatType.PERMISSION -> R.string.strict_permission
        CheatType.CLOCK -> R.string.strict_clock
    }
