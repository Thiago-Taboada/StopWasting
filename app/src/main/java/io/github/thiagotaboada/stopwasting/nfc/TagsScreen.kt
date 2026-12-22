package io.github.thiagotaboada.stopwasting.nfc

import android.text.format.DateUtils
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.rules.ClockMark
import io.github.thiagotaboada.stopwasting.rules.RecoveryRules
import io.github.thiagotaboada.stopwasting.rules.TagError
import io.github.thiagotaboada.stopwasting.rules.TagFlow
import io.github.thiagotaboada.stopwasting.rules.TagRules
import io.github.thiagotaboada.stopwasting.ui.AppSheet
import io.github.thiagotaboada.stopwasting.ui.CountdownFrame
import io.github.thiagotaboada.stopwasting.ui.FrameContent
import io.github.thiagotaboada.stopwasting.ui.InfoSheet
import io.github.thiagotaboada.stopwasting.ui.ScanFrame
import io.github.thiagotaboada.stopwasting.ui.ScreenTitle
import io.github.thiagotaboada.stopwasting.ui.StepMeter
import io.github.thiagotaboada.stopwasting.ui.WrapRow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TagsScreen(snackbar: SnackbarHostState, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { TagStore(context) }
    val stored by store.paired.collectAsState(initial = null)
    val recovery by store.recovery.collectAsState(initial = null)
    var flow by remember { mutableStateOf<TagFlow>(TagFlow.Idle) }
    var error by remember { mutableStateOf<TagError?>(null) }
    var showInfo by rememberSaveable { mutableStateOf(false) }
    var confirmLost by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val foundMessage = stringResource(R.string.tags_lost_found)

    val paired = stored ?: return
    val start: (TagFlow) -> Unit = { flow = it; error = null }

    NfcScanEffect(enabled = flow != TagFlow.Idle || recovery != null) { uid ->
        // A paired tag turned up, so it isn't lost.
        if (recovery != null && uid in paired) {
            scope.launch {
                store.cancelRecovery()
                snackbar.showSnackbar(foundMessage)
            }
        }
        if (flow == TagFlow.Idle) return@NfcScanEffect
        val result = TagRules.onScan(flow, uid, paired)
        flow = result.flow
        error = result.error
        if (result.paired != paired) scope.launch { store.save(result.paired) }
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScreenTitle(stringResource(R.string.tags_title), onInfo = { showInfo = true }.takeIf { paired.isNotEmpty() })
            val mark = recovery
            when {
                paired.isEmpty() -> NoTags(onPair = { start(TagRules.startAdd(paired)) })
                mark != null -> LostTags(mark, onConfirm = { scope.launch { store.finishRecovery() } })
                else -> PairedTags(paired, start, onLost = { confirmLost = true })
            }
        }
    }

    if (flow != TagFlow.Idle) ScanSheet(flow, error, paired, onCancel = { start(TagFlow.Idle) })
    if (confirmLost) {
        ConfirmLostSheet(onConfirm = { scope.launch { store.startRecovery() } }, onDismiss = { confirmLost = false })
    }
    if (showInfo) {
        InfoSheet(
            title = stringResource(R.string.tags_info_title),
            points = listOf(
                stringResource(R.string.tags_info_one) to stringResource(R.string.tags_info_one_body),
                stringResource(R.string.tags_info_none) to stringResource(R.string.tags_info_none_body),
            ),
            onDismiss = { showInfo = false },
        )
    }
}

@Composable
private fun PairedTags(paired: List<String>, onStart: (TagFlow) -> Unit, onLost: () -> Unit) {
    paired.forEachIndexed { index, uid ->
        val name = stringResource(tagName(index))
        val removable = TagRules.canRemove(paired)
        val action = stringResource(
            if (removable) R.string.tags_remove_named else R.string.tags_replace_named, name.lowercase(),
        )
        WrapRow(
            minTextWidth = 176.sp,
            controls = {
                OutlinedButton(
                    onClick = { onStart(TagRules.startRemove(uid, paired)) },
                    modifier = Modifier.semantics { contentDescription = action },
                ) { Text(stringResource(if (removable) R.string.tags_remove else R.string.tags_replace)) }
            },
        ) {
            Text(name, style = MaterialTheme.typography.titleMedium)
            Muted(stringResource(R.string.tags_id, uid), MaterialTheme.typography.bodySmall)
        }
    }
    if (TagRules.canAdd(paired)) {
        Button(onClick = { onStart(TagRules.startAdd(paired)) }) { Text(stringResource(R.string.tags_add)) }
    }
    // Pulled left so its text lines up with the margin.
    TextButton(onClick = onLost, modifier = Modifier.offset(x = (-12).dp)) {
        Text(stringResource(R.string.tags_recovery_start))
    }
}

@Composable
private fun ColumnScope.Centered(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.weight(1f).fillMaxWidth(),
        Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        Alignment.CenterHorizontally,
        content,
    )
}

@Composable
private fun ColumnScope.NoTags(onPair: () -> Unit) = Centered {
    ScanFrame(lit = false, Modifier.width(120.dp), FrameContent.NONE)
    Text(stringResource(R.string.tags_empty_title), style = MaterialTheme.typography.titleMedium)
    Muted(stringResource(R.string.tags_empty), centered = true)
    Button(onClick = onPair) { Text(stringResource(R.string.tags_empty_action)) }
}

/** The 24 h countdown and, when it is over, the button that forgets the tags and releases the apps. */
@Composable
private fun ColumnScope.LostTags(mark: ClockMark, onConfirm: () -> Unit) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(UnlockStore.now(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            now = UnlockStore.now(context)
            delay(1_000)
        }
    }
    val remaining = RecoveryRules.remainingMs(mark, now)
    val ready = remaining == 0L
    Centered {
        CountdownFrame(
            DateUtils.formatElapsedTime((remaining + 999) / 1_000),
            lit = ready,
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            stringResource(if (ready) R.string.tags_lost_ready_title else R.string.tags_lost_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Muted(
            stringResource(if (ready) R.string.tags_recovery_ready else R.string.tags_recovery_pending),
            MaterialTheme.typography.bodyLarge,
            centered = true,
        )
    }
    if (ready) {
        Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.tags_recovery_finish))
        }
    }
}

@Composable
private fun ConfirmLostSheet(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AppSheet(stringResource(R.string.tags_lost_confirm_title), onDismiss) { close ->
        Muted(stringResource(R.string.tags_lost_confirm_body), MaterialTheme.typography.bodyLarge)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onConfirm(); close() }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.tags_lost_confirm_action))
            }
            TextButton(onClick = close) { Text(stringResource(R.string.tags_cancel)) }
        }
    }
}

/** Every scan of this screen happens here: what to scan, the error if any, and a way out. */
@Composable
private fun ScanSheet(flow: TagFlow, error: TagError?, paired: List<String>, onCancel: () -> Unit) {
    val context = LocalContext.current
    val nfcEnabled = rememberNfcEnabled()
    AppSheet(scanTitle(flow, paired), onDismiss = onCancel) { close ->
        flow.step(paired)?.let { StepMeter(it, total = 2) }
        Column(
            Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
            Arrangement.spacedBy(12.dp),
            Alignment.CenterHorizontally,
        ) {
            val width = (160 / LocalDensity.current.fontScale).coerceIn(112f, 160f)
            ScanFrame(nfcEnabled, Modifier.width(width.dp), if (nfcEnabled) FrameContent.TAG else FrameContent.NONE)
            Text(
                stringResource(if (nfcEnabled) flow.prompt(paired) else R.string.tags_nfc_off),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            if (error != null) {
                Text(
                    stringResource(error.message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
            if (!nfcEnabled) {
                Button(onClick = { openNfcSettings(context) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.nfc_open_settings))
                }
            }
            TextButton(onClick = close) { Text(stringResource(R.string.tags_cancel)) }
        }
    }
}

@Composable
private fun Muted(
    text: String,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    centered: Boolean = false,
) {
    Text(
        text,
        style = style,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = if (centered) TextAlign.Center else null,
    )
}

@StringRes
private fun tagName(index: Int) = if (index == 0) R.string.tags_main else R.string.tags_spare

@Composable
private fun scanTitle(flow: TagFlow, paired: List<String>): String = when (flow) {
    is TagFlow.AwaitingAuthToRemove ->
        stringResource(R.string.tags_remove_named, stringResource(tagName(paired.indexOf(flow.uid))).lowercase())
    TagFlow.AwaitingAuthToReplace, is TagFlow.AwaitingReplacement -> stringResource(R.string.tags_scan_title_replace)
    else -> stringResource(R.string.tags_add)
}

/** Which of the two scans this is, or null when a single one is enough. */
private fun TagFlow.step(paired: List<String>): Int? = when (this) {
    TagFlow.AwaitingAuthToAdd, TagFlow.AwaitingAuthToReplace -> 1
    TagFlow.AwaitingNewTag -> 2.takeIf { paired.isNotEmpty() }
    is TagFlow.AwaitingReplacement -> 2
    is TagFlow.AwaitingAuthToRemove, TagFlow.Idle -> null
}

@StringRes
private fun TagFlow.prompt(paired: List<String>): Int = when (this) {
    TagFlow.AwaitingAuthToAdd -> R.string.tags_prompt_auth
    is TagFlow.AwaitingAuthToRemove -> R.string.tags_prompt_remove
    TagFlow.AwaitingAuthToReplace -> R.string.tags_prompt_replace_auth
    TagFlow.AwaitingNewTag, is TagFlow.AwaitingReplacement, TagFlow.Idle ->
        if (paired.isEmpty()) R.string.tags_prompt_first else R.string.tags_prompt_new
}

private val TagError.message
    get() = when (this) {
        TagError.NOT_PAIRED -> R.string.tags_error_not_paired
        TagError.ALREADY_PAIRED -> R.string.tags_error_already_paired
        TagError.LIMIT_REACHED -> R.string.tags_error_limit
    }
