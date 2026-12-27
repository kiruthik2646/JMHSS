package com.example.ui.correspondent

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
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
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.AccountStatus
import com.example.data.model.AttendanceRecord
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.VanRoute
import com.example.ui.components.BadgeTone
import com.example.ui.components.DialogHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricTile
import com.example.ui.components.PremiumCard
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

@Composable
fun CorrespondentPortalScreen(
  correspondent: UserProfile,
  notices: List<SchoolNotice>,
  allUsers: List<UserProfile> = emptyList(),
  students: List<Student> = emptyList(),
  vanRoutes: List<VanRoute> = emptyList(),
  attendanceRecords: List<AttendanceRecord> = emptyList(),
  onPublishDirective: (title: String, content: String, targetAudience: String) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  var selectedTab by remember { mutableIntStateOf(0) }
  var showNewDirectiveDialog by remember { mutableStateOf(false) }

  val tabs = remember {
    listOf(
      PremiumTabItem("Governance Overview", Icons.Outlined.AccountBalance, "correspondent_tab_0"),
      PremiumTabItem("Faculty & Staff", Icons.Outlined.Group, "correspondent_tab_1"),
      PremiumTabItem("Students & Fleet", Icons.Outlined.School, "correspondent_tab_2"),
      PremiumTabItem("Trust Directives", Icons.Outlined.Campaign, "correspondent_tab_3")
    )
  }

  val teachersCount = allUsers.count { it.userRole == UserRole.TEACHER && it.accountStatus == AccountStatus.APPROVED }
  val driversCount = allUsers.count { it.userRole == UserRole.DRIVER && it.accountStatus == AccountStatus.APPROVED }
  val adminStaffCount = allUsers.count { it.userRole == UserRole.MANAGEMENT && it.accountStatus == AccountStatus.APPROVED }
  val totalStaffCount = allUsers.count { it.userRole != UserRole.PARENT && it.accountStatus == AccountStatus.APPROVED }
  val distinctClassesCount = students.map { it.classSection }.filter { it.isNotBlank() }.distinct().size
  val presentStudentsCount = students.count { it.isPresentToday }
  val attendanceRatePct = if (students.isNotEmpty()) (presentStudentsCount * 100f / students.size).toInt() else 0
  val activeVansCount = vanRoutes.count { it.isActive }
  val registeredPrincipal = allUsers.firstOrNull { it.userRole == UserRole.PRINCIPAL }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Executive Header
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      PremiumRoleHeader(
        roleLabel = "Trust Governance",
        title = correspondent.name.ifBlank { "School Correspondent" },
        subtitle = "Managing Trustee • Jayanthi Educational Trust",
        icon = Icons.Outlined.VerifiedUser,
        trailingContent = {
          Surface(
            shape = CircleShape,
            color = Color.White,
            modifier = Modifier.size(42.dp)
          ) {
            Image(
              painter = painterResource(id = R.drawable.school_logo),
              contentDescription = "JMHSS Crest",
              modifier = Modifier.padding(4.dp)
            )
          }
        }
      )
    }

    // Scrollable Tab Bar (prevents wrapping on 360dp phones)
    PremiumScrollableTabBar(
      tabs = tabs,
      selectedIndex = selectedTab,
      onSelectTab = { selectedTab = it }
    )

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
      when (selectedTab) {
        0 -> {
          item {
            SectionHeader(
              title = "Institutional Key Performance Indicators",
              subtitle = "Real-time campus operations and staffing overview"
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              KpiMetricTile(
                label = "Enrolled Students",
                value = "${students.size}",
                subtitle = "$distinctClassesCount Active Classes",
                icon = Icons.Outlined.School,
                tone = BadgeTone.NAVY,
                modifier = Modifier.weight(1f)
              )
              KpiMetricTile(
                label = "Faculty & Staff",
                value = "$totalStaffCount",
                subtitle = "$teachersCount Teachers • ${driversCount + adminStaffCount} Staff",
                icon = Icons.Outlined.Group,
                tone = BadgeTone.SUCCESS,
                modifier = Modifier.weight(1f)
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              KpiMetricTile(
                label = "Today's Attendance",
                value = "$attendanceRatePct%",
                subtitle = "$presentStudentsCount present • ${attendanceRecords.size} logs",
                icon = Icons.Outlined.Assessment,
                tone = BadgeTone.INFO,
                modifier = Modifier.weight(1f)
              )
              KpiMetricTile(
                label = "Transport Fleet",
                value = "${vanRoutes.size} Vans",
                subtitle = "$activeVansCount Active on GPS",
                icon = Icons.Outlined.DirectionsBus,
                tone = BadgeTone.WARNING,
                modifier = Modifier.weight(1f)
              )
            }
          }

          item {
            PremiumCard {
              SectionHeader(
                title = "Academic Leadership Governance",
                subtitle = "Executive administration and school registry",
                icon = Icons.Outlined.AccountBalance
              )
              Spacer(modifier = Modifier.height(12.dp))
              val principalLabel = registeredPrincipal?.let { "${it.name} (${it.phone})" } ?: "Pending Principal Registration"
              PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
                GovernanceInfoRow(label = "Principal", value = principalLabel)
                Spacer(modifier = Modifier.height(6.dp))
                GovernanceInfoRow(
                  label = "Correspondent",
                  value = correspondent.name.ifBlank { "Registered Correspondent" }
                )
                Spacer(modifier = Modifier.height(6.dp))
                GovernanceInfoRow(label = "Campus Location", value = "Tiruppur - 5, Tamil Nadu")
                Spacer(modifier = Modifier.height(6.dp))
                GovernanceInfoRow(label = "Affiliation", value = "State Matriculation Board")
              }
              Spacer(modifier = Modifier.height(12.dp))
              val ctx = androidx.compose.ui.platform.LocalContext.current
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PremiumSecondaryButton(
                  text = "Export PDF",
                  icon = Icons.Outlined.PictureAsPdf,
                  onClick = {
                    val res = com.example.util.SchoolReportExporter.exportAttendancePdf(
                      context = ctx,
                      title = "JMHSS Governance Report",
                      subtitle = "Correspondent Attendance Summary",
                      records = attendanceRecords
                    )
                    com.example.util.SchoolReportExporter.shareExportedFile(ctx, res)
                  },
                  modifier = Modifier.weight(1f).testTag("correspondent_export_pdf")
                )
                PremiumSecondaryButton(
                  text = "Export CSV",
                  icon = Icons.Outlined.Download,
                  onClick = {
                    val res = com.example.util.SchoolReportExporter.exportAttendanceCsv(
                      context = ctx,
                      title = "JMHSS_Governance",
                      records = attendanceRecords,
                      students = students
                    )
                    com.example.util.SchoolReportExporter.shareExportedFile(ctx, res)
                  },
                  modifier = Modifier.weight(1f).testTag("correspondent_export_csv")
                )
              }
            }
          }
        }

        1 -> {
          val staffMembers = allUsers.filter { it.userRole != UserRole.PARENT }
          item {
            SectionHeader(
              title = "Registered Staff Directory (${staffMembers.size})",
              subtitle = "Faculty, transport drivers, and administrative staff"
            )
          }

          if (staffMembers.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.Group,
                title = "No Staff Registered Yet",
                description = "Approved faculty, drivers, and office personnel will appear here."
              )
            }
          } else {
            items(staffMembers) { staff ->
              PremiumCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = staff.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "${staff.effectiveRoleTitle} • ${staff.phone}",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.textSecondary
                    )
                    if (staff.classTeacherFor.isNotBlank() || staff.subjectClasses.isNotEmpty()) {
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = listOfNotNull(
                          staff.classTeacherFor.takeIf { it.isNotBlank() }?.let { "Class Teacher: $it" },
                          staff.subjectClasses.takeIf { it.isNotEmpty() }?.let { "Subjects: ${it.joinToString()}" }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondaryBlue
                      )
                    }
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  StatusBadgePill(
                    text = staff.accountStatus.name,
                    tone = if (staff.accountStatus == AccountStatus.APPROVED) BadgeTone.SUCCESS else BadgeTone.WARNING
                  )
                }
              }
            }
          }
        }

        2 -> {
          val classSummary = students.groupBy { it.classSection.ifBlank { it.grade } }
          item {
            SectionHeader(
              title = "Class-Wise Enrollment (${students.size} Students)",
              subtitle = "Daily attendance progress per section"
            )
          }

          if (classSummary.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.School,
                title = "No Students Enrolled Yet",
                description = "Class-wise attendance bars will populate as students register."
              )
            }
          } else {
            items(classSummary.entries.toList()) { (className, clsStudents) ->
              val presentCnt = clsStudents.count { it.isPresentToday }
              val pct = if (clsStudents.isNotEmpty()) presentCnt.toFloat() / clsStudents.size else 0f
              PremiumCard(contentPadding = PaddingValues(14.dp)) {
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
                    text = "${clsStudents.size} Enrolled • $presentCnt Present",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.success
                  )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                  progress = { pct },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                  color = colors.success,
                  trackColor = colors.border
                )
              }
            }
          }

          item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
              title = "School Van Fleet Status (${vanRoutes.size})",
              subtitle = "Live operational readiness across campus buses"
            )
          }

          if (vanRoutes.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.DirectionsBus,
                title = "No Fleet Vans Registered",
                description = "Registered school vans and assigned drivers will appear here."
              )
            }
          } else {
            items(vanRoutes) { van ->
              PremiumCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = van.displayBusName,
                      style = MaterialTheme.typography.titleSmall,
                      color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "Driver: ${van.driverName} (${van.driverPhone})",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.textSecondary
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  StatusBadgePill(
                    text = if (van.isActive) "Active" else "Standby",
                    tone = if (van.isActive) BadgeTone.SUCCESS else BadgeTone.NEUTRAL
                  )
                }
              }
            }
          }
        }

        3 -> {
          item {
            PremiumPrimaryButton(
              text = "Issue Official Correspondent Directive",
              onClick = { showNewDirectiveDialog = true },
              icon = Icons.Outlined.Add,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("publish_directive_btn")
            )
            Spacer(modifier = Modifier.height(14.dp))
            SectionHeader(
              title = "Published Trust Board Directives",
              subtitle = "Executive announcements issued by the Correspondent"
            )
          }

          val correspondentNotices = notices.filter {
            it.authorRole.contains("CORRESPONDENT", ignoreCase = true) ||
              it.authorName.contains("Correspondent", ignoreCase = true) ||
              it.title.contains("Trust", ignoreCase = true)
          }

          if (correspondentNotices.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.Campaign,
                title = "No Directives Published Yet",
                description = "Tap the button above to issue a school-wide executive directive."
              )
            }
          } else {
            items(correspondentNotices) { n ->
              PremiumCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = n.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  StatusBadgePill(text = "Official Directive", tone = BadgeTone.NAVY)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = n.content,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "Audience: ${n.targetAudience}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                  Text(
                    text = n.date,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showNewDirectiveDialog) {
    var directiveTitle by remember { mutableStateOf("") }
    var directiveContent by remember { mutableStateOf("") }
    val targetAudience = "All (Principal, Staff & Parents)"

    Dialog(onDismissRequest = { showNewDirectiveDialog = false }) {
      PremiumCard(
        contentPadding = PaddingValues(20.dp),
        cornerRadius = 20.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          DialogHeader(
            title = "Issue Correspondent Directive",
            subtitle = "Broadcast an executive policy on behalf of Jayanthi Educational Trust",
            icon = Icons.Outlined.Campaign,
            onClose = { showNewDirectiveDialog = false },
            closeIcon = Icons.Outlined.Close
          )
          Spacer(modifier = Modifier.height(14.dp))

          OutlinedTextField(
            value = directiveTitle,
            onValueChange = { directiveTitle = it },
            label = { Text("Directive Title") },
            placeholder = { Text("e.g. Annual Day Trust Directives & Faculty Awards") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = directiveContent,
            onValueChange = { directiveContent = it },
            label = { Text("Directive Content & Instructions") },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            PremiumSecondaryButton(
              text = "Cancel",
              onClick = { showNewDirectiveDialog = false },
              modifier = Modifier.weight(1f)
            )
            PremiumPrimaryButton(
              text = "Publish",
              onClick = {
                if (directiveTitle.isNotBlank() && directiveContent.isNotBlank()) {
                  onPublishDirective(directiveTitle, directiveContent, targetAudience)
                  showNewDirectiveDialog = false
                }
              },
              enabled = directiveTitle.isNotBlank() && directiveContent.isNotBlank(),
              modifier = Modifier.weight(1f)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun GovernanceInfoRow(label: String, value: String) {
  val colors = MaterialTheme.appColors
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = colors.textSecondary
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
      color = colors.textPrimary,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
  }
}
