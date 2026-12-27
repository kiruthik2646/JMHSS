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
import com.example.data.model.AttendanceStatus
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
    const val CHANNEL_HOMEWORK = "jmhss_homework_channel"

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
          description = "Urgent school announcements, circulars for all roles"
          enableVibration(true)
        }

        val busChannel = NotificationChannel(
          CHANNEL_BUS_ARRIVAL,
          "Bus Arrival & Van GPS Alerts",
          NotificationManager.IMPORTANCE_HIGH
        ).apply {
          description = "School van tracking alerts for students and parents riding that van"
          enableVibration(true)
        }

        val attendanceChannel = NotificationChannel(
          CHANNEL_ATTENDANCE,
          "Student Attendance Updates",
          NotificationManager.IMPORTANCE_HIGH
        ).apply {
          description = "Daily morning attendance records and absence alerts"
          enableVibration(true)
        }

        val homeworkChannel = NotificationChannel(
          CHANNEL_HOMEWORK,
          "Homework & Assignments",
          NotificationManager.IMPORTANCE_HIGH
        ).apply {
          description = "New homework notifications for particular classes"
          enableVibration(true)
        }

        manager.createNotificationChannel(announcementsChannel)
        manager.createNotificationChannel(busChannel)
        manager.createNotificationChannel(attendanceChannel)
        manager.createNotificationChannel(homeworkChannel)
      }
    }

    /**
     * Dispatches a push notification for a school circular to all roles or selected classes.
     */
    fun sendCircularPushNotification(
      context: Context,
      title: String,
      content: String,
      targetClasses: List<String> = emptyList()
    ) {
      createNotificationChannels(context)
      val classScope = if (targetClasses.isEmpty() || targetClasses.contains("All")) "All Classes" else targetClasses.joinToString(", ")
      val notificationTitle = "📢 Circular: $title"
      val notificationBody = "[$classScope] $content"
      dispatchNativeNotification(context, notificationTitle, notificationBody, CHANNEL_ANNOUNCEMENTS, 31000)
    }

    /**
     * Dispatches a push notification for homework to students and parents of a particular class.
     */
    fun sendHomeworkPushNotification(
      context: Context,
      title: String,
      subject: String,
      targetClasses: List<String>,
      dueDate: String
    ) {
      createNotificationChannels(context)
      val classesStr = targetClasses.ifEmpty { listOf("Class") }.joinToString(", ")
      val notificationTitle = "📝 Homework Assigned: $subject ($classesStr)"
      val notificationBody = "$title • Due: $dueDate"
      dispatchNativeNotification(context, notificationTitle, notificationBody, CHANNEL_HOMEWORK, 32000)
    }

    /**
     * Dispatches a school van notification to parents and drivers on that particular van.
     */
    fun sendVanAlertNotification(
      context: Context,
      vanName: String,
      alertMessage: String,
      routeId: String = ""
    ) {
      createNotificationChannels(context)
      val notificationTitle = "🚌 School Van Alert: $vanName"
      val notificationBody = alertMessage
      dispatchNativeNotification(context, notificationTitle, notificationBody, CHANNEL_BUS_ARRIVAL, 33000 + (routeId.hashCode().let { if (it < 0) -it else it } % 1000))
    }

    /**
     * Dispatches a high-priority parent notification immediately when attendance is marked.
     */
    fun sendAttendancePushNotification(
      context: Context,
      studentName: String,
      classSection: String,
      status: AttendanceStatus,
      reason: String = ""
    ) {
      createNotificationChannels(context)
      val statusBadge = when (status) {
        AttendanceStatus.PRESENT -> "✅ Marked Present"
        AttendanceStatus.ABSENT -> "⚠️ Marked Absent"
        AttendanceStatus.LATE -> "⏰ Marked Late"
        AttendanceStatus.ON_LEAVE -> "📄 Marked On Leave"
      }
      val notificationTitle = "$statusBadge • $studentName ($classSection)"
      val reasonSuffix = if (reason.isNotBlank()) " • Note: $reason" else ""
      val notificationBody = "Today's morning roll-call updated for $studentName in Class $classSection.$reasonSuffix"
      dispatchNativeNotification(
        context = context,
        title = notificationTitle,
        body = notificationBody,
        channelId = CHANNEL_ATTENDANCE,
        baseId = 34000 + (studentName.hashCode().let { if (it < 0) -it else it } % 1000)
      )
    }

    /**
     * Dispatches an urgent school-wide emergency notification from Principal's Office.
     */
    fun sendEmergencyPushNotification(
      context: Context,
      title: String,
      message: String,
      senderName: String = "Principal's Office"
    ) {
      createNotificationChannels(context)
      val notificationTitle = "🚨 EMERGENCY ALERT: $title"
      val notificationBody = "[$senderName] $message"
      dispatchNativeNotification(context, notificationTitle, notificationBody, CHANNEL_ANNOUNCEMENTS, 35000)
    }

    private fun dispatchNativeNotification(
      context: Context,
      title: String,
      body: String,
      channelId: String,
      baseId: Int
    ) {
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          if (androidx.core.content.ContextCompat.checkSelfPermission(
              context,
              android.Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
          ) {
            return
          }
        }

        val intent = Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
          context,
          baseId,
          intent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
          .setSmallIcon(R.drawable.school_logo)
          .setContentTitle(title)
          .setContentText(body)
          .setStyle(NotificationCompat.BigTextStyle().bigText(body))
          .setPriority(NotificationCompat.PRIORITY_HIGH)
          .setAutoCancel(true)
          .setColor(0xFF1D4ED8.toInt())
          .setContentIntent(pendingIntent)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(baseId + (System.currentTimeMillis() % 1000).toInt(), builder.build())
      } catch (e: Exception) {
        Log.w(TAG, "Failed to dispatch native notification: ${e.message}")
      }
    }
  }

  @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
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
      val db = FirebaseFirestore.getInstance(getString(R.string.firestore_database_id))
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
