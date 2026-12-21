package io.github.thiagotaboada.stopwasting.rules

/** A foreground change taken from the system usage events. */
data class UsageEvent(val kind: Kind, val packageName: String?, val timeMs: Long) {
    enum class Kind { RESUMED, PAUSED, SCREEN_OFF }
}

data class DailyUsage(val day: Long, val packageName: String, val foregroundMs: Long)

enum class StatEventType { BLOCKED_ATTEMPT, UNLOCK, EMERGENCY }

data class StatEvent(val type: StatEventType, val day: Long)

data class PeriodCounts(val blockedAttempts: Int = 0, val unlocks: Int = 0, val emergencies: Int = 0)

/** "Week" means the last 7 days including today; "last week" the 7 days before. */
data class StatsSummary(
    val perDayMs: List<Long>,
    val thisWeekMs: Long,
    val lastWeekMs: Long,
    val perAppMs: List<Pair<String, Long>>,
    val thisWeek: PeriodCounts,
    val lastWeek: PeriodCounts,
)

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
    fun summarize(
        usage: List<DailyUsage>,
        events: List<StatEvent>,
        blocked: Set<String>,
        today: Long,
    ): StatsSummary {
        val thisWeek = (today - 6)..today
        val lastWeek = (today - 13)..(today - 7)
        val relevant = usage.filter { it.packageName in blocked }
        fun total(days: LongRange) = relevant.filter { it.day in days }.sumOf { it.foregroundMs }
        fun counts(days: LongRange) = events.filter { it.day in days }.let { list ->
            PeriodCounts(
                blockedAttempts = list.count { it.type == StatEventType.BLOCKED_ATTEMPT },
                unlocks = list.count { it.type == StatEventType.UNLOCK },
                emergencies = list.count { it.type == StatEventType.EMERGENCY },
            )
        }
        return StatsSummary(
            perDayMs = thisWeek.map { day -> relevant.filter { it.day == day }.sumOf { it.foregroundMs } },
            thisWeekMs = total(thisWeek),
            lastWeekMs = total(lastWeek),
            perAppMs = relevant.filter { it.day in thisWeek }
                .groupBy { it.packageName }
                .map { (pkg, rows) -> pkg to rows.sumOf { it.foregroundMs } }
                .filter { it.second > 0 }
                .sortedByDescending { it.second },
            thisWeek = counts(thisWeek),
            lastWeek = counts(lastWeek),
        )
    }

    /** Whole-percent change from [previous] to [current], or null with nothing to compare. */
    fun percentChange(current: Long, previous: Long): Int? =
        if (previous == 0L) null else Math.round((current - previous) * 100.0 / previous).toInt()
}
