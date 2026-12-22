package io.github.thiagotaboada.stopwasting.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import io.github.thiagotaboada.stopwasting.onboarding.PermissionsScreen
import io.github.thiagotaboada.stopwasting.onboarding.PermissionStatus
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.TimerConfig
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import io.github.thiagotaboada.stopwasting.timer.LimitsScreen
import io.github.thiagotaboada.stopwasting.timer.TimerConfigStore
import io.github.thiagotaboada.stopwasting.ui.AppSheet
import io.github.thiagotaboada.stopwasting.ui.ScanFrame
import io.github.thiagotaboada.stopwasting.ui.theme.ThemeMode
import io.github.thiagotaboada.stopwasting.ui.theme.ThemeStore
import kotlinx.coroutines.launch

/** Pages opened from Settings; they hide the navigation bar. */
enum class SettingsPage { LIMITS, PERMISSIONS }

@Composable
fun SettingsScreen(
    page: SettingsPage?,
    onPageChange: (SettingsPage?) -> Unit,
    permissions: PermissionStatus,
    onPermissionChanged: () -> Unit,
    onPairTag: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (page) {
        SettingsPage.LIMITS -> LimitsScreen(onBack = { onPageChange(null) }, modifier)
        SettingsPage.PERMISSIONS ->
            PermissionsScreen(permissions, onPermissionChanged, onBack = { onPageChange(null) }, modifier)
        null -> SettingsHome(onPageChange, onPairTag, modifier)
    }
}

@Composable
private fun SettingsHome(onOpen: (SettingsPage) -> Unit, onPairTag: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val themeStore = remember { ThemeStore(context) }
    val theme by themeStore.mode.collectAsState(initial = ThemeMode.SYSTEM)
    val blocked by remember { BlockedAppsStore(context).blocked }.collectAsState(initial = null)
    val paired by remember { TagStore(context).paired }.collectAsState(initial = null)
    val noTags = paired?.isEmpty() == true
    val limits = currentLimits()
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    var choosingTheme by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 24.dp).semantics { heading() },
        )
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val count = blocked?.size
            ScanFrame(lit = count != 0 && !noTags, modifier = Modifier.width(56.dp))
            Column {
                Text(
                    stringResource(if (noTags) R.string.settings_no_tags else R.string.settings_block_on),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (count != null) {
                    Text(
                        when {
                            noTags -> stringResource(R.string.settings_no_tags_detail)
                            count == 0 -> stringResource(R.string.settings_apps_none)
                            else -> pluralStringResource(R.plurals.settings_apps_count, count, count)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (noTags) {
            Button(
                onClick = onPairTag,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).heightIn(min = 48.dp),
            ) { Text(stringResource(R.string.tags_empty_action)) }
        }
        Column {
            SectionTitle(stringResource(R.string.settings_section_block))
            SettingsRow(
                stringResource(R.string.limits_title),
                limits?.let {
                    stringResource(R.string.settings_limits_summary, it.dailyLimit, it.unlockMinutes, it.cooldownMinutes)
                }.orEmpty(),
            ) { onOpen(SettingsPage.LIMITS) }
        }
        Column {
            SectionTitle(stringResource(R.string.settings_section_app))
            SettingsRow(stringResource(R.string.settings_theme), stringResource(theme.label)) { choosingTheme = true }
            // Without the required permissions the app shows the onboarding instead of this screen.
            SettingsRow(
                stringResource(R.string.settings_permissions),
                stringResource(R.string.settings_permissions_ok),
            ) { onOpen(SettingsPage.PERMISSIONS) }
        }
        Text(
            stringResource(R.string.settings_footer, version),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        )
    }

    if (choosingTheme) {
        AppSheet(stringResource(R.string.settings_theme), onDismiss = { choosingTheme = false }) { close ->
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = mode == theme, role = Role.RadioButton) {
                                scope.launch { themeStore.save(mode) }
                                close()
                            }
                            .heightIn(min = 56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        RadioButton(selected = mode == theme, onClick = null)
                        Text(stringResource(mode.label), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

private val ThemeMode.label
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }

/** The limits in force today, without the changes waiting for tomorrow. */
@Composable
private fun currentLimits(): TimerConfig? {
    val context = LocalContext.current
    val config by remember { TimerConfigStore(context).state }.collectAsState(initial = null)
    val unlock by remember { UnlockStore(context).state }.collectAsState(initial = null)
    return ConfigRules.effective(config ?: return null, UnlockRules.today(unlock ?: return null, UnlockStore.now(context)))
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp).semantics { heading() },
    )
}

@Composable
private fun SettingsRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
