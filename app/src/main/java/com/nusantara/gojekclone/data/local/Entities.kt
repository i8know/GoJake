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
    val vehicleType: String,
    val serviceType: String,
    val vehiclePower: String,
    val originLabel: String,
    val destinationLabel: String,
    val distanceKm: Double,
    val finalFare: Int,
    val paymentMethod: String = "GOPAY",
    val promoCode: String? = null,
    val promoDiscount: Int = 0,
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

@Entity(tableName = "carpool_bookings")
data class CarpoolBookingEntity(
    @PrimaryKey val bookingId: String,
    val poolId: String,
    val tripId: String,
    val driverId: String,
    val driverName: String,
    val driverInitials: String,
    val driverRating: Double,
    val vehicleModel: String,
    val vehiclePlate: String,
    val serviceTier: String,
    val vehicleType: String,
    val originLabel: String,
    val destinationLabel: String,
    val regularFare: Int,
    val discountPct: Int,
    val splitFare: Int,
    val estimatedDetourMin: Int,
    val maxSeats: Int,
    val isEvPool: Boolean,
    val coRidersSerialized: String,
    val status: String,
    val createdAtIso: String,
)

@Entity(tableName = "commute_subscriptions")
data class CommuteSubscriptionEntity(
    @PrimaryKey val subId: String,
    val packageName: String,
    val scheduleLabel: String,
    val scheduleCron: String,
    val fixedFareCap: Int,
    val preferredDriverId: String?,
    val validUntilDate: String,
    val status: String,
    val quotaTotal: Int,
    val quotaUsed: Int,
    val autoRenew: Boolean,
    val lastDispatchedSlot: String?,
)

@Entity(tableName = "commute_waypoints")
data class CommuteWaypointEntity(
    @PrimaryKey val stopId: String,
    val subId: String,
    val sequenceOrder: Int,
    val addressLabel: String,
    val lat: Double,
    val lng: Double,
    val waitLimitSec: Int,
)

@Entity(tableName = "eco_wallets")
data class EcoWalletEntity(
    @PrimaryKey val walletId: String,
    val pointBalance: Int,
    val totalCo2Kg: Double,
    val version: Int,
    val updatedAtIso: String,
)

@Entity(
    tableName = "eco_trip_records",
    indices = [Index(value = ["tripId"], unique = true)],
)
data class EcoTripRecordEntity(
    @PrimaryKey val recordId: String,
    val tripId: String,
    val vehiclePower: String,
    val distanceKm: Double,
    val co2SavedGram: Int,
    val pointsEarned: Int,
    val routeLabel: String,
    val createdAtIso: String,
)

@Entity(
    tableName = "eco_redemptions",
    indices = [Index(value = ["idempotencyKey"], unique = true)],
)
data class EcoRedemptionEntity(
    @PrimaryKey val redemptionId: String,
    val rewardId: String,
    val rewardTitle: String,
    val pointsSpent: Int,
    val voucherCode: String,
    val idempotencyKey: String,
    val createdAtIso: String,
)
