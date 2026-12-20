package com.nusantara.gojekclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.GuardianSnapshot
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.DriverProfileCard
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.LoadingStateCard
import com.nusantara.gojekclone.ui.components.RouteTimelineCard
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun LiveGuardianScreen(
    repository: GoJakeRepository,
    shareToken: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val signalState by repository.signalState.collectAsState()
    val spec = rememberResponsiveSpec()
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snapshot by remember { mutableStateOf<GuardianSnapshot?>(null) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(shareToken, reloadNonce) {
        loading = true
        errorMessage = null
        val loaded = runCatching { repository.loadGuardianSnapshot(shareToken) }
        loading = false
        if (loaded.isFailure) {
            errorMessage = loaded.exceptionOrNull()?.message ?: "Gagal memuat pemantauan Live Guardian."
        } else {
            snapshot = loaded.getOrNull()
        }
    }

    LaunchedEffect(shareToken, snapshot?.alertId) {
        if (snapshot == null) return@LaunchedEffect
        repository.observeGuardianLive(shareToken).collect { broadcast ->
            val current = snapshot ?: return@collect
            val nextStatus = runCatching { SafetyAlertStatus.valueOf(broadcast.status) }
                .getOrDefault(current.alertStatus)
            snapshot = current.copy(
                liveLocation = LatLng(broadcast.lat, broadcast.lng),
                deviationKm = broadcast.deviationKm,
                alertStatus = nextStatus,
                routeStatus = if (nextStatus == SafetyAlertStatus.OPEN) "SOS_ACTIVE" else "NORMAL_SAFE",
                satgasTicketId = broadcast.satgasTicketId,
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AppTopBar(title = "Live Guardian", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when {
                loading -> Column(modifier = Modifier.padding(16.dp)) {
                    LoadingStateCard(message = "Memuat lokasi dan status perjalanan langsung...")
                }
                errorMessage != null -> Column(modifier = Modifier.padding(16.dp)) {
                    ErrorStateCard(
                        title = "Gagal Memuat Live Guardian",
                        message = errorMessage.orEmpty(),
                        retryLabel = "Coba Muat Ulang",
                        onRetry = { reloadNonce++ },
                    )
                }
                snapshot == null -> Column(modifier = Modifier.padding(16.dp)) {
                    EmptyStateCard(
                        title = "Tautan Pemantauan Tidak Ditemukan",
                        description = "Tautan ini belum memiliki laporan darurat aktif atau masa retensi 30 harinya sudah berakhir.",
                        actionLabel = "Muat Ulang",
                        onAction = { reloadNonce++ },
                    )
                }
                else -> {
                    val data = snapshot!!
                    val isOpen = data.alertStatus == SafetyAlertStatus.OPEN

                    // Full-width Emergency Status Header Banner (SCR-05)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isOpen) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (isOpen) "SIAGA DARURAT AKTIF" else "KONDISI AMAN TERKONFIRMASI",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Text(
                            text = if (isOpen) {
                                "GoSafe SOS Diaktifkan oleh Penumpang"
                            } else {
                                "Laporan GoSafe Telah Ditutup Aman"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = NusantaraColors.SurfaceDark,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = NusantaraColors.PrimaryAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "TIKET ${data.satgasTicketId}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.78f),
                                        )
                                        Text(
                                            text = if (isOpen) "Respons Satgas: Terhubung" else "Status: Siaga 24/7",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = NusantaraColors.PrimaryFilled,
                                ) {
                                    Text(
                                        text = "Live",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = spec.maxContentWidthDp.dp)
                            .padding(horizontal = spec.horizontalPaddingDp.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RouteVectorCanvas(
                            plannedCorridor = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR,
                            currentPosition = data.liveLocation,
                            deviationKm = data.deviationKm,
                            isSosActive = isOpen,
                            height = 240.dp,
                            vehiclePlate = data.vehiclePlate,
                            topLeftPillText = "GPS Akurasi Tinggi",
                            useLiteCanvas = signalState.recommendLiteMode || !signalState.isConnected,
                        )

                        RouteTimelineCard(
                            originLabel = data.originLabel,
                            destinationLabel = data.destinationLabel,
                        )

                        // 2-Column Telemetry Status Cards (SCR-05)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = NusantaraColors.EcoTint,
                                border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = Icons.Filled.GraphicEq,
                                        contentDescription = null,
                                        tint = NusantaraColors.SecondaryInk,
                                    )
                                    Text(
                                        text = "Audio Kabin AES-256",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NusantaraColors.SecondaryInk,
                                    )
                                    Text(
                                        text = "Terenkripsi aman • retensi s/d ${data.audioRetentionUntilIso.take(10)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NusantaraColors.TextPrimary,
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = NusantaraColors.Canvas,
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = null,
                                        tint = if (data.deviationKm > 1.0) NusantaraColors.AlertInk else NusantaraColors.PrimaryInk,
                                    )
                                    Text(
                                        text = "Deviasi ${String.format("%.2f", data.deviationKm)} km",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NusantaraColors.TextPrimary,
                                    )
                                    Text(
                                        text = "Pemantauan langsung (mode baca saja)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NusantaraColors.TextSecondary,
                                    )
                                }
                            }
                        }

                        DriverProfileCard(
                            driver = DriverInfo(
                                driverId = data.tripId,
                                name = data.driverName,
                                initials = data.driverName.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase().ifEmpty { "MT" },
                                rating = 4.95,
                                vehicleModel = data.vehicleModel,
                                vehiclePlate = data.vehiclePlate,
                                serviceTier = "Mitra Terverifikasi",
                            ),
                        )

                        Text(text = "Tindakan Respons Cepat", style = MaterialTheme.typography.titleMedium)

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                NativeIntents.dialSatgasEmergency(context)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NusantaraColors.AlertRedFilled,
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(text = "Hubungi Hotline Satgas GoSafe (1193)", style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                NativeIntents.dialPoliceEmergency(context)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NusantaraColors.SurfaceDark,
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(Icons.Filled.LocalPolice, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(text = "Hubungi Kepolisian Darurat (110)", style = MaterialTheme.typography.labelLarge)
                        }

                        Spacer(modifier = Modifier.padding(bottom = 12.dp))
                    }
                    }
                }
            }
        }
    }
}
