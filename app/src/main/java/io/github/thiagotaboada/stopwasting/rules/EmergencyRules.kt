package io.github.thiagotaboada.stopwasting.rules

import kotlin.random.Random

/** How far the emergency text has been typed: finished blocks plus the one being written. */
data class TypingProgress(val doneBlocks: Int = 0, val typed: String = "", val pasteRejected: Boolean = false) {
    val isComplete get() = doneBlocks == EmergencyRules.BLOCKS
    val charsDone get() = doneBlocks * EmergencyRules.BLOCK_LENGTH + EmergencyRules.normalize(typed).length
}

/** The two ways to earn the emergency unlock: waiting with the screen open, or typing a text. */
object EmergencyRules {
    const val WAIT_MS = 15 * 60_000L
    const val TEXT_LENGTH = 200
    const val BLOCK_LENGTH = 5
    const val BLOCKS = TEXT_LENGTH / BLOCK_LENGTH

    // No look-alikes (0/O, 1/I/L) and no real words, so it has to be copied character by character.
    private const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    fun randomText(random: Random = Random.Default): String =
        String(CharArray(TEXT_LENGTH) { ALPHABET[random.nextInt(ALPHABET.length)] })

    /** Spaces and case don't count: keyboards add the first and change the second. */
    fun normalize(typed: String): String = typed.filterNot { it.isWhitespace() }.uppercase()

    fun block(text: String, index: Int): String =
        text.drop(index * BLOCK_LENGTH).take(BLOCK_LENGTH)

    /**
     * Applies an edit of the current block. A finished block moves on to the next one; adding more
     * than one character at once is a paste and changes nothing.
     */
    fun type(text: String, progress: TypingProgress, input: String): TypingProgress = when {
        progress.isComplete -> progress
        insertedCount(progress.typed, input) > 1 -> progress.copy(pasteRejected = true)
        normalize(input) == block(text, progress.doneBlocks) -> TypingProgress(progress.doneBlocks + 1)
        else -> TypingProgress(progress.doneBlocks, normalize(input).take(BLOCK_LENGTH))
    }

    /** Characters [new] adds to [old], so replacing a selection counts too. */
    private fun insertedCount(old: String, new: String): Int {
        val prefix = old.commonPrefixWith(new).length
        val suffix = old.drop(prefix).commonSuffixWith(new.drop(prefix)).length
        return new.length - prefix - suffix
    }
}

/** Recovery when both tags are lost: new tags can be paired without scanning after 24 h. */
object RecoveryRules {
    const val WAIT_MS = 24 * 60 * 60_000L

    fun remainingMs(startedAt: ClockMark, now: Now): Long =
        (WAIT_MS - startedAt.elapsedUntil(now)).coerceAtLeast(0)

    fun isComplete(startedAt: ClockMark, now: Now): Boolean = remainingMs(startedAt, now) == 0L
}
