package com.example.data.repository

import android.content.Context
import android.util.Log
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
import com.example.data.model.SalemTransportLocations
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SchoolRepository(private val context: Context) {

  val databaseRegion: String = "asia-south1 (Mumbai / South India - Nearest Datacenter to Tiruppur, Tamil Nadu)"
  val databaseLatency: String = "< 25ms"

  // Dynamic Bus Names collected from Driver Logins, Principal renames, and JMHSS Fleet
  private val _allActiveBusNames = MutableStateFlow<List<String>>(
    listOf(
      "Van 01 - Palladam Route",
      "Van 02 - Arulpuram Route",
      "Van 03 - Veerapandi Route",
      "Van 04 - Tiruppur Town Route",
      "Van 05 - Kangeyam Road"
    )
  )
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

  // Offline Mode simulator state (or live device state)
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
  }

  // Active user session (null when unauthenticated)
  private val _currentUser = MutableStateFlow<UserProfile?>(null)
  val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

  fun signOut() {
    _currentUser.value = null
    addNotification("Signed out of school portal.")
  }

  // All registered users (for Principal management)
  private val _allUsers = MutableStateFlow<List<UserProfile>>(createInitialUsers())
  val allUsers: StateFlow<List<UserProfile>> = _allUsers.asStateFlow()

  // Students in school
  private val _students = MutableStateFlow<List<Student>>(createInitialStudents())
  val students: StateFlow<List<Student>> = _students.asStateFlow()

  // Attendance Records
  private val _attendanceRecords = MutableStateFlow<List<AttendanceRecord>>(createInitialAttendance())
  val attendanceRecords: StateFlow<List<AttendanceRecord>> = _attendanceRecords.asStateFlow()

  // Exam marks
  private val _examMarks = MutableStateFlow<List<ExamMark>>(createInitialMarks())
  val examMarks: StateFlow<List<ExamMark>> = _examMarks.asStateFlow()

  // Leave Applications
  private val _leaves = MutableStateFlow<List<LeaveApplication>>(createInitialLeaves())
  val leaves: StateFlow<List<LeaveApplication>> = _leaves.asStateFlow()

  // Van Routes
  private val _vanRoutes = MutableStateFlow<List<VanRoute>>(createInitialVanRoutes())
  val vanRoutes: StateFlow<List<VanRoute>> = _vanRoutes.asStateFlow()

  // Notices & Circulars
  private val _notices = MutableStateFlow<List<SchoolNotice>>(createInitialNotices())
  val notices: StateFlow<List<SchoolNotice>> = _notices.asStateFlow()

  // Homework & Assignments
  private val _homework = MutableStateFlow<List<com.example.data.model.HomeworkAssignment>>(emptyList())
  val homework: StateFlow<List<com.example.data.model.HomeworkAssignment>> = _homework.asStateFlow()

  // Digital Progress Reports with Qualitative Feedback
  private val _progressReports = MutableStateFlow<List<com.example.data.model.DigitalProgressReport>>(createInitialProgressReports())
  val progressReports: StateFlow<List<com.example.data.model.DigitalProgressReport>> = _progressReports.asStateFlow()

  // Upcoming Exam Schedules
  private val _examSchedules = MutableStateFlow<List<com.example.data.model.ExamScheduleItem>>(createInitialExamSchedules())
  val examSchedules: StateFlow<List<com.example.data.model.ExamScheduleItem>> = _examSchedules.asStateFlow()

  // Internal Messaging & Grade Announcements
  private val _gradeAnnouncements = MutableStateFlow<List<com.example.data.model.GradeAnnouncement>>(createInitialGradeAnnouncements())
  val gradeAnnouncements: StateFlow<List<com.example.data.model.GradeAnnouncement>> = _gradeAnnouncements.asStateFlow()

  // School Staff & Teachers Contact Directory
  private val _staffContacts = MutableStateFlow<List<com.example.data.model.StaffContact>>(createInitialStaffContacts())
  val staffContacts: StateFlow<List<com.example.data.model.StaffContact>> = _staffContacts.asStateFlow()

  // Alerts & Notifications list (for toast / in-app notification center)
  private val _notifications = MutableStateFlow<List<String>>(
    listOf(
      "Welcome to Jayanthi Matric Hr. Sec. School (Tirupur - 5).",
      "School van Route #4 morning trip is ready."
    )
  )
  val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

  // Account Creation Audit Logs (Real Institution Registration Log)
  private val _accountCreationLogs = MutableStateFlow<List<com.example.data.model.AccountCreationLog>>(createInitialAccountLogs())
  val accountCreationLogs: StateFlow<List<com.example.data.model.AccountCreationLog>> = _accountCreationLogs.asStateFlow()

  // Teacher Attendance Tracker (Total Teachers Present KPI)
  private val _teacherAttendance = MutableStateFlow<Map<String, Boolean>>(createInitialTeacherAttendance())
  val teacherAttendance: StateFlow<Map<String, Boolean>> = _teacherAttendance.asStateFlow()

  fun toggleTeacherAttendance(teacherId: String) {
    val current = _teacherAttendance.value
    val currentStatus = current[teacherId] ?: true
    _teacherAttendance.value = current + (teacherId to !currentStatus)
    addNotification("Faculty attendance status updated.")
  }

  init {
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
        }
      },
      onNetworkLost = {
        addNotification("📶 Network disconnected: Driver trip events will cache offline in Room.")
      }
    )
  }

  fun addNotification(message: String) {
    val updated = listOf(message) + _notifications.value
    _notifications.value = updated.take(20)
  }

  // --- Role Switching for Evaluation & Testing ---
  fun switchRole(role: UserRole) {
    val user = _allUsers.value.firstOrNull { it.userRole == role }
      ?: when (role) {
        UserRole.PARENT -> createDefaultParentProfile()
        UserRole.TEACHER -> createDefaultTeacherProfile()
        UserRole.DRIVER -> createDefaultDriverProfile()
        UserRole.PRINCIPAL -> createDefaultPrincipalProfile()
        UserRole.MANAGEMENT -> createDefaultManagementProfile()
        UserRole.CORRESPONDENT -> createDefaultCorrespondentProfile()
      }
    _currentUser.value = user
    _currentLanguage.value = user.appLanguage
    addNotification("Switched to role: ${role.displayName}")

    if (role == UserRole.PARENT) {
      StudentBirthdayBackgroundService.startService(context, user.phone, user.id)
      checkAndSendBirthdayNotification(forceResend = false)
    }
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
        val childAdmission = childData.admissionNo.ifBlank { "JMHSS-2024-${8000 + (100..999).random()}" }
        val newStudent = Student(
          id = "stud-reg-${newId.take(4)}-$index",
          admissionNo = childAdmission,
          name = childData.name.ifBlank { "Child ${index + 1}" },
          grade = childData.grade.ifBlank { "10" },
          section = childData.section.ifBlank { "A" },
          dob = childData.dob.ifBlank { "2012-05-15" },
          gender = childData.gender.ifBlank { "Male" },
          parentPhone = phone.trim(),
          parentName = name.trim(),
          vanRouteId = if (childData.usesSchoolVan) (if (childData.vanName.isNotBlank()) childData.vanName else if (childData.vanStop.isNotBlank()) "route-4" else "Van 01") else "",
          vanStop = if (childData.usesSchoolVan) (if (childData.vanStop.isNotBlank()) childData.vanStop else if (childData.vanName.isNotBlank()) childData.vanName else "School Van") else "",
          rollNo = 10 + index,
          isPresentToday = true,
          attendanceRate = 96.0f
        )
        registeredStudentIds.add(newStudent.id)
        _students.value = _students.value + newStudent

        val todayDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val initialAtt = AttendanceRecord(
          id = "att-${newStudent.id}-$todayDate",
          studentId = newStudent.id,
          studentName = newStudent.name,
          grade = newStudent.grade,
          section = newStudent.section,
          date = todayDate,
          status = AttendanceStatus.PRESENT.name
        )
        _attendanceRecords.value = _attendanceRecords.value + initialAtt

        val initialMark = ExamMark(
          id = "mark-${newStudent.id}-term",
          studentId = newStudent.id,
          studentName = newStudent.name,
          grade = newStudent.grade,
          section = newStudent.section,
          examName = "Term Assessment",
          subjectMarks = mapOf(
            "Tamil" to 92,
            "English" to 90,
            "Mathematics" to 95,
            "Science" to 91,
            "Social Studies" to 93
          ),
          totalMarks = 461,
          maxMarks = 500,
          percentage = 92.2f,
          gradeLetter = "A+"
        )
        _examMarks.value = _examMarks.value + initialMark
      }
      checkAndSendBirthdayNotification(studentId = null, forceResend = false)
    }

    // If driver supplied van name or number during registration
    var driverRouteId = "route-4"
    if (requestedRole == UserRole.DRIVER && driverVanDetails.isNotBlank()) {
      driverRouteId = "route-driver-${newId.take(6)}"
      val customRoute = VanRoute(
        id = driverRouteId,
        routeNumber = driverVanDetails.take(15),
        routeName = "$driverVanDetails - Palladam Road Route",
        driverId = newId,
        driverName = name.trim(),
        driverPhone = phone.trim(),
        vehicleNumber = if (driverVanDetails.contains("TN", ignoreCase = true)) driverVanDetails else "TN 39 AY 5489",
        isActive = false,
        speedKmh = 0,
        nextStop = "Jayanthi Gardens Depot / Ready",
        stops = listOf("Jayanthi Gardens", "Arulpuram", "Palladam Road", "JMHSS Campus"),
        studentsOnBoard = emptyList(),
        currentStopIndex = 0,
        isArrivedAtSchool = false
      )
      _vanRoutes.value = _vanRoutes.value + customRoute
    }

    val linkedIds = if (requestedRole == UserRole.PARENT || isAlsoParent) {
      if (registeredStudentIds.isNotEmpty()) {
        registeredStudentIds
      } else {
        _students.value.filter { it.admissionNo.equals(admissionNo.trim(), ignoreCase = true) }.map { it.id }
          .ifEmpty { if (requestedRole == UserRole.PARENT) listOf("stud-1") else emptyList() }
      }
    } else emptyList()

    val combinedClasses = mutableListOf<String>()
    if (classTeacherFor.isNotBlank()) combinedClasses.add(classTeacherFor)
    if (assignedClass.isNotBlank() && !combinedClasses.contains(assignedClass)) combinedClasses.add(assignedClass)
    subjectClasses.forEach { if (!combinedClasses.contains(it)) combinedClasses.add(it) }
    if (combinedClasses.isEmpty()) combinedClasses.add("10-A")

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
      vanName = if (requestedRole == UserRole.DRIVER) driverVanDetails else vanName,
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
      updateStaffContactsFromTeacher(newProfile)
    }

    if (requestedRole == UserRole.DRIVER && driverVanDetails.isNotBlank()) {
      recordDriverLoginBusName(newProfile.id, driverVanDetails)
    }

    _currentLanguage.value = language
    _allUsers.value = _allUsers.value + newProfile
    _currentUser.value = newProfile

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
        UserRole.TEACHER -> "Teacher account • Class Teacher: ${if (classTeacherFor.isNotBlank()) classTeacherFor else "None"}, Subj: $subjectSpecialization"
        UserRole.DRIVER -> "Transport fleet account • Van: $driverVanDetails"
        UserRole.PRINCIPAL -> "Institutional Head Account (Principal Dr. A. Senthil Kumar)"
        UserRole.CORRESPONDENT -> "School Correspondent & Management Trustee (Thiru. S. Jayanthi Chettiar)"
        UserRole.MANAGEMENT -> "School Administrative Office Staff"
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
      // If driver logged in with a bus name, record it into active bus names and update profile/van route
      if (role == UserRole.DRIVER && enteredBusName.isNotBlank()) {
        recordDriverLoginBusName(matched.id, enteredBusName)
      }
      _currentUser.value = matched
      _currentLanguage.value = matched.appLanguage
      addNotification("Logged in as ${matched.name} (${matched.userRole.displayName})")
      if (role == UserRole.PARENT) {
        StudentBirthdayBackgroundService.startService(context, matched.phone, matched.id)
        checkAndSendBirthdayNotification(forceResend = false)
      }
      return true
    }

    addNotification("Authentication failed: No registered ${role.displayName} account found matching '$clean'. Please check credentials or register in New Registration.")
    return false
  }

  /**
   * Records a bus name entered by a driver during login or registration,
   * adds it to the active bus list so parents can quick-select it, and updates the driver's route.
   */
  fun recordDriverLoginBusName(driverId: String, busName: String) {
    val cleanName = busName.trim()
    if (cleanName.isBlank()) return

    // Update active bus names list (deduplicated)
    val currentBuses = _allActiveBusNames.value.toMutableList()
    if (!currentBuses.any { it.equals(cleanName, ignoreCase = true) }) {
      currentBuses.add(0, cleanName)
      _allActiveBusNames.value = currentBuses
    }

    // Update driver's user profile with the entered bus name
    _allUsers.value = _allUsers.value.map { user ->
      if (user.id == driverId) {
        val u = user.copy(vanName = cleanName)
        if (_currentUser.value?.id == driverId) _currentUser.value = u
        u
      } else user
    }

    // Also update any matching van route
    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.driverId == driverId || route.vehicleNumber.contains(cleanName, ignoreCase = true)) {
        route.copy(busName = cleanName, routeName = "$cleanName Route")
      } else route
    }
  }

  /**
   * Allows the Principal to rename / change the bus name for any driver's route.
   */
  fun updateBusNameByPrincipal(routeId: String, newBusName: String): Boolean {
    val clean = newBusName.trim()
    if (clean.isBlank()) return false

    var updatedSuccessfully = false
    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        updatedSuccessfully = true
        route.copy(busName = clean, routeName = "$clean Route")
      } else route
    }

    if (updatedSuccessfully) {
      val currentBuses = _allActiveBusNames.value.toMutableList()
      if (!currentBuses.any { it.equals(clean, ignoreCase = true) }) {
        currentBuses.add(0, clean)
        _allActiveBusNames.value = currentBuses
      }
      addNotification("Principal updated Bus Name to '$clean'.")
    }
    return updatedSuccessfully
  }

  /**
   * Allows a parent to change their child's transport (van name, stop, or switch to private commute).
   */
  fun updateStudentTransport(studentId: String, usesVan: Boolean, newVanName: String, newStop: String): Boolean {
    var found = false
    _students.value = _students.value.map { student ->
      if (student.id == studentId) {
        found = true
        val matchedRoute = if (usesVan) {
          _vanRoutes.value.firstOrNull { it.busName.equals(newVanName, ignoreCase = true) || it.routeName.contains(newVanName, ignoreCase = true) }
        } else null
        student.copy(
          usesSchoolVan = usesVan,
          vanRouteId = if (usesVan) (matchedRoute?.id ?: student.vanRouteId.ifBlank { "route-1" }) else "",
          vanName = if (usesVan) newVanName.trim() else "",
          vanStop = if (usesVan) newStop.trim() else ""
        )
      } else student
    }

    if (found) {
      if (usesVan && newVanName.isNotBlank()) {
        val currentBuses = _allActiveBusNames.value.toMutableList()
        if (!currentBuses.any { it.equals(newVanName.trim(), ignoreCase = true) }) {
          currentBuses.add(0, newVanName.trim())
          _allActiveBusNames.value = currentBuses
        }
      }
      addNotification("Transport details updated for student.")
    }
    return found
  }

  /**
   * Updates staff contact directory with teacher profile and multi-subject classes.
   */
  fun updateStaffContactsFromTeacher(teacher: UserProfile) {
    val currentStaff = _staffContacts.value.toMutableList()
    val subjectSummary = if (teacher.classSubjectsMap.isNotEmpty()) {
      teacher.classSubjectsMap.entries.joinToString("; ") { "Class ${it.key}: ${it.value}" }
    } else {
      teacher.subjectSpecialization
    }
    val existingIdx = currentStaff.indexOfFirst { it.name.equals(teacher.name, ignoreCase = true) }
    val newEntry = com.example.data.model.StaffContact(
      id = teacher.id.ifBlank { "teacher-${System.currentTimeMillis()}" },
      name = teacher.name,
      designation = if (teacher.classTeacherFor.isNotBlank()) "Class Teacher (${teacher.classTeacherFor}) & Faculty" else "Subject Faculty",
      role = UserRole.TEACHER,
      phone = teacher.phone,
      email = teacher.email,
      assignedClass = teacher.classTeacherFor.ifBlank { teacher.assignedClasses.firstOrNull() ?: "" },
      subjects = subjectSummary,
      availableTime = "08:30 AM - 04:30 PM",
      isPrimaryClassTeacher = teacher.classTeacherFor.isNotBlank()
    )
    if (existingIdx >= 0) {
      currentStaff[existingIdx] = newEntry
    } else {
      currentStaff.add(newEntry)
    }
    _staffContacts.value = currentStaff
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
        updated
      } else user
    }
    addNotification("Account approval granted.")
  }

  fun rejectRegistration(userId: String) {
    _allUsers.value = _allUsers.value.map { user ->
      if (user.id == userId) {
        val updated = user.copy(status = AccountStatus.REJECTED.name)
        if (_currentUser.value?.id == userId) {
          _currentUser.value = updated
        }
        updated
      } else user
    }
    addNotification("Account registration declined.")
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
    addNotification("Role updated to ${newRole.displayName} by Principal.")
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
    val sender = _currentUser.value ?: createDefaultTeacherProfile()
    val finalSenderName = if (senderName.isNotBlank()) senderName else sender.name
    val finalSenderRole = senderRole?.name ?: sender.userRole.name
    val id = "ann-${System.currentTimeMillis()}"
    val announcement = com.example.data.model.GradeAnnouncement(
      id = id,
      title = title.trim(),
      message = message.trim(),
      senderName = finalSenderName,
      senderRole = finalSenderRole,
      senderId = sender.id,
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
  }

  // --- Leave Application Lifecycle ---
  fun submitLeaveApplication(
    student: Student,
    startDate: String,
    endDate: String,
    reason: String
  ) {
    val parent = _currentUser.value ?: createDefaultParentProfile()
    val newLeave = LeaveApplication(
      id = "leave-${System.currentTimeMillis()}",
      studentId = student.id,
      studentName = student.name,
      grade = student.grade,
      section = student.section,
      parentId = parent.id,
      parentName = parent.name,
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

    // Update student's today status
    _students.value = _students.value.map {
      if (it.id == studentId) {
        it.copy(isPresentToday = (newStatus == AttendanceStatus.PRESENT || newStatus == AttendanceStatus.LATE))
      } else it
    }

    addNotification("Attendance updated: ${student.name} is ${newStatus.name}")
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
    addNotification("Marks published for ${student.name} ($examName: $total/$max)")
  }

  // --- Driver Transport Trip Lifecycle, Room Local Caching & Geofence Telemetry ---
  fun startTrip(routeId: String) {
    val newTripId = "trip-${System.currentTimeMillis()}"
    BusGeofenceNotificationHelper.clearTripAlerts(context)
    val isOnline = isDeviceOnline()

    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        val firstStopName = route.stops.firstOrNull() ?: "Salem Old Bus Stand"
        val (firstLat, firstLng) = SalemTransportLocations.getCoordinatesForStop(firstStopName)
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
        val next = route.stops.getOrNull(stopIndex + 1) ?: "JMHSS Campus"
        val updated = route.copy(
          currentLat = lat,
          currentLng = lng,
          speedKmh = speed,
          currentStopIndex = stopIndex,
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
          val (campusLat, campusLng) = SalemTransportLocations.getCoordinatesForStop(campusStop)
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
            addNotification("ALERT: Van #4 has safely arrived at JMHSS Campus!")
          } else {
            addNotification("📶 Offline: Campus arrival cached locally in Room database. Will sync when back online.")
          }
          updated
        } else {
          val reachedStop = route.stops[nextIdx]
          val (stopLat, stopLng) = SalemTransportLocations.getCoordinatesForStop(reachedStop)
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
            addNotification("Van #4 reached stop: $reachedStop")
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
      val (stopLat, stopLng) = SalemTransportLocations.getCoordinatesForStop(student.vanStop)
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

  /**
   * Direct manual test trigger: Sends immediate geofence push notification to parent device.
   */
  fun triggerGeofenceTestPush(routeId: String, studentId: String): Boolean {
    val route = _vanRoutes.value.firstOrNull { it.id == routeId } ?: return false
    val student = _students.value.firstOrNull { it.id == studentId } ?: return false
    val (stopLat, stopLng) = SalemTransportLocations.getCoordinatesForStop(student.vanStop)
    val distance = BusGeofenceNotificationHelper.calculateDistanceMeters(route.currentLat, route.currentLng, stopLat, stopLng)
    val effectiveDist = if (distance > 500f) 380f else distance

    val sent = BusGeofenceNotificationHelper.sendBusGeofencePushNotification(
      context = context,
      routeNumber = route.routeNumber,
      vehicleNumber = route.vehicleNumber,
      stopName = student.vanStop,
      studentName = student.name,
      distanceMeters = effectiveDist,
      tripId = route.tripId,
      studentId = student.id,
      forceResend = true
    )
    if (sent) {
      addNotification("🔔 Test Geofence Push Sent: ${route.routeNumber} is ~${effectiveDist.toInt()}m from ${student.vanStop} for ${student.name}!")
    }
    return sent
  }

  /**
   * Simulates the bus approaching the student's designated stop (~380 meters away)
   * to immediately test the geofence perimeter detection and trigger push notification.
   */
  fun simulateBusApproachingStop(routeId: String, stopName: String) {
    val (stopLat, stopLng) = SalemTransportLocations.getCoordinatesForStop(stopName)
    // Position bus ~380m from stop (well within 500m radius)
    val approachLat = stopLat + 0.0024
    val approachLng = stopLng + 0.0016

    _vanRoutes.value = _vanRoutes.value.map { route ->
      if (route.id == routeId) {
        val updated = route.copy(
          isActive = true,
          currentLat = approachLat,
          currentLng = approachLng,
          speedKmh = 26,
          nextStop = stopName,
          lastUpdated = System.currentTimeMillis()
        )
        syncBusLocationToFirestore(updated)
        checkAndDispatchGeofenceAlert(updated, forceResend = true)
        updated
      } else route
    }
  }

  fun syncBusLocationToFirestore(route: VanRoute) {
    try {
      val data = mapOf(
        "routeId" to route.id,
        "routeNumber" to route.routeNumber,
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
            val stopIdx = doc.getLong("currentStopIndex")?.toInt() ?: 0
            val isActive = doc.getBoolean("isActive") ?: false
            val isArrived = doc.getBoolean("isArrivedAtSchool") ?: false
            val tripId = doc.getString("tripId") ?: "trip-default"

            if (lat != null && lng != null) {
              _vanRoutes.value = _vanRoutes.value.map { r ->
                if (r.id == routeId) {
                  val updated = r.copy(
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
    return assignment
  }

  fun deleteHomework(homeworkId: String) {
    _homework.value = _homework.value.filter { it.id != homeworkId }
    addNotification("Homework assignment removed.")
    try {
      firestoreDb?.collection("homework")?.document(homeworkId)?.delete()
    } catch (_: Exception) {}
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

    addNotification("Account for ${targetUser.name} (${targetUser.effectiveRoleTitle}) was permanently deleted.")

    if (isCurrent) {
      signOut()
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
    addNotification("Updated details & permissions for ${updated.name} (${updated.effectiveRoleTitle})")
    try {
      firestoreDb?.collection("users")?.document(userId)?.set(updated)
    } catch (_: Exception) {}
    return true
  }

  // --- Child Transport Preference Management (Settings Tab) ---
  fun updateStudentTransport(
    studentId: String,
    usesSchoolVan: Boolean,
    vanName: String
  ): Boolean {
    val cleanVan = vanName.trim()
    val finalRouteId = if (usesSchoolVan) (if (cleanVan.isNotBlank()) cleanVan else "Van 01") else ""
    val finalStop = if (usesSchoolVan) (if (cleanVan.isNotBlank()) cleanVan else "School Van") else ""

    val currentStudents = _students.value
    val target = currentStudents.firstOrNull { it.id == studentId || it.admissionNo == studentId }
    if (target != null) {
      val updated = target.copy(vanRouteId = finalRouteId, vanStop = finalStop)
      _students.value = currentStudents.map { if (it.id == target.id) updated else it }
      try {
        firestoreDb?.collection("students")?.document(target.id)?.set(updated)
      } catch (_: Exception) {}
      addNotification("Transport updated for ${target.name}: ${if (usesSchoolVan) "School Van ($finalRouteId)" else "Private Transport"}")
      return true
    }
    return false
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

    // Update staff contact directory dynamically so parents can see updated teachers
    updateStaffContactsFromTeacher(updated)
    addNotification("Teaching assignments updated for ${updated.name} (Class Teacher: ${if (isClassTeacher) classTeacherClass else "None"}, ${subjectClasses.size} subject classes)")
    return true
  }

  private fun updateStaffContactsFromTeacher(teacher: UserProfile) {
    val existing = _staffContacts.value.filterNot { it.id == "staff-${teacher.id}" || it.name == teacher.name }
    val newContact = com.example.data.model.StaffContact(
      id = "staff-${teacher.id}",
      name = teacher.name,
      designation = if (teacher.classTeacherFor.isNotBlank()) "Class Teacher (${teacher.classTeacherFor}) • Subject Teacher" else "Subject Teacher",
      role = UserRole.TEACHER,
      phone = teacher.phone,
      email = teacher.email,
      assignedClass = teacher.assignedClasses.joinToString(", "),
      subjects = if (teacher.classSubjectsMap.isNotEmpty()) {
        teacher.classSubjectsMap.entries.joinToString("; ") { "${it.key}: ${it.value}" }
      } else teacher.subjectSpecialization.ifBlank { "General Subjects" },
      availableTime = "08:30 AM - 04:30 PM",
      isPrimaryClassTeacher = teacher.classTeacherFor.isNotBlank()
    )
    _staffContacts.value = existing + newContact
  }


  // --- Real-Time Firestore Cloud Database Synchronization ---
  private fun setupFirestoreRealtimeSync() {
    val db = firestoreDb ?: return
    try {
      // 1. Users real-time listener & initial cloud seeding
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
          }
        } else if (snapshots != null && snapshots.isEmpty) {
          // Cloud database empty: Seed default school leadership, staff, and drivers
          createInitialUsers().forEach { u ->
            db.collection("users").document(u.id).set(u)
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
            val localIds = remoteAnnouncements.map { it.id }.toSet()
            _gradeAnnouncements.value = remoteAnnouncements + _gradeAnnouncements.value.filter { it.id !in localIds }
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
            val localIds = remoteNotices.map { it.id }.toSet()
            _notices.value = remoteNotices + _notices.value.filter { it.id !in localIds }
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
            val localIds = remoteAtt.map { it.id }.toSet()
            _attendanceRecords.value = remoteAtt + _attendanceRecords.value.filter { it.id !in localIds }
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
            val localIds = remoteHw.map { it.id }.toSet()
            _homework.value = remoteHw + _homework.value.filter { it.id !in localIds }
          }
        }
      }
    } catch (e: Exception) {
      Log.w("SchoolRepository", "Error setting up Firestore real-time sync: ${e.message}")
    }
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

  // --- Seed Data Generators for JMHSS ---
  companion object {
    fun createDefaultParentProfile() = UserProfile(
      id = "user-parent-1",
      name = "Murugan P.",
      email = "murugan.parent@gmail.com",
      phone = "+91 98421 54321",
      admissionNo = "JMHSS-2024-1001",
      role = UserRole.PARENT.name,
      status = AccountStatus.APPROVED.name,
      linkedStudentIds = listOf("stud-1", "stud-2", "stud-6", "stud-7", "stud-8", "stud-prekg", "stud-lkg", "stud-ukg")
    )

    fun createDefaultTeacherProfile() = UserProfile(
      id = "user-teacher-1",
      name = "Mrs. Revathi Ramanathan",
      email = "revathi.teacher@jmhss.edu.in",
      phone = "+91 94432 11223",
      role = UserRole.TEACHER.name,
      status = AccountStatus.APPROVED.name,
      assignedClasses = listOf("10-A", "10-B", "9-A", "9-B", "11-A"),
      classTeacherFor = "10-A",
      subjectSpecialization = "Mathematics",
      subjectClasses = listOf("9-A", "9-B", "10-A", "10-B", "11-A")
    )

    fun createDefaultDriverProfile() = UserProfile(
      id = "user-driver-1",
      name = "Thiru. Shanmugam K.",
      email = "shanmugam.driver@jmhss.edu.in",
      phone = "+91 97890 33445",
      role = UserRole.DRIVER.name,
      status = AccountStatus.APPROVED.name,
      assignedRouteId = "route-4"
    )

    fun createDefaultPrincipalProfile() = UserProfile(
      id = "user-principal-1",
      name = "Dr. A. Senthil Kumar, M.Ed., Ph.D.",
      email = "principal@jmhss.edu.in",
      phone = "+91 98400 99881",
      role = UserRole.PRINCIPAL.name,
      status = AccountStatus.APPROVED.name
    )

    fun createDefaultManagementProfile() = UserProfile(
      id = "user-management-1",
      name = "Thiru. S. Ramanathan (Administrative Office)",
      email = "office@jmhss.edu.in",
      phone = "+91 94440 55667",
      role = UserRole.MANAGEMENT.name,
      status = AccountStatus.APPROVED.name
    )

    fun createDefaultCorrespondentProfile() = UserProfile(
      id = "user-correspondent-1",
      name = "Thiru. S. Jayanthi Chettiar",
      email = "correspondent@jmhss.edu.in",
      phone = "+91 94432 00001",
      role = UserRole.CORRESPONDENT.name,
      status = AccountStatus.APPROVED.name
    )

    fun createInitialUsers(): List<UserProfile> = emptyList()


    fun createInitialStudents(): List<Student> {
      val todayMonthDay = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
      return listOf(
        Student(
          id = "stud-1",
          admissionNo = "JMHSS-2024-1001",
          name = "Kavin M.",
          grade = "10",
          section = "A",
          dob = "2010-$todayMonthDay", // Guaranteed birthday banner today for demonstration!
          gender = "Male",
          parentPhone = "+91 98421 54321",
          parentName = "Murugan P.",
          vanRouteId = "route-4",
          vanStop = "Ammapet Main Road",
          rollNo = 12,
          isPresentToday = true,
          attendanceRate = 96.2f
        ),
        Student(
          id = "stud-2",
          admissionNo = "JMHSS-2024-1002",
          name = "Nithya M.",
          grade = "6",
          section = "B",
          dob = "2014-04-15",
          gender = "Female",
          parentPhone = "+91 98421 54321",
          parentName = "Murugan P.",
          vanRouteId = "route-4",
          vanStop = "Ammapet Main Road",
          rollNo = 8,
          isPresentToday = true,
          attendanceRate = 98.0f
        ),
        Student(
          id = "stud-3",
          admissionNo = "JMHSS-2024-1003",
          name = "Vignesh S.",
          grade = "10",
          section = "A",
          dob = "2010-08-19",
          gender = "Male",
          parentPhone = "+91 97892 44556",
          parentName = "Sundaram K.",
          vanRouteId = "route-4",
          vanStop = "Ponnammapet",
          rollNo = 15,
          isPresentToday = true,
          attendanceRate = 92.5f
        ),
        Student(
          id = "stud-4",
          admissionNo = "JMHSS-2024-1004",
          name = "Priya R.",
          grade = "10",
          section = "A",
          dob = "2010-12-05",
          gender = "Female",
          parentPhone = "+91 99441 87654",
          parentName = "Rajendran V.",
          vanRouteId = "route-4",
          vanStop = "Salem Old Bus Stand",
          rollNo = 21,
          isPresentToday = true,
          attendanceRate = 94.0f
        ),
        Student(
          id = "stud-5",
          admissionNo = "JMHSS-2024-1005",
          name = "Dharshan K.",
          grade = "10",
          section = "A",
          dob = "2010-02-14",
          gender = "Male",
          parentPhone = "+91 98433 11998",
          parentName = "Kandasamy M.",
          vanRouteId = "route-4",
          vanStop = "Ayothiyapattinam",
          rollNo = 7,
          isPresentToday = false,
          attendanceRate = 88.5f
        ),
        Student(
          id = "stud-6",
          admissionNo = "JMHSS-2024-1006",
          name = "Ananya M.",
          grade = "1",
          section = "A",
          dob = "2019-07-22",
          gender = "Female",
          parentPhone = "+91 98421 54321",
          parentName = "Murugan P.",
          vanRouteId = "", // Private commute / walk
          vanStop = "",
          rollNo = 4,
          isPresentToday = true,
          attendanceRate = 99.1f
        ),
        Student(
          id = "stud-7",
          admissionNo = "JMHSS-2024-1007",
          name = "Tharun M.",
          grade = "12",
          section = "B",
          dob = "2008-01-18",
          gender = "Male",
          parentPhone = "+91 98421 54321",
          parentName = "Murugan P.",
          vanRouteId = "route-4",
          vanStop = "Salem Old Bus Stand",
          rollNo = 2,
          isPresentToday = true,
          attendanceRate = 95.8f
        ),
        Student(
          id = "stud-8",
          admissionNo = "JMHSS-2024-1008",
          name = "Yazhini M.",
          grade = "4",
          section = "C",
          dob = "2016-09-10",
          gender = "Female",
          parentPhone = "+91 98421 54321",
          parentName = "Murugan P.",
          vanRouteId = "", // Private commute / walk
          vanStop = "",
          rollNo = 14,
          isPresentToday = true,
          attendanceRate = 97.4f
        ),
        Student(
          id = "stud-prekg",
          admissionNo = "JMHSS-2024-0010",
          name = "Diya M.",
          grade = "Pre-KG",
          section = "A",
          dob = "2022-04-10",
          gender = "Female",
          parentPhone = "+91 98421 54321",
          parentName = "Murugan P.",
          vanRouteId = "",
          vanStop = "",
          rollNo = 1,
          isPresentToday = true,
          attendanceRate = 98.0f
        ),
        Student(
          id = "stud-lkg",
          admissionNo = "JMHSS-2024-0020",
          name = "Aarav K.",
          grade = "LKG",
          section = "A",
          dob = "2021-08-15",
          gender = "Male",
          parentPhone = "+91 98421 54321",
          parentName = "Murugan P.",
          vanRouteId = "route-4",
          vanStop = "Ammapet Main Road",
          rollNo = 3,
          isPresentToday = true,
          attendanceRate = 96.5f
        ),
        Student(
          id = "stud-ukg",
          admissionNo = "JMHSS-2024-0030",
          name = "Kavya R.",
          grade = "UKG",
          section = "B",
          dob = "2020-03-25",
          gender = "Female",
          parentPhone = "+91 98421 54321",
          parentName = "Murugan P.",
          vanRouteId = "route-2",
          vanStop = "Gorimedu",
          rollNo = 5,
          isPresentToday = true,
          attendanceRate = 97.2f
        )
      )
    }

    fun createInitialAttendance(): List<AttendanceRecord> {
      val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
      return listOf(
        AttendanceRecord(
          id = "att-1-$today",
          studentId = "stud-1",
          studentName = "Kavin M.",
          grade = "10",
          section = "A",
          date = today,
          status = AttendanceStatus.PRESENT.name
        ),
        AttendanceRecord(
          id = "att-2-$today",
          studentId = "stud-2",
          studentName = "Nithya M.",
          grade = "6",
          section = "B",
          date = today,
          status = AttendanceStatus.PRESENT.name
        ),
        AttendanceRecord(
          id = "att-3-$today",
          studentId = "stud-3",
          studentName = "Vignesh S.",
          grade = "10",
          section = "A",
          date = today,
          status = AttendanceStatus.PRESENT.name
        ),
        AttendanceRecord(
          id = "att-4-$today",
          studentId = "stud-4",
          studentName = "Priya R.",
          grade = "10",
          section = "A",
          date = today,
          status = AttendanceStatus.PRESENT.name
        ),
        AttendanceRecord(
          id = "att-5-$today",
          studentId = "stud-5",
          studentName = "Dharshan K.",
          grade = "10",
          section = "A",
          date = today,
          status = AttendanceStatus.ABSENT.name,
          reason = "Viral Fever"
        ),
        AttendanceRecord(
          id = "att-6-$today",
          studentId = "stud-6",
          studentName = "Ananya M.",
          grade = "1",
          section = "A",
          date = today,
          status = AttendanceStatus.PRESENT.name
        ),
        AttendanceRecord(
          id = "att-7-$today",
          studentId = "stud-7",
          studentName = "Tharun M.",
          grade = "12",
          section = "B",
          date = today,
          status = AttendanceStatus.PRESENT.name
        ),
        AttendanceRecord(
          id = "att-8-$today",
          studentId = "stud-8",
          studentName = "Yazhini M.",
          grade = "4",
          section = "C",
          date = today,
          status = AttendanceStatus.PRESENT.name
        )
      )
    }

    fun createInitialMarks(): List<ExamMark> = listOf(
      ExamMark(
        id = "mark-kavin-quarterly",
        studentId = "stud-1",
        studentName = "Kavin M.",
        grade = "10",
        section = "A",
        examName = "Quarterly Examination",
        subjectMarks = mapOf(
          "Tamil" to 92,
          "English" to 88,
          "Mathematics" to 97,
          "Science" to 94,
          "Social Science" to 91
        ),
        totalMarks = 462,
        maxMarks = 500,
        percentage = 92.4f,
        gradeLetter = "A+"
      ),
      ExamMark(
        id = "mark-kavin-unit2",
        studentId = "stud-1",
        studentName = "Kavin M.",
        grade = "10",
        section = "A",
        examName = "Unit Test - II",
        subjectMarks = mapOf(
          "Tamil" to 47,
          "English" to 45,
          "Mathematics" to 50,
          "Science" to 48,
          "Social Science" to 46
        ),
        totalMarks = 236,
        maxMarks = 250,
        percentage = 94.4f,
        gradeLetter = "A+"
      ),
      ExamMark(
        id = "mark-nithya-quarterly",
        studentId = "stud-2",
        studentName = "Nithya M.",
        grade = "6",
        section = "B",
        examName = "Term 1 Examination",
        subjectMarks = mapOf(
          "Tamil" to 95,
          "English" to 91,
          "Mathematics" to 93,
          "Science" to 89,
          "Social Science" to 94
        ),
        totalMarks = 462,
        maxMarks = 500,
        percentage = 92.4f,
        gradeLetter = "A+"
      ),
      ExamMark(
        id = "mark-ananya-term1",
        studentId = "stud-6",
        studentName = "Ananya M.",
        grade = "1",
        section = "A",
        examName = "Term 1 Primary Assessment",
        subjectMarks = mapOf(
          "Tamil" to 98,
          "English" to 96,
          "Mathematics" to 99,
          "Environmental Studies" to 97,
          "Art & Rhymes" to 100
        ),
        totalMarks = 490,
        maxMarks = 500,
        percentage = 98.0f,
        gradeLetter = "O (Outstanding)"
      ),
      ExamMark(
        id = "mark-tharun-revision",
        studentId = "stud-7",
        studentName = "Tharun M.",
        grade = "12",
        section = "B",
        examName = "Mid-Term Higher Secondary Examination",
        subjectMarks = mapOf(
          "Language (Tamil)" to 94,
          "English" to 92,
          "Physics" to 95,
          "Chemistry" to 97,
          "Biology" to 98,
          "Mathematics" to 96
        ),
        totalMarks = 572,
        maxMarks = 600,
        percentage = 95.3f,
        gradeLetter = "O (Outstanding)"
      ),
      ExamMark(
        id = "mark-yazhini-term1",
        studentId = "stud-8",
        studentName = "Yazhini M.",
        grade = "4",
        section = "C",
        examName = "Term 1 Primary Assessment",
        subjectMarks = mapOf(
          "Tamil" to 96,
          "English" to 93,
          "Mathematics" to 98,
          "Science" to 95,
          "Social Science" to 94
        ),
        totalMarks = 476,
        maxMarks = 500,
        percentage = 95.2f,
        gradeLetter = "O (Outstanding)"
      )
    )

    fun createInitialLeaves(): List<LeaveApplication> = listOf(
      LeaveApplication(
        id = "leave-101",
        studentId = "stud-1",
        studentName = "Kavin M.",
        grade = "10",
        section = "A",
        parentId = "user-parent-1",
        parentName = "Murugan P.",
        startDate = "29 Oct 2026",
        endDate = "30 Oct 2026",
        reason = "Family function in Madurai",
        status = LeaveStatus.PENDING_TEACHER.name,
        appliedDate = "27 Oct 2026"
      ),
      LeaveApplication(
        id = "leave-102",
        studentId = "stud-5",
        studentName = "Dharshan K.",
        grade = "10",
        section = "A",
        parentId = "user-parent-dharshan",
        parentName = "Kandasamy M.",
        startDate = "27 Oct 2026",
        endDate = "28 Oct 2026",
        reason = "Doctor advised rest due to fever",
        status = LeaveStatus.PENDING_PRINCIPAL.name,
        teacherRemarks = "Recommended medical leave. Student submitted doctor slip.",
        appliedDate = "26 Oct 2026"
      ),
      LeaveApplication(
        id = "leave-103",
        studentId = "stud-6",
        studentName = "Ananya M.",
        grade = "1",
        section = "A",
        parentId = "user-parent-1",
        parentName = "Murugan P.",
        startDate = "02 Nov 2026",
        endDate = "02 Nov 2026",
        reason = "Primary health immunization checkup",
        status = LeaveStatus.APPROVED.name,
        teacherRemarks = "Medical checkup approved by Class Teacher.",
        principalRemarks = "Leave sanctioned by Principal.",
        appliedDate = "25 Oct 2026"
      ),
      LeaveApplication(
        id = "leave-104",
        studentId = "stud-7",
        studentName = "Tharun M.",
        grade = "12",
        section = "B",
        parentId = "user-parent-1",
        parentName = "Murugan P.",
        startDate = "05 Nov 2026",
        endDate = "06 Nov 2026",
        reason = "State Level Science & Physics Olympiad",
        status = LeaveStatus.APPROVED.name,
        teacherRemarks = "Selected to represent JMHSS in State Olympiad.",
        principalRemarks = "Duty leave sanctioned. All the best to student.",
        appliedDate = "28 Oct 2026"
      ),
      LeaveApplication(
        id = "leave-105",
        studentId = "stud-8",
        studentName = "Yazhini M.",
        grade = "4",
        section = "C",
        parentId = "user-parent-1",
        parentName = "Murugan P.",
        startDate = "03 Nov 2026",
        endDate = "03 Nov 2026",
        reason = "Dental checkup and clinic visit",
        status = LeaveStatus.PENDING_TEACHER.name,
        appliedDate = "29 Oct 2026"
      )
    )

    fun createInitialVanRoutes(): List<VanRoute> = listOf(
      VanRoute(
        id = "route-4",
        routeNumber = "Route 04",
        routeName = "Salem Junction - Ammapet - JMHSS Campus",
        driverId = "user-driver-1",
        driverName = "Thiru. Shanmugam K.",
        driverPhone = "+91 97890 33445",
        vehicleNumber = "TN 30 BD 4589",
        isActive = true,
        currentLat = 11.6643,
        currentLng = 78.1460,
        speedKmh = 34,
        nextStop = "Ammapet Main Road",
        stops = listOf(
          "Salem Old Bus Stand",
          "Ammapet Main Road",
          "Ponnammapet Gate",
          "Ayothiyapattinam",
          "JMHSS Campus"
        ),
        studentsOnBoard = listOf("Kavin M.", "Nithya M.", "Vignesh S."),
        currentStopIndex = 1,
        isArrivedAtSchool = false
      ),
      VanRoute(
        id = "route-2",
        routeNumber = "Route 02",
        routeName = "Hasthampatti - Gorimedu - JMHSS",
        driverId = "driver-2",
        driverName = "Thiru. Velusamy P.",
        driverPhone = "+91 94421 88990",
        vehicleNumber = "TN 30 AC 1204",
        isActive = true,
        currentLat = 11.6780,
        currentLng = 78.1520,
        speedKmh = 28,
        nextStop = "Fairlands Junction",
        stops = listOf("Hasthampatti", "Fairlands", "Gorimedu", "JMHSS Campus"),
        studentsOnBoard = listOf("Kavya R.", "Dharshan K."),
        currentStopIndex = 1,
        isArrivedAtSchool = false
      ),
      VanRoute(
        id = "route-1",
        routeNumber = "Route 01",
        routeName = "Shevapet - Gugai - JMHSS Campus",
        driverId = "driver-1",
        driverName = "Thiru. Murugesan S.",
        driverPhone = "+91 94422 11002",
        vehicleNumber = "TN 30 EF 7721",
        isActive = true,
        currentLat = 11.6510,
        currentLng = 78.1380,
        speedKmh = 30,
        nextStop = "Gugai Roundana",
        stops = listOf("Shevapet", "Gugai", "Line Medu", "JMHSS Campus"),
        studentsOnBoard = listOf("Aarav K.", "Priya R."),
        currentStopIndex = 1,
        isArrivedAtSchool = false
      ),
      VanRoute(
        id = "route-3",
        routeNumber = "Route 03",
        routeName = "Suramangalam - Junction - JMHSS",
        driverId = "driver-3",
        driverName = "Thiru. Kaliappan R.",
        driverPhone = "+91 94423 33445",
        vehicleNumber = "TN 30 GH 9901",
        isActive = false,
        currentLat = 11.6680,
        currentLng = 78.1250,
        speedKmh = 0,
        nextStop = "At Depot / Standby",
        stops = listOf("Suramangalam", "Salem Junction", "Depot", "JMHSS Campus"),
        studentsOnBoard = emptyList(),
        currentStopIndex = 0,
        isArrivedAtSchool = false
      )
    )

    fun createInitialTeacherAttendance(): Map<String, Boolean> = mapOf(
      "user-teacher-1" to true,  // Mrs. Revathi (10-A, Maths) - Present
      "user-teacher-2" to true,  // Mrs. Sumathi (Pre-KG-A) - Present
      "user-teacher-3" to true,  // Mrs. Lakshmi (LKG-A) - Present
      "user-teacher-4" to true,  // Mrs. Mary (UKG-B) - Present
      "user-teacher-5" to true,  // Mrs. Geetha (1-A) - Present
      "user-teacher-6" to true,  // Mr. Balaji (11-A, Physics) - Present
      "user-teacher-7" to false, // Mrs. Shanthi (12-A, Chemistry) - On Medical Leave
      "user-teacher-8" to true,  // Mr. Prakash (9-B, Biology) - Present
      "user-teacher-9" to true,  // Mrs. Meenakshi (8-A, Tamil) - Present
      "user-teacher-10" to true, // Mr. David (7-B, English) - Present
      "user-teacher-11" to true, // Thiru. Raja (Sports / PE) - Present
      "user-teacher-12" to true  // Mrs. Priya (Computer Science) - Present
    )

    fun createInitialAccountLogs(): List<com.example.data.model.AccountCreationLog> = emptyList()

    fun createInitialNotices(): List<SchoolNotice> = listOf(
      SchoolNotice(
        id = "notice-1",
        title = "Annual Sports Meet 2026 - Track & Field Events",
        content = "The 42nd JMHSS Annual Athletic Meet will be held on 14th November 2026 at the School Ground. House practice begins from Monday 4:00 PM. Parents are warmly invited.",
        category = NoticeCategory.EVENT.name,
        targetAudience = "ALL",
        authorName = "Physical Education Department",
        authorRole = "MANAGEMENT",
        date = "25 Oct 2026",
        eventDate = "14 Nov 2026"
      ),
      SchoolNotice(
        id = "notice-2",
        title = "Quarterly Exam Report Card & Parent-Teacher Meeting",
        content = "Parent-Teacher meeting for Grades 6 through 12 is scheduled for Saturday, 31st October between 9:00 AM and 1:00 PM. Parents can collect detailed report cards and review child average marks.",
        category = NoticeCategory.CIRCULAR.name,
        targetAudience = "PARENTS",
        authorName = "Principal's Office",
        authorRole = "PRINCIPAL",
        date = "26 Oct 2026",
        eventDate = "31 Oct 2026"
      ),
      SchoolNotice(
        id = "notice-3",
        title = "Special Coaching Classes for Class 10 & 12 Board Exams",
        content = "Morning revision classes in Mathematics and Science will commence at 8:00 AM sharp. School transport will ply 30 minutes early on specified routes.",
        category = NoticeCategory.EXAM.name,
        targetAudience = "TEACHERS",
        authorName = "Academic Dean",
        authorRole = "MANAGEMENT",
        date = "24 Oct 2026"
      )
    )

    fun createInitialProgressReports(): List<com.example.data.model.DigitalProgressReport> = listOf(
      com.example.data.model.DigitalProgressReport(
        id = "report-stud-1-term1",
        studentId = "stud-1",
        studentName = "Kavin M.",
        grade = "10",
        section = "A",
        examName = "Quarterly Board Preparation Assessment 2026",
        term = "Term 1 (2026-2027)",
        subjectMarks = mapOf(
          "Tamil Language" to 92,
          "English Core" to 88,
          "Mathematics" to 96,
          "Science (Theory & Lab)" to 94,
          "Social Studies" to 91
        ),
        totalMarks = 461,
        maxMarks = 500,
        percentage = 92.2f,
        gradeLetter = "A+",
        qualitativeFeedback = "Kavin displays remarkable analytical aptitude in Mathematics and Science. He actively contributes to classroom discussions and shows consistent intellectual curiosity.",
        academicStrengths = "Exceptional problem-solving in Coordinate Geometry, Trigonometry, and Science practical experiments.",
        areasForImprovement = "Needs to allocate balanced time during descriptive English essay answers and practice neat diagram presentation in Biology.",
        teacherConductRemarks = "Exemplary discipline, highly courteous to faculty, and maintains 100% attendance during morning assembly.",
        teacherName = "Mrs. Revathi Ramanathan, M.Sc., B.Ed.",
        teacherId = "user-teacher-1",
        principalSignature = true,
        reportDate = "28 Oct 2026",
        isPublished = true
      ),
      com.example.data.model.DigitalProgressReport(
        id = "report-stud-2-term1",
        studentId = "stud-2",
        studentName = "Nithya M.",
        grade = "6",
        section = "B",
        examName = "Term 1 Summative Assessment 2026",
        term = "Term 1 (2026-2027)",
        subjectMarks = mapOf(
          "Tamil" to 95,
          "English" to 94,
          "Mathematics" to 92,
          "General Science" to 96,
          "Social Science" to 95
        ),
        totalMarks = 472,
        maxMarks = 500,
        percentage = 94.4f,
        gradeLetter = "A+",
        qualitativeFeedback = "Nithya is a vibrant and creative learner. Her reading comprehension in Tamil and English is outstanding.",
        academicStrengths = "Outstanding linguistic expression, creative storytelling, and project presentation in Environmental Science.",
        areasForImprovement = "Can practice more mental arithmetic drills for faster speed during multi-digit multiplications.",
        teacherConductRemarks = "Very helpful to classmates, respectful to teachers, maintains clean class notebooks and punctual homework completion.",
        teacherName = "Mrs. V. Sangeetha, M.A., B.Ed.",
        teacherId = "user-teacher-2",
        principalSignature = true,
        reportDate = "28 Oct 2026",
        isPublished = true
      )
    )

    fun createInitialExamSchedules(): List<com.example.data.model.ExamScheduleItem> = listOf(
      com.example.data.model.ExamScheduleItem(
        id = "exam-10-1",
        examTitle = "Half-Yearly Examination 2026",
        grade = "10",
        subject = "Tamil (Paper I & II)",
        examDate = "16 Nov 2026",
        dayName = "Monday",
        sessionTime = "10:00 AM - 01:00 PM",
        syllabusScope = "Units 1 to 5 • Full Grammar & Prose Portions",
        roomNumber = "Hall 2B (Block A)",
        maxMarks = 100,
        instructions = "Arrive by 09:30 AM with JMHSS uniform and blue/black ballpoint pens."
      ),
      com.example.data.model.ExamScheduleItem(
        id = "exam-10-2",
        examTitle = "Half-Yearly Examination 2026",
        grade = "10",
        subject = "English Language & Literature",
        examDate = "18 Nov 2026",
        dayName = "Wednesday",
        sessionTime = "10:00 AM - 01:00 PM",
        syllabusScope = "Prose, Poetry, Supplementary Reader & Formal Letter Writing",
        roomNumber = "Hall 2B (Block A)",
        maxMarks = 100,
        instructions = "Strict adherence to word counts in essay sections."
      ),
      com.example.data.model.ExamScheduleItem(
        id = "exam-10-3",
        examTitle = "Half-Yearly Examination 2026",
        grade = "10",
        subject = "Mathematics",
        examDate = "20 Nov 2026",
        dayName = "Friday",
        sessionTime = "10:00 AM - 01:00 PM",
        syllabusScope = "Relations, Algebra, Geometry, Coordinate Geometry & Trigonometry",
        roomNumber = "Hall 2B (Block A)",
        maxMarks = 100,
        instructions = "Bring geometry box and 2mm graph sheets. Calculators are strictly prohibited."
      ),
      com.example.data.model.ExamScheduleItem(
        id = "exam-10-4",
        examTitle = "Half-Yearly Examination 2026",
        grade = "10",
        subject = "Science (Physics, Chemistry, Biology)",
        examDate = "23 Nov 2026",
        dayName = "Monday",
        sessionTime = "10:00 AM - 01:00 PM",
        syllabusScope = "Laws of Motion, Periodic Classification, Genetics & Life Processes",
        roomNumber = "Hall 2B (Block A)",
        maxMarks = 100,
        instructions = "Neat ray diagrams and balanced chemical equations carry marks."
      ),
      com.example.data.model.ExamScheduleItem(
        id = "exam-10-5",
        examTitle = "Half-Yearly Examination 2026",
        grade = "10",
        subject = "Social Science",
        examDate = "25 Nov 2026",
        dayName = "Wednesday",
        sessionTime = "10:00 AM - 01:00 PM",
        syllabusScope = "Indian Nationalism, Geography of India & Indian Constitution",
        roomNumber = "Hall 2B (Block A)",
        maxMarks = 100,
        instructions = "India outline map marking will be provided with question paper."
      ),
      com.example.data.model.ExamScheduleItem(
        id = "exam-6-1",
        examTitle = "Half-Yearly Examination 2026",
        grade = "6",
        subject = "Mathematics & Science",
        examDate = "17 Nov 2026",
        dayName = "Tuesday",
        sessionTime = "09:30 AM - 12:30 PM",
        syllabusScope = "Fractions, Decimals, Basic Geometry & Plant Anatomy",
        roomNumber = "Hall 1A (Junior Block)",
        maxMarks = 80,
        instructions = "Bring colored pencils for science diagrams."
      )
    )

    fun createInitialGradeAnnouncements(): List<com.example.data.model.GradeAnnouncement> = listOf(
      com.example.data.model.GradeAnnouncement(
        id = "ann-1",
        title = "URGENT: Mathematics Revision Portions & Graph Sheets",
        message = "All Grade 10 students must bring 2mm centimeter graph sheets and geometry sets for tomorrow's revision test in Hall 2B. Revision begins at 09:00 AM.",
        senderName = "Mrs. Revathi Ramanathan",
        senderRole = "TEACHER",
        senderId = "user-teacher-1",
        targetGrade = "10",
        targetSection = "All",
        priority = com.example.data.model.MessagePriority.URGENT.name,
        dateStr = "Today, 08:30 AM"
      ),
      com.example.data.model.GradeAnnouncement(
        id = "ann-2",
        title = "Quarterly Fee Receipts & Hall Ticket Issuance",
        message = "Parents of Grade 10 & 12 can collect the official November examination hall tickets from the Administrative Office counter (Room 102) between 09:00 AM and 04:30 PM.",
        senderName = "Thiru. S. Ramanathan",
        senderRole = "MANAGEMENT",
        senderId = "user-management-1",
        targetGrade = "10",
        targetSection = "All",
        priority = com.example.data.model.MessagePriority.IMPORTANT.name,
        dateStr = "Yesterday, 03:15 PM"
      ),
      com.example.data.model.GradeAnnouncement(
        id = "ann-3",
        title = "District Science & Mathematics Talent Fair",
        message = "Selected science models and working prototypes from Grade 9 & 10 will represent Jayanthi Matric at the Tirupur District Science Exhibition.",
        senderName = "Dr. A. Senthil Kumar (Principal)",
        senderRole = "PRINCIPAL",
        senderId = "user-principal-1",
        targetGrade = "All",
        targetSection = "All",
        priority = com.example.data.model.MessagePriority.NORMAL.name,
        dateStr = "28 Oct 2026"
      )
    )

    fun createInitialStaffContacts(): List<com.example.data.model.StaffContact> = listOf(
      com.example.data.model.StaffContact(
        id = "staff-principal",
        name = "Dr. A. Senthil Kumar, M.Ed., Ph.D.",
        designation = "Principal • Executive Head",
        role = UserRole.PRINCIPAL,
        phone = "+91 98400 99881",
        email = "principal@jmhss.edu.in",
        availableTime = "09:00 AM - 04:30 PM (Prior appointment recommended)"
      ),
      com.example.data.model.StaffContact(
        id = "staff-t1",
        name = "Mrs. Revathi Ramanathan, M.Sc., B.Ed.",
        designation = "Class Teacher • Grade 10-A",
        role = UserRole.TEACHER,
        phone = "+91 94432 11223",
        email = "revathi.teacher@jmhss.edu.in",
        assignedClass = "10-A",
        subjects = "Mathematics, Higher Mathematics",
        availableTime = "08:30 AM - 04:30 PM",
        isPrimaryClassTeacher = true
      ),
      com.example.data.model.StaffContact(
        id = "staff-t2",
        name = "Mrs. V. Sangeetha, M.A., B.Ed.",
        designation = "Class Teacher • Grade 6-B",
        role = UserRole.TEACHER,
        phone = "+91 98428 77655",
        email = "sangeetha.teacher@jmhss.edu.in",
        assignedClass = "6-B",
        subjects = "English, Social Science",
        availableTime = "08:30 AM - 04:30 PM",
        isPrimaryClassTeacher = true
      ),
      com.example.data.model.StaffContact(
        id = "staff-t3",
        name = "Mr. K. Manickam, M.Sc., M.Phil.",
        designation = "Subject Teacher • Science",
        role = UserRole.TEACHER,
        phone = "+91 97899 44321",
        email = "manickam.science@jmhss.edu.in",
        assignedClass = "10-A, 10-B, 9-A",
        subjects = "Physics & Chemistry Lab",
        availableTime = "09:30 AM - 03:30 PM"
      ),
      com.example.data.model.StaffContact(
        id = "staff-t4",
        name = "Pulavar M. Arumugam, M.A., B.Ed.",
        designation = "Subject Teacher • Tamil",
        role = UserRole.TEACHER,
        phone = "+91 94431 88992",
        email = "arumugam.tamil@jmhss.edu.in",
        assignedClass = "10-A, 10-B, 9-B",
        subjects = "Tamil Language & Literature",
        availableTime = "09:00 AM - 04:00 PM"
      ),
      com.example.data.model.StaffContact(
        id = "staff-mgmt",
        name = "Thiru. S. Ramanathan (Senior Clerk)",
        designation = "School Administrative Office Staff",
        role = UserRole.MANAGEMENT,
        phone = "+91 94440 55667",
        email = "office@jmhss.edu.in",
        availableTime = "08:00 AM - 05:30 PM (Admissions, Fee Records & TC)"
      ),
      com.example.data.model.StaffContact(
        id = "staff-driver",
        name = "Thiru. Shanmugam K.",
        designation = "School Van Driver • Route 04",
        role = UserRole.DRIVER,
        phone = "+91 97890 33445",
        email = "transport@jmhss.edu.in",
        availableTime = "06:30 AM - 06:00 PM (Active Bus Duty)"
      )
    )
  }
}

