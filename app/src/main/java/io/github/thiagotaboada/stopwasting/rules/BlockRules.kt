package io.github.thiagotaboada.stopwasting.rules

/**
 * Decide whether the block screen must be shown. It triggers when the foreground app changes to a
 * blocked one, or when the unlock window ends while a blocked app is still in front. Otherwise the
 * same app would be blocked over and over while it stays in front.
 */
fun shouldShowBlock(
    current: String?,
    previous: String?,
    blocked: Set<String>,
    unlocked: Boolean,
    wasUnlocked: Boolean,
): Boolean =
    current != null && current in blocked && !unlocked && (current != previous || wasUnlocked)
