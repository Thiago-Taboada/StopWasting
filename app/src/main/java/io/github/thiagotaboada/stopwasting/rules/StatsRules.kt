package io.github.thiagotaboada.stopwasting.rules

import java.time.Instant
import java.time.ZoneId

/** A foreground change taken from the system usage events. */
data class UsageEvent(val kind: Kind, val packageName: String?, val timeMs: Long) {
    enum class Kind { RESUMED, PAUSED, SCREEN_OFF }
}

data class DailyUsage(val day: Long, val packageName: String, val foregroundMs: Long)

enum class StatEventType { BLOCKED_ATTEMPT, UNLOCK, EMERGENCY }

data class StatEvent(val type: StatEventType, val day: Long, val packageName: String?, val wallMs: Long)

/** [days] includes today; it is compared with the same number of days before. */
enum class StatsPeriod(val days: Int) { WEEK(7), MONTH(30) }

/** Average per day of one app. [previousMinutes] is null when there is nothing fair to compare with. */
data class AppAverage(val packageName: String, val minutes: Long, val previousMinutes: Long?)

/** Attempts to open a blocked app and how they ended. */
data class Attempts(val total: Int = 0, val withTag: Int = 0, val emergencies: Int = 0) {
    val resisted get() = total - withTag - emergencies
}

/** Everything the usage screen shows for one period. Times are whole minutes, so the numbers on screen add up. */
data class StatsSummary(
    /** Epoch day of the first bar; the last one is today. */
    val firstDay: Long,
    val perDayMinutes: List<Long>,
    val averageMinutes: Long,
    val previousAverageMinutes: Long?,
    val perApp: List<AppAverage>,
    val attempts: Attempts,
    val previousAttempts: Attempts?,
    /** Attempts in each two-hour slot of the day, or null while there are too few to mean anything. */
    val attemptsBySlot: List<Int>?,
    /** Whether there is more history than a week, so looking at the month shows something else. */
    val hasMonth: Boolean,
) {
    val isEmpty get() = perDayMinutes.all { it == 0L } && attempts.total == 0
}

object UsageRules {
    /**
     * Foreground time per package in [startMs, endMs), from events in time order. Only one app is
     * in front at a time: a resume closes any other open session, and turning the screen off
     * closes everything, so a missing pause can't count a whole night.
     */
    fun foregroundByPackage(events: List<UsageEvent>, startMs: Long, endMs: Long): Map<String, Long> {
        val total = mutableMapOf<String, Long>()
        val openSince = mutableMapOf<String, Long>()
        var anyResumed = false
        fun close(pkg: String, at: Long) {
            val since = openSince.remove(pkg) ?: return
            total[pkg] = (total[pkg] ?: 0) + (at - since)
        }
        for (event in events) {
            if (event.timeMs < startMs || event.timeMs >= endMs) continue
            val pkg = event.packageName
            when (event.kind) {
                UsageEvent.Kind.RESUMED -> if (pkg != null && pkg !in openSince) {
                    openSince.keys.toList().forEach { close(it, event.timeMs) }
                    openSince[pkg] = event.timeMs
                    anyResumed = true
                }
                UsageEvent.Kind.PAUSED -> if (pkg != null) {
                    // A pause before any resume means the app was already in front when the window began.
                    if (pkg !in openSince && !anyResumed) openSince[pkg] = startMs
                    close(pkg, event.timeMs)
                    anyResumed = true
                }
                UsageEvent.Kind.SCREEN_OFF -> {
                    openSince.keys.toList().forEach { close(it, event.timeMs) }
                    anyResumed = true
                }
            }
        }
        openSince.keys.toList().forEach { close(it, endMs) }
        return total
    }

    /** A past day can only grow, so a smaller value means the system already purged its events. */
    fun merge(stored: Long?, computed: Long): Long = maxOf(stored ?: 0, computed)
}

object StatsRules {
    /** Opening the same app again within this time is still the same attempt. */
    const val SAME_ATTEMPT_MS = 5 * 60_000L
    const val MIN_ATTEMPTS_FOR_HOURS = 10
    const val SLOTS = 12

    /** How far back the data must go to compare the longest period. */
    val HISTORY_DAYS = StatsPeriod.entries.maxOf { it.days } * 2

    /**
     * Averages use complete days only: today is still going, so counting it would always look like
     * an improvement. A previous period without all its days isn't compared.
     */
    fun summarize(
        usage: List<DailyUsage>,
        events: List<StatEvent>,
        blocked: Set<String>,
        period: StatsPeriod,
        today: Long,
        zone: ZoneId,
    ): StatsSummary {
        val history = usage.minOfOrNull { it.day } ?: today
        val start = maxOf(today - period.days + 1, history)
        val complete = if (start < today) start..<today else today..today
        val previous = (today - 2 * period.days + 1)..(today - period.days)
        val comparable = history <= previous.first

        val relevant = usage.filter { it.packageName in blocked }
        fun average(days: LongRange, app: String? = null): Long = relevant
            .filter { it.day in days && (app == null || it.packageName == app) }
            .sumOf { it.foregroundMs }
            .let { Math.round(it / days.count().toDouble() / MINUTE_MS) }

        val tries = countedAttempts(events)
        fun attempts(days: LongRange): Attempts {
            val inPeriod = events.filter { it.day in days }
            val withTag = inPeriod.count { it.type == StatEventType.UNLOCK }
            val emergencies = inPeriod.count { it.type == StatEventType.EMERGENCY }
            return Attempts(maxOf(tries.count { it.day in days }, withTag + emergencies), withTag, emergencies)
        }
        val current = tries.filter { it.day in start..today }
        return StatsSummary(
            firstDay = start,
            perDayMinutes = (start..today).map { day ->
                relevant.filter { it.day == day }.sumOf { it.foregroundMs } / MINUTE_MS
            },
            averageMinutes = average(complete),
            previousAverageMinutes = if (comparable) average(previous) else null,
            perApp = relevant.map { it.packageName }.distinct()
                .map { AppAverage(it, average(complete, it), if (comparable) average(previous, it) else null) }
                .filter { it.minutes > 0 }
                .sortedByDescending { it.minutes },
            attempts = attempts(start..today),
            previousAttempts = if (comparable) attempts(previous).takeIf { it.total > 0 } else null,
            attemptsBySlot = if (current.size < MIN_ATTEMPTS_FOR_HOURS) null else bySlot(current, zone),
            hasMonth = history < today - StatsPeriod.WEEK.days + 1,
        )
    }

    /** Drops the attempts that repeat one of the same app made less than [SAME_ATTEMPT_MS] before. */
    private fun countedAttempts(events: List<StatEvent>): List<StatEvent> {
        val lastCounted = mutableMapOf<String?, Long>()
        return events.filter { it.type == StatEventType.BLOCKED_ATTEMPT }.sortedBy { it.wallMs }.filter {
            val last = lastCounted[it.packageName]
            (last == null || it.wallMs - last >= SAME_ATTEMPT_MS)
                .also { counts -> if (counts) lastCounted[it.packageName] = it.wallMs }
        }
    }

    private fun bySlot(attempts: List<StatEvent>, zone: ZoneId): List<Int> {
        val slots = attempts.groupingBy { Instant.ofEpochMilli(it.wallMs).atZone(zone).hour * SLOTS / 24 }.eachCount()
        return List(SLOTS) { slots[it] ?: 0 }
    }

    private const val MINUTE_MS = 60_000L
}
