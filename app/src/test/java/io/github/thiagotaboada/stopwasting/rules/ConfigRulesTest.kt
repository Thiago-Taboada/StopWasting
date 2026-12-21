package io.github.thiagotaboada.stopwasting.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConfigRulesTest {
    private val today = 100L
    private val base = ConfigState(TimerConfig(unlockMinutes = 5, cooldownMinutes = 30, dailyLimit = 6))

    @Test
    fun tighteningAppliesAtOnce() {
        val requested = TimerConfig(unlockMinutes = 3, cooldownMinutes = 60, dailyLimit = 4)
        val state = ConfigRules.change(base, requested, today)
        assertEquals(requested, ConfigRules.effective(state, today))
        assertNull(state.pending)
    }

    @Test
    fun relaxingWaitsUntilTomorrow() {
        val requested = TimerConfig(unlockMinutes = 10, cooldownMinutes = 15, dailyLimit = 8)
        val state = ConfigRules.change(base, requested, today)
        assertEquals(base.current, ConfigRules.effective(state, today))
        assertEquals(requested, ConfigRules.upcoming(state, today))
        assertEquals(requested, ConfigRules.effective(state, today + 1))
        assertNull(ConfigRules.upcoming(state, today + 1))
    }

    @Test
    fun mixedChangeSplitsByField() {
        val requested = TimerConfig(unlockMinutes = 10, cooldownMinutes = 60, dailyLimit = 6)
        val state = ConfigRules.change(base, requested, today)
        assertEquals(TimerConfig(5, 60, 6), ConfigRules.effective(state, today))
        assertEquals(requested, ConfigRules.effective(state, today + 1))
    }

    @Test
    fun changingAgainStartsFromTheConfigInForce() {
        val relaxed = ConfigRules.change(base, TimerConfig(10, 30, 6), today)
        // Next day the relaxed config is in force; tightening the limit keeps the relaxed duration.
        val state = ConfigRules.change(relaxed, TimerConfig(10, 30, 3), today + 1)
        assertEquals(TimerConfig(10, 30, 3), ConfigRules.effective(state, today + 1))
        assertNull(state.pending)
    }
}
