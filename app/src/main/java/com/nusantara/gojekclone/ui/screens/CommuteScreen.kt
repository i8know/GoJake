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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.CommuteSubStatus
import com.nusantara.gojekclone.domain.model.CommuteSubscriptionRecord
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun CommuteScreen(
    repository: GoJakeRepository,
    subscription: CommuteSubscriptionRecord?,
    onConfigureRoute: () -> Unit,
    onTripDispatched: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val currency = NumberFormat.getNumberInstance(Locale("in", "ID"))

    var dispatchNotice by remember { mutableStateOf<String?>(null) }
    var dispatchError by remember { mutableStateOf<String?>(null) }
    val todaySlotKey = "${LocalDate.now()}-0730"
    val simulatedLiveSurgeFare = 48_000

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "GoCommute Langganan (FR-15)", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Tarif batas tetap anti-surge, rute 1 sampai 3 titik singgah, dan prioritas 10 detik untuk mitra favorit rating 5.0.",
            style = MaterialTheme.typography.bodySmall,
        )

        if (subscription == null) {
            EmptyStateCard(
                title = "Belum Ada Paket GoCommute",
                description = "Atur rute komuter harian dan mitra favorit untuk mendapatkan perlindungan tarif tetap.",
                actionLabel = "Atur Paket GoCommute",
                onAction = onConfigureRoute,
            )
            return
        }

        val isActive = subscription.status == CommuteSubStatus.ACTIVE
        val favoriteDriver = repository.driverCatalog.firstOrNull { it.driverId == subscription.preferredDriverId }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.SurfaceCard,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = subscription.packageName, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${subscription.scheduleLabel} | Berlaku s/d ${subscription.validUntilDate}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActive) NusantaraColors.PrimaryTint else NusantaraColors.WarningBg,
                    ) {
                        Text(
                            text = subscription.status.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isActive) NusantaraColors.PrimaryFilled else NusantaraColors.WarningText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = "Batas Tarif Anti-Surge", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Maks Rp ${currency.format(subscription.fixedFareCap)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NusantaraColors.PrimaryFilled,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = "Kuota Perjalanan", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${subscription.quotaUsed}/${subscription.quotaTotal} terpakai",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.TextPrimary,
                    )
                }

                Text(
                    text = if (favoriteDriver != null) {
                        "Mitra Favorit (prioritas 10 dtk): ${favoriteDriver.name} (${favoriteDriver.rating}, ${favoriteDriver.vehiclePlate})"
                    } else {
                        "Mitra Favorit: otomatis terdekat"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = NusantaraColors.TertiaryBlue,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onConfigureRoute,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.5.dp, NusantaraColors.PrimaryFilled),
                    ) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = "Ubah rute multi-stop dan driver favorit",
                            tint = NusantaraColors.PrimaryFilled,
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                        Text(
                            text = "Atur Rute",
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.PrimaryFilled,
                        )
                    }

                    OutlinedButton(
                        onClick = { scope.launch { repository.toggleCommuteStatus() } },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, NusantaraColors.Border),
                    ) {
                        Text(
                            text = if (isActive) "Jeda Paket" else "Aktifkan Paket",
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Rute Multi-Stop (${subscription.waypoints.size}/3 titik)",
                    style = MaterialTheme.typography.titleMedium,
                )
                subscription.waypoints.forEach { wp ->
                    Text(
                        text = "${wp.sequenceOrder}. ${wp.addressLabel} (tunggu maks ${wp.waitLimitSec / 60} mnt)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NusantaraColors.TextPrimary,
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.InfoTint,
            border = BorderStroke(1.dp, NusantaraColors.TertiaryBlue),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = "Jadwal pesanan anti-surge",
                        tint = NusantaraColors.TertiaryBlue,
                    )
                    Text(
                        text = "Simulasi Dispatch Slot $todaySlotKey",
                        style = MaterialTheme.typography.titleMedium,
                        color = NusantaraColors.TertiaryBlue,
                    )
                }
                Text(
                    text = "Tarif jam sibuk saat ini Rp ${currency.format(simulatedLiveSurgeFare)}. Dengan GoCommute kamu hanya membayar maks Rp ${currency.format(subscription.fixedFareCap)}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NusantaraColors.TextPrimary,
                )

                Button(
                    onClick = {
                        dispatchError = null
                        dispatchNotice = null
                        scope.launch {
                            val res = repository.dispatchCommuteOrder(
                                slotKey = todaySlotKey,
                                liveSurgeFare = simulatedLiveSurgeFare,
                            )
                            if (res.dispatched) {
                                dispatchNotice = "Pesanan terjadwal dibuat (Rp ${currency.format(res.billedFare)}, hemat surge Rp ${currency.format(res.surgeSaved)})."
                                onTripDispatched()
                            } else {
                                dispatchError = res.reason ?: "Gagal membuat pesanan terjadwal."
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NusantaraColors.TertiaryBlue,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Pesan Slot Komuter Anti-Surge", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        if (dispatchError != null) {
            ErrorStateCard(
                title = "Dispatch Diblokir Aturan FR-15",
                message = dispatchError.orEmpty(),
            )
        }

        if (dispatchNotice != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.PrimaryTint,
                border = BorderStroke(1.dp, NusantaraColors.PrimaryAccent),
            ) {
                Text(
                    text = dispatchNotice.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NusantaraColors.PrimaryFilled,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }
    }
}
