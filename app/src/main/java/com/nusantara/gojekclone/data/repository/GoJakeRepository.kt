package com.nusantara.gojekclone.data.repository

import android.content.SharedPreferences
import com.nusantara.gojekclone.data.device.CabinAudioRecorder
import com.nusantara.gojekclone.data.device.LocationTracker
import com.nusantara.gojekclone.data.device.NetworkMonitor
import com.nusantara.gojekclone.data.local.CarpoolBookingDao
import com.nusantara.gojekclone.data.local.CarpoolBookingEntity
import com.nusantara.gojekclone.data.local.CommuteDao
import com.nusantara.gojekclone.data.local.CommuteSubscriptionEntity
import com.nusantara.gojekclone.data.local.CommuteWaypointEntity
import com.nusantara.gojekclone.data.local.EcoDao
import com.nusantara.gojekclone.data.local.EcoRedemptionEntity
import com.nusantara.gojekclone.data.local.EcoTripRecordEntity
import com.nusantara.gojekclone.data.local.EcoWalletEntity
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
import com.nusantara.gojekclone.domain.model.AppNotificationItem
import com.nusantara.gojekclone.domain.model.AppThemeMode
import com.nusantara.gojekclone.domain.model.AuthSessionState
import com.nusantara.gojekclone.domain.model.CarpoolBookingRecord
import com.nusantara.gojekclone.domain.model.CarpoolCoRider
import com.nusantara.gojekclone.domain.model.CommuteSubStatus
import com.nusantara.gojekclone.domain.model.CommuteSubscriptionRecord
import com.nusantara.gojekclone.domain.model.CommuteWaypoint
import com.nusantara.gojekclone.domain.model.DriverChatMessage
import com.nusantara.gojekclone.domain.model.DriverInfo
import com.nusantara.gojekclone.domain.model.DriverStatsSummary
import com.nusantara.gojekclone.domain.model.EcoPointWallet
import com.nusantara.gojekclone.domain.model.EcoRedemptionRecord
import com.nusantara.gojekclone.domain.model.EcoRewardCatalogItem
import com.nusantara.gojekclone.domain.model.EcoTripRecord
import com.nusantara.gojekclone.domain.model.EmergencyContact
import com.nusantara.gojekclone.domain.model.FallbackChannel
import com.nusantara.gojekclone.domain.model.GoPayWalletState
import com.nusantara.gojekclone.domain.model.GuardianSnapshot
import com.nusantara.gojekclone.domain.model.LatLng
import com.nusantara.gojekclone.domain.model.NetworkQuality
import com.nusantara.gojekclone.domain.model.NotificationCategory
import com.nusantara.gojekclone.domain.model.OfflineOrderItem
import com.nusantara.gojekclone.domain.model.PaymentMethod
import com.nusantara.gojekclone.domain.model.QrisMerchant
import com.nusantara.gojekclone.domain.model.SafetyAlertRecord
import com.nusantara.gojekclone.domain.model.SafetyAlertStatus
import com.nusantara.gojekclone.domain.model.SafetyTriggerType
import com.nusantara.gojekclone.domain.model.SavedPlacesState
import com.nusantara.gojekclone.domain.model.ServiceType
import com.nusantara.gojekclone.domain.model.SignalSnapshot
import com.nusantara.gojekclone.domain.model.SupportTicket
import com.nusantara.gojekclone.domain.model.SyncState
import com.nusantara.gojekclone.domain.model.TripRecord
import com.nusantara.gojekclone.domain.model.TripSafetyExtras
import com.nusantara.gojekclone.domain.model.UserProfilePrefs
import com.nusantara.gojekclone.domain.model.VehiclePower
import com.nusantara.gojekclone.domain.model.WalletTransaction
import com.nusantara.gojekclone.domain.model.WalletTxType
import com.nusantara.gojekclone.domain.rules.CommuteDispatchResult
import com.nusantara.gojekclone.domain.rules.DriverChatRules
import com.nusantara.gojekclone.domain.rules.GoPayWalletRules
import com.nusantara.gojekclone.domain.rules.HelpAndQrisRules
import com.nusantara.gojekclone.domain.rules.JakartaPlace
import com.nusantara.gojekclone.domain.rules.JakartaPlaces
import com.nusantara.gojekclone.domain.rules.MobilityFeatureRules
import com.nusantara.gojekclone.domain.rules.NotificationRules
import com.nusantara.gojekclone.domain.rules.OfflineEnqueueResult
import com.nusantara.gojekclone.domain.rules.SafetyAndOfflineRules
import com.nusantara.gojekclone.domain.rules.SafetyPinAndTipRules
import com.nusantara.gojekclone.domain.rules.TripControlAndMissionRules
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

data class EcoRedeemOutcome(
    val ok: Boolean,
    val voucherCode: String? = null,
    val message: String,
)

data class CompletedTripSummary(
    val trip: TripRecord,
    val co2SavedGram: Int,
    val pointsEarned: Int,
    val alreadyCredited: Boolean,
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
    private val carpoolBookingDao: CarpoolBookingDao,
    private val commuteDao: CommuteDao,
    private val ecoDao: EcoDao,
    private val supabaseGateway: SupabaseGateway,
    private val audioEncryptor: AudioEncryptor,
    private val cabinAudioRecorder: CabinAudioRecorder,
    private val networkMonitor: NetworkMonitor,
    val locationTracker: LocationTracker,
    private val userPrefs: SharedPreferences? = null,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncCoordinator = OfflineSyncCoordinator(offlineOrderDao, supabaseGateway)

    val driverCatalog: List<DriverInfo> = listOf(
        DriverInfo(
            driverId = "11111111-1111-4111-8111-111111111101",
            name = "Bambang Prasetyo",
            initials = "BP",
            rating = 5.0,
            vehicleModel = "Toyota Avanza Putih",
            vehiclePlate = "B 1294 KRO",
            serviceTier = "GoCar",
            vehicleType = "ICE",
            distanceKm = 1.4,
        ),
        DriverInfo(
            driverId = "11111111-1111-4111-8111-111111111102",
            name = "Dewi Kartika",
            initials = "DK",
            rating = 5.0,
            vehicleModel = "Hyundai Ioniq 5 EV",
            vehiclePlate = "B 2025 EVG",
            serviceTier = "GoCar EV",
            vehicleType = "EV",
            distanceKm = 1.8,
        ),
        DriverInfo(
            driverId = "11111111-1111-4111-8111-111111111103",
            name = "Bagus Pratama",
            initials = "BG",
            rating = 4.95,
            vehicleModel = "Electrum H5 Hijau EV",
            vehiclePlate = "B 4108 EVR",
            serviceTier = "GoRide EV",
            vehicleType = "EV",
            distanceKm = 0.9,
        ),
        DriverInfo(
            driverId = "11111111-1111-4111-8111-111111111104",
            name = "Hendra Gunawan",
            initials = "HG",
            rating = 4.92,
            vehicleModel = "Honda Mobilio Abu",
            vehiclePlate = "B 2041 TZA",
            serviceTier = "GoCar",
            vehicleType = "ICE",
            distanceKm = 2.3,
        ),
    )

    val ecoRewardsCatalog: List<EcoRewardCatalogItem> = listOf(
        EcoRewardCatalogItem(
            rewardId = "rwd-ev-voucher",
            title = "Voucher Diskon 50% GoCar & GoRide EV",
            partner = "GoJake EV Eco-Fleet",
            pointsRequired = 300,
            description = "Potongan hingga Rp 15.000 untuk 3 perjalanan armada listrik.",
        ),
        EcoRewardCatalogItem(
            rewardId = "rwd-coffee-tumbler",
            title = "Voucher Kopi Keliling Ramah Lingkungan",
            partner = "Kopi Keliling Nusantara",
            pointsRequired = 400,
            description = "Gratis Cold Brew dengan membawa tumbler pribadi.",
        ),
        EcoRewardCatalogItem(
            rewardId = "rwd-mangrove-adopt",
            title = "Donasi 1 Bibit Pohon Mangrove",
            partner = "Yayasan LindungiHutan",
            pointsRequired = 500,
            description = "Adopsi 1 bibit mangrove Muara Gembong dengan koordinat tanam.",
        ),
        EcoRewardCatalogItem(
            rewardId = "rwd-zerowaste-mart",
            title = "Diskon 30% Belanja Eco-Refill Organik",
            partner = "ZeroWaste Mart ID",
            pointsRequired = 600,
            description = "Belanja kebutuhan harian tanpa kemasan plastik sekali pakai.",
        ),
    )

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
    private val _lastCompletedSummary = MutableStateFlow<CompletedTripSummary?>(null)
    val lastCompletedSummary: StateFlow<CompletedTripSummary?> = _lastCompletedSummary.asStateFlow()

    private val _chatByTrip = MutableStateFlow<Map<String, List<DriverChatMessage>>>(emptyMap())
    val chatByTrip: StateFlow<Map<String, List<DriverChatMessage>>> = _chatByTrip.asStateFlow()

    private val _driverTypingTripId = MutableStateFlow<String?>(null)
    val driverTypingTripId: StateFlow<String?> = _driverTypingTripId.asStateFlow()

    private val _notifications = MutableStateFlow(NotificationRules.initialInbox())
    val notifications: StateFlow<List<AppNotificationItem>> = _notifications.asStateFlow()

    private val _savedPlaces = MutableStateFlow(
        SavedPlacesState(
            homeLabel = userPrefs?.getString("saved_home_label", null)?.takeIf { it.isNotBlank() }
                ?: "Rumah (Fatmawati)",
            officeLabel = userPrefs?.getString("saved_office_label", null)?.takeIf { it.isNotBlank() }
                ?: "SCBD Tower 2, Jakarta Selatan",
        ),
    )
    val savedPlaces: StateFlow<SavedPlacesState> = _savedPlaces.asStateFlow()

    private val _goPayWallet = MutableStateFlow(
        GoPayWalletState(
            balance = userPrefs?.getInt("gopay_balance", GoPayWalletRules.DEFAULT_INITIAL_BALANCE)
                ?: GoPayWalletRules.DEFAULT_INITIAL_BALANCE,
            transactions = GoPayWalletRules.initialTransactions(),
        ),
    )
    val goPayWallet: StateFlow<GoPayWalletState> = _goPayWallet.asStateFlow()

    private val _goPayPin = MutableStateFlow(
        userPrefs?.getString("gopay_pin", null)?.takeIf { it.length == GoPayWalletRules.GOPAY_PIN_LENGTH }
            ?: GoPayWalletRules.DEFAULT_GOPAY_PIN,
    )
    val goPayPin: StateFlow<String> = _goPayPin.asStateFlow()

    private val _goPayPinEnabled = MutableStateFlow(
        userPrefs?.getBoolean("gopay_pin_enabled", true) ?: true,
    )
    val goPayPinEnabled: StateFlow<Boolean> = _goPayPinEnabled.asStateFlow()

    private val _supportTickets = MutableStateFlow<List<SupportTicket>>(emptyList())
    val supportTickets: StateFlow<List<SupportTicket>> = _supportTickets.asStateFlow()

    private val _nightSafetyMode = MutableStateFlow(
        userPrefs?.getBoolean("night_safety_mode", false) ?: false,
    )
    val nightSafetyMode: StateFlow<Boolean> = _nightSafetyMode.asStateFlow()

    private val _tripExtrasById = MutableStateFlow<Map<String, TripSafetyExtras>>(emptyMap())
    val tripExtrasById: StateFlow<Map<String, TripSafetyExtras>> = _tripExtrasById.asStateFlow()

    private val _claimedEcoMissions = MutableStateFlow(
        userPrefs?.getStringSet("claimed_eco_missions", emptySet())?.toSet().orEmpty(),
    )
    val claimedEcoMissions: StateFlow<Set<String>> = _claimedEcoMissions.asStateFlow()

    private val _recentPlaceLabels = MutableStateFlow(
        userPrefs?.getString("recent_places_pipe", null)
            ?.split("|")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.take(5)
            ?: listOf("SCBD Tower 2, Jakarta Selatan", "Blok M Plaza", "Grand Indonesia"),
    )
    val recentPlaceLabels: StateFlow<List<String>> = _recentPlaceLabels.asStateFlow()

    private val _userProfilePrefs = MutableStateFlow(
        UserProfilePrefs(
            displayName = userPrefs?.getString("profile_display_name", null)?.takeIf { it.isNotBlank() }.orEmpty(),
            phoneNumber = userPrefs?.getString("profile_phone_number", null)?.takeIf { it.isNotBlank() }
                ?: "+62 812-8890-2410",
        ),
    )
    val userProfilePrefs: StateFlow<UserProfilePrefs> = _userProfilePrefs.asStateFlow()

    private val _favoriteDriverIds = MutableStateFlow(
        userPrefs?.getStringSet("favorite_driver_ids", emptySet())?.toSet().orEmpty(),
    )
    val favoriteDriverIds: StateFlow<Set<String>> = _favoriteDriverIds.asStateFlow()

    private val _themeMode = MutableStateFlow(
        runCatching {
            AppThemeMode.valueOf(userPrefs?.getString("app_theme_mode", AppThemeMode.SYSTEM.name).orEmpty())
        }.getOrDefault(AppThemeMode.SYSTEM),
    )
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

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

    val tripHistory: StateFlow<List<TripRecord>> = localTripDao.observeCompletedTrips()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeAlert: StateFlow<SafetyAlertRecord?> = activeTrip
        .flatMapLatest { trip ->
            if (trip == null) flowOf(null) else safetyAlertDao.observeLatestForTrip(trip.tripId).map { it?.toDomain() }
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    val activeCarpoolBooking: StateFlow<CarpoolBookingRecord?> = carpoolBookingDao.observeActiveBooking()
        .map { it?.toDomain() }
        .stateIn(scope, SharingStarted.Eagerly, null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val commuteSubscription: StateFlow<CommuteSubscriptionRecord?> = commuteDao.observeSubscription()
        .flatMapLatest { sub ->
            if (sub == null) {
                flowOf(null)
            } else {
                commuteDao.observeWaypoints(sub.subId).map { wps ->
                    sub.toDomain(wps.map { it.toDomain() })
                }
            }
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    val ecoWallet: StateFlow<EcoPointWallet> = ecoDao.observeWallet()
        .map { entity ->
            entity?.toDomain() ?: EcoPointWallet(
                pointBalance = 420,
                totalCo2Kg = 4.8,
                version = 1,
                updatedAtIso = Instant.now().toString(),
            )
        }
        .stateIn(
            scope,
            SharingStarted.Eagerly,
            EcoPointWallet(420, 4.8, 1, Instant.now().toString()),
        )

    val ecoTripRecords: StateFlow<List<EcoTripRecord>> = ecoDao.observeTripRecords()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    val ecoRedemptions: StateFlow<List<EcoRedemptionRecord>> = ecoDao.observeRedemptions()
        .map { rows -> rows.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    init {
        scope.launch {
            seedInitialDataIfEmpty()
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

    suspend fun sendEmailOtp(email: String): RemoteActionResult = supabaseGateway.sendEmailOtp(email)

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
        evOnly: Boolean = false,
        distanceKm: Double = 7.4,
        customFare: Int? = null,
        preferredDriver: DriverInfo? = null,
        paymentMethod: PaymentMethod = PaymentMethod.GOPAY,
        promoCode: String? = null,
        promoDiscount: Int = 0,
        pickupNote: String = "",
        scheduledLabel: String? = null,
        stopoverLabel: String? = null,
    ): TripRecord {
        val useEv = evOnly || serviceType == ServiceType.GOGREEN_EV
        val candidates = MobilityFeatureRules.filterDriversByEv(driverCatalog, useEv)
        val driver = preferredDriver ?: when {
            useEv && serviceType == ServiceType.GORIDE -> candidates.firstOrNull { it.serviceTier.contains("Ride") } ?: candidates.first()
            useEv -> candidates.firstOrNull { it.serviceTier.contains("Car") } ?: candidates.first()
            serviceType == ServiceType.GORIDE -> driverCatalog.first { it.serviceTier.contains("Ride") }
            else -> driverCatalog.first { it.serviceTier.contains("Car") }
        }
        val power = when {
            useEv || driver.vehicleType == "EV" -> VehiclePower.EV
            serviceType == ServiceType.GOBARENG -> VehiclePower.CARPOOL
            else -> VehiclePower.ICE
        }
        val fare = customFare ?: SafetyAndOfflineRules.estimateFare(serviceType, distanceKm)
        val tripId = UUID.randomUUID().toString()
        val token = "guardian-${tripId.take(12)}"
        val startCoord = JakartaPlaces.resolveOrDefault(origin, JakartaPlaces.DEFAULT_ORIGIN).coords
        val initialEta = JakartaPlaces.estimateEtaMinutes(distanceKm, serviceType)

        val trip = TripRecord(
            tripId = tripId,
            userId = _authState.value.userId,
            driver = driver,
            serviceType = serviceType,
            vehiclePower = power,
            originLabel = origin.trim(),
            destinationLabel = destination.trim(),
            distanceKm = distanceKm,
            finalFare = fare,
            paymentMethod = paymentMethod,
            promoCode = promoCode,
            promoDiscount = promoDiscount,
            status = "ON_TRIP",
            currentLocation = startCoord,
            speedKmh = if (serviceType == ServiceType.GORIDE) 34 else 28,
            etaMinutes = initialEta,
            remainingKm = distanceKm,
            deviationKm = 0.0,
            shareToken = token,
        )
        localTripDao.upsert(trip.toEntity())
        recordRecentPlace(destination.trim())
        if (!stopoverLabel.isNullOrBlank()) recordRecentPlace(stopoverLabel.trim())
        val pin = SafetyPinAndTipRules.generateFourDigitPin(tripId)
        val cleanNote = SafetyPinAndTipRules.sanitizePickupNote(pickupNote)
        _tripExtrasById.value = _tripExtrasById.value + (
            tripId to TripSafetyExtras(
                pickupNote = cleanNote,
                verificationPin = pin,
                pinVerified = false,
                tipAmountPaid = 0,
                scheduledLabel = scheduledLabel?.takeIf { it.isNotBlank() },
                stopoverLabel = stopoverLabel?.takeIf { it.isNotBlank() },
            )
        )
        if (!scheduledLabel.isNullOrBlank()) {
            pushNotification(
                category = NotificationCategory.TRIP,
                title = "Jadwal Penjemputan Terkonfirmasi",
                body = "${serviceType.label} dijadwalkan untuk $scheduledLabel menuju ${destination.trim()}.",
                actionRoute = "trip",
                actionLabel = "Lihat Jadwal",
            )
        }
        ensureDriverGreeting(trip)
        if (paymentMethod == PaymentMethod.GOPAY && fare > 0) {
            debitGoPayForTrip(
                serviceLabel = serviceType.label,
                routeSubtitle = "${origin.trim()} ke ${destination.trim()}",
                amount = fare,
            )
        }
        return trip
    }

    fun recordRecentPlace(label: String) {
        val next = JakartaPlaces.mergeRecentPlaces(_recentPlaceLabels.value, label, maxSize = 5)
        _recentPlaceLabels.value = next
        userPrefs?.edit()?.putString("recent_places_pipe", next.joinToString("|"))?.apply()
    }

    fun verifyGoPayPin(entered: String): Boolean =
        GoPayWalletRules.verifyGoPayPin(entered, _goPayPin.value)

    fun updateGoPayPin(newPin: String): ValidationResult {
        val check = GoPayWalletRules.validateGoPayPinFormat(newPin)
        if (!check.ok) return check
        userPrefs?.edit()?.putString("gopay_pin", newPin)?.apply()
        _goPayPin.value = newPin
        pushNotification(
            category = NotificationCategory.SAFETY,
            title = "PIN Keamanan GoPay Diperbarui",
            body = "PIN 6-digit baru kini aktif melindungi setiap transaksi Transfer dan QRIS.",
            actionRoute = "gopay",
            actionLabel = "Lihat Dompet",
        )
        return ValidationResult(ok = true)
    }

    fun setGoPayPinEnabled(enabled: Boolean) {
        userPrefs?.edit()?.putBoolean("gopay_pin_enabled", enabled)?.apply()
        _goPayPinEnabled.value = enabled
    }

    fun transferGoPay(
        recipientName: String,
        recipientPhone: String,
        amount: Int,
        note: String,
    ): ValidationResult {
        val cleanRecipient = recipientName.trim().ifEmpty { recipientPhone.trim() }
        val current = _goPayWallet.value
        val check = GoPayWalletRules.validateTransfer(current.balance, cleanRecipient, amount)
        if (!check.ok) return check

        val nextBalance = (current.balance - amount).coerceAtLeast(0)
        userPrefs?.edit()?.putInt("gopay_balance", nextBalance)?.apply()
        val subtitle = buildString {
            append(recipientPhone.trim().ifEmpty { "Transfer GoPay Instan" })
            if (note.trim().isNotEmpty()) append(" • ${note.trim()}")
        }
        val tx = WalletTransaction(
            txId = "tx-trf-${UUID.randomUUID().toString().take(8)}",
            type = WalletTxType.TRANSFER,
            title = "Transfer ke $cleanRecipient",
            subtitle = subtitle,
            amountDelta = -amount,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        _goPayWallet.value = GoPayWalletState(
            balance = nextBalance,
            transactions = listOf(tx) + current.transactions.take(30),
        )
        pushNotification(
            category = NotificationCategory.PROMO,
            title = "Transfer GoPay Berhasil",
            body = "Terkirim Rp ${java.text.NumberFormat.getNumberInstance(java.util.Locale("in", "ID")).format(amount)} ke $cleanRecipient.",
            actionRoute = "gopay",
            actionLabel = "Lihat Mutasi",
        )
        return ValidationResult(ok = true)
    }

    fun setNightSafetyMode(enabled: Boolean) {
        userPrefs?.edit()?.putBoolean("night_safety_mode", enabled)?.apply()
        _nightSafetyMode.value = enabled
    }

    fun setThemeMode(mode: AppThemeMode) {
        userPrefs?.edit()?.putString("app_theme_mode", mode.name)?.apply()
        _themeMode.value = mode
    }

    fun toggleFavoriteDriver(driverId: String): Boolean {
        val current = _favoriteDriverIds.value
        val added = driverId !in current
        val next = if (added) current + driverId else current - driverId
        _favoriteDriverIds.value = next
        userPrefs?.edit()?.putStringSet("favorite_driver_ids", next)?.apply()
        return added
    }

    fun confirmTripPinVerified(tripId: String) {
        val current = _tripExtrasById.value[tripId] ?: TripSafetyExtras(
            verificationPin = SafetyPinAndTipRules.generateFourDigitPin(tripId),
        )
        _tripExtrasById.value = _tripExtrasById.value + (tripId to current.copy(pinVerified = true))
    }

    fun sendDriverTip(trip: TripRecord, tipAmount: Int): ValidationResult {
        val currentExtras = _tripExtrasById.value[trip.tripId] ?: TripSafetyExtras(
            verificationPin = SafetyPinAndTipRules.generateFourDigitPin(trip.tripId),
        )
        val wallet = _goPayWallet.value
        val check = SafetyPinAndTipRules.validateDriverTip(
            balance = wallet.balance,
            tipAmount = tipAmount,
            alreadyTipped = currentExtras.tipAmountPaid > 0,
        )
        if (!check.ok) return check

        val nextBalance = (wallet.balance - tipAmount).coerceAtLeast(0)
        userPrefs?.edit()?.putInt("gopay_balance", nextBalance)?.apply()
        val tx = WalletTransaction(
            txId = "tx-tip-${UUID.randomUUID().toString().take(8)}",
            type = WalletTxType.DRIVER_TIP,
            title = "Tip Mitra • ${trip.driver.name}",
            subtitle = "${trip.serviceType.label} • ${trip.driver.vehiclePlate}",
            amountDelta = -tipAmount,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        _goPayWallet.value = GoPayWalletState(
            balance = nextBalance,
            transactions = listOf(tx) + wallet.transactions.take(30),
        )
        _tripExtrasById.value = _tripExtrasById.value + (
            trip.tripId to currentExtras.copy(tipAmountPaid = tipAmount)
        )
        pushNotification(
            category = NotificationCategory.TRIP,
            title = "Tip untuk ${trip.driver.name} Terkirim",
            body = "Apresiasi Rp ${java.text.NumberFormat.getNumberInstance(java.util.Locale("in", "ID")).format(tipAmount)} via GoPay sudah diteruskan 100% ke mitra.",
            actionRoute = "gopay",
            actionLabel = "Lihat Mutasi",
        )
        return ValidationResult(ok = true)
    }

    suspend fun updateActiveTripDestination(newDestination: JakartaPlace): Result<TripRecord> {
        val current = activeTrip.value ?: return Result.failure(IllegalStateException("Tidak ada perjalanan aktif."))
        val originPlace = JakartaPlaces.resolveOrDefault(current.originLabel, JakartaPlaces.DEFAULT_ORIGIN)
        val quote = TripControlAndMissionRules.recalculateDestinationUpdate(
            origin = originPlace,
            newDestination = newDestination,
            serviceType = current.serviceType,
            currentFare = current.finalFare,
            existingPromoDiscount = current.promoDiscount,
        )
        if (current.paymentMethod == PaymentMethod.GOPAY && quote.fareDelta > 0) {
            val currentBal = _goPayWallet.value.balance
            if (currentBal < quote.fareDelta) {
                return Result.failure(
                    IllegalArgumentException(
                        "Saldo GoPay tidak mencukupi untuk selisih tarif +Rp ${java.text.NumberFormat.getNumberInstance(java.util.Locale("in", "ID")).format(quote.fareDelta)}.",
                    ),
                )
            }
            debitGoPayForTrip(
                serviceLabel = "Penyesuaian Rute ${current.serviceType.label}",
                routeSubtitle = "Tujuan baru: ${newDestination.name}",
                amount = quote.fareDelta,
            )
        } else if (current.paymentMethod == PaymentMethod.GOPAY && quote.fareDelta < 0) {
            creditGoPayRefund(
                title = "Penyesuaian Tarif • ${current.serviceType.label}",
                subtitle = "Tujuan baru lebih dekat: ${newDestination.name}",
                amount = -quote.fareDelta,
            )
        }

        val updated = current.copy(
            destinationLabel = newDestination.name,
            distanceKm = quote.distanceKm,
            remainingKm = quote.distanceKm,
            etaMinutes = quote.etaMinutes,
            finalFare = quote.newFinalFare,
        )
        localTripDao.upsert(updated.toEntity())
        pushNotification(
            category = NotificationCategory.TRIP,
            title = "Tujuan Perjalanan Diperbarui",
            body = "Tujuan diubah ke ${newDestination.name} (est. ${quote.etaMinutes} mnt).",
            actionRoute = "trip",
            actionLabel = "Pantau Trip",
        )
        return Result.success(updated)
    }

    suspend fun cancelActiveTrip(reason: String, tripProgress: Float): Pair<Boolean, Int> {
        val current = activeTrip.value ?: return false to 0
        localTripDao.updateStatus(current.tripId, "CANCELLED")
        activeCarpoolBooking.value?.takeIf { it.tripId == current.tripId }?.let { booking ->
            carpoolBookingDao.updateStatus(booking.bookingId, "CANCELLED")
        }
        val refund = TripControlAndMissionRules.evaluateCancellationRefund(
            paymentMethod = current.paymentMethod,
            farePaid = current.finalFare,
            tripProgress = tripProgress,
        )
        if (refund > 0) {
            creditGoPayRefund(
                title = "Pengembalian Dana • ${current.serviceType.label}",
                subtitle = reason.trim().ifEmpty { "Pembatalan perjalanan" },
                amount = refund,
            )
        }
        pushNotification(
            category = NotificationCategory.TRIP,
            title = "Perjalanan ${current.serviceType.label} Dibatalkan",
            body = if (refund > 0) {
                "Alasan: $reason. Pengembalian Rp ${java.text.NumberFormat.getNumberInstance(java.util.Locale("in", "ID")).format(refund)} telah masuk ke GoPay."
            } else {
                "Alasan: $reason. Pesanan telah dibatalkan."
            },
            actionRoute = if (refund > 0) "gopay" else "home",
            actionLabel = if (refund > 0) "Lihat GoPay" else "Ke Beranda",
        )
        return true to refund
    }

    private fun creditGoPayRefund(title: String, subtitle: String, amount: Int) {
        if (amount <= 0) return
        val current = _goPayWallet.value
        val nextBalance = current.balance + amount
        userPrefs?.edit()?.putInt("gopay_balance", nextBalance)?.apply()
        val tx = WalletTransaction(
            txId = "tx-ref-${UUID.randomUUID().toString().take(8)}",
            type = WalletTxType.REFUND,
            title = title,
            subtitle = subtitle,
            amountDelta = amount,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        _goPayWallet.value = GoPayWalletState(
            balance = nextBalance,
            transactions = listOf(tx) + current.transactions.take(30),
        )
    }

    suspend fun claimEcoMission(missionId: String, rewardPoints: Int, missionTitle: String): ValidationResult {
        if (missionId in _claimedEcoMissions.value) {
            return ValidationResult(ok = false, errorMessage = "Bonus misi ini sudah pernah diklaim.")
        }
        val nowIso = Instant.now().toString()
        val currentWallet = ecoDao.getWallet()?.toDomain()
            ?: EcoPointWallet(420, 4.8, 1, nowIso)
        ecoDao.upsertWallet(
            EcoWalletEntity(
                walletId = "wallet-primary",
                pointBalance = currentWallet.pointBalance + rewardPoints,
                totalCo2Kg = currentWallet.totalCo2Kg,
                version = currentWallet.version + 1,
                updatedAtIso = nowIso,
            ),
        )
        val nextClaimed = _claimedEcoMissions.value + missionId
        _claimedEcoMissions.value = nextClaimed
        userPrefs?.edit()?.putStringSet("claimed_eco_missions", nextClaimed)?.apply()
        pushNotification(
            category = NotificationCategory.ECO,
            title = "Bonus Misi GoGreen +$rewardPoints Poin!",
            body = "Misi \"$missionTitle\" selesai diklaim. Tukarkan poinmu di halaman GoGreen.",
            actionRoute = "gogreen",
            actionLabel = "Lihat Poin",
        )
        return ValidationResult(ok = true)
    }

    fun topUpGoPay(amount: Int, channel: String): ValidationResult {
        val check = GoPayWalletRules.validateTopUp(amount)
        if (!check.ok) return check
        val current = _goPayWallet.value
        val nextBalance = current.balance + amount
        userPrefs?.edit()?.putInt("gopay_balance", nextBalance)?.apply()
        val tx = WalletTransaction(
            txId = "tx-topup-${UUID.randomUUID().toString().take(8)}",
            type = WalletTxType.TOP_UP,
            title = "Isi Saldo GoPay",
            subtitle = "$channel • Berhasil",
            amountDelta = amount,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        _goPayWallet.value = GoPayWalletState(
            balance = nextBalance,
            transactions = listOf(tx) + current.transactions.take(30),
        )
        pushNotification(
            category = NotificationCategory.PROMO,
            title = "Isi Saldo GoPay Berhasil",
            body = "Saldo +Rp ${java.text.NumberFormat.getNumberInstance(java.util.Locale("in", "ID")).format(amount)} via $channel sudah masuk.",
            actionRoute = "gopay",
            actionLabel = "Lihat Saldo",
        )
        return ValidationResult(ok = true)
    }

    private fun debitGoPayForTrip(serviceLabel: String, routeSubtitle: String, amount: Int) {
        val current = _goPayWallet.value
        val nextBalance = (current.balance - amount).coerceAtLeast(0)
        userPrefs?.edit()?.putInt("gopay_balance", nextBalance)?.apply()
        val tx = WalletTransaction(
            txId = "tx-ride-${UUID.randomUUID().toString().take(8)}",
            type = WalletTxType.RIDE_PAYMENT,
            title = "Pembayaran $serviceLabel",
            subtitle = routeSubtitle,
            amountDelta = -amount,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        _goPayWallet.value = GoPayWalletState(
            balance = nextBalance,
            transactions = listOf(tx) + current.transactions.take(30),
        )
    }

    fun payQrisMerchant(merchant: QrisMerchant, amount: Int): ValidationResult {
        val current = _goPayWallet.value
        val check = HelpAndQrisRules.validateQrisPayment(current.balance, amount)
        if (!check.ok) return check
        val nextBalance = (current.balance - amount).coerceAtLeast(0)
        userPrefs?.edit()?.putInt("gopay_balance", nextBalance)?.apply()
        val tx = WalletTransaction(
            txId = "tx-qris-${UUID.randomUUID().toString().take(8)}",
            type = WalletTxType.QRIS_MERCHANT,
            title = "Bayar QRIS • ${merchant.name}",
            subtitle = merchant.location,
            amountDelta = -amount,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        _goPayWallet.value = GoPayWalletState(
            balance = nextBalance,
            transactions = listOf(tx) + current.transactions.take(30),
        )
        pushNotification(
            category = NotificationCategory.PROMO,
            title = "Pembayaran QRIS Berhasil",
            body = "Bayar Rp ${java.text.NumberFormat.getNumberInstance(java.util.Locale("in", "ID")).format(amount)} di ${merchant.name} via GoPay.",
            actionRoute = "gopay",
            actionLabel = "Lihat Mutasi",
        )
        return ValidationResult(ok = true)
    }

    fun submitSupportTicket(category: String, subject: String, details: String): Pair<ValidationResult, SupportTicket?> {
        val check = HelpAndQrisRules.validateSupportTicket(subject, details)
        if (!check.ok) return check to null
        val ticket = SupportTicket(
            ticketId = "TKT-GJ-${(10000..99999).random()}",
            category = category,
            subject = subject.trim(),
            details = details.trim(),
            status = "Diproses Tim Bantuan",
            createdAtEpochMs = System.currentTimeMillis(),
        )
        _supportTickets.value = listOf(ticket) + _supportTickets.value.take(20)
        pushNotification(
            category = NotificationCategory.SAFETY,
            title = "Laporan Bantuan Diterima (${ticket.ticketId})",
            body = "Kategori ${ticket.category}: ${ticket.subject}. Tim kami akan segera menindaklanjuti.",
            actionRoute = "help-center",
            actionLabel = "Lihat Tiket",
        )
        return ValidationResult(ok = true) to ticket
    }

    fun ensureDriverGreeting(trip: TripRecord) {
        val currentMap = _chatByTrip.value
        if (currentMap[trip.tripId].orEmpty().isNotEmpty()) return
        val greeting = DriverChatMessage(
            messageId = UUID.randomUUID().toString(),
            tripId = trip.tripId,
            fromDriver = true,
            text = DriverChatRules.initialGreeting(trip.driver.name, trip.originLabel),
            sentAtEpochMs = System.currentTimeMillis(),
            isRead = false,
        )
        _chatByTrip.value = currentMap + (trip.tripId to listOf(greeting))
    }

    fun markDriverChatRead(tripId: String) {
        val existing = _chatByTrip.value[tripId] ?: return
        if (existing.none { !it.isRead }) return
        _chatByTrip.value = _chatByTrip.value + (tripId to existing.map { it.copy(isRead = true) })
    }

    fun sendDriverChatMessage(trip: TripRecord, rawText: String) {
        val cleanText = rawText.trim()
        if (cleanText.isEmpty()) return
        ensureDriverGreeting(trip)
        val userMsg = DriverChatMessage(
            messageId = UUID.randomUUID().toString(),
            tripId = trip.tripId,
            fromDriver = false,
            text = cleanText,
            sentAtEpochMs = System.currentTimeMillis(),
            isRead = true,
        )
        val currentList = _chatByTrip.value[trip.tripId].orEmpty().map { it.copy(isRead = true) }
        _chatByTrip.value = _chatByTrip.value + (trip.tripId to (currentList + userMsg))

        scope.launch {
            _driverTypingTripId.value = trip.tripId
            kotlinx.coroutines.delay(900L)
            val reply = DriverChatMessage(
                messageId = UUID.randomUUID().toString(),
                tripId = trip.tripId,
                fromDriver = true,
                text = DriverChatRules.generateContextualReply(
                    userMessage = cleanText,
                    driverName = trip.driver.name,
                    etaMinutes = trip.etaMinutes,
                ),
                sentAtEpochMs = System.currentTimeMillis(),
                isRead = true,
            )
            val latest = _chatByTrip.value[trip.tripId].orEmpty()
            _chatByTrip.value = _chatByTrip.value + (trip.tripId to (latest + reply))
            if (_driverTypingTripId.value == trip.tripId) {
                _driverTypingTripId.value = null
            }
        }
    }

    fun markNotificationRead(id: String) {
        _notifications.value = _notifications.value.map { item ->
            if (item.id == id) item.copy(isRead = true) else item
        }
    }

    fun markAllNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun pushNotification(
        category: NotificationCategory,
        title: String,
        body: String,
        actionRoute: String,
        actionLabel: String,
    ) {
        val next = AppNotificationItem(
            id = "notif-${UUID.randomUUID().toString().take(8)}",
            category = category,
            title = title,
            body = body,
            actionRoute = actionRoute,
            actionLabel = actionLabel,
            createdAtEpochMs = System.currentTimeMillis(),
            isRead = false,
        )
        _notifications.value = listOf(next) + _notifications.value.take(24)
    }

    fun updateSavedHome(label: String) {
        val clean = label.trim()
        if (clean.isEmpty()) return
        userPrefs?.edit()?.putString("saved_home_label", clean)?.apply()
        _savedPlaces.value = _savedPlaces.value.copy(homeLabel = clean)
    }

    fun updateSavedOffice(label: String) {
        val clean = label.trim()
        if (clean.isEmpty()) return
        userPrefs?.edit()?.putString("saved_office_label", clean)?.apply()
        _savedPlaces.value = _savedPlaces.value.copy(officeLabel = clean)
    }

    fun updateUserProfile(name: String, phone: String): ValidationResult {
        val check = SafetyAndOfflineRules.validateUserProfileEdit(name, phone)
        if (!check.ok) return check
        val cleanName = name.trim()
        val cleanPhone = phone.trim().ifEmpty { _userProfilePrefs.value.phoneNumber }
        userPrefs?.edit()
            ?.putString("profile_display_name", cleanName)
            ?.putString("profile_phone_number", cleanPhone)
            ?.apply()
        _userProfilePrefs.value = UserProfilePrefs(displayName = cleanName, phoneNumber = cleanPhone)
        _authState.value = _authState.value.copy(fullName = cleanName)
        return ValidationResult(ok = true)
    }

    fun driverStatsFor(driver: DriverInfo): DriverStatsSummary = when (driver.driverId.takeLast(2)) {
        "02" -> DriverStatsSummary(
            totalTrips = 3420,
            yearsActive = 4,
            topBadges = listOf("Juara Armada EV", "Kabin Sangat Bersih", "Ramah & Tepat Waktu"),
            recentQuote = "Mobil listriknya halus, AC dingin, dan berkendara sangat nyaman.",
        )
        "03" -> DriverStatsSummary(
            totalTrips = 2890,
            yearsActive = 3,
            topBadges = listOf("Motor Listrik Senyap", "Hafal Rute Cepat", "Helm Bersih"),
            recentQuote = "Cepat sampai stasiun MRT, mitra sopan dan aman.",
        )
        "04" -> DriverStatsSummary(
            totalTrips = 4150,
            yearsActive = 5,
            topBadges = listOf("Mitra Senior GoSafe", "Rute Halus", "Tepat Waktu"),
            recentQuote = "Sangat membantu membawa koper dan hafal jalan alternatif.",
        )
        else -> DriverStatsSummary(
            totalTrips = 5210,
            yearsActive = 6,
            topBadges = listOf("Rating 5.0 Konsisten", "Mitra Favorit SCBD", "Verifikasi Wajah Aktif"),
            recentQuote = "Selalu ramah, mobil bersih wangi, dan ikut rute peta dengan rapi.",
        )
    }

    suspend fun updateTripTelemetry(
        coords: LatLng,
        speedKmh: Int,
        deviationKm: Double,
        etaMinutes: Int? = null,
        remainingKm: Double? = null,
    ) {
        val current = activeTrip.value ?: return
        val updated = current.copy(
            currentLocation = coords,
            speedKmh = speedKmh,
            deviationKm = deviationKm,
            etaMinutes = etaMinutes ?: current.etaMinutes,
            remainingKm = remainingKm ?: current.remainingKm,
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

    suspend fun completeActiveTrip(): CompletedTripSummary? {
        val current = activeTrip.value ?: return null
        localTripDao.updateStatus(current.tripId, "COMPLETED")
        activeCarpoolBooking.value?.takeIf { it.tripId == current.tripId }?.let { booking ->
            carpoolBookingDao.updateStatus(booking.bookingId, "COMPLETED")
        }

        val existingRecords = ecoDao.getTripRecords().map { it.toDomain() }
        val credit = MobilityFeatureRules.calculateEcoTripCredit(
            tripId = current.tripId,
            distanceKm = current.distanceKm,
            vehiclePower = current.vehiclePower,
            existingRecords = existingRecords,
        )

        if (!credit.alreadyCredited && credit.pointsEarned > 0) {
            val nowIso = Instant.now().toString()
            val inserted = ecoDao.insertTripRecordIgnore(
                EcoTripRecordEntity(
                    recordId = UUID.randomUUID().toString(),
                    tripId = current.tripId,
                    vehiclePower = current.vehiclePower.name,
                    distanceKm = current.distanceKm,
                    co2SavedGram = credit.co2SavedGram,
                    pointsEarned = credit.pointsEarned,
                    routeLabel = "${current.originLabel} ke ${current.destinationLabel}",
                    createdAtIso = nowIso,
                ),
            )
            if (inserted != -1L) {
                val currentWallet = ecoDao.getWallet()?.toDomain()
                    ?: EcoPointWallet(420, 4.8, 1, nowIso)
                ecoDao.upsertWallet(
                    EcoWalletEntity(
                        walletId = "wallet-primary",
                        pointBalance = currentWallet.pointBalance + credit.pointsEarned,
                        totalCo2Kg = ((currentWallet.totalCo2Kg + credit.co2SavedGram / 1000.0) * 1000.0).toInt() / 1000.0,
                        version = currentWallet.version + 1,
                        updatedAtIso = nowIso,
                    ),
                )
            }
        }

        val summary = CompletedTripSummary(
            trip = current.copy(status = "COMPLETED"),
            co2SavedGram = credit.co2SavedGram,
            pointsEarned = credit.pointsEarned,
            alreadyCredited = credit.alreadyCredited,
        )
        _lastCompletedSummary.value = summary
        pushNotification(
            category = if (credit.pointsEarned > 0) NotificationCategory.ECO else NotificationCategory.TRIP,
            title = "Perjalanan ${current.serviceType.label} Selesai",
            body = if (credit.pointsEarned > 0) {
                "Tiba di ${current.destinationLabel}. Kamu meraih +${credit.pointsEarned} Eco-Points (-${credit.co2SavedGram}g CO2)."
            } else {
                "Tiba di ${current.destinationLabel}. Struk pembayaran via ${current.paymentMethod.label} siap dilihat di Riwayat."
            },
            actionRoute = if (credit.pointsEarned > 0) "gogreen" else "activity",
            actionLabel = if (credit.pointsEarned > 0) "Lihat Poin" else "Lihat Struk",
        )
        return summary
    }

    // FR-14 GoBareng Carpool
    suspend fun confirmGoBarengMatch(
        origin: String,
        destination: String,
        regularFare: Int,
        requestedDiscountPct: Int,
        estimatedDetourMin: Int,
        maxSeats: Int,
        isEvPool: Boolean,
    ): Result<CarpoolBookingRecord> {
        val quote = MobilityFeatureRules.calculateCarpoolQuote(
            regularFare = regularFare,
            requestedDiscountPct = requestedDiscountPct,
            estimatedDetourMin = estimatedDetourMin,
            currentSeatsFilled = 1,
            maxSeats = maxSeats,
        )
        if (!quote.eligible) {
            return Result.failure(IllegalArgumentException(quote.reason ?: "Pool tidak tersedia."))
        }

        val driver = if (isEvPool) {
            driverCatalog.first { it.vehicleType == "EV" && it.serviceTier.contains("Car") }
        } else {
            driverCatalog.first { it.serviceTier == "GoCar" }
        }

        val trip = createTrip(
            origin = origin,
            destination = destination,
            serviceType = ServiceType.GOBARENG,
            evOnly = isEvPool,
            distanceKm = 8.4,
            customFare = quote.splitFare,
            preferredDriver = driver,
        )

        val currentUserAlias = MobilityFeatureRules.maskCoRiderName(_authState.value.fullName ?: "Kamu")
        val coRiders = buildList {
            add(
                CarpoolCoRider(
                    alias = currentUserAlias,
                    pickupSeq = 1,
                    pickupLabel = origin.trim(),
                    dropoffLabel = destination.trim(),
                    isCurrentUser = true,
                ),
            )
            add(
                CarpoolCoRider(
                    alias = MobilityFeatureRules.maskCoRiderName("Rina Wijaya"),
                    pickupSeq = 2,
                    pickupLabel = "Cipete Raya",
                    dropoffLabel = "Pacific Place SCBD",
                ),
            )
            if (maxSeats >= 3) {
                add(
                    CarpoolCoRider(
                        alias = MobilityFeatureRules.maskCoRiderName("Andi Pratama"),
                        pickupSeq = 3,
                        pickupLabel = "Blok M Plaza",
                        dropoffLabel = "Senayan City",
                    ),
                )
            }
        }

        val booking = CarpoolBookingRecord(
            bookingId = UUID.randomUUID().toString(),
            poolId = if (isEvPool) "22222222-2222-4222-8222-222222222202" else "22222222-2222-4222-8222-222222222201",
            tripId = trip.tripId,
            driver = driver,
            originLabel = origin.trim(),
            destinationLabel = destination.trim(),
            regularFare = regularFare,
            discountPct = quote.discountPct,
            splitFare = quote.splitFare,
            estimatedDetourMin = quote.estimatedDetourMin,
            maxSeats = maxSeats,
            isEvPool = isEvPool,
            coRiders = coRiders,
            status = "ACTIVE",
            createdAtIso = Instant.now().toString(),
        )
        carpoolBookingDao.upsert(booking.toEntity())
        return Result.success(booking)
    }

    // FR-15 GoCommute
    suspend fun toggleCommuteStatus() {
        val current = commuteDao.getSubscription() ?: return
        val next = if (current.status == CommuteSubStatus.ACTIVE.name) {
            CommuteSubStatus.PAUSED.name
        } else {
            CommuteSubStatus.ACTIVE.name
        }
        commuteDao.upsertSubscription(current.copy(status = next))
    }

    suspend fun saveCommuteConfiguration(
        packageName: String,
        scheduleLabel: String,
        fixedFareCap: Int,
        preferredDriverId: String?,
        waypoints: List<CommuteWaypoint>,
    ): ValidationResult {
        if (waypoints.isEmpty() || waypoints.size > MobilityFeatureRules.MAX_MULTI_STOP_WAYPOINTS) {
            return ValidationResult(
                ok = false,
                errorMessage = "Jumlah titik singgah wajib 1 hingga ${MobilityFeatureRules.MAX_MULTI_STOP_WAYPOINTS} titik.",
            )
        }
        val existing = commuteDao.getSubscription()
        val subId = existing?.subId ?: "sub-commute-scbd"
        commuteDao.upsertSubscription(
            CommuteSubscriptionEntity(
                subId = subId,
                packageName = packageName.trim().ifEmpty { "Paket Komuter Prioritas SCBD" },
                scheduleLabel = scheduleLabel.trim().ifEmpty { "Sen-Jum 07:30 WIB" },
                scheduleCron = existing?.scheduleCron ?: "30 7 * * 1-5",
                fixedFareCap = fixedFareCap.coerceAtLeast(15_000),
                preferredDriverId = preferredDriverId,
                validUntilDate = existing?.validUntilDate ?: "2027-01-17",
                status = existing?.status ?: CommuteSubStatus.ACTIVE.name,
                quotaTotal = existing?.quotaTotal ?: 20,
                quotaUsed = existing?.quotaUsed ?: 4,
                autoRenew = existing?.autoRenew ?: true,
                lastDispatchedSlot = existing?.lastDispatchedSlot,
            ),
        )
        commuteDao.clearWaypoints(subId)
        commuteDao.insertWaypoints(
            waypoints.mapIndexed { idx, wp ->
                CommuteWaypointEntity(
                    stopId = wp.stopId.ifBlank { UUID.randomUUID().toString() },
                    subId = subId,
                    sequenceOrder = idx + 1,
                    addressLabel = wp.addressLabel.trim(),
                    lat = wp.lat,
                    lng = wp.lng,
                    waitLimitSec = wp.waitLimitSec.coerceAtLeast(60),
                )
            },
        )
        return ValidationResult(ok = true)
    }

    suspend fun dispatchCommuteOrder(slotKey: String, liveSurgeFare: Int): CommuteDispatchResult {
        val subEntity = commuteDao.getSubscription()
            ?: return CommuteDispatchResult(dispatched = false, reason = "Langganan GoCommute belum dikonfigurasi.")
        val wps = commuteDao.getWaypoints(subEntity.subId).map { it.toDomain() }
        val sub = subEntity.toDomain(wps)

        val verdict = MobilityFeatureRules.evaluateCommuteDispatch(
            subscription = sub,
            slotKey = slotKey,
            liveSurgeFare = liveSurgeFare,
            drivers = driverCatalog,
        )
        if (!verdict.dispatched) return verdict

        commuteDao.upsertSubscription(
            subEntity.copy(
                quotaUsed = (subEntity.quotaUsed + 1).coerceAtMost(subEntity.quotaTotal),
                lastDispatchedSlot = slotKey,
            ),
        )
        val origin = wps.firstOrNull()?.addressLabel ?: "Stasiun MRT Fatmawati"
        val destination = wps.lastOrNull()?.addressLabel ?: "SCBD Tower 2"
        createTrip(
            origin = origin,
            destination = destination,
            serviceType = ServiceType.GOCAR,
            evOnly = verdict.priorityDriver?.vehicleType == "EV",
            distanceKm = 8.4,
            customFare = verdict.billedFare,
            preferredDriver = verdict.priorityDriver,
        )
        return verdict
    }

    // FR-16 GoGreen Atomic Eco-Points Redemption
    suspend fun redeemEcoReward(reward: EcoRewardCatalogItem, idempotencyKey: String): EcoRedeemOutcome {
        val existing = ecoDao.getRedemptionByKey(idempotencyKey)
        if (existing != null) {
            return EcoRedeemOutcome(
                ok = true,
                voucherCode = existing.voucherCode,
                message = "Penukaran sudah tercatat sebelumnya (${existing.voucherCode}).",
            )
        }

        val currentWallet = ecoDao.getWallet()?.toDomain()
            ?: EcoPointWallet(420, 4.8, 1, Instant.now().toString())

        val remote = supabaseGateway.redeemEcoPointsAtomic(
            rewardId = reward.rewardId,
            rewardTitle = reward.title,
            pointsRequired = reward.pointsRequired,
            expectedVersion = currentWallet.version,
            idempotencyKey = idempotencyKey,
        )
        if (remote != null) {
            val nowIso = Instant.now().toString()
            ecoDao.upsertWallet(
                EcoWalletEntity(
                    walletId = "wallet-primary",
                    pointBalance = remote.remainingPoints,
                    totalCo2Kg = currentWallet.totalCo2Kg,
                    version = remote.newVersion,
                    updatedAtIso = nowIso,
                ),
            )
            ecoDao.insertRedemptionIgnore(
                EcoRedemptionEntity(
                    redemptionId = UUID.randomUUID().toString(),
                    rewardId = reward.rewardId,
                    rewardTitle = reward.title,
                    pointsSpent = reward.pointsRequired,
                    voucherCode = remote.voucherCode,
                    idempotencyKey = idempotencyKey,
                    createdAtIso = nowIso,
                ),
            )
            return EcoRedeemOutcome(
                ok = true,
                voucherCode = remote.voucherCode,
                message = "Voucher ${remote.voucherCode} berhasil ditukar via Supabase RPC.",
            )
        }

        val localCheck = MobilityFeatureRules.applyAtomicEcoRedemption(
            wallet = currentWallet,
            expectedVersion = currentWallet.version,
            pointsRequired = reward.pointsRequired,
        )
        if (!localCheck.ok || localCheck.nextWallet == null) {
            return EcoRedeemOutcome(ok = false, message = localCheck.errorMessage ?: "Gagal menukar Eco-Points.")
        }

        val voucherCode = "GOGREEN-${UUID.randomUUID().toString().take(6).uppercase()}"
        val nowIso = Instant.now().toString()
        ecoDao.upsertWallet(
            EcoWalletEntity(
                walletId = "wallet-primary",
                pointBalance = localCheck.nextWallet.pointBalance,
                totalCo2Kg = localCheck.nextWallet.totalCo2Kg,
                version = localCheck.nextWallet.version,
                updatedAtIso = nowIso,
            ),
        )
        ecoDao.insertRedemptionIgnore(
            EcoRedemptionEntity(
                redemptionId = UUID.randomUUID().toString(),
                rewardId = reward.rewardId,
                rewardTitle = reward.title,
                pointsSpent = reward.pointsRequired,
                voucherCode = voucherCode,
                idempotencyKey = idempotencyKey,
                createdAtIso = nowIso,
            ),
        )
        return EcoRedeemOutcome(
            ok = true,
            voucherCode = voucherCode,
            message = "Voucher $voucherCode berhasil diterbitkan (optimistic lock v${localCheck.nextWallet.version}).",
        )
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

    suspend fun addEmergencyContact(name: String, phone: String, relation: String): ValidationResult {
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

    private suspend fun seedInitialDataIfEmpty() {
        if (emergencyContactDao.getAll().isEmpty()) {
            emergencyContactDao.upsert(
                EmergencyContactEntity(
                    contactId = "contact-sandbox-1",
                    name = "Ibu Ratna",
                    phone = "+6281200001193",
                    relation = "Keluarga",
                    isVerified = true,
                ),
            )
        }
        if (commuteDao.getSubscription() == null) {
            val subId = "sub-commute-scbd"
            commuteDao.upsertSubscription(
                CommuteSubscriptionEntity(
                    subId = subId,
                    packageName = "Paket Komuter Prioritas SCBD",
                    scheduleLabel = "Sen-Jum 07:30 WIB",
                    scheduleCron = "30 7 * * 1-5",
                    fixedFareCap = 32_000,
                    preferredDriverId = "11111111-1111-4111-8111-111111111102",
                    validUntilDate = "2027-01-17",
                    status = CommuteSubStatus.ACTIVE.name,
                    quotaTotal = 20,
                    quotaUsed = 4,
                    autoRenew = true,
                    lastDispatchedSlot = null,
                ),
            )
            commuteDao.insertWaypoints(
                listOf(
                    CommuteWaypointEntity("wp-1", subId, 1, "Stasiun MRT Fatmawati", -6.2889, 106.7972, 300),
                    CommuteWaypointEntity("wp-2", subId, 2, "Cipete Raya (Jemput Rekan)", -6.2665, 106.7988, 300),
                    CommuteWaypointEntity("wp-3", subId, 3, "SCBD Tower 2, Jakarta Selatan", -6.2255, 106.8087, 300),
                ),
            )
        }
        if (ecoDao.getWallet() == null) {
            ecoDao.upsertWallet(
                EcoWalletEntity(
                    walletId = "wallet-primary",
                    pointBalance = 420,
                    totalCo2Kg = 4.82,
                    version = 1,
                    updatedAtIso = Instant.now().toString(),
                ),
            )
        }
        if (localTripDao.getCompletedTripsCount() == 0) {
            val nowMs = System.currentTimeMillis()
            val evDriver = driverCatalog[1]
            val carDriver = driverCatalog[0]
            val rideDriver = driverCatalog[2]
            val corridor = SafetyAndOfflineRules.PLANNED_SCBD_CORRIDOR
            localTripDao.upsert(
                TripRecord(
                    tripId = "seed-trip-ev-01",
                    userId = _authState.value.userId,
                    driver = evDriver,
                    serviceType = ServiceType.GOGREEN_EV,
                    vehiclePower = VehiclePower.EV,
                    originLabel = "Stasiun MRT Fatmawati",
                    destinationLabel = "SCBD Tower 2, Jakarta Selatan",
                    distanceKm = 7.4,
                    finalFare = 30_000,
                    paymentMethod = PaymentMethod.GOPAY,
                    promoCode = "GOGREENEV",
                    promoDiscount = 10_000,
                    status = "COMPLETED",
                    currentLocation = corridor.last(),
                    speedKmh = 0,
                    etaMinutes = 0,
                    remainingKm = 0.0,
                    deviationKm = 0.0,
                    shareToken = "guardian-seedev01",
                    createdAtEpochMs = nowMs - 86_400_000L,
                ).toEntity(),
            )
            localTripDao.upsert(
                TripRecord(
                    tripId = "seed-trip-car-02",
                    userId = _authState.value.userId,
                    driver = carDriver,
                    serviceType = ServiceType.GOCAR,
                    vehiclePower = VehiclePower.ICE,
                    originLabel = "SCBD Tower 2, Jakarta Selatan",
                    destinationLabel = "Rumah (Fatmawati)",
                    distanceKm = 6.1,
                    finalFare = 33_000,
                    paymentMethod = PaymentMethod.QRIS,
                    promoCode = "HEMAT50",
                    promoDiscount = 12_000,
                    status = "COMPLETED",
                    currentLocation = corridor.first(),
                    speedKmh = 0,
                    etaMinutes = 0,
                    remainingKm = 0.0,
                    deviationKm = 0.0,
                    shareToken = "guardian-seedcar02",
                    createdAtEpochMs = nowMs - 172_800_000L,
                ).toEntity(),
            )
            localTripDao.upsert(
                TripRecord(
                    tripId = "seed-trip-ride-03",
                    userId = _authState.value.userId,
                    driver = rideDriver,
                    serviceType = ServiceType.GORIDE,
                    vehiclePower = VehiclePower.EV,
                    originLabel = "Rumah (Fatmawati)",
                    destinationLabel = "Stasiun MRT Fatmawati",
                    distanceKm = 4.2,
                    finalFare = 16_000,
                    paymentMethod = PaymentMethod.CASH,
                    promoCode = "KOMUTER25",
                    promoDiscount = 5_000,
                    status = "COMPLETED",
                    currentLocation = corridor.first(),
                    speedKmh = 0,
                    etaMinutes = 0,
                    remainingKm = 0.0,
                    deviationKm = 0.0,
                    shareToken = "guardian-seedride03",
                    createdAtEpochMs = nowMs - 259_200_000L,
                ).toEntity(),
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
        vehicleType = vehicleType,
    ),
    serviceType = runCatching { ServiceType.valueOf(serviceType) }.getOrDefault(ServiceType.GORIDE),
    vehiclePower = runCatching { VehiclePower.valueOf(vehiclePower) }.getOrDefault(VehiclePower.ICE),
    originLabel = originLabel,
    destinationLabel = destinationLabel,
    distanceKm = distanceKm,
    finalFare = finalFare,
    paymentMethod = runCatching { PaymentMethod.valueOf(paymentMethod) }.getOrDefault(PaymentMethod.GOPAY),
    promoCode = promoCode,
    promoDiscount = promoDiscount,
    status = status,
    currentLocation = LatLng(currentLat, currentLng),
    speedKmh = speedKmh,
    etaMinutes = etaMinutes,
    remainingKm = remainingKm,
    deviationKm = deviationKm,
    shareToken = shareToken,
    createdAtEpochMs = createdAtEpochMs,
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
    vehicleType = driver.vehicleType,
    serviceType = serviceType.name,
    vehiclePower = vehiclePower.name,
    originLabel = originLabel,
    destinationLabel = destinationLabel,
    distanceKm = distanceKm,
    finalFare = finalFare,
    paymentMethod = paymentMethod.name,
    promoCode = promoCode,
    promoDiscount = promoDiscount,
    status = status,
    currentLat = currentLocation.lat,
    currentLng = currentLocation.lng,
    speedKmh = speedKmh,
    etaMinutes = etaMinutes,
    remainingKm = remainingKm,
    deviationKm = deviationKm,
    shareToken = shareToken,
    createdAtEpochMs = createdAtEpochMs,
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

private fun CarpoolBookingEntity.toDomain(): CarpoolBookingRecord {
    val riders = coRidersSerialized
        .split("\n")
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val p = line.split("|")
            if (p.size < 5) return@mapNotNull null
            CarpoolCoRider(
                alias = p[0],
                pickupSeq = p[1].toIntOrNull() ?: 1,
                pickupLabel = p[2],
                dropoffLabel = p[3],
                isCurrentUser = p[4] == "1",
            )
        }
    return CarpoolBookingRecord(
        bookingId = bookingId,
        poolId = poolId,
        tripId = tripId,
        driver = DriverInfo(
            driverId = driverId,
            name = driverName,
            initials = driverInitials,
            rating = driverRating,
            vehicleModel = vehicleModel,
            vehiclePlate = vehiclePlate,
            serviceTier = serviceTier,
            vehicleType = vehicleType,
        ),
        originLabel = originLabel,
        destinationLabel = destinationLabel,
        regularFare = regularFare,
        discountPct = discountPct,
        splitFare = splitFare,
        estimatedDetourMin = estimatedDetourMin,
        maxSeats = maxSeats,
        isEvPool = isEvPool,
        coRiders = riders,
        status = status,
        createdAtIso = createdAtIso,
    )
}

private fun CarpoolBookingRecord.toEntity(): CarpoolBookingEntity {
    val serialized = coRiders.joinToString("\n") { r ->
        "${r.alias}|${r.pickupSeq}|${r.pickupLabel}|${r.dropoffLabel}|${if (r.isCurrentUser) "1" else "0"}"
    }
    return CarpoolBookingEntity(
        bookingId = bookingId,
        poolId = poolId,
        tripId = tripId,
        driverId = driver.driverId,
        driverName = driver.name,
        driverInitials = driver.initials,
        driverRating = driver.rating,
        vehicleModel = driver.vehicleModel,
        vehiclePlate = driver.vehiclePlate,
        serviceTier = driver.serviceTier,
        vehicleType = driver.vehicleType,
        originLabel = originLabel,
        destinationLabel = destinationLabel,
        regularFare = regularFare,
        discountPct = discountPct,
        splitFare = splitFare,
        estimatedDetourMin = estimatedDetourMin,
        maxSeats = maxSeats,
        isEvPool = isEvPool,
        coRidersSerialized = serialized,
        status = status,
        createdAtIso = createdAtIso,
    )
}

private fun CommuteSubscriptionEntity.toDomain(waypoints: List<CommuteWaypoint>): CommuteSubscriptionRecord {
    return CommuteSubscriptionRecord(
        subId = subId,
        packageName = packageName,
        scheduleLabel = scheduleLabel,
        scheduleCron = scheduleCron,
        fixedFareCap = fixedFareCap,
        preferredDriverId = preferredDriverId,
        validUntilDate = validUntilDate,
        status = runCatching { CommuteSubStatus.valueOf(status) }.getOrDefault(CommuteSubStatus.ACTIVE),
        quotaTotal = quotaTotal,
        quotaUsed = quotaUsed,
        autoRenew = autoRenew,
        lastDispatchedSlot = lastDispatchedSlot,
        waypoints = waypoints,
    )
}

private fun CommuteWaypointEntity.toDomain(): CommuteWaypoint = CommuteWaypoint(
    stopId = stopId,
    sequenceOrder = sequenceOrder,
    addressLabel = addressLabel,
    lat = lat,
    lng = lng,
    waitLimitSec = waitLimitSec,
)

private fun EcoWalletEntity.toDomain(): EcoPointWallet = EcoPointWallet(
    pointBalance = pointBalance,
    totalCo2Kg = totalCo2Kg,
    version = version,
    updatedAtIso = updatedAtIso,
)

private fun EcoTripRecordEntity.toDomain(): EcoTripRecord = EcoTripRecord(
    recordId = recordId,
    tripId = tripId,
    vehiclePower = runCatching { VehiclePower.valueOf(vehiclePower) }.getOrDefault(VehiclePower.EV),
    distanceKm = distanceKm,
    co2SavedGram = co2SavedGram,
    pointsEarned = pointsEarned,
    routeLabel = routeLabel,
    createdAtIso = createdAtIso,
)

private fun EcoRedemptionEntity.toDomain(): EcoRedemptionRecord = EcoRedemptionRecord(
    redemptionId = redemptionId,
    rewardId = rewardId,
    rewardTitle = rewardTitle,
    pointsSpent = pointsSpent,
    voucherCode = voucherCode,
    idempotencyKey = idempotencyKey,
    createdAtIso = createdAtIso,
)
