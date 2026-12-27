package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AccountStatus
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.ExamMark
import com.example.data.model.LeaveApplication
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VanRoute
import com.example.data.repository.SchoolRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.service.JmhssGeminiService
import com.example.ui.components.AiUiState
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.ThemePreferenceManager

class MainViewModel(application: Application) : AndroidViewModel(application) {

  val repository = SchoolRepository(application.applicationContext)
  private val themePreferenceManager = ThemePreferenceManager(application.applicationContext)

  val themeMode: StateFlow<ThemeMode> = themePreferenceManager.themeModeFlow
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

  val isDemoMode: Boolean = repository.isDemoMode
  val autoBackupEnabled: StateFlow<Boolean> = repository.autoBackupEnabled
  val lastBackupTimestamp: StateFlow<String> = repository.lastBackupTimestamp
  val backupSnapshotCount: StateFlow<Int> = repository.backupSnapshotCount

  val currentUser: StateFlow<UserProfile?> = repository.currentUser
  val allUsers: StateFlow<List<UserProfile>> = repository.allUsers
  val students: StateFlow<List<Student>> = repository.students
  val attendanceRecords: StateFlow<List<AttendanceRecord>> = repository.attendanceRecords
  val examMarks: StateFlow<List<ExamMark>> = repository.examMarks
  val leaves: StateFlow<List<LeaveApplication>> = repository.leaves
  val vanRoutes: StateFlow<List<VanRoute>> = repository.vanRoutes
  val notices: StateFlow<List<SchoolNotice>> = repository.notices
  val homework: StateFlow<List<com.example.data.model.HomeworkAssignment>> = repository.homework
  val progressReports: StateFlow<List<com.example.data.model.DigitalProgressReport>> = repository.progressReports
  val examSchedules: StateFlow<List<com.example.data.model.ExamScheduleItem>> = repository.examSchedules
  val gradeAnnouncements: StateFlow<List<com.example.data.model.GradeAnnouncement>> = repository.gradeAnnouncements
  val staffContacts: StateFlow<List<com.example.data.model.StaffContact>> = repository.staffContacts
  val timetableEntries: StateFlow<List<com.example.data.model.TimetableEntry>> = repository.timetableEntries
  val messageThreads: StateFlow<List<com.example.data.model.DirectMessageThread>> = repository.messageThreads
  val messagesByThread: StateFlow<Map<String, List<com.example.data.model.DirectMessage>>> = repository.messagesByThread
  val notifications: StateFlow<List<String>> = repository.notifications
  val accountCreationLogs: StateFlow<List<com.example.data.model.AccountCreationLog>> = repository.accountCreationLogs
  val teacherAttendance: StateFlow<Map<String, Boolean>> = repository.teacherAttendance
  val currentLanguage: StateFlow<com.example.data.model.AppLanguage> = repository.currentLanguage
  val isOfflineMode: StateFlow<Boolean> = repository.isOfflineMode
  val cachedTripEvents: StateFlow<List<com.example.data.local.CachedTripEvent>> = repository.cachedTripEvents
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
  val pendingSyncCount: StateFlow<Int> = repository.pendingSyncCount
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

  val isPendingApproval: StateFlow<Boolean> = repository.currentUser
    .map { it?.accountStatus == AccountStatus.PENDING }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

  // Gemini AI Service & States
  val geminiService = JmhssGeminiService()

  private val _aiInsightState = MutableStateFlow<AiUiState>(AiUiState.Idle)
  val aiInsightState: StateFlow<AiUiState> = _aiInsightState.asStateFlow()

  private val _studyAssistantText = MutableStateFlow("")
  val studyAssistantText: StateFlow<String> = _studyAssistantText.asStateFlow()

  private val _studyAssistantLoading = MutableStateFlow(false)
  val studyAssistantLoading: StateFlow<Boolean> = _studyAssistantLoading.asStateFlow()

  fun sendFirstGeminiRequest() {
    viewModelScope.launch {
      try {
        val result = geminiService.sendFirstGeminiRequest()
        result.onSuccess { motto ->
          repository.addNotification("✨ Gemini AI Online: \"$motto\"")
        }.onFailure { err ->
          android.util.Log.d("MainViewModel", "Initial Gemini note: ${err.message}")
        }
      } catch (_: Exception) {}
    }
  }

  fun toggleTeacherAttendance(teacherId: String) {
    repository.toggleTeacherAttendance(teacherId)
  }

  fun signOut() {
    repository.signOut()
  }

  val allActiveBusNames: StateFlow<List<String>> = repository.allActiveBusNames
  val databaseRegion: String = repository.databaseRegion
  val databaseLatency: String = repository.databaseLatency

  fun setLanguage(lang: com.example.data.model.AppLanguage) {
    repository.setLanguage(lang)
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch {
      themePreferenceManager.setThemeMode(mode)
    }
  }

  fun setAutoBackupEnabled(enabled: Boolean) {
    repository.setAutoBackupEnabled(enabled)
  }

  fun performManualBackup(): Boolean {
    return repository.performAutomaticBackup(manualTrigger = true, reason = "Manual Backup")
  }

  fun restoreLatestBackup(): Boolean {
    return repository.restoreLatestBackup()
  }

  fun resetDemoData() {
    repository.resetDemoData()
  }

  fun updateDriverBusName(driverId: String, newBusName: String): Boolean {
    return repository.updateDriverBusName(driverId, newBusName)
  }

  fun sendEmergencyNotification(title: String, message: String) {
    repository.sendEmergencyNotification(title, message)
  }



  fun login(identifier: String, role: UserRole, enteredBusName: String = ""): Boolean {
    return repository.loginWithIdentifier(identifier, role, enteredBusName)
  }

  fun loginWithGoogleEmail(email: String): UserProfile? {
    return repository.loginWithGoogleEmail(email)
  }

  fun register(
    name: String,
    phone: String,
    email: String,
    admissionNo: String,
    role: UserRole,
    assignedClass: String = "",
    language: com.example.data.model.AppLanguage = repository.currentLanguage.value,
    children: List<com.example.data.model.ChildRegistrationData> = emptyList(),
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
    return repository.registerAccount(
      name = name,
      phone = phone,
      email = email,
      admissionNo = admissionNo,
      requestedRole = role,
      assignedClass = assignedClass,
      language = language,
      children = children,
      driverVanDetails = driverVanDetails,
      classTeacherFor = classTeacherFor,
      subjectSpecialization = subjectSpecialization,
      subjectClasses = subjectClasses,
      customRole = customRole,
      dob = dob,
      usesSchoolVan = usesSchoolVan,
      vanName = vanName,
      isAlsoParent = isAlsoParent,
      classSubjectsMap = classSubjectsMap
    )
  }

  fun updateBusNameByPrincipal(routeId: String, newBusName: String): Boolean {
    return repository.updateBusNameByPrincipal(routeId, newBusName)
  }

  fun updateStudentTransport(studentId: String, usesVan: Boolean, newVanName: String, newStop: String): Boolean {
    return repository.updateStudentTransport(studentId, usesVan, newVanName, newStop)
  }


  fun addVanRoute(
    busName: String,
    vehicleNumber: String,
    driverName: String,
    driverPhone: String,
    stops: List<String> = emptyList()
  ): Boolean {
    return repository.addVanRoute(busName, vehicleNumber, driverName, driverPhone, stops) != null
  }

  fun updateUserRole(
    userId: String,
    newRole: UserRole,
    classTeacherFor: String = "",
    subjectSpecialization: String = "",
    subjectClasses: List<String> = emptyList(),
    assignedRouteId: String = ""
  ) {
    repository.updateUserRole(userId, newRole, classTeacherFor, subjectSpecialization, subjectClasses, assignedRouteId)
  }

  fun generateProgressReport(report: com.example.data.model.DigitalProgressReport) {
    repository.generateProgressReport(report)
  }

  fun updateChildTransport(studentId: String, usesSchoolVan: Boolean, vanName: String): Boolean {
    return repository.updateStudentTransport(studentId, usesSchoolVan, vanName)
  }

  fun updateTeacherAssignments(
    userId: String,
    isClassTeacher: Boolean,
    classTeacherClass: String,
    subjectClasses: List<String>,
    classSubjectsMap: Map<String, String>,
    subjectSpecialization: String = ""
  ): Boolean {
    return repository.updateTeacherAssignments(userId, isClassTeacher, classTeacherClass, subjectClasses, classSubjectsMap, subjectSpecialization)
  }

  fun publishGradeAnnouncement(
    title: String,
    message: String,
    targetGrade: String,
    targetSection: String = "All",
    priority: com.example.data.model.MessagePriority = com.example.data.model.MessagePriority.NORMAL,
    senderName: String = "",
    senderRole: com.example.data.model.UserRole? = null
  ) {
    repository.publishGradeAnnouncement(title, message, targetGrade, targetSection, priority, senderName, senderRole)
  }

  fun addExamSchedule(schedule: com.example.data.model.ExamScheduleItem) {
    repository.addExamSchedule(schedule)
  }

  fun submitLeave(student: Student, startDate: String, endDate: String, reason: String) {
    repository.submitLeaveApplication(student, startDate, endDate, reason)
  }

  fun teacherReviewLeave(leaveId: String, approved: Boolean, remarks: String) {
    repository.teacherReviewLeave(leaveId, approved, remarks)
  }

  fun principalSanctionLeave(leaveId: String, approved: Boolean, remarks: String) {
    repository.principalSanctionLeave(leaveId, approved, remarks)
  }

  fun markAttendance(studentId: String, status: AttendanceStatus, reason: String) {
    repository.markAttendance(studentId, status, reason)
  }

  fun addMarks(studentId: String, examName: String, marks: Map<String, Int>) {
    repository.addExamMarks(studentId, examName, marks)
  }

  fun startTrip(routeId: String) {
    repository.startTrip(routeId)
    try {
      val route = vanRoutes.value.firstOrNull { it.id == routeId }
      val vanTitle = route?.displayBusName?.ifBlank { "School Van" } ?: "School Van"
      com.example.service.JmhssFirebaseMessagingService.sendVanAlertNotification(
        getApplication<Application>().applicationContext,
        vanTitle,
        "Morning commute started. Approaching designated student stops.",
        routeId
      )
    } catch (_: Exception) {}
  }

  fun endTrip(routeId: String) {
    repository.endTrip(routeId)
  }

  fun advanceTripStop(routeId: String) {
    repository.advanceTripStop(routeId)
    try {
      val route = vanRoutes.value.firstOrNull { it.id == routeId }
      val vanTitle = route?.displayBusName?.ifBlank { "School Van" } ?: "School Van"
      val nextStop = route?.nextStop ?: "next stop"
      com.example.service.JmhssFirebaseMessagingService.sendVanAlertNotification(
        getApplication<Application>().applicationContext,
        vanTitle,
        "Van approaching stop: $nextStop",
        routeId
      )
    } catch (_: Exception) {}
  }

  fun toggleStudentBoarding(routeId: String, studentName: String) {
    repository.toggleStudentBoarding(routeId, studentName)
  }

  fun updateDriverGpsLocation(routeId: String, lat: Double, lng: Double, speedKmh: Int = 28) {
    repository.updateTripLocation(routeId, lat, lng, speedKmh, stopIndex = -1)
  }

  fun publishNotice(
    title: String,
    content: String,
    category: NoticeCategory,
    audience: String,
    targetClasses: List<String> = emptyList(),
    eventDate: String? = null
  ) {
    repository.publishNotice(title, content, category, audience, targetClasses, eventDate)
    try {
      com.example.service.JmhssFirebaseMessagingService.sendCircularPushNotification(
        getApplication<Application>().applicationContext,
        title,
        content,
        targetClasses
      )
    } catch (_: Exception) {}
  }

  fun assignHomework(
    title: String,
    subject: String,
    description: String,
    targetClasses: List<String>,
    dueDate: String,
    priority: String = "NORMAL",
    aiAssistance: String = ""
  ) {
    repository.assignHomework(title, subject, description, targetClasses, dueDate, priority, aiAssistance)
    try {
      com.example.service.JmhssFirebaseMessagingService.sendHomeworkPushNotification(
        getApplication<Application>().applicationContext,
        title,
        subject,
        targetClasses,
        dueDate
      )
    } catch (_: Exception) {}
  }

  fun dispatchVanDelayNotification(routeId: String, delayMessage: String) {
    val route = vanRoutes.value.firstOrNull { it.id == routeId }
    val vanTitle = route?.displayBusName?.ifBlank { "School Van" } ?: "School Van"
    repository.addNotification("🚌 Transport Alert ($vanTitle): $delayMessage")
    try {
      com.example.service.JmhssFirebaseMessagingService.sendVanAlertNotification(
        getApplication<Application>().applicationContext,
        vanTitle,
        delayMessage,
        routeId
      )
    } catch (_: Exception) {}
  }

  fun deleteHomework(homeworkId: String) {
    repository.deleteHomework(homeworkId)
  }

  fun deleteAccount(userId: String): Boolean {
    return repository.deleteAccount(userId)
  }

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
    return repository.updateUserDetails(
      userId = userId,
      name = name,
      phone = phone,
      email = email,
      admissionNo = admissionNo,
      role = role,
      customRoleTitle = customRoleTitle,
      permissions = permissions,
      assignedClasses = assignedClasses,
      assignedRouteId = assignedRouteId
    )
  }


  fun approveRegistration(userId: String, role: UserRole?) {
    repository.approveRegistration(userId, role)
  }

  fun rejectRegistration(userId: String) {
    repository.rejectRegistration(userId)
  }

  fun sendBirthdayPushNotification(student: Student, force: Boolean = true): Boolean {
    return repository.checkAndSendBirthdayNotification(studentId = student.id, forceResend = force)
  }

  fun checkTodayBirthdays(): Boolean {
    return repository.checkAndSendBirthdayNotification(forceResend = false)
  }



  fun setOfflineMode(offline: Boolean) {
    repository.setOfflineMode(offline)
  }

  fun syncPendingOfflineEvents() {
    repository.syncPendingOfflineEvents()
  }

  // --- Gemini AI Operations ---
  fun generateStudentAcademicInsights(student: Student) {
    viewModelScope.launch {
      _aiInsightState.value = AiUiState.Loading
      try {
        val studentMarks = examMarks.value.filter { it.studentId == student.id }
        val result = geminiService.generateStudentAcademicInsights(
          studentName = student.name,
          grade = student.grade,
          section = student.section,
          marks = studentMarks,
          attendanceRate = student.attendanceRate
        )
        result.fold(
          onSuccess = { _aiInsightState.value = AiUiState.Success(it) },
          onFailure = { _aiInsightState.value = AiUiState.Error(it.localizedMessage ?: "Failed to generate academic insights.") }
        )
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (e: Exception) {
        _aiInsightState.value = AiUiState.Error(e.localizedMessage ?: "AI generation failed.")
      }
    }
  }

  fun clearAiInsights() {
    _aiInsightState.value = AiUiState.Idle
  }

  fun askStudyAssistant(studentClass: String, subject: String, question: String) {
    viewModelScope.launch {
      _studyAssistantLoading.value = true
      _studyAssistantText.value = ""
      try {
        geminiService.askStudyAssistantStream(studentClass, subject, question).collect { chunk ->
          _studyAssistantText.value = chunk
        }
      } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
      } catch (e: Exception) {
        _studyAssistantText.value = "Error querying AI tutor: ${e.localizedMessage ?: "Unable to connect."}"
      } finally {
        _studyAssistantLoading.value = false
      }
    }
  }

  fun draftCircularWithAi(topic: String, audience: String, details: String, onResult: (String) -> Unit) {
    viewModelScope.launch {
      val res = geminiService.draftSchoolCircular(topic, audience, details)
      res.onSuccess { onResult(it) }
    }
  }

  fun generateLeaveReasonWithAi(student: Student, reason: String, startDate: String, endDate: String, onResult: (String) -> Unit) {
    viewModelScope.launch {
      val res = geminiService.generateLeaveLetter(student.name, student.classSection, reason, startDate, endDate)
      res.onSuccess { onResult(it) }
    }
  }

  fun saveTimetableEntry(entry: com.example.data.model.TimetableEntry) {
    repository.addOrUpdateTimetableEntry(entry)
  }

  fun deleteTimetableEntry(entryId: String) {
    repository.deleteTimetableEntry(entryId)
  }

  fun startDirectMessageThread(
    otherUid: String,
    otherName: String,
    otherRole: String,
    subject: String,
    studentName: String,
    classSection: String,
    initialMessage: String
  ): com.example.data.model.DirectMessageThread? {
    return repository.startOrGetMessageThread(
      otherUid = otherUid,
      otherName = otherName,
      otherRole = otherRole,
      subject = subject,
      studentName = studentName,
      classSection = classSection,
      initialMessage = initialMessage
    )
  }

  fun sendDirectMessage(threadId: String, text: String) {
    repository.sendDirectMessage(threadId, text)
  }

  fun markThreadRead(threadId: String) {
    repository.markThreadRead(threadId)
  }
}
