package com.nusantara.gojekclone.data.remote

import com.nusantara.gojekclone.BuildConfig
import com.nusantara.gojekclone.domain.model.EmergencyContact
import com.nusantara.gojekclone.domain.model.GuardianSnapshot
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.OfflineOrderItem
import com.nusantara.gojekclone.domain.model.SafetyAlertRecord
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.model.SafetyTriggerType
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.broadcast
import io.github.jan.supabase.realtime.broadcastFlow
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class RemoteActionResult(
    val ok: Boolean,
    val message: String? = null,
    val error: String? = null,
)

data class RemoteUserSummary(
    val userId: String,
    val email: String?,
    val fullName: String?,
)

@Serializable
data class GuardianBroadcastPayload(
    val lat: Double,
    val lng: Double,
    @SerialName("deviation_km") val deviationKm: Double,
    val status: String,
    @SerialName("satgas_ticket_id") val satgasTicketId: String,
)

@Serializable
private data class GuardianRpcRow(
    @SerialName("alert_id") val alertId: String,
    @SerialName("trip_id") val tripId: String,
    @SerialName("share_token") val shareToken: String,
    @SerialName("trigger_type") val triggerType: String,
    @SerialName("alert_status") val alertStatus: String,
    @SerialName("route_status") val routeStatus: String,
    @SerialName("satgas_status") val satgasStatus: String,
    @SerialName("satgas_ticket_id") val satgasTicketId: String,
    @SerialName("live_lat") val liveLat: Double,
    @SerialName("live_lng") val liveLng: Double,
    @SerialName("deviation_km") val deviationKm: Double = 0.0,
    @SerialName("encrypted_audio_hash") val encryptedAudioHash: String,
    @SerialName("audio_retention_until") val audioRetentionUntil: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("driver_name") val driverName: String,
    @SerialName("vehicle_plate") val vehiclePlate: String,
    @SerialName("vehicle_model") val vehicleModel: String,
    @SerialName("origin_label") val originLabel: String,
    @SerialName("destination_label") val destinationLabel: String,
)

@Serializable
private data class OfflineOrderInsertRow(
    @SerialName("user_id") val userId: String,
    @SerialName("idempotency_token") val idempotencyToken: String,
    @SerialName("compressed_payload") val compressedPayloadHex: String,
    @SerialName("payload_bytes") val payloadBytes: Int,
    @SerialName("fallback_channel") val fallbackChannel: String,
    @SerialName("sync_state") val syncState: String,
    @SerialName("order_id") val orderId: String,
    @SerialName("sms_summary") val smsSummary: String?,
)

@Serializable
private data class EmergencyContactInsertRow(
    @SerialName("user_id") val userId: String,
    val name: String,
    val phone: String,
    val relation: String,
    @SerialName("is_verified") val isVerified: Boolean = true,
)

@Serializable
private data class RedeemEcoRpcRow(
    @SerialName("voucher_code") val voucherCode: String,
    @SerialName("remaining_points") val remainingPoints: Int,
    @SerialName("new_version") val newVersion: Int,
    val deduplicated: Boolean = false,
)

data class RemoteRedeemResult(
    val voucherCode: String,
    val remainingPoints: Int,
    val newVersion: Int,
    val deduplicated: Boolean,
)

@Serializable
private data class SafetyAlertInsertRow(
    @SerialName("user_id") val userId: String,
    @SerialName("trip_id") val tripId: String,
    @SerialName("trigger_type") val triggerType: String,
    @SerialName("live_share_url") val liveShareUrl: String,
    @SerialName("share_token") val shareToken: String,
    @SerialName("encrypted_audio_hash") val encryptedAudioHash: String,
    @SerialName("audio_storage_path") val audioStoragePath: String?,
    @SerialName("audio_retention_until") val audioRetentionUntil: String,
    val status: String,
    @SerialName("satgas_ticket_id") val satgasTicketId: String,
    @SerialName("current_lat") val currentLat: Double,
    @SerialName("current_lng") val currentLng: Double,
    @SerialName("deviation_km") val deviationKm: Double,
)

interface RemoteSyncGateway {
    val isConfigured: Boolean
    suspend fun syncOfflineOrder(userId: String, item: OfflineOrderItem): Boolean
}

class SupabaseGateway(
    supabaseUrl: String = BuildConfig.SUPABASE_URL,
    supabaseKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY,
) : RemoteSyncGateway {

    override val isConfigured: Boolean =
        supabaseUrl.isNotBlank() &&
            supabaseKey.isNotBlank() &&
            !supabaseUrl.contains("YOUR_PROJECT_REF") &&
            !supabaseKey.contains("YOUR_KEY")

    private val client: SupabaseClient? = if (isConfigured) {
        createSupabaseClient(supabaseUrl = supabaseUrl, supabaseKey = supabaseKey) {
            install(Auth)
            install(Postgrest)
            install(Realtime)
            install(Storage)
        }
    } else {
        null
    }

    fun currentUserOrNull(): RemoteUserSummary? {
        val user = client?.auth?.currentUserOrNull() ?: return null
        val fullName = user.userMetadata?.get("full_name")?.toString()?.trim('"')
        return RemoteUserSummary(
            userId = user.id,
            email = user.email,
            fullName = fullName,
        )
    }

    suspend fun signInWithPassword(email: String, password: String): RemoteActionResult {
        val sb = client ?: return unconfiguredError()
        return runCatching {
            sb.auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            RemoteActionResult(ok = true)
        }.getOrElse {
            RemoteActionResult(ok = false, error = sanitizeSupabaseAuthError(it.message, "Gagal masuk."))
        }
    }

    suspend fun signUpWithEmail(email: String, password: String, fullName: String): RemoteActionResult {
        val sb = client ?: return unconfiguredError()
        return runCatching {
            sb.auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
                data = buildJsonObject {
                    put("full_name", fullName.trim().ifEmpty { email.substringBefore("@") })
                }
            }
            val signedIn = sb.auth.currentSessionOrNull() != null
            RemoteActionResult(
                ok = true,
                message = if (signedIn) null else "Pendaftaran berhasil. Cek email untuk konfirmasi akun sebelum masuk.",
            )
        }.getOrElse {
            RemoteActionResult(ok = false, error = sanitizeSupabaseAuthError(it.message, "Gagal mendaftar."))
        }
    }

    suspend fun sendEmailOtp(email: String): RemoteActionResult {
        val sb = client ?: return unconfiguredError()
        return runCatching {
            sb.auth.signInWith(OTP) {
                this.email = email.trim()
            }
            RemoteActionResult(
                ok = true,
                message = "Kode OTP 6 digit telah dikirim ke ${email.trim()}.",
            )
        }.getOrElse {
            RemoteActionResult(ok = false, error = sanitizeSupabaseAuthError(it.message, "Gagal mengirim OTP."))
        }
    }

    suspend fun verifyEmailOtp(email: String, token: String): RemoteActionResult {
        val sb = client ?: return unconfiguredError()
        return runCatching {
            sb.auth.verifyEmailOtp(
                type = OtpType.Email.EMAIL,
                email = email.trim(),
                token = token.trim(),
            )
            RemoteActionResult(ok = true)
        }.getOrElse {
            RemoteActionResult(ok = false, error = sanitizeSupabaseAuthError(it.message, "Kode OTP tidak valid."))
        }
    }

    suspend fun signOut() {
        runCatching { client?.auth?.signOut() }
    }

    suspend fun uploadEncryptedAudio(
        userId: String,
        alertId: String,
        encryptedBytes: ByteArray,
    ): String? {
        val sb = client ?: return null
        val path = "$userId/$alertId.enc"
        return runCatching {
            sb.storage.from("gosafe-audio").upload(path, encryptedBytes) {
                upsert = true
            }
            path
        }.getOrNull()
    }

    suspend fun persistSafetyAlert(userId: String, alert: SafetyAlertRecord): Boolean {
        val sb = client ?: return false
        return runCatching {
            sb.postgrest.from("safety_alerts").upsert(
                SafetyAlertInsertRow(
                    userId = userId,
                    tripId = alert.tripId,
                    triggerType = alert.triggerType.name,
                    liveShareUrl = alert.liveShareUrl,
                    shareToken = alert.shareToken,
                    encryptedAudioHash = alert.encryptedAudioHash,
                    audioStoragePath = alert.audioStoragePath,
                    audioRetentionUntil = alert.audioRetentionUntilIso,
                    status = alert.status.name,
                    satgasTicketId = alert.satgasTicketId,
                    currentLat = alert.currentLocation.lat,
                    currentLng = alert.currentLocation.lng,
                    deviationKm = alert.deviationKm,
                ),
            )
            true
        }.getOrDefault(false)
    }

    suspend fun persistEmergencyContact(userId: String, contact: EmergencyContact): Boolean {
        val sb = client ?: return false
        return runCatching {
            sb.postgrest.from("emergency_contacts").insert(
                EmergencyContactInsertRow(
                    userId = userId,
                    name = contact.name,
                    phone = contact.phone,
                    relation = contact.relation,
                    isVerified = contact.isVerified,
                ),
            )
            true
        }.getOrDefault(false)
    }

    override suspend fun syncOfflineOrder(userId: String, item: OfflineOrderItem): Boolean {
        val sb = client ?: return false
        val hexPayload = "\\x" + item.compressedPayload
            .toByteArray(Charsets.UTF_8)
            .joinToString(separator = "") { b -> "%02x".format(b) }
        return runCatching {
            sb.postgrest.from("offline_order_queues").upsert(
                OfflineOrderInsertRow(
                    userId = userId,
                    idempotencyToken = item.idempotencyToken,
                    compressedPayloadHex = hexPayload,
                    payloadBytes = item.payloadBytes,
                    fallbackChannel = item.fallbackChannel.name,
                    syncState = "SYNCED",
                    orderId = item.orderId,
                    smsSummary = item.smsSummary,
                ),
            ) {
                onConflict = "idempotency_token"
            }
            true
        }.getOrDefault(false)
    }

    suspend fun fetchPublicGuardianSnapshot(shareToken: String): GuardianSnapshot? {
        val sb = client ?: return null
        return runCatching {
            val rows = sb.postgrest.rpc(
                function = "fetch_guardian_by_token",
                parameters = buildJsonObject { put("p_share_token", shareToken) },
            ).decodeList<GuardianRpcRow>()
            val row = rows.firstOrNull() ?: return null
            GuardianSnapshot(
                alertId = row.alertId,
                tripId = row.tripId,
                shareToken = row.shareToken,
                triggerType = runCatching { SafetyTriggerType.valueOf(row.triggerType) }
                    .getOrDefault(SafetyTriggerType.SOS),
                alertStatus = runCatching { SafetyAlertStatus.valueOf(row.alertStatus) }
                    .getOrDefault(SafetyAlertStatus.OPEN),
                routeStatus = row.routeStatus,
                satgasStatus = row.satgasStatus,
                satgasTicketId = row.satgasTicketId,
                liveLocation = LatLng(row.liveLat, row.liveLng),
                deviationKm = row.deviationKm,
                encryptedAudioHash = row.encryptedAudioHash,
                audioRetentionUntilIso = row.audioRetentionUntil,
                createdAtIso = row.createdAt,
                driverName = row.driverName,
                vehiclePlate = row.vehiclePlate,
                vehicleModel = row.vehicleModel,
                originLabel = row.originLabel,
                destinationLabel = row.destinationLabel,
                sourceLabel = "Supabase Live Guardian RPC",
            )
        }.getOrNull()
    }

    suspend fun broadcastGuardianTelemetry(shareToken: String, payload: GuardianBroadcastPayload) {
        val sb = client ?: return
        runCatching {
            val ch = sb.realtime.channel("guardian:$shareToken")
            ch.subscribe(blockUntilSubscribed = true)
            ch.broadcast(event = "telemetry", message = payload)
            sb.realtime.removeChannel(ch)
        }
    }

    suspend fun observeGuardianBroadcast(shareToken: String): Flow<GuardianBroadcastPayload> {
        val sb = client ?: return emptyFlow()
        return runCatching {
            val ch = sb.realtime.channel("guardian:$shareToken")
            val flow = ch.broadcastFlow<GuardianBroadcastPayload>(event = "telemetry")
            ch.subscribe()
            flow.map { it }
        }.getOrDefault(emptyFlow())
    }

    suspend fun redeemEcoPointsAtomic(
        rewardId: String,
        rewardTitle: String,
        pointsRequired: Int,
        expectedVersion: Int,
        idempotencyKey: String,
    ): RemoteRedeemResult? {
        val sb = client ?: return null
        if (sb.auth.currentUserOrNull() == null) return null
        return runCatching {
            val rows = sb.postgrest.rpc(
                function = "redeem_eco_points",
                parameters = buildJsonObject {
                    put("p_reward_id", rewardId)
                    put("p_reward_title", rewardTitle)
                    put("p_points_required", pointsRequired)
                    put("p_expected_version", expectedVersion)
                    put("p_idempotency_key", idempotencyKey)
                },
            ).decodeList<RedeemEcoRpcRow>()
            val row = rows.firstOrNull() ?: return null
            RemoteRedeemResult(
                voucherCode = row.voucherCode,
                remainingPoints = row.remainingPoints,
                newVersion = row.newVersion,
                deduplicated = row.deduplicated,
            )
        }.getOrNull()
    }

    private fun unconfiguredError(): RemoteActionResult {
        return RemoteActionResult(
            ok = false,
            error = "Konfigurasi SUPABASE_URL dan SUPABASE_PUBLISHABLE_KEY belum diisi di local.properties. Gunakan Mode Sandbox Lokal untuk mencoba aplikasi.",
        )
    }
}

internal fun sanitizeSupabaseAuthError(rawMessage: String?, fallback: String): String {
    val raw = rawMessage?.trim().orEmpty()
    if (raw.isEmpty()) return fallback

    val lower = raw.lowercase()
    return when {
        "invalid_credentials" in lower || "invalid login credentials" in lower ->
            "Email atau kata sandi salah, atau akun belum terdaftar. Coba cek kembali atau gunakan tab Daftar."
        "email_not_confirmed" in lower || "email not confirmed" in lower ->
            "Email belum dikonfirmasi. Buka tautan konfirmasi di kotak masuk email kamu terlebih dahulu."
        "user_already_exists" in lower || "already registered" in lower ->
            "Email ini sudah terdaftar. Silakan masuk lewat tab Masuk atau OTP Email."
        "weak_password" in lower || "password should be at least" in lower ->
            "Kata sandi terlalu lemah. Gunakan minimal 6 karakter."
        "otp_expired" in lower || "token has expired" in lower || "invalid otp" in lower ->
            "Kode OTP salah atau sudah kedaluwarsa. Minta kode OTP baru."
        "over_email_send_rate_limit" in lower || "rate limit" in lower ->
            "Terlalu banyak permintaan. Tunggu sebentar lalu coba lagi."
        "unable to resolve host" in lower || "timeout" in lower || "failed to connect" in lower ->
            "Koneksi internet bermasalah. Periksa jaringan atau gunakan Mode Sinyal Lemah."
        else -> {
            // Strip Supabase-KT HTTP debug dump (URL/Headers/Http Method) so tokens never leak to UI
            val cleanFirstLine = raw
                .substringBefore("\nURL:")
                .substringBefore("URL:")
                .substringBefore("Headers:")
                .lineSequence()
                .firstOrNull { it.isNotBlank() }
                ?.trim()
                .orEmpty()
            cleanFirstLine.ifEmpty { fallback }
        }
    }
}
