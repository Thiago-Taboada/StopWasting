package io.github.thiagotaboada.stopwasting.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrictRulesTest {

    private val today = 100L
    private val on = StrictSwitch(on = true)
    private val minute = 60_000L

    private fun cheats(count: Int, day: Long = today, switch: StrictSwitch = on) =
        (1..count).fold(emptyList<Cheat>()) { list, i -> StrictRules.add(list, CheatType.CLOCK, i.toLong(), day, switch) }

    private fun limit(limit: Int, cheats: List<Cheat>, day: Long) =
        StrictRules.apply(TimerConfig(dailyLimit = limit), cheats, day).dailyLimit

    @Test
    fun turningOffWaitsUntilTomorrow() {
        assertFalse(StrictSwitch().isOn(today))
        val leaving = on.turnOff(today)
        assertTrue(leaving.isOn(today))
        assertTrue(leaving.isLeaving(today))
        assertFalse(leaving.isOn(today + 1))
        assertFalse(on.isLeaving(today))
        // Turning it off again later doesn't bring it back for a day.
        assertFalse(leaving.turnOff(today + 1).isOn(today + 1))
    }

    @Test
    fun aCheatTakesAnUnlockOnlyTheNextDay() {
        val cheats = cheats(1)
        assertEquals(6, limit(6, cheats, today))
        assertEquals(5, limit(6, cheats, today + 1))
        assertEquals(6, limit(6, cheats, today + 2))
    }

    @Test
    fun atMostThreeAndOneIsAlwaysLeft() {
        val cheats = cheats(5)
        assertEquals(listOf(true, true, true, false, false), cheats.map { it.penalized })
        assertEquals(3, limit(6, cheats, today + 1))
        assertEquals(1, limit(2, cheats, today + 1))
        assertEquals(1, limit(1, cheats, today + 1))
    }

    @Test
    fun withStrictModeOffItIsOnlyLogged() {
        val cheats = cheats(1, switch = StrictSwitch())
        assertEquals(1, cheats.size)
        assertEquals(6, limit(6, cheats, today + 1))
    }

    @Test
    fun oldCheatsAreDropped() {
        val list = StrictRules.add(cheats(1, day = 70) + cheats(1, day = 71), CheatType.CLOCK, 0, today, on)
        assertEquals(listOf(71L, 100L), list.map { it.day })
    }

    @Test
    fun aPermissionCountsOnceAfterAMinute() {
        var watch = StrictRules.checkPermission(PermissionWatch(), granted = true, blocking = true, nowMs = 0).first
        fun check(granted: Boolean, at: Long): Boolean =
            StrictRules.checkPermission(watch, granted, blocking = true, nowMs = at).also { watch = it.first }.second

        assertFalse(check(false, 0))
        assertFalse(check(false, minute - 1))
        assertTrue(check(false, minute))
        assertFalse(check(false, 5 * minute))
        // Given back, it is watched again.
        assertFalse(check(true, 6 * minute))
        assertFalse(check(false, 7 * minute))
        assertTrue(check(false, 8 * minute))
    }

    @Test
    fun aPermissionGivenBackInTimeDoesNotCount() {
        val missing = PermissionWatch(blocking = true, missingSinceMs = 0)
        assertEquals(PermissionWatch(true) to false, StrictRules.checkPermission(missing, true, true, minute - 1))
    }

    @Test
    fun aPermissionDoesNotCountWithNothingToBlock() {
        val idle = PermissionWatch(blocking = false)
        assertEquals(idle to false, StrictRules.checkPermission(idle, false, false, 10 * minute))
    }

    @Test
    fun onlyAForceStopFromSettingsCounts() {
        fun check(description: String?, inFront: String? = "settings") =
            StrictRules.isForceStop(description, "app", inFront, "settings")
        assertTrue(check("stop app due to from pid 13584"))
        assertFalse(check("stop app due to installPackageLI"))
        assertFalse(check("remove task"))
        assertFalse(check(null))
        assertFalse(check("stop app due to from pid 13584", inFront = "launcher"))
        assertFalse(StrictRules.isForceStop("stop app due to from pid 1", "app", null, null))
    }

    @Test
    fun onlyMovingTheClockForwardByHandCounts() {
        assertEquals(0L to false, StrictRules.checkClock(null, 0, automatic = false))
        assertEquals(0L to false, StrictRules.checkClock(0, 5 * minute, automatic = false))
        assertEquals(6 * minute to true, StrictRules.checkClock(0, 6 * minute, automatic = false))
        assertEquals(6 * minute to false, StrictRules.checkClock(0, 6 * minute, automatic = true))
        // Back an hour and then right again: the reference never moved.
        assertEquals(0L to false, StrictRules.checkClock(0, -60 * minute, automatic = false))
        assertEquals(0L to false, StrictRules.checkClock(0, 0, automatic = false))
    }
}
