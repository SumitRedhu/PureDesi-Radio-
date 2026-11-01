package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteEntity::class, RecentEntity::class, CustomStationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TarangDatabase : RoomDatabase() {
    abstract fun radioDao(): RadioDao

    companion object {
        @Volatile
        private var INSTANCE: TarangDatabase? = null

        fun getDatabase(context: Context): TarangDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TarangDatabase::class.java,
                    "tarang_radio_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
