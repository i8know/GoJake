package com.nusantara.gojekclone.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.SafetyAlertRecord
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.model.SafetyTriggerType
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.RouteDeviationDialog
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ActiveTripScreen(
    repository: GoJakeRepository,
    activeTrip: TripRecord?,
    activeAlert: SafetyAlertRecord?,
    onBack: () -> Unit,
    onOpenGuardianPreview: (String) -> Unit,
    onTripCompleted: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var locationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var gpsNotice by remember { mutableStateOf<String?>(null) }

    var pendingAnomalyTrigger by remember { mutableStateOf<SafetyTriggerType?>(null) }
    var anomalyCountdown by remember { mutableIntStateOf(0) }

    var sosInProgress by remember { mutableStateOf(false) }
    var audioRemainingSec by remember { mutableIntStateOf(0) }
    val stopAudioEarly = remember { AtomicBoolean(false) }
    var pendingSosTriggerAfterPerm by remember { mutableStateOf<SafetyTriggerType?>(null) }

    fun launchSos(triggerType: SafetyTriggerType, allowMicCapture: Boolean) {
        if (sosInProgress) return
        pendingAnomalyTrigger = null
        stopAudioEarly.set(false)
        scope.launch {
            sosInProgress = true
            repository.triggerGoSafeSos(
                triggerType = triggerType,
                captureAudio = allowMicCapture,
                shouldStopEarly = { stopAudioEarly.get() },
                onAudioCountdown = { rem -> audioRemainingSec = rem },
            )
            audioRemainingSec = 0
            sosInProgress = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        locationGranted = granted
        gpsNotice = if (granted) {
            "GPS perangkat aktif untuk memantau koridor rute GoSafe."
        } else {
            "Izin lokasi ditolak. Kamu tetap bisa memantau atau menguji deteksi deviasi secara manual."
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val trigger = pendingSosTriggerAfterPerm ?: SafetyTriggerType.SOS
        pendingSosTriggerAfterPerm = null
        launchSos(trigger, allowMicCapture = granted)
    }

    fun requestAndTriggerSos(triggerType: SafetyTriggerType) {
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            launchSos(triggerType, allowMicCapture = true)
        } else {
            pendingSosTriggerAfterPerm = triggerType
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(locationGranted, activeTrip?.tripId) {
        if (!locationGranted || activeTrip == null) return@LaunchedEffect
        repository.locationTracker.observeLocationUpdates().collect { reading ->
            val dev = SafetyAndOfflineRules.computeRouteDeviationKm(
                reading.coords,
                SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR,
            )
            repository.updateTripTelemetry(reading.coords, reading.speedKmh, dev)
            val verdict = SafetyAndOfflineRules.evaluateSafetyAnomaly(dev, 0.0)
            if (verdict.anomalyDetected && activeAlert?.status != SafetyAlertStatus.OPEN && pendingAnomalyTrigger == null) {
                pendingAnomalyTrigger = verdict.triggerType
                anomalyCountdown = verdict.countdownSeconds
            }
        }
    }

    LaunchedEffect(pendingAnomalyTrigger) {
        val trigger = pendingAnomalyTrigger ?: return@LaunchedEffect
        while (anomalyCountdown > 0 && pendingAnomalyTrigger == trigger) {
            delay(1_000L)
            anomalyCountdown -= 1
        }
        if (pendingAnomalyTrigger == trigger && anomalyCountdown <= 0) {
            val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            launchSos(trigger, allowMicCapture = hasMic)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali ke Beranda",
                    tint = NusantaraColors.TextPrimary,
                )
            }
            Text(text = "Perjalanan Aktif & GoSafe", style = MaterialTheme.typography.headlineSmall)
        }

        if (activeTrip == null) {
            Column(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    title = "Tidak Ada Perjalanan Aktif",
                    description = "Pesan GoRide atau GoCar dari Beranda terlebih dahulu untuk memantau rute dan mengaktifkan GoSafe.",
                    actionLabel = "Kembali ke Beranda",
                    onAction = onBack,
                )
            }
            return
        }

        val sosOpen = activeAlert?.status == SafetyAlertStatus.OPEN

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RouteVectorCanvas(
                plannedCorridor = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR,
                currentPosition = activeTrip.currentLocation,
                deviationKm = activeTrip.deviationKm,
                isSosActive = sosOpen,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.SurfaceCard,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = activeTrip.driver.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${activeTrip.driver.vehicleModel} | ${activeTrip.driver.vehiclePlate}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NusantaraColors.PrimaryTint,
                        ) {
                            Text(
                                text = "ETA ${activeTrip.etaMinutes} mnt",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.PrimaryFilled,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Rute: ${activeTrip.originLabel} ke ${activeTrip.destinationLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NusantaraColors.TextPrimary,
                    )
                    Text(
                        text = "Kecepatan ${activeTrip.speedKmh} km/j | Deviasi ${String.format("%.2f", activeTrip.deviationKm)} km",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            if (sosInProgress) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.AlertRedContainer,
                    border = BorderStroke(1.5.dp, NusantaraColors.AlertRedAccent),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (audioRemainingSec > 0) {
                                "Merekam Bukti Audio Kabin ($audioRemainingSec detik tersisa)"
                            } else {
                                "Mengenkripsi AES-256-GCM & Mengirim Tiket Satgas..."
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.OnAlertRedContainer,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "File audio mentah akan langsung dihapus setelah dienkripsi (retensi 30 hari UU PDP).",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.OnAlertRedContainer,
                        )
                        if (audioRemainingSec > 0) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { stopAudioEarly.set(true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NusantaraColors.AlertRedFilled,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text(text = "Hentikan & Enkripsi Sekarang", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            if (activeAlert != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (sosOpen) NusantaraColors.AlertRedContainer else NusantaraColors.PrimaryTint,
                    border = BorderStroke(
                        width = if (sosOpen) 1.5.dp else 1.dp,
                        color = if (sosOpen) NusantaraColors.AlertRedAccent else NusantaraColors.PrimaryAccent,
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (sosOpen) {
                                "GoSafe SOS Aktif (${activeAlert.satgasTicketId})"
                            } else {
                                "Laporan GoSafe Selesai (${activeAlert.satgasTicketId})"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (sosOpen) NusantaraColors.OnAlertRedContainer else NusantaraColors.PrimaryFilled,
                        )
                        Text(
                            text = "Pemicu: ${activeAlert.triggerType.name} | SHA-256: ${activeAlert.encryptedAudioHash.take(16)}...",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.TextPrimary,
                        )
                        Text(
                            text = "Retensi UU PDP hingga: ${activeAlert.audioRetentionUntilIso.take(10)}",
                            style = MaterialTheme.typography.bodySmall,
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { NativeIntents.dialSatgasEmergency(context) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NusantaraColors.AlertRedFilled,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = "Telepon Satgas 1193")
                                Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                                Text(text = "Telepon 1193", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = {
                                    NativeIntents.shareLiveGuardianLink(
                                        context = context,
                                        shareToken = activeAlert.shareToken,
                                        driverName = activeTrip.driver.name,
                                        vehiclePlate = activeTrip.driver.vehiclePlate,
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
                            ) {
                                Icon(
                                    Icons.Filled.Share,
                                    contentDescription = "Bagikan tautan Live Guardian",
                                    tint = NusantaraColors.PrimaryFilled,
                                )
                                Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                                Text(
                                    text = "Bagikan Link",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.PrimaryFilled,
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onOpenGuardianPreview(activeAlert.shareToken) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, NusantaraColors.Border),
                        ) {
                            Text(
                                text = "Buka Tampilan Live Guardian (${activeAlert.shareToken})",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.TextPrimary,
                            )
                        }

                        if (sosOpen) {
                            OutlinedButton(
                                onClick = { scope.launch { repository.resolveActiveAlert() } },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
                            ) {
                                Text(
                                    text = "Tandai Kondisi Aman (Tutup SOS)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.PrimaryFilled,
                                )
                            }
                        }
                    }
                }
            }

            // GPS Permission + FR-13 anomaly test controls
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.SurfaceCard,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Telemetri GPS & Uji Anomali FR-13", style = MaterialTheme.typography.titleMedium)
                    if (gpsNotice != null) {
                        Text(text = gpsNotice.orEmpty(), style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (!locationGranted) {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                } else {
                                    gpsNotice = "GPS perangkat sudah aktif."
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Icon(
                                Icons.Filled.MyLocation,
                                contentDescription = "Aktifkan GPS perangkat",
                                tint = NusantaraColors.PrimaryFilled,
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                            Text(
                                text = if (locationGranted) "GPS Aktif" else "Izin GPS",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.PrimaryFilled,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val deviatedCoord = LatLng(-6.2441, 106.8200)
                                val devKm = SafetyAndOfflineRules.computeRouteDeviationKm(
                                    deviatedCoord,
                                    SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR,
                                )
                                scope.launch {
                                    repository.updateTripTelemetry(deviatedCoord, speedKmh = 44, deviationKm = devKm)
                                    val verdict = SafetyAndOfflineRules.evaluateSafetyAnomaly(devKm, 0.0)
                                    if (verdict.anomalyDetected) {
                                        pendingAnomalyTrigger = verdict.triggerType
                                        anomalyCountdown = verdict.countdownSeconds
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "Uji Deviasi > 1 km",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.AlertRedFilled,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val verdict = SafetyAndOfflineRules.evaluateSafetyAnomaly(
                                deviationKm = activeTrip.deviationKm,
                                unplannedStopMinutes = 6.0,
                            )
                            if (verdict.anomalyDetected) {
                                pendingAnomalyTrigger = verdict.triggerType
                                anomalyCountdown = verdict.countdownSeconds
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "Uji Berhenti Tanpa Rencana (> 5 mnt)",
                            style = MaterialTheme.typography.labelMedium,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                }
            }
        }

        // Bottom thumb-reach action tray
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    enabled = !sosInProgress,
                    onClick = { requestAndTriggerSos(SafetyTriggerType.SOS) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.AlertRedFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(Icons.Filled.Security, contentDescription = "Aktifkan GoSafe SOS")
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(text = "GoSafe SOS", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            repository.completeActiveTrip()
                            onTripCompleted()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
                ) {
                    Text(
                        text = "Selesaikan Trip",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.PrimaryFilled,
                    )
                }
            }
        }
    }

    val anomaly = pendingAnomalyTrigger
    if (anomaly != null && activeTrip != null) {
        RouteDeviationDialog(
            isStopAnomaly = anomaly == SafetyTriggerType.STOP,
            deviationKm = activeTrip.deviationKm,
            remainingSeconds = anomalyCountdown,
            onConfirmSafe = { pendingAnomalyTrigger = null },
            onTriggerSos = { requestAndTriggerSos(anomaly) },
        )
    }
}
