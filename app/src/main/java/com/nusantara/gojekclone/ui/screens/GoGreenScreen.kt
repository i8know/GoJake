package com.nusantara.gojekclone.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Park
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.EcoRedemptionRecord
import com.nusantara.gojekclone.domain.model.EcoTripRecord
import com.nusantara.gojekclone.domain.rules.TripControlAndMissionRules
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.SegmentedPillBar
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun GoGreenScreen(
    repository: GoJakeRepository,
    wallet: EcoPointWallet,
    ecoTrips: List<EcoTripRecord>,
    redemptions: List<EcoRedemptionRecord>,
    claimedMissions: Set<String> = emptySet(),
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val spec = rememberResponsiveSpec()
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Misi, 1 = Tukar Poin, 2 = Riwayat
    var errorNotice by remember { mutableStateOf<String?>(null) }
    var busyRewardId by remember { mutableStateOf<String?>(null) }

    val missions = remember(wallet, ecoTrips, claimedMissions) {
        TripControlAndMissionRules.evaluateWeeklyMissions(wallet, ecoTrips, claimedMissions)
    }
    val claimableCount = missions.count { it.isCompleted && !it.isClaimed }
    val rankTitle = remember(wallet.totalCo2Kg) {
        TripControlAndMissionRules.ecoRankTitle(wallet.totalCo2Kg)
    }

    val latestTripsKg = ecoTrips.take(4).reversed().map { it.co2SavedGram / 1000f }
    val weeklyBars = if (latestTripsKg.isNotEmpty()) {
        val base = listOf(0.8f, 1.1f, 1.4f, 1.5f)
        base.mapIndexed { idx, v -> v + (latestTripsKg.getOrNull(idx) ?: 0f) }
    } else {
        listOf(0.8f, 1.1f, 1.3f, wallet.totalCo2Kg.toFloat().coerceIn(0.6f, 3.0f))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg),
        contentAlignment = Alignment.TopCenter,
    ) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = spec.maxContentWidthDp.dp)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spec.horizontalPaddingDp.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(spec.sectionGapDp.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DAMPAK LINGKUNGAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = NusantaraColors.SecondaryInk,
                )
                Text(
                    text = "GoGreen & Emisi Karbon",
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(shape = RoundedCornerShape(999.dp), color = NusantaraColors.EcoTint) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        Icons.Filled.Eco,
                        contentDescription = null,
                        tint = NusantaraColors.SecondaryInk,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = rankTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.SecondaryInk,
                    )
                }
            }
        }

        // Hero CO2 & Eco-Points Card with Botanical Teal Gradient (SCR-11)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(NusantaraColors.SecondaryTeal, NusantaraColors.SecondaryTealDeep),
                    ),
                ),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.width * 0.36f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.width * 0.24f,
                    center = Offset(size.width * 0.08f, size.height * 0.96f),
                )
            }
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "TOTAL EMISI CO2 TERHEMAT",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.88f),
                )
                Text(
                    text = "${String.format("%.2f", wallet.totalCo2Kg)} kg CO2",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Saldo Eco-Points Anda",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                            Text(
                                text = "${wallet.pointBalance} Poin",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                            )
                        }
                        Surface(shape = RoundedCornerShape(999.dp), color = Color.White) {
                            Text(
                                text = "${ecoTrips.size} Trip Hijau",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.SecondaryTeal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Animated Carbon Reduction Bar Chart with Value Labels (SCR-11)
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
                    Column {
                        Text(text = "Tren Pengurangan Karbon", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Akumulasi 4 periode perjalanan ramah lingkungan", style = MaterialTheme.typography.bodySmall)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = NusantaraColors.EcoTint) {
                        Text(
                            text = "Aktif",
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.SecondaryInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                val maxBar = (weeklyBars.maxOrNull() ?: 2f).coerceAtLeast(1f)
                val animatedRatios = weeklyBars.mapIndexed { idx, value ->
                    val target = (value / maxBar).coerceIn(0.18f, 1f)
                    animateFloatAsState(
                        targetValue = target,
                        animationSpec = tween(durationMillis = 420 + idx * 70),
                        label = "barRatio$idx",
                    ).value
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    weeklyBars.forEachIndexed { idx, value ->
                        Text(
                            text = "${String.format("%.1f", value)} kg",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (idx == weeklyBars.lastIndex) NusantaraColors.SecondaryTeal else NusantaraColors.TextSecondary,
                        )
                    }
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .semantics { contentDescription = "Grafik batang pengurangan karbon 4 periode" },
                ) {
                    val slotWidth = size.width / animatedRatios.size
                    val barWidth = slotWidth * 0.46f
                    animatedRatios.forEachIndexed { idx, ratio ->
                        val barHeight = size.height * 0.90f * ratio
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val top = size.height - barHeight
                        drawRoundRect(
                            color = NusantaraColors.EcoTint.copy(alpha = 0.5f),
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = CornerRadius(14f, 14f),
                        )
                        drawRoundRect(
                            brush = if (idx == animatedRatios.lastIndex) {
                                Brush.verticalGradient(listOf(NusantaraColors.EcoAccent, NusantaraColors.SecondaryTeal))
                            } else {
                                Brush.verticalGradient(listOf(NusantaraColors.PrimaryTint, NusantaraColors.EcoTint))
                            },
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(14f, 14f),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                ) {
                    listOf("Mgg 1", "Mgg 2", "Mgg 3", "Saat Ini").forEachIndexed { idx, label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (idx == 3) NusantaraColors.SecondaryTeal else NusantaraColors.TextSecondary,
                        )
                    }
                }
            }
        }

        SegmentedPillBar(
            labels = listOf(
                if (claimableCount > 0) "Misi ($claimableCount)" else "Misi",
                "Tukar Poin",
                "Riwayat (${redemptions.size})",
            ),
            selectedIndex = selectedTab,
            onSelect = { idx ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                selectedTab = idx
            },
            activeColor = NusantaraColors.SecondaryInk,
        )

        if (errorNotice != null) {
            ErrorStateCard(
                title = "Penukaran Belum Berhasil",
                message = errorNotice.orEmpty(),
            )
        }

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "ecoTabContent",
        ) { tab ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (tab == 0) {
                    Column {
                        Text(text = "Misi Mingguan GoGreen", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Selesaikan target ramah lingkungan untuk klaim bonus Eco-Points instan",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    missions.forEach { mission ->
                        val canClaim = mission.isCompleted && !mission.isClaimed
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = if (mission.isClaimed) NusantaraColors.EcoTint.copy(alpha = 0.5f) else NusantaraColors.Canvas,
                            border = BorderStroke(
                                width = if (canClaim) 1.5.dp else 1.dp,
                                color = if (canClaim || mission.isClaimed) NusantaraColors.SecondaryTeal else NusantaraColors.Border,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(
                                            imageVector = if (mission.isClaimed) Icons.Filled.CheckCircle else Icons.Filled.EmojiEvents,
                                            contentDescription = null,
                                            tint = NusantaraColors.SecondaryInk,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Text(text = mission.title, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Surface(shape = RoundedCornerShape(999.dp), color = NusantaraColors.EcoTint) {
                                        Text(
                                            text = "+${mission.rewardPoints} pt",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NusantaraColors.SecondaryInk,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }

                                Text(text = mission.description, style = MaterialTheme.typography.bodySmall)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    LinearProgressIndicator(
                                        progress = { mission.progressFraction.coerceIn(0.05f, 1f) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = NusantaraColors.SecondaryTeal,
                                        trackColor = NusantaraColors.EcoTint,
                                        strokeCap = StrokeCap.Round,
                                    )
                                    Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                                    Text(
                                        text = mission.progressLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NusantaraColors.SecondaryInk,
                                    )
                                }

                                when {
                                    mission.isClaimed -> {
                                        Text(
                                            text = "Bonus +${mission.rewardPoints} Eco-Points sudah diklaim.",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NusantaraColors.SecondaryInk,
                                        )
                                    }
                                    canClaim -> {
                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                scope.launch {
                                                    val res = repository.claimEcoMission(
                                                        missionId = mission.missionId,
                                                        rewardPoints = mission.rewardPoints,
                                                        missionTitle = mission.title,
                                                    )
                                                    snackbarHostState.showSnackbar(
                                                        if (res.ok) {
                                                            "Selamat! +${mission.rewardPoints} Eco-Points masuk ke dompet GoGreen."
                                                        } else {
                                                            res.errorMessage ?: "Gagal mengklaim bonus."
                                                        },
                                                    )
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 44.dp),
                                            shape = RoundedCornerShape(999.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = NusantaraColors.SecondaryTeal,
                                                contentColor = Color.White,
                                            ),
                                        ) {
                                            Text(
                                                text = "Klaim Bonus +${mission.rewardPoints} Eco-Points",
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                        }
                                    }
                                    else -> {
                                        Text(
                                            text = "Selesaikan perjalanan GoGreen EV atau GoBareng untuk membuka klaim.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NusantaraColors.TextSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (tab == 1) {
            Column {
                Text(text = "Tukar Eco-Points Anda", style = MaterialTheme.typography.titleMedium)
                Text(text = "Klaim voucher perjalanan listrik atau donasi penanaman pohon", style = MaterialTheme.typography.bodySmall)
            }

            repository.ecoRewardsCatalog.forEach { reward ->
                val canAfford = wallet.pointBalance >= reward.pointsRequired
                val rewardIcon: ImageVector = when {
                    reward.rewardId.contains("ev") -> Icons.Filled.ElectricBolt
                    reward.rewardId.contains("coffee") -> Icons.Filled.LocalCafe
                    reward.rewardId.contains("mangrove") -> Icons.Filled.Park
                    else -> Icons.Filled.CardGiftcard
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = NusantaraColors.Canvas,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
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
                                .size(52.dp)
                                .background(NusantaraColors.EcoTint, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = rewardIcon,
                                contentDescription = null,
                                tint = NusantaraColors.SecondaryInk,
                                modifier = Modifier.size(26.dp),
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(text = reward.title, style = MaterialTheme.typography.titleMedium)
                            Text(text = reward.description, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${reward.pointsRequired} Poin • ${reward.partner}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.SecondaryInk,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                enabled = canAfford && busyRewardId == null,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    errorNotice = null
                                    scope.launch {
                                        busyRewardId = reward.rewardId
                                        val outcome = repository.redeemEcoReward(
                                            reward = reward,
                                            idempotencyKey = "rdm-${reward.rewardId}-${UUID.randomUUID().toString().take(8)}",
                                        )
                                        busyRewardId = null
                                        if (outcome.ok) {
                                            snackbarHostState.showSnackbar("Voucher ${outcome.voucherCode} berhasil diklaim!")
                                        } else {
                                            errorNotice = outcome.message
                                        }
                                    }
                                },
                                modifier = Modifier.heightIn(min = 44.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NusantaraColors.SecondaryTeal,
                                    contentColor = Color.White,
                                ),
                            ) {
                                Text(
                                    text = if (canAfford) "Tukarkan" else "Poin Belum Cukup",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Text(text = "Voucher Aktif (${redemptions.size})", style = MaterialTheme.typography.titleMedium)

            if (redemptions.isEmpty()) {
                EmptyStateCard(
                    title = "Belum Ada Voucher Ditukar",
                    description = "Buka tab Tukar Poin untuk menukarkan Eco-Points kamu menjadi kode voucher.",
                    actionLabel = "Lihat Katalog Hadiah",
                    onAction = { selectedTab = 1 },
                )
            } else {
                redemptions.forEach { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = NusantaraColors.EcoTint,
                        border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.voucherCode,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NusantaraColors.SecondaryInk,
                                )
                                Text(text = item.rewardTitle, style = MaterialTheme.typography.bodySmall, color = NusantaraColors.TextPrimary)
                            }
                            Text(
                                text = "-${item.pointsSpent} pt",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.SecondaryInk,
                            )
                        }
                    }
                }
            }

            Text(text = "Riwayat Perjalanan Hijau (${ecoTrips.size})", style = MaterialTheme.typography.titleMedium)
            if (ecoTrips.isEmpty()) {
                EmptyStateCard(
                    title = "Belum Ada Perjalanan Hijau",
                    description = "Selesaikan perjalanan GoGreen EV atau GoBareng untuk mulai mencatat penghematan CO2.",
                )
            } else {
                ecoTrips.forEach { rec ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = NusantaraColors.Canvas,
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
                                    text = "${rec.vehiclePower.name} • ${String.format("%.1f", rec.distanceKm)} km • -${rec.co2SavedGram}g CO2",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text(
                                text = "+${rec.pointsEarned} pt",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.SecondaryInk,
                            )
                        }
                    }
                }
            }
        }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
    }
}
