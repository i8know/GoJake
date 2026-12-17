package com.nusantara.gojekclone.data.device

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import com.nusantara.gojekclone.domain.model.LatLng
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.roundToInt

data class LiveGpsReading(
    val coords: LatLng,
    val speedKmh: Int,
)

class LocationTracker(private val context: Context) {

    @SuppressLint("MissingPermission")
    fun observeLocationUpdates(minIntervalMs: Long = 3_000L): Flow<LiveGpsReading> = callbackFlow {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            close()
            return@callbackFlow
        }

        val listener = LocationListener { location: Location ->
            trySend(
                LiveGpsReading(
                    coords = LatLng(location.latitude, location.longitude),
                    speedKmh = (location.speed * 3.6f).roundToInt().coerceAtLeast(0),
                ),
            )
        }

        val provider = when {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> null
        }

        if (provider != null) {
            runCatching {
                manager.getLastKnownLocation(provider)?.let { last ->
                    trySend(
                        LiveGpsReading(
                            coords = LatLng(last.latitude, last.longitude),
                            speedKmh = (last.speed * 3.6f).roundToInt().coerceAtLeast(0),
                        ),
                    )
                }
                manager.requestLocationUpdates(
                    provider,
                    minIntervalMs,
                    10f,
                    listener,
                    Looper.getMainLooper(),
                )
            }
        }

        awaitClose {
            runCatching { manager.removeUpdates(listener) }
        }
    }
}
