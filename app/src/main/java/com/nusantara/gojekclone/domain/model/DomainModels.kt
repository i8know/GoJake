package com.nusantara.gojekclone.domain.model

data class LatLng(
    val lat: Double,
    val lng: Double,
)

enum class SafetyTriggerType { SOS, DEV, STOP }

enum class SafetyAlertStatus { OPEN, RESOLVED }

enum class NetworkQuality(val label: String) {
    FAST_4G("4G Stabil"),
    SLOW_2G("2G Lambat"),
    OFFLINE("Offline"),
}

enum class FallbackChannel { DATA, SMS }

enum class SyncState { PEND, SYNCED, FAILED }

enum class ServiceType(val label: String, val baseFare: Int, val farePerKm: Int) {
    GORIDE("GoRide", 10_000, 2_500),
    GOCAR("GoCar", 18_000, 4_500),
}

data class DriverInfo(
    val driverId: String,
    val name: String,
    val initials: String,
    val rating: Double,
    val vehicleModel: String,
    val vehiclePlate: String,
    val serviceTier: String,
)

data class EmergencyContact(
    val contactId: String,
    val name: String,
    val phone: String,
    val relation: String,
    val isVerified: Boolean = true,
)

data class TripRecord(
    val tripId: String,
    val userId: String?,
    val driver: DriverInfo,
    val serviceType: ServiceType,
    val originLabel: String,
    val destinationLabel: String,
    val distanceKm: Double,
    val finalFare: Int,
    val status: String,
    val currentLocation: LatLng,
    val speedKmh: Int,
    val etaMinutes: Int,
    val remainingKm: Double,
    val deviationKm: Double,
    val shareToken: String,
)

data class SafetyAlertRecord(
    val alertId: String,
    val tripId: String,
    val triggerType: SafetyTriggerType,
    val shareToken: String,
    val liveShareUrl: String,
    val encryptedAudioHash: String,
    val audioStoragePath: String?,
    val audioRetentionUntilIso: String,
    val status: SafetyAlertStatus,
    val satgasTicketId: String,
    val currentLocation: LatLng,
    val deviationKm: Double,
    val createdAtIso: String,
)

data class OfflineOrderItem(
    val queueId: String,
    val userId: String?,
    val idempotencyToken: String,
    val compressedPayload: String,
    val payloadBytes: Int,
    val fallbackChannel: FallbackChannel,
    val syncState: SyncState,
    val orderId: String,
    val serviceType: ServiceType,
    val origin: String,
    val destination: String,
    val estimatedFare: Int,
    val smsSummary: String?,
    val createdAtIso: String,
)

data class GuardianSnapshot(
    val alertId: String,
    val tripId: String,
    val shareToken: String,
    val triggerType: SafetyTriggerType,
    val alertStatus: SafetyAlertStatus,
    val routeStatus: String,
    val satgasStatus: String,
    val satgasTicketId: String,
    val liveLocation: LatLng,
    val deviationKm: Double,
    val encryptedAudioHash: String,
    val audioRetentionUntilIso: String,
    val createdAtIso: String,
    val driverName: String,
    val vehiclePlate: String,
    val vehicleModel: String,
    val originLabel: String,
    val destinationLabel: String,
    val sourceLabel: String,
)

data class AuthSessionState(
    val isLoading: Boolean = true,
    val isSupabaseConfigured: Boolean = false,
    val isSandboxMode: Boolean = false,
    val userId: String? = null,
    val email: String? = null,
    val fullName: String? = null,
) {
    val isAuthenticated: Boolean
        get() = userId != null || isSandboxMode
}

data class SignalSnapshot(
    val isConnected: Boolean,
    val quality: NetworkQuality,
    val latencyMs: Int,
    val recommendLiteMode: Boolean,
)
