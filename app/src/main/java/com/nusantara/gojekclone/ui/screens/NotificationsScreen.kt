package com.nusantara.gojekclone.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.nusantara.gojekclone.domain.model.AppNotificationItem
import com.nusantara.gojekclone.domain.model.NotificationCategory
import com.nusantara.gojekclone.domain.rules.NotificationRules
import com.nusantara.gojekclone.ui.components.AppTopBar
import com.nusantara.gojekclone.ui.components.EmptyStateCard
import com.nusantara.gojekclone.ui.components.Formatters
import com.nusantara.gojekclone.ui.theme.NusantaraColors

@Composable
fun NotificationsScreen(
    items: List<AppNotificationItem>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onNavigateRoute: (String) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var selectedCategory by remember { mutableStateOf<NotificationCategory?>(null) }
    val unread = NotificationRules.unreadCount(items)
    val filtered = remember(items, selectedCategory) {
        NotificationRules.filterByCategory(items, selectedCategory)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NusantaraColors.ScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AppTopBar(
            title = "Kotak Masuk",
            onBack = onBack,
            trailing = {
                if (unread > 0) {
                    TextButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onMarkAllRead()
                        },
                    ) {
                        Text(
                            text = "Tandai Dibaca",
                            style = MaterialTheme.typography.labelMedium,
                            color = NusantaraColors.PrimaryInk,
                        )
                    }
                }
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val categories: List<Pair<NotificationCategory?, String>> = listOf(
                null to "Semua (${items.size})",
                NotificationCategory.PROMO to "Promo",
                NotificationCategory.TRIP to "Perjalanan",
                NotificationCategory.ECO to "GoGreen",
                NotificationCategory.SAFETY to "GoSafe",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { (cat, label) ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedCategory = cat
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) NusantaraColors.PrimaryFilled else NusantaraColors.TextSecondary,
                            )
                        },
                        modifier = Modifier.heightIn(min = 42.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NusantaraColors.PrimaryTint,
                            containerColor = NusantaraColors.Canvas,
                        ),
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    title = "Belum Ada Notifikasi",
                    description = "Pemberitahuan promo, poin GoGreen, dan perjalanan akan muncul di sini.",
                    actionLabel = if (selectedCategory != null) "Tampilkan Semua" else "Kembali",
                    onAction = {
                        if (selectedCategory != null) selectedCategory = null else onBack()
                    },
                )
            } else {
                filtered.forEach { notif ->
                    NotificationCard(
                        item = notif,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onMarkRead(notif.id)
                            onNavigateRoute(notif.actionRoute)
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun NotificationCard(
    item: AppNotificationItem,
    onClick: () -> Unit,
) {
    val (icon, bg, fg) = when (item.category) {
        NotificationCategory.PROMO -> Triple(Icons.Filled.LocalOffer, NusantaraColors.PrimaryTint, NusantaraColors.PrimaryFilled)
        NotificationCategory.TRIP -> Triple(Icons.Filled.DirectionsCar, NusantaraColors.InfoTint, NusantaraColors.TertiaryBlue)
        NotificationCategory.ECO -> Triple(Icons.Filled.Eco, NusantaraColors.EcoTint, NusantaraColors.SecondaryTeal)
        NotificationCategory.SAFETY -> Triple(Icons.Filled.Shield, NusantaraColors.PrimaryTint, NusantaraColors.PrimaryFilled)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (item.isRead) NusantaraColors.Canvas else NusantaraColors.PrimaryTint.copy(alpha = 0.24f),
        border = BorderStroke(
            width = if (item.isRead) 1.dp else 1.5.dp,
            color = if (item.isRead) NusantaraColors.Border else NusantaraColors.PrimaryAccent.copy(alpha = 0.6f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(bg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = item.category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                        )
                        if (!item.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(NusantaraColors.PrimaryAccent, CircleShape),
                            )
                        }
                    }
                    Text(
                        text = Formatters.tripDate(item.createdAtEpochMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = NusantaraColors.TextSecondary,
                    )
                }

                Text(text = item.title, style = MaterialTheme.typography.titleMedium, color = NusantaraColors.TextPrimary)
                Text(text = item.body, style = MaterialTheme.typography.bodySmall, color = NusantaraColors.TextSecondary)

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = item.actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = fg,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
