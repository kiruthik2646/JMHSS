package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.Student
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Helper to identify student birthdays from the database and dispatch
 * personalized native push notifications to parent devices.
 */
object BirthdayNotificationHelper {

  const val CHANNEL_ID = "jmhss_student_birthdays"
  const val CHANNEL_NAME = "JMHSS Student Birthdays"
  const val CHANNEL_DESC = "Personalized birthday blessings and greetings sent by JMHSS Management to parents"

  private const val PREFS_NAME = "jmhss_birthday_notification_prefs"
  private const val KEY_LAST_NOTIFIED_PREFIX = "notified_birthday_"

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
          vibrationPattern = longArrayOf(0, 300, 200, 300)
          setShowBadge(true)
        }
        notificationManager.createNotificationChannel(channel)
        Log.d("BirthdayNotification", "NotificationChannel $CHANNEL_ID created successfully")
      }
    }
  }

  /**
   * Filters the student list to identify whose birthday is today.
   */
  fun identifyBirthdaysForToday(students: List<Student>, customDateMmDd: String = ""): List<Student> {
    val targetMmDd = if (customDateMmDd.isNotEmpty()) {
      customDateMmDd
    } else {
      SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
    }

    return students.filter { student ->
      student.isBirthdayToday(targetMmDd)
    }
  }

  /**
   * Checks if this student was already notified today.
   */
  fun wasNotifiedToday(context: Context, studentId: String): Boolean {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val key = "$KEY_LAST_NOTIFIED_PREFIX$todayDate"
    val notifiedSet = prefs.getStringSet(key, emptySet()) ?: emptySet()
    return notifiedSet.contains(studentId)
  }

  /**
   * Records that this student was notified today.
   */
  private fun markAsNotifiedToday(context: Context, studentId: String) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val key = "$KEY_LAST_NOTIFIED_PREFIX$todayDate"
    val currentSet = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
    currentSet.add(studentId)
    prefs.edit().putStringSet(key, currentSet).apply()
  }

  /**
   * Dispatches a personalized push notification to the parent's device for the student's birthday.
   *
   * @param context Application context
   * @param student The birthday student
   * @param parentName Name of the parent receiving the notification
   * @param forceResend If true, ignores the daily check (used for interactive testing/resend)
   * @return true if notification was posted, false if permission missing or failed
   */
  fun sendBirthdayPushNotification(
    context: Context,
    student: Student,
    parentName: String,
    forceResend: Boolean = false
  ): Boolean {
    ensureNotificationChannel(context)

    if (!forceResend && wasNotifiedToday(context, student.id)) {
      Log.d("BirthdayNotification", "Student ${student.name} (${student.id}) was already notified today.")
      return true
    }

    // Check runtime permission on Android 13+ (API 33+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
      ) {
        Log.w("BirthdayNotification", "POST_NOTIFICATIONS permission not granted. Cannot post notification.")
        return false
      }
    }

    return try {
      val notificationId = 10000 + student.id.hashCode().let { if (it < 0) -it else it } % 90000

      // Content intent to open the app with birthday focus
      val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("EXTRA_STUDENT_ID", student.id)
        putExtra("EXTRA_TARGET_TAB", "BIRTHDAY")
      }

      val pendingIntent = PendingIntent.getActivity(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      val greetingTitle = "🎉 Happy Birthday, ${student.name}! 🎂"
      val shortSummary = "JMHSS Management wishes ${student.name} (Class ${student.classSection}) a blessed birthday!"
      val fullBlessingMessage = """
        Dear $parentName,

        The Management, Principal Dr. Senthil Kumar, and Teachers of JMHSS warmly congratulate and bless ${student.name} (Class ${student.grade}-${student.section}, Roll No. ${student.rollNo}) on their birthday today!

        May this academic year bring joyful learning, excellent health, and bright success in all endeavors.

        — JMHSS School Office, Salem, Tamil Nadu
      """.trimIndent()

      val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(greetingTitle)
        .setContentText(shortSummary)
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText(fullBlessingMessage)
            .setBigContentTitle(greetingTitle)
            .setSummaryText("JMHSS Student Birthday Celebration")
        )
        .setColor(0xFF6B0F24.toInt()) // Royal Maroon
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_EVENT)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .addAction(
          R.mipmap.ic_launcher,
          "View Birthday Card 🎂",
          pendingIntent
        )

      val notificationManager = NotificationManagerCompat.from(context)
      notificationManager.notify(notificationId, notificationBuilder.build())

      markAsNotifiedToday(context, student.id)
      Log.d("BirthdayNotification", "Push notification successfully posted for ${student.name}")
      true
    } catch (e: Exception) {
      Log.e("BirthdayNotification", "Error posting notification: ${e.message}", e)
      false
    }
  }

  /**
   * Dispatches a personalized push notification to a user on their birthday.
   */
  fun sendUserBirthdayPushNotification(
    context: Context,
    user: com.example.data.model.UserProfile,
    forceResend: Boolean = false
  ): Boolean {
    ensureNotificationChannel(context)

    if (!forceResend && wasNotifiedToday(context, user.id)) {
      return true
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
      ) {
        return false
      }
    }

    return try {
      val notificationId = 20000 + user.id.hashCode().let { if (it < 0) -it else it } % 80000

      val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra("EXTRA_USER_ID", user.id)
        putExtra("EXTRA_TARGET_TAB", "SETTINGS")
      }

      val pendingIntent = PendingIntent.getActivity(
        context,
        notificationId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )

      val greetingTitle = "🎉 Happy Birthday, ${user.name}! 🎂"
      val shortSummary = "Jayanthi Matriculation Higher Secondary School warmly wishes you a blessed birthday!"
      val fullBlessingMessage = """
        Dear ${user.name} (${user.effectiveRoleTitle}),

        The Management, Principal, and faculty of Jayanthi Matriculation Higher Secondary School warmly congratulate and bless you on your birthday!

        May this year bring immense joy, good health, and success in all your endeavors.
        Motto: Duty, Discipline, Dignity

        — Jayanthi Matriculation Higher Secondary School, Tiruppur
      """.trimIndent()

      val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.school_logo)
        .setContentTitle(greetingTitle)
        .setContentText(shortSummary)
        .setStyle(
          NotificationCompat.BigTextStyle()
            .bigText(fullBlessingMessage)
            .setBigContentTitle(greetingTitle)
            .setSummaryText("JMHSS Birthday Celebration")
        )
        .setColor(0xFF800020.toInt())
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_EVENT)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)

      val notificationManager = NotificationManagerCompat.from(context)
      notificationManager.notify(notificationId, notificationBuilder.build())

      markAsNotifiedToday(context, user.id)
      Log.d("BirthdayNotification", "User birthday notification posted for ${user.name}")
      true
    } catch (e: Exception) {
      Log.e("BirthdayNotification", "Error posting user birthday notification: ${e.message}", e)
      false
    }
  }
}
