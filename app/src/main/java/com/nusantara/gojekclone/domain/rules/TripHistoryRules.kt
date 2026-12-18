package com.nusantara.gojekclone.domain.rules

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
    ): List<TripRecord> {
        val base = if (serviceFilter == null) trips else trips.filter { it.serviceType == serviceFilter }
        return base.sortedByDescending { it.createdAtEpochMs }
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
