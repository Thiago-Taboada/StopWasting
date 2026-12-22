package io.github.thiagotaboada.stopwasting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import io.github.thiagotaboada.stopwasting.apps.AppListScreen
import io.github.thiagotaboada.stopwasting.blocking.BlockerService
import io.github.thiagotaboada.stopwasting.blocking.CheatWatcher
import io.github.thiagotaboada.stopwasting.nfc.TagsScreen
import io.github.thiagotaboada.stopwasting.onboarding.FirstRunScreen
import io.github.thiagotaboada.stopwasting.onboarding.FirstRunStore
import io.github.thiagotaboada.stopwasting.onboarding.OnboardingScreen
import io.github.thiagotaboada.stopwasting.onboarding.PermissionStatus
import io.github.thiagotaboada.stopwasting.settings.SettingsPage
import io.github.thiagotaboada.stopwasting.settings.SettingsScreen
import io.github.thiagotaboada.stopwasting.stats.StatsScreen
import io.github.thiagotaboada.stopwasting.ui.Destination
import io.github.thiagotaboada.stopwasting.ui.FloatingNavBar
import io.github.thiagotaboada.stopwasting.ui.theme.StopWastingTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var status by mutableStateOf(PermissionStatus(usage = false, overlay = false, notifications = false))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        status = PermissionStatus.of(this)
        setContent {
            StopWastingTheme { Surface(Modifier.fillMaxSize()) { Root(status, onPermissionChanged = ::refresh) } }
        }
    }

    // Permissions are granted in system screens, so they are re-read every time the user comes back.
    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        status = PermissionStatus.of(this)
        BlockerService.startIfAllowed(this)
        // Without permissions the service may not be running to notice it.
        if (!status.canBlock) lifecycleScope.launch { CheatWatcher(this@MainActivity).checkPermission() }
    }
}

private enum class Start { FIRST_RUN, PERMISSIONS, READY }

/** Decides once, at launch, what to show first; each part says when it is done. */
@Composable
private fun Root(status: PermissionStatus, onPermissionChanged: () -> Unit) {
    val context = LocalContext.current
    val firstRun = remember { FirstRunStore(context) }
    var start by rememberSaveable { mutableStateOf<Start?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        if (start == null) {
            start = when {
                firstRun.isPending() -> Start.FIRST_RUN
                !status.canBlock -> Start.PERMISSIONS
                else -> Start.READY
            }
        }
    }
    when (start) {
        null -> {}
        Start.FIRST_RUN -> FirstRunScreen(status, onPermissionChanged) {
            scope.launch { firstRun.finish() }
            start = Start.READY
        }
        Start.PERMISSIONS -> OnboardingScreen(status, onPermissionChanged, onContinue = { start = Start.READY })
        Start.READY -> MainScreen(status, onPermissionChanged)
    }
}

@Composable
private fun MainScreen(status: PermissionStatus, onPermissionChanged: () -> Unit) {
    var destination by rememberSaveable { mutableStateOf(Destination.APPS) }
    var page by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
    val snackbar = remember { SnackbarHostState() }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { if (page == null) FloatingNavBar(destination, onSelect = { destination = it }) },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (destination) {
            Destination.APPS -> AppListScreen(snackbar, modifier)
            Destination.TAGS -> TagsScreen(snackbar, modifier)
            Destination.USAGE -> StatsScreen(modifier)
            Destination.SETTINGS -> SettingsScreen(
                snackbar = snackbar,
                page = page,
                onPageChange = { page = it },
                permissions = status,
                onPermissionChanged = onPermissionChanged,
                onPairTag = { destination = Destination.TAGS },
                modifier = modifier,
            )
        }
    }
}
