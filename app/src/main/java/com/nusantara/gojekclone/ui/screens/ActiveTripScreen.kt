package com.nusantara.gojekclone.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.SafetyAlertRecord
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.model.SafetyTriggerType
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.model.TripSafetyExtras
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.domain.rules.SafetyPinAndTipRules
import com.nusantara.gojekclone.domain.rules.TripControlAndMissionRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.DriverDetailBottomSheet
import com.nusantara.gojekclone.ui.components.DriverProfileCard
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.PlacePickerSheet
import com.nusantara.gojekclone.ui.components.RouteDeviationDialog
import com.nusantara.gojekclone.ui.components.RouteTimelineCard
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.components.SheetDragHandle
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ActiveTripScreen(
    repository: GoJakeRepository,
    activeTrip: TripRecord?,
    activeAlert: SafetyAlertRecord?,
    tripExtras: TripSafetyExtras? = null,
    favoriteDriverIds: Set<String> = emptySet(),
    nightSafetyMode: Boolean = false,
    emergencyContactCount: Int,
    unreadChatCount: Int = 0,
    onBack: () -> Unit,
    onOpenDriverChat: () -> Unit,
    onOpenGuardianPreview: (String) -> Unit,
    onTripCompleted: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val signalState by repository.signalState.collectAsState()
    val spec = rememberResponsiveSpec()
    val hPad = spec.horizontalPaddingDp.dp
    val mapHeroHeight = spec.activeTripMapHeightDp.dp
    val sheetOverlapTop = (spec.activeTripMapHeightDp - 30).coerceAtLeast(144).dp

    var locationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var showTestTools by remember { mutableStateOf(false) }
    var showEditDestination by remember { mutableStateOf(false) }
    var showCancelSheet by remember { mutableStateOf(false) }
    var showDriverDetail by remember { mutableStateOf(false) }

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
        scope.launch {
            snackbarHostState.showSnackbar(
                if (granted) "GPS perangkat aktif untuk pemantauan koridor GoSafe." else "Izin GPS ditolak. Perjalanan tetap berjalan normal.",
            )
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

    val activeStopoverCoords = remember(tripExtras?.stopoverLabel) {
        tripExtras?.stopoverLabel?.takeIf { it.isNotBlank() }?.let { label ->
            JakartaPlaces.resolveOrDefault(label, JakartaPlaces.DEFAULT_DESTINATION).coords
        }
    }
    val activeCorridor = remember(activeTrip?.originLabel, activeTrip?.destinationLabel, activeStopoverCoords) {
        if (activeTrip == null) {
            SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR
        } else {
            val orig = JakartaPlaces.resolveOrDefault(activeTrip.originLabel, JakartaPlaces.DEFAULT_ORIGIN)
            val dest = JakartaPlaces.resolveOrDefault(activeTrip.destinationLabel, JakartaPlaces.DEFAULT_DESTINATION)
            JakartaPlaces.buildMultiStopCorridor(orig.coords, activeStopoverCoords, dest.coords)
        }
    }

    var liveSimRunning by remember(activeTrip?.tripId) { mutableStateOf(true) }
    var simProgress by remember(activeTrip?.tripId) {
        val total = (activeTrip?.distanceKm ?: 7.4).coerceAtLeast(0.5)
        val rem = (activeTrip?.remainingKm ?: total).coerceIn(0.0, total)
        mutableFloatStateOf(((total - rem) / total).toFloat().coerceIn(0f, 1f))
    }

    LaunchedEffect(locationGranted, activeTrip?.tripId) {
        if (!locationGranted || activeTrip == null) return@LaunchedEffect
        repository.locationTracker.observeLocationUpdates().collect { reading ->
            val dev = SafetyAndOfflineRules.computeRouteDeviationKm(
                reading.coords,
                activeCorridor,
            )
            repository.updateTripTelemetry(reading.coords, reading.speedKmh, dev)
            val verdict = SafetyAndOfflineRules.evaluateSafetyAnomaly(dev, 0.0)
            if (verdict.anomalyDetected && activeAlert?.status != SafetyAlertStatus.OPEN && pendingAnomalyTrigger == null) {
                pendingAnomalyTrigger = verdict.triggerType
                anomalyCountdown = verdict.countdownSeconds
            }
        }
    }

    val isPinVerified = tripExtras?.pinVerified == true
    val waitingAtPickup = !isPinVerified && simProgress >= 0.12f

    LaunchedEffect(activeTrip?.tripId, liveSimRunning, isPinVerified, activeAlert?.status, pendingAnomalyTrigger) {
        val trip = activeTrip ?: return@LaunchedEffect
        if (!liveSimRunning || activeAlert?.status == SafetyAlertStatus.OPEN || pendingAnomalyTrigger != null) {
            return@LaunchedEffect
        }
        while (liveSimRunning && simProgress < 1f) {
            if (!isPinVerified && simProgress >= 0.12f) {
                break
            }
            delay(1_400L)
            val nextProgress = if (!isPinVerified) {
                (simProgress + 0.06f).coerceAtMost(0.12f)
            } else {
                (simProgress + 0.06f).coerceAtMost(1f)
            }
            simProgress = nextProgress
            val nextCoord = JakartaPlaces.interpolateAlongCorridor(activeCorridor, nextProgress)
            val telemetry = JakartaPlaces.computeLiveTripTelemetry(
                totalDistanceKm = trip.distanceKm,
                serviceType = trip.serviceType,
                progress = nextProgress,
            )
            repository.updateTripTelemetry(
                coords = nextCoord,
                speedKmh = if (!isPinVerified && nextProgress >= 0.12f) 0 else telemetry.speedKmh,
                deviationKm = 0.0,
                etaMinutes = telemetry.etaMinutes,
                remainingKm = telemetry.remainingKm,
            )
            if (!isPinVerified && nextProgress >= 0.12f) {
                snackbarHostState.showSnackbar("Mitra sudah tiba di titik jemput! Cocokkan PIN 4-digit untuk mulai jalan.")
                break
            }
            if (telemetry.arrived) {
                liveSimRunning = false
                snackbarHostState.showSnackbar("Mitra telah tiba di tujuan! Ketuk Selesaikan Trip untuk melihat struk.")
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

    if (activeTrip == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NusantaraColors.Canvas)
                .statusBarsPadding(),
        ) {
            AppTopBar(title = "Perjalanan Aktif", onBack = onBack)
            Column(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    title = "Tidak Ada Perjalanan Aktif",
                    description = "Pesan GoRide, GoCar, atau GoBareng dari Beranda untuk mulai melacak perjalanan.",
                    actionLabel = "Kembali ke Beranda",
                    onAction = onBack,
                )
            }
        }
        return
    }

    val sosOpen = activeAlert?.status == SafetyAlertStatus.OPEN
    val animatedProgress by animateFloatAsState(
        targetValue = simProgress.coerceIn(0.06f, 1f),
        animationSpec = tween(550),
        label = "liveTripProgress",
    )
    val livePhase = JakartaPlaces.computeLiveTripTelemetry(
        totalDistanceKm = activeTrip.distanceKm,
        serviceType = activeTrip.serviceType,
        progress = simProgress,
    )

    val tripMapBlock: @Composable (Boolean) -> Unit = { fillHeight ->
        Box(modifier = if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth()) {
            RouteVectorCanvas(
                plannedCorridor = activeCorridor,
                currentPosition = activeTrip.currentLocation,
                deviationKm = activeTrip.deviationKm,
                isSosActive = sosOpen,
                height = if (fillHeight) null else mapHeroHeight,
                vehiclePlate = activeTrip.driver.vehiclePlate,
                topLeftPillText = "${activeTrip.speedKmh} km/j • ${String.format("%.1f", activeTrip.remainingKm)} km",
                showCornerRadius = false,
                bottomOverlayPadding = if (fillHeight) 14.dp else 38.dp,
                useLiteCanvas = signalState.recommendLiteMode || !signalState.isConnected,
                hasFloatingBackButton = true,
                stopoverPoint = activeStopoverCoords,
            )

            Surface(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(12.dp)
                    .size(44.dp),
                shape = CircleShape,
                color = NusantaraColors.Canvas,
                shadowElevation = 4.dp,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali ke Beranda",
                        tint = NusantaraColors.TextPrimary,
                    )
                }
            }

            // Floating Live Guardian quick pill positioned clear of sheet overlap
            Surface(
                onClick = {
                    NativeIntents.shareLiveGuardianLink(
                        context = context,
                        shareToken = activeTrip.shareToken,
                        driverName = activeTrip.driver.name,
                        vehiclePlate = activeTrip.driver.vehiclePlate,
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp, bottom = if (fillHeight) 14.dp else 36.dp),
                shape = RoundedCornerShape(999.dp),
                color = NusantaraColors.Canvas,
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = NusantaraColors.PrimaryInk,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Bagikan Guardian ($emergencyContactCount)",
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.TextPrimary,
                    )
                }
            }
        }
    }

    val tripControlsColumn: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = hPad),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!spec.useSplitMapLayout) {
                SheetDragHandle()
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

                    // Green ETA Banner with Live Trip Progress (SCR-03)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (sosOpen) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            sosOpen -> "PROSEDUR DARURAT GOSAFE"
                                            !tripExtras?.scheduledLabel.isNullOrBlank() -> "TERJADWAL • ${tripExtras?.scheduledLabel}"
                                            waitingAtPickup -> "MITRA TIBA DI TITIK JEMPUT"
                                            !isPinVerified -> "MITRA MENUJU TITIK JEMPUT"
                                            else -> livePhase.phaseLabel
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                    )
                                    Text(
                                        text = when {
                                            sosOpen -> "Satgas Terhubung (${activeAlert?.satgasTicketId.orEmpty()})"
                                            waitingAtPickup -> "Cocokkan PIN 4-digit untuk berangkat"
                                            livePhase.arrived -> "Sudah tiba di titik tujuan"
                                            else -> "Tiba dalam ${activeTrip.etaMinutes} mnt • ${String.format("%.1f", activeTrip.remainingKm)} km"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (!sosOpen && !livePhase.arrived) {
                                        Surface(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                liveSimRunning = !liveSimRunning
                                            },
                                            modifier = Modifier.size(36.dp),
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.2f),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (liveSimRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                    contentDescription = if (liveSimRunning) "Jeda simulasi perjalanan" else "Lanjutkan simulasi perjalanan",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = Formatters.rupiah(activeTrip.finalFare),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                        )
                                        val payCaption = if (activeTrip.promoCode != null) {
                                            "${activeTrip.paymentMethod.label} • ${activeTrip.promoCode}"
                                        } else {
                                            activeTrip.paymentMethod.label
                                        }
                                        Text(
                                            text = payCaption,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.86f),
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = Color.White,
                                trackColor = Color.White.copy(alpha = 0.28f),
                                strokeCap = StrokeCap.Round,
                            )
                        }
                    }

            DriverProfileCard(
                driver = activeTrip.driver,
                trailingBadge = activeTrip.serviceType.label,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showDriverDetail = true
                },
            )

            val resolvedExtras = tripExtras ?: TripSafetyExtras(
                verificationPin = SafetyPinAndTipRules.generateFourDigitPin(activeTrip.tripId),
            )
            GoSafePinVerificationCard(
                pin = resolvedExtras.verificationPin,
                verified = resolvedExtras.pinVerified,
                nightSafetyMode = nightSafetyMode,
                onConfirmVerified = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    repository.confirmTripPinVerified(activeTrip.tripId)
                    liveSimRunning = true
                    scope.launch {
                        snackbarHostState.showSnackbar("PIN GoSafe cocok! Perjalanan menuju tujuan dimulai.")
                    }
                },
            )

            // 4 Tactile Quick Action Tiles (reflows to 2x2 grid on narrow <360dp phones)
            if (spec.stackDenseRow) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TripQuickActionTile(
                            title = "Chat",
                            subtitle = if (unreadChatCount > 0) "$unreadChatCount baru" else "Mitra",
                            icon = Icons.Filled.ChatBubble,
                            tint = NusantaraColors.PrimaryInk,
                            bg = NusantaraColors.PrimaryTint,
                            badgeCount = unreadChatCount,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenDriverChat()
                            },
                            modifier = Modifier.weight(1f),
                        )
                        TripQuickActionTile(
                            title = "Hotline",
                            subtitle = "1193",
                            icon = Icons.Filled.Call,
                            tint = NusantaraColors.AlertInk,
                            bg = NusantaraColors.AlertRedContainer,
                            onClick = { NativeIntents.dialSatgasEmergency(context) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TripQuickActionTile(
                            title = "Bagikan",
                            subtitle = "Keluarga",
                            icon = Icons.Filled.Share,
                            tint = NusantaraColors.SecondaryInk,
                            bg = NusantaraColors.EcoTint,
                            onClick = {
                                NativeIntents.shareLiveGuardianLink(
                                    context = context,
                                    shareToken = activeTrip.shareToken,
                                    driverName = activeTrip.driver.name,
                                    vehiclePlate = activeTrip.driver.vehiclePlate,
                                )
                            },
                            modifier = Modifier.weight(1f),
                        )
                        TripQuickActionTile(
                            title = "Guardian",
                            subtitle = "Live",
                            icon = Icons.Filled.Visibility,
                            tint = NusantaraColors.TertiaryInk,
                            bg = NusantaraColors.InfoTint,
                            onClick = { onOpenGuardianPreview(activeTrip.shareToken) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TripQuickActionTile(
                        title = "Chat",
                        subtitle = if (unreadChatCount > 0) "$unreadChatCount baru" else "Mitra",
                        icon = Icons.Filled.ChatBubble,
                        tint = NusantaraColors.PrimaryInk,
                        bg = NusantaraColors.PrimaryTint,
                        badgeCount = unreadChatCount,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenDriverChat()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    TripQuickActionTile(
                        title = "Hotline",
                        subtitle = "1193",
                        icon = Icons.Filled.Call,
                        tint = NusantaraColors.AlertInk,
                        bg = NusantaraColors.AlertRedContainer,
                        onClick = { NativeIntents.dialSatgasEmergency(context) },
                        modifier = Modifier.weight(1f),
                    )
                    TripQuickActionTile(
                        title = "Bagikan",
                        subtitle = "Keluarga",
                        icon = Icons.Filled.Share,
                        tint = NusantaraColors.SecondaryInk,
                        bg = NusantaraColors.EcoTint,
                        onClick = {
                            NativeIntents.shareLiveGuardianLink(
                                context = context,
                                shareToken = activeTrip.shareToken,
                                driverName = activeTrip.driver.name,
                                vehiclePlate = activeTrip.driver.vehiclePlate,
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                    TripQuickActionTile(
                        title = "Guardian",
                        subtitle = "Live",
                        icon = Icons.Filled.Visibility,
                        tint = NusantaraColors.TertiaryInk,
                        bg = NusantaraColors.InfoTint,
                        onClick = { onOpenGuardianPreview(activeTrip.shareToken) },
                        modifier = Modifier.weight(1f),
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (audioRemainingSec > 0) {
                                "Merekam Bukti Audio Kabin ($audioRemainingSec detik)"
                            } else {
                                "Mengenkripsi AES-256 & Menghubungi Satgas..."
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.OnAlertRedContainer,
                        )
                        Text(
                            text = "Rekaman langsung dienkripsi di perangkat dan disimpan aman maksimal 30 hari.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.OnAlertRedContainer,
                        )
                        if (audioRemainingSec > 0) {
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
                                Text(text = "Hentikan & Kirim Sekarang", style = MaterialTheme.typography.labelLarge)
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
                        width = 1.dp,
                        color = if (sosOpen) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryAccent,
                    ),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (sosOpen) {
                                "Laporan Darurat Aktif (${activeAlert.satgasTicketId})"
                            } else {
                                "Laporan Darurat Selesai (${activeAlert.satgasTicketId})"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = if (sosOpen) NusantaraColors.OnAlertRedContainer else NusantaraColors.PrimaryFilled,
                        )
                        Text(
                            text = "Audio terenkripsi aman • retensi hingga ${activeAlert.audioRetentionUntilIso.take(10)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.TextPrimary,
                        )
                        if (sosOpen) {
                            OutlinedButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        repository.resolveActiveAlert()
                                        snackbarHostState.showSnackbar("Laporan SOS ditutup. Pemantauan GoSafe kembali normal.")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
                            ) {
                                Text(
                                    text = "Saya Sudah Aman (Tutup SOS)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.PrimaryInk,
                                )
                            }
                        }
                    }
                }
            }

            RouteTimelineCard(
                originLabel = activeTrip.originLabel,
                destinationLabel = activeTrip.destinationLabel,
                stopoverLabel = resolvedExtras.stopoverLabel,
                actionLabel = if (!sosOpen) "Ubah" else null,
                onActionClick = if (!sosOpen) {
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showEditDestination = true
                    }
                } else {
                    null
                },
                onDestinationClick = if (!sosOpen) {
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showEditDestination = true
                    }
                } else {
                    null
                },
            )

            if (resolvedExtras.pickupNote.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = NusantaraColors.InfoTint.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, NusantaraColors.TertiaryBlue.copy(alpha = 0.25f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = null,
                            tint = NusantaraColors.TertiaryInk,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Catatan Penjemputan untuk Mitra",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.TertiaryInk,
                            )
                            Text(
                                text = resolvedExtras.pickupNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = NusantaraColors.TextPrimary,
                            )
                        }
                    }
                }
            }

            // GoSafe monitoring reassurance bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (nightSafetyMode) NusantaraColors.SurfaceDark else NusantaraColors.PrimaryTint.copy(alpha = 0.55f),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (nightSafetyMode) Icons.Filled.NightsStay else Icons.Filled.Shield,
                        contentDescription = null,
                        tint = if (nightSafetyMode) Color.White else NusantaraColors.PrimaryFilled,
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (nightSafetyMode) {
                            Text(
                                text = "Mode Perjalanan Malam Aktif",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                        Text(
                            text = if (nightSafetyMode) {
                                "Pemantauan rute prioritas malam aktif. Deviasi > 1 km dan berhenti mendadak > 5 mnt terpantau ketat."
                            } else {
                                "Rute terpantau aman. Sistem otomatis mendeteksi deviasi jalur (> 1 km) dan berhenti mendadak (> 5 mnt)."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (nightSafetyMode) Color.White.copy(alpha = 0.88f) else NusantaraColors.PrimaryFilled,
                        )
                    }
                }
            }

            // Collapsible GPS & Safety Evaluation Drawer (cleanly hidden until tapped)
            Surface(
                onClick = { showTestTools = !showTestTools },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NusantaraColors.SurfaceCard,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Sensor GPS & Simulasi Keamanan",
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.TextSecondary,
                        )
                        Icon(
                            imageVector = if (showTestTools) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Buka atau tutup kontrol sensor",
                            tint = NusantaraColors.TextSecondary,
                        )
                    }
                    AnimatedVisibility(
                        visible = showTestTools,
                        enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(150)),
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (!locationGranted) {
                                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                        } else {
                                            scope.launch { snackbarHostState.showSnackbar("GPS perangkat sudah aktif.") }
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp),
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                                    Text(text = if (locationGranted) "GPS Aktif" else "Aktifkan GPS", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = {
                                        liveSimRunning = false
                                        val mid = activeCorridor[activeCorridor.size / 2]
                                        val deviatedCoord = LatLng(mid.lat, mid.lng + 0.022)
                                        val devKm = SafetyAndOfflineRules.computeRouteDeviationKm(
                                            deviatedCoord,
                                            activeCorridor,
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
                                        .heightIn(min = 44.dp),
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Text(text = "Simulasi Deviasi", style = MaterialTheme.typography.labelMedium, color = NusantaraColors.AlertInk)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = {
                                    liveSimRunning = false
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
                                    .heightIn(min = 44.dp),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(text = "Simulasi Berhenti > 5 Menit", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (!sosOpen) {
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showCancelSheet = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, NusantaraColors.AlertRedFilled.copy(alpha = 0.55f)),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = null,
                        tint = NusantaraColors.AlertInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(
                        text = "Batalkan Perjalanan",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.AlertInk,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    val stickyTripActions: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 10.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = hPad, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    enabled = !sosInProgress,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        requestAndTriggerSos(SafetyTriggerType.SOS)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.AlertRedFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(text = "SOS 1-Ketuk", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            repository.completeActiveTrip()
                            onTripCompleted()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
                ) {
                    Text(
                        text = "Selesaikan Trip",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.PrimaryInk,
                    )
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (spec.useSplitMapLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NusantaraColors.Canvas)
                    .navigationBarsPadding(),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.05f)
                        .fillMaxHeight(),
                ) {
                    tripMapBlock(true)
                }
                VerticalDivider(thickness = 1.dp, color = NusantaraColors.Border)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding(),
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        tripControlsColumn()
                    }
                    stickyTripActions()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NusantaraColors.Canvas)
                    .navigationBarsPadding(),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    tripMapBlock(false)
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = sheetOverlapTop),
                        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                        color = NusantaraColors.Canvas,
                        shadowElevation = 10.dp,
                    ) {
                        tripControlsColumn()
                    }
                }
                stickyTripActions()
            }
        }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 84.dp),
    )
    }

    val anomaly = pendingAnomalyTrigger
    if (anomaly != null) {
        RouteDeviationDialog(
            isStopAnomaly = anomaly == SafetyTriggerType.STOP,
            deviationKm = activeTrip.deviationKm,
            remainingSeconds = anomalyCountdown,
            onConfirmSafe = { pendingAnomalyTrigger = null },
            onTriggerSos = { requestAndTriggerSos(anomaly) },
        )
    }

    if (showEditDestination) {
        val originCoords = JakartaPlaces.resolveOrDefault(activeTrip.originLabel, JakartaPlaces.DEFAULT_ORIGIN).coords
        PlacePickerSheet(
            title = "Ubah Tujuan Perjalanan",
            placeholder = "Cari tujuan baru di Jabodetabek...",
            referenceCoords = originCoords,
            onSelectPlace = { chosen ->
                showEditDestination = false
                scope.launch {
                    val result = repository.updateActiveTripDestination(chosen)
                    result.onSuccess { updated ->
                        simProgress = 0.08f
                        liveSimRunning = true
                        snackbarHostState.showSnackbar(
                            "Tujuan diubah ke ${updated.destinationLabel} • Tarif ${Formatters.rupiah(updated.finalFare)}",
                        )
                    }.onFailure { err ->
                        snackbarHostState.showSnackbar(err.message ?: "Gagal memperbarui tujuan.")
                    }
                }
            },
            onDismiss = { showEditDestination = false },
        )
    }

    if (showCancelSheet) {
        val refundPreview = TripControlAndMissionRules.evaluateCancellationRefund(
            paymentMethod = activeTrip.paymentMethod,
            farePaid = activeTrip.finalFare,
            tripProgress = simProgress,
        )
        CancelTripBottomSheet(
            paymentMethod = activeTrip.paymentMethod,
            refundAmount = refundPreview,
            isEarlyCancel = simProgress <= 0.25f,
            onConfirmCancel = { reason ->
                showCancelSheet = false
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                scope.launch {
                    repository.cancelActiveTrip(reason = reason, tripProgress = simProgress)
                    onBack()
                }
            },
            onDismiss = { showCancelSheet = false },
        )
    }

    if (showDriverDetail) {
        val driverIsFav = activeTrip.driver.driverId in favoriteDriverIds
        DriverDetailBottomSheet(
            driver = activeTrip.driver,
            stats = repository.driverStatsFor(activeTrip.driver),
            isFavorite = driverIsFav,
            onToggleFavorite = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val added = repository.toggleFavoriteDriver(activeTrip.driver.driverId)
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (added) "${activeTrip.driver.name} disimpan ke Mitra Favorit." else "${activeTrip.driver.name} dihapus dari Mitra Favorit.",
                    )
                }
            },
            onDismiss = { showDriverDetail = false },
        )
    }
}

@Composable
private fun TripQuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 84.dp),
        shape = RoundedCornerShape(16.dp),
        color = NusantaraColors.SurfaceCard,
        border = BorderStroke(1.dp, NusantaraColors.Border),
    ) {
        Box(modifier = Modifier.padding(8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(bg, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = tint,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(text = title, style = MaterialTheme.typography.labelMedium, color = NusantaraColors.TextPrimary, maxLines = 1)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (badgeCount > 0) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                    maxLines = 1,
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .background(NusantaraColors.AlertRedFilled, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.coerceAtMost(9).toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
internal fun GoSafePinVerificationCard(
    pin: String,
    verified: Boolean,
    nightSafetyMode: Boolean,
    onConfirmVerified: () -> Unit,
) {
    val digits = pin.padStart(4, '0').take(4)
    val bgColor = when {
        verified -> NusantaraColors.PrimaryTint.copy(alpha = 0.65f)
        nightSafetyMode -> NusantaraColors.SurfaceDark
        else -> NusantaraColors.Canvas
    }
    val borderColor = when {
        verified -> NusantaraColors.PrimaryAccent
        nightSafetyMode -> NusantaraColors.SurfaceDark
        else -> NusantaraColors.Border
    }
    val titleColor = if (!verified && nightSafetyMode) Color.White else NusantaraColors.TextPrimary
    val subtitleColor = if (!verified && nightSafetyMode) Color.White.copy(alpha = 0.84f) else NusantaraColors.TextSecondary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (verified) Icons.Filled.VerifiedUser else Icons.Filled.Pin,
                        contentDescription = null,
                        tint = if (!verified && nightSafetyMode) Color.White else NusantaraColors.PrimaryFilled,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (verified) "PIN GoSafe Terverifikasi" else "PIN Verifikasi Penjemputan",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (verified) NusantaraColors.PrimaryFilled else titleColor,
                    )
                }
                if (nightSafetyMode && !verified) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "Mode Malam",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (verified) {
                Text(
                    text = "PIN $digits cocok dengan aplikasi mitra. Identitas kendaraan terkonfirmasi aman.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NusantaraColors.PrimaryInk,
                )
            } else {
                Text(
                    text = if (nightSafetyMode) {
                        "Mode Malam aktif: sebutkan 4 digit PIN ini kepada mitra sebelum masuk kendaraan."
                    } else {
                        "Sebutkan 4 digit PIN ini ke mitra untuk memastikan kendaraan yang benar."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    digits.forEach { digit ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (nightSafetyMode) Color.White.copy(alpha = 0.14f) else NusantaraColors.SurfaceCard,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (nightSafetyMode) Color.White.copy(alpha = 0.3f) else NusantaraColors.Border,
                            ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = digit.toString(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = if (nightSafetyMode) Color.White else NusantaraColors.PrimaryFilled,
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onConfirmVerified,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (nightSafetyMode) Color.White else NusantaraColors.PrimaryFilled,
                        contentColor = if (nightSafetyMode) NusantaraColors.SurfaceDark else Color.White,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(
                        text = "PIN Cocok & Sudah Naik",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CancelTripBottomSheet(
    paymentMethod: PaymentMethod,
    refundAmount: Int,
    isEarlyCancel: Boolean,
    onConfirmCancel: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var selectedReason by remember { mutableStateOf(TripControlAndMissionRules.CANCEL_REASONS.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Batalkan Perjalanan?", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Pilih alasan pembatalan agar kami dapat meningkatkan ketepatan penjemputan.",
                style = MaterialTheme.typography.bodySmall,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (refundAmount > 0) NusantaraColors.PrimaryTint.copy(alpha = 0.7f) else NusantaraColors.SurfaceCard,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (refundAmount > 0) NusantaraColors.PrimaryAccent else NusantaraColors.Border,
                ),
            ) {
                Text(
                    text = when {
                        paymentMethod == PaymentMethod.GOPAY && isEarlyCancel && refundAmount > 0 ->
                            "Bebas biaya pembatalan: pengembalian penuh ${Formatters.rupiah(refundAmount)} langsung ke saldo GoPay."
                        paymentMethod == PaymentMethod.GOPAY && refundAmount > 0 ->
                            "Pengembalian ${Formatters.rupiah(refundAmount)} ke saldo GoPay (dikurangi biaya penjemputan Rp 3.000)."
                        else ->
                            "Tidak ada saldo GoPay yang terpotong untuk pembayaran ${paymentMethod.label}."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (refundAmount > 0) NusantaraColors.PrimaryFilled else NusantaraColors.TextPrimary,
                    modifier = Modifier.padding(12.dp),
                )
            }

            TripControlAndMissionRules.CANCEL_REASONS.forEach { reason ->
                val active = selectedReason == reason
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedReason = reason
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) NusantaraColors.AlertRedContainer.copy(alpha = 0.55f) else NusantaraColors.SurfaceCard,
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) NusantaraColors.AlertRedFilled else NusantaraColors.Border,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium,
                            color = NusantaraColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        if (active) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Alasan terpilih",
                                tint = NusantaraColors.AlertInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Text(text = "Kembali", style = MaterialTheme.typography.labelLarge, color = NusantaraColors.TextPrimary)
                }

                Button(
                    onClick = { onConfirmCancel(selectedReason) },
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.AlertRedFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Konfirmasi Batal", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
