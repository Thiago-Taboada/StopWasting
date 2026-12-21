package io.github.thiagotaboada.stopwasting.rules

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockRulesTest {
    private val blocked = setOf("com.instagram.android")

    @Test
    fun blocksWhenSwitchingToBlockedApp() {
        assertTrue(shouldShowBlock("com.instagram.android", "com.launcher", blocked))
    }

    @Test
    fun doesNotRepeatWhileSameAppStaysInFront() {
        assertFalse(shouldShowBlock("com.instagram.android", "com.instagram.android", blocked))
    }

    @Test
    fun ignoresAppsNotBlocked() {
        assertFalse(shouldShowBlock("com.whatsapp", "com.launcher", blocked))
    }

    @Test
    fun ignoresUnknownForeground() {
        assertFalse(shouldShowBlock(null, "com.launcher", blocked))
    }
}
