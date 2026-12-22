package io.github.thiagotaboada.stopwasting.stats

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.thiagotaboada.stopwasting.R
import io.github.thiagotaboada.stopwasting.apps.BlockedAppsStore
import io.github.thiagotaboada.stopwasting.apps.rememberAppInfo
import io.github.thiagotaboada.stopwasting.rules.AppAverage
import io.github.thiagotaboada.stopwasting.rules.Attempts
import io.github.thiagotaboada.stopwasting.rules.StatsPeriod
import io.github.thiagotaboada.stopwasting.rules.StatsRules
import io.github.thiagotaboada.stopwasting.rules.StatsSummary
import io.github.thiagotaboada.stopwasting.ui.ScreenTitle
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DayStyle

@Composable
fun StatsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember { StatsRepository(context) }
    val today = remember { StatsRepository.today() }
    val from = today - StatsRules.HISTORY_DAYS + 1
    val usage by remember { repo.usageSince(from) }.collectAsState(initial = null)
    val events by remember { repo.eventsSince(from) }.collectAsState(initial = null)
    val blocked by remember { BlockedAppsStore(context).blocked }.collectAsState(initial = null)
    var period by rememberSaveable { mutableStateOf(StatsPeriod.WEEK) }
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        repo.snapshot()
        ready = true // Until then "no data" could just mean "not read yet".
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        val summary = remember(usage, events, blocked, period) {
            StatsRules.summarize(
                usage ?: return@remember null, events ?: return@remember null, blocked ?: return@remember null,
                period, today, ZoneId.systemDefault(),
            )
        }
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            ScreenTitle(stringResource(R.string.stats_title))
            if (summary?.hasMonth == true && !summary.isEmpty) PeriodPicker(period) { period = it }
        }
        when {
            summary == null -> {}
            summary.isEmpty -> if (ready) NoData()
            else -> {
                val previousName = stringResource(
                    if (period == StatsPeriod.WEEK) R.string.stats_previous_week else R.string.stats_previous_month
                )
                Average(summary, previousName)
                DaysChart(summary, today)
                if (summary.attempts.total > 0) Resisted(summary.attempts, summary.previousAttempts, previousName)
                if (summary.perApp.isNotEmpty()) PerApp(summary.perApp)
                summary.attemptsBySlot?.let { HoursChart(it) }
            }
        }
    }
}

@Composable
private fun PeriodPicker(selected: StatsPeriod, onSelect: (StatsPeriod) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.background(colors.surfaceContainerHighest, CircleShape).padding(4.dp).selectableGroup()) {
        StatsPeriod.entries.forEach { period ->
            val on = period == selected
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(if (on) colors.primary else Color.Transparent)
                    .selectable(selected = on, role = Role.RadioButton) { onSelect(period) }
                    .heightIn(min = 40.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(
                        if (period == StatsPeriod.WEEK) R.string.stats_period_week else R.string.stats_period_month
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (on) colors.onPrimary else colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Average(summary: StatsSummary, previousName: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Muted(stringResource(R.string.stats_average))
        Text(duration(summary.averageMinutes), style = MaterialTheme.typography.headlineLarge.tabular())
        val previous = summary.previousAverageMinutes
        Text(
            when {
                previous == null -> stringResource(R.string.stats_no_comparison)
                summary.averageMinutes < previous ->
                    stringResource(R.string.stats_less_than, duration(previous - summary.averageMinutes), previousName)
                summary.averageMinutes > previous ->
                    stringResource(R.string.stats_more_than, duration(summary.averageMinutes - previous), previousName)
                else -> stringResource(R.string.stats_same_as, previousName)
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun DaysChart(summary: StatsSummary, today: Long) {
    val values = summary.perDayMinutes
    var selected by remember(summary.firstDay, values.size) { mutableIntStateOf(values.lastIndex) }
    val locale = LocalConfiguration.current.locales[0]
    val dates = List(values.size) { LocalDate.ofEpochDay(summary.firstDay + it) }
    val todayName = stringResource(R.string.stats_today)
    val shortDate = remember(locale) { DateTimeFormatter.ofPattern("d MMM", locale) }
    val name: (LocalDate) -> String = {
        when {
            it.toEpochDay() == today -> todayName
            today - it.toEpochDay() < 7 ->
                it.dayOfWeek.getDisplayName(DayStyle.FULL, locale).replaceFirstChar { c -> c.titlecase(locale) }
            else -> it.format(shortDate)
        }
    }
    Column {
        val time = duration(values[selected])
        Readout(name(dates[selected]), time)
        BarChart(
            values = values,
            selected = selected,
            onSelect = { selected = it },
            label = stringResource(R.string.stats_days_chart),
            selectedText = "${name(dates[selected])}: $time",
            height = 128.dp,
            reference = ReferenceLine(summary.averageMinutes.toFloat(), stringResource(R.string.stats_average_line)),
        )
        if (values.size <= StatsPeriod.WEEK.days) {
            AxisLabels(dates.map { it.dayOfWeek.getDisplayName(DayStyle.SHORT, locale) }, selected)
        } else {
            AxisEnds(name(dates.first()), name(dates.last()))
        }
    }
}

@Composable
private fun Resisted(attempts: Attempts, previous: Attempts?, previousName: String) {
    val colors = MaterialTheme.colorScheme
    val unlocked = attempts.withTag + attempts.emergencies
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                pluralStringResource(R.plurals.stats_resisted, attempts.total, attempts.resisted, attempts.total),
                style = MaterialTheme.typography.headlineSmall.tabular(),
                modifier = Modifier.semantics { heading() },
            )
            if (previous != null) {
                Muted(stringResource(R.string.stats_resisted_previous, previous.resisted, previous.total, previousName))
            }
        }
        Row(Modifier.fillMaxWidth().height(12.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            val shape = RoundedCornerShape(4.dp)
            if (attempts.resisted > 0) {
                Box(Modifier.weight(attempts.resisted.toFloat()).fillMaxSize().background(colors.primary, shape))
            }
            if (unlocked > 0) {
                Box(Modifier.weight(unlocked.toFloat()).fillMaxSize().background(colors.surfaceContainerHighest, shape))
            }
        }
        if (unlocked > 0) {
            Muted(
                when {
                    attempts.withTag == 0 ->
                        pluralStringResource(R.plurals.stats_rest_emergency, unlocked, unlocked)
                    attempts.emergencies == 0 -> pluralStringResource(R.plurals.stats_rest_tag, unlocked, unlocked)
                    else -> stringResource(R.string.stats_rest_both, unlocked, attempts.withTag, attempts.emergencies)
                }
            )
        }
    }
}

@Composable
private fun PerApp(apps: List<AppAverage>) {
    val colors = MaterialTheme.colorScheme
    val top = apps.first().minutes
    Section(stringResource(R.string.stats_apps)) {
        apps.forEach { app ->
            // An app uninstalled since then keeps only its package name.
            val info = rememberAppInfo(app.packageName)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                if (info != null) Image(info.icon, contentDescription = null, modifier = Modifier.size(40.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(info?.label ?: app.packageName, style = MaterialTheme.typography.bodyLarge)
                        Text(duration(app.minutes), style = MaterialTheme.typography.bodyLarge.tabular())
                    }
                    Box(
                        Modifier.fillMaxWidth(app.minutes.toFloat() / top).height(6.dp)
                            .background(colors.primary, RoundedCornerShape(4.dp))
                    )
                    app.previousMinutes?.let { Muted(change(app.minutes, it), MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}

@Composable
private fun change(minutes: Long, previous: Long): String = when {
    minutes < previous -> stringResource(R.string.stats_less, duration(previous - minutes))
    minutes > previous -> stringResource(R.string.stats_more, duration(minutes - previous))
    else -> stringResource(R.string.stats_same)
}

@Composable
private fun HoursChart(slots: List<Int>) {
    val hours = 24 / slots.size
    val peak = slots.indexOf(slots.max())
    var selected by remember(slots) { mutableIntStateOf(peak) }
    Section(stringResource(R.string.stats_hours)) {
        Text(
            stringResource(R.string.stats_hours_peak, peak * hours, (peak + 1) * hours),
            style = MaterialTheme.typography.titleMedium.tabular(),
        )
        Column {
            val range = stringResource(R.string.stats_hours_range, selected * hours, (selected + 1) * hours)
            val count = pluralStringResource(R.plurals.stats_attempts, slots[selected], slots[selected])
            Readout(range, count)
            BarChart(
                values = slots.map { it.toLong() },
                selected = selected,
                onSelect = { selected = it },
                label = stringResource(R.string.stats_hours_chart),
                selectedText = "$range: $count",
                height = 72.dp,
            )
            AxisEnds(*Array(5) { stringResource(R.string.stats_hour, it * 6) })
        }
    }
}

@Composable
private fun NoData() {
    Column(
        Modifier.fillMaxWidth().padding(top = 72.dp),
        Arrangement.spacedBy(12.dp),
        Alignment.CenterHorizontally,
    ) {
        Icon(
            painterResource(R.drawable.ic_usage),
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.outline,
        )
        Text(stringResource(R.string.stats_empty_title), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.stats_no_usage),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

/** What the selected bar means. */
@Composable
private fun Readout(name: String, value: String) {
    FlowRow(Modifier.fillMaxWidth().padding(bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Muted(name)
        Text(value, style = MaterialTheme.typography.titleMedium.tabular())
    }
}

@Composable
private fun AxisLabels(labels: List<String>, selected: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        labels.forEachIndexed { i, label ->
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (i == selected) FontWeight.Bold else null,
                color = MaterialTheme.colorScheme.run { if (i == selected) onSurface else onSurfaceVariant },
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AxisEnds(vararg labels: String) {
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), Arrangement.SpaceBetween) {
        labels.forEach { Muted(it, MaterialTheme.typography.labelSmall) }
    }
}

@Composable
private fun Muted(text: String, style: TextStyle = MaterialTheme.typography.bodyMedium) {
    Text(text, style = style.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private fun TextStyle.tabular() = copy(fontFeatureSettings = "tnum")

@Composable
private fun duration(minutes: Long): String = when {
    minutes < 60 -> stringResource(R.string.stats_minutes, minutes)
    minutes % 60 == 0L -> stringResource(R.string.stats_hours_only, minutes / 60)
    else -> stringResource(R.string.stats_hours_minutes, minutes / 60, minutes % 60)
}
