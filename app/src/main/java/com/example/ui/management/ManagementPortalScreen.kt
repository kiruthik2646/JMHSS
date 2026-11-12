package com.example.ui.management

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.ExamScheduleItem
import com.example.data.model.GradeAnnouncement
import com.example.data.model.MessagePriority
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.UserProfile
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagementPortalScreen(
  managementUser: UserProfile,
  notices: List<SchoolNotice>,
  gradeAnnouncements: List<GradeAnnouncement> = emptyList(),
  examSchedules: List<ExamScheduleItem> = emptyList(),
  onPublishNotice: (title: String, content: String, category: NoticeCategory, audience: String, eventDate: String?) -> Unit,
  onPublishGradeAnnouncement: (title: String, message: String, targetGrade: String, targetSection: String, priority: MessagePriority) -> Unit = { _, _, _, _, _ -> },
  onAddExamSchedule: (ExamScheduleItem) -> Unit = {},
  onDraftCircularWithAi: (topic: String, audience: String, details: String, onResult: (String) -> Unit) -> Unit = { _, _, _, _ -> },
  vanRoutes: List<com.example.data.model.VanRoute> = emptyList(),
  students: List<com.example.data.model.Student> = emptyList(),
  onAssignHomework: (title: String, subject: String, description: String, targetClasses: List<String>, dueDate: String, priority: String) -> Unit = { _, _, _, _, _, _ -> },
  onDispatchVanDelay: (routeId: String, delayMessage: String) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) }

  // Notice state
  var noticeTitle by remember { mutableStateOf("") }
  var noticeContent by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(NoticeCategory.CIRCULAR) }
  var targetAudience by remember { mutableStateOf("ALL") }
  var eventDate by remember { mutableStateOf("14 Nov 2026") }
  var categoryDropdownExpanded by remember { mutableStateOf(false) }
  var isDraftingWithAi by remember { mutableStateOf(false) }

  // Grade Announcement state
  var announcementTitle by remember { mutableStateOf("") }
  var announcementMessage by remember { mutableStateOf("") }
  var announcementGrade by remember { mutableStateOf("ALL") }
  var announcementSection by remember { mutableStateOf("ALL") }
  var announcementPriority by remember { mutableStateOf(MessagePriority.NORMAL) }

  // Exam Schedule state
  var examName by remember { mutableStateOf("Half-Yearly Examination 2026") }
  var examGrade by remember { mutableStateOf("10") }
  var examSubject by remember { mutableStateOf("Mathematics") }
  var examDate by remember { mutableStateOf("15 Dec 2026") }
  var examSessionTime by remember { mutableStateOf("10:00 AM - 01:00 PM") }
  var examRoom by remember { mutableStateOf("Hall-3 (Block B)") }
  var examSyllabus by remember { mutableStateOf("Chapters 1 to 6 (Tamil Nadu Samacheer Kalvi)") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Management Header - School Administrative Office Staff
    Surface(
      color = SchoolMaroonPrimary.copy(alpha = 0.08f),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = managementUser.name,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          Text(
            text = "School Administrative Office Staff",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "Admissions • Records • Circulars • Exam Schedules",
            style = MaterialTheme.typography.labelSmall,
            color = SchoolMaroonDark
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = GoldContainer
        ) {
          Text(
            text = "Office Desk",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonDark,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }
    }

    // Tabs
    ScrollableTabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = SchoolMaroonPrimary,
      edgePadding = 12.dp,
      modifier = Modifier.fillMaxWidth().testTag("management_tabs")
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("Circulars (${notices.size})") },
        icon = { Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("tab_office_circulars")
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("Grade Notices (${gradeAnnouncements.size})") },
        icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("tab_office_announcements")
      )
      Tab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        text = { Text("Exam Schedules (${examSchedules.size})") },
        icon = { Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("tab_office_exams")
      )
      Tab(
        selected = selectedTab == 3,
        onClick = { selectedTab = 3 },
        text = { Text("Unified Dispatcher") },
        icon = { Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("tab_office_dispatcher")
      )
    }

    when (selectedTab) {
      0 -> {
        // Tab 0: School Circulars & Notices
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
        ) {
          item {
            Spacer(modifier = Modifier.height(16.dp))

            // Publish Circular Form
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("publish_circular_card")
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Campaign, contentDescription = null, tint = SchoolMaroonPrimary)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Publish Official School Circular",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                  value = noticeTitle,
                  onValueChange = { noticeTitle = it },
                  label = { Text("Title / Headline") },
                  placeholder = { Text("e.g. Science Exhibition 2026, Pongal Vacation") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("notice_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Circular Body Content",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  TextButton(
                    onClick = {
                      isDraftingWithAi = true
                      onDraftCircularWithAi(
                        noticeTitle.ifBlank { "Annual School Event" },
                        targetAudience,
                        noticeContent
                      ) { drafted ->
                        noticeContent = drafted
                        isDraftingWithAi = false
                      }
                    },
                    enabled = !isDraftingWithAi,
                    modifier = Modifier.testTag("btn_draft_circular_ai")
                  ) {
                    if (isDraftingWithAi) {
                      CircularProgressIndicator(modifier = Modifier.size(13.dp), strokeWidth = 2.dp)
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Drafting...", fontSize = 11.sp)
                    } else {
                      Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(14.dp), tint = SchoolMaroonPrimary)
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Draft with Gemini ✨", fontSize = 11.sp, color = SchoolMaroonPrimary, fontWeight = FontWeight.Bold)
                    }
                  }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                  value = noticeContent,
                  onValueChange = { noticeContent = it },
                  label = { Text("Full Description / Details") },
                  placeholder = { Text("Enter all event guidelines, timing, and instructions for parents...") },
                  maxLines = 5,
                  modifier = Modifier.fillMaxWidth().testTag("notice_content_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  // Category Dropdown
                  ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
                    modifier = Modifier.weight(1f)
                  ) {
                    OutlinedTextField(
                      value = selectedCategory.name,
                      onValueChange = {},
                      readOnly = true,
                      label = { Text("Category") },
                      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                      modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                      expanded = categoryDropdownExpanded,
                      onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                      NoticeCategory.values().forEach { cat ->
                        DropdownMenuItem(
                          text = { Text(cat.name) },
                          onClick = {
                            selectedCategory = cat
                            categoryDropdownExpanded = false
                          }
                        )
                      }
                    }
                  }

                  if (selectedCategory == NoticeCategory.EVENT) {
                    OutlinedTextField(
                      value = eventDate,
                      onValueChange = { eventDate = it },
                      label = { Text("Event Date") },
                      leadingIcon = { Icon(Icons.Default.DateRange, null) },
                      singleLine = true,
                      modifier = Modifier.weight(1f)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                  onClick = {
                    if (noticeTitle.isNotBlank() && noticeContent.isNotBlank()) {
                      onPublishNotice(
                        noticeTitle,
                        noticeContent,
                        selectedCategory,
                        targetAudience,
                        if (selectedCategory == NoticeCategory.EVENT) eventDate else null
                      )
                      noticeTitle = ""
                      noticeContent = ""
                    }
                  },
                  enabled = noticeTitle.isNotBlank() && noticeContent.isNotBlank(),
                  colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("publish_notice_btn")
                ) {
                  Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Publish & Notify All Users", fontWeight = FontWeight.Bold)
                }
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
              text = "Active School Circulars & Notices (${notices.size})",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))
          }

          items(notices) { notice ->
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (notice.noticeCategory) {
                      NoticeCategory.EVENT -> GoldContainer
                      NoticeCategory.CIRCULAR -> SchoolMaroonContainer
                      NoticeCategory.HOLIDAY -> StatusPresentBg
                      NoticeCategory.EXAM -> StatusVanActiveBg
                    }
                  ) {
                    Text(
                      text = notice.category,
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = when (notice.noticeCategory) {
                        NoticeCategory.EVENT -> SchoolMaroonDark
                        NoticeCategory.CIRCULAR -> SchoolMaroonPrimary
                        NoticeCategory.HOLIDAY -> StatusPresentGreen
                        NoticeCategory.EXAM -> StatusVanActive
                      },
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }

                  Text(
                    text = notice.date,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(text = notice.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = notice.content, style = MaterialTheme.typography.bodySmall)

                if (notice.eventDate != null) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Event, null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Scheduled Date: ${notice.eventDate}",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = GoldAccent
                    )
                  }
                }
              }
            }
          }

          item { Spacer(modifier = Modifier.height(30.dp)) }
        }
      }

      1 -> {
        // Tab 1: Grade Announcements & Urgent Notices
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
        ) {
          item {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth().testTag("office_announcement_card")
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = SchoolMaroonPrimary)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Dispatch Secure Grade-Level Notice",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Target Grade selection
                Text("Target Grade Level:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  listOf("ALL", "9", "10", "11", "12").forEach { gr ->
                    FilterChip(
                      selected = announcementGrade == gr,
                      onClick = { announcementGrade = gr },
                      label = { Text(if (gr == "ALL") "All Grades" else "Grade $gr") },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SchoolMaroonContainer,
                        selectedLabelColor = SchoolMaroonDark
                      ),
                      modifier = Modifier.testTag("office_target_grade_$gr")
                    )
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Priority selection
                Text("Notice Priority:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  MessagePriority.values().forEach { prio ->
                    FilterChip(
                      selected = announcementPriority == prio,
                      onClick = { announcementPriority = prio },
                      label = { Text(prio.name) },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = when (prio) {
                          MessagePriority.URGENT -> StatusAbsentBg
                          MessagePriority.IMPORTANT -> StatusPendingBg
                          MessagePriority.NORMAL -> SchoolMaroonContainer
                        },
                        selectedLabelColor = when (prio) {
                          MessagePriority.URGENT -> StatusAbsentRed
                          MessagePriority.IMPORTANT -> StatusPendingAmber
                          MessagePriority.NORMAL -> SchoolMaroonDark
                        }
                      ),
                      modifier = Modifier.testTag("office_prio_${prio.name}")
                    )
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                  value = announcementTitle,
                  onValueChange = { announcementTitle = it },
                  label = { Text("Notice Subject / Title") },
                  placeholder = { Text("e.g. Hall Ticket Verification, Science Lab Fees") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth().testTag("office_announcement_title")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                  value = announcementMessage,
                  onValueChange = { announcementMessage = it },
                  label = { Text("Message Body") },
                  placeholder = { Text("Enter detailed notice text for parents and students...") },
                  maxLines = 4,
                  modifier = Modifier.fillMaxWidth().testTag("office_announcement_message")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                  onClick = {
                    if (announcementTitle.isNotBlank() && announcementMessage.isNotBlank()) {
                      onPublishGradeAnnouncement(
                        announcementTitle,
                        announcementMessage,
                        announcementGrade,
                        announcementSection,
                        announcementPriority
                      )
                      announcementTitle = ""
                      announcementMessage = ""
                    }
                  },
                  enabled = announcementTitle.isNotBlank() && announcementMessage.isNotBlank(),
                  colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("office_send_announcement_btn")
                ) {
                  Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Send Target Grade Broadcast", fontWeight = FontWeight.Bold)
                }
              }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
              text = "Broadcast History (${gradeAnnouncements.size})",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
          }

          items(gradeAnnouncements) { ann ->
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (ann.messagePriority) {
                      MessagePriority.URGENT -> StatusAbsentBg
                      MessagePriority.IMPORTANT -> StatusPendingBg
                      MessagePriority.NORMAL -> SchoolMaroonContainer
                    }
                  ) {
                    Text(
                      text = ann.messagePriority.name,
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = when (ann.messagePriority) {
                        MessagePriority.URGENT -> StatusAbsentRed
                        MessagePriority.IMPORTANT -> StatusPendingAmber
                        MessagePriority.NORMAL -> SchoolMaroonDark
                      },
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }

                  Text(
                    text = "Target: ${if (ann.targetGrade == "ALL") "All Grades" else "Grade ${ann.targetGrade}"}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonDark
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(text = ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = ann.message, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "By ${ann.senderName} (${ann.senderRole}) • ${ann.dateStr.ifBlank { "Recent" }}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }

          item { Spacer(modifier = Modifier.height(30.dp)) }
        }
      }

      2 -> {
        // Tab 2: Exam Timetable & Assessment Schedules
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
        ) {
          item {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth().testTag("add_exam_schedule_card")
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Assessment, contentDescription = null, tint = SchoolMaroonPrimary)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Post Exam Assessment Schedule",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                  value = examName,
                  onValueChange = { examName = it },
                  label = { Text("Examination Series") },
                  placeholder = { Text("e.g. Half-Yearly, Quarterly, Board Revision") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  OutlinedTextField(
                    value = examGrade,
                    onValueChange = { examGrade = it },
                    label = { Text("Grade (e.g. 10)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                  )
                  OutlinedTextField(
                    value = examSubject,
                    onValueChange = { examSubject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  OutlinedTextField(
                    value = examDate,
                    onValueChange = { examDate = it },
                    label = { Text("Exam Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                  )
                  OutlinedTextField(
                    value = examSessionTime,
                    onValueChange = { examSessionTime = it },
                    label = { Text("Timing") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                  value = examRoom,
                  onValueChange = { examRoom = it },
                  label = { Text("Hall / Room Allocation") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                  value = examSyllabus,
                  onValueChange = { examSyllabus = it },
                  label = { Text("Syllabus Scope") },
                  singleLine = true,
                  modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                  onClick = {
                    if (examSubject.isNotBlank() && examDate.isNotBlank()) {
                      val item = ExamScheduleItem(
                        id = "exam_${System.currentTimeMillis()}",
                        examTitle = examName,
                        grade = examGrade,
                        subject = examSubject,
                        examDate = examDate,
                        sessionTime = examSessionTime,
                        roomNumber = examRoom,
                        syllabusScope = examSyllabus
                      )
                      onAddExamSchedule(item)
                      examSubject = ""
                    }
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_exam_schedule_btn")
                ) {
                  Icon(Icons.Default.Add, contentDescription = null)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Publish Exam Schedule to Firestore", fontWeight = FontWeight.Bold)
                }
              }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(
              text = "Firestore Exam Schedules (${examSchedules.size})",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
          }

          items(examSchedules) { schedule ->
            Card(
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Surface(shape = RoundedCornerShape(6.dp), color = SchoolMaroonContainer) {
                    Text(
                      text = "Grade ${schedule.grade} • ${schedule.subject}",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = SchoolMaroonDark,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }

                  Text(
                    text = schedule.examDate,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = schedule.examTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Timer, null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Time: ${schedule.sessionTime} | Room: ${schedule.roomNumber}", style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Syllabus: ${schedule.syllabusScope}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }

          item { Spacer(modifier = Modifier.height(30.dp)) }
        }
      }
      3 -> {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
          item {
            com.example.ui.components.UnifiedNotificationManager(
              vanRoutes = vanRoutes,
              students = students,
              recentNotices = notices,
              onPublishWholeSchoolCircular = { title, content, category, audience, classes ->
                onPublishNotice(title, content, category, audience, null)
              },
              onAssignClassHomework = onAssignHomework,
              onDispatchVanDelayAlert = onDispatchVanDelay,
              onAiDraftRequest = { topic, onResult ->
                onDraftCircularWithAi(topic, "School Community", "Official Announcement", onResult)
              }
            )
          }
          item { Spacer(modifier = Modifier.height(30.dp)) }
        }
      }
    }
  }
}
