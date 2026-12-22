package io.github.thiagotaboada.stopwasting.away

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.apps.AppRow
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.apps.InstalledApp
import io.github.thiagotaboada.stopwasting.apps.rememberAppInfo
import io.github.thiagotaboada.stopwasting.rules.AwayRules
import io.github.thiagotaboada.stopwasting.rules.Home
import io.github.thiagotaboada.stopwasting.settings.currentDay
import io.github.thiagotaboada.stopwasting.ui.AppSheet
import io.github.thiagotaboada.stopwasting.ui.InfoSheet
import io.github.thiagotaboada.stopwasting.ui.SubScreen
import io.github.thiagotaboada.stopwasting.ui.WrapRow
import io.github.thiagotaboada.stopwasting.ui.rememberUndo
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

private enum class Problem(@StringRes val text: Int, @StringRes val fix: Int?) {
    PERMISSION(R.string.away_no_permission, R.string.permission_grant),
    DISABLED(R.string.away_location_off, R.string.away_open_settings),
    NOT_FOUND(R.string.away_not_found, null),
}

@Composable
fun AwayScreen(snackbar: SnackbarHostState, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val store = remember { AwayStore(context) }
    val locator = remember { Locator(context) }
    val stored by store.state.collectAsState(initial = null)
    val blocked by remember { BlockedAppsStore(context).blocked }.collectAsState(initial = null)
    val today = currentDay()
    var hasPermission by remember { mutableStateOf(locator.hasPermission()) }
    var problem by rememberSaveable { mutableStateOf<Problem?>(null) }
    var searching by remember { mutableStateOf(false) }
    var explaining by rememberSaveable { mutableStateOf(false) }
    var changing by rememberSaveable { mutableStateOf(false) }
    var showInfo by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val undo = rememberUndo(snackbar)

    // The user may come back from the system settings with the problem solved.
    LifecycleResumeEffect(Unit) {
        hasPermission = locator.hasPermission()
        if (problem == Problem.PERMISSION && hasPermission || problem == Problem.DISABLED && locator.isEnabled()) {
            problem = null
        }
        onPauseOrDispose { }
    }

    fun saveHome() {
        if (!locator.isEnabled()) {
            problem = Problem.DISABLED
            return
        }
        problem = null
        searching = true
        scope.launch {
            val place = locator.findHome()
            if (place == null) problem = Problem.NOT_FOUND else store.setHome(place)
            searching = false
        }
    }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        hasPermission = locator.hasPermission()
        if (hasPermission) saveHome() else problem = Problem.PERMISSION
    }
    val onAtHome: () -> Unit = { if (hasPermission) saveHome() else explaining = true }

    SubScreen(stringResource(R.string.away_title), onBack, modifier, onInfo = { showInfo = true }, spacing = 20) {
        val state = stored ?: return@SubScreen
        val apps = blocked ?: return@SubScreen
        val day = today ?: return@SubScreen
        val home = AwayRules.home(state, day)
        val shownProblem = problem ?: Problem.PERMISSION.takeIf { home != null && !hasPermission }

        if (home == null) {
            Text(stringResource(R.string.away_intro), style = MaterialTheme.typography.bodyLarge)
            Button(
                onClick = onAtHome,
                enabled = !searching,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) { Text(stringResource(if (searching) R.string.away_searching else R.string.away_set_home)) }
        } else {
            HomeRow(home, isNextPending = state.next?.let { day < it.fromDay } == true, searching) { changing = true }
        }
        if (shownProblem != null) {
            ProblemNote(shownProblem) {
                context.openFix(shownProblem)
            }
        }
        if (home != null) {
            Column {
                Text(
                    stringResource(R.string.away_apps),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() },
                )
                if (apps.isEmpty()) {
                    Text(
                        stringResource(R.string.settings_apps_none),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val free = AwayRules.freeApps(state, day)
                apps.map { pkg -> pkg to rememberAppInfo(pkg) }
                    .mapNotNull { (pkg, info) -> info?.let { InstalledApp(pkg, it.label, it.icon) } }
                    .sortedBy { it.label.lowercase() }
                    .forEach { app ->
                        val pkg = app.packageName
                        val chosen = pkg in state.apps
                        AppRow(
                            app = app,
                            checked = chosen,
                            note = if (chosen && pkg !in free) stringResource(R.string.settings_from_tomorrow) else null,
                            margin = 0.dp,
                        ) { on ->
                            when {
                                on && undo.isOpenFor(pkg) -> undo.run()
                                on -> scope.launch { store.free(pkg) }
                                else -> {
                                    scope.launch { store.unfree(pkg) }
                                    if (pkg in free) {
                                        undo.show(pkg, resources.getString(R.string.undo_away_app, app.label)) {
                                            store.undoUnfree(pkg)
                                        }
                                    }
                                }
                            }
                        }
                    }
            }
        }
    }

    // Shown before the system asks (Play prominent disclosure).
    if (explaining) {
        AppSheet(stringResource(R.string.away_permission_title), onDismiss = { explaining = false }) { close ->
            Muted(R.string.away_permission_body)
            Muted(R.string.away_permission_choice)
            SheetActions(
                R.string.onboarding_continue, { askPermission.launch(Locator.PERMISSIONS); close() },
                R.string.not_now, close,
            )
        }
    }
    if (changing) {
        AppSheet(stringResource(R.string.away_change_title), onDismiss = { changing = false }) { close ->
            Muted(R.string.away_change_body)
            SheetActions(
                R.string.away_set_home, { onAtHome(); close() },
                R.string.away_forget, { scope.launch { store.forgetHome() }; close() },
            )
        }
    }
    if (showInfo) {
        InfoSheet(
            title = stringResource(R.string.away_info_title),
            points = listOf(
                stringResource(R.string.away_info_far) to stringResource(R.string.away_info_far_body),
                stringResource(R.string.away_info_unsure) to stringResource(R.string.away_info_unsure_body),
                stringResource(R.string.away_info_location) to stringResource(R.string.away_info_location_body),
            ),
            onDismiss = { showInfo = false },
        )
    }
}

private fun Context.openFix(problem: Problem) = startActivity(
    if (problem == Problem.DISABLED) Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
    // After a refusal Android may not ask again, so it is granted from the app's own page.
    else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
)

@Composable
private fun HomeRow(home: Home, isNextPending: Boolean, searching: Boolean, onChange: () -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val date = remember(home, locale) {
        LocalDate.ofEpochDay(home.fromDay).format(DateTimeFormatter.ofPattern("d MMM", locale))
    }
    WrapRow(
        controls = {
            TextButton(onClick = onChange, enabled = !searching) { Text(stringResource(R.string.away_change)) }
        },
    ) {
        Text(stringResource(R.string.away_home_saved), style = MaterialTheme.typography.bodyLarge)
        Text(
            when {
                searching -> stringResource(R.string.away_searching)
                isNextPending -> stringResource(R.string.away_change_tomorrow)
                else -> date
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProblemNote(problem: Problem, onFix: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(problem.text),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (problem.fix != null) {
            OutlinedButton(onClick = onFix, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(problem.fix))
            }
        }
    }
}

@Composable
private fun SheetActions(@StringRes main: Int, onMain: () -> Unit, @StringRes other: Int, onOther: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(onClick = onMain, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(stringResource(main)) }
        TextButton(onClick = onOther) { Text(stringResource(other)) }
    }
}

@Composable
private fun Muted(@StringRes text: Int) {
    Text(
        stringResource(text),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
