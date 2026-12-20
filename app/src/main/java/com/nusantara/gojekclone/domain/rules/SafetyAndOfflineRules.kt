package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.EmergencyContact
import com.nusantara.gojekclone.domain.model.FallbackChannel
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.OfflineOrderItem
import com.nusantara.gojekclone.domain.model.PromoVoucher
import com.nusantara.gojekclone.domain.model.SafetyTriggerType
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SyncState
import java.time.Instant
import java.util.UUID
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class AnomalyVerdict(
    val anomalyDetected: Boolean,
    val triggerType: SafetyTriggerType?,
    val countdownSeconds: Int,
)

data class ValidationResult(
    val ok: Boolean,
    val errorMessage: String? = null,
)

data class OfflineEnqueueResult(
    val ok: Boolean,
    val statusCode: Int,
    val deduplicated: Boolean = false,
    val item: OfflineOrderItem? = null,
    val errorMessage: String? = null,
)

data class PromoApplication(
    val eligible: Boolean,
    val discountAmount: Int,
    val finalFare: Int,
    val reason: String? = null,
)

object SafetyAndOfflineRules {
    const val OFFLINE_MAX_PAYLOAD_BYTES = 51_200 // < 50 KB (FR-17)
    const val MAX_EMERGENCY_CONTACTS = 3         // FR-13
    const val ROUTE_DEVIATION_THRESHOLD_KM = 1.0 // > 1 km (FR-13)
    const val STOP_ANOMALY_THRESHOLD_MIN = 5.0   // > 5 min (FR-13)
    const val LOW_SIGNAL_LATENCY_MS = 1_500      // > 1500 ms (FR-17)
    const val ANOMALY_COUNTDOWN_SECONDS = 10

    val PLANNED_SCBD_CORRIDOR: List<LatLng> = listOf(
        LatLng(-6.2889, 106.7972), // Stasiun MRT Fatmawati
        LatLng(-6.2665, 106.7988), // Cipete Raya
        LatLng(-6.2441, 106.8005), // Blok M / Antasari
        LatLng(-6.2255, 106.8087), // SCBD Tower 2
    )

    fun haversineDistanceKm(a: LatLng, b: LatLng): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLng = Math.toRadians(b.lng - a.lng)
        val sinLat = sin(dLat / 2.0)
        val sinLng = sin(dLng / 2.0)
        val h = sinLat * sinLat +
            cos(Math.toRadians(a.lat)) * cos(Math.toRadians(b.lat)) * sinLng * sinLng
        return 2.0 * earthRadiusKm * asin(min(1.0, sqrt(h)))
    }

    fun computeRouteDeviationKm(current: LatLng, polyline: List<LatLng>): Double {
        if (polyline.isEmpty()) return 0.0
        val minKm = polyline.minOf { pt -> haversineDistanceKm(current, pt) }
        return (minKm * 100.0).roundToInt() / 100.0
    }

    fun evaluateSafetyAnomaly(
        deviationKm: Double,
        unplannedStopMinutes: Double,
    ): AnomalyVerdict {
        if (deviationKm > ROUTE_DEVIATION_THRESHOLD_KM) {
            return AnomalyVerdict(
                anomalyDetected = true,
                triggerType = SafetyTriggerType.DEV,
                countdownSeconds = ANOMALY_COUNTDOWN_SECONDS,
            )
        }
        if (unplannedStopMinutes > STOP_ANOMALY_THRESHOLD_MIN) {
            return AnomalyVerdict(
                anomalyDetected = true,
                triggerType = SafetyTriggerType.STOP,
                countdownSeconds = ANOMALY_COUNTDOWN_SECONDS,
            )
        }
        return AnomalyVerdict(
            anomalyDetected = false,
            triggerType = null,
            countdownSeconds = 0,
        )
    }

    fun validateEmergencyContactAdd(
        existing: List<EmergencyContact>,
        name: String,
        phone: String,
    ): ValidationResult {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        if (cleanName.isEmpty() || cleanPhone.isEmpty()) {
            return ValidationResult(
                ok = false,
                errorMessage = "Nama dan nomor telepon kontak darurat wajib diisi.",
            )
        }
        if (existing.size >= MAX_EMERGENCY_CONTACTS) {
            return ValidationResult(
                ok = false,
                errorMessage = "Maksimal $MAX_EMERGENCY_CONTACTS kontak darurat aktif per pengguna (FR-13).",
            )
        }
        val normalizedIncoming = cleanPhone.replace(Regex("[\\s-]"), "")
        val duplicate = existing.any { it.phone.replace(Regex("[\\s-]"), "") == normalizedIncoming }
        if (duplicate) {
            return ValidationResult(
                ok = false,
                errorMessage = "Nomor telepon kontak darurat ini sudah terdaftar.",
            )
        }
        return ValidationResult(ok = true)
    }

    fun shouldSuggestLiteMode(latencyMs: Int, isConnected: Boolean): Boolean {
        return !isConnected || latencyMs > LOW_SIGNAL_LATENCY_MS
    }

    const val MIN_PROMO_FINAL_FARE = 5_000

    val PROMO_CATALOG: List<PromoVoucher> = listOf(
        PromoVoucher(
            code = "HEMAT50",
            title = "Diskon 50% s/d Rp 12.000",
            subtitle = "Min. tarif Rp 20.000 • Berlaku semua layanan",
            discountPct = 50,
            maxDiscount = 12_000,
            minFare = 20_000,
        ),
        PromoVoucher(
            code = "GOGREENEV",
            title = "Potongan EV s/d Rp 10.000",
            subtitle = "Khusus armada listrik GoGreen EV / prioritas EV",
            discountPct = 40,
            maxDiscount = 10_000,
            minFare = 15_000,
            evOnly = true,
        ),
        PromoVoucher(
            code = "KOMUTER25",
            title = "Hemat Harian 25% s/d Rp 8.000",
            subtitle = "Min. tarif Rp 12.000 • Tanpa syarat jam sibuk",
            discountPct = 25,
            maxDiscount = 8_000,
            minFare = 12_000,
        ),
    )

    val BONUS_PROMOS: List<PromoVoucher> = listOf(
        PromoVoucher(
            code = "GOJAKEBARU",
            title = "Bonus Pelanggan 30% s/d Rp 15.000",
            subtitle = "Min. tarif Rp 15.000 • Kode khusus aplikasi GoJake",
            discountPct = 30,
            maxDiscount = 15_000,
            minFare = 15_000,
        ),
    )

    fun findPromoByCode(rawCode: String): PromoVoucher? {
        val normalized = rawCode.trim().uppercase()
        if (normalized.isEmpty()) return null
        return (PROMO_CATALOG + BONUS_PROMOS).firstOrNull { it.code.equals(normalized, ignoreCase = true) }
    }

    fun validateUserProfileEdit(name: String, phone: String): ValidationResult {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        if (cleanName.length < 2) {
            return ValidationResult(ok = false, errorMessage = "Nama tampilan minimal 2 karakter.")
        }
        val digits = cleanPhone.filter { it.isDigit() }
        if (cleanPhone.isNotEmpty() && digits.length < 9) {
            return ValidationResult(ok = false, errorMessage = "Nomor telepon minimal 9 digit angka.")
        }
        return ValidationResult(ok = true)
    }

    fun estimateFare(serviceType: ServiceType, distanceKm: Double): Int {
        val safeKm = distanceKm.coerceAtLeast(1.0)
        val raw = serviceType.baseFare + (safeKm * serviceType.farePerKm).roundToInt()
        return ((raw + 500) / 1000) * 1000
    }

    fun applyPromo(
        baseFare: Int,
        voucher: PromoVoucher?,
        serviceType: ServiceType,
        evOnly: Boolean,
    ): PromoApplication {
        if (voucher == null) {
            return PromoApplication(eligible = true, discountAmount = 0, finalFare = baseFare)
        }
        if (voucher.evOnly && !evOnly && serviceType != ServiceType.GOGREEN_EV) {
            return PromoApplication(
                eligible = false,
                discountAmount = 0,
                finalFare = baseFare,
                reason = "Voucher ${voucher.code} khusus layanan GoGreen EV atau prioritas armada listrik.",
            )
        }
        if (baseFare < voucher.minFare) {
            return PromoApplication(
                eligible = false,
                discountAmount = 0,
                finalFare = baseFare,
                reason = "Minimal tarif Rp ${voucher.minFare} untuk memakai voucher ${voucher.code}.",
            )
        }
        val rawDiscount = ((baseFare * voucher.discountPct) / 100.0).roundToInt()
        val roundedDiscount = ((rawDiscount + 250) / 500) * 500
        val cappedDiscount = roundedDiscount.coerceAtMost(voucher.maxDiscount)
        val maxAllowedDiscount = (baseFare - MIN_PROMO_FINAL_FARE).coerceAtLeast(0)
        val effectiveDiscount = cappedDiscount.coerceAtMost(maxAllowedDiscount)
        return PromoApplication(
            eligible = true,
            discountAmount = effectiveDiscount,
            finalFare = baseFare - effectiveDiscount,
        )
    }

    fun buildSmsFallbackBody(
        orderId: String,
        serviceType: ServiceType,
        origin: String,
        destination: String,
        idempotencyToken: String,
    ): String {
        return "GOJAKE $orderId ${serviceType.name} | Jemput: ${origin.take(40)} | Tujuan: ${destination.take(40)} | Token: $idempotencyToken"
    }

    fun validateAndBuildOfflineOrder(
        existing: List<OfflineOrderItem>,
        idempotencyToken: String,
        origin: String,
        destination: String,
        serviceType: ServiceType,
        estimatedFare: Int,
        isOfflineOrSlow: Boolean,
        userId: String?,
        nowIso: String = Instant.now().toString(),
    ): OfflineEnqueueResult {
        val token = idempotencyToken.trim()
        if (token.isEmpty() || token.length > 64) {
            return OfflineEnqueueResult(
                ok = false,
                statusCode = 400,
                errorMessage = "Idempotency-Key wajib diisi (maksimal 64 karakter).",
            )
        }
        val cleanOrigin = origin.trim()
        val cleanDestination = destination.trim()
        if (cleanOrigin.isEmpty() || cleanDestination.isEmpty()) {
            return OfflineEnqueueResult(
                ok = false,
                statusCode = 400,
                errorMessage = "Lokasi jemput dan tujuan wajib diisi.",
            )
        }

        val compactJson = buildCompactPayloadJson(
            userId = userId ?: "anon",
            origin = cleanOrigin,
            destination = cleanDestination,
            serviceType = serviceType.label,
            estimatedFare = estimatedFare,
        )
        val payloadBytes = compactJson.toByteArray(Charsets.UTF_8).size
        if (payloadBytes >= OFFLINE_MAX_PAYLOAD_BYTES) {
            return OfflineEnqueueResult(
                ok = false,
                statusCode = 413,
                errorMessage = "Payload ($payloadBytes byte) melebihi batas Mode Sinyal Lemah 50 KB.",
            )
        }

        val duplicate = existing.firstOrNull { it.idempotencyToken == token }
        if (duplicate != null) {
            return OfflineEnqueueResult(
                ok = true,
                statusCode = 200,
                deduplicated = true,
                item = duplicate,
            )
        }

        val orderCode = "ORD-AND-${(10000..99999).random()}"
        val smsBody = if (isOfflineOrSlow) {
            buildSmsFallbackBody(
                orderId = orderCode,
                serviceType = serviceType,
                origin = cleanOrigin,
                destination = cleanDestination,
                idempotencyToken = token,
            )
        } else {
            null
        }

        val item = OfflineOrderItem(
            queueId = UUID.randomUUID().toString(),
            userId = userId,
            idempotencyToken = token,
            compressedPayload = compactJson,
            payloadBytes = payloadBytes,
            fallbackChannel = if (isOfflineOrSlow) FallbackChannel.SMS else FallbackChannel.DATA,
            syncState = if (isOfflineOrSlow) SyncState.PEND else SyncState.SYNCED,
            orderId = orderCode,
            serviceType = serviceType,
            origin = cleanOrigin,
            destination = cleanDestination,
            estimatedFare = estimatedFare,
            smsSummary = smsBody,
            createdAtIso = nowIso,
        )

        return OfflineEnqueueResult(
            ok = true,
            statusCode = 202,
            deduplicated = false,
            item = item,
        )
    }

    private fun buildCompactPayloadJson(
        userId: String,
        origin: String,
        destination: String,
        serviceType: String,
        estimatedFare: Int,
    ): String {
        fun esc(s: String): String = s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", " ")
        return """{"u":"${esc(userId)}","o":"${esc(origin)}","d":"${esc(destination)}","s":"${esc(serviceType)}","f":$estimatedFare}"""
    }
}
