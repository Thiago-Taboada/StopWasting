package io.github.thiagotaboada.stopwasting.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.away.AwayScreen
import io.github.thiagotaboada.stopwasting.away.AwayStore
import io.github.thiagotaboada.stopwasting.blocking.ProtectionStore
import io.github.thiagotaboada.stopwasting.blocking.StrictStore
import io.github.thiagotaboada.stopwasting.blocking.UnlockStore
import io.github.thiagotaboada.stopwasting.nfc.TagStore
import io.github.thiagotaboada.stopwasting.onboarding.PermissionStatus
import io.github.thiagotaboada.stopwasting.onboarding.PermissionsScreen
import io.github.thiagotaboada.stopwasting.rules.AwayRules
import io.github.thiagotaboada.stopwasting.rules.BlockSwitch
import io.github.thiagotaboada.stopwasting.rules.ConfigRules
import io.github.thiagotaboada.stopwasting.rules.EmergencyMethod
import io.github.thiagotaboada.stopwasting.rules.EmergencyMethods
import io.github.thiagotaboada.stopwasting.rules.TimerConfig
import io.github.thiagotaboada.stopwasting.rules.UnlockRules
import io.github.thiagotaboada.stopwasting.timer.LimitsScreen
import io.github.thiagotaboada.stopwasting.timer.TimerConfigStore
import io.github.thiagotaboada.stopwasting.ui.AppSheet
import io.github.thiagotaboada.stopwasting.ui.ScanFrame
import io.github.thiagotaboada.stopwasting.ui.ScreenTitle
import io.github.thiagotaboada.stopwasting.ui.rememberUndo
import io.github.thiagotaboada.stopwasting.ui.theme.ThemeMode
import io.github.thiagotaboada.stopwasting.ui.theme.ThemeStore
import java.time.LocalDate
import java.time.format.TextStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Pages opened from Settings; they hide the navigation bar. */
enum class SettingsPage { LIMITS, AWAY, STRICT, PERMISSIONS }

@Composable
fun SettingsScreen(
    snackbar: SnackbarHostState,
    page: SettingsPage?,
    onPageChange: (SettingsPage?) -> Unit,
    permissions: PermissionStatus,
    onPermissionChanged: () -> Unit,
    onPairTag: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (page) {
        SettingsPage.LIMITS -> LimitsScreen(onBack = { onPageChange(null) }, modifier)
        SettingsPage.AWAY -> AwayScreen(snackbar, onBack = { onPageChange(null) }, modifier)
        SettingsPage.STRICT -> StrictScreen(snackbar, onBack = { onPageChange(null) }, modifier)
        SettingsPage.PERMISSIONS ->
            PermissionsScreen(permissions, onPermissionChanged, onBack = { onPageChange(null) }, modifier)
        null -> SettingsHome(snackbar, permissions, onPageChange, onPairTag, modifier)
    }
}

@Composable
private fun SettingsHome(
    snackbar: SnackbarHostState,
    permissions: PermissionStatus,
    onOpen: (SettingsPage) -> Unit,
    onPairTag: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val themeStore = remember { ThemeStore(context) }
    val protection = remember { ProtectionStore(context) }
    val theme by themeStore.mode.collectAsState(initial = ThemeMode.SYSTEM)
    val methods by protection.methods.collectAsState(initial = null)
    val away by remember { AwayStore(context).state }.collectAsState(initial = null)
    val blocked by remember { BlockedAppsStore(context).blocked }.collectAsState(initial = emptySet())
    val strict by remember { StrictStore(context).switch }.collectAsState(initial = null)
    val notice by protection.notice.collectAsState(initial = true)
    val today = currentDay()
    val limits = currentLimits(today)
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    var choosingTheme by rememberSaveable { mutableStateOf(false) }
    var choosingMethods by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        ScreenTitle(stringResource(R.string.settings_title), Modifier.padding(horizontal = 24.dp))
        if (today != null) {
            BlockStatus(protection, snackbar, permissions, today, onPairTag) { onOpen(SettingsPage.PERMISSIONS) }
        }
        Column {
            SectionTitle(stringResource(R.string.settings_section_block))
            SettingsRow(
                stringResource(R.string.limits_title),
                limits?.let {
                    stringResource(R.string.settings_limits_summary, it.dailyLimit, it.unlockMinutes, it.cooldownMinutes)
                }.orEmpty(),
            ) { onOpen(SettingsPage.LIMITS) }
            SettingsRow(
                stringResource(R.string.settings_emergency),
                today?.let { methods?.available(it) }?.let { stringResource(it.summary) }.orEmpty(),
            ) { choosingMethods = true }
            val awayApps = today?.let { day ->
                away?.let { if (AwayRules.home(it, day) == null) 0 else it.apps.keys.count { app -> app in blocked } }
            }
            SettingsRow(
                stringResource(R.string.away_title),
                when (awayApps) {
                    null -> ""
                    0 -> stringResource(R.string.strict_off)
                    else -> pluralStringResource(R.plurals.away_count, awayApps, awayApps)
                },
            ) { onOpen(SettingsPage.AWAY) }
            SettingsRow(
                stringResource(R.string.strict_title),
                today?.let { strict?.isOn(it) }
                    ?.let { stringResource(if (it) R.string.strict_on else R.string.strict_off) }.orEmpty(),
            ) { onOpen(SettingsPage.STRICT) }
            SwitchRow(
                stringResource(R.string.settings_notice),
                stringResource(R.string.settings_notice_value),
                checked = notice,
            ) { scope.launch { protection.setNotice(it) } }
        }
        Column {
            SectionTitle(stringResource(R.string.settings_section_app))
            SettingsRow(stringResource(R.string.settings_theme), stringResource(theme.label)) { choosingTheme = true }
            val missing = permissions.missing
            SettingsRow(
                stringResource(R.string.settings_permissions),
                if (missing == 0) stringResource(R.string.settings_permissions_ok)
                else pluralStringResource(R.plurals.settings_permissions_missing, missing, missing),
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
                    OptionRow(stringResource(mode.label), selected = mode == theme) {
                        scope.launch { themeStore.save(mode) }
                        close()
                    }
                }
            }
        }
    }
    val current = methods
    if (choosingMethods && current != null && today != null) {
        EmergencySheet(protection, current, today, onDismiss = { choosingMethods = false })
    }
}

/** The state of blocking, with what the user can do about it. */
@Composable
private fun BlockStatus(
    store: ProtectionStore,
    snackbar: SnackbarHostState,
    permissions: PermissionStatus,
    today: Long,
    onPairTag: () -> Unit,
    onPermissions: () -> Unit,
) {
    val context = LocalContext.current
    val blocked by remember { BlockedAppsStore(context).blocked }.collectAsState(initial = null)
    val paired by remember { TagStore(context).paired }.collectAsState(initial = null)
    val stored by store.switch.collectAsState(initial = null)
    var confirmingOff by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val undo = rememberUndo(snackbar)
    val turnedOn = stringResource(R.string.undo_block_on)
    val apps = blocked?.size ?: return
    val hasTags = paired?.isNotEmpty() ?: return
    val switch = stored ?: return

    when {
        !permissions.canBlock -> StatusRow(
            lit = false,
            title = stringResource(R.string.settings_block_broken),
            detail = stringResource(
                if (permissions.usage) R.string.settings_missing_overlay else R.string.settings_missing_usage
            ),
            isError = true,
            action = { WideButton(R.string.permission_grant, onPermissions) },
        )
        !hasTags -> StatusRow(
            lit = false,
            title = stringResource(R.string.settings_no_tags),
            detail = stringResource(R.string.settings_no_tags_detail),
            action = { WideButton(R.string.tags_empty_action, onPairTag) },
        )
        else -> {
            val isOn = switch.isOn(today)
            val leaving = switch.isLeaving(today)
            val turnOn: () -> Unit = {
                scope.launch { store.save(BlockSwitch.ON) }
                // Cancelling a turn-off that hasn't started changes nothing today, so there is nothing to undo.
                if (!isOn) undo.show(SWITCH_KEY, turnedOn) { store.save(switch) }
            }
            StatusRow(
                lit = isOn && apps > 0,
                title = stringResource(if (isOn) R.string.settings_block_on else R.string.settings_block_off),
                detail = when {
                    leaving && switch.backOn != null -> stringResource(R.string.settings_off_pending_day)
                    leaving -> stringResource(R.string.settings_off_pending_until)
                    !isOn -> switch.backOn?.let { stringResource(R.string.settings_back_on, weekday(it)) }
                        ?: stringResource(R.string.settings_off_until_detail)
                    apps == 0 -> stringResource(R.string.settings_apps_none)
                    else -> pluralStringResource(R.plurals.settings_apps_count, apps, apps)
                },
                checked = isOn && !leaving,
                onToggle = { on ->
                    when {
                        on -> turnOn()
                        undo.isOpenFor(SWITCH_KEY) -> undo.run()
                        else -> confirmingOff = true
                    }
                },
                action = if (leaving) {
                    {
                        OutlinedButton(onClick = turnOn, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text(stringResource(R.string.settings_off_keep))
                        }
                    }
                } else {
                    null
                },
            )
        }
    }
    if (confirmingOff) {
        TurnOffSheet(
            backOn = weekday(today + 2),
            onConfirm = { onlyOneDay -> scope.launch { store.turnOffTomorrow(onlyOneDay) } },
            onDismiss = { confirmingOff = false },
        )
    }
}

private const val SWITCH_KEY = "block_switch"

@Composable
private fun StatusRow(
    lit: Boolean,
    title: String,
    detail: String,
    isError: Boolean = false,
    checked: Boolean = false,
    onToggle: ((Boolean) -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val name = stringResource(R.string.settings_section_block)
    Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            ScanFrame(lit, Modifier.width(56.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.run { if (isError) error else onSurfaceVariant },
                )
            }
            if (onToggle != null) {
                Switch(checked, onToggle, Modifier.semantics { contentDescription = name })
            }
        }
        action?.invoke()
    }
}

@Composable
private fun WideButton(@StringRes text: Int, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(text)) }
}

/** One calm confirmation: the wait until tomorrow is what really stops the impulse. */
@Composable
private fun TurnOffSheet(backOn: String, onConfirm: (onlyOneDay: Boolean) -> Unit, onDismiss: () -> Unit) {
    var onlyOneDay by rememberSaveable { mutableStateOf(true) }
    AppSheet(stringResource(R.string.settings_off_title), onDismiss) { close ->
        Text(
            stringResource(R.string.settings_off_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(Modifier.selectableGroup()) {
            OptionRow(
                stringResource(R.string.settings_off_day),
                onlyOneDay,
                detail = stringResource(R.string.settings_off_day_detail, backOn),
            ) { onlyOneDay = true }
            OptionRow(stringResource(R.string.settings_off_until), !onlyOneDay) { onlyOneDay = false }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WideButton(R.string.settings_off_keep, close)
            TextButton(onClick = { onConfirm(onlyOneDay); close() }) {
                Text(stringResource(R.string.settings_off_confirm))
            }
        }
    }
}

@Composable
private fun EmergencySheet(store: ProtectionStore, methods: EmergencyMethods, today: Long, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    // Its own snackbar: the one of the screen would be hidden behind the sheet.
    val snackbar = remember { SnackbarHostState() }
    val undo = rememberUndo(snackbar)
    val removed = stringResource(R.string.undo_method_removed)
    AppSheet(stringResource(R.string.settings_emergency), onDismiss) { close ->
        Column {
            EmergencyMethod.entries.forEach { method ->
                val available = method in methods.available(today)
                val isLast = available && !methods.canTurnOff(method, today)
                SwitchRow(
                    title = stringResource(method.label),
                    detail = when {
                        isLast -> stringResource(R.string.settings_emergency_last)
                        methods.wanted(method) && !available -> stringResource(R.string.settings_from_tomorrow)
                        else -> null
                    },
                    checked = methods.wanted(method),
                    enabled = !isLast,
                    margin = 0.dp,
                ) { on ->
                    if (on && undo.isOpenFor(method.name)) {
                        undo.run()
                    } else if (on) {
                        scope.launch { store.turnOn(method) }
                    } else {
                        scope.launch { store.turnOff(method) }
                        if (available) undo.show(method.name, removed) { store.undoTurnOff(method) }
                    }
                }
            }
        }
        SnackbarHost(snackbar)
        OutlinedButton(onClick = close, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.done))
        }
    }
}

private val EmergencyMethod.label
    get() = when (this) {
        EmergencyMethod.WAIT -> R.string.emergency_wait
        EmergencyMethod.TYPE -> R.string.emergency_type
    }

private val Set<EmergencyMethod>.summary
    get() = singleOrNull()?.label ?: R.string.settings_emergency_both

@Composable
private fun OptionRow(title: String, selected: Boolean, detail: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        TitleAndDetail(title, detail)
    }
}

private val ThemeMode.label
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
    }

/** The trusted day, checked every minute so pending changes show up as done after midnight. */
@Composable
internal fun currentDay(): Long? {
    val context = LocalContext.current
    val unlock by remember { UnlockStore(context).state }.collectAsState(initial = null)
    var now by remember { mutableStateOf(UnlockStore.now(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            now = UnlockStore.now(context)
        }
    }
    return unlock?.let { UnlockRules.today(it, now) }
}

/** The limits in force today, without the changes waiting for tomorrow. */
@Composable
private fun currentLimits(today: Long?): TimerConfig? {
    val context = LocalContext.current
    val config by remember { TimerConfigStore(context).state }.collectAsState(initial = null)
    return ConfigRules.effective(config ?: return null, today ?: return null)
}

@Composable
private fun weekday(day: Long): String =
    LocalDate.ofEpochDay(day).dayOfWeek.getDisplayName(TextStyle.FULL, LocalConfiguration.current.locales[0])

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
        TitleAndDetail(title, value)
        Icon(
            painterResource(R.drawable.ic_chevron),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun SwitchRow(
    title: String,
    detail: String?,
    checked: Boolean,
    enabled: Boolean = true,
    margin: Dp = 24.dp,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .heightIn(min = 56.dp)
            .padding(horizontal = margin, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TitleAndDetail(title, detail)
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
private fun RowScope.TitleAndDetail(title: String, detail: String?) {
    Column(Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        if (detail != null) {
            Text(
                detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
