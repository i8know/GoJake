package com.nusantara.gojekclone.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun RouteVectorCanvas(
    plannedCorridor: List<LatLng>,
    currentPosition: LatLng,
    deviationKm: Double,
    isSosActive: Boolean,
    modifier: Modifier = Modifier,
    height: Dp? = 240.dp,
    vehiclePlate: String? = null,
    topLeftPillText: String? = null,
    showCornerRadius: Boolean = true,
    bottomOverlayPadding: Dp = 12.dp,
    useLiteCanvas: Boolean = false,
    hasFloatingBackButton: Boolean = false,
    stopoverPoint: LatLng? = null,
    onMapTap: ((LatLng) -> Unit)? = null,
) {
    val statusBadgeText = when {
        isSosActive -> "SOS AKTIF"
        deviationKm > 1.0 -> "DEVIASI ${String.format("%.1f", deviationKm)} KM"
        else -> "RUTE AMAN"
    }
    val badgeBg = if (isSosActive || deviationKm > 1.0) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled
    val mapBg = Color(0xFFEDF3F0)
    val buildingBlock = Color(0xFFE3EBE7)
    val parkColor = Color(0xFFD2EAD9)
    val parkHighlight = Color(0xFFC3E2CD)
    val waterColor = Color(0xFFD4EAF7)
    val roadCasing = Color(0xFFD5DFDA)
    val arterialRoad = Color(0xFFFFFFFF)
    val secondaryRoad = Color(0xFFF6FAF8)

    val pulseTransition = rememberInfiniteTransition(label = "gpsPulse")
    val pulseFactor by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "gpsPulseFactor",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (height != null) Modifier.height(height) else Modifier.fillMaxSize())
            .semantics {
                contentDescription = "Peta koridor rute Jakarta, status $statusBadgeText"
            },
        shape = if (showCornerRadius) RoundedCornerShape(20.dp) else RoundedCornerShape(0.dp),
        color = mapBg,
        border = if (showCornerRadius) {
            BorderStroke(
                width = if (isSosActive) 2.dp else 1.dp,
                color = if (isSosActive) NusantaraColors.AlertRedAccent else NusantaraColors.Border,
            )
        } else {
            null
        },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!useLiteCanvas) {
                InteractiveOsmMapLayer(
                    plannedCorridor = plannedCorridor,
                    currentPosition = currentPosition,
                    deviationKm = deviationKm,
                    isSosActive = isSosActive,
                    vehiclePlate = vehiclePlate,
                    stopoverPoint = stopoverPoint,
                    onMapTap = onMapTap,
                    bottomOverlayPadding = bottomOverlayPadding,
                )
            } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Stylized Kali Krukut water ribbon
                val canalPath = Path().apply {
                    moveTo(size.width * 0.04f, size.height * 0.72f)
                    cubicTo(
                        size.width * 0.24f, size.height * 0.64f,
                        size.width * 0.34f, size.height * 0.86f,
                        size.width * 0.56f, size.height * 0.96f,
                    )
                }
                drawPath(
                    path = canalPath,
                    color = waterColor,
                    style = Stroke(width = 22f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )

                // Stylized South Jakarta green spaces (GBK Senayan / Kemang parks)
                drawRoundRect(
                    color = parkColor,
                    topLeft = Offset(size.width * 0.06f, size.height * 0.12f),
                    size = Size(size.width * 0.25f, size.height * 0.24f),
                    cornerRadius = CornerRadius(28f, 28f),
                )
                drawRoundRect(
                    color = parkHighlight,
                    topLeft = Offset(size.width * 0.09f, size.height * 0.16f),
                    size = Size(size.width * 0.14f, size.height * 0.13f),
                    cornerRadius = CornerRadius(18f, 18f),
                )
                drawRoundRect(
                    color = parkColor,
                    topLeft = Offset(size.width * 0.68f, size.height * 0.54f),
                    size = Size(size.width * 0.27f, size.height * 0.30f),
                    cornerRadius = CornerRadius(28f, 28f),
                )

                // Subtle urban building footprint blocks (SCBD / Sudirman district)
                listOf(
                    Offset(0.38f, 0.14f) to Size(0.11f, 0.12f),
                    Offset(0.52f, 0.10f) to Size(0.14f, 0.14f),
                    Offset(0.72f, 0.16f) to Size(0.16f, 0.15f),
                    Offset(0.30f, 0.52f) to Size(0.13f, 0.13f),
                    Offset(0.48f, 0.56f) to Size(0.12f, 0.14f),
                    Offset(0.08f, 0.44f) to Size(0.13f, 0.12f),
                ).forEach { (pos, dim) ->
                    drawRoundRect(
                        color = buildingBlock,
                        topLeft = Offset(size.width * pos.x, size.height * pos.y),
                        size = Size(size.width * dim.width, size.height * dim.height),
                        cornerRadius = CornerRadius(10f, 10f),
                    )
                }

                // Secondary street fabric
                listOf(0.24f, 0.52f, 0.78f).forEach { yFrac ->
                    drawLine(
                        color = roadCasing,
                        start = Offset(0f, size.height * yFrac),
                        end = Offset(size.width, size.height * (yFrac - 0.06f)),
                        strokeWidth = 9f,
                    )
                    drawLine(
                        color = secondaryRoad,
                        start = Offset(0f, size.height * yFrac),
                        end = Offset(size.width, size.height * (yFrac - 0.06f)),
                        strokeWidth = 5f,
                    )
                }
                listOf(0.22f, 0.56f, 0.82f).forEach { xFrac ->
                    drawLine(
                        color = roadCasing,
                        start = Offset(size.width * xFrac, 0f),
                        end = Offset(size.width * (xFrac + 0.05f), size.height),
                        strokeWidth = 9f,
                    )
                    drawLine(
                        color = secondaryRoad,
                        start = Offset(size.width * xFrac, 0f),
                        end = Offset(size.width * (xFrac + 0.05f), size.height),
                        strokeWidth = 5f,
                    )
                }

                // Major arterial corridors with dual casing (Sudirman / Antasari)
                drawLine(
                    color = roadCasing,
                    start = Offset(size.width * 0.12f, size.height),
                    end = Offset(size.width * 0.86f, 0f),
                    strokeWidth = 24f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = arterialRoad,
                    start = Offset(size.width * 0.12f, size.height),
                    end = Offset(size.width * 0.86f, 0f),
                    strokeWidth = 17f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = roadCasing,
                    start = Offset(0f, size.height * 0.42f),
                    end = Offset(size.width, size.height * 0.64f),
                    strokeWidth = 18f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = arterialRoad,
                    start = Offset(0f, size.height * 0.42f),
                    end = Offset(size.width, size.height * 0.64f),
                    strokeWidth = 12f,
                    cap = StrokeCap.Round,
                )

                val padX = size.width * 0.14f
                val padY = size.height * 0.22f
                val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                val usableH = (size.height - padY * 2f).coerceAtLeast(1f)

                val allPoints = if (plannedCorridor.isEmpty()) listOf(currentPosition) else plannedCorridor + currentPosition
                val minLat = allPoints.minOf { it.lat } - 0.004
                val maxLat = allPoints.maxOf { it.lat } + 0.004
                val minLng = allPoints.minOf { it.lng } - 0.004
                val maxLng = allPoints.maxOf { it.lng } + 0.004
                val latSpan = (maxLat - minLat).coerceAtLeast(0.01)
                val lngSpan = (maxLng - minLng).coerceAtLeast(0.01)

                fun project(pt: LatLng): Offset {
                    val x = padX + ((pt.lng - minLng) / lngSpan).toFloat() * usableW
                    val y = padY + (1f - ((pt.lat - minLat) / latSpan).toFloat()) * usableH
                    return Offset(x, y)
                }

                if (plannedCorridor.size >= 2) {
                    val projected = plannedCorridor.map(::project)
                    val routePath = Path().apply {
                        moveTo(projected.first().x, projected.first().y)
                        for (i in 1 until projected.size) {
                            val prev = projected[i - 1]
                            val curr = projected[i]
                            val midX = (prev.x + curr.x) / 2f
                            val midY = (prev.y + curr.y) / 2f
                            quadraticTo(prev.x, prev.y, midX, midY)
                        }
                        lineTo(projected.last().x, projected.last().y)
                    }
                    // Soft route drop shadow + crisp white casing + brand emerald stroke
                    drawPath(
                        path = routePath,
                        color = Color.Black.copy(alpha = 0.08f),
                        style = Stroke(width = 21f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    drawPath(
                        path = routePath,
                        color = Color.White,
                        style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    drawPath(
                        path = routePath,
                        color = NusantaraColors.PrimaryAccent,
                        style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )

                    val start = projected.first()
                    val end = projected.last()
                    drawCircle(color = Color.Black.copy(alpha = 0.12f), radius = 16f, center = Offset(start.x, start.y + 2f))
                    drawCircle(color = Color.White, radius = 14f, center = start)
                    drawCircle(color = NusantaraColors.PrimaryFilled, radius = 9f, center = start)
                    if (stopoverPoint != null) {
                        val midPt = project(stopoverPoint)
                        drawCircle(color = Color.Black.copy(alpha = 0.12f), radius = 15f, center = Offset(midPt.x, midPt.y + 2f))
                        drawCircle(color = Color.White, radius = 13f, center = midPt)
                        drawCircle(color = NusantaraColors.TertiaryBlue, radius = 8.5f, center = midPt)
                    }
                    drawCircle(color = Color.Black.copy(alpha = 0.12f), radius = 16f, center = Offset(end.x, end.y + 2f))
                    drawCircle(color = Color.White, radius = 14f, center = end)
                    drawCircle(color = NusantaraColors.AlertRedFilled, radius = 9f, center = end)
                }

                val vehicleOffset = project(currentPosition)
                if (deviationKm > 1.0 && plannedCorridor.isNotEmpty()) {
                    val nearest = plannedCorridor.minBy { pt ->
                        val dx = pt.lat - currentPosition.lat
                        val dy = pt.lng - currentPosition.lng
                        dx * dx + dy * dy
                    }
                    drawLine(
                        color = NusantaraColors.AlertRedAccent,
                        start = project(nearest),
                        end = vehicleOffset,
                        strokeWidth = 7f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                    )
                }

                // Single focal breathing GPS radar ring (Antislop R-13: 1 ambient animation per screen)
                val pulseColor = if (isSosActive || deviationKm > 1.0) NusantaraColors.AlertRedAccent else NusantaraColors.PrimaryAccent
                val pulseRadius = 18f + pulseFactor * (if (isSosActive) 34f else 24f)
                val pulseAlpha = (1f - pulseFactor) * (if (isSosActive) 0.42f else 0.28f)
                drawCircle(
                    color = pulseColor.copy(alpha = pulseAlpha),
                    radius = pulseRadius,
                    center = vehicleOffset,
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.14f),
                    radius = 19f,
                    center = Offset(vehicleOffset.x, vehicleOffset.y + 2f),
                )
                drawCircle(
                    color = Color.White,
                    radius = 17f,
                    center = vehicleOffset,
                )
                drawCircle(
                    color = if (isSosActive || deviationKm > 1.0) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled,
                    radius = 12f,
                    center = vehicleOffset,
                )
                drawCircle(color = Color.White, radius = 4.5f, center = vehicleOffset)

                // Subtle bottom scrim so floating chips remain legible
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.08f)),
                        startY = size.height * 0.72f,
                        endY = size.height,
                    ),
                )
            }
            }

            // Top-left traffic/corridor pill (shifts clear of floating Back button & status bar on full-bleed maps)
            if (topLeftPillText != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .then(if (!showCornerRadius) Modifier.statusBarsPadding() else Modifier)
                        .padding(
                            start = if (hasFloatingBackButton) 64.dp else 12.dp,
                            top = if (hasFloatingBackButton) 16.dp else 12.dp,
                        ),
                    shape = RoundedCornerShape(999.dp),
                    color = NusantaraColors.Canvas,
                    shadowElevation = 3.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(NusantaraColors.PrimaryAccent, CircleShape),
                        )
                        Text(
                            text = topLeftPillText,
                            style = MaterialTheme.typography.labelMedium,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                }
            }

            // Top-right safety status badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .then(if (!showCornerRadius) Modifier.statusBarsPadding() else Modifier)
                    .padding(top = if (hasFloatingBackButton) 16.dp else 12.dp, end = 12.dp),
                shape = RoundedCornerShape(999.dp),
                color = badgeBg,
                shadowElevation = 2.dp,
            ) {
                Text(
                    text = statusBadgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }

            // Bottom-left vehicle plate / GPS badge
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = bottomOverlayPadding),
                shape = RoundedCornerShape(999.dp),
                color = NusantaraColors.SurfaceDark,
                shadowElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (vehiclePlate != null) Icons.Filled.DirectionsCar else Icons.Filled.MyLocation,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = vehiclePlate
                            ?: "${String.format("%.4f", currentPosition.lat)}, ${String.format("%.4f", currentPosition.lng)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

/**
 * Nusantara Identity Motif: vertical green-to-red pickup/destination route timeline.
 */
@Composable
fun RouteTimelineCard(
    originLabel: String,
    destinationLabel: String,
    modifier: Modifier = Modifier,
    stopoverLabel: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    onSwapClick: (() -> Unit)? = null,
    onOriginClick: (() -> Unit)? = null,
    onStopoverClick: (() -> Unit)? = null,
    onClearStopover: (() -> Unit)? = null,
    onDestinationClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NusantaraColors.SurfaceCard,
        border = BorderStroke(1.dp, NusantaraColors.Border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .background(NusantaraColors.PrimaryAccent, CircleShape),
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(if (stopoverLabel != null) 20.dp else 24.dp)
                        .background(NusantaraColors.Border),
                )
                if (stopoverLabel != null) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .background(NusantaraColors.TertiaryBlue, CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(20.dp)
                            .background(NusantaraColors.Border),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .background(NusantaraColors.AlertRedFilled, CircleShape),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (onOriginClick != null) Modifier.clickable(onClick = onOriginClick) else Modifier),
                ) {
                    Text(
                        text = "TITIK JEMPUT",
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.TextSecondary,
                    )
                    Text(
                        text = originLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.TextPrimary,
                        maxLines = 1,
                    )
                }
                if (stopoverLabel != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (onStopoverClick != null) Modifier.clickable(onClick = onStopoverClick) else Modifier),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TITIK SINGGAH (+1 PERHENTIAN)",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.TertiaryInk,
                            )
                            Text(
                                text = stopoverLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.TextPrimary,
                                maxLines = 1,
                            )
                        }
                        if (onClearStopover != null) {
                            IconButton(
                                onClick = onClearStopover,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Hapus titik singgah",
                                    tint = NusantaraColors.TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (onDestinationClick != null) Modifier.clickable(onClick = onDestinationClick) else Modifier),
                ) {
                    Text(
                        text = "TUJUAN AKHIR",
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.TextSecondary,
                    )
                    Text(
                        text = destinationLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.TextPrimary,
                        maxLines = 1,
                    )
                }
            }
            if (onSwapClick != null) {
                IconButton(
                    onClick = onSwapClick,
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.SwapVert,
                        contentDescription = "Tukar titik jemput dan tujuan",
                        tint = NusantaraColors.PrimaryInk,
                    )
                }
            }
            if (actionLabel != null && onActionClick != null) {
                Surface(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(999.dp),
                    color = NusantaraColors.PrimaryTint,
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.PrimaryInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun DriverProfileCard(
    driver: DriverInfo,
    modifier: Modifier = Modifier,
    trailingBadge: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val cardModifier = modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        color = NusantaraColors.Canvas,
        border = BorderStroke(1.dp, NusantaraColors.Border),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(NusantaraColors.PrimaryTint, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = driver.initials,
                    style = MaterialTheme.typography.titleMedium,
                    color = NusantaraColors.PrimaryInk,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = driver.name, style = MaterialTheme.typography.titleMedium)
                    if (driver.faceVerified) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = "Mitra terverifikasi",
                            tint = NusantaraColors.PrimaryInk,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Text(
                    text = driver.vehicleModel,
                    style = MaterialTheme.typography.bodySmall,
                    color = NusantaraColors.TextSecondary,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = NusantaraColors.WarningBorder,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = String.format("%.2f", driver.rating),
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.TextPrimary,
                    )
                    if (driver.vehicleType == "EV") {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NusantaraColors.EcoTint,
                        ) {
                            Text(
                                text = "Armada EV",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.SecondaryInk,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NusantaraColors.SurfaceCard,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Text(
                        text = driver.vehiclePlate,
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                if (trailingBadge != null) {
                    Text(
                        text = if (onClick != null) "$trailingBadge • Detail" else trailingBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.PrimaryInk,
                    )
                } else if (onClick != null) {
                    Text(
                        text = "Detail Mitra >",
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.PrimaryInk,
                    )
                }
            }
        }
    }
}

@Composable
fun SheetDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(4.dp)
                .background(NusantaraColors.DragHandle, RoundedCornerShape(999.dp)),
        )
    }
}
