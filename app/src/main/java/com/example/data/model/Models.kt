package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole {
  PARENT,
  TEACHER,
  DRIVER,
  PRINCIPAL,
  MANAGEMENT,
  CORRESPONDENT;

  val displayName: String
    get() = when (this) {
      PARENT -> "Parent"
      TEACHER -> "Teacher"
      DRIVER -> "School Van Driver"
      PRINCIPAL -> "Principal"
      MANAGEMENT -> "School Office Staff"
      CORRESPONDENT -> "School Correspondent"
    }

  val roleDescription: String
    get() = when (this) {
      PARENT -> "Parent / Guardian of Enrolled Student"
      TEACHER -> "Class & Subject Faculty"
      DRIVER -> "School Transport / Bus Fleet"
      PRINCIPAL -> "Executive Head & Master Oversight"
      MANAGEMENT -> "School Administrative Office Staff (Admissions, Fees & Records)"
      CORRESPONDENT -> "School Correspondent & Management Trustee (Governance & Trust Oversight)"
    }
}

enum class AccountStatus {
  PENDING,
  APPROVED,
  REJECTED
}

enum class AppLanguage(val code: String, val label: String, val nativeName: String) {
  ENGLISH("en", "English", "English"),
  TAMIL("ta", "Tamil", "தமிழ்"),
  HINDI("hi", "Hindi", "हिन्दी");

  companion object {
    fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code == code } ?: ENGLISH
  }
}

data class ChildRegistrationData(
  val name: String = "",
  val admissionNo: String = "",
  val dob: String = "", // Format: "YYYY-MM-DD" e.g. "2010-05-18"
  val grade: String = "10",
  val section: String = "A",
  val gender: String = "Male", // "Male" or "Female"
  val usesSchoolVan: Boolean = true,
  val vanStop: String = "Ammapet Main Road"
)

@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val name: String = "",
  val email: String = "",
  val phone: String = "",
  val admissionNo: String = "",
  val role: String = UserRole.PARENT.name,
  val status: String = AccountStatus.APPROVED.name,
  val linkedStudentIds: List<String> = emptyList(),
  val assignedClasses: List<String> = emptyList(),
  val assignedRouteId: String = "",
  val language: String = "en",
  val classTeacherFor: String = "", // e.g. "10-A"
  val subjectSpecialization: String = "", // e.g. "Mathematics", "Science"
  val subjectClasses: List<String> = emptyList(), // e.g. ["9-A", "9-B", "10-A", "10-B", "11-A"]
  val isAlsoParent: Boolean = false, // Dual capability: Staff + Parent (e.g. Teacher + Parent, Driver + Parent, Staff + Parent)
  val compositeRoleTitle: String = "", // e.g. "Class Teacher + Subject Teacher + Parent"
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  val userRole: UserRole
    get() = try {
      UserRole.valueOf(role)
    } catch (_: Exception) {
      UserRole.PARENT
    }

  val accountStatus: AccountStatus
    get() = try {
      AccountStatus.valueOf(status)
    } catch (_: Exception) {
      AccountStatus.PENDING
    }

  val appLanguage: AppLanguage
    get() = AppLanguage.fromCode(language)

  val effectiveRoleTitle: String
    get() = if (compositeRoleTitle.isNotBlank()) compositeRoleTitle else userRole.displayName

  val allTeachingClasses: List<String>
    get() {
      val list = mutableListOf<String>()
      if (classTeacherFor.isNotBlank()) list.add(classTeacherFor)
      subjectClasses.forEach { if (!list.contains(it)) list.add(it) }
      assignedClasses.forEach { if (!list.contains(it)) list.add(it) }
      if (list.isEmpty()) list.add("10-A")
      return list
    }
}

@IgnoreExtraProperties
data class Student(
  @DocumentId val id: String = "",
  val admissionNo: String = "",
  val name: String = "",
  val grade: String = "",
  val section: String = "",
  val dob: String = "", // Format: "YYYY-MM-DD" or "MM-DD"
  val gender: String = "Male",
  val parentPhone: String = "",
  val parentName: String = "",
  val vanRouteId: String = "",
  val vanStop: String = "",
  val rollNo: Int = 1,
  val isPresentToday: Boolean = true,
  val attendanceRate: Float = 94.5f
) {
  val classSection: String
    get() = "$grade-$section"

  val isBoy: Boolean
    get() = gender.equals("Male", ignoreCase = true) || gender.equals("Boy", ignoreCase = true)

  val gradeLevel: String
    get() = "Grade $grade"

  fun isBirthdayToday(currentMonthDay: String): Boolean {
    // currentMonthDay format "MM-DD", dob ends with "MM-DD"
    return dob.endsWith(currentMonthDay)
  }

  val ageTurning: Int
    get() {
      return try {
        val birthYear = dob.split("-").firstOrNull()?.toIntOrNull() ?: 2010
        val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        (currentYear - birthYear).coerceIn(4, 19)
      } catch (_: Exception) {
        16
      }
    }
}

enum class AttendanceStatus {
  PRESENT,
  ABSENT,
  LATE,
  ON_LEAVE
}

@IgnoreExtraProperties
data class AttendanceRecord(
  @DocumentId val id: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val grade: String = "",
  val section: String = "",
  val date: String = "", // "YYYY-MM-DD"
  val session: String = "FULL_DAY", // "MORNING", "AFTERNOON", "FULL_DAY"
  val status: String = AttendanceStatus.PRESENT.name,
  val reason: String = "",
  val markedByTeacherId: String = ""
) {
  val attendanceStatus: AttendanceStatus
    get() = try {
      AttendanceStatus.valueOf(status)
    } catch (_: Exception) {
      AttendanceStatus.PRESENT
    }
}

@IgnoreExtraProperties
data class ExamMark(
  @DocumentId val id: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val grade: String = "",
  val section: String = "",
  val examName: String = "",
  val subjectMarks: Map<String, Int> = emptyMap(),
  val totalMarks: Int = 0,
  val maxMarks: Int = 500,
  val percentage: Float = 0f,
  val gradeLetter: String = "A+"
)

enum class LeaveStatus {
  PENDING_TEACHER,
  PENDING_PRINCIPAL,
  APPROVED,
  REJECTED;

  val displayLabel: String
    get() = when (this) {
      PENDING_TEACHER -> "Pending Class Teacher"
      PENDING_PRINCIPAL -> "Pending Principal Approval"
      APPROVED -> "Approved & Sanctioned"
      REJECTED -> "Rejected"
    }
}

@IgnoreExtraProperties
data class LeaveApplication(
  @DocumentId val id: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val grade: String = "",
  val section: String = "",
  val parentId: String = "",
  val parentName: String = "",
  val startDate: String = "",
  val endDate: String = "",
  val reason: String = "",
  val status: String = LeaveStatus.PENDING_TEACHER.name,
  val teacherRemarks: String = "",
  val principalRemarks: String = "",
  val appliedDate: String = ""
) {
  val leaveStatus: LeaveStatus
    get() = try {
      LeaveStatus.valueOf(status)
    } catch (_: Exception) {
      LeaveStatus.PENDING_TEACHER
    }
}

@IgnoreExtraProperties
data class VanStopCoordinate(
  val stopName: String = "",
  val latitude: Double = 11.6540,
  val longitude: Double = 78.1720,
  val geofenceRadiusMeters: Double = 500.0,
  val landmark: String = ""
)

object SalemTransportLocations {
  val STOPS: Map<String, VanStopCoordinate> = mapOf(
    "Salem Old Bus Stand" to VanStopCoordinate("Salem Old Bus Stand", 11.6583, 78.1585, 500.0, "Town Railway Station Link"),
    "Ammapet Main Road" to VanStopCoordinate("Ammapet Main Road", 11.6540, 78.1720, 500.0, "Near Mariamman Temple Arch"),
    "Ponnammapet Gate" to VanStopCoordinate("Ponnammapet Gate", 11.6590, 78.1810, 500.0, "Ponnammapet Railway Crossing"),
    "Ayothiyapattinam" to VanStopCoordinate("Ayothiyapattinam", 11.6620, 78.1980, 500.0, "Harur Bypass Road"),
    "JMHSS Campus" to VanStopCoordinate("JMHSS Campus", 11.6680, 78.1920, 500.0, "School Main Gate Entrance"),
    "Hasthampatti" to VanStopCoordinate("Hasthampatti", 11.6780, 78.1520, 500.0, "Hasthampatti Roundana"),
    "Fairlands" to VanStopCoordinate("Fairlands", 11.6720, 78.1560, 500.0, "Fairlands Main Road"),
    "Gorimedu" to VanStopCoordinate("Gorimedu", 11.6750, 78.1750, 500.0, "Govt Arts College Area")
  )

  fun getCoordinatesForStop(stopName: String): Pair<Double, Double> {
    val stop = STOPS[stopName] ?: STOPS["Ammapet Main Road"]!!
    return Pair(stop.latitude, stop.longitude)
  }
}

@IgnoreExtraProperties
data class VanRoute(
  @DocumentId val id: String = "",
  val routeNumber: String = "",
  val routeName: String = "",
  val driverId: String = "",
  val driverName: String = "",
  val driverPhone: String = "",
  val vehicleNumber: String = "",
  val isActive: Boolean = false,
  val currentLat: Double = 11.6643, // Default Salem / TN coordinates
  val currentLng: Double = 78.1460,
  val speedKmh: Int = 0,
  val nextStop: String = "",
  val stops: List<String> = emptyList(),
  val studentsOnBoard: List<String> = emptyList(),
  val currentStopIndex: Int = 0,
  val isArrivedAtSchool: Boolean = false,
  val tripId: String = "trip-default",
  val headingDegrees: Float = 45f,
  val lastUpdated: Long = System.currentTimeMillis()
)

enum class NoticeCategory {
  CIRCULAR,
  EVENT,
  HOLIDAY,
  EXAM
}

@IgnoreExtraProperties
data class SchoolNotice(
  @DocumentId val id: String = "",
  val title: String = "",
  val content: String = "",
  val category: String = NoticeCategory.CIRCULAR.name,
  val targetAudience: String = "ALL", // "ALL", "PARENTS", "TEACHERS"
  val authorName: String = "School Office",
  val authorRole: String = "MANAGEMENT",
  val date: String = "",
  val eventDate: String? = null
) {
  val noticeCategory: NoticeCategory
    get() = try {
      NoticeCategory.valueOf(category)
    } catch (_: Exception) {
      NoticeCategory.CIRCULAR
    }
}

object SchoolLanguageStrings {
  fun appTitle(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Jayanthi Matric Hr. Sec. School"
    AppLanguage.TAMIL -> "ஜெயந்தி மெட்ரிக் மேல்நிலைப் பள்ளி"
    AppLanguage.HINDI -> "जयंती मैट्रिक उच्च माध्यमिक विद्यालय"
  }

  fun tagline(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Tirupur - 5 • Duty • Discipline • Dignity"
    AppLanguage.TAMIL -> "திருப்பூர் - 5 • கடமை • ஒழுக்கம் • கண்ணியம்"
    AppLanguage.HINDI -> "तिरुपूर - 5 • कर्तव्य • अनुशासन • प्रतिष्ठा"
  }

  fun signIn(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Sign In"
    AppLanguage.TAMIL -> "உள்நுழைக"
    AppLanguage.HINDI -> "साइन इन"
  }

  fun newRegistration(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "New Registration"
    AppLanguage.TAMIL -> "புதிய பதிவு"
    AppLanguage.HINDI -> "नया पंजीकरण"
  }

  fun startTrip(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "START TRIP (Live GPS)"
    AppLanguage.TAMIL -> "பயணத்தை தொடங்கு (நேரலை GPS)"
    AppLanguage.HINDI -> "यात्रा शुरू करें (लाइव जीपीएस)"
  }

  fun endTrip(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "END TRIP (At School)"
    AppLanguage.TAMIL -> "பயணத்தை முடி (பள்ளி வந்தடைந்தது)"
    AppLanguage.HINDI -> "यात्रा समाप्त करें (स्कूल पहुंचे)"
  }

  fun privateTransportTitle(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Private / Self Commute"
    AppLanguage.TAMIL -> "சொந்த வாகனம் / நடைப் பயணம்"
    AppLanguage.HINDI -> "निजी / स्वयं का साधन"
  }

  fun privateTransportDesc(lang: AppLanguage, studentName: String) = when (lang) {
    AppLanguage.ENGLISH -> "$studentName is not enrolled in the JMHSS School Van service. Commute is managed privately by parents."
    AppLanguage.TAMIL -> "$studentName பள்ளி வேன் சேவையில் பதிவு செய்யப்படவில்லை. பெற்றோரால் சொந்தமாக அழைத்து வரப்படுகிறார்."
    AppLanguage.HINDI -> "$studentName स्कूल वैन सेवा में नामांकित नहीं हैं। आवागमन माता-पिता द्वारा निजी तौर पर किया जाता है।"
  }
}

data class WeeklyAttendanceData(
  val weekLabel: String, // e.g. "Week 1", "Week 2", "Week 3", "Week 4", "Current Week"
  val dateRangeLabel: String, // e.g. "Oct 20 - Oct 25"
  val daysPresent: Int,
  val totalDays: Int = 5,
  val percentage: Float,
  val isCurrentWeek: Boolean = false
)

data class DayAttendanceStatus(
  val dayName: String, // "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
  val dateStr: String, // "26 Oct"
  val status: AttendanceStatus,
  val session: String = "Full Day",
  val remarks: String = ""
)

enum class MessagePriority {
  NORMAL,
  IMPORTANT,
  URGENT
}

@IgnoreExtraProperties
data class DigitalProgressReport(
  @DocumentId val id: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val grade: String = "",
  val section: String = "",
  val examName: String = "Term 1 Comprehensive Assessment",
  val term: String = "Term 1 (2026-2027)",
  val subjectMarks: Map<String, Int> = emptyMap(),
  val totalMarks: Int = 0,
  val maxMarks: Int = 500,
  val percentage: Float = 0f,
  val gradeLetter: String = "A+",
  val qualitativeFeedback: String = "",
  val academicStrengths: String = "",
  val areasForImprovement: String = "",
  val teacherConductRemarks: String = "Exemplary discipline and active classroom participation.",
  val teacherName: String = "Mrs. Revathi Ramanathan",
  val teacherId: String = "",
  val principalSignature: Boolean = true,
  val reportDate: String = "",
  val isPublished: Boolean = true
)

@IgnoreExtraProperties
data class ExamScheduleItem(
  @DocumentId val id: String = "",
  val examTitle: String = "Half-Yearly Examination 2026",
  val grade: String = "10",
  val subject: String = "Mathematics",
  val examDate: String = "2026-11-15", // "YYYY-MM-DD" or formatted date
  val dayName: String = "Monday",
  val sessionTime: String = "10:00 AM - 01:00 PM",
  val syllabusScope: String = "Units 1 to 6 • Full Portions",
  val roomNumber: String = "Hall 2B (Block A)",
  val maxMarks: Int = 100,
  val instructions: String = "Arrive 15 mins prior with JMHSS identity card and geometry set."
)

@IgnoreExtraProperties
data class GradeAnnouncement(
  @DocumentId val id: String = "",
  val title: String = "",
  val message: String = "",
  val senderName: String = "",
  val senderRole: String = "TEACHER", // "TEACHER", "PRINCIPAL", "MANAGEMENT"
  val senderId: String = "",
  val targetGrade: String = "10", // e.g. "10", "All", "12", "6"
  val targetSection: String = "All", // "A", "B", "All"
  val priority: String = MessagePriority.NORMAL.name,
  val dateStr: String = "",
  val timestamp: Long = System.currentTimeMillis()
) {
  val messagePriority: MessagePriority
    get() = try {
      MessagePriority.valueOf(priority)
    } catch (_: Exception) {
      MessagePriority.NORMAL
    }
}

data class StaffContact(
  val id: String = "",
  val name: String = "",
  val designation: String = "",
  val role: UserRole = UserRole.TEACHER,
  val phone: String = "",
  val email: String = "",
  val assignedClass: String = "",
  val subjects: String = "",
  val availableTime: String = "08:30 AM - 04:30 PM",
  val isPrimaryClassTeacher: Boolean = false
)
