package io.github.thiagotaboada.stopwasting.rules

enum class CheatType { FORCE_STOP, PERMISSION, CLOCK }

/** A detected cheat. [day] is the trusted day it was detected; the penalty applies the next one. */
data class Cheat(val type: CheatType, val wallMs: Long, val day: Long, val penalized: Boolean)

/** Turning strict mode on applies at once; it is off from the epoch day [offFrom]. */
data class StrictSwitch(val on: Boolean = false, val offFrom: Long? = null) {

    fun isOn(today: Long): Boolean = on && (offFrom == null || today < offFrom)

    /** On today, but about to be turned off. */
    fun isLeaving(today: Long): Boolean = isOn(today) && offFrom != null

    fun turnOff(today: Long): StrictSwitch = if (isOn(today)) copy(offFrom = today + 1) else StrictSwitch()
}

/**
 * Whether something was being blocked the last time the permissions were fine, and since when one
 * of them is missing.
 */
data class PermissionWatch(val blocking: Boolean = false, val missingSinceMs: Long? = null)

/** Only what the user did for sure is a cheat; anything doubtful is ignored. */
object StrictRules {
    const val MAX_PENALTIES = 3
    const val HISTORY_DAYS = 30

    /** Time to give a permission back, in case it was a mistake. */
    const val PERMISSION_GRACE_MS = 60_000L
    const val CLOCK_TOLERANCE_MS = 5 * 60_000L

    /** Adds a cheat and drops the ones that are no longer shown. */
    fun add(cheats: List<Cheat>, type: CheatType, wallMs: Long, today: Long, switch: StrictSwitch): List<Cheat> {
        val penalized = switch.isOn(today) && cheats.count { it.penalized && it.day == today } < MAX_PENALTIES
        return recent(cheats, today) + Cheat(type, wallMs, today, penalized)
    }

    fun recent(cheats: List<Cheat>, today: Long): List<Cheat> = cheats.filter { it.day > today - HISTORY_DAYS }

    /** Yesterday's cheats that take an unlock away today. */
    fun penalties(cheats: List<Cheat>, today: Long): List<Cheat> = cheats.filter { it.penalized && it.day == today - 1 }

    /** One unlock is always left. */
    fun apply(config: TimerConfig, cheats: List<Cheat>, today: Long): TimerConfig =
        config.copy(dailyLimit = (config.dailyLimit - penalties(cheats, today).size).coerceAtLeast(1))

    /** Returns the new watch and whether taking the permission away just became a cheat. */
    fun checkPermission(
        watch: PermissionWatch,
        granted: Boolean,
        blocking: Boolean,
        nowMs: Long,
    ): Pair<PermissionWatch, Boolean> {
        val since = watch.missingSinceMs
        return when {
            granted -> PermissionWatch(blocking) to false
            !watch.blocking -> watch to false
            since == null || nowMs < since -> watch.copy(missingSinceMs = nowMs) to false
            // Counted once: it isn't watched again until the permission is back.
            nowMs - since >= PERMISSION_GRACE_MS -> PermissionWatch() to true
            else -> watch to false
        }
    }

    /**
     * Android gives the same reason to a force stop, an update and leaving the recents list; only
     * the description tells them apart. Phone makers also stop apps on their own to save battery,
     * so the user must have been in the system settings.
     */
    fun isForceStop(description: String?, packageName: String, appInFront: String?, settingsApp: String?): Boolean =
        description?.startsWith("stop $packageName due to from pid") == true &&
            settingsApp != null && appInFront == settingsApp

    /**
     * [offsetMs] is the wall clock minus the monotonic one: it only changes when the time is set.
     * Returns the reference for the next check and whether the clock was moved forward by hand.
     * Going back is no advantage, and neither is returning to the right time afterwards.
     */
    fun checkClock(referenceMs: Long?, offsetMs: Long, automatic: Boolean): Pair<Long, Boolean> = when {
        referenceMs == null || automatic -> offsetMs to false
        offsetMs - referenceMs > CLOCK_TOLERANCE_MS -> offsetMs to true
        else -> referenceMs to false
    }
}
