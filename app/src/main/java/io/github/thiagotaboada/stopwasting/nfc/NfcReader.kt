package io.github.thiagotaboada.stopwasting.nfc

import android.content.Context
import android.content.Intent
import android.nfc.NfcAdapter
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

private const val READER_FLAGS = NfcAdapter.FLAG_READER_NFC_A or
    NfcAdapter.FLAG_READER_NFC_B or
    NfcAdapter.FLAG_READER_NFC_F or
    NfcAdapter.FLAG_READER_NFC_V or
    NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK

// Time the tag must be away from the phone before it can be read again.
private const val IGNORE_DEBOUNCE_MS = 1_000

/**
 * Reads tag UIDs while the screen is in front and [enabled] is true. Reader mode only works in a
 * resumed activity, so it is turned on at every resume and off at every pause.
 */
@Composable
fun NfcScanEffect(enabled: Boolean, onTag: (String) -> Unit) {
    val activity = LocalActivity.current ?: return
    val currentOnTag by rememberUpdatedState(onTag)
    LifecycleResumeEffect(enabled) {
        val adapter = NfcAdapter.getDefaultAdapter(activity)
        if (enabled && adapter != null) {
            adapter.enableReaderMode(
                activity,
                { tag ->
                    // While the tag stays near the phone, Android would read it again and, once
                    // this screen closes, open its own "new tag scanned" screen. This stops both.
                    adapter.ignore(tag, IGNORE_DEBOUNCE_MS, null, null)
                    activity.runOnUiThread { currentOnTag(tag.id.toHex()) }
                },
                READER_FLAGS,
                null,
            )
        }
        onPauseOrDispose { adapter?.disableReaderMode(activity) }
    }
}

/** Whether NFC is on, read again at every resume because it changes in the system settings. */
@Composable
fun rememberNfcEnabled(): Boolean {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        enabled = NfcAdapter.getDefaultAdapter(context)?.isEnabled == true
        onPauseOrDispose { }
    }
    return enabled
}

fun openNfcSettings(context: Context) = context.startActivity(Intent(Settings.ACTION_NFC_SETTINGS))

private fun ByteArray.toHex(): String = joinToString("") { "%02X".format(it) }
