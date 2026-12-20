package com.nusantara.gojekclone.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.domain.rules.GoPayWalletRules
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoPayPinSheet(
    title: String,
    subtitle: String,
    hintText: String? = null,
    onPinCompleted: (String) -> String?, // returns null on success, or error message to show and reset
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val spec = rememberResponsiveSpec()
    val keyHeight = spec.pinKeyHeightDp.dp
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun pushDigit(digit: String) {
        if (entered.length >= GoPayWalletRules.GOPAY_PIN_LENGTH) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        errorMsg = null
        val next = entered + digit
        entered = next
        if (next.length == GoPayWalletRules.GOPAY_PIN_LENGTH) {
            val err = onPinCompleted(next)
            if (err != null) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                errorMsg = err
                entered = ""
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NusantaraColors.Canvas,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (spec.isShortHeight || spec.isLandscape) 8.dp else 12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(NusantaraColors.InfoTint, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = NusantaraColors.TertiaryInk,
                    modifier = Modifier.size(24.dp),
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NusantaraColors.TextSecondary,
                textAlign = TextAlign.Center,
            )

            // 6 PIN Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 6.dp),
            ) {
                for (i in 0 until GoPayWalletRules.GOPAY_PIN_LENGTH) {
                    val filled = i < entered.length
                    val dotColor by animateColorAsState(
                        targetValue = when {
                            errorMsg != null -> NusantaraColors.AlertRedFilled
                            filled -> NusantaraColors.TertiaryBlue
                            else -> NusantaraColors.Border
                        },
                        animationSpec = tween(140),
                        label = "pinDot$i",
                    )
                    Box(
                        modifier = Modifier
                            .size(if (filled) 16.dp else 14.dp)
                            .background(dotColor, CircleShape),
                    )
                }
            }

            if (errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = NusantaraColors.AlertInk,
                    textAlign = TextAlign.Center,
                )
            } else if (hintText != null) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NusantaraColors.SurfaceCard,
                ) {
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // 3x4 Tactile Fintech Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("CLEAR", "0", "BACK"),
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rows.forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowKeys.forEach { key ->
                            when (key) {
                                "CLEAR" -> {
                                    Surface(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            entered = ""
                                            errorMsg = null
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(keyHeight),
                                        shape = RoundedCornerShape(14.dp),
                                        color = NusantaraColors.SurfaceCard,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "Ulang",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NusantaraColors.TextSecondary,
                                            )
                                        }
                                    }
                                }
                                "BACK" -> {
                                    Surface(
                                        onClick = {
                                            if (entered.isNotEmpty()) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                entered = entered.dropLast(1)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(keyHeight),
                                        shape = RoundedCornerShape(14.dp),
                                        color = NusantaraColors.SurfaceCard,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = "Hapus satu digit PIN",
                                                tint = NusantaraColors.TextPrimary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    Surface(
                                        onClick = { pushDigit(key) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(keyHeight),
                                        shape = RoundedCornerShape(14.dp),
                                        color = NusantaraColors.Canvas,
                                        border = BorderStroke(1.dp, NusantaraColors.Border),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = NusantaraColors.TextPrimary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
}
