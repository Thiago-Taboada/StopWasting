package io.github.thiagotaboada.stopwasting.rules

/** The chosen apps, plus the ones on their way out and the epoch day each one is released. */
data class BlockList(val apps: Set<String> = emptySet(), val releases: Map<String, Long> = emptyMap()) {
    /** What the user last asked for: a release that hasn't arrived counts as off. */
    val wanted get() = apps - releases.keys
}

/** Blocking an app applies at once; releasing it waits until the next day, like the limits. */
object BlockListRules {

    /** Apps in the list today, whether or not anything can block them (see [enforced]). */
    fun inForce(list: BlockList, today: Long): Set<String> =
        list.apps.filterTo(mutableSetOf()) { app -> list.releases[app].let { it == null || today < it } }

    /**
     * Apps to block right now: none while blocking is off, or without a paired tag, as there would
     * be no way to unlock.
     */
    fun enforced(list: BlockList, hasTags: Boolean, switch: BlockSwitch, today: Long): Set<String> =
        if (hasTags && switch.isOn(today)) inForce(list, today) else emptySet()

    /** Also cancels a release that was waiting. */
    fun block(list: BlockList, app: String, today: Long): BlockList =
        settled(list, today).let { BlockList(it.apps + app, it.releases - app) }

    fun release(list: BlockList, app: String, today: Long): BlockList =
        settled(list, today).let { if (app in it.wanted) it.copy(releases = it.releases + (app to today + 1)) else it }

    /** Takes back a [block] made seconds ago; the screen only offers it for apps that were free. */
    fun undoBlock(list: BlockList, app: String): BlockList = BlockList(list.apps - app, list.releases - app)

    /** Drops the releases that already happened. */
    private fun settled(list: BlockList, today: Long): BlockList =
        inForce(list, today).let { apps -> BlockList(apps, list.releases.filterKeys { it in apps }) }
}
