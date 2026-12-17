package com.nusantara.gojekclone.data.device

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.nusantara.gojekclone.domain.model.NetworkQuality
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class NetworkMonitor(private val context: Context) {

    fun observeSignal(): Flow<SignalSnapshot> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            trySend(SignalSnapshot(isConnected = true, quality = NetworkQuality.FAST_4G, latencyMs = 45, recommendLiteMode = false))
            close()
            return@callbackFlow
        }

        fun evaluateCurrent(): SignalSnapshot {
            val active = cm.activeNetwork
            val caps = cm.getNetworkCapabilities(active)
            val connected = caps != null &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            if (!connected) {
                return SignalSnapshot(
                    isConnected = false,
                    quality = NetworkQuality.OFFLINE,
                    latencyMs = 9999,
                    recommendLiteMode = true,
                )
            }
            val downKbps = caps?.linkDownstreamBandwidthKbps ?: 10_000
            val isSlow = downKbps in 1..250
            val latencyMs = if (isSlow) 1850 else 42
            val quality = if (isSlow) NetworkQuality.SLOW_2G else NetworkQuality.FAST_4G
            return SignalSnapshot(
                isConnected = true,
                quality = quality,
                latencyMs = latencyMs,
                recommendLiteMode = SafetyAndOfflineRules.shouldSuggestLiteMode(latencyMs, true),
            )
        }

        trySend(evaluateCurrent())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(evaluateCurrent())
            }

            override fun onLost(network: Network) {
                trySend(evaluateCurrent())
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(evaluateCurrent())
            }
        }

        runCatching { cm.registerDefaultNetworkCallback(callback) }
        awaitClose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }
}
