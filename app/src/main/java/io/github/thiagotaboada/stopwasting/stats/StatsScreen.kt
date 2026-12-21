package io.github.thiagotaboada.stopwasting.stats

import android.content.pm.PackageManager
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.rules.PeriodCounts
import io.github.thiagotaboada.stopwasting.rules.StatsRules
import java.time.LocalDate
import java.time.format.TextStyle

@Composable
fun StatsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember { StatsRepository(context) }
    val today = remember { StatsRepository.today() }
    // Two weeks: this one and the one to compare with.
    val usage by remember { repo.usageSince(today - 13) }.collectAsState(initial = null)
    val events by remember { repo.eventsSince(today - 13) }.collectAsState(initial = null)
    val blocked by remember { BlockedAppsStore(context).blocked }.collectAsState(initial = null)
    LaunchedEffect(Unit) { repo.snapshot() }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.stats_title), style = MaterialTheme.typography.headlineMedium)
        val summary = StatsRules.summarize(usage ?: return, events ?: return, blocked ?: return, today)

        Text(
            stringResource(R.string.stats_week_total, formatDuration(summary.thisWeekMs)),
            style = MaterialTheme.typography.titleMedium,
        )
        StatsRules.percentChange(summary.thisWeekMs, summary.lastWeekMs)?.let { change ->
            val text = when {
                change > 0 -> stringResource(R.string.stats_change_more, change)
                change < 0 -> stringResource(R.string.stats_change_less, -change)
                else -> stringResource(R.string.stats_change_same)
            }
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
        DayBars(summary.perDayMs, today)

        Text(stringResource(R.string.stats_apps), style = MaterialTheme.typography.titleMedium)
        if (summary.perAppMs.isEmpty()) Text(stringResource(R.string.stats_no_usage))
        val max = summary.perAppMs.firstOrNull()?.second ?: 1L
        summary.perAppMs.forEach { (pkg, ms) ->
            Column {
                Row {
                    Text(appLabel(pkg), modifier = Modifier.weight(1f))
                    Text(formatDuration(ms))
                }
                LinearProgressIndicator(
                    progress = { ms.toFloat() / max },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
            }
        }

        Text(stringResource(R.string.stats_activity), style = MaterialTheme.typography.titleMedium)
        CountsTable(summary.thisWeek, summary.lastWeek)
    }
}

@Composable
private fun DayBars(perDayMs: List<Long>, today: Long) {
    val color = MaterialTheme.colorScheme.primary
    val days = perDayMs.indices.map { LocalDate.ofEpochDay(today - (perDayMs.size - 1 - it)) }
    val locale = LocalConfiguration.current.locales[0]
    val names = days.map { it.dayOfWeek.getDisplayName(TextStyle.SHORT, locale) }
    val durations = perDayMs.map { formatDuration(it) }
    val description = names.zip(durations).joinToString(", ") { (name, time) -> "$name: $time" }
    val max = (perDayMs.maxOrNull() ?: 0L).coerceAtLeast(1L)

    Column(modifier = Modifier.semantics { contentDescription = description }) {
        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
            val slot = size.width / perDayMs.size
            val barWidth = slot * 0.6f
            perDayMs.forEachIndexed { i, ms ->
                val barHeight = size.height * ms / max
                drawRoundRect(
                    color = color,
                    topLeft = Offset(i * slot + (slot - barWidth) / 2, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            names.forEach {
                Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun CountsTable(thisWeek: PeriodCounts, lastWeek: PeriodCounts) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            Spacer(Modifier.weight(2f))
            Header(R.string.stats_this_week)
            Header(R.string.stats_last_week)
        }
        CountRow(R.string.stats_blocked_attempts, thisWeek.blockedAttempts, lastWeek.blockedAttempts)
        CountRow(R.string.stats_unlocks, thisWeek.unlocks, lastWeek.unlocks)
        CountRow(R.string.stats_emergencies, thisWeek.emergencies, lastWeek.emergencies)
    }
}

@Composable
private fun RowScope.Header(@StringRes text: Int) {
    Text(
        stringResource(text),
        modifier = Modifier.weight(1f),
        textAlign = TextAlign.End,
        style = MaterialTheme.typography.labelMedium,
    )
}

@Composable
private fun CountRow(@StringRes label: Int, thisWeek: Int, lastWeek: Int) {
    Row {
        Text(stringResource(label), modifier = Modifier.weight(2f))
        Text(thisWeek.toString(), modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        Text(lastWeek.toString(), modifier = Modifier.weight(1f), textAlign = TextAlign.End)
    }
}

@Composable
private fun formatDuration(ms: Long): String {
    val minutes = ms / 60_000
    return if (minutes >= 60) {
        stringResource(R.string.stats_hours_minutes, minutes / 60, minutes % 60)
    } else {
        stringResource(R.string.stats_minutes, minutes)
    }
}

@Composable
private fun appLabel(packageName: String): String {
    val pm = LocalContext.current.packageManager
    return remember(packageName) {
        try {
            pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName // Uninstalled since: the package name is all that's left.
        }
    }
}
