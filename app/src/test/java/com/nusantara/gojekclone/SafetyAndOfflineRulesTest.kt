package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.model.EmergencyContact
import com.nusantara.gojekclone.domain.model.FallbackChannel
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.OfflineOrderItem
import com.nusantara.gojekclone.domain.model.SafetyTriggerType
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SyncState
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyAndOfflineRulesTest {

    private val scbdCorridor = listOf(
        LatLng(-6.2889, 106.7972),
        LatLng(-6.2665, 106.7988),
        LatLng(-6.2441, 106.8005),
        LatLng(-6.2255, 106.8087),
    )

    @Test
    fun routeDeviation_returnsZeroForEmptyPolyline_andDetectsOver1Km() {
        assertEquals(0.0, SafetyAndOfflineRules.computeRouteDeviationKm(LatLng(-6.24, 106.80), emptyList()), 0.001)

        val onCorridor = SafetyAndOfflineRules.computeRouteDeviationKm(LatLng(-6.2441, 106.8005), scbdCorridor)
        assertTrue("Expected near-zero deviation on corridor, got $onCorridor", onCorridor < 0.05)

        val deviatedPoint = LatLng(-6.2441, 106.8200) // ~2.15 km east of Blok M
        val deviationKm = SafetyAndOfflineRules.computeRouteDeviationKm(deviatedPoint, scbdCorridor)
        assertTrue("Expected deviation > 1.0 km, got $deviationKm", deviationKm > 1.0)

        val verdict = SafetyAndOfflineRules.evaluateSafetyAnomaly(deviationKm = deviationKm, unplannedStopMinutes = 0.0)
        assertTrue(verdict.anomalyDetected)
        assertEquals(SafetyTriggerType.DEV, verdict.triggerType)
        assertEquals(10, verdict.countdownSeconds)
    }

    @Test
    fun unplannedStop_triggersOver5Min_andIgnoresNegativeOrNormalDuration() {
        val negative = SafetyAndOfflineRules.evaluateSafetyAnomaly(deviationKm = 0.2, unplannedStopMinutes = -3.0)
        assertFalse(negative.anomalyDetected)
        assertNull(negative.triggerType)

        val normal = SafetyAndOfflineRules.evaluateSafetyAnomaly(deviationKm = 0.8, unplannedStopMinutes = 5.0)
        assertFalse(normal.anomalyDetected)

        val stopped = SafetyAndOfflineRules.evaluateSafetyAnomaly(deviationKm = 0.2, unplannedStopMinutes = 5.5)
        assertTrue(stopped.anomalyDetected)
        assertEquals(SafetyTriggerType.STOP, stopped.triggerType)
        assertEquals(10, stopped.countdownSeconds)
    }

    @Test
    fun emergencyContacts_enforcesBlankDuplicateAndMaxThree() {
        val existing = listOf(
            EmergencyContact("c1", "Ibu Sari", "+6281200001111", "Ibu"),
            EmergencyContact("c2", "Budi", "+6281200002222", "Kakak"),
        )

        val blank = SafetyAndOfflineRules.validateEmergencyContactAdd(existing, "   ", "+6281200003333")
        assertFalse(blank.ok)

        val dup = SafetyAndOfflineRules.validateEmergencyContactAdd(existing, "Budi 2", " +6281200002222 ")
        assertFalse(dup.ok)

        val thirdOk = SafetyAndOfflineRules.validateEmergencyContactAdd(existing, "Rina", "+6281200003333")
        assertTrue(thirdOk.ok)

        val full = existing + EmergencyContact("c3", "Rina", "+6281200003333", "Teman")
        val fourthBlocked = SafetyAndOfflineRules.validateEmergencyContactAdd(full, "Dedi", "+6281200004444")
        assertFalse(fourthBlocked.ok)
        assertTrue(fourthBlocked.errorMessage.orEmpty().contains("3"))
    }

    @Test
    fun offlineOrder_enforcesUtf8PayloadLimit_idempotency_andSmsFallback() {
        val invalidToken = SafetyAndOfflineRules.validateAndBuildOfflineOrder(
            existing = emptyList(),
            idempotencyToken = "   ",
            origin = "Stasiun MRT Fatmawati",
            destination = "SCBD Tower 2",
            serviceType = ServiceType.GORIDE,
            estimatedFare = 18000,
            isOfflineOrSlow = true,
            userId = null,
        )
        assertFalse(invalidToken.ok)
        assertEquals(400, invalidToken.statusCode)

        val tooLongToken = SafetyAndOfflineRules.validateAndBuildOfflineOrder(
            existing = emptyList(),
            idempotencyToken = "a".repeat(65),
            origin = "A",
            destination = "B",
            serviceType = ServiceType.GORIDE,
            estimatedFare = 18000,
            isOfflineOrSlow = true,
            userId = null,
        )
        assertFalse(tooLongToken.ok)
        assertEquals(400, tooLongToken.statusCode)

        // Multi-byte UTF-8 string whose character length < 51200 (~18k chars) but byte size > 51200
        val oversizedDestination = "🚀".repeat(14_000)
        assertTrue(oversizedDestination.length < 51_200)
        val oversized = SafetyAndOfflineRules.validateAndBuildOfflineOrder(
            existing = emptyList(),
            idempotencyToken = "tok-utf8-big",
            origin = "Fatmawati",
            destination = oversizedDestination,
            serviceType = ServiceType.GOCAR,
            estimatedFare = 42000,
            isOfflineOrSlow = true,
            userId = null,
        )
        assertFalse(oversized.ok)
        assertEquals(413, oversized.statusCode)

        val created = SafetyAndOfflineRules.validateAndBuildOfflineOrder(
            existing = emptyList(),
            idempotencyToken = "tok-offline-001",
            origin = "Stasiun MRT Fatmawati",
            destination = "SCBD Tower 2",
            serviceType = ServiceType.GORIDE,
            estimatedFare = 18000,
            isOfflineOrSlow = true,
            userId = null,
        )
        assertTrue(created.ok)
        assertEquals(202, created.statusCode)
        assertFalse(created.deduplicated)
        val item: OfflineOrderItem = requireNotNull(created.item)
        assertNull(item.userId)
        assertEquals(FallbackChannel.SMS, item.fallbackChannel)
        assertEquals(SyncState.PEND, item.syncState)
        assertTrue(item.payloadBytes in 1 until SafetyAndOfflineRules.OFFLINE_MAX_PAYLOAD_BYTES)
        assertTrue(item.smsSummary.orEmpty().contains("tok-offline-001"))

        val deduplicated = SafetyAndOfflineRules.validateAndBuildOfflineOrder(
            existing = listOf(item),
            idempotencyToken = "tok-offline-001",
            origin = "Stasiun MRT Fatmawati",
            destination = "SCBD Tower 2",
            serviceType = ServiceType.GORIDE,
            estimatedFare = 18000,
            isOfflineOrSlow = true,
            userId = null,
        )
        assertTrue(deduplicated.ok)
        assertEquals(200, deduplicated.statusCode)
        assertTrue(deduplicated.deduplicated)
        assertEquals(item.orderId, deduplicated.item?.orderId)
    }

    @Test
    fun lowSignalThreshold_recommendsLiteModeOver1500MsOrOffline() {
        assertTrue(SafetyAndOfflineRules.shouldSuggestLiteMode(latencyMs = 40, isConnected = false))
        assertTrue(SafetyAndOfflineRules.shouldSuggestLiteMode(latencyMs = 1501, isConnected = true))
        assertFalse(SafetyAndOfflineRules.shouldSuggestLiteMode(latencyMs = 1500, isConnected = true))
    }

    @Test
    fun promoVoucher_appliesCappedDiscount_andRejectsBelowMinFare() {
        val hemat50 = SafetyAndOfflineRules.PROMO_CATALOG.first { it.code == "HEMAT50" }

        val belowMin = SafetyAndOfflineRules.applyPromo(
            baseFare = 18_000,
            voucher = hemat50,
            serviceType = ServiceType.GORIDE,
            evOnly = false,
        )
        assertFalse(belowMin.eligible)
        assertEquals(0, belowMin.discountAmount)
        assertEquals(18_000, belowMin.finalFare)

        val capped = SafetyAndOfflineRules.applyPromo(
            baseFare = 48_000,
            voucher = hemat50,
            serviceType = ServiceType.GOCAR,
            evOnly = false,
        )
        assertTrue(capped.eligible)
        assertEquals(12_000, capped.discountAmount)
        assertEquals(36_000, capped.finalFare)
    }

    @Test
    fun promoVoucher_enforcesEvOnlyAndMinimumFareFloor() {
        val evVoucher = SafetyAndOfflineRules.PROMO_CATALOG.first { it.code == "GOGREENEV" }

        val blockedIce = SafetyAndOfflineRules.applyPromo(
            baseFare = 30_000,
            voucher = evVoucher,
            serviceType = ServiceType.GOCAR,
            evOnly = false,
        )
        assertFalse(blockedIce.eligible)
        assertEquals(30_000, blockedIce.finalFare)

        val allowedEv = SafetyAndOfflineRules.applyPromo(
            baseFare = 30_000,
            voucher = evVoucher,
            serviceType = ServiceType.GOGREEN_EV,
            evOnly = false,
        )
        assertTrue(allowedEv.eligible)
        assertEquals(10_000, allowedEv.discountAmount)
        assertEquals(20_000, allowedEv.finalFare)
    }

    @Test
    fun promoLookupAndProfileValidation_handlesBonusCodesAndPhoneRules() {
        val bonus = SafetyAndOfflineRules.findPromoByCode("  gojakebaru ")
        assertEquals("GOJAKEBARU", bonus?.code)
        assertNull(SafetyAndOfflineRules.findPromoByCode("TIDAKADA"))

        assertTrue(SafetyAndOfflineRules.validateUserProfileEdit("Kaizza", "+62 812-3456-7890").ok)
        assertFalse(SafetyAndOfflineRules.validateUserProfileEdit("A", "+62 812-3456-7890").ok)
        assertFalse(SafetyAndOfflineRules.validateUserProfileEdit("Kaizza", "12345").ok)
    }
}
