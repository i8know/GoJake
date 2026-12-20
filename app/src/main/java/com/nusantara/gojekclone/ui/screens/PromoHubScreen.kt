package com.nusantara.gojekclone.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.domain.model.EcoRedemptionRecord
import com.nusantara.gojekclone.domain.model.PromoVoucher
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.ReceiptDashedDivider
import com.nusantara.gojekclone.ui.components.SegmentedPillBar
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.components.tactilePressScale
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

@Composable
fun PromoHubScreen(
    ecoRedemptions: List<EcoRedemptionRecord>,
    onBack: () -> Unit,
    onUsePromo: (PromoVoucher) -> Unit,
    onOpenGoGreen: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val spec = rememberResponsiveSpec()
    var selectedTab by remember { mutableIntStateOf(0) }

    val allPromos = remember { SafetyAndOfflineRules.PROMO_CATALOG + SafetyAndOfflineRules.BONUS_PROMOS }

    fun copyToClipboard(code: String) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Kode Promo GoJake", code))
        scope.launch {
            snackbarHostState.showSnackbar("Kode $code disalin ke papan klip!")
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NusantaraColors.ScreenBg)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            AppTopBar(title = "Promo & Voucher Saya", onBack = onBack)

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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SegmentedPillBar(
                    labels = listOf("Promo (${allPromos.size})", "Voucher GoGreen (${ecoRedemptions.size})"),
                    selectedIndex = selectedTab,
                    onSelect = { idx ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedTab = idx
                    },
                )

                if (selectedTab == 0) {
                    allPromos.forEach { voucher ->
                        val accentFill = if (voucher.evOnly) NusantaraColors.SecondaryTeal else NusantaraColors.PrimaryFilled
                        val accentInk = if (voucher.evOnly) NusantaraColors.SecondaryInk else NusantaraColors.PrimaryInk
                        val tintColor = if (voucher.evOnly) NusantaraColors.EcoTint else NusantaraColors.PrimaryTint

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = NusantaraColors.Canvas,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Top colored coupon accent bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .background(accentFill),
                                )
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .background(tintColor, RoundedCornerShape(12.dp)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = if (voucher.evOnly) Icons.Filled.Eco else Icons.Filled.LocalOffer,
                                                contentDescription = null,
                                                tint = accentInk,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = tintColor) {
                                                Text(
                                                    text = voucher.code,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accentInk,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                )
                                            }
                                            Text(text = voucher.title, style = MaterialTheme.typography.titleMedium)
                                            Text(text = voucher.subtitle, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }

                                    ReceiptDashedDivider(modifier = Modifier.padding(vertical = 2.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { copyToClipboard(voucher.code) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 44.dp)
                                                .tactilePressScale(0.97f),
                                            shape = RoundedCornerShape(999.dp),
                                            border = BorderStroke(1.dp, NusantaraColors.Border),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = null,
                                                tint = NusantaraColors.TextPrimary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                                            Text(
                                                text = "Salin Kode",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NusantaraColors.TextPrimary,
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onUsePromo(voucher)
                                            },
                                            modifier = Modifier
                                                .weight(1.1f)
                                                .heightIn(min = 44.dp)
                                                .tactilePressScale(0.97f),
                                            shape = RoundedCornerShape(999.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = accentFill,
                                                contentColor = Color.White,
                                            ),
                                        ) {
                                            Text(text = "Pakai Sekarang", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (ecoRedemptions.isEmpty()) {
                        EmptyStateCard(
                            title = "Belum Ada Voucher GoGreen",
                            description = "Tukarkan Eco-Points hasil perjalanan listrik atau GoBareng untuk mendapatkan voucher eksklusif.",
                            actionLabel = "Buka Katalog GoGreen",
                            onAction = onOpenGoGreen,
                        )
                    } else {
                        ecoRedemptions.forEach { item ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = NusantaraColors.EcoTint.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = item.voucherCode,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = NusantaraColors.SecondaryInk,
                                        )
                                        Text(
                                            text = item.rewardTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NusantaraColors.TextPrimary,
                                        )
                                        Text(
                                            text = "Ditukar dengan ${item.pointsSpent} Eco-Points",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NusantaraColors.TextSecondary,
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { copyToClipboard(item.voucherCode) },
                                        modifier = Modifier.heightIn(min = 42.dp),
                                        shape = RoundedCornerShape(999.dp),
                                        border = BorderStroke(1.dp, NusantaraColors.SecondaryTeal),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "Salin voucher ${item.voucherCode}",
                                            tint = NusantaraColors.SecondaryInk,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                                        Text(
                                            text = "Salin",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NusantaraColors.SecondaryInk,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}
