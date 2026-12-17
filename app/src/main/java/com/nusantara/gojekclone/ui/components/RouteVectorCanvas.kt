package com.nusantara.gojekclone.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun RouteVectorCanvas(
    plannedCorridor: List<LatLng>,
    currentPosition: LatLng,
    deviationKm: Double,
    isSosActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val statusBadgeText = when {
        isSosActive -> "SOS AKTIF"
        deviationKm > 1.0 -> "DEVIASI ${String.format("%.2f", deviationKm)} KM"
        else -> "KORIDOR AMAN"
    }
    val badgeBg = if (isSosActive || deviationKm > 1.0) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .semantics {
                contentDescription = "Peta koridor rute perjalanan, status $statusBadgeText"
            },
        shape = RoundedCornerShape(16.dp),
        color = NusantaraColors.SurfaceCard,
        border = BorderStroke(
            width = if (isSosActive) 2.dp else 1.dp,
            color = if (isSosActive) NusantaraColors.AlertRedAccent else NusantaraColors.Border,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
            ) {
                val allPoints = if (plannedCorridor.isEmpty()) listOf(currentPosition) else plannedCorridor + currentPosition
                val minLat = allPoints.minOf { it.lat } - 0.005
                val maxLat = allPoints.maxOf { it.lat } + 0.005
                val minLng = allPoints.minOf { it.lng } - 0.005
                val maxLng = allPoints.maxOf { it.lng } + 0.005
                val latSpan = (maxLat - minLat).coerceAtLeast(0.01)
                val lngSpan = (maxLng - minLng).coerceAtLeast(0.01)

                fun project(pt: LatLng): Offset {
                    val x = ((pt.lng - minLng) / lngSpan).toFloat() * size.width
                    val y = (1f - ((pt.lat - minLat) / latSpan).toFloat()) * size.height
                    return Offset(x, y)
                }

                if (plannedCorridor.size >= 2) {
                    val routePath = Path()
                    plannedCorridor.forEachIndexed { idx, pt ->
                        val offset = project(pt)
                        if (idx == 0) routePath.moveTo(offset.x, offset.y) else routePath.lineTo(offset.x, offset.y)
                    }
                    drawPath(
                        path = routePath,
                        color = NusantaraColors.PrimaryAccent,
                        style = Stroke(
                            width = 9f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    val start = project(plannedCorridor.first())
                    val end = project(plannedCorridor.last())
                    drawCircle(color = NusantaraColors.PrimaryFilled, radius = 11f, center = start)
                    drawCircle(color = Color.White, radius = 5f, center = start)
                    drawCircle(color = NusantaraColors.AlertRedFilled, radius = 11f, center = end)
                    drawCircle(color = Color.White, radius = 5f, center = end)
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
                        strokeWidth = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                    )
                }

                // Single focus halo only when SOS or route deviation is active (R-13)
                if (isSosActive || deviationKm > 1.0) {
                    drawCircle(
                        color = NusantaraColors.AlertRedAccent.copy(alpha = 0.28f),
                        radius = 30f,
                        center = vehicleOffset,
                    )
                }
                drawCircle(
                    color = if (isSosActive || deviationKm > 1.0) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled,
                    radius = 15f,
                    center = vehicleOffset,
                )
                drawCircle(
                    color = Color.White,
                    radius = 6f,
                    center = vehicleOffset,
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                shape = RoundedCornerShape(8.dp),
                color = badgeBg,
            ) {
                Text(
                    text = statusBadgeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                shape = RoundedCornerShape(8.dp),
                color = NusantaraColors.Canvas,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Text(
                    text = "GPS ${String.format("%.4f", currentPosition.lat)}, ${String.format("%.4f", currentPosition.lng)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NusantaraColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
