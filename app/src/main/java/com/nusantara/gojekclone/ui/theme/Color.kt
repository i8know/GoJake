package com.nusantara.gojekclone.ui.theme

import androidx.compose.ui.graphics.Color

// Nusantara Urban Mobility palette (verified >= 4.5:1 WCAG AA for all normal text pairings)
object NusantaraColors {
    val PrimaryFilled = Color(0xFF006E08)      // 6.49:1 with white text
    val PrimaryDark = Color(0xFF00880C)        // 4.64:1 with white text
    val PrimaryAccent = Color(0xFF00AA13)      // Brand signature accent (icons, polyline, active indicator)
    val PrimaryTint = Color(0xFFE8F7EA)        // Container tint; pair with PrimaryFilled (5.85:1)

    val SecondaryTeal = Color(0xFF006B5A)
    val TertiaryBlue = Color(0xFF006780)

    val AlertRedFilled = Color(0xFFBA1A1A)     // 6.46:1 with white text
    val AlertRedAccent = Color(0xFFEE2737)     // SOS accent border & single-element focus glow
    val AlertRedContainer = Color(0xFFFFDAD6)
    val OnAlertRedContainer = Color(0xFF93000A)

    val WarningBg = Color(0xFFFEF3C7)
    val WarningBorder = Color(0xFFF59E0B)
    val WarningText = Color(0xFF92400E)        // 6.37:1 on WarningBg

    val Canvas = Color(0xFFFFFFFF)
    val SurfaceCard = Color(0xFFF7F9FA)
    val SurfaceDark = Color(0xFF1E293B)
    val Border = Color(0xFFE5E7EB)
    val DragHandle = Color(0xFFD1D5DB)

    val TextPrimary = Color(0xFF111827)        // 16.80:1 on SurfaceCard
    val TextSecondary = Color(0xFF4B5563)      // 7.16:1 on SurfaceCard, 7.56:1 on Canvas
}
