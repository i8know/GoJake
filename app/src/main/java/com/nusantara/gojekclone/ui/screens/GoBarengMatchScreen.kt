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
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.rules.MobilityFeatureRules
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.DriverProfileCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.RouteTimelineCard
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

@Composable
fun GoBarengMatchScreen(
    repository: GoJakeRepository,
    onBack: () -> Unit,
    onMatchConfirmed: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val signalState by repository.signalState.collectAsState()
    val spec = rememberResponsiveSpec()

    var origin by remember { mutableStateOf("Stasiun MRT Fatmawati") }
    var destination by remember { mutableStateOf("SCBD Tower 2, Jakarta Selatan") }
    var editingRoute by remember { mutableStateOf(false) }
    var maxSeats by remember { mutableIntStateOf(3) }
    var isEvPool by remember { mutableStateOf(true) }
    var detourMin by remember { mutableIntStateOf(6) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var submitting by remember { mutableStateOf(false) }

    val regularFare = 48_000
    val requestedDiscount = if (maxSeats == 3) 40 else 32
    val quote = MobilityFeatureRules.calculateCarpoolQuote(
        regularFare = regularFare,
        requestedDiscountPct = requestedDiscount,
        estimatedDetourMin = detourMin,
        currentSeatsFilled = 1,
        maxSeats = maxSeats,
    )
    val previewDriver = if (isEvPool) {
        repository.driverCatalog.first { it.vehicleType == "EV" && it.serviceTier.contains("Car") }
    } else {
        repository.driverCatalog.first { it.serviceTier == "GoCar" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AppTopBar(title = "Konfirmasi GoBareng", onBack = onBack)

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
                .padding(horizontal = spec.horizontalPaddingDp.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Corridor match pill & headline (SCR-06)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NusantaraColors.EcoTint,
            ) {
                Text(
                    text = "Pencocokan Koridor Searah Aktif • Tambahan +$detourMin mnt",
                    style = MaterialTheme.typography.labelMedium,
                    color = NusantaraColors.SecondaryInk,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (maxSeats == 3) "Rute Anda Cocok dengan 2 Penumpang Lain" else "Rute Anda Cocok dengan 1 Penumpang Lain",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Hemat biaya ${quote.discountPct}% di koridor searah dengan jaminan deviasi waktu maksimal 10 menit.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            RouteVectorCanvas(
                plannedCorridor = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR,
                currentPosition = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR[1],
                deviationKm = 0.0,
                isSosActive = false,
                height = 210.dp,
                vehiclePlate = previewDriver.vehiclePlate,
                topLeftPillText = "Koridor Fatmawati • SCBD",
                useLiteCanvas = signalState.recommendLiteMode || !signalState.isConnected,
            )

            RouteTimelineCard(
                originLabel = origin,
                destinationLabel = destination,
                actionLabel = if (editingRoute) "Selesai" else "Ubah",
                onActionClick = { editingRoute = !editingRoute },
                onSwapClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val prev = origin
                    origin = destination
                    destination = prev
                },
            )

            if (editingRoute) {
                OutlinedTextField(
                    value = origin,
                    onValueChange = { origin = it },
                    label = { Text("Titik Jemput") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Tujuan Utama") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Vehicle Seat Capacity Card (SCR-06)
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
                        Text(text = "Kapasitas Kursi Kendaraan", style = MaterialTheme.typography.titleMedium)
                        Surface(shape = RoundedCornerShape(999.dp), color = NusantaraColors.InfoTint) {
                            Text(
                                text = "$maxSeats/$maxSeats Kursi",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.TertiaryInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2 to "2 Kursi (Hemat 32%)", 3 to "3 Kursi (Hemat 40%)").forEach { (seats, label) ->
                            val selected = maxSeats == seats
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    maxSeats = seats
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) NusantaraColors.TertiaryInk else NusantaraColors.TextSecondary,
                                    )
                                },
                                modifier = Modifier.heightIn(min = 44.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NusantaraColors.InfoTint,
                                    containerColor = NusantaraColors.SurfaceCard,
                                ),
                            )
                        }
                    }

                    CoRiderSeatRow(
                        initial = "A",
                        title = "Anda",
                        subtitle = "Titik jemput 1 • $origin",
                        badge = "Berikutnya",
                        highlighted = true,
                    )
                    CoRiderSeatRow(
                        initial = "R",
                        title = MobilityFeatureRules.maskCoRiderName("Rina Wijaya"),
                        subtitle = "Terverifikasi • Jemput di Cipete Raya",
                        badge = "Searah",
                        highlighted = false,
                    )
                    if (maxSeats >= 3) {
                        CoRiderSeatRow(
                            initial = "A",
                            title = MobilityFeatureRules.maskCoRiderName("Andi Pratama"),
                            subtitle = "Terverifikasi • Jemput di Blok M Plaza",
                            badge = "Searah",
                            highlighted = false,
                        )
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
                            text = "Privasi terjaga: nama lengkap dan nomor telepon rekan tidak ditampilkan.",
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.TextSecondary,
                        )
                    }
                }
            }

            // EV Pool Toggle
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.EcoTint,
                border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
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
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Eco, contentDescription = null, tint = NusantaraColors.SecondaryInk)
                        Column {
                            Text(
                                text = "Pilih Pool Armada Listrik (EV)",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.SecondaryInk,
                            )
                            Text(
                                text = "Tambahan Eco-Points lebih tinggi di akhir perjalanan",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.TextPrimary,
                            )
                        }
                    }
                    Switch(
                        checked = isEvPool,
                        onCheckedChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isEvPool = it
                        },
                    )
                }
            }

            // Fare Breakdown Card (SCR-06)
            if (quote.eligible) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = NusantaraColors.Canvas,
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = "Rincian Tarif Hemat Berbagi", style = MaterialTheme.typography.titleMedium)
                            Surface(shape = RoundedCornerShape(6.dp), color = NusantaraColors.PrimaryTint) {
                                Text(
                                    text = "Hemat ${quote.discountPct}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NusantaraColors.PrimaryInk,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Tarif Normal GoCar", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = Formatters.rupiah(regularFare),
                                style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.LineThrough),
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Diskon Berbagi Rute (-${quote.discountPct}%)", style = MaterialTheme.typography.bodyMedium, color = NusantaraColors.PrimaryInk)
                            Text(
                                text = "- ${Formatters.rupiah(quote.savingsAmount)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.PrimaryInk,
                            )
                        }
                        HorizontalDivider(color = NusantaraColors.Border)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(text = "Total Tarif GoBareng", style = MaterialTheme.typography.titleMedium)
                                Text(text = "Termasuk perlindungan GoSafe", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = Formatters.rupiah(quote.splitFare),
                                style = MaterialTheme.typography.headlineMedium,
                                color = NusantaraColors.PrimaryInk,
                            )
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = NusantaraColors.SurfaceCard,
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = NusantaraColors.PrimaryInk,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Garansi Tepat Waktu: tambahan perjalanan maksimal +10 menit dari estimasi awal.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NusantaraColors.TextPrimary,
                                )
                            }
                        }
                    }
                }
            } else {
                ErrorStateCard(
                    title = "Koridor Melebihi Batas Waktu",
                    message = quote.reason.orEmpty(),
                )
            }

            DriverProfileCard(
                driver = previewDriver,
                trailingBadge = "Tiba dlm 4 mnt",
            )

            if (errorMessage != null) {
                ErrorStateCard(
                    title = "Gagal Konfirmasi",
                    message = errorMessage.orEmpty(),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
        }

        // Sticky CTA Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 10.dp,
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = spec.maxContentWidthDp.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Button(
                    enabled = quote.eligible && !submitting,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (origin.trim().isEmpty() || destination.trim().isEmpty()) {
                            errorMessage = "Titik jemput dan tujuan wajib diisi."
                            return@Button
                        }
                        errorMessage = null
                        scope.launch {
                            submitting = true
                            val res = repository.confirmGoBarengMatch(
                                origin = origin,
                                destination = destination,
                                regularFare = regularFare,
                                requestedDiscountPct = requestedDiscount,
                                estimatedDetourMin = detourMin,
                                maxSeats = maxSeats,
                                isEvPool = isEvPool,
                            )
                            submitting = false
                            if (res.isSuccess) {
                                onMatchConfirmed()
                            } else {
                                errorMessage = res.exceptionOrNull()?.message ?: "Gagal mencocokkan pool."
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.PrimaryFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = "Konfirmasi & Gabung • ${Formatters.rupiah(quote.splitFare)}",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            }
        }
    }
}

@Composable
private fun CoRiderSeatRow(
    initial: String,
    title: String,
    subtitle: String,
    badge: String,
    highlighted: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) NusantaraColors.PrimaryTint.copy(alpha = 0.5f) else NusantaraColors.SurfaceCard,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        if (highlighted) NusantaraColors.PrimaryFilled else NusantaraColors.TertiaryBlue,
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = initial, style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.labelLarge, color = NusantaraColors.TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = NusantaraColors.TextSecondary)
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (highlighted) NusantaraColors.PrimaryTint else NusantaraColors.Canvas,
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlighted) NusantaraColors.PrimaryInk else NusantaraColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}
