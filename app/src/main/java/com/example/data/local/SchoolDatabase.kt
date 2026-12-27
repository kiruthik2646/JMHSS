package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Database for offline caching and resilience in JMHSS mobile app.
 */
@Database(entities = [CachedTripEvent::class], version = 1, exportSchema = false)
abstract class SchoolDatabase : RoomDatabase() {

  abstract fun tripEventDao(): TripEventDao

  companion object {
    @Volatile
    private var INSTANCE: SchoolDatabase? = null

    fun getDatabase(context: Context): SchoolDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          SchoolDatabase::class.java,
          "jmhss_school_offline.db"
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
