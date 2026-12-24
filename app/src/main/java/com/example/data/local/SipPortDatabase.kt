package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CartItemEntity::class,
        OrderEntity::class,
        FavoriteEntity::class,
        AddressEntity::class,
        LoyaltyTxEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SipPortDatabase : RoomDatabase() {
    abstract fun sipPortDao(): SipPortDao

    companion object {
        @Volatile
        private var INSTANCE: SipPortDatabase? = null

        fun getInstance(context: Context): SipPortDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SipPortDatabase::class.java,
                    "sipport_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
