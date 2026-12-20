package com.nusantara.gojekclone.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.CommuteSubStatus
import com.nusantara.gojekclone.domain.model.CommuteSubscriptionRecord
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.components.RouteTimelineCard
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun CommuteScreen(
    repository: GoJakeRepository,
    subscription: CommuteSubscriptionRecord?,
    onConfigureRoute: () -> Unit,
    onTripDispatched: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val spec = rememberResponsiveSpec()

    var dispatchError by remember { mutableStateOf<String?>(null) }
    val todaySlotKey = "${LocalDate.now()}-0730"
    val simulatedLiveSurgeFare = 48_000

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
        Text(text = "GoCommute", style = MaterialTheme.typography.headlineMedium)

        // Hero Anti-Surge Banner with Nusantara Green Gradient (SCR-08)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(NusantaraColors.PrimaryFilled, NusantaraColors.PrimaryDeep),
                    ),
                ),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.width * 0.36f,
                    center = Offset(size.width * 0.92f, size.height * 0.14f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.width * 0.24f,
                    center = Offset(size.width * 0.10f, size.height * 0.96f),
                )
            }
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = "JAMINAN TARIF ANTI-SURGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "Bebas Pusing Lonjakan Tarif Jam Sibuk Pagi & Sore",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                Text(
                    text = "Kunci tarif tetap untuk perjalanan harian ke kantor dengan prioritas penjemputan mitra favorit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f),
                )
            }
        }

        if (subscription == null) {
            EmptyStateCard(
                title = "Belum Ada Paket Komuter",
                description = "Atur rute harian dan mitra favorit untuk mengunci tarif tetap.",
                actionLabel = "Buat Paket GoCommute",
                onAction = onConfigureRoute,
            )
        } else {

        val isActive = subscription.status == CommuteSubStatus.ACTIVE
        val favoriteDriver = repository.driverCatalog.firstOrNull { it.driverId == subscription.preferredDriverId }
        val remainingQuota = (subscription.quotaTotal - subscription.quotaUsed).coerceAtLeast(0)
        val quotaProgress = (remainingQuota.toFloat() / subscription.quotaTotal.coerceAtLeast(1)).coerceIn(0f, 1f)
        val originLabel = subscription.waypoints.firstOrNull()?.addressLabel ?: "Stasiun MRT Fatmawati"
        val destLabel = subscription.waypoints.lastOrNull()?.addressLabel ?: "SCBD Tower 2"

        Text(text = "Langganan Sedang Berjalan", style = MaterialTheme.typography.titleMedium)

        // Active Subscription Card (SCR-08)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = NusantaraColors.Canvas,
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isActive) NusantaraColors.PrimaryTint else NusantaraColors.WarningBg,
                    ) {
                        Text(
                            text = if (isActive) "PAKET AKTIF • ${subscription.quotaTotal} TRIP" else "PAKET DIJEDA",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActive) NusantaraColors.PrimaryInk else NusantaraColors.WarningText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = subscription.scheduleLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = NusantaraColors.TextSecondary,
                    )
                }

                RouteTimelineCard(
                    originLabel = originLabel,
                    destinationLabel = destLabel,
                )

                // Locked fare strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = NusantaraColors.SurfaceCard,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Tarif Terkunci: ${Formatters.rupiah(subscription.fixedFareCap)} / trip",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.TextPrimary,
                            )
                            Text(
                                text = "Tarif jam sibuk ${Formatters.rupiah(simulatedLiveSurgeFare)}",
                                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = NusantaraColors.TextSecondary,
                            )
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = NusantaraColors.PrimaryTint) {
                            val pct = (((simulatedLiveSurgeFare - subscription.fixedFareCap).coerceAtLeast(0)) * 100) / simulatedLiveSurgeFare
                            Text(
                                text = "Hemat $pct%",
                                style = MaterialTheme.typography.labelMedium,
                                color = NusantaraColors.PrimaryInk,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                // Quota bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(text = "Sisa Kuota Langganan", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "$remainingQuota dari ${subscription.quotaTotal} Perjalanan",
                            style = MaterialTheme.typography.labelMedium,
                            color = NusantaraColors.PrimaryInk,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { quotaProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = NusantaraColors.PrimaryAccent,
                        trackColor = NusantaraColors.PrimaryTint,
                        strokeCap = StrokeCap.Round,
                    )
                    Text(
                        text = "Berlaku hingga ${subscription.validUntilDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.TextSecondary,
                    )
                }

                // Active / Pause Toggle Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isActive) "Penjemputan Terjadwal Aktif" else "Penjemputan Dijeda Sementara",
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Switch(
                        checked = isActive,
                        onCheckedChange = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch {
                                repository.toggleCommuteStatus()
                                snackbarHostState.showSnackbar(
                                    if (isActive) "Penjemputan terjadwal dijeda sementara." else "Penjemputan terjadwal diaktifkan kembali.",
                                )
                            }
                        },
                    )
                }
            }
        }

        // 3 Benefit Pills (SCR-08)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CommuteBenefitTile("Prioritas", "Driver 5.0", Icons.Filled.Star, Modifier.weight(1f))
            CommuteBenefitTile("Anti-Surge", "Tarif Tetap", Icons.Filled.Shield, Modifier.weight(1f))
            CommuteBenefitTile("Armada EV", "Hemat CO2", Icons.Filled.Eco, Modifier.weight(1f))
        }

        Text(text = "Pengaturan Rute & Rutinitas", style = MaterialTheme.typography.titleMedium)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = NusantaraColors.Canvas,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                CommuteSettingsRow(
                    title = "Atur Rute & Titik Singgah",
                    subtitle = "${subscription.waypoints.size} titik: " + subscription.waypoints.joinToString(" -> ") { it.addressLabel.substringBefore(",") },
                    icon = Icons.Filled.EditLocationAlt,
                    onClick = onConfigureRoute,
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = NusantaraColors.Border)
                CommuteSettingsRow(
                    title = "Driver Langganan Terhubung",
                    subtitle = favoriteDriver?.let { "${it.name} (${it.rating}) • Prioritas 10 detik" } ?: "Otomatis driver rating tertinggi",
                    icon = Icons.Filled.Schedule,
                    onClick = onConfigureRoute,
                )
            }
        }

        if (dispatchError != null) {
            ErrorStateCard(
                title = "Penjemputan Tidak Dapat Dibuat",
                message = dispatchError.orEmpty(),
            )
        }

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                dispatchError = null
                scope.launch {
                    val res = repository.dispatchCommuteOrder(
                        slotKey = todaySlotKey,
                        liveSurgeFare = simulatedLiveSurgeFare,
                    )
                    if (res.dispatched) {
                        snackbarHostState.showSnackbar(
                            "Driver komuter dipesan (${Formatters.rupiah(res.billedFare)}, hemat ${Formatters.rupiah(res.surgeSaved)}).",
                        )
                        onTripDispatched()
                    } else if (res.duplicatePreventedByLock) {
                        dispatchError = "Pesanan untuk jadwal pagi ini sudah aktif agar tidak terjadi pemesanan ganda."
                    } else {
                        dispatchError = res.reason ?: "Gagal memesan perjalanan komuter."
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
            Text(text = "Pesan Perjalanan Komuter Sekarang", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(8.dp))
        }
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
    }
}

@Composable
private fun CommuteBenefitTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NusantaraColors.Canvas,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = NusantaraColors.PrimaryInk, modifier = Modifier.size(20.dp))
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = NusantaraColors.TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = NusantaraColors.TextSecondary)
        }
    }
}

@Composable
private fun CommuteSettingsRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = NusantaraColors.PrimaryInk)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.labelLarge, color = NusantaraColors.TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = title,
                tint = NusantaraColors.TextSecondary,
            )
        }
    }
}
