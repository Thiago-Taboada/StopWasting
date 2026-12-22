package io.github.thiagotaboada.stopwasting.rules

import io.github.thiagotaboada.stopwasting.rules.UsageEvent.Kind.PAUSED
import io.github.thiagotaboada.stopwasting.rules.UsageEvent.Kind.RESUMED
import io.github.thiagotaboada.stopwasting.rules.UsageEvent.Kind.SCREEN_OFF
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    private val today = 100L
    private val minute = 60_000L
    private val day = 24 * 60 * minute
    private val blocked = setOf("social", "video")

    private fun used(d: Long, pkg: String, minutes: Long) = DailyUsage(d, pkg, minutes * minute)

    private fun event(type: StatEventType, d: Long, pkg: String = "social", hour: Int = 12, min: Int = 0) =
        StatEvent(type, d, pkg, d * day + (hour * 60 + min) * minute)

    private fun attempt(d: Long, pkg: String = "social", hour: Int = 12, min: Int = 0) =
        event(StatEventType.BLOCKED_ATTEMPT, d, pkg, hour, min)

    private fun week(usage: List<DailyUsage>, events: List<StatEvent> = emptyList()) =
        StatsRules.summarize(usage, events, blocked, StatsPeriod.WEEK, today, ZoneOffset.UTC)

    @Test
    fun averageLeavesTodayOut() {
        // 60 min on each of the six complete days, and a short today.
        val summary = week((94L..99L).map { used(it, "social", 60) } + used(100, "social", 6) + used(99, "maps", 500))
        assertEquals(60L, summary.averageMinutes)
        assertEquals(listOf(60L, 60L, 60L, 60L, 60L, 60L, 6L), summary.perDayMinutes)
        assertEquals(listOf(AppAverage("social", 60, null)), summary.perApp)
    }

    @Test
    fun comparesOnlyWithAWholePreviousPeriod() {
        val current = (94L..100L).map { used(it, "social", 60) }
        val previous = (87L..93L).map { used(it, "social", 90) }
        assertEquals(90L, week(current + previous).previousAverageMinutes)
        assertEquals(90L, week(current + previous).perApp.single().previousMinutes)
        assertNull(week(current + previous.drop(1)).previousAverageMinutes)
    }

    @Test
    fun aDayWithoutBlockedAppsStillCounts() {
        // The phone was used, so the history exists: that day is a real zero.
        val summary = week(listOf(used(94, "social", 60), used(95, "maps", 5), used(99, "social", 60)))
        assertEquals(20L, summary.averageMinutes)
    }

    @Test
    fun firstDaysShowOnlyWhatExists() {
        val summary = week(listOf(used(98, "social", 40), used(99, "social", 20), used(100, "social", 5)))
        assertEquals(98L, summary.firstDay)
        assertEquals(listOf(40L, 20L, 5L), summary.perDayMinutes)
        assertEquals(30L, summary.averageMinutes)
        assertFalse(summary.hasMonth)
        assertTrue(week(listOf(used(93, "social", 1))).hasMonth)
    }

    @Test
    fun repeatedAttemptsCountOnce() {
        val summary = week(
            listOf(used(94, "social", 1)),
            listOf(
                attempt(99, min = 0), attempt(99, min = 2), attempt(99, min = 4), // one
                attempt(99, min = 5), // five minutes after the counted one
                attempt(99, pkg = "video", min = 1), // another app
            ),
        )
        assertEquals(3, summary.attempts.total)
    }

    @Test
    fun resistedAreTheOnesNotUnlocked() {
        val summary = week(
            listOf(used(94, "social", 1)),
            listOf(attempt(95), attempt(96), attempt(97), event(StatEventType.UNLOCK, 95), event(StatEventType.EMERGENCY, 96)),
        )
        assertEquals(Attempts(total = 3, withTag = 1, emergencies = 1), summary.attempts)
        assertEquals(1, summary.attempts.resisted)
    }

    @Test
    fun resistedIsNeverNegative() {
        val summary = week(listOf(used(94, "social", 1)), listOf(event(StatEventType.UNLOCK, 95)))
        assertEquals(0, summary.attempts.resisted)
    }

    @Test
    fun hoursNeedEnoughAttempts() {
        val usage = listOf(used(94, "social", 1))
        val night = (0 until 9).map { attempt(94L + it % 6, hour = 22, min = it * 6) }
        assertNull(week(usage, night).attemptsBySlot)
        val slots = week(usage, night + attempt(98, hour = 1)).attemptsBySlot!!
        assertEquals(12, slots.size)
        assertEquals(9, slots[11])
        assertEquals(1, slots[0])
    }
}
