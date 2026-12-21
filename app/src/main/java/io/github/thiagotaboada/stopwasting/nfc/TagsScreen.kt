package io.github.thiagotaboada.stopwasting.nfc

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.rules.TagError
import io.github.thiagotaboada.stopwasting.rules.TagFlow
import io.github.thiagotaboada.stopwasting.rules.TagRules
import kotlinx.coroutines.launch

@Composable
fun TagsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { TagStore(context) }
    val paired by store.paired.collectAsState(initial = emptyList())
    var flow by remember { mutableStateOf<TagFlow>(TagFlow.Idle) }
    var error by remember { mutableStateOf<TagError?>(null) }
    val scope = rememberCoroutineScope()

    NfcScanEffect(enabled = flow != TagFlow.Idle) { uid ->
        val result = TagRules.onScan(flow, uid, paired)
        flow = result.flow
        error = result.error
        if (result.paired != paired) scope.launch { store.save(result.paired) }
    }

    Column(modifier = modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.tags_title), style = MaterialTheme.typography.headlineMedium)
        NfcDisabledWarning()

        if (paired.isEmpty()) Text(stringResource(R.string.tags_empty))
        paired.forEachIndexed { index, uid ->
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(if (index == 0) R.string.tags_main else R.string.tags_spare),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(uid, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedButton(
                    onClick = { flow = TagRules.startRemove(uid); error = null },
                    enabled = flow == TagFlow.Idle,
                ) { Text(stringResource(R.string.tags_remove)) }
            }
        }

        if (flow == TagFlow.Idle) {
            if (TagRules.canAdd(paired)) {
                Button(onClick = { flow = TagRules.startAdd(paired); error = null }) {
                    Text(stringResource(R.string.tags_add))
                }
            }
        } else {
            Text(stringResource(promptFor(flow)), style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { flow = TagFlow.Idle; error = null }) {
                Text(stringResource(R.string.tags_cancel))
            }
        }

        error?.let { Text(stringResource(messageFor(it)), color = MaterialTheme.colorScheme.error) }
    }
}

private fun promptFor(flow: TagFlow): Int = when (flow) {
    TagFlow.AwaitingNewTag -> R.string.tags_prompt_new
    TagFlow.AwaitingAuthToAdd, is TagFlow.AwaitingAuthToRemove -> R.string.tags_prompt_auth
    TagFlow.Idle -> error("No prompt while idle")
}

private fun messageFor(error: TagError): Int = when (error) {
    TagError.NOT_PAIRED -> R.string.tags_error_not_paired
    TagError.ALREADY_PAIRED -> R.string.tags_error_already_paired
    TagError.LIMIT_REACHED -> R.string.tags_error_limit
}
