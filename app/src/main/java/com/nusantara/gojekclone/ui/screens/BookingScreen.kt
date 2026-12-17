package com.nusantara.gojekclone.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.rules.MobilityFeatureRules
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.NetworkBanner
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun BookingScreen(
    repository: GoJakeRepository,
    initialService: ServiceType,
    signalState: SignalSnapshot,
    onBack: () -> Unit,
    onTripStarted: () -> Unit,
    onOpenGoBareng: () -> Unit,
    onRedirectOfflineMode: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var origin by remember { mutableStateOf("Stasiun MRT Fatmawati") }
    var destination by remember { mutableStateOf("SCBD Tower 2, Jakarta Selatan") }
    var selectedService by remember { mutableStateOf(initialService) }
    var evOnly by remember { mutableStateOf(initialService == ServiceType.GOGREEN_EV) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var bookingInProgress by remember { mutableStateOf(false) }

    val distanceKm = 7.4
    val estimatedFare = SafetyAndOfflineRules.estimateFare(selectedService, distanceKm)
    val currency = NumberFormat.getNumberInstance(Locale("in", "ID"))
    val availableDrivers = MobilityFeatureRules.filterDriversByEv(
        repository.driverCatalog,
        evOnly || selectedService == ServiceType.GOGREEN_EV,
    )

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
            IconButton(
                onClick = onBack,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali ke Beranda",
                    tint = NusantaraColors.TextPrimary,
                )
            }
            Text(
                text = "Pesan Layanan",
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        if (signalState.recommendLiteMode || !signalState.isConnected) {
            NetworkBanner(
                statusLabel = signalState.quality.label,
                latencyMs = signalState.latencyMs,
                onOpenOfflineMode = onRedirectOfflineMode,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = origin,
                onValueChange = { origin = it },
                label = { Text("Titik Jemput") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Tujuan Perjalanan") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(text = "Pilih Layanan", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ServiceType.entries.forEach { svc ->
                    val selected = svc == selectedService
                    FilterChip(
                        selected = selected,
                        onClick = {
                            if (svc == ServiceType.GOBARENG) {
                                onOpenGoBareng()
                            } else {
                                selectedService = svc
                                if (svc == ServiceType.GOGREEN_EV) evOnly = true
                            }
                        },
                        label = {
                            Text(
                                text = svc.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NusantaraColors.PrimaryTint,
                            containerColor = NusantaraColors.SurfaceCard,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = NusantaraColors.Border,
                            selectedBorderColor = NusantaraColors.PrimaryAccent,
                        ),
                    )
                }
            }

            // FR-16 GoGreen EV-Only Fleet Filter
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.EcoTint,
                border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Filter Armada Listrik EV (GoGreen)",
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.SecondaryTeal,
                        )
                        Text(
                            text = "${availableDrivers.size} mitra cocok. Armada EV menghemat ~${(distanceKm * 120).toInt()} g CO2 & menambah Eco-Points.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                    Switch(
                        checked = evOnly || selectedService == ServiceType.GOGREEN_EV,
                        onCheckedChange = { checked ->
                            evOnly = checked
                            if (!checked && selectedService == ServiceType.GOGREEN_EV) {
                                selectedService = ServiceType.GOCAR
                            }
                        },
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.SurfaceCard,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = "Estimasi Tarif (${selectedService.label})", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Rp ${currency.format(estimatedFare)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.PrimaryFilled,
                        )
                    }
                    Text(
                        text = "Estimasi jarak ${String.format("%.1f", distanceKm)} km. GoSafe SOS & deteksi deviasi rute aktif otomatis.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    availableDrivers.firstOrNull()?.let { drv ->
                        Text(
                            text = "Mitra terdekat: ${drv.name} (${drv.vehicleModel}, ${drv.vehicleType}, ${drv.distanceKm} km)",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                }
            }

            if (errorMessage != null) {
                ErrorStateCard(
                    title = "Input Belum Lengkap",
                    message = errorMessage.orEmpty(),
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 8.dp,
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val degraded = !signalState.isConnected || signalState.recommendLiteMode
                Button(
                    enabled = !bookingInProgress,
                    onClick = {
                        if (origin.trim().isEmpty() || destination.trim().isEmpty()) {
                            errorMessage = "Titik jemput dan tujuan wajib diisi."
                            return@Button
                        }
                        errorMessage = null
                        if (degraded) {
                            onRedirectOfflineMode()
                            return@Button
                        }
                        scope.launch {
                            bookingInProgress = true
                            repository.createTrip(
                                origin = origin,
                                destination = destination,
                                serviceType = selectedService,
                                evOnly = evOnly,
                                distanceKm = distanceKm,
                            )
                            bookingInProgress = false
                            onTripStarted()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (degraded) NusantaraColors.WarningText else NusantaraColors.PrimaryFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(
                        text = if (degraded) {
                            "Lanjutkan via Mode Offline & SMS 3456"
                        } else {
                            "Pesan ${selectedService.label} (Rp ${currency.format(estimatedFare)})"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
