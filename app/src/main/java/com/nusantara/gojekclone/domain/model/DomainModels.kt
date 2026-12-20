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

enum class VehiclePower { EV, CARPOOL, ICE }

enum class CommuteSubStatus { ACTIVE, PAUSED, EXPIRED }

enum class ServiceType(val label: String, val baseFare: Int, val farePerKm: Int) {
    GORIDE("GoRide", 10_000, 2_500),
    GOCAR("GoCar", 18_000, 4_500),
    GOBARENG("GoBareng", 18_000, 4_500),
    GOGREEN_EV("GoGreen EV", 14_000, 3_500),
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    GOPAY("GoPay", "Saldo Rp 185.000 • Instan"),
    QRIS("QRIS", "Scan QR tanpa biaya admin"),
    CASH("Tunai", "Bayar langsung ke mitra"),
}

data class PromoVoucher(
    val code: String,
    val title: String,
    val subtitle: String,
    val discountPct: Int,
    val maxDiscount: Int,
    val minFare: Int,
    val evOnly: Boolean = false,
)

data class DriverInfo(
    val driverId: String,
    val name: String,
    val initials: String,
    val rating: Double,
    val vehicleModel: String,
    val vehiclePlate: String,
    val serviceTier: String,
    val vehicleType: String = "ICE",
    val distanceKm: Double = 1.4,
    val faceVerified: Boolean = true,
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
    val vehiclePower: VehiclePower = VehiclePower.ICE,
    val originLabel: String,
    val destinationLabel: String,
    val distanceKm: Double,
    val finalFare: Int,
    val paymentMethod: PaymentMethod = PaymentMethod.GOPAY,
    val promoCode: String? = null,
    val promoDiscount: Int = 0,
    val status: String,
    val currentLocation: LatLng,
    val speedKmh: Int,
    val etaMinutes: Int,
    val remainingKm: Double,
    val deviationKm: Double,
    val shareToken: String,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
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

// FR-14 GoBareng Carpool
data class CarpoolCoRider(
    val alias: String,
    val pickupSeq: Int,
    val pickupLabel: String,
    val dropoffLabel: String,
    val isCurrentUser: Boolean = false,
)

data class CarpoolBookingRecord(
    val bookingId: String,
    val poolId: String,
    val tripId: String,
    val driver: DriverInfo,
    val originLabel: String,
    val destinationLabel: String,
    val regularFare: Int,
    val discountPct: Int,
    val splitFare: Int,
    val estimatedDetourMin: Int,
    val maxSeats: Int,
    val isEvPool: Boolean,
    val coRiders: List<CarpoolCoRider>,
    val status: String,
    val createdAtIso: String,
)

// FR-15 GoCommute Subscription & Multi-Stop
data class CommuteWaypoint(
    val stopId: String,
    val sequenceOrder: Int,
    val addressLabel: String,
    val lat: Double,
    val lng: Double,
    val waitLimitSec: Int = 300,
)

data class CommuteSubscriptionRecord(
    val subId: String,
    val packageName: String,
    val scheduleLabel: String,
    val scheduleCron: String,
    val fixedFareCap: Int,
    val preferredDriverId: String?,
    val validUntilDate: String,
    val status: CommuteSubStatus,
    val quotaTotal: Int,
    val quotaUsed: Int,
    val autoRenew: Boolean,
    val lastDispatchedSlot: String?,
    val waypoints: List<CommuteWaypoint>,
)

// FR-16 GoGreen Carbon Tracker & Eco-Points
data class EcoTripRecord(
    val recordId: String,
    val tripId: String,
    val vehiclePower: VehiclePower,
    val distanceKm: Double,
    val co2SavedGram: Int,
    val pointsEarned: Int,
    val routeLabel: String,
    val createdAtIso: String,
)

data class EcoPointWallet(
    val pointBalance: Int,
    val totalCo2Kg: Double,
    val version: Int,
    val updatedAtIso: String,
)

data class EcoRewardCatalogItem(
    val rewardId: String,
    val title: String,
    val partner: String,
    val pointsRequired: Int,
    val description: String,
)

data class EcoRedemptionRecord(
    val redemptionId: String,
    val rewardId: String,
    val rewardTitle: String,
    val pointsSpent: Int,
    val voucherCode: String,
    val idempotencyKey: String,
    val createdAtIso: String,
)

data class DriverChatMessage(
    val messageId: String,
    val tripId: String,
    val fromDriver: Boolean,
    val text: String,
    val sentAtEpochMs: Long,
    val isRead: Boolean = true,
)

enum class NotificationCategory(val label: String) {
    PROMO("Promo"),
    TRIP("Perjalanan"),
    ECO("GoGreen"),
    SAFETY("GoSafe"),
}

data class AppNotificationItem(
    val id: String,
    val category: NotificationCategory,
    val title: String,
    val body: String,
    val actionRoute: String,
    val actionLabel: String,
    val createdAtEpochMs: Long,
    val isRead: Boolean = false,
)

data class SavedPlacesState(
    val homeLabel: String = "Rumah (Fatmawati)",
    val officeLabel: String = "SCBD Tower 2, Jakarta Selatan",
)

enum class WalletTxType { TOP_UP, RIDE_PAYMENT, QRIS_MERCHANT, CASHBACK, DRIVER_TIP, REFUND, TRANSFER }

data class TripSafetyExtras(
    val pickupNote: String = "",
    val verificationPin: String = "4829",
    val pinVerified: Boolean = false,
    val tipAmountPaid: Int = 0,
    val scheduledLabel: String? = null,
    val stopoverLabel: String? = null,
)

data class WalletTransaction(
    val txId: String,
    val type: WalletTxType,
    val title: String,
    val subtitle: String,
    val amountDelta: Int,
    val createdAtEpochMs: Long,
)

data class GoPayWalletState(
    val balance: Int = 185_000,
    val transactions: List<WalletTransaction> = emptyList(),
)

data class SupportTicket(
    val ticketId: String,
    val category: String,
    val subject: String,
    val details: String,
    val status: String,
    val createdAtEpochMs: Long,
)

data class QrisMerchant(
    val merchantId: String,
    val name: String,
    val category: String,
    val location: String,
    val defaultAmount: Int,
)

data class UserProfilePrefs(
    val displayName: String = "",
    val phoneNumber: String = "+62 812-0000-0000",
)

enum class AppThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Terang"),
    DARK("Gelap"),
}

data class DriverStatsSummary(
    val totalTrips: Int,
    val yearsActive: Int,
    val topBadges: List<String>,
    val recentQuote: String,
)
