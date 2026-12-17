package com.nusantara.gojekclone

import com.nusantara.gojekclone.data.local.OfflineOrderDao
import com.nusantara.gojekclone.data.local.OfflineOrderEntity
import com.nusantara.gojekclone.data.remote.RemoteSyncGateway
import com.nusantara.gojekclone.data.repository.OfflineSyncCoordinator
import com.nusantara.gojekclone.domain.model.FallbackChannel
import com.nusantara.gojekclone.domain.model.OfflineOrderItem
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineSyncReattributionTest {

    private class FakeOfflineOrderDao : OfflineOrderDao {
        val rows = mutableListOf<OfflineOrderEntity>()
        private val flow = MutableStateFlow<List<OfflineOrderEntity>>(emptyList())

        override fun observeAll(): Flow<List<OfflineOrderEntity>> = flow
        override suspend fun getAll(): List<OfflineOrderEntity> = rows.toList()

        override suspend fun insertIgnore(item: OfflineOrderEntity): Long {
            if (rows.any { it.idempotencyToken == item.idempotencyToken }) return -1L
            rows.add(item)
            flow.value = rows.toList()
            return rows.size.toLong()
        }

        override suspend fun attributeAnonymousOrders(userId: String) {
            for (i in rows.indices) {
                if (rows[i].userId == null) {
                    rows[i] = rows[i].copy(userId = userId)
                }
            }
            flow.value = rows.toList()
        }

        override suspend fun updateSyncState(queueId: String, syncState: String, userId: String?) {
            val idx = rows.indexOfFirst { it.queueId == queueId }
            if (idx >= 0) {
                rows[idx] = rows[idx].copy(syncState = syncState, userId = rows[idx].userId ?: userId)
                flow.value = rows.toList()
            }
        }
    }

    @Test
    fun remoteSync_requiresLoginWhenAnonymous_thenReattributesAndSyncsAfterSignIn() = runTest {
        val dao = FakeOfflineOrderDao()
        dao.insertIgnore(
            OfflineOrderEntity(
                queueId = "q-anon-1",
                userId = null,
                idempotencyToken = "tok-anon-01",
                compressedPayload = """{"u":"anon","o":"Fatmawati","d":"SCBD","s":"GoRide","f":26000}""",
                payloadBytes = 64,
                fallbackChannel = FallbackChannel.SMS.name,
                syncState = SyncState.PEND.name,
                orderId = "ORD-AND-10001",
                serviceType = ServiceType.GORIDE.name,
                origin = "Fatmawati",
                destination = "SCBD",
                estimatedFare = 26000,
                smsSummary = "GOJAKE ORD-AND-10001 GORIDE",
                createdAtIso = "2026-12-17T03:00:00Z",
            ),
        )

        val syncedRemoteUserIds = mutableListOf<String>()
        val fakeRemote = object : RemoteSyncGateway {
            override val isConfigured: Boolean = true
            override suspend fun syncOfflineOrder(userId: String, item: OfflineOrderItem): Boolean {
                syncedRemoteUserIds.add(userId)
                return item.userId == userId
            }
        }

        val coordinator = OfflineSyncCoordinator(dao, fakeRemote)

        val beforeLogin = coordinator.syncPendingOrders(authenticatedUserId = null, isSandboxMode = false)
        assertTrue(beforeLogin.requiresLogin)
        assertEquals(0, beforeLogin.syncedCount)
        assertEquals(SyncState.PEND.name, dao.rows.first().syncState)

        val afterLogin = coordinator.syncPendingOrders(authenticatedUserId = "uid-siska-42", isSandboxMode = false)
        assertFalse(afterLogin.requiresLogin)
        assertEquals(1, afterLogin.syncedCount)
        assertEquals(listOf("uid-siska-42"), syncedRemoteUserIds)
        assertEquals("uid-siska-42", dao.rows.first().userId)
        assertEquals(SyncState.SYNCED.name, dao.rows.first().syncState)
    }
}
