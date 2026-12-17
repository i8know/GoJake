package com.nusantara.gojekclone.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface SecretKeyProvider {
    fun getOrCreateAesKey(): SecretKey
}

class AndroidKeyStoreKeyProvider(
    private val keyAlias: String = "gosafe_aes256_gcm_key",
) : SecretKeyProvider {
    override fun getOrCreateAesKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }
}

class InMemoryKeyProvider : SecretKeyProvider {
    private val key: SecretKey by lazy {
        KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    }

    override fun getOrCreateAesKey(): SecretKey = key
}

data class EncryptedAudioResult(
    val algorithm: String,
    val cipherHashSha256: String,
    val encryptedBytes: ByteArray,
    val retentionUntilIso: String,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EncryptedAudioResult) return false
        return algorithm == other.algorithm &&
            cipherHashSha256 == other.cipherHashSha256 &&
            encryptedBytes.contentEquals(other.encryptedBytes) &&
            retentionUntilIso == other.retentionUntilIso
    }

    override fun hashCode(): Int {
        var result = algorithm.hashCode()
        result = 31 * result + cipherHashSha256.hashCode()
        result = 31 * result + encryptedBytes.contentHashCode()
        result = 31 * result + retentionUntilIso.hashCode()
        return result
    }
}

/**
 * Real AES-256-GCM encryption for GoSafe cabin audio chunks and telemetry envelopes,
 * with SHA-256 digest and 30-day UU PDP retention deadline.
 */
class AudioEncryptor(
    private val keyProvider: SecretKeyProvider,
    private val secureRandom: SecureRandom = SecureRandom(),
) {
    fun encrypt(
        plainBytes: ByteArray,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): EncryptedAudioResult {
        val key = keyProvider.getOrCreateAesKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        // Let Keystore/JCE generate a fresh 12-byte GCM IV safely (AndroidKeyStore rejects caller-supplied IVs by default)
        cipher.init(Cipher.ENCRYPT_MODE, key, secureRandom)
        val iv = cipher.iv
        require(iv.size == GCM_IV_LENGTH_BYTES) { "Expected 12-byte GCM IV, got ${iv.size}" }
        val cipherText = cipher.doFinal(plainBytes)
        val combined = ByteArray(iv.size + cipherText.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)

        val digestHex = sha256Hex(combined)
        val retentionUntilIso = Instant.ofEpochMilli(nowEpochMs)
            .plus(RETENTION_DAYS, ChronoUnit.DAYS)
            .toString()

        return EncryptedAudioResult(
            algorithm = ALGORITHM_LABEL,
            cipherHashSha256 = digestHex,
            encryptedBytes = combined,
            retentionUntilIso = retentionUntilIso,
        )
    }

    fun decrypt(encryptedBytes: ByteArray): ByteArray {
        require(encryptedBytes.size > GCM_IV_LENGTH_BYTES) { "Encrypted payload too short" }
        val iv = encryptedBytes.copyOfRange(0, GCM_IV_LENGTH_BYTES)
        val cipherText = encryptedBytes.copyOfRange(GCM_IV_LENGTH_BYTES, encryptedBytes.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keyProvider.getOrCreateAesKey(), GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        return cipher.doFinal(cipherText)
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString(separator = "") { b -> "%02x".format(b) }
    }

    companion object {
        private const val ALGORITHM_LABEL = "AES-256-GCM"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH_BYTES = 12
        private const val GCM_TAG_LENGTH_BITS = 128
        private const val RETENTION_DAYS = 30L
    }
}
