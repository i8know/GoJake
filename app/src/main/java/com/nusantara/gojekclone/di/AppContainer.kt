package com.nusantara.gojekclone.di

import android.content.Context
import com.nusantara.gojekclone.data.device.CabinAudioRecorder
import com.nusantara.gojekclone.data.device.LocationTracker
import com.nusantara.gojekclone.data.device.NetworkMonitor
import com.nusantara.gojekclone.data.local.GoJakeDatabase
import com.nusantara.gojekclone.data.remote.SupabaseGateway
import com.nusantara.gojekclone.data.repository.GoJakeRepository
import com.nusantara.gojekclone.data.security.AndroidKeyStoreKeyProvider
import com.nusantara.gojekclone.data.security.AudioEncryptor

class AppContainer(context: Context) {
    private val database: GoJakeDatabase = GoJakeDatabase.build(context)
    private val supabaseGateway = SupabaseGateway()
    private val audioEncryptor = AudioEncryptor(AndroidKeyStoreKeyProvider())
    private val cabinAudioRecorder = CabinAudioRecorder(context)
    private val networkMonitor = NetworkMonitor(context)
    private val locationTracker = LocationTracker(context)

    val repository = GoJakeRepository(
        offlineOrderDao = database.offlineOrderDao(),
        emergencyContactDao = database.emergencyContactDao(),
        localTripDao = database.localTripDao(),
        safetyAlertDao = database.safetyAlertDao(),
        carpoolBookingDao = database.carpoolBookingDao(),
        commuteDao = database.commuteDao(),
        ecoDao = database.ecoDao(),
        supabaseGateway = supabaseGateway,
        audioEncryptor = audioEncryptor,
        cabinAudioRecorder = cabinAudioRecorder,
        networkMonitor = networkMonitor,
        locationTracker = locationTracker,
        userPrefs = context.getSharedPreferences("gojake_user_prefs", Context.MODE_PRIVATE),
    )
}
