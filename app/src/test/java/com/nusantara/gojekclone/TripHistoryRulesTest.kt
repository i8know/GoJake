package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.rules.TripHistoryRules
import org.junit.Assert.assertEquals
import org.junit.Test

class TripHistoryRulesTest {

    private val driver = DriverInfo(
        driverId = "d-1",
        name = "Dewi Kartika",
        initials = "DK",
        rating = 5.0,
        vehicleModel = "Hyundai Ioniq 5 EV",
        vehiclePlate = "B 2025 EVG",
        serviceTier = "GoCar EV",
        vehicleType = "EV",
    )

    private fun sampleTrip(
        id: String,
        serviceType: ServiceType,
        distanceKm: Double,
        finalFare: Int,
        promoDiscount: Int,
        createdAtEpochMs: Long,
    ): TripRecord = TripRecord(
        tripId = id,
        userId = "u-1",
        driver = driver,
        serviceType = serviceType,
        originLabel = "Stasiun MRT Fatmawati",
        destinationLabel = "SCBD Tower 2",
        distanceKm = distanceKm,
        finalFare = finalFare,
        paymentMethod = PaymentMethod.GOPAY,
        promoCode = if (promoDiscount > 0) "HEMAT50" else null,
        promoDiscount = promoDiscount,
        status = "COMPLETED",
        currentLocation = LatLng(-6.2255, 106.8087),
        speedKmh = 0,
        etaMinutes = 0,
        remainingKm = 0.0,
        deviationKm = 0.0,
        shareToken = "guardian-$id",
        createdAtEpochMs = createdAtEpochMs,
    )

    @Test
    fun filterByService_sortsNewestFirst_andFiltersCorrectly() {
        val trips = listOf(
            sampleTrip("t1", ServiceType.GORIDE, 4.2, 16_000, 5_000, 1_000L),
            sampleTrip("t2", ServiceType.GOGREEN_EV, 7.4, 30_000, 10_000, 3_000L),
            sampleTrip("t3", ServiceType.GORIDE, 3.1, 14_000, 0, 2_000L),
        )

        val allSorted = TripHistoryRules.filterByService(trips, null)
        assertEquals(listOf("t2", "t3", "t1"), allSorted.map { it.tripId })

        val onlyRide = TripHistoryRules.filterByService(trips, ServiceType.GORIDE)
        assertEquals(listOf("t3", "t1"), onlyRide.map { it.tripId })
    }

    @Test
    fun computeStats_aggregatesDistanceSavingsAndSpentAccurately() {
        val trips = listOf(
            sampleTrip("t1", ServiceType.GORIDE, 4.25, 16_000, 5_000, 1_000L),
            sampleTrip("t2", ServiceType.GOGREEN_EV, 7.4, 30_000, 10_000, 3_000L),
        )

        val stats = TripHistoryRules.computeStats(trips)
        assertEquals(2, stats.tripCount)
        assertEquals(11.7, stats.totalDistanceKm, 0.01)
        assertEquals(15_000, stats.totalPromoSavings)
        assertEquals(46_000, stats.totalSpent)
    }

    @Test
    fun filterTrips_matchesPaymentMethodAndKeywordQuery() {
        val t1 = sampleTrip("t1", ServiceType.GORIDE, 4.2, 16_000, 5_000, 1_000L)
            .copy(paymentMethod = PaymentMethod.CASH, destinationLabel = "Blok M Plaza")
        val t2 = sampleTrip("t2", ServiceType.GOGREEN_EV, 7.4, 30_000, 10_000, 3_000L)
            .copy(paymentMethod = PaymentMethod.GOPAY, destinationLabel = "SCBD Tower 2")
        val trips = listOf(t1, t2)

        assertEquals(listOf("t1"), TripHistoryRules.filterTrips(trips, null, PaymentMethod.CASH, "").map { it.tripId })
        assertEquals(listOf("t2"), TripHistoryRules.filterTrips(trips, null, null, "scbd").map { it.tripId })
        assertEquals(listOf("t2"), TripHistoryRules.filterTrips(trips, null, PaymentMethod.GOPAY, "2025 evg").map { it.tripId })
    }
}
