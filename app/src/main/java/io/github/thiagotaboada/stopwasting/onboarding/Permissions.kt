package io.github.thiagotaboada.stopwasting.onboarding

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings

data class PermissionStatus(val usage: Boolean, val overlay: Boolean, val notifications: Boolean) {
    /** Blocking works without notifications; they only show the notice and the status. */
    val canBlock get() = usage && overlay
    val missing get() = listOf(usage, overlay, notifications).count { !it }

    companion object {
        fun of(context: Context) = PermissionStatus(
            usage = Permissions.hasUsageAccess(context),
            overlay = Permissions.canDrawOverlays(context),
            notifications = Permissions.hasNotifications(context),
        )
    }
}

object Permissions {

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(AppOpsManager::class.java)
        return appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        ) == AppOpsManager.MODE_ALLOWED
    }

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun hasNotifications(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Recommended, not required: some phones stop the service to save battery. */
    fun isBatteryUnrestricted(context: Context): Boolean =
        context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName)
}
