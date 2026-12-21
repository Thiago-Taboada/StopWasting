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
        val result = TagRules.onScan(TagRules.startRemove(main), spare, paired)
        assertEquals(listOf(spare), result.paired)
        assertEquals(TagFlow.Idle, result.flow)
    }

    @Test
    fun removingRequiresAPairedTag() {
        val paired = listOf(main, spare)
        val result = TagRules.onScan(TagRules.startRemove(main), stranger, paired)
        assertEquals(TagError.NOT_PAIRED, result.error)
        assertEquals(paired, result.paired)
    }

    @Test
    fun scansOutsideAFlowChangeNothing() {
        val result = TagRules.onScan(TagFlow.Idle, stranger, listOf(main))
        assertEquals(listOf(main), result.paired)
        assertNull(result.error)
    }
}
