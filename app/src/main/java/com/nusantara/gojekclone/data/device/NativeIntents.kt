package com.nusantara.gojekclone.data.device

import android.content.Context
import android.content.Intent
import android.net.Uri

object NativeIntents {

    const val SATGAS_EMERGENCY_NUMBER = "1193"
    const val OFFLINE_SMS_SHORTCODE = "3456"

    fun dialSatgasEmergency(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$SATGAS_EMERGENCY_NUMBER")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, intent)
    }

    fun openSmsFallbackComposer(context: Context, messageBody: String): Boolean {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$OFFLINE_SMS_SHORTCODE")).apply {
            putExtra("sms_body", messageBody)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, intent)
    }

    fun shareLiveGuardianLink(
        context: Context,
        shareToken: String,
        driverName: String,
        vehiclePlate: String,
    ): Boolean {
        val deepLink = "gojekclone://guardian/$shareToken"
        val shareText = buildString {
            appendLine("GoSafe Live Guardian: pantau perjalanan saya secara langsung.")
            appendLine("Mitra: $driverName ($vehiclePlate)")
            appendLine("Buka di aplikasi GoJake: $deepLink")
            append("Token pelacakan: $shareToken")
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "GoSafe Live Guardian")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(sendIntent, "Bagikan tautan Live Guardian").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, chooser)
    }

    private fun startSafe(context: Context, intent: Intent): Boolean {
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
