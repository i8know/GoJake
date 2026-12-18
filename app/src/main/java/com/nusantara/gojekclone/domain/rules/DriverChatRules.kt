package com.nusantara.gojekclone.domain.rules

object DriverChatRules {
    val QUICK_REPLIES: List<String> = listOf(
        "Sesuai titik peta ya Pak",
        "Saya tunggu di lobi utama",
        "Tunggu sebentar 2 menit",
        "Saya pakai baju gelap",
        "Sudah sampai mana Pak?",
    )

    fun initialGreeting(driverName: String, originLabel: String): String {
        val firstName = driverName.substringBefore(" ").ifBlank { "Mitra" }
        return "Halo Kak! Saya $firstName, sudah dalam perjalanan menuju $originLabel. Mohon ditunggu ya."
    }

    fun generateContextualReply(
        userMessage: String,
        driverName: String,
        etaMinutes: Int,
    ): String {
        val normalized = userMessage.trim().lowercase()
        val firstName = driverName.substringBefore(" ").ifBlank { "Mitra" }
        return when {
            normalized.contains("lobi") || normalized.contains("depan") || normalized.contains("gerbang") || normalized.contains("pintu") ->
                "Siap Kak, nanti saya berhenti tepat di area lobi/titik tunggu tersebut. Hati-hati ya!"
            normalized.contains("tunggu") || normalized.contains("menit") || normalized.contains("sebentar") ->
                "Baik Kak, tidak masalah. Saya tunggu dengan aman di dekat titik jemput ya."
            normalized.contains("baju") || normalized.contains("jaket") || normalized.contains("warna") || normalized.contains("pakai") ->
                "Oke Kak, sudah saya catat ciri-cirinya. Nanti saya nyalakan lampu hazard saat mendekat."
            normalized.contains("mana") || normalized.contains("lama") || normalized.contains("sampai") || normalized.contains("posisi") ->
                "Posisi saya sudah dekat Kak, perkiraan tiba sekitar ${etaMinutes.coerceIn(1, 30)} menit lagi."
            normalized.contains("peta") || normalized.contains("titik") || normalized.contains("lokasi") ->
                "Siap Kak, saya ikuti titik jemput sesuai peta GoJake ya. Terima kasih!"
            else ->
                "Baik Kak, pesan diterima. Saya $firstName segera meluncur dengan aman."
        }
    }
}
