package io.github.thiagotaboada.stopwasting.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class TagRulesTest {
    private val main = "A1"
    private val spare = "B2"
    private val stranger = "C3"

    @Test
    fun firstTagNeedsNoAuthorization() {
        assertEquals(TagFlow.AwaitingNewTag, TagRules.startAdd(emptyList()))
        val result = TagRules.onScan(TagFlow.AwaitingNewTag, main, emptyList())
        assertEquals(listOf(main), result.paired)
        assertEquals(TagFlow.Idle, result.flow)
        assertNull(result.error)
    }

    @Test
    fun addingSpareRequiresScanningCurrentTag() {
        val paired = listOf(main)
        assertEquals(TagFlow.AwaitingAuthToAdd, TagRules.startAdd(paired))

        val rejected = TagRules.onScan(TagFlow.AwaitingAuthToAdd, stranger, paired)
        assertEquals(TagError.NOT_PAIRED, rejected.error)
        assertEquals(TagFlow.AwaitingAuthToAdd, rejected.flow)

        val authorized = TagRules.onScan(TagFlow.AwaitingAuthToAdd, main, paired)
        assertEquals(TagFlow.AwaitingNewTag, authorized.flow)

        val added = TagRules.onScan(authorized.flow, spare, paired)
        assertEquals(listOf(main, spare), added.paired)
    }

    @Test
    fun sameTagCannotBePairedTwice() {
        val result = TagRules.onScan(TagFlow.AwaitingNewTag, main, listOf(main))
        assertEquals(TagError.ALREADY_PAIRED, result.error)
        assertEquals(listOf(main), result.paired)
    }

    @Test
    fun limitIsTwoTags() {
        val paired = listOf(main, spare)
        assertFalse(TagRules.canAdd(paired))
        val result = TagRules.onScan(TagFlow.AwaitingNewTag, stranger, paired)
        assertEquals(TagError.LIMIT_REACHED, result.error)
        assertEquals(paired, result.paired)
    }

    @Test
    fun removingWithTheOtherTag() {
        val paired = listOf(main, spare)
        val result = TagRules.onScan(TagRules.startRemove(main, paired), spare, paired)
        assertEquals(listOf(spare), result.paired)
        assertEquals(TagFlow.Idle, result.flow)
    }

    @Test
    fun removingRequiresAPairedTag() {
        val paired = listOf(main, spare)
        val result = TagRules.onScan(TagRules.startRemove(main, paired), stranger, paired)
        assertEquals(TagError.NOT_PAIRED, result.error)
        assertEquals(paired, result.paired)
    }

    @Test
    fun theLastTagCanOnlyBeReplaced() {
        val paired = listOf(main)
        val flow = TagRules.startRemove(main, paired)
        assertEquals(TagFlow.AwaitingAuthToReplace, flow)

        val rejected = TagRules.onScan(flow, stranger, paired)
        assertEquals(TagError.NOT_PAIRED, rejected.error)

        // Until the new one is scanned, the current tag stays paired.
        val authorized = TagRules.onScan(flow, main, paired)
        assertEquals(paired, authorized.paired)
        assertEquals(TagError.ALREADY_PAIRED, TagRules.onScan(authorized.flow, main, paired).error)

        val replaced = TagRules.onScan(authorized.flow, spare, paired)
        assertEquals(listOf(spare), replaced.paired)
        assertEquals(TagFlow.Idle, replaced.flow)
    }

    @Test
    fun scansOutsideAFlowChangeNothing() {
        val result = TagRules.onScan(TagFlow.Idle, stranger, listOf(main))
        assertEquals(listOf(main), result.paired)
        assertNull(result.error)
    }
}
