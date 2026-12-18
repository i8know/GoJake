package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.rules.DriverChatRules
import org.junit.Assert.assertTrue
import org.junit.Test

class DriverChatRulesTest {

    @Test
    fun initialGreeting_includesDriverFirstNameAndOrigin() {
        val greeting = DriverChatRules.initialGreeting("Dewi Kartika", "Stasiun MRT Fatmawati")
        assertTrue(greeting.contains("Dewi"))
        assertTrue(greeting.contains("Stasiun MRT Fatmawati"))
    }

    @Test
    fun generateContextualReply_matchesIndonesianRiderPrompts() {
        val lobbyReply = DriverChatRules.generateContextualReply("Saya tunggu di lobi utama", "Bambang Prasetyo", 9)
        assertTrue(lobbyReply.contains("lobi", ignoreCase = true))

        val etaReply = DriverChatRules.generateContextualReply("Sudah sampai mana Pak?", "Bambang Prasetyo", 7)
        assertTrue(etaReply.contains("7 menit"))

        val clothReply = DriverChatRules.generateContextualReply("Saya pakai baju gelap", "Bambang Prasetyo", 5)
        assertTrue(clothReply.contains("hazard", ignoreCase = true))

        val fallbackReply = DriverChatRules.generateContextualReply("Terima kasih Pak", "Bambang Prasetyo", 5)
        assertTrue(fallbackReply.contains("Bambang"))
    }
}
