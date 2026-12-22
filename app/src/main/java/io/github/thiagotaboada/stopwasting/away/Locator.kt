package io.github.thiagotaboada.stopwasting.away

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.location.LocationCompat
import io.github.thiagotaboada.stopwasting.rules.AwayRules
import io.github.thiagotaboada.stopwasting.rules.Place
import io.github.thiagotaboada.stopwasting.rules.Whereabouts
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Asks for the location only while one of our screens is in front, so "while using the app" is
 * enough. It uses the system's own service, without Google's library.
 */
class Locator(private val context: Context) {

    private val manager = context.getSystemService(LocationManager::class.java)

    fun hasPermission(): Boolean = PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

    fun isEnabled(): Boolean = manager.isLocationEnabled

    /** Not being sure in time counts as not being away. */
    suspend fun whereabouts(home: Place): Whereabouts = withTimeoutOrNull(CHECK_MS) {
        places().map { AwayRules.locate(home, it) }.firstOrNull { it != Whereabouts.UNKNOWN }
    } ?: Whereabouts.UNKNOWN

    /** The best point found in a few seconds, or null. */
    suspend fun findHome(): Place? {
        var best: Place? = null
        withTimeoutOrNull(HOME_MS) {
            places().takeWhile { place ->
                if (place.errorM < (best?.errorM ?: Double.MAX_VALUE)) best = place
                place.errorM > GOOD_ERROR_M
            }.collect {}
        }
        return best
    }

    private fun places(): Flow<Place> = fixes().mapNotNull { fix ->
        val ageMs = SystemClock.elapsedRealtime() - fix.elapsedRealtimeNanos / 1_000_000
        if (ageMs > MAX_AGE_MS || !fix.hasAccuracy() || LocationCompat.isMock(fix)) null
        else Place(fix.latitude, fix.longitude, fix.accuracy.toDouble())
    }

    /** What the phone already knew and then a fresh fix from each source, as they arrive. */
    @SuppressLint("MissingPermission") // Checked first; the runCatching covers it being taken away meanwhile.
    private fun fixes(): Flow<Location> = callbackFlow {
        val sources = if (hasPermission()) SOURCES.filter { it in manager.getProviders(true) } else emptyList()
        val cancel = CancellationSignal()
        var pending = sources.size
        fun done() {
            pending--
            if (pending <= 0) close()
        }
        sources.forEach { source ->
            runCatching { manager.getLastKnownLocation(source) }.getOrNull()?.let { trySend(it) }
        }
        if (sources.isEmpty()) close()
        sources.forEach { source ->
            runCatching {
                manager.getCurrentLocation(source, cancel, context.mainExecutor) { fix ->
                    if (fix != null) trySend(fix)
                    done()
                }
            }.onFailure { done() }
        }
        awaitClose { cancel.cancel() }
    }

    companion object {
        /** Android asks for both together; the user picks the precise one. */
        val PERMISSIONS = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

        private val SOURCES = listOfNotNull(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) LocationManager.FUSED_PROVIDER else null,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
        )
        private const val CHECK_MS = 5_000L
        private const val HOME_MS = 15_000L
        private const val GOOD_ERROR_M = 30.0
        private const val MAX_AGE_MS = 2 * 60_000L
    }
}
