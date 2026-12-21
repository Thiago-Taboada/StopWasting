package io.github.thiagotaboada.stopwasting.rules

import java.time.Instant

/**
 * The last unlock. Its window is measured with the monotonic clock (elapsedRealtime), so changing
 * the phone's time has no effect. That clock restarts on reboot, so the session is tied to the boot
 * count; the wall time is kept to carry the cooldown and the day across reboots.
 */
data class UnlockSession(
    val bootCount: Int,
    val startElapsedMs: Long,
    val startWallMs: Long,
    val durationMs: Long,
)

/**
 * The last unlock, how many unlocks were used on [day] and the day the emergency unlock was last
 * used (epoch days).
 */
data class UnlockState(
    val last: UnlockSession? = null,
    val day: Long = 0,
    val usesOnDay: Int = 0,
    val emergencyDay: Long? = null,
)

data class UnlockStatus(
    val usesToday: Int,
    val dailyLimit: Int,
    val cooldownRemainingMs: Long,
    val emergencyAvailable: Boolean,
) {
    val remainingUses get() = (dailyLimit - usesToday).coerceAtLeast(0)
    val canUnlock get() = remainingUses > 0 && cooldownRemainingMs == 0L
}

object UnlockRules {
    private const val MINUTE_MS = 60_000L
    const val EMERGENCY_DURATION_MS = 5 * MINUTE_MS

    fun isActive(session: UnlockSession?, bootCount: Int, nowElapsedMs: Long): Boolean =
        session != null && session.bootCount == bootCount &&
            nowElapsedMs < session.startElapsedMs + session.durationMs

    /**
     * Wall time derived from the monotonic clock while the boot lasts, so moving the phone's clock
     * neither skips the cooldown nor starts a new day. After a reboot the wall clock is used.
     */
    fun trustedWallMs(state: UnlockState, now: Now): Long {
        val last = state.last
        return if (last != null && last.bootCount == now.bootCount) {
            last.startWallMs + (now.elapsedMs - last.startElapsedMs)
        } else {
            now.wallMs
        }
    }

    fun today(state: UnlockState, now: Now): Long =
        Instant.ofEpochMilli(trustedWallMs(state, now)).atZone(now.zone).toLocalDate().toEpochDay()

    /** The cooldown counts from the end of the unlock's planned window. */
    fun status(state: UnlockState, config: TimerConfig, now: Now): UnlockStatus {
        val today = today(state, now)
        val usesToday = if (state.day == today) state.usesOnDay else 0
        val cooldownRemaining = state.last?.let {
            val ends = it.startWallMs + it.durationMs + config.cooldownMinutes * MINUTE_MS
            (ends - trustedWallMs(state, now)).coerceAtLeast(0)
        } ?: 0
        return UnlockStatus(usesToday, config.dailyLimit, cooldownRemaining, state.emergencyDay != today)
    }

    /** Starts an unlock if the rules allow it; null otherwise. */
    fun start(state: UnlockState, config: TimerConfig, now: Now): UnlockState? {
        val status = status(state, config, now)
        if (!status.canUnlock) return null
        val session = session(state, now, config.unlockMinutes * MINUTE_MS)
        return state.copy(last = session, day = today(state, now), usesOnDay = status.usesToday + 1)
    }

    /**
     * The emergency unlock: once a day, on top of the normal uses and ignoring the cooldown.
     * A normal cooldown follows it, because it becomes the last unlock.
     */
    fun startEmergency(state: UnlockState, now: Now): UnlockState? {
        val today = today(state, now)
        if (state.emergencyDay == today) return null
        return state.copy(
            last = session(state, now, EMERGENCY_DURATION_MS),
            day = today,
            usesOnDay = if (state.day == today) state.usesOnDay else 0,
            emergencyDay = today,
        )
    }

    private fun session(state: UnlockState, now: Now, durationMs: Long) = UnlockSession(
        bootCount = now.bootCount,
        startElapsedMs = now.elapsedMs,
        startWallMs = trustedWallMs(state, now),
        durationMs = durationMs,
    )
}
