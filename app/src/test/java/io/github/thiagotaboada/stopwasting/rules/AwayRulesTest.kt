package io.github.thiagotaboada.stopwasting.rules

import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AwayRulesTest {

    private val today = 100L
    private val place = Place(0.0, 0.0, errorM = 20.0)
    private val other = Place(1.0, 1.0, errorM = 20.0)
    private val state = AwayRules.setHome(AwayState(), place, today)

    /** One degree of latitude is about 111 195 m. */
    private fun at(meters: Double, error: Double) = Place(meters / 111_195, 0.0, error)

    @Test
    fun distance() {
        assertEquals(111_195.0, AwayRules.distanceM(place, Place(1.0, 0.0, 0.0)), 1.0)
        // Madrid to Barcelona, about 505 km; and across the date line.
        assertEquals(505_000.0, AwayRules.distanceM(Place(40.4168, -3.7038, 0.0), Place(41.3874, 2.1686, 0.0)), 3_000.0)
        assertEquals(22_239.0, AwayRules.distanceM(Place(0.0, 179.9, 0.0), Place(0.0, -179.9, 0.0)), 5.0)
    }

    @Test
    fun awayNeedsToHoldWithTheErrors() {
        assertEquals(Whereabouts.AWAY, AwayRules.locate(place, at(200.0, 20.0)))
        assertEquals(Whereabouts.UNKNOWN, AwayRules.locate(place, at(200.0, 100.0)))
        assertEquals(Whereabouts.HOME, AwayRules.locate(place, at(50.0, 20.0)))
        assertEquals(Whereabouts.UNKNOWN, AwayRules.locate(place, at(50.0, 2_000.0)))
        // With the approximate location it still works from further away.
        assertEquals(Whereabouts.AWAY, AwayRules.locate(place, at(5_000.0, 2_000.0)))
    }

    @Test
    fun movingHomeWaitsUntilTomorrow() {
        assertEquals(place, AwayRules.home(state, today)?.place)
        val moved = AwayRules.setHome(state, other, today)
        assertEquals(place, AwayRules.home(moved, today)?.place)
        assertEquals(other, AwayRules.home(moved, today + 1)?.place)
        // A second move once the first one is in force.
        val again = AwayRules.setHome(moved, place, today + 1)
        assertEquals(other, AwayRules.home(again, today + 1)?.place)
        assertEquals(place, AwayRules.home(again, today + 2)?.place)
    }

    @Test
    fun freeingWaitsAndBlockingIsImmediate() {
        val freed = AwayRules.free(state, "app", today)
        assertTrue(AwayRules.freeApps(freed, today).isEmpty())
        assertEquals(setOf("app"), AwayRules.freeApps(freed, today + 1))
        // Asking again doesn't start the wait over.
        assertEquals(freed, AwayRules.free(freed, "app", today + 1))
        val blocked = AwayRules.unfree(freed, "app")
        assertTrue(AwayRules.freeApps(blocked, today + 1).isEmpty())
        assertEquals(setOf("app"), AwayRules.freeApps(AwayRules.undoUnfree(blocked, "app", today + 1), today + 1))
    }

    @Test
    fun forgettingHomeIsNoShortcut() {
        val forgotten = AwayRules.forgetHome()
        assertNull(AwayRules.home(forgotten, today))
        assertTrue(AwayRules.freeApps(AwayRules.setHome(forgotten, other, today), today + 1).isEmpty())
    }

    @Test
    fun withoutHomeNothingIsFree() {
        assertTrue(AwayRules.freeApps(AwayState(apps = mapOf("app" to 1L)), today).isEmpty())
    }

    @Test
    fun aPassLastsHalfAnHourWithinTheBoot() {
        val pass = ClockMark(bootCount = 1, elapsedMs = 1_000, wallMs = 0)
        fun active(boot: Int, elapsed: Long) = AwayRules.isPassActive(pass, Now(boot, elapsed, 0, ZoneOffset.UTC))
        assertTrue(active(1, 1_000))
        assertTrue(active(1, 1_000 + AwayRules.PASS_MS - 1))
        assertFalse(active(1, 1_000 + AwayRules.PASS_MS))
        assertFalse(active(2, 2_000))
        assertFalse(AwayRules.isPassActive(null, Now(1, 0, 0, ZoneOffset.UTC)))
    }
}
