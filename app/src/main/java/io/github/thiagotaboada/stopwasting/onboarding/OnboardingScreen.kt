package io.github.thiagotaboada.stopwasting.onboarding

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.ui.FocusScreen
import io.github.thiagotaboada.stopwasting.ui.ScreenTitle
import io.github.thiagotaboada.stopwasting.ui.SubScreen

/** The permissions step. Out of the first run it is shown alone, when a required one was taken away. */
@Composable
fun OnboardingScreen(
    status: PermissionStatus,
    onPermissionChanged: () -> Unit,
    onContinue: () -> Unit,
    step: (@Composable () -> Unit)? = null,
) {
    FocusScreen(
        top = {
            step?.invoke()
            ScreenTitle(stringResource(R.string.onboarding_title))
            Text(stringResource(R.string.onboarding_intro), style = MaterialTheme.typography.bodyLarge)
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                PermissionRows(status, onPermissionChanged)
            }
        },
        bottom = {
            Button(
                onClick = onContinue,
                enabled = status.canBlock,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text(stringResource(R.string.onboarding_continue)) }
        },
    ) {}
}

/** Permissions page in Settings: the required ones plus the recommended battery exemption. */
@Composable
fun PermissionsScreen(
    status: PermissionStatus,
    onPermissionChanged: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var unrestricted by remember { mutableStateOf(Permissions.isBatteryUnrestricted(context)) }
    LifecycleResumeEffect(Unit) {
        unrestricted = Permissions.isBatteryUnrestricted(context)
        onPauseOrDispose { }
    }
    SubScreen(stringResource(R.string.settings_permissions), onBack, modifier, spacing = 20) {
        PermissionRows(status, onPermissionChanged)
        PermissionRow(
            title = R.string.permission_battery_title,
            description = R.string.permission_battery_description,
            granted = unrestricted,
            // Opens the system list; asking directly would need a permission that Play restricts.
            onGrant = { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) },
        )
    }
}

/** Each permission is explained before its system screen opens (Play prominent disclosure). */
@Composable
private fun PermissionRows(status: PermissionStatus, onPermissionChanged: () -> Unit) {
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onPermissionChanged() }

    PermissionRow(
        title = R.string.permission_usage_title,
        description = R.string.permission_usage_description,
        granted = status.usage,
        onGrant = { openUsageAccessSettings(context) },
    )
    PermissionRow(
        title = R.string.permission_overlay_title,
        description = R.string.permission_overlay_description,
        granted = status.overlay,
        onGrant = { openOverlaySettings(context) },
    )
    PermissionRow(
        title = R.string.permission_notifications_title,
        description = R.string.permission_notifications_description,
        granted = status.notifications,
        onGrant = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
    )
}

@Composable
private fun PermissionRow(
    @StringRes title: Int,
    @StringRes description: Int,
    granted: Boolean,
    onGrant: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (granted) {
            Text(
                stringResource(R.string.permission_granted),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            Button(onClick = onGrant) { Text(stringResource(R.string.permission_grant)) }
        }
    }
}
