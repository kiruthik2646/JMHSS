package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for local offline caching of Driver trip events.
 */
@Dao
interface TripEventDao {

  @Query("SELECT * FROM cached_trip_events ORDER BY timestamp DESC")
  fun getAllEventsFlow(): Flow<List<CachedTripEvent>>

  @Query("SELECT * FROM cached_trip_events WHERE isSynced = 0 ORDER BY timestamp ASC")
  fun getUnsyncedEventsFlow(): Flow<List<CachedTripEvent>>

  @Query("SELECT * FROM cached_trip_events WHERE isSynced = 0 ORDER BY timestamp ASC")
  suspend fun getUnsyncedEvents(): List<CachedTripEvent>

  @Query("SELECT COUNT(*) FROM cached_trip_events WHERE isSynced = 0")
  fun getUnsyncedCountFlow(): Flow<Int>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: CachedTripEvent)

  @Update
  suspend fun updateEvent(event: CachedTripEvent)

  @Query("UPDATE cached_trip_events SET isSynced = 1 WHERE id = :id")
  suspend fun markEventSynced(id: String)

  @Query("DELETE FROM cached_trip_events WHERE isSynced = 1")
  suspend fun clearSyncedEvents()

  @Query("DELETE FROM cached_trip_events")
  suspend fun clearAll()
}
