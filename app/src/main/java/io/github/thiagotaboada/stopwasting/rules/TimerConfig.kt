package io.github.thiagotaboada.stopwasting.rules

/** Timer settings. A shorter unlock, a longer cooldown and a lower limit are stricter. */
data class TimerConfig(
    val unlockMinutes: Int = 5,
    val cooldownMinutes: Int = 30,
    val dailyLimit: Int = 6,
) {
    /** Field by field, the stricter value of the two. */
    fun stricterOf(other: TimerConfig) = TimerConfig(
        unlockMinutes = minOf(unlockMinutes, other.unlockMinutes),
        cooldownMinutes = maxOf(cooldownMinutes, other.cooldownMinutes),
        dailyLimit = minOf(dailyLimit, other.dailyLimit),
    )

    companion object {
        val UNLOCK_MINUTES = 1..30
        val COOLDOWN_MINUTES = 0..120
        val DAILY_LIMIT = 1..20
    }
}

/** The config in force, plus a relaxed one waiting for [pendingFromDay] (epoch day). */
data class ConfigState(
    val current: TimerConfig = TimerConfig(),
    val pending: TimerConfig? = null,
    val pendingFromDay: Long = 0,
)

object ConfigRules {
    fun effective(state: ConfigState, today: Long): TimerConfig =
        if (state.pending != null && today >= state.pendingFromDay) state.pending else state.current

    /** The pending config, if it has not started yet. */
    fun upcoming(state: ConfigState, today: Long): TimerConfig? =
        state.pending?.takeIf { today < state.pendingFromDay }

    /** Tightening applies at once; relaxing waits until the next day. */
    fun change(state: ConfigState, requested: TimerConfig, today: Long): ConfigState {
        val now = effective(state, today).stricterOf(requested)
        return if (requested == now) ConfigState(now) else ConfigState(now, requested, today + 1)
    }
}
