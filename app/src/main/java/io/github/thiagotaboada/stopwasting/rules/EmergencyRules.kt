package io.github.thiagotaboada.stopwasting.rules

import kotlin.random.Random

/** The two ways to earn the emergency unlock: waiting with the screen open, or typing a text. */
object EmergencyRules {
    const val WAIT_MS = 15 * 60_000L
    const val TEXT_LENGTH = 200

    // No look-alikes (0/O, 1/I/L) and no real words, so it has to be copied character by character.
    private const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    fun randomText(random: Random = Random.Default): String =
        String(CharArray(TEXT_LENGTH) { ALPHABET[random.nextInt(ALPHABET.length)] })

    /** Spaces and case don't count: the text is shown in groups and keyboards change case. */
    fun normalize(typed: String): String = typed.filterNot { it.isWhitespace() }.uppercase()

    fun matches(target: String, typed: String): Boolean = normalize(typed) == target

    /** Rejects changes that add more than one character at once, which blocks pasting. */
    fun acceptsEdit(old: String, new: String): Boolean = new.length <= old.length + 1
}

/** Recovery when both tags are lost: new tags can be paired without scanning after 24 h. */
object RecoveryRules {
    const val WAIT_MS = 24 * 60 * 60_000L

    fun remainingMs(startedAt: ClockMark, now: Now): Long =
        (WAIT_MS - startedAt.elapsedUntil(now)).coerceAtLeast(0)

    fun isComplete(startedAt: ClockMark, now: Now): Boolean = remainingMs(startedAt, now) == 0L
}
