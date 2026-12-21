package io.github.thiagotaboada.stopwasting.rules

import java.time.ZoneId

/** A moment as seen by the device clocks. */
data class Now(val bootCount: Int, val elapsedMs: Long, val wallMs: Long, val zone: ZoneId) {
    fun mark() = ClockMark(bootCount, elapsedMs, wallMs)
}

/** A saved moment. */
data class ClockMark(val bootCount: Int, val elapsedMs: Long, val wallMs: Long) {
    /**
     * Time since this mark: monotonic within the same boot, so changing the phone's time does
     * nothing; after a reboot only the wall clock is left.
     */
    fun elapsedUntil(now: Now): Long =
        if (bootCount == now.bootCount) now.elapsedMs - elapsedMs else now.wallMs - wallMs
}
