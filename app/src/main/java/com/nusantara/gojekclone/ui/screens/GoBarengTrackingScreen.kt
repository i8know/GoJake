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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.CarpoolBookingRecord
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.model.TripSafetyExtras
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.domain.rules.SafetyPinAndTipRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.DriverDetailBottomSheet
import com.nusantara.gojekclone.ui.components.DriverProfileCard
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

@Composable
fun GoBarengTrackingScreen(
    repository: GoJakeRepository,
    booking: CarpoolBookingRecord?,
    activeTrip: TripRecord?,
    tripExtras: TripSafetyExtras? = null,
    favoriteDriverIds: Set<String> = emptySet(),
    nightSafetyMode: Boolean = false,
    unreadChatCount: Int = 0,
    onBack: () -> Unit,
    onOpenDriverChat: () -> Unit,
    onOpenGoSafePanel: () -> Unit,
    onTripCompleted: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val signalState by repository.signalState.collectAsState()
    val spec = rememberResponsiveSpec()
    var showDriverDetail by remember { mutableStateOf(false) }

    if (booking == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NusantaraColors.ScreenBg)
                .statusBarsPadding(),
        ) {
            AppTopBar(title = "Pelacakan GoBareng", onBack = onBack)
            Column(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    title = "Belum Ada Perjalanan GoBareng",
                    description = "Konfirmasi pencocokan rute GoBareng untuk memantau urutan penjemputan bersama.",
                    actionLabel = "Kembali ke Beranda",
                    onAction = onBack,
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg)
            .navigationBarsPadding(),
    ) {
        val carpoolCorridor = remember(booking.originLabel, booking.destinationLabel) {
            val orig = JakartaPlaces.resolveOrDefault(booking.originLabel, JakartaPlaces.DEFAULT_ORIGIN)
            val dest = JakartaPlaces.resolveOrDefault(booking.destinationLabel, JakartaPlaces.DEFAULT_DESTINATION)
            JakartaPlaces.buildCorridor(orig.coords, dest.coords)
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            RouteVectorCanvas(
                plannedCorridor = carpoolCorridor,
                currentPosition = activeTrip?.currentLocation ?: carpoolCorridor[1],
                deviationKm = activeTrip?.deviationKm ?: 0.0,
                isSosActive = false,
                height = spec.carpoolMapHeightDp.dp,
                vehiclePlate = booking.driver.vehiclePlate,
                topLeftPillText = "+${booking.estimatedDetourMin} mnt",
                showCornerRadius = false,
                useLiteCanvas = signalState.recommendLiteMode || !signalState.isConnected,
                hasFloatingBackButton = true,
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
                        contentDescription = "Kembali",
                        tint = NusantaraColors.TextPrimary,
                    )
                }
            }
        }

        // Green Arrival Banner with Progress (SCR-07)
        val etaMin = activeTrip?.etaMinutes ?: 14
        val progress = ((24 - etaMin).coerceIn(4, 22) / 24f)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.PrimaryFilled,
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
                            text = "Menuju ${booking.destinationLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                        )
                        Text(
                            text = "Tambahan waktu +${booking.estimatedDetourMin} mnt (sesuai jaminan <= 10 mnt)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                    Surface(shape = RoundedCornerShape(999.dp), color = Color.White) {
                        Text(
                            text = "Est. $etaMin mnt",
                            style = MaterialTheme.typography.labelMedium,
                            color = NusantaraColors.PrimaryFilled,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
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

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = spec.maxContentWidthDp.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spec.horizontalPaddingDp.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Shared Route Sequence Card (SCR-07)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NusantaraColors.Canvas,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "Urutan Rute Berbagi", style = MaterialTheme.typography.titleMedium)
                        Surface(shape = RoundedCornerShape(999.dp), color = NusantaraColors.InfoTint) {
                            Text(
                                text = "Carpool ${booking.coRiders.size} Orang",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.TertiaryInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    booking.coRiders.sortedBy { it.pickupSeq }.forEach { rider ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = if (rider.isCurrentUser) NusantaraColors.PrimaryTint.copy(alpha = 0.5f) else NusantaraColors.SurfaceCard,
                            border = if (rider.isCurrentUser) BorderStroke(1.dp, NusantaraColors.PrimaryAccent) else null,
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(
                                            if (rider.isCurrentUser) NusantaraColors.PrimaryFilled else NusantaraColors.TertiaryBlue,
                                            CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = rider.pickupSeq.toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (rider.isCurrentUser) "${rider.alias} (Anda)" else rider.alias,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NusantaraColors.TextPrimary,
                                    )
                                    Text(
                                        text = "${rider.pickupLabel} ke ${rider.dropoffLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = NusantaraColors.TextSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Privasi terjaga: identitas dan kontak lengkap penumpang lain tidak dibagikan.",
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.TextSecondary,
                        )
                    }
                }
            }

            DriverProfileCard(
                driver = booking.driver,
                trailingBadge = "Hemat ${booking.discountPct}%",
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showDriverDetail = true
                },
            )

            val resolvedExtras = tripExtras ?: TripSafetyExtras(
                verificationPin = SafetyPinAndTipRules.generateFourDigitPin(booking.tripId),
            )
            GoSafePinVerificationCard(
                pin = resolvedExtras.verificationPin,
                verified = resolvedExtras.pinVerified,
                nightSafetyMode = nightSafetyMode,
                onConfirmVerified = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    repository.confirmTripPinVerified(booking.tripId)
                },
            )

            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenDriverChat()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, NusantaraColors.PrimaryFilled),
            ) {
                Icon(
                    imageVector = Icons.Filled.ChatBubble,
                    contentDescription = null,
                    tint = NusantaraColors.PrimaryInk,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = if (unreadChatCount > 0) "Chat Mitra Driver ($unreadChatCount pesan baru)" else "Chat Mitra Driver",
                    style = MaterialTheme.typography.labelLarge,
                    color = NusantaraColors.PrimaryInk,
                )
            }

            // Locked Split Fare & Eco Contribution Card (SCR-07)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NusantaraColors.Canvas,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(text = "TARIF TERKUNCI GOBARENG", style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = Formatters.rupiah(booking.splitFare),
                                style = MaterialTheme.typography.headlineMedium,
                                color = NusantaraColors.PrimaryInk,
                            )
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = NusantaraColors.PrimaryTint) {
                            Text(
                                text = "Hemat ${Formatters.rupiah(booking.regularFare - booking.splitFare)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.PrimaryInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = NusantaraColors.EcoTint,
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Eco, contentDescription = null, tint = NusantaraColors.SecondaryInk)
                            Text(
                                text = "Berbagi 1 mobil di koridor ini membantu memangkas emisi CO2 dan menambah Eco-Points saat perjalanan selesai.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NusantaraColors.SecondaryInk,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.padding(bottom = 8.dp))
        }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 10.dp,
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = spec.maxContentWidthDp.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenGoSafePanel()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, NusantaraColors.AlertRedFilled),
                ) {
                    Icon(
                        Icons.Filled.Security,
                        contentDescription = null,
                        tint = NusantaraColors.AlertInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(
                        text = "SOS 1-Ketuk",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.AlertInk,
                    )
                }

                Button(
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.PrimaryFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Selesaikan Trip", style = MaterialTheme.typography.labelLarge)
                }
            }
            }
        }
    }

    if (showDriverDetail) {
        DriverDetailBottomSheet(
            driver = booking.driver,
            stats = repository.driverStatsFor(booking.driver),
            isFavorite = booking.driver.driverId in favoriteDriverIds,
            onToggleFavorite = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                repository.toggleFavoriteDriver(booking.driver.driverId)
            },
            onDismiss = { showDriverDetail = false },
        )
    }
}
