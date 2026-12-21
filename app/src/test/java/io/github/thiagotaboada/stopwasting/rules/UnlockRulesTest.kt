package io.github.thiagotaboada.stopwasting.rules

import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockRulesTest {
    private val minute = 60_000L
    private val day = 24 * 60 * minute
    private val boot = 7
    private val config = TimerConfig(unlockMinutes = 5, cooldownMinutes = 30, dailyLimit = 2)

    // 10:00 UTC on epoch day 20000, 1 s after boot.
    private val t0 = Now(boot, elapsedMs = 1_000, wallMs = 20_000 * day + 10 * 60 * minute, zone = ZoneOffset.UTC)

    private fun Now.plus(ms: Long) = copy(elapsedMs = elapsedMs + ms, wallMs = wallMs + ms)

    private fun unlockAt(state: UnlockState, now: Now): UnlockState =
        UnlockRules.start(state, config, now).also { assertNotNull(it) }!!

    @Test
    fun firstUnlockIsAllowedAndCounted() {
        val state = unlockAt(UnlockState(), t0)
        assertEquals(1, state.usesOnDay)
        assertEquals(20_000L, state.day)
    }

    @Test
    fun activeOnlyDuringTheWindow() {
        val session = unlockAt(UnlockState(), t0).last
        assertTrue(UnlockRules.isActive(session, boot, t0.elapsedMs + 5 * minute - 1))
        assertFalse(UnlockRules.isActive(session, boot, t0.elapsedMs + 5 * minute))
    }

    @Test
    fun rebootEndsTheSession() {
        val session = unlockAt(UnlockState(), t0).last
        assertFalse(UnlockRules.isActive(session, boot + 1, t0.elapsedMs))
    }

    @Test
    fun cooldownCountsFromTheEndOfTheUnlock() {
        val state = unlockAt(UnlockState(), t0)
        val justBefore = t0.plus(35 * minute - 1)
        assertEquals(1L, UnlockRules.status(state, config, justBefore).cooldownRemainingMs)
        assertNull(UnlockRules.start(state, config, justBefore))
        assertNotNull(UnlockRules.start(state, config, t0.plus(35 * minute)))
    }

    @Test
    fun dailyLimitBlocksFurtherUnlocks() {
        var state = unlockAt(UnlockState(), t0)
        state = unlockAt(state, t0.plus(35 * minute))
        val later = t0.plus(3 * 60 * minute)
        val status = UnlockRules.status(state, config, later)
        assertEquals(0, status.remainingUses)
        assertFalse(status.canUnlock)
    }

    @Test
    fun usesResetOnTheNextDay() {
        var state = unlockAt(UnlockState(), t0)
        state = unlockAt(state, t0.plus(35 * minute))
        val tomorrow = t0.plus(day)
        assertEquals(0, UnlockRules.status(state, config, tomorrow).usesToday)
        assertEquals(1, unlockAt(state, tomorrow).usesOnDay)
    }

    @Test
    fun movingTheClockForwardChangesNothing() {
        var state = unlockAt(UnlockState(), t0)
        state = unlockAt(state, t0.plus(35 * minute))
        // One real minute later, but the wall clock says it's tomorrow.
        val cheat = t0.plus(36 * minute).copy(wallMs = t0.wallMs + day)
        val status = UnlockRules.status(state, config, cheat)
        assertEquals(2, status.usesToday)
        assertTrue(status.cooldownRemainingMs > 0)
    }

    @Test
    fun cooldownSurvivesAReboot() {
        val state = unlockAt(UnlockState(), t0)
        val afterReboot = Now(boot + 1, elapsedMs = 30_000, wallMs = t0.wallMs + 10 * minute, zone = ZoneOffset.UTC)
        assertEquals(25 * minute, UnlockRules.status(state, config, afterReboot).cooldownRemainingMs)
    }

    @Test
    fun durationComesFromTheConfig() {
        val session = UnlockRules.start(UnlockState(), config.copy(unlockMinutes = 10), t0)!!.last!!
        assertEquals(10 * minute, session.durationMs)
    }
}
