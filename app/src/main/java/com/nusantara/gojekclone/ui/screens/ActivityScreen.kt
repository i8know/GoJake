package com.nusantara.gojekclone.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.model.VehiclePower
import com.nusantara.gojekclone.domain.rules.TripControlAndMissionRules
import com.nusantara.gojekclone.domain.rules.TripHistoryRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.DriverProfileCard
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.ReceiptDashedDivider
import com.nusantara.gojekclone.ui.components.RouteTimelineCard
import com.nusantara.gojekclone.ui.components.paymentMethodIcon
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun ActivityScreen(
    trips: List<TripRecord>,
    onBack: () -> Unit,
    onRebook: (ServiceType, String) -> Unit,
    onOpenGoBareng: () -> Unit,
    onOpenHelpCenter: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val spec = rememberResponsiveSpec()
    var selectedFilter by remember { mutableStateOf<ServiceType?>(null) }
    var selectedPaymentFilter by remember { mutableStateOf<PaymentMethod?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedTrip by remember { mutableStateOf<TripRecord?>(null) }

    val filteredTrips = remember(trips, selectedFilter, selectedPaymentFilter, searchQuery) {
        TripHistoryRules.filterTrips(
            trips = trips,
            serviceFilter = selectedFilter,
            paymentFilter = selectedPaymentFilter,
            query = searchQuery,
        )
    }
    val stats = remember(filteredTrips) {
        TripHistoryRules.computeStats(filteredTrips)
    }
    val co2SavedKg = remember(filteredTrips) {
        val grams = filteredTrips.sumOf { trip ->
            when (trip.vehiclePower) {
                VehiclePower.EV -> (trip.distanceKm * 120.0).toInt()
                VehiclePower.CARPOOL -> (trip.distanceKm * 80.0).toInt()
                VehiclePower.ICE -> 0
            }
        }
        grams / 1000.0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AppTopBar(title = "Riwayat Perjalanan", onBack = onBack)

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Expense & Mobility Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NusantaraColors.Canvas,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "TOTAL PENGELUARAN",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.TextSecondary,
                            )
                            Text(
                                text = Formatters.rupiah(stats.totalSpent),
                                style = MaterialTheme.typography.headlineSmall,
                                color = NusantaraColors.TextPrimary,
                            )
                        }
                        Surface(shape = RoundedCornerShape(999.dp), color = NusantaraColors.PrimaryTint) {
                            Text(
                                text = "${stats.tripCount} Trip Selesai",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.PrimaryInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }

                    HorizontalDivider(color = NusantaraColors.Border)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        HistoryStatColumn(
                            label = "Jarak Tempuh",
                            value = "${String.format("%.1f", stats.totalDistanceKm)} km",
                            valueColor = NusantaraColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        HistoryStatColumn(
                            label = "Hemat Promo",
                            value = Formatters.rupiah(stats.totalPromoSavings),
                            valueColor = NusantaraColors.PrimaryInk,
                            modifier = Modifier.weight(1.1f),
                        )
                        HistoryStatColumn(
                            label = "Hemat CO2",
                            value = "${String.format("%.2f", co2SavedKg)} kg",
                            valueColor = NusantaraColors.SecondaryInk,
                            modifier = Modifier.weight(0.95f),
                        )
                    }
                }
            }

            // Fast Search Field (Destination, Driver Name, Plate, or Promo Code)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari tujuan, nama mitra, atau plat...", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = NusantaraColors.PrimaryInk,
                        modifier = Modifier.size(19.dp),
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Hapus pencarian riwayat",
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NusantaraColors.PrimaryFilled,
                    unfocusedBorderColor = NusantaraColors.Border,
                    focusedContainerColor = NusantaraColors.Canvas,
                    unfocusedContainerColor = NusantaraColors.Canvas,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            // Service Filter Chips
            val filters: List<Pair<ServiceType?, String>> = listOf(
                null to "Semua",
                ServiceType.GORIDE to "GoRide",
                ServiceType.GOCAR to "GoCar",
                ServiceType.GOGREEN_EV to "GoGreen EV",
                ServiceType.GOBARENG to "GoBareng",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filters.forEach { (svc, label) ->
                    val selected = selectedFilter == svc
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedFilter = svc
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                            )
                        },
                        modifier = Modifier.heightIn(min = 42.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NusantaraColors.PrimaryTint,
                            containerColor = NusantaraColors.Canvas,
                        ),
                    )
                }
            }

            // Payment Method Filter Chips
            val payFilters: List<Pair<PaymentMethod?, String>> = listOf(
                null to "Semua Bayar",
                PaymentMethod.GOPAY to "GoPay",
                PaymentMethod.QRIS to "QRIS",
                PaymentMethod.CASH to "Tunai",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                payFilters.forEach { (method, label) ->
                    val selected = selectedPaymentFilter == method
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedPaymentFilter = method
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) NusantaraColors.TertiaryBlue else NusantaraColors.TextSecondary,
                            )
                        },
                        modifier = Modifier.heightIn(min = 38.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NusantaraColors.InfoTint,
                            containerColor = NusantaraColors.Canvas,
                        ),
                    )
                }
            }

            if (filteredTrips.isEmpty()) {
                val hasActiveFilter = selectedFilter != null || selectedPaymentFilter != null || searchQuery.isNotBlank()
                EmptyStateCard(
                    title = if (hasActiveFilter) "Tidak Ada Riwayat yang Cocok" else "Belum Ada Riwayat Perjalanan",
                    description = if (hasActiveFilter) {
                        "Coba ubah kata kunci pencarian atau reset filter layanan dan metode pembayaran."
                    } else {
                        "Selesaikan satu perjalanan untuk melihat struk lengkap dan memesan ulang rute dengan 1 ketukan."
                    },
                    actionLabel = if (hasActiveFilter) "Reset Semua Filter" else "Kembali ke Beranda",
                    onAction = {
                        if (hasActiveFilter) {
                            selectedFilter = null
                            selectedPaymentFilter = null
                            searchQuery = ""
                        } else {
                            onBack()
                        }
                    },
                )
            } else {
                filteredTrips.forEach { trip ->
                    TripHistoryCard(
                        trip = trip,
                        onOpenReceipt = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            inspectedTrip = trip
                        },
                        onRebook = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (trip.serviceType == ServiceType.GOBARENG) {
                                onOpenGoBareng()
                            } else {
                                onRebook(trip.serviceType, trip.destinationLabel)
                            }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
        }
    }

    val receiptTrip = inspectedTrip
    if (receiptTrip != null) {
        TripReceiptBottomSheet(
            trip = receiptTrip,
            onDismiss = { inspectedTrip = null },
            onShareReceipt = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                val receiptText = TripControlAndMissionRules.formatReceiptForShare(
                    trip = receiptTrip,
                    dateText = Formatters.tripDate(receiptTrip.createdAtEpochMs),
                )
                NativeIntents.shareTripReceipt(
                    context = context,
                    subject = "Struk GoJake ${receiptTrip.serviceType.label}",
                    receiptText = receiptText,
                )
            },
            onOpenHelp = {
                inspectedTrip = null
                onOpenHelpCenter()
            },
            onRebook = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                inspectedTrip = null
                if (receiptTrip.serviceType == ServiceType.GOBARENG) {
                    onOpenGoBareng()
                } else {
                    onRebook(receiptTrip.serviceType, receiptTrip.destinationLabel)
                }
            },
        )
    }
}

@Composable
private fun HistoryStatColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = NusantaraColors.TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TripHistoryCard(
    trip: TripRecord,
    onOpenReceipt: () -> Unit,
    onRebook: () -> Unit,
) {
    val (svcIcon, svcTint, svcColor) = when (trip.serviceType) {
        ServiceType.GORIDE -> Triple(Icons.Filled.TwoWheeler, NusantaraColors.PrimaryTint, NusantaraColors.PrimaryFilled)
        ServiceType.GOCAR -> Triple(Icons.Filled.DirectionsCar, NusantaraColors.PrimaryTint, NusantaraColors.PrimaryFilled)
        ServiceType.GOGREEN_EV -> Triple(Icons.Filled.Eco, NusantaraColors.EcoTint, NusantaraColors.SecondaryTeal)
        ServiceType.GOBARENG -> Triple(Icons.Filled.Groups, NusantaraColors.InfoTint, NusantaraColors.TertiaryBlue)
    }

    Surface(
        onClick = onOpenReceipt,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = NusantaraColors.Canvas,
        border = BorderStroke(1.dp, NusantaraColors.Border),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(svcTint, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(imageVector = svcIcon, contentDescription = null, tint = svcColor, modifier = Modifier.size(22.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(text = trip.serviceType.label, style = MaterialTheme.typography.titleMedium)
                        Surface(shape = RoundedCornerShape(6.dp), color = NusantaraColors.PrimaryTint) {
                            Text(
                                text = "Selesai",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.PrimaryInk,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = "${Formatters.tripDate(trip.createdAtEpochMs)} • ${String.format("%.1f", trip.distanceKm)} km",
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.TextSecondary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.rupiah(trip.finalFare),
                        style = MaterialTheme.typography.titleMedium,
                        color = NusantaraColors.TextPrimary,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = paymentMethodIcon(trip.paymentMethod),
                            contentDescription = null,
                            tint = NusantaraColors.TextSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = trip.paymentMethod.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.TextSecondary,
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = NusantaraColors.SurfaceCard,
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "${trip.originLabel} ke ${trip.destinationLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NusantaraColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val meta = buildString {
                        append("${trip.driver.name} (${trip.driver.vehiclePlate})")
                        if (trip.promoCode != null && trip.promoDiscount > 0) {
                            append(" • Promo ${trip.promoCode} (-${Formatters.rupiah(trip.promoDiscount)})")
                        }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (trip.promoDiscount > 0) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenReceipt,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = NusantaraColors.TextPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(text = "Struk", style = MaterialTheme.typography.labelMedium, color = NusantaraColors.TextPrimary)
                }

                Button(
                    onClick = onRebook,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.PrimaryFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(text = "Pesan Lagi", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TripReceiptBottomSheet(
    trip: TripRecord,
    onDismiss: () -> Unit,
    onShareReceipt: () -> Unit,
    onOpenHelp: () -> Unit,
    onRebook: () -> Unit,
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
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(text = "Struk Perjalanan", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "${trip.serviceType.label} • ${Formatters.tripDate(trip.createdAtEpochMs)}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Surface(shape = RoundedCornerShape(999.dp), color = NusantaraColors.InfoTint) {
                    Text(
                        text = trip.paymentMethod.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.TertiaryInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            RouteTimelineCard(
                originLabel = trip.originLabel,
                destinationLabel = trip.destinationLabel,
            )

            DriverProfileCard(driver = trip.driver)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.SurfaceCard,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val subtotal = trip.finalFare + trip.promoDiscount
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Tarif (${String.format("%.1f", trip.distanceKm)} km)", style = MaterialTheme.typography.bodyMedium)
                        Text(text = Formatters.rupiah(subtotal), style = MaterialTheme.typography.labelLarge)
                    }
                    if (trip.promoDiscount > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "Promo ${trip.promoCode.orEmpty()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NusantaraColors.PrimaryInk,
                            )
                            Text(
                                text = "- ${Formatters.rupiah(trip.promoDiscount)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.PrimaryInk,
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Perlindungan GoSafe", style = MaterialTheme.typography.bodyMedium)
                        Text(text = "Termasuk", style = MaterialTheme.typography.labelMedium, color = NusantaraColors.PrimaryInk)
                    }
                    ReceiptDashedDivider(modifier = Modifier.padding(vertical = 2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "Total Dibayar", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = Formatters.rupiah(trip.finalFare),
                            style = MaterialTheme.typography.headlineSmall,
                            color = NusantaraColors.PrimaryInk,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onShareReceipt,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, NusantaraColors.TertiaryBlue),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = NusantaraColors.TertiaryInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(
                        text = "Bagikan Struk",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.TertiaryInk,
                    )
                }

                Button(
                    onClick = onRebook,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.PrimaryFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(text = "Pesan Lagi", style = MaterialTheme.typography.labelLarge)
                }
            }

            OutlinedButton(
                onClick = onOpenHelp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Icon(
                    imageVector = Icons.Filled.SupportAgent,
                    contentDescription = null,
                    tint = NusantaraColors.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text(
                    text = "Laporkan Kendala Perjalanan Ini",
                    style = MaterialTheme.typography.labelLarge,
                    color = NusantaraColors.TextPrimary,
                )
            }
        }
    }
}
