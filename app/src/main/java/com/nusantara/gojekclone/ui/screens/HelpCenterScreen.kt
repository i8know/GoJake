package com.nusantara.gojekclone.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.SupportTicket
import com.nusantara.gojekclone.domain.rules.HelpAndQrisRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.ErrorStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import kotlinx.coroutines.launch

@Composable
fun HelpCenterScreen(
    repository: GoJakeRepository,
    tickets: List<SupportTicket>,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val spec = rememberResponsiveSpec()

    var expandedFaqId by remember { mutableStateOf<String?>(HelpAndQrisRules.FAQ_ITEMS.first().id) }
    var selectedCategory by remember { mutableStateOf(HelpAndQrisRules.TICKET_CATEGORIES.first()) }
    var subject by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NusantaraColors.ScreenBg)
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            AppTopBar(title = "Bantuan GoJake", onBack = onBack)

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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Emergency Satgas 1193 Quick Strip
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        NativeIntents.dialSatgasEmergency(context)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = NusantaraColors.AlertRedContainer,
                    border = BorderStroke(1.dp, NusantaraColors.AlertRedFilled),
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
                                .size(42.dp)
                                .background(NusantaraColors.AlertRedFilled, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Butuh Bantuan Darurat 24/7?",
                                style = MaterialTheme.typography.titleMedium,
                                color = NusantaraColors.OnAlertRedContainer,
                            )
                            Text(
                                text = "Ketuk untuk menghubungi Hotline Satgas GoSafe (1193)",
                                style = MaterialTheme.typography.bodySmall,
                                color = NusantaraColors.OnAlertRedContainer,
                            )
                        }
                    }
                }

                Text(text = "Pertanyaan Populer (FAQ)", style = MaterialTheme.typography.titleMedium)

                // Unified Grouped FAQ Accordion Card (replaces individual bordered boxes)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = NusantaraColors.Canvas,
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HelpAndQrisRules.FAQ_ITEMS.forEachIndexed { idx, faq ->
                            val expanded = expandedFaqId == faq.id
                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    expandedFaqId = if (expanded) null else faq.id
                                },
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.Transparent,
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = faq.question,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (expanded) NusantaraColors.PrimaryInk else NusantaraColors.TextPrimary,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Icon(
                                            imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                            contentDescription = if (expanded) "Tutup jawaban" else "Buka jawaban",
                                            tint = if (expanded) NusantaraColors.PrimaryInk else NusantaraColors.TextSecondary,
                                        )
                                    }
                                    AnimatedVisibility(
                                        visible = expanded,
                                        enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                                        exit = shrinkVertically(tween(180)) + fadeOut(tween(150)),
                                    ) {
                                        Text(
                                            text = faq.answer,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NusantaraColors.TextSecondary,
                                            modifier = Modifier.padding(top = 8.dp),
                                        )
                                    }
                                }
                            }
                            if (idx < HelpAndQrisRules.FAQ_ITEMS.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = NusantaraColors.Border,
                                )
                            }
                        }
                    }
                }

                // Report Issue Ticket Form
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = NusantaraColors.Canvas,
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = NusantaraColors.PrimaryInk)
                            Text(text = "Kirim Laporan Kendala", style = MaterialTheme.typography.titleMedium)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HelpAndQrisRules.TICKET_CATEGORIES.forEach { cat ->
                                val active = selectedCategory == cat
                                FilterChip(
                                    selected = active,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedCategory = cat
                                    },
                                    label = {
                                        Text(
                                            text = cat,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) NusantaraColors.PrimaryInk else NusantaraColors.TextSecondary,
                                        )
                                    },
                                    modifier = Modifier.heightIn(min = 40.dp),
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NusantaraColors.PrimaryTint,
                                        containerColor = NusantaraColors.SurfaceCard,
                                    ),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            label = { Text("Ringkasan Kendala") },
                            placeholder = { Text("Mis. Payung tertinggal di GoCar") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = details,
                            onValueChange = { details = it },
                            label = { Text("Detail Kejadian") },
                            placeholder = { Text("Jelaskan waktu perjalanan atau detail yang perlu dibantu...") },
                            minLines = 3,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (formError != null) {
                            ErrorStateCard(title = "Form Belum Lengkap", message = formError.orEmpty())
                        }

                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                val (res, created) = repository.submitSupportTicket(selectedCategory, subject, details)
                                if (res.ok && created != null) {
                                    formError = null
                                    subject = ""
                                    details = ""
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Laporan terkirim! Kode tiket: ${created.ticketId}")
                                    }
                                } else {
                                    formError = res.errorMessage
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp),
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NusantaraColors.PrimaryFilled,
                                contentColor = Color.White,
                            ),
                        ) {
                            Text(text = "Kirim Laporan & Buat Tiket", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                if (tickets.isNotEmpty()) {
                    Text(text = "Tiket Laporan Kamu (${tickets.size})", style = MaterialTheme.typography.titleMedium)
                    tickets.forEach { tkt ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = NusantaraColors.Canvas,
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${tkt.ticketId} • ${tkt.category}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NusantaraColors.PrimaryInk,
                                    )
                                    Surface(shape = RoundedCornerShape(6.dp), color = NusantaraColors.InfoTint) {
                                        Text(
                                            text = tkt.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NusantaraColors.TertiaryInk,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Text(text = tkt.subject, style = MaterialTheme.typography.titleMedium)
                                Text(text = tkt.details, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = Formatters.tripDate(tkt.createdAtEpochMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NusantaraColors.TextSecondary,
                                )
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
