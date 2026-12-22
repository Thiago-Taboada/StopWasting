package io.github.thiagotaboada.stopwasting.blocking

import android.os.SystemClock
import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.rules.EmergencyMethod
import io.github.thiagotaboada.stopwasting.rules.EmergencyRules
import io.github.thiagotaboada.stopwasting.rules.TypingProgress
import io.github.thiagotaboada.stopwasting.ui.CountdownFrame
import io.github.thiagotaboada.stopwasting.ui.FocusScreen
import io.github.thiagotaboada.stopwasting.ui.InfoSheet
import io.github.thiagotaboada.stopwasting.ui.ScreenTitle
import kotlinx.coroutines.delay

private enum class Mode { CHOOSE, WAIT, TYPE }

/** Earns the daily emergency unlock. [onEarned] is called once the chosen challenge is done. */
@Composable
fun EmergencyScreen(methods: Set<EmergencyMethod>, onBack: () -> Unit, onEarned: () -> Unit) {
    // With a single method there is nothing to choose.
    val first = when (methods.singleOrNull()) {
        EmergencyMethod.WAIT -> Mode.WAIT
        EmergencyMethod.TYPE -> Mode.TYPE
        null -> Mode.CHOOSE
    }
    var mode by rememberSaveable { mutableStateOf(first) }
    // Kept here so going back to choose doesn't lose what was already typed.
    val text = rememberSaveable { EmergencyRules.randomText() }
    var doneBlocks by rememberSaveable { mutableIntStateOf(0) }
    val back = { if (mode == first) onBack() else mode = first }

    BackHandler(onBack = back)
    when (mode) {
        Mode.CHOOSE -> ChooseScreen(onWait = { mode = Mode.WAIT }, onType = { mode = Mode.TYPE }, onBack = onBack)
        Mode.WAIT -> WaitScreen(onBack = back, onDone = onEarned)
        Mode.TYPE -> TypeScreen(text, doneBlocks, { doneBlocks = it }, onBack = back, onDone = onEarned)
    }
}

@Composable
private fun ChooseScreen(onWait: () -> Unit, onType: () -> Unit, onBack: () -> Unit) {
    var showInfo by rememberSaveable { mutableStateOf(false) }
    FocusScreen(
        top = {
            ScreenTitle(stringResource(R.string.emergency_title), onInfo = { showInfo = true })
            Text(
                stringResource(R.string.emergency_intro),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        bottom = {
            WideButton(R.string.emergency_wait, onWait)
            WideButton(R.string.emergency_type, onType)
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        },
    ) {}
    if (showInfo) {
        InfoSheet(
            title = stringResource(R.string.emergency_info_title),
            points = listOf(
                stringResource(R.string.emergency_info_free) to stringResource(R.string.emergency_info_free_body),
                stringResource(R.string.emergency_info_after) to stringResource(R.string.emergency_info_after_body),
            ),
            onDismiss = { showInfo = false },
        )
    }
}

@Composable
private fun WideButton(@StringRes text: Int, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(stringResource(text), textAlign = TextAlign.Center)
    }
}

@Composable
private fun WaitScreen(onBack: () -> Unit, onDone: () -> Unit) {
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

    FocusScreen(
        top = { ScreenTitle(stringResource(R.string.emergency_title)) },
        bottom = {
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.back))
            }
        },
    ) {
        CountdownFrame(DateUtils.formatElapsedTime((remaining + 999) / 1_000))
        Text(
            stringResource(R.string.emergency_wait_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TypeScreen(
    text: String,
    doneBlocks: Int,
    onDoneBlocks: (Int) -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    var progress by remember { mutableStateOf(TypingProgress(doneBlocks)) }
    LaunchedEffect(progress.doneBlocks) {
        onDoneBlocks(progress.doneBlocks)
        if (progress.isComplete) onDone()
    }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    FocusScreen(
        top = {
            ScreenTitle(stringResource(R.string.emergency_title))
            if (!progress.isComplete) CurrentBlock(text, progress)
            BlockField(text, progress, Modifier.focusRequester(focus)) { progress = EmergencyRules.type(text, progress, it) }
        },
        bottom = { TextButton(onClick = onBack) { Text(stringResource(R.string.back)) } },
    ) {}
}

private val BlockStyle = TextStyle(
    fontFamily = FontFamily.Monospace, fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = 0.08.em,
)

/** The block to copy, with what is already right in the accent color, and the next two below. */
@Composable
private fun CurrentBlock(text: String, progress: TypingProgress) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val block = EmergencyRules.block(text, progress.doneBlocks)
    val right = block.commonPrefixWith(progress.typed).length
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            stringResource(R.string.emergency_block, progress.doneBlocks + 1, EmergencyRules.BLOCKS),
            style = MaterialTheme.typography.labelMedium,
            color = muted,
        )
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(MaterialTheme.colorScheme.primary)) { append(block.take(right)) }
                append(block.drop(right))
            },
            style = BlockStyle,
            // Spelled out, or the screen reader would try to say it as a word.
            modifier = Modifier.semantics { contentDescription = block.toList().joinToString(" ") },
        )
        Text(
            (1..2).joinToString("  ") { EmergencyRules.block(text, progress.doneBlocks + it) },
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace, letterSpacing = 0.08.em),
            color = muted,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

@Composable
private fun BlockField(text: String, progress: TypingProgress, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    val label = stringResource(R.string.emergency_field)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = progress.typed,
            onValueChange = onChange,
            singleLine = true,
            isError = progress.pasteRejected ||
                !EmergencyRules.block(text, progress.doneBlocks).startsWith(progress.typed),
            supportingText = if (progress.pasteRejected) {
                { Text(stringResource(R.string.emergency_no_paste)) }
            } else {
                null
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace, letterSpacing = 0.08.em),
            // Password type turns off suggestions, which would insert whole words at once.
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Password,
            ),
            modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        )
        LinearProgressIndicator(
            progress = { progress.charsDone.toFloat() / EmergencyRules.TEXT_LENGTH },
            modifier = Modifier.fillMaxWidth(),
            drawStopIndicator = {},
        )
        Text(
            stringResource(R.string.emergency_type_progress, progress.charsDone, EmergencyRules.TEXT_LENGTH),
            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
