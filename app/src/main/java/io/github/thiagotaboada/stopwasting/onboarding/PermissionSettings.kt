package io.github.thiagotaboada.stopwasting.onboarding

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri
import androidx.core.os.bundleOf

/** Opens this app's own usage access page, or the whole list on phones without that page. */
fun openUsageAccessSettings(context: Context) {
    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).highlighting(context.packageName)
    try {
        context.startActivity(Intent(intent).setData("package:${context.packageName}".toUri()))
    } catch (_: ActivityNotFoundException) {
        context.startActivity(intent)
    }
}

/** Since Android 11 this always opens the whole list, so it asks to scroll to this app. */
fun openOverlaySettings(context: Context) = context.startActivity(
    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}".toUri())
        .highlighting(context.packageName)
)

/** Undocumented extras of the Settings app: it scrolls to that row, or ignores them and shows the list. */
private fun Intent.highlighting(key: String): Intent =
    putExtra(ARGS_KEY, key).putExtra(":settings:show_fragment_args", bundleOf(ARGS_KEY to key))

private const val ARGS_KEY = ":settings:fragment_args_key"
