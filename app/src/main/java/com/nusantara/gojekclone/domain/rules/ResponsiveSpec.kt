package com.nusantara.gojekclone.domain.rules

enum class WindowWidthTier {
    COMPACT_NARROW, // < 360dp (small phones / high display scaling)
    COMPACT,        // 360..599dp (standard phones portrait)
    MEDIUM,         // 600..839dp (foldables, small tablets, phone landscape)
    EXPANDED,       // >= 840dp (tablets, desktop-class Android)
}

data class ResponsiveSpec(
    val screenWidthDp: Int,
    val screenHeightDp: Int,
    val widthTier: WindowWidthTier,
    val isLandscape: Boolean,
    val isShortHeight: Boolean,
    val useNavigationRail: Boolean,
    val useSplitMapLayout: Boolean,
    val useTwoColumnCards: Boolean,
    val stackDenseRow: Boolean,
    val horizontalPaddingDp: Int,
    val sectionGapDp: Int,
    val maxContentWidthDp: Int,
    val bookingMapHeightDp: Int,
    val activeTripMapHeightDp: Int,
    val carpoolMapHeightDp: Int,
    val promoCardWidthDp: Int,
    val pinKeyHeightDp: Int,
) {
    companion object {
        fun compute(screenWidthDp: Int, screenHeightDp: Int): ResponsiveSpec {
            val w = screenWidthDp.coerceAtLeast(280)
            val h = screenHeightDp.coerceAtLeast(320)
            val isLandscape = w > h
            val isShortHeight = h < 660

            val tier = when {
                w < 360 -> WindowWidthTier.COMPACT_NARROW
                w < 600 -> WindowWidthTier.COMPACT
                w < 840 -> WindowWidthTier.MEDIUM
                else -> WindowWidthTier.EXPANDED
            }

            val useNavigationRail = tier == WindowWidthTier.MEDIUM || tier == WindowWidthTier.EXPANDED
            val useSplitMapLayout = useNavigationRail || (isLandscape && w >= 520)
            val useTwoColumnCards = tier == WindowWidthTier.MEDIUM || tier == WindowWidthTier.EXPANDED
            val stackDenseRow = tier == WindowWidthTier.COMPACT_NARROW

            val horizontalPadding = when (tier) {
                WindowWidthTier.COMPACT_NARROW -> 12
                WindowWidthTier.COMPACT -> 16
                WindowWidthTier.MEDIUM -> 22
                WindowWidthTier.EXPANDED -> 28
            }
            val sectionGap = when (tier) {
                WindowWidthTier.COMPACT_NARROW -> 11
                WindowWidthTier.COMPACT -> 14
                WindowWidthTier.MEDIUM -> 16
                WindowWidthTier.EXPANDED -> 18
            }
            val maxContentWidth = when (tier) {
                WindowWidthTier.COMPACT_NARROW, WindowWidthTier.COMPACT -> w
                WindowWidthTier.MEDIUM -> 720
                WindowWidthTier.EXPANDED -> 820
            }

            val bookingMapH = when {
                isShortHeight -> (h * 0.30f).toInt().coerceIn(168, 216)
                tier == WindowWidthTier.COMPACT_NARROW -> 220
                else -> (h * 0.33f).toInt().coerceIn(228, 286)
            }
            val activeTripMapH = when {
                isShortHeight -> (h * 0.32f).toInt().coerceIn(176, 228)
                tier == WindowWidthTier.COMPACT_NARROW -> 236
                else -> (h * 0.35f).toInt().coerceIn(248, 304)
            }
            val carpoolMapH = when {
                isShortHeight -> (h * 0.30f).toInt().coerceIn(168, 214)
                tier == WindowWidthTier.COMPACT_NARROW -> 212
                else -> (h * 0.31f).toInt().coerceIn(224, 272)
            }
            val promoCardW = when (tier) {
                WindowWidthTier.COMPACT_NARROW -> (w * 0.74f).toInt().coerceIn(196, 224)
                WindowWidthTier.COMPACT -> 236
                WindowWidthTier.MEDIUM -> 252
                WindowWidthTier.EXPANDED -> 264
            }
            val pinKeyH = if (isShortHeight || isLandscape) 46 else 54

            return ResponsiveSpec(
                screenWidthDp = w,
                screenHeightDp = h,
                widthTier = tier,
                isLandscape = isLandscape,
                isShortHeight = isShortHeight,
                useNavigationRail = useNavigationRail,
                useSplitMapLayout = useSplitMapLayout,
                useTwoColumnCards = useTwoColumnCards,
                stackDenseRow = stackDenseRow,
                horizontalPaddingDp = horizontalPadding,
                sectionGapDp = sectionGap,
                maxContentWidthDp = maxContentWidth,
                bookingMapHeightDp = bookingMapH,
                activeTripMapHeightDp = activeTripMapH,
                carpoolMapHeightDp = carpoolMapH,
                promoCardWidthDp = promoCardW,
                pinKeyHeightDp = pinKeyH,
            )
        }
    }
}
