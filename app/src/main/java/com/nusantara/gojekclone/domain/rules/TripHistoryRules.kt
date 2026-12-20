package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.TripRecord
import kotlin.math.roundToInt

data class TripHistoryStats(
    val tripCount: Int,
    val totalDistanceKm: Double,
    val totalPromoSavings: Int,
    val totalSpent: Int,
)

object TripHistoryRules {
    fun filterByService(
        trips: List<TripRecord>,
        serviceFilter: ServiceType?,
    ): List<TripRecord> = filterTrips(
        trips = trips,
        serviceFilter = serviceFilter,
        paymentFilter = null,
        query = "",
    )

    fun filterTrips(
        trips: List<TripRecord>,
        serviceFilter: ServiceType?,
        paymentFilter: PaymentMethod?,
        query: String,
    ): List<TripRecord> {
        val cleanQuery = query.trim().lowercase()
        return trips
            .filter { trip ->
                val svcOk = serviceFilter == null || trip.serviceType == serviceFilter
                val payOk = paymentFilter == null || trip.paymentMethod == paymentFilter
                val textOk = cleanQuery.isEmpty() ||
                    trip.originLabel.lowercase().contains(cleanQuery) ||
                    trip.destinationLabel.lowercase().contains(cleanQuery) ||
                    trip.driver.name.lowercase().contains(cleanQuery) ||
                    trip.driver.vehiclePlate.lowercase().contains(cleanQuery) ||
                    trip.promoCode.orEmpty().lowercase().contains(cleanQuery)
                svcOk && payOk && textOk
            }
            .sortedByDescending { it.createdAtEpochMs }
    }

    fun computeStats(trips: List<TripRecord>): TripHistoryStats {
        val totalKm = (trips.sumOf { it.distanceKm } * 10.0).roundToInt() / 10.0
        return TripHistoryStats(
            tripCount = trips.size,
            totalDistanceKm = totalKm,
            totalPromoSavings = trips.sumOf { it.promoDiscount.coerceAtLeast(0) },
            totalSpent = trips.sumOf { it.finalFare.coerceAtLeast(0) },
        )
    }
}
