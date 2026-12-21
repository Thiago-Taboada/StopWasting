package io.github.thiagotaboada.stopwasting.apps

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import io.github.thiagotaboada.stopwasting.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private class InstalledApp(val packageName: String, val label: String, val icon: ImageBitmap)

@Composable
fun AppListScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val store = remember { BlockedAppsStore(context) }
    val blocked by store.blocked.collectAsState(initial = emptySet())
    var apps by remember { mutableStateOf<List<InstalledApp>?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { loadLaunchableApps(context) }
    }

    Column(modifier = modifier) {
        Text(
            stringResource(R.string.apps_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(24.dp),
        )
        val loaded = apps
        if (loaded == null) {
            Text(stringResource(R.string.apps_loading), modifier = Modifier.padding(horizontal = 24.dp))
        } else {
            LazyColumn {
                items(loaded, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(bitmap = app.icon, contentDescription = null, modifier = Modifier.size(40.dp))
                        Text(app.label, modifier = Modifier.weight(1f).padding(horizontal = 16.dp))
                        Switch(
                            checked = app.packageName in blocked,
                            onCheckedChange = { scope.launch { store.setBlocked(app.packageName, it) } },
                        )
                    }
                }
            }
        }
    }
}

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
