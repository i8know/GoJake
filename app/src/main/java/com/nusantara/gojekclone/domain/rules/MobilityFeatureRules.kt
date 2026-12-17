package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.CommuteSubStatus
import com.nusantara.gojekclone.domain.model.CommuteSubscriptionRecord
import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.EcoTripRecord
import com.nusantara.gojekclone.domain.model.VehiclePower
import java.time.Instant
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class CarpoolQuoteResult(
    val eligible: Boolean,
    val discountPct: Int = 0,
    val splitFare: Int = 0,
    val savingsAmount: Int = 0,
    val estimatedDetourMin: Int = 0,
    val reason: String? = null,
)

data class CommuteDispatchResult(
    val dispatched: Boolean,
    val duplicatePreventedByLock: Boolean = false,
    val billedFare: Int = 0,
    val surgeSaved: Int = 0,
    val exclusiveDriverWindowSec: Int = 0,
    val priorityDriver: DriverInfo? = null,
    val reason: String? = null,
)

data class EcoCreditResult(
    val alreadyCredited: Boolean,
    val co2SavedGram: Int,
    val pointsEarned: Int,
)

data class EcoRedemptionResult(
    val ok: Boolean,
    val nextWallet: EcoPointWallet? = null,
    val errorMessage: String? = null,
)

object MobilityFeatureRules {
    const val MIN_CARPOOL_DISCOUNT_PCT = 30
    const val MAX_CARPOOL_DISCOUNT_PCT = 40
    const val MAX_CARPOOL_DETOUR_MIN = 10
    const val MAX_MULTI_STOP_WAYPOINTS = 3
    const val DEFAULT_WAYPOINT_WAIT_SEC = 300
    const val EXCLUSIVE_DRIVER_WINDOW_SEC = 10
    const val FAVORITE_DRIVER_MIN_RATING = 5.0
    const val FAVORITE_DRIVER_MAX_RADIUS_KM = 3.0

    /**
     * FR-14: Split fare strictly bounded to 30%..40% discount and detour <= 10 min.
     */
    fun calculateCarpoolQuote(
        regularFare: Int,
        requestedDiscountPct: Int,
        estimatedDetourMin: Int,
        currentSeatsFilled: Int,
        maxSeats: Int,
    ): CarpoolQuoteResult {
        if (estimatedDetourMin > MAX_CARPOOL_DETOUR_MIN) {
            return CarpoolQuoteResult(
                eligible = false,
                reason = "Tambahan waktu tempuh ($estimatedDetourMin mnt) melebihi batas $MAX_CARPOOL_DETOUR_MIN menit.",
            )
        }
        if (maxSeats !in 2..3 || currentSeatsFilled >= maxSeats) {
            return CarpoolQuoteResult(
                eligible = false,
                reason = "Kapasitas kursi pool GoBareng sudah penuh.",
            )
        }
        val clampedDiscount = requestedDiscountPct.coerceIn(MIN_CARPOOL_DISCOUNT_PCT, MAX_CARPOOL_DISCOUNT_PCT)
        val splitFare = (regularFare * (1.0 - clampedDiscount / 100.0)).roundToInt()
        return CarpoolQuoteResult(
            eligible = true,
            discountPct = clampedDiscount,
            splitFare = splitFare,
            savingsAmount = regularFare - splitFare,
            estimatedDetourMin = estimatedDetourMin,
        )
    }

    /**
     * FR-14 Privacy: masks passenger name to first name + second word initial only.
     */
    fun maskCoRiderName(fullName: String): String {
        val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (parts.isEmpty()) return "Rekan"
        if (parts.size == 1) return parts[0]
        return "${parts[0]} ${parts[1].first().uppercaseChar()}."
    }

    /**
     * FR-15: Evaluates anti-surge fare cap, 1..3 waypoints, 10s favorite 5.0 driver window,
     * and distributed lock anti-duplicate per slotKey.
     */
    fun evaluateCommuteDispatch(
        subscription: CommuteSubscriptionRecord,
        slotKey: String,
        liveSurgeFare: Int,
        drivers: List<DriverInfo>,
    ): CommuteDispatchResult {
        if (subscription.status != CommuteSubStatus.ACTIVE) {
            return CommuteDispatchResult(
                dispatched = false,
                reason = "Langganan berstatus ${subscription.status.name}. Aktifkan kembali untuk memesan.",
            )
        }
        if (subscription.waypoints.isEmpty() || subscription.waypoints.size > MAX_MULTI_STOP_WAYPOINTS) {
            return CommuteDispatchResult(
                dispatched = false,
                reason = "Jumlah titik singgah wajib antara 1 hingga $MAX_MULTI_STOP_WAYPOINTS titik.",
            )
        }
        if (subscription.quotaUsed >= subscription.quotaTotal) {
            return CommuteDispatchResult(
                dispatched = false,
                reason = "Kuota perjalanan langganan sudah habis (${subscription.quotaUsed}/${subscription.quotaTotal}).",
            )
        }
        if (subscription.lastDispatchedSlot == slotKey) {
            return CommuteDispatchResult(
                dispatched = false,
                duplicatePreventedByLock = true,
                reason = "Distributed Lock aktif: pesanan terjadwal untuk slot $slotKey sudah dibuat.",
            )
        }

        val billedFare = min(liveSurgeFare, subscription.fixedFareCap)
        val priorityDriver = subscription.preferredDriverId?.let { prefId ->
            drivers.firstOrNull {
                it.driverId == prefId &&
                    it.rating >= FAVORITE_DRIVER_MIN_RATING &&
                    it.distanceKm <= FAVORITE_DRIVER_MAX_RADIUS_KM
            }
        }

        return CommuteDispatchResult(
            dispatched = true,
            duplicatePreventedByLock = false,
            billedFare = billedFare,
            surgeSaved = max(0, liveSurgeFare - billedFare),
            exclusiveDriverWindowSec = if (priorityDriver != null) EXCLUSIVE_DRIVER_WINDOW_SEC else 0,
            priorityDriver = priorityDriver,
        )
    }

    /**
     * FR-16: Filters EV-only fleet when GoGreen EV mode is enabled.
     */
    fun filterDriversByEv(drivers: List<DriverInfo>, evOnly: Boolean): List<DriverInfo> {
        return if (evOnly) drivers.filter { it.vehicleType.equals("EV", ignoreCase = true) } else drivers
    }

    /**
     * FR-16: Idempotent CO2 savings & Eco-Points calculation per tripId.
     * EV = 120 g/km, CARPOOL = 70 g/km, ICE = 0 g/km.
     */
    fun calculateEcoTripCredit(
        tripId: String,
        distanceKm: Double,
        vehiclePower: VehiclePower,
        existingRecords: List<EcoTripRecord>,
    ): EcoCreditResult {
        val duplicate = existingRecords.firstOrNull { it.tripId == tripId }
        if (duplicate != null) {
            return EcoCreditResult(
                alreadyCredited = true,
                co2SavedGram = duplicate.co2SavedGram,
                pointsEarned = duplicate.pointsEarned,
            )
        }
        if (vehiclePower == VehiclePower.ICE) {
            return EcoCreditResult(alreadyCredited = false, co2SavedGram = 0, pointsEarned = 0)
        }
        val factorGramPerKm = if (vehiclePower == VehiclePower.EV) 120.0 else 70.0
        val co2SavedGram = (distanceKm.coerceAtLeast(0.0) * factorGramPerKm).roundToInt()
        val pointsEarned = max(10, (co2SavedGram / 18.0).roundToInt())
        return EcoCreditResult(
            alreadyCredited = false,
            co2SavedGram = co2SavedGram,
            pointsEarned = pointsEarned,
        )
    }

    /**
     * FR-16: Atomic optimistic-locking point deduction so wallet balance NEVER goes negative.
     */
    fun applyAtomicEcoRedemption(
        wallet: EcoPointWallet,
        expectedVersion: Int,
        pointsRequired: Int,
        nowIso: String = Instant.now().toString(),
    ): EcoRedemptionResult {
        if (wallet.version != expectedVersion) {
            return EcoRedemptionResult(
                ok = false,
                errorMessage = "Konflik versi saldo (optimistic locking). Muat ulang dompet Eco-Points.",
            )
        }
        if (pointsRequired <= 0 || wallet.pointBalance < pointsRequired) {
            return EcoRedemptionResult(
                ok = false,
                errorMessage = "Saldo Eco-Points tidak mencukupi (saldo wajib >= 0).",
            )
        }
        return EcoRedemptionResult(
            ok = true,
            nextWallet = wallet.copy(
                pointBalance = wallet.pointBalance - pointsRequired,
                version = wallet.version + 1,
                updatedAtIso = nowIso,
            ),
        )
    }
}
