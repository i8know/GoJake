package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.rules.ResponsiveSpec
import com.nusantara.gojekclone.domain.rules.WindowWidthTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResponsiveSpecTest {

    @Test
    fun compactNarrowPhone_stacksDenseRowsAndTightensPaddingAndMap() {
        val spec = ResponsiveSpec.compute(screenWidthDp = 320, screenHeightDp = 568)
        assertEquals(WindowWidthTier.COMPACT_NARROW, spec.widthTier)
        assertTrue(spec.stackDenseRow)
        assertTrue(spec.isShortHeight)
        assertFalse(spec.useNavigationRail)
        assertFalse(spec.useSplitMapLayout)
        assertEquals(12, spec.horizontalPaddingDp)
        assertTrue(spec.bookingMapHeightDp <= 216)
        assertEquals(46, spec.pinKeyHeightDp)
    }

    @Test
    fun standardPortraitPhone_usesBottomNavAndStandardMapHeight() {
        val spec = ResponsiveSpec.compute(screenWidthDp = 393, screenHeightDp = 851)
        assertEquals(WindowWidthTier.COMPACT, spec.widthTier)
        assertFalse(spec.stackDenseRow)
        assertFalse(spec.isLandscape)
        assertFalse(spec.useNavigationRail)
        assertFalse(spec.useSplitMapLayout)
        assertFalse(spec.useTwoColumnCards)
        assertEquals(16, spec.horizontalPaddingDp)
        assertEquals(54, spec.pinKeyHeightDp)
    }

    @Test
    fun landscapePhone_enablesSplitMapAndCompactKeypad() {
        val spec = ResponsiveSpec.compute(screenWidthDp = 780, screenHeightDp = 360)
        assertEquals(WindowWidthTier.MEDIUM, spec.widthTier)
        assertTrue(spec.isLandscape)
        assertTrue(spec.useNavigationRail)
        assertTrue(spec.useSplitMapLayout)
        assertEquals(46, spec.pinKeyHeightDp)
    }

    @Test
    fun tabletExpanded_enablesRailTwoColumnCardsAndReadableMaxWidth() {
        val spec = ResponsiveSpec.compute(screenWidthDp = 1024, screenHeightDp = 768)
        assertEquals(WindowWidthTier.EXPANDED, spec.widthTier)
        assertTrue(spec.useNavigationRail)
        assertTrue(spec.useSplitMapLayout)
        assertTrue(spec.useTwoColumnCards)
        assertEquals(820, spec.maxContentWidthDp)
    }
}
