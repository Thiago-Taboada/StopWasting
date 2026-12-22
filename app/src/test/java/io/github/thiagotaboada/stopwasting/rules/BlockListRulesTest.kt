package io.github.thiagotaboada.stopwasting.rules

import org.junit.Assert.assertEquals
import org.junit.Test

class BlockListRulesTest {
    private val today = 100L
    private val list = BlockList(setOf("social", "video"))

    @Test
    fun blockingAppliesAtOnce() {
        val result = BlockListRules.block(list, "games", today)
        assertEquals(setOf("social", "video", "games"), BlockListRules.inForce(result, today))
    }

    @Test
    fun releasingWaitsUntilTomorrow() {
        val result = BlockListRules.release(list, "social", today)
        assertEquals(setOf("video"), result.wanted)
        assertEquals(setOf("social", "video"), BlockListRules.inForce(result, today))
        assertEquals(setOf("video"), BlockListRules.inForce(result, today + 1))
    }

    @Test
    fun releasingAgainDoesNotDelayIt() {
        val once = BlockListRules.release(list, "social", today)
        assertEquals(once, BlockListRules.release(once, "social", today))
    }

    @Test
    fun blockingAgainCancelsTheRelease() {
        val released = BlockListRules.release(list, "social", today)
        assertEquals(list, BlockListRules.block(released, "social", today))
    }

    @Test
    fun aReleasedAppStaysFreeAfterOtherChanges() {
        val released = BlockListRules.release(list, "social", today)
        val later = BlockListRules.block(released, "games", today + 1)
        assertEquals(BlockList(setOf("video", "games")), later)
    }

    @Test
    fun undoLeavesTheListAsItWas() {
        assertEquals(list, BlockListRules.undoBlock(BlockListRules.block(list, "games", today), "games"))
    }

    @Test
    fun nothingIsBlockedWithoutTags() {
        assertEquals(emptySet<String>(), BlockListRules.enforced(list, hasTags = false, BlockSwitch.ON, today))
        assertEquals(list.apps, BlockListRules.enforced(list, hasTags = true, BlockSwitch.ON, today))
    }

    @Test
    fun nothingIsBlockedWhileTurnedOff() {
        val switch = BlockSwitch.offTomorrow(today, onlyOneDay = true)
        assertEquals(list.apps, BlockListRules.enforced(list, hasTags = true, switch, today))
        assertEquals(emptySet<String>(), BlockListRules.enforced(list, hasTags = true, switch, today + 1))
        assertEquals(list.apps, BlockListRules.enforced(list, hasTags = true, switch, today + 2))
    }
}
