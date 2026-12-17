package com.nusantara.gojekclone.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// shortcut: uses system SansSerif until licensed Plus Jakarta Sans & Inter TTFs are bundled in res/font/, upgrade when packaging release assets
val NusantaraHeadlineFamily: FontFamily = FontFamily.SansSerif
val NusantaraBodyFamily: FontFamily = FontFamily.SansSerif

val NusantaraTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = NusantaraHeadlineFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        color = NusantaraColors.TextPrimary,
    ),
    headlineMedium = TextStyle(
        fontFamily = NusantaraHeadlineFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        color = NusantaraColors.TextPrimary,
    ),
    headlineSmall = TextStyle(
        fontFamily = NusantaraHeadlineFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = NusantaraColors.TextPrimary,
    ),
    titleMedium = TextStyle(
        fontFamily = NusantaraHeadlineFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = NusantaraColors.TextPrimary,
    ),
    bodyLarge = TextStyle(
        fontFamily = NusantaraBodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = NusantaraColors.TextPrimary,
    ),
    bodyMedium = TextStyle(
        fontFamily = NusantaraBodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = NusantaraColors.TextSecondary,
    ),
    bodySmall = TextStyle(
        fontFamily = NusantaraBodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = NusantaraColors.TextSecondary,
    ),
    labelLarge = TextStyle(
        fontFamily = NusantaraHeadlineFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum",
    ),
    labelMedium = TextStyle(
        fontFamily = NusantaraHeadlineFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    ),
    labelSmall = TextStyle(
        fontFamily = NusantaraBodyFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum",
    ),
)
