package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Helper to manage school bus geofence radius monitoring, distance calculations,
 * and dispatching high-priority push notifications to parent devices when the
 * bus enters a predefined radius around their pickup point.
 */
object BusGeofenceNotificationHelper {

  const val CHANNEL_ID = "jmhss_bus_geofence_alerts"
  const val CHANNEL_NAME = "JMHSS Bus Geofence Alerts"
  const val CHANNEL_DESC = "Real-time push notifications when the JMHSS school van enters your pickup stop geofence"

  const val DEFAULT_GEOFENCE_RADIUS_METERS = 500.0 // Predefined 500 meters

  private const val PREFS_NAME = "jmhss_geofence_notification_prefs"
  private const val KEY_ALERTED_PREFIX = "geofence_alerted_"

  /**
   * Ensures the high-importance NotificationChannel exists on Android 8.0+ (API 26+)
   */
  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        ?: return

      val existingChannel = notificationManager.getNotificationChannel(CHANNEL_ID)
      if (existingChannel == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          CHANNEL_NAME,
          NotificationManager.IMPORTANCE_HIGH
        ).apply {
          description = CHANNEL_DESC
          enableLights(true)
          lightColor = Color.parseColor("#6B0F24") // JMHSS Royal Maroon
          enableVibration(true)
          vibrationPattern = longArrayOf(0, 350, 150, 350, 150, 350)
          setShowBadge(true)
          lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }
        notificationManager.createNotificationChannel(channel)
        Log.d("BusGeofence", "NotificationChannel $CHANNEL_ID created successfully")
      }
    }
  }

  /**
   * Calculates distance in meters between two GPS coordinates using Haversine formula
   * with fallback to Android Location.distanceBetween.
   */
  fun calculateDistanceMeters(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
  ): Float {
    return try {
      val results = FloatArray(1)
      Location.distanceBetween(lat1, lon1, lat2, lon2, results)
      results[0]
    } catch (_: Exception) {
      // Mathematical Haversine implementation
      val earthRadius = 6371000.0 // meters
      val dLat = Math.toRadians(lat2 - lat1)
      val dLon = Math.toRadians(lon2 - lon1)
      val a = sin(dLat / 2) * sin(dLat / 2) +
          cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
          sin(dLon / 2) * sin(dLon / 2)
      val c = 2 * atan2(sqrt(a), sqrt(1 - a))
      (earthRadius * c).toFloat()
    }
  }

  /**
   * Evaluates if the school bus is currently inside the predefined geofence radius.
   */
  fun isInsideGeofence(
    busLat: Double,
    busLng: Double,
    stopLat: Double,
    stopLng: Double,
    radiusMeters: Double = DEFAULT_GEOFENCE_RADIUS_METERS
  ): Boolean {
    val distance = calculateDistanceMeters(busLat, busLng, stopLat, stopLng)
    return distance <= radiusMeters
  }

  /**
   * Checks if an alert was already dispatched for this specific trip and student pickup.
   */
  fun wasAlertedForTrip(context: Context, tripId: String, studentId: String, stopName: String): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val key = "$KEY_ALERTED_PREFIX${tripId}_${studentId}_$stopName"
    return prefs.getBoolean(key, false)
  }

  /**
   * Marks that the geofence push notification was dispatched for this trip.
   */
  fun markAlertedForTrip(context: Context, tripId: String, studentId: String, stopName: String) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val key = "$KEY_ALERTED_PREFIX${tripId}_${studentId}_$stopName"
    prefs.edit().putBoolean(key, true).apply()
  }

  /**
   * Clears past trip alert history (e.g. when a new trip starts).
   */
  fun clearTripAlerts(context: Context) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().clear().apply()
  }

  /**
   * Dispatches a high-priority push notification to the parent's device indicating that
   * the school bus has crossed into the geofenced radius of their pickup stop.
   *
   * @param context Application context
   * @param routeNumber e.g. "Route 04"
   * @param vehicleNumber e.g. "TN 30 BD 4589"
   * @param stopName e.g. "Arulpuram Bus Stop"
   * @param studentName e.g. "Kavin M."
   * @param distanceMeters current distance to stop
   * @param tripId active trip identifier
   * @param studentId unique student ID
   * @param forceResend bypasses already-notified check for testing
   * @return true if notification was posted, false if permission missing or failed
   */
  fun sendBusGeofencePushNotification(
    context: Context,
    routeNumber: String,
    vehicleNumber: String,
    stopName: String,
    studentName: String,
    distanceMeters: Float,
    tripId: String = "active-trip",
    studentId: String = "stud-1",
    forceResend: Boolean = false
  ): Boolean {
    ensureNotificationChannel(context)

    if (!forceResend && wasAlertedForTrip(context, tripId, studentId, stopName)) {
      Log.d("BusGeofence", "Geofence alert already sent for trip $tripId, stop $stopName, student $studentName")
      return true
    }

    // Check runtime permission on Android 13+ (API 33+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
      ) {
        Log.w("BusGeofence", "POST_NOTIFICATIONS permission not granted. Cannot post notification.")
        return false
      }
    }

    return try {
      val notificationId = 20000 + (studentId + stopName).hashCode().let { if (it < 0) -it else it } % 80000

      // Content intent to open the app directly to the School Van Map tab
      val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("EXTRA_TARGET_TAB", "SCHOOL_VAN")
        putExtra("EXTRA_STUDENT_ID", studentId)
        putExtra("EXTRA_ROUTE_NUMBER", routeNumber)
      }

      val pendingIntent = PendingIntent.getActivity(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      val roundedDist = distanceMeters.toInt()
      val etaMinutes = (roundedDist / 250).coerceAtLeast(1) // Assuming ~25 km/h urban speed

      val title = "🚌 JMHSS Bus Alert: $routeNumber Approaching!"
      val shortSummary = "School van ($vehicleNumber) is within 500m of $stopName (~${roundedDist}m away). ETA: $etaMinutes min!"
      val fullMessage = """
        Dear Parent,

        JMHSS School Van ($routeNumber, Vehicle: $vehicleNumber) has entered the 500m geofenced alert radius around your designated pickup stop for $studentName.

        📍 Pickup Stop: $stopName
        📏 Current Distance: ~$roundedDist meters away
        ⏱️ Estimated Arrival: In ~$etaMinutes minutes

        Please ensure your child is ready at the pickup point. Driver phone contacts and live GPS telemetry can be viewed in the portal.

        — JMHSS Transport Desk, Tiruppur - 5, Tamil Nadu
      """.trimIndent()

      val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(shortSummary)
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText(fullMessage)
            .setBigContentTitle(title)
            .setSummaryText("JMHSS Bus Geofence Proximity Alert")
        )
        .setColor(0xFF6B0F24.toInt()) // Royal Maroon
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .addAction(
          R.mipmap.ic_launcher,
          "View Live Bus Map 📍",
          pendingIntent
        )

      val notificationManager = NotificationManagerCompat.from(context)
      notificationManager.notify(notificationId, notificationBuilder.build())

      markAlertedForTrip(context, tripId, studentId, stopName)
      Log.d("BusGeofence", "Push notification successfully posted: $shortSummary")
      true
    } catch (e: Exception) {
      Log.e("BusGeofence", "Error posting geofence push notification: ${e.message}", e)
      false
    }
  }
}
