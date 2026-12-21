package io.github.thiagotaboada.stopwasting.rules

/**
 * Decide whether the block screen must be shown. It triggers only when the foreground app
 * changes to a blocked one, so the same app is not blocked over and over while it stays in front.
 */
fun shouldShowBlock(current: String?, previous: String?, blocked: Set<String>): Boolean =
    current != null && current != previous && current in blocked
