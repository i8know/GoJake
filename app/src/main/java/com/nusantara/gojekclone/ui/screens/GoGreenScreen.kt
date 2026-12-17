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
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.EcoRedemptionRecord
import com.nusantara.gojekclone.domain.model.EcoTripRecord
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun GoGreenScreen(
    repository: GoJakeRepository,
    wallet: EcoPointWallet,
    ecoTrips: List<EcoTripRecord>,
    redemptions: List<EcoRedemptionRecord>,
) {
    val scope = rememberCoroutineScope()
    var statusNotice by remember { mutableStateOf<String?>(null) }
    var errorNotice by remember { mutableStateOf<String?>(null) }
    var busyRewardId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = "GoGreen & Eco-Points (FR-16)", style = MaterialTheme.typography.headlineMedium)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = NusantaraColors.SecondaryTeal,
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Eco, contentDescription = "Saldo Eco-Points", tint = Color.White)
                    Text(
                        text = "Dompet Eco-Points (Optimistic Lock v${wallet.version})",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                }
                Text(
                    text = "${wallet.pointBalance} Poin",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                )
                Text(
                    text = "Total pengurangan emisi tercatat: ${String.format("%.2f", wallet.totalCo2Kg)} kg CO2",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
            }
        }

        if (errorNotice != null) {
            ErrorStateCard(
                title = "Penukaran Poin Ditolak",
                message = errorNotice.orEmpty(),
            )
        }

        if (statusNotice != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NusantaraColors.EcoTint,
                border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
            ) {
                Text(
                    text = statusNotice.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = NusantaraColors.SecondaryTeal,
                    modifier = Modifier.padding(14.dp),
                )
            }
        }

        Text(text = "Tukar Eco-Points", style = MaterialTheme.typography.titleMedium)

        repository.ecoRewardsCatalog.forEach { reward ->
            val canAfford = wallet.pointBalance >= reward.pointsRequired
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
                            text = reward.title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NusantaraColors.EcoTint,
                        ) {
                            Text(
                                text = "${reward.pointsRequired} Poin",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.SecondaryTeal,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text(text = "${reward.partner} | ${reward.description}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        enabled = canAfford && busyRewardId == null,
                        onClick = {
                            errorNotice = null
                            statusNotice = null
                            scope.launch {
                                busyRewardId = reward.rewardId
                                val outcome = repository.redeemEcoReward(
                                    reward = reward,
                                    idempotencyKey = "rdm-${reward.rewardId}-${UUID.randomUUID().toString().take(8)}",
                                )
                                busyRewardId = null
                                if (outcome.ok) {
                                    statusNotice = outcome.message
                                } else {
                                    errorNotice = outcome.message
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NusantaraColors.SecondaryTeal,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text(
                            text = if (canAfford) "Tukar ${reward.pointsRequired} Eco-Points" else "Saldo Belum Cukup",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Voucher Ditukar (${redemptions.size})", style = MaterialTheme.typography.titleMedium)

        if (redemptions.isEmpty()) {
            EmptyStateCard(
                title = "Belum Ada Voucher Ditukar",
                description = "Tukarkan Eco-Points di atas untuk menerbitkan kode voucher GoGreen secara atomik.",
            )
        } else {
            redemptions.forEach { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.EcoTint,
                    border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${item.voucherCode} (-${item.pointsSpent} poin)",
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.SecondaryTeal,
                        )
                        Text(text = item.rewardTitle, style = MaterialTheme.typography.bodySmall, color = NusantaraColors.TextPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "Riwayat Penghematan CO2 (${ecoTrips.size})", style = MaterialTheme.typography.titleMedium)

        if (ecoTrips.isEmpty()) {
            EmptyStateCard(
                title = "Belum Ada Perjalanan EV / Carpool Selesai",
                description = "Selesaikan perjalanan GoGreen EV atau GoBareng untuk mencatat penghematan CO2 secara otomatis.",
            )
        } else {
            ecoTrips.forEach { rec ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NusantaraColors.SurfaceCard,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = rec.routeLabel, style = MaterialTheme.typography.bodyMedium, color = NusantaraColors.TextPrimary)
                            Text(
                                text = "${rec.vehiclePower.name} | ${String.format("%.1f", rec.distanceKm)} km | -${rec.co2SavedGram} g CO2",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Text(
                            text = "+${rec.pointsEarned} pt",
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.SecondaryTeal,
                        )
                    }
                }
            }
        }
    }
}
