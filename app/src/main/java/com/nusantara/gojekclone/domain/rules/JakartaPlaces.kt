package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.ServiceType
import java.util.Base64
import kotlin.math.roundToInt

data class JakartaPlace(
    val id: String,
    val name: String,
    val area: String,
    val category: String,
    val coords: LatLng,
)

data class LiveTelemetryStep(
    val remainingKm: Double,
    val etaMinutes: Int,
    val speedKmh: Int,
    val phaseLabel: String,
    val arrived: Boolean,
)

object JakartaPlaces {
    val CATEGORIES: List<String> = listOf("Semua", "Transit", "Perkantoran", "Belanja", "Wisata", "Bandara")

    val CATALOG: List<JakartaPlace> = listOf(
        JakartaPlace("mrt-fatmawati", "Stasiun MRT Fatmawati", "Cilandak, Jakarta Selatan", "Transit", LatLng(-6.2889, 106.7972)),
        JakartaPlace("scbd-t2", "SCBD Tower 2, Jakarta Selatan", "Kebayoran Baru, Jakarta Selatan", "Perkantoran", LatLng(-6.2255, 106.8087)),
        JakartaPlace("rumah-fatmawati", "Rumah (Fatmawati)", "Cilandak Barat, Jakarta Selatan", "Transit", LatLng(-6.2921, 106.7945)),
        JakartaPlace("blok-m", "Blok M Plaza", "Kebayoran Baru, Jakarta Selatan", "Belanja", LatLng(-6.2441, 106.7981)),
        JakartaPlace("senayan-city", "Senayan City", "Tanah Abang, Jakarta Pusat", "Belanja", LatLng(-6.2272, 106.7975)),
        JakartaPlace("sudirman-bni", "Stasiun Sudirman / BNI City", "Setiabudi, Jakarta Pusat", "Transit", LatLng(-6.2024, 106.8235)),
        JakartaPlace("grand-indonesia", "Grand Indonesia", "Thamrin, Jakarta Pusat", "Belanja", LatLng(-6.1950, 106.8209)),
        JakartaPlace("kemang-village", "Kemang Village", "Mampang, Jakarta Selatan", "Belanja", LatLng(-6.2602, 106.8126)),
        JakartaPlace("mega-kuningan", "Mega Kuningan / Lotte Alley", "Setiabudi, Jakarta Selatan", "Perkantoran", LatLng(-6.2286, 106.8266)),
        JakartaPlace("pim-2", "Pondok Indah Mall 2", "Kebayoran Lama, Jakarta Selatan", "Belanja", LatLng(-6.2654, 106.7836)),
        JakartaPlace("stasiun-gambir", "Stasiun Gambir", "Gambir, Jakarta Pusat", "Transit", LatLng(-6.1767, 106.8306)),
        JakartaPlace("kota-tua", "Kota Tua Jakarta", "Taman Sari, Jakarta Barat", "Wisata", LatLng(-6.1352, 106.8133)),
        JakartaPlace("soetta-t3", "Bandara Soekarno-Hatta T3", "Benda, Tangerang", "Bandara", LatLng(-6.1190, 106.6630)),
        JakartaPlace("pik-avenue", "PIK Avenue / Pantai Indah Kapuk", "Penjaringan, Jakarta Utara", "Wisata", LatLng(-6.1095, 106.7405)),
        JakartaPlace("kelapa-gading", "Mall Kelapa Gading", "Kelapa Gading, Jakarta Utara", "Belanja", LatLng(-6.1574, 106.9085)),
        JakartaPlace("taman-menteng", "Taman Menteng", "Menteng, Jakarta Pusat", "Wisata", LatLng(-6.1964, 106.8293)),
    )

    val DEFAULT_ORIGIN: JakartaPlace = CATALOG[0]
    val DEFAULT_DESTINATION: JakartaPlace = CATALOG[1]
    const val MULTI_STOP_FEE: Int = 4_000
    val SCHEDULE_SLOTS: List<String> = listOf(
        "Hari Ini, +30 mnt",
        "Hari Ini, 17:30 WIB",
        "Hari Ini, 19:00 WIB",
        "Besok, 07:30 WIB",
        "Besok, 08:30 WIB",
    )

    fun search(query: String, category: String? = null): List<JakartaPlace> {
        val cleanQuery = query.trim().lowercase()
        val activeCategory = category?.takeIf { it.isNotBlank() && it != "Semua" }
        return CATALOG.filter { place ->
            val catMatch = activeCategory == null || place.category.equals(activeCategory, ignoreCase = true)
            val textMatch = cleanQuery.isEmpty() ||
                place.name.lowercase().contains(cleanQuery) ||
                place.area.lowercase().contains(cleanQuery) ||
                place.category.lowercase().contains(cleanQuery)
            catMatch && textMatch
        }
    }

    fun encodeRouteParam(labelOrId: String?): String? {
        val clean = labelOrId?.trim().orEmpty()
        if (clean.isEmpty()) return null
        val catalogMatch = CATALOG.firstOrNull {
            it.id.equals(clean, ignoreCase = true) || it.name.equals(clean, ignoreCase = true)
        }
        if (catalogMatch != null) return catalogMatch.id
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(clean.toByteArray(Charsets.UTF_8))
        return "b64_$encoded"
    }

    fun decodeRouteParam(param: String?): String? {
        val clean = param?.trim().orEmpty()
        if (clean.isEmpty()) return null
        val byId = CATALOG.firstOrNull { it.id.equals(clean, ignoreCase = true) }
        if (byId != null) return byId.name
        if (clean.startsWith("b64_")) {
            return runCatching {
                String(Base64.getUrlDecoder().decode(clean.removePrefix("b64_")), Charsets.UTF_8)
            }.getOrNull()
        }
        return clean
    }

    fun resolveOrDefault(label: String?, fallback: JakartaPlace): JakartaPlace {
        val clean = decodeRouteParam(label)?.trim().orEmpty()
        if (clean.isEmpty()) return fallback
        val byId = CATALOG.firstOrNull { it.id.equals(clean, ignoreCase = true) }
        if (byId != null) return byId
        val exact = CATALOG.firstOrNull { it.name.equals(clean, ignoreCase = true) }
        if (exact != null) return exact
        val partial = CATALOG.firstOrNull {
            it.name.contains(clean, ignoreCase = true) || clean.contains(it.name.substringBefore(","), ignoreCase = true)
        }
        return partial ?: JakartaPlace(
            id = "custom-${clean.hashCode()}",
            name = clean,
            area = "Jakarta",
            category = "Transit",
            coords = fallback.coords,
        )
    }

    fun estimateRoadDistanceKm(origin: LatLng, destination: LatLng): Double {
        val straightKm = SafetyAndOfflineRules.haversineDistanceKm(origin, destination)
        val urbanRoadKm = (straightKm * 1.26).coerceAtLeast(1.2)
        return (urbanRoadKm * 10.0).roundToInt() / 10.0
    }

    fun estimateEtaMinutes(distanceKm: Double, serviceType: ServiceType): Int {
        val avgKmh = when (serviceType) {
            ServiceType.GORIDE -> 27.0
            ServiceType.GOGREEN_EV -> 21.0
            ServiceType.GOCAR -> 20.0
            ServiceType.GOBARENG -> 17.0
        }
        val travelMin = ((distanceKm / avgKmh) * 60.0).roundToInt()
        val bufferMin = if (serviceType == ServiceType.GOBARENG) 6 else 3
        return (travelMin + bufferMin).coerceIn(5, 95)
    }

    fun buildCorridor(origin: LatLng, destination: LatLng): List<LatLng> {
        val dLat = destination.lat - origin.lat
        val dLng = destination.lng - origin.lng
        val perpLat = -dLng * 0.08
        val perpLng = dLat * 0.08
        val p1 = LatLng(
            lat = origin.lat + dLat * 0.34 + perpLat,
            lng = origin.lng + dLng * 0.34 + perpLng,
        )
        val p2 = LatLng(
            lat = origin.lat + dLat * 0.68 + perpLat * 0.65,
            lng = origin.lng + dLng * 0.68 + perpLng * 0.65,
        )
        return listOf(origin, p1, p2, destination)
    }

    fun buildMultiStopCorridor(origin: LatLng, stopover: LatLng?, destination: LatLng): List<LatLng> {
        if (stopover == null) return buildCorridor(origin, destination)
        val leg1 = buildCorridor(origin, stopover)
        val leg2 = buildCorridor(stopover, destination)
        return leg1 + leg2.drop(1)
    }

    fun estimateMultiStopDistanceKm(origin: LatLng, stopover: LatLng?, destination: LatLng): Double {
        if (stopover == null) return estimateRoadDistanceKm(origin, destination)
        val leg1 = estimateRoadDistanceKm(origin, stopover)
        val leg2 = estimateRoadDistanceKm(stopover, destination)
        return ((leg1 + leg2) * 10.0).roundToInt() / 10.0
    }

    fun placeFromMapTap(coords: LatLng): JakartaPlace {
        val nearest = CATALOG.minBy { SafetyAndOfflineRules.haversineDistanceKm(coords, it.coords) }
        val distKm = SafetyAndOfflineRules.haversineDistanceKm(coords, nearest.coords)
        val label = if (distKm <= 0.45) {
            "Dekat ${nearest.name}"
        } else {
            "Pin Peta (${String.format(java.util.Locale.US, "%.4f", coords.lat)}, ${String.format(java.util.Locale.US, "%.4f", coords.lng)})"
        }
        return JakartaPlace(
            id = "pin-${(coords.lat * 10000).roundToInt()}-${(coords.lng * 10000).roundToInt()}",
            name = label,
            area = "Sekitar ${nearest.area}",
            category = "Transit",
            coords = coords,
        )
    }

    fun mergeRecentPlaces(current: List<String>, newlyPicked: String, maxSize: Int = 5): List<String> {
        val clean = newlyPicked.trim()
        if (clean.isEmpty()) return current.take(maxSize)
        val deduped = current.filterNot { it.equals(clean, ignoreCase = true) }
        return (listOf(clean) + deduped).take(maxSize)
    }

    fun interpolateAlongCorridor(corridor: List<LatLng>, progress: Float): LatLng {
        if (corridor.isEmpty()) return DEFAULT_ORIGIN.coords
        if (corridor.size == 1) return corridor.first()
        val clamped = progress.coerceIn(0f, 1f)
        if (clamped <= 0f) return corridor.first()
        if (clamped >= 1f) return corridor.last()

        val segmentLengths = (0 until corridor.lastIndex).map { i ->
            SafetyAndOfflineRules.haversineDistanceKm(corridor[i], corridor[i + 1]).coerceAtLeast(0.0001)
        }
        val totalLen = segmentLengths.sum()
        val targetDist = clamped * totalLen
        var walked = 0.0
        for (i in segmentLengths.indices) {
            val segLen = segmentLengths[i]
            if (walked + segLen >= targetDist || i == segmentLengths.lastIndex) {
                val localT = ((targetDist - walked) / segLen).coerceIn(0.0, 1.0)
                val a = corridor[i]
                val b = corridor[i + 1]
                return LatLng(
                    lat = a.lat + (b.lat - a.lat) * localT,
                    lng = a.lng + (b.lng - a.lng) * localT,
                )
            }
            walked += segLen
        }
        return corridor.last()
    }

    fun computeLiveTripTelemetry(
        totalDistanceKm: Double,
        serviceType: ServiceType,
        progress: Float,
    ): LiveTelemetryStep {
        val clamped = progress.coerceIn(0f, 1f)
        val arrived = clamped >= 0.99f
        val remainingKm = if (arrived) {
            0.0
        } else {
            ((totalDistanceKm * (1.0 - clamped)) * 10.0).roundToInt() / 10.0
        }
        val initialEta = estimateEtaMinutes(totalDistanceKm, serviceType)
        val etaMin = if (arrived) {
            0
        } else {
            (initialEta * (1.0 - clamped)).roundToInt().coerceAtLeast(1)
        }
        val baseSpeed = if (serviceType == ServiceType.GORIDE) 34 else 28
        val wave = (((clamped * 10f).toInt() % 3) - 1) * 4
        val speedKmh = if (arrived) 0 else (baseSpeed + wave).coerceIn(18, 46)
        val phase = when {
            arrived -> "TIBA DI TUJUAN"
            clamped < 0.16f -> "MENJEMPUT PENUMPANG"
            clamped >= 0.84f -> "HAMPIR TIBA DI TUJUAN"
            else -> "MENUJU TUJUAN"
        }
        return LiveTelemetryStep(
            remainingKm = remainingKm,
            etaMinutes = etaMin,
            speedKmh = speedKmh,
            phaseLabel = phase,
            arrived = arrived,
        )
    }
}
