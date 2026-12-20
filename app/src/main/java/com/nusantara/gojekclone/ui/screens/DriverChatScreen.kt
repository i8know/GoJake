package com.nusantara.gojekclone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.data.device.NativeIntents
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.domain.model.DriverChatMessage
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.rules.DriverChatRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.rememberResponsiveSpec
import com.nusantara.gojekclone.ui.components.tactilePressScale
import com.nusantara.gojekclone.ui.theme.NusantaraColors
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val chatTimeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale("in", "ID"))

@Composable
fun DriverChatScreen(
    repository: GoJakeRepository,
    activeTrip: TripRecord?,
    messages: List<DriverChatMessage>,
    isDriverTyping: Boolean,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val spec = rememberResponsiveSpec()
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    if (activeTrip == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NusantaraColors.ScreenBg)
                .statusBarsPadding(),
        ) {
            AppTopBar(title = "Chat Mitra", onBack = onBack)
            Column(modifier = Modifier.padding(16.dp)) {
                EmptyStateCard(
                    title = "Belum Ada Perjalanan Aktif",
                    description = "Ruang obrolan mitra tersedia otomatis saat perjalanan GoRide, GoCar, GoGreen EV, atau GoBareng berlangsung.",
                    actionLabel = "Kembali",
                    onAction = onBack,
                )
            }
        }
        return
    }

    LaunchedEffect(activeTrip.tripId) {
        repository.ensureDriverGreeting(activeTrip)
        repository.markDriverChatRead(activeTrip.tripId)
    }

    LaunchedEffect(messages.size, isDriverTyping) {
        repository.markDriverChatRead(activeTrip.tripId)
        val totalItems = messages.size + if (isDriverTyping) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    fun sendCurrentDraft() {
        val text = draft.trim()
        if (text.isEmpty()) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        repository.sendDriverChatMessage(activeTrip, text)
        draft = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Custom Driver Chat Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke perjalanan",
                            tint = NusantaraColors.TextPrimary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(NusantaraColors.PrimaryTint, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = activeTrip.driver.initials,
                            style = MaterialTheme.typography.titleMedium,
                            color = NusantaraColors.PrimaryInk,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = activeTrip.driver.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (activeTrip.driver.faceVerified) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = "Mitra terverifikasi",
                                    tint = NusantaraColors.PrimaryInk,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                        Text(
                            text = "${activeTrip.driver.vehiclePlate} • ${activeTrip.driver.vehicleModel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NusantaraColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            NativeIntents.dialSatgasEmergency(context)
                        },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Telepon bantuan atau mitra",
                            tint = NusantaraColors.PrimaryInk,
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = NusantaraColors.Border)
            }
        }

        // GoSafe Privacy Notice Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(NusantaraColors.PrimaryTint.copy(alpha = 0.65f))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = NusantaraColors.PrimaryInk,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "Privasi GoSafe aktif: nomor telepon Anda disamarkan dari mitra.",
                style = MaterialTheme.typography.labelSmall,
                color = NusantaraColors.PrimaryInk,
            )
        }

        // Message List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = spec.maxContentWidthDp.dp),
                contentPadding = PaddingValues(horizontal = spec.horizontalPaddingDp.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(messages, key = { it.messageId }) { msg ->
                    ChatMessageBubble(message = msg)
                }
                if (isDriverTyping) {
                    item(key = "typing-indicator") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                            Surface(
                                shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                                color = NusantaraColors.Canvas,
                                shadowElevation = 1.dp,
                            ) {
                                Text(
                                    text = "${activeTrip.driver.name.substringBefore(" ")} sedang mengetik...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NusantaraColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Replies + Message Composer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = NusantaraColors.Canvas,
            shadowElevation = 6.dp,
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = spec.maxContentWidthDp.dp)
                        .padding(top = 8.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DriverChatRules.QUICK_REPLIES.forEach { reply ->
                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    repository.sendDriverChatMessage(activeTrip, reply)
                                },
                                modifier = Modifier.tactilePressScale(0.96f),
                                shape = RoundedCornerShape(999.dp),
                                color = NusantaraColors.PrimaryTint,
                            ) {
                                Text(
                                    text = reply,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NusantaraColors.PrimaryInk,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = { Text("Tulis pesan ke mitra...", style = MaterialTheme.typography.bodyMedium) },
                            singleLine = true,
                            shape = RoundedCornerShape(999.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NusantaraColors.PrimaryFilled,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = NusantaraColors.SurfaceCard,
                                unfocusedContainerColor = NusantaraColors.SurfaceCard,
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { sendCurrentDraft() }),
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            onClick = { sendCurrentDraft() },
                            enabled = draft.isNotBlank(),
                            modifier = Modifier
                                .size(48.dp)
                                .tactilePressScale(0.94f),
                            shape = CircleShape,
                            color = if (draft.isNotBlank()) NusantaraColors.PrimaryFilled else NusantaraColors.Border,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Kirim pesan",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: DriverChatMessage) {
    val timeLabel = remember(message.sentAtEpochMs) {
        chatTimeFmt.format(Instant.ofEpochMilli(message.sentAtEpochMs).atZone(ZoneId.systemDefault()))
    }
    val fromUser = !message.fromDriver

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 290.dp),
            shape = if (fromUser) {
                RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
            } else {
                RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp)
            },
            color = if (fromUser) NusantaraColors.PrimaryFilled else NusantaraColors.Canvas,
            shadowElevation = 1.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (fromUser) Color.White else NusantaraColors.TextPrimary,
                )
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (fromUser) Color.White.copy(alpha = 0.82f) else NusantaraColors.TextSecondary,
                    )
                    if (fromUser) {
                        Icon(
                            imageVector = Icons.Filled.DoneAll,
                            contentDescription = "Terkirim",
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }
}
