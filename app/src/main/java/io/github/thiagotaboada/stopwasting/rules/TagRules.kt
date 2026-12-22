package io.github.thiagotaboada.stopwasting.rules

/** Where the tag management flow is waiting for a scan. */
sealed interface TagFlow {
    data object Idle : TagFlow

    /** Adding a tag when one is already paired: the current tag must be scanned first. */
    data object AwaitingAuthToAdd : TagFlow

    data object AwaitingNewTag : TagFlow

    data class AwaitingAuthToRemove(val uid: String) : TagFlow

    /** The only tag can't be removed, just replaced: it is scanned first and the new one after. */
    data object AwaitingAuthToReplace : TagFlow

    data class AwaitingReplacement(val oldUid: String) : TagFlow
}

enum class TagError { NOT_PAIRED, ALREADY_PAIRED, LIMIT_REACHED }

data class TagScanResult(val flow: TagFlow, val paired: List<String>, val error: TagError? = null)

/**
 * Pairing and removal of tags. Any change to the paired list requires scanning a tag that is
 * already paired, so a random NFC card (a bank card, for example) cannot be added to cheat.
 */
object TagRules {
    const val MAX_TAGS = 2

    fun canAdd(paired: List<String>): Boolean = paired.size < MAX_TAGS

    fun startAdd(paired: List<String>): TagFlow =
        if (paired.isEmpty()) TagFlow.AwaitingNewTag else TagFlow.AwaitingAuthToAdd

    /** Removing the last tag would release every app at once, so it can only be replaced. */
    fun canRemove(paired: List<String>): Boolean = paired.size > 1

    fun startRemove(uid: String, paired: List<String>): TagFlow =
        if (canRemove(paired)) TagFlow.AwaitingAuthToRemove(uid) else TagFlow.AwaitingAuthToReplace

    fun onScan(flow: TagFlow, uid: String, paired: List<String>): TagScanResult = when (flow) {
        TagFlow.Idle -> TagScanResult(flow, paired)

        TagFlow.AwaitingAuthToAdd ->
            if (uid in paired) TagScanResult(TagFlow.AwaitingNewTag, paired)
            else TagScanResult(flow, paired, TagError.NOT_PAIRED)

        TagFlow.AwaitingNewTag -> when {
            uid in paired -> TagScanResult(flow, paired, TagError.ALREADY_PAIRED)
            !canAdd(paired) -> TagScanResult(TagFlow.Idle, paired, TagError.LIMIT_REACHED)
            else -> TagScanResult(TagFlow.Idle, paired + uid)
        }

        is TagFlow.AwaitingAuthToRemove ->
            if (uid in paired) TagScanResult(TagFlow.Idle, paired - flow.uid)
            else TagScanResult(flow, paired, TagError.NOT_PAIRED)

        TagFlow.AwaitingAuthToReplace ->
            if (uid in paired) TagScanResult(TagFlow.AwaitingReplacement(uid), paired)
            else TagScanResult(flow, paired, TagError.NOT_PAIRED)

        is TagFlow.AwaitingReplacement ->
            if (uid in paired) TagScanResult(flow, paired, TagError.ALREADY_PAIRED)
            else TagScanResult(TagFlow.Idle, paired.map { if (it == flow.oldUid) uid else it })
    }
}
