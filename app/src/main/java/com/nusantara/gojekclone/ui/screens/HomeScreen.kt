package com.nusantara.gojekclone.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.nusantara.gojekclone.domain.model.AuthSessionState
import com.nusantara.gojekclone.domain.model.CarpoolBookingRecord
import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.PromoVoucher
import com.nusantara.gojekclone.domain.model.SafetyAlertRecord
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.model.SavedPlacesState
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.rules.GoSafeReadiness
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.domain.rules.SafetyPinAndTipRules
import com.nusantara.gojekclone.domain.rules.TripControlAndMissionRules
import com.nusantara.gojekclone.ui.components.AnimatedRupiahText
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.NetworkBanner
import com.nusantara.gojekclone.ui.components.PlacePickerSheet
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.components.tactilePressScale
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.time.LocalTime

@Composable
fun HomeScreen(
    authState: AuthSessionState,
    signalState: SignalSnapshot,
    activeTrip: TripRecord?,
    activeTripScheduleLabel: String? = null,
    activeAlert: SafetyAlertRecord?,
    activeCarpool: CarpoolBookingRecord?,
    lastCompletedTrip: TripRecord? = null,
    ecoWallet: EcoPointWallet,
    goPayBalance: Int,
    savedPlaces: SavedPlacesState,
    recentPlaceLabels: List<String> = emptyList(),
    nightSafetyMode: Boolean = false,
    emergencyContactCount: Int = 0,
    goPayPinEnabled: Boolean = true,
    unreadNotificationsCount: Int,
    pendingOfflineCount: Int,
    completedTripsCount: Int,
    onSelectService: (ServiceType, String?) -> Unit,
    onApplyPromo: (PromoVoucher) -> Unit = {},
    onOpenPromoHub: () -> Unit = {},
    onEnableNightSafetyMode: () -> Unit = {},
    onOpenGoBareng: () -> Unit,
    onOpenGoBarengTracking: () -> Unit,
    onOpenActiveTrip: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenGoPay: () -> Unit,
    onOpenQrisPay: () -> Unit,
    onOpenCommute: () -> Unit,
    onOpenGoGreen: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenOfflineMode: () -> Unit,
) {
    val context = LocalContext.current
    val spec = rememberResponsiveSpec()
    val hPad = spec.horizontalPaddingDp.dp
    val gap = spec.sectionGapDp.dp
    val firstName = (authState.fullName ?: "Penumpang").substringBefore(" ")
    val userInitials = firstName.take(2).uppercase()
    val ecoProgress = (ecoWallet.pointBalance % 500) / 500f
    var showDestinationPicker by remember { mutableStateOf(false) }
    var showGoSafeCheckup by remember { mutableStateOf(false) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasLocationPermission = granted
    }
    val goSafeReadiness = remember(emergencyContactCount, nightSafetyMode, goPayPinEnabled, hasLocationPermission) {
        SafetyPinAndTipRules.evaluateGoSafeReadiness(
            emergencyContactCount = emergencyContactCount,
            nightSafetyMode = nightSafetyMode,
            goPayPinEnabled = goPayPinEnabled,
            hasLocationPermission = hasLocationPermission,
        )
    }
    val greeting = when (LocalTime.now().hour) {
        in 4..10 -> "Selamat pagi"
        in 11..14 -> "Selamat siang"
        in 15..18 -> "Selamat sore"
        else -> "Selamat malam"
    }
    val ecoRankLabel = remember(ecoWallet.totalCo2Kg) {
        TripControlAndMissionRules.ecoRankTitle(ecoWallet.totalCo2Kg)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg)
            .verticalScroll(rememberScrollState()),
    ) {
        // Signature Nusantara Edge-to-Edge Curved Green Super-App Hero + Overlapping Search Card
        Box(modifier = Modifier.fillMaxWidth()) {
            // Dynamic backdrop: bleeds cleanly behind status bar and curves behind mid-SearchCard at any notch/font size
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(bottom = 64.dp)
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NusantaraColors.PrimaryFilled, NusantaraColors.PrimaryDeep),
                        ),
                    ),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.07f),
                        radius = size.width * 0.42f,
                        center = Offset(size.width * 0.92f, size.height * 0.14f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.05f),
                        radius = size.width * 0.28f,
                        center = Offset(size.width * 0.12f, size.height * 0.95f),
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = spec.maxContentWidthDp.dp)
                    .statusBarsPadding()
                    .padding(start = hPad, end = hPad, top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                val actionBtnSize = if (spec.stackDenseRow) 40.dp else 44.dp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (spec.stackDenseRow) 36.dp else 40.dp)
                                .background(Color.White.copy(alpha = 0.18f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$greeting, $firstName",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "GoJake Nusantara",
                                style = if (spec.stackDenseRow) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (spec.stackDenseRow) 4.dp else 6.dp),
                    ) {
                        Box {
                            Surface(
                                onClick = onOpenNotifications,
                                modifier = Modifier.size(actionBtnSize),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = "Kotak masuk notifikasi ($unreadNotificationsCount belum dibaca)",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            if (unreadNotificationsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .background(NusantaraColors.AlertRedFilled, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (unreadNotificationsCount > 9) "9+" else unreadNotificationsCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = onOpenActivity,
                            modifier = Modifier.size(actionBtnSize),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.History,
                                    contentDescription = "Riwayat perjalanan ($completedTripsCount)",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Surface(
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .size(actionBtnSize)
                                .tactilePressScale(0.94f),
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = userInitials,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.PrimaryFilled,
                                )
                            }
                        }
                    }
                }

                // Floating Destination Search Card + Saved Place Shortcuts (overlapping curved green header)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = NusantaraColors.Canvas,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, NusantaraColors.Border.copy(alpha = 0.7f)),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            onClick = { showDestinationPicker = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                            shape = RoundedCornerShape(999.dp),
                            color = NusantaraColors.SurfaceCard,
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = NusantaraColors.PrimaryInk,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Mau ke mana hari ini?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NusantaraColors.TextSecondary,
                                    modifier = Modifier.weight(1f),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(NusantaraColors.PrimaryFilled, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Mulai pesan perjalanan",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QuickDestinationPill("Kantor", Icons.Filled.Apartment) {
                                onSelectService(ServiceType.GOCAR, savedPlaces.officeLabel)
                            }
                            QuickDestinationPill("Rumah", Icons.Filled.Home) {
                                onSelectService(ServiceType.GORIDE, savedPlaces.homeLabel)
                            }
                            QuickDestinationPill("MRT Fatmawati", Icons.Filled.Train) {
                                onSelectService(ServiceType.GOGREEN_EV, "Stasiun MRT Fatmawati")
                            }
                        }
                    }
                }
            }
            }
        }

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = spec.maxContentWidthDp.dp)
                .padding(start = hPad, end = hPad, top = 2.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            if (signalState.recommendLiteMode || !signalState.isConnected) {
                NetworkBanner(
                    statusLabel = signalState.quality.label,
                    latencyMs = signalState.latencyMs,
                    onOpenOfflineMode = onOpenOfflineMode,
                )
            }

            // GoPay Quick Balance & Top-Up Card (signature super-app strip)
            Surface(
                onClick = onOpenGoPay,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NusantaraColors.TertiaryBlue,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "GOPAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            AnimatedRupiahText(
                                amount = goPayBalance,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = onOpenQrisPay,
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.20f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.QrCode2,
                                    contentDescription = "Bayar QRIS",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "QRIS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenGoPay,
                            modifier = Modifier.tactilePressScale(0.95f),
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = NusantaraColors.TertiaryBlue,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Isi Saldo",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NusantaraColors.TertiaryBlue,
                                )
                            }
                        }
                    }
                }
            }

            // Active Trip / SOS Card when on trip
            if (activeTrip != null) {
                val sosOpen = activeAlert?.status == SafetyAlertStatus.OPEN
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = if (sosOpen) NusantaraColors.AlertRedContainer else NusantaraColors.PrimaryTint,
                    border = BorderStroke(
                        width = if (sosOpen) 1.5.dp else 1.dp,
                        color = if (sosOpen) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryAccent,
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = if (sosOpen) NusantaraColors.OnAlertRedContainer else NusantaraColors.PrimaryFilled,
                            )
                            Text(
                                text = if (sosOpen) "GoSafe SOS Sedang Aktif" else "Perjalanan Berlangsung (${activeTrip.serviceType.label})",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (sosOpen) NusantaraColors.OnAlertRedContainer else NusantaraColors.PrimaryFilled,
                            )
                        }
                        Text(
                            text = "${activeTrip.originLabel} ke ${activeTrip.destinationLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NusantaraColors.TextPrimary,
                        )
                        Text(
                            text = "${activeTrip.driver.name} • ${activeTrip.driver.vehiclePlate} • ETA ${activeTrip.etaMinutes} mnt",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (!activeTripScheduleLabel.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NusantaraColors.InfoTint,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = NusantaraColors.TertiaryInk,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "Terjadwal: $activeTripScheduleLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NusantaraColors.TertiaryInk,
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onOpenActiveTrip,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (sosOpen) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text(
                                    text = if (sosOpen) "Buka Panel Darurat" else "Lacak Perjalanan",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            if (activeCarpool != null && activeCarpool.tripId == activeTrip.tripId) {
                                OutlinedButton(
                                    onClick = onOpenGoBarengTracking,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.5.dp, NusantaraColors.TertiaryBlue),
                                ) {
                                    Text(
                                        text = "Rute Pool",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NusantaraColors.TertiaryInk,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Eco-Points Progress Card (reflows vertically on narrow <360dp phones)
            Surface(
                onClick = onOpenGoGreen,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = NusantaraColors.Canvas,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                if (spec.stackDenseRow) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Eco,
                                        contentDescription = null,
                                        tint = NusantaraColors.SecondaryInk,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "GOGREEN ECO-POINTS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NusantaraColors.SecondaryInk,
                                    )
                                }
                                Text(
                                    text = "${ecoWallet.pointBalance} Poin • ${String.format("%.2f", ecoWallet.totalCo2Kg)} kg CO2",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NusantaraColors.TextPrimary,
                                )
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = NusantaraColors.EcoTint) {
                                Text(
                                    text = "Tukar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NusantaraColors.SecondaryInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { ecoProgress.coerceIn(0.12f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = NusantaraColors.SecondaryTeal,
                            trackColor = NusantaraColors.EcoTint,
                            strokeCap = StrokeCap.Round,
                        )
                    }
                } else {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Eco,
                                contentDescription = null,
                                tint = NusantaraColors.SecondaryInk,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "GOGREEN ECO-POINTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.SecondaryInk,
                            )
                        }
                        Text(
                            text = "${ecoWallet.pointBalance} Poin",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NusantaraColors.TextPrimary,
                        )
                        Text(
                            text = "${String.format("%.2f", ecoWallet.totalCo2Kg)} kg CO2 dihemat",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.SecondaryInk,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = ecoRankLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.TextPrimary,
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = NusantaraColors.EcoTint,
                            ) {
                                Text(
                                    text = "Tukar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NusantaraColors.SecondaryInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { ecoProgress.coerceIn(0.12f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = NusantaraColors.SecondaryTeal,
                            trackColor = NusantaraColors.EcoTint,
                            strokeCap = StrokeCap.Round,
                        )
                        Text(
                            text = "Kumpulkan poin dari EV & GoBareng",
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.TextSecondary,
                        )
                    }
                }
                }
            }

            // GoSafe Active Shield Strip + Readiness Score (SCR-01)
            Surface(
                onClick = { showGoSafeCheckup = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.Canvas,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(NusantaraColors.PrimaryTint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = NusantaraColors.PrimaryInk,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(text = "GoSafe Aktif", style = MaterialTheme.typography.titleMedium)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (goSafeReadiness.scorePct >= 75) NusantaraColors.PrimaryTint else NusantaraColors.WarningBg,
                            ) {
                                Text(
                                    text = "${goSafeReadiness.scorePct}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (goSafeReadiness.scorePct >= 75) NusantaraColors.PrimaryFilled else NusantaraColors.WarningText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                            if (nightSafetyMode) {
                                Surface(shape = RoundedCornerShape(6.dp), color = NusantaraColors.SurfaceDark) {
                                    Text(
                                        text = "Mode Malam",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Kesiapan ${goSafeReadiness.levelLabel} • ketuk untuk cek keamanan",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Buka cek skor kesiapan GoSafe",
                        tint = NusantaraColors.TextSecondary,
                    )
                }
            }

            // Layanan Utama Grid (5 real working services, zero dead tiles)
            Text(text = "Layanan Utama", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (spec.stackDenseRow) 6.dp else 10.dp),
            ) {
                val tileBoxSize = if (spec.stackDenseRow) 56.dp else 64.dp
                SuperAppServiceTile(
                    label = "GoRide",
                    icon = Icons.Filled.TwoWheeler,
                    tileTint = NusantaraColors.PrimaryTint,
                    iconColor = NusantaraColors.PrimaryInk,
                    boxSize = tileBoxSize,
                    onClick = { onSelectService(ServiceType.GORIDE, null) },
                    modifier = Modifier.weight(1f),
                )
                SuperAppServiceTile(
                    label = "GoCar",
                    icon = Icons.Filled.DirectionsCar,
                    tileTint = NusantaraColors.PrimaryTint,
                    iconColor = NusantaraColors.PrimaryInk,
                    boxSize = tileBoxSize,
                    onClick = { onSelectService(ServiceType.GOCAR, null) },
                    modifier = Modifier.weight(1f),
                )
                SuperAppServiceTile(
                    label = "GoBareng",
                    icon = Icons.Filled.Groups,
                    tileTint = NusantaraColors.InfoTint,
                    iconColor = NusantaraColors.TertiaryInk,
                    boxSize = tileBoxSize,
                    badge = "Hemat 40%",
                    badgeColor = NusantaraColors.AlertRedFilled,
                    onClick = onOpenGoBareng,
                    modifier = Modifier.weight(1f),
                )
                SuperAppServiceTile(
                    label = "GoCommute",
                    icon = Icons.Filled.Commute,
                    tileTint = NusantaraColors.InfoTint,
                    iconColor = NusantaraColors.TertiaryInk,
                    boxSize = tileBoxSize,
                    badge = "Anti-Surge",
                    badgeColor = NusantaraColors.PrimaryFilled,
                    onClick = onOpenCommute,
                    modifier = Modifier.weight(1f),
                )
            }

            // Interactive Promo Carousel (1-Tap Auto-Applies Voucher in BookingScreen)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = "Promo Spesial Hari Ini", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Ketuk untuk langsung terpasang saat memesan", style = MaterialTheme.typography.bodySmall)
                }
                Surface(
                    onClick = onOpenPromoHub,
                    shape = RoundedCornerShape(999.dp),
                    color = NusantaraColors.PrimaryTint,
                ) {
                    Text(
                        text = "Lihat Semua",
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.PrimaryInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SafetyAndOfflineRules.PROMO_CATALOG.forEachIndexed { idx, voucher ->
                    val cardColor = when (idx % 3) {
                        0 -> NusantaraColors.PrimaryFilled
                        1 -> NusantaraColors.SecondaryTeal
                        else -> NusantaraColors.TertiaryBlue
                    }
                    Surface(
                        onClick = { onApplyPromo(voucher) },
                        modifier = Modifier
                            .width(spec.promoCardWidthDp.dp)
                            .tactilePressScale(0.97f),
                        shape = RoundedCornerShape(18.dp),
                        color = cardColor,
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.White.copy(alpha = 0.2f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalOffer,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = voucher.code,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                        )
                                    }
                                }
                                Text(
                                    text = "Pakai >",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                )
                            }
                            Text(
                                text = voucher.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = voucher.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Dynamic Repeat Last Trip Shortcut (populated from Room trip history)
            if (lastCompletedTrip != null) {
                Surface(
                    onClick = {
                        if (lastCompletedTrip.serviceType == ServiceType.GOBARENG) {
                            onOpenGoBareng()
                        } else {
                            onSelectService(lastCompletedTrip.serviceType, lastCompletedTrip.destinationLabel)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = NusantaraColors.Canvas,
                    border = BorderStroke(1.dp, NusantaraColors.PrimaryAccent.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(NusantaraColors.PrimaryTint, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = NusantaraColors.PrimaryInk,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "ULANGI PERJALANAN TERAKHIR",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.PrimaryInk,
                            )
                            Text(
                                text = lastCompletedTrip.destinationLabel,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${lastCompletedTrip.serviceType.label} • ${Formatters.rupiah(lastCompletedTrip.finalFare)} • ${String.format("%.1f", lastCompletedTrip.distanceKm)} km",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = NusantaraColors.PrimaryFilled,
                        ) {
                            Text(
                                text = "Pesan",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            // Rute Komuter Cepat (SCR-01)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = "Rute Komuter Cepat", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Pilihan hemat harian ke tujuan favorit", style = MaterialTheme.typography.bodySmall)
                }
                Surface(
                    onClick = onOpenActivity,
                    shape = RoundedCornerShape(999.dp),
                    color = NusantaraColors.PrimaryTint,
                ) {
                    Text(
                        text = "Riwayat ($completedTripsCount)",
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.PrimaryInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            if (spec.useTwoColumnCards) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        QuickCommuteRouteCard(
                            title = "Kantor: SCBD Tower 2",
                            meta = "Est. 18 mnt • GoBareng",
                            priceText = "Rp 27.000",
                            strikePrice = "Rp 42.000",
                            badgeText = "Hemat 35%",
                            badgeBg = NusantaraColors.InfoTint,
                            badgeFg = NusantaraColors.TertiaryInk,
                            onClick = onOpenGoBareng,
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        QuickCommuteRouteCard(
                            title = "Stasiun MRT Fatmawati",
                            meta = "Est. 11 mnt • GoGreen EV",
                            priceText = "Rp 24.000",
                            strikePrice = null,
                            badgeText = "+50 Eco-Pts",
                            badgeBg = NusantaraColors.EcoTint,
                            badgeFg = NusantaraColors.SecondaryInk,
                            onClick = { onSelectService(ServiceType.GOGREEN_EV, "Stasiun MRT Fatmawati") },
                        )
                    }
                }
            } else {
                QuickCommuteRouteCard(
                    title = "Kantor: SCBD Tower 2",
                    meta = "Est. 18 mnt • GoBareng",
                    priceText = "Rp 27.000",
                    strikePrice = "Rp 42.000",
                    badgeText = "Hemat 35%",
                    badgeBg = NusantaraColors.InfoTint,
                    badgeFg = NusantaraColors.TertiaryInk,
                    onClick = onOpenGoBareng,
                )

                QuickCommuteRouteCard(
                    title = "Stasiun MRT Fatmawati",
                    meta = "Est. 11 mnt • GoGreen EV",
                    priceText = "Rp 24.000",
                    strikePrice = null,
                    badgeText = "+50 Eco-Pts",
                    badgeBg = NusantaraColors.EcoTint,
                    badgeFg = NusantaraColors.SecondaryInk,
                    onClick = { onSelectService(ServiceType.GOGREEN_EV, "Stasiun MRT Fatmawati") },
                )
            }

            // Low-Signal Mode Quick Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.SurfaceCard,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Sinyal Lemah di Sekitar?", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (pendingOfflineCount > 0) {
                                "$pendingOfflineCount antrean offline siap dikirim via SMS 3456"
                            } else {
                                "Pesan cepat hemat kuota dengan cadangan SMS 3456"
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Button(
                        onClick = onOpenOfflineMode,
                        modifier = Modifier.heightIn(min = 44.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NusantaraColors.SecondaryTeal,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text(text = "Mode Hemat", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        }
    }

    if (showDestinationPicker) {
        PlacePickerSheet(
            title = "Mau ke Mana Hari Ini?",
            placeholder = "Cari SCBD, Blok M, Gambir, Bandara...",
            referenceCoords = JakartaPlaces.DEFAULT_ORIGIN.coords,
            recentPlaceLabels = recentPlaceLabels,
            onSelectPlace = { chosen ->
                showDestinationPicker = false
                val recommendedService = if (chosen.category == "Bandara") ServiceType.GOCAR else ServiceType.GORIDE
                onSelectService(recommendedService, chosen.name)
            },
            onDismiss = { showDestinationPicker = false },
        )
    }

    if (showGoSafeCheckup) {
        GoSafeCheckupSheet(
            readiness = goSafeReadiness,
            onActionItem = { itemId ->
                when (itemId) {
                    "contacts" -> {
                        showGoSafeCheckup = false
                        onOpenProfile()
                    }
                    "night" -> onEnableNightSafetyMode()
                    "gopay_pin" -> {
                        showGoSafeCheckup = false
                        onOpenGoPay()
                    }
                    "gps" -> locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            },
            onDismiss = { showGoSafeCheckup = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoSafeCheckupSheet(
    readiness: GoSafeReadiness,
    onActionItem: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "SKOR KESIAPAN GOSAFE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.PrimaryInk,
                    )
                    Text(
                        text = "${readiness.scorePct}% • ${readiness.levelLabel}",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(NusantaraColors.PrimaryTint, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = NusantaraColors.PrimaryInk,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (readiness.scorePct / 100f).coerceIn(0.08f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = NusantaraColors.PrimaryFilled,
                trackColor = NusantaraColors.PrimaryTint,
                strokeCap = StrokeCap.Round,
            )

            readiness.items.forEach { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (item.done) NusantaraColors.PrimaryTint.copy(alpha = 0.45f) else NusantaraColors.SurfaceCard,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (item.done) NusantaraColors.PrimaryAccent else NusantaraColors.Border,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = if (item.done) Icons.Filled.CheckCircle else Icons.Filled.Shield,
                            contentDescription = null,
                            tint = if (item.done) NusantaraColors.PrimaryFilled else NusantaraColors.WarningText,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = item.title, style = MaterialTheme.typography.labelLarge)
                            Text(text = item.subtitle, style = MaterialTheme.typography.bodySmall)
                        }
                        if (!item.done) {
                            Surface(
                                onClick = { onActionItem(item.id) },
                                shape = RoundedCornerShape(999.dp),
                                color = NusantaraColors.PrimaryFilled,
                            ) {
                                Text(
                                    text = item.actionLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        } else {
                            Text(
                                text = "Aktif",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.PrimaryInk,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NusantaraColors.PrimaryFilled,
                    contentColor = Color.White,
                ),
            ) {
                Text(text = "Selesai", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun QuickDestinationPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = NusantaraColors.SurfaceCard,
        border = BorderStroke(1.dp, NusantaraColors.Border),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 38.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NusantaraColors.PrimaryInk,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = NusantaraColors.TextPrimary,
            )
        }
    }
}

@Composable
private fun SuperAppServiceTile(
    label: String,
    icon: ImageVector,
    tileTint: Color,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    boxSize: androidx.compose.ui.unit.Dp = 64.dp,
    badge: String? = null,
    badgeColor: Color = NusantaraColors.PrimaryFilled,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier.height(boxSize + 10.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                onClick = onClick,
                modifier = Modifier
                    .size(boxSize)
                    .tactilePressScale(0.94f),
                shape = RoundedCornerShape(20.dp),
                color = tileTint,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, iconColor.copy(alpha = 0.16f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Layanan $label",
                        tint = iconColor,
                        modifier = Modifier.size(if (boxSize < 60.dp) 24.dp else 28.dp),
                    )
                }
            }
            if (badge != null) {
                Surface(
                    modifier = Modifier.align(Alignment.TopCenter),
                    shape = RoundedCornerShape(999.dp),
                    color = badgeColor,
                    shadowElevation = 2.dp,
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = NusantaraColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickCommuteRouteCard(
    title: String,
    meta: String,
    priceText: String,
    strikePrice: String?,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NusantaraColors.Canvas,
        border = BorderStroke(1.dp, NusantaraColors.Border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(text = meta, style = MaterialTheme.typography.bodySmall)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = priceText,
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.PrimaryInk,
                    )
                    if (strikePrice != null) {
                        Text(
                            text = strikePrice,
                            style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                            color = NusantaraColors.TextSecondary,
                        )
                    }
                }
            }
            Surface(shape = RoundedCornerShape(8.dp), color = badgeBg) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    color = badgeFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}
