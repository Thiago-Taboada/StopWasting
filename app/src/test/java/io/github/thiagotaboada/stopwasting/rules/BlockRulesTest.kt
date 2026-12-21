package io.github.thiagotaboada.stopwasting.rules

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockRulesTest {
    private val ig = "com.instagram.android"
    private val blocked = setOf(ig)

    private fun check(
        current: String?,
        previous: String?,
        unlocked: Boolean = false,
        wasUnlocked: Boolean = false,
    ) = shouldShowBlock(current, previous, blocked, unlocked, wasUnlocked)

    @Test
    fun blocksWhenSwitchingToBlockedApp() {
        assertTrue(check(ig, "com.launcher"))
    }

    @Test
    fun doesNotRepeatWhileSameAppStaysInFront() {
        assertFalse(check(ig, ig))
    }

    @Test
    fun ignoresAppsNotBlocked() {
        assertFalse(check("com.whatsapp", "com.launcher"))
    }

    @Test
    fun ignoresUnknownForeground() {
        assertFalse(check(null, "com.launcher"))
    }

    @Test
    fun allowsBlockedAppWhileUnlocked() {
        assertFalse(check(ig, "com.launcher", unlocked = true, wasUnlocked = true))
    }

    @Test
    fun blocksWhenUnlockEndsWithAppInFront() {
        assertTrue(check(ig, ig, unlocked = false, wasUnlocked = true))
    }
}
