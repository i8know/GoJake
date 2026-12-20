package com.nusantara.gojekclone.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.PromoVoucher
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.rules.GoPayWalletRules
import com.nusantara.gojekclone.domain.rules.JakartaPlace
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.domain.rules.MobilityFeatureRules
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.domain.rules.SafetyPinAndTipRules
import com.nusantara.gojekclone.ui.components.AnimatedRupiahText
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.NetworkBanner
import com.nusantara.gojekclone.ui.components.PaymentMethodSheet
import com.nusantara.gojekclone.ui.components.PlacePickerSheet
import com.nusantara.gojekclone.ui.components.PromoVoucherSheet
import com.nusantara.gojekclone.ui.components.RouteTimelineCard
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.components.SearchingDriverOverlay
import com.nusantara.gojekclone.ui.components.SheetDragHandle
import com.nusantara.gojekclone.ui.components.paymentMethodIcon
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.components.tactilePressScale
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BookingScreen(
    repository: GoJakeRepository,
    initialService: ServiceType,
    initialDestination: String? = null,
    initialPromoCode: String? = null,
    goPayBalance: Int = GoPayWalletRules.DEFAULT_INITIAL_BALANCE,
    recentPlaceLabels: List<String> = emptyList(),
    favoriteDriverIds: Set<String> = emptySet(),
    signalState: SignalSnapshot,
    onBack: () -> Unit,
    onTripStarted: () -> Unit,
    onOpenGoBareng: () -> Unit,
    onOpenGoPay: () -> Unit,
    onRedirectOfflineMode: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val spec = rememberResponsiveSpec()
    val hPad = spec.horizontalPaddingDp.dp
    val mapHeroHeight = spec.bookingMapHeightDp.dp
    val sheetOverlapTop = (spec.bookingMapHeightDp - 34).coerceAtLeast(136).dp
    val prefilledPromo = remember(initialPromoCode) {
        SafetyAndOfflineRules.findPromoByCode(initialPromoCode.orEmpty())
    }
    var originPlace by remember { mutableStateOf(JakartaPlaces.DEFAULT_ORIGIN) }
    var stopoverPlace by remember { mutableStateOf<JakartaPlace?>(null) }
    var destinationPlace by remember(initialDestination) {
        mutableStateOf(JakartaPlaces.resolveOrDefault(initialDestination, JakartaPlaces.DEFAULT_DESTINATION))
    }
    var pickingSlot by remember { mutableStateOf<String?>(null) } // "origin" | "stopover" | "destination"
    var pinTargetSlot by remember { mutableStateOf("destination") } // "origin" | "destination"
    var scheduledSlot by remember { mutableStateOf<String?>(null) }
    var showScheduleSheet by remember { mutableStateOf(false) }
    var selectedService by remember(initialService, prefilledPromo) {
        mutableStateOf(
            if (prefilledPromo?.evOnly == true) ServiceType.GOGREEN_EV else initialService,
        )
    }
    var evOnly by remember(initialService, prefilledPromo) {
        mutableStateOf(initialService == ServiceType.GOGREEN_EV || prefilledPromo?.evOnly == true)
    }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.GOPAY) }
    var selectedPromo by remember(prefilledPromo) { mutableStateOf<PromoVoucher?>(prefilledPromo) }
    var showPaymentSheet by remember { mutableStateOf(false) }
    var showPromoSheet by remember { mutableStateOf(false) }
    var searchingDriver by remember { mutableStateOf(false) }
    var searchStage by remember { mutableIntStateOf(0) }
    var pickupNote by remember { mutableStateOf("") }
    var preferredFavDriver by remember { mutableStateOf<DriverInfo?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val favoriteDrivers = remember(favoriteDriverIds) {
        repository.driverCatalog.filter { it.driverId in favoriteDriverIds }
    }

    val origin = originPlace.name
    val destination = destinationPlace.name
    val dynamicCorridor = remember(originPlace.coords, stopoverPlace?.coords, destinationPlace.coords) {
        JakartaPlaces.buildMultiStopCorridor(originPlace.coords, stopoverPlace?.coords, destinationPlace.coords)
    }
    val distanceKm = remember(originPlace.coords, stopoverPlace?.coords, destinationPlace.coords) {
        JakartaPlaces.estimateMultiStopDistanceKm(originPlace.coords, stopoverPlace?.coords, destinationPlace.coords)
    }
    val stopoverSurcharge = if (stopoverPlace != null) JakartaPlaces.MULTI_STOP_FEE else 0
    val goRideFare = SafetyAndOfflineRules.estimateFare(ServiceType.GORIDE, distanceKm) + stopoverSurcharge
    val goCarFare = SafetyAndOfflineRules.estimateFare(ServiceType.GOCAR, distanceKm) + stopoverSurcharge
    val goGreenFare = SafetyAndOfflineRules.estimateFare(ServiceType.GOGREEN_EV, distanceKm) + stopoverSurcharge
    val goBarengFare = ((goCarFare - stopoverSurcharge) * 0.65).toInt() / 1000 * 1000

    val rideEta = JakartaPlaces.estimateEtaMinutes(distanceKm, ServiceType.GORIDE)
    val carEta = JakartaPlaces.estimateEtaMinutes(distanceKm, ServiceType.GOCAR)
    val evEta = JakartaPlaces.estimateEtaMinutes(distanceKm, ServiceType.GOGREEN_EV)
    val barengEta = JakartaPlaces.estimateEtaMinutes(distanceKm, ServiceType.GOBARENG)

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
            preferredDriver = preferredFavDriver,
            paymentMethod = paymentMethod,
            promoCode = effectivePromoCode,
            promoDiscount = effectiveDiscount,
            pickupNote = pickupNote,
            scheduledLabel = scheduledSlot,
            stopoverLabel = stopoverPlace?.name,
        )
        searchingDriver = false
        onTripStarted()
    }

    val mapHeroBlock: @Composable (Boolean) -> Unit = { fillHeight ->
        Box(modifier = if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth()) {
            RouteVectorCanvas(
                plannedCorridor = dynamicCorridor,
                currentPosition = originPlace.coords,
                deviationKm = 0.0,
                isSosActive = false,
                height = if (fillHeight) null else mapHeroHeight,
                topLeftPillText = "${String.format("%.1f", distanceKm)} km",
                showCornerRadius = false,
                bottomOverlayPadding = if (fillHeight) 14.dp else 42.dp,
                useLiteCanvas = signalState.recommendLiteMode || !signalState.isConnected,
                hasFloatingBackButton = true,
                stopoverPoint = stopoverPlace?.coords,
                onMapTap = { tappedCoords ->
                    val pinned = JakartaPlaces.placeFromMapTap(tappedCoords)
                    if (pinTargetSlot == "origin") {
                        originPlace = pinned
                    } else {
                        destinationPlace = pinned
                    }
                    repository.recordRecentPlace(pinned.name)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (pinTargetSlot == "origin") {
                                "Titik jemput dipindah ke ${pinned.name}"
                            } else {
                                "Tujuan dipindah ke ${pinned.name}"
                            },
                        )
                    }
                },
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
        }
    }

    val bookingFormColumn: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = hPad, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!spec.useSplitMapLayout) {
                SheetDragHandle()
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }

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
                        stopoverLabel = stopoverPlace?.name,
                        actionLabel = "Cari",
                        onActionClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingSlot = "destination"
                        },
                        onOriginClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingSlot = "origin"
                        },
                        onStopoverClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingSlot = "stopover"
                        },
                        onClearStopover = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            stopoverPlace = null
                        },
                        onDestinationClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingSlot = "destination"
                        },
                        onSwapClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val prevOrigin = originPlace
                            originPlace = destinationPlace
                            destinationPlace = prevOrigin
                        },
                    )

                    // Quick Route Modifiers: Schedule Ride, +Stopover, & OSM Tap-to-Pin Target
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = scheduledSlot != null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showScheduleSheet = true
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = if (scheduledSlot != null) NusantaraColors.TertiaryBlue else NusantaraColors.TextSecondary,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = scheduledSlot ?: "Berangkat Sekarang",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (scheduledSlot != null) NusantaraColors.TertiaryBlue else NusantaraColors.TextPrimary,
                                )
                            },
                            modifier = Modifier.heightIn(min = 38.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NusantaraColors.InfoTint,
                                containerColor = NusantaraColors.SurfaceCard,
                            ),
                        )

                        FilterChip(
                            selected = stopoverPlace != null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pickingSlot = "stopover"
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.AddLocationAlt,
                                    contentDescription = null,
                                    tint = if (stopoverPlace != null) NusantaraColors.TertiaryBlue else NusantaraColors.PrimaryFilled,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = if (stopoverPlace != null) "Ubah Singgah (+4rb)" else "+ Tambah Singgah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (stopoverPlace != null) NusantaraColors.TertiaryBlue else NusantaraColors.PrimaryFilled,
                                )
                            },
                            modifier = Modifier.heightIn(min = 38.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NusantaraColors.InfoTint,
                                containerColor = NusantaraColors.PrimaryTint.copy(alpha = 0.55f),
                            ),
                        )

                        FilterChip(
                            selected = true,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pinTargetSlot = if (pinTargetSlot == "destination") "origin" else "destination"
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (pinTargetSlot == "origin") {
                                            "Ketuk peta di atas untuk mengatur Titik Jemput."
                                        } else {
                                            "Ketuk peta di atas untuk mengatur Tujuan Akhir."
                                        },
                                    )
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.PinDrop,
                                    contentDescription = null,
                                    tint = NusantaraColors.SecondaryInk,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = if (pinTargetSlot == "origin") "Pin Peta: Jemput" else "Pin Peta: Tujuan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NusantaraColors.SecondaryInk,
                                )
                            },
                            modifier = Modifier.heightIn(min = 38.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NusantaraColors.EcoTint,
                                containerColor = NusantaraColors.SurfaceCard,
                            ),
                        )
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
                                tint = NusantaraColors.SecondaryInk,
                            )
                            Column {
                                Text(
                                    text = "Prioritaskan Armada Listrik (EV)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.SecondaryInk,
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

                if (favoriteDrivers.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Prioritaskan Mitra Favorit (Opsional)",
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.TextPrimary,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            favoriteDrivers.forEach { fav ->
                                val selected = preferredFavDriver?.driverId == fav.driverId
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        preferredFavDriver = if (selected) null else fav
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = if (selected) NusantaraColors.AlertRedFilled else NusantaraColors.TextSecondary,
                                            modifier = Modifier.size(15.dp),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = "${fav.name.substringBefore(" ")} (${fav.serviceTier})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextPrimary,
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 38.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NusantaraColors.PrimaryTint,
                                        containerColor = NusantaraColors.SurfaceCard,
                                    ),
                                )
                            }
                        }
                    }
                }

                Text(text = "Pilih Layanan", style = MaterialTheme.typography.titleMedium)

                RideOptionCard(
                    title = "GoBareng Carpool",
                    subtitle = "Berbagi rute searah • maks +6 mnt",
                    badge = "Hemat 35%",
                    badgeBg = NusantaraColors.InfoTint,
                    badgeFg = NusantaraColors.TertiaryBlue,
                    etaLabel = "$barengEta mnt",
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
                    etaLabel = "$evEta mnt",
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
                    etaLabel = "$rideEta mnt",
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
                    etaLabel = "$carEta mnt",
                    priceText = Formatters.rupiah(goCarFare),
                    strikePrice = null,
                    icon = Icons.Filled.DirectionsCar,
                    selected = selectedService == ServiceType.GOCAR,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedService = ServiceType.GOCAR
                    },
                )

                // Pickup Note for Driver (Optional)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.SurfaceCard,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EditNote,
                                contentDescription = null,
                                tint = NusantaraColors.PrimaryInk,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Catatan Penjemputan (Opsional)",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.TextPrimary,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SafetyPinAndTipRules.PICKUP_NOTE_PRESETS.forEach { preset ->
                                val selected = pickupNote.equals(preset, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        pickupNote = if (selected) "" else preset
                                    },
                                    label = {
                                        Text(
                                            text = preset,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 38.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NusantaraColors.PrimaryTint,
                                        containerColor = NusantaraColors.Canvas,
                                    ),
                                )
                            }
                        }
                        OutlinedTextField(
                            value = pickupNote,
                            onValueChange = { raw ->
                                if (raw.length <= SafetyPinAndTipRules.MAX_PICKUP_NOTE_LEN) {
                                    pickupNote = raw
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "Mis. pakai jaket biru di pintu utara...",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            supportingText = {
                                Text(
                                    text = "${pickupNote.length}/${SafetyPinAndTipRules.MAX_PICKUP_NOTE_LEN} karakter",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                if (errorMessage != null) {
                    ErrorStateCard(
                        title = "Alamat Belum Lengkap",
                        message = errorMessage.orEmpty(),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
        }
    }

    val stickyCheckoutBar: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 10.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = hPad, vertical = 10.dp),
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
                                tint = NusantaraColors.PrimaryInk,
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
                val goPayInsufficient = paymentMethod == PaymentMethod.GOPAY &&
                    selectedService != ServiceType.GOBARENG &&
                    !GoPayWalletRules.canPayWithGoPay(goPayBalance, activeFare)
                if (goPayInsufficient) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = NusantaraColors.WarningBg,
                        border = BorderStroke(1.dp, NusantaraColors.WarningBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Saldo GoPay (${Formatters.rupiah(goPayBalance)}) kurang dari tarif.",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.WarningText,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                onClick = onOpenGoPay,
                                shape = RoundedCornerShape(999.dp),
                                color = NusantaraColors.TertiaryBlue,
                            ) {
                                Text(
                                    text = "Isi Saldo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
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
                        if (goPayInsufficient) {
                            onOpenGoPay()
                            return@Button
                        }
                        searchingDriver = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            degraded -> NusantaraColors.WarningText
                            goPayInsufficient -> NusantaraColors.TertiaryBlue
                            else -> NusantaraColors.PrimaryFilled
                        },
                        contentColor = Color.White,
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        when {
                            degraded -> Text(
                                text = "Lanjutkan via Mode Hemat & SMS 3456",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            goPayInsufficient -> Text(
                                text = "Isi Saldo GoPay untuk Melanjutkan",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            else -> {
                                val actionPrefix = if (scheduledSlot != null) "Jadwalkan" else "Pesan"
                                Text(
                                    text = "$actionPrefix ${selectedService.label} •",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                AnimatedRupiahText(
                                    amount = activeFare,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                            }
                        }
                        if (!degraded && !goPayInsufficient && effectiveDiscount > 0) {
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
                        tint = NusantaraColors.PrimaryInk,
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
                    mapHeroBlock(true)
                }
                VerticalDivider(thickness = 1.dp, color = NusantaraColors.Border)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding(),
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        bookingFormColumn()
                    }
                    stickyCheckoutBar()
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
                    mapHeroBlock(false)
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = sheetOverlapTop),
                        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                        color = NusantaraColors.Canvas,
                        shadowElevation = 10.dp,
                    ) {
                        bookingFormColumn()
                    }
                }
                stickyCheckoutBar()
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

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 148.dp),
    )
    }

    if (showPaymentSheet) {
        PaymentMethodSheet(
            selected = paymentMethod,
            goPayBalance = goPayBalance,
            requiredFare = activeFare,
            onSelect = { chosen ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                paymentMethod = chosen
                showPaymentSheet = false
            },
            onOpenGoPayTopUp = {
                showPaymentSheet = false
                onOpenGoPay()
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

    val activeSlot = pickingSlot
    if (activeSlot != null) {
        val isOrigin = activeSlot == "origin"
        val isStopover = activeSlot == "stopover"
        PlacePickerSheet(
            title = when {
                isOrigin -> "Pilih Titik Jemput"
                isStopover -> "Pilih Titik Singgah (+Rp 4.000)"
                else -> "Pilih Tujuan Akhir"
            },
            placeholder = when {
                isOrigin -> "Cari stasiun, kantor, atau perumahan..."
                isStopover -> "Cari tempat mampir searah rute..."
                else -> "Cari SCBD, Blok M, Gambir, Bandara..."
            },
            referenceCoords = if (isOrigin) destinationPlace.coords else originPlace.coords,
            recentPlaceLabels = recentPlaceLabels,
            onSelectPlace = { chosen ->
                when {
                    isOrigin -> originPlace = chosen
                    isStopover -> stopoverPlace = chosen
                    else -> destinationPlace = chosen
                }
                repository.recordRecentPlace(chosen.name)
                pickingSlot = null
            },
            onDismiss = { pickingSlot = null },
        )
    }

    if (showScheduleSheet) {
        ScheduleRideBottomSheet(
            selectedSlot = scheduledSlot,
            onSelectSlot = { chosen ->
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                scheduledSlot = chosen
                showScheduleSheet = false
            },
            onDismiss = { showScheduleSheet = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleRideBottomSheet(
    selectedSlot: String?,
    onSelectSlot: (String?) -> Unit,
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
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = "Waktu Penjemputan", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Pesan untuk berangkat sekarang atau jadwalkan penjemputan tanpa khawatir kehabisan mitra.",
                style = MaterialTheme.typography.bodySmall,
            )

            val options: List<Pair<String?, String>> = listOf(null to "Berangkat Sekarang (Instan)") +
                JakartaPlaces.SCHEDULE_SLOTS.map { it to it }

            options.forEach { (slotValue, label) ->
                val active = selectedSlot == slotValue
                Surface(
                    onClick = { onSelectSlot(slotValue) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) NusantaraColors.InfoTint.copy(alpha = 0.65f) else NusantaraColors.SurfaceCard,
                    border = BorderStroke(
                        width = if (active) 1.5.dp else 1.dp,
                        color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.Border,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) NusantaraColors.TertiaryBlue else NusantaraColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        if (active) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Jadwal terpilih",
                                tint = NusantaraColors.TertiaryInk,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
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
        modifier = Modifier
            .fillMaxWidth()
            .tactilePressScale(0.985f),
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
