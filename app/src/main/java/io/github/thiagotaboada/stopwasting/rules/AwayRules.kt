package io.github.thiagotaboada.stopwasting.rules

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** A point and how wrong it can be, as the phone reported it. */
data class Place(val latitude: Double, val longitude: Double, val errorM: Double)

/** Home since the epoch day [fromDay]. */
data class Home(val place: Place, val fromDay: Long)

/** [next] replaces [home] when its day comes. [apps] holds the day from which each one is free away from home. */
data class AwayState(val home: Home? = null, val next: Home? = null, val apps: Map<String, Long> = emptyMap())

enum class Whereabouts { HOME, AWAY, UNKNOWN }

/** Away from home the chosen apps open without the tag. What frees more waits until the next day. */
object AwayRules {
    const val RADIUS_M = 150.0

    /** How long the apps stay free before checking again. */
    const val PASS_MS = 30 * 60_000L

    fun home(state: AwayState, today: Long): Home? = state.next?.takeIf { today >= it.fromDay } ?: state.home

    /** The first home counts at once, because no app is free yet; moving it waits. */
    fun setHome(state: AwayState, place: Place, today: Long): AwayState {
        val current = home(state, today) ?: return state.copy(home = Home(place, today), next = null)
        return state.copy(home = current, next = Home(place, today + 1))
    }

    /** Also drops the apps, or forgetting it and saving another would skip the wait. */
    fun forgetHome(): AwayState = AwayState()

    fun free(state: AwayState, app: String, today: Long): AwayState =
        if (app in state.apps) state else state.copy(apps = state.apps + (app to today + 1))

    fun unfree(state: AwayState, app: String): AwayState = state.copy(apps = state.apps - app)

    /** Takes back an [unfree] made seconds ago of an app that was already free. */
    fun undoUnfree(state: AwayState, app: String, today: Long): AwayState =
        state.copy(apps = state.apps + (app to today))

    fun freeApps(state: AwayState, today: Long): Set<String> =
        if (home(state, today) == null) emptySet() else state.apps.filterValues { today >= it }.keys

    /** Only the monotonic clock counts, so a pass doesn't survive a reboot. */
    fun isPassActive(pass: ClockMark?, now: Now): Boolean =
        pass != null && pass.bootCount == now.bootCount && pass.elapsedUntil(now) in 0 until PASS_MS

    /** Certain only if it holds even with both errors against it. */
    fun locate(home: Place, here: Place): Whereabouts {
        val distance = distanceM(home, here)
        val error = home.errorM + here.errorM
        return when {
            distance - error > RADIUS_M -> Whereabouts.AWAY
            distance + error <= RADIUS_M -> Whereabouts.HOME
            else -> Whereabouts.UNKNOWN
        }
    }

    /** Great-circle distance (haversine). */
    fun distanceM(a: Place, b: Place): Double {
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val h = sin((lat2 - lat1) / 2).pow(2) +
            cos(lat1) * cos(lat2) * sin(Math.toRadians(b.longitude - a.longitude) / 2).pow(2)
        return 2 * EARTH_M * asin(sqrt(h.coerceAtMost(1.0)))
    }

    private const val EARTH_M = 6_371_000.0
}
