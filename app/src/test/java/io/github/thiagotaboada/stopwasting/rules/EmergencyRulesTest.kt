package io.github.thiagotaboada.stopwasting.rules

import java.time.ZoneOffset
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencyRulesTest {
    private val minute = 60_000L
    private val day = 24 * 60 * minute
    private val config = TimerConfig(unlockMinutes = 5, cooldownMinutes = 30, dailyLimit = 1)
    private val t0 = Now(7, elapsedMs = 1_000, wallMs = 20_000 * day + 10 * 60 * minute, zone = ZoneOffset.UTC)

    private fun Now.plus(ms: Long) = copy(elapsedMs = elapsedMs + ms, wallMs = wallMs + ms)

    @Test
    fun ignoresCooldownAndLimitWithoutUsingAUse() {
        // The only normal use is spent and the cooldown is running.
        val used = UnlockRules.start(UnlockState(), config, t0)!!
        val now = t0.plus(10 * minute)
        assertFalse(UnlockRules.status(used, config, now).canUnlock)

        val emergency = UnlockRules.startEmergency(used, now)
        assertNotNull(emergency)
        assertEquals(1, emergency!!.usesOnDay)
        assertTrue(UnlockRules.isActive(emergency.last, 7, now.elapsedMs))
    }

    @Test
    fun onlyOncePerDay() {
        val first = UnlockRules.startEmergency(UnlockState(), t0)!!
        val later = t0.plus(2 * 60 * minute)
        assertFalse(UnlockRules.status(first, config, later).emergencyAvailable)
        assertNull(UnlockRules.startEmergency(first, later))
        assertNotNull(UnlockRules.startEmergency(first, t0.plus(day)))
    }

    @Test
    fun aNormalCooldownFollows() {
        val state = UnlockRules.startEmergency(UnlockState(), t0)!!
        val afterIt = t0.plus(UnlockRules.EMERGENCY_DURATION_MS)
        assertEquals(30 * minute, UnlockRules.status(state, config, afterIt).cooldownRemainingMs)
    }

    @Test
    fun randomTextUsesOnlyTheAlphabet() {
        val text = EmergencyRules.randomText(Random(1))
        assertEquals(EmergencyRules.TEXT_LENGTH, text.length)
        assertTrue(text.none { it in "01OIL" || it.isLowerCase() })
    }

    @Test
    fun matchingIgnoresSpacesAndCase() {
        assertTrue(EmergencyRules.matches("ABC23", "abc 23"))
        assertFalse(EmergencyRules.matches("ABC23", "ABC2"))
    }

    @Test
    fun pastingIsRejected() {
        assertTrue(EmergencyRules.acceptsEdit("AB", "ABC"))
        assertTrue(EmergencyRules.acceptsEdit("ABC", "AB"))
        assertFalse(EmergencyRules.acceptsEdit("AB", "ABCDE"))
    }

    @Test
    fun recoveryTakes24Hours() {
        val mark = t0.mark()
        assertEquals(minute, RecoveryRules.remainingMs(mark, t0.plus(day - minute)))
        assertTrue(RecoveryRules.isComplete(mark, t0.plus(day)))
    }

    @Test
    fun recoveryIgnoresClockChangesWithinABoot() {
        val mark = t0.mark()
        val cheat = t0.plus(minute).copy(wallMs = t0.wallMs + 2 * day)
        assertFalse(RecoveryRules.isComplete(mark, cheat))
    }

    @Test
    fun recoverySurvivesAReboot() {
        val afterReboot = Now(8, elapsedMs = 5_000, wallMs = t0.wallMs + 10 * 60 * minute, zone = ZoneOffset.UTC)
        assertEquals(14 * 60 * minute, RecoveryRules.remainingMs(t0.mark(), afterReboot))
    }
}
