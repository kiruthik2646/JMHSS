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

class MainViewModel(application: Application) : AndroidViewModel(application) {

  val repository = SchoolRepository(application.applicationContext)

  val currentUser: StateFlow<UserProfile?> = repository.currentUser
  val allUsers: StateFlow<List<UserProfile>> = repository.allUsers
  val students: StateFlow<List<Student>> = repository.students
  val attendanceRecords: StateFlow<List<AttendanceRecord>> = repository.attendanceRecords
  val examMarks: StateFlow<List<ExamMark>> = repository.examMarks
  val leaves: StateFlow<List<LeaveApplication>> = repository.leaves
  val vanRoutes: StateFlow<List<VanRoute>> = repository.vanRoutes
  val notices: StateFlow<List<SchoolNotice>> = repository.notices
  val progressReports: StateFlow<List<com.example.data.model.DigitalProgressReport>> = repository.progressReports
  val examSchedules: StateFlow<List<com.example.data.model.ExamScheduleItem>> = repository.examSchedules
  val gradeAnnouncements: StateFlow<List<com.example.data.model.GradeAnnouncement>> = repository.gradeAnnouncements
  val staffContacts: StateFlow<List<com.example.data.model.StaffContact>> = repository.staffContacts
  val notifications: StateFlow<List<String>> = repository.notifications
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

  fun signOut() {
    repository.signOut()
  }

  fun setLanguage(lang: com.example.data.model.AppLanguage) {
    repository.setLanguage(lang)
  }

  fun loginWithRole(role: UserRole) {
    repository.switchRole(role)
  }

  fun login(identifier: String, role: UserRole): Boolean {
    return repository.loginWithIdentifier(identifier, role)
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
    subjectClasses: List<String> = emptyList()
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
      subjectClasses = subjectClasses
    )
  }

  fun switchRole(role: UserRole) {
    repository.switchRole(role)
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
  }

  fun endTrip(routeId: String) {
    repository.endTrip(routeId)
  }

  fun advanceTripStop(routeId: String) {
    repository.advanceTripStop(routeId)
  }

  fun toggleStudentBoarding(routeId: String, studentName: String) {
    repository.toggleStudentBoarding(routeId, studentName)
  }

  fun publishNotice(
    title: String,
    content: String,
    category: NoticeCategory,
    audience: String,
    eventDate: String?
  ) {
    repository.publishNotice(title, content, category, audience, eventDate)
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

  fun triggerGeofenceTestPush(routeId: String, studentId: String): Boolean {
    return repository.triggerGeofenceTestPush(routeId, studentId)
  }

  fun simulateBusApproachingStop(routeId: String, stopName: String) {
    repository.simulateBusApproachingStop(routeId, stopName)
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
}
