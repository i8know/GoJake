package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.model.CommuteSubStatus
import com.nusantara.gojekclone.domain.model.CommuteSubscriptionRecord
import com.nusantara.gojekclone.domain.model.CommuteWaypoint
import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.EcoTripRecord
import com.nusantara.gojekclone.domain.model.VehiclePower
import com.nusantara.gojekclone.domain.rules.MobilityFeatureRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MobilityFeatureRulesTest {

    private val drivers = listOf(
        DriverInfo("drv-1", "Bambang Prasetyo", "BP", 5.0, "Toyota Avanza", "B 1294 KRO", "GoCar", "ICE", 1.4),
        DriverInfo("drv-2", "Dewi Kartika", "DK", 5.0, "Hyundai Ioniq 5 EV", "B 2025 EVG", "GoCar EV", "EV", 1.8),
        DriverInfo("drv-3", "Hendra Gunawan", "HG", 4.92, "Honda Mobilio", "B 2041 TZA", "GoCar", "ICE", 2.3),
    )

    @Test
    fun fr14_goBareng_enforcesDiscountBoundsDetourGuardAndPrivacyMasking() {
        val rejectedDetour = MobilityFeatureRules.calculateCarpoolQuote(
            regularFare = 50_000,
            requestedDiscountPct = 35,
            estimatedDetourMin = 12,
            currentSeatsFilled = 1,
            maxSeats = 3,
        )
        assertFalse(rejectedDetour.eligible)

        val clampedHigh = MobilityFeatureRules.calculateCarpoolQuote(
            regularFare = 50_000,
            requestedDiscountPct = 55,
            estimatedDetourMin = 6,
            currentSeatsFilled = 1,
            maxSeats = 3,
        )
        assertTrue(clampedHigh.eligible)
        assertEquals(40, clampedHigh.discountPct)
        assertEquals(30_000, clampedHigh.splitFare)
        assertEquals(20_000, clampedHigh.savingsAmount)

        val clampedLow = MobilityFeatureRules.calculateCarpoolQuote(
            regularFare = 40_000,
            requestedDiscountPct = 15,
            estimatedDetourMin = 4,
            currentSeatsFilled = 1,
            maxSeats = 2,
        )
        assertTrue(clampedLow.eligible)
        assertEquals(30, clampedLow.discountPct)
        assertEquals(28_000, clampedLow.splitFare)

        assertEquals("Rina W.", MobilityFeatureRules.maskCoRiderName("Rina Wijaya Putri"))
        assertEquals("Andi", MobilityFeatureRules.maskCoRiderName("Andi"))
        assertEquals("Rekan", MobilityFeatureRules.maskCoRiderName("   "))
    }

    @Test
    fun fr15_goCommute_enforcesAntiSurgeCapFavoriteDriverPriorityAndDistributedLock() {
        val sub = CommuteSubscriptionRecord(
            subId = "sub-1",
            packageName = "Paket Komuter SCBD",
            scheduleLabel = "Sen-Jum 07:30",
            scheduleCron = "30 7 * * 1-5",
            fixedFareCap = 32_000,
            preferredDriverId = "drv-2",
            validUntilDate = "2027-01-17",
            status = CommuteSubStatus.ACTIVE,
            quotaTotal = 20,
            quotaUsed = 4,
            autoRenew = true,
            lastDispatchedSlot = "2026-12-16-0730",
            waypoints = listOf(
                CommuteWaypoint("w1", 1, "Stasiun MRT Fatmawati", -6.2889, 106.7972, 300),
                CommuteWaypoint("w2", 2, "Cipete Raya", -6.2665, 106.7988, 300),
            ),
        )

        val dispatched = MobilityFeatureRules.evaluateCommuteDispatch(
            subscription = sub,
            slotKey = "2026-12-17-0730",
            liveSurgeFare = 48_000,
            drivers = drivers,
        )
        assertTrue(dispatched.dispatched)
        assertEquals(32_000, dispatched.billedFare)
        assertEquals(16_000, dispatched.surgeSaved)
        assertEquals(10, dispatched.exclusiveDriverWindowSec)
        assertEquals("Dewi Kartika", dispatched.priorityDriver?.name)

        val duplicate = MobilityFeatureRules.evaluateCommuteDispatch(
            subscription = sub.copy(lastDispatchedSlot = "2026-12-17-0730"),
            slotKey = "2026-12-17-0730",
            liveSurgeFare = 48_000,
            drivers = drivers,
        )
        assertFalse(duplicate.dispatched)
        assertTrue(duplicate.duplicatePreventedByLock)
    }

    @Test
    fun fr16_goGreen_enforcesEvFilterIdempotentCreditAndAtomicRedemption() {
        val evDrivers = MobilityFeatureRules.filterDriversByEv(drivers, evOnly = true)
        assertEquals(1, evDrivers.size)
        assertEquals("EV", evDrivers.first().vehicleType)

        val firstCredit = MobilityFeatureRules.calculateEcoTripCredit(
            tripId = "trip-ev-1",
            distanceKm = 8.5,
            vehiclePower = VehiclePower.EV,
            existingRecords = emptyList(),
        )
        assertFalse(firstCredit.alreadyCredited)
        assertEquals(1020, firstCredit.co2SavedGram)
        assertEquals(57, firstCredit.pointsEarned)

        val dupCredit = MobilityFeatureRules.calculateEcoTripCredit(
            tripId = "trip-ev-1",
            distanceKm = 8.5,
            vehiclePower = VehiclePower.EV,
            existingRecords = listOf(
                EcoTripRecord("r1", "trip-ev-1", VehiclePower.EV, 8.5, 1020, 57, "Fatmawati -> SCBD", "2026-12-17T09:00:00Z"),
            ),
        )
        assertTrue(dupCredit.alreadyCredited)
        assertEquals(57, dupCredit.pointsEarned)

        val wallet = EcoPointWallet(pointBalance = 450, totalCo2Kg = 6.2, version = 3, updatedAtIso = "2026-12-17T09:00:00Z")
        val staleVersion = MobilityFeatureRules.applyAtomicEcoRedemption(wallet, expectedVersion = 2, pointsRequired = 300)
        assertFalse(staleVersion.ok)
        assertNull(staleVersion.nextWallet)

        val insufficient = MobilityFeatureRules.applyAtomicEcoRedemption(wallet, expectedVersion = 3, pointsRequired = 500)
        assertFalse(insufficient.ok)

        val redeemed = MobilityFeatureRules.applyAtomicEcoRedemption(wallet, expectedVersion = 3, pointsRequired = 300)
        assertTrue(redeemed.ok)
        assertNotNull(redeemed.nextWallet)
        assertEquals(150, redeemed.nextWallet?.pointBalance)
        assertEquals(4, redeemed.nextWallet?.version)
    }
}
