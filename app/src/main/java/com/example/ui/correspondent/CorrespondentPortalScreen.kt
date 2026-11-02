package com.example.ui.correspondent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.UserProfile
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusPresentGreen

data class TrustDevelopmentProject(
  val id: String,
  val title: String,
  val category: String,
  val budgetLakhs: Float,
  val completionPercent: Float,
  val statusDesc: String
)

data class ScholarshipGrant(
  val id: String,
  val studentName: String,
  val grade: String,
  val category: String,
  val amountDisbursed: String,
  val approvedBy: String
)

@Composable
fun CorrespondentPortalScreen(
  correspondent: UserProfile,
  notices: List<SchoolNotice>,
  onPublishDirective: (title: String, content: String, targetAudience: String) -> Unit,
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var showNewDirectiveDialog by remember { mutableStateOf(false) }

  val tabs = listOf(
    "Institutional Governance",
    "Trust & Finances",
    "Campus Infrastructure",
    "Trust Directives"
  )

  val projects = remember {
    listOf(
      TrustDevelopmentProject(
        id = "p-1",
        title = "AI & Advanced Robotics Innovation Laboratory",
        category = "Academic Infrastructure",
        budgetLakhs = 18.5f,
        completionPercent = 0.88f,
        statusDesc = "Equipment installed; inaugural ceremony scheduled for next month"
      ),
      TrustDevelopmentProject(
        id = "p-2",
        title = "50kW Clean Rooftop Solar Power Plant",
        category = "Green Energy Initiative",
        budgetLakhs = 22.0f,
        completionPercent = 1.0f,
        statusDesc = "100% Operational; supplying 75% of school daylight power needs"
      ),
      TrustDevelopmentProject(
        id = "p-3",
        title = "Indoor Synthetic Sports Complex & Badminton Arena",
        category = "Sports Development",
        budgetLakhs = 35.0f,
        completionPercent = 0.65f,
        statusDesc = "Flooring and lighting completed; pavilion seating in progress"
      ),
      TrustDevelopmentProject(
        id = "p-4",
        title = "Smart Interactive Classroom Displays (Phase 3)",
        category = "Digital Learning",
        budgetLakhs = 12.0f,
        completionPercent = 0.92f,
        statusDesc = "24 out of 26 classrooms upgraded with 75-inch 4K touch panels"
      )
    )
  }

  val scholarships = remember {
    listOf(
      ScholarshipGrant("sg-1", "S. Deepa", "Grade 10-A", "Rural Girl Child Merit Grant", "₹12,000", "Trustee Approved"),
      ScholarshipGrant("sg-2", "R. Vignesh", "Grade 12-B", "State Level Athletic Scholarship", "₹15,000", "Trustee Approved"),
      ScholarshipGrant("sg-3", "M. Kousalya", "Grade 8-B", "Single Parent Education Relief", "₹10,000", "Trustee Approved"),
      ScholarshipGrant("sg-4", "P. Karthik", "Grade 11-A", "Mathematics Olympiad Rank Scholarship", "₹14,000", "Trustee Approved")
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // 1. Royal Executive Header
    Surface(
      color = SchoolMaroonDark,
      shadowElevation = 4.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = CircleShape,
            color = Color.White,
            modifier = Modifier.size(50.dp)
          ) {
            Image(
              painter = painterResource(id = R.drawable.school_logo),
              contentDescription = "JMHSS Crest",
              modifier = Modifier.padding(4.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = correspondent.name.ifBlank { "Thiru. S. Jayanthi Chettiar" },
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
            Text(
              text = "School Correspondent & Managing Trustee",
              style = MaterialTheme.typography.labelSmall,
              color = GoldAccent
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = GoldContainer
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.VerifiedUser, null, tint = SchoolMaroonDark, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Trust Governance",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = SchoolMaroonDark
            )
          }
        }
      }
    }

    // 2. Navigation Tabs
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = SchoolMaroonPrimary
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = selectedTab == index,
          onClick = { selectedTab = index },
          text = {
            Text(
              text = title,
              fontSize = 12.sp,
              fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
            )
          },
          modifier = Modifier.testTag("correspondent_tab_$index")
        )
      }
    }

    // 3. Tab Content
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      item { Spacer(modifier = Modifier.height(14.dp)) }

      when (selectedTab) {
        0 -> {
          // --- TAB 0: INSTITUTIONAL GOVERNANCE & KPIS ---
          item {
            Text(
              text = "Executive Key Performance Indicators (AY 2024-2025)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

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
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.School, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Total Students", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(text = "1,420", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = SchoolMaroonPrimary)
                  Text(text = "Grades 1 to 12 • 42 Sections", fontSize = 10.sp, color = Color(0xFF64748B))
                }
              }

              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.weight(1f)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Group, null, tint = StatusPresentGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Faculty & Staff", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(text = "84 Total", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = StatusPresentGreen)
                  Text(text = "62 Teachers • 22 Non-Teaching", fontSize = 10.sp, color = Color(0xFF64748B))
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Assessment, null, tint = Color(0xFF0284C7), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Board Track Record", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(text = "100%", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = Color(0xFF0284C7))
                  Text(text = "10th & 12th State Board Target", fontSize = 10.sp, color = Color(0xFF64748B))
                }
              }

              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.weight(1f)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DirectionsBus, null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Transport Fleet", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(text = "12 Vans", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = Color(0xFFD97706))
                  Text(text = "100% Live GPS Broadcast", fontSize = 10.sp, color = Color(0xFF64748B))
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // School Leadership Collaboration Card
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = "Academic Leadership Governance",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = SchoolMaroonPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Principal: Dr. Senthil Kumar, M.Sc., M.Ed., Ph.D.\nAdministrative Office: Jayanthi Educational Trust Secretariat\nBoard Affiliation: Tamil Nadu State Matriculation Board (School Code: TIR-5024)",
                  style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        1 -> {
          // --- TAB 1: TRUST & FINANCES ---
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
              border = BorderStroke(1.dp, Color(0xFF86EFAC)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "AY 2024-25 Fee Collection Progress",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF166534)
                  )
                  Text(
                    text = "91.4% Collected",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF16A34A)
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                  progress = { 0.914f },
                  modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                  color = Color(0xFF16A34A),
                  trackColor = Color(0xFFDCFCE7)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text("Total Assessed: ₹1.62 Cr", fontSize = 11.sp, color = Color(0xFF166534))
                  Text("Realized: ₹1.48 Cr", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                  Text("Outstanding: ₹14.0 L", fontSize = 11.sp, color = Color(0xFFDC2626))
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = "Jayanthi Trust Merit & Welfare Scholarships",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
          }

          items(scholarships) { grant ->
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(text = grant.studentName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                  Text(text = "${grant.grade} • ${grant.category}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(text = grant.amountDisbursed, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFDCFCE7)
                  ) {
                    Text(
                      text = grant.approvedBy,
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF16A34A),
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }
              }
            }
          }
        }

        2 -> {
          // --- TAB 2: CAMPUS INFRASTRUCTURE & PROJECTS ---
          item {
            Text(
              text = "Campus Development Projects (Trust Board Capital Expenditure)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
          }

          items(projects) { p ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Engineering, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = p.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "${p.category} • Budget: ₹${p.budgetLakhs} Lakhs", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                  progress = { p.completionPercent },
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                  color = if (p.completionPercent >= 1.0f) StatusPresentGreen else SchoolMaroonPrimary,
                  trackColor = Color(0xFFE2E8F0)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(text = p.statusDesc, fontSize = 11.sp, color = Color(0xFF475569))
                  Text(text = "${(p.completionPercent * 100).toInt()}% Done", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonPrimary)
                }
              }
            }
          }
        }

        3 -> {
          // --- TAB 3: TRUST DIRECTIVES & CIRCULARS ---
          item {
            Button(
              onClick = { showNewDirectiveDialog = true },
              colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("publish_directive_btn")
            ) {
              Icon(Icons.Default.Add, null)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Issue Official Correspondent Directive", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = "Published Correspondent & Trust Board Directives",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
          }

          val correspondentNotices = notices.filter {
            it.authorRole.contains("CORRESPONDENT", ignoreCase = true) || it.authorName.contains("Correspondent", ignoreCase = true) || it.title.contains("Trust", ignoreCase = true)
          }.ifEmpty { notices.take(4) }

          items(correspondentNotices) { n ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 5.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(text = n.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldContainer
                  ) {
                    Text(
                      text = "Official Directive",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = SchoolMaroonDark,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = n.content, style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp), color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(text = "Audience: ${n.targetAudience}", fontSize = 11.sp, color = Color(0xFF64748B))
                  Text(text = n.date, fontSize = 11.sp, color = Color(0xFF64748B))
                }
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(30.dp)) }
    }
  }

  if (showNewDirectiveDialog) {
    var directiveTitle by remember { mutableStateOf("") }
    var directiveContent by remember { mutableStateOf("") }
    var targetAudience by remember { mutableStateOf("All (Principal, Staff & Parents)") }

    androidx.compose.ui.window.Dialog(onDismissRequest = { showNewDirectiveDialog = false }) {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Text(
            text = "Issue Correspondent Directive",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          Text(
            text = "Broadcast an executive policy or notice on behalf of Jayanthi Educational Trust.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(14.dp))

          OutlinedTextField(
            value = directiveTitle,
            onValueChange = { directiveTitle = it },
            label = { Text("Directive Title") },
            placeholder = { Text("e.g. Annual Day Trust Directives & Faculty Awards") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = directiveContent,
            onValueChange = { directiveContent = it },
            label = { Text("Directive Content & Instructions") },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
          ) {
            Button(
              onClick = { showNewDirectiveDialog = false },
              colors = ButtonDefaults.outlinedButtonColors()
            ) {
              Text("Cancel")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
              onClick = {
                if (directiveTitle.isNotBlank() && directiveContent.isNotBlank()) {
                  onPublishDirective(directiveTitle, directiveContent, targetAudience)
                  showNewDirectiveDialog = false
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
              enabled = directiveTitle.isNotBlank() && directiveContent.isNotBlank()
            ) {
              Text("Publish Directive")
            }
          }
        }
      }
    }
  }
}
