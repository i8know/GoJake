package com.nusantara.gojekclone.domain.rules

import java.text.NumberFormat
import java.util.Locale

object SafetyPinAndTipRules {
    const val MAX_PICKUP_NOTE_LEN = 80
    const val MIN_TIP_AMOUNT = 2_000
    const val MAX_TIP_AMOUNT = 200_000

    val PICKUP_NOTE_PRESETS: List<String> = listOf(
        "Tunggu di lobi utama",
        "Bawa koper besar",
        "Chat saat sudah dekat",
        "Gerbang sisi selatan",
    )

    val TIP_PRESETS: List<Int> = listOf(5_000, 10_000, 20_000)

    fun generateFourDigitPin(seed: String): String {
        val cleanSeed = seed.trim().ifEmpty { "gojake-default" }
        var acc = 5381L
        for (ch in cleanSeed) {
            acc = ((acc shl 5) + acc) xor ch.code.toLong()
        }
        val normalized = (acc and 0x7FFF_FFFFL) % 9000L
        return (1000L + normalized).toString()
    }

    fun sanitizePickupNote(raw: String): String {
        val singleLine = raw
            .replace('\n', ' ')
            .replace('\r', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
        return if (singleLine.length > MAX_PICKUP_NOTE_LEN) {
            singleLine.take(MAX_PICKUP_NOTE_LEN).trimEnd()
        } else {
            singleLine
        }
    }

    fun validateDriverTip(
        balance: Int,
        tipAmount: Int,
        alreadyTipped: Boolean,
    ): ValidationResult {
        if (alreadyTipped) {
            return ValidationResult(
                ok = false,
                errorMessage = "Tip untuk perjalanan ini sudah terkirim sebelumnya.",
            )
        }
        if (tipAmount < MIN_TIP_AMOUNT) {
            return ValidationResult(
                ok = false,
                errorMessage = "Minimal tip mitra adalah Rp ${formatId(MIN_TIP_AMOUNT)}.",
            )
        }
        if (tipAmount > MAX_TIP_AMOUNT) {
            return ValidationResult(
                ok = false,
                errorMessage = "Maksimal tip mitra adalah Rp ${formatId(MAX_TIP_AMOUNT)}.",
            )
        }
        if (balance < tipAmount) {
            return ValidationResult(
                ok = false,
                errorMessage = "Saldo GoPay (Rp ${formatId(balance)}) tidak mencukupi untuk tip Rp ${formatId(tipAmount)}.",
            )
        }
        return ValidationResult(ok = true)
    }

    fun isNightHours(hourOfDay: Int): Boolean {
        val clamped = ((hourOfDay % 24) + 24) % 24
        return clamped >= 20 || clamped < 5
    }

    fun evaluateGoSafeReadiness(
        emergencyContactCount: Int,
        nightSafetyMode: Boolean,
        goPayPinEnabled: Boolean,
        hasLocationPermission: Boolean,
    ): GoSafeReadiness {
        val items = listOf(
            GoSafeCheckItem(
                id = "contacts",
                title = "Kontak Darurat Live Guardian",
                subtitle = if (emergencyContactCount > 0) "$emergencyContactCount kontak terpercaya terdaftar" else "Tambahkan minimal 1 kontak keluarga",
                done = emergencyContactCount > 0,
                actionLabel = "Atur",
            ),
            GoSafeCheckItem(
                id = "night",
                title = "Mode Perjalanan Malam & PIN Wajib",
                subtitle = if (nightSafetyMode) "Perlindungan ekstra & PIN kontras gelap aktif" else "Aktifkan untuk keamanan ekstra di malam hari",
                done = nightSafetyMode,
                actionLabel = "Aktifkan",
            ),
            GoSafeCheckItem(
                id = "gopay_pin",
                title = "PIN Keamanan GoPay 6-Digit",
                subtitle = if (goPayPinEnabled) "Melindungi setiap transaksi Transfer & QRIS" else "Aktifkan PIN 6-digit di Dompet GoPay",
                done = goPayPinEnabled,
                actionLabel = "Buka GoPay",
            ),
            GoSafeCheckItem(
                id = "gps",
                title = "Izin Lokasi GPS Akurat",
                subtitle = if (hasLocationPermission) "GPS perangkat siap memantau deviasi rute" else "Izinkan akses GPS untuk pelacakan akurat",
                done = hasLocationPermission,
                actionLabel = "Izinkan",
            ),
        )
        val completed = items.count { it.done }
        val pct = completed * 25
        val label = when {
            pct >= 100 -> "Maksimal"
            pct >= 75 -> "Kuat"
            pct >= 50 -> "Cukup"
            else -> "Perlu Dilengkapi"
        }
        return GoSafeReadiness(scorePct = pct, levelLabel = label, items = items)
    }

    private fun formatId(value: Int): String =
        NumberFormat.getNumberInstance(Locale("in", "ID")).format(value)
}

data class GoSafeCheckItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val done: Boolean,
    val actionLabel: String,
)

data class GoSafeReadiness(
    val scorePct: Int,
    val levelLabel: String,
    val items: List<GoSafeCheckItem>,
)
