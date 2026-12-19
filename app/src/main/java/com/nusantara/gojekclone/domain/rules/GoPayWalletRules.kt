package com.nusantara.gojekclone.domain.rules

import com.nusantara.gojekclone.domain.model.WalletTransaction
import com.nusantara.gojekclone.domain.model.WalletTxType

object GoPayWalletRules {
    const val DEFAULT_INITIAL_BALANCE = 185_000
    const val MIN_TOP_UP = 10_000
    const val MAX_TOP_UP = 5_000_000

    val TOP_UP_PRESETS: List<Int> = listOf(50_000, 100_000, 250_000, 500_000)
    val TOP_UP_CHANNELS: List<String> = listOf("BCA Virtual Account", "Mandiri Livin'", "QRIS Instan")

    fun validateTopUp(amount: Int): ValidationResult {
        if (amount < MIN_TOP_UP) {
            return ValidationResult(ok = false, errorMessage = "Minimal isi saldo GoPay adalah Rp 10.000.")
        }
        if (amount > MAX_TOP_UP) {
            return ValidationResult(ok = false, errorMessage = "Maksimal isi saldo per transaksi adalah Rp 5.000.000.")
        }
        return ValidationResult(ok = true)
    }

    fun canPayWithGoPay(balance: Int, fare: Int): Boolean {
        return fare >= 0 && balance >= fare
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
