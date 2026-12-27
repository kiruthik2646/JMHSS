package com.example.ui.teacher

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Tune
import com.example.data.model.AccountStatus
import com.example.data.model.UserRole
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.DigitalProgressReport
import com.example.data.model.ExamMark
import com.example.data.model.GradeAnnouncement
import com.example.data.model.HomeworkAssignment
import com.example.data.model.LeaveApplication
import com.example.data.model.LeaveStatus
import com.example.data.model.MessagePriority
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.service.BirthdayNotificationHelper
import com.example.ui.components.BadgeTone
import com.example.ui.components.BirthdayGreetingCardDialog
import com.example.ui.components.CelebratoryBirthdayBanner
import com.example.ui.components.D3MarksTrendChart
import com.example.ui.components.DialogHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LeaveStatusBadge
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumChip
import com.example.ui.components.PremiumPrimaryButton
import com.example.ui.components.PremiumRoleHeader
import com.example.ui.components.PremiumScrollableTabBar
import com.example.ui.components.PremiumSecondaryButton
import com.example.ui.components.PremiumSubCard
import com.example.ui.components.PremiumTabItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.premiumOutlinedTextFieldColors
import com.example.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherPortalScreen(
  teacher: UserProfile,
  students: List<Student>,
  attendanceRecords: List<AttendanceRecord>,
  leaves: List<LeaveApplication>,
  progressReports: List<DigitalProgressReport> = emptyList(),
  gradeAnnouncements: List<GradeAnnouncement> = emptyList(),
  homework: List<HomeworkAssignment> = emptyList(),
  notices: List<SchoolNotice> = emptyList(),
  examMarks: List<ExamMark> = emptyList(),
  onMarkAttendance: (studentId: String, status: AttendanceStatus, reason: String) -> Unit,
  onAddMarks: (studentId: String, examName: String, marks: Map<String, Int>) -> Unit,
  onTeacherReviewLeave: (leaveId: String, approved: Boolean, remarks: String) -> Unit,
  onGenerateProgressReport: (DigitalProgressReport) -> Unit = {},
  onPublishGradeAnnouncement: (title: String, message: String, targetGrade: String, targetSection: String, priority: MessagePriority) -> Unit = { _, _, _, _, _ -> },
  onAssignHomework: (title: String, subject: String, description: String, targetClasses: List<String>, dueDate: String, priority: String, aiAssistance: String) -> Unit = { _, _, _, _, _, _, _ -> },
  onDeleteHomework: (String) -> Unit = {},
  onPublishNotice: (title: String, content: String, category: NoticeCategory, audience: String, targetClasses: List<String>) -> Unit = { _, _, _, _, _ -> },
  onDraftCircularWithAi: (topic: String, audience: String, details: String, onResult: (String) -> Unit) -> Unit = { _, _, _, _ -> },
  onUpdateTeacherAssignments: (isClassTeacher: Boolean, classTeacherClass: String, subjectClasses: List<String>, classSubjectsMap: Map<String, String>) -> Unit = { _, _, _, _ -> },
  timetableEntries: List<com.example.data.model.TimetableEntry> = emptyList(),
  allUsers: List<UserProfile> = emptyList(),
  messageThreads: List<com.example.data.model.DirectMessageThread> = emptyList(),
  messagesByThread: Map<String, List<com.example.data.model.DirectMessage>> = emptyMap(),
  onSaveTimetableEntry: (com.example.data.model.TimetableEntry) -> Unit = {},
  onDeleteTimetableEntry: (String) -> Unit = {},
  onStartDirectMessageThread: (otherUid: String, otherName: String, otherRole: String, subject: String, studentName: String, classSection: String, initialMessage: String) -> com.example.data.model.DirectMessageThread? = { _, _, _, _, _, _, _ -> null },
  onSendDirectMessage: (threadId: String, text: String) -> Unit = { _, _ -> },
  onMarkThreadRead: (threadId: String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.appColors
  val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

  var selectedTab by remember { mutableIntStateOf(0) }
  var showMarksDialog by remember { mutableStateOf(false) }
  var marksPreSelectedStudentId by remember { mutableStateOf<String?>(null) }
  var showProgressReportDialog by remember { mutableStateOf(false) }
  var showHomeworkDialog by remember { mutableStateOf(false) }
  var showCircularDialog by remember { mutableStateOf(false) }
  var selectedBirthdayStudent by remember { mutableStateOf<Student?>(null) }
  var studentToContact by remember { mutableStateOf<Student?>(null) }

  // Teaching Load Configuration State
  var isClassTeacherState by remember(teacher) { mutableStateOf(teacher.classTeacherFor.isNotBlank()) }
  var classTeacherClassState by remember(teacher) { mutableStateOf(teacher.classTeacherFor) }
  var selectedSubjectClassesState by remember(teacher) { mutableStateOf(teacher.subjectClasses.toSet()) }
  var classSubjectsMapState by remember(teacher) { mutableStateOf(teacher.classSubjectsMap) }

  val allTeacherClasses = remember(teacher, selectedSubjectClassesState, classTeacherClassState, isClassTeacherState) {
    val classes = mutableListOf<String>()
    if (isClassTeacherState && classTeacherClassState.isNotBlank()) {
      classes.add(classTeacherClassState)
    }
    classes.addAll(selectedSubjectClassesState)
    classes.distinct()
  }
  var activeClass by remember {
    mutableStateOf(teacher.classTeacherFor.ifBlank { allTeacherClasses.firstOrNull() ?: "" })
  }
  LaunchedEffect(allTeacherClasses) {
    if (activeClass.isBlank() || (allTeacherClasses.isNotEmpty() && !allTeacherClasses.contains(activeClass))) {
      activeClass = allTeacherClasses.firstOrNull() ?: ""
    }
  }

  val isClassTeacherForActive = activeClass.isNotBlank() &&
    teacher.classTeacherFor.isNotBlank() &&
    teacher.classTeacherFor.equals(activeClass, ignoreCase = true)

  val classStudents = if (activeClass.isBlank()) {
    students
  } else {
    students.filter {
      val studentClass = "${it.grade}-${it.section}".trim()
      studentClass.equals(activeClass, ignoreCase = true) ||
        it.classSection.equals(activeClass, ignoreCase = true) ||
        (it.grade.isNotBlank() && (activeClass.equals(it.grade, ignoreCase = true) || activeClass.startsWith("${it.grade}-", ignoreCase = true)))
    }
  }

  val pendingLeaveCount = leaves.count { it.leaveStatus == LeaveStatus.PENDING_TEACHER }
  val unreadMsgCount = messageThreads.count { it.isUnreadFor(teacher.id) }
  val tabs = remember(pendingLeaveCount, unreadMsgCount) {
    listOf(
      PremiumTabItem("Attendance", androidx.compose.material.icons.Icons.AutoMirrored.Outlined.FactCheck, "tab_teacher_att"),
      PremiumTabItem("Marks Entry", Icons.Outlined.School, "tab_teacher_marks"),
      PremiumTabItem("Leaves", androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Assignment, "tab_teacher_leaves", pendingLeaveCount),
      PremiumTabItem("Progress Reports", Icons.Outlined.PostAdd, "tab_teacher_reports"),
      PremiumTabItem("Announcements", Icons.Outlined.Campaign, "tab_teacher_broadcast"),
      PremiumTabItem("Homework & Circulars", androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Assignment, "tab_teacher_homework"),
      PremiumTabItem("Teaching Load", Icons.Outlined.Tune, "tab_teacher_classes_config"),
      PremiumTabItem("Timetable", Icons.Outlined.Schedule, "tab_teacher_timetable"),
      PremiumTabItem("Messages", androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Message, "tab_teacher_messages", unreadMsgCount)
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // 1. Faculty Header + Teaching Load Selector
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      val subtitleText = buildString {
        if (teacher.classTeacherFor.isNotBlank()) append("Class Teacher: ${teacher.classTeacherFor} • ")
        append(if (teacher.subjectSpecialization.isNotBlank()) teacher.subjectSpecialization else "Faculty Portal")
      }
      PremiumRoleHeader(
        roleLabel = "Faculty ID: ${teacher.id.take(8)}",
        title = teacher.name.ifBlank { "Faculty Member" },
        subtitle = subtitleText,
        icon = Icons.Outlined.School
      )

      Spacer(modifier = Modifier.height(10.dp))

      if (allTeacherClasses.isEmpty()) {
        PremiumSubCard(
          containerColor = colors.warningContainer,
          borderColor = colors.warning.copy(alpha = 0.45f),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          onClick = { selectedTab = 6 }
        ) {
          Text(
            text = "No classes configured yet — Tap here or open Teaching Load to assign your classes.",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary
          )
        }
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          allTeacherClasses.forEach { cls ->
            val isSelected = activeClass == cls
            val isCT = teacher.classTeacherFor.equals(cls, ignoreCase = true)
            PremiumChip(
              label = if (isCT) "Class $cls (CT)" else "Class $cls",
              selected = isSelected,
              onClick = { activeClass = cls },
              icon = if (isCT) Icons.Outlined.StarOutline else Icons.Outlined.School,
              modifier = Modifier.testTag("class_selector_chip_$cls")
            )
          }
        }
      }
    }

    // 2. Scrollable Tab Bar
    PremiumScrollableTabBar(
      tabs = tabs,
      selectedIndex = selectedTab,
      onSelectTab = { selectedTab = it }
    )

    // 3. Tab Content
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 14.dp,
        bottom = 24.dp + navBarBottom
      ),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // TAB 0: Daily Attendance Register
      if (selectedTab == 0) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PremiumSecondaryButton(
              text = "Attendance PDF",
              icon = Icons.Outlined.PictureAsPdf,
              onClick = {
                val res = com.example.util.SchoolReportExporter.exportAttendancePdf(
                  context = context,
                  title = "Class ${activeClass.ifBlank { "All" }}",
                  subtitle = "Faculty Attendance Register",
                  records = attendanceRecords.filter { activeClass.isBlank() || "${it.grade}-${it.section}".equals(activeClass, ignoreCase = true) }
                )
                com.example.util.SchoolReportExporter.shareExportedFile(context, res)
              },
              modifier = Modifier.weight(1f).testTag("teacher_export_attendance_pdf")
            )
            PremiumSecondaryButton(
              text = "Marks CSV",
              icon = Icons.Outlined.Download,
              onClick = {
                val res = com.example.util.SchoolReportExporter.exportReportCardsCsv(
                  context = context,
                  title = "Class_${activeClass.ifBlank { "All" }}",
                  marks = examMarks.filter { activeClass.isBlank() || "${it.grade}-${it.section}".equals(activeClass, ignoreCase = true) },
                  reports = progressReports.filter { activeClass.isBlank() || "${it.grade}-${it.section}".equals(activeClass, ignoreCase = true) }
                )
                com.example.util.SchoolReportExporter.shareExportedFile(context, res)
              },
              modifier = Modifier.weight(1f).testTag("teacher_export_marks_csv")
            )
          }
        }
        item {
          val todayMonthDay = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
          val classBirthdays = classStudents.filter { it.isBirthdayToday(todayMonthDay) }
          if (classBirthdays.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              classBirthdays.forEach { bStudent ->
                CelebratoryBirthdayBanner(
                  student = bStudent,
                  onResendPush = {
                    BirthdayNotificationHelper.sendBirthdayPushNotification(
                      context = context,
                      student = bStudent,
                      parentName = bStudent.parentName.ifEmpty { "Respected Parent" },
                      forceResend = true
                    )
                    Toast.makeText(context, "Birthday greeting sent to ${bStudent.name}'s parent", Toast.LENGTH_SHORT).show()
                  },
                  onViewCard = { selectedBirthdayStudent = bStudent }
                )
              }
            }
            Spacer(modifier = Modifier.height(10.dp))
          }

          val todayStr = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date())
          val presentCount = classStudents.count { it.isPresentToday }
          val totalCount = classStudents.size
          val percentage = if (totalCount > 0) (presentCount * 100) / totalCount else 0

          PremiumCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Class Attendance Register",
                  style = MaterialTheme.typography.titleMedium,
                  color = colors.textPrimary
                )
                Text(
                  text = "$todayStr • Class $activeClass",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
              }
              if (isClassTeacherForActive) {
                StatusBadgePill(text = "Class Teacher", tone = BadgeTone.NAVY)
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              AttendanceStatChip(
                label = "Present",
                value = "$presentCount / $totalCount",
                bg = colors.successContainer,
                fg = colors.success,
                modifier = Modifier.weight(1f)
              )
              AttendanceStatChip(
                label = "Absent",
                value = "${totalCount - presentCount}",
                bg = colors.errorContainer,
                fg = colors.error,
                modifier = Modifier.weight(1f)
              )
              AttendanceStatChip(
                label = "Rate",
                value = "$percentage%",
                bg = colors.secondaryBlueContainer,
                fg = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
              )
            }
          }
        }

        if (classStudents.isEmpty()) {
          item {
            EmptyStateCard(
              icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.FactCheck,
              title = "No Students In Selected Class",
              description = "Select another class above or enroll students into Class $activeClass."
            )
          }
        } else {
          items(classStudents) { student ->
            val todayDateKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
            val todayRecord = attendanceRecords.firstOrNull { it.studentId == student.id && it.date == todayDateKey }
            val isLateToday = todayRecord?.status == AttendanceStatus.LATE.name
            val monthlyRate = student.attendanceRate
            val rateTone = when {
              monthlyRate >= 90f -> BadgeTone.SUCCESS
              monthlyRate >= 75f -> BadgeTone.WARNING
              else -> BadgeTone.ERROR
            }

            PremiumCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier.testTag("teacher_att_row_${student.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.weight(1f)
                ) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(
                        when {
                          isLateToday -> colors.warningContainer
                          student.isPresentToday -> colors.successContainer
                          else -> colors.errorContainer
                        }
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "${student.rollNo}",
                      style = MaterialTheme.typography.labelLarge,
                      color = when {
                        isLateToday -> colors.warning
                        student.isPresentToday -> colors.success
                        else -> colors.error
                      }
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                      text = student.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = "Adm: ${student.admissionNo} • Parent: ${student.parentName.ifBlank { "Guardian" }}",
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.textSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgePill(
                  text = "Monthly ${monthlyRate.toInt()}%",
                  tone = rateTone
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                // Present / Late / Absent Segmented Controls
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  AttendanceToggleChip(
                    code = "P",
                    selected = student.isPresentToday && !isLateToday,
                    activeColor = colors.success,
                    onClick = {
                      onMarkAttendance(student.id, AttendanceStatus.PRESENT, "")
                      Toast.makeText(context, "${student.name} marked Present • Parent notified", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("mark_present_${student.id}")
                  )
                  AttendanceToggleChip(
                    code = "L",
                    selected = isLateToday,
                    activeColor = colors.warning,
                    onClick = {
                      onMarkAttendance(student.id, AttendanceStatus.LATE, "Late Arrival")
                      Toast.makeText(context, "${student.name} marked Late • Parent notified", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("mark_late_${student.id}")
                  )
                  AttendanceToggleChip(
                    code = "A",
                    selected = !student.isPresentToday,
                    activeColor = colors.error,
                    onClick = {
                      onMarkAttendance(student.id, AttendanceStatus.ABSENT, "Absent")
                      Toast.makeText(context, "${student.name} marked Absent • Parent notified", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("mark_absent_${student.id}")
                  )
                }

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = colors.secondaryBlueContainer,
                  modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { studentToContact = student }
                    .testTag("contact_parent_btn_${student.id}")
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Phone,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Contact Parent",
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                      color = MaterialTheme.colorScheme.primary
                    )
                  }
                }
              }
            }
          }
        }
      }

      // TAB 1: Assessment Marks Entry & Trend Line
      if (selectedTab == 1) {
        val classMarks = examMarks.filter { em ->
          classStudents.any { s -> s.id == em.studentId || s.name.equals(em.studentName, ignoreCase = true) }
        }

        item {
          D3MarksTrendChart(
            studentName = "Class $activeClass Academic Cohort",
            examMarks = classMarks
          )
        }

        item {
          PremiumCard {
            SectionHeader(
              title = "Class $activeClass Marks Entry",
              subtitle = "Record Unit & Term assessments with automatic grade calculation",
              icon = Icons.Outlined.School
            )
            Spacer(modifier = Modifier.height(12.dp))
            PremiumPrimaryButton(
              text = "Enter Exam Marks for Class $activeClass",
              onClick = {
                marksPreSelectedStudentId = null
                showMarksDialog = true
              },
              icon = Icons.Outlined.Add,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("open_marks_dialog_btn")
            )
          }
        }

        item {
          SectionHeader(
            title = "Students in $activeClass (${classStudents.size})",
            subtitle = "Tap Enter Mark to record scores for an individual student"
          )
        }

        items(classStudents) { student ->
          val studentMarks = examMarks.filter { it.studentId == student.id || it.studentName.equals(student.name, ignoreCase = true) }
          PremiumCard(
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.testTag("teacher_student_mark_card_${student.id}")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${student.rollNo}. ${student.name}",
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "Adm No: ${student.admissionNo} • Attendance: ${student.attendanceRate.toInt()}%",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = {
                  marksPreSelectedStudentId = student.id
                  showMarksDialog = true
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                  .defaultMinSize(minHeight = 40.dp)
                  .testTag("enter_mark_btn_${student.id}")
              ) {
                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Enter Mark", style = MaterialTheme.typography.labelMedium)
              }
            }

            if (studentMarks.isNotEmpty()) {
              Spacer(modifier = Modifier.height(10.dp))
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                studentMarks.takeLast(3).forEach { mark ->
                  StatusBadgePill(
                    text = "${mark.examName}: ${mark.percentage.toInt()}% (${mark.gradeLetter})",
                    tone = BadgeTone.NAVY
                  )
                }
              }
            }
          }
        }
      }

      // TAB 2: Leave Review
      if (selectedTab == 2) {
        val classLeaves = leaves.filter { it.grade.isNotBlank() && activeClass.startsWith(it.grade) }
        item {
          SectionHeader(
            title = "Student Leave Requests",
            subtitle = "Class $activeClass applications awaiting review"
          )
        }

        if (classLeaves.isEmpty()) {
          item {
            EmptyStateCard(
              icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Assignment,
              title = "No Leave Applications Pending",
              description = "Leave requests submitted by parents for Class $activeClass will appear here."
            )
          }
        } else {
          items(classLeaves) { leave ->
            PremiumCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier.testTag("teacher_leave_item_${leave.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = leave.studentName,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "Duration: ${leave.startDate} to ${leave.endDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                LeaveStatusBadge(status = leave.leaveStatus)
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Reason: ${leave.reason}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textPrimary
              )

              if (leave.leaveStatus == LeaveStatus.PENDING_TEACHER) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  PremiumSecondaryButton(
                    text = "Decline",
                    onClick = { onTeacherReviewLeave(leave.id, false, "Declined: Insufficient notice") },
                    icon = Icons.Outlined.Close,
                    contentColor = colors.error,
                    borderColor = colors.error.copy(alpha = 0.4f),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("decline_leave_${leave.id}")
                  )
                  PremiumPrimaryButton(
                    text = "Recommend",
                    onClick = { onTeacherReviewLeave(leave.id, true, "Recommended by Class Teacher (${teacher.name})") },
                    icon = Icons.Outlined.Check,
                    containerColor = colors.success,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("approve_leave_${leave.id}")
                  )
                }
              }
            }
          }
        }
      }

      // TAB 3: Digital Progress Reports
      if (selectedTab == 3) {
        item {
          PremiumCard {
            SectionHeader(
              title = "Digital Progress Reports",
              subtitle = "Compose qualitative teacher remarks alongside subject marks",
              icon = Icons.Outlined.PostAdd
            )
            Spacer(modifier = Modifier.height(12.dp))
            PremiumPrimaryButton(
              text = "Generate Progress Report",
              onClick = { showProgressReportDialog = true },
              icon = Icons.Outlined.Add,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("open_progress_report_dialog_btn")
            )
          }
        }

        item {
          SectionHeader(
            title = "Published Progress Reports (${progressReports.size})",
            subtitle = "Synced with parent portals"
          )
        }

        if (progressReports.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.PostAdd,
              title = "No Progress Reports Generated",
              description = "Tap the button above to create and publish a student progress report."
            )
          }
        } else {
          items(progressReports) { report ->
            PremiumCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier.testTag("teacher_report_${report.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = report.studentName,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "Class ${report.grade}-${report.section} • ${report.term}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryBlue
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgePill(
                  text = "Grade ${report.gradeLetter} (${report.percentage.toInt()}%)",
                  tone = BadgeTone.NAVY
                )
              }
              if (report.qualitativeFeedback.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Feedback: ${report.qualitativeFeedback}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }
      }

      // TAB 4: Grade Level Announcements
      if (selectedTab == 4) {
        item {
          var announcementTitle by remember { mutableStateOf("") }
          var announcementMsg by remember { mutableStateOf("") }
          val targetGrade = activeClass.take(2).trimEnd('-')
          var selectedPriority by remember { mutableStateOf(MessagePriority.NORMAL) }

          PremiumCard(modifier = Modifier.testTag("announcement_composer_card")) {
            SectionHeader(
              title = "Broadcast Grade Notice",
              subtitle = "Send targeted announcements to parents of Grade ${targetGrade.ifBlank { "All" }}",
              icon = Icons.Outlined.Campaign
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = announcementTitle,
              onValueChange = { announcementTitle = it },
              label = { Text("Notice Title / Subject") },
              placeholder = { Text("e.g. Maths Revision Test or Science Lab Materials") },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = premiumOutlinedTextFieldColors(),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("announcement_title_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = announcementMsg,
              onValueChange = { announcementMsg = it },
              label = { Text("Announcement Content / Instructions") },
              placeholder = { Text("Enter all urgent instructions for parents and students...") },
              maxLines = 4,
              shape = RoundedCornerShape(12.dp),
              colors = premiumOutlinedTextFieldColors(),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("announcement_msg_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = "Urgency Priority",
              style = MaterialTheme.typography.labelMedium,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              MessagePriority.values().forEach { prio ->
                PremiumChip(
                  label = prio.name,
                  selected = selectedPriority == prio,
                  onClick = { selectedPriority = prio },
                  modifier = Modifier.testTag("prio_chip_${prio.name.lowercase()}")
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            PremiumPrimaryButton(
              text = "Broadcast to Grade ${targetGrade.ifBlank { "All" }}",
              onClick = {
                if (announcementTitle.isNotBlank() && announcementMsg.isNotBlank()) {
                  onPublishGradeAnnouncement(
                    announcementTitle,
                    announcementMsg,
                    targetGrade,
                    "All",
                    selectedPriority
                  )
                  announcementTitle = ""
                  announcementMsg = ""
                }
              },
              enabled = announcementTitle.isNotBlank() && announcementMsg.isNotBlank(),
              icon = Icons.Outlined.Campaign,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("send_announcement_btn")
            )
          }
        }

        item {
          SectionHeader(
            title = "Recent Sent Announcements (${gradeAnnouncements.size})",
            subtitle = "Grade-level dispatch history"
          )
        }

        items(gradeAnnouncements) { ann ->
          val tone = if (ann.priority == MessagePriority.URGENT.name) BadgeTone.ERROR else BadgeTone.NAVY
          PremiumCard(contentPadding = PaddingValues(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = ann.title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
              )
              Spacer(modifier = Modifier.width(8.dp))
              StatusBadgePill(
                text = "${ann.priority} • Grade ${ann.targetGrade}",
                tone = tone
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = ann.message,
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
          }
        }
      }

      // TAB 5: Homework & Class Circulars
      if (selectedTab == 5) {
        item {
          PremiumCard {
            SectionHeader(
              title = "Homework & Class Circulars",
              subtitle = "Assign tasks or post circulars for selected classes",
              icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Assignment
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PremiumPrimaryButton(
                text = "Assign Homework",
                onClick = { showHomeworkDialog = true },
                icon = Icons.Outlined.Add,
                modifier = Modifier
                  .weight(1f)
                  .testTag("create_homework_btn")
              )
              PremiumSecondaryButton(
                text = "Post Circular",
                onClick = { showCircularDialog = true },
                icon = Icons.Outlined.Campaign,
                modifier = Modifier
                  .weight(1f)
                  .testTag("create_circular_btn")
              )
            }
          }
        }

        item {
          SectionHeader(
            title = "Homework Tasks (${homework.size})",
            subtitle = "Active assignments across classes"
          )
        }

        if (homework.isEmpty()) {
          item {
            EmptyStateCard(
              icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Assignment,
              title = "No Homework Assigned Yet",
              description = "Tap Assign Homework above to post subject tasks for your classes."
            )
          }
        } else {
          items(homework) { hw ->
            PremiumCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier.testTag("homework_item_${hw.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = hw.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "Subject: ${hw.subject} • Due: ${hw.dueDate}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.secondaryBlue
                  )
                }
                IconButton(
                  onClick = { onDeleteHomework(hw.id) },
                  modifier = Modifier.testTag("delete_homework_${hw.id}")
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Delete Homework",
                    tint = colors.error,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = hw.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )

              if (hw.targetClasses.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  hw.targetClasses.forEach { cls ->
                    StatusBadgePill(text = "Class $cls", tone = BadgeTone.NAVY)
                  }
                }
              }

              if (hw.aiGeneratedAssistance.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                PremiumSubCard(
                  containerColor = colors.successContainer,
                  borderColor = colors.success.copy(alpha = 0.35f),
                  contentPadding = PaddingValues(10.dp)
                ) {
                  Row(verticalAlignment = Alignment.Top) {
                    Icon(
                      imageVector = Icons.Outlined.AutoAwesome,
                      contentDescription = null,
                      tint = colors.success,
                      modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "AI Hint: ${hw.aiGeneratedAssistance}",
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.success
                    )
                  }
                }
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(4.dp))
          SectionHeader(
            title = "Official Class Circulars (${notices.size})",
            subtitle = "Notices targeted to your classes"
          )
        }

        if (notices.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.Campaign,
              title = "No Class Circulars Yet",
              description = "Post targeted circulars to notify students and parents."
            )
          }
        } else {
          items(notices) { notice ->
            PremiumCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier.testTag("notice_item_${notice.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = notice.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary,
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgePill(text = notice.category, tone = BadgeTone.NAVY)
              }

              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = notice.content,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )

              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "By ${notice.authorName} • ${notice.date}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary
                )
                Text(
                  text = if (notice.targetClasses.isNotEmpty()) {
                    "Classes: ${notice.targetClasses.joinToString()}"
                  } else {
                    "All Classes"
                  },
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = colors.secondaryBlue
                )
              }
            }
          }
        }
      }

      // TAB 6: Teaching Load & Subject Configuration
      if (selectedTab == 6) {
        val allClassesList = listOf(
          "Pre-KG", "LKG", "UKG",
          "1-A", "1-B", "2-A", "2-B", "3-A", "3-B", "4-A", "4-B", "5-A", "5-B",
          "6-A", "6-B", "7-A", "7-B", "8-A", "8-B", "9-A", "9-B",
          "10-A", "10-B", "11-A", "11-B", "12-A", "12-B"
        )
        item {
          PremiumCard {
            SectionHeader(
              title = "Teaching Load & Subject Allocations",
              subtitle = "Configure Class Teacher and Subject Teacher assignments synced with Parent Directory",
              icon = Icons.Outlined.Tune
            )

            Spacer(modifier = Modifier.height(14.dp))

            PremiumSubCard(
              containerColor = colors.secondaryBlueContainer.copy(alpha = 0.5f),
              contentPadding = PaddingValues(14.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Class Teacher Role",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "Designated primary Class Teacher for a section",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                }
                Switch(
                  checked = isClassTeacherState,
                  onCheckedChange = { isClassTeacherState = it },
                  modifier = Modifier.testTag("class_teacher_switch")
                )
              }

              if (isClassTeacherState) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = "Select Class Teacher Section",
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  allClassesList.forEach { cls ->
                    val isSelected = classTeacherClassState == cls
                    PremiumChip(
                      label = "Class $cls",
                      selected = isSelected,
                      onClick = { classTeacherClassState = cls },
                      icon = Icons.Outlined.StarOutline,
                      modifier = Modifier.testTag("ct_class_chip_$cls")
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = "Classes Handled as Subject Teacher",
              style = MaterialTheme.typography.titleSmall,
              color = colors.textPrimary
            )
            Text(
              text = "Tap to toggle classes you teach",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              allClassesList.forEach { cls ->
                val isSelected = selectedSubjectClassesState.contains(cls)
                PremiumChip(
                  label = cls,
                  selected = isSelected,
                  onClick = {
                    selectedSubjectClassesState = if (isSelected) {
                      selectedSubjectClassesState - cls
                    } else {
                      selectedSubjectClassesState + cls
                    }
                  },
                  icon = if (isSelected) Icons.Outlined.Check else Icons.Outlined.Add,
                  modifier = Modifier.testTag("subject_class_chip_$cls")
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = "Subject Taught Per Selected Class",
              style = MaterialTheme.typography.titleSmall,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            val activeSubjectClasses = selectedSubjectClassesState.toList().sorted()
            if (activeSubjectClasses.isEmpty()) {
              Text(
                text = "Select at least one class above to specify subjects.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activeSubjectClasses.forEach { cls ->
                  val currentSubj = classSubjectsMapState[cls] ?: teacher.subjectSpecialization
                  OutlinedTextField(
                    value = currentSubj,
                    onValueChange = { newVal ->
                      classSubjectsMapState = classSubjectsMapState + (cls to newVal)
                    },
                    label = { Text("Subject for Class $cls") },
                    placeholder = { Text("e.g. Mathematics, Physics, Tamil") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = premiumOutlinedTextFieldColors(),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("subject_input_$cls")
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(18.dp))

            PremiumPrimaryButton(
              text = "Save Teaching Load & Sync Directory",
              onClick = {
                onUpdateTeacherAssignments(
                  isClassTeacherState,
                  if (isClassTeacherState) classTeacherClassState else "",
                  selectedSubjectClassesState.toList(),
                  classSubjectsMapState
                )
                Toast.makeText(context, "Teaching load and class assignments updated", Toast.LENGTH_SHORT).show()
              },
              icon = Icons.Outlined.Check,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("save_teaching_load_btn")
            )
          }
        }
      }

      // TAB 7: Class Timetable Management
      if (selectedTab == 7) {
        item {
          com.example.ui.components.TimetableScheduleView(
            entries = timetableEntries,
            availableClasses = (allTeacherClasses + listOf("10-A", "10-B", "8-A")).distinct(),
            initialClassSection = activeClass.ifBlank { allTeacherClasses.firstOrNull() ?: "10-A" },
            canEdit = true,
            currentTeacherId = teacher.id,
            currentTeacherName = teacher.name,
            onSaveEntry = onSaveTimetableEntry,
            onDeleteEntry = onDeleteTimetableEntry
          )
        }
      }

      // TAB 8: Parent-Teacher Direct Messaging
      if (selectedTab == 8) {
        item {
          val parentContacts = allUsers
            .filter { it.userRole == UserRole.PARENT && it.accountStatus == AccountStatus.APPROVED }
            .map { p ->
              val child = students.firstOrNull { p.linkedStudentIds.contains(it.id) || it.parentPhone == p.phone }
              com.example.ui.components.MessageContactOption(
                uid = p.id,
                name = p.name,
                role = "PARENT",
                subtitle = child?.let { "${it.name} (${it.classSection})" } ?: p.phone,
                studentName = child?.name.orEmpty(),
                classSection = child?.classSection.orEmpty()
              )
            }
          com.example.ui.components.DirectMessagingView(
            currentUser = teacher,
            threads = messageThreads,
            messagesByThread = messagesByThread,
            contacts = parentContacts,
            onStartThread = { contact, subject, msg ->
              onStartDirectMessageThread(contact.uid, contact.name, contact.role, subject, contact.studentName, contact.classSection, msg)
            },
            onSendMessage = onSendDirectMessage,
            onMarkThreadRead = onMarkThreadRead
          )
        }
      }
    }

    // Dialogs
    if (showMarksDialog) {
      val assignedSubjects = (classSubjectsMapState.values + teacher.classSubjectsMap.values + teacher.subjectSpecialization)
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinct()
      TeacherMarksDialog(
        students = classStudents,
        initialStudentId = marksPreSelectedStudentId,
        initialSubject = classSubjectsMapState[activeClass] ?: teacher.subjectSpecialization,
        teacherSubjects = assignedSubjects,
        onDismiss = {
          showMarksDialog = false
          marksPreSelectedStudentId = null
        },
        onSubmit = { studentId, examName, marks ->
          onAddMarks(studentId, examName, marks)
          showMarksDialog = false
          marksPreSelectedStudentId = null
        }
      )
    }

    if (showProgressReportDialog) {
      DigitalProgressReportDialog(
        students = classStudents,
        teacher = teacher,
        activeClass = activeClass,
        onDismiss = { showProgressReportDialog = false },
        onSubmit = { report ->
          onGenerateProgressReport(report)
          showProgressReportDialog = false
        }
      )
    }

    selectedBirthdayStudent?.let { student ->
      BirthdayGreetingCardDialog(
        student = student,
        onDismiss = { selectedBirthdayStudent = null }
      )
    }

    if (showHomeworkDialog) {
      TeacherAssignHomeworkDialog(
        initialClass = activeClass,
        onDismiss = { showHomeworkDialog = false },
        onSubmit = { title, subject, description, targetClasses, dueDate, priority, aiHint ->
          onAssignHomework(title, subject, description, targetClasses, dueDate, priority, aiHint)
          showHomeworkDialog = false
        },
        onAiDraft = { topic, details, onResult ->
          onDraftCircularWithAi(topic, "STUDENTS", details, onResult)
        }
      )
    }

    if (showCircularDialog) {
      TeacherPostCircularDialog(
        initialClass = activeClass,
        onDismiss = { showCircularDialog = false },
        onSubmit = { title, content, category, audience, targetClasses ->
          onPublishNotice(title, content, category, audience, targetClasses)
          showCircularDialog = false
        },
        onAiDraft = { topic, details, onResult ->
          onDraftCircularWithAi(topic, "PARENTS_AND_STUDENTS", details, onResult)
        }
      )
    }

    studentToContact?.let { student ->
      ContactParentDialog(
        student = student,
        teacher = teacher,
        onDismiss = { studentToContact = null },
        onSendApprovedSchoolNote = { noteTitle, noteMessage ->
          onPublishGradeAnnouncement(
            noteTitle,
            noteMessage,
            student.grade.ifBlank { activeClass.take(2).trimEnd('-') },
            student.section.ifBlank { "A" },
            MessagePriority.IMPORTANT
          )
          Toast.makeText(
            context,
            "Approved school communication sent to ${student.parentName.ifBlank { "Parent" }}",
            Toast.LENGTH_SHORT
          ).show()
          studentToContact = null
        }
      )
    }
  }
}

@Composable
private fun AttendanceStatChip(
  label: String,
  value: String,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = bg,
    modifier = modifier
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = fg
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = fg
      )
    }
  }
}

@Composable
private fun AttendanceToggleChip(
  code: String,
  selected: Boolean,
  activeColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (selected) activeColor else colors.subCardBackground,
    border = BorderStroke(1.dp, if (selected) activeColor else colors.border),
    modifier = modifier
      .defaultMinSize(minWidth = 42.dp, minHeight = 40.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(onClick = onClick)
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
      Text(
        text = code,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = if (selected) Color.White else colors.textSecondary
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalProgressReportDialog(
  students: List<Student>,
  teacher: UserProfile,
  activeClass: String,
  onDismiss: () -> Unit,
  onSubmit: (DigitalProgressReport) -> Unit
) {
  val colors = MaterialTheme.appColors
  var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
  var examName by remember { mutableStateOf("") }
  var termName by remember { mutableStateOf("") }

  var markTamil by remember { mutableStateOf("") }
  var markEnglish by remember { mutableStateOf("") }
  var markMaths by remember { mutableStateOf("") }
  var markScience by remember { mutableStateOf("") }
  var markSocial by remember { mutableStateOf("") }
  val prefilledSpecialSubject = remember(activeClass, teacher.classSubjectsMap, teacher.subjectSpecialization) {
    teacher.classSubjectsMap[activeClass]?.takeIf { it.isNotBlank() } ?: teacher.subjectSpecialization
  }
  var customSubjectName by remember(prefilledSpecialSubject) { mutableStateOf(prefilledSpecialSubject) }
  var markCustomSubject by remember { mutableStateOf("") }

  var qualitativeFeedback by remember { mutableStateOf("") }
  var academicStrengths by remember { mutableStateOf("") }
  var areasForImprovement by remember { mutableStateOf("") }
  val conductRemarks by remember { mutableStateOf("") }

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("generate_progress_report_dialog")
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        DialogHeader(
          title = "Generate Progress Report",
          subtitle = "Store qualitative feedback and subject marks for parent review",
          icon = Icons.Outlined.PostAdd,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text("Select Student", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        if (students.isEmpty()) {
          Text(
            text = "No students enrolled in this class yet.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.error
          )
        } else {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            students.forEach { s ->
              PremiumChip(
                label = "${s.rollNo}. ${s.name}",
                selected = selectedStudent?.id == s.id,
                onClick = { selectedStudent = s },
                modifier = Modifier.testTag("pick_student_${s.id}")
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = examName,
            onValueChange = { examName = it },
            label = { Text("Exam Name *") },
            placeholder = { Text("Quarterly Exam") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.weight(1f)
          )
          OutlinedTextField(
            value = termName,
            onValueChange = { termName = it },
            label = { Text("Term") },
            placeholder = { Text("Term 1") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.weight(1f)
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text("Subject Marks (out of 100)", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(
            value = markTamil,
            onValueChange = { markTamil = it.filter { ch -> ch.isDigit() } },
            label = { Text("Tamil") },
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.weight(1f),
            singleLine = true
          )
          OutlinedTextField(
            value = markEnglish,
            onValueChange = { markEnglish = it.filter { ch -> ch.isDigit() } },
            label = { Text("English") },
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.weight(1f),
            singleLine = true
          )
          OutlinedTextField(
            value = markMaths,
            onValueChange = { markMaths = it.filter { ch -> ch.isDigit() } },
            label = { Text("Maths") },
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.weight(1f),
            singleLine = true
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(
            value = markScience,
            onValueChange = { markScience = it.filter { ch -> ch.isDigit() } },
            label = { Text("Science") },
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.weight(1f),
            singleLine = true
          )
          OutlinedTextField(
            value = markSocial,
            onValueChange = { markSocial = it.filter { ch -> ch.isDigit() } },
            label = { Text("Social") },
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.weight(1f),
            singleLine = true
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(
            value = customSubjectName,
            onValueChange = { customSubjectName = it },
            label = { Text("Extra / Assigned Subject") },
            placeholder = { Text("e.g. Physics, CS") },
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier
              .weight(1.4f)
              .testTag("report_custom_subject_input"),
            singleLine = true
          )
          OutlinedTextField(
            value = markCustomSubject,
            onValueChange = { markCustomSubject = it.filter { ch -> ch.isDigit() } },
            label = { Text("Score") },
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier
              .weight(1f)
              .testTag("report_custom_score_input"),
            singleLine = true
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = qualitativeFeedback,
          onValueChange = { qualitativeFeedback = it },
          label = { Text("Qualitative Teacher Feedback") },
          placeholder = { Text("Enter student's classroom participation and progress remarks...") },
          maxLines = 3,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("report_qualitative_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = academicStrengths,
          onValueChange = { academicStrengths = it },
          label = { Text("Academic Strengths") },
          placeholder = { Text("e.g. Problem solving, Science practicals") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("report_strengths_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = areasForImprovement,
          onValueChange = { areasForImprovement = it },
          label = { Text("Areas for Improvement") },
          placeholder = { Text("e.g. Time management in descriptive answers") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("report_improvements_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        val canPublish = selectedStudent != null && examName.isNotBlank() &&
          listOf(markTamil, markEnglish, markMaths, markScience, markSocial, markCustomSubject).any { it.toIntOrNull() != null }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PremiumSecondaryButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
          )
          PremiumPrimaryButton(
            text = "Publish",
            onClick = {
              val s = selectedStudent ?: return@PremiumPrimaryButton
              val subjectScores = linkedMapOf<String, Int>()
              markTamil.toIntOrNull()?.let { subjectScores["Tamil"] = it.coerceIn(0, 100) }
              markEnglish.toIntOrNull()?.let { subjectScores["English"] = it.coerceIn(0, 100) }
              markMaths.toIntOrNull()?.let { subjectScores["Mathematics"] = it.coerceIn(0, 100) }
              markScience.toIntOrNull()?.let { subjectScores["Science"] = it.coerceIn(0, 100) }
              markSocial.toIntOrNull()?.let { subjectScores["Social Studies"] = it.coerceIn(0, 100) }
              markCustomSubject.toIntOrNull()?.let { score ->
                val subjLabel = customSubjectName.trim().ifBlank { "Specialized Subject" }
                subjectScores[subjLabel] = score.coerceIn(0, 100)
              }
              if (subjectScores.isEmpty()) return@PremiumPrimaryButton

              val tMarks = subjectScores.values.sum()
              val maxM = subjectScores.size * 100
              val pct = (tMarks.toFloat() / maxM.toFloat()) * 100f
              val gradeL = when {
                pct >= 90f -> "A+"
                pct >= 80f -> "A"
                pct >= 70f -> "B+"
                pct >= 60f -> "B"
                pct >= 50f -> "C"
                else -> "D"
              }

              val newReport = DigitalProgressReport(
                id = "report-${s.id}-${System.currentTimeMillis()}",
                studentId = s.id,
                studentName = s.name,
                grade = s.grade.ifBlank { activeClass.substringBefore("-").trim() },
                section = s.section.ifBlank { activeClass.substringAfter("-", "A").trim() },
                examName = examName.trim(),
                term = termName.trim().ifBlank { examName.trim() },
                subjectMarks = subjectScores,
                totalMarks = tMarks,
                maxMarks = maxM,
                percentage = pct,
                gradeLetter = gradeL,
                qualitativeFeedback = qualitativeFeedback.trim(),
                academicStrengths = academicStrengths.trim(),
                areasForImprovement = areasForImprovement.trim(),
                teacherConductRemarks = conductRemarks.trim(),
                teacherName = teacher.name,
                teacherId = teacher.id,
                principalSignature = true,
                reportDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
                isPublished = true
              )
              onSubmit(newReport)
            },
            enabled = canPublish,
            modifier = Modifier
              .weight(1f)
              .testTag("publish_progress_report_btn")
          )
        }
      }
    }
  }
}

@Composable
fun TeacherMarksDialog(
  students: List<Student>,
  initialStudentId: String? = null,
  initialSubject: String = "",
  teacherSubjects: List<String> = emptyList(),
  onDismiss: () -> Unit,
  onSubmit: (studentId: String, examName: String, marks: Map<String, Int>) -> Unit
) {
  val colors = MaterialTheme.appColors
  var selectedStudentId by remember {
    mutableStateOf(initialStudentId?.takeIf { id -> students.any { it.id == id } } ?: students.firstOrNull()?.id ?: "")
  }
  var examName by remember { mutableStateOf("") }
  var subjectInput by remember { mutableStateOf(initialSubject) }
  var marksInput by remember { mutableStateOf("") }

  val commonExams = listOf("Unit Test 1", "Quarterly Exam", "Mid-Term Assessment", "Half-Yearly Exam", "Revision Test 1", "Annual Exam")
  val commonSubjects = remember(teacherSubjects, initialSubject) {
    (teacherSubjects + listOf(initialSubject, "Mathematics", "Science", "English", "Tamil", "Social Science", "Physics", "Chemistry", "Biology", "Computer Science"))
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()
  }

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("enter_marks_dialog")
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        DialogHeader(
          title = "Record Student Exam Marks",
          subtitle = "Enter subject score to plot on parent & student trend charts",
          icon = Icons.Outlined.School,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )
        Spacer(modifier = Modifier.height(14.dp))

        Text("Select Student", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          students.forEach { s ->
            PremiumChip(
              label = "${s.rollNo}. ${s.name}",
              selected = selectedStudentId == s.id,
              onClick = { selectedStudentId = s.id },
              modifier = Modifier.testTag("mark_student_chip_${s.id}")
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text("Exam Name", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          commonExams.forEach { ex ->
            PremiumChip(
              label = ex,
              selected = examName == ex,
              onClick = { examName = ex }
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = examName,
          onValueChange = { examName = it },
          label = { Text("Exam / Assessment Title") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("exam_name_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text("Subject", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          commonSubjects.forEach { subj ->
            PremiumChip(
              label = subj,
              selected = subjectInput == subj,
              onClick = { subjectInput = subj }
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = subjectInput,
          onValueChange = { subjectInput = it },
          label = { Text("Subject (e.g. Mathematics, Science)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_mark_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = marksInput,
          onValueChange = { marksInput = it },
          label = { Text("Mark Scored (out of 100)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("marks_score_input")
        )

        Spacer(modifier = Modifier.height(18.dp))

        val parsedScore = marksInput.toIntOrNull()
        val canSaveMarks = selectedStudentId.isNotBlank() &&
          examName.isNotBlank() &&
          subjectInput.isNotBlank() &&
          parsedScore != null && parsedScore in 0..100
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PremiumSecondaryButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
          )
          PremiumPrimaryButton(
            text = "Save Mark",
            onClick = {
              val score = parsedScore ?: return@PremiumPrimaryButton
              onSubmit(selectedStudentId, examName.trim(), mapOf(subjectInput.trim() to score))
            },
            enabled = canSaveMarks,
            modifier = Modifier
              .weight(1f)
              .testTag("save_marks_btn")
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherAssignHomeworkDialog(
  initialClass: String,
  onDismiss: () -> Unit,
  onSubmit: (title: String, subject: String, description: String, targetClasses: List<String>, dueDate: String, priority: String, aiHint: String) -> Unit,
  onAiDraft: (topic: String, details: String, onResult: (String) -> Unit) -> Unit
) {
  val colors = MaterialTheme.appColors
  var title by remember { mutableStateOf("") }
  var subject by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var dueDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
  val selectedPriority by remember { mutableStateOf("NORMAL") }
  var aiHintText by remember { mutableStateOf("") }
  var isAiGenerating by remember { mutableStateOf(false) }

  val allSchoolClasses = remember {
    listOf("All", "Pre-KG", "LKG", "LKG-A", "LKG-B", "UKG", "UKG-A", "UKG-B", "1-A", "1-B", "2-A", "2-B", "3-A", "3-B", "4-A", "4-B", "5-A", "5-B", "6-A", "6-B", "7-A", "7-B", "8-A", "8-B", "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B")
  }
  var selectedClasses by remember { mutableStateOf(if (initialClass.isNotBlank()) setOf(initialClass) else emptySet()) }

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)
        .testTag("assign_homework_dialog")
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        DialogHeader(
          title = "Assign Class Homework",
          subtitle = "Assign tasks for one or multiple selected classes",
          icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Assignment,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = subject,
          onValueChange = { subject = it },
          label = { Text("Subject (e.g. Mathematics, Science)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("homework_subject_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Homework Title / Chapter *") },
          placeholder = { Text("e.g. Exercise 4.2 Quadratic Equations") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("homework_title_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Instructions / Questions *") },
          placeholder = { Text("Complete questions 1 to 10 in class notebook...") },
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("homework_desc_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = dueDate,
          onValueChange = { dueDate = it },
          label = { Text("Submission Due Date (YYYY-MM-DD)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("homework_due_date_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "Target Classes (Select specific or All)",
          style = MaterialTheme.typography.labelMedium,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          allSchoolClasses.forEach { cls ->
            val isSelected = selectedClasses.contains(cls)
            PremiumChip(
              label = cls,
              selected = isSelected,
              onClick = {
                selectedClasses = if (cls == "All") {
                  if (isSelected) emptySet() else setOf("All")
                } else {
                  val withoutAll = selectedClasses - "All"
                  if (isSelected) withoutAll - cls else withoutAll + cls
                }
              },
              modifier = Modifier.testTag("homework_class_chip_$cls")
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        PremiumSecondaryButton(
          text = if (isAiGenerating) "Drafting Study Guide..." else "Generate AI Practice Hints",
          onClick = {
            if (title.isNotBlank() || subject.isNotBlank()) {
              isAiGenerating = true
              onAiDraft(
                subject,
                "Provide a brief hint, 2 practice questions and study advice for students working on: $title ($description)"
              ) { generated ->
                aiHintText = generated
                isAiGenerating = false
              }
            }
          },
          icon = Icons.Outlined.AutoAwesome,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_assist_homework_btn")
        )

        if (aiHintText.isNotBlank()) {
          Spacer(modifier = Modifier.height(8.dp))
          PremiumSubCard(
            containerColor = colors.successContainer,
            borderColor = colors.success.copy(alpha = 0.35f),
            contentPadding = PaddingValues(10.dp)
          ) {
            Text(
              text = "AI Study Hint",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = colors.success
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = aiHintText,
              style = MaterialTheme.typography.bodySmall,
              color = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PremiumSecondaryButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
          )
          PremiumPrimaryButton(
            text = "Publish Homework",
            onClick = {
              if (title.isNotBlank() && subject.isNotBlank() && selectedClasses.isNotEmpty()) {
                onSubmit(title.trim(), subject.trim(), description.trim(), selectedClasses.toList(), dueDate.trim(), selectedPriority, aiHintText)
              }
            },
            enabled = title.isNotBlank() && subject.isNotBlank() && selectedClasses.isNotEmpty(),
            modifier = Modifier
              .weight(1f)
              .testTag("submit_homework_btn")
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherPostCircularDialog(
  initialClass: String,
  onDismiss: () -> Unit,
  onSubmit: (title: String, content: String, category: NoticeCategory, audience: String, targetClasses: List<String>) -> Unit,
  onAiDraft: (topic: String, details: String, onResult: (String) -> Unit) -> Unit
) {
  val colors = MaterialTheme.appColors
  var title by remember { mutableStateOf("") }
  var content by remember { mutableStateOf("") }
  val selectedCategory by remember { mutableStateOf(NoticeCategory.CIRCULAR) }
  val selectedAudience by remember { mutableStateOf("ALL") }
  var isAiDrafting by remember { mutableStateOf(false) }

  val allSchoolClasses = remember {
    listOf("All", "Pre-KG", "LKG", "UKG", "1-A", "1-B", "2-A", "2-B", "3-A", "3-B", "4-A", "4-B", "5-A", "5-B", "6-A", "6-B", "7-A", "7-B", "8-A", "8-B", "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B")
  }
  var selectedClasses by remember { mutableStateOf(if (initialClass.isNotBlank()) setOf(initialClass) else setOf("All")) }

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)
        .testTag("post_circular_dialog")
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        DialogHeader(
          title = "Post Class Circular",
          subtitle = "Publish targeted circulars for specific classes or entire school",
          icon = Icons.Outlined.Campaign,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Circular Title *") },
          placeholder = { Text("e.g. Science Fair Project Submission") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("circular_title_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = content,
          onValueChange = { content = it },
          label = { Text("Notice Content *") },
          placeholder = { Text("Enter official circular details for students and parents...") },
          maxLines = 5,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("circular_content_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "Target Classes",
          style = MaterialTheme.typography.labelMedium,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          allSchoolClasses.forEach { cls ->
            val isSelected = selectedClasses.contains(cls)
            PremiumChip(
              label = cls,
              selected = isSelected,
              onClick = {
                selectedClasses = if (cls == "All") {
                  if (isSelected) emptySet() else setOf("All")
                } else {
                  val withoutAll = selectedClasses - "All"
                  if (isSelected) withoutAll - cls else withoutAll + cls
                }
              },
              modifier = Modifier.testTag("circular_class_chip_$cls")
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        PremiumSecondaryButton(
          text = if (isAiDrafting) "Drafting with AI..." else "Draft Circular with AI",
          onClick = {
            if (title.isNotBlank()) {
              isAiDrafting = true
              onAiDraft(title, content) { drafted ->
                content = drafted
                isAiDrafting = false
              }
            }
          },
          icon = Icons.Outlined.AutoAwesome,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_draft_circular_btn")
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PremiumSecondaryButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
          )
          PremiumPrimaryButton(
            text = "Publish Circular",
            onClick = {
              if (title.isNotBlank() && content.isNotBlank() && selectedClasses.isNotEmpty()) {
                onSubmit(title.trim(), content.trim(), selectedCategory, selectedAudience, selectedClasses.toList())
              }
            },
            enabled = title.isNotBlank() && content.isNotBlank() && selectedClasses.isNotEmpty(),
            modifier = Modifier
              .weight(1f)
              .testTag("submit_circular_btn")
          )
        }
      }
    }
  }
}

@Composable
fun ContactParentDialog(
  student: Student,
  teacher: UserProfile,
  onDismiss: () -> Unit,
  onSendApprovedSchoolNote: (title: String, message: String) -> Unit
) {
  val context = LocalContext.current
  val colors = MaterialTheme.appColors
  var noteTitle by remember { mutableStateOf("Teacher Communication: ${student.name}") }
  var noteMessage by remember {
    mutableStateOf("Dear ${student.parentName.ifBlank { "Parent" }}, this is ${teacher.name} (${teacher.classTeacherFor.ifBlank { teacher.subjectSpecialization }}) regarding ${student.name} (Class ${student.classSection}). ")
  }

  val approvedTemplates = listOf(
    "Attendance Follow-up" to "Dear Parent, ${student.name}'s monthly attendance is ${student.attendanceRate}%. Please ensure regular school attendance.",
    "Academic Praise" to "Dear Parent, ${student.name} demonstrated commendable performance and focus in class today. Keep encouraging!",
    "Parent-Teacher Meet" to "Dear Parent, kindly meet me at the school staff room regarding ${student.name}'s upcoming exam preparation."
  )

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("contact_parent_dialog")
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        DialogHeader(
          title = "Approved Parent Communication",
          subtitle = "Student: ${student.name} (Class ${student.classSection})",
          icon = Icons.Outlined.Phone,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(12.dp))

        PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
          Text(
            text = "Parent / Guardian: ${student.parentName.ifBlank { "Registered Guardian" }}",
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary
          )
          Text(
            text = "Phone: ${student.parentPhone.ifBlank { "On School Record" }}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.secondaryBlue
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PremiumPrimaryButton(
              text = "Call Parent",
              onClick = {
                if (student.parentPhone.isNotBlank()) {
                  try {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${student.parentPhone}"))
                    context.startActivity(intent)
                  } catch (_: Exception) {}
                } else {
                  Toast.makeText(context, "Parent phone number not listed", Toast.LENGTH_SHORT).show()
                }
              },
              icon = Icons.Outlined.Phone,
              containerColor = colors.success,
              modifier = Modifier
                .weight(1f)
                .testTag("call_parent_action_btn")
            )
            PremiumSecondaryButton(
              text = "SMS",
              onClick = {
                if (student.parentPhone.isNotBlank()) {
                  try {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${student.parentPhone}")).apply {
                      putExtra("sms_body", noteMessage)
                    }
                    context.startActivity(intent)
                  } catch (_: Exception) {}
                } else {
                  Toast.makeText(context, "Parent phone number not listed", Toast.LENGTH_SHORT).show()
                }
              },
              icon = Icons.Outlined.Sms,
              modifier = Modifier
                .weight(1f)
                .testTag("sms_parent_action_btn")
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Quick Approved Templates",
          style = MaterialTheme.typography.labelMedium,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          approvedTemplates.forEach { (label, body) ->
            PremiumChip(
              label = label,
              selected = noteTitle.startsWith(label),
              onClick = {
                noteTitle = "$label: ${student.name}"
                noteMessage = body
              }
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = noteTitle,
          onValueChange = { noteTitle = it },
          label = { Text("Subject / Communication Header") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = noteMessage,
          onValueChange = { noteMessage = it },
          label = { Text("Approved Official Message") },
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("approved_parent_msg_input")
        )

        Spacer(modifier = Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PremiumSecondaryButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
          )
          PremiumPrimaryButton(
            text = "Send Note",
            onClick = {
              onSendApprovedSchoolNote(noteTitle, "[To ${student.parentName.ifBlank { "Parent" }}] $noteMessage")
            },
            enabled = noteTitle.isNotBlank() && noteMessage.isNotBlank(),
            icon = Icons.Outlined.Campaign,
            modifier = Modifier
              .weight(1f)
              .testTag("send_approved_parent_note_btn")
          )
        }
      }
    }
  }
}
