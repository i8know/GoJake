package com.nusantara.gojekclone.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NusantaraLightScheme = lightColorScheme(
    primary = LightNusantaraPalette.primaryFilled,
    onPrimary = Color.White,
    primaryContainer = LightNusantaraPalette.primaryTint,
    onPrimaryContainer = LightNusantaraPalette.primaryInk,
    secondary = LightNusantaraPalette.secondaryTeal,
    onSecondary = Color.White,
    secondaryContainer = LightNusantaraPalette.ecoTint,
    onSecondaryContainer = LightNusantaraPalette.secondaryInk,
    tertiary = LightNusantaraPalette.tertiaryBlue,
    onTertiary = Color.White,
    tertiaryContainer = LightNusantaraPalette.infoTint,
    onTertiaryContainer = LightNusantaraPalette.tertiaryInk,
    error = LightNusantaraPalette.alertRedFilled,
    onError = Color.White,
    errorContainer = LightNusantaraPalette.alertRedContainer,
    onErrorContainer = LightNusantaraPalette.onAlertRedContainer,
    background = LightNusantaraPalette.screenBg,
    onBackground = LightNusantaraPalette.textPrimary,
    surface = LightNusantaraPalette.canvas,
    onSurface = LightNusantaraPalette.textPrimary,
    surfaceVariant = LightNusantaraPalette.surfaceCard,
    onSurfaceVariant = LightNusantaraPalette.textSecondary,
    outline = LightNusantaraPalette.border,
)

private val NusantaraDarkScheme = darkColorScheme(
    primary = DarkNusantaraPalette.primaryInk,
    onPrimary = Color(0xFF042208),
    primaryContainer = DarkNusantaraPalette.primaryTint,
    onPrimaryContainer = DarkNusantaraPalette.primaryInk,
    secondary = DarkNusantaraPalette.secondaryInk,
    onSecondary = Color(0xFF04241F),
    secondaryContainer = DarkNusantaraPalette.ecoTint,
    onSecondaryContainer = DarkNusantaraPalette.secondaryInk,
    tertiary = DarkNusantaraPalette.tertiaryInk,
    onTertiary = Color(0xFF041E2B),
    tertiaryContainer = DarkNusantaraPalette.infoTint,
    onTertiaryContainer = DarkNusantaraPalette.tertiaryInk,
    error = DarkNusantaraPalette.alertInk,
    onError = Color(0xFF3A0709),
    errorContainer = DarkNusantaraPalette.alertRedContainer,
    onErrorContainer = DarkNusantaraPalette.onAlertRedContainer,
    background = DarkNusantaraPalette.screenBg,
    onBackground = DarkNusantaraPalette.textPrimary,
    surface = DarkNusantaraPalette.canvas,
    onSurface = DarkNusantaraPalette.textPrimary,
    surfaceVariant = DarkNusantaraPalette.surfaceCard,
    onSurfaceVariant = DarkNusantaraPalette.textSecondary,
    outline = DarkNusantaraPalette.border,
)

val NusantaraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(999.dp),
)

@Composable
fun GoJakeTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    NusantaraColors.current = if (darkTheme) DarkNusantaraPalette else LightNusantaraPalette
    MaterialTheme(
        colorScheme = if (darkTheme) NusantaraDarkScheme else NusantaraLightScheme,
        typography = NusantaraTypography,
        shapes = NusantaraShapes,
        content = content,
    )
}
