package com.nusantara.gojekclone.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.data.repository.CompletedTripSummary
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.CommuteSubscriptionRecord
import com.nusantara.gojekclone.domain.model.VehiclePower
import com.nusantara.gojekclone.ui.components.DriverProfileCard
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.ReceiptDashedDivider
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

@Composable
fun TripSummaryScreen(
    repository: GoJakeRepository,
    summary: CompletedTripSummary?,
    commuteSub: CommuteSubscriptionRecord?,
    onOpenGoGreen: () -> Unit,
    onBackHome: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var rating by remember { mutableIntStateOf(5) }
    val selectedPraises = remember { mutableStateListOf("Pelayanan Ramah", "Armada Bersih") }
    var saveFavoriteDriver by remember(summary?.trip?.driver?.driverId, commuteSub?.preferredDriverId) {
        mutableStateOf(
            summary != null && commuteSub?.preferredDriverId == summary.trip.driver.driverId,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB))
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (summary == null) {
            EmptyStateCard(
                title = "Belum Ada Ringkasan Perjalanan",
                description = "Selesaikan satu perjalanan untuk melihat struk pembayaran dan jejak karbon GoGreen.",
                actionLabel = "Kembali ke Beranda",
                onAction = onBackHome,
            )
            return
        }

        val trip = summary.trip
        val earnedEco = summary.pointsEarned > 0

        // Celebration Header Card (SCR-10)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(NusantaraColors.PrimaryFilled, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Perjalanan selesai",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "TIBA DI TUJUAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.PrimaryFilled,
                        )
                        Text(
                            text = "Perjalanan Selesai!",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = NusantaraColors.SurfaceCard,
                ) {
                    Text(
                        text = "${trip.originLabel} ke ${trip.destinationLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NusantaraColors.TextPrimary,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }

        // Payment Receipt Card (SCR-10)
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
                    Text(text = "Rincian Pembayaran", style = MaterialTheme.typography.titleMedium)
                    Surface(shape = RoundedCornerShape(999.dp), color = NusantaraColors.InfoTint) {
                        Text(
                            text = trip.paymentMethod.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.TertiaryBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
                val subtotalFare = trip.finalFare + trip.promoDiscount
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "${trip.serviceType.label} (${String.format("%.1f", trip.distanceKm)} km)", style = MaterialTheme.typography.bodyMedium)
                    Text(text = Formatters.rupiah(subtotalFare), style = MaterialTheme.typography.labelLarge)
                }
                if (trip.promoDiscount > 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "Promo ${trip.promoCode.orEmpty()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NusantaraColors.PrimaryFilled,
                        )
                        Text(
                            text = "- ${Formatters.rupiah(trip.promoDiscount)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.PrimaryFilled,
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Perlindungan GoSafe", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "Termasuk", style = MaterialTheme.typography.labelMedium, color = NusantaraColors.PrimaryFilled)
                }
                ReceiptDashedDivider(modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(text = "Total Dibayar", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Dibayar via ${trip.paymentMethod.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.TextSecondary,
                        )
                    }
                    Text(
                        text = Formatters.rupiah(trip.finalFare),
                        style = MaterialTheme.typography.headlineSmall,
                        color = NusantaraColors.PrimaryFilled,
                    )
                }
            }
        }

        // Driver Appreciation & Save Favorite Card (SCR-10)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = NusantaraColors.Canvas,
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DriverProfileCard(driver = trip.driver)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = "Beri apresiasi untuk mitra", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (star in 1..5) {
                            val activeStar = star <= rating
                            val starScale by animateFloatAsState(
                                targetValue = if (star == rating) 1.15f else 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                label = "starScale$star",
                            )
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    rating = star
                                },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    imageVector = if (activeStar) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "Beri bintang $star",
                                    tint = if (activeStar) NusantaraColors.WarningBorder else NusantaraColors.DragHandle,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .scale(starScale),
                                )
                            }
                        }
                    }
                    Text(
                        text = if (rating >= 5) "Sempurna! Perjalanan Sangat Memuaskan" else "Terima kasih atas penilaian Anda ($rating/5)",
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.PrimaryFilled,
                    )
                }

                val praiseOptions = listOf("Pelayanan Ramah", "Armada Bersih", "Mengemudi Nyaman", "Peduli Lingkungan")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    praiseOptions.forEach { tag ->
                        val active = tag in selectedPraises
                        FilterChip(
                            selected = active,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (active) selectedPraises.remove(tag) else selectedPraises.add(tag)
                            },
                            label = {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                                )
                            },
                            modifier = Modifier.heightIn(min = 42.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NusantaraColors.PrimaryTint,
                                containerColor = NusantaraColors.SurfaceCard,
                            ),
                        )
                    }
                }

                // Real working toggle to save driver as GoCommute favorite
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = NusantaraColors.SurfaceCard,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Simpan sebagai Driver Favorit GoCommute", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "Diprioritaskan untuk rute komuter harian berikutnya.",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Switch(
                            checked = saveFavoriteDriver,
                            onCheckedChange = { checked ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                saveFavoriteDriver = checked
                                val sub = commuteSub ?: return@Switch
                                scope.launch {
                                    repository.saveCommuteConfiguration(
                                        packageName = sub.packageName,
                                        scheduleLabel = sub.scheduleLabel,
                                        fixedFareCap = sub.fixedFareCap,
                                        preferredDriverId = if (checked) trip.driver.driverId else null,
                                        waypoints = sub.waypoints,
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }

        // Eco Impact Badge Card (SCR-10)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = if (earnedEco) NusantaraColors.SecondaryTeal else NusantaraColors.SurfaceDark,
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Eco, contentDescription = null, tint = Color.White)
                    Text(
                        text = if (earnedEco) "BADGE KOMUTER HIJAU" else "JEJAK KARBON PERJALANAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                }
                if (earnedEco) {
                    Text(
                        text = "Kamu Menghemat ${summary.co2SavedGram}g CO2 (+${summary.pointsEarned} Eco-Points)",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    Text(
                        text = "Berkendara dengan armada ${trip.vehiclePower.name} berkontribusi pada udara kota yang lebih bersih.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            NativeIntents.shareEcoMilestone(context, summary.co2SavedGram, summary.pointsEarned)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = NusantaraColors.SecondaryTeal,
                        ),
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Text(text = "Bagikan Aksi Peduli Bumi", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Text(
                        text = "0 gram CO2 dihemat (${VehiclePower.ICE.name})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Pilih GoGreen EV atau GoBareng di perjalanan berikutnya untuk meraih Eco-Points.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }

        Button(
            onClick = onOpenGoGreen,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NusantaraColors.PrimaryFilled,
                contentColor = Color.White,
            ),
        ) {
            Text(text = "Buka Dasbor GoGreen & Tukar Poin", style = MaterialTheme.typography.labelLarge)
        }

        OutlinedButton(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, NusantaraColors.Border),
        ) {
            Text(
                text = "Kembali ke Beranda",
                style = MaterialTheme.typography.labelLarge,
                color = NusantaraColors.TextPrimary,
            )
        }
    }
}
