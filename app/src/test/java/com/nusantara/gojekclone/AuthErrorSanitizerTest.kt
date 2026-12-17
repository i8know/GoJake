package com.nusantara.gojekclone

import com.nusantara.gojekclone.data.remote.sanitizeSupabaseAuthError
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthErrorSanitizerTest {

    @Test
    fun sanitizeSupabaseAuthError_hidesHeadersAndTranslatesInvalidCredentials() {
        val rawSdkDump = """
            invalid_credentials (Invalid login credentials: invalid_credentials)
            URL: https://example.supabase.co/auth/v1/token?grant_type=password
            Headers: [Authorization=[Bearer sb_publishable_SECRET], apikey=[sb_publishable_SECRET]]
            Http Method: POST
        """.trimIndent()

        val msg = sanitizeSupabaseAuthError(rawSdkDump, "Gagal masuk.")
        assertFalse(msg.contains("Headers"))
        assertFalse(msg.contains("sb_publishable"))
        assertFalse(msg.contains("https://"))
        assertTrue(msg.contains("Email atau kata sandi salah"))
    }

    @Test
    fun sanitizeSupabaseAuthError_stripsDebugDumpOnUnknownErrors() {
        val unknownDump = "Some unexpected auth error\nURL: https://x.supabase.co\nHeaders: [apikey=abc]"
        val msg = sanitizeSupabaseAuthError(unknownDump, "Gagal masuk.")
        assertFalse(msg.contains("Headers"))
        assertFalse(msg.contains("https://"))
        assertTrue(msg == "Some unexpected auth error")
    }
}
