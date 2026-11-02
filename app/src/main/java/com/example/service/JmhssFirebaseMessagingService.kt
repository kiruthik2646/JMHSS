package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Handles Firebase Cloud Messaging (FCM) push notifications for:
 * 1. School announcements and notices
 * 2. School van proximity and arrival alerts
 * 3. Daily student attendance status updates
 */
class JmhssFirebaseMessagingService : FirebaseMessagingService() {

  companion object {
    private const val TAG = "JmhssFCMService"

    const val CHANNEL_ANNOUNCEMENTS = "jmhss_announcements_channel"
    const val CHANNEL_BUS_ARRIVAL = "jmhss_bus_arrival_channel"
    const val CHANNEL_ATTENDANCE = "jmhss_attendance_channel"

    /**
     * Initializes all required Android notification channels for the school app.
     */
    fun createNotificationChannels(context: Context) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val announcementsChannel = NotificationChannel(
          CHANNEL_ANNOUNCEMENTS,
          "School Announcements & Circulars",
          NotificationManager.IMPORTANCE_HIGH
        ).apply {
          description = "Urgent school announcements, circulars, and exam notifications"
          enableVibration(true)
        }

        val busChannel = NotificationChannel(
          CHANNEL_BUS_ARRIVAL,
          "Bus Arrival & Van GPS Alerts",
          NotificationManager.IMPORTANCE_HIGH
        ).apply {
          description = "School van 500m geofence alerts, bus stop arrival, and campus trip status"
          enableVibration(true)
        }

        val attendanceChannel = NotificationChannel(
          CHANNEL_ATTENDANCE,
          "Student Attendance Updates",
          NotificationManager.IMPORTANCE_HIGH
        ).apply {
          description = "Daily morning attendance records, absence alerts, and late arrival notices"
          enableVibration(true)
        }

        manager.createNotificationChannel(announcementsChannel)
        manager.createNotificationChannel(busChannel)
        manager.createNotificationChannel(attendanceChannel)
      }
    }
  }

  override fun onNewToken(token: String) {
    super.onNewToken(token)
    Log.d(TAG, "Refreshed FCM Device Token: $token")
    saveTokenToFirestore(token)
  }

  override fun onMessageReceived(remoteMessage: RemoteMessage) {
    super.onMessageReceived(remoteMessage)
    Log.d(TAG, "Incoming FCM Message from: ${remoteMessage.from}")

    // 1. Extract notification payload or data payload
    val title = remoteMessage.notification?.title
      ?: remoteMessage.data["title"]
      ?: "Jayanthi Matric Hr. Sec. School"

    val body = remoteMessage.notification?.body
      ?: remoteMessage.data["body"]
      ?: remoteMessage.data["message"]
      ?: "New update from school portal"

    val type = remoteMessage.data["type"] ?: "announcement"

    // 2. Select appropriate channel based on message category
    val channelId = when (type.lowercase()) {
      "bus", "bus_arrival", "van", "geofence" -> CHANNEL_BUS_ARRIVAL
      "attendance", "absent", "present", "late" -> CHANNEL_ATTENDANCE
      else -> CHANNEL_ANNOUNCEMENTS
    }

    sendNotification(title, body, channelId)
  }

  private fun sendNotification(title: String, messageBody: String, channelId: String) {
    val intent = Intent(this, MainActivity::class.java).apply {
      addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }

    val pendingIntent = PendingIntent.getActivity(
      this,
      (System.currentTimeMillis() % 10000).toInt(),
      intent,
      PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
    )

    val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    val notificationBuilder = NotificationCompat.Builder(this, channelId)
      .setSmallIcon(R.drawable.school_logo)
      .setContentTitle(title)
      .setContentText(messageBody)
      .setStyle(NotificationCompat.BigTextStyle().bigText(messageBody))
      .setAutoCancel(true)
      .setSound(defaultSoundUri)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setContentIntent(pendingIntent)

    val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val notificationId = (System.currentTimeMillis() % 100000).toInt()
    notificationManager.notify(notificationId, notificationBuilder.build())
  }

  private fun saveTokenToFirestore(token: String) {
    try {
      val currentUser = FirebaseAuth.getInstance().currentUser
      val db = FirebaseFirestore.getInstance()
      val userId = currentUser?.uid

      val tokenData = mapOf(
        "fcmToken" to token,
        "deviceModel" to Build.MODEL,
        "updatedAt" to System.currentTimeMillis()
      )

      if (userId != null) {
        db.collection("users").document(userId)
          .collection("fcm_tokens").document(token)
          .set(tokenData)
      } else {
        // Store device token under general app registration
        db.collection("device_fcm_tokens").document(token)
          .set(tokenData)
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error saving FCM token to Firestore: ${e.message}")
    }
  }
}
