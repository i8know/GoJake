package com.nusantara.gojekclone.data.device

import android.content.Context
import android.content.Intent
import android.net.Uri

object NativeIntents {

    const val SATGAS_EMERGENCY_NUMBER = "1193"
    const val POLICE_EMERGENCY_NUMBER = "110"
    const val OFFLINE_SMS_SHORTCODE = "3456"

    fun dialSatgasEmergency(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$SATGAS_EMERGENCY_NUMBER")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, intent)
    }

    fun dialPoliceEmergency(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$POLICE_EMERGENCY_NUMBER")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, intent)
    }

    fun shareEcoMilestone(context: Context, co2SavedGram: Int, pointsEarned: Int): Boolean {
        val text = "Saya baru menghemat $co2SavedGram gram CO2 dan meraih +$pointsEarned Eco-Points bersama GoJake GoGreen!"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Aksi Peduli Bumi GoJake")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, "Bagikan pencapaian GoGreen").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, chooser)
    }

    fun shareTripReceipt(context: Context, subject: String, receiptText: String): Boolean {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, receiptText)
        }
        val chooser = Intent.createChooser(sendIntent, "Bagikan struk perjalanan").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startSafe(context, chooser)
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
