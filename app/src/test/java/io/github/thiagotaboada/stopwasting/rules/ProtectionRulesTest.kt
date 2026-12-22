package io.github.thiagotaboada.stopwasting.rules

import io.github.thiagotaboada.stopwasting.rules.EmergencyMethod.TYPE
import io.github.thiagotaboada.stopwasting.rules.EmergencyMethod.WAIT
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProtectionRulesTest {
    private val today = 100L

    @Test
    fun turningOffStartsTomorrow() {
        val switch = BlockSwitch.offTomorrow(today, onlyOneDay = false)
        assertTrue(switch.isOn(today))
        assertTrue(switch.isLeaving(today))
        assertFalse(switch.isOn(today + 1))
        assertFalse(switch.isLeaving(today + 1))
        assertFalse(switch.isOn(today + 30))
    }

    @Test
    fun onlyTomorrowComesBackByItself() {
        val switch = BlockSwitch.offTomorrow(today, onlyOneDay = true)
        assertFalse(switch.isOn(today + 1))
        assertTrue(switch.isOn(today + 2))
        assertFalse(switch.isLeaving(today + 2))
    }

    @Test
    fun onIsImmediate() {
        assertTrue(BlockSwitch.ON.isOn(today))
        assertFalse(BlockSwitch.ON.isLeaving(today))
    }

    @Test
    fun turningAMethodOffIsImmediate() {
        val methods = EmergencyMethods().turnOff(TYPE, today)
        assertEquals(setOf(WAIT), methods.available(today))
        assertFalse(methods.wanted(TYPE))
    }

    @Test
    fun turningItBackOnWaitsUntilTomorrow() {
        val methods = EmergencyMethods().turnOff(TYPE, today).turnOn(TYPE, today)
        assertTrue(methods.wanted(TYPE))
        assertEquals(setOf(WAIT), methods.available(today))
        assertEquals(setOf(WAIT, TYPE), methods.available(today + 1))
    }

    @Test
    fun oneMethodAlwaysStays() {
        val methods = EmergencyMethods().turnOff(TYPE, today)
        assertEquals(methods, methods.turnOff(WAIT, today))
        // Even if the other one is coming back tomorrow, today it would leave none.
        val returning = methods.turnOn(TYPE, today)
        assertEquals(returning, returning.turnOff(WAIT, today))
        assertEquals(setOf(TYPE), returning.turnOff(WAIT, today + 1).available(today + 1))
    }

    @Test
    fun undoGivesTheMethodBackAtOnce() {
        assertEquals(EmergencyMethods(), EmergencyMethods().turnOff(TYPE, today).undoTurnOff(TYPE))
    }

    @Test
    fun noticeComesOneMinuteBeforeTheEnd() {
        val session = UnlockSession(bootCount = 1, startElapsedMs = 0, startWallMs = 0, durationMs = 300_000)
        assertFalse(NoticeRules.isDue(session, 1, 239_999))
        assertTrue(NoticeRules.isDue(session, 1, 240_000))
        assertFalse(NoticeRules.isDue(session, 1, 300_000))
        assertFalse(NoticeRules.isDue(session, 2, 240_000))
        assertFalse(NoticeRules.isDue(null, 1, 240_000))
    }

    @Test
    fun aOneMinuteUnlockHasNoNotice() {
        val session = UnlockSession(bootCount = 1, startElapsedMs = 0, startWallMs = 0, durationMs = 60_000)
        assertFalse(NoticeRules.isDue(session, 1, 30_000))
    }
}
