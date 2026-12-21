package io.github.thiagotaboada.stopwasting.rules

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnlockRulesTest {
    private val boot = 7
    private val session = UnlockRules.start(boot, nowElapsedMs = 1_000)

    @Test
    fun activeDuringTheWindow() {
        assertTrue(UnlockRules.isActive(session, boot, 1_000))
        assertTrue(UnlockRules.isActive(session, boot, 1_000 + UnlockRules.UNLOCK_DURATION_MS - 1))
    }

    @Test
    fun endsAfterFiveMinutes() {
        assertFalse(UnlockRules.isActive(session, boot, 1_000 + UnlockRules.UNLOCK_DURATION_MS))
    }

    @Test
    fun rebootEndsTheSession() {
        assertFalse(UnlockRules.isActive(session, boot + 1, 1_000))
    }

    @Test
    fun noSessionMeansLocked() {
        assertFalse(UnlockRules.isActive(null, boot, 1_000))
    }
}
