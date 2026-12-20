package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.EcoTripRecord
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.TripRecord
import java.text.NumberFormat
import java.util.Locale

data class DestinationUpdateQuote(
    val distanceKm: Double,
    val etaMinutes: Int,
    val newFinalFare: Int,
    val fareDelta: Int,
)

data class EcoMissionState(
    val missionId: String,
    val title: String,
    val description: String,
    val progressLabel: String,
    val progressFraction: Float,
    val rewardPoints: Int,
    val isCompleted: Boolean,
    val isClaimed: Boolean,
)

object TripControlAndMissionRules {
    const val MID_TRIP_CANCEL_FEE = 3_000

    val CANCEL_REASONS: List<String> = listOf(
        "Salah pilih titik jemput atau tujuan",
        "Mitra terlalu jauh atau lama menunggu",
        "Rencana perjalanan berubah",
        "Ingin mengganti jenis layanan",
    )

    fun evaluateCancellationRefund(
        paymentMethod: PaymentMethod,
        farePaid: Int,
        tripProgress: Float,
    ): Int {
        if (paymentMethod != PaymentMethod.GOPAY || farePaid <= 0) return 0
        return if (tripProgress <= 0.25f) {
            farePaid
        } else {
            (farePaid - MID_TRIP_CANCEL_FEE).coerceAtLeast(0)
        }
    }

    fun recalculateDestinationUpdate(
        origin: JakartaPlace,
        newDestination: JakartaPlace,
        serviceType: ServiceType,
        currentFare: Int,
        existingPromoDiscount: Int,
    ): DestinationUpdateQuote {
        val distanceKm = JakartaPlaces.estimateRoadDistanceKm(origin.coords, newDestination.coords)
        val etaMinutes = JakartaPlaces.estimateEtaMinutes(distanceKm, serviceType)
        val baseFare = SafetyAndOfflineRules.estimateFare(serviceType, distanceKm)
        val newFinalFare = (baseFare - existingPromoDiscount.coerceAtLeast(0)).coerceAtLeast(5_000)
        return DestinationUpdateQuote(
            distanceKm = distanceKm,
            etaMinutes = etaMinutes,
            newFinalFare = newFinalFare,
            fareDelta = newFinalFare - currentFare,
        )
    }

    fun formatReceiptForShare(
        trip: TripRecord,
        dateText: String,
        tipAmount: Int = 0,
    ): String {
        val subtotal = trip.finalFare + trip.promoDiscount
        val grandTotal = trip.finalFare + tipAmount.coerceAtLeast(0)
        return buildString {
            appendLine("=== STRUK DIGITAL GOJAKE ===")
            appendLine("Layanan   : ${trip.serviceType.label}")
            appendLine("Tanggal   : $dateText")
            appendLine("ID Trip   : ${trip.tripId.take(12).uppercase()}")
            appendLine("Jemput    : ${trip.originLabel}")
            appendLine("Tujuan    : ${trip.destinationLabel}")
            appendLine("Jarak     : ${String.format(Locale.US, "%.1f", trip.distanceKm)} km")
            appendLine("Mitra     : ${trip.driver.name} (${trip.driver.vehiclePlate})")
            appendLine("Metode    : ${trip.paymentMethod.label}")
            appendLine("----------------------------")
            appendLine("Tarif     : Rp ${formatId(subtotal)}")
            if (trip.promoDiscount > 0) {
                appendLine("Promo     : -Rp ${formatId(trip.promoDiscount)} (${trip.promoCode.orEmpty()})")
            }
            if (tipAmount > 0) {
                appendLine("Tip Mitra : Rp ${formatId(tipAmount)}")
            }
            appendLine("TOTAL     : Rp ${formatId(grandTotal)}")
            append("Dilindungi GoSafe • GoJake Nusantara")
        }
    }

    fun ecoRankTitle(totalCo2Kg: Double): String = when {
        totalCo2Kg >= 10.0 -> "Duta Nusantara"
        totalCo2Kg >= 6.0 -> "Jawara EV"
        totalCo2Kg >= 3.0 -> "Pejuang Hijau"
        else -> "Pemula Hijau"
    }

    fun evaluateWeeklyMissions(
        wallet: EcoPointWallet,
        ecoTrips: List<EcoTripRecord>,
        claimedIds: Set<String>,
    ): List<EcoMissionState> {
        val tripCount = ecoTrips.size
        val co2Kg = wallet.totalCo2Kg

        return listOf(
            EcoMissionState(
                missionId = "mission-first-green",
                title = "Armada Hijau Mingguan",
                description = "Selesaikan minimal 1 perjalanan GoGreen EV atau GoBareng.",
                progressLabel = "${tripCount.coerceAtMost(1)}/1 trip",
                progressFraction = (tripCount / 1f).coerceIn(0f, 1f),
                rewardPoints = 75,
                isCompleted = tripCount >= 1,
                isClaimed = "mission-first-green" in claimedIds,
            ),
            EcoMissionState(
                missionId = "mission-co2-3kg",
                title = "Hemat 3,0 kg Emisi CO2",
                description = "Capai akumulasi penghematan karbon 3,0 kg di dompet GoGreen.",
                progressLabel = "${String.format(Locale.US, "%.1f", co2Kg.coerceAtMost(3.0))}/3.0 kg",
                progressFraction = (co2Kg / 3.0).toFloat().coerceIn(0f, 1f),
                rewardPoints = 100,
                isCompleted = co2Kg >= 3.0,
                isClaimed = "mission-co2-3kg" in claimedIds,
            ),
            EcoMissionState(
                missionId = "mission-3-green-trips",
                title = "Komuter Konsisten (3 Trip)",
                description = "Kumpulkan 3 perjalanan bebas emisi atau berbagi mobil.",
                progressLabel = "${tripCount.coerceAtMost(3)}/3 trip",
                progressFraction = (tripCount / 3f).coerceIn(0f, 1f),
                rewardPoints = 150,
                isCompleted = tripCount >= 3,
                isClaimed = "mission-3-green-trips" in claimedIds,
            ),
        )
    }

    private fun formatId(value: Int): String =
        NumberFormat.getNumberInstance(Locale("in", "ID")).format(value)
}
