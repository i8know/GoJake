package com.nusantara.gojekclone

import com.nusantara.gojekclone.data.security.AudioEncryptor
import com.nusantara.gojekclone.data.security.InMemoryKeyProvider
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioEncryptorTest {

    @Test
    fun encryptAndDecrypt_roundTripsBytes_withUniqueIvAndSha256Hash() {
        val encryptor = AudioEncryptor(InMemoryKeyProvider())
        val plainBytes = "GoSafe cabin audio evidence frame 001".toByteArray(Charsets.UTF_8)
        val nowMs = 1_797_500_000_000L

        val first = encryptor.encrypt(plainBytes, nowEpochMs = nowMs)
        val second = encryptor.encrypt(plainBytes, nowEpochMs = nowMs)

        assertEquals("AES-256-GCM", first.algorithm)
        assertEquals(64, first.cipherHashSha256.length)
        assertTrue(first.cipherHashSha256.all { it in '0'..'9' || it in 'a'..'f' })
        assertFalse(
            "Same plaintext encrypted twice must use distinct 12-byte IVs",
            first.encryptedBytes.contentEquals(second.encryptedBytes),
        )

        assertArrayEquals(plainBytes, encryptor.decrypt(first.encryptedBytes))
        assertArrayEquals(plainBytes, encryptor.decrypt(second.encryptedBytes))

        val expectedRetention = Instant.ofEpochMilli(nowMs).plus(30, ChronoUnit.DAYS).toString()
        assertEquals(expectedRetention, first.retentionUntilIso)
    }
}
