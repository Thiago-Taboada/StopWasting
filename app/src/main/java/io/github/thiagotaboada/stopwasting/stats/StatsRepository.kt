package io.github.thiagotaboada.stopwasting.stats

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import io.github.thiagotaboada.stopwasting.data.AppDatabase
import io.github.thiagotaboada.stopwasting.data.DailyUsageEntity
import io.github.thiagotaboada.stopwasting.data.EventEntity
import io.github.thiagotaboada.stopwasting.rules.DailyUsage
import io.github.thiagotaboada.stopwasting.rules.StatEvent
import io.github.thiagotaboada.stopwasting.rules.StatEventType
import io.github.thiagotaboada.stopwasting.rules.UsageEvent
import io.github.thiagotaboada.stopwasting.rules.UsageRules
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Records the app's own events and keeps a daily copy of the system usage stats. */
class StatsRepository(private val context: Context) {

    private val dao = AppDatabase.get(context).stats()

    suspend fun log(type: StatEventType, packageName: String?) {
        dao.insertEvent(EventEntity(0, type.name, packageName, System.currentTimeMillis(), today()))
    }

    fun usageSince(fromDay: Long): Flow<List<DailyUsage>> = dao.usageSince(fromDay).map { rows ->
        rows.map { DailyUsage(it.day, it.packageName, it.foregroundMs) }
    }

    fun eventsSince(fromDay: Long): Flow<List<StatEvent>> = dao.eventsSince(fromDay).map { rows ->
        rows.mapNotNull { row ->
            StatEventType.entries.firstOrNull { it.name == row.type }?.let { StatEvent(it, row.day, row.packageName, row.wallMs) }
        }
    }

    /**
     * Copies the last [days] days from the system, which keeps detailed events only for a few days.
     * Stored days never shrink (see [UsageRules.merge]).
     */
    suspend fun snapshot(days: Int = SNAPSHOT_DAYS) = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val firstDay = today.minusDays(days - 1L)
        val startMs = firstDay.atStartOfDay(zone).toInstant().toEpochMilli()
        val nowMs = System.currentTimeMillis()
        val events = readEvents(startMs, nowMs)
        val stored = dao.usageSinceOnce(firstDay.toEpochDay()).associateBy { it.day to it.packageName }

        val rows = (0 until days).flatMap { offset ->
            val day = firstDay.plusDays(offset.toLong())
            val dayStart = day.atStartOfDay(zone).toInstant().toEpochMilli()
            val dayEnd = minOf(day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli(), nowMs)
            UsageRules.foregroundByPackage(events, dayStart, dayEnd).map { (pkg, ms) ->
                val key = day.toEpochDay() to pkg
                DailyUsageEntity(key.first, pkg, UsageRules.merge(stored[key]?.foregroundMs, ms))
            }
        }
        dao.upsertUsage(rows)
    }

    private fun readEvents(startMs: Long, endMs: Long): List<UsageEvent> {
        val usageStats = context.getSystemService(UsageStatsManager::class.java)
        val query = usageStats.queryEvents(startMs, endMs)
        val event = UsageEvents.Event()
        val result = mutableListOf<UsageEvent>()
        while (query.getNextEvent(event)) {
            val kind = when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> UsageEvent.Kind.RESUMED
                UsageEvents.Event.ACTIVITY_PAUSED -> UsageEvent.Kind.PAUSED
                UsageEvents.Event.SCREEN_NON_INTERACTIVE, UsageEvents.Event.DEVICE_SHUTDOWN -> UsageEvent.Kind.SCREEN_OFF
                else -> continue
            }
            result += UsageEvent(kind, event.packageName, event.timeStamp)
        }
        return result
    }

    companion object {
        const val SNAPSHOT_DAYS = 7

        fun today(): Long = LocalDate.now().toEpochDay()
    }
}
