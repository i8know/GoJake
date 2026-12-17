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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.SignalCellularConnectedNoInternet0Bar
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.OfflineOrderItem
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.model.SyncState
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun OfflineModeScreen(
    repository: GoJakeRepository,
    signalState: SignalSnapshot,
    queueItems: List<OfflineOrderItem>,
    onBack: () -> Unit,
    onRequireLoginForSync: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currency = NumberFormat.getNumberInstance(Locale("in", "ID"))

    var origin by remember { mutableStateOf("Stasiun Sudirman Gate Barat") }
    var destination by remember { mutableStateOf("Kantor SCBD Tower 2") }
    var selectedService by remember { mutableStateOf(ServiceType.GORIDE) }
    var activeToken by remember { mutableStateOf("OFF-${UUID.randomUUID().toString().take(8).uppercase()}") }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var errorNotice by remember { mutableStateOf<String?>(null) }

    val goRideFare = SafetyAndOfflineRules.estimateFare(ServiceType.GORIDE, 5.2)
    val goCarFare = SafetyAndOfflineRules.estimateFare(ServiceType.GOCAR, 5.2)
    val previewSms = SafetyAndOfflineRules.buildSmsFallbackBody(
        orderId = "BOOK",
        serviceType = selectedService,
        origin = origin,
        destination = destination,
        idempotencyToken = activeToken,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NusantaraColors.Canvas)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = NusantaraColors.TextPrimary,
                )
            }
            Text(text = "Mode Sinyal Lemah", style = MaterialTheme.typography.headlineSmall)
        }

        // Amber Low-Signal Info Banner (SCR-12)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NusantaraColors.WarningBg)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.SignalCellularConnectedNoInternet0Bar,
                contentDescription = null,
                tint = NusantaraColors.WarningText,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mode Hemat Kuota Aktif (${signalState.quality.label})",
                    style = MaterialTheme.typography.labelLarge,
                    color = NusantaraColors.WarningText,
                )
                Text(
                    text = "Peta visual dinonaktifkan agar pemesanan tetap cepat pada jaringan lemah.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NusantaraColors.WarningText,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Fast Low-Data Route Card (SCR-12)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NusantaraColors.Canvas,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "Rute Cepat Hemat Data", style = MaterialTheme.typography.titleMedium)
                        Surface(shape = RoundedCornerShape(6.dp), color = NusantaraColors.SurfaceCard) {
                            Text(
                                text = "Teks Ringkas",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = origin,
                        onValueChange = { origin = it },
                        label = { Text("Titik Jemput Anda") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = destination,
                        onValueChange = { destination = it },
                        label = { Text("Tujuan Pengantaran") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("Rumah (Fatmawati)", "Kantor SCBD Tower 2", "MRT Dukuh Atas").forEach { preset ->
                            Surface(
                                onClick = { destination = preset },
                                shape = RoundedCornerShape(999.dp),
                                color = if (destination == preset) NusantaraColors.PrimaryTint else NusantaraColors.SurfaceCard,
                                border = BorderStroke(1.dp, NusantaraColors.Border),
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (destination == preset) NusantaraColors.PrimaryFilled else NusantaraColors.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2-Column Fast Service Selector (SCR-12)
            Text(text = "Pilih Layanan Cepat", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OfflineServiceOption(
                    title = "GoRide",
                    price = "Rp ${currency.format(goRideFare)}",
                    eta = "Est. 4 mnt",
                    icon = Icons.Filled.TwoWheeler,
                    selected = selectedService == ServiceType.GORIDE,
                    onClick = { selectedService = ServiceType.GORIDE },
                    modifier = Modifier.weight(1f),
                )
                OfflineServiceOption(
                    title = "GoCar",
                    price = "Rp ${currency.format(goCarFare)}",
                    eta = "Est. 6 mnt",
                    icon = Icons.Filled.DirectionsCar,
                    selected = selectedService == ServiceType.GOCAR,
                    onClick = { selectedService = ServiceType.GOCAR },
                    modifier = Modifier.weight(1f),
                )
            }

            // SMS Gateway Preview Card (SCR-12)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NusantaraColors.Canvas,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "Cadangan SMS Gateway (3456)", style = MaterialTheme.typography.titleMedium)
                        Surface(shape = RoundedCornerShape(6.dp), color = NusantaraColors.PrimaryTint) {
                            Text(
                                text = "Anti-Duplikat",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.PrimaryFilled,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Text(
                        text = "Jika data seluler terputus total, pesanan tetap dikirim lewat SMS terverifikasi tanpa duplikasi.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = NusantaraColors.SurfaceCard,
                    ) {
                        Text(
                            text = previewSms,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = NusantaraColors.TextPrimary,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            if (errorNotice != null) {
                ErrorStateCard(title = "Gagal Menyimpan Pesanan", message = errorNotice.orEmpty())
            }

            if (statusNotice != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.PrimaryTint,
                    border = BorderStroke(1.dp, NusantaraColors.PrimaryAccent),
                ) {
                    Text(
                        text = statusNotice.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NusantaraColors.PrimaryFilled,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }

            // Local Queue Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Antrean Tersimpan (${queueItems.size})", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val summary = repository.syncPendingOfflineOrders()
                            if (summary.requiresLogin) {
                                statusNotice = summary.message
                                onRequireLoginForSync()
                            } else {
                                statusNotice = summary.message
                            }
                        }
                    },
                    modifier = Modifier.heightIn(min = 44.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
                ) {
                    Icon(Icons.Filled.Sync, contentDescription = null, tint = NusantaraColors.PrimaryFilled, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(text = "Sinkronkan", style = MaterialTheme.typography.labelMedium, color = NusantaraColors.PrimaryFilled)
                }
            }

            if (queueItems.isEmpty()) {
                EmptyStateCard(
                    title = "Belum Ada Antrean Offline",
                    description = "Pesanan yang dibuat di mode ini akan tersimpan aman dan otomatis tersinkronisasi saat sinyal kembali.",
                )
            } else {
                queueItems.forEach { item ->
                    val isSynced = item.syncState == SyncState.SYNCED
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = NusantaraColors.Canvas,
                        border = BorderStroke(1.dp, NusantaraColors.Border),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(text = "${item.orderId} • ${item.serviceType.label}", style = MaterialTheme.typography.titleMedium)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSynced) NusantaraColors.PrimaryTint else NusantaraColors.WarningBg,
                                ) {
                                    Text(
                                        text = if (isSynced) "Tersinkron" else "Menunggu Sinyal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSynced) NusantaraColors.PrimaryFilled else NusantaraColors.WarningText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Text(
                                text = "${item.origin} ke ${item.destination}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NusantaraColors.TextPrimary,
                            )
                            OutlinedButton(
                                onClick = {
                                    val body = item.smsSummary ?: SafetyAndOfflineRules.buildSmsFallbackBody(
                                        item.orderId,
                                        item.serviceType,
                                        item.origin,
                                        item.destination,
                                        item.idempotencyToken,
                                    )
                                    NativeIntents.openSmsFallbackComposer(context, body)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                Text(text = "Kirim Ulang via SMS 3456", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Sticky CTA
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 10.dp,
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Button(
                    onClick = {
                        errorNotice = null
                        statusNotice = null
                        scope.launch {
                            val res = repository.enqueueOfflineOrder(
                                origin = origin,
                                destination = destination,
                                serviceType = selectedService,
                                idempotencyToken = activeToken,
                            )
                            if (!res.ok) {
                                errorNotice = res.errorMessage
                            } else {
                                val savedItem = res.item
                                val smsBody = savedItem?.smsSummary ?: previewSms
                                statusNotice = "Pesanan ${savedItem?.orderId.orEmpty()} tersimpan (${savedItem?.payloadBytes ?: 0} byte). Membuka SMS 3456..."
                                activeToken = "OFF-${UUID.randomUUID().toString().take(8).uppercase()}"
                                NativeIntents.openSmsFallbackComposer(context, smsBody)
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
                    Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(text = "Kirim Pesanan & Terima Info via SMS", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun OfflineServiceOption(
    title: String,
    price: String,
    eta: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 108.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) NusantaraColors.PrimaryTint.copy(alpha = 0.5f) else NusantaraColors.Canvas,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) NusantaraColors.PrimaryAccent else NusantaraColors.Border,
        ),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(NusantaraColors.PrimaryTint, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = NusantaraColors.PrimaryFilled, modifier = Modifier.size(20.dp))
                }
                if (selected) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Terpilih", tint = NusantaraColors.PrimaryFilled, modifier = Modifier.size(20.dp))
                }
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = price, style = MaterialTheme.typography.labelLarge, color = NusantaraColors.PrimaryFilled)
            Text(text = eta, style = MaterialTheme.typography.labelSmall)
        }
    }
}
