package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.rules.HelpAndQrisRules
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HelpAndQrisRulesTest {

    @Test
    fun validateSupportTicket_enforcesMinimumSubjectAndDetailLengths() {
        assertFalse(HelpAndQrisRules.validateSupportTicket("abc", "Detail yang cukup panjang sekali").ok)
        assertFalse(HelpAndQrisRules.validateSupportTicket("Barang Tertinggal", "pendek").ok)
        assertTrue(HelpAndQrisRules.validateSupportTicket("Barang Tertinggal", "Payung lipat hitam tertinggal di kursi belakang GoCar.").ok)
    }

    @Test
    fun validateQrisPayment_checksMinMaxAndSufficientGoPayBalance() {
        assertFalse(HelpAndQrisRules.validateQrisPayment(balance = 100_000, amount = 500).ok)
        assertFalse(HelpAndQrisRules.validateQrisPayment(balance = 5_000_000, amount = 2_500_000).ok)
        assertFalse(HelpAndQrisRules.validateQrisPayment(balance = 20_000, amount = 24_000).ok)
        assertTrue(HelpAndQrisRules.validateQrisPayment(balance = 185_000, amount = 24_000).ok)
    }
}
