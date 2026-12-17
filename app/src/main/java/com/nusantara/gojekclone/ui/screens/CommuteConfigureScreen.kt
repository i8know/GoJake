package com.nusantara.gojekclone.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.CommuteSubscriptionRecord
import com.nusantara.gojekclone.domain.model.CommuteWaypoint
import com.nusantara.gojekclone.domain.rules.MobilityFeatureRules
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun CommuteConfigureScreen(
    repository: GoJakeRepository,
    subscription: CommuteSubscriptionRecord?,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var packageName by remember(subscription?.subId) {
        mutableStateOf(subscription?.packageName ?: "Paket Komuter Prioritas SCBD")
    }
    var scheduleLabel by remember(subscription?.subId) {
        mutableStateOf(subscription?.scheduleLabel ?: "Sen-Jum 07:30 WIB")
    }
    var fareCapText by remember(subscription?.subId) {
        mutableStateOf((subscription?.fixedFareCap ?: 32_000).toString())
    }
    var preferredDriverId by remember(subscription?.subId) {
        mutableStateOf(subscription?.preferredDriverId)
    }

    val waypoints = remember(subscription?.subId) {
        mutableStateListOf<CommuteWaypoint>().apply {
            val initial = subscription?.waypoints.orEmpty()
            if (initial.isNotEmpty()) {
                addAll(initial)
            } else {
                add(CommuteWaypoint("wp-1", 1, "Stasiun MRT Fatmawati", -6.2889, 106.7972, 300))
                add(CommuteWaypoint("wp-2", 2, "SCBD Tower 2", -6.2255, 106.8087, 300))
            }
        }
    }
    var newStopAddress by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val favoriteCandidates = repository.driverCatalog.filter {
        it.rating >= MobilityFeatureRules.FAVORITE_DRIVER_MIN_RATING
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
                    contentDescription = "Kembali ke GoCommute",
                    tint = NusantaraColors.TextPrimary,
                )
            }
            Text(text = "Atur Rute Multi-Stop & Driver", style = MaterialTheme.typography.headlineSmall)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = packageName,
                onValueChange = { packageName = it },
                label = { Text("Nama Paket Komuter") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = scheduleLabel,
                onValueChange = { scheduleLabel = it },
                label = { Text("Jadwal Rutin") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = fareCapText,
                onValueChange = { input -> fareCapText = input.filter { it.isDigit() }.take(7) },
                label = { Text("Batas Tarif Anti-Surge (Rp)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Titik Singgah (${waypoints.size}/${MobilityFeatureRules.MAX_MULTI_STOP_WAYPOINTS})",
                style = MaterialTheme.typography.titleMedium,
            )

            waypoints.forEachIndexed { idx, wp ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.SurfaceCard,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Titik ${idx + 1}: ${wp.addressLabel}", style = MaterialTheme.typography.bodyMedium, color = NusantaraColors.TextPrimary)
                            Text(text = "Batas tunggu ${wp.waitLimitSec / 60} menit", style = MaterialTheme.typography.bodySmall)
                        }
                        if (waypoints.size > 1) {
                            IconButton(
                                onClick = { waypoints.removeAt(idx) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Hapus titik ${wp.addressLabel}",
                                    tint = NusantaraColors.AlertRedFilled,
                                )
                            }
                        }
                    }
                }
            }

            if (waypoints.size < MobilityFeatureRules.MAX_MULTI_STOP_WAYPOINTS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newStopAddress,
                        onValueChange = { newStopAddress = it },
                        label = { Text("Tambah alamat singgah") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = {
                            if (newStopAddress.trim().isNotEmpty()) {
                                waypoints.add(
                                    CommuteWaypoint(
                                        stopId = UUID.randomUUID().toString(),
                                        sequenceOrder = waypoints.size + 1,
                                        addressLabel = newStopAddress.trim(),
                                        lat = -6.2441,
                                        lng = 106.8005,
                                        waitLimitSec = 300,
                                    ),
                                )
                                newStopAddress = ""
                                errorMessage = null
                            }
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah titik singgah")
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Mitra Favorit Rating 5.0 (Prioritas 10 Detik)", style = MaterialTheme.typography.titleMedium)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                favoriteCandidates.forEach { driver ->
                    val selected = preferredDriverId == driver.driverId
                    FilterChip(
                        selected = selected,
                        onClick = { preferredDriverId = if (selected) null else driver.driverId },
                        label = {
                            Text(
                                text = "${driver.name} (${driver.rating}, ${driver.vehicleModel}, ${driver.distanceKm} km)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextPrimary,
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NusantaraColors.PrimaryTint,
                            containerColor = NusantaraColors.SurfaceCard,
                        ),
                    )
                }
            }

            if (errorMessage != null) {
                ErrorStateCard(
                    title = "Konfigurasi Belum Valid",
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
                Button(
                    onClick = {
                        val cap = fareCapText.toIntOrNull() ?: 32_000
                        scope.launch {
                            val res = repository.saveCommuteConfiguration(
                                packageName = packageName,
                                scheduleLabel = scheduleLabel,
                                fixedFareCap = cap,
                                preferredDriverId = preferredDriverId,
                                waypoints = waypoints.toList(),
                            )
                            if (res.ok) {
                                onBack()
                            } else {
                                errorMessage = res.errorMessage
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.PrimaryFilled,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Simpan Konfigurasi GoCommute", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
