package com.nusantara.gojekclone.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NusantaraLightScheme = lightColorScheme(
    primary = NusantaraColors.PrimaryFilled,
    onPrimary = Color.White,
    primaryContainer = NusantaraColors.PrimaryTint,
    onPrimaryContainer = NusantaraColors.PrimaryFilled,
    secondary = NusantaraColors.SecondaryTeal,
    onSecondary = Color.White,
    tertiary = NusantaraColors.TertiaryBlue,
    onTertiary = Color.White,
    error = NusantaraColors.AlertRedFilled,
    onError = Color.White,
    errorContainer = NusantaraColors.AlertRedContainer,
    onErrorContainer = NusantaraColors.OnAlertRedContainer,
    background = NusantaraColors.Canvas,
    onBackground = NusantaraColors.TextPrimary,
    surface = NusantaraColors.Canvas,
    onSurface = NusantaraColors.TextPrimary,
    surfaceVariant = NusantaraColors.SurfaceCard,
    onSurfaceVariant = NusantaraColors.TextSecondary,
    outline = NusantaraColors.Border,
)

val NusantaraShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(999.dp),
)

@Composable
fun GoJakeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NusantaraLightScheme,
        typography = NusantaraTypography,
        shapes = NusantaraShapes,
        content = content,
    )
}
