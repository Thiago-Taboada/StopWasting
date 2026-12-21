package io.github.thiagotaboada.stopwasting.blocking

import android.os.SystemClock
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.rules.EmergencyRules
import kotlinx.coroutines.delay

private enum class Mode { CHOOSE, WAIT, TYPE }

/** Earns the daily emergency unlock. [onEarned] is called once the chosen challenge is done. */
@Composable
fun EmergencyScreen(available: Boolean, onBack: () -> Unit, onEarned: () -> Unit) {
    var mode by rememberSaveable { mutableStateOf(Mode.CHOOSE) }
    Column(
        modifier = Modifier
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.emergency_title), style = MaterialTheme.typography.headlineMedium)
        when {
            !available -> Text(stringResource(R.string.emergency_used_today))
            mode == Mode.CHOOSE -> {
                Text(stringResource(R.string.emergency_intro))
                Button(onClick = { mode = Mode.WAIT }) { Text(stringResource(R.string.emergency_wait)) }
                Button(onClick = { mode = Mode.TYPE }) { Text(stringResource(R.string.emergency_type)) }
            }
            mode == Mode.WAIT -> WaitChallenge(onEarned)
            else -> TypeChallenge(onEarned)
        }
        OutlinedButton(onClick = onBack) { Text(stringResource(R.string.emergency_back)) }
    }
}

@Composable
private fun WaitChallenge(onDone: () -> Unit) {
    // The wait only counts with the screen on, so it must not turn off by itself.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var startedAt by remember { mutableStateOf<Long?>(null) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    // Leaving the screen (or turning it off) restarts the countdown.
    LifecycleResumeEffect(Unit) {
        startedAt = SystemClock.elapsedRealtime()
        onPauseOrDispose { startedAt = null }
    }
    LaunchedEffect(Unit) {
        while (true) {
            now = SystemClock.elapsedRealtime()
            delay(1_000)
        }
    }
    val remaining = startedAt?.let { (EmergencyRules.WAIT_MS - (now - it)).coerceIn(0, EmergencyRules.WAIT_MS) }
        ?: EmergencyRules.WAIT_MS
    LaunchedEffect(remaining == 0L) { if (remaining == 0L) onDone() }

    Text(DateUtils.formatElapsedTime((remaining + 999) / 1_000), style = MaterialTheme.typography.displayMedium)
    Text(stringResource(R.string.emergency_wait_hint))
}

@Composable
private fun TypeChallenge(onDone: () -> Unit) {
    val target = rememberSaveable { EmergencyRules.randomText() }
    var typed by rememberSaveable { mutableStateOf("") }
    val normalized = EmergencyRules.normalize(typed)
    LaunchedEffect(normalized) { if (EmergencyRules.matches(target, typed)) onDone() }

    Text(stringResource(R.string.emergency_type_hint))
    Text(
        target.chunked(5).joinToString(" "),
        fontFamily = FontFamily.Monospace,
        style = MaterialTheme.typography.bodyLarge,
    )
    OutlinedTextField(
        value = typed,
        onValueChange = { if (EmergencyRules.acceptsEdit(typed, it)) typed = it },
        isError = !target.startsWith(normalized),
        supportingText = {
            Text(stringResource(R.string.emergency_type_progress, normalized.length, EmergencyRules.TEXT_LENGTH))
        },
        // Password type turns off suggestions, which would insert whole words at once.
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Password,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}
