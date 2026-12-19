package com.nusantara.gojekclone

import com.nusantara.gojekclone.domain.model.NotificationCategory
import com.nusantara.gojekclone.domain.rules.NotificationRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationRulesTest {

    @Test
    fun initialInbox_containsUnreadPromoAndEcoItemsSortedNewestFirst() {
        val inbox = NotificationRules.initialInbox(nowMs = 1_000_000_000L)
        assertEquals(3, inbox.size)
        assertEquals(2, NotificationRules.unreadCount(inbox))

        val sorted = NotificationRules.filterByCategory(inbox, null)
        assertTrue(sorted[0].createdAtEpochMs >= sorted[1].createdAtEpochMs)
        assertTrue(sorted[1].createdAtEpochMs >= sorted[2].createdAtEpochMs)
    }

    @Test
    fun filterByCategory_returnsOnlyMatchingNotifications() {
        val inbox = NotificationRules.initialInbox(nowMs = 1_000_000_000L)
        val promos = NotificationRules.filterByCategory(inbox, NotificationCategory.PROMO)
        assertEquals(1, promos.size)
        assertEquals(NotificationCategory.PROMO, promos.first().category)

        val eco = NotificationRules.filterByCategory(inbox, NotificationCategory.ECO)
        assertEquals(1, eco.size)
        assertEquals(NotificationCategory.ECO, eco.first().category)
    }
}
