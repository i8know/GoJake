package com.nusantara.gojekclone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
    height: Dp = 240.dp,
    vehiclePlate: String? = null,
    topLeftPillText: String? = null,
    showCornerRadius: Boolean = true,
) {
    val statusBadgeText = when {
        isSosActive -> "SOS AKTIF"
        deviationKm > 1.0 -> "DEVIASI ${String.format("%.1f", deviationKm)} KM"
        else -> "RUTE AMAN"
    }
    val badgeBg = if (isSosActive || deviationKm > 1.0) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled
    val mapBg = Color(0xFFEEF4F1)
    val parkColor = Color(0xFFD7ECDF)
    val arterialRoad = Color(0xFFFFFFFF)
    val secondaryRoad = Color(0xFFE0E8E4)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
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
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Stylized South Jakarta urban blocks & green spaces (Senayan / SCBD / Kemang parks)
                drawRoundRect(
                    color = parkColor,
                    topLeft = Offset(size.width * 0.08f, size.height * 0.14f),
                    size = Size(size.width * 0.24f, size.height * 0.22f),
                    cornerRadius = CornerRadius(24f, 24f),
                )
                drawRoundRect(
                    color = parkColor,
                    topLeft = Offset(size.width * 0.68f, size.height * 0.56f),
                    size = Size(size.width * 0.26f, size.height * 0.28f),
                    cornerRadius = CornerRadius(24f, 24f),
                )

                // Secondary street fabric
                listOf(0.25f, 0.52f, 0.78f).forEach { yFrac ->
                    drawLine(
                        color = secondaryRoad,
                        start = Offset(0f, size.height * yFrac),
                        end = Offset(size.width, size.height * (yFrac - 0.06f)),
                        strokeWidth = 6f,
                    )
                }
                listOf(0.22f, 0.56f, 0.82f).forEach { xFrac ->
                    drawLine(
                        color = secondaryRoad,
                        start = Offset(size.width * xFrac, 0f),
                        end = Offset(size.width * (xFrac + 0.05f), size.height),
                        strokeWidth = 6f,
                    )
                }

                // Major arterial corridors (Sudirman / Antasari)
                drawLine(
                    color = arterialRoad,
                    start = Offset(size.width * 0.12f, size.height),
                    end = Offset(size.width * 0.86f, 0f),
                    strokeWidth = 18f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = arterialRoad,
                    start = Offset(0f, size.height * 0.42f),
                    end = Offset(size.width, size.height * 0.64f),
                    strokeWidth = 14f,
                    cap = StrokeCap.Round,
                )

                val padX = size.width * 0.14f
                val padY = size.height * 0.20f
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
                    val routePath = Path()
                    plannedCorridor.forEachIndexed { idx, pt ->
                        val offset = project(pt)
                        if (idx == 0) routePath.moveTo(offset.x, offset.y) else routePath.lineTo(offset.x, offset.y)
                    }
                    // White outer casing for outdoor map legibility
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

                    val start = project(plannedCorridor.first())
                    val end = project(plannedCorridor.last())
                    drawCircle(color = Color.White, radius = 14f, center = start)
                    drawCircle(color = NusantaraColors.PrimaryFilled, radius = 9f, center = start)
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

                // Single focus halo when SOS or route deviation is active (Antislop R-13)
                if (isSosActive || deviationKm > 1.0) {
                    drawCircle(
                        color = NusantaraColors.AlertRedAccent.copy(alpha = 0.28f),
                        radius = 34f,
                        center = vehicleOffset,
                    )
                } else {
                    drawCircle(
                        color = NusantaraColors.PrimaryAccent.copy(alpha = 0.18f),
                        radius = 26f,
                        center = vehicleOffset,
                    )
                }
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
            }

            // Top-left traffic/corridor pill
            if (topLeftPillText != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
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
                    .padding(12.dp),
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
                    .padding(12.dp),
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
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    onSwapClick: (() -> Unit)? = null,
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
                        .height(24.dp)
                        .background(NusantaraColors.Border),
                )
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .background(NusantaraColors.AlertRedFilled, CircleShape),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Column {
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
                Column {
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
                        tint = NusantaraColors.PrimaryFilled,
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
                        color = NusantaraColors.PrimaryFilled,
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
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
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
                    color = NusantaraColors.PrimaryFilled,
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
                            tint = NusantaraColors.PrimaryFilled,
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
                                color = NusantaraColors.SecondaryTeal,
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
                        text = trailingBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.PrimaryFilled,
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
