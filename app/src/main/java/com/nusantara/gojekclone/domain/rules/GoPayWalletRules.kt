package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.WalletTransaction
import com.nusantara.gojekclone.domain.model.WalletTxType

data class QuickTransferContact(
    val name: String,
    val phone: String,
    val tag: String,
)

object GoPayWalletRules {
    const val DEFAULT_INITIAL_BALANCE = 185_000
    const val MIN_TOP_UP = 10_000
    const val MAX_TOP_UP = 5_000_000
    const val MIN_TRANSFER = 5_000
    const val MAX_TRANSFER = 2_000_000
    const val GOPAY_PIN_LENGTH = 6
    const val DEFAULT_GOPAY_PIN = "123456"

    val TOP_UP_PRESETS: List<Int> = listOf(50_000, 100_000, 250_000, 500_000)
    val TOP_UP_CHANNELS: List<String> = listOf("BCA Virtual Account", "Mandiri Livin'", "QRIS Instan")
    val TRANSFER_PRESETS: List<Int> = listOf(15_000, 25_000, 50_000, 100_000)
    val QUICK_CONTACTS: List<QuickTransferContact> = listOf(
        QuickTransferContact("Rina Wijaya", "+62 812-8800-1122", "Patungan GoBareng"),
        QuickTransferContact("Andi Pratama", "+62 813-7744-9901", "Rekan Kantor"),
        QuickTransferContact("Budi Santoso", "+62 811-2233-4455", "Keluarga"),
    )

    fun validateTopUp(amount: Int): ValidationResult {
        if (amount < MIN_TOP_UP) {
            return ValidationResult(ok = false, errorMessage = "Minimal isi saldo GoPay adalah Rp 10.000.")
        }
        if (amount > MAX_TOP_UP) {
            return ValidationResult(ok = false, errorMessage = "Maksimal isi saldo per transaksi adalah Rp 5.000.000.")
        }
        return ValidationResult(ok = true)
    }

    fun validateTransfer(balance: Int, recipient: String, amount: Int): ValidationResult {
        if (recipient.trim().length < 3) {
            return ValidationResult(ok = false, errorMessage = "Masukkan nama atau nomor tujuan GoPay minimal 3 karakter.")
        }
        if (amount < MIN_TRANSFER) {
            return ValidationResult(ok = false, errorMessage = "Minimal transfer GoPay adalah Rp 5.000.")
        }
        if (amount > MAX_TRANSFER) {
            return ValidationResult(ok = false, errorMessage = "Maksimal transfer GoPay adalah Rp 2.000.000.")
        }
        if (balance < amount) {
            return ValidationResult(ok = false, errorMessage = "Saldo GoPay tidak mencukupi untuk nominal transfer ini.")
        }
        return ValidationResult(ok = true)
    }

    fun canPayWithGoPay(balance: Int, fare: Int): Boolean {
        return fare >= 0 && balance >= fare
    }

    fun validateGoPayPinFormat(pin: String): ValidationResult {
        if (pin.length != GOPAY_PIN_LENGTH || !pin.all { it.isDigit() }) {
            return ValidationResult(
                ok = false,
                errorMessage = "PIN GoPay wajib terdiri dari tepat $GOPAY_PIN_LENGTH digit angka.",
            )
        }
        return ValidationResult(ok = true)
    }

    fun verifyGoPayPin(entered: String, expected: String): Boolean {
        if (entered.length != GOPAY_PIN_LENGTH || expected.length != GOPAY_PIN_LENGTH) return false
        return entered == expected
    }

    fun initialTransactions(nowMs: Long = System.currentTimeMillis()): List<WalletTransaction> = listOf(
        WalletTransaction(
            txId = "tx-seed-ev",
            type = WalletTxType.RIDE_PAYMENT,
            title = "Pembayaran GoGreen EV",
            subtitle = "Stasiun MRT Fatmawati ke SCBD Tower 2",
            amountDelta = -30_000,
            createdAtEpochMs = nowMs - 86_400_000L,
        ),
        WalletTransaction(
            txId = "tx-seed-car",
            type = WalletTxType.RIDE_PAYMENT,
            title = "Pembayaran GoCar",
            subtitle = "SCBD Tower 2 ke Rumah (Fatmawati)",
            amountDelta = -35_000,
            createdAtEpochMs = nowMs - 172_800_000L,
        ),
        WalletTransaction(
            txId = "tx-seed-topup",
            type = WalletTxType.TOP_UP,
            title = "Isi Saldo GoPay",
            subtitle = "BCA Virtual Account • Instan",
            amountDelta = 250_000,
            createdAtEpochMs = nowMs - 259_200_000L,
        ),
    )
}
