package com.nusantara.gojekclone.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineOrderDao {
    @Query("SELECT * FROM offline_order_queues ORDER BY createdAtIso DESC")
    fun observeAll(): Flow<List<OfflineOrderEntity>>

    @Query("SELECT * FROM offline_order_queues ORDER BY createdAtIso DESC")
    suspend fun getAll(): List<OfflineOrderEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(item: OfflineOrderEntity): Long

    @Query("UPDATE offline_order_queues SET userId = :userId WHERE userId IS NULL")
    suspend fun attributeAnonymousOrders(userId: String)

    @Query("UPDATE offline_order_queues SET syncState = :syncState, userId = COALESCE(userId, :userId) WHERE queueId = :queueId")
    suspend fun updateSyncState(queueId: String, syncState: String, userId: String?)
}

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY name ASC")
    fun observeAll(): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts ORDER BY name ASC")
    suspend fun getAll(): List<EmergencyContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(contact: EmergencyContactEntity)

    @Query("DELETE FROM emergency_contacts WHERE contactId = :contactId")
    suspend fun deleteById(contactId: String)
}

@Dao
interface LocalTripDao {
    @Query("SELECT * FROM local_trips WHERE status = 'ON_TRIP' ORDER BY createdAtEpochMs DESC LIMIT 1")
    fun observeActiveTrip(): Flow<LocalTripEntity?>

    @Query("SELECT * FROM local_trips WHERE status = 'COMPLETED' ORDER BY createdAtEpochMs DESC LIMIT 1")
    fun observeLatestCompletedTrip(): Flow<LocalTripEntity?>

    @Query("SELECT * FROM local_trips WHERE status = 'COMPLETED' ORDER BY createdAtEpochMs DESC LIMIT 50")
    fun observeCompletedTrips(): Flow<List<LocalTripEntity>>

    @Query("SELECT COUNT(*) FROM local_trips WHERE status = 'COMPLETED'")
    suspend fun getCompletedTripsCount(): Int

    @Query("SELECT * FROM local_trips WHERE tripId = :tripId LIMIT 1")
    suspend fun getById(tripId: String): LocalTripEntity?

    @Query("SELECT * FROM local_trips WHERE shareToken = :shareToken LIMIT 1")
    suspend fun getByShareToken(shareToken: String): LocalTripEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(trip: LocalTripEntity)

    @Query("UPDATE local_trips SET status = :status WHERE tripId = :tripId")
    suspend fun updateStatus(tripId: String, status: String)
}

@Dao
interface SafetyAlertDao {
    @Query("SELECT * FROM safety_alerts WHERE tripId = :tripId ORDER BY createdAtIso DESC LIMIT 1")
    fun observeLatestForTrip(tripId: String): Flow<SafetyAlertEntity?>

    @Query("SELECT * FROM safety_alerts WHERE shareToken = :shareToken LIMIT 1")
    suspend fun getByShareToken(shareToken: String): SafetyAlertEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(alert: SafetyAlertEntity)

    @Query("UPDATE safety_alerts SET status = :status WHERE alertId = :alertId")
    suspend fun updateStatus(alertId: String, status: String)

    @Query("UPDATE safety_alerts SET currentLat = :lat, currentLng = :lng, deviationKm = :deviationKm WHERE alertId = :alertId")
    suspend fun updateLocation(alertId: String, lat: Double, lng: Double, deviationKm: Double)
}

@Dao
interface CarpoolBookingDao {
    @Query("SELECT * FROM carpool_bookings WHERE status = 'ACTIVE' ORDER BY createdAtIso DESC LIMIT 1")
    fun observeActiveBooking(): Flow<CarpoolBookingEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(booking: CarpoolBookingEntity)

    @Query("UPDATE carpool_bookings SET status = :status WHERE bookingId = :bookingId")
    suspend fun updateStatus(bookingId: String, status: String)
}

@Dao
interface CommuteDao {
    @Query("SELECT * FROM commute_subscriptions LIMIT 1")
    fun observeSubscription(): Flow<CommuteSubscriptionEntity?>

    @Query("SELECT * FROM commute_subscriptions LIMIT 1")
    suspend fun getSubscription(): CommuteSubscriptionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSubscription(sub: CommuteSubscriptionEntity)

    @Query("SELECT * FROM commute_waypoints WHERE subId = :subId ORDER BY sequenceOrder ASC")
    fun observeWaypoints(subId: String): Flow<List<CommuteWaypointEntity>>

    @Query("SELECT * FROM commute_waypoints WHERE subId = :subId ORDER BY sequenceOrder ASC")
    suspend fun getWaypoints(subId: String): List<CommuteWaypointEntity>

    @Query("DELETE FROM commute_waypoints WHERE subId = :subId")
    suspend fun clearWaypoints(subId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaypoints(waypoints: List<CommuteWaypointEntity>)
}

@Dao
interface EcoDao {
    @Query("SELECT * FROM eco_wallets LIMIT 1")
    fun observeWallet(): Flow<EcoWalletEntity?>

    @Query("SELECT * FROM eco_wallets LIMIT 1")
    suspend fun getWallet(): EcoWalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWallet(wallet: EcoWalletEntity)

    @Query("SELECT * FROM eco_trip_records ORDER BY createdAtIso DESC")
    fun observeTripRecords(): Flow<List<EcoTripRecordEntity>>

    @Query("SELECT * FROM eco_trip_records ORDER BY createdAtIso DESC")
    suspend fun getTripRecords(): List<EcoTripRecordEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTripRecordIgnore(record: EcoTripRecordEntity): Long

    @Query("SELECT * FROM eco_redemptions ORDER BY createdAtIso DESC")
    fun observeRedemptions(): Flow<List<EcoRedemptionEntity>>

    @Query("SELECT * FROM eco_redemptions WHERE idempotencyKey = :key LIMIT 1")
    suspend fun getRedemptionByKey(key: String): EcoRedemptionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRedemptionIgnore(redemption: EcoRedemptionEntity): Long
}
