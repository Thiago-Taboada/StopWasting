package io.github.thiagotaboada.stopwasting.blocking

import android.content.Intent
import android.os.Bundle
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
import io.github.thiagotaboada.stopwasting.nfc.NfcDisabledWarning
import io.github.thiagotaboada.stopwasting.nfc.NfcScanEffect
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import kotlinx.coroutines.launch

class BlockActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) { goHome() }
        setContent {
            MaterialTheme {
                BlockScreen(onGoHome = ::goHome, onUnlocked = ::finish)
            }
        }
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
}

@Composable
private fun BlockScreen(onGoHome: () -> Unit, onUnlocked: () -> Unit) {
    val context = LocalContext.current
    val tagStore = remember { TagStore(context) }
    val unlockStore = remember { UnlockStore(context) }
    val paired by tagStore.paired.collectAsState(initial = null)
    var wrongTag by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    NfcScanEffect(enabled = !paired.isNullOrEmpty()) { uid ->
        if (uid in paired.orEmpty()) {
            scope.launch {
                unlockStore.startUnlock()
                onUnlocked()
            }
        } else {
            wrongTag = true
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.block_title), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            val message = when {
                paired?.isEmpty() == true -> R.string.block_no_tags
                wrongTag -> R.string.block_wrong_tag
                else -> R.string.block_message
            }
            Text(stringResource(message), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            NfcDisabledWarning()
            Spacer(Modifier.height(32.dp))
            Button(onClick = onGoHome) {
                Text(stringResource(R.string.block_go_home))
            }
        }
    }
}
