package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Room Entity for caching Driver trip start/end/advance telemetry events locally
 * on-device whenever internet connectivity is unavailable.
 */
@Entity(tableName = "cached_trip_events")
data class CachedTripEvent(
  @PrimaryKey
  val id: String = UUID.randomUUID().toString(),
  val eventType: String = "START_TRIP", // "START_TRIP", "END_TRIP", "ADVANCE_STOP", "GPS_PING"
  val routeId: String = "",
  val routeNumber: String = "",
  val vehicleNumber: String = "",
  val driverId: String = "",
  val driverName: String = "",
  val latitude: Double = 0.0,
  val longitude: Double = 0.0,
  val speedKmh: Int = 0,
  val stopName: String = "",
  val stopIndex: Int = 0,
  val timestamp: Long = System.currentTimeMillis(),
  val isSynced: Boolean = false,
  val syncAttempts: Int = 0,
  val tripId: String = ""
)
