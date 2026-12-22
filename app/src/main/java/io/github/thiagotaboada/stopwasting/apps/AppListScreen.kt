package io.github.thiagotaboada.stopwasting.apps

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.ui.ScreenTitle
import io.github.thiagotaboada.stopwasting.ui.rememberUndo
import java.text.Normalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal class InstalledApp(val packageName: String, val label: String, val icon: ImageBitmap)

@Composable
fun AppListScreen(snackbar: SnackbarHostState, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val store = remember { BlockedAppsStore(context) }
    val stored by store.state.collectAsState(initial = null)
    val today by store.blocked.collectAsState(initial = null)
    val apps = rememberLaunchableApps()
    var query by rememberSaveable { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val undo = rememberUndo(snackbar)
    // Blocked apps go first, as they were when the screen opened, so rows don't jump under the finger.
    var firstGroup by remember { mutableStateOf<Set<String>?>(null) }
    LaunchedEffect(today != null) { if (firstGroup == null) firstGroup = today }

    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(top = 24.dp, bottom = 16.dp)) {
        item(key = "title") {
            ScreenTitle(stringResource(R.string.apps_title), Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp))
        }
        item(key = "search") { SearchField(query, onChange = { query = it }) }

        val list = stored
        val inForce = today
        val loaded = apps
        if (list == null || inForce == null || loaded == null) {
            item(key = "loading") { Loading() }
            return@LazyColumn
        }
        val row: LazyListScope.(List<InstalledApp>) -> Unit = { group ->
            items(group, key = { it.packageName }) { app ->
                val pkg = app.packageName
                AppRow(
                    app = app,
                    checked = pkg in list.wanted,
                    note = if (pkg !in list.wanted && pkg in inForce) {
                        stringResource(R.string.apps_blocked_until_tomorrow)
                    } else {
                        null
                    },
                    onToggle = { on ->
                        val wasFree = pkg !in inForce
                        when {
                            // Turning it off right away is the same as "Undo".
                            !on && undo.isOpenFor(pkg) -> undo.run()
                            !on -> scope.launch { store.release(pkg) }
                            else -> {
                                scope.launch { store.block(pkg) }
                                if (wasFree) {
                                    undo.show(pkg, resources.getString(R.string.undo_app_blocked, app.label)) {
                                        store.undoBlock(pkg)
                                    }
                                }
                            }
                        }
                    },
                )
            }
        }
        if (query.isBlank()) {
            groupedApps(loaded, firstGroup ?: inForce, row)
        } else {
            val found = loaded.matching(query)
            if (found.isEmpty()) item(key = "none") { Note(stringResource(R.string.apps_no_results)) } else row(found)
        }
    }
}

private fun LazyListScope.groupedApps(
    apps: List<InstalledApp>,
    first: Set<String>,
    rows: LazyListScope.(List<InstalledApp>) -> Unit,
) {
    val (blocked, others) = apps.partition { it.packageName in first }
    if (blocked.isNotEmpty()) {
        item(key = "blocked") { GroupTitle(stringResource(R.string.apps_blocked_section)) }
        rows(blocked)
    }
    item(key = "all") { GroupTitle(stringResource(R.string.apps_all_section)) }
    rows(others)
}

@Composable
internal fun AppRow(
    app: InstalledApp,
    checked: Boolean,
    note: String?,
    margin: Dp = 24.dp,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onToggle)
            .heightIn(min = 56.dp)
            .padding(horizontal = margin, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(bitmap = app.icon, contentDescription = null, modifier = Modifier.size(40.dp))
        Column(Modifier.weight(1f)) {
            Text(app.label, style = MaterialTheme.typography.bodyLarge)
            if (note != null) {
                Text(
                    note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
internal fun SearchField(query: String, onChange: (String) -> Unit) {
    val focus = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = onChange,
        placeholder = { Text(stringResource(R.string.apps_search)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun GroupTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp).semantics { heading() },
    )
}

@Composable
internal fun Note(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
    )
}

@Composable
internal fun Loading() {
    Row(
        Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
        Text(stringResource(R.string.apps_loading), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Every app with a launcher icon, sorted by name; null while loading. */
@Composable
internal fun rememberLaunchableApps(): List<InstalledApp>? {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<InstalledApp>?>(null) }
    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { loadLaunchableApps(context) }
    }
    return apps
}

internal fun List<InstalledApp>.matching(query: String): List<InstalledApp> =
    query.trim().searchable().let { text -> filter { it.label.searchable().contains(text) } }

/** Lowercase and without accents, so "musica" finds "Música". */
private fun String.searchable(): String =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

private fun loadLaunchableApps(context: Context): List<InstalledApp> {
    val pm = context.packageManager
    val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(launcherIntent, 0)
        .map { it.activityInfo.applicationInfo }
        .distinctBy { it.packageName }
        .filter { it.packageName != context.packageName }
        .map {
            InstalledApp(
                packageName = it.packageName,
                label = it.loadLabel(pm).toString(),
                icon = it.loadIcon(pm).toBitmap(ICON_PX, ICON_PX).asImageBitmap(),
            )
        }
        .sortedBy { it.label.lowercase() }
}

private const val ICON_PX = 96
