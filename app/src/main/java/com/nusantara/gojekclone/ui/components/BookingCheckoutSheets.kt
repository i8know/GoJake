package com.nusantara.gojekclone.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.PromoVoucher
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.theme.NusantaraColors

fun paymentMethodIcon(method: PaymentMethod): ImageVector = when (method) {
    PaymentMethod.GOPAY -> Icons.Filled.AccountBalanceWallet
    PaymentMethod.QRIS -> Icons.Filled.QrCode2
    PaymentMethod.CASH -> Icons.Filled.Payments
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodSheet(
    selected: PaymentMethod,
    goPayBalance: Int,
    requiredFare: Int,
    onSelect: (PaymentMethod) -> Unit,
    onOpenGoPayTopUp: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = "Pilih Metode Pembayaran", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Tarif final langsung dipotong promo dan ditampilkan di struk akhir.",
                style = MaterialTheme.typography.bodySmall,
            )

            PaymentMethod.entries.forEach { method ->
                val active = method == selected
                val isGoPayLow = method == PaymentMethod.GOPAY && goPayBalance < requiredFare
                val dynamicSubtitle = when (method) {
                    PaymentMethod.GOPAY -> if (isGoPayLow) {
                        "Saldo ${Formatters.rupiah(goPayBalance)} (kurang untuk tarif ini)"
                    } else {
                        "Saldo ${Formatters.rupiah(goPayBalance)} • Instan"
                    }
                    else -> method.subtitle
                }
                Surface(
                    onClick = { onSelect(method) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) NusantaraColors.PrimaryTint.copy(alpha = 0.5f) else NusantaraColors.SurfaceCard,
                    border = BorderStroke(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) NusantaraColors.PrimaryAccent else NusantaraColors.Border,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    if (method == PaymentMethod.GOPAY) NusantaraColors.InfoTint else NusantaraColors.PrimaryTint,
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = paymentMethodIcon(method),
                                contentDescription = null,
                                tint = if (method == PaymentMethod.GOPAY) NusantaraColors.TertiaryBlue else NusantaraColors.PrimaryFilled,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = method.label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = dynamicSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isGoPayLow) NusantaraColors.WarningText else NusantaraColors.TextSecondary,
                            )
                        }
                        if (isGoPayLow) {
                            TextButton(onClick = onOpenGoPayTopUp) {
                                Text(
                                    text = "Isi Saldo",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NusantaraColors.TertiaryBlue,
                                )
                            }
                        } else if (active) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Metode terpilih",
                                tint = NusantaraColors.PrimaryFilled,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromoVoucherSheet(
    vouchers: List<PromoVoucher>,
    selectedVoucher: PromoVoucher?,
    baseFare: Int,
    serviceType: ServiceType,
    evOnly: Boolean,
    onSelect: (PromoVoucher?) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Voucher Promo Tersedia", style = MaterialTheme.typography.headlineSmall)
                if (selectedVoucher != null) {
                    TextButton(onClick = { onSelect(null) }) {
                        Text(
                            text = "Lepas",
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.AlertRedFilled,
                        )
                    }
                }
            }

            vouchers.forEach { voucher ->
                val eval = SafetyAndOfflineRules.applyPromo(
                    baseFare = baseFare,
                    voucher = voucher,
                    serviceType = serviceType,
                    evOnly = evOnly,
                )
                val active = selectedVoucher?.code == voucher.code
                Surface(
                    onClick = { if (eval.eligible) onSelect(voucher) },
                    enabled = eval.eligible,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        active -> NusantaraColors.PrimaryTint.copy(alpha = 0.55f)
                        eval.eligible -> NusantaraColors.Canvas
                        else -> NusantaraColors.SurfaceCard
                    },
                    border = BorderStroke(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) NusantaraColors.PrimaryAccent else NusantaraColors.Border,
                    ),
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
                                .size(44.dp)
                                .background(
                                    if (voucher.evOnly) NusantaraColors.EcoTint else NusantaraColors.PrimaryTint,
                                    RoundedCornerShape(12.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (voucher.evOnly) Icons.Filled.Eco else Icons.Filled.LocalOffer,
                                contentDescription = null,
                                tint = if (voucher.evOnly) NusantaraColors.SecondaryTeal else NusantaraColors.PrimaryFilled,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (voucher.evOnly) NusantaraColors.EcoTint else NusantaraColors.PrimaryTint,
                                ) {
                                    Text(
                                        text = voucher.code,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (voucher.evOnly) NusantaraColors.SecondaryTeal else NusantaraColors.PrimaryFilled,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                                if (eval.eligible && eval.discountAmount > 0) {
                                    Text(
                                        text = "Hemat ${Formatters.rupiah(eval.discountAmount)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NusantaraColors.PrimaryFilled,
                                    )
                                }
                            }
                            Text(
                                text = voucher.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (eval.eligible) NusantaraColors.TextPrimary else NusantaraColors.TextSecondary,
                            )
                            Text(
                                text = if (eval.eligible) voucher.subtitle else eval.reason.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (eval.eligible) NusantaraColors.TextSecondary else NusantaraColors.WarningText,
                            )
                        }
                        if (active) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Voucher aktif",
                                tint = NusantaraColors.PrimaryFilled,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchingDriverOverlay(
    serviceType: ServiceType,
    origin: String,
    destination: String,
    paymentMethod: PaymentMethod,
    finalFare: Int,
    stageIndex: Int,
    onCancel: () -> Unit,
) {
    val radarTransition = rememberInfiniteTransition(label = "driverRadar")
    val radarPulse by radarTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "driverRadarPulse",
    )

    val stageLabel = when (stageIndex) {
        0 -> "Mencari mitra ${serviceType.label} terdekat di sekitar lokasi jemput..."
        1 -> "Menghubungi mitra berating tinggi (4.9+)..."
        else -> "Mitra ditemukan! Menyiapkan rute & pemantauan GoSafe..."
    }
    val stageProgress = when (stageIndex) {
        0 -> 0.34f
        1 -> 0.72f
        else -> 1f
    }
    val vehicleIcon = when (serviceType) {
        ServiceType.GORIDE -> Icons.Filled.TwoWheeler
        ServiceType.GOGREEN_EV -> Icons.Filled.Eco
        else -> Icons.Filled.DirectionsCar
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp),
            shape = RoundedCornerShape(26.dp),
            color = NusantaraColors.Canvas,
            shadowElevation = 12.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxR = size.minDimension / 2f
                        drawCircle(
                            color = NusantaraColors.PrimaryAccent.copy(alpha = (1f - radarPulse) * 0.34f),
                            radius = 28f + radarPulse * (maxR - 28f),
                        )
                        val secondWave = (radarPulse + 0.5f) % 1f
                        drawCircle(
                            color = NusantaraColors.PrimaryAccent.copy(alpha = (1f - secondWave) * 0.24f),
                            radius = 28f + secondWave * (maxR - 28f),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(NusantaraColors.PrimaryFilled, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = vehicleIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }

                Text(
                    text = if (stageIndex >= 2) "Mitra Ditemukan!" else "Mencari Mitra Driver",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NusantaraColors.TextPrimary,
                )
                Text(
                    text = stageLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NusantaraColors.TextSecondary,
                )

                LinearProgressIndicator(
                    progress = { stageProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = NusantaraColors.PrimaryFilled,
                    trackColor = NusantaraColors.PrimaryTint,
                    strokeCap = StrokeCap.Round,
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = NusantaraColors.SurfaceCard,
                    border = BorderStroke(1.dp, NusantaraColors.Border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$origin ke $destination",
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.TextPrimary,
                                maxLines = 1,
                            )
                            Text(
                                text = "Bayar via ${paymentMethod.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NusantaraColors.TextSecondary,
                            )
                        }
                        Text(
                            text = Formatters.rupiah(finalFare),
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.PrimaryFilled,
                        )
                    }
                }

                OutlinedButton(
                    enabled = stageIndex < 2,
                    onClick = onCancel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, NusantaraColors.AlertRedFilled),
                ) {
                    Text(
                        text = "Batalkan Pencarian",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.AlertRedFilled,
                    )
                }
            }
        }
    }
}
