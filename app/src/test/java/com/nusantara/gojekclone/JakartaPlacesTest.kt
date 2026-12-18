package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JakartaPlacesTest {

    @Test
    fun search_filtersByKeywordAndCategory() {
        val transitResults = JakartaPlaces.search("", category = "Transit")
        assertTrue(transitResults.isNotEmpty())
        assertTrue(transitResults.all { it.category == "Transit" })

        val airport = JakartaPlaces.search("Soekarno")
        assertEquals(1, airport.size)
        assertEquals("Bandara", airport.first().category)
    }

    @Test
    fun estimateRoadDistanceAndEta_scalesRealisticallyAcrossJakarta() {
        val fatmawati = JakartaPlaces.resolveOrDefault("Stasiun MRT Fatmawati", JakartaPlaces.DEFAULT_ORIGIN)
        val scbd = JakartaPlaces.resolveOrDefault("SCBD Tower 2", JakartaPlaces.DEFAULT_DESTINATION)
        val soetta = JakartaPlaces.resolveOrDefault("Bandara Soekarno-Hatta T3", JakartaPlaces.DEFAULT_DESTINATION)

        val shortKm = JakartaPlaces.estimateRoadDistanceKm(fatmawati.coords, scbd.coords)
        val longKm = JakartaPlaces.estimateRoadDistanceKm(fatmawati.coords, soetta.coords)

        assertTrue("Expected Fatmawati-SCBD between 6 and 12 km, got $shortKm", shortKm in 6.0..12.0)
        assertTrue("Expected Fatmawati-Soetta > 20 km, got $longKm", longKm > 20.0)

        val rideEta = JakartaPlaces.estimateEtaMinutes(shortKm, ServiceType.GORIDE)
        val carEta = JakartaPlaces.estimateEtaMinutes(shortKm, ServiceType.GOCAR)
        assertTrue("Expected GoRide ETA <= GoCar ETA", rideEta <= carEta)
    }

    @Test
    fun buildCorridor_returnsFourSmoothPointsAnchoredAtOriginAndDestination() {
        val origin = JakartaPlaces.DEFAULT_ORIGIN.coords
        val dest = JakartaPlaces.DEFAULT_DESTINATION.coords
        val corridor = JakartaPlaces.buildCorridor(origin, dest)

        assertEquals(4, corridor.size)
        assertEquals(origin, corridor.first())
        assertEquals(dest, corridor.last())
    }

    @Test
    fun interpolateAlongCorridor_anchorsEndpointsAndAdvancesMidpoint() {
        val origin = JakartaPlaces.DEFAULT_ORIGIN.coords
        val dest = JakartaPlaces.DEFAULT_DESTINATION.coords
        val corridor = JakartaPlaces.buildCorridor(origin, dest)

        assertEquals(origin, JakartaPlaces.interpolateAlongCorridor(corridor, 0f))
        assertEquals(dest, JakartaPlaces.interpolateAlongCorridor(corridor, 1f))

        val mid = JakartaPlaces.interpolateAlongCorridor(corridor, 0.5f)
        assertTrue(mid.lat in minOf(origin.lat, dest.lat) - 0.02..maxOf(origin.lat, dest.lat) + 0.02)
        assertTrue(mid.lng in minOf(origin.lng, dest.lng) - 0.02..maxOf(origin.lng, dest.lng) + 0.02)
    }

    @Test
    fun computeLiveTripTelemetry_countsDownRemainingKmAndMarksArrival() {
        val start = JakartaPlaces.computeLiveTripTelemetry(8.0, ServiceType.GORIDE, 0.05f)
        val halfway = JakartaPlaces.computeLiveTripTelemetry(8.0, ServiceType.GORIDE, 0.50f)
        val end = JakartaPlaces.computeLiveTripTelemetry(8.0, ServiceType.GORIDE, 1.0f)

        assertEquals("MENJEMPUT PENUMPANG", start.phaseLabel)
        assertTrue(halfway.remainingKm < start.remainingKm)
        assertEquals("MENUJU TUJUAN", halfway.phaseLabel)
        assertTrue(end.arrived)
        assertEquals(0.0, end.remainingKm, 0.001)
        assertEquals(0, end.etaMinutes)
        assertEquals(0, end.speedKmh)
        assertEquals("TIBA DI TUJUAN", end.phaseLabel)
    }

    @Test
    fun routeParamEncoding_isPureUrlSafeForAllCatalogAndSpecialCharCustomAddresses() {
        val allowed = Regex("^[A-Za-z0-9_-]+$")
        JakartaPlaces.CATALOG.forEach { place ->
            val encoded = requireNotNull(JakartaPlaces.encodeRouteParam(place.name))
            assertTrue("Expected pure URL-safe token for ${place.name}, got $encoded", allowed.matches(encoded))
            val decoded = JakartaPlaces.decodeRouteParam(encoded)
            assertEquals(place.name, decoded)
            val resolved = JakartaPlaces.resolveOrDefault(encoded, JakartaPlaces.DEFAULT_DESTINATION)
            assertEquals(place.id, resolved.id)
        }

        val trickyCustom = "Jl. Sudirman No. 12/A (Depan Lobi #3) & Taman"
        val encodedCustom = requireNotNull(JakartaPlaces.encodeRouteParam(trickyCustom))
        assertTrue("Expected URL-safe custom token, got $encodedCustom", allowed.matches(encodedCustom))
        assertEquals(trickyCustom, JakartaPlaces.decodeRouteParam(encodedCustom))
    }
}
