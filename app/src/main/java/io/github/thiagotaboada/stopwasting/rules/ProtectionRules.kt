package io.github.thiagotaboada.stopwasting.rules

/**
 * Whether blocking is on. It is off from the epoch day [offFrom] and comes back by itself on
 * [backOn], if there is one. Turning it off always starts the next day.
 */
data class BlockSwitch(val offFrom: Long? = null, val backOn: Long? = null) {

    fun isOn(today: Long): Boolean =
        offFrom == null || today < offFrom || (backOn != null && today >= backOn)

    /** On today, but about to be turned off. */
    fun isLeaving(today: Long): Boolean = offFrom != null && today < offFrom

    companion object {
        /** Turning it on, or cancelling a turn-off that hasn't started, applies at once. */
        val ON = BlockSwitch()

        fun offTomorrow(today: Long, onlyOneDay: Boolean) =
            BlockSwitch(offFrom = today + 1, backOn = if (onlyOneDay) today + 2 else null)
    }
}

enum class EmergencyMethod { WAIT, TYPE }

/** The methods turned off, each with the epoch day it comes back if the user asked for it again. */
data class EmergencyMethods(val off: Map<EmergencyMethod, Long?> = emptyMap()) {

    fun available(today: Long): Set<EmergencyMethod> =
        EmergencyMethod.entries.filterTo(mutableSetOf()) { it !in off || off[it]?.let { day -> today >= day } == true }

    /** What the user last asked for: a method that comes back tomorrow counts as on. */
    fun wanted(method: EmergencyMethod): Boolean = method !in off || off[method] != null

    /** One method always stays, so there is always a legitimate way out. */
    fun canTurnOff(method: EmergencyMethod, today: Long): Boolean = (available(today) - method).isNotEmpty()

    fun turnOff(method: EmergencyMethod, today: Long): EmergencyMethods =
        if (canTurnOff(method, today)) EmergencyMethods(off + (method to null)) else this

    /** Applies the next day, because it is more permissive. */
    fun turnOn(method: EmergencyMethod, today: Long): EmergencyMethods =
        if (wanted(method)) this else EmergencyMethods(off + (method to today + 1))

    /** Takes back a [turnOff] made seconds ago. */
    fun undoTurnOff(method: EmergencyMethod): EmergencyMethods = EmergencyMethods(off - method)
}

object NoticeRules {
    const val NOTICE_MS = 60_000L

    /** One minute before the unlock ends, unless the whole unlock lasts that long. */
    fun isDue(session: UnlockSession?, bootCount: Int, nowElapsedMs: Long): Boolean =
        session != null && session.durationMs > NOTICE_MS &&
            UnlockRules.isActive(session, bootCount, nowElapsedMs) &&
            nowElapsedMs >= session.startElapsedMs + session.durationMs - NOTICE_MS
}
