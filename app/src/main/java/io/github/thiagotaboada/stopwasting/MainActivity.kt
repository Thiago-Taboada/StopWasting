package io.github.thiagotaboada.stopwasting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.thiagotaboada.stopwasting.apps.AppListScreen
import io.github.thiagotaboada.stopwasting.blocking.BlockerService
import io.github.thiagotaboada.stopwasting.nfc.TagsScreen
import io.github.thiagotaboada.stopwasting.onboarding.OnboardingScreen
import io.github.thiagotaboada.stopwasting.onboarding.PermissionStatus
import io.github.thiagotaboada.stopwasting.stats.StatsScreen
import io.github.thiagotaboada.stopwasting.timer.TimerSettingsScreen

class MainActivity : ComponentActivity() {

    private var status by mutableStateOf(PermissionStatus(usage = false, overlay = false, notifications = false))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Scaffold { padding ->
                    if (status.allGranted) {
                        MainTabs(Modifier.padding(padding))
                    } else {
                        OnboardingScreen(status, onPermissionChanged = ::refresh, modifier = Modifier.padding(padding))
                    }
                }
            }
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
    }
}

@Composable
private fun MainTabs(modifier: Modifier = Modifier) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(modifier = modifier) {
        PrimaryTabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.tab_apps)) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.tab_tags)) })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(stringResource(R.string.tab_timer)) })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text(stringResource(R.string.tab_stats)) })
        }
        when (tab) {
            0 -> AppListScreen()
            1 -> TagsScreen()
            2 -> TimerSettingsScreen()
            else -> StatsScreen()
        }
    }
}
