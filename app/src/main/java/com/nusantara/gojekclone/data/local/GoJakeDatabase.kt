package com.nusantara.gojekclone.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        OfflineOrderEntity::class,
        EmergencyContactEntity::class,
        LocalTripEntity::class,
        SafetyAlertEntity::class,
        CarpoolBookingEntity::class,
        CommuteSubscriptionEntity::class,
        CommuteWaypointEntity::class,
        EcoWalletEntity::class,
        EcoTripRecordEntity::class,
        EcoRedemptionEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class GoJakeDatabase : RoomDatabase() {
    abstract fun offlineOrderDao(): OfflineOrderDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun localTripDao(): LocalTripDao
    abstract fun safetyAlertDao(): SafetyAlertDao
    abstract fun carpoolBookingDao(): CarpoolBookingDao
    abstract fun commuteDao(): CommuteDao
    abstract fun ecoDao(): EcoDao

    companion object {
        fun build(context: Context): GoJakeDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                GoJakeDatabase::class.java,
                "gojake_native.db",
            )
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
