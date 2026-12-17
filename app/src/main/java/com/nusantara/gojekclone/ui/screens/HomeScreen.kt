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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.domain.model.AuthSessionState
import com.nusantara.gojekclone.domain.model.CarpoolBookingRecord
import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.NetworkQuality
import com.nusantara.gojekclone.domain.model.SafetyAlertRecord
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.ui.components.NetworkBanner
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun HomeScreen(
    authState: AuthSessionState,
    signalState: SignalSnapshot,
    activeTrip: TripRecord?,
    activeAlert: SafetyAlertRecord?,
    activeCarpool: CarpoolBookingRecord?,
    ecoWallet: EcoPointWallet,
    pendingOfflineCount: Int,
    onSelectService: (ServiceType) -> Unit,
    onOpenGoBareng: () -> Unit,
    onOpenGoBarengTracking: () -> Unit,
    onOpenActiveTrip: () -> Unit,
    onOpenGoGreen: () -> Unit,
    onOpenOfflineMode: () -> Unit,
    onSimulateNetwork: (NetworkQuality?) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        if (signalState.recommendLiteMode || !signalState.isConnected) {
            NetworkBanner(
                statusLabel = signalState.quality.label,
                latencyMs = signalState.latencyMs,
                onOpenOfflineMode = onOpenOfflineMode,
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${authState.fullName ?: "Penumpang"}",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (authState.isSandboxMode) "Mode Sandbox Lokal" else "Terhubung ke Supabase",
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

            Spacer(modifier = Modifier.height(14.dp))

            // Floating Destination Search Pill (DESIGN.md 52dp pill)
            Surface(
                onClick = { onSelectService(ServiceType.GORIDE) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = RoundedCornerShape(999.dp),
                color = NusantaraColors.Canvas,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Cari tujuan perjalanan",
                        tint = NusantaraColors.PrimaryFilled,
                    )
                    Text(
                        text = "Mau pergi ke mana hari ini?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NusantaraColors.TextSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (activeTrip != null) {
                val sosOpen = activeAlert?.status == SafetyAlertStatus.OPEN
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (sosOpen) NusantaraColors.AlertRedContainer else NusantaraColors.PrimaryTint,
                    border = BorderStroke(
                        width = if (sosOpen) 1.5.dp else 1.dp,
                        color = if (sosOpen) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryAccent,
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = "Status perjalanan aktif",
                                tint = if (sosOpen) NusantaraColors.OnAlertRedContainer else NusantaraColors.PrimaryFilled,
                            )
                            Text(
                                text = if (sosOpen) "GoSafe SOS Sedang Aktif" else "Perjalanan Aktif (${activeTrip.serviceType.label})",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (sosOpen) NusantaraColors.OnAlertRedContainer else NusantaraColors.PrimaryFilled,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${activeTrip.originLabel} ke ${activeTrip.destinationLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NusantaraColors.TextPrimary,
                        )
                        Text(
                            text = "Mitra: ${activeTrip.driver.name} (${activeTrip.driver.vehiclePlate})",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onOpenActiveTrip,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (sosOpen) NusantaraColors.AlertRedFilled else NusantaraColors.PrimaryFilled,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text(
                                    text = if (sosOpen) "Panel GoSafe" else "Lacak Trip",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            if (activeCarpool != null && activeCarpool.tripId == activeTrip.tripId) {
                                OutlinedButton(
                                    onClick = onOpenGoBarengTracking,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.5.dp, NusantaraColors.TertiaryBlue),
                                ) {
                                    Text(
                                        text = "Rute Pool",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NusantaraColors.TertiaryBlue,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(text = "Layanan Mobilitas", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ServiceTileCard(
                    title = "GoRide",
                    subtitle = "Motor cepat",
                    icon = Icons.Filled.TwoWheeler,
                    iconTint = NusantaraColors.PrimaryAccent,
                    onClick = { onSelectService(ServiceType.GORIDE) },
                    modifier = Modifier.weight(1f),
                )
                ServiceTileCard(
                    title = "GoCar",
                    subtitle = "Mobil nyaman",
                    icon = Icons.Filled.DirectionsCar,
                    iconTint = NusantaraColors.PrimaryAccent,
                    onClick = { onSelectService(ServiceType.GOCAR) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ServiceTileCard(
                    title = "GoBareng",
                    subtitle = "Carpool hemat 40%",
                    icon = Icons.Filled.Groups,
                    iconTint = NusantaraColors.TertiaryBlue,
                    onClick = onOpenGoBareng,
                    modifier = Modifier.weight(1f),
                )
                ServiceTileCard(
                    title = "GoGreen EV",
                    subtitle = "Armada listrik",
                    icon = Icons.Filled.Eco,
                    iconTint = NusantaraColors.EcoAccent,
                    onClick = { onSelectService(ServiceType.GOGREEN_EV) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Eco-Points summary banner
            Surface(
                onClick = onOpenGoGreen,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.EcoTint,
                border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GoGreen: ${ecoWallet.pointBalance} Eco-Points",
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.SecondaryTeal,
                        )
                        Text(
                            text = "Total ${String.format("%.2f", ecoWallet.totalCo2Kg)} kg CO2 dihemat. Ketuk untuk tukar voucher.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.Eco,
                        contentDescription = "Buka GoGreen",
                        tint = NusantaraColors.SecondaryTeal,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.SurfaceCard,
                border = BorderStroke(1.dp, NusantaraColors.Border),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Mode Sinyal Lemah & Offline ($pendingOfflineCount antrean)",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Uji kondisi jaringan (> 1500 ms) atau buka antrean SMS 3456.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NetworkQuality.entries.forEach { q ->
                            val selected = signalState.quality == q
                            FilterChip(
                                selected = selected,
                                onClick = { onSimulateNetwork(q) },
                                label = {
                                    Text(
                                        text = when (q) {
                                            NetworkQuality.FAST_4G -> "4G"
                                            NetworkQuality.SLOW_2G -> "2G"
                                            NetworkQuality.OFFLINE -> "Offline"
                                        },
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
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onOpenOfflineMode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.5.dp, NusantaraColors.Border),
                    ) {
                        Text(
                            text = "Buka Antrean Offline & SMS 3456",
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.TextPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 104.dp),
        shape = RoundedCornerShape(16.dp),
        color = NusantaraColors.SurfaceCard,
        border = BorderStroke(1.dp, NusantaraColors.Border),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Layanan $title",
                tint = iconTint,
            )
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}
