package com.example.ui.management

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExamScheduleItem
import com.example.data.model.GradeAnnouncement
import com.example.data.model.MessagePriority
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.data.model.VanRoute
import com.example.ui.components.BadgeTone
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumChip
import com.example.ui.components.PremiumPrimaryButton
import com.example.ui.components.PremiumRoleHeader
import com.example.ui.components.PremiumScrollableTabBar
import com.example.ui.components.PremiumTabItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.UnifiedNotificationManager
import com.example.ui.components.premiumOutlinedTextFieldColors
import com.example.ui.theme.appColors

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
  vanRoutes: List<VanRoute> = emptyList(),
  students: List<Student> = emptyList(),
  onAssignHomework: (title: String, subject: String, description: String, targetClasses: List<String>, dueDate: String, priority: String) -> Unit = { _, _, _, _, _, _ -> },
  onDispatchVanDelay: (routeId: String, delayMessage: String) -> Unit = { _, _ -> },
  timetableEntries: List<com.example.data.model.TimetableEntry> = emptyList(),
  onSaveTimetableEntry: (com.example.data.model.TimetableEntry) -> Unit = {},
  onDeleteTimetableEntry: (String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  var selectedTab by remember { mutableIntStateOf(0) }

  // Notice state
  var noticeTitle by remember { mutableStateOf("") }
  var noticeContent by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(NoticeCategory.CIRCULAR) }
  var targetAudience by remember { mutableStateOf("ALL") }
  var eventDate by remember { mutableStateOf("") }
  var categoryDropdownExpanded by remember { mutableStateOf(false) }
  var isDraftingWithAi by remember { mutableStateOf(false) }

  // Grade Announcement state
  var announcementTitle by remember { mutableStateOf("") }
  var announcementMessage by remember { mutableStateOf("") }
  var announcementGrade by remember { mutableStateOf("ALL") }
  var announcementSection by remember { mutableStateOf("ALL") }
  var announcementPriority by remember { mutableStateOf(MessagePriority.NORMAL) }

  // Exam Schedule state
  var examName by remember { mutableStateOf("") }
  var examGrade by remember { mutableStateOf("10") }
  var examSubject by remember { mutableStateOf("") }
  var examDate by remember { mutableStateOf("") }
  var examSessionTime by remember { mutableStateOf("") }
  var examRoom by remember { mutableStateOf("") }
  var examSyllabus by remember { mutableStateOf("") }

  val tabs = remember(notices.size, gradeAnnouncements.size, examSchedules.size, timetableEntries.size) {
    listOf(
      PremiumTabItem("Circulars", Icons.Outlined.Campaign, "tab_office_circulars", notices.size),
      PremiumTabItem("Grade Notices", Icons.Outlined.NotificationsActive, "tab_office_announcements", gradeAnnouncements.size),
      PremiumTabItem("Exam Schedules", Icons.Outlined.Assessment, "tab_office_exams", examSchedules.size),
      PremiumTabItem("Unified Dispatcher", Icons.Outlined.PostAdd, "tab_office_dispatcher"),
      PremiumTabItem("Timetable", Icons.Outlined.Schedule, "tab_office_timetable")
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      PremiumRoleHeader(
        roleLabel = "Administrative Office Desk",
        title = managementUser.name.ifBlank { "Office Administrator" },
        subtitle = "Admissions • Circulars • Exam Schedules",
        icon = Icons.Outlined.BusinessCenter
      )
    }

    PremiumScrollableTabBar(
      tabs = tabs,
      selectedIndex = selectedTab,
      onSelectTab = { selectedTab = it },
      modifier = Modifier.testTag("management_tabs")
    )

    when (selectedTab) {
      0 -> {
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
          item {
            PremiumCard(modifier = Modifier.testTag("publish_circular_card")) {
              SectionHeader(
                title = "Publish Official School Circular",
                subtitle = "Broadcast circulars and event notices school-wide",
                icon = Icons.Outlined.Campaign
              )

              Spacer(modifier = Modifier.height(14.dp))

              OutlinedTextField(
                value = noticeTitle,
                onValueChange = { noticeTitle = it },
                label = { Text("Title / Headline") },
                placeholder = { Text("e.g. Science Exhibition 2026, Pongal Vacation") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = premiumOutlinedTextFieldColors(),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("notice_title_input")
              )

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Circular Body Content",
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.textSecondary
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
                    Text("Drafting...", style = MaterialTheme.typography.labelMedium)
                  } else {
                    Icon(
                      imageVector = Icons.Outlined.AutoAwesome,
                      contentDescription = null,
                      modifier = Modifier.size(15.dp),
                      tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Draft with AI",
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                      color = MaterialTheme.colorScheme.primary
                    )
                  }
                }
              }

              OutlinedTextField(
                value = noticeContent,
                onValueChange = { noticeContent = it },
                label = { Text("Full Description / Details") },
                placeholder = { Text("Enter all event guidelines, timing, and instructions for parents...") },
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                colors = premiumOutlinedTextFieldColors(),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("notice_content_input")
              )

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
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
                    shape = RoundedCornerShape(12.dp),
                    colors = premiumOutlinedTextFieldColors(),
                    modifier = Modifier
                      .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
                      .fillMaxWidth()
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
                    leadingIcon = { Icon(Icons.Outlined.DateRange, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = premiumOutlinedTextFieldColors(),
                    modifier = Modifier.weight(1f)
                  )
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              PremiumPrimaryButton(
                text = "Publish & Notify All Users",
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
                icon = Icons.Outlined.PostAdd,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("publish_notice_btn")
              )
            }
          }

          item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
              title = "Active School Circulars (${notices.size})",
              subtitle = "Recently published notices and events"
            )
          }

          if (notices.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.Campaign,
                title = "No Circulars Published Yet",
                description = "Official circulars published from this desk will appear here."
              )
            }
          } else {
            items(notices) { notice ->
              val tone = when (notice.noticeCategory) {
                NoticeCategory.EVENT -> BadgeTone.WARNING
                NoticeCategory.CIRCULAR -> BadgeTone.NAVY
                NoticeCategory.HOLIDAY -> BadgeTone.SUCCESS
                NoticeCategory.EXAM -> BadgeTone.INFO
              }
              PremiumCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  StatusBadgePill(text = notice.category, tone = tone)
                  Text(
                    text = notice.date,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = notice.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = notice.content,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )

                if (notice.eventDate != null) {
                  Spacer(modifier = Modifier.height(8.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Outlined.Event,
                      contentDescription = null,
                      tint = colors.secondaryBlue,
                      modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Scheduled Date: ${notice.eventDate}",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = colors.secondaryBlue
                    )
                  }
                }
              }
            }
          }
        }
      }

      1 -> {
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
          item {
            PremiumCard(modifier = Modifier.testTag("office_announcement_card")) {
              SectionHeader(
                title = "Dispatch Grade-Level Notice",
                subtitle = "Targeted announcements for specific grades and sections",
                icon = Icons.Outlined.NotificationsActive
              )

              Spacer(modifier = Modifier.height(14.dp))

              Text(
                text = "Target Grade Level",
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
                listOf("ALL", "9", "10", "11", "12").forEach { gr ->
                  PremiumChip(
                    label = if (gr == "ALL") "All Grades" else "Grade $gr",
                    selected = announcementGrade == gr,
                    onClick = { announcementGrade = gr },
                    modifier = Modifier.testTag("office_target_grade_$gr")
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              Text(
                text = "Notice Priority",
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
                MessagePriority.values().forEach { prio ->
                  PremiumChip(
                    label = prio.name,
                    selected = announcementPriority == prio,
                    onClick = { announcementPriority = prio },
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
                shape = RoundedCornerShape(12.dp),
                colors = premiumOutlinedTextFieldColors(),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("office_announcement_title")
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = announcementMessage,
                onValueChange = { announcementMessage = it },
                label = { Text("Message Body") },
                placeholder = { Text("Enter detailed notice text for parents and students...") },
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = premiumOutlinedTextFieldColors(),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("office_announcement_message")
              )

              Spacer(modifier = Modifier.height(16.dp))

              PremiumPrimaryButton(
                text = "Send Target Grade Broadcast",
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
                icon = Icons.Outlined.Campaign,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("office_send_announcement_btn")
              )
            }
          }

          item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
              title = "Broadcast History (${gradeAnnouncements.size})",
              subtitle = "Sent grade-specific communications"
            )
          }

          if (gradeAnnouncements.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.NotificationsActive,
                title = "No Grade Broadcasts Yet",
                description = "Announcements dispatched to grade cohorts will appear here."
              )
            }
          } else {
            items(gradeAnnouncements) { ann ->
              val tone = when (ann.messagePriority) {
                MessagePriority.URGENT -> BadgeTone.ERROR
                MessagePriority.IMPORTANT -> BadgeTone.WARNING
                MessagePriority.NORMAL -> BadgeTone.NAVY
              }
              PremiumCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  StatusBadgePill(text = ann.messagePriority.name, tone = tone)
                  Text(
                    text = if (ann.targetGrade == "ALL") "All Grades" else "Grade ${ann.targetGrade}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.secondaryBlue
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = ann.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = ann.message,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = "By ${ann.senderName} (${ann.senderRole}) • ${ann.dateStr.ifBlank { "Recent" }}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary
                )
              }
            }
          }
        }
      }

      2 -> {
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
          item {
            PremiumCard(modifier = Modifier.testTag("add_exam_schedule_card")) {
              SectionHeader(
                title = "Post Exam Assessment Schedule",
                subtitle = "Publish exam dates, halls, and syllabus scope",
                icon = Icons.Outlined.Assessment
              )

              Spacer(modifier = Modifier.height(14.dp))

              OutlinedTextField(
                value = examName,
                onValueChange = { examName = it },
                label = { Text("Examination Series") },
                placeholder = { Text("e.g. Half-Yearly, Quarterly, Board Revision") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = premiumOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
              )

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = examGrade,
                  onValueChange = { examGrade = it },
                  label = { Text("Grade (e.g. 10)") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  colors = premiumOutlinedTextFieldColors(),
                  modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                  value = examSubject,
                  onValueChange = { examSubject = it },
                  label = { Text("Subject") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  colors = premiumOutlinedTextFieldColors(),
                  modifier = Modifier.weight(1f)
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = examDate,
                  onValueChange = { examDate = it },
                  label = { Text("Exam Date") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  colors = premiumOutlinedTextFieldColors(),
                  modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                  value = examSessionTime,
                  onValueChange = { examSessionTime = it },
                  label = { Text("Timing") },
                  singleLine = true,
                  shape = RoundedCornerShape(12.dp),
                  colors = premiumOutlinedTextFieldColors(),
                  modifier = Modifier.weight(1f)
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = examRoom,
                onValueChange = { examRoom = it },
                label = { Text("Hall / Room Allocation") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = premiumOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = examSyllabus,
                onValueChange = { examSyllabus = it },
                label = { Text("Syllabus Scope") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = premiumOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
              )

              Spacer(modifier = Modifier.height(16.dp))

              PremiumPrimaryButton(
                text = "Publish Exam Schedule to Firestore",
                onClick = {
                  if (examName.isNotBlank() && examSubject.isNotBlank() && examDate.isNotBlank()) {
                    val item = ExamScheduleItem(
                      id = "exam_${System.currentTimeMillis()}",
                      examTitle = examName.trim(),
                      grade = examGrade.trim(),
                      subject = examSubject.trim(),
                      examDate = examDate.trim(),
                      sessionTime = examSessionTime.trim(),
                      roomNumber = examRoom.trim(),
                      syllabusScope = examSyllabus.trim()
                    )
                    onAddExamSchedule(item)
                    examSubject = ""
                  }
                },
                enabled = examName.isNotBlank() && examSubject.isNotBlank() && examDate.isNotBlank(),
                icon = Icons.Outlined.Add,
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("save_exam_schedule_btn")
              )
            }
          }

          item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
              title = "Published Exam Schedules (${examSchedules.size})",
              subtitle = "Active examination timetable"
            )
          }

          if (examSchedules.isEmpty()) {
            item {
              EmptyStateCard(
                icon = Icons.Outlined.Assessment,
                title = "No Exam Schedules Published",
                description = "Add assessment schedules above to sync them with student portals."
              )
            }
          } else {
            items(examSchedules) { schedule ->
              PremiumCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  StatusBadgePill(
                    text = "Grade ${schedule.grade} • ${schedule.subject}",
                    tone = BadgeTone.NAVY
                  )
                  Text(
                    text = schedule.examDate,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = schedule.examTitle,
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Outlined.Timer,
                    contentDescription = null,
                    tint = colors.secondaryBlue,
                    modifier = Modifier.size(15.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Time: ${schedule.sessionTime}  •  Room: ${schedule.roomNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary
                  )
                }

                if (schedule.syllabusScope.isNotBlank()) {
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "Syllabus: ${schedule.syllabusScope}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                  )
                }
              }
            }
          }
        }
      }

      3 -> {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = 24.dp + navBarBottom
          )
        ) {
          item {
            UnifiedNotificationManager(
              vanRoutes = vanRoutes,
              students = students,
              recentNotices = notices,
              onPublishWholeSchoolCircular = { title, content, category, audience, _ ->
                onPublishNotice(title, content, category, audience, null)
              },
              onAssignClassHomework = onAssignHomework,
              onDispatchVanDelayAlert = onDispatchVanDelay,
              onAiDraftRequest = { topic, onResult ->
                onDraftCircularWithAi(topic, "School Community", "Official Announcement", onResult)
              }
            )
          }
        }
      }

      4 -> {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = 24.dp + navBarBottom
          )
        ) {
          item {
            val classes = (students.map { it.classSection } + listOf("10-A", "10-B", "8-A", "12-A")).distinct()
            com.example.ui.components.TimetableScheduleView(
              entries = timetableEntries,
              availableClasses = classes,
              initialClassSection = classes.firstOrNull() ?: "10-A",
              canEdit = true,
              currentTeacherId = managementUser.id,
              currentTeacherName = managementUser.name,
              onSaveEntry = onSaveTimetableEntry,
              onDeleteEntry = onDeleteTimetableEntry
            )
          }
        }
      }
    }
  }
}
