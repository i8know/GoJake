package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.QrisMerchant

data class HelpFaqItem(
    val id: String,
    val question: String,
    val answer: String,
)

object HelpAndQrisRules {
    const val MIN_QRIS_AMOUNT = 1_000
    const val MAX_QRIS_AMOUNT = 2_000_000

    val TICKET_CATEGORIES: List<String> = listOf(
        "Barang Tertinggal",
        "Tarif & Promo",
        "Keamanan GoSafe",
        "GoPay & QRIS",
        "Lainnya",
    )

    val FAQ_ITEMS: List<HelpFaqItem> = listOf(
        HelpFaqItem(
            id = "faq-lost-item",
            question = "Barang tertinggal di kendaraan mitra?",
            answer = "Buka Riwayat Perjalanan untuk melihat plat nomor & nama mitra, lalu kirim laporan lewat formulir di bawah agar tim Satgas menghubungi mitra dalam 15 menit.",
        ),
        HelpFaqItem(
            id = "faq-gosafe",
            question = "Bagaimana cara kerja GoSafe SOS & Audio AES-256?",
            answer = "Saat tombol SOS 1-Ketuk ditekan, aplikasi otomatis merekam audio kabin terenkripsi AES-256 di perangkat dan mengirimkan tautan Live Guardian ke kontak darurat serta Satgas 1193.",
        ),
        HelpFaqItem(
            id = "faq-promo",
            question = "Kenapa voucher promo tidak bisa diterapkan?",
            answer = "Pastikan tarif memenuhi batas minimal voucher (mis. HEMAT50 minimal Rp 20.000) dan untuk GOGREENEV aktifkan pilihan GoGreen EV atau prioritas armada listrik.",
        ),
        HelpFaqItem(
            id = "faq-gopay-qris",
            question = "Apakah pembayaran QRIS langsung memotong saldo GoPay?",
            answer = "Ya, pembayaran QRIS memotong saldo GoPay secara instan tanpa biaya admin dan langsung tercatat di Riwayat Mutasi dompet.",
        ),
        HelpFaqItem(
            id = "faq-offline",
            question = "Bagaimana memesan saat sinyal lemah atau tidak ada internet?",
            answer = "Gunakan Mode Sinyal Lemah untuk mengirim pesanan teks ringkas lewat cadangan SMS 3456. Antrean akan otomatis tersinkron saat koneksi pulih.",
        ),
    )

    val QRIS_MERCHANTS: List<QrisMerchant> = listOf(
        QrisMerchant(
            merchantId = "mrc-kopi",
            name = "Kopi Keliling Nusantara",
            category = "Minuman",
            location = "SCBD Park, Jakarta Selatan",
            defaultAmount = 24_000,
        ),
        QrisMerchant(
            merchantId = "mrc-mrt",
            name = "Tiket MRT Jakarta",
            category = "Transit",
            location = "Stasiun MRT Fatmawati",
            defaultAmount = 14_000,
        ),
        QrisMerchant(
            merchantId = "mrc-parkir",
            name = "Parkir Digital SCBD",
            category = "Parkir",
            location = "Kawasan SCBD Lot 18",
            defaultAmount = 12_000,
        ),
        QrisMerchant(
            merchantId = "mrc-refill",
            name = "ZeroWaste Eco-Refill Mart",
            category = "Belanja",
            location = "Kemang Raya, Jakarta Selatan",
            defaultAmount = 38_000,
        ),
    )

    fun validateSupportTicket(subject: String, details: String): ValidationResult {
        if (subject.trim().length < 4) {
            return ValidationResult(ok = false, errorMessage = "Ringkasan kendala minimal 4 karakter.")
        }
        if (details.trim().length < 10) {
            return ValidationResult(ok = false, errorMessage = "Jelaskan detail kendala minimal 10 karakter agar tim mudah membantu.")
        }
        return ValidationResult(ok = true)
    }

    fun validateQrisPayment(balance: Int, amount: Int): ValidationResult {
        if (amount < MIN_QRIS_AMOUNT) {
            return ValidationResult(ok = false, errorMessage = "Minimal pembayaran QRIS adalah Rp 1.000.")
        }
        if (amount > MAX_QRIS_AMOUNT) {
            return ValidationResult(ok = false, errorMessage = "Maksimal pembayaran QRIS per transaksi adalah Rp 2.000.000.")
        }
        if (amount > balance) {
            return ValidationResult(ok = false, errorMessage = "Saldo GoPay tidak mencukupi. Isi saldo terlebih dahulu.")
        }
        return ValidationResult(ok = true)
    }
}
