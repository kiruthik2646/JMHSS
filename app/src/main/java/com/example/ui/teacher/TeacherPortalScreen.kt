package com.example.ui.teacher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.DigitalProgressReport
import com.example.data.model.GradeAnnouncement
import com.example.data.model.LeaveApplication
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.LeaveStatus
import com.example.data.model.MessagePriority
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.ui.components.AttendanceBadge
import com.example.ui.components.BirthdayGreetingCardDialog
import com.example.ui.components.CelebratoryBirthdayBanner
import com.example.ui.components.LeaveStatusBadge
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusPendingAmber
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen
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
  onMarkAttendance: (studentId: String, status: AttendanceStatus, reason: String) -> Unit,
  onAddMarks: (studentId: String, examName: String, marks: Map<String, Int>) -> Unit,
  onTeacherReviewLeave: (leaveId: String, approved: Boolean, remarks: String) -> Unit,
  onGenerateProgressReport: (DigitalProgressReport) -> Unit = {},
  onPublishGradeAnnouncement: (title: String, message: String, targetGrade: String, targetSection: String, priority: MessagePriority) -> Unit = { _, _, _, _, _ -> },
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) }
  var showMarksDialog by remember { mutableStateOf(false) }
  var showProgressReportDialog by remember { mutableStateOf(false) }
  var selectedBirthdayStudent by remember { mutableStateOf<Student?>(null) }

  // Multi-Class Teaching Load Support
  val allTeacherClasses = remember(teacher) { teacher.allTeachingClasses }
  var activeClass by remember {
    mutableStateOf(teacher.classTeacherFor.ifBlank { allTeacherClasses.firstOrNull() ?: "10-A" })
  }

  val isClassTeacherForActive = teacher.classTeacherFor.isNotBlank() && teacher.classTeacherFor.equals(activeClass, ignoreCase = true)

  val classStudents = students.filter {
    val studentClass = "${it.grade}-${it.section}".trim()
    studentClass.equals(activeClass, ignoreCase = true) || (it.grade.isNotBlank() && activeClass.startsWith(it.grade))
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // 1. Teacher Header Banner
    Surface(
      color = SchoolMaroonPrimary.copy(alpha = 0.08f),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = teacher.name,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text(
              text = buildString {
                if (teacher.classTeacherFor.isNotBlank()) append("Class Teacher: ${teacher.classTeacherFor} • ")
                append(if (teacher.subjectSpecialization.isNotBlank()) teacher.subjectSpecialization else "Mathematics")
              },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Surface(shape = RoundedCornerShape(10.dp), color = GoldContainer) {
            Text(
              text = "Faculty ID: ${teacher.id.take(8)}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonDark,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Multi-Class Switcher Chips
        Text(
          text = "Teaching Load (${allTeacherClasses.size} Classes Handled):",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          allTeacherClasses.forEach { cls ->
            val isSelected = activeClass == cls
            val isCT = teacher.classTeacherFor.equals(cls, ignoreCase = true)
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.surface,
              border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFCBD5E1)),
              modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .clickable { activeClass = cls }
                .testTag("class_selector_chip_$cls")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = if (isCT) "🌟 Class $cls (Class Teacher)" else "📚 Class $cls",
                  fontSize = 11.sp,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        }
      }
    }

    // 2. Feature Tabs
    ScrollableTabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = SchoolMaroonPrimary,
      edgePadding = 0.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp)
        .clip(RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("Attendance", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.FactCheck, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_teacher_att")
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("Marks Entry", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.School, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_teacher_marks")
      )
      val pendingLeaveCount = leaves.count { it.leaveStatus == LeaveStatus.PENDING_TEACHER }
      Tab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        text = { Text(if (pendingLeaveCount > 0) "Leaves ($pendingLeaveCount)" else "Leaves", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.Assignment, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_teacher_leaves")
      )
      Tab(
        selected = selectedTab == 3,
        onClick = { selectedTab = 3 },
        text = { Text("Progress Reports", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.PostAdd, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_teacher_reports")
      )
      Tab(
        selected = selectedTab == 4,
        onClick = { selectedTab = 4 },
        text = { Text("Announcements", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.Campaign, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_teacher_broadcast")
      )
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      // TAB 0: Daily Attendance Register for Active Class
      if (selectedTab == 0) {
        item {
          val todayMonthDay = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
          val classBirthdays = classStudents.filter { it.isBirthdayToday(todayMonthDay) }
          if (classBirthdays.isNotEmpty()) {
            classBirthdays.forEach { bStudent ->
              CelebratoryBirthdayBanner(
                student = bStudent,
                onResendPush = {
                  com.example.service.BirthdayNotificationHelper.sendBirthdayPushNotification(
                    context = context,
                    student = bStudent,
                    parentName = bStudent.parentName.ifEmpty { "Respected Parent" },
                    forceResend = true
                  )
                  Toast.makeText(context, "Birthday push alert dispatched to ${bStudent.name}'s parent! 🎉", Toast.LENGTH_SHORT).show()
                },
                onViewCard = {
                  selectedBirthdayStudent = bStudent
                }
              )
              Spacer(modifier = Modifier.height(10.dp))
            }
          }

          val todayStr = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date())
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(text = "Class Attendance Register", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
                  Text(text = "$todayStr • Class $activeClass", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (isClassTeacherForActive) {
                  Surface(shape = RoundedCornerShape(8.dp), color = GoldContainer) {
                    Text("Class Teacher Authorized", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonDark, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              val presentCount = classStudents.count { it.isPresentToday }
              val totalCount = classStudents.size
              val percentage = if (totalCount > 0) (presentCount * 100) / totalCount else 0

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                Surface(shape = RoundedCornerShape(8.dp), color = StatusPresentBg, modifier = Modifier.padding(4.dp)) {
                  Text(text = "Present: $presentCount / $totalCount", color = StatusPresentGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                Surface(shape = RoundedCornerShape(8.dp), color = StatusAbsentBg, modifier = Modifier.padding(4.dp)) {
                  Text(text = "Absent: ${totalCount - presentCount}", color = StatusAbsentRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
                Surface(shape = RoundedCornerShape(8.dp), color = GoldContainer, modifier = Modifier.padding(4.dp)) {
                  Text(text = "$percentage% Rate", color = SchoolMaroonDark, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        items(classStudents) { student ->
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("teacher_att_row_${student.id}")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (student.isPresentToday) StatusPresentBg else StatusAbsentBg),
                  contentAlignment = Alignment.Center
                ) {
                  Text(text = "${student.rollNo}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if (student.isPresentToday) StatusPresentGreen else StatusAbsentRed)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(text = student.name, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                  Text(text = "Adm: ${student.admissionNo} • Class ${student.classSection}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }

              // Attendance Action Buttons
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (student.isPresentToday) StatusPresentGreen else Color(0xFFF1F5F9),
                  modifier = Modifier.clip(RoundedCornerShape(8.dp)).testTag("mark_present_${student.id}")
                ) {
                  TextButton(
                    onClick = { onMarkAttendance(student.id, AttendanceStatus.PRESENT, "") },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                  ) {
                    Text(text = "P", fontWeight = FontWeight.Bold, color = if (student.isPresentToday) Color.White else Color(0xFF64748B))
                  }
                }

                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (!student.isPresentToday) StatusAbsentRed else Color(0xFFF1F5F9),
                  modifier = Modifier.clip(RoundedCornerShape(8.dp)).testTag("mark_absent_${student.id}")
                ) {
                  TextButton(
                    onClick = { onMarkAttendance(student.id, AttendanceStatus.ABSENT, "Absent") },
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                  ) {
                    Text(text = "A", fontWeight = FontWeight.Bold, color = if (!student.isPresentToday) Color.White else Color(0xFF64748B))
                  }
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 1: Assessment Marks Entry
      if (selectedTab == 1) {
        item {
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(text = "Class $activeClass Marks Entry", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
              Text(text = "Record Unit & Term assessments with automatic grading:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(modifier = Modifier.height(12.dp))
              Button(
                onClick = { showMarksDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().testTag("open_marks_dialog_btn")
              ) {
                Icon(Icons.Default.School, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Enter Marks for Student in $activeClass", fontWeight = FontWeight.Bold)
              }
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = "Students in $activeClass (${classStudents.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
        }

        items(classStudents) { student ->
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
              Column {
                Text(text = "${student.rollNo}. ${student.name}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                Text(text = "Adm No: ${student.admissionNo} • Attendance: ${student.attendanceRate}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Surface(shape = RoundedCornerShape(8.dp), color = GoldContainer) {
                Text("Ready for Term Marks", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 2: Leave Review
      if (selectedTab == 2) {
        val classLeaves = leaves.filter { it.grade.isNotBlank() && activeClass.startsWith(it.grade) }
        item {
          Text(text = "Student Leave Requests for Class $activeClass", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary, modifier = Modifier.padding(vertical = 8.dp))
        }

        if (classLeaves.isEmpty()) {
          item {
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
              Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No leave applications pending review for $activeClass.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        } else {
          items(classLeaves) { leave ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("teacher_leave_item_${leave.id}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column {
                    Text(text = leave.studentName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(text = "Duration: ${leave.startDate} to ${leave.endDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  LeaveStatusBadge(status = leave.leaveStatus)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Reason: ${leave.reason}", style = MaterialTheme.typography.bodySmall)

                if (leave.leaveStatus == LeaveStatus.PENDING_TEACHER) {
                  Spacer(modifier = Modifier.height(10.dp))
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(
                      onClick = { onTeacherReviewLeave(leave.id, false, "Declined: Insufficient notice") },
                      colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusAbsentRed),
                      shape = RoundedCornerShape(8.dp),
                      modifier = Modifier.testTag("decline_leave_${leave.id}")
                    ) {
                      Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Decline")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                      onClick = { onTeacherReviewLeave(leave.id, true, "Recommended by Class Teacher (${teacher.name})") },
                      colors = ButtonDefaults.buttonColors(containerColor = StatusPresentGreen),
                      shape = RoundedCornerShape(8.dp),
                      modifier = Modifier.testTag("approve_leave_${leave.id}")
                    ) {
                      Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Recommend")
                    }
                  }
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 3: Digital Progress Reports with Qualitative Feedback
      if (selectedTab == 3) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PostAdd, null, tint = SchoolMaroonPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Digital Progress Reports", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
              }
              Text(
                text = "Compose qualitative teacher remarks, strengths, and areas for improvement alongside subject marks stored in Firestore.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(12.dp))
              Button(
                onClick = { showProgressReportDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().testTag("open_progress_report_dialog_btn")
              ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate Progress Report for Student", fontWeight = FontWeight.Bold)
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          Text(text = "Published Progress Reports (${progressReports.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
          Spacer(modifier = Modifier.height(6.dp))
        }

        if (progressReports.isEmpty()) {
          item {
            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
              Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No progress reports generated yet. Tap button above to create one!")
              }
            }
          }
        } else {
          items(progressReports) { report ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("teacher_report_${report.id}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column {
                    Text(text = report.studentName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(text = "Class ${report.grade}-${report.section} • ${report.term}", style = MaterialTheme.typography.labelSmall, color = SchoolMaroonPrimary)
                  }
                  Surface(shape = RoundedCornerShape(8.dp), color = GoldContainer) {
                    Text(text = "Grade ${report.gradeLetter} (${report.percentage}%)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonDark, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Feedback: ${report.qualitativeFeedback}", style = MaterialTheme.typography.bodySmall, maxLines = 2)
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 4: Grade Level Announcements & Secure Messaging
      if (selectedTab == 4) {
        item {
          var announcementTitle by remember { mutableStateOf("") }
          var announcementMsg by remember { mutableStateOf("") }
          var targetGrade by remember { mutableStateOf(activeClass.take(2).trimEnd('-')) }
          var selectedPriority by remember { mutableStateOf(MessagePriority.NORMAL) }

          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("announcement_composer_card")
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Campaign, null, tint = SchoolMaroonPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Broadcast Grade Notice / Announcement", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
              }
              Text(
                text = "Send secure internal announcements or urgent notices directly to parents of specific grades.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(12.dp))

              OutlinedTextField(
                value = announcementTitle,
                onValueChange = { announcementTitle = it },
                label = { Text("Notice Title / Subject") },
                placeholder = { Text("e.g. Maths Revision Test or Science Lab Materials") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("announcement_title_input")
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = announcementMsg,
                onValueChange = { announcementMsg = it },
                label = { Text("Announcement Content / Instructions") },
                placeholder = { Text("Enter all urgent instructions for parents and students...") },
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("announcement_msg_input")
              )

              Spacer(modifier = Modifier.height(12.dp))

              Text(text = "Target Grade & Urgency Priority:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
              Spacer(modifier = Modifier.height(6.dp))

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Priority selector chips
                MessagePriority.values().forEach { prio ->
                  val isPrioSel = selectedPriority == prio
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPrioSel) (if (prio == MessagePriority.URGENT) StatusAbsentRed else SchoolMaroonPrimary) else Color(0xFFF1F5F9),
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { selectedPriority = prio }.testTag("prio_chip_${prio.name.lowercase()}")
                  ) {
                    Text(
                      text = prio.name,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isPrioSel) Color.White else Color(0xFF475569),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Button(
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
                colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().testTag("send_announcement_btn")
              ) {
                Icon(Icons.Default.Campaign, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Broadcast to Grade $targetGrade", fontWeight = FontWeight.Bold)
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(text = "Recent Sent Announcements (${gradeAnnouncements.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
        }

        items(gradeAnnouncements) { ann ->
          Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = if (ann.priority == MessagePriority.URGENT.name) StatusAbsentBg else GoldContainer
                ) {
                  Text(
                    text = "${ann.priority} • Grade ${ann.targetGrade}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (ann.priority == MessagePriority.URGENT.name) StatusAbsentRed else SchoolMaroonDark,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = ann.message, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }
    }

    // Enter Marks Dialog
    if (showMarksDialog) {
      TeacherMarksDialog(
        students = classStudents,
        onDismiss = { showMarksDialog = false },
        onSubmit = { studentId, examName, marks ->
          onAddMarks(studentId, examName, marks)
          showMarksDialog = false
        }
      )
    }

    // Digital Progress Report Dialog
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
  var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
  var examName by remember { mutableStateOf("Term 1 Comprehensive Assessment") }
  var termName by remember { mutableStateOf("Term 1 (2026-2027)") }

  var markTamil by remember { mutableStateOf("92") }
  var markEnglish by remember { mutableStateOf("88") }
  var markMaths by remember { mutableStateOf("96") }
  var markScience by remember { mutableStateOf("94") }
  var markSocial by remember { mutableStateOf("91") }

  var qualitativeFeedback by remember {
    mutableStateOf("Displays remarkable analytical aptitude and intellectual curiosity. Consistently attentive and proactive during problem-solving sessions.")
  }
  var academicStrengths by remember {
    mutableStateOf("Exceptional speed in Algebra and strong conceptual clarity in Science practical experiments.")
  }
  var areasForImprovement by remember {
    mutableStateOf("Needs to allocate balanced time on descriptive English essays and practice neat diagram presentation.")
  }
  var conductRemarks by remember {
    mutableStateOf("Exemplary discipline, courteous to faculty and classmates.")
  }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("generate_progress_report_dialog")
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        Text("Generate Digital Progress Report", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
        Text("Store qualitative feedback and marks in Firestore for parent review", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(14.dp))

        // Student selector chips
        Text("Select Student:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          students.forEach { s ->
            val isSel = selectedStudent?.id == s.id
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (isSel) SchoolMaroonPrimary else MaterialTheme.colorScheme.surface,
              border = if (isSel) null else BorderStroke(1.dp, Color(0xFFCBD5E1)),
              modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { selectedStudent = s }.testTag("pick_student_${s.id}")
            ) {
              Text(
                text = "${s.rollNo}. ${s.name}",
                fontSize = 11.sp,
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Marks fields
        Text("Subject Marks (out of 100):", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = markTamil, onValueChange = { markTamil = it }, label = { Text("Tamil") }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = markEnglish, onValueChange = { markEnglish = it }, label = { Text("English") }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = markMaths, onValueChange = { markMaths = it }, label = { Text("Maths") }, modifier = Modifier.weight(1f), singleLine = true)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(value = markScience, onValueChange = { markScience = it }, label = { Text("Science") }, modifier = Modifier.weight(1f), singleLine = true)
          OutlinedTextField(value = markSocial, onValueChange = { markSocial = it }, label = { Text("Social") }, modifier = Modifier.weight(1f), singleLine = true)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Qualitative Feedback input
        OutlinedTextField(
          value = qualitativeFeedback,
          onValueChange = { qualitativeFeedback = it },
          label = { Text("Qualitative Teacher Feedback") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("report_qualitative_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = academicStrengths,
          onValueChange = { academicStrengths = it },
          label = { Text("Academic Strengths") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("report_strengths_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = areasForImprovement,
          onValueChange = { areasForImprovement = it },
          label = { Text("Areas for Improvement") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("report_improvements_input")
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          TextButton(onClick = onDismiss) { Text("Cancel") }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              val s = selectedStudent ?: students.firstOrNull() ?: return@Button
              val tMarks = (markTamil.toIntOrNull() ?: 0) + (markEnglish.toIntOrNull() ?: 0) +
                  (markMaths.toIntOrNull() ?: 0) + (markScience.toIntOrNull() ?: 0) + (markSocial.toIntOrNull() ?: 0)
              val pct = (tMarks.toFloat() / 500f) * 100f
              val gradeL = if (pct >= 90) "A+" else if (pct >= 80) "A" else if (pct >= 70) "B+" else "B"

              val newReport = DigitalProgressReport(
                id = "report-${s.id}-${System.currentTimeMillis()}",
                studentId = s.id,
                studentName = s.name,
                grade = s.grade.ifBlank { activeClass.take(2).trimEnd('-') },
                section = s.section.ifBlank { "A" },
                examName = examName,
                term = termName,
                subjectMarks = mapOf(
                  "Tamil" to (markTamil.toIntOrNull() ?: 90),
                  "English" to (markEnglish.toIntOrNull() ?: 85),
                  "Mathematics" to (markMaths.toIntOrNull() ?: 95),
                  "Science" to (markScience.toIntOrNull() ?: 92),
                  "Social Studies" to (markSocial.toIntOrNull() ?: 90)
                ),
                totalMarks = tMarks,
                maxMarks = 500,
                percentage = pct,
                gradeLetter = gradeL,
                qualitativeFeedback = qualitativeFeedback,
                academicStrengths = academicStrengths,
                areasForImprovement = areasForImprovement,
                teacherConductRemarks = conductRemarks,
                teacherName = teacher.name,
                teacherId = teacher.id,
                principalSignature = true,
                reportDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
                isPublished = true
              )
              onSubmit(newReport)
            },
            colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("publish_progress_report_btn")
          ) {
            Text("Publish to Firestore & Parent")
          }
        }
      }
    }
  }
}

@Composable
fun TeacherMarksDialog(
  students: List<Student>,
  onDismiss: () -> Unit,
  onSubmit: (studentId: String, examName: String, marks: Map<String, Int>) -> Unit
) {
  var selectedStudentId by remember { mutableStateOf(students.firstOrNull()?.id ?: "") }
  var examName by remember { mutableStateOf("Term Assessment") }
  var marksInput by remember { mutableStateOf("95") }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier.fillMaxWidth().testTag("enter_marks_dialog")
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text("Record Student Marks", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = examName,
          onValueChange = { examName = it },
          label = { Text("Exam Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("exam_name_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = marksInput,
          onValueChange = { marksInput = it },
          label = { Text("Subject Mark (out of 100)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("marks_score_input")
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          TextButton(onClick = onDismiss) { Text("Cancel") }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              val score = marksInput.toIntOrNull() ?: 90
              onSubmit(selectedStudentId, examName, mapOf("Mathematics" to score))
            },
            colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("save_marks_btn")
          ) {
            Text("Save Marks")
          }
        }
      }
    }
  }
}
