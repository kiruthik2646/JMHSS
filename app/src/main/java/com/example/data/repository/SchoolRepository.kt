package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ChildRegistrationData
import com.example.data.model.AccountStatus
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.ExamMark
import com.example.data.model.LeaveApplication
import com.example.data.model.LeaveStatus
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VanRoute
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.service.BirthdayNotificationHelper
import com.example.service.BusGeofenceNotificationHelper
import com.example.service.StudentBirthdayBackgroundService
import com.example.data.model.TiruppurTransportLocations
import com.example.data.model.VanStopCoordinate
import com.example.data.local.CachedTripEvent
import com.example.data.local.SchoolDatabase
import com.example.util.NetworkConnectivityHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SchoolRepository(
  private val context: Context,
  val isDemoMode: Boolean = BuildConfig.IS_DEMO_MODE
) {

  val databaseRegion: String = "asia-south1 (Mumbai / South India - Nearest Datacenter to Tiruppur, Tamil Nadu)"
  val databaseLatency: String = "< 25ms"
  private val initializedSyncCollections = mutableSetOf<String>()

  // Dynamic Bus Names collected from Driver Logins, Principal renames/additions, and Registered Fleet
  private val _allActiveBusNames = MutableStateFlow<List<String>>(emptyList())
  val allActiveBusNames: StateFlow<List<String>> = _allActiveBusNames.asStateFlow()

  private val firestoreDb: FirebaseFirestore? by lazy {
    try {
      val dbId = context.getString(R.string.firestore_database_id)
      Log.i("SchoolRepository", "Connecting to Firestore in India / Tamil Nadu datacenter: $databaseRegion")
      FirebaseFirestore.getInstance(dbId)
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Firestore DB not configured or unavailable: ${e.message}")
      null
    }
  }

  // Room Database & Local Offline Caching
  private val repositoryScope = CoroutineScope(Dispatchers.IO)
  val database: SchoolDatabase = SchoolDatabase.getDatabase(context)
  val tripEventDao = database.tripEventDao()

  // Offline Room queue state (monitored via NetworkConnectivityHelper)
  private val _isOfflineMode = MutableStateFlow<Boolean>(false)
  val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

  val cachedTripEvents: Flow<List<CachedTripEvent>> = tripEventDao.getAllEventsFlow()
  val unsyncedEvents: Flow<List<CachedTripEvent>> = tripEventDao.getUnsyncedEventsFlow()
  val pendingSyncCount: Flow<Int> = tripEventDao.getUnsyncedCountFlow()

  fun setOfflineMode(offline: Boolean) {
    _isOfflineMode.value = offline
    if (!offline) {
      addNotification("📶 Back Online! Triggering cloud sync for queued trip events...")
      syncPendingOfflineEvents()
    } else {
      addNotification("⚠️ Offline Mode: Driver trip events will cache locally in Room SQLite database.")
    }
  }

  fun isDeviceOnline(): Boolean {
    if (_isOfflineMode.value) return false
    return NetworkConnectivityHelper.isOnline(context)
  }

  // Active language
  private val _currentLanguage = MutableStateFlow<AppLanguage>(AppLanguage.ENGLISH)
  val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

  fun setLanguage(lang: AppLanguage) {
    _currentLanguage.value = lang
    _currentUser.value?.let { user ->
      val updated = user.copy(language = lang.code)
      _currentUser.value = updated
      _allUsers.value = _allUsers.value.map { if (it.id == user.id) updated else it }
    }
    saveLocalState()
  }

  // Active user session (null when unauthenticated)
  private val _currentUser = MutableStateFlow<UserProfile?>(null)
  val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

  fun signOut() {
    _currentUser.value = null
    addNotification("Signed out of school portal.")
    saveLocalState()
  }

  // All registered users (for Principal management)
  private val _allUsers = MutableStateFlow<List<UserProfile>>(emptyList())
  val allUsers: StateFlow<List<UserProfile>> = _allUsers.asStateFlow()

  // Students in school
  private val _students = MutableStateFlow<List<Student>>(emptyList())
  val students: StateFlow<List<Student>> = _students.asStateFlow()

  // Attendance Records
  private val _attendanceRecords = MutableStateFlow<List<AttendanceRecord>>(emptyList())
  val attendanceRecords: StateFlow<List<AttendanceRecord>> = _attendanceRecords.asStateFlow()

  // Exam marks
  private val _examMarks = MutableStateFlow<List<ExamMark>>(emptyList())
  val examMarks: StateFlow<List<ExamMark>> = _examMarks.asStateFlow()

  // Leave Applications
  private val _leaves = MutableStateFlow<List<LeaveApplication>>(emptyList())
  val leaves: StateFlow<List<LeaveApplication>> = _leaves.asStateFlow()

  // Van Routes
  private val _vanRoutes = MutableStateFlow<List<VanRoute>>(emptyList())
  val vanRoutes: StateFlow<List<VanRoute>> = _vanRoutes.asStateFlow()

  // Notices & Circulars
  private val _notices = MutableStateFlow<List<SchoolNotice>>(emptyList())
  val notices: StateFlow<List<SchoolNotice>> = _notices.asStateFlow()

  // Homework & Assignments
  private val _homework = MutableStateFlow<List<com.example.data.model.HomeworkAssignment>>(emptyList())
  val homework: StateFlow<List<com.example.data.model.HomeworkAssignment>> = _homework.asStateFlow()

  // Digital Progress Reports with Qualitative Feedback
  private val _progressReports = MutableStateFlow<List<com.example.data.model.DigitalProgressReport>>(emptyList())
  val progressReports: StateFlow<List<com.example.data.model.DigitalProgressReport>> = _progressReports.asStateFlow()

  // Upcoming Exam Schedules
  private val _examSchedules = MutableStateFlow<List<com.example.data.model.ExamScheduleItem>>(emptyList())
  val examSchedules: StateFlow<List<com.example.data.model.ExamScheduleItem>> = _examSchedules.asStateFlow()

  // Internal Messaging & Grade Announcements
  private val _gradeAnnouncements = MutableStateFlow<List<com.example.data.model.GradeAnnouncement>>(emptyList())
  val gradeAnnouncements: StateFlow<List<com.example.data.model.GradeAnnouncement>> = _gradeAnnouncements.asStateFlow()

  // School Staff & Teachers Contact Directory
  private val _staffContacts = MutableStateFlow<List<com.example.data.model.StaffContact>>(emptyList())
  val staffContacts: StateFlow<List<com.example.data.model.StaffContact>> = _staffContacts.asStateFlow()

  // Class Timetable & Period Schedule
  private val _timetableEntries = MutableStateFlow<List<com.example.data.model.TimetableEntry>>(emptyList())
  val timetableEntries: StateFlow<List<com.example.data.model.TimetableEntry>> = _timetableEntries.asStateFlow()

  // Parent-Teacher Direct Messaging
  private val _messageThreads = MutableStateFlow<List<com.example.data.model.DirectMessageThread>>(emptyList())
  val messageThreads: StateFlow<List<com.example.data.model.DirectMessageThread>> = _messageThreads.asStateFlow()

  private val _messagesByThread = MutableStateFlow<Map<String, List<com.example.data.model.DirectMessage>>>(emptyMap())
  val messagesByThread: StateFlow<Map<String, List<com.example.data.model.DirectMessage>>> = _messagesByThread.asStateFlow()

  private val attachedMessageListeners = mutableSetOf<String>()

  // Alerts & Notifications list (for toast / in-app notification center)
  private val _notifications = MutableStateFlow<List<String>>(
    listOf("Welcome to Jayanthi Matriculation Higher Secondary School (Tirupur - 5).")
  )
  val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

  // Account Creation Audit Logs (Real Institution Registration Log)
  private val _accountCreationLogs = MutableStateFlow<List<com.example.data.model.AccountCreationLog>>(emptyList())
  val accountCreationLogs: StateFlow<List<com.example.data.model.AccountCreationLog>> = _accountCreationLogs.asStateFlow()

  // Teacher Attendance Tracker (Total Teachers Present KPI)
  private val _teacherAttendance = MutableStateFlow<Map<String, Boolean>>(emptyMap())
  val teacherAttendance: StateFlow<Map<String, Boolean>> = _teacherAttendance.asStateFlow()

  // Automatic Data Backup Preferences & State
  private val backupPrefs by lazy {
    context.getSharedPreferences("jmhss_backup_prefs", Context.MODE_PRIVATE)
  }
  private val _autoBackupEnabled = MutableStateFlow(true)
  val autoBackupEnabled: StateFlow<Boolean> = _autoBackupEnabled.asStateFlow()

  private val _lastBackupTimestamp = MutableStateFlow("Just synced")
  val lastBackupTimestamp: StateFlow<String> = _lastBackupTimestamp.asStateFlow()

  private val _backupSnapshotCount = MutableStateFlow(1)
  val backupSnapshotCount: StateFlow<Int> = _backupSnapshotCount.asStateFlow()

  fun toggleTeacherAttendance(teacherId: String) {
    val current = _teacherAttendance.value
    val currentStatus = current[teacherId] ?: true
    _teacherAttendance.value = current + (teacherId to !currentStatus)
    addNotification("Faculty attendance status updated.")
    saveLocalState()
  }

  init {
    try {
      _autoBackupEnabled.value = backupPrefs.getBoolean("auto_backup_enabled", true)
      _lastBackupTimestamp.value = backupPrefs.getString("last_backup_time", null)
        ?: SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
      _backupSnapshotCount.value = backupPrefs.getInt("backup_snapshot_count", 1)
    } catch (_: Exception) {}

    val restored = loadLocalState()
    if (!restored && isDemoMode) {
      seedDemoTiruppurData()
      saveLocalState()
    }

    BirthdayNotificationHelper.ensureNotificationChannel(context)
    BusGeofenceNotificationHelper.ensureNotificationChannel(context)
    setupFirestoreBirthdayTrigger()
    setupFirestoreBusLocationListener()
    setupFirestoreRealtimeSync()
    NetworkConnectivityHelper.registerNetworkCallback(
      context = context,
      onNetworkAvailable = {
        if (!_isOfflineMode.value) {
          syncPendingOfflineEvents()
          if (_autoBackupEnabled.value) {
            performAutomaticBackup(manualTrigger = false, reason = "Auto-sync on reconnect")
          }
        }
      },
      onNetworkLost = {
        addNotification("📶 Network disconnected: Driver trip events will cache offline in Room.")
      }
    )
  }

  fun setAutoBackupEnabled(enabled: Boolean) {
    _autoBackupEnabled.value = enabled
    try {
      backupPrefs.edit().putBoolean("auto_backup_enabled", enabled).apply()
    } catch (_: Exception) {}
    if (enabled) {
      performAutomaticBackup(manualTrigger = false, reason = "Auto-backup enabled")
    }
  }

  fun performAutomaticBackup(manualTrigger: Boolean = false, reason: String = "Auto Backup"): Boolean {
    return try {
      val nowStr = SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault()).format(Date())
      val nextCount = _backupSnapshotCount.value + 1
      _lastBackupTimestamp.value = nowStr
      _backupSnapshotCount.value = nextCount
      backupPrefs.edit()
        .putString("last_backup_time", nowStr)
        .putInt("backup_snapshot_count", nextCount)
        .apply()

      val fullJson = serializeStateToJson()
      try {
        File(context.filesDir, backupSnapshotFileName).writeText(fullJson.toString())
      } catch (_: Exception) {}

      val snapshot = mapOf(
        "timestamp" to System.currentTimeMillis(),
        "formattedTime" to nowStr,
        "reason" to reason,
        "isDemoMode" to isDemoMode,
        "studentsCount" to _students.value.size,
        "attendanceCount" to _attendanceRecords.value.size,
        "marksCount" to _examMarks.value.size,
        "leavesCount" to _leaves.value.size,
        "vanRoutesCount" to _vanRoutes.value.size,
        "noticesCount" to _notices.value.size,
        "region" to databaseRegion
      )
      try {
        firestoreDb?.collection("school_backups")?.document("latest_snapshot")?.set(snapshot)
      } catch (_: Exception) {}

      if (manualTrigger) {
        addNotification("☁️ Cloud & Local Auto-Backup completed at $nowStr (${_students.value.size} student records secured).")
      }
      true
    } catch (_: Exception) {
      false
    }
  }

  fun restoreLatestBackup(): Boolean {
    return try {
      val backupFile = File(context.filesDir, backupSnapshotFileName)
      if (!backupFile.exists()) {
        addNotification("No local backup snapshot found yet. Tap 'Back Up Now' to create one.")
        return false
      }
      val jsonText = backupFile.readText()
      if (restoreStateFromJson(JSONObject(jsonText))) {
        saveLocalState()
        addNotification("♻️ Snapshot restored (${_students.value.size} students, ${_vanRoutes.value.size} vans, ${_attendanceRecords.value.size} attendance logs).")
        true
      } else {
        false
      }
    } catch (_: Exception) {
      false
    }
  }

  fun sendEmergencyNotification(title: String, message: String) {
    val sender = _currentUser.value
    val senderName = sender?.name?.ifBlank { "Principal, JMHSS" } ?: "Principal, JMHSS"
    val senderRole = sender?.userRole ?: UserRole.PRINCIPAL
    val cleanTitle = title.trim().ifBlank { "Urgent School Alert" }
    val cleanMessage = message.trim()
    if (cleanMessage.isBlank()) return

    publishNotice(
      title = "🚨 EMERGENCY: $cleanTitle",
      content = cleanMessage,
      category = NoticeCategory.CIRCULAR,
      targetAudience = "ALL",
      targetClasses = listOf("All")
    )
    publishGradeAnnouncement(
      title = "🚨 EMERGENCY: $cleanTitle",
      message = cleanMessage,
      targetGrade = "All",
      targetSection = "All",
      priority = com.example.data.model.MessagePriority.URGENT,
      senderName = senderName,
      senderRole = senderRole
    )
    addNotification("🚨 EMERGENCY BROADCAST SENT: $cleanTitle — $cleanMessage")
    try {
      com.example.service.JmhssFirebaseMessagingService.sendEmergencyPushNotification(
        context = context,
        title = cleanTitle,
        message = cleanMessage,
        senderName = senderName
      )
    } catch (_: Exception) {}
    if (_autoBackupEnabled.value) {
      performAutomaticBackup(manualTrigger = false, reason = "Emergency Notice")
    }
  }

  fun computeMonthlyAttendancePercentage(studentId: String): Float {
    val studentRecords = _attendanceRecords.value.filter { it.studentId == studentId }
    if (studentRecords.isEmpty()) {
      return _students.value.firstOrNull { it.id == studentId }?.attendanceRate ?: 0f
    }
    val recordedPresent = studentRecords.count {
      it.attendanceStatus == AttendanceStatus.PRESENT || it.attendanceStatus == AttendanceStatus.LATE
    }
    return ((recordedPresent.toFloat() / studentRecords.size) * 1000f).toInt() / 10f
  }

  fun addNotification(message: String) {
    val updated = listOf(message) + _notifications.value
    _notifications.value = updated.take(20)
  }

  fun registerAccount(
    name: String,
    phone: String,
    email: String,
    admissionNo: String,
    requestedRole: UserRole,
    assignedClass: String = "",
    language: AppLanguage = _currentLanguage.value,
    children: List<ChildRegistrationData> = emptyList(),
    driverVanDetails: String = "",
    classTeacherFor: String = "",
    subjectSpecialization: String = "",
    subjectClasses: List<String> = emptyList(),
    customRole: String = "",
    dob: String = "",
    usesSchoolVan: Boolean = false,
    vanName: String = "",
    isAlsoParent: Boolean = false,
    classSubjectsMap: Map<String, String> = emptyMap()
  ): Boolean {
    val newId = UUID.randomUUID().toString()
    val isPrincipalRequested = requestedRole == UserRole.PRINCIPAL || customRole.contains("Principal", ignoreCase = true)
    val isCorrespondentRequested = requestedRole == UserRole.CORRESPONDENT || customRole.contains("Correspondent", ignoreCase = true)

    if (isPrincipalRequested && _allUsers.value.any { it.userRole == UserRole.PRINCIPAL || it.customRoleTitle.contains("Principal", ignoreCase = true) }) {
      addNotification("Registration rejected: A Principal account already exists for Jayanthi Matriculation Higher Secondary School. Only one Principal is permitted.")
      return false
    }
    if (isCorrespondentRequested && _allUsers.value.any { it.userRole == UserRole.CORRESPONDENT || it.customRoleTitle.contains("Correspondent", ignoreCase = true) }) {
      addNotification("Registration rejected: A School Correspondent account already exists for Jayanthi Matriculation Higher Secondary School. Only one Correspondent is permitted.")
      return false
    }
    val isAutoApproved = (isPrincipalRequested && _allUsers.value.none { it.userRole == UserRole.PRINCIPAL }) ||
        (isCorrespondentRequested && _allUsers.value.none { it.userRole == UserRole.CORRESPONDENT })


    val registeredStudentIds = mutableListOf<String>()

    // If parent supplied children details or faculty/driver also registered as parent
    if ((requestedRole == UserRole.PARENT || isAlsoParent) && children.isNotEmpty()) {
      children.forEachIndexed { index, childData ->
        val cleanAdm = childData.admissionNo.trim().ifBlank { "ADM-${System.currentTimeMillis().toString().takeLast(5)}-${index + 1}" }
        val cleanVanName = childData.vanName.trim()
        val matchedRoute = if (childData.usesSchoolVan && cleanVanName.isNotBlank()) {
          _vanRoutes.value.firstOrNull {
            it.id.equals(cleanVanName, ignoreCase = true) ||
            it.busName.equals(cleanVanName, ignoreCase = true) ||
            it.displayBusName.equals(cleanVanName, ignoreCase = true) ||
            it.routeNumber.equals(cleanVanName, ignoreCase = true) ||
            it.routeName.contains(cleanVanName, ignoreCase = true)
          }
        } else null

        val newStudent = Student(
          id = "stud-reg-${newId.take(6)}-$index",
          admissionNo = cleanAdm,
          name = childData.name.trim().ifBlank { "Student ${index + 1}" },
          grade = childData.grade.trim().ifBlank { "10" },
          section = childData.section.trim().ifBlank { "A" },
          dob = childData.dob.trim(),
          gender = childData.gender.trim().ifBlank { "Male" },
          parentPhone = phone.trim(),
          parentName = name.trim(),
          vanRouteId = if (childData.usesSchoolVan) (matchedRoute?.id ?: cleanVanName) else "",
          vanStop = if (childData.usesSchoolVan) childData.vanStop.trim() else "",
          rollNo = _students.value.size + index + 1,
          isPresentToday = false,
          attendanceRate = 0f,
          usesSchoolVan = childData.usesSchoolVan,
          vanName = if (childData.usesSchoolVan) cleanVanName else ""
        )
        registeredStudentIds.add(newStudent.id)
        _students.value = _students.value + newStudent
        try {
          firestoreDb?.collection("students")?.document(newStudent.id)?.set(newStudent)
        } catch (_: Exception) {}

        if (childData.usesSchoolVan && cleanVanName.isNotBlank()) {
          val currentBuses = _allActiveBusNames.value.toMutableList()
          if (!currentBuses.any { it.equals(cleanVanName, ignoreCase = true) }) {
            currentBuses.add(0, cleanVanName)
            _allActiveBusNames.value = currentBuses
          }
        }
      }
      checkAndSendBirthdayNotification(studentId = null, forceResend = false)
    }

    // If driver supplied van name or number during registration
    var driverRouteId = ""
    if (requestedRole == UserRole.DRIVER && driverVanDetails.isNotBlank()) {
      driverRouteId = "route-driver-${newId.take(6)}"
      val cleanDriverBus = driverVanDetails.trim()
      val customRoute = VanRoute(
        id = driverRouteId,
        routeNumber = cleanDriverBus.take(15),
        routeName = cleanDriverBus,
        busName = cleanDriverBus,
        driverId = newId,
        driverName = name.trim(),
        driverPhone = phone.trim(),
        vehicleNumber = cleanDriverBus,
        isActive = false,
        currentLat = 11.0545,
        currentLng = 77.3482,
        speedKmh = 0,
        nextStop = "JMHSS Campus Depot",
        stops = listOf("Jayanthi Gardens", "Arulpuram Bus Stop", "Palladam Road Junction", "JMHSS Campus"),
        studentsOnBoard = emptyList(),
        currentStopIndex = 0,
        isArrivedAtSchool = false
      )
      _vanRoutes.value = _vanRoutes.value + customRoute
      syncBusLocationToFirestore(customRoute)
    }

    val linkedIds = if (requestedRole == UserRole.PARENT || isAlsoParent) {
      if (registeredStudentIds.isNotEmpty()) {
        registeredStudentIds
      } else if (admissionNo.isNotBlank()) {
        _students.value.filter { it.admissionNo.equals(admissionNo.trim(), ignoreCase = true) }.map { it.id }
      } else emptyList()
    } else emptyList()

    val combinedClasses = mutableListOf<String>()
    if (classTeacherFor.isNotBlank()) combinedClasses.add(classTeacherFor)
    if (assignedClass.isNotBlank() && !combinedClasses.contains(assignedClass)) combinedClasses.add(assignedClass)
    subjectClasses.forEach { if (!combinedClasses.contains(it)) combinedClasses.add(it) }

    val newProfile = UserProfile(
      id = newId,
      name = name.trim(),
      phone = phone.trim(),
      email = email.trim(),
      dob = dob.trim(),
      admissionNo = admissionNo.trim(),
      role = requestedRole.name,
      status = if (isAutoApproved) AccountStatus.APPROVED.name else AccountStatus.PENDING.name,
      linkedStudentIds = linkedIds,
      assignedClasses = combinedClasses,
      assignedRouteId = if (requestedRole == UserRole.DRIVER) driverRouteId else "",
      usesSchoolVan = usesSchoolVan,
      vanName = if (requestedRole == UserRole.DRIVER) driverVanDetails.trim() else vanName.trim(),
      language = language.code,
      classTeacherFor = classTeacherFor.trim(),
      subjectSpecialization = subjectSpecialization.trim(),
      subjectClasses = subjectClasses,
      isAlsoParent = isAlsoParent,
      classSubjectsMap = classSubjectsMap,
      customRoleTitle = customRole.trim(),
      permissions = when (requestedRole) {
        UserRole.TEACHER -> listOf("HOMEWORK_WRITE", "CIRCULAR_WRITE", "ATTENDANCE_WRITE")
        UserRole.DRIVER -> listOf("BUS_MANAGE")
        UserRole.MANAGEMENT -> listOf("CIRCULAR_WRITE", "BUS_MANAGE", "STUDENT_MANAGE")
        UserRole.PRINCIPAL, UserRole.CORRESPONDENT -> listOf("HOMEWORK_WRITE", "CIRCULAR_WRITE", "ATTENDANCE_WRITE", "BUS_MANAGE", "STUDENT_MANAGE", "ADMIN_ACCESS")
        else -> emptyList()
      }
    )

    if (requestedRole == UserRole.TEACHER) {
      _teacherAttendance.value = _teacherAttendance.value + (newId to true)
    }

    _currentLanguage.value = language
    _allUsers.value = _allUsers.value + newProfile
    _currentUser.value = newProfile

    rebuildStaffContacts(persistToCloud = true)

    if (requestedRole == UserRole.DRIVER && driverVanDetails.isNotBlank()) {
      recordDriverLoginBusName(newProfile.id, driverVanDetails)
    }

    // Check user birthday on registration
    if (newProfile.isBirthdayToday()) {
      com.example.service.BirthdayNotificationHelper.sendUserBirthdayPushNotification(context, newProfile, forceResend = true)
    }

    // Log this account creation to the institutional audit log
    val logEntry = com.example.data.model.AccountCreationLog(
      id = "log-${UUID.randomUUID().toString().take(8)}",
      timestamp = System.currentTimeMillis(),
      formattedDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date()),
      name = name.trim(),
      phone = phone.trim(),
      email = email.trim(),
      role = requestedRole.name,
      admissionNo = admissionNo.trim(),
      details = when (requestedRole) {
        UserRole.PARENT -> "Parent account • ${children.size} child(ren) registered (${children.joinToString { "${it.name} (${it.grade}-${it.section})" }})"
        UserRole.TEACHER -> "Teacher account • Class Teacher: ${classTeacherFor.ifBlank { "None" }}, Subj: ${subjectSpecialization.ifBlank { "Configured per class" }}"
        UserRole.DRIVER -> "Transport fleet account • Van: ${driverVanDetails.trim()}"
        UserRole.PRINCIPAL -> "Institutional Head Account (${name.trim()})"
        UserRole.CORRESPONDENT -> "School Correspondent & Trustee (${name.trim()})"
        UserRole.MANAGEMENT -> "School Administrative Office Staff (${name.trim()})"
      },
      status = if (isAutoApproved) "APPROVED (Institutional Head)" else "PENDING_APPROVAL"
    )
    _accountCreationLogs.value = listOf(logEntry) + _accountCreationLogs.value

    addNotification(if (isAutoApproved) "Welcome! Institutional ${requestedRole.displayName} account registered and activated." else "Registration submitted. Sent to Principal for approval.")

    // Push to Firestore if configured
    try {
      firestoreDb?.collection("users")?.document(newId)?.set(newProfile)
      firestoreDb?.collection("account_creation_logs")?.document(logEntry.id)?.set(logEntry)
    } catch (e: Exception) {
      Log.e("SchoolRepository", "Firestore write error: ${e.message}")
    }
    saveLocalState()
    return true
  }

  fun loginWithIdentifier(identifier: String, role: UserRole, enteredBusName: String = ""): Boolean {
    val clean = identifier.trim()
    if (clean.isBlank()) {
      addNotification("Please enter your Registered Name, Phone number, Email, or Admission Number.")
      return false
    }
    val cleanNoSpaces = clean.replace(" ", "").replace("-", "")
    val matched = _allUsers.value.firstOrNull { user ->
      val userAdm = user.admissionNo.trim().replace("-", "")
      val userPhone = user.phone.trim().replace(" ", "").replace("-", "")
      val userEmail = user.email.trim()
      val userName = user.name.trim()

      val idMatches = (userAdm.isNotBlank() && (userAdm.equals(cleanNoSpaces, ignoreCase = true) || userAdm.contains(cleanNoSpaces, ignoreCase = true))) ||
          (userEmail.isNotBlank() && userEmail.equals(clean, ignoreCase = true)) ||
          (userPhone.isNotBlank() && (userPhone.contains(cleanNoSpaces) || cleanNoSpaces.contains(userPhone))) ||
          (userName.isNotBlank() && (userName.equals(clean, ignoreCase = true) || userName.contains(clean, ignoreCase = true)))

      idMatches && (user.userRole == role)
    }

    if (matched != null) {
      _currentUser.value = matched
      _currentLanguage.value = matched.appLanguage
      // If driver logged in with a bus name, record it into active bus names and update profile/van route
      if (role == UserRole.DRIVER && enteredBusName.isNotBlank()) {
        recordDriverLoginBusName(matched.id, enteredBusName)
      }
      addNotification("Logged in as ${matched.name} (${matched.userRole.displayName})")
      if (role == UserRole.PARENT) {
        StudentBirthdayBackgroundService.startService(context, matched.phone, matched.id)
        checkAndSendBirthdayNotification(forceResend = false)
      }
      saveLocalState()
      return true
    }

    addNotification("Authentication failed: No registered ${role.displayName} account found matching '$clean'. Please check credentials or register in New Registration.")
    return false
  }

  fun loginWithGoogleEmail(email: String): UserProfile? {
    val cleanEmail = email.trim()
    if (cleanEmail.isBlank()) return null
    val matched = _allUsers.value.firstOrNull { user ->
      user.email.trim().equals(cleanEmail, ignoreCase = true)
    } ?: return null

    _currentUser.value = matched
    _currentLanguage.value = matched.appLanguage
    addNotification("Signed in via Google as ${matched.name} (${matched.userRole.displayName})")
    if (matched.userRole == UserRole.PARENT) {
      StudentBirthdayBackgroundService.startService(context, matched.phone, matched.id)
      checkAndSendBirthdayNotification(forceResend = false)
    }
    saveLocalState()
    return matched
  }

  fun updateDriverBusName(driverId: String, newBusName: String): Boolean {
    val cleanName = newBusName.trim()
    if (cleanName.isBlank()) return false
    recordDriverLoginBusName(driverId, cleanName)
    addNotification("Driver updated assigned Bus Name to '$cleanName' (synced to Parent Quick Select).")
    return true
  }

  /**
   * Records a bus name entered by a driver during login or registration,
   * adds it to the active bus list so parents can quick-select it, and updates the driver's route.
   */
  fun recordDriverLoginBusName(driverId: String, busName: String) {
    val cleanName = busName.trim()
    if (cleanName.isBlank()) return

    val currentBuses = _allActiveBusNames.value.toMutableList()
    if (!currentBuses.any { it.equals(cleanName, ignoreCase = true) }) {
      currentBuses.add(0, cleanName)
      _allActiveBusNames.value = currentBuses
    }

    val driverProfile = _allUsers.value.firstOrNull { it.id == driverId }
    var matchedAnyRoute = false
    var targetRouteId = driverProfile?.assignedRouteId.orEmpty()

    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.driverId == driverId ||
        (targetRouteId.isNotBlank() && route.id == targetRouteId) ||
        route.busName.equals(cleanName, ignoreCase = true) ||
        route.vehicleNumber.equals(cleanName, ignoreCase = true)
      ) {
        matchedAnyRoute = true
        targetRouteId = route.id
        val updated = route.copy(
          busName = cleanName,
          routeName = cleanName,
          driverId = driverId,
          driverName = driverProfile?.name ?: route.driverName,
          driverPhone = driverProfile?.phone ?: route.driverPhone
        )
        syncBusLocationToFirestore(updated)
        updated
      } else route
    }

    if (!matchedAnyRoute) {
      val newRouteId = "route-driver-${driverId.take(6)}"
      targetRouteId = newRouteId
      val newRoute = VanRoute(
        id = newRouteId,
        routeNumber = cleanName.take(15),
        routeName = cleanName,
        busName = cleanName,
        driverId = driverId,
        driverName = driverProfile?.name ?: "Driver",
        driverPhone = driverProfile?.phone ?: "",
        vehicleNumber = cleanName,
        isActive = false,
        currentLat = 11.0545,
        currentLng = 77.3482,
        speedKmh = 0,
        nextStop = "JMHSS Campus Depot",
        stops = listOf("Jayanthi Gardens", "Arulpuram Bus Stop", "Palladam Road Junction", "JMHSS Campus"),
        studentsOnBoard = emptyList(),
        currentStopIndex = 0,
        isArrivedAtSchool = false
      )
      _vanRoutes.value = _vanRoutes.value + newRoute
      syncBusLocationToFirestore(newRoute)
    }

    _allUsers.value = _allUsers.value.map { user ->
      if (user.id == driverId) {
        val u = user.copy(vanName = cleanName, assignedRouteId = targetRouteId)
        if (_currentUser.value?.id == driverId) _currentUser.value = u
        try { firestoreDb?.collection("users")?.document(u.id)?.set(u) } catch (_: Exception) {}
        u
      } else user
    }

    _students.value = _students.value.map { student ->
      if (student.usesSchoolVan && (student.vanName.equals(cleanName, ignoreCase = true) || student.vanRouteId.equals(cleanName, ignoreCase = true))) {
        val updatedStudent = student.copy(vanRouteId = targetRouteId, vanName = cleanName)
        try { firestoreDb?.collection("students")?.document(updatedStudent.id)?.set(updatedStudent) } catch (_: Exception) {}
        updatedStudent
      } else student
    }
    saveLocalState()
  }

  fun addVanRoute(
    busName: String,
    vehicleNumber: String,
    driverName: String = "",
    driverPhone: String = "",
    stops: List<String> = emptyList()
  ): VanRoute? {
    val cleanBus = busName.trim()
    if (cleanBus.isBlank()) return null
    val routeId = "route-${UUID.randomUUID().toString().take(8)}"
    val finalStops = if (stops.isNotEmpty()) stops else listOf("JMHSS Campus")
    val newRoute = VanRoute(
      id = routeId,
      routeNumber = cleanBus.take(15),
      routeName = cleanBus,
      busName = cleanBus,
      driverId = "",
      driverName = driverName.trim().ifBlank { "Assigned Driver" },
      driverPhone = driverPhone.trim(),
      vehicleNumber = vehicleNumber.trim().ifBlank { cleanBus },
      isActive = false,
      currentLat = 11.0545,
      currentLng = 77.3482,
      speedKmh = 0,
      nextStop = finalStops.firstOrNull() ?: "JMHSS Campus",
      stops = finalStops,
      studentsOnBoard = emptyList(),
      currentStopIndex = 0,
      isArrivedAtSchool = false
    )
    _vanRoutes.value = _vanRoutes.value + newRoute
    val currentBuses = _allActiveBusNames.value.toMutableList()
    if (!currentBuses.any { it.equals(cleanBus, ignoreCase = true) }) {
      currentBuses.add(0, cleanBus)
      _allActiveBusNames.value = currentBuses
    }
    syncBusLocationToFirestore(newRoute)
    addNotification("Added school van '$cleanBus' to live fleet.")
    saveLocalState()
    return newRoute
  }

  /**
   * Allows the Principal to rename / change the bus name for any driver's route.
   */
  fun updateBusNameByPrincipal(routeId: String, newBusName: String): Boolean {
    val clean = newBusName.trim()
    if (clean.isBlank()) return false

    var updatedRoute: VanRoute? = null
    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        val next = route.copy(busName = clean, routeName = clean)
        updatedRoute = next
        next
      } else route
    }

    val targetRoute = updatedRoute ?: return false
    val currentBuses = _allActiveBusNames.value.toMutableList()
    if (!currentBuses.any { it.equals(clean, ignoreCase = true) }) {
      currentBuses.add(0, clean)
      _allActiveBusNames.value = currentBuses
    }

    // Propagate renamed bus name to assigned driver profile and enrolled students
    _allUsers.value = _allUsers.value.map { user ->
      if (user.id == targetRoute.driverId || user.assignedRouteId == routeId) {
        val u = user.copy(vanName = clean)
        if (_currentUser.value?.id == user.id) _currentUser.value = u
        try { firestoreDb?.collection("users")?.document(u.id)?.set(u) } catch (_: Exception) {}
        u
      } else user
    }
    _students.value = _students.value.map { student ->
      if (student.vanRouteId == routeId && student.usesSchoolVan) {
        val s = student.copy(vanName = clean)
        try { firestoreDb?.collection("students")?.document(s.id)?.set(s) } catch (_: Exception) {}
        s
      } else student
    }

    syncBusLocationToFirestore(targetRoute)
    addNotification("Principal updated Bus Name to '$clean'.")
    saveLocalState()
    return true
  }

  /**
   * Allows a parent to change their child's transport (van name, stop, or switch to private commute).
   */
  fun updateStudentTransport(studentId: String, usesVan: Boolean, newVanName: String, newStop: String): Boolean {
    var found = false
    val cleanVan = newVanName.trim()
    val cleanStop = newStop.trim()
    _students.value = _students.value.map { student ->
      if (student.id == studentId || student.admissionNo == studentId) {
        found = true
        val matchedRoute = if (usesVan && cleanVan.isNotBlank()) {
          _vanRoutes.value.firstOrNull {
            it.id.equals(cleanVan, ignoreCase = true) ||
            it.busName.equals(cleanVan, ignoreCase = true) ||
            it.displayBusName.equals(cleanVan, ignoreCase = true) ||
            it.routeNumber.equals(cleanVan, ignoreCase = true) ||
            it.routeName.contains(cleanVan, ignoreCase = true)
          }
        } else null
        val updated = student.copy(
          usesSchoolVan = usesVan,
          vanRouteId = if (usesVan) (matchedRoute?.id ?: cleanVan) else "",
          vanName = if (usesVan) cleanVan else "",
          vanStop = if (usesVan) cleanStop.ifBlank { student.vanStop } else ""
        )
        try {
          firestoreDb?.collection("students")?.document(student.id)?.set(updated)
        } catch (_: Exception) {}
        updated
      } else student
    }

    if (found) {
      if (usesVan && cleanVan.isNotBlank()) {
        val currentBuses = _allActiveBusNames.value.toMutableList()
        if (!currentBuses.any { it.equals(cleanVan, ignoreCase = true) }) {
          currentBuses.add(0, cleanVan)
          _allActiveBusNames.value = currentBuses
        }
      }
      addNotification("Transport details updated for student.")
      saveLocalState()
    }
    return found
  }

  // --- Principal Management Functions ---
  fun approveRegistration(userId: String, assignedRole: UserRole? = null) {
    _allUsers.value = _allUsers.value.map { user ->
      if (user.id == userId) {
        val updated = user.copy(
          status = AccountStatus.APPROVED.name,
          role = assignedRole?.name ?: user.role
        )
        if (_currentUser.value?.id == userId) {
          _currentUser.value = updated
        }
        try {
          firestoreDb?.collection("users")?.document(userId)?.set(updated)
        } catch (_: Exception) {}
        updated
      } else user
    }
    rebuildStaffContacts(persistToCloud = true)
    addNotification("Account approval granted.")
    saveLocalState()
  }

  fun rejectRegistration(userId: String) {
    _allUsers.value = _allUsers.value.map { user ->
      if (user.id == userId) {
        val updated = user.copy(status = AccountStatus.REJECTED.name)
        if (_currentUser.value?.id == userId) {
          _currentUser.value = updated
        }
        try {
          firestoreDb?.collection("users")?.document(userId)?.set(updated)
        } catch (_: Exception) {}
        updated
      } else user
    }
    addNotification("Account registration declined.")
    saveLocalState()
  }

  // Allow Principal to change any user's role and assignments
  fun updateUserRole(
    userId: String,
    newRole: UserRole,
    classTeacherFor: String = "",
    subjectSpecialization: String = "",
    subjectClasses: List<String> = emptyList(),
    assignedRouteId: String = ""
  ) {
    _allUsers.value = _allUsers.value.map { user ->
      if (user.id == userId) {
        val combinedClasses = mutableListOf<String>()
        if (classTeacherFor.isNotBlank()) combinedClasses.add(classTeacherFor)
        subjectClasses.forEach { if (!combinedClasses.contains(it)) combinedClasses.add(it) }
        user.assignedClasses.forEach { if (!combinedClasses.contains(it)) combinedClasses.add(it) }

        val updated = user.copy(
          role = newRole.name,
          status = AccountStatus.APPROVED.name,
          classTeacherFor = if (newRole == UserRole.TEACHER) (if (classTeacherFor.isNotBlank()) classTeacherFor else user.classTeacherFor) else "",
          subjectSpecialization = if (subjectSpecialization.isNotBlank()) subjectSpecialization else if (newRole == UserRole.TEACHER) user.subjectSpecialization else "",
          subjectClasses = if (newRole == UserRole.TEACHER) (if (subjectClasses.isNotEmpty()) subjectClasses else user.subjectClasses) else emptyList(),
          assignedClasses = if (newRole == UserRole.TEACHER) (if (combinedClasses.isNotEmpty()) combinedClasses else user.assignedClasses) else emptyList(),
          assignedRouteId = if (newRole == UserRole.DRIVER) (if (assignedRouteId.isNotBlank()) assignedRouteId else user.assignedRouteId) else ""
        )
        if (_currentUser.value?.id == userId) {
          _currentUser.value = updated
        }
        try {
          firestoreDb?.collection("users")?.document(userId)?.set(updated)
        } catch (e: Exception) {
          Log.e("SchoolRepository", "Error updating role in Firestore: ${e.message}")
        }
        updated
      } else user
    }
    rebuildStaffContacts(persistToCloud = true)
    addNotification("Role updated to ${newRole.displayName} by Principal.")
    saveLocalState()
  }

  // --- Digital Progress Reports (Teacher generation & Parent viewing) ---
  fun generateProgressReport(report: com.example.data.model.DigitalProgressReport) {
    _progressReports.value = listOf(report) + _progressReports.value.filter { it.id != report.id }
    addNotification("Digital Progress Report published for ${report.studentName} (${report.gradeLetter})")
    try {
      firestoreDb?.collection("progress_reports")?.document(report.id)?.set(report)
    } catch (e: Exception) {
      Log.e("SchoolRepository", "Error writing progress report to Firestore: ${e.message}")
    }
    saveLocalState()
  }

  // --- Internal Messaging & Grade Level Announcements ---
  fun publishGradeAnnouncement(
    title: String,
    message: String,
    targetGrade: String,
    targetSection: String = "All",
    priority: com.example.data.model.MessagePriority = com.example.data.model.MessagePriority.NORMAL,
    senderName: String = "",
    senderRole: com.example.data.model.UserRole? = null
  ) {
    val sender = _currentUser.value
    val finalSenderName = if (senderName.isNotBlank()) senderName else (sender?.name ?: "JMHSS Faculty")
    val finalSenderRole = senderRole?.name ?: (sender?.userRole?.name ?: UserRole.TEACHER.name)
    val id = "ann-${System.currentTimeMillis()}"
    val announcement = com.example.data.model.GradeAnnouncement(
      id = id,
      title = title.trim(),
      message = message.trim(),
      senderName = finalSenderName,
      senderRole = finalSenderRole,
      senderId = sender?.id ?: "",
      targetGrade = targetGrade,
      targetSection = targetSection,
      priority = priority.name,
      dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
    )
    _gradeAnnouncements.value = listOf(announcement) + _gradeAnnouncements.value
    addNotification("Sent grade notice [${priority.name}] to Grade $targetGrade: $title")
    try {
      firestoreDb?.collection("grade_announcements")?.document(id)?.set(announcement)
    } catch (e: Exception) {
      Log.e("SchoolRepository", "Error saving grade announcement in Firestore: ${e.message}")
    }
    saveLocalState()
  }

  // --- Exam Schedules ---
  fun addExamSchedule(schedule: com.example.data.model.ExamScheduleItem) {
    _examSchedules.value = _examSchedules.value + schedule
    addNotification("Exam Schedule updated: ${schedule.subject} (${schedule.examDate})")
    try {
      firestoreDb?.collection("exam_schedules")?.document(schedule.id)?.set(schedule)
    } catch (e: Exception) {
      Log.e("SchoolRepository", "Error saving exam schedule in Firestore: ${e.message}")
    }
    saveLocalState()
  }

  // --- Leave Application Lifecycle ---
  fun submitLeaveApplication(
    student: Student,
    startDate: String,
    endDate: String,
    reason: String
  ) {
    val parent = _currentUser.value
    val newLeave = LeaveApplication(
      id = "leave-${System.currentTimeMillis()}",
      studentId = student.id,
      studentName = student.name,
      grade = student.grade,
      section = student.section,
      parentId = parent?.id ?: "",
      parentName = parent?.name ?: student.parentName.ifBlank { "Parent" },
      startDate = startDate,
      endDate = endDate,
      reason = reason,
      status = LeaveStatus.PENDING_TEACHER.name,
      appliedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
    )

    _leaves.value = listOf(newLeave) + _leaves.value
    addNotification("Leave application submitted for ${student.name}. Sent to Class Teacher.")

    try {
      firestoreDb?.collection("leaves")?.document(newLeave.id)?.set(newLeave)
    } catch (_: Exception) {}
    saveLocalState()
  }

  fun teacherReviewLeave(leaveId: String, approved: Boolean, remarks: String) {
    var updatedLeave: LeaveApplication? = null
    _leaves.value = _leaves.value.map { leave ->
      if (leave.id == leaveId) {
        val nextStatus = if (approved) LeaveStatus.PENDING_PRINCIPAL.name else LeaveStatus.REJECTED.name
        val u = leave.copy(status = nextStatus, teacherRemarks = remarks)
        updatedLeave = u
        u
      } else leave
    }
    updatedLeave?.let { l ->
      try {
        firestoreDb?.collection("leaves")?.document(l.id)?.set(l)
      } catch (_: Exception) {}
    }
    addNotification(
      if (approved) "Leave verified by Teacher. Escalated to Principal."
      else "Leave application declined by Teacher."
    )
    saveLocalState()
  }

  fun principalSanctionLeave(leaveId: String, approved: Boolean, remarks: String) {
    var updatedLeave: LeaveApplication? = null
    _leaves.value = _leaves.value.map { leave ->
      if (leave.id == leaveId) {
        val finalStatus = if (approved) LeaveStatus.APPROVED.name else LeaveStatus.REJECTED.name
        val u = leave.copy(status = finalStatus, principalRemarks = remarks)
        updatedLeave = u
        u
      } else leave
    }
    updatedLeave?.let { l ->
      try {
        firestoreDb?.collection("leaves")?.document(l.id)?.set(l)
      } catch (_: Exception) {}
    }
    addNotification(
      if (approved) "Leave officially sanctioned by Principal."
      else "Leave application declined by Principal."
    )
    saveLocalState()
  }

  // --- Attendance Management ---
  fun markAttendance(studentId: String, newStatus: AttendanceStatus, reason: String = "") {
    val student = _students.value.firstOrNull { it.id == studentId } ?: return
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val existing = _attendanceRecords.value.firstOrNull { it.studentId == studentId && it.date == today }
    val record = existing?.copy(status = newStatus.name, reason = reason)
      ?: AttendanceRecord(
        id = "att-${studentId}-$today",
        studentId = studentId,
        studentName = student.name,
        grade = student.grade,
        section = student.section,
        date = today,
        status = newStatus.name,
        reason = reason,
        markedByTeacherId = _currentUser.value?.id ?: "user-teacher-1"
      )

    _attendanceRecords.value = _attendanceRecords.value.filterNot { it.id == record.id } + record
    try {
      firestoreDb?.collection("attendance")?.document(record.id)?.set(record)
    } catch (_: Exception) {}

    val updatedMonthlyPct = computeMonthlyAttendancePercentage(studentId)

    // Update student's today status & monthly attendance rate
    _students.value = _students.value.map {
      if (it.id == studentId) {
        it.copy(
          isPresentToday = (newStatus == AttendanceStatus.PRESENT || newStatus == AttendanceStatus.LATE),
          attendanceRate = updatedMonthlyPct
        )
      } else it
    }

    // Dispatch Parent Push Notification immediately when attendance is marked
    try {
      com.example.service.JmhssFirebaseMessagingService.sendAttendancePushNotification(
        context = context,
        studentName = student.name,
        classSection = student.classSection,
        status = newStatus,
        reason = reason
      )
    } catch (_: Exception) {}

    addNotification("📲 Parent Notified: ${student.name} (${student.classSection}) marked ${newStatus.name} • Monthly: ${updatedMonthlyPct}%")
    if (_autoBackupEnabled.value) {
      performAutomaticBackup(manualTrigger = false, reason = "Attendance Update")
    }
    saveLocalState()
  }

  // --- Exam Marks Entry ---
  fun addExamMarks(
    studentId: String,
    examName: String,
    subjectMarks: Map<String, Int>
  ) {
    val student = _students.value.firstOrNull { it.id == studentId } ?: return
    val total = subjectMarks.values.sum()
    val max = subjectMarks.size * 100
    val percentage = if (max > 0) (total.toFloat() / max) * 100f else 0f
    val grade = when {
      percentage >= 90f -> "A+"
      percentage >= 80f -> "A"
      percentage >= 70f -> "B+"
      percentage >= 60f -> "B"
      percentage >= 50f -> "C"
      else -> "D"
    }

    val mark = ExamMark(
      id = "mark-${studentId}-${examName.replace(" ", "_")}",
      studentId = studentId,
      studentName = student.name,
      grade = student.grade,
      section = student.section,
      examName = examName,
      subjectMarks = subjectMarks,
      totalMarks = total,
      maxMarks = max,
      percentage = percentage,
      gradeLetter = grade
    )

    _examMarks.value = _examMarks.value.filterNot { it.id == mark.id } + mark
    try {
      firestoreDb?.collection("exam_marks")?.document(mark.id)?.set(mark)
    } catch (_: Exception) {}
    addNotification("Marks published for ${student.name} ($examName: $total/$max)")
    if (_autoBackupEnabled.value) {
      performAutomaticBackup(manualTrigger = false, reason = "Exam Marks Entry")
    }
    saveLocalState()
  }

  // --- Driver Transport Trip Lifecycle, Room Local Caching & Geofence Telemetry ---
  fun startTrip(routeId: String) {
    val newTripId = "trip-${System.currentTimeMillis()}"
    BusGeofenceNotificationHelper.clearTripAlerts(context)
    val isOnline = isDeviceOnline()

    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        val firstStopName = route.stops.firstOrNull() ?: "Jayanthi Gardens"
        val (firstLat, firstLng) = TiruppurTransportLocations.getCoordinatesForStop(firstStopName)
        val updated = route.copy(
          isActive = true,
          isArrivedAtSchool = false,
          currentStopIndex = 0,
          currentLat = firstLat,
          currentLng = firstLng,
          speedKmh = 28,
          tripId = newTripId,
          nextStop = route.stops.getOrNull(1) ?: "JMHSS Campus",
          lastUpdated = System.currentTimeMillis()
        )

        // Cache event locally in Room
        val event = CachedTripEvent(
          eventType = "START_TRIP",
          routeId = updated.id,
          routeNumber = updated.routeNumber,
          vehicleNumber = updated.vehicleNumber,
          driverId = updated.driverId,
          driverName = updated.driverName,
          latitude = updated.currentLat,
          longitude = updated.currentLng,
          speedKmh = updated.speedKmh,
          stopName = firstStopName,
          stopIndex = 0,
          timestamp = System.currentTimeMillis(),
          isSynced = isOnline,
          tripId = newTripId
        )
        repositoryScope.launch {
          tripEventDao.insertEvent(event)
        }

        if (isOnline) {
          syncBusLocationToFirestore(updated)
          checkAndDispatchGeofenceAlert(updated, forceResend = false)
          addNotification("School Van Trip Started! Parents notified & Geofence armed.")
        } else {
          addNotification("📶 Offline: Trip Start cached locally in Room database. Will sync when back online.")
        }
        updated
      } else route
    }
  }

  fun updateTripLocation(routeId: String, lat: Double, lng: Double, speed: Int, stopIndex: Int) {
    val isOnline = isDeviceOnline()
    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        val effectiveStopIndex = if (stopIndex >= 0) stopIndex else route.currentStopIndex
        val next = if (stopIndex >= 0) (route.stops.getOrNull(stopIndex + 1) ?: "JMHSS Campus") else route.nextStop
        val updated = route.copy(
          currentLat = lat,
          currentLng = lng,
          speedKmh = speed,
          currentStopIndex = effectiveStopIndex,
          nextStop = next,
          lastUpdated = System.currentTimeMillis()
        )
        if (isOnline) {
          syncBusLocationToFirestore(updated)
          checkAndDispatchGeofenceAlert(updated, forceResend = false)
        }
        updated
      } else route
    }
  }

  fun advanceTripStop(routeId: String) {
    val isOnline = isDeviceOnline()

    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        val nextIdx = route.currentStopIndex + 1
        if (nextIdx >= route.stops.size - 1) {
          // Reached school campus!
          val campusStop = route.stops.lastOrNull() ?: "JMHSS Campus"
          val (campusLat, campusLng) = TiruppurTransportLocations.getCoordinatesForStop(campusStop)
          val updated = route.copy(
            currentStopIndex = route.stops.size - 1,
            currentLat = campusLat,
            currentLng = campusLng,
            nextStop = "Campus Arrived",
            speedKmh = 0,
            isArrivedAtSchool = true,
            isActive = false,
            lastUpdated = System.currentTimeMillis()
          )

          val event = CachedTripEvent(
            eventType = "ARRIVED_CAMPUS",
            routeId = updated.id,
            routeNumber = updated.routeNumber,
            vehicleNumber = updated.vehicleNumber,
            driverId = updated.driverId,
            driverName = updated.driverName,
            latitude = campusLat,
            longitude = campusLng,
            speedKmh = 0,
            stopName = campusStop,
            stopIndex = route.stops.size - 1,
            timestamp = System.currentTimeMillis(),
            isSynced = isOnline,
            tripId = updated.tripId
          )
          repositoryScope.launch {
            tripEventDao.insertEvent(event)
          }

          if (isOnline) {
            syncBusLocationToFirestore(updated)
            addNotification("ALERT: ${updated.displayBusName} has safely arrived at JMHSS Campus!")
          } else {
            addNotification("📶 Offline: Campus arrival cached locally in Room database. Will sync when back online.")
          }
          updated
        } else {
          val reachedStop = route.stops[nextIdx]
          val (stopLat, stopLng) = TiruppurTransportLocations.getCoordinatesForStop(reachedStop)
          val next = route.stops.getOrNull(nextIdx + 1) ?: "JMHSS Campus"
          val updated = route.copy(
            currentStopIndex = nextIdx,
            currentLat = stopLat,
            currentLng = stopLng,
            nextStop = next,
            speedKmh = 32,
            lastUpdated = System.currentTimeMillis()
          )

          val event = CachedTripEvent(
            eventType = "ADVANCE_STOP",
            routeId = updated.id,
            routeNumber = updated.routeNumber,
            vehicleNumber = updated.vehicleNumber,
            driverId = updated.driverId,
            driverName = updated.driverName,
            latitude = stopLat,
            longitude = stopLng,
            speedKmh = 32,
            stopName = reachedStop,
            stopIndex = nextIdx,
            timestamp = System.currentTimeMillis(),
            isSynced = isOnline,
            tripId = updated.tripId
          )
          repositoryScope.launch {
            tripEventDao.insertEvent(event)
          }

          if (isOnline) {
            syncBusLocationToFirestore(updated)
            checkAndDispatchGeofenceAlert(updated, forceResend = false)
            addNotification("${updated.displayBusName} reached stop: $reachedStop")
          } else {
            addNotification("📶 Offline: Reached stop '$reachedStop' cached in Room database.")
          }
          updated
        }
      } else route
    }
  }

  fun endTrip(routeId: String) {
    val isOnline = isDeviceOnline()

    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        val updated = route.copy(
          isActive = false,
          isArrivedAtSchool = true,
          speedKmh = 0,
          nextStop = "Trip Completed",
          lastUpdated = System.currentTimeMillis()
        )

        val event = CachedTripEvent(
          eventType = "END_TRIP",
          routeId = updated.id,
          routeNumber = updated.routeNumber,
          vehicleNumber = updated.vehicleNumber,
          driverId = updated.driverId,
          driverName = updated.driverName,
          latitude = updated.currentLat,
          longitude = updated.currentLng,
          speedKmh = 0,
          stopName = "Trip Completed",
          stopIndex = updated.currentStopIndex,
          timestamp = System.currentTimeMillis(),
          isSynced = isOnline,
          tripId = updated.tripId
        )
        repositoryScope.launch {
          tripEventDao.insertEvent(event)
        }

        if (isOnline) {
          syncBusLocationToFirestore(updated)
          addNotification("Trip Completed. All students reported arrived at campus.")
        } else {
          addNotification("📶 Offline: Trip End cached locally in Room database. Will sync when connection restored.")
        }
        updated
      } else route
    }
  }

  /**
   * Syncs queued offline trip start/end/advance events from local Room database to Firestore.
   */
  fun syncPendingOfflineEvents() {
    repositoryScope.launch {
      try {
        val unsynced = tripEventDao.getUnsyncedEvents()
        if (unsynced.isEmpty()) {
          return@launch
        }

        var syncedCount = 0
        for (event in unsynced) {
          try {
            val eventMap = mapOf(
              "id" to event.id,
              "eventType" to event.eventType,
              "routeId" to event.routeId,
              "routeNumber" to event.routeNumber,
              "vehicleNumber" to event.vehicleNumber,
              "driverName" to event.driverName,
              "latitude" to event.latitude,
              "longitude" to event.longitude,
              "speedKmh" to event.speedKmh,
              "stopName" to event.stopName,
              "stopIndex" to event.stopIndex,
              "timestamp" to event.timestamp,
              "tripId" to event.tripId,
              "syncedAt" to System.currentTimeMillis()
            )
            firestoreDb?.collection("trip_events")?.document(event.id)?.set(eventMap)
            tripEventDao.markEventSynced(event.id)
            syncedCount++
          } catch (e: Exception) {
            Log.w("SchoolRepository", "Failed syncing event ${event.id}: ${e.message}")
          }
        }

        // Re-sync latest route state to Firestore and trigger geofence if needed
        val latestEvent = unsynced.lastOrNull()
        if (latestEvent != null) {
          _vanRoutes.value.firstOrNull { it.id == latestEvent.routeId }?.let { route ->
            syncBusLocationToFirestore(route)
            checkAndDispatchGeofenceAlert(route, forceResend = false)
          }
        }

        addNotification("☁️ Synced $syncedCount offline trip event(s) from Room to Firestore cloud!")
      } catch (e: Exception) {
        Log.e("SchoolRepository", "Error during offline sync: ${e.message}", e)
      }
    }
  }

  fun toggleStudentBoarding(routeId: String, studentName: String) {
    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        val currentBoarded = route.studentsOnBoard.toMutableList()
        if (currentBoarded.contains(studentName)) {
          currentBoarded.remove(studentName)
          addNotification("$studentName dropped/debarked.")
        } else {
          currentBoarded.add(studentName)
          addNotification("$studentName safely boarded van.")
        }
        val updated = route.copy(studentsOnBoard = currentBoarded)
        syncBusLocationToFirestore(updated)
        updated
      } else route
    }
  }

  // --- Geofence Radius Proximity Evaluation & Push Notification Dispatch ---
  fun checkAndDispatchGeofenceAlert(
    route: VanRoute,
    studentFilterId: String? = null,
    forceResend: Boolean = false
  ): Boolean {
    if (!route.isActive && !forceResend) return false

    var alertSent = false
    val busLat = route.currentLat
    val busLng = route.currentLng

    val relevantStudents = _students.value.filter {
      it.vanRouteId == route.id && it.vanStop.isNotBlank() &&
      (studentFilterId == null || it.id == studentFilterId)
    }

    for (student in relevantStudents) {
      val (stopLat, stopLng) = TiruppurTransportLocations.getCoordinatesForStop(student.vanStop)
      val distance = BusGeofenceNotificationHelper.calculateDistanceMeters(
        lat1 = busLat,
        lon1 = busLng,
        lat2 = stopLat,
        lon2 = stopLng
      )

      val inside = distance <= BusGeofenceNotificationHelper.DEFAULT_GEOFENCE_RADIUS_METERS

      if (inside || forceResend) {
        val sent = BusGeofenceNotificationHelper.sendBusGeofencePushNotification(
          context = context,
          routeNumber = route.routeNumber,
          vehicleNumber = route.vehicleNumber,
          stopName = student.vanStop,
          studentName = student.name,
          distanceMeters = distance,
          tripId = route.tripId,
          studentId = student.id,
          forceResend = forceResend
        )
        if (sent) {
          alertSent = true
          addNotification("🚌 Geofence Alert: Bus is within 500m of ${student.vanStop} for ${student.name} (~${distance.toInt()}m)!")
        }
      }
    }
    return alertSent
  }

  fun syncBusLocationToFirestore(route: VanRoute) {
    try {
      val data = mapOf(
        "routeId" to route.id,
        "routeNumber" to route.routeNumber,
        "routeName" to route.routeName,
        "busName" to route.busName,
        "vehicleNumber" to route.vehicleNumber,
        "currentLat" to route.currentLat,
        "currentLng" to route.currentLng,
        "speedKmh" to route.speedKmh,
        "nextStop" to route.nextStop,
        "currentStopIndex" to route.currentStopIndex,
        "isActive" to route.isActive,
        "isArrivedAtSchool" to route.isArrivedAtSchool,
        "tripId" to route.tripId,
        "lastUpdated" to route.lastUpdated
      )
      firestoreDb?.collection("bus_locations")?.document(route.id)?.set(data)
      firestoreDb?.collection("van_routes")?.document(route.id)?.set(route)
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Error syncing bus location to Firestore: ${e.message}")
    }
  }

  private fun setupFirestoreBusLocationListener() {
    try {
      firestoreDb?.collection("bus_locations")?.addSnapshotListener { snapshots, error ->
        if (error != null) {
          Log.w("SchoolRepository", "Firestore bus locations error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshots != null && !snapshots.isEmpty) {
          snapshots.documents.forEach { doc ->
            val routeId = doc.getString("routeId") ?: doc.id
            val lat = doc.getDouble("currentLat")
            val lng = doc.getDouble("currentLng")
            val speed = doc.getLong("speedKmh")?.toInt() ?: 0
            val nextStop = doc.getString("nextStop") ?: ""
            val remoteBusName = doc.getString("busName") ?: ""
            val remoteRouteName = doc.getString("routeName") ?: ""
            val stopIdx = doc.getLong("currentStopIndex")?.toInt() ?: 0
            val isActive = doc.getBoolean("isActive") ?: false
            val isArrived = doc.getBoolean("isArrivedAtSchool") ?: false
            val tripId = doc.getString("tripId") ?: "trip-default"

            if (remoteBusName.isNotBlank()) {
              val currentBuses = _allActiveBusNames.value.toMutableList()
              if (!currentBuses.any { it.equals(remoteBusName, ignoreCase = true) }) {
                currentBuses.add(0, remoteBusName)
                _allActiveBusNames.value = currentBuses
              }
            }

            if (lat != null && lng != null) {
              _vanRoutes.value = _vanRoutes.value.map { r ->
                if (r.id == routeId) {
                  val updated = r.copy(
                    busName = remoteBusName.ifEmpty { r.busName },
                    routeName = remoteRouteName.ifEmpty { r.routeName },
                    currentLat = lat,
                    currentLng = lng,
                    speedKmh = speed,
                    nextStop = nextStop.ifEmpty { r.nextStop },
                    currentStopIndex = stopIdx,
                    isActive = isActive,
                    isArrivedAtSchool = isArrived,
                    tripId = tripId,
                    lastUpdated = System.currentTimeMillis()
                  )
                  checkAndDispatchGeofenceAlert(updated, forceResend = false)
                  updated
                } else r
              }
            }
          }
        }
      }
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Could not attach Firestore bus location listener: ${e.message}")
    }
  }

  // --- Notice & Circular Publishing (Supports Class-specific Circulars) ---
  fun publishNotice(
    title: String,
    content: String,
    category: NoticeCategory,
    targetAudience: String,
    targetClasses: List<String> = emptyList(),
    eventDate: String? = null
  ) {
    val notice = SchoolNotice(
      id = "notice-${System.currentTimeMillis()}",
      title = title.trim(),
      content = content.trim(),
      category = category.name,
      targetAudience = targetAudience,
      targetClasses = targetClasses,
      authorName = _currentUser.value?.name ?: "School Office",
      authorRole = _currentUser.value?.effectiveRoleTitle ?: _currentUser.value?.role ?: "MANAGEMENT",
      date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
      eventDate = eventDate
    )
    _notices.value = listOf(notice) + _notices.value
    addNotification("New ${category.name} published: $title")

    try {
      firestoreDb?.collection("notices")?.document(notice.id)?.set(notice)
    } catch (_: Exception) {}
    saveLocalState()
  }

  // --- Teacher Homework & Assignments Management ---
  fun assignHomework(
    title: String,
    subject: String,
    description: String,
    targetClasses: List<String>,
    dueDate: String,
    priority: String = "NORMAL",
    aiAssistance: String = ""
  ): com.example.data.model.HomeworkAssignment {
    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val assignment = com.example.data.model.HomeworkAssignment(
      id = "hw-${UUID.randomUUID().toString().take(8)}",
      title = title.trim(),
      subject = subject.trim(),
      description = description.trim(),
      targetClasses = targetClasses.ifEmpty { listOf("All") },
      teacherId = _currentUser.value?.id ?: "",
      teacherName = _currentUser.value?.name ?: "Class Faculty",
      assignedDate = todayDate,
      dueDate = dueDate.trim().ifEmpty { todayDate },
      priority = priority,
      aiGeneratedAssistance = aiAssistance.trim(),
      timestamp = System.currentTimeMillis()
    )
    _homework.value = listOf(assignment) + _homework.value
    addNotification("Homework assigned: ${assignment.title} for ${targetClasses.joinToString()}")
    try {
      firestoreDb?.collection("homework")?.document(assignment.id)?.set(assignment)
    } catch (_: Exception) {}
    saveLocalState()
    return assignment
  }

  fun deleteHomework(homeworkId: String) {
    _homework.value = _homework.value.filter { it.id != homeworkId }
    addNotification("Homework assignment removed.")
    try {
      firestoreDb?.collection("homework")?.document(homeworkId)?.delete()
    } catch (_: Exception) {}
    saveLocalState()
  }

  // --- Account Deletion (Settings Tab) ---
  fun deleteAccount(userId: String): Boolean {
    val targetUser = _allUsers.value.firstOrNull { it.id == userId } ?: return false
    val isCurrent = _currentUser.value?.id == userId

    _allUsers.value = _allUsers.value.filter { it.id != userId }

    if (targetUser.userRole == UserRole.PARENT && targetUser.linkedStudentIds.isNotEmpty()) {
      _students.value = _students.value.filter { !targetUser.linkedStudentIds.contains(it.id) }
    }

    try {
      firestoreDb?.collection("users")?.document(userId)?.delete()
    } catch (_: Exception) {}

    rebuildStaffContacts(persistToCloud = false)
    addNotification("Account for ${targetUser.name} (${targetUser.effectiveRoleTitle}) was permanently deleted.")

    if (isCurrent) {
      signOut()
    } else {
      saveLocalState()
    }
    return true
  }

  // --- Principal User & Role Management with Access Controls ---
  fun updateUserDetails(
    userId: String,
    name: String,
    phone: String,
    email: String,
    admissionNo: String,
    role: UserRole,
    customRoleTitle: String = "",
    permissions: List<String> = emptyList(),
    assignedClasses: List<String> = emptyList(),
    assignedRouteId: String = ""
  ): Boolean {
    val existing = _allUsers.value.firstOrNull { it.id == userId } ?: return false
    val updated = existing.copy(
      name = name.trim().ifEmpty { existing.name },
      phone = phone.trim().ifEmpty { existing.phone },
      email = email.trim(),
      admissionNo = admissionNo.trim(),
      role = role.name,
      customRoleTitle = customRoleTitle.trim(),
      permissions = permissions,
      assignedClasses = if (assignedClasses.isNotEmpty()) assignedClasses else existing.assignedClasses,
      assignedRouteId = assignedRouteId
    )
    _allUsers.value = _allUsers.value.map { if (it.id == userId) updated else it }
    if (_currentUser.value?.id == userId) {
      _currentUser.value = updated
    }
    rebuildStaffContacts(persistToCloud = true)
    addNotification("Updated details & permissions for ${updated.name} (${updated.effectiveRoleTitle})")
    try {
      firestoreDb?.collection("users")?.document(userId)?.set(updated)
    } catch (_: Exception) {}
    saveLocalState()
    return true
  }

  // --- Child Transport Preference Management (Settings Tab) ---
  fun updateStudentTransport(
    studentId: String,
    usesSchoolVan: Boolean,
    vanName: String
  ): Boolean {
    return updateStudentTransport(
      studentId = studentId,
      usesVan = usesSchoolVan,
      newVanName = vanName,
      newStop = ""
    )
  }

  // --- Teacher Class & Subject Assignments Management ---
  fun updateTeacherAssignments(
    userId: String,
    isClassTeacher: Boolean,
    classTeacherClass: String,
    subjectClasses: List<String>,
    classSubjectsMap: Map<String, String>,
    subjectSpecialization: String = ""
  ): Boolean {
    val existing = _allUsers.value.firstOrNull { it.id == userId } ?: return false
    val updatedClassTeacher = if (isClassTeacher) classTeacherClass.trim() else ""
    val allAssigned = (listOfNotNull(updatedClassTeacher.ifBlank { null }) + subjectClasses).distinct()

    val updated = existing.copy(
      classTeacherFor = updatedClassTeacher,
      subjectClasses = subjectClasses,
      classSubjectsMap = classSubjectsMap,
      subjectSpecialization = if (subjectSpecialization.isNotBlank()) subjectSpecialization else existing.subjectSpecialization,
      assignedClasses = allAssigned
    )
    _allUsers.value = _allUsers.value.map { if (it.id == userId) updated else it }
    if (_currentUser.value?.id == userId) {
      _currentUser.value = updated
    }
    try {
      firestoreDb?.collection("users")?.document(userId)?.set(updated)
    } catch (_: Exception) {}

    // Rebuild staff contact directory dynamically so parents see updated teachers
    rebuildStaffContacts(persistToCloud = true)
    addNotification("Teaching assignments updated for ${updated.name} (Class Teacher: ${if (isClassTeacher) classTeacherClass else "None"}, ${subjectClasses.size} subject classes)")
    saveLocalState()
    return true
  }

  private fun rebuildStaffContacts(persistToCloud: Boolean = false) {
    val contacts = _allUsers.value.filter {
      it.userRole != UserRole.PARENT && it.accountStatus != AccountStatus.REJECTED
    }.map { staff ->
      val subjectsText = when (staff.userRole) {
        UserRole.TEACHER -> if (staff.classSubjectsMap.isNotEmpty()) {
          staff.classSubjectsMap.entries.joinToString("; ") { "${it.key}: ${it.value}" }
        } else staff.subjectSpecialization.ifBlank { "Subjects not assigned" }
        UserRole.DRIVER -> "Van: ${staff.vanName.ifBlank { staff.assignedRouteId.ifBlank { "Transport" } }}"
        else -> staff.effectiveRoleTitle
      }
      val designationText = when (staff.userRole) {
        UserRole.TEACHER -> if (staff.classTeacherFor.isNotBlank()) "Class Teacher (${staff.classTeacherFor}) • Subject Teacher" else "Subject Teacher"
        UserRole.PRINCIPAL -> "Principal • Executive Head"
        UserRole.CORRESPONDENT -> "School Correspondent & Trustee"
        UserRole.MANAGEMENT -> "Administrative Office Staff"
        UserRole.DRIVER -> "School Van Driver"
        UserRole.PARENT -> "Parent"
      }
      com.example.data.model.StaffContact(
        id = "staff-${staff.id}",
        name = staff.name,
        designation = designationText,
        role = staff.userRole,
        phone = staff.phone,
        email = staff.email,
        assignedClass = staff.assignedClasses.joinToString(", "),
        subjects = subjectsText,
        availableTime = "08:30 AM - 04:30 PM",
        isPrimaryClassTeacher = staff.classTeacherFor.isNotBlank()
      )
    }
    _staffContacts.value = contacts
    if (persistToCloud) {
      contacts.forEach { contact ->
        try { firestoreDb?.collection("staff_contacts")?.document(contact.id)?.set(contact) } catch (_: Exception) {}
      }
    }
  }

  // --- Real-Time Firestore Cloud Database Synchronization ---
  private fun setupFirestoreRealtimeSync() {
    val db = firestoreDb ?: return
    try {
      // 1. Users real-time listener
      db.collection("users").addSnapshotListener { snapshots, error ->
        if (error != null) {
          Log.w("SchoolRepository", "Firestore users sync error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshots != null && !snapshots.isEmpty) {
          val remoteUsers = snapshots.documents.mapNotNull { doc ->
            try {
              doc.toObject(UserProfile::class.java)?.copy(id = doc.id)
            } catch (_: Exception) { null }
          }
          if (remoteUsers.isNotEmpty()) {
            val localIds = remoteUsers.map { it.id }.toSet()
            val merged = remoteUsers + _allUsers.value.filter { it.id !in localIds }
            _allUsers.value = merged
            _currentUser.value?.let { curr ->
              remoteUsers.find { it.id == curr.id }?.let { _currentUser.value = it }
            }
            val updatedAtt = _teacherAttendance.value.toMutableMap()
            merged.filter { it.userRole == UserRole.TEACHER }.forEach { t ->
              if (!updatedAtt.containsKey(t.id)) updatedAtt[t.id] = true
            }
            _teacherAttendance.value = updatedAtt
            rebuildStaffContacts(persistToCloud = false)
          }
        }
      }

      // 2. Leaves real-time cloud listener
      db.collection("leaves").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteLeaves = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(LeaveApplication::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteLeaves.isNotEmpty()) {
            val localIds = remoteLeaves.map { it.id }.toSet()
            _leaves.value = remoteLeaves + _leaves.value.filter { it.id !in localIds }
          }
        }
      }

      // 3. Progress Reports real-time cloud listener
      db.collection("progress_reports").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteReports = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(com.example.data.model.DigitalProgressReport::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteReports.isNotEmpty()) {
            val localIds = remoteReports.map { it.id }.toSet()
            _progressReports.value = remoteReports + _progressReports.value.filter { it.id !in localIds }
          }
        }
      }

      // 4. Grade Announcements real-time cloud listener
      db.collection("grade_announcements").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteAnnouncements = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(com.example.data.model.GradeAnnouncement::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteAnnouncements.isNotEmpty()) {
            val prevIds = _gradeAnnouncements.value.map { it.id }.toSet()
            val localIds = remoteAnnouncements.map { it.id }.toSet()
            _gradeAnnouncements.value = remoteAnnouncements + _gradeAnnouncements.value.filter { it.id !in localIds }
            if (initializedSyncCollections.contains("grade_announcements")) {
              val newlyArrived = remoteAnnouncements.filter { it.id !in prevIds }
              newlyArrived.filter { it.messagePriority == com.example.data.model.MessagePriority.URGENT }.forEach { ann ->
                addNotification("🚨 ${ann.title}: ${ann.message}")
                try {
                  com.example.service.JmhssFirebaseMessagingService.sendEmergencyPushNotification(context, ann.title, ann.message, ann.senderName)
                } catch (_: Exception) {}
              }
            } else {
              initializedSyncCollections.add("grade_announcements")
            }
          }
        }
      }

      // 5. Exam Schedules real-time cloud listener
      db.collection("exam_schedules").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteSchedules = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(com.example.data.model.ExamScheduleItem::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteSchedules.isNotEmpty()) {
            val localIds = remoteSchedules.map { it.id }.toSet()
            _examSchedules.value = remoteSchedules + _examSchedules.value.filter { it.id !in localIds }
          }
        }
      }

      // 6. Notices real-time cloud listener
      db.collection("notices").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteNotices = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(SchoolNotice::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteNotices.isNotEmpty()) {
            val prevIds = _notices.value.map { it.id }.toSet()
            val localIds = remoteNotices.map { it.id }.toSet()
            _notices.value = remoteNotices + _notices.value.filter { it.id !in localIds }
            if (initializedSyncCollections.contains("notices")) {
              remoteNotices.filter { it.id !in prevIds }.forEach { notice ->
                addNotification("📢 ${notice.title}: ${notice.content}")
                try {
                  if (notice.title.contains("EMERGENCY", ignoreCase = true)) {
                    com.example.service.JmhssFirebaseMessagingService.sendEmergencyPushNotification(context, notice.title, notice.content, notice.authorName)
                  } else {
                    com.example.service.JmhssFirebaseMessagingService.sendCircularPushNotification(context, notice.title, notice.content, notice.targetClasses)
                  }
                } catch (_: Exception) {}
              }
            } else {
              initializedSyncCollections.add("notices")
            }
          }
        }
      }

      // 7. Attendance real-time cloud listener
      db.collection("attendance").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteAtt = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(AttendanceRecord::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteAtt.isNotEmpty()) {
            val prevIds = _attendanceRecords.value.map { it.id }.toSet()
            val localIds = remoteAtt.map { it.id }.toSet()
            _attendanceRecords.value = remoteAtt + _attendanceRecords.value.filter { it.id !in localIds }
            if (initializedSyncCollections.contains("attendance")) {
              val user = _currentUser.value
              val linkedIds = user?.linkedStudentIds?.toSet() ?: emptySet()
              remoteAtt.filter { it.id !in prevIds && (user?.userRole == UserRole.PARENT && linkedIds.contains(it.studentId)) }.forEach { rec ->
                addNotification("📲 Attendance Updated: ${rec.studentName} marked ${rec.attendanceStatus.name}")
                try {
                  com.example.service.JmhssFirebaseMessagingService.sendAttendancePushNotification(
                    context = context,
                    studentName = rec.studentName,
                    classSection = "${rec.grade}-${rec.section}",
                    status = rec.attendanceStatus,
                    reason = rec.reason
                  )
                } catch (_: Exception) {}
              }
            } else {
              initializedSyncCollections.add("attendance")
            }
          }
        }
      }

      // 8. Homework & Assignments real-time cloud listener
      db.collection("homework").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteHw = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(com.example.data.model.HomeworkAssignment::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteHw.isNotEmpty()) {
            val prevIds = _homework.value.map { it.id }.toSet()
            val localIds = remoteHw.map { it.id }.toSet()
            _homework.value = remoteHw + _homework.value.filter { it.id !in localIds }
            if (initializedSyncCollections.contains("homework")) {
              val myChildrenClasses = _currentUser.value?.let { u ->
                _students.value.filter { u.linkedStudentIds.contains(it.id) || it.parentPhone == u.phone }.map { it.classSection }
              }.orEmpty()
              remoteHw.filter { hw -> hw.id !in prevIds && (myChildrenClasses.isEmpty() || myChildrenClasses.any { hw.isForClass(it) }) }.forEach { hw ->
                addNotification("📝 New Homework: ${hw.subject} — ${hw.title}")
                try {
                  com.example.service.JmhssFirebaseMessagingService.sendHomeworkPushNotification(context, hw.title, hw.subject, hw.targetClasses, hw.dueDate)
                } catch (_: Exception) {}
              }
            } else {
              initializedSyncCollections.add("homework")
            }
          }
        }
      }

      // 9. Exam Marks real-time cloud listener
      db.collection("exam_marks").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteMarks = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(ExamMark::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteMarks.isNotEmpty()) {
            val localIds = remoteMarks.map { it.id }.toSet()
            _examMarks.value = remoteMarks + _examMarks.value.filter { it.id !in localIds }
          }
        }
      }

      // 10. Van Routes & Fleet real-time cloud listener
      db.collection("van_routes").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteRoutes = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(VanRoute::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteRoutes.isNotEmpty()) {
            val localIds = remoteRoutes.map { it.id }.toSet()
            val merged = remoteRoutes + _vanRoutes.value.filter { it.id !in localIds }
            _vanRoutes.value = merged
            val busNames = (merged.mapNotNull { it.displayBusName.takeIf { b -> b.isNotBlank() } } + _allActiveBusNames.value).distinct()
            _allActiveBusNames.value = busNames
          }
        }
      }

      // 11. Account Creation Audit Logs real-time cloud listener
      db.collection("account_creation_logs").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteLogs = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(com.example.data.model.AccountCreationLog::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteLogs.isNotEmpty()) {
            val localIds = remoteLogs.map { it.id }.toSet()
            _accountCreationLogs.value = (remoteLogs + _accountCreationLogs.value.filter { it.id !in localIds }).sortedByDescending { it.timestamp }
          }
        }
      }

      // 12. Staff Contacts Directory real-time cloud listener
      db.collection("staff_contacts").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null && !snapshots.isEmpty) {
          val remoteContacts = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(com.example.data.model.StaffContact::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteContacts.isNotEmpty()) {
            val localIds = remoteContacts.map { it.id }.toSet()
            _staffContacts.value = remoteContacts + _staffContacts.value.filter { it.id !in localIds }
          }
        }
      }

      // 13. Class Timetable & Period Schedule real-time cloud listener
      db.collection("timetable_entries").addSnapshotListener { snapshots, error ->
        if (error == null && snapshots != null) {
          val remoteEntries = snapshots.documents.mapNotNull { doc ->
            try { doc.toObject(com.example.data.model.TimetableEntry::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
          }
          if (remoteEntries.isNotEmpty()) {
            val remoteIds = remoteEntries.map { it.id }.toSet()
            _timetableEntries.value = (remoteEntries + _timetableEntries.value.filter { it.id !in remoteIds })
              .sortedWith(compareBy({ it.classSection }, { it.dayOfWeek }, { it.periodNumber }))
          }
        }
      }

      // 14. Direct Messaging threads (strictly scoped to signed-in participant UID)
      val authUid = try { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid } catch (_: Exception) { null }
      if (!authUid.isNullOrBlank()) {
        db.collection("direct_messages")
          .whereArrayContains("participantUids", authUid)
          .addSnapshotListener { snapshots, error ->
            if (error == null && snapshots != null) {
              val remoteThreads = snapshots.documents.mapNotNull { doc ->
                try { doc.toObject(com.example.data.model.DirectMessageThread::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
              }
              if (remoteThreads.isNotEmpty()) {
                val remoteIds = remoteThreads.map { it.id }.toSet()
                _messageThreads.value = (remoteThreads + _messageThreads.value.filter { it.id !in remoteIds })
                  .sortedByDescending { it.lastMessageTime }
                remoteThreads.forEach { attachThreadMessagesListener(it.id) }
              }
            }
          }
      }
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Error setting up Firestore real-time sync: ${e.message}")
    }
  }

  private fun attachThreadMessagesListener(threadId: String) {
    val db = firestoreDb ?: return
    if (threadId.isBlank() || !attachedMessageListeners.add(threadId)) return
    try {
      db.collection("direct_messages").document(threadId).collection("messages")
        .addSnapshotListener { snapshots, error ->
          if (error == null && snapshots != null) {
            val remoteMsgs = snapshots.documents.mapNotNull { doc ->
              try { doc.toObject(com.example.data.model.DirectMessage::class.java)?.copy(id = doc.id) } catch (_: Exception) { null }
            }.sortedBy { it.sentAtMillis }
            if (remoteMsgs.isNotEmpty()) {
              val currentMap = _messagesByThread.value.toMutableMap()
              val existing = currentMap[threadId].orEmpty()
              val remoteIds = remoteMsgs.map { it.id }.toSet()
              currentMap[threadId] = (remoteMsgs + existing.filter { it.id !in remoteIds }).sortedBy { it.sentAtMillis }
              _messagesByThread.value = currentMap
            }
          }
        }
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Error attaching messages listener for $threadId: ${e.message}")
    }
  }

  fun addOrUpdateTimetableEntry(entry: com.example.data.model.TimetableEntry): com.example.data.model.TimetableEntry {
    val resolvedId = entry.id.ifBlank { "tt-${UUID.randomUUID().toString().take(8)}" }
    val saved = entry.copy(id = resolvedId)
    _timetableEntries.value = (_timetableEntries.value.filterNot { it.id == resolvedId } + saved)
      .sortedWith(compareBy({ it.classSection }, { it.dayOfWeek }, { it.periodNumber }))
    try {
      firestoreDb?.collection("timetable_entries")?.document(resolvedId)?.set(saved)
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Failed saving timetable entry: ${e.message}")
    }
    addNotification("Timetable updated: Class ${saved.classSection} • ${saved.dayOfWeek} P${saved.periodNumber} (${saved.subject})")
    saveLocalState()
    return saved
  }

  fun deleteTimetableEntry(entryId: String) {
    _timetableEntries.value = _timetableEntries.value.filterNot { it.id == entryId }
    try {
      firestoreDb?.collection("timetable_entries")?.document(entryId)?.delete()
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Failed deleting timetable entry: ${e.message}")
    }
    addNotification("Removed timetable period entry.")
    saveLocalState()
  }

  fun startOrGetMessageThread(
    otherUid: String,
    otherName: String,
    otherRole: String,
    subject: String,
    studentName: String,
    classSection: String,
    initialMessage: String
  ): com.example.data.model.DirectMessageThread? {
    val me = _currentUser.value ?: return null
    val existing = _messageThreads.value.firstOrNull { thread ->
      thread.participantUids.contains(me.id) &&
        thread.participantUids.contains(otherUid) &&
        (subject.isBlank() || thread.subject.equals(subject, ignoreCase = true))
    }
    if (existing != null) {
      if (initialMessage.isNotBlank()) sendDirectMessage(existing.id, initialMessage)
      return existing
    }

    val now = System.currentTimeMillis()
    val threadId = "dm-${UUID.randomUUID().toString().take(10)}"
    val participants = listOf(me.id, otherUid).distinct()
    val thread = com.example.data.model.DirectMessageThread(
      id = threadId,
      participantUids = participants,
      participantNames = mapOf(me.id to me.name, otherUid to otherName),
      participantRoles = mapOf(me.id to me.role, otherUid to otherRole),
      studentName = studentName,
      classSection = classSection,
      subject = subject.ifBlank { "School Inquiry" },
      lastMessageText = initialMessage.trim(),
      lastMessageSenderUid = me.id,
      lastMessageTime = now,
      unreadByUids = listOf(otherUid)
    )
    _messageThreads.value = listOf(thread) + _messageThreads.value
    try {
      firestoreDb?.collection("direct_messages")?.document(threadId)?.set(thread)
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Failed creating message thread: ${e.message}")
    }
    attachThreadMessagesListener(threadId)
    if (initialMessage.isNotBlank()) {
      sendDirectMessage(threadId, initialMessage)
    } else {
      saveLocalState()
    }
    return thread
  }

  fun sendDirectMessage(threadId: String, text: String) {
    val me = _currentUser.value ?: return
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val thread = _messageThreads.value.firstOrNull { it.id == threadId } ?: return
    val now = System.currentTimeMillis()
    val msgId = "msg-${UUID.randomUUID().toString().take(10)}"
    val msg = com.example.data.model.DirectMessage(
      id = msgId,
      threadId = threadId,
      participantUids = thread.participantUids,
      senderUid = me.id,
      senderName = me.name,
      senderRole = me.role,
      text = trimmed,
      sentAtMillis = now
    )

    val map = _messagesByThread.value.toMutableMap()
    map[threadId] = (map[threadId].orEmpty() + msg).sortedBy { it.sentAtMillis }
    _messagesByThread.value = map

    val otherUids = thread.participantUids.filter { it != me.id }
    val updatedThread = thread.copy(
      lastMessageText = trimmed,
      lastMessageSenderUid = me.id,
      lastMessageTime = now,
      unreadByUids = otherUids
    )
    _messageThreads.value = _messageThreads.value
      .map { if (it.id == threadId) updatedThread else it }
      .sortedByDescending { it.lastMessageTime }

    try {
      val threadDoc = firestoreDb?.collection("direct_messages")?.document(threadId)
      threadDoc?.collection("messages")?.document(msgId)?.set(msg)
      threadDoc?.set(updatedThread)
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Failed sending direct message: ${e.message}")
    }
    saveLocalState()
  }

  fun markThreadRead(threadId: String) {
    val me = _currentUser.value ?: return
    val thread = _messageThreads.value.firstOrNull { it.id == threadId } ?: return
    if (!thread.unreadByUids.contains(me.id)) return
    val updated = thread.copy(unreadByUids = thread.unreadByUids.filterNot { it == me.id })
    _messageThreads.value = _messageThreads.value.map { if (it.id == threadId) updated else it }
    try {
      firestoreDb?.collection("direct_messages")?.document(threadId)?.set(updated)
    } catch (_: Exception) {}
    saveLocalState()
  }

  // --- Firestore Birthday Trigger & Background Dispatch ---
  private fun setupFirestoreBirthdayTrigger() {
    try {
      firestoreDb?.collection("students")?.addSnapshotListener { snapshots, error ->
        if (error != null) {
          Log.w("SchoolRepository", "Firestore student trigger error: ${error.message}")
          return@addSnapshotListener
        }
        if (snapshots != null && !snapshots.isEmpty) {
          val remoteStudents = snapshots.documents.mapNotNull { doc ->
            try {
              doc.toObject(Student::class.java)?.copy(id = doc.id)
            } catch (_: Exception) {
              null
            }
          }
          if (remoteStudents.isNotEmpty()) {
            _students.value = remoteStudents
          }
          checkAndSendBirthdayNotification(forceResend = false)
        }
      }
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Could not attach Firestore birthday listener: ${e.message}")
    }
  }

  /**
   * Identifies student birthdays from the database and sends personalized push notification
   * to the parent's device.
   *
   * @param studentId Optional specific student ID to notify (for test trigger)
   * @param forceResend If true, ignores daily one-shot gate to allow manual re-testing
   * @return true if at least one push notification was dispatched
   */
  fun checkAndSendBirthdayNotification(
    studentId: String? = null,
    forceResend: Boolean = false
  ): Boolean {
    val todayMmDd = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
    val candidateStudents = if (studentId != null) {
      _students.value.filter { it.id == studentId }
    } else {
      BirthdayNotificationHelper.identifyBirthdaysForToday(_students.value, todayMmDd)
    }

    if (candidateStudents.isEmpty()) {
      return false
    }

    var sentAny = false
    val currentParent = _currentUser.value

    for (student in candidateStudents) {
      val parentName = student.parentName.ifEmpty { currentParent?.name ?: "Parent" }
      val success = BirthdayNotificationHelper.sendBirthdayPushNotification(
        context = context,
        student = student,
        parentName = parentName,
        forceResend = forceResend
      )

      if (success) {
        sentAny = true
        addNotification("🎉 Birthday Push Sent: JMHSS blessings delivered to parent device for ${student.name} (Class ${student.classSection})!")
      }
    }
    return sentAny
  }

  // --- Full Local JSON Persistence (Survives App Restart Offline & Online) ---
  private val stateFileName: String
    get() = if (isDemoMode) "jmhss_demo_state_v1.json" else "jmhss_real_state_v1.json"

  private val backupSnapshotFileName: String
    get() = if (isDemoMode) "jmhss_demo_backup_snapshot.json" else "jmhss_real_backup_snapshot.json"

  private fun saveLocalState() {
    try {
      val json = serializeStateToJson()
      File(context.filesDir, stateFileName).writeText(json.toString())
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Error persisting local state: ${e.message}")
    }
  }

  private fun loadLocalState(): Boolean {
    return try {
      val file = File(context.filesDir, stateFileName)
      if (!file.exists()) return false
      val raw = file.readText()
      if (raw.isBlank()) return false
      restoreStateFromJson(JSONObject(raw))
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Error loading persisted local state: ${e.message}")
      false
    }
  }

  private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    val list = mutableListOf<String>()
    for (i in 0 until length()) {
      val item = optString(i, "")
      if (item.isNotBlank()) list.add(item)
    }
    return list
  }

  private fun JSONObject?.toStringMap(): Map<String, String> {
    if (this == null) return emptyMap()
    val map = linkedMapOf<String, String>()
    keys().forEach { k -> map[k] = optString(k, "") }
    return map
  }

  private fun JSONObject?.toIntMap(): Map<String, Int> {
    if (this == null) return emptyMap()
    val map = linkedMapOf<String, Int>()
    keys().forEach { k -> map[k] = optInt(k, 0) }
    return map
  }

  private fun serializeStateToJson(): JSONObject {
    val root = JSONObject()
    root.put("currentUserId", _currentUser.value?.id ?: "")
    root.put("currentLanguage", _currentLanguage.value.code)
    root.put("activeBusNames", JSONArray(_allActiveBusNames.value))

    val usersArr = JSONArray()
    _allUsers.value.forEach { u ->
      usersArr.put(JSONObject().apply {
        put("id", u.id); put("name", u.name); put("email", u.email); put("phone", u.phone)
        put("dob", u.dob); put("admissionNo", u.admissionNo); put("role", u.role); put("status", u.status)
        put("linkedStudentIds", JSONArray(u.linkedStudentIds))
        put("assignedClasses", JSONArray(u.assignedClasses))
        put("assignedRouteId", u.assignedRouteId)
        put("usesSchoolVan", u.usesSchoolVan); put("vanName", u.vanName)
        put("language", u.language); put("classTeacherFor", u.classTeacherFor)
        put("subjectSpecialization", u.subjectSpecialization)
        put("subjectClasses", JSONArray(u.subjectClasses))
        put("isAlsoParent", u.isAlsoParent)
        put("classSubjectsMap", JSONObject(u.classSubjectsMap))
        put("compositeRoleTitle", u.compositeRoleTitle)
        put("customRoleTitle", u.customRoleTitle)
        put("permissions", JSONArray(u.permissions))
      })
    }
    root.put("users", usersArr)

    val studentsArr = JSONArray()
    _students.value.forEach { s ->
      studentsArr.put(JSONObject().apply {
        put("id", s.id); put("admissionNo", s.admissionNo); put("name", s.name)
        put("grade", s.grade); put("section", s.section); put("dob", s.dob); put("gender", s.gender)
        put("parentPhone", s.parentPhone); put("parentName", s.parentName)
        put("vanRouteId", s.vanRouteId); put("vanStop", s.vanStop); put("rollNo", s.rollNo)
        put("isPresentToday", s.isPresentToday); put("attendanceRate", s.attendanceRate.toDouble())
        put("usesSchoolVan", s.usesSchoolVan); put("vanName", s.vanName)
      })
    }
    root.put("students", studentsArr)

    val routesArr = JSONArray()
    _vanRoutes.value.forEach { r ->
      routesArr.put(JSONObject().apply {
        put("id", r.id); put("routeNumber", r.routeNumber); put("routeName", r.routeName)
        put("busName", r.busName); put("driverId", r.driverId); put("driverName", r.driverName)
        put("driverPhone", r.driverPhone); put("vehicleNumber", r.vehicleNumber)
        put("isActive", r.isActive); put("currentLat", r.currentLat); put("currentLng", r.currentLng)
        put("speedKmh", r.speedKmh); put("nextStop", r.nextStop)
        put("stops", JSONArray(r.stops))
        put("studentsOnBoard", JSONArray(r.studentsOnBoard))
        put("currentStopIndex", r.currentStopIndex); put("isArrivedAtSchool", r.isArrivedAtSchool)
        put("tripId", r.tripId); put("headingDegrees", r.headingDegrees.toDouble())
        put("lastUpdated", r.lastUpdated)
      })
    }
    root.put("vanRoutes", routesArr)

    val attArr = JSONArray()
    _attendanceRecords.value.forEach { a ->
      attArr.put(JSONObject().apply {
        put("id", a.id); put("studentId", a.studentId); put("studentName", a.studentName)
        put("grade", a.grade); put("section", a.section); put("date", a.date)
        put("session", a.session); put("status", a.status); put("reason", a.reason)
        put("markedByTeacherId", a.markedByTeacherId)
      })
    }
    root.put("attendance", attArr)

    val marksArr = JSONArray()
    _examMarks.value.forEach { m ->
      marksArr.put(JSONObject().apply {
        put("id", m.id); put("studentId", m.studentId); put("studentName", m.studentName)
        put("grade", m.grade); put("section", m.section); put("examName", m.examName)
        put("subjectMarks", JSONObject(m.subjectMarks))
        put("totalMarks", m.totalMarks); put("maxMarks", m.maxMarks)
        put("percentage", m.percentage.toDouble()); put("gradeLetter", m.gradeLetter)
      })
    }
    root.put("examMarks", marksArr)

    val leavesArr = JSONArray()
    _leaves.value.forEach { l ->
      leavesArr.put(JSONObject().apply {
        put("id", l.id); put("studentId", l.studentId); put("studentName", l.studentName)
        put("grade", l.grade); put("section", l.section); put("parentId", l.parentId)
        put("parentName", l.parentName); put("startDate", l.startDate); put("endDate", l.endDate)
        put("reason", l.reason); put("status", l.status)
        put("teacherRemarks", l.teacherRemarks); put("principalRemarks", l.principalRemarks)
        put("appliedDate", l.appliedDate)
      })
    }
    root.put("leaves", leavesArr)

    val noticesArr = JSONArray()
    _notices.value.forEach { n ->
      noticesArr.put(JSONObject().apply {
        put("id", n.id); put("title", n.title); put("content", n.content)
        put("category", n.category); put("targetAudience", n.targetAudience)
        put("targetClasses", JSONArray(n.targetClasses))
        put("authorName", n.authorName); put("authorRole", n.authorRole)
        put("date", n.date); put("eventDate", n.eventDate ?: "")
      })
    }
    root.put("notices", noticesArr)

    val hwArr = JSONArray()
    _homework.value.forEach { h ->
      hwArr.put(JSONObject().apply {
        put("id", h.id); put("title", h.title); put("subject", h.subject)
        put("description", h.description); put("targetClasses", JSONArray(h.targetClasses))
        put("teacherId", h.teacherId); put("teacherName", h.teacherName)
        put("assignedDate", h.assignedDate); put("dueDate", h.dueDate)
        put("priority", h.priority); put("aiGeneratedAssistance", h.aiGeneratedAssistance)
        put("timestamp", h.timestamp)
      })
    }
    root.put("homework", hwArr)

    val reportsArr = JSONArray()
    _progressReports.value.forEach { p ->
      reportsArr.put(JSONObject().apply {
        put("id", p.id); put("studentId", p.studentId); put("studentName", p.studentName)
        put("grade", p.grade); put("section", p.section); put("examName", p.examName)
        put("term", p.term); put("subjectMarks", JSONObject(p.subjectMarks))
        put("totalMarks", p.totalMarks); put("maxMarks", p.maxMarks)
        put("percentage", p.percentage.toDouble()); put("gradeLetter", p.gradeLetter)
        put("qualitativeFeedback", p.qualitativeFeedback)
        put("academicStrengths", p.academicStrengths)
        put("areasForImprovement", p.areasForImprovement)
        put("teacherConductRemarks", p.teacherConductRemarks)
        put("teacherName", p.teacherName); put("teacherId", p.teacherId)
        put("principalSignature", p.principalSignature); put("reportDate", p.reportDate)
        put("isPublished", p.isPublished)
      })
    }
    root.put("progressReports", reportsArr)

    val schedArr = JSONArray()
    _examSchedules.value.forEach { e ->
      schedArr.put(JSONObject().apply {
        put("id", e.id); put("examTitle", e.examTitle); put("grade", e.grade)
        put("subject", e.subject); put("examDate", e.examDate); put("dayName", e.dayName)
        put("sessionTime", e.sessionTime); put("syllabusScope", e.syllabusScope)
        put("roomNumber", e.roomNumber); put("maxMarks", e.maxMarks); put("instructions", e.instructions)
      })
    }
    root.put("examSchedules", schedArr)

    val annArr = JSONArray()
    _gradeAnnouncements.value.forEach { g ->
      annArr.put(JSONObject().apply {
        put("id", g.id); put("title", g.title); put("message", g.message)
        put("senderName", g.senderName); put("senderRole", g.senderRole); put("senderId", g.senderId)
        put("targetGrade", g.targetGrade); put("targetSection", g.targetSection)
        put("priority", g.priority); put("dateStr", g.dateStr); put("timestamp", g.timestamp)
      })
    }
    root.put("gradeAnnouncements", annArr)

    val logsArr = JSONArray()
    _accountCreationLogs.value.forEach { l ->
      logsArr.put(JSONObject().apply {
        put("id", l.id); put("timestamp", l.timestamp); put("formattedDate", l.formattedDate)
        put("name", l.name); put("phone", l.phone); put("email", l.email)
        put("role", l.role); put("admissionNo", l.admissionNo); put("details", l.details); put("status", l.status)
      })
    }
    root.put("accountCreationLogs", logsArr)

    val teacherAttObj = JSONObject()
    _teacherAttendance.value.forEach { (k, v) -> teacherAttObj.put(k, v) }
    root.put("teacherAttendance", teacherAttObj)

    val timetableArr = JSONArray()
    _timetableEntries.value.forEach { t ->
      timetableArr.put(JSONObject().apply {
        put("id", t.id); put("classSection", t.classSection); put("dayOfWeek", t.dayOfWeek)
        put("periodNumber", t.periodNumber); put("startTime", t.startTime); put("endTime", t.endTime)
        put("subject", t.subject); put("teacherName", t.teacherName); put("teacherId", t.teacherId)
        put("roomNumber", t.roomNumber); put("isBreak", t.isBreak)
      })
    }
    root.put("timetableEntries", timetableArr)

    val threadsArr = JSONArray()
    _messageThreads.value.forEach { th ->
      threadsArr.put(JSONObject().apply {
        put("id", th.id)
        put("participantUids", JSONArray(th.participantUids))
        put("participantNames", JSONObject(th.participantNames))
        put("participantRoles", JSONObject(th.participantRoles))
        put("studentName", th.studentName); put("classSection", th.classSection)
        put("subject", th.subject); put("lastMessageText", th.lastMessageText)
        put("lastMessageSenderUid", th.lastMessageSenderUid); put("lastMessageTime", th.lastMessageTime)
        put("unreadByUids", JSONArray(th.unreadByUids))
      })
    }
    root.put("messageThreads", threadsArr)

    val msgsObj = JSONObject()
    _messagesByThread.value.forEach { (threadId, list) ->
      val mArr = JSONArray()
      list.forEach { m ->
        mArr.put(JSONObject().apply {
          put("id", m.id); put("threadId", m.threadId)
          put("participantUids", JSONArray(m.participantUids))
          put("senderUid", m.senderUid); put("senderName", m.senderName); put("senderRole", m.senderRole)
          put("text", m.text); put("sentAtMillis", m.sentAtMillis)
        })
      }
      msgsObj.put(threadId, mArr)
    }
    root.put("messagesByThread", msgsObj)

    return root
  }

  private fun restoreStateFromJson(root: JSONObject): Boolean {
    return try {
      val langCode = root.optString("currentLanguage", "en")
      _currentLanguage.value = AppLanguage.fromCode(langCode)

      val usersList = mutableListOf<UserProfile>()
      val usersArr = root.optJSONArray("users") ?: JSONArray()
      for (i in 0 until usersArr.length()) {
        val o = usersArr.getJSONObject(i)
        usersList.add(
          UserProfile(
            id = o.optString("id"),
            name = o.optString("name"),
            email = o.optString("email"),
            phone = o.optString("phone"),
            dob = o.optString("dob"),
            admissionNo = o.optString("admissionNo"),
            role = o.optString("role", UserRole.PARENT.name),
            status = o.optString("status", AccountStatus.APPROVED.name),
            linkedStudentIds = o.optJSONArray("linkedStudentIds").toStringList(),
            assignedClasses = o.optJSONArray("assignedClasses").toStringList(),
            assignedRouteId = o.optString("assignedRouteId"),
            usesSchoolVan = o.optBoolean("usesSchoolVan", false),
            vanName = o.optString("vanName"),
            language = o.optString("language", "en"),
            classTeacherFor = o.optString("classTeacherFor"),
            subjectSpecialization = o.optString("subjectSpecialization"),
            subjectClasses = o.optJSONArray("subjectClasses").toStringList(),
            isAlsoParent = o.optBoolean("isAlsoParent", false),
            classSubjectsMap = o.optJSONObject("classSubjectsMap").toStringMap(),
            compositeRoleTitle = o.optString("compositeRoleTitle"),
            customRoleTitle = o.optString("customRoleTitle"),
            permissions = o.optJSONArray("permissions").toStringList()
          )
        )
      }
      _allUsers.value = usersList

      val studentsList = mutableListOf<Student>()
      val studentsArr = root.optJSONArray("students") ?: JSONArray()
      for (i in 0 until studentsArr.length()) {
        val o = studentsArr.getJSONObject(i)
        studentsList.add(
          Student(
            id = o.optString("id"),
            admissionNo = o.optString("admissionNo"),
            name = o.optString("name"),
            grade = o.optString("grade"),
            section = o.optString("section"),
            dob = o.optString("dob"),
            gender = o.optString("gender", "Male"),
            parentPhone = o.optString("parentPhone"),
            parentName = o.optString("parentName"),
            vanRouteId = o.optString("vanRouteId"),
            vanStop = o.optString("vanStop"),
            rollNo = o.optInt("rollNo", i + 1),
            isPresentToday = o.optBoolean("isPresentToday", true),
            attendanceRate = o.optDouble("attendanceRate", 0.0).toFloat(),
            usesSchoolVan = o.optBoolean("usesSchoolVan", false),
            vanName = o.optString("vanName")
          )
        )
      }
      _students.value = studentsList

      val routesList = mutableListOf<VanRoute>()
      val routesArr = root.optJSONArray("vanRoutes") ?: JSONArray()
      for (i in 0 until routesArr.length()) {
        val o = routesArr.getJSONObject(i)
        routesList.add(
          VanRoute(
            id = o.optString("id"),
            routeNumber = o.optString("routeNumber"),
            routeName = o.optString("routeName"),
            busName = o.optString("busName"),
            driverId = o.optString("driverId"),
            driverName = o.optString("driverName"),
            driverPhone = o.optString("driverPhone"),
            vehicleNumber = o.optString("vehicleNumber"),
            isActive = o.optBoolean("isActive", false),
            currentLat = o.optDouble("currentLat", 11.0545),
            currentLng = o.optDouble("currentLng", 77.3482),
            speedKmh = o.optInt("speedKmh", 0),
            nextStop = o.optString("nextStop"),
            stops = o.optJSONArray("stops").toStringList(),
            studentsOnBoard = o.optJSONArray("studentsOnBoard").toStringList(),
            currentStopIndex = o.optInt("currentStopIndex", 0),
            isArrivedAtSchool = o.optBoolean("isArrivedAtSchool", false),
            tripId = o.optString("tripId", "trip-default"),
            headingDegrees = o.optDouble("headingDegrees", 45.0).toFloat(),
            lastUpdated = o.optLong("lastUpdated", System.currentTimeMillis())
          )
        )
      }
      _vanRoutes.value = routesList

      val busNamesFromJson = root.optJSONArray("activeBusNames").toStringList()
      val mergedBuses = (busNamesFromJson + routesList.mapNotNull { it.displayBusName.takeIf { b -> b.isNotBlank() } }).distinct()
      _allActiveBusNames.value = mergedBuses

      val attList = mutableListOf<AttendanceRecord>()
      val attArr = root.optJSONArray("attendance") ?: JSONArray()
      for (i in 0 until attArr.length()) {
        val o = attArr.getJSONObject(i)
        attList.add(
          AttendanceRecord(
            id = o.optString("id"),
            studentId = o.optString("studentId"),
            studentName = o.optString("studentName"),
            grade = o.optString("grade"),
            section = o.optString("section"),
            date = o.optString("date"),
            session = o.optString("session", "FULL_DAY"),
            status = o.optString("status", AttendanceStatus.PRESENT.name),
            reason = o.optString("reason"),
            markedByTeacherId = o.optString("markedByTeacherId")
          )
        )
      }
      _attendanceRecords.value = attList

      val marksList = mutableListOf<ExamMark>()
      val marksArr = root.optJSONArray("examMarks") ?: JSONArray()
      for (i in 0 until marksArr.length()) {
        val o = marksArr.getJSONObject(i)
        marksList.add(
          ExamMark(
            id = o.optString("id"),
            studentId = o.optString("studentId"),
            studentName = o.optString("studentName"),
            grade = o.optString("grade"),
            section = o.optString("section"),
            examName = o.optString("examName"),
            subjectMarks = o.optJSONObject("subjectMarks").toIntMap(),
            totalMarks = o.optInt("totalMarks", 0),
            maxMarks = o.optInt("maxMarks", 100),
            percentage = o.optDouble("percentage", 0.0).toFloat(),
            gradeLetter = o.optString("gradeLetter", "A")
          )
        )
      }
      _examMarks.value = marksList

      val leavesList = mutableListOf<LeaveApplication>()
      val leavesArr = root.optJSONArray("leaves") ?: JSONArray()
      for (i in 0 until leavesArr.length()) {
        val o = leavesArr.getJSONObject(i)
        leavesList.add(
          LeaveApplication(
            id = o.optString("id"),
            studentId = o.optString("studentId"),
            studentName = o.optString("studentName"),
            grade = o.optString("grade"),
            section = o.optString("section"),
            parentId = o.optString("parentId"),
            parentName = o.optString("parentName"),
            startDate = o.optString("startDate"),
            endDate = o.optString("endDate"),
            reason = o.optString("reason"),
            status = o.optString("status", LeaveStatus.PENDING_TEACHER.name),
            teacherRemarks = o.optString("teacherRemarks"),
            principalRemarks = o.optString("principalRemarks"),
            appliedDate = o.optString("appliedDate")
          )
        )
      }
      _leaves.value = leavesList

      val noticesList = mutableListOf<SchoolNotice>()
      val noticesArr = root.optJSONArray("notices") ?: JSONArray()
      for (i in 0 until noticesArr.length()) {
        val o = noticesArr.getJSONObject(i)
        val ev = o.optString("eventDate").takeIf { it.isNotBlank() }
        noticesList.add(
          SchoolNotice(
            id = o.optString("id"),
            title = o.optString("title"),
            content = o.optString("content"),
            category = o.optString("category", NoticeCategory.CIRCULAR.name),
            targetAudience = o.optString("targetAudience", "ALL"),
            targetClasses = o.optJSONArray("targetClasses").toStringList(),
            authorName = o.optString("authorName"),
            authorRole = o.optString("authorRole"),
            date = o.optString("date"),
            eventDate = ev
          )
        )
      }
      _notices.value = noticesList

      val hwList = mutableListOf<com.example.data.model.HomeworkAssignment>()
      val hwArr = root.optJSONArray("homework") ?: JSONArray()
      for (i in 0 until hwArr.length()) {
        val o = hwArr.getJSONObject(i)
        hwList.add(
          com.example.data.model.HomeworkAssignment(
            id = o.optString("id"),
            title = o.optString("title"),
            subject = o.optString("subject"),
            description = o.optString("description"),
            targetClasses = o.optJSONArray("targetClasses").toStringList(),
            teacherId = o.optString("teacherId"),
            teacherName = o.optString("teacherName"),
            assignedDate = o.optString("assignedDate"),
            dueDate = o.optString("dueDate"),
            priority = o.optString("priority", "NORMAL"),
            aiGeneratedAssistance = o.optString("aiGeneratedAssistance"),
            timestamp = o.optLong("timestamp", System.currentTimeMillis())
          )
        )
      }
      _homework.value = hwList

      val repList = mutableListOf<com.example.data.model.DigitalProgressReport>()
      val repArr = root.optJSONArray("progressReports") ?: JSONArray()
      for (i in 0 until repArr.length()) {
        val o = repArr.getJSONObject(i)
        repList.add(
          com.example.data.model.DigitalProgressReport(
            id = o.optString("id"),
            studentId = o.optString("studentId"),
            studentName = o.optString("studentName"),
            grade = o.optString("grade"),
            section = o.optString("section"),
            examName = o.optString("examName"),
            term = o.optString("term"),
            subjectMarks = o.optJSONObject("subjectMarks").toIntMap(),
            totalMarks = o.optInt("totalMarks", 0),
            maxMarks = o.optInt("maxMarks", 500),
            percentage = o.optDouble("percentage", 0.0).toFloat(),
            gradeLetter = o.optString("gradeLetter", "A"),
            qualitativeFeedback = o.optString("qualitativeFeedback"),
            academicStrengths = o.optString("academicStrengths"),
            areasForImprovement = o.optString("areasForImprovement"),
            teacherConductRemarks = o.optString("teacherConductRemarks"),
            teacherName = o.optString("teacherName"),
            teacherId = o.optString("teacherId"),
            principalSignature = o.optBoolean("principalSignature", true),
            reportDate = o.optString("reportDate"),
            isPublished = o.optBoolean("isPublished", true)
          )
        )
      }
      _progressReports.value = repList

      val schedList = mutableListOf<com.example.data.model.ExamScheduleItem>()
      val schedArr = root.optJSONArray("examSchedules") ?: JSONArray()
      for (i in 0 until schedArr.length()) {
        val o = schedArr.getJSONObject(i)
        schedList.add(
          com.example.data.model.ExamScheduleItem(
            id = o.optString("id"),
            examTitle = o.optString("examTitle"),
            grade = o.optString("grade"),
            subject = o.optString("subject"),
            examDate = o.optString("examDate"),
            dayName = o.optString("dayName"),
            sessionTime = o.optString("sessionTime"),
            syllabusScope = o.optString("syllabusScope"),
            roomNumber = o.optString("roomNumber"),
            maxMarks = o.optInt("maxMarks", 100),
            instructions = o.optString("instructions")
          )
        )
      }
      _examSchedules.value = schedList

      val annList = mutableListOf<com.example.data.model.GradeAnnouncement>()
      val annArr = root.optJSONArray("gradeAnnouncements") ?: JSONArray()
      for (i in 0 until annArr.length()) {
        val o = annArr.getJSONObject(i)
        annList.add(
          com.example.data.model.GradeAnnouncement(
            id = o.optString("id"),
            title = o.optString("title"),
            message = o.optString("message"),
            senderName = o.optString("senderName"),
            senderRole = o.optString("senderRole"),
            senderId = o.optString("senderId"),
            targetGrade = o.optString("targetGrade"),
            targetSection = o.optString("targetSection"),
            priority = o.optString("priority", "NORMAL"),
            dateStr = o.optString("dateStr"),
            timestamp = o.optLong("timestamp", System.currentTimeMillis())
          )
        )
      }
      _gradeAnnouncements.value = annList

      val logsList = mutableListOf<com.example.data.model.AccountCreationLog>()
      val logsArr = root.optJSONArray("accountCreationLogs") ?: JSONArray()
      for (i in 0 until logsArr.length()) {
        val o = logsArr.getJSONObject(i)
        logsList.add(
          com.example.data.model.AccountCreationLog(
            id = o.optString("id"),
            timestamp = o.optLong("timestamp", System.currentTimeMillis()),
            formattedDate = o.optString("formattedDate"),
            name = o.optString("name"),
            phone = o.optString("phone"),
            email = o.optString("email"),
            role = o.optString("role"),
            admissionNo = o.optString("admissionNo"),
            details = o.optString("details"),
            status = o.optString("status")
          )
        )
      }
      _accountCreationLogs.value = logsList

      val tAttMap = linkedMapOf<String, Boolean>()
      val tAttObj = root.optJSONObject("teacherAttendance")
      tAttObj?.keys()?.forEach { k -> tAttMap[k] = tAttObj.optBoolean(k, true) }
      _teacherAttendance.value = tAttMap

      val ttArr = root.optJSONArray("timetableEntries") ?: JSONArray()
      val ttList = mutableListOf<com.example.data.model.TimetableEntry>()
      for (i in 0 until ttArr.length()) {
        val o = ttArr.optJSONObject(i) ?: continue
        ttList.add(
          com.example.data.model.TimetableEntry(
            id = o.optString("id"),
            classSection = o.optString("classSection", "10-A"),
            dayOfWeek = o.optString("dayOfWeek", "MON"),
            periodNumber = o.optInt("periodNumber", 1),
            startTime = o.optString("startTime", "09:00 AM"),
            endTime = o.optString("endTime", "09:45 AM"),
            subject = o.optString("subject"),
            teacherName = o.optString("teacherName"),
            teacherId = o.optString("teacherId"),
            roomNumber = o.optString("roomNumber"),
            isBreak = o.optBoolean("isBreak", false)
          )
        )
      }
      _timetableEntries.value = ttList

      val thArr = root.optJSONArray("messageThreads") ?: JSONArray()
      val thList = mutableListOf<com.example.data.model.DirectMessageThread>()
      for (i in 0 until thArr.length()) {
        val o = thArr.optJSONObject(i) ?: continue
        thList.add(
          com.example.data.model.DirectMessageThread(
            id = o.optString("id"),
            participantUids = o.optJSONArray("participantUids").toStringList(),
            participantNames = o.optJSONObject("participantNames").toStringMap(),
            participantRoles = o.optJSONObject("participantRoles").toStringMap(),
            studentName = o.optString("studentName"),
            classSection = o.optString("classSection"),
            subject = o.optString("subject"),
            lastMessageText = o.optString("lastMessageText"),
            lastMessageSenderUid = o.optString("lastMessageSenderUid"),
            lastMessageTime = o.optLong("lastMessageTime", System.currentTimeMillis()),
            unreadByUids = o.optJSONArray("unreadByUids").toStringList()
          )
        )
      }
      _messageThreads.value = thList

      val msgsRoot = root.optJSONObject("messagesByThread")
      val restoredMsgs = linkedMapOf<String, List<com.example.data.model.DirectMessage>>()
      msgsRoot?.keys()?.forEach { threadId ->
        val mArr = msgsRoot.optJSONArray(threadId) ?: JSONArray()
        val mList = mutableListOf<com.example.data.model.DirectMessage>()
        for (i in 0 until mArr.length()) {
          val o = mArr.optJSONObject(i) ?: continue
          mList.add(
            com.example.data.model.DirectMessage(
              id = o.optString("id"),
              threadId = o.optString("threadId", threadId),
              participantUids = o.optJSONArray("participantUids").toStringList(),
              senderUid = o.optString("senderUid"),
              senderName = o.optString("senderName"),
              senderRole = o.optString("senderRole"),
              text = o.optString("text"),
              sentAtMillis = o.optLong("sentAtMillis", System.currentTimeMillis())
            )
          )
        }
        restoredMsgs[threadId] = mList.sortedBy { it.sentAtMillis }
      }
      _messagesByThread.value = restoredMsgs

      val curUserId = root.optString("currentUserId", "")
      if (curUserId.isNotBlank()) {
        _currentUser.value = usersList.firstOrNull { it.id == curUserId }
      }
      rebuildStaffContacts(persistToCloud = false)
      true
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Error restoring JSON state: ${e.message}")
      false
    }
  }

  fun resetDemoData() {
    if (!isDemoMode) return
    seedDemoTiruppurData()
    saveLocalState()
    addNotification("🔄 Interactive Demo dataset reset to initial Tiruppur snapshot.")
  }

  /**
   * Seeds realistic Tiruppur JMHSS demo data strictly when BuildConfig.IS_DEMO_MODE == true.
   * Never executed in the Real Working App build.
   */
  private fun seedDemoTiruppurData() {
    val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val todayDisplay = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

    val principalUser = UserProfile(
      id = "demo-principal-1",
      name = "Dr. S. Padmavathi",
      email = "principal@jayanthimatric.edu.in",
      phone = "9842201001",
      admissionNo = "001",
      role = UserRole.PRINCIPAL.name,
      status = AccountStatus.APPROVED.name
    )
    val correspondentUser = UserProfile(
      id = "demo-correspondent-1",
      name = "Thiru R. Balasubramanian",
      email = "correspondent@jayanthimatric.edu.in",
      phone = "9842201002",
      admissionNo = "002",
      role = UserRole.CORRESPONDENT.name,
      status = AccountStatus.APPROVED.name
    )
    val staffUser = UserProfile(
      id = "demo-staff-1",
      name = "Mr. M. Karthikeyan",
      email = "office@jayanthimatric.edu.in",
      phone = "9842201003",
      admissionNo = "003",
      role = UserRole.MANAGEMENT.name,
      status = AccountStatus.APPROVED.name,
      customRoleTitle = "Office Superintendent"
    )
    val teacher1 = UserProfile(
      id = "demo-teacher-1",
      name = "Prof. K. Sundararajan",
      email = "sundar@jayanthimatric.edu.in",
      phone = "9842211229",
      role = UserRole.TEACHER.name,
      status = AccountStatus.APPROVED.name,
      classTeacherFor = "10-A",
      subjectSpecialization = "Mathematics",
      subjectClasses = listOf("10-A", "9-B"),
      assignedClasses = listOf("10-A", "9-B"),
      classSubjectsMap = mapOf("10-A" to "Mathematics", "9-B" to "Physics")
    )
    val teacher2 = UserProfile(
      id = "demo-teacher-2",
      name = "Mrs. Meenakshi S.",
      email = "meenakshi@jayanthimatric.edu.in",
      phone = "9842211230",
      role = UserRole.TEACHER.name,
      status = AccountStatus.APPROVED.name,
      classTeacherFor = "LKG-A",
      subjectSpecialization = "English",
      subjectClasses = listOf("LKG-A", "UKG-A", "8-A"),
      assignedClasses = listOf("LKG-A", "UKG-A", "8-A"),
      classSubjectsMap = mapOf("LKG-A" to "English & Rhymes", "UKG-A" to "Numbers & Phonics", "8-A" to "English")
    )
    val driver1 = UserProfile(
      id = "demo-driver-1",
      name = "Mr. Shanmugam V.",
      email = "driver1@jayanthimatric.edu.in",
      phone = "9789033445",
      role = UserRole.DRIVER.name,
      status = AccountStatus.APPROVED.name,
      assignedRouteId = "demo-route-1",
      vanName = "Van 1"
    )
    val driver2 = UserProfile(
      id = "demo-driver-2",
      name = "Mr. Murugan P.",
      email = "driver2@jayanthimatric.edu.in",
      phone = "9789033446",
      role = UserRole.DRIVER.name,
      status = AccountStatus.APPROVED.name,
      assignedRouteId = "demo-route-2",
      vanName = "Van 2"
    )
    val parent1 = UserProfile(
      id = "demo-parent-1",
      name = "Mrs. Kavitha Ramesh",
      email = "kavitha.tiruppur@gmail.com",
      phone = "9842255661",
      admissionNo = "2026101",
      role = UserRole.PARENT.name,
      status = AccountStatus.APPROVED.name,
      linkedStudentIds = listOf("demo-stud-1", "demo-stud-2")
    )
    val parent2 = UserProfile(
      id = "demo-parent-2",
      name = "Mr. Senthil Kumar N.",
      email = "senthil.kn@gmail.com",
      phone = "9842255662",
      admissionNo = "2026103",
      role = UserRole.PARENT.name,
      status = AccountStatus.APPROVED.name,
      linkedStudentIds = listOf("demo-stud-3", "demo-stud-4")
    )
    val parent3 = UserProfile(
      id = "demo-parent-3",
      name = "Dr. Anandhi G.",
      email = "anandhi.g@gmail.com",
      phone = "9842255663",
      admissionNo = "2026105",
      role = UserRole.PARENT.name,
      status = AccountStatus.APPROVED.name,
      linkedStudentIds = listOf("demo-stud-5")
    )

    val demoStudents = listOf(
      Student(
        id = "demo-stud-1",
        admissionNo = "2026101",
        name = "Kavin R.",
        grade = "10",
        section = "A",
        dob = "2011-05-14",
        gender = "Male",
        parentPhone = "9842255661",
        parentName = "Mrs. Kavitha Ramesh",
        vanRouteId = "demo-route-1",
        vanStop = "Arulpuram Bus Stop",
        rollNo = 1,
        isPresentToday = true,
        attendanceRate = 95.8f,
        usesSchoolVan = true,
        vanName = "Van 1"
      ),
      Student(
        id = "demo-stud-2",
        admissionNo = "2026102",
        name = "Diya R.",
        grade = "LKG",
        section = "A",
        dob = "2021-08-22",
        gender = "Female",
        parentPhone = "9842255661",
        parentName = "Mrs. Kavitha Ramesh",
        vanRouteId = "",
        vanStop = "",
        rollNo = 2,
        isPresentToday = true,
        attendanceRate = 92.0f,
        usesSchoolVan = false,
        vanName = ""
      ),
      Student(
        id = "demo-stud-3",
        admissionNo = "2026103",
        name = "Aarav S.",
        grade = "10",
        section = "A",
        dob = "2011-02-19",
        gender = "Male",
        parentPhone = "9842255662",
        parentName = "Mr. Senthil Kumar N.",
        vanRouteId = "demo-route-2",
        vanStop = "Palladam Road Junction",
        rollNo = 3,
        isPresentToday = false,
        attendanceRate = 84.5f,
        usesSchoolVan = true,
        vanName = "Van 2"
      ),
      Student(
        id = "demo-stud-4",
        admissionNo = "2026104",
        name = "Niharika S.",
        grade = "8",
        section = "A",
        dob = "2013-07-04",
        gender = "Female",
        parentPhone = "9842255662",
        parentName = "Mr. Senthil Kumar N.",
        vanRouteId = "demo-route-1",
        vanStop = "Veerapandi Ring Road",
        rollNo = 4,
        isPresentToday = true,
        attendanceRate = 97.2f,
        usesSchoolVan = true,
        vanName = "Van 1"
      ),
      Student(
        id = "demo-stud-5",
        admissionNo = "2026105",
        name = "Pranav A.",
        grade = "12",
        section = "A",
        dob = "2009-11-12",
        gender = "Male",
        parentPhone = "9842255663",
        parentName = "Dr. Anandhi G.",
        vanRouteId = "",
        vanStop = "",
        rollNo = 5,
        isPresentToday = true,
        attendanceRate = 98.5f,
        usesSchoolVan = false,
        vanName = ""
      )
    )

    val demoRoutes = listOf(
      VanRoute(
        id = "demo-route-1",
        routeNumber = "Van 1",
        routeName = "Van 1",
        busName = "Van 1",
        driverId = "demo-driver-1",
        driverName = "Mr. Shanmugam V.",
        driverPhone = "9789033445",
        vehicleNumber = "TN 39 J 4401",
        isActive = true,
        currentLat = 11.0421,
        currentLng = 77.3315,
        speedKmh = 31,
        nextStop = "Arulpuram Bus Stop",
        stops = listOf("Veerapandi Ring Road", "Arulpuram Bus Stop", "Jayanthi Gardens", "JMHSS Campus"),
        studentsOnBoard = listOf("Kavin R."),
        currentStopIndex = 1,
        isArrivedAtSchool = false
      ),
      VanRoute(
        id = "demo-route-2",
        routeNumber = "Van 2",
        routeName = "Van 2",
        busName = "Van 2",
        driverId = "demo-driver-2",
        driverName = "Mr. Murugan P.",
        driverPhone = "9789033446",
        vehicleNumber = "TN 39 J 4402",
        isActive = true,
        currentLat = 10.9985,
        currentLng = 77.2912,
        speedKmh = 36,
        nextStop = "Palladam Road Junction",
        stops = listOf("Palladam Road Junction", "Arulpuram Bus Stop", "JMHSS Campus"),
        studentsOnBoard = emptyList(),
        currentStopIndex = 0,
        isArrivedAtSchool = false
      ),
      VanRoute(
        id = "demo-route-3",
        routeNumber = "Van 3",
        routeName = "Van 3",
        busName = "Van 3",
        driverId = "",
        driverName = "Standby Driver",
        driverPhone = "9789033449",
        vehicleNumber = "TN 39 J 4403",
        isActive = false,
        currentLat = 11.0545,
        currentLng = 77.3482,
        speedKmh = 0,
        nextStop = "JMHSS Campus",
        stops = listOf("Tiruppur Old Bus Stand", "Kangeyam Road", "JMHSS Campus"),
        studentsOnBoard = emptyList(),
        currentStopIndex = 0,
        isArrivedAtSchool = true
      )
    )

    val demoMarks = listOf(
      ExamMark("demo-m-1", "demo-stud-1", "Kavin R.", "10", "A", "Unit Test 1", mapOf("Mathematics" to 86, "Science" to 82, "English" to 84, "Tamil" to 88), 340, 400, 85f, "A"),
      ExamMark("demo-m-2", "demo-stud-1", "Kavin R.", "10", "A", "Quarterly Exam", mapOf("Mathematics" to 92, "Science" to 88, "English" to 89, "Tamil" to 91), 360, 400, 90f, "A+"),
      ExamMark("demo-m-3", "demo-stud-1", "Kavin R.", "10", "A", "Mid-Term", mapOf("Mathematics" to 95, "Science" to 91, "English" to 90, "Tamil" to 92), 368, 400, 92f, "A+"),
      ExamMark("demo-m-4", "demo-stud-4", "Niharika S.", "8", "A", "Quarterly Exam", mapOf("English" to 91, "Mathematics" to 94, "Science" to 92), 277, 300, 92.3f, "A+")
    )

    val demoAtt = listOf(
      AttendanceRecord("att-demo-stud-1-$todayDate", "demo-stud-1", "Kavin R.", "10", "A", todayDate, "FULL_DAY", AttendanceStatus.PRESENT.name, "", "demo-teacher-1"),
      AttendanceRecord("att-demo-stud-2-$todayDate", "demo-stud-2", "Diya R.", "LKG", "A", todayDate, "FULL_DAY", AttendanceStatus.PRESENT.name, "", "demo-teacher-2"),
      AttendanceRecord("att-demo-stud-3-$todayDate", "demo-stud-3", "Aarav S.", "10", "A", todayDate, "FULL_DAY", AttendanceStatus.ABSENT.name, "Family function", "demo-teacher-1"),
      AttendanceRecord("att-demo-stud-4-$todayDate", "demo-stud-4", "Niharika S.", "8", "A", todayDate, "FULL_DAY", AttendanceStatus.PRESENT.name, "", "demo-teacher-2"),
      AttendanceRecord("att-demo-stud-5-$todayDate", "demo-stud-5", "Pranav A.", "12", "A", todayDate, "FULL_DAY", AttendanceStatus.PRESENT.name, "", "demo-teacher-1")
    )

    val demoLeaves = listOf(
      LeaveApplication("demo-leave-1", "demo-stud-3", "Aarav S.", "10", "A", "demo-parent-2", "Mr. Senthil Kumar N.", todayDisplay, todayDisplay, "Attending family wedding in Coimbatore", LeaveStatus.PENDING_TEACHER.name, "", "", todayDisplay),
      LeaveApplication("demo-leave-2", "demo-stud-1", "Kavin R.", "10", "A", "demo-parent-1", "Mrs. Kavitha Ramesh", "20 Nov 2026", "21 Nov 2026", "District Badminton Tournament", LeaveStatus.PENDING_PRINCIPAL.name, "Verified by Class Teacher — sports representation", "", todayDisplay)
    )

    val demoNotices = listOf(
      SchoolNotice("demo-notice-1", "Quarterly Open House & PTA Meet", "Parents of Classes LKG to 12 are invited to meet Class & Subject Teachers this Saturday from 09:30 AM to 01:00 PM at Jayanthi Gardens Campus.", NoticeCategory.EVENT.name, "ALL", listOf("All"), "Dr. S. Padmavathi", "Principal", todayDisplay, "Saturday"),
      SchoolNotice("demo-notice-2", "Tamil Nadu Matriculation Practical Timetable", "Class 10 & 12 lab practical sessions commence next Monday at 09:00 AM.", NoticeCategory.EXAM.name, "PARENTS", listOf("10-A", "12-A"), "Mr. M. Karthikeyan", "Office Superintendent", todayDisplay, null)
    )

    val demoHomework = listOf(
      com.example.data.model.HomeworkAssignment("demo-hw-1", "Quadratic Equations Exercise 4.2", "Mathematics", "Solve Problems 1 to 10 neatly in Homework Notebook.", listOf("10-A"), "demo-teacher-1", "Prof. K. Sundararajan", todayDate, todayDate, "HIGH", "Remember: x = (-b ± √(b² - 4ac)) / 2a"),
      com.example.data.model.HomeworkAssignment("demo-hw-2", "English Comprehension Passage", "English", "Read Lesson 3 and answer questions A & B.", listOf("8-A", "LKG-A"), "demo-teacher-2", "Mrs. Meenakshi S.", todayDate, todayDate, "NORMAL", "")
    )

    val demoReports = listOf(
      com.example.data.model.DigitalProgressReport("demo-rep-1", "demo-stud-1", "Kavin R.", "10", "A", "Quarterly Assessment", "Term 1 (2026-27)", mapOf("Mathematics" to 92, "Science" to 88, "English" to 89, "Tamil" to 91), 360, 400, 90f, "A+", "Consistent analytical problem-solving in Mathematics and Physics lab.", "Algebra, Trigonometry, Laboratory skills", "Descriptive essay pacing", "Excellent conduct", "Prof. K. Sundararajan", "demo-teacher-1", true, todayDisplay, true)
    )

    val demoExams = listOf(
      com.example.data.model.ExamScheduleItem("demo-ex-1", "Half-Yearly Examination", "10", "Mathematics", "2026-12-10", "Thursday", "10:00 AM - 01:00 PM", "Units 1 to 8 Complete", "Hall 2A", 100),
      com.example.data.model.ExamScheduleItem("demo-ex-2", "Half-Yearly Examination", "10", "Science", "2026-12-12", "Saturday", "10:00 AM - 01:00 PM", "Physics + Chemistry + Bio", "Hall 2A", 100)
    )

    _allUsers.value = listOf(principalUser, correspondentUser, staffUser, teacher1, teacher2, driver1, driver2, parent1, parent2, parent3)
    _students.value = demoStudents
    _vanRoutes.value = demoRoutes
    _allActiveBusNames.value = listOf("Van 1", "Van 2", "Van 3")
    _attendanceRecords.value = demoAtt
    _examMarks.value = demoMarks
    _leaves.value = demoLeaves
    _notices.value = demoNotices
    _homework.value = demoHomework
    _progressReports.value = demoReports
    _examSchedules.value = demoExams

    val demoTimetable = listOf(
      com.example.data.model.TimetableEntry("demo-tt-1", "10-A", "MON", 1, "09:00 AM", "09:45 AM", "Mathematics", "Prof. K. Sundararajan", "demo-teacher-1", "Room 201"),
      com.example.data.model.TimetableEntry("demo-tt-2", "10-A", "MON", 2, "09:45 AM", "10:30 AM", "Physics & Lab", "Prof. K. Sundararajan", "demo-teacher-1", "Science Lab"),
      com.example.data.model.TimetableEntry("demo-tt-3", "10-A", "MON", 3, "10:30 AM", "10:45 AM", "Morning Break", isBreak = true),
      com.example.data.model.TimetableEntry("demo-tt-4", "10-A", "MON", 4, "10:45 AM", "11:30 AM", "English Literature", "Mrs. R. Meenakshi", "demo-teacher-2", "Room 201"),
      com.example.data.model.TimetableEntry("demo-tt-5", "10-A", "TUE", 1, "09:00 AM", "09:45 AM", "Tamil", "Mrs. R. Meenakshi", "demo-teacher-2", "Room 201"),
      com.example.data.model.TimetableEntry("demo-tt-6", "10-A", "TUE", 2, "09:45 AM", "10:30 AM", "Mathematics", "Prof. K. Sundararajan", "demo-teacher-1", "Room 201"),
      com.example.data.model.TimetableEntry("demo-tt-7", "10-A", "WED", 1, "09:00 AM", "09:45 AM", "Science", "Prof. K. Sundararajan", "demo-teacher-1", "Room 201"),
      com.example.data.model.TimetableEntry("demo-tt-8", "10-A", "THU", 1, "09:00 AM", "09:45 AM", "Social Science", "Mrs. R. Meenakshi", "demo-teacher-2", "Room 201"),
      com.example.data.model.TimetableEntry("demo-tt-9", "10-A", "FRI", 1, "09:00 AM", "09:45 AM", "Mathematics", "Prof. K. Sundararajan", "demo-teacher-1", "Room 201"),
      com.example.data.model.TimetableEntry("demo-tt-10", "10-A", "SAT", 1, "09:00 AM", "10:00 AM", "Weekly Unit Review", "Prof. K. Sundararajan", "demo-teacher-1", "Room 201"),
      com.example.data.model.TimetableEntry("demo-tt-11", "8-A", "MON", 1, "09:00 AM", "09:45 AM", "English", "Mrs. R. Meenakshi", "demo-teacher-2", "Room 104"),
      com.example.data.model.TimetableEntry("demo-tt-12", "8-A", "MON", 2, "09:45 AM", "10:30 AM", "Mathematics", "Prof. K. Sundararajan", "demo-teacher-1", "Room 104")
    )
    _timetableEntries.value = demoTimetable

    val nowDemo = System.currentTimeMillis()
    val demoThread = com.example.data.model.DirectMessageThread(
      id = "demo-dm-1",
      participantUids = listOf("demo-parent-1", "demo-teacher-1"),
      participantNames = mapOf("demo-parent-1" to "Mr. Ramesh K.", "demo-teacher-1" to "Prof. K. Sundararajan"),
      participantRoles = mapOf("demo-parent-1" to "PARENT", "demo-teacher-1" to "TEACHER"),
      studentName = "Kavin R.",
      classSection = "10-A",
      subject = "Trigonometry Practice",
      lastMessageText = "Kavin solved all 12 practice problems accurately today!",
      lastMessageSenderUid = "demo-teacher-1",
      lastMessageTime = nowDemo - 120_000L,
      unreadByUids = listOf("demo-parent-1")
    )
    _messageThreads.value = listOf(demoThread)
    _messagesByThread.value = mapOf(
      "demo-dm-1" to listOf(
        com.example.data.model.DirectMessage(
          id = "demo-msg-1",
          threadId = "demo-dm-1",
          participantUids = demoThread.participantUids,
          senderUid = "demo-parent-1",
          senderName = "Mr. Ramesh K.",
          senderRole = "PARENT",
          text = "Good afternoon Sir, could you confirm which worksheet Kavin should revise tonight?",
          sentAtMillis = nowDemo - 600_000L
        ),
        com.example.data.model.DirectMessage(
          id = "demo-msg-2",
          threadId = "demo-dm-1",
          participantUids = demoThread.participantUids,
          senderUid = "demo-teacher-1",
          senderName = "Prof. K. Sundararajan",
          senderRole = "TEACHER",
          text = "Kavin solved all 12 practice problems accurately today! Please revise Exercise 6.2 Q1–Q5.",
          sentAtMillis = nowDemo - 120_000L
        )
      )
    )

    _teacherAttendance.value = mapOf("demo-teacher-1" to true, "demo-teacher-2" to true)
    _notifications.value = listOf(
      "✨ Demo Sandbox Ready: Tiruppur JMHSS sample classes, live buses (Van 1, Van 2), and multi-role portals loaded."
    )
    rebuildStaffContacts(persistToCloud = false)
  }
}


