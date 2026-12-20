package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.EcoTripRecord
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.model.VehiclePower
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.domain.rules.TripControlAndMissionRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TripControlAndMissionRulesTest {

    @Test
    fun cancellationRefundHandlesEarlyLateAndNonGoPayPayments() {
        assertEquals(
            28_000,
            TripControlAndMissionRules.evaluateCancellationRefund(
                paymentMethod = PaymentMethod.GOPAY,
                farePaid = 28_000,
                tripProgress = 0.15f,
            ),
        )
        assertEquals(
            25_000,
            TripControlAndMissionRules.evaluateCancellationRefund(
                paymentMethod = PaymentMethod.GOPAY,
                farePaid = 28_000,
                tripProgress = 0.60f,
            ),
        )
        assertEquals(
            0,
            TripControlAndMissionRules.evaluateCancellationRefund(
                paymentMethod = PaymentMethod.CASH,
                farePaid = 28_000,
                tripProgress = 0.10f,
            ),
        )
    }

    @Test
    fun destinationRecalculationComputesDistanceEtaAndFareDelta() {
        val origin = JakartaPlaces.DEFAULT_ORIGIN
        val newDest = JakartaPlaces.CATALOG.first { it.name.contains("Soekarno-Hatta") }
        val quote = TripControlAndMissionRules.recalculateDestinationUpdate(
            origin = origin,
            newDestination = newDest,
            serviceType = ServiceType.GOCAR,
            currentFare = 40_000,
            existingPromoDiscount = 5_000,
        )
        assertTrue(quote.distanceKm > 10.0)
        assertTrue(quote.etaMinutes >= 15)
        assertTrue(quote.newFinalFare > 40_000)
        assertEquals(quote.newFinalFare - 40_000, quote.fareDelta)
    }

    @Test
    fun receiptFormatterIncludesRoutePromoTipAndGrandTotal() {
        val trip = TripRecord(
            tripId = "trip-1234567890ab",
            userId = "u1",
            driver = DriverInfo("d1", "Dewi Kartika", "DK", 5.0, "Hyundai Ioniq 5", "B 2025 EVG", "GoCar EV", "EV"),
            serviceType = ServiceType.GOGREEN_EV,
            vehiclePower = VehiclePower.EV,
            originLabel = "Stasiun MRT Fatmawati",
            destinationLabel = "SCBD Tower 2",
            distanceKm = 8.4,
            finalFare = 32_000,
            paymentMethod = PaymentMethod.GOPAY,
            promoCode = "GOGREENEV",
            promoDiscount = 8_000,
            status = "COMPLETED",
            currentLocation = LatLng(-6.2245, 106.8094),
            speedKmh = 0,
            etaMinutes = 0,
            remainingKm = 0.0,
            deviationKm = 0.0,
            shareToken = "guardian-123",
        )
        val text = TripControlAndMissionRules.formatReceiptForShare(
            trip = trip,
            dateText = "20 Des, 14:00",
            tipAmount = 10_000,
        )
        assertTrue(text.contains("STRUK DIGITAL GOJAKE"))
        assertTrue(text.contains("GOGREENEV"))
        assertTrue(text.contains("Tip Mitra"))
        assertTrue(text.contains("42.000"))
    }

    @Test
    fun weeklyEcoMissionsAndRankEvaluateProgressAndClaimedFlags() {
        val wallet = EcoPointWallet(pointBalance = 420, totalCo2Kg = 4.8, version = 1, updatedAtIso = "2026-12-20T00:00:00Z")
        val ecoTrips = listOf(
            EcoTripRecord("r1", "t1", VehiclePower.EV, 8.0, 960, 80, "A ke B", "2026-12-20T00:00:00Z"),
        )
        val missions = TripControlAndMissionRules.evaluateWeeklyMissions(
            wallet = wallet,
            ecoTrips = ecoTrips,
            claimedIds = setOf("mission-first-green"),
        )
        assertEquals(3, missions.size)
        assertTrue(missions[0].isCompleted)
        assertTrue(missions[0].isClaimed)
        assertTrue(missions[1].isCompleted)
        assertFalse(missions[1].isClaimed)
        assertFalse(missions[2].isCompleted)

        assertEquals("Pemula Hijau", TripControlAndMissionRules.ecoRankTitle(1.5))
        assertEquals("Pejuang Hijau", TripControlAndMissionRules.ecoRankTitle(4.8))
        assertEquals("Jawara EV", TripControlAndMissionRules.ecoRankTitle(7.2))
        assertEquals("Duta Nusantara", TripControlAndMissionRules.ecoRankTitle(12.0))
    }
}
