package com.nusantara.gojekclone.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "offline_order_queues",
    indices = [Index(value = ["idempotencyToken"], unique = true)],
)
data class OfflineOrderEntity(
    @PrimaryKey val queueId: String,
    val userId: String?,
    val idempotencyToken: String,
    val compressedPayload: String,
    val payloadBytes: Int,
    val fallbackChannel: String,
    val syncState: String,
    val orderId: String,
    val serviceType: String,
    val origin: String,
    val destination: String,
    val estimatedFare: Int,
    val smsSummary: String?,
    val createdAtIso: String,
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey val contactId: String,
    val name: String,
    val phone: String,
    val relation: String,
    val isVerified: Boolean,
)

@Entity(tableName = "local_trips")
data class LocalTripEntity(
    @PrimaryKey val tripId: String,
    val userId: String?,
    val driverId: String,
    val driverName: String,
    val driverInitials: String,
    val driverRating: Double,
    val vehicleModel: String,
    val vehiclePlate: String,
    val serviceTier: String,
    val serviceType: String,
    val originLabel: String,
    val destinationLabel: String,
    val distanceKm: Double,
    val finalFare: Int,
    val status: String,
    val currentLat: Double,
    val currentLng: Double,
    val speedKmh: Int,
    val etaMinutes: Int,
    val remainingKm: Double,
    val deviationKm: Double,
    val shareToken: String,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "safety_alerts",
    indices = [Index(value = ["shareToken"], unique = true)],
)
data class SafetyAlertEntity(
    @PrimaryKey val alertId: String,
    val tripId: String,
    val triggerType: String,
    val shareToken: String,
    val liveShareUrl: String,
    val encryptedAudioHash: String,
    val audioStoragePath: String?,
    val audioRetentionUntilIso: String,
    val status: String,
    val satgasTicketId: String,
    val currentLat: Double,
    val currentLng: Double,
    val deviationKm: Double,
    val createdAtIso: String,
)
