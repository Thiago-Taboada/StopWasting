package io.github.thiagotaboada.stopwasting.rules

/**
 * Decide whether the block screen must be shown. It triggers when the foreground app changes to a
 * blocked one, or when the app in front stops being allowed: the unlock ends, or blocking comes
 * back at midnight. Otherwise the same app would be blocked over and over while it stays in front.
 * [wasAllowed] is whether the [previous] app could be used in the last check.
 */
fun shouldShowBlock(
    current: String?,
    previous: String?,
    blocked: Set<String>,
    unlocked: Boolean,
    wasAllowed: Boolean,
): Boolean =
    current != null && current in blocked && !unlocked && (current != previous || wasAllowed)
