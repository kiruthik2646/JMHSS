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
  MALAYALAM("ml", "Malayalam", "മലയാളം"),
  HINDI("hi", "Hindi", "हिन्दी"),
  TELUGU("te", "Telugu", "తెలుగు"),
  KANNADA("kn", "Kannada", "ಕನ್ನಡ");

  companion object {
    fun fromCode(code: String): AppLanguage = entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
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
  val vanName: String = "",
  val vanStop: String = ""
)

object SchoolConstants {
  const val SCHOOL_NAME = "Jayanthi Matriculation Higher Secondary School"
  const val MOTTO = "Duty, Discipline, Dignity"
  const val AFFILIATION = "Private Unaided (Recognized Matriculation Board of Tamil Nadu)"
  const val CAMPUS_ADDRESS = "Jayanthi Gardens, Arulpuram, Palladam Road, Tiruppur, Tamil Nadu, India, Pincode: 641605"
  const val CONTACT_PHONE = "+91 421 224 5890"
  const val CONTACT_MOBILE = "+91 94440 55667"
  const val CONTACT_EMAIL = "info@jayanthimatric.edu.in"
}

@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val name: String = "",
  val email: String = "",
  val phone: String = "",
  val dob: String = "", // Format: "YYYY-MM-DD" e.g. "1988-06-15"
  val admissionNo: String = "",
  val role: String = UserRole.PARENT.name,
  val status: String = AccountStatus.APPROVED.name,
  val linkedStudentIds: List<String> = emptyList(),
  val assignedClasses: List<String> = emptyList(),
  val assignedRouteId: String = "",
  val usesSchoolVan: Boolean = false,
  val vanName: String = "",
  val language: String = "en",
  val classTeacherFor: String = "", // e.g. "10-A"
  val subjectSpecialization: String = "", // e.g. "Mathematics", "Science"
  val subjectClasses: List<String> = emptyList(), // e.g. ["9-A", "9-B", "10-A", "10-B", "11-A"]
  val isAlsoParent: Boolean = false, // Dual capability: Staff + Parent (e.g. Teacher + Parent, Driver + Parent, Staff + Parent)
  val classSubjectsMap: Map<String, String> = emptyMap(), // Specific subject taught per class e.g. ["10-A" -> "Mathematics", "9-B" -> "Physics"]
  val compositeRoleTitle: String = "", // e.g. "Class Teacher + Subject Teacher + Parent"
  val customRoleTitle: String = "", // Custom typed role e.g. "Librarian", "PET Master", "Hostel Warden"
  val permissions: List<String> = emptyList(), // e.g. ["HOMEWORK_WRITE", "CIRCULAR_WRITE", "ATTENDANCE_WRITE", "BUS_MANAGE"]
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
    get() = when {
      customRoleTitle.isNotBlank() -> customRoleTitle
      compositeRoleTitle.isNotBlank() -> compositeRoleTitle
      else -> userRole.displayName
    }

  fun isBirthdayToday(targetMmDd: String = ""): Boolean {
    if (dob.isBlank()) return false
    val todayMmDd = if (targetMmDd.isNotBlank()) targetMmDd else {
      java.text.SimpleDateFormat("MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
    }
    return try {
      if (dob.contains("-")) {
        val parts = dob.split("-")
        if (parts.size == 3) "${parts[1]}-${parts[2]}" == todayMmDd else dob == todayMmDd
      } else false
    } catch (_: Exception) {
      false
    }
  }

  fun hasPermission(permission: String): Boolean {
    if (userRole == UserRole.PRINCIPAL || userRole == UserRole.CORRESPONDENT) return true
    if (permissions.isEmpty()) {
      return when (permission) {
        "HOMEWORK_WRITE" -> userRole == UserRole.TEACHER
        "CIRCULAR_WRITE" -> userRole == UserRole.TEACHER || userRole == UserRole.MANAGEMENT
        "ATTENDANCE_WRITE" -> userRole == UserRole.TEACHER
        "BUS_MANAGE" -> userRole == UserRole.DRIVER || userRole == UserRole.MANAGEMENT
        else -> true
      }
    }
    return permissions.contains(permission)
  }

  val allTeachingClasses: List<String>
    get() {
      val list = mutableListOf<String>()
      if (classTeacherFor.isNotBlank()) list.add(classTeacherFor)
      subjectClasses.forEach { if (!list.contains(it)) list.add(it) }
      assignedClasses.forEach { if (!list.contains(it)) list.add(it) }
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
  val attendanceRate: Float = 0f,
  val usesSchoolVan: Boolean = vanRouteId.isNotBlank(),
  val vanName: String = ""
) {
  val classSection: String
    get() = "$grade-$section"

  val isBoy: Boolean
    get() = gender.equals("Male", ignoreCase = true) || gender.equals("Boy", ignoreCase = true)

  val gradeLevel: String
    get() = when {
      grade.equals("Pre-KG", ignoreCase = true) -> "Pre-Kindergarten"
      grade.equals("LKG", ignoreCase = true) -> "Lower Kindergarten (LKG)"
      grade.equals("UKG", ignoreCase = true) -> "Upper Kindergarten (UKG)"
      else -> "Grade $grade"
    }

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
  val latitude: Double = 11.0545,
  val longitude: Double = 77.3482,
  val geofenceRadiusMeters: Double = 500.0,
  val landmark: String = ""
)

object TiruppurTransportLocations {
  val STOPS: Map<String, VanStopCoordinate> = mapOf(
    // Tiruppur Campus & Environs (Jayanthi Gardens, Arulpuram, Palladam Road)
    "JMHSS Campus" to VanStopCoordinate("JMHSS Campus", 11.0545, 77.3482, 500.0, "Jayanthi Gardens, Palladam Road"),
    "Jayanthi Gardens" to VanStopCoordinate("Jayanthi Gardens", 11.0545, 77.3482, 500.0, "School Main Gate Entrance"),
    "Arulpuram Bus Stop" to VanStopCoordinate("Arulpuram Bus Stop", 11.0421, 77.3315, 500.0, "Near Arulpuram Junction"),
    "Palladam Road Junction" to VanStopCoordinate("Palladam Road Junction", 10.9985, 77.2912, 500.0, "Palladam Highway Entry"),
    "Veerapandi Ring Road" to VanStopCoordinate("Veerapandi Ring Road", 11.0645, 77.3410, 500.0, "Veerapandi Main Arch"),
    "Tiruppur Old Bus Stand" to VanStopCoordinate("Tiruppur Old Bus Stand", 11.1085, 77.3411, 500.0, "Town Railway Station Link"),
    "Kangeyam Road" to VanStopCoordinate("Kangeyam Road", 11.0920, 77.3620, 500.0, "Kangeyam Road Signal")
  )

  fun getCoordinatesForStop(stopName: String): Pair<Double, Double> {
    val stop = STOPS[stopName]
      ?: STOPS.entries.find { stopName.contains(it.key, ignoreCase = true) }?.value
      ?: STOPS["JMHSS Campus"]!!
    return Pair(stop.latitude, stop.longitude)
  }
}

@IgnoreExtraProperties
data class VanRoute(
  @DocumentId val id: String = "",
  val routeNumber: String = "",
  val routeName: String = "",
  val busName: String = "",
  val driverId: String = "",
  val driverName: String = "",
  val driverPhone: String = "",
  val vehicleNumber: String = "",
  val isActive: Boolean = false,
  val currentLat: Double = 11.0545, // Tiruppur / Tamil Nadu coordinates
  val currentLng: Double = 77.3482,
  val speedKmh: Int = 0,
  val nextStop: String = "",
  val stops: List<String> = emptyList(),
  val studentsOnBoard: List<String> = emptyList(),
  val currentStopIndex: Int = 0,
  val isArrivedAtSchool: Boolean = false,
  val tripId: String = "trip-default",
  val headingDegrees: Float = 45f,
  val lastUpdated: Long = System.currentTimeMillis()
) {
  val displayBusName: String
    get() = busName.ifBlank { routeName.ifBlank { routeNumber } }
}

enum class NoticeCategory {
  CIRCULAR,
  EVENT,
  HOLIDAY,
  EXAM;

  val displayName: String
    get() = when (this) {
      CIRCULAR -> "General Circular"
      EVENT -> "School Event"
      HOLIDAY -> "Holiday Notice"
      EXAM -> "Exam Schedule"
    }
}

@IgnoreExtraProperties
data class SchoolNotice(
  @DocumentId val id: String = "",
  val title: String = "",
  val content: String = "",
  val category: String = NoticeCategory.CIRCULAR.name,
  val targetAudience: String = "ALL", // "ALL", "PARENTS", "TEACHERS"
  val targetClasses: List<String> = emptyList(), // e.g. ["Pre-KG", "LKG", "UKG", "10-A", "10-B"] or empty for all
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

  fun isForClass(cls: String): Boolean {
    if (targetClasses.isEmpty() || targetClasses.contains("All") || targetClasses.contains("ALL")) return true
    return targetClasses.any { it.equals(cls, ignoreCase = true) || cls.startsWith(it, ignoreCase = true) }
  }
}

@IgnoreExtraProperties
data class HomeworkAssignment(
  @DocumentId val id: String = "",
  val title: String = "",
  val subject: String = "",
  val description: String = "",
  val targetClasses: List<String> = emptyList(), // e.g. ["Pre-KG", "LKG", "UKG", "1-A", "10-A"] or ["All"]
  val teacherId: String = "",
  val teacherName: String = "",
  val assignedDate: String = "",
  val dueDate: String = "",
  val priority: String = MessagePriority.NORMAL.name,
  val aiGeneratedAssistance: String = "",
  val timestamp: Long = System.currentTimeMillis()
) {
  fun isForClass(cls: String): Boolean {
    if (targetClasses.isEmpty() || targetClasses.contains("All") || targetClasses.contains("ALL")) return true
    return targetClasses.any { it.equals(cls, ignoreCase = true) || cls.startsWith(it, ignoreCase = true) }
  }
}

object SchoolLanguageStrings {
  fun appTitle(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Jayanthi Matric Hr. Sec. School"
    AppLanguage.TAMIL -> "ஜெயந்தி மெட்ரிக் மேல்நிலைப் பள்ளி"
    AppLanguage.MALAYALAM -> "ജയന്തി മെട്രിക് ഹയർ സെക്കൻഡറി സ്കൂൾ"
    AppLanguage.HINDI -> "जयंती मैट्रिक उच्च माध्यमिक विद्यालय"
    AppLanguage.TELUGU -> "జయంతి మెట్రిక్ హయ్యర్ సెకండరీ స్కూల్"
    AppLanguage.KANNADA -> "ಜಯಂತಿ ಮೆಟ್ರಿಕ್ ಹೈಯರ್ ಸೆಕೆಂಡರಿ ಶಾಲೆ"
  }

  fun tagline(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Tirupur - 5 • Duty • Discipline • Dignity"
    AppLanguage.TAMIL -> "திருப்பூர் - 5 • கடமை • ஒழுக்கம் • கண்ணியம்"
    AppLanguage.MALAYALAM -> "തിരുപ്പൂർ - 5 • കടമ • അച്ചടക്കം • അന്തസ്സ്"
    AppLanguage.HINDI -> "तिरुपूर - 5 • कर्तव्य • अनुशासन • प्रतिष्ठा"
    AppLanguage.TELUGU -> "తిరుపూర్ - 5 • కర్తవ్యం • క్రమశిక్షణ • గౌరవం"
    AppLanguage.KANNADA -> "ತಿರುಪುರ್ - 5 • ಕರ್ತವ್ಯ • ಶಿಸ್ತು • ಘನತೆ"
  }

  fun signIn(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Sign In"
    AppLanguage.TAMIL -> "உள்நுழைக"
    AppLanguage.MALAYALAM -> "ലോഗിൻ ചെയ്യുക"
    AppLanguage.HINDI -> "साइन इन"
    AppLanguage.TELUGU -> "సైన్ ఇన్"
    AppLanguage.KANNADA -> "ಸೈನ್ ಇನ್"
  }

  fun newRegistration(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "New Registration"
    AppLanguage.TAMIL -> "புதிய பதிவு"
    AppLanguage.MALAYALAM -> "പുതിയ രജിസ്ട്രേഷൻ"
    AppLanguage.HINDI -> "नया पंजीकरण"
    AppLanguage.TELUGU -> "కొత్త నమోదు"
    AppLanguage.KANNADA -> "ಹೊಸ ನೋಂದಣಿ"
  }

  fun startTrip(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "START TRIP (Live GPS)"
    AppLanguage.TAMIL -> "பயணத்தை தொடங்கு (நேரலை GPS)"
    AppLanguage.MALAYALAM -> "യാത്ര ആരംഭിക്കുക (തത്സമയ GPS)"
    AppLanguage.HINDI -> "यात्रा शुरू करें (लाइव जीपीएस)"
    AppLanguage.TELUGU -> "ప్రయాణం ప్రారంభించండి (లైవ్ GPS)"
    AppLanguage.KANNADA -> "ಪ್ರಯಾಣ ಪ್ರಾರಂಭಿಸಿ (ಲೈವ್ ಜಿಪಿಎಸ್)"
  }

  fun endTrip(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "END TRIP (At School)"
    AppLanguage.TAMIL -> "பயணத்தை முடி (பள்ளி வந்தடைந்தது)"
    AppLanguage.MALAYALAM -> "യാത്ര അവസാനിപ്പിക്കുക (സ്കൂളിൽ എത്തി)"
    AppLanguage.HINDI -> "यात्रा समाप्त करें (स्कूल पहुंचे)"
    AppLanguage.TELUGU -> "ప్రయాణం ముగించండి (పాఠశాలకు చేరింది)"
    AppLanguage.KANNADA -> "ಪ್ರಯಾಣ ಮುಗಿಸಿ (ಶಾಲೆ ತಲುಪಿದೆ)"
  }

  fun privateTransportTitle(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Private / Self Commute"
    AppLanguage.TAMIL -> "சொந்த வாகனம் / நடைப் பயணம்"
    AppLanguage.MALAYALAM -> "സ്വകാര്യ വാഹനം / സ്വന്തം യാത്ര"
    AppLanguage.HINDI -> "निजी / स्वयं का साधन"
    AppLanguage.TELUGU -> "వ్యక్తిగత ప్రయాణం"
    AppLanguage.KANNADA -> "ಸ್ವಂತ ಸಾರಿಗೆ / ನಡಿಗೆ"
  }

  fun privateTransportDesc(lang: AppLanguage, studentName: String) = when (lang) {
    AppLanguage.ENGLISH -> "$studentName is not enrolled in the JMHSS School Van service. Commute is managed privately by parents."
    AppLanguage.TAMIL -> "$studentName பள்ளி வேன் சேவையில் பதிவு செய்யப்படவில்லை. பெற்றோரால் சொந்தமாக அழைத்து வரப்படுகிறார்."
    AppLanguage.MALAYALAM -> "$studentName സ്കൂൾ വാൻ സർവീസിൽ ചേർന്നിട്ടില്ല. രക്ഷിതാക്കൾ സ്വന്തമായി യാത്ര ക്രമീകരിക്കുന്നു."
    AppLanguage.HINDI -> "$studentName स्कूल वैन सेवा में नामांकित नहीं हैं। आवागमन माता-पिता द्वारा निजी तौर पर किया जाता है।"
    AppLanguage.TELUGU -> "$studentName స్కూల్ వ్యాన్ సర్వీస్‌లో నమోదు కాలేదు. తల్లిదండ్రులు వ్యక్తిగతంగా చూసుకుంటారు."
    AppLanguage.KANNADA -> "$studentName ಶಾಲಾ ವ್ಯಾನ್ ಸೇವೆಯಲ್ಲಿ ನೋಂದಾಯಿಸಿಲ್ಲ. ಪೋಷಕರು ಸ್ವಂತವಾಗಿ ಕರೆದೊಯ್ಯುತ್ತಾರೆ."
  }

  fun settings(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Settings"
    AppLanguage.TAMIL -> "அமைப்புகள்"
    AppLanguage.MALAYALAM -> "ക്രമീകരണങ്ങൾ"
    AppLanguage.HINDI -> "सेटिंग्स"
    AppLanguage.TELUGU -> "సెట్టింగ్‌లు"
    AppLanguage.KANNADA -> "ಸೆಟ್ಟಿಂಗ್‌ಗಳು"
  }

  fun deleteAccount(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Delete Account"
    AppLanguage.TAMIL -> "கணக்கை நீக்கு"
    AppLanguage.MALAYALAM -> "അക്കൗണ്ട് ഇല്ലാതാക്കുക"
    AppLanguage.HINDI -> "खाता हटाएं"
    AppLanguage.TELUGU -> "ఖాతాను తొలగించండి"
    AppLanguage.KANNADA -> "ಖಾತೆಯನ್ನು ಅಳಿಸಿ"
  }

  fun homework(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Homework & Assignments"
    AppLanguage.TAMIL -> "வீட்டுப்பாடம் & பணிகள்"
    AppLanguage.MALAYALAM -> "ഹോംവർക്ക് & അസൈൻമെന്റുകൾ"
    AppLanguage.HINDI -> "गृहकार्य और असाइनमेंट"
    AppLanguage.TELUGU -> "హోంవర్క్ & అసైన్‌మెంట్లు"
    AppLanguage.KANNADA -> "ಮನೆಕೆಲಸ ಮತ್ತು ನಿಯೋಜನೆಗಳು"
  }

  fun circulars(lang: AppLanguage) = when (lang) {
    AppLanguage.ENGLISH -> "Circulars & Notices"
    AppLanguage.TAMIL -> "சுற்றறிக்கைகள் & அறிவிப்புகள்"
    AppLanguage.MALAYALAM -> "സർക്കുലറുകളും അറിയിപ്പുകളും"
    AppLanguage.HINDI -> "परिपत्र और नोटिस"
    AppLanguage.TELUGU -> "సర్క్యులర్లు & నోటీసులు"
    AppLanguage.KANNADA -> "ಸುತ್ತೋಲೆಗಳು ಮತ್ತು ಸೂಚನೆಗಳು"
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
  val teacherConductRemarks: String = "",
  val teacherName: String = "",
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

@IgnoreExtraProperties
data class AccountCreationLog(
  @DocumentId val id: String = "",
  val timestamp: Long = System.currentTimeMillis(),
  val formattedDate: String = "",
  val name: String = "",
  val phone: String = "",
  val email: String = "",
  val role: String = "",
  val admissionNo: String = "",
  val details: String = "",
  val status: String = "PENDING"
)

enum class TimetableDay(val shortCode: String, val displayName: String) {
  MON("MON", "Monday"),
  TUE("TUE", "Tuesday"),
  WED("WED", "Wednesday"),
  THU("THU", "Thursday"),
  FRI("FRI", "Friday"),
  SAT("SAT", "Saturday");

  companion object {
    fun fromCalendarDay(calendarDay: Int): TimetableDay = when (calendarDay) {
      java.util.Calendar.TUESDAY -> TUE
      java.util.Calendar.WEDNESDAY -> WED
      java.util.Calendar.THURSDAY -> THU
      java.util.Calendar.FRIDAY -> FRI
      java.util.Calendar.SATURDAY -> SAT
      else -> MON
    }

    fun fromCode(code: String): TimetableDay =
      entries.firstOrNull { it.shortCode.equals(code, ignoreCase = true) } ?: MON
  }
}

@IgnoreExtraProperties
data class TimetableEntry(
  @DocumentId val id: String = "",
  val classSection: String = "10-A",
  val dayOfWeek: String = TimetableDay.MON.shortCode,
  val periodNumber: Int = 1,
  val startTime: String = "09:00 AM",
  val endTime: String = "09:45 AM",
  val subject: String = "",
  val teacherName: String = "",
  val teacherId: String = "",
  val roomNumber: String = "",
  val isBreak: Boolean = false,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  val dayEnum: TimetableDay
    get() = TimetableDay.fromCode(dayOfWeek)
}

@IgnoreExtraProperties
data class DirectMessageThread(
  @DocumentId val id: String = "",
  val participantUids: List<String> = emptyList(),
  val participantNames: Map<String, String> = emptyMap(),
  val participantRoles: Map<String, String> = emptyMap(),
  val studentName: String = "",
  val classSection: String = "",
  val subject: String = "",
  val lastMessageText: String = "",
  val lastMessageSenderUid: String = "",
  val lastMessageTime: Long = System.currentTimeMillis(),
  val unreadByUids: List<String> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
) {
  fun otherParticipantName(currentUid: String): String {
    val otherUid = participantUids.firstOrNull { it != currentUid }
    return otherUid?.let { participantNames[it] }.orEmpty().ifBlank { "School Contact" }
  }

  fun otherParticipantRole(currentUid: String): String {
    val otherUid = participantUids.firstOrNull { it != currentUid }
    return otherUid?.let { participantRoles[it] }.orEmpty().ifBlank { "STAFF" }
  }

  fun isUnreadFor(currentUid: String): Boolean = unreadByUids.contains(currentUid)
}

@IgnoreExtraProperties
data class DirectMessage(
  @DocumentId val id: String = "",
  val threadId: String = "",
  val participantUids: List<String> = emptyList(),
  val senderUid: String = "",
  val senderName: String = "",
  val senderRole: String = "",
  val text: String = "",
  val sentAtMillis: Long = System.currentTimeMillis(),
  @ServerTimestamp val createdAt: Timestamp? = null
)

