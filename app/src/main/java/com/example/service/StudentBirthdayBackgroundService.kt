package com.example.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.example.data.model.Student
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Background Service and Firestore Trigger that continuously monitors
 * student records in the database, identifies students celebrating their birthday today,
 * and delivers personalized push notifications to the parent's device.
 */
class StudentBirthdayBackgroundService : Service() {

  private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
  private var firestoreListener: ListenerRegistration? = null

  companion object {
    private const val TAG = "BirthdayService"
    const val ACTION_CHECK_BIRTHDAYS = "com.example.action.CHECK_BIRTHDAYS"
    const val EXTRA_PARENT_PHONE = "EXTRA_PARENT_PHONE"
    const val EXTRA_PARENT_ID = "EXTRA_PARENT_ID"

    fun startService(context: Context, parentPhone: String = "", parentId: String = "") {
      try {
        val intent = Intent(context, StudentBirthdayBackgroundService::class.java).apply {
          action = ACTION_CHECK_BIRTHDAYS
          putExtra(EXTRA_PARENT_PHONE, parentPhone)
          putExtra(EXTRA_PARENT_ID, parentId)
        }
        context.startService(intent)
      } catch (e: Exception) {
        Log.w(TAG, "Could not start background service: ${e.message}")
      }
    }

    /**
     * Directly triggers an immediate check and dispatches birthday push notifications
     * for any student whose birthday matches today.
     */
    fun triggerImmediateCheck(context: Context, force: Boolean = false) {
      try {
        val todayMmDd = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
        val initialStudents = com.example.data.repository.SchoolRepository.createInitialStudents()
        val birthdays = BirthdayNotificationHelper.identifyBirthdaysForToday(initialStudents, todayMmDd)
        for (student in birthdays) {
          BirthdayNotificationHelper.sendBirthdayPushNotification(
            context = context,
            student = student,
            parentName = student.parentName.ifEmpty { "Respected Parent" },
            forceResend = force
          )
        }
      } catch (e: Exception) {
        Log.w(TAG, "triggerImmediateCheck error: ${e.message}")
      }
    }
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onCreate() {
    super.onCreate()
    BirthdayNotificationHelper.ensureNotificationChannel(applicationContext)
    Log.d(TAG, "StudentBirthdayBackgroundService created")
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    val parentPhone = intent?.getStringExtra(EXTRA_PARENT_PHONE) ?: ""
    val parentId = intent?.getStringExtra(EXTRA_PARENT_ID) ?: ""

    // 1. Setup real-time Firestore trigger
    attachFirestoreBirthdayTrigger(parentPhone, parentId)

    // 2. Perform immediate background scan upon service start
    serviceScope.launch {
      scanAndProcessBirthdays(parentPhone, parentId)
    }

    // 3. Start recurring periodic background scan (runs every 4 hours or on date change)
    startPeriodicBirthdayChecker(parentPhone, parentId)

    return START_STICKY
  }

  /**
   * Performs an immediate or scheduled scan of student records to detect birthdays today
   * and trigger personalized push notifications.
   */
  private fun scanAndProcessBirthdays(targetParentPhone: String, targetParentId: String) {
    try {
      val firestore = FirebaseFirestore.getInstance()
      firestore.collection("students").get()
        .addOnSuccessListener { querySnapshot ->
          val students = if (querySnapshot != null && !querySnapshot.isEmpty) {
            querySnapshot.documents.mapNotNull { doc ->
              try {
                doc.toObject(Student::class.java)?.copy(id = doc.id)
              } catch (_: Exception) {
                null
              }
            }
          } else {
            com.example.data.repository.SchoolRepository.createInitialStudents()
          }
          processStudentBirthdays(students, targetParentPhone, targetParentId)
        }
        .addOnFailureListener {
          val fallback = com.example.data.repository.SchoolRepository.createInitialStudents()
          processStudentBirthdays(fallback, targetParentPhone, targetParentId)
        }
    } catch (e: Exception) {
      Log.w(TAG, "scanAndProcessBirthdays exception: ${e.message}")
      val fallback = com.example.data.repository.SchoolRepository.createInitialStudents()
      processStudentBirthdays(fallback, targetParentPhone, targetParentId)
    }
  }

  /**
   * Attaches a real-time Firestore listener to the 'students' collection.
   * Whenever student data is synchronized or modified, it detects birthdays.
   */
  private fun attachFirestoreBirthdayTrigger(targetParentPhone: String, targetParentId: String) {
    try {
      val firestore = FirebaseFirestore.getInstance()
      firestoreListener?.remove()

      firestoreListener = firestore.collection("students")
        .addSnapshotListener { snapshots, error ->
          if (error != null) {
            Log.w(TAG, "Firestore birthday snapshot listener encountered error: ${error.message}")
            return@addSnapshotListener
          }

          if (snapshots != null && !snapshots.isEmpty) {
            val studentList = snapshots.documents.mapNotNull { doc ->
              try {
                doc.toObject(Student::class.java)?.copy(id = doc.id)
              } catch (_: Exception) {
                null
              }
            }
            processStudentBirthdays(studentList, targetParentPhone, targetParentId)
          }
        }
      Log.d(TAG, "Real-time Firestore birthday trigger active on collection 'students'")
    } catch (e: Exception) {
      Log.w(TAG, "Could not initialize Firestore listener (using local repository triggers): ${e.message}")
    }
  }

  /**
   * Periodic Coroutine background job to inspect birthdays regularly.
   */
  private fun startPeriodicBirthdayChecker(targetParentPhone: String, targetParentId: String) {
    serviceScope.launch {
      while (isActive) {
        delay(4 * 60 * 60 * 1000L)
        scanAndProcessBirthdays(targetParentPhone, targetParentId)
      }
    }
  }

  /**
   * Identifies birthday matches and dispatches push notifications.
   */
  private fun processStudentBirthdays(
    students: List<Student>,
    filterParentPhone: String,
    filterParentId: String
  ) {
    val todayMmDd = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
    val birthdayStudents = BirthdayNotificationHelper.identifyBirthdaysForToday(students, todayMmDd)

    for (student in birthdayStudents) {
      val isMatchingParent = filterParentPhone.isEmpty() ||
          student.parentPhone == filterParentPhone ||
          filterParentId.isEmpty()

      if (isMatchingParent) {
        val parentName = student.parentName.ifEmpty { "Respected Parent" }
        BirthdayNotificationHelper.sendBirthdayPushNotification(
          context = applicationContext,
          student = student,
          parentName = parentName,
          forceResend = false
        )
      }
    }
  }

  override fun onDestroy() {
    firestoreListener?.remove()
    serviceScope.cancel()
    super.onDestroy()
    Log.d(TAG, "StudentBirthdayBackgroundService destroyed")
  }
}
