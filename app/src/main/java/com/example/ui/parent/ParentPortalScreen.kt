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
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.DigitalProgressReport
import com.example.data.model.ExamMark
import com.example.data.model.ExamScheduleItem
import com.example.data.model.GradeAnnouncement
import com.example.data.model.LeaveApplication
import com.example.data.model.MessagePriority
import com.example.data.model.SchoolNotice
import com.example.data.model.StaffContact
import com.example.data.model.Student
import com.example.data.model.UserRole
import com.example.data.model.VanRoute
import com.example.ui.components.AttendanceBadge
import com.example.ui.components.BirthdayCelebrationCard
import com.example.ui.components.BirthdayGreetingCardDialog
import com.example.ui.components.CelebratoryBirthdayBanner
import com.example.ui.components.LeaveStatusBadge
import com.example.ui.components.SchoolVanInteractiveMap
import com.example.ui.components.WeeklyAttendanceTrendVisualization
import com.example.ui.components.D3MarksTrendChart
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusPendingAmber
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen
import com.example.ui.theme.StatusVanActive
import com.example.ui.theme.StatusVanActiveBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParentPortalScreen(
  children: List<Student>,
  vanRoutes: List<VanRoute>,
  examMarks: List<ExamMark>,
  leaves: List<LeaveApplication>,
  notices: List<SchoolNotice>,
  homework: List<com.example.data.model.HomeworkAssignment> = emptyList(),
  progressReports: List<DigitalProgressReport> = emptyList(),
  examSchedules: List<ExamScheduleItem> = emptyList(),

  announcements: List<GradeAnnouncement> = emptyList(),
  staffContacts: List<StaffContact> = emptyList(),
  attendanceRecords: List<AttendanceRecord> = emptyList(),
  onSubmitLeave: (student: Student, startDate: String, endDate: String, reason: String) -> Unit,
  onSimulateVanProgress: (routeId: String) -> Unit,
  onSendBirthdayPush: (student: Student) -> Boolean = { false },
  onTriggerGeofenceTestPush: (routeId: String, studentId: String) -> Unit = { _, _ -> },
  onSimulateBusApproaching: (routeId: String, stopName: String) -> Unit = { _, _ -> },
  onRequestAcademicInsights: (student: Student) -> Unit = {},
  onOpenStudyAssistant: () -> Unit = {},
  onDraftLeaveWithAi: (student: Student, roughReason: String, startDate: String, endDate: String, onResult: (String) -> Unit) -> Unit = { _, _, _, _, _ -> },
  onUpdateStudentTransport: (studentId: String, usesVan: Boolean, vanName: String, vanStop: String) -> Unit = { _, _, _, _ -> },
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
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
        color = SchoolMaroonPrimary.copy(alpha = 0.08f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Enrolled Children (${children.size})",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text(
              text = "Tap child to switch",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
          ) {
            children.forEachIndexed { index, child ->
              val isSelected = index == selectedChildIndex
              val isBoy = child.isBoy
              val genderColor = if (isBoy) Color(0xFF0284C7) else Color(0xFFDB2777)
              val genderBg = if (isBoy) Color(0xFFE0F2FE) else Color(0xFFFCE7F3)

              Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.surface,
                shadowElevation = if (isSelected) 4.dp else 1.dp,
                border = if (!isSelected) BorderStroke(1.dp, Color(0xFFE2E8F0)) else null,
                modifier = Modifier
                  .clip(RoundedCornerShape(20.dp))
                  .clickable { selectedChildIndex = index }
                  .testTag("child_tab_$index")
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(28.dp)
                      .clip(CircleShape)
                      .background(if (isSelected) GoldContainer else genderBg),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(text = if (isBoy) "👦" else "👧", fontSize = 14.sp)
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        text = child.name,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isSelected) Color.White.copy(alpha = 0.2f) else genderBg
                      ) {
                        Text(
                          text = if (isBoy) "Boy" else "Girl",
                          fontSize = 9.sp,
                          fontWeight = FontWeight.Bold,
                          color = if (isSelected) Color.White else genderColor,
                          modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                      }
                    }
                    Text(
                      text = "Class ${child.classSection} • Roll ${child.rollNo}",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    if (activeChild == null) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No linked children found. Please contact school office with admission number.")
      }
      return
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      item {
        Spacer(modifier = Modifier.height(10.dp))

        // Birthday Celebration Banner (Prominently featured on Home Screen)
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
                Toast.makeText(context, "Birthday alert triggered for ${bChild.name}! 🎉", Toast.LENGTH_SHORT).show()
              },
              onViewCard = {
                selectedBirthdayStudentForCard = bChild
              }
            )
            Spacer(modifier = Modifier.height(10.dp))
          }
        }

        // Active Child Overview Card
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth().testTag("child_summary_card")
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            val isBoy = activeChild.isBoy
            val genderBg = if (isBoy) Color(0xFFE0F2FE) else Color(0xFFFCE7F3)
            val genderColor = if (isBoy) Color(0xFF0369A1) else Color(0xFFBE185D)

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(genderBg),
                  contentAlignment = Alignment.Center
                ) {
                  Text(text = if (isBoy) "👦" else "👧", fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = activeChild.name,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(shape = RoundedCornerShape(6.dp), color = genderBg) {
                      Text(
                        text = if (isBoy) "Boy" else "Girl",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = genderColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }
                  Text(
                    text = "Adm: ${activeChild.admissionNo} • Roll: ${activeChild.rollNo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = "Class ${activeChild.classSection}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = SchoolMaroonPrimary
                  )
                }
              }

              AttendanceBadge(status = if (activeChild.isPresentToday) AttendanceStatus.PRESENT else AttendanceStatus.ABSENT)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Transport & Attendance Pill
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (activeChild.vanRouteId.isNotBlank()) StatusVanActiveBg else Color(0xFFF1F5F9),
                modifier = Modifier.weight(1f)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = if (activeChild.vanRouteId.isNotBlank()) Icons.Default.DirectionsBus else Icons.Default.Person,
                    contentDescription = null,
                    tint = if (activeChild.vanRouteId.isNotBlank()) StatusVanActive else Color(0xFF475569),
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = if (activeChild.vanRouteId.isNotBlank()) "Van Route 04" else "Private Commute",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(8.dp),
                color = StatusPresentBg,
                modifier = Modifier.weight(1f)
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(Icons.Default.CheckCircle, null, tint = StatusPresentGreen, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "Weekly: 100% (5/5)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StatusPresentGreen,
                    maxLines = 1
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Gemini AI Academic Companion Card
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = SchoolMaroonPrimary.copy(alpha = 0.05f)),
          border = BorderStroke(1.dp, SchoolMaroonPrimary.copy(alpha = 0.2f)),
          modifier = Modifier.fillMaxWidth().testTag("gemini_parent_companion_card")
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E7FF)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF4338CA),
                    modifier = Modifier.size(18.dp)
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = "Gemini AI Academic Assistant",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = SchoolMaroonPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(shape = RoundedCornerShape(6.dp), color = GoldContainer) {
                      Text(
                        text = "NEW ✨",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = SchoolMaroonDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }
                  Text(
                    text = "Personalized insights & study tutor for ${activeChild.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(
                onClick = { onRequestAcademicInsights(activeChild) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SchoolMaroonPrimary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SchoolMaroonPrimary),
                modifier = Modifier.weight(1f).testTag("btn_parent_ai_insights")
              ) {
                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("AI Advisor", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }

              Button(
                onClick = onOpenStudyAssistant,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                modifier = Modifier.weight(1f).testTag("btn_parent_study_assistant")
              ) {
                Icon(Icons.Default.Psychology, null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Study Tutor 🤖", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 6 Accessible Feature Tabs
        ScrollableTabRow(
          selectedTabIndex = selectedFeatureTab,
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = SchoolMaroonPrimary,
          edgePadding = 0.dp,
          modifier = Modifier.clip(RoundedCornerShape(12.dp)).fillMaxWidth()
        ) {
          Tab(
            selected = selectedFeatureTab == 0,
            onClick = { selectedFeatureTab = 0 },
            text = { Text("School Van", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.DirectionsBus, null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("tab_parent_van")
          )
          Tab(
            selected = selectedFeatureTab == 1,
            onClick = { selectedFeatureTab = 1 },
            text = { Text("Attendance", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.Timeline, null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("tab_parent_attendance")
          )
          Tab(
            selected = selectedFeatureTab == 2,
            onClick = { selectedFeatureTab = 2 },
            text = { Text("Exams & Reports", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.Assessment, null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("tab_parent_exams")
          )
          Tab(
            selected = selectedFeatureTab == 3,
            onClick = { selectedFeatureTab = 3 },
            text = { Text("Urgent Notices", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.Campaign, null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("tab_parent_announcements")
          )
          Tab(
            selected = selectedFeatureTab == 4,
            onClick = { selectedFeatureTab = 4 },
            text = { Text("Staff Contacts", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("tab_parent_contacts")
          )
          Tab(
            selected = selectedFeatureTab == 5,
            onClick = { selectedFeatureTab = 5 },
            text = { Text("Leaves", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("tab_parent_leaves")
          )
          Tab(
            selected = selectedFeatureTab == 6,
            onClick = { selectedFeatureTab = 6 },
            text = { Text("Homework", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            icon = { Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(16.dp)) },
            modifier = Modifier.testTag("tab_parent_homework")
          )
        }


        Spacer(modifier = Modifier.height(14.dp))
      }

      // TAB 0: School Van Transport with Real-Time Google Maps Tracking & Privacy Gate
      if (selectedFeatureTab == 0) {
        val hasAssignedVan = activeChild.usesSchoolVan && activeChild.vanRouteId.isNotBlank()
        val assignedVan = if (hasAssignedVan) {
          vanRoutes.firstOrNull { it.id == activeChild.vanRouteId || it.busName.equals(activeChild.vanName, ignoreCase = true) }
            ?: vanRoutes.firstOrNull { it.id == activeChild.vanRouteId }
            ?: vanRoutes.firstOrNull()
        } else null

        item {
          // Real-Time Google Maps School Bus Tracker with strict privacy gate
          com.example.ui.components.SchoolBusGoogleMap(
            student = activeChild,
            route = assignedVan,
            isAssignedToThisBus = hasAssignedVan && assignedVan != null,
            onChangeBusClick = { showChangeTransportDialog = true },
            onSimulateProgress = {
              assignedVan?.let { onSimulateVanProgress(it.id) }
            }
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Transport Details & Parent Change Bus Action Card
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth().testTag("parent_bus_details_card")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(
                    text = "Daily Commute Configuration",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                  Text(
                    text = if (activeChild.usesSchoolVan) "Enrolled in JMHSS School Van Fleet" else "Private / Self Transport",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }

                Button(
                  onClick = { showChangeTransportDialog = true },
                  colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.testTag("change_bus_btn")
                ) {
                  Icon(Icons.Default.DirectionsBus, null, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Change Bus", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              }

              Spacer(modifier = Modifier.height(10.dp))
              Divider(color = Color(0xFFF1F5F9))
              Spacer(modifier = Modifier.height(8.dp))

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Bus / Van Name", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(
                    text = if (activeChild.usesSchoolVan) activeChild.vanName.ifBlank { assignedVan?.displayBusName ?: "Van 01" } else "N/A (Private)",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (activeChild.usesSchoolVan) SchoolMaroonPrimary else Color(0xFF475569)
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Text("Designated Pickup Stop", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(
                    text = if (activeChild.usesSchoolVan) activeChild.vanStop.ifBlank { "Arulpuram Bus Stop" } else "Home Pickup",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                  )
                }

                Column(modifier = Modifier.weight(1f)) {
                  Text("Boarding Status", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  val isBoarded = assignedVan?.studentsOnBoard?.contains(activeChild.name) == true
                  Text(
                    text = if (!activeChild.usesSchoolVan) "Private" else if (assignedVan?.isArrivedAtSchool == true) "At Campus" else if (isBoarded) "On-Board 🚌" else "Waiting",
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontWeight = FontWeight.Bold,
                      color = if (isBoarded || assignedVan?.isArrivedAtSchool == true) StatusPresentGreen else StatusVanActive
                    )
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(24.dp))
        }
      }

      // TAB 1: Weekly Attendance Visualization
      if (selectedFeatureTab == 1) {
        item {
          WeeklyAttendanceTrendVisualization(
            student = activeChild,
            attendanceRecords = attendanceRecords
          )
          Spacer(modifier = Modifier.height(24.dp))
        }
      }

      // TAB 2: Visual Trend Chart (D3.js) & Upcoming Exam Schedules & Reports
      if (selectedFeatureTab == 2) {
        item {
          val childMarks = examMarks.filter {
            it.studentId == activeChild.id || it.studentName.equals(activeChild.name, ignoreCase = true)
          }
          D3MarksTrendChart(
            studentName = activeChild.name,
            examMarks = childMarks,
            modifier = Modifier.padding(bottom = 16.dp)
          )
        }

        item {
          Text(
            text = "Upcoming Exam Timetable (From Firestore)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          Text(
            text = "Grade ${activeChild.grade} scheduled subject assessments & room allocations:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(8.dp))
        }

        val childExams = examSchedules.filter { it.grade.equals(activeChild.grade, ignoreCase = true) }
        val displayedExams = if (childExams.isNotEmpty()) childExams else examSchedules.take(4)

        items(displayedExams) { exam ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("exam_schedule_card")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(text = exam.subject, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                  Text(text = "${exam.dayName}, ${exam.examDate} • ${exam.sessionTime}", style = MaterialTheme.typography.bodySmall, color = SchoolMaroonPrimary)
                }
                Surface(shape = RoundedCornerShape(8.dp), color = GoldContainer) {
                  Text(
                    text = "${exam.maxMarks} Marks",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonDark,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(text = "Syllabus: ${exam.syllabusScope}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(text = "Room: ${exam.roomNumber} • ${exam.instructions}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(18.dp))
          Text(
            text = "Digital Progress Reports & Teacher Remarks",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          Text(
            text = "Qualitative feedback alongside official marks stored in Firestore:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(8.dp))

          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolMaroonPrimary.copy(alpha = 0.05f)),
            border = BorderStroke(1.dp, SchoolMaroonPrimary.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.AutoAwesome, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text("Gemini Academic Analysis", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
                  Text("AI evaluation of ${activeChild.name}'s performance", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
              Button(
                onClick = { onRequestAcademicInsights(activeChild) },
                colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("btn_tab2_gemini_analysis")
              ) {
                Text("Analyze ✨", fontSize = 11.sp)
              }
            }
          }
        }

        val childReports = progressReports.filter { it.studentId == activeChild.id || it.studentName == activeChild.name }
        val reportsToShow = if (childReports.isNotEmpty()) childReports else progressReports.take(1)

        items(reportsToShow) { report ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("progress_report_card")
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(text = report.examName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
                  Text(text = "${report.term} • Published ${report.reportDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(10.dp), color = GoldContainer) {
                  Text(
                    text = "Grade ${report.gradeLetter} (${report.percentage}%)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = SchoolMaroonDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Qualitative Feedback Card
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = SchoolMaroonPrimary.copy(alpha = 0.05f),
                border = BorderStroke(1.dp, SchoolMaroonPrimary.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth().testTag("report_qualitative_feedback")
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FormatQuote, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Class Teacher Qualitative Feedback",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = SchoolMaroonPrimary
                    )
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = report.qualitativeFeedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  if (report.academicStrengths.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = "⭐ Key Strengths: ${report.academicStrengths}",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = StatusPresentGreen
                    )
                  }
                  if (report.areasForImprovement.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "🎯 Growth Areas: ${report.areasForImprovement}",
                      style = MaterialTheme.typography.labelSmall,
                      color = StatusPendingAmber
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Subject marks list
              Text("Subject Assessment Breakdown:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
              Spacer(modifier = Modifier.height(6.dp))
              report.subjectMarks.forEach { (subject, mark) ->
                Row(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(text = subject, style = MaterialTheme.typography.bodySmall)
                  Text(text = "$mark / 100", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                }
              }

              Spacer(modifier = Modifier.height(8.dp))
              Divider(color = Color(0xFFF1F5F9))
              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = "Teacher: ${report.teacherName}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                Text(text = "Principal Endorsed ✓", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StatusPresentGreen)
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 3: Internal Messaging & Urgent Grade Notices
      if (selectedFeatureTab == 3) {
        item {
          Text(
            text = "Grade ${activeChild.grade} Secure Announcements & Urgent Notices",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          Text(
            text = "Official communications broadcasted by Management and Faculty:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(8.dp))
        }

        val relevantAnnouncements = announcements.filter {
          it.targetGrade.equals("All", ignoreCase = true) || it.targetGrade.equals(activeChild.grade, ignoreCase = true)
        }

        if (relevantAnnouncements.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No grade notices at this moment. Everything is up to date!")
              }
            }
          }
        } else {
          items(relevantAnnouncements) { ann ->
            val isUrgent = ann.priority == MessagePriority.URGENT.name
            val isImportant = ann.priority == MessagePriority.IMPORTANT.name

            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isUrgent) Color(0xFFFEF2F2) else MaterialTheme.colorScheme.surface
              ),
              border = BorderStroke(1.dp, if (isUrgent) StatusAbsentRed else Color(0xFFE2E8F0)),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).testTag("grade_announcement_item_${ann.id}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                      isUrgent -> StatusAbsentRed
                      isImportant -> GoldContainer
                      else -> SchoolMaroonContainer
                    }
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      if (isUrgent) {
                        Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                      }
                      Text(
                        text = if (isUrgent) "URGENT NOTICE" else if (isImportant) "IMPORTANT" else "ANNOUNCEMENT",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = when {
                          isUrgent -> Color.White
                          isImportant -> SchoolMaroonDark
                          else -> SchoolMaroonPrimary
                        }
                      )
                    }
                  }

                  Text(text = ann.dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = ann.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (isUrgent) StatusAbsentRed else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = ann.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(10.dp))
                Divider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "From: ${ann.senderName} (${ann.senderRole})",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF64748B)
                  )
                  Text(
                    text = "Target: Grade ${ann.targetGrade}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 4: Staff Directory (Principal, Class Teacher, Subject Teachers, Office, Driver)
      if (selectedFeatureTab == 4) {
        val studentClass = activeChild.classSection
        val studentGrade = activeChild.grade

        val studentTeachers = staffContacts.filter { contact ->
          contact.role == UserRole.TEACHER && (
            contact.isPrimaryClassTeacher ||
            contact.assignedClass.contains(studentClass, ignoreCase = true) ||
            contact.assignedClass.contains(studentGrade, ignoreCase = true) ||
            contact.assignedClass.contains("10", ignoreCase = true)
          )
        }.ifEmpty {
          staffContacts.filter { it.role == UserRole.TEACHER }
        }

        val adminContacts = staffContacts.filter { it !in studentTeachers }

        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolMaroonPrimary.copy(alpha = 0.05f)),
            border = BorderStroke(1.dp, SchoolMaroonPrimary.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(SchoolMaroonPrimary),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.size(24.dp))
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "Faculty for ${activeChild.name} (${studentClass})",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = SchoolMaroonPrimary
                )
                Text(
                  text = "Direct tap-to-call, email, and consult your child's Class & Subject Teachers:",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        item {
          Text(
            text = "👨‍🏫 Dedicated Class & Subject Teachers (${studentTeachers.size})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))
        }

        items(studentTeachers) { contact ->
          val isClassTeacher = contact.isPrimaryClassTeacher || contact.assignedClass.contains(studentClass, ignoreCase = true)
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.5.dp, if (isClassTeacher) SchoolMaroonPrimary else Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("staff_contact_card_${contact.id}")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Box(
                    modifier = Modifier
                      .size(44.dp)
                      .clip(CircleShape)
                      .background(SchoolMaroonPrimary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.School,
                      contentDescription = null,
                      tint = SchoolMaroonPrimary,
                      modifier = Modifier.size(22.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(text = contact.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(text = contact.designation, style = MaterialTheme.typography.labelSmall, color = SchoolMaroonPrimary)
                  }
                }

                if (isClassTeacher) {
                  Surface(shape = RoundedCornerShape(8.dp), color = GoldContainer) {
                    Text(
                      text = "Class Teacher ⭐",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = SchoolMaroonDark,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                } else {
                  Surface(shape = RoundedCornerShape(8.dp), color = SchoolMaroonPrimary.copy(alpha = 0.08f)) {
                    Text(
                      text = "Subject Teacher 📚",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = SchoolMaroonPrimary,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              if (contact.subjects.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF1F5F9)) {
                    Text(
                      text = "Subject: ${contact.subjects}",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color(0xFF334155),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF1F5F9)) {
                    Text(
                      text = "Class: ${contact.assignedClass}",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF64748B),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
              }

              Text(
                text = "Consultation Hours: ${contact.availableTime}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B)
              )
              if (contact.email.isNotBlank()) {
                Text(
                  text = "Email: ${contact.email}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF64748B)
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Action buttons (Call, SMS, Email)
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Button(
                  onClick = {
                    try {
                      val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}"))
                      context.startActivity(intent)
                    } catch (e: Exception) {
                      Toast.makeText(context, "Call: ${contact.phone}", Toast.LENGTH_SHORT).show()
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = StatusPresentGreen),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.weight(1f).testTag("call_staff_${contact.id}")
                ) {
                  Icon(Icons.Default.Phone, null, modifier = Modifier.size(15.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Call", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                  onClick = {
                    try {
                      val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:${contact.phone}"))
                      context.startActivity(intent)
                    } catch (e: Exception) {
                      Toast.makeText(context, "SMS: ${contact.phone}", Toast.LENGTH_SHORT).show()
                    }
                  },
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, SchoolMaroonPrimary),
                  modifier = Modifier.weight(1f).testTag("sms_staff_${contact.id}")
                ) {
                  Icon(Icons.Default.Message, null, modifier = Modifier.size(15.dp), tint = SchoolMaroonPrimary)
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("SMS", fontSize = 11.sp, color = SchoolMaroonPrimary)
                }

                if (contact.email.isNotBlank()) {
                  OutlinedButton(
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
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF64748B)),
                    modifier = Modifier.weight(1f).testTag("email_staff_${contact.id}")
                  ) {
                    Icon(Icons.Default.Email, null, modifier = Modifier.size(15.dp), tint = Color(0xFF475569))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Email", fontSize = 11.sp, color = Color(0xFF475569))
                  }
                }
              }
            }
          }
        }

        if (adminContacts.isNotEmpty()) {
          item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = "🏛️ Administration & Key Leadership",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
          }

          items(adminContacts) { contact ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("staff_contact_card_${contact.id}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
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
                        .background(
                          when (contact.role) {
                            UserRole.PRINCIPAL -> GoldContainer
                            UserRole.CORRESPONDENT -> GoldContainer
                            UserRole.DRIVER -> StatusVanActiveBg
                            else -> Color(0xFFE2E8F0)
                          }
                        ),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = when (contact.role) {
                          UserRole.PRINCIPAL -> Icons.Default.Security
                          UserRole.CORRESPONDENT -> Icons.Default.Security
                          UserRole.DRIVER -> Icons.Default.DirectionsBus
                          else -> Icons.Default.Person
                        },
                        contentDescription = null,
                        tint = SchoolMaroonPrimary,
                        modifier = Modifier.size(20.dp)
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(text = contact.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                      Text(text = contact.designation, style = MaterialTheme.typography.labelSmall, color = SchoolMaroonPrimary)
                    }
                  }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Hours: ${contact.availableTime}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Button(
                    onClick = {
                      try {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}"))
                        context.startActivity(intent)
                      } catch (e: Exception) {
                        Toast.makeText(context, "Call: ${contact.phone}", Toast.LENGTH_SHORT).show()
                      }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusPresentGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("call_admin_${contact.id}")
                  ) {
                    Icon(Icons.Default.Phone, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call Office", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 5: Leaves Management
      if (selectedFeatureTab == 5) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text("Leave Applications", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
              Text("Two-tier approval: Teacher → Principal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
              onClick = { showLeaveDialog = true },
              colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("apply_leave_btn")
            ) {
              Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Apply Leave", fontSize = 13.sp)
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
        }

        val childLeaves = leaves.filter { it.studentId == activeChild.id }
        if (childLeaves.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No leave applications on record for ${activeChild.name}.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        } else {
          items(childLeaves) { leave ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("leave_item_${leave.id}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Text(text = "${leave.startDate} to ${leave.endDate}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                  LeaveStatusBadge(status = leave.leaveStatus)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Reason: ${leave.reason}", style = MaterialTheme.typography.bodySmall)
                if (leave.teacherRemarks.isNotBlank()) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(text = "Teacher Note: ${leave.teacherRemarks}", style = MaterialTheme.typography.labelSmall, color = SchoolMaroonPrimary)
                }
                if (leave.principalRemarks.isNotBlank()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(text = "Principal Note: ${leave.principalRemarks}", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 6: Class Homework for Active Child
      if (selectedFeatureTab == 6) {
        val childHomework = homework.filter { hw ->
          hw.isForClass(activeChild.classSection) || hw.isForClass(activeChild.grade)
        }
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "${activeChild.name}'s Homework & Daily Tasks",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(
                text = "Class: ${activeChild.classSection} • Assigned by Subject Faculty",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
              )
            }
          }
        }

        if (childHomework.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
            ) {
              Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text("📚", fontSize = 32.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "No Homework Assigned Today 🎉",
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                  text = "Great job! All homework tasks for Class ${activeChild.classSection} are completed.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF64748B),
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
              }
            }
          }
        } else {
          items(childHomework) { hw ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("child_homework_${hw.id}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = hw.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldContainer
                  ) {
                    Text(
                      text = "Due: ${hw.dueDate}",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = SchoolMaroonDark,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Subject: ${hw.subject} • Faculty: ${hw.teacherName}",
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = SchoolMaroonPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = hw.description, style = MaterialTheme.typography.bodySmall)

                if (hw.aiGeneratedAssistance.isNotBlank()) {
                  Spacer(modifier = Modifier.height(8.dp))
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF0FDF4),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Row(modifier = Modifier.padding(8.dp)) {
                      Text("✨", fontSize = 14.sp)
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "AI Study Guide: ${hw.aiGeneratedAssistance}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF166534)
                      )
                    }
                  }
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }
    }


    if (showLeaveDialog && activeChild != null) {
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
  onDismiss: () -> Unit,
  onSave: (usesVan: Boolean, vanName: String, vanStop: String) -> Unit
) {
  var usesSchoolVan by remember { mutableStateOf(student.usesSchoolVan) }
  var vanName by remember { mutableStateOf(student.vanName.ifBlank { vanRoutes.firstOrNull()?.displayBusName ?: "Van 01 - Palladam Route" }) }
  var vanStop by remember { mutableStateOf(student.vanStop.ifBlank { "Arulpuram Bus Stop" }) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("change_transport_dialog")
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(SchoolMaroonPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.DirectionsBus, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(20.dp))
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Update Commute Details",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text(
              text = "${student.name} • Class ${student.classSection}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "Mode of Commute:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (usesSchoolVan) SchoolMaroonPrimary else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, if (usesSchoolVan) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable { usesSchoolVan = true }
              .testTag("dialog_transport_van")
          ) {
            Text(
              text = "🚌 School Van",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (usesSchoolVan) Color.White else Color(0xFF1E293B),
              textAlign = androidx.compose.ui.text.style.TextAlign.Center,
              modifier = Modifier.padding(vertical = 10.dp)
            )
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (!usesSchoolVan) SchoolMaroonPrimary else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, if (!usesSchoolVan) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable { usesSchoolVan = false }
              .testTag("dialog_transport_private")
          ) {
            Text(
              text = "🚗 Private Transport",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (!usesSchoolVan) Color.White else Color(0xFF1E293B),
              textAlign = androidx.compose.ui.text.style.TextAlign.Center,
              modifier = Modifier.padding(vertical = 10.dp)
            )
          }
        }

        if (usesSchoolVan) {
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedTextField(
            value = vanName,
            onValueChange = { vanName = it },
            label = { Text("School Van Name or Number *") },
            placeholder = { Text("e.g. Van 01, Van 04, or 12B") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("dialog_van_name_input")
          )

          Spacer(modifier = Modifier.height(6.dp))
          Text(text = "Quick Select Van (Active Routes):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonPrimary)
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            vanRoutes.map { it.displayBusName }.distinct().forEach { vOpt ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (vanName.equals(vOpt, ignoreCase = true)) GoldContainer else Color(0xFFF1F5F9),
                border = BorderStroke(1.dp, if (vanName.equals(vOpt, ignoreCase = true)) GoldAccent else Color(0xFFCBD5E1)),
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { vanName = vOpt }
              ) {
                Text(
                  text = vOpt,
                  fontSize = 11.sp,
                  fontWeight = if (vanName.equals(vOpt, ignoreCase = true)) FontWeight.Bold else FontWeight.Normal,
                  color = if (vanName.equals(vOpt, ignoreCase = true)) SchoolMaroonDark else Color(0xFF334155),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = vanStop,
            onValueChange = { vanStop = it },
            label = { Text("Pickup & Drop Stop Location *") },
            placeholder = { Text("e.g. Arulpuram Bus Stop, Palladam Road") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("dialog_van_stop_input")
          )

          Spacer(modifier = Modifier.height(6.dp))
          Text(text = "Quick Select Tiruppur Stop:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonPrimary)
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf("Arulpuram Bus Stop", "Jayanthi Gardens", "Palladam Road Junction", "Veerapandi Ring Road", "Tiruppur Old Bus Stand", "Kangeyam Road").forEach { stopOpt ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (vanStop.equals(stopOpt, ignoreCase = true)) GoldContainer else Color(0xFFF1F5F9),
                border = BorderStroke(1.dp, if (vanStop.equals(stopOpt, ignoreCase = true)) GoldAccent else Color(0xFFCBD5E1)),
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { vanStop = stopOpt }
              ) {
                Text(
                  text = stopOpt,
                  fontSize = 11.sp,
                  fontWeight = if (vanStop.equals(stopOpt, ignoreCase = true)) FontWeight.Bold else FontWeight.Normal,
                  color = if (vanStop.equals(stopOpt, ignoreCase = true)) SchoolMaroonDark else Color(0xFF334155),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        } else {
          Spacer(modifier = Modifier.height(10.dp))
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF1F5F9),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "Child will be set to Private Commute. Bus GPS tracking and fleet notifications will be disabled for this student.",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF475569),
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) { Text("Cancel") }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = { onSave(usesSchoolVan, vanName.trim(), vanStop.trim()) },
            colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("save_transport_btn")
          ) {
            Text("Save Transport", fontWeight = FontWeight.Bold)
          }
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
  var startDate by remember { mutableStateOf("02 Nov 2026") }
  var endDate by remember { mutableStateOf("03 Nov 2026") }
  var reason by remember { mutableStateOf("") }
  var isDraftingWithAi by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier.fillMaxWidth().testTag("apply_leave_dialog")
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text("Apply Student Leave", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
        Text("For: ${student.name} (Class ${student.classSection})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
          value = startDate,
          onValueChange = { startDate = it },
          label = { Text("From Date") },
          leadingIcon = { Icon(Icons.Default.DateRange, null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("leave_from_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = endDate,
          onValueChange = { endDate = it },
          label = { Text("To Date") },
          leadingIcon = { Icon(Icons.Default.DateRange, null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("leave_to_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = reason,
          onValueChange = { reason = it },
          label = { Text("Reason for Leave") },
          placeholder = { Text("e.g. Fever, Family function, Dental appointment") },
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("leave_reason_input")
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Need a formal letter?",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
              Text("Drafting...", fontSize = 11.sp)
            } else {
              Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(14.dp), tint = SchoolMaroonPrimary)
              Spacer(modifier = Modifier.width(4.dp))
              Text("Draft with Gemini ✨", fontSize = 11.sp, color = SchoolMaroonPrimary, fontWeight = FontWeight.Bold)
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) { Text("Cancel") }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = { onSubmit(startDate, endDate, reason) },
            enabled = reason.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("submit_leave_btn")
          ) {
            Text("Submit to Teacher")
          }
        }
      }
    }
  }
}
