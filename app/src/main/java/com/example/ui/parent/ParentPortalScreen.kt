package com.example.ui.parent

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Message
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.window.Dialog
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.DigitalProgressReport
import com.example.data.model.ExamMark
import com.example.data.model.ExamScheduleItem
import com.example.data.model.GradeAnnouncement
import com.example.data.model.HomeworkAssignment
import com.example.data.model.LeaveApplication
import com.example.data.model.MessagePriority
import com.example.data.model.SchoolNotice
import com.example.data.model.StaffContact
import com.example.data.model.Student
import com.example.data.model.UserRole
import com.example.data.model.VanRoute
import com.example.ui.components.AttendanceBadge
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
import com.example.ui.components.SchoolBusGoogleMap
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.WeeklyAttendanceTrendVisualization
import com.example.ui.components.premiumOutlinedTextFieldColors
import com.example.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParentPortalScreen(
  children: List<Student>,
  vanRoutes: List<VanRoute>,
  activeBusNames: List<String> = emptyList(),
  examMarks: List<ExamMark>,
  leaves: List<LeaveApplication>,
  notices: List<SchoolNotice>,
  homework: List<HomeworkAssignment> = emptyList(),
  progressReports: List<DigitalProgressReport> = emptyList(),
  examSchedules: List<ExamScheduleItem> = emptyList(),
  announcements: List<GradeAnnouncement> = emptyList(),
  staffContacts: List<StaffContact> = emptyList(),
  attendanceRecords: List<AttendanceRecord> = emptyList(),
  onSubmitLeave: (student: Student, startDate: String, endDate: String, reason: String) -> Unit,
  onSendBirthdayPush: (student: Student) -> Boolean = { false },
  onRequestAcademicInsights: (student: Student) -> Unit = {},
  onOpenStudyAssistant: () -> Unit = {},
  onDraftLeaveWithAi: (student: Student, roughReason: String, startDate: String, endDate: String, onResult: (String) -> Unit) -> Unit = { _, _, _, _, _ -> },
  onUpdateStudentTransport: (studentId: String, usesVan: Boolean, vanName: String, vanStop: String) -> Unit = { _, _, _, _ -> },
  currentUser: com.example.data.model.UserProfile? = null,
  timetableEntries: List<com.example.data.model.TimetableEntry> = emptyList(),
  messageThreads: List<com.example.data.model.DirectMessageThread> = emptyList(),
  messagesByThread: Map<String, List<com.example.data.model.DirectMessage>> = emptyMap(),
  onStartDirectMessageThread: (otherUid: String, otherName: String, otherRole: String, subject: String, studentName: String, classSection: String, initialMessage: String) -> com.example.data.model.DirectMessageThread? = { _, _, _, _, _, _, _ -> null },
  onSendDirectMessage: (threadId: String, text: String) -> Unit = { _, _ -> },
  onMarkThreadRead: (threadId: String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.appColors
  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      Toast.makeText(context, "Notifications enabled! Urgent alerts active.", Toast.LENGTH_SHORT).show()
    }
  }

  var selectedChildIndex by remember { mutableIntStateOf(0) }
  var selectedFeatureTab by remember { mutableIntStateOf(0) }
  var showLeaveDialog by remember { mutableStateOf(false) }
  var showChangeTransportDialog by remember { mutableStateOf(false) }
  var selectedBirthdayStudentForCard by remember { mutableStateOf<Student?>(null) }

  val activeChild = children.getOrNull(selectedChildIndex) ?: children.firstOrNull()

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Multi-Child Switcher Banner (Up to 5 Children)
    if (children.size > 1) {
      Surface(
        color = colors.cardBackground,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column {
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Enrolled Children (${children.size})",
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary
              )
              Text(
                text = "Tap to switch",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
            ) {
              children.forEachIndexed { index, child ->
                val isSelected = index == selectedChildIndex
                val initial = child.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"

                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isSelected) MaterialTheme.colorScheme.primary else colors.subCardBackground,
                  border = BorderStroke(
                    1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else colors.border
                  ),
                  modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { selectedChildIndex = index }
                    .testTag("child_tab_$index")
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                          if (isSelected) Color.White.copy(alpha = 0.18f)
                          else colors.secondaryBlueContainer
                        ),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(
                        text = initial,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(
                        text = child.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary,
                        maxLines = 1
                      )
                      Text(
                        text = "Class ${child.classSection} · Roll ${child.rollNo}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else colors.textSecondary,
                        maxLines = 1
                      )
                    }
                  }
                }
              }
            }
          }
          HorizontalDivider(color = colors.border)
        }
      }
    }

    if (activeChild == null) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        EmptyStateCard(
          icon = Icons.Outlined.Person,
          title = "No Linked Children Found",
          description = "Please contact the school office with your child's admission number to link your account."
        )
      }
      return
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.navigationBars),
      contentPadding = PaddingValues(bottom = 28.dp)
    ) {
      item {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
          val todayMonthDay = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
          val birthdayChildren = children.filter { it.isBirthdayToday(todayMonthDay) }

          if (birthdayChildren.isNotEmpty()) {
            birthdayChildren.forEach { bChild ->
              CelebratoryBirthdayBanner(
                student = bChild,
                onResendPush = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                  onSendBirthdayPush(bChild)
                  Toast.makeText(context, "Birthday alert sent for ${bChild.name}", Toast.LENGTH_SHORT).show()
                },
                onViewCard = {
                  selectedBirthdayStudentForCard = bChild
                }
              )
              Spacer(modifier = Modifier.height(12.dp))
            }
          }

          // Active Child Overview Card
          PremiumCard(modifier = Modifier.testTag("child_summary_card")) {
            val isBoy = activeChild.isBoy
            val initial = activeChild.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(colors.secondaryBlueContainer),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = activeChild.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = colors.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusBadgePill(
                      text = if (isBoy) "Boy" else "Girl",
                      tone = BadgeTone.INFO
                    )
                  }
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "Class ${activeChild.classSection} · Adm ${activeChild.admissionNo} · Roll ${activeChild.rollNo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }

              Spacer(modifier = Modifier.width(8.dp))
              AttendanceBadge(
                status = if (activeChild.isPresentToday) AttendanceStatus.PRESENT else AttendanceStatus.ABSENT
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              val activeBusLabel = activeChild.vanName.ifBlank {
                vanRoutes.firstOrNull { it.id == activeChild.vanRouteId }?.displayBusName ?: activeChild.vanRouteId
              }
              val usesVan = activeChild.usesSchoolVan && activeChild.vanRouteId.isNotBlank()

              PremiumSubCard(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                containerColor = if (usesVan) colors.infoContainer else colors.subCardBackground,
                modifier = Modifier.weight(1f)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = if (usesVan) Icons.Outlined.DirectionsBus else Icons.Outlined.Person,
                    contentDescription = null,
                    tint = if (usesVan) colors.secondaryBlue else colors.textSecondary,
                    modifier = Modifier.size(15.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (usesVan) activeBusLabel.ifBlank { "School Van" } else "Private Commute",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }

              val childAttendanceList = attendanceRecords.filter { it.studentId == activeChild.id }
              val presentDaysCount = childAttendanceList.count {
                it.attendanceStatus == AttendanceStatus.PRESENT || it.attendanceStatus == AttendanceStatus.LATE
              }
              val attPct = if (childAttendanceList.isNotEmpty()) {
                (presentDaysCount.toFloat() / childAttendanceList.size) * 100f
              } else activeChild.attendanceRate

              PremiumSubCard(
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                containerColor = colors.successContainer,
                borderColor = colors.success.copy(alpha = 0.2f),
                modifier = Modifier.weight(1f)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    Icons.Outlined.CheckCircle,
                    null,
                    tint = colors.success,
                    modifier = Modifier.size(15.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (childAttendanceList.isNotEmpty()) {
                      "Monthly ${attPct.toInt()}% ($presentDaysCount/${childAttendanceList.size})"
                    } else {
                      "Attendance ${attPct.toInt()}%"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.success,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Academic Assistant Companion Card
          PremiumCard(modifier = Modifier.testTag("gemini_parent_companion_card")) {
            SectionHeader(
              title = "Academic Assistant",
              subtitle = "Insights & guided study support for ${activeChild.name}",
              icon = Icons.Outlined.AutoAwesome,
              trailing = {
                StatusBadgePill(text = "AI", tone = BadgeTone.NAVY)
              }
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PremiumSecondaryButton(
                text = "AI Advisor",
                onClick = { onRequestAcademicInsights(activeChild) },
                icon = Icons.Outlined.AutoAwesome,
                modifier = Modifier
                  .weight(1f)
                  .testTag("btn_parent_ai_insights")
              )

              PremiumPrimaryButton(
                text = "Study Tutor",
                onClick = onOpenStudyAssistant,
                icon = Icons.Outlined.Psychology,
                modifier = Modifier
                  .weight(1f)
                  .testTag("btn_parent_study_assistant")
              )
            }
          }
        }

        // Full-bleed Unified Feature Tab Bar
        val unreadMsgCount = currentUser?.let { u -> messageThreads.count { it.isUnreadFor(u.id) } } ?: 0
        PremiumScrollableTabBar(
          tabs = listOf(
            PremiumTabItem("School Van", Icons.Outlined.DirectionsBus, "tab_parent_van"),
            PremiumTabItem("Attendance", Icons.Outlined.Timeline, "tab_parent_attendance"),
            PremiumTabItem("Exams", Icons.Outlined.Assessment, "tab_parent_exams"),
            PremiumTabItem("Notices", Icons.Outlined.Campaign, "tab_parent_announcements"),
            PremiumTabItem("Contacts", Icons.Outlined.Phone, "tab_parent_contacts"),
            PremiumTabItem("Leaves", Icons.Outlined.CalendarMonth, "tab_parent_leaves"),
            PremiumTabItem("Homework", androidx.compose.material.icons.Icons.AutoMirrored.Outlined.MenuBook, "tab_parent_homework"),
            PremiumTabItem("Timetable", Icons.Outlined.Schedule, "tab_parent_timetable"),
            PremiumTabItem("Messages", androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Message, "tab_parent_messages", unreadMsgCount)
          ),
          selectedIndex = selectedFeatureTab,
          onSelectTab = { selectedFeatureTab = it }
        )

        Spacer(modifier = Modifier.height(14.dp))
      }

      // TAB 0: School Van Transport
      if (selectedFeatureTab == 0) {
        val hasAssignedVan = activeChild.usesSchoolVan && (activeChild.vanRouteId.isNotBlank() || activeChild.vanName.isNotBlank())
        val assignedVan = if (hasAssignedVan) {
          vanRoutes.firstOrNull { route ->
            (activeChild.vanRouteId.isNotBlank() && route.id.equals(activeChild.vanRouteId, ignoreCase = true)) ||
              (activeChild.vanName.isNotBlank() && (
                route.busName.equals(activeChild.vanName, ignoreCase = true) ||
                  route.displayBusName.equals(activeChild.vanName, ignoreCase = true) ||
                  route.routeNumber.equals(activeChild.vanName, ignoreCase = true)
                ))
          }
        } else null

        item {
          Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SchoolBusGoogleMap(
              student = activeChild,
              route = assignedVan,
              isAssignedToThisBus = hasAssignedVan && assignedVan != null,
              onChangeBusClick = { showChangeTransportDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            PremiumCard(modifier = Modifier.testTag("parent_bus_details_card")) {
              SectionHeader(
                title = "Daily Commute",
                subtitle = if (activeChild.usesSchoolVan) "Enrolled in JMHSS School Van" else "Private / Self Transport",
                trailing = {
                  PremiumSecondaryButton(
                    text = "Change Bus",
                    onClick = { showChangeTransportDialog = true },
                    icon = Icons.Outlined.DirectionsBus,
                    modifier = Modifier.testTag("change_bus_btn")
                  )
                }
              )

              Spacer(modifier = Modifier.height(12.dp))
              HorizontalDivider(color = colors.border)
              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Bus / Van Name", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = if (activeChild.usesSchoolVan) {
                      activeChild.vanName.ifBlank { assignedVan?.displayBusName ?: "Not Assigned" }
                    } else "Private",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Text("Pickup Stop", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = if (activeChild.usesSchoolVan) activeChild.vanStop.ifBlank { "Not Specified" } else "Home",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Text("Status", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                  Spacer(modifier = Modifier.height(2.dp))
                  val isBoarded = assignedVan?.studentsOnBoard?.contains(activeChild.name) == true
                  val statusText = when {
                    !activeChild.usesSchoolVan -> "Private"
                    assignedVan?.isArrivedAtSchool == true -> "At Campus"
                    isBoarded -> "On Board"
                    else -> "Waiting"
                  }
                  Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isBoarded || assignedVan?.isArrivedAtSchool == true) colors.success else colors.secondaryBlue
                  )
                }
              }
            }
          }
        }
      }

      // TAB 1: Weekly Attendance Visualization
      if (selectedFeatureTab == 1) {
        item {
          Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            WeeklyAttendanceTrendVisualization(
              student = activeChild,
              attendanceRecords = attendanceRecords
            )
            val childAtt = attendanceRecords.filter {
              it.studentId == activeChild.id || it.studentName.equals(activeChild.name, ignoreCase = true)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              PremiumSecondaryButton(
                text = "Export PDF",
                icon = Icons.Outlined.PictureAsPdf,
                onClick = {
                  val res = com.example.util.SchoolReportExporter.exportAttendancePdf(
                    context = context,
                    title = "${activeChild.name} (${activeChild.classSection})",
                    subtitle = "Student Attendance Summary",
                    records = childAtt
                  )
                  com.example.util.SchoolReportExporter.shareExportedFile(context, res)
                },
                modifier = Modifier.weight(1f).testTag("export_parent_attendance_pdf")
              )
              PremiumSecondaryButton(
                text = "Export CSV",
                icon = Icons.Outlined.Download,
                onClick = {
                  val res = com.example.util.SchoolReportExporter.exportAttendanceCsv(
                    context = context,
                    title = "${activeChild.name}_${activeChild.classSection}",
                    records = childAtt,
                    students = listOf(activeChild)
                  )
                  com.example.util.SchoolReportExporter.shareExportedFile(context, res)
                },
                modifier = Modifier.weight(1f).testTag("export_parent_attendance_csv")
              )
            }
          }
        }
      }

      // TAB 2: Exams & Reports
      if (selectedFeatureTab == 2) {
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            val childMarks = examMarks.filter {
              it.studentId == activeChild.id || it.studentName.equals(activeChild.name, ignoreCase = true)
            }
            D3MarksTrendChart(
              studentName = activeChild.name,
              examMarks = childMarks
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
        }

        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
              title = "Upcoming Exam Timetable",
              subtitle = "Grade ${activeChild.grade} subject assessments & rooms"
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        val displayedExams = examSchedules.filter {
          it.grade.equals(activeChild.grade, ignoreCase = true) || it.grade.equals("ALL", ignoreCase = true)
        }

        if (displayedExams.isEmpty()) {
          item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              EmptyStateCard(
                icon = Icons.Outlined.Assessment,
                title = "No Upcoming Exams Scheduled",
                description = "Exam schedules published for Grade ${activeChild.grade} will appear here."
              )
            }
          }
        }

        items(displayedExams) { exam ->
          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            PremiumCard(modifier = Modifier.testTag("exam_schedule_card")) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = exam.subject, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                  Text(
                    text = "${exam.dayName}, ${exam.examDate} · ${exam.sessionTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryBlue
                  )
                }
                StatusBadgePill(text = "${exam.maxMarks} Marks", tone = BadgeTone.NAVY)
              }
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Syllabus: ${exam.syllabusScope}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
              Text(
                text = "Room ${exam.roomNumber} · ${exam.instructions}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
              )
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(16.dp))
          Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
              title = "Progress Reports",
              subtitle = "Qualitative teacher remarks & subject scores"
            )
            Spacer(modifier = Modifier.height(10.dp))
            PremiumCard {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Icon(Icons.Outlined.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text("Academic Analysis", style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Text(
                      "Evaluation of ${activeChild.name}'s performance",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.textSecondary
                    )
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                PremiumPrimaryButton(
                  text = "Analyze",
                  onClick = { onRequestAcademicInsights(activeChild) },
                  modifier = Modifier.testTag("btn_tab2_gemini_analysis")
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        val reportsToShow = progressReports.filter {
          it.studentId == activeChild.id || it.studentName.equals(activeChild.name, ignoreCase = true)
        }

        if (reportsToShow.isEmpty()) {
          item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              EmptyStateCard(
                icon = Icons.Outlined.Assessment,
                title = "No Progress Reports Published",
                description = "Term report cards for ${activeChild.name} will appear here once finalized."
              )
            }
          }
        }

        items(reportsToShow) { report ->
          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            PremiumCard(modifier = Modifier.testTag("progress_report_card")) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = report.examName, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                  Text(
                    text = "${report.term} · ${report.reportDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                  )
                }
                StatusBadgePill(
                  text = "Grade ${report.gradeLetter} (${report.percentage}%)",
                  tone = BadgeTone.NAVY
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              PremiumSubCard(modifier = Modifier.testTag("report_qualitative_feedback")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Outlined.FormatQuote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Class Teacher Feedback",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = report.qualitativeFeedback,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textPrimary
                )
                if (report.academicStrengths.isNotBlank()) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "Strengths: ${report.academicStrengths}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.success
                  )
                }
                if (report.areasForImprovement.isNotBlank()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "Focus Areas: ${report.areasForImprovement}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.warning
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Text("Subject Breakdown", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
              Spacer(modifier = Modifier.height(6.dp))
              report.subjectMarks.forEach { (subject, mark) ->
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(text = subject, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                  Text(
                    text = "$mark / 100",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              HorizontalDivider(color = colors.border)
              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Teacher: ${report.teacherName}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary
                )
                StatusBadgePill(text = "Principal Endorsed", tone = BadgeTone.SUCCESS)
              }

              Spacer(modifier = Modifier.height(10.dp))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PremiumSecondaryButton(
                  text = "Export PDF",
                  icon = Icons.Outlined.PictureAsPdf,
                  onClick = {
                    val res = com.example.util.SchoolReportExporter.exportProgressReportPdf(context, report)
                    com.example.util.SchoolReportExporter.shareExportedFile(context, res)
                  },
                  modifier = Modifier.weight(1f).testTag("export_report_pdf_${report.id}")
                )
                PremiumSecondaryButton(
                  text = "Export CSV",
                  icon = Icons.Outlined.Download,
                  onClick = {
                    val res = com.example.util.SchoolReportExporter.exportReportCardsCsv(
                      context = context,
                      title = "${report.studentName}_${report.examName}",
                      marks = emptyList(),
                      reports = listOf(report)
                    )
                    com.example.util.SchoolReportExporter.shareExportedFile(context, res)
                  },
                  modifier = Modifier.weight(1f).testTag("export_report_csv_${report.id}")
                )
              }
            }
          }
        }
      }

      // TAB 3: Grade Notices
      if (selectedFeatureTab == 3) {
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
              title = "Grade ${activeChild.grade} Notices",
              subtitle = "Official communications from Management and Faculty"
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
        }

        val relevantAnnouncements = announcements.filter {
          it.targetGrade.equals("All", ignoreCase = true) || it.targetGrade.equals(activeChild.grade, ignoreCase = true)
        }

        if (relevantAnnouncements.isEmpty()) {
          item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              EmptyStateCard(
                icon = Icons.Outlined.Campaign,
                title = "No Grade Notices",
                description = "All announcements and circulars for Grade ${activeChild.grade} are up to date."
              )
            }
          }
        } else {
          items(relevantAnnouncements) { ann ->
            val isUrgent = ann.priority == MessagePriority.URGENT.name
            val isImportant = ann.priority == MessagePriority.IMPORTANT.name

            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
              PremiumCard(
                containerColor = if (isUrgent) colors.errorContainer else colors.cardBackground,
                borderColor = if (isUrgent) colors.error.copy(alpha = 0.45f) else colors.border,
                modifier = Modifier.testTag("grade_announcement_item_${ann.id}")
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  StatusBadgePill(
                    text = if (isUrgent) "URGENT" else if (isImportant) "IMPORTANT" else "NOTICE",
                    tone = when {
                      isUrgent -> BadgeTone.ERROR
                      isImportant -> BadgeTone.WARNING
                      else -> BadgeTone.NAVY
                    }
                  )
                  Text(text = ann.dateStr, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = ann.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = if (isUrgent) colors.error else colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = ann.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.border)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "From: ${ann.senderName} (${ann.senderRole})",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                  Text(
                    text = "Grade ${ann.targetGrade}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                  )
                }
              }
            }
          }
        }
      }

      // TAB 4: Staff Contacts
      if (selectedFeatureTab == 4) {
        val studentClass = activeChild.classSection
        val studentGrade = activeChild.grade
        val gradeRegex = Regex("(^|[^0-9A-Za-z])${Regex.escape(studentGrade)}([^0-9A-Za-z]|$)", RegexOption.IGNORE_CASE)

        val studentTeachers = staffContacts.filter { contact ->
          contact.role == UserRole.TEACHER && (
            contact.assignedClass.contains(studentClass, ignoreCase = true) ||
              gradeRegex.containsMatchIn(contact.assignedClass) ||
              gradeRegex.containsMatchIn(contact.subjects)
            )
        }
        val adminContacts = staffContacts.filter { it !in studentTeachers }

        item {
          Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            PremiumRoleHeader(
              title = "Faculty for ${activeChild.name}",
              subtitle = "Class $studentClass · Call, SMS, or email teachers directly",
              roleLabel = "Staff Directory",
              icon = Icons.Outlined.School
            )
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(
              title = "Class & Subject Teachers (${studentTeachers.size})"
            )
            Spacer(modifier = Modifier.height(8.dp))
          }
        }

        if (studentTeachers.isEmpty()) {
          item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              EmptyStateCard(
                icon = Icons.Outlined.School,
                title = "No Teachers Registered for $studentClass",
                description = "Registered Class and Subject teachers will appear here."
              )
            }
          }
        }

        items(studentTeachers) { contact ->
          val isClassTeacher = contact.isPrimaryClassTeacher || contact.assignedClass.contains(studentClass, ignoreCase = true)
          Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
            PremiumCard(
              borderColor = if (isClassTeacher) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else colors.border,
              modifier = Modifier.testTag("staff_contact_card_${contact.id}")
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Box(
                    modifier = Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(colors.secondaryBlueContainer),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.School,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(text = contact.name, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Text(text = contact.designation, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgePill(
                  text = if (isClassTeacher) "Class Teacher" else "Subject Teacher",
                  tone = if (isClassTeacher) BadgeTone.NAVY else BadgeTone.INFO
                )
              }

              if (contact.subjects.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  StatusBadgePill(text = contact.subjects, tone = BadgeTone.NEUTRAL)
                  StatusBadgePill(text = "Class ${contact.assignedClass}", tone = BadgeTone.NEUTRAL)
                }
              }

              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Hours: ${contact.availableTime}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
              )
              if (contact.email.isNotBlank()) {
                Text(
                  text = "Email: ${contact.email}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                PremiumPrimaryButton(
                  text = "Call",
                  onClick = {
                    try {
                      val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}"))
                      context.startActivity(intent)
                    } catch (e: Exception) {
                      Toast.makeText(context, "Call: ${contact.phone}", Toast.LENGTH_SHORT).show()
                    }
                  },
                  icon = Icons.Outlined.Phone,
                  containerColor = colors.success,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("call_staff_${contact.id}")
                )

                PremiumSecondaryButton(
                  text = "SMS",
                  onClick = {
                    try {
                      val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:${contact.phone}"))
                      context.startActivity(intent)
                    } catch (e: Exception) {
                      Toast.makeText(context, "SMS: ${contact.phone}", Toast.LENGTH_SHORT).show()
                    }
                  },
                  icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.Message,
                  modifier = Modifier
                    .weight(1f)
                    .testTag("sms_staff_${contact.id}")
                )

                if (contact.email.isNotBlank()) {
                  PremiumSecondaryButton(
                    text = "Email",
                    onClick = {
                      try {
                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                          data = Uri.parse("mailto:${contact.email}")
                          putExtra(Intent.EXTRA_SUBJECT, "Regarding ${activeChild.name} (Class ${activeChild.classSection})")
                        }
                        context.startActivity(emailIntent)
                      } catch (e: Exception) {
                        Toast.makeText(context, "Email: ${contact.email}", Toast.LENGTH_SHORT).show()
                      }
                    },
                    icon = Icons.Outlined.Email,
                    contentColor = colors.textPrimary,
                    modifier = Modifier
                      .weight(1f)
                      .testTag("email_staff_${contact.id}")
                  )
                }
              }
            }
          }
        }

        if (adminContacts.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(14.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              SectionHeader(title = "Administration & Leadership")
            }
            Spacer(modifier = Modifier.height(8.dp))
          }

          items(adminContacts) { contact ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
              PremiumCard(modifier = Modifier.testTag("staff_contact_card_${contact.id}")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(colors.subCardBackground),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = when (contact.role) {
                        UserRole.PRINCIPAL, UserRole.CORRESPONDENT -> Icons.Outlined.Security
                        UserRole.DRIVER -> Icons.Outlined.DirectionsBus
                        else -> Icons.Outlined.Person
                      },
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(text = contact.name, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    Text(text = contact.designation, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                  }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Hours: ${contact.availableTime}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                PremiumPrimaryButton(
                  text = "Call Office",
                  onClick = {
                    try {
                      val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}"))
                      context.startActivity(intent)
                    } catch (e: Exception) {
                      Toast.makeText(context, "Call: ${contact.phone}", Toast.LENGTH_SHORT).show()
                    }
                  },
                  icon = Icons.Outlined.Phone,
                  containerColor = colors.success,
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("call_admin_${contact.id}")
                )
              }
            }
          }
        }
      }

      // TAB 5: Leaves Management
      if (selectedFeatureTab == 5) {
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
              title = "Leave Applications",
              subtitle = "Two-tier approval: Teacher → Principal",
              trailing = {
                PremiumPrimaryButton(
                  text = "Apply",
                  onClick = { showLeaveDialog = true },
                  icon = Icons.Outlined.Add,
                  modifier = Modifier.testTag("apply_leave_btn")
                )
              }
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
        }

        val childLeaves = leaves.filter { it.studentId == activeChild.id }
        if (childLeaves.isEmpty()) {
          item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              EmptyStateCard(
                icon = Icons.Outlined.CalendarMonth,
                title = "No Leave Applications",
                description = "Submitted leave requests for ${activeChild.name} will appear here."
              )
            }
          }
        } else {
          items(childLeaves) { leave ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
              PremiumCard(modifier = Modifier.testTag("leave_item_${leave.id}")) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "${leave.startDate} to ${leave.endDate}",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary
                  )
                  LeaveStatusBadge(status = leave.leaveStatus)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "Reason: ${leave.reason}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textPrimary
                )
                if (leave.teacherRemarks.isNotBlank()) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "Teacher Note: ${leave.teacherRemarks}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryBlue
                  )
                }
                if (leave.principalRemarks.isNotBlank()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "Principal Note: ${leave.principalRemarks}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                }
              }
            }
          }
        }
      }

      // TAB 6: Class Homework
      if (selectedFeatureTab == 6) {
        val childHomework = homework.filter { hw ->
          hw.isForClass(activeChild.classSection) || hw.isForClass(activeChild.grade)
        }
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            SectionHeader(
              title = "${activeChild.name}'s Homework",
              subtitle = "Class ${activeChild.classSection} · Assigned by Subject Faculty",
              icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.MenuBook
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
        }

        if (childHomework.isEmpty()) {
          item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
              EmptyStateCard(
                icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.MenuBook,
                title = "No Homework Assigned",
                description = "All homework tasks for Class ${activeChild.classSection} are up to date."
              )
            }
          }
        } else {
          items(childHomework) { hw ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
              PremiumCard(modifier = Modifier.testTag("child_homework_${hw.id}")) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = hw.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  StatusBadgePill(text = "Due ${hw.dueDate}", tone = BadgeTone.NAVY)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "${hw.subject} · ${hw.teacherName}",
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.secondaryBlue
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = hw.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textPrimary
                )

                if (hw.aiGeneratedAssistance.isNotBlank()) {
                  Spacer(modifier = Modifier.height(10.dp))
                  PremiumSubCard(
                    containerColor = colors.successContainer,
                    borderColor = colors.success.copy(alpha = 0.25f)
                  ) {
                    Row(verticalAlignment = Alignment.Top) {
                      Icon(
                        Icons.Outlined.AutoAwesome,
                        null,
                        tint = colors.success,
                        modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = "Study Guide: ${hw.aiGeneratedAssistance}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.success
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // TAB 7: Class Timetable & Period Schedule
      if (selectedFeatureTab == 7) {
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            com.example.ui.components.TimetableScheduleView(
              entries = timetableEntries,
              availableClasses = children.map { it.classSection }.distinct(),
              initialClassSection = activeChild.classSection,
              canEdit = false
            )
          }
        }
      }

      // TAB 8: Parent-Teacher Direct Messaging
      if (selectedFeatureTab == 8) {
        item {
          Box(modifier = Modifier.padding(horizontal = 16.dp)) {
            val effectiveUser = currentUser ?: com.example.data.model.UserProfile(
              id = "parent-local",
              name = activeChild.parentName.ifBlank { "Parent" },
              role = com.example.data.model.UserRole.PARENT.name
            )
            val contactOptions = staffContacts.map { sc ->
              com.example.ui.components.MessageContactOption(
                uid = sc.id,
                name = sc.name,
                role = sc.role.name,
                subtitle = sc.assignedClass.ifBlank { sc.subjects },
                studentName = activeChild.name,
                classSection = activeChild.classSection
              )
            }
            com.example.ui.components.DirectMessagingView(
              currentUser = effectiveUser,
              threads = messageThreads,
              messagesByThread = messagesByThread,
              contacts = contactOptions,
              onStartThread = { contact, subject, msg ->
                onStartDirectMessageThread(contact.uid, contact.name, contact.role, subject, contact.studentName, contact.classSection, msg)
              },
              onSendMessage = onSendDirectMessage,
              onMarkThreadRead = onMarkThreadRead
            )
          }
        }
      }
    }

    if (showLeaveDialog) {
      ApplyLeaveDialog(
        student = activeChild,
        onDismiss = { showLeaveDialog = false },
        onSubmit = { startDate, endDate, reason ->
          onSubmitLeave(activeChild, startDate, endDate, reason)
          showLeaveDialog = false
        },
        onDraftWithAi = onDraftLeaveWithAi
      )
    }

    if (showChangeTransportDialog) {
      ChangeStudentTransportDialog(
        student = activeChild,
        vanRoutes = vanRoutes,
        activeBusNames = activeBusNames,
        onDismiss = { showChangeTransportDialog = false },
        onSave = { usesVan, vanName, vanStop ->
          onUpdateStudentTransport(activeChild.id, usesVan, vanName, vanStop)
          showChangeTransportDialog = false
        }
      )
    }

    selectedBirthdayStudentForCard?.let { student ->
      BirthdayGreetingCardDialog(
        student = student,
        onDismiss = { selectedBirthdayStudentForCard = null }
      )
    }
  }
}

@Composable
fun ChangeStudentTransportDialog(
  student: Student,
  vanRoutes: List<VanRoute>,
  activeBusNames: List<String> = emptyList(),
  onDismiss: () -> Unit,
  onSave: (usesVan: Boolean, vanName: String, vanStop: String) -> Unit
) {
  val colors = MaterialTheme.appColors
  var usesSchoolVan by remember { mutableStateOf(student.usesSchoolVan) }
  var vanName by remember { mutableStateOf(student.vanName) }
  var vanStop by remember { mutableStateOf(student.vanStop) }
  val fieldColors = premiumOutlinedTextFieldColors()

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
      border = BorderStroke(1.dp, colors.border),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("change_transport_dialog")
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        DialogHeader(
          title = "Update Commute Details",
          subtitle = "${student.name} · Class ${student.classSection}",
          icon = Icons.Outlined.DirectionsBus,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "Mode of Commute", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          PremiumChip(
            label = "School Van",
            selected = usesSchoolVan,
            onClick = { usesSchoolVan = true },
            icon = Icons.Outlined.DirectionsBus,
            modifier = Modifier
              .weight(1f)
              .testTag("dialog_transport_van")
          )
          PremiumChip(
            label = "Private",
            selected = !usesSchoolVan,
            onClick = { usesSchoolVan = false },
            icon = Icons.Outlined.DirectionsCar,
            modifier = Modifier
              .weight(1f)
              .testTag("dialog_transport_private")
          )
        }

        if (usesSchoolVan) {
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedTextField(
            value = vanName,
            onValueChange = { vanName = it },
            label = { Text("School Van Name or Number *") },
            placeholder = { Text("e.g. Van 1, Van 4, or 12B") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dialog_van_name_input")
          )

          val combinedBuses = (activeBusNames + vanRoutes.map { it.busName.ifBlank { it.routeNumber } }).filter { it.isNotBlank() }.distinct()
          if (combinedBuses.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Quick Select Van Name",
              style = MaterialTheme.typography.labelMedium,
              color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              combinedBuses.forEach { vOpt ->
                PremiumChip(
                  label = vOpt,
                  selected = vanName.equals(vOpt, ignoreCase = true),
                  onClick = { vanName = vOpt }
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = vanStop,
            onValueChange = { vanStop = it },
            label = { Text("Pickup Stop Location (Optional)") },
            placeholder = { Text("e.g. Arulpuram Bus Stop, Palladam Road") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("dialog_van_stop_input")
          )
        } else {
          Spacer(modifier = Modifier.height(12.dp))
          PremiumSubCard {
            Text(
              text = "Child will be set to Private Commute. Bus GPS tracking and fleet notifications will be disabled for this student.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) {
            Text("Cancel", color = colors.textSecondary)
          }
          Spacer(modifier = Modifier.width(8.dp))
          PremiumPrimaryButton(
            text = "Save Transport",
            onClick = { onSave(usesSchoolVan, vanName.trim(), vanStop.trim()) },
            modifier = Modifier.testTag("save_transport_btn")
          )
        }
      }
    }
  }
}

@Composable
fun ApplyLeaveDialog(
  student: Student,
  onDismiss: () -> Unit,
  onSubmit: (startDate: String, endDate: String, reason: String) -> Unit,
  onDraftWithAi: (student: Student, roughReason: String, startDate: String, endDate: String, onResult: (String) -> Unit) -> Unit = { _, _, _, _, _ -> }
) {
  val colors = MaterialTheme.appColors
  val todayFormatted = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()) }
  var startDate by remember { mutableStateOf(todayFormatted) }
  var endDate by remember { mutableStateOf(todayFormatted) }
  var reason by remember { mutableStateOf("") }
  var isDraftingWithAi by remember { mutableStateOf(false) }
  val fieldColors = premiumOutlinedTextFieldColors()

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
      border = BorderStroke(1.dp, colors.border),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("apply_leave_dialog")
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        DialogHeader(
          title = "Apply Student Leave",
          subtitle = "${student.name} · Class ${student.classSection}",
          icon = Icons.Outlined.CalendarMonth,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = startDate,
          onValueChange = { startDate = it },
          label = { Text("From Date") },
          leadingIcon = { Icon(Icons.Outlined.DateRange, null, tint = MaterialTheme.colorScheme.primary) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("leave_from_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = endDate,
          onValueChange = { endDate = it },
          label = { Text("To Date") },
          leadingIcon = { Icon(Icons.Outlined.DateRange, null, tint = MaterialTheme.colorScheme.primary) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("leave_to_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = reason,
          onValueChange = { reason = it },
          label = { Text("Reason for Leave") },
          placeholder = { Text("e.g. Fever, Family function, Dental appointment") },
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("leave_reason_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Need a formal note?",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
          )
          TextButton(
            onClick = {
              isDraftingWithAi = true
              onDraftWithAi(student, reason, startDate, endDate) { drafted ->
                reason = drafted
                isDraftingWithAi = false
              }
            },
            enabled = !isDraftingWithAi,
            modifier = Modifier.testTag("btn_draft_leave_ai")
          ) {
            if (isDraftingWithAi) {
              CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Drafting...", style = MaterialTheme.typography.labelMedium)
            } else {
              Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Draft with AI", style = MaterialTheme.typography.labelMedium)
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) {
            Text("Cancel", color = colors.textSecondary)
          }
          Spacer(modifier = Modifier.width(8.dp))
          PremiumPrimaryButton(
            text = "Submit to Teacher",
            onClick = { onSubmit(startDate, endDate, reason) },
            enabled = reason.isNotBlank(),
            modifier = Modifier.testTag("submit_leave_btn")
          )
        }
      }
    }
  }
}
