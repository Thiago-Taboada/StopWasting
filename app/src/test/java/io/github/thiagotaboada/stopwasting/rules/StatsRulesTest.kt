package io.github.thiagotaboada.stopwasting.rules

import io.github.thiagotaboada.stopwasting.rules.UsageEvent.Kind.PAUSED
import io.github.thiagotaboada.stopwasting.rules.UsageEvent.Kind.RESUMED
import io.github.thiagotaboada.stopwasting.rules.UsageEvent.Kind.SCREEN_OFF
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StatsRulesTest {
    private fun ev(kind: UsageEvent.Kind, pkg: String?, t: Long) = UsageEvent(kind, pkg, t)

    @Test
    fun sumsResumeToPause() {
        val events = listOf(ev(RESUMED, "a", 10), ev(PAUSED, "a", 40), ev(RESUMED, "a", 50), ev(PAUSED, "a", 60))
        assertEquals(mapOf("a" to 40L), UsageRules.foregroundByPackage(events, 0, 100))
    }

    @Test
    fun aResumeClosesTheAppInFront() {
        // "a" never reports its pause; "b" coming to the front ends it.
        val events = listOf(ev(RESUMED, "a", 10), ev(RESUMED, "b", 30), ev(PAUSED, "b", 50))
        assertEquals(mapOf("a" to 20L, "b" to 20L), UsageRules.foregroundByPackage(events, 0, 100))
    }

    @Test
    fun screenOffClosesEverything() {
        val events = listOf(ev(RESUMED, "a", 10), ev(SCREEN_OFF, null, 30))
        assertEquals(mapOf("a" to 20L), UsageRules.foregroundByPackage(events, 0, 100))
    }

    @Test
    fun sessionsAreClippedToTheWindow() {
        // Opened before the window and still open after it.
        val before = listOf(ev(PAUSED, "a", 120))
        assertEquals(mapOf("a" to 20L), UsageRules.foregroundByPackage(before, 100, 200))
        val after = listOf(ev(RESUMED, "a", 180))
        assertEquals(mapOf("a" to 20L), UsageRules.foregroundByPackage(after, 100, 200))
    }

    @Test
    fun aLatePauseAfterAnotherResumeIsIgnored() {
        val events = listOf(ev(RESUMED, "b", 110), ev(PAUSED, "a", 115), ev(PAUSED, "b", 130))
        assertEquals(mapOf("b" to 20L), UsageRules.foregroundByPackage(events, 100, 200))
    }

    @Test
    fun mergeKeepsTheLargerValue() {
        assertEquals(50L, UsageRules.merge(50, 10))
        assertEquals(60L, UsageRules.merge(50, 60))
        assertEquals(10L, UsageRules.merge(null, 10))
    }

    @Test
    fun summaryCountsOnlyBlockedAppsAndSplitsWeeks() {
        val today = 100L
        val usage = listOf(
            DailyUsage(100, "social", 30), DailyUsage(95, "social", 10),
            DailyUsage(93, "social", 5), DailyUsage(100, "maps", 999), // day 93 is last week
            DailyUsage(90, "video", 7),
        )
        val events = listOf(
            StatEvent(StatEventType.BLOCKED_ATTEMPT, 100), StatEvent(StatEventType.UNLOCK, 99),
            StatEvent(StatEventType.EMERGENCY, 92), StatEvent(StatEventType.BLOCKED_ATTEMPT, 80),
        )
        val summary = StatsRules.summarize(usage, events, setOf("social", "video"), today)

        assertEquals(listOf(0L, 10L, 0L, 0L, 0L, 0L, 30L), summary.perDayMs)
        assertEquals(40L, summary.thisWeekMs)
        assertEquals(12L, summary.lastWeekMs)
        assertEquals(listOf("social" to 40L), summary.perAppMs)
        assertEquals(PeriodCounts(blockedAttempts = 1, unlocks = 1), summary.thisWeek)
        assertEquals(PeriodCounts(emergencies = 1), summary.lastWeek)
    }

    @Test
    fun percentChange() {
        assertEquals(-25, StatsRules.percentChange(75, 100))
        assertEquals(50, StatsRules.percentChange(150, 100))
        assertNull(StatsRules.percentChange(10, 0))
    }
}
