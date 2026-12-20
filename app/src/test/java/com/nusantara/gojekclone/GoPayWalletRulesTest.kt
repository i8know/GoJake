package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.rules.GoPayWalletRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoPayWalletRulesTest {

    @Test
    fun validateTopUp_enforcesMinAndMaxBounds() {
        assertFalse(GoPayWalletRules.validateTopUp(5_000).ok)
        assertTrue(GoPayWalletRules.validateTopUp(50_000).ok)
        assertTrue(GoPayWalletRules.validateTopUp(5_000_000).ok)
        assertFalse(GoPayWalletRules.validateTopUp(5_000_001).ok)
    }

    @Test
    fun canPayWithGoPay_checksSufficientBalance_andInitialLedgerBalances() {
        assertTrue(GoPayWalletRules.canPayWithGoPay(balance = 185_000, fare = 30_000))
        assertTrue(GoPayWalletRules.canPayWithGoPay(balance = 30_000, fare = 30_000))
        assertFalse(GoPayWalletRules.canPayWithGoPay(balance = 25_000, fare = 30_000))

        val seededSum = GoPayWalletRules.initialTransactions(1_000_000L).sumOf { it.amountDelta }
        assertEquals(GoPayWalletRules.DEFAULT_INITIAL_BALANCE, seededSum)
    }

    @Test
    fun validateTransfer_enforcesRecipientBoundsAndBalance() {
        assertTrue(GoPayWalletRules.validateTransfer(100_000, "Rina Wijaya", 25_000).ok)
        assertFalse(GoPayWalletRules.validateTransfer(100_000, "AB", 25_000).ok)
        assertFalse(GoPayWalletRules.validateTransfer(100_000, "Rina Wijaya", 2_000).ok)
        assertFalse(GoPayWalletRules.validateTransfer(20_000, "Rina Wijaya", 25_000).ok)
        assertFalse(GoPayWalletRules.validateTransfer(3_000_000, "Rina Wijaya", 2_500_000).ok)
    }

    @Test
    fun goPayPinRules_validatesSixDigitsAndVerifiesExactMatch() {
        assertTrue(GoPayWalletRules.validateGoPayPinFormat("123456").ok)
        assertFalse(GoPayWalletRules.validateGoPayPinFormat("12345").ok)
        assertFalse(GoPayWalletRules.validateGoPayPinFormat("12345a").ok)
        assertFalse(GoPayWalletRules.validateGoPayPinFormat("1234567").ok)

        assertTrue(GoPayWalletRules.verifyGoPayPin("654321", "654321"))
        assertFalse(GoPayWalletRules.verifyGoPayPin("123456", "654321"))
        assertFalse(GoPayWalletRules.verifyGoPayPin("12345", "123456"))
    }
}
