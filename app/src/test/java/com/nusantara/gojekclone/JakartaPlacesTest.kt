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
}
