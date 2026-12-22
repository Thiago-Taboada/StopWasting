package io.github.thiagotaboada.stopwasting.rules

import java.time.ZoneOffset
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencyRulesTest {
    private val minute = 60_000L
    private val day = 24 * 60 * minute
    private val config = TimerConfig(unlockMinutes = 5, cooldownMinutes = 30, dailyLimit = 1)
    private val t0 = Now(7, elapsedMs = 1_000, wallMs = 20_000 * day + 10 * 60 * minute, zone = ZoneOffset.UTC)

    private fun Now.plus(ms: Long) = copy(elapsedMs = elapsedMs + ms, wallMs = wallMs + ms)

    @Test
    fun ignoresCooldownAndLimitWithoutUsingAUse() {
        // The only normal use is spent and the cooldown is running.
        val used = UnlockRules.start(UnlockState(), config, t0)!!
        val now = t0.plus(10 * minute)
        assertFalse(UnlockRules.status(used, config, now).canUnlock)

        val emergency = UnlockRules.startEmergency(used, now)
        assertNotNull(emergency)
        assertEquals(1, emergency!!.usesOnDay)
        assertTrue(UnlockRules.isActive(emergency.last, 7, now.elapsedMs))
    }

    @Test
    fun onlyOncePerDay() {
        val first = UnlockRules.startEmergency(UnlockState(), t0)!!
        val later = t0.plus(2 * 60 * minute)
        assertFalse(UnlockRules.status(first, config, later).emergencyAvailable)
        assertNull(UnlockRules.startEmergency(first, later))
        assertNotNull(UnlockRules.startEmergency(first, t0.plus(day)))
    }

    @Test
    fun aNormalCooldownFollows() {
        val state = UnlockRules.startEmergency(UnlockState(), t0)!!
        val afterIt = t0.plus(UnlockRules.EMERGENCY_DURATION_MS)
        assertEquals(30 * minute, UnlockRules.status(state, config, afterIt).cooldownRemainingMs)
    }

    @Test
    fun randomTextUsesOnlyTheAlphabet() {
        val text = EmergencyRules.randomText(Random(1))
        assertEquals(EmergencyRules.TEXT_LENGTH, text.length)
        assertTrue(text.none { it in "01OIL" || it.isLowerCase() })
    }

    private val text = EmergencyRules.randomText(Random(1))

    private fun typeBlock(progress: TypingProgress, block: String) =
        block.indices.fold(progress) { p, i -> EmergencyRules.type(text, p, p.typed + block[i]) }

    @Test
    fun finishingABlockMovesToTheNext() {
        val block = EmergencyRules.block(text, 0)
        val almost = typeBlock(TypingProgress(), block.dropLast(1))
        assertEquals(TypingProgress(0, block.dropLast(1)), almost)
        assertEquals(4, almost.charsDone)
        assertEquals(TypingProgress(1), EmergencyRules.type(text, almost, block))
    }

    @Test
    fun caseAndSpacesDoNotMatter() {
        val block = EmergencyRules.block(text, 0)
        assertEquals(TypingProgress(1), typeBlock(TypingProgress(), block.take(2) + " " + block.drop(2)))
        assertEquals(TypingProgress(1), typeBlock(TypingProgress(), EmergencyRules.block(text, 0).lowercase()))
    }

    @Test
    fun aWrongBlockDoesNotAdvanceAndCanBeFixed() {
        val block = EmergencyRules.block(text, 0)
        val wrong = typeBlock(TypingProgress(), block.dropLast(1) + "0")
        assertEquals(0, wrong.doneBlocks)
        val fixed = EmergencyRules.type(text, EmergencyRules.type(text, wrong, block.dropLast(1)), block)
        assertEquals(TypingProgress(1), fixed)
    }

    @Test
    fun pastingChangesNothing() {
        val block = EmergencyRules.block(text, 0)
        val pasted = EmergencyRules.type(text, TypingProgress(), block)
        assertEquals(TypingProgress(pasteRejected = true), pasted)
        // Selecting what was typed and pasting over it is still a paste.
        val typed = typeBlock(TypingProgress(), "0000")
        assertTrue(EmergencyRules.type(text, typed, block).pasteRejected)
        // The next key clears the warning.
        assertFalse(EmergencyRules.type(text, pasted, block.take(1)).pasteRejected)
    }

    @Test
    fun typingEveryBlockCompletesTheText() {
        val end = (0 until EmergencyRules.BLOCKS).fold(TypingProgress()) { p, i ->
            assertFalse(p.isComplete)
            typeBlock(p, EmergencyRules.block(text, i))
        }
        assertTrue(end.isComplete)
        assertEquals(EmergencyRules.TEXT_LENGTH, end.charsDone)
        assertEquals(end, EmergencyRules.type(text, end, ""))
    }

    @Test
    fun recoveryTakes24Hours() {
        val mark = t0.mark()
        assertEquals(minute, RecoveryRules.remainingMs(mark, t0.plus(day - minute)))
        assertTrue(RecoveryRules.isComplete(mark, t0.plus(day)))
    }

    @Test
    fun recoveryIgnoresClockChangesWithinABoot() {
        val mark = t0.mark()
        val cheat = t0.plus(minute).copy(wallMs = t0.wallMs + 2 * day)
        assertFalse(RecoveryRules.isComplete(mark, cheat))
    }

    @Test
    fun recoverySurvivesAReboot() {
        val afterReboot = Now(8, elapsedMs = 5_000, wallMs = t0.wallMs + 10 * 60 * minute, zone = ZoneOffset.UTC)
        assertEquals(14 * 60 * minute, RecoveryRules.remainingMs(t0.mark(), afterReboot))
    }
}
