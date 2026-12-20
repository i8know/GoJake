package com.nusantara.gojekclone.ui.screens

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.GoPayWalletState
import com.nusantara.gojekclone.domain.model.QrisMerchant
import com.nusantara.gojekclone.domain.rules.HelpAndQrisRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.GoPayPinSheet
import com.nusantara.gojekclone.ui.components.ReceiptDashedDivider
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.components.tactilePressScale
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun QrisPayScreen(
    repository: GoJakeRepository,
    wallet: GoPayWalletState,
    goPayPinEnabled: Boolean = true,
    isDefaultPin: Boolean = true,
    onBack: () -> Unit,
    onOpenGoPayTopUp: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val spec = rememberResponsiveSpec()
    var selectedMerchant by remember { mutableStateOf(HelpAndQrisRules.QRIS_MERCHANTS.first()) }
    var amountText by remember { mutableStateOf(selectedMerchant.defaultAmount.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var paidReceipt by remember { mutableStateOf<Pair<QrisMerchant, Int>?>(null) }
    var showPinPrompt by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toIntOrNull() ?: 0
    val insufficientBalance = parsedAmount > wallet.balance

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AppTopBar(title = "Bayar QRIS", onBack = onBack)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = spec.maxContentWidthDp.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spec.horizontalPaddingDp.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(spec.sectionGapDp.dp),
        ) {
            val receipt = paidReceipt
            if (receipt != null) {
                // Instant QRIS Payment Success Receipt
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = NusantaraColors.Canvas,
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(NusantaraColors.PrimaryTint, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Pembayaran berhasil",
                                tint = NusantaraColors.PrimaryInk,
                                modifier = Modifier.size(38.dp),
                            )
                        }
                        Text(text = "Pembayaran QRIS Berhasil!", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = Formatters.rupiah(receipt.second),
                            style = MaterialTheme.typography.headlineLarge,
                            color = NusantaraColors.PrimaryInk,
                        )
                        ReceiptDashedDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Merchant", style = MaterialTheme.typography.bodyMedium)
                            Text(text = receipt.first.name, style = MaterialTheme.typography.labelLarge)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Lokasi", style = MaterialTheme.typography.bodyMedium)
                            Text(text = receipt.first.location, style = MaterialTheme.typography.bodySmall)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Sisa Saldo GoPay", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = Formatters.rupiah(wallet.balance),
                                style = MaterialTheme.typography.labelLarge,
                                color = NusantaraColors.TertiaryInk,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = onBack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NusantaraColors.PrimaryFilled,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(text = "Selesai & Lihat Mutasi", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { paidReceipt = null },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 46.dp),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(text = "Bayar Merchant Lain", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                return@Column
            }

            // Stylized QRIS Viewfinder Card with subtle animated scan beam
            val scanTransition = rememberInfiniteTransition(label = "qrisScan")
            val scanProgress by scanTransition.animateFloat(
                initialValue = 0.08f,
                targetValue = 0.92f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1900, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "qrisScanLine",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(NusantaraColors.SurfaceDark),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val frameSize = size.minDimension * 0.66f
                    val left = (size.width - frameSize) / 2f
                    val top = (size.height - frameSize) / 2f
                    val right = left + frameSize
                    val bottom = top + frameSize
                    val corner = 26f
                    val stroke = 7f
                    val accent = NusantaraColors.PrimaryAccent

                    // Top-left
                    drawLine(accent, Offset(left, top + corner), Offset(left, top), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(left, top), Offset(left + corner, top), stroke, StrokeCap.Round)
                    // Top-right
                    drawLine(accent, Offset(right - corner, top), Offset(right, top), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(right, top), Offset(right, top + corner), stroke, StrokeCap.Round)
                    // Bottom-left
                    drawLine(accent, Offset(left, bottom - corner), Offset(left, bottom), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(left, bottom), Offset(left + corner, bottom), stroke, StrokeCap.Round)
                    // Bottom-right
                    drawLine(accent, Offset(right - corner, bottom), Offset(right, bottom), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(right, bottom - corner), Offset(right, bottom), stroke, StrokeCap.Round)

                    // Sweeping emerald scan beam
                    val beamY = top + frameSize * scanProgress
                    drawLine(
                        color = accent.copy(alpha = 0.55f),
                        start = Offset(left + 14f, beamY),
                        end = Offset(right - 14f, beamY),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.14f),
                ) {
                    Text(
                        text = "QRIS • GPN",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCode2,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp),
                    )
                    Text(
                        text = selectedMerchant.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Saldo GoPay ${Formatters.rupiah(wallet.balance)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
            }

            // Demo Merchant Picker
            Text(text = "Pilih Merchant QRIS Terdekat", style = MaterialTheme.typography.titleMedium)

            HelpAndQrisRules.QRIS_MERCHANTS.forEach { merchant ->
                val active = merchant.merchantId == selectedMerchant.merchantId
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedMerchant = merchant
                        amountText = merchant.defaultAmount.toString()
                        errorMessage = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .tactilePressScale(0.985f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) NusantaraColors.InfoTint.copy(alpha = 0.5f) else NusantaraColors.Canvas,
                    border = if (active) BorderStroke(1.5.dp, NusantaraColors.TertiaryBlue) else null,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(NusantaraColors.InfoTint, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = merchantIcon(merchant.category),
                                contentDescription = null,
                                tint = NusantaraColors.TertiaryInk,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = merchant.name, style = MaterialTheme.typography.titleMedium)
                            Text(text = merchant.location, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = Formatters.rupiah(merchant.defaultAmount),
                            style = MaterialTheme.typography.labelLarge,
                            color = NusantaraColors.TertiaryInk,
                        )
                    }
                }
            }

            // Editable Amount Input
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = NusantaraColors.Canvas,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            amountText = input.filter { it.isDigit() }.take(7)
                            errorMessage = null
                        },
                        label = { Text("Nominal Pembayaran (Rp)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(15_000, 25_000, 50_000).forEach { quick ->
                            val isQuickSelected = parsedAmount == quick
                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    amountText = quick.toString()
                                    errorMessage = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 40.dp)
                                    .tactilePressScale(0.96f),
                                shape = RoundedCornerShape(999.dp),
                                color = if (isQuickSelected) NusantaraColors.InfoTint else NusantaraColors.SurfaceCard,
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(
                                        text = "${quick / 1000}rb",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isQuickSelected) NusantaraColors.TertiaryInk else NusantaraColors.TextPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (errorMessage != null) {
                ErrorStateCard(title = "Pembayaran Belum Berhasil", message = errorMessage.orEmpty())
            }

            if (insufficientBalance) {
                OutlinedButton(
                    onClick = onOpenGoPayTopUp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.5.dp, NusantaraColors.TertiaryBlue),
                ) {
                    Text(
                        text = "Saldo Kurang • Isi Saldo GoPay Sekarang",
                        style = MaterialTheme.typography.labelLarge,
                        color = NusantaraColors.TertiaryInk,
                    )
                }
            }

            Button(
                enabled = parsedAmount > 0 && !insufficientBalance,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val precheck = HelpAndQrisRules.validateQrisPayment(wallet.balance, parsedAmount)
                    if (!precheck.ok) {
                        errorMessage = precheck.errorMessage
                    } else if (goPayPinEnabled) {
                        errorMessage = null
                        showPinPrompt = true
                    } else {
                        val res = repository.payQrisMerchant(selectedMerchant, parsedAmount)
                        if (res.ok) {
                            errorMessage = null
                            paidReceipt = selectedMerchant to parsedAmount
                        } else {
                            errorMessage = res.errorMessage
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
                Text(
                    text = "Bayar ${Formatters.rupiah(parsedAmount)} via GoPay",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
        }
    }

    if (showPinPrompt) {
        GoPayPinSheet(
            title = "Verifikasi PIN GoPay",
            subtitle = "Bayar QRIS ${Formatters.rupiah(parsedAmount)} ke ${selectedMerchant.name}",
            hintText = if (isDefaultPin) "PIN bawaan: 123456 • bisa diubah di Dompet GoPay" else null,
            onPinCompleted = { enteredPin ->
                if (!repository.verifyGoPayPin(enteredPin)) {
                    "PIN GoPay salah. Silakan coba lagi."
                } else {
                    showPinPrompt = false
                    val res = repository.payQrisMerchant(selectedMerchant, parsedAmount)
                    if (res.ok) {
                        errorMessage = null
                        paidReceipt = selectedMerchant to parsedAmount
                    } else {
                        errorMessage = res.errorMessage
                    }
                    null
                }
            },
            onDismiss = { showPinPrompt = false },
        )
    }
}

private fun merchantIcon(category: String): ImageVector = when (category) {
    "Minuman" -> Icons.Filled.LocalCafe
    "Transit" -> Icons.Filled.Train
    "Parkir" -> Icons.Filled.LocalParking
    else -> Icons.Filled.ShoppingBag
}
