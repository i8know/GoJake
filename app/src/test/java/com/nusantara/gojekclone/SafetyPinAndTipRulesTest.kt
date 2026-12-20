package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.rules.SafetyPinAndTipRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyPinAndTipRulesTest {

    @Test
    fun pinGenerationProducesFourDigitNumericCodeDeterministically() {
        val pinA = SafetyPinAndTipRules.generateFourDigitPin("trip-abc-123")
        val pinB = SafetyPinAndTipRules.generateFourDigitPin("trip-abc-123")
        val pinC = SafetyPinAndTipRules.generateFourDigitPin("trip-xyz-999")

        assertEquals(4, pinA.length)
        assertTrue(pinA.all { it.isDigit() })
        assertTrue(pinA.toInt() in 1000..9999)
        assertEquals(pinA, pinB)
        assertTrue(pinC.toInt() in 1000..9999)
    }

    @Test
    fun pickupNoteSanitizerNormalizesWhitespaceAndCapsLength() {
        val messy = "  Tunggu   di\nlobi\r\nutama  "
        assertEquals("Tunggu di lobi utama", SafetyPinAndTipRules.sanitizePickupNote(messy))

        val longText = "A".repeat(120)
        assertEquals(
            SafetyPinAndTipRules.MAX_PICKUP_NOTE_LEN,
            SafetyPinAndTipRules.sanitizePickupNote(longText).length,
        )
    }

    @Test
    fun driverTipValidationChecksBoundsBalanceAndDoubleTip() {
        assertTrue(
            SafetyPinAndTipRules.validateDriverTip(
                balance = 50_000,
                tipAmount = 10_000,
                alreadyTipped = false,
            ).ok,
        )
        assertFalse(
            SafetyPinAndTipRules.validateDriverTip(
                balance = 50_000,
                tipAmount = 10_000,
                alreadyTipped = true,
            ).ok,
        )
        assertFalse(
            SafetyPinAndTipRules.validateDriverTip(
                balance = 5_000,
                tipAmount = 10_000,
                alreadyTipped = false,
            ).ok,
        )
        assertFalse(
            SafetyPinAndTipRules.validateDriverTip(
                balance = 500_000,
                tipAmount = 500,
                alreadyTipped = false,
            ).ok,
        )
        assertFalse(
            SafetyPinAndTipRules.validateDriverTip(
                balance = 500_000,
                tipAmount = 300_000,
                alreadyTipped = false,
            ).ok,
        )
    }

    @Test
    fun nightHoursDetectionCoversLateEveningToPreDawn() {
        assertTrue(SafetyPinAndTipRules.isNightHours(20))
        assertTrue(SafetyPinAndTipRules.isNightHours(23))
        assertTrue(SafetyPinAndTipRules.isNightHours(0))
        assertTrue(SafetyPinAndTipRules.isNightHours(4))
        assertFalse(SafetyPinAndTipRules.isNightHours(5))
        assertFalse(SafetyPinAndTipRules.isNightHours(14))
        assertFalse(SafetyPinAndTipRules.isNightHours(19))
    }

    @Test
    fun goSafeReadinessScoreReflectsFourSafetyPillars() {
        val full = SafetyPinAndTipRules.evaluateGoSafeReadiness(
            emergencyContactCount = 2,
            nightSafetyMode = true,
            goPayPinEnabled = true,
            hasLocationPermission = true,
        )
        assertEquals(100, full.scorePct)
        assertEquals("Maksimal", full.levelLabel)

        val partial = SafetyPinAndTipRules.evaluateGoSafeReadiness(
            emergencyContactCount = 1,
            nightSafetyMode = false,
            goPayPinEnabled = true,
            hasLocationPermission = false,
        )
        assertEquals(50, partial.scorePct)
        assertEquals("Cukup", partial.levelLabel)
    }
}
