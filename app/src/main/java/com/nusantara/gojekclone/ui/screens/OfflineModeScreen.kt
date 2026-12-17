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
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

    var origin by remember { mutableStateOf("Stasiun MRT Fatmawati") }
    var destination by remember { mutableStateOf("SCBD Tower 2") }
    var selectedService by remember { mutableStateOf(ServiceType.GORIDE) }
    var idempotencyToken by remember { mutableStateOf("off-${UUID.randomUUID().toString().take(8)}") }
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var errorNotice by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = NusantaraColors.TextPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Mode Sinyal Lemah & Offline", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Payload ringkas < 50 KB tersimpan di Room SQLite dengan cadangan SMS 3456.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (signalState.recommendLiteMode) NusantaraColors.WarningBg else NusantaraColors.PrimaryTint,
            ) {
                Text(
                    text = signalState.quality.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (signalState.recommendLiteMode) NusantaraColors.WarningText else NusantaraColors.PrimaryFilled,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.SurfaceCard,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Buat Pesanan Antrean Ringkas (FR-17)", style = MaterialTheme.typography.titleMedium)

                OutlinedTextField(
                    value = origin,
                    onValueChange = { origin = it },
                    label = { Text("Lokasi Jemput") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Tujuan") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = idempotencyToken,
                    onValueChange = { idempotencyToken = it.take(64) },
                    label = { Text("Idempotency-Key (anti duplikat)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ServiceType.entries.forEach { svc ->
                        val selected = selectedService == svc
                        FilterChip(
                            selected = selected,
                            onClick = { selectedService = svc },
                            label = {
                                Text(
                                    text = svc.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NusantaraColors.PrimaryTint,
                                containerColor = NusantaraColors.Canvas,
                            ),
                        )
                    }
                }

                Button(
                    onClick = {
                        errorNotice = null
                        statusNotice = null
                        scope.launch {
                            val res = repository.enqueueOfflineOrder(
                                origin = origin,
                                destination = destination,
                                serviceType = selectedService,
                                idempotencyToken = idempotencyToken,
                            )
                            if (!res.ok) {
                                errorNotice = res.errorMessage
                            } else if (res.deduplicated) {
                                statusNotice = "Idempotency aktif: token \"$idempotencyToken\" sudah ada (${res.item?.orderId}), tidak diduplikasi."
                            } else {
                                statusNotice = "Pesanan ${res.item?.orderId} disimpan ke Room (${res.item?.payloadBytes} byte)."
                                idempotencyToken = "off-${UUID.randomUUID().toString().take(8)}"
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
                    Text(text = "Simpan ke Antrean Offline", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (errorNotice != null) {
            ErrorStateCard(
                title = "Gagal Menambah Antrean",
                message = errorNotice.orEmpty(),
            )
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "Daftar Antrean (${queueItems.size})", style = MaterialTheme.typography.titleMedium)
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
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
            ) {
                Icon(
                    Icons.Filled.Sync,
                    contentDescription = "Sinkronkan antrean offline",
                    tint = NusantaraColors.PrimaryFilled,
                )
                Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                Text(
                    text = "Sinkronkan",
                    style = MaterialTheme.typography.labelLarge,
                    color = NusantaraColors.PrimaryFilled,
                )
            }
        }

        if (queueItems.isEmpty()) {
            EmptyStateCard(
                title = "Antrean Offline Kosong",
                description = "Pesanan yang dibuat saat sinyal lemah atau offline akan tersimpan aman di Room SQLite dan siap dikirim lewat SMS 3456.",
            )
        } else {
            queueItems.forEach { item ->
                val isSynced = item.syncState == SyncState.SYNCED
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
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${item.orderId} (${item.serviceType.label})",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSynced) NusantaraColors.PrimaryTint else NusantaraColors.WarningBg,
                            ) {
                                Text(
                                    text = "${item.syncState.name} | ${item.fallbackChannel.name}",
                                    style = MaterialTheme.typography.labelMedium,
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
                        Text(
                            text = "Token: ${item.idempotencyToken} | Ukuran: ${item.payloadBytes} byte",
                            style = MaterialTheme.typography.bodySmall,
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = {
                                val smsBody = item.smsSummary ?: SafetyAndOfflineRules.buildSmsFallbackBody(
                                    orderId = item.orderId,
                                    serviceType = item.serviceType,
                                    origin = item.origin,
                                    destination = item.destination,
                                    idempotencyToken = item.idempotencyToken,
                                )
                                NativeIntents.openSmsFallbackComposer(context, smsBody)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, NusantaraColors.Border),
                        ) {
                            Icon(
                                Icons.Filled.Sms,
                                contentDescription = "Kirim pesanan ${item.orderId} via SMS 3456",
                                tint = NusantaraColors.TextPrimary,
                            )
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(
                                text = "Kirim Cadangan via SMS 3456",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.TextPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}
