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
    ],
    version = 1,
    exportSchema = false,
)
abstract class GoJakeDatabase : RoomDatabase() {
    abstract fun offlineOrderDao(): OfflineOrderDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun localTripDao(): LocalTripDao
    abstract fun safetyAlertDao(): SafetyAlertDao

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
