package com.example.ui.principal

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.SchoolVanInteractiveMap
import com.example.data.model.AccountStatus
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.LeaveApplication
import com.example.data.model.LeaveStatus
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VanRoute
import com.example.ui.components.LeaveStatusBadge
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen
import com.example.ui.theme.StatusVanActive
import com.example.ui.theme.StatusVanActiveBg

@Composable
fun PrincipalDashboardScreen(
  principal: UserProfile,
  allUsers: List<UserProfile>,
  students: List<Student>,
  attendanceRecords: List<AttendanceRecord>,
  leaves: List<LeaveApplication>,
  vanRoutes: List<VanRoute>,
  onApproveUser: (userId: String, role: UserRole?) -> Unit,
  onRejectUser: (userId: String) -> Unit,
  onPrincipalSanctionLeave: (leaveId: String, approved: Boolean, remarks: String) -> Unit,
  onUpdateUserRole: (userId: String, newRole: UserRole, classTeacherFor: String, subjectSpecialization: String, subjectClasses: List<String>, assignedRouteId: String) -> Unit = { _, _, _, _, _, _ -> },
  onSimulateVanProgress: (routeId: String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Master Metrics, 1: Role Approvals, 2: Leave Sanctions, 3: Fleet
  var userToChangeRole by remember { mutableStateOf<UserProfile?>(null) }
  var selectedRouteIdForMap by remember { mutableStateOf<String?>(vanRoutes.firstOrNull()?.id) }

  val pendingUsers = allUsers.filter { it.accountStatus == AccountStatus.PENDING }
  val approvedUsers = allUsers.filter { it.accountStatus == AccountStatus.APPROVED }
  val escalatedLeaves = leaves.filter { it.leaveStatus == LeaveStatus.PENDING_PRINCIPAL }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Principal Header
    Surface(
      color = SchoolMaroonPrimary.copy(alpha = 0.08f),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = principal.name,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          Text(
            text = "Principal • Executive Master Access",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = GoldContainer
        ) {
          Text(
            text = "JMHSS Admin",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonDark,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }
    }

    // Tabs
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = SchoolMaroonPrimary,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .clip(RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("Overview", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.FactCheck, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_principal_overview")
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text(if (pendingUsers.isNotEmpty()) "Approvals (${pendingUsers.size})" else "Approvals", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.HowToReg, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_principal_approvals")
      )
      Tab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        text = { Text(if (escalatedLeaves.isNotEmpty()) "Leaves (${escalatedLeaves.size})" else "Leaves", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.AssignmentTurnedIn, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_principal_leaves")
      )
      Tab(
        selected = selectedTab == 3,
        onClick = { selectedTab = 3 },
        text = { Text("Fleet", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        icon = { Icon(Icons.Default.DirectionsBus, null, modifier = Modifier.size(16.dp)) },
        modifier = Modifier.testTag("tab_principal_fleet")
      )
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      // TAB 0: Master Metrics & Daily Attendance Breakdown
      if (selectedTab == 0) {
        item {
          val todayMonthDay = java.text.SimpleDateFormat("MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
          val todayBirthdays = students.filter { it.isBirthdayToday(todayMonthDay) }
          if (todayBirthdays.isNotEmpty()) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = GoldContainer,
              border = BorderStroke(1.dp, GoldAccent),
              modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("principal_birthday_banner")
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text("🎂", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Today's Student Birthdays (${todayBirthdays.size}) 🎉",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonDark
                  )
                  Text(
                    text = "${todayBirthdays.joinToString { "${it.name} (${it.classSection})" }} • Automated push greetings delivered to parents' registered devices via Background Service.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SchoolMaroonPrimary
                  )
                }
              }
            }
          }

          // Stat Cards Grid
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.weight(1f)
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "Total Enrolled", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "1,420", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = SchoolMaroonPrimary)
                Text(text = "Grades 1 to 12", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
              }
            }

            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.weight(1f)
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "Present Today", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "1,348", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = StatusPresentGreen)
                Text(text = "95.0% Attendance", style = MaterialTheme.typography.labelSmall, color = StatusPresentGreen)
              }
            }

            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.weight(1f)
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "Total Absent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "72", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = StatusAbsentRed)
                Text(text = "5.0% Absenteeism", style = MaterialTheme.typography.labelSmall, color = StatusAbsentRed)
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Attendance & Absent Reasons Card
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "Class-Wise Attendance & Major Reasons",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(
                text = "Real-time summary of student attendance across grades",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(12.dp))
              Divider(color = Color(0xFFF1F5F9))
              Spacer(modifier = Modifier.height(8.dp))

              // Sample Class Breakdown
              val classRows = listOf(
                Triple("Class 10-A", "42 / 44 Present (95%)", "2 Absent: Viral Fever (1), Family Function (1)"),
                Triple("Class 10-B", "40 / 42 Present (95%)", "2 Absent: Medical Leave"),
                Triple("Class 6-B", "38 / 38 Present (100%)", "0 Absent (Full Attendance ⭐)"),
                Triple("Class 11-A", "43 / 46 Present (93%)", "3 Absent: District Athletics Practice"),
                Triple("Class 12-A", "47 / 48 Present (98%)", "1 Absent: Sick Leave")
              )

              classRows.forEach { (className, stats, reason) ->
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Text(text = className, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Text(text = stats, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = StatusPresentGreen)
                  }
                  Text(
                    text = "Key Reasons: $reason",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Divider(color = Color(0xFFF8FAFC))
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(24.dp))
        }
      }

      // TAB 1: Role Approvals Queue
      if (selectedTab == 1) {
        item {
          Text(
            text = "Pending User Role Registrations (${pendingUsers.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary,
            modifier = Modifier.padding(vertical = 8.dp)
          )
        }

        if (pendingUsers.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                  text = "No pending registration requests. All institutional accounts are verified!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        } else {
          items(pendingUsers) { user ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .testTag("pending_user_${user.id}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text(text = user.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(text = "Requested Role: ${user.userRole.displayName}", style = MaterialTheme.typography.bodySmall, color = SchoolMaroonPrimary)
                  }

                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = GoldContainer
                  ) {
                    Text(
                      text = "PENDING APPROVAL",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = SchoolMaroonDark,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Phone: ${user.phone} • Email: ${user.email}", style = MaterialTheme.typography.bodySmall)
                if (user.admissionNo.isNotBlank()) {
                  Text(text = "Linked Student Admission No: ${user.admissionNo}", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End
                ) {
                  OutlinedButton(
                    onClick = { onRejectUser(user.id) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusAbsentRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("reject_user_${user.id}")
                  ) {
                    Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reject")
                  }

                  Spacer(modifier = Modifier.width(8.dp))

                  Button(
                    onClick = { onApproveUser(user.id, user.userRole) },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusPresentGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("approve_user_${user.id}")
                  ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Approve & Activate")
                  }
                }
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = "Active Institutional Staff & User Roles (${approvedUsers.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary,
            modifier = Modifier.padding(vertical = 4.dp)
          )
          Text(
            text = "Principal executive access: Reassign any staff or parent role as needed",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(8.dp))
        }

        items(approvedUsers) { user ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
              .testTag("user_role_card_${user.id}")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = user.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                  Text(text = "${user.userRole.displayName} • ${user.phone.ifBlank { user.email }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  if (user.userRole == UserRole.TEACHER && user.classTeacherFor.isNotBlank()) {
                    Text(text = "Class Teacher: ${user.classTeacherFor} • Subject: ${user.subjectSpecialization.ifBlank { "Maths" }}", style = MaterialTheme.typography.labelSmall, color = SchoolMaroonPrimary)
                  }
                }

                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = when (user.userRole) {
                    UserRole.PRINCIPAL -> GoldContainer
                    UserRole.TEACHER -> SchoolMaroonContainer
                    UserRole.DRIVER -> StatusVanActiveBg
                    UserRole.MANAGEMENT -> StatusPresentBg
                    UserRole.PARENT -> Color(0xFFF1F5F9)
                    UserRole.CORRESPONDENT -> Color(0xFFE0E7FF)
                  }
                ) {
                  Text(
                    text = user.userRole.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = when (user.userRole) {
                      UserRole.PRINCIPAL -> SchoolMaroonDark
                      UserRole.TEACHER -> SchoolMaroonPrimary
                      UserRole.DRIVER -> StatusVanActive
                      UserRole.MANAGEMENT -> StatusPresentGreen
                      UserRole.PARENT -> Color(0xFF475569)
                      UserRole.CORRESPONDENT -> Color(0xFF3730A3)
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                  onClick = { userToChangeRole = user },
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.testTag("change_role_btn_${user.id}")
                ) {
                  Icon(Icons.Default.Security, null, modifier = Modifier.size(14.dp), tint = SchoolMaroonPrimary)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Change Role", fontSize = 12.sp, color = SchoolMaroonPrimary)
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 2: Two-Tier Leave Sanctions
      if (selectedTab == 2) {
        item {
          Text(
            text = "Leave Applications Pending Sanction (${escalatedLeaves.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary,
            modifier = Modifier.padding(vertical = 8.dp)
          )
        }

        if (escalatedLeaves.isEmpty()) {
          item {
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                Text(
                  text = "No escalated leaves awaiting Principal sanction.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        } else {
          items(escalatedLeaves) { leave ->
            var principalNote by remember { mutableStateOf("Leave sanctioned as recommended.") }

            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .testTag("principal_leave_card_${leave.id}")
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Column {
                    Text(text = "${leave.studentName} (Class ${leave.grade}-${leave.section})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(text = "Parent: ${leave.parentName}", style = MaterialTheme.typography.labelSmall)
                  }
                  LeaveStatusBadge(status = leave.leaveStatus)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Dates: ${leave.startDate} to ${leave.endDate}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                Text(text = "Reason: ${leave.reason}", style = MaterialTheme.typography.bodySmall)

                if (leave.teacherRemarks.isNotBlank()) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF1F5F9)) {
                    Text(
                      text = "Class Teacher Note: ${leave.teacherRemarks}",
                      style = MaterialTheme.typography.labelSmall,
                      color = SchoolMaroonPrimary,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                  value = principalNote,
                  onValueChange = { principalNote = it },
                  label = { Text("Principal Order / Remarks") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                  OutlinedButton(
                    onClick = { onPrincipalSanctionLeave(leave.id, false, "Declined by Principal") },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusAbsentRed),
                    shape = RoundedCornerShape(8.dp)
                  ) {
                    Text("Decline")
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Button(
                    onClick = { onPrincipalSanctionLeave(leave.id, true, principalNote) },
                    colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("sanction_leave_${leave.id}")
                  ) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sanction Leave")
                  }
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }

      // TAB 3: Complete Fleet GPS Command Center
      if (selectedTab == 3) {
        val activeBuses = vanRoutes.filter { it.isActive && !it.isArrivedAtSchool }
        val arrivedBuses = vanRoutes.filter { it.isArrivedAtSchool }
        val totalOnboard = vanRoutes.sumOf { it.studentsOnBoard.size }
        val currentlyTrackedRoute = vanRoutes.firstOrNull { it.id == selectedRouteIdForMap } ?: vanRoutes.firstOrNull()

        item {
          Spacer(modifier = Modifier.height(6.dp))

          // Master Fleet KPI Summary
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SchoolMaroonPrimary.copy(alpha = 0.05f)),
            border = BorderStroke(1.dp, SchoolMaroonPrimary.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth().testTag("principal_fleet_summary_card")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.DirectionsBus, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(20.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Live Fleet Command Center",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                }
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (activeBuses.isNotEmpty()) StatusVanActiveBg else StatusPresentBg
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (activeBuses.isNotEmpty()) StatusVanActive else StatusPresentGreen)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "${activeBuses.size} Active Trips",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = if (activeBuses.isNotEmpty()) StatusVanActive else StatusPresentGreen
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color.White,
                  border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                  modifier = Modifier.weight(1f)
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text("Total Fleet", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${vanRoutes.size} Buses", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
                  }
                }

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color.White,
                  border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                  modifier = Modifier.weight(1f)
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text("On-Board", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$totalOnboard Kids", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0284C7))
                  }
                }

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color.White,
                  border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                  modifier = Modifier.weight(1f)
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text("Campus Arrived", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${arrivedBuses.size} Buses", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = StatusPresentGreen)
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Bus Route Selector Chips
          Text(
            text = "Select Bus to View Live GPS Radar:",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            vanRoutes.forEach { route ->
              val isSelected = (currentlyTrackedRoute?.id == route.id)
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isSelected) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { selectedRouteIdForMap = route.id }
                  .testTag("fleet_chip_${route.id}")
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    Icons.Default.DirectionsBus,
                    null,
                    tint = if (isSelected) Color.White else SchoolMaroonPrimary,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "${route.routeNumber} (${route.routeName})",
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                  )
                  if (route.isActive) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                      modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) GoldAccent else StatusVanActive)
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Live Interactive Map for Currently Selected Bus
          if (currentlyTrackedRoute != null) {
            val nextStopName = currentlyTrackedRoute.stops.getOrNull(currentlyTrackedRoute.currentStopIndex) ?: "JMHSS School Campus"
            SchoolVanInteractiveMap(
              route = currentlyTrackedRoute,
              onSimulateNextStop = { onSimulateVanProgress(currentlyTrackedRoute.id) },
              studentPickupStop = nextStopName,
              studentName = "Principal Fleet Radar",
              studentId = "principal-radar"
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "Fleet Telemetry & Drivers (${vanRoutes.size} Buses):",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))
        }

        items(vanRoutes) { route ->
          val isSelected = (currentlyTrackedRoute?.id == route.id)
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = if (isSelected) BorderStroke(1.5.dp, SchoolMaroonPrimary) else BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 5.dp)
              .testTag("fleet_bus_card_${route.id}")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${route.routeNumber}: ${route.routeName}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                  Text(
                    text = "Vehicle: ${route.vehicleNumber} • Driver: ${route.driverName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }

                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (route.isArrivedAtSchool) StatusPresentBg else if (route.isActive) StatusVanActiveBg else Color(0xFFF1F5F9)
                ) {
                  Text(
                    text = if (route.isArrivedAtSchool) "Campus Arrived" else if (route.isActive) "On Route (${route.speedKmh} km/h)" else "At Depot",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (route.isArrivedAtSchool) StatusPresentGreen else if (route.isActive) StatusVanActive else Color(0xFF475569),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              // GPS Coordinates & Speed Telemetry
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF8FAFC),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Color(0xFF0284C7), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "GPS: ${"%.4f".format(route.currentLat)}° N, ${"%.4f".format(route.currentLng)}° E",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF334155)
                    )
                  }
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Speed, null, tint = StatusVanActive, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "${route.speedKmh} km/h",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = StatusVanActive
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              // Onboard students
              Text(
                text = "Students On-Board (${route.studentsOnBoard.size}): ${if (route.studentsOnBoard.isEmpty()) "None currently boarded" else route.studentsOnBoard.joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(10.dp))

              // Actions: Call Driver and View on Map
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedButton(
                  onClick = {
                    try {
                      val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${route.driverPhone}"))
                      context.startActivity(dialIntent)
                    } catch (_: Exception) {}
                  },
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(Icons.Default.Phone, null, modifier = Modifier.size(14.dp), tint = SchoolMaroonPrimary)
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Call Driver", fontSize = 11.sp, color = SchoolMaroonPrimary)
                }

                Button(
                  onClick = { selectedRouteIdForMap = route.id },
                  colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) SchoolMaroonPrimary else Color(0xFF475569)),
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(if (isSelected) "Viewing on Radar" else "Track on Radar", fontSize = 11.sp)
                }
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
      }
    }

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
  }
}

@Composable
fun PrincipalChangeRoleDialog(
  user: UserProfile,
  onDismiss: () -> Unit,
  onConfirm: (newRole: UserRole, ctClass: String, subjSpec: String, subjClasses: List<String>, routeId: String) -> Unit
) {
  var selectedRole by remember { mutableStateOf(user.userRole) }
  var ctClass by remember { mutableStateOf(user.classTeacherFor.ifBlank { "10-A" }) }
  var subjSpec by remember { mutableStateOf(user.subjectSpecialization.ifBlank { "Mathematics" }) }
  var assignedRouteId by remember { mutableStateOf(user.assignedRouteId.ifBlank { "route-4" }) }

  androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("change_role_dialog")
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "Principal Reassign Role",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
        Text(
          text = "Reassign role for ${user.name} (Current: ${user.userRole.displayName})",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(text = "Select New Role:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(6.dp))

        UserRole.values().forEach { role ->
          val isSelected = selectedRole == role
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isSelected) SchoolMaroonPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, if (isSelected) SchoolMaroonPrimary else Color(0xFFE2E8F0)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 3.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable { selectedRole = role }
              .testTag("role_option_${role.name.lowercase()}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = role.displayName,
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.onSurface
              )
              if (isSelected) {
                Icon(Icons.Default.Check, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(16.dp))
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
            modifier = Modifier.fillMaxWidth().testTag("ct_class_input")
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          TextButton(onClick = onDismiss) { Text("Cancel") }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              onConfirm(
                selectedRole,
                if (selectedRole == UserRole.TEACHER) ctClass else "",
                if (selectedRole == UserRole.TEACHER) subjSpec else "",
                if (selectedRole == UserRole.TEACHER) listOf("9-A", "10-A") else emptyList(),
                if (selectedRole == UserRole.DRIVER) assignedRouteId else ""
              )
            },
            colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("confirm_role_change_btn")
          ) {
            Text("Confirm Role Change")
          }
        }
      }
    }
  }
}

