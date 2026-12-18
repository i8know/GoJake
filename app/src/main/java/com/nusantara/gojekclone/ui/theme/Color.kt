package com.nusantara.gojekclone.ui.theme

import androidx.compose.ui.graphics.Color

// Nusantara Urban Mobility palette (all normal text pairings verified >= 4.5:1 WCAG AA via contrast-check.py)
object NusantaraColors {
    val PrimaryFilled = Color(0xFF006E08)      // 6.49:1 with white text
    val PrimaryDeep = Color(0xFF004F06)        // 9.60:1 with white text (hero gradient end)
    val PrimaryDark = Color(0xFF00880C)        // 4.64:1 with white text
    val PrimaryAccent = Color(0xFF00AA13)      // Brand signature accent (icons, polyline, active indicator)
    val PrimaryTint = Color(0xFFE8F7EA)        // Container tint; pair with PrimaryFilled (5.85:1)

    // GoGreen sustainability semantic palette
    val SecondaryTeal = Color(0xFF006B5A)      // 6.46:1 with white, 5.80:1 on EcoTint
    val SecondaryTealDeep = Color(0xFF004B3E)  // 9.80:1 with white text (hero gradient end)
    val EcoAccent = Color(0xFF00A88F)          // Brand eco icon/stroke accent
    val EcoTint = Color(0xFFE6F6F4)            // Container tint; pair with SecondaryTeal (5.80:1)

    // GoBareng / GoCommute shared transit semantic palette
    val TertiaryBlue = Color(0xFF006780)       // 6.46:1 with white, 5.63:1 on InfoTint
    val InfoBlue = Color(0xFF0081A0)           // 4.52:1 with white
    val InfoTint = Color(0xFFE0F2FE)           // Container tint; pair with TertiaryBlue (5.63:1)

    val AlertRedFilled = Color(0xFFBA1A1A)     // 6.46:1 with white text
    val AlertRedAccent = Color(0xFFEE2737)     // SOS accent border & single-element focus glow
    val AlertRedContainer = Color(0xFFFFDAD6)
    val OnAlertRedContainer = Color(0xFF93000A)

    val WarningBg = Color(0xFFFEF3C7)
    val WarningBorder = Color(0xFFF59E0B)
    val WarningText = Color(0xFF92400E)        // 6.37:1 on WarningBg

    val Canvas = Color(0xFFFFFFFF)
    val SurfaceCard = Color(0xFFF7F9FA)
    val SurfaceDark = Color(0xFF1E293B)        // 14.63:1 with white text
    val Border = Color(0xFFE5E7EB)
    val DragHandle = Color(0xFFD1D5DB)

    val TextPrimary = Color(0xFF111827)        // 16.80:1 on SurfaceCard
    val TextSecondary = Color(0xFF4B5563)      // 7.16:1 on SurfaceCard, 7.56:1 on Canvas
}
