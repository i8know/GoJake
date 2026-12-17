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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.GuardianSnapshot
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.LoadingStateCard
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun LiveGuardianScreen(
    repository: GoJakeRepository,
    shareToken: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    var loading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var snapshot by remember { mutableStateOf<GuardianSnapshot?>(null) }
    var reloadNonce by remember { mutableStateOf(0) }

    LaunchedEffect(shareToken, reloadNonce) {
        loading = true
        errorMessage = null
        val loaded = runCatching { repository.loadGuardianSnapshot(shareToken) }
        loading = false
        if (loaded.isFailure) {
            errorMessage = loaded.exceptionOrNull()?.message ?: "Gagal memuat data Live Guardian."
        } else {
            snapshot = loaded.getOrNull()
        }
    }

    LaunchedEffect(shareToken, snapshot?.alertId) {
        if (snapshot == null) return@LaunchedEffect
        repository.observeGuardianLive(shareToken).collect { broadcast ->
            val current = snapshot ?: return@collect
            val nextStatus = runCatching { SafetyAlertStatus.valueOf(broadcast.status) }
                .getOrDefault(current.alertStatus)
            snapshot = current.copy(
                liveLocation = LatLng(broadcast.lat, broadcast.lng),
                deviationKm = broadcast.deviationKm,
                alertStatus = nextStatus,
                routeStatus = if (nextStatus == SafetyAlertStatus.OPEN) "SOS_ACTIVE" else "NORMAL_SAFE",
                satgasTicketId = broadcast.satgasTicketId,
            )
        }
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
                    contentDescription = "Kembali",
                    tint = NusantaraColors.TextPrimary,
                )
            }
            Text(text = "Live Guardian (Publik)", style = MaterialTheme.typography.headlineSmall)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                loading -> LoadingStateCard(message = "Memuat status Live Guardian untuk token $shareToken...")
                errorMessage != null -> ErrorStateCard(
                    title = "Gagal Memuat Live Guardian",
                    message = errorMessage.orEmpty(),
                    retryLabel = "Coba Muat Ulang",
                    onRetry = { reloadNonce++ },
                )
                snapshot == null -> EmptyStateCard(
                    title = "Tautan Guardian Tidak Ditemukan",
                    description = "Token \"$shareToken\" tidak ditemukan atau masa retensi 30 hari telah berakhir. Jika membuka tautan dari perangkat lain, pastikan SUPABASE_URL dan migrasi public.fetch_guardian_by_token sudah aktif.",
                    actionLabel = "Muat Ulang Token",
                    onAction = { reloadNonce++ },
                )
                else -> {
                    val data = snapshot!!
                    val isOpen = data.alertStatus == SafetyAlertStatus.OPEN

                    RouteVectorCanvas(
                        plannedCorridor = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR,
                        currentPosition = data.liveLocation,
                        deviationKm = data.deviationKm,
                        isSosActive = isOpen,
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isOpen) NusantaraColors.AlertRedContainer else NusantaraColors.PrimaryTint,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isOpen) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryAccent,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isOpen) "Status Darurat: SOS AKTIF" else "Status Perjalanan: AMAN SELESAI",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isOpen) NusantaraColors.OnAlertRedContainer else NusantaraColors.PrimaryFilled,
                            )
                            Text(
                                text = "Tiket Satgas: ${data.satgasTicketId} (${data.satgasStatus})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NusantaraColors.TextPrimary,
                            )
                            Text(
                                text = "Sumber data: ${data.sourceLabel} (mode baca saja)",
                                style = MaterialTheme.typography.bodySmall,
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
                            Text(text = "Detail Kendaraan & Rute", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Mitra: ${data.driverName} (${data.vehicleModel}, ${data.vehiclePlate})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NusantaraColors.TextPrimary,
                            )
                            Text(
                                text = "Rute: ${data.originLabel} ke ${data.destinationLabel}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "Deviasi rute: ${String.format("%.2f", data.deviationKm)} km",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "Bukti audio terenkripsi (SHA-256): ${data.encryptedAudioHash.take(20)}...",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "Retensi UU PDP hingga: ${data.audioRetentionUntilIso.take(10)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }

                    Button(
                        onClick = { NativeIntents.dialSatgasEmergency(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NusantaraColors.AlertRedFilled,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = "Hubungi Satgas 1193")
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(text = "Hubungi Hotline Satgas 1193", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
