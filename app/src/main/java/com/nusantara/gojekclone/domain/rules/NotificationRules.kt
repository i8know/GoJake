package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.AppNotificationItem
import com.nusantara.gojekclone.domain.model.NotificationCategory

object NotificationRules {
    fun initialInbox(nowMs: Long = System.currentTimeMillis()): List<AppNotificationItem> = listOf(
        AppNotificationItem(
            id = "notif-promo-hemat50",
            category = NotificationCategory.PROMO,
            title = "Voucher HEMAT50 siap dipakai hari ini",
            body = "Nikmati potongan 50% hingga Rp 12.000 untuk GoRide, GoCar, atau GoGreen EV tanpa syarat jam sibuk.",
            actionRoute = "booking/GORIDE",
            actionLabel = "Pesan Sekarang",
            createdAtEpochMs = nowMs - 1_800_000L,
            isRead = false,
        ),
        AppNotificationItem(
            id = "notif-eco-welcome",
            category = NotificationCategory.ECO,
            title = "Saldo Eco-Points kamu sudah 420 Poin",
            body = "Cukup untuk menukar voucher diskon 50% GoGreen EV (300 poin) atau kopi ramah lingkungan.",
            actionRoute = "gogreen",
            actionLabel = "Tukar Poin",
            createdAtEpochMs = nowMs - 7_200_000L,
            isRead = false,
        ),
        AppNotificationItem(
            id = "notif-gosafe-ready",
            category = NotificationCategory.SAFETY,
            title = "Perlindungan GoSafe 24/7 Aktif",
            body = "Kontak darurat keluarga telah siap menerima tautan Live Guardian kapan pun tombol SOS ditekan.",
            actionRoute = "profile",
            actionLabel = "Cek Kontak",
            createdAtEpochMs = nowMs - 86_400_000L,
            isRead = true,
        ),
    )

    fun filterByCategory(
        items: List<AppNotificationItem>,
        category: NotificationCategory?,
    ): List<AppNotificationItem> {
        val filtered = if (category == null) items else items.filter { it.category == category }
        return filtered.sortedByDescending { it.createdAtEpochMs }
    }

    fun unreadCount(items: List<AppNotificationItem>): Int = items.count { !it.isRead }
}
