package io.github.thiagotaboada.stopwasting.rules

import java.time.Instant
import java.time.ZoneId

/** A moment as seen by the device clocks. */
data class Now(val bootCount: Int, val elapsedMs: Long, val wallMs: Long, val zone: ZoneId)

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

/** The last unlock and how many unlocks were used on [day] (epoch day). */
data class UnlockState(val last: UnlockSession? = null, val day: Long = 0, val usesOnDay: Int = 0)

data class UnlockStatus(val usesToday: Int, val dailyLimit: Int, val cooldownRemainingMs: Long) {
    val remainingUses get() = (dailyLimit - usesToday).coerceAtLeast(0)
    val canUnlock get() = remainingUses > 0 && cooldownRemainingMs == 0L
}

object UnlockRules {
    private const val MINUTE_MS = 60_000L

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
        val usesToday = if (state.day == today(state, now)) state.usesOnDay else 0
        val cooldownRemaining = state.last?.let {
            val ends = it.startWallMs + it.durationMs + config.cooldownMinutes * MINUTE_MS
            (ends - trustedWallMs(state, now)).coerceAtLeast(0)
        } ?: 0
        return UnlockStatus(usesToday, config.dailyLimit, cooldownRemaining)
    }

    /** Starts an unlock if the rules allow it; null otherwise. */
    fun start(state: UnlockState, config: TimerConfig, now: Now): UnlockState? {
        val status = status(state, config, now)
        if (!status.canUnlock) return null
        val session = UnlockSession(
            bootCount = now.bootCount,
            startElapsedMs = now.elapsedMs,
            startWallMs = trustedWallMs(state, now),
            durationMs = config.unlockMinutes * MINUTE_MS,
        )
        return UnlockState(session, today(state, now), status.usesToday + 1)
    }
}
