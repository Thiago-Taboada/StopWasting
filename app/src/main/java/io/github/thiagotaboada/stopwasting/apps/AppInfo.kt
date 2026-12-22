package io.github.thiagotaboada.stopwasting.apps

import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(val label: String, val icon: ImageBitmap)

/** Name and icon of an installed app, or null if it isn't installed. */
@Composable
fun rememberAppInfo(packageName: String?): AppInfo? {
    val pm = LocalContext.current.packageManager
    return remember(packageName) {
        try {
            packageName?.let {
                val app = pm.getApplicationInfo(it, 0)
                AppInfo(app.loadLabel(pm).toString(), app.loadIcon(pm).toBitmap(ICON_PX, ICON_PX).asImageBitmap())
            }
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
    }
}

private const val ICON_PX = 96
