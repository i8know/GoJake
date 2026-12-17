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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.CarpoolBookingRecord
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.RouteVectorCanvas
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun GoBarengTrackingScreen(
    repository: GoJakeRepository,
    booking: CarpoolBookingRecord?,
    activeTrip: TripRecord?,
    onBack: () -> Unit,
    onOpenGoSafePanel: () -> Unit,
    onTripCompleted: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val currency = NumberFormat.getNumberInstance(Locale("in", "ID"))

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
                    contentDescription = "Kembali ke Beranda",
                    tint = NusantaraColors.TextPrimary,
                )
            }
            Text(text = "Pelacakan Multi-Penumpang", style = MaterialTheme.typography.headlineSmall)
        }

        if (booking == null) {
            Column(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    title = "Belum Ada Pool GoBareng Aktif",
                    description = "Konfirmasi pencocokan koridor GoBareng terlebih dahulu untuk memantau urutan penjemputan multi-penumpang.",
                    actionLabel = "Kembali ke Beranda",
                    onAction = onBack,
                )
            }
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RouteVectorCanvas(
                plannedCorridor = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR,
                currentPosition = activeTrip?.currentLocation ?: SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR.first(),
                deviationKm = activeTrip?.deviationKm ?: 0.0,
                isSosActive = false,
            )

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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = booking.driver.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${booking.driver.vehicleModel} | ${booking.driver.vehiclePlate}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (booking.isEvPool) NusantaraColors.EcoTint else NusantaraColors.InfoTint,
                        ) {
                            Text(
                                text = if (booking.isEvPool) "EV Pool | -${booking.discountPct}%" else "Pool -${booking.discountPct}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (booking.isEvPool) NusantaraColors.SecondaryTeal else NusantaraColors.TertiaryBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text(
                        text = "Tarif split kamu: Rp ${currency.format(booking.splitFare)} (hemat Rp ${currency.format(booking.regularFare - booking.splitFare)})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NusantaraColors.PrimaryFilled,
                    )
                    Text(
                        text = "Tambahan waktu detour +${booking.estimatedDetourMin} menit | Kapasitas ${booking.coRiders.size}/${booking.maxSeats} kursi",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            Text(text = "Urutan Penjemputan (Privasi Terjaga)", style = MaterialTheme.typography.titleMedium)

            booking.coRiders.sortedBy { it.pickupSeq }.forEach { rider ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (rider.isCurrentUser) NusantaraColors.PrimaryTint else NusantaraColors.SurfaceCard,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (rider.isCurrentUser) NusantaraColors.PrimaryAccent else NusantaraColors.Border,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    color = if (rider.isCurrentUser) NusantaraColors.PrimaryFilled else NusantaraColors.TertiaryBlue,
                                    shape = CircleShape,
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
                                text = if (rider.isCurrentUser) "${rider.alias} (Kamu)" else rider.alias,
                                style = MaterialTheme.typography.titleMedium,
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
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenGoSafePanel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, NusantaraColors.AlertRedFilled),
                ) {
                    Icon(
                        Icons.Filled.Security,
                        contentDescription = "Buka GoSafe SOS",
                        tint = NusantaraColors.AlertRedFilled,
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(
                        text = "GoSafe SOS",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.AlertRedFilled,
                    )
                }

                Button(
                    onClick = {
                        scope.launch {
                            repository.completeActiveTrip()
                            onTripCompleted()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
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
