package com.example.ui.principal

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
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AccountCreationLog
import com.example.data.model.AccountStatus
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.ExamMark
import com.example.data.model.LeaveApplication
import com.example.data.model.LeaveStatus
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.StaffContact
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VanRoute
import com.example.ui.components.BadgeTone
import com.example.ui.components.DialogHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.LeaveStatusBadge
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumChip
import com.example.ui.components.PremiumPrimaryButton
import com.example.ui.components.PremiumRoleHeader
import com.example.ui.components.PremiumScrollableTabBar
import com.example.ui.components.PremiumSecondaryButton
import com.example.ui.components.PremiumSubCard
import com.example.ui.components.PremiumTabItem
import com.example.ui.components.SchoolBusGoogleMap
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.UnifiedNotificationManager
import com.example.ui.components.premiumOutlinedTextFieldColors
import com.example.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PrincipalDashboardScreen(
  principal: UserProfile,
  allUsers: List<UserProfile>,
  students: List<Student>,
  attendanceRecords: List<AttendanceRecord>,
  leaves: List<LeaveApplication>,
  vanRoutes: List<VanRoute>,
  teacherAttendance: Map<String, Boolean> = emptyMap(),
  accountCreationLogs: List<AccountCreationLog> = emptyList(),
  onApproveUser: (userId: String, role: UserRole?) -> Unit,
  onRejectUser: (userId: String) -> Unit,
  onPrincipalSanctionLeave: (leaveId: String, approved: Boolean, remarks: String) -> Unit,
  onUpdateUserRole: (userId: String, newRole: UserRole, classTeacherFor: String, subjectSpecialization: String, subjectClasses: List<String>, assignedRouteId: String) -> Unit = { _, _, _, _, _, _ -> },
  onUpdateUserDetails: (userId: String, name: String, phone: String, email: String, admissionNo: String, role: UserRole, customRoleTitle: String, permissions: List<String>, assignedClasses: List<String>, assignedRouteId: String) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
  onDeleteUser: (userId: String) -> Unit = {},
  onAddVanRoute: (busName: String, vehicleNumber: String, driverName: String, driverPhone: String, stops: List<String>) -> Unit = { _, _, _, _, _ -> },
  onToggleTeacherAttendance: (String) -> Unit = {},
  notices: List<SchoolNotice> = emptyList(),
  examMarks: List<ExamMark> = emptyList(),
  staffContacts: List<StaffContact> = emptyList(),
  onPublishNotice: (title: String, content: String, category: NoticeCategory, audience: String, targetClasses: List<String>) -> Unit = { _, _, _, _, _ -> },
  onSendEmergencyNotification: (title: String, message: String) -> Unit = { _, _ -> },
  onAssignHomework: (title: String, subject: String, description: String, targetClasses: List<String>, dueDate: String, priority: String) -> Unit = { _, _, _, _, _, _ -> },
  onDispatchVanDelay: (routeId: String, delayMessage: String) -> Unit = { _, _ -> },
  onUpdateBusName: (routeId: String, newBusName: String) -> Unit = { _, _ -> },
  onAiDraftRequest: ((prompt: String, onComplete: (String) -> Unit) -> Unit)? = null,
  timetableEntries: List<com.example.data.model.TimetableEntry> = emptyList(),
  onSaveTimetableEntry: (com.example.data.model.TimetableEntry) -> Unit = {},
  onDeleteTimetableEntry: (String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.appColors
  val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

  var selectedTab by remember { mutableIntStateOf(0) }
  var userToChangeRole by remember { mutableStateOf<UserProfile?>(null) }
  var userToEditDetails by remember { mutableStateOf<UserProfile?>(null) }
  var routeToRename by remember { mutableStateOf<VanRoute?>(null) }
  var showAddVanDialog by remember { mutableStateOf(false) }
  var userRoleCategoryFilter by remember { mutableStateOf("ALL") }
  var selectedRouteIdForMap by remember { mutableStateOf<String?>(vanRoutes.firstOrNull()?.id) }

  val pendingUsers = allUsers.filter { it.accountStatus == AccountStatus.PENDING }
  val approvedUsers = allUsers.filter { it.accountStatus == AccountStatus.APPROVED }
  val escalatedLeaves = leaves.filter { it.leaveStatus == LeaveStatus.PENDING_PRINCIPAL }

  val tabs = remember(pendingUsers.size, escalatedLeaves.size) {
    listOf(
      PremiumTabItem("Overview", androidx.compose.material.icons.Icons.AutoMirrored.Outlined.FactCheck, "tab_principal_overview"),
      PremiumTabItem("Approvals", Icons.Outlined.HowToReg, "tab_principal_approvals", pendingUsers.size),
      PremiumTabItem("Leaves", Icons.Outlined.AssignmentTurnedIn, "tab_principal_leaves", escalatedLeaves.size),
      PremiumTabItem("Fleet", Icons.Outlined.DirectionsBus, "tab_principal_fleet"),
      PremiumTabItem("Users & Roles", Icons.Outlined.Groups, "tab_principal_users"),
      PremiumTabItem("Broadcasts", Icons.Outlined.Campaign, "tab_principal_broadcasts"),
      PremiumTabItem("Timetable", Icons.Outlined.Schedule, "tab_principal_timetable")
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // 1. Principal Executive Header
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      PremiumRoleHeader(
        roleLabel = "Executive Master Access",
        title = principal.name.ifBlank { "School Principal" },
        subtitle = "Principal • JMHSS Campus Administration",
        icon = Icons.Outlined.AdminPanelSettings
      )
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
      // TAB 0: Master Overview
      if (selectedTab == 0) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PremiumSecondaryButton(
              text = "School Attendance PDF",
              icon = Icons.Outlined.PictureAsPdf,
              onClick = {
                val res = com.example.util.SchoolReportExporter.exportAttendancePdf(
                  context = context,
                  title = "JMHSS Whole School",
                  subtitle = "Master Attendance Report",
                  records = attendanceRecords
                )
                com.example.util.SchoolReportExporter.shareExportedFile(context, res)
              },
              modifier = Modifier.weight(1f).testTag("principal_export_attendance_pdf")
            )
            PremiumSecondaryButton(
              text = "Attendance CSV",
              icon = Icons.Outlined.Download,
              onClick = {
                val res = com.example.util.SchoolReportExporter.exportAttendanceCsv(
                  context = context,
                  title = "JMHSS_School",
                  records = attendanceRecords,
                  students = students
                )
                com.example.util.SchoolReportExporter.shareExportedFile(context, res)
              },
              modifier = Modifier.weight(1f).testTag("principal_export_attendance_csv")
            )
          }
        }
        item {
          val todayMonthDay = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
          val todayBirthdays = students.filter { it.isBirthdayToday(todayMonthDay) }
          if (todayBirthdays.isNotEmpty()) {
            PremiumSubCard(
              containerColor = colors.warningContainer,
              borderColor = colors.warning.copy(alpha = 0.45f),
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier
                .padding(bottom = 12.dp)
                .testTag("principal_birthday_banner")
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.warning.copy(alpha = 0.16f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Cake,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(20.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Today's Student Birthdays (${todayBirthdays.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "${todayBirthdays.joinToString { "${it.name} (${it.classSection})" }} • Automated greetings sent to parents.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                  )
                }
              }
            }
          }

          val teachersList = allUsers.filter { it.userRole == UserRole.TEACHER && it.accountStatus == AccountStatus.APPROVED }
          val totalFaculty = teachersList.size
          val absentTeachers = teachersList.count { teacherAttendance[it.id] == false }
          val presentFaculty = (totalFaculty - absentTeachers).coerceAtLeast(0)
          val totalStaffCount = allUsers.count { it.userRole != UserRole.PARENT && it.accountStatus == AccountStatus.APPROVED }

          val totalFleet = vanRoutes.size
          val runningFleet = vanRoutes.count { it.isActive }
          val inactiveFleet = vanRoutes.count { !it.isActive }

          val totalEnrolledDisplay = students.size
          val presentDisplay = students.count { it.isPresentToday }
          val absentDisplay = (totalEnrolledDisplay - presentDisplay).coerceAtLeast(0)
          val overallAttPct = if (totalEnrolledDisplay > 0) ((presentDisplay * 100f) / totalEnrolledDisplay).toInt() else 0

          // 2x2 Primary KPI Grid
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            KpiMetricTile(
              label = "Teachers Present",
              value = "$presentFaculty / $totalFaculty",
              subtitle = "Total Staff: $totalStaffCount",
              icon = Icons.Outlined.School,
              tone = BadgeTone.SUCCESS,
              modifier = Modifier
                .weight(1f)
                .testTag("metric_teachers_present")
            )
            KpiMetricTile(
              label = "School Vans ($totalFleet)",
              value = "$runningFleet Active",
              subtitle = "$inactiveFleet Inactive • Tiruppur",
              icon = Icons.Outlined.DirectionsBus,
              tone = BadgeTone.INFO,
              modifier = Modifier
                .weight(1f)
                .testTag("metric_vans_running")
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // 3-Column Student Attendance Breakdown Row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            KpiMetricTile(
              label = "Total Students",
              value = "%,d".format(totalEnrolledDisplay),
              subtitle = "Pre-KG to 12",
              tone = BadgeTone.NAVY,
              modifier = Modifier.weight(1f)
            )
            KpiMetricTile(
              label = "Present",
              value = "%,d".format(presentDisplay),
              subtitle = "$overallAttPct%",
              tone = BadgeTone.SUCCESS,
              modifier = Modifier.weight(1f)
            )
            KpiMetricTile(
              label = "Absent",
              value = "$absentDisplay",
              subtitle = if (totalEnrolledDisplay > 0) "${100 - overallAttPct}%" else "0%",
              tone = BadgeTone.ERROR,
              modifier = Modifier.weight(1f)
            )
          }
        }

        // Emergency Push Notification Card
        item {
          var emergencyTitle by remember { mutableStateOf("") }
          var emergencyMessage by remember { mutableStateOf("") }

          PremiumCard(
            containerColor = colors.errorContainer,
            borderColor = colors.error.copy(alpha = 0.35f),
            modifier = Modifier.testTag("principal_emergency_card")
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.Campaign,
                contentDescription = null,
                tint = colors.error,
                modifier = Modifier.size(20.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Emergency Push Broadcast",
                style = MaterialTheme.typography.titleSmall,
                color = colors.error
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Immediately alerts all Parents, Teachers, Drivers & Staff via high-priority push.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              listOf(
                "Rain / Weather Holiday" to "Due to heavy rain in Tiruppur district, JMHSS campus declares holiday today. School vans will not operate.",
                "Early Campus Dismissal" to "Urgent Notice: Students will be dismissed 1 hour early today. Buses will depart at 2:30 PM.",
                "Traffic / Route Diversion" to "Palladam Road diversion near Arulpuram: school buses may experience 15 mins transit delay."
              ).forEach { (presetLabel, presetMsg) ->
                PremiumChip(
                  label = presetLabel,
                  selected = emergencyTitle == presetLabel,
                  onClick = {
                    emergencyTitle = presetLabel
                    emergencyMessage = presetMsg
                  }
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
              value = emergencyTitle,
              onValueChange = { emergencyTitle = it },
              label = { Text("Emergency Alert Headline") },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = premiumOutlinedTextFieldColors(),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("emergency_title_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
              value = emergencyMessage,
              onValueChange = { emergencyMessage = it },
              label = { Text("Emergency Instructions") },
              maxLines = 3,
              shape = RoundedCornerShape(12.dp),
              colors = premiumOutlinedTextFieldColors(),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("emergency_msg_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            PremiumPrimaryButton(
              text = "Send Emergency Notification",
              onClick = {
                if (emergencyTitle.isNotBlank() && emergencyMessage.isNotBlank()) {
                  onSendEmergencyNotification(emergencyTitle.trim(), emergencyMessage.trim())
                  Toast.makeText(context, "Emergency Notification Broadcasted to All Devices", Toast.LENGTH_LONG).show()
                  emergencyTitle = ""
                  emergencyMessage = ""
                }
              },
              enabled = emergencyTitle.isNotBlank() && emergencyMessage.isNotBlank(),
              icon = Icons.Outlined.Campaign,
              containerColor = colors.error,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("send_emergency_btn")
            )
          }
        }

        // Academic Performance Summary Card
        item {
          val hasMarks = examMarks.isNotEmpty()
          val cohortAvg = if (hasMarks) examMarks.map { it.percentage }.average().toInt() else 0
          val distinctionCount = examMarks.count { it.percentage >= 90f }
          val topMark = examMarks.maxByOrNull { it.percentage }

          PremiumCard(modifier = Modifier.testTag("principal_academic_summary_card")) {
            SectionHeader(
              title = "Academic Performance Overview",
              subtitle = "Institutional examination outcomes",
              trailing = {
                StatusBadgePill(
                  text = if (hasMarks) "Avg: $cohortAvg%" else "No Results Yet",
                  tone = BadgeTone.NAVY
                )
              }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              MiniStatTile(
                label = "School Avg",
                value = if (hasMarks) "$cohortAvg%" else "N/A",
                valueColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
              )
              MiniStatTile(
                label = "Distinctions",
                value = "$distinctionCount",
                valueColor = colors.success,
                modifier = Modifier.weight(1f)
              )
              MiniStatTile(
                label = "Top Score",
                value = topMark?.let { "${it.percentage.toInt()}%" } ?: "N/A",
                valueColor = colors.secondaryBlue,
                modifier = Modifier.weight(1f)
              )
            }
            if (topMark != null) {
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "Academic Topper: ${topMark.studentName} (Grade ${topMark.grade}) • ${topMark.examName} (${topMark.percentage}%)",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
              )
            }
          }
        }

        // Class-Wise Attendance Breakdown Card
        item {
          val groupedByClass = students.groupBy { s ->
            when {
              s.grade.isNotBlank() && s.section.isNotBlank() -> "${s.grade}-${s.section}"
              s.grade.isNotBlank() -> s.grade
              else -> "Unassigned"
            }
          }.toSortedMap()
          val todayDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

          PremiumCard {
            SectionHeader(
              title = "Class-Wise Attendance & Reasons",
              subtitle = "Live roll-up across Pre-KG to Grade 12"
            )
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(thickness = 1.dp, color = colors.border)
            Spacer(modifier = Modifier.height(10.dp))

            if (groupedByClass.isEmpty()) {
              Text(
                text = "No students enrolled yet. Class-wise attendance appears once students register.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            } else {
              groupedByClass.entries.forEachIndexed { idx, (className, classStudents) ->
                val totalCls = classStudents.size
                val presentCls = classStudents.count { it.isPresentToday }
                val pctCls = if (totalCls > 0) (presentCls * 100) / totalCls else 0
                val absentReasons = attendanceRecords
                  .filter { rec -> rec.date == todayDateStr && rec.status == AttendanceStatus.ABSENT.name && classStudents.any { s -> s.id == rec.studentId } }
                  .mapNotNull { rec -> rec.reason.takeIf { it.isNotBlank() } }
                  .distinct()
                val reasonSummary = when {
                  presentCls == totalCls -> "Full Attendance (0 Absent)"
                  absentReasons.isNotEmpty() -> "${totalCls - presentCls} Absent: ${absentReasons.joinToString(", ")}"
                  else -> "${totalCls - presentCls} Absent (Reason pending)"
                }

                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "Class $className",
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.textPrimary
                    )
                    Text(
                      text = "$presentCls / $totalCls Present ($pctCls%)",
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                      color = colors.success
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  LinearProgressIndicator(
                    progress = { if (totalCls > 0) presentCls.toFloat() / totalCls else 0f },
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(5.dp)
                      .clip(RoundedCornerShape(3.dp)),
                    color = colors.success,
                    trackColor = colors.border
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = reasonSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                }
                if (idx < groupedByClass.size - 1) {
                  HorizontalDivider(thickness = 1.dp, color = colors.border.copy(alpha = 0.6f))
                }
              }
            }
          }
        }

        // Teacher Information & Quick Attendance Toggle Card
        item {
          val teachersList = allUsers.filter { it.userRole == UserRole.TEACHER && it.accountStatus == AccountStatus.APPROVED }
          PremiumCard(modifier = Modifier.testTag("principal_teacher_info_card")) {
            SectionHeader(
              title = "Teacher Information & Faculty Roster",
              subtitle = "Tap attendance badge to toggle status",
              trailing = {
                StatusBadgePill(text = "${teachersList.size} Active", tone = BadgeTone.SUCCESS)
              }
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (teachersList.isEmpty()) {
              Text(
                text = "No approved teachers registered yet.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            } else {
              teachersList.forEachIndexed { idx, teacherUser ->
                val isPresent = teacherAttendance[teacherUser.id] ?: true
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = teacherUser.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = buildString {
                        if (teacherUser.classTeacherFor.isNotBlank()) append("CT: ${teacherUser.classTeacherFor} • ")
                        append(teacherUser.subjectSpecialization.ifBlank { "Faculty" })
                        if (teacherUser.phone.isNotBlank()) append(" • ${teacherUser.phone}")
                      },
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.textSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = if (isPresent) colors.successContainer else colors.errorContainer,
                      modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleTeacherAttendance(teacherUser.id) }
                    ) {
                      Text(
                        text = if (isPresent) "Present" else "Leave",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isPresent) colors.success else colors.error,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                      )
                    }
                    if (teacherUser.phone.isNotBlank()) {
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.secondaryBlueContainer,
                        modifier = Modifier
                          .clip(RoundedCornerShape(8.dp))
                          .clickable {
                            try {
                              context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${teacherUser.phone}")))
                            } catch (_: Exception) {}
                          }
                      ) {
                        Icon(
                          imageVector = Icons.Outlined.Phone,
                          contentDescription = "Call ${teacherUser.name}",
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier
                            .padding(7.dp)
                            .size(16.dp)
                        )
                      }
                    }
                  }
                }
                if (idx < teachersList.lastIndex) {
                  HorizontalDivider(thickness = 1.dp, color = colors.border.copy(alpha = 0.6f))
                }
              }
            }
          }
        }

        // School Announcements Summary Card
        item {
          PremiumCard(modifier = Modifier.testTag("principal_announcements_summary_card")) {
            SectionHeader(
              title = "Recent Announcements (${notices.size})",
              trailing = {
                TextButton(onClick = { selectedTab = 5 }) {
                  Text(
                    text = "Compose",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
              }
            )
            if (notices.isEmpty()) {
              Text(
                text = "No school circulars published yet.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            } else {
              notices.take(3).forEachIndexed { idx, notice ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Text(
                      text = notice.title,
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.textPrimary,
                      modifier = Modifier.weight(1f),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = notice.date,
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.textSecondary
                    )
                  }
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = notice.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                if (idx < notices.take(3).lastIndex) {
                  HorizontalDivider(thickness = 1.dp, color = colors.border.copy(alpha = 0.6f))
                }
              }
            }
          }
        }
      }

      // TAB 1: Role Approvals Queue
      if (selectedTab == 1) {
        item {
          SectionHeader(
            title = "Pending User Role Registrations (${pendingUsers.size})",
            subtitle = "Review and activate newly registered accounts"
          )
        }

        if (pendingUsers.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.HowToReg,
              title = "No Pending Requests",
              description = "All institutional accounts have been reviewed and verified."
            )
          }
        } else {
          items(pendingUsers) { user ->
            PremiumCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier.testTag("pending_user_${user.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "Requested: ${user.userRole.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryBlue
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgePill(text = "PENDING", tone = BadgeTone.WARNING)
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Phone: ${user.phone} • Email: ${user.email}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
              if (user.admissionNo.isNotBlank()) {
                Text(
                  text = "Linked Student Admission No: ${user.admissionNo}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                PremiumSecondaryButton(
                  text = "Reject",
                  onClick = { onRejectUser(user.id) },
                  icon = Icons.Outlined.Close,
                  contentColor = colors.error,
                  borderColor = colors.error.copy(alpha = 0.4f),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("reject_user_${user.id}")
                )
                PremiumPrimaryButton(
                  text = "Approve",
                  onClick = { onApproveUser(user.id, user.userRole) },
                  icon = Icons.Outlined.Check,
                  containerColor = colors.success,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("approve_user_${user.id}")
                )
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(6.dp))
          SectionHeader(
            title = "Active Staff & User Roles (${approvedUsers.size})",
            subtitle = "Reassign institutional roles as required"
          )
        }

        items(approvedUsers) { user ->
          val roleTone = when (user.userRole) {
            UserRole.PRINCIPAL -> BadgeTone.NAVY
            UserRole.TEACHER -> BadgeTone.INFO
            UserRole.DRIVER -> BadgeTone.WARNING
            UserRole.MANAGEMENT -> BadgeTone.SUCCESS
            UserRole.PARENT -> BadgeTone.NEUTRAL
            UserRole.CORRESPONDENT -> BadgeTone.NAVY
          }
          PremiumCard(
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.testTag("user_role_card_${user.id}")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = user.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary
                )
                Text(
                  text = "${user.userRole.displayName} • ${user.phone.ifBlank { user.email }}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
                if (user.userRole == UserRole.TEACHER && user.classTeacherFor.isNotBlank()) {
                  Text(
                    text = "Class Teacher: ${user.classTeacherFor} • Subject: ${user.subjectSpecialization.ifBlank { "Faculty" }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryBlue
                  )
                }
              }
              Spacer(modifier = Modifier.width(8.dp))
              StatusBadgePill(text = user.userRole.displayName, tone = roleTone)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
              PremiumSecondaryButton(
                text = "Change Role",
                onClick = { userToChangeRole = user },
                icon = Icons.Outlined.Security,
                modifier = Modifier.testTag("change_role_btn_${user.id}")
              )
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(6.dp))
          SectionHeader(
            title = "Account Registration Audit Log (${accountCreationLogs.size})",
            subtitle = "Official record of institutional registrations",
            modifier = Modifier.testTag("principal_account_logs_header")
          )
        }

        if (accountCreationLogs.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.HowToReg,
              title = "No Registration Logs Yet",
              description = "Audit entries for new accounts will appear automatically."
            )
          }
        } else {
          items(accountCreationLogs) { log ->
            PremiumCard(
              contentPadding = PaddingValues(12.dp),
              modifier = Modifier.testTag("account_log_${log.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = log.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary
                )
                StatusBadgePill(
                  text = log.status,
                  tone = if (log.status.contains("APPROVED")) BadgeTone.SUCCESS else BadgeTone.WARNING
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Role: ${log.role} • ID: ${log.admissionNo.ifBlank { log.phone.ifBlank { log.email } }}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryBlue
              )
              Text(
                text = "${log.formattedDate} • ${log.details}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
              )
            }
          }
        }
      }

      // TAB 2: Two-Tier Leave Sanctions
      if (selectedTab == 2) {
        item {
          SectionHeader(
            title = "Leave Applications Pending Sanction (${escalatedLeaves.size})",
            subtitle = "Teacher-recommended applications awaiting final sanction"
          )
        }

        if (escalatedLeaves.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.AssignmentTurnedIn,
              title = "No Escalated Leaves",
              description = "No leave requests are currently awaiting Principal sanction."
            )
          }
        } else {
          items(escalatedLeaves) { leave ->
            var principalNote by remember { mutableStateOf("Leave sanctioned as recommended.") }
            PremiumCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier.testTag("principal_leave_card_${leave.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${leave.studentName} (Class ${leave.grade}-${leave.section})",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  Text(
                    text = "Parent: ${leave.parentName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                LeaveStatusBadge(status = leave.leaveStatus)
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Dates: ${leave.startDate} to ${leave.endDate}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary
              )
              Text(
                text = "Reason: ${leave.reason}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )

              if (leave.teacherRemarks.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                PremiumSubCard(contentPadding = PaddingValues(10.dp)) {
                  Text(
                    text = "Class Teacher Note: ${leave.teacherRemarks}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryBlue
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              OutlinedTextField(
                value = principalNote,
                onValueChange = { principalNote = it },
                label = { Text("Principal Order / Remarks") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = premiumOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
              )

              Spacer(modifier = Modifier.height(12.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                PremiumSecondaryButton(
                  text = "Decline",
                  onClick = { onPrincipalSanctionLeave(leave.id, false, "Declined by Principal") },
                  contentColor = colors.error,
                  borderColor = colors.error.copy(alpha = 0.4f),
                  modifier = Modifier.weight(1f)
                )
                PremiumPrimaryButton(
                  text = "Sanction Leave",
                  onClick = { onPrincipalSanctionLeave(leave.id, true, principalNote) },
                  icon = Icons.Outlined.Check,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("sanction_leave_${leave.id}")
                )
              }
            }
          }
        }
      }

      // TAB 3: Fleet GPS Command Center
      if (selectedTab == 3) {
        val activeBuses = vanRoutes.filter { it.isActive && !it.isArrivedAtSchool }
        val totalOnboard = vanRoutes.sumOf { it.studentsOnBoard.size }
        val currentlyTrackedRoute = vanRoutes.firstOrNull { it.id == selectedRouteIdForMap } ?: vanRoutes.firstOrNull()

        item {
          PremiumCard(modifier = Modifier.testTag("principal_fleet_summary_card")) {
            SectionHeader(
              title = "Live Fleet Command Center",
              icon = Icons.Outlined.DirectionsBus,
              trailing = {
                StatusBadgePill(
                  text = "${activeBuses.size} Active",
                  tone = if (activeBuses.isNotEmpty()) BadgeTone.INFO else BadgeTone.SUCCESS
                )
              }
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              MiniStatTile(
                label = "Total Fleet",
                value = "${vanRoutes.size} Buses",
                valueColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
              )
              MiniStatTile(
                label = "On-Board",
                value = "$totalOnboard Kids",
                valueColor = colors.secondaryBlue,
                modifier = Modifier.weight(1f)
              )
              MiniStatTile(
                label = "At Depot",
                value = "${vanRoutes.count { !it.isActive }} Buses",
                valueColor = colors.success,
                modifier = Modifier.weight(1f)
              )
            }

            Spacer(modifier = Modifier.height(12.dp))
            PremiumSecondaryButton(
              text = "Add School Van",
              onClick = { showAddVanDialog = true },
              icon = Icons.Outlined.Add,
              borderColor = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("principal_add_van_btn")
            )
          }
        }

        if (vanRoutes.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.DirectionsBus,
              title = "No School Vans Added Yet",
              description = "Add school vans above or wait for van drivers to register with their bus name."
            )
          }
        } else {
          item {
            Text(
              text = "Select Van Name to View Live GPS",
              style = MaterialTheme.typography.labelMedium,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              vanRoutes.forEach { route ->
                val isSelected = (currentlyTrackedRoute?.id == route.id)
                PremiumChip(
                  label = route.displayBusName.ifBlank { route.routeNumber },
                  selected = isSelected,
                  onClick = { selectedRouteIdForMap = route.id },
                  icon = Icons.Outlined.DirectionsBus,
                  modifier = Modifier.testTag("fleet_chip_${route.id}")
                )
              }
            }

            if (currentlyTrackedRoute != null) {
              Spacer(modifier = Modifier.height(12.dp))
              val nextStopName = currentlyTrackedRoute.stops.getOrNull(currentlyTrackedRoute.currentStopIndex) ?: "JMHSS School Campus"
              SchoolBusGoogleMap(
                student = Student(
                  id = "principal-radar",
                  name = "Principal Fleet",
                  vanRouteId = currentlyTrackedRoute.id,
                  vanName = currentlyTrackedRoute.displayBusName,
                  vanStop = nextStopName,
                  usesSchoolVan = true
                ),
                route = currentlyTrackedRoute,
                isAssignedToThisBus = true,
                isPrincipalFleetView = true
              )
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(4.dp))
          SectionHeader(
            title = "Fleet Telemetry & Drivers (${vanRoutes.size})",
            subtitle = "Real-time location coordinates and driver actions"
          )
        }

        items(vanRoutes) { route ->
          val isSelected = (currentlyTrackedRoute?.id == route.id)
          val busTone = when {
            route.isArrivedAtSchool -> BadgeTone.SUCCESS
            route.isActive -> BadgeTone.INFO
            else -> BadgeTone.NEUTRAL
          }
          val busLabel = when {
            route.isArrivedAtSchool -> "Campus Arrived"
            route.isActive -> "On Route (${route.speedKmh} km/h)"
            else -> "At Depot"
          }

          PremiumCard(
            contentPadding = PaddingValues(14.dp),
            borderColor = if (isSelected) MaterialTheme.colorScheme.primary else colors.border,
            modifier = Modifier.testTag("fleet_bus_card_${route.id}")
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = route.displayBusName.ifBlank { route.routeNumber },
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary
                )
                Text(
                  text = "Vehicle: ${route.vehicleNumber} • Driver: ${route.driverName}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              StatusBadgePill(text = busLabel, tone = busTone)
            }

            Spacer(modifier = Modifier.height(10.dp))

            PremiumSubCard(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "GPS: ${"%.4f".format(route.currentLat)}° N, ${"%.4f".format(route.currentLng)}° E",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textPrimary
                  )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Outlined.Speed,
                    contentDescription = null,
                    tint = colors.secondaryBlue,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "${route.speedKmh} km/h",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.secondaryBlue
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Students On-Board (${route.studentsOnBoard.size}): ${if (route.studentsOnBoard.isEmpty()) "None currently boarded" else route.studentsOnBoard.joinToString(", ")}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.textSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              OutlinedButton(
                onClick = {
                  try {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${route.driverPhone}"))
                    context.startActivity(dialIntent)
                  } catch (_: Exception) {}
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                modifier = Modifier
                  .weight(1f)
                  .defaultMinSize(minHeight = 42.dp)
              ) {
                Icon(
                  imageVector = Icons.Outlined.Phone,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Call", fontSize = 12.sp, maxLines = 1)
              }

              OutlinedButton(
                onClick = { routeToRename = route },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.border),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                modifier = Modifier
                  .weight(1.1f)
                  .defaultMinSize(minHeight = 42.dp)
                  .testTag("rename_bus_${route.id}")
              ) {
                Icon(
                  imageVector = Icons.Outlined.Edit,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Rename", fontSize = 12.sp, maxLines = 1)
              }

              Button(
                onClick = { selectedRouteIdForMap = route.id },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (isSelected) MaterialTheme.colorScheme.primary else colors.secondaryBlue
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                modifier = Modifier
                  .weight(1.1f)
                  .defaultMinSize(minHeight = 42.dp)
              ) {
                Icon(
                  imageVector = Icons.Outlined.LocationOn,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isSelected) "Tracking" else "Track", fontSize = 12.sp, maxLines = 1)
              }
            }
          }
        }
      }

      // TAB 4: Categorized User Management & Access Control
      if (selectedTab == 4) {
        item {
          PremiumCard {
            SectionHeader(
              title = "Institutional User & Role Directory",
              subtitle = "Filter roles, edit details & modify granular permissions",
              icon = Icons.Outlined.Groups
            )
            Spacer(modifier = Modifier.height(12.dp))

            val roleCategories = listOf(
              "ALL" to "All (${allUsers.size})",
              "TEACHERS" to "Teachers (${allUsers.count { it.userRole == UserRole.TEACHER }})",
              "PARENTS" to "Parents (${allUsers.count { it.userRole == UserRole.PARENT }})",
              "DRIVERS" to "Drivers (${allUsers.count { it.userRole == UserRole.DRIVER }})",
              "OFFICE" to "Staff (${allUsers.count { it.userRole == UserRole.MANAGEMENT }})",
              "CUSTOM" to "Custom (${allUsers.count { it.customRoleTitle.isNotBlank() }})"
            )

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              roleCategories.forEach { (catKey, catLabel) ->
                PremiumChip(
                  label = catLabel,
                  selected = userRoleCategoryFilter == catKey,
                  onClick = { userRoleCategoryFilter = catKey },
                  modifier = Modifier.testTag("filter_role_$catKey")
                )
              }
            }
          }
        }

        val filteredUsers = allUsers.filter { u ->
          when (userRoleCategoryFilter) {
            "TEACHERS" -> u.userRole == UserRole.TEACHER
            "PARENTS" -> u.userRole == UserRole.PARENT
            "DRIVERS" -> u.userRole == UserRole.DRIVER
            "OFFICE" -> u.userRole == UserRole.MANAGEMENT
            "CUSTOM" -> u.customRoleTitle.isNotBlank()
            else -> true
          }
        }

        if (filteredUsers.isEmpty()) {
          item {
            EmptyStateCard(
              icon = Icons.Outlined.Groups,
              title = "No Users In This Category",
              description = "Select another filter chip above to view registered users."
            )
          }
        } else {
          items(filteredUsers) { user ->
            PremiumCard(
              contentPadding = PaddingValues(14.dp),
              modifier = Modifier.testTag("user_card_${user.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = user.name.ifEmpty { "School Member" },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  Text(
                    text = user.effectiveRoleTitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.secondaryBlue
                  )
                  if (user.customRoleTitle.isNotBlank()) {
                    Text(
                      text = "Custom Role: ${user.customRoleTitle}",
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.textSecondary
                    )
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgePill(
                  text = user.accountStatus.name,
                  tone = if (user.accountStatus == AccountStatus.APPROVED) BadgeTone.SUCCESS else BadgeTone.WARNING
                )
              }

              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Text(
                  text = "Phone: ${user.phone.ifEmpty { "N/A" }}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary
                )
                if (user.email.isNotBlank()) {
                  Text(
                    text = user.email,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                  )
                }
                if (user.admissionNo.isNotBlank()) {
                  Text(
                    text = "ID: ${user.admissionNo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                }
              }

              if (user.assignedClasses.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Classes: ${user.assignedClasses.joinToString()}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.secondaryBlue
                )
              }

              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                val perms = if (user.permissions.isNotEmpty()) user.permissions else listOf("STANDARD_ACCESS")
                perms.forEach { perm ->
                  StatusBadgePill(
                    text = perm.replace("_", " "),
                    tone = BadgeTone.NEUTRAL
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                PremiumSecondaryButton(
                  text = "Edit Details & Access",
                  onClick = { userToEditDetails = user },
                  icon = Icons.Outlined.Edit,
                  modifier = Modifier.testTag("edit_user_${user.id}")
                )
              }
            }
          }
        }
      }

      // TAB 5: Unified Broadcasts
      if (selectedTab == 5) {
        item {
          UnifiedNotificationManager(
            vanRoutes = vanRoutes,
            students = students,
            recentNotices = notices,
            onPublishWholeSchoolCircular = onPublishNotice,
            onAssignClassHomework = onAssignHomework,
            onDispatchVanDelayAlert = onDispatchVanDelay,
            onAiDraftRequest = onAiDraftRequest
          )
        }
      }

      // TAB 6: School Timetable Management
      if (selectedTab == 6) {
        item {
          val classes = (students.map { it.classSection } + listOf("10-A", "10-B", "8-A", "12-A")).distinct()
          com.example.ui.components.TimetableScheduleView(
            entries = timetableEntries,
            availableClasses = classes,
            initialClassSection = classes.firstOrNull() ?: "10-A",
            canEdit = true,
            currentTeacherId = principal.id,
            currentTeacherName = principal.name,
            onSaveEntry = onSaveTimetableEntry,
            onDeleteEntry = onDeleteTimetableEntry
          )
        }
      }
    }

    // Dialogs
    userToChangeRole?.let { user ->
      PrincipalChangeRoleDialog(
        user = user,
        onDismiss = { userToChangeRole = null },
        onConfirm = { newRole, ctClass, subjSpec, subjClasses, routeId ->
          onUpdateUserRole(user.id, newRole, ctClass, subjSpec, subjClasses, routeId)
          userToChangeRole = null
        }
      )
    }

    userToEditDetails?.let { user ->
      PrincipalEditUserDetailsDialog(
        user = user,
        onDismiss = { userToEditDetails = null },
        onSave = { name, phone, email, admissionNo, role, customRoleTitle, permissions, assignedClasses, assignedRouteId ->
          onUpdateUserDetails(user.id, name, phone, email, admissionNo, role, customRoleTitle, permissions, assignedClasses, assignedRouteId)
          userToEditDetails = null
        },
        onDelete = {
          onDeleteUser(user.id)
          userToEditDetails = null
        }
      )
    }

    routeToRename?.let { route ->
      PrincipalRenameBusDialog(
        route = route,
        onDismiss = { routeToRename = null },
        onConfirm = { newName ->
          onUpdateBusName(route.id, newName)
          routeToRename = null
        }
      )
    }

    if (showAddVanDialog) {
      PrincipalAddVanDialog(
        onDismiss = { showAddVanDialog = false },
        onConfirm = { busName, vehicleNo, driverName, driverPhone, stops ->
          onAddVanRoute(busName, vehicleNo, driverName, driverPhone, stops)
          showAddVanDialog = false
        }
      )
    }
  }
}

@Composable
private fun MiniStatTile(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  PremiumSubCard(
    contentPadding = PaddingValues(10.dp),
    modifier = modifier
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = colors.textSecondary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = valueColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun PrincipalRenameBusDialog(
  route: VanRoute,
  onDismiss: () -> Unit,
  onConfirm: (newName: String) -> Unit
) {
  val colors = MaterialTheme.appColors
  var newBusName by remember { mutableStateOf(route.displayBusName) }

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("principal_rename_bus_dialog")
    ) {
      DialogHeader(
        title = "Rename School Bus",
        subtitle = "Vehicle: ${route.vehicleNumber} • Driver: ${route.driverName}",
        icon = Icons.Outlined.DirectionsBus,
        onClose = onDismiss,
        closeIcon = Icons.Outlined.Close
      )

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = newBusName,
        onValueChange = { newBusName = it },
        label = { Text("Bus Name / Number *") },
        placeholder = { Text("e.g. Van 1, Van 4, Bus 4A") },
        supportingText = {
          Text(
            text = "Parents will see this updated name in Quick Select and on their Live Bus map.",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
          )
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = premiumOutlinedTextFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("rename_bus_name_input")
      )

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        PremiumSecondaryButton(
          text = "Cancel",
          onClick = onDismiss,
          modifier = Modifier.weight(1f)
        )
        PremiumPrimaryButton(
          text = "Update Name",
          onClick = { onConfirm(newBusName.trim()) },
          enabled = newBusName.isNotBlank(),
          modifier = Modifier
            .weight(1f)
            .testTag("confirm_rename_bus_btn")
        )
      }
    }
  }
}

@Composable
fun PrincipalChangeRoleDialog(
  user: UserProfile,
  onDismiss: () -> Unit,
  onConfirm: (newRole: UserRole, ctClass: String, subjSpec: String, subjClasses: List<String>, routeId: String) -> Unit
) {
  val colors = MaterialTheme.appColors
  var selectedRole by remember { mutableStateOf(user.userRole) }
  var ctClass by remember { mutableStateOf(user.classTeacherFor) }
  val subjSpec by remember { mutableStateOf(user.subjectSpecialization) }
  val assignedRouteId by remember { mutableStateOf(user.assignedRouteId) }

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("change_role_dialog")
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        DialogHeader(
          title = "Reassign Role",
          subtitle = "For ${user.name} (Current: ${user.userRole.displayName})",
          icon = Icons.Outlined.Security,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text("Select New Role", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          UserRole.values().forEach { role ->
            val isSelected = selectedRole == role
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isSelected) colors.secondaryBlueContainer else colors.subCardBackground,
              border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else colors.border),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable { selectedRole = role }
                .testTag("role_option_${role.name.lowercase()}")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = role.displayName,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                  ),
                  color = if (isSelected) MaterialTheme.colorScheme.primary else colors.textPrimary
                )
                if (isSelected) {
                  Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
        }

        if (selectedRole == UserRole.TEACHER) {
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = ctClass,
            onValueChange = { ctClass = it },
            label = { Text("Class Teacher Class (Optional)") },
            placeholder = { Text("e.g. 10-A") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("ct_class_input")
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PremiumSecondaryButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
          )
          PremiumPrimaryButton(
            text = "Confirm",
            onClick = {
              onConfirm(
                selectedRole,
                if (selectedRole == UserRole.TEACHER) ctClass else "",
                if (selectedRole == UserRole.TEACHER) subjSpec else "",
                if (selectedRole == UserRole.TEACHER) user.subjectClasses else emptyList(),
                if (selectedRole == UserRole.DRIVER) assignedRouteId else ""
              )
            },
            modifier = Modifier
              .weight(1f)
              .testTag("confirm_role_change_btn")
          )
        }
      }
    }
  }
}

@Composable
fun PrincipalEditUserDetailsDialog(
  user: UserProfile,
  onDismiss: () -> Unit,
  onSave: (name: String, phone: String, email: String, admissionNo: String, role: UserRole, customRoleTitle: String, permissions: List<String>, assignedClasses: List<String>, assignedRouteId: String) -> Unit,
  onDelete: () -> Unit
) {
  val colors = MaterialTheme.appColors
  var name by remember { mutableStateOf(user.name) }
  var phone by remember { mutableStateOf(user.phone) }
  var email by remember { mutableStateOf(user.email) }
  var admissionNo by remember { mutableStateOf(user.admissionNo) }
  var selectedRole by remember { mutableStateOf(user.userRole) }
  var customRoleTitle by remember { mutableStateOf(user.customRoleTitle) }
  var assignedClassesStr by remember { mutableStateOf(user.assignedClasses.joinToString(", ")) }
  val assignedRouteId by remember { mutableStateOf(user.assignedRouteId) }
  var showDeleteConfirmation by remember { mutableStateOf(false) }

  val allPermissions = listOf(
    "HOMEWORK_WRITE" to "Post Homework & Tasks",
    "CIRCULAR_WRITE" to "Post School Circulars",
    "ATTENDANCE_WRITE" to "Mark Student Attendance",
    "BUS_MANAGE" to "Manage School Van & Routes",
    "STUDENT_MANAGE" to "Manage Student Roster & Marks"
  )

  var activePermissions by remember {
    val initial = if (user.permissions.isNotEmpty()) {
      user.permissions.toSet()
    } else {
      when (user.userRole) {
        UserRole.TEACHER -> setOf("HOMEWORK_WRITE", "CIRCULAR_WRITE", "ATTENDANCE_WRITE")
        UserRole.DRIVER -> setOf("BUS_MANAGE")
        UserRole.MANAGEMENT -> setOf("CIRCULAR_WRITE", "BUS_MANAGE", "STUDENT_MANAGE")
        UserRole.PRINCIPAL, UserRole.CORRESPONDENT -> setOf("HOMEWORK_WRITE", "CIRCULAR_WRITE", "ATTENDANCE_WRITE", "BUS_MANAGE", "STUDENT_MANAGE")
        else -> emptySet()
      }
    }
    mutableStateOf(initial)
  }

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)
        .testTag("principal_edit_user_dialog")
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        DialogHeader(
          title = "Edit User Details & Access",
          subtitle = "Modify profile, role & capabilities for ${user.name}",
          icon = Icons.Outlined.AdminPanelSettings,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Full Name *") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_user_name_input")
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Phone Number *") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_user_phone_input")
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email Address (Optional)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_user_email_input")
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = admissionNo,
          onValueChange = { admissionNo = it },
          label = { Text("Admission / Staff ID No") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_user_admission_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text("Assign Role", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          UserRole.values().forEach { role ->
            PremiumChip(
              label = role.displayName,
              selected = selectedRole == role,
              onClick = { selectedRole = role },
              modifier = Modifier.testTag("edit_role_chip_${role.name.lowercase()}")
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = customRoleTitle,
          onValueChange = { customRoleTitle = it },
          label = { Text("Custom Role Title (e.g. Librarian, PET Master)") },
          placeholder = { Text("Type custom institutional designation") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_custom_role_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = assignedClassesStr,
          onValueChange = { assignedClassesStr = it },
          label = { Text("Assigned Classes (Comma separated e.g. 10-A, 10-B)") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Access Permissions", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          allPermissions.forEach { (permKey, permLabel) ->
            val isGranted = activePermissions.contains(permKey)
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isGranted) colors.successContainer else colors.subCardBackground,
              border = BorderStroke(
                1.dp,
                if (isGranted) colors.success.copy(alpha = 0.4f) else colors.border
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                  activePermissions = if (isGranted) activePermissions - permKey else activePermissions + permKey
                }
                .testTag("perm_toggle_$permKey")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = permLabel,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = if (isGranted) colors.success else colors.textSecondary,
                  modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgePill(
                  text = if (isGranted) "GRANTED" else "DISABLED",
                  tone = if (isGranted) BadgeTone.SUCCESS else BadgeTone.NEUTRAL
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          PremiumSecondaryButton(
            text = "Delete User",
            onClick = { showDeleteConfirmation = true },
            icon = Icons.Outlined.Close,
            contentColor = colors.error,
            borderColor = colors.error.copy(alpha = 0.4f),
            modifier = Modifier
              .weight(1f)
              .testTag("delete_user_btn")
          )
          PremiumPrimaryButton(
            text = "Save",
            onClick = {
              val parsedClasses = assignedClassesStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
              onSave(name, phone, email, admissionNo, selectedRole, customRoleTitle, activePermissions.toList(), parsedClasses, assignedRouteId)
            },
            enabled = name.isNotBlank(),
            modifier = Modifier
              .weight(1f)
              .testTag("save_user_details_btn")
          )
        }
      }
    }
  }

  if (showDeleteConfirmation) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirmation = false },
      containerColor = colors.cardBackground,
      title = { Text("Delete User Account?", color = colors.error) },
      text = {
        Text(
          text = "Are you sure you want to delete ${user.name}? This will permanently remove the account.",
          color = colors.textSecondary
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirmation = false
            onDelete()
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.error),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("confirm_delete_user_btn")
        ) {
          Text("Delete", color = Color.White)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = { showDeleteConfirmation = false },
          shape = RoundedCornerShape(10.dp)
        ) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
fun PrincipalAddVanDialog(
  onDismiss: () -> Unit,
  onConfirm: (busName: String, vehicleNumber: String, driverName: String, driverPhone: String, stops: List<String>) -> Unit
) {
  var busName by remember { mutableStateOf("") }
  var vehicleNumber by remember { mutableStateOf("") }
  var driverName by remember { mutableStateOf("") }
  var driverPhone by remember { mutableStateOf("") }

  Dialog(onDismissRequest = onDismiss) {
    PremiumCard(
      contentPadding = PaddingValues(20.dp),
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("principal_add_van_dialog")
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        DialogHeader(
          title = "Add School Van",
          subtitle = "Register a van so drivers can share live GPS with parents",
          icon = Icons.Outlined.DirectionsBus,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
          value = busName,
          onValueChange = { busName = it },
          label = { Text("Van Name / Number *") },
          placeholder = { Text("e.g. Van 1, Van 4, Bus 4A") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_van_name_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = vehicleNumber,
          onValueChange = { vehicleNumber = it },
          label = { Text("Vehicle Registration Number *") },
          placeholder = { Text("e.g. TN 39 AB 1234") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_van_vehicle_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = driverName,
          onValueChange = { driverName = it },
          label = { Text("Driver Full Name *") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_van_driver_input")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
          value = driverPhone,
          onValueChange = { driverPhone = it },
          label = { Text("Driver Phone Number *") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_van_phone_input")
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          PremiumSecondaryButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.weight(1f)
          )
          PremiumPrimaryButton(
            text = "Add Van",
            onClick = {
              onConfirm(
                busName.trim(),
                vehicleNumber.trim(),
                driverName.trim(),
                driverPhone.trim(),
                emptyList()
              )
            },
            enabled = busName.isNotBlank() && vehicleNumber.isNotBlank() && driverName.isNotBlank() && driverPhone.isNotBlank(),
            modifier = Modifier
              .weight(1f)
              .testTag("confirm_add_van_btn")
          )
        }
      }
    }
  }
}
