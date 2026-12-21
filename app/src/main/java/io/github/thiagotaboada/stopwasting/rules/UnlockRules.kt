package io.github.thiagotaboada.stopwasting.rules

/**
 * An unlock window measured with the monotonic clock (elapsedRealtime), so changing the phone's
 * time has no effect. That clock restarts on reboot, so the session is tied to the boot count.
 */
data class UnlockSession(val bootCount: Int, val endsAtElapsedMs: Long)

object UnlockRules {
    const val UNLOCK_DURATION_MS = 5 * 60_000L

    fun start(bootCount: Int, nowElapsedMs: Long): UnlockSession =
        UnlockSession(bootCount, nowElapsedMs + UNLOCK_DURATION_MS)

    fun isActive(session: UnlockSession?, bootCount: Int, nowElapsedMs: Long): Boolean =
        session != null && session.bootCount == bootCount && nowElapsedMs < session.endsAtElapsedMs
}
