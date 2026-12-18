package com.nusantara.gojekclone.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.PromoVoucher
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.rules.MobilityFeatureRules
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.NetworkBanner
import com.nusantara.gojekclone.ui.components.PaymentMethodSheet
import com.nusantara.gojekclone.ui.components.PromoVoucherSheet
import com.nusantara.gojekclone.ui.components.RouteTimelineCard
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.components.SearchingDriverOverlay
import com.nusantara.gojekclone.ui.components.SheetDragHandle
import com.nusantara.gojekclone.ui.components.paymentMethodIcon
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.delay

@Composable
fun BookingScreen(
    repository: GoJakeRepository,
    initialService: ServiceType,
    initialDestination: String? = null,
    signalState: SignalSnapshot,
    onBack: () -> Unit,
    onTripStarted: () -> Unit,
    onOpenGoBareng: () -> Unit,
    onRedirectOfflineMode: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var origin by remember { mutableStateOf("Stasiun MRT Fatmawati") }
    var destination by remember(initialDestination) {
        mutableStateOf(initialDestination?.takeIf { it.isNotBlank() } ?: "SCBD Tower 2, Jakarta Selatan")
    }
    var editingAddresses by remember { mutableStateOf(false) }
    var selectedService by remember { mutableStateOf(initialService) }
    var evOnly by remember { mutableStateOf(initialService == ServiceType.GOGREEN_EV) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.GOPAY) }
    var selectedPromo by remember { mutableStateOf<PromoVoucher?>(null) }
    var showPaymentSheet by remember { mutableStateOf(false) }
    var showPromoSheet by remember { mutableStateOf(false) }
    var searchingDriver by remember { mutableStateOf(false) }
    var searchStage by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val distanceKm = remember(origin, destination) {
        when {
            destination.contains("MRT", ignoreCase = true) -> 4.2
            destination.contains("Rumah", ignoreCase = true) -> 6.1
            destination.contains("SCBD", ignoreCase = true) -> 7.4
            else -> 6.8
        }
    }
    val goRideFare = SafetyAndOfflineRules.estimateFare(ServiceType.GORIDE, distanceKm)
    val goCarFare = SafetyAndOfflineRules.estimateFare(ServiceType.GOCAR, distanceKm)
    val goGreenFare = SafetyAndOfflineRules.estimateFare(ServiceType.GOGREEN_EV, distanceKm)
    val goBarengFare = (goCarFare * 0.65).toInt() / 1000 * 1000

    val baseActiveFare = when (selectedService) {
        ServiceType.GORIDE -> goRideFare
        ServiceType.GOCAR -> goCarFare
        ServiceType.GOGREEN_EV -> goGreenFare
        ServiceType.GOBARENG -> goBarengFare
    }
    val promoEval = SafetyAndOfflineRules.applyPromo(
        baseFare = baseActiveFare,
        voucher = selectedPromo,
        serviceType = selectedService,
        evOnly = evOnly,
    )
    val activeFare = promoEval.finalFare
    val effectivePromoCode = if (promoEval.eligible && promoEval.discountAmount > 0) selectedPromo?.code else null
    val effectiveDiscount = if (promoEval.eligible) promoEval.discountAmount else 0
    val evCount = MobilityFeatureRules.filterDriversByEv(repository.driverCatalog, true).size

    LaunchedEffect(searchingDriver) {
        if (!searchingDriver) return@LaunchedEffect
        searchStage = 0
        delay(850L)
        searchStage = 1
        delay(850L)
        searchStage = 2
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(500L)
        repository.createTrip(
            origin = origin,
            destination = destination,
            serviceType = selectedService,
            evOnly = evOnly,
            distanceKm = distanceKm,
            customFare = activeFare,
            paymentMethod = paymentMethod,
            promoCode = effectivePromoCode,
            promoDiscount = effectiveDiscount,
        )
        searchingDriver = false
        onTripStarted()
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.Canvas)
            .navigationBarsPadding(),
    ) {
        // Layered Map Hero + Overlapping Rounded Bottom Sheet (SCR-02)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            RouteVectorCanvas(
                plannedCorridor = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR,
                currentPosition = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR.first(),
                deviationKm = 0.0,
                isSosActive = false,
                height = 264.dp,
                topLeftPillText = "${String.format("%.1f", distanceKm)} km",
                showCornerRadius = false,
                bottomOverlayPadding = 42.dp,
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
                        contentDescription = "Kembali ke Beranda",
                        tint = NusantaraColors.TextPrimary,
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 228.dp),
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                color = NusantaraColors.Canvas,
                shadowElevation = 10.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SheetDragHandle()

                    if (signalState.recommendLiteMode || !signalState.isConnected) {
                        NetworkBanner(
                            statusLabel = signalState.quality.label,
                            latencyMs = signalState.latencyMs,
                            onOpenOfflineMode = onRedirectOfflineMode,
                        )
                    }

                    RouteTimelineCard(
                        originLabel = origin,
                        destinationLabel = destination,
                        actionLabel = if (editingAddresses) "Selesai" else "Ubah",
                        onActionClick = { editingAddresses = !editingAddresses },
                        onSwapClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val prevOrigin = origin
                            origin = destination
                            destination = prevOrigin
                        },
                    )

                    AnimatedVisibility(
                        visible = editingAddresses,
                        enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(180)) + fadeOut(tween(150)),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = origin,
                                onValueChange = { origin = it },
                                label = { Text("Titik Jemput") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = destination,
                                onValueChange = { destination = it },
                                label = { Text("Tujuan Akhir") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                // EV Filter Pill Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.EcoTint,
                    border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Eco,
                                contentDescription = null,
                                tint = NusantaraColors.SecondaryTeal,
                            )
                            Column {
                                Text(
                                    text = "Prioritaskan Armada Listrik (EV)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.SecondaryTeal,
                                )
                                Text(
                                    text = "$evCount armada EV siap • hemat ${(distanceKm * 120).toInt()}g CO2",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NusantaraColors.TextPrimary,
                                )
                            }
                        }
                        Switch(
                            checked = evOnly || selectedService == ServiceType.GOGREEN_EV,
                            onCheckedChange = { checked ->
                                evOnly = checked
                                if (checked && selectedService == ServiceType.GOCAR) {
                                    selectedService = ServiceType.GOGREEN_EV
                                }
                            },
                        )
                    }
                }

                Text(text = "Pilih Layanan", style = MaterialTheme.typography.titleMedium)

                RideOptionCard(
                    title = "GoBareng Carpool",
                    subtitle = "Berbagi rute searah • maks +6 mnt",
                    badge = "Hemat 35%",
                    badgeBg = NusantaraColors.InfoTint,
                    badgeFg = NusantaraColors.TertiaryBlue,
                    etaLabel = "18 mnt",
                    priceText = Formatters.rupiah(goBarengFare),
                    strikePrice = Formatters.rupiah(goCarFare),
                    icon = Icons.Filled.Groups,
                    selected = selectedService == ServiceType.GOBARENG,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedService = ServiceType.GOBARENG
                    },
                )

                RideOptionCard(
                    title = "GoGreen EV",
                    subtitle = "Hyundai Ioniq 5 / Electrum EV • Nol Emisi",
                    badge = "Armada Listrik",
                    badgeBg = NusantaraColors.EcoTint,
                    badgeFg = NusantaraColors.SecondaryTeal,
                    etaLabel = "14 mnt",
                    priceText = Formatters.rupiah(goGreenFare),
                    strikePrice = null,
                    icon = Icons.Filled.Eco,
                    selected = selectedService == ServiceType.GOGREEN_EV,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedService = ServiceType.GOGREEN_EV
                        evOnly = true
                    },
                )

                RideOptionCard(
                    title = "GoRide",
                    subtitle = "1 penumpang • cepat di jam sibuk",
                    badge = null,
                    badgeBg = NusantaraColors.SurfaceCard,
                    badgeFg = NusantaraColors.TextSecondary,
                    etaLabel = "11 mnt",
                    priceText = Formatters.rupiah(goRideFare),
                    strikePrice = null,
                    icon = Icons.Filled.TwoWheeler,
                    selected = selectedService == ServiceType.GORIDE,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedService = ServiceType.GORIDE
                    },
                )

                RideOptionCard(
                    title = "GoCar Reguler",
                    subtitle = "1-4 penumpang • perjalanan privat",
                    badge = null,
                    badgeBg = NusantaraColors.SurfaceCard,
                    badgeFg = NusantaraColors.TextSecondary,
                    etaLabel = "15 mnt",
                    priceText = Formatters.rupiah(goCarFare),
                    strikePrice = null,
                    icon = Icons.Filled.DirectionsCar,
                    selected = selectedService == ServiceType.GOCAR,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedService = ServiceType.GOCAR
                    },
                )

                if (errorMessage != null) {
                    ErrorStateCard(
                        title = "Alamat Belum Lengkap",
                        message = errorMessage.orEmpty(),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // Sticky Bottom Checkout Bar: Payment + Promo Selector + CTA
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 10.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HorizontalDivider(thickness = 1.dp, color = NusantaraColors.Border)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showPaymentSheet = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = NusantaraColors.SurfaceCard,
                        border = BorderStroke(1.dp, NusantaraColors.Border),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = paymentMethodIcon(paymentMethod),
                                contentDescription = null,
                                tint = if (paymentMethod == PaymentMethod.GOPAY) NusantaraColors.TertiaryBlue else NusantaraColors.PrimaryFilled,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = paymentMethod.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Ubah metode bayar",
                                tint = NusantaraColors.TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showPromoSheet = true
                        },
                        modifier = Modifier
                            .weight(1.25f)
                            .heightIn(min = 44.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (effectivePromoCode != null) NusantaraColors.PrimaryTint else NusantaraColors.SurfaceCard,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (effectivePromoCode != null) NusantaraColors.PrimaryAccent else NusantaraColors.Border,
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalOffer,
                                contentDescription = null,
                                tint = NusantaraColors.PrimaryFilled,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (effectivePromoCode != null) {
                                    "$effectivePromoCode (-${Formatters.rupiah(effectiveDiscount)})"
                                } else {
                                    "Pakai Promo"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (effectivePromoCode != null) NusantaraColors.PrimaryFilled else NusantaraColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (selectedPromo != null && !promoEval.eligible && promoEval.reason != null) {
                    Text(
                        text = promoEval.reason,
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.WarningText,
                    )
                }

                val degraded = !signalState.isConnected || signalState.recommendLiteMode
                Button(
                    enabled = !searchingDriver,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (origin.trim().isEmpty() || destination.trim().isEmpty()) {
                            errorMessage = "Titik jemput dan tujuan wajib diisi."
                            return@Button
                        }
                        errorMessage = null
                        if (degraded) {
                            onRedirectOfflineMode()
                            return@Button
                        }
                        if (selectedService == ServiceType.GOBARENG) {
                            onOpenGoBareng()
                            return@Button
                        }
                        searchingDriver = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (degraded) NusantaraColors.WarningText else NusantaraColors.PrimaryFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (degraded) {
                                "Lanjutkan via Mode Hemat & SMS 3456"
                            } else {
                                "Pesan ${selectedService.label} • ${Formatters.rupiah(activeFare)}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                        )
                        if (!degraded && effectiveDiscount > 0) {
                            Text(
                                text = Formatters.rupiah(baseActiveFare),
                                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = Color.White.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = NusantaraColors.PrimaryFilled,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(
                        text = "Dilindungi pemantauan rute & GoSafe 24/7",
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.TextSecondary,
                    )
                }
            }
        }
    }

    if (searchingDriver) {
        SearchingDriverOverlay(
            serviceType = selectedService,
            origin = origin,
            destination = destination,
            paymentMethod = paymentMethod,
            finalFare = activeFare,
            stageIndex = searchStage,
            onCancel = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                searchingDriver = false
            },
        )
    }
    }

    if (showPaymentSheet) {
        PaymentMethodSheet(
            selected = paymentMethod,
            onSelect = { chosen ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                paymentMethod = chosen
                showPaymentSheet = false
            },
            onDismiss = { showPaymentSheet = false },
        )
    }

    if (showPromoSheet) {
        PromoVoucherSheet(
            vouchers = SafetyAndOfflineRules.PROMO_CATALOG,
            selectedVoucher = selectedPromo,
            baseFare = baseActiveFare,
            serviceType = selectedService,
            evOnly = evOnly,
            onSelect = { chosen ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedPromo = chosen
                showPromoSheet = false
            },
            onDismiss = { showPromoSheet = false },
        )
    }
}

@Composable
private fun RideOptionCard(
    title: String,
    subtitle: String,
    badge: String?,
    badgeBg: Color,
    badgeFg: Color,
    etaLabel: String,
    priceText: String,
    strikePrice: String?,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val cardBg by animateColorAsState(
        targetValue = if (selected) NusantaraColors.PrimaryTint.copy(alpha = 0.45f) else NusantaraColors.Canvas,
        animationSpec = tween(180),
        label = "rideCardBg",
    )
    val cardBorder by animateColorAsState(
        targetValue = if (selected) NusantaraColors.PrimaryAccent else NusantaraColors.Border,
        animationSpec = tween(180),
        label = "rideCardBorder",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        shadowElevation = if (selected) 2.dp else 0.dp,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = cardBorder,
        ),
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
                    .size(46.dp)
                    .background(if (selected) NusantaraColors.PrimaryTint else NusantaraColors.SurfaceCard, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextPrimary,
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    if (badge != null) {
                        Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
                Text(text = "Est. $etaLabel", style = MaterialTheme.typography.labelSmall, color = NusantaraColors.TextSecondary)
            }

            Column(horizontalAlignment = Alignment.End) {
                if (strikePrice != null) {
                    Text(
                        text = strikePrice,
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                        color = NusantaraColors.TextSecondary,
                    )
                }
                Text(
                    text = priceText,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextPrimary,
                )
            }
        }
    }
}
