package com.nusantara.gojekclone.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.delay
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

private val CARTO_VOYAGER_OSM = XYTileSource(
    "CartoVoyagerOSM",
    0,
    19,
    256,
    ".png",
    arrayOf(
        "https://a.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://b.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://c.basemaps.cartocdn.com/rastertiles/voyager/",
        "https://d.basemaps.cartocdn.com/rastertiles/voyager/",
    ),
    "© OpenStreetMap • © CARTO",
)

@SuppressLint("ClickableViewAccessibility")
@Composable
fun InteractiveOsmMapLayer(
    plannedCorridor: List<LatLng>,
    currentPosition: LatLng,
    deviationKm: Double,
    isSosActive: Boolean,
    vehiclePlate: String?,
    stopoverPoint: LatLng? = null,
    onMapTap: ((LatLng) -> Unit)? = null,
    bottomOverlayPadding: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val latestOnMapTap by rememberUpdatedState(onMapTap)
    var useVoyagerStyle by remember { mutableStateOf(false) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var mapWarmReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(550L)
        mapWarmReady = true
    }

    val pickupIcon = remember { createRoutePinDrawable(context, NusantaraColors.PrimaryFilled.toArgb(), 22) }
    val stopoverIcon = remember { createRoutePinDrawable(context, NusantaraColors.TertiaryBlue.toArgb(), 22) }
    val destIcon = remember { createRoutePinDrawable(context, NusantaraColors.AlertRedFilled.toArgb(), 22) }
    val normalVehicleIcon = remember { createVehiclePinDrawable(context, isAlert = false) }
    val alertVehicleIcon = remember { createVehiclePinDrawable(context, isAlert = true) }

    DisposableEffect(lifecycleOwner, mapViewRef) {
        val map = mapViewRef
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> map?.onResume()
                Lifecycle.Event.ON_PAUSE -> map?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching {
                map?.onPause()
                map?.onDetach()
            }
        }
    }

    LaunchedEffect(plannedCorridor, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        fitCorridorOnMap(map, plannedCorridor, currentPosition, animate = true)
    }

    LaunchedEffect(useVoyagerStyle, mapViewRef) {
        val map = mapViewRef ?: return@LaunchedEffect
        runCatching {
            map.setTileSource(if (useVoyagerStyle) CARTO_VOYAGER_OSM else TileSourceFactory.MAPNIK)
            map.invalidate()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    setUseDataConnection(true)
                    setTileSource(if (useVoyagerStyle) CARTO_VOYAGER_OSM else TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    isHorizontalMapRepetitionEnabled = false
                    isVerticalMapRepetitionEnabled = false
                    minZoomLevel = 10.5
                    maxZoomLevel = 19.0
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                    controller.setZoom(13.5)
                    val initialPoint = if (plannedCorridor.size >= 2) {
                        GeoPoint(
                            plannedCorridor.map { it.lat }.average(),
                            plannedCorridor.map { it.lng }.average(),
                        )
                    } else {
                        GeoPoint(currentPosition.lat, currentPosition.lng)
                    }
                    controller.setCenter(initialPoint)
                    addOnFirstLayoutListener { _, _, _, _, _ ->
                        fitCorridorOnMap(this, plannedCorridor, currentPosition, animate = false)
                    }
                    setOnTouchListener { v, event ->
                        when (event.actionMasked) {
                            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                                v.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                        false
                    }
                    onResume()
                    mapViewRef = this
                }
            },
            update = { map ->
                runCatching {
                    map.overlays.clear()

                    if (latestOnMapTap != null) {
                        val tapOverlay = MapEventsOverlay(
                            object : MapEventsReceiver {
                                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                    if (p != null) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        latestOnMapTap?.invoke(LatLng(p.latitude, p.longitude))
                                        return true
                                    }
                                    return false
                                }

                                override fun longPressHelper(p: GeoPoint?): Boolean = false
                            },
                        )
                        map.overlays.add(tapOverlay)
                    }

                    val geoCorridor = plannedCorridor.map { GeoPoint(it.lat, it.lng) }
                    val vehicleGeo = GeoPoint(currentPosition.lat, currentPosition.lng)
                    val alertState = isSosActive || deviationKm > 1.0

                    if (geoCorridor.size >= 2) {
                        val casingLine = Polyline(map).apply {
                            infoWindow = null
                            setPoints(geoCorridor)
                            outlinePaint.color = android.graphics.Color.WHITE
                            outlinePaint.strokeWidth = 17f
                            outlinePaint.strokeCap = Paint.Cap.ROUND
                            outlinePaint.strokeJoin = Paint.Join.ROUND
                        }
                        val routeLine = Polyline(map).apply {
                            infoWindow = null
                            setPoints(geoCorridor)
                            outlinePaint.color = NusantaraColors.PrimaryAccent.toArgb()
                            outlinePaint.strokeWidth = 10f
                            outlinePaint.strokeCap = Paint.Cap.ROUND
                            outlinePaint.strokeJoin = Paint.Join.ROUND
                        }
                        map.overlays.add(casingLine)
                        map.overlays.add(routeLine)

                        val startMarker = Marker(map).apply {
                            infoWindow = null
                            position = geoCorridor.first()
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            icon = pickupIcon
                            title = "Titik Jemput"
                        }
                        val endMarker = Marker(map).apply {
                            infoWindow = null
                            position = geoCorridor.last()
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            icon = destIcon
                            title = "Tujuan Akhir"
                        }
                        map.overlays.add(startMarker)
                        if (stopoverPoint != null) {
                            val stopMarker = Marker(map).apply {
                                infoWindow = null
                                position = GeoPoint(stopoverPoint.lat, stopoverPoint.lng)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                icon = stopoverIcon
                                title = "Titik Singgah"
                            }
                            map.overlays.add(stopMarker)
                        }
                        map.overlays.add(endMarker)
                    }

                    if (deviationKm > 1.0 && plannedCorridor.isNotEmpty()) {
                        val nearest = plannedCorridor.minBy { pt ->
                            val dx = pt.lat - currentPosition.lat
                            val dy = pt.lng - currentPosition.lng
                            dx * dx + dy * dy
                        }
                        val devLine = Polyline(map).apply {
                            infoWindow = null
                            setPoints(listOf(GeoPoint(nearest.lat, nearest.lng), vehicleGeo))
                            outlinePaint.color = NusantaraColors.AlertRedAccent.toArgb()
                            outlinePaint.strokeWidth = 8f
                            outlinePaint.pathEffect = DashPathEffect(floatArrayOf(16f, 12f), 0f)
                        }
                        map.overlays.add(devLine)
                    }

                    val vehicleMarker = Marker(map).apply {
                        infoWindow = null
                        position = vehicleGeo
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = if (alertState) alertVehicleIcon else normalVehicleIcon
                        title = vehiclePlate ?: "Lokasi Mitra"
                    }
                    map.overlays.add(vehicleMarker)
                    map.invalidate()
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Brief shimmer overlay while OSM MapView inflates initial tiles
        AnimatedVisibility(
            visible = !mapWarmReady,
            exit = fadeOut(tween(300)),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shimmerEffect(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NusantaraColors.Canvas.copy(alpha = 0.92f),
                    shadowElevation = 2.dp,
                ) {
                    Text(
                        text = "Menyiapkan peta rute...",
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // Tactile Zoom + Recenter + Style Toggle Controls (right-center, clear of top/bottom badges)
        Surface(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp),
            shape = RoundedCornerShape(14.dp),
            color = NusantaraColors.Canvas.copy(alpha = 0.96f),
            shadowElevation = 5.dp,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        mapViewRef?.controller?.zoomIn()
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Perbesar peta",
                        tint = NusantaraColors.TextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                HorizontalDivider(modifier = Modifier.size(width = 24.dp, height = 1.dp), color = NusantaraColors.Border)
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        mapViewRef?.controller?.zoomOut()
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = "Perkecil peta",
                        tint = NusantaraColors.TextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                HorizontalDivider(modifier = Modifier.size(width = 24.dp, height = 1.dp), color = NusantaraColors.Border)
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        mapViewRef?.controller?.animateTo(GeoPoint(currentPosition.lat, currentPosition.lng), 14.5, 450L)
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Pusatkan ke posisi kendaraan",
                        tint = NusantaraColors.PrimaryInk,
                        modifier = Modifier.size(18.dp),
                    )
                }
                HorizontalDivider(modifier = Modifier.size(width = 24.dp, height = 1.dp), color = NusantaraColors.Border)
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        useVoyagerStyle = !useVoyagerStyle
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Layers,
                        contentDescription = "Ganti gaya peta OSM atau Voyager",
                        tint = if (useVoyagerStyle) NusantaraColors.SecondaryInk else NusantaraColors.TextSecondary,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }

        // Compact OpenStreetMap Attribution Pill (ODbL compliance)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomOverlayPadding)
                .background(NusantaraColors.Canvas.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text(
                text = if (useVoyagerStyle) "© OSM • CARTO" else "© OpenStreetMap",
                style = MaterialTheme.typography.labelSmall,
                color = NusantaraColors.TextSecondary,
            )
        }
    }
}

private fun fitCorridorOnMap(
    map: MapView,
    plannedCorridor: List<LatLng>,
    fallbackPosition: LatLng,
    animate: Boolean,
) {
    runCatching {
        if (!map.isAttachedToWindow) return
        val geoPoints = plannedCorridor.map { GeoPoint(it.lat, it.lng) }
        val minLat = geoPoints.minOfOrNull { it.latitude } ?: fallbackPosition.lat
        val maxLat = geoPoints.maxOfOrNull { it.latitude } ?: fallbackPosition.lat
        val minLng = geoPoints.minOfOrNull { it.longitude } ?: fallbackPosition.lng
        val maxLng = geoPoints.maxOfOrNull { it.longitude } ?: fallbackPosition.lng
        val latSpan = (maxLat - minLat).coerceAtLeast(0.008)
        val lngSpan = (maxLng - minLng).coerceAtLeast(0.008)

        if (map.width > 96 && map.height > 96 && geoPoints.size >= 2) {
            val padLat = latSpan * 0.25
            val padLng = lngSpan * 0.25
            val north = (maxLat + padLat).coerceIn(-85.0, 85.0)
            val south = (minLat - padLat).coerceIn(-85.0, 85.0)
            val east = (maxLng + padLng).coerceIn(-180.0, 180.0)
            val west = (minLng - padLng).coerceIn(-180.0, 180.0)
            val box = BoundingBox(north, east, south, west)
            map.zoomToBoundingBox(box, animate, 24)
        } else {
            val center = GeoPoint((minLat + maxLat) / 2.0, (minLng + maxLng) / 2.0)
            if (animate) {
                map.controller.animateTo(center, 14.0, 350L)
            } else {
                map.controller.setZoom(14.0)
                map.controller.setCenter(center)
            }
        }
    }
}

private fun createRoutePinDrawable(context: Context, fillColor: Int, sizeDp: Int): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val px = (sizeDp * density).toInt().coerceAtLeast(24)
    val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = px / 2f
    val cy = px / 2f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    paint.color = android.graphics.Color.argb(46, 0, 0, 0)
    canvas.drawCircle(cx, cy + density, cx * 0.86f, paint)

    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(cx, cy, cx * 0.82f, paint)

    paint.color = fillColor
    canvas.drawCircle(cx, cy, cx * 0.52f, paint)

    return BitmapDrawable(context.resources, bmp)
}

private fun createVehiclePinDrawable(context: Context, isAlert: Boolean): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val px = (38 * density).toInt().coerceAtLeast(48)
    val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = px / 2f
    val cy = px / 2f
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val coreColor = if (isAlert) NusantaraColors.AlertRedFilled.toArgb() else NusantaraColors.PrimaryFilled.toArgb()
    val haloColor = if (isAlert) {
        android.graphics.Color.argb(72, 238, 39, 55)
    } else {
        android.graphics.Color.argb(62, 0, 170, 19)
    }

    paint.color = haloColor
    canvas.drawCircle(cx, cy, cx * 0.94f, paint)

    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(cx, cy, cx * 0.56f, paint)

    paint.color = coreColor
    canvas.drawCircle(cx, cy, cx * 0.40f, paint)

    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(cx, cy, cx * 0.15f, paint)

    return BitmapDrawable(context.resources, bmp)
}
