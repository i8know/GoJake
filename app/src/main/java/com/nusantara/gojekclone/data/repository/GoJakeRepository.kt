package com.nusantara.gojekclone.data.repository

import com.nusantara.gojekclone.data.device.CabinAudioRecorder
import com.nusantara.gojekclone.data.device.LocationTracker
import com.nusantara.gojekclone.data.device.NetworkMonitor
import com.nusantara.gojekclone.data.local.EmergencyContactDao
import com.nusantara.gojekclone.data.local.EmergencyContactEntity
import com.nusantara.gojekclone.data.local.LocalTripDao
import com.nusantara.gojekclone.data.local.LocalTripEntity
import com.nusantara.gojekclone.data.local.OfflineOrderDao
import com.nusantara.gojekclone.data.local.OfflineOrderEntity
import com.nusantara.gojekclone.data.local.SafetyAlertDao
import com.nusantara.gojekclone.data.local.SafetyAlertEntity
import com.nusantara.gojekclone.data.remote.GuardianBroadcastPayload
import com.nusantara.gojekclone.data.remote.RemoteActionResult
import com.nusantara.gojekclone.data.remote.RemoteSyncGateway
import com.nusantara.gojekclone.data.remote.SupabaseGateway
import com.nusantara.gojekclone.data.security.AudioEncryptor
import com.nusantara.gojekclone.domain.model.AuthSessionState
import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.EmergencyContact
import com.nusantara.gojekclone.domain.model.FallbackChannel
import com.nusantara.gojekclone.domain.model.GuardianSnapshot
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.NetworkQuality
import com.nusantara.gojekclone.domain.model.OfflineOrderItem
import com.nusantara.gojekclone.domain.model.SafetyAlertRecord
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.model.SafetyTriggerType
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.model.SyncState
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.rules.OfflineEnqueueResult
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.domain.rules.ValidationResult
import java.time.Instant
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class OfflineSyncSummary(
    val syncedCount: Int,
    val requiresLogin: Boolean = false,
    val message: String,
)

class OfflineSyncCoordinator(
    private val offlineOrderDao: OfflineOrderDao,
    private val remoteSyncGateway: RemoteSyncGateway,
) {
    suspend fun syncPendingOrders(authenticatedUserId: String?, isSandboxMode: Boolean): OfflineSyncSummary {
        val pending = offlineOrderDao.getAll().filter { it.syncState == SyncState.PEND.name }
        if (pending.isEmpty()) {
            return OfflineSyncSummary(syncedCount = 0, message = "Semua pesanan offline sudah tersinkronisasi.")
        }

        if (remoteSyncGateway.isConfigured) {
            if (authenticatedUserId == null) {
                return OfflineSyncSummary(
                    syncedCount = 0,
                    requiresLogin = true,
                    message = "Masuk ke akun terlebih dahulu untuk menyinkronkan ${pending.size} antrean offline ke Supabase.",
                )
            }
            offlineOrderDao.attributeAnonymousOrders(authenticatedUserId)
            var synced = 0
            for (entity in pending) {
                val attributed = entity.copy(userId = authenticatedUserId).toDomain()
                val ok = remoteSyncGateway.syncOfflineOrder(authenticatedUserId, attributed)
                if (ok) {
                    offlineOrderDao.updateSyncState(entity.queueId, SyncState.SYNCED.name, authenticatedUserId)
                    synced++
                }
            }
            return OfflineSyncSummary(
                syncedCount = synced,
                message = "$synced dari ${pending.size} pesanan offline berhasil disinkronkan ke Supabase.",
            )
        }

        val targetUserId = authenticatedUserId ?: if (isSandboxMode) SANDBOX_USER_ID else null
        if (targetUserId != null) {
            offlineOrderDao.attributeAnonymousOrders(targetUserId)
        }
        pending.forEach { entity ->
            offlineOrderDao.updateSyncState(entity.queueId, SyncState.SYNCED.name, targetUserId)
        }
        return OfflineSyncSummary(
            syncedCount = pending.size,
            message = "${pending.size} pesanan offline disinkronkan secara lokal (Mode Sandbox Lokal).",
        )
    }

    companion object {
        const val SANDBOX_USER_ID = "sandbox-local-user"
    }
}

class GoJakeRepository(
    private val offlineOrderDao: OfflineOrderDao,
    private val emergencyContactDao: EmergencyContactDao,
    private val localTripDao: LocalTripDao,
    private val safetyAlertDao: SafetyAlertDao,
    private val supabaseGateway: SupabaseGateway,
    private val audioEncryptor: AudioEncryptor,
    private val cabinAudioRecorder: CabinAudioRecorder,
    private val networkMonitor: NetworkMonitor,
    val locationTracker: LocationTracker,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncCoordinator = OfflineSyncCoordinator(offlineOrderDao, supabaseGateway)

    private val _authState = MutableStateFlow(
        AuthSessionState(
            isLoading = false,
            isSupabaseConfigured = supabaseGateway.isConfigured,
            isSandboxMode = false,
            userId = supabaseGateway.currentUserOrNull()?.userId,
            email = supabaseGateway.currentUserOrNull()?.email,
            fullName = supabaseGateway.currentUserOrNull()?.fullName,
        ),
    )
    val authState: StateFlow<AuthSessionState> = _authState.asStateFlow()

    private val _manualNetworkOverride = MutableStateFlow<SignalSnapshot?>(null)

    val signalState: StateFlow<SignalSnapshot> = combine(
        networkMonitor.observeSignal(),
        _manualNetworkOverride,
    ) { realSignal, override ->
        override ?: realSignal
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = SignalSnapshot(
            isConnected = true,
            quality = NetworkQuality.FAST_4G,
            latencyMs = 42,
            recommendLiteMode = false,
        ),
    )

    val offlineOrders: StateFlow<List<OfflineOrderItem>> = offlineOrderDao.observeAll()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val emergencyContacts: StateFlow<List<EmergencyContact>> = emergencyContactDao.observeAll()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val activeTrip: StateFlow<TripRecord?> = localTripDao.observeActiveTrip()
        .map { it?.toDomain() }
        .stateIn(scope, SharingStarted.Eagerly, null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeAlert: StateFlow<SafetyAlertRecord?> = activeTrip
        .flatMapLatest { trip ->
            if (trip == null) flowOf(null) else safetyAlertDao.observeLatestForTrip(trip.tripId).map { it?.toDomain() }
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    init {
        scope.launch {
            seedInitialContactsIfEmpty()
        }
    }

    fun setSimulatedNetwork(quality: NetworkQuality?) {
        _manualNetworkOverride.value = when (quality) {
            null -> null
            NetworkQuality.FAST_4G -> SignalSnapshot(true, NetworkQuality.FAST_4G, 42, false)
            NetworkQuality.SLOW_2G -> SignalSnapshot(true, NetworkQuality.SLOW_2G, 1850, true)
            NetworkQuality.OFFLINE -> SignalSnapshot(false, NetworkQuality.OFFLINE, 9999, true)
        }
    }

    suspend fun signInWithPassword(email: String, password: String): RemoteActionResult {
        val result = supabaseGateway.signInWithPassword(email, password)
        if (result.ok) refreshAuthState()
        return result
    }

    suspend fun signUpWithEmail(email: String, password: String, fullName: String): RemoteActionResult {
        val result = supabaseGateway.signUpWithEmail(email, password, fullName)
        if (result.ok) refreshAuthState()
        return result
    }

    suspend fun sendEmailOtp(email: String): RemoteActionResult {
        return supabaseGateway.sendEmailOtp(email)
    }

    suspend fun verifyEmailOtp(email: String, code: String): RemoteActionResult {
        val result = supabaseGateway.verifyEmailOtp(email, code)
        if (result.ok) refreshAuthState()
        return result
    }

    fun enterSandboxMode() {
        _authState.value = AuthSessionState(
            isLoading = false,
            isSupabaseConfigured = supabaseGateway.isConfigured,
            isSandboxMode = true,
            userId = OfflineSyncCoordinator.SANDBOX_USER_ID,
            email = "sandbox@gojake.local",
            fullName = "Pengguna Sandbox",
        )
    }

    suspend fun signOut() {
        supabaseGateway.signOut()
        _authState.value = AuthSessionState(
            isLoading = false,
            isSupabaseConfigured = supabaseGateway.isConfigured,
            isSandboxMode = false,
            userId = null,
            email = null,
            fullName = null,
        )
    }

    private fun refreshAuthState() {
        val remote = supabaseGateway.currentUserOrNull()
        _authState.value = AuthSessionState(
            isLoading = false,
            isSupabaseConfigured = supabaseGateway.isConfigured,
            isSandboxMode = false,
            userId = remote?.userId,
            email = remote?.email,
            fullName = remote?.fullName,
        )
    }

    suspend fun createTrip(
        origin: String,
        destination: String,
        serviceType: ServiceType,
        distanceKm: Double = 7.4,
    ): TripRecord {
        val driver = selectDefaultDriver(serviceType)
        val fare = SafetyAndOfflineRules.estimateFare(serviceType, distanceKm)
        val tripId = UUID.randomUUID().toString()
        val token = "guardian-${tripId.take(12)}"
        val startCoord = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR.first()
        val trip = TripRecord(
            tripId = tripId,
            userId = _authState.value.userId,
            driver = driver,
            serviceType = serviceType,
            originLabel = origin.trim(),
            destinationLabel = destination.trim(),
            distanceKm = distanceKm,
            finalFare = fare,
            status = "ON_TRIP",
            currentLocation = startCoord,
            speedKmh = 34,
            etaMinutes = if (serviceType == ServiceType.GORIDE) 12 else 16,
            remainingKm = distanceKm,
            deviationKm = 0.0,
            shareToken = token,
        )
        localTripDao.upsert(trip.toEntity())
        return trip
    }

    suspend fun updateTripTelemetry(
        coords: LatLng,
        speedKmh: Int,
        deviationKm: Double,
    ) {
        val current = activeTrip.value ?: return
        val updated = current.copy(
            currentLocation = coords,
            speedKmh = speedKmh,
            deviationKm = deviationKm,
        )
        localTripDao.upsert(updated.toEntity())

        val alert = activeAlert.value
        if (alert != null && alert.status == SafetyAlertStatus.OPEN) {
            safetyAlertDao.updateLocation(alert.alertId, coords.lat, coords.lng, deviationKm)
            supabaseGateway.broadcastGuardianTelemetry(
                shareToken = alert.shareToken,
                payload = GuardianBroadcastPayload(
                    lat = coords.lat,
                    lng = coords.lng,
                    deviationKm = deviationKm,
                    status = alert.status.name,
                    satgasTicketId = alert.satgasTicketId,
                ),
            )
        }
    }

    suspend fun completeActiveTrip() {
        val current = activeTrip.value ?: return
        localTripDao.updateStatus(current.tripId, "COMPLETED")
    }

    suspend fun triggerGoSafeSos(
        triggerType: SafetyTriggerType,
        captureAudio: Boolean,
        shouldStopEarly: () -> Boolean,
        onAudioCountdown: (Int) -> Unit,
    ): SafetyAlertRecord? {
        val trip = activeTrip.value ?: return null
        val alertId = UUID.randomUUID().toString()
        val satgasTicket = "SATGAS-${(100000..999999).random()}"

        val capturedAudio = if (captureAudio) {
            cabinAudioRecorder.recordBoundedClip(
                maxDurationSeconds = 10,
                shouldStopEarly = shouldStopEarly,
                onSecondElapsed = onAudioCountdown,
            )
        } else {
            null
        }

        val plainBytes = capturedAudio ?: """{"tripId":"${trip.tripId}","trigger":"${triggerType.name}","lat":${trip.currentLocation.lat},"lng":${trip.currentLocation.lng}}"""
            .toByteArray(Charsets.UTF_8)

        val encrypted = audioEncryptor.encrypt(plainBytes)
        val remoteUserId = supabaseGateway.currentUserOrNull()?.userId
        val uploadedPath = if (remoteUserId != null) {
            supabaseGateway.uploadEncryptedAudio(remoteUserId, alertId, encrypted.encryptedBytes)
        } else {
            null
        }

        val alert = SafetyAlertRecord(
            alertId = alertId,
            tripId = trip.tripId,
            triggerType = triggerType,
            shareToken = trip.shareToken,
            liveShareUrl = "gojekclone://guardian/${trip.shareToken}",
            encryptedAudioHash = encrypted.cipherHashSha256,
            audioStoragePath = uploadedPath,
            audioRetentionUntilIso = encrypted.retentionUntilIso,
            status = SafetyAlertStatus.OPEN,
            satgasTicketId = satgasTicket,
            currentLocation = trip.currentLocation,
            deviationKm = trip.deviationKm,
            createdAtIso = Instant.now().toString(),
        )
        safetyAlertDao.upsert(alert.toEntity())

        if (remoteUserId != null) {
            supabaseGateway.persistSafetyAlert(remoteUserId, alert)
            supabaseGateway.broadcastGuardianTelemetry(
                shareToken = alert.shareToken,
                payload = GuardianBroadcastPayload(
                    lat = alert.currentLocation.lat,
                    lng = alert.currentLocation.lng,
                    deviationKm = alert.deviationKm,
                    status = alert.status.name,
                    satgasTicketId = alert.satgasTicketId,
                ),
            )
        }
        return alert
    }

    suspend fun resolveActiveAlert() {
        val alert = activeAlert.value ?: return
        safetyAlertDao.updateStatus(alert.alertId, SafetyAlertStatus.RESOLVED.name)
        supabaseGateway.broadcastGuardianTelemetry(
            shareToken = alert.shareToken,
            payload = GuardianBroadcastPayload(
                lat = alert.currentLocation.lat,
                lng = alert.currentLocation.lng,
                deviationKm = alert.deviationKm,
                status = SafetyAlertStatus.RESOLVED.name,
                satgasTicketId = alert.satgasTicketId,
            ),
        )
    }

    suspend fun loadGuardianSnapshot(shareToken: String): GuardianSnapshot? {
        val cleanToken = shareToken.trim()
        if (cleanToken.isEmpty()) return null

        val remote = supabaseGateway.fetchPublicGuardianSnapshot(cleanToken)
        if (remote != null) return remote

        val localAlert = safetyAlertDao.getByShareToken(cleanToken)
        val localTrip = localTripDao.getByShareToken(cleanToken)
        if (localAlert != null && localTrip != null) {
            return GuardianSnapshot(
                alertId = localAlert.alertId,
                tripId = localAlert.tripId,
                shareToken = localAlert.shareToken,
                triggerType = runCatching { SafetyTriggerType.valueOf(localAlert.triggerType) }
                    .getOrDefault(SafetyTriggerType.SOS),
                alertStatus = runCatching { SafetyAlertStatus.valueOf(localAlert.status) }
                    .getOrDefault(SafetyAlertStatus.OPEN),
                routeStatus = if (localAlert.status == SafetyAlertStatus.OPEN.name) "SOS_ACTIVE" else "NORMAL_SAFE",
                satgasStatus = if (localAlert.status == SafetyAlertStatus.OPEN.name) "DISPATCHED_PRIORITY_P0" else "STANDBY_24_7",
                satgasTicketId = localAlert.satgasTicketId,
                liveLocation = LatLng(localAlert.currentLat, localAlert.currentLng),
                deviationKm = localAlert.deviationKm,
                encryptedAudioHash = localAlert.encryptedAudioHash,
                audioRetentionUntilIso = localAlert.audioRetentionUntilIso,
                createdAtIso = localAlert.createdAtIso,
                driverName = localTrip.driverName,
                vehiclePlate = localTrip.vehiclePlate,
                vehicleModel = localTrip.vehicleModel,
                originLabel = localTrip.originLabel,
                destinationLabel = localTrip.destinationLabel,
                sourceLabel = "Room Lokal (Perangkat Ini)",
            )
        }
        return null
    }

    suspend fun observeGuardianLive(shareToken: String): Flow<GuardianBroadcastPayload> {
        return supabaseGateway.observeGuardianBroadcast(shareToken)
    }

    suspend fun enqueueOfflineOrder(
        origin: String,
        destination: String,
        serviceType: ServiceType,
        idempotencyToken: String,
    ): OfflineEnqueueResult {
        val currentQueue = offlineOrderDao.getAll().map { it.toDomain() }
        val signal = signalState.value
        val fare = SafetyAndOfflineRules.estimateFare(serviceType, distanceKm = 6.5)
        val result = SafetyAndOfflineRules.validateAndBuildOfflineOrder(
            existing = currentQueue,
            idempotencyToken = idempotencyToken,
            origin = origin,
            destination = destination,
            serviceType = serviceType,
            estimatedFare = fare,
            isOfflineOrSlow = signal.recommendLiteMode || !signal.isConnected,
            userId = _authState.value.userId,
        )
        if (result.ok && !result.deduplicated && result.item != null) {
            offlineOrderDao.insertIgnore(result.item.toEntity())
        }
        return result
    }

    suspend fun syncPendingOfflineOrders(): OfflineSyncSummary {
        val remoteUid = supabaseGateway.currentUserOrNull()?.userId
        val activeUid = remoteUid ?: _authState.value.userId
        return syncCoordinator.syncPendingOrders(
            authenticatedUserId = if (supabaseGateway.isConfigured) remoteUid else activeUid,
            isSandboxMode = _authState.value.isSandboxMode,
        )
    }

    suspend fun addEmergencyContact(
        name: String,
        phone: String,
        relation: String,
    ): ValidationResult {
        val existing = emergencyContactDao.getAll().map { it.toDomain() }
        val check = SafetyAndOfflineRules.validateEmergencyContactAdd(existing, name, phone)
        if (!check.ok) return check

        val contact = EmergencyContact(
            contactId = UUID.randomUUID().toString(),
            name = name.trim(),
            phone = phone.trim(),
            relation = relation.trim().ifEmpty { "Keluarga" },
            isVerified = true,
        )
        emergencyContactDao.upsert(contact.toEntity())
        supabaseGateway.currentUserOrNull()?.userId?.let { uid ->
            supabaseGateway.persistEmergencyContact(uid, contact)
        }
        return ValidationResult(ok = true)
    }

    suspend fun deleteEmergencyContact(contactId: String) {
        emergencyContactDao.deleteById(contactId)
    }

    private suspend fun seedInitialContactsIfEmpty() {
        if (emergencyContactDao.getAll().isEmpty()) {
            emergencyContactDao.upsert(
                EmergencyContactEntity(
                    contactId = "contact-sandbox-1",
                    name = "Ibu Ratna (Sandbox)",
                    phone = "+6281200001193",
                    relation = "Keluarga",
                    isVerified = true,
                ),
            )
        }
    }

    private fun selectDefaultDriver(serviceType: ServiceType): DriverInfo {
        return when (serviceType) {
            ServiceType.GORIDE -> DriverInfo(
                driverId = "drv-bagus-001",
                name = "Bagus Pratama",
                initials = "BP",
                rating = 4.95,
                vehicleModel = "Honda Vario 160 Hitam",
                vehiclePlate = "B 4108 EVR",
                serviceTier = "GoRide",
            )
            ServiceType.GOCAR -> DriverInfo(
                driverId = "drv-bambang-001",
                name = "Bambang Prasetyo",
                initials = "BP",
                rating = 5.0,
                vehicleModel = "Toyota Avanza Putih",
                vehiclePlate = "B 1294 KRO",
                serviceTier = "GoCar",
            )
        }
    }
}

internal fun OfflineOrderEntity.toDomain(): OfflineOrderItem = OfflineOrderItem(
    queueId = queueId,
    userId = userId,
    idempotencyToken = idempotencyToken,
    compressedPayload = compressedPayload,
    payloadBytes = payloadBytes,
    fallbackChannel = runCatching { FallbackChannel.valueOf(fallbackChannel) }.getOrDefault(FallbackChannel.SMS),
    syncState = runCatching { SyncState.valueOf(syncState) }.getOrDefault(SyncState.PEND),
    orderId = orderId,
    serviceType = runCatching { ServiceType.valueOf(serviceType) }.getOrDefault(ServiceType.GORIDE),
    origin = origin,
    destination = destination,
    estimatedFare = estimatedFare,
    smsSummary = smsSummary,
    createdAtIso = createdAtIso,
)

internal fun OfflineOrderItem.toEntity(): OfflineOrderEntity = OfflineOrderEntity(
    queueId = queueId,
    userId = userId,
    idempotencyToken = idempotencyToken,
    compressedPayload = compressedPayload,
    payloadBytes = payloadBytes,
    fallbackChannel = fallbackChannel.name,
    syncState = syncState.name,
    orderId = orderId,
    serviceType = serviceType.name,
    origin = origin,
    destination = destination,
    estimatedFare = estimatedFare,
    smsSummary = smsSummary,
    createdAtIso = createdAtIso,
)

private fun EmergencyContactEntity.toDomain(): EmergencyContact = EmergencyContact(
    contactId = contactId,
    name = name,
    phone = phone,
    relation = relation,
    isVerified = isVerified,
)

private fun EmergencyContact.toEntity(): EmergencyContactEntity = EmergencyContactEntity(
    contactId = contactId,
    name = name,
    phone = phone,
    relation = relation,
    isVerified = isVerified,
)

private fun LocalTripEntity.toDomain(): TripRecord = TripRecord(
    tripId = tripId,
    userId = userId,
    driver = DriverInfo(
        driverId = driverId,
        name = driverName,
        initials = driverInitials,
        rating = driverRating,
        vehicleModel = vehicleModel,
        vehiclePlate = vehiclePlate,
        serviceTier = serviceTier,
    ),
    serviceType = runCatching { ServiceType.valueOf(serviceType) }.getOrDefault(ServiceType.GORIDE),
    originLabel = originLabel,
    destinationLabel = destinationLabel,
    distanceKm = distanceKm,
    finalFare = finalFare,
    status = status,
    currentLocation = LatLng(currentLat, currentLng),
    speedKmh = speedKmh,
    etaMinutes = etaMinutes,
    remainingKm = remainingKm,
    deviationKm = deviationKm,
    shareToken = shareToken,
)

private fun TripRecord.toEntity(): LocalTripEntity = LocalTripEntity(
    tripId = tripId,
    userId = userId,
    driverId = driver.driverId,
    driverName = driver.name,
    driverInitials = driver.initials,
    driverRating = driver.rating,
    vehicleModel = driver.vehicleModel,
    vehiclePlate = driver.vehiclePlate,
    serviceTier = driver.serviceTier,
    serviceType = serviceType.name,
    originLabel = originLabel,
    destinationLabel = destinationLabel,
    distanceKm = distanceKm,
    finalFare = finalFare,
    status = status,
    currentLat = currentLocation.lat,
    currentLng = currentLocation.lng,
    speedKmh = speedKmh,
    etaMinutes = etaMinutes,
    remainingKm = remainingKm,
    deviationKm = deviationKm,
    shareToken = shareToken,
    createdAtEpochMs = System.currentTimeMillis(),
)

private fun SafetyAlertEntity.toDomain(): SafetyAlertRecord = SafetyAlertRecord(
    alertId = alertId,
    tripId = tripId,
    triggerType = runCatching { SafetyTriggerType.valueOf(triggerType) }.getOrDefault(SafetyTriggerType.SOS),
    shareToken = shareToken,
    liveShareUrl = liveShareUrl,
    encryptedAudioHash = encryptedAudioHash,
    audioStoragePath = audioStoragePath,
    audioRetentionUntilIso = audioRetentionUntilIso,
    status = runCatching { SafetyAlertStatus.valueOf(status) }.getOrDefault(SafetyAlertStatus.OPEN),
    satgasTicketId = satgasTicketId,
    currentLocation = LatLng(currentLat, currentLng),
    deviationKm = deviationKm,
    createdAtIso = createdAtIso,
)

private fun SafetyAlertRecord.toEntity(): SafetyAlertEntity = SafetyAlertEntity(
    alertId = alertId,
    tripId = tripId,
    triggerType = triggerType.name,
    shareToken = shareToken,
    liveShareUrl = liveShareUrl,
    encryptedAudioHash = encryptedAudioHash,
    audioStoragePath = audioStoragePath,
    audioRetentionUntilIso = audioRetentionUntilIso,
    status = status.name,
    satgasTicketId = satgasTicketId,
    currentLat = currentLocation.lat,
    currentLng = currentLocation.lng,
    deviationKm = deviationKm,
    createdAtIso = createdAtIso,
)
