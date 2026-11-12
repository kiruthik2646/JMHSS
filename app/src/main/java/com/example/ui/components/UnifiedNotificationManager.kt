package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.VanRoute
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusPresentGreen

private data class NavMode(val index: Int, val label: String, val tag: String)

/**
 * Unified Notification Management System for Administrators (Principal, Correspondent, Office Staff)
 * Enables targeting:
 * 1. Whole-School Announcements & Circulars
 * 2. Class-Targeted Homework & Academic Tasks
 * 3. Van-Route Specific Transport Delay & Transit Alerts
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedNotificationManager(
  vanRoutes: List<VanRoute>,
  students: List<Student> = emptyList(),
  recentNotices: List<SchoolNotice> = emptyList(),
  onPublishWholeSchoolCircular: (title: String, content: String, category: NoticeCategory, audience: String, targetClasses: List<String>) -> Unit,
  onAssignClassHomework: (title: String, subject: String, description: String, targetClasses: List<String>, dueDate: String, priority: String) -> Unit,
  onDispatchVanDelayAlert: (routeId: String, delayMessage: String) -> Unit,
  onAiDraftRequest: ((prompt: String, onComplete: (String) -> Unit) -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  var activeMode by remember { mutableIntStateOf(0) } // 0: Whole School, 1: Class Homework, 2: Van Delay Alerts, 3: Log History

  val standardClasses = listOf(
    "Pre-KG", "LKG-A", "LKG-B", "UKG-A", "UKG-B",
    "1-A", "1-B", "2-A", "3-A", "4-A", "5-A",
    "6-A", "6-B", "7-A", "7-B", "8-A", "8-B",
    "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B"
  )

  Column(modifier = modifier.fillMaxWidth()) {
    // Header Banner
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = SchoolMaroonPrimary,
      shadowElevation = 3.dp,
      modifier = Modifier.fillMaxWidth().testTag("unified_notification_banner")
    ) {
      Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(GoldContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Campaign,
            contentDescription = "Notification Center",
            tint = SchoolMaroonDark,
            modifier = Modifier.size(26.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Unified Notification Dispatcher",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
          Text(
            text = "Targeted circulars, class homework, and van delay alerts",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 4 Mode Navigation Pills
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      val modes = listOf(
        NavMode(0, "📢 Whole School", "tab_mode_school"),
        NavMode(1, "📝 Class Homework", "tab_mode_homework"),
        NavMode(2, "🚌 Van Delays", "tab_mode_van"),
        NavMode(3, "📋 Dispatch Log", "tab_mode_history")
      )

      modes.forEach { item ->
        val isSelected = activeMode == item.index
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (isSelected) SchoolMaroonPrimary else Color(0xFFF1F5F9),
          border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color(0xFFCBD5E1)),
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { activeMode = item.index }
            .testTag(item.tag)
        ) {
          Text(
            text = item.label,
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (isSelected) Color.White else Color(0xFF1E293B),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // MODE 0: WHOLE-SCHOOL ANNOUNCEMENTS
    if (activeMode == 0) {
      WholeSchoolAnnouncementPane(
        standardClasses = standardClasses,
        onPublish = onPublishWholeSchoolCircular,
        onAiDraft = onAiDraftRequest
      )
    }

    // MODE 1: CLASS-TARGETED HOMEWORK DISPATCHER
    if (activeMode == 1) {
      ClassTargetedHomeworkPane(
        standardClasses = standardClasses,
        onAssignHomework = onAssignClassHomework,
        onAiDraft = onAiDraftRequest
      )
    }

    // MODE 2: VAN-ROUTE TRANSIT DELAY ALERTS
    if (activeMode == 2) {
      VanRouteDelayAlertPane(
        vanRoutes = vanRoutes,
        students = students,
        onDispatchVanAlert = onDispatchVanDelayAlert
      )
    }

    // MODE 3: DISPATCH LOG & AUDIT
    if (activeMode == 3) {
      DispatchLogHistoryPane(notices = recentNotices)
    }
  }
}

/**
 * Sub-Pane 1: Whole-School Announcement & Circular Dispatcher
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WholeSchoolAnnouncementPane(
  standardClasses: List<String>,
  onPublish: (title: String, content: String, category: NoticeCategory, audience: String, targetClasses: List<String>) -> Unit,
  onAiDraft: ((prompt: String, onComplete: (String) -> Unit) -> Unit)?
) {
  var title by remember { mutableStateOf("") }
  var content by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(NoticeCategory.CIRCULAR) }
  var categoryDropdownExpanded by remember { mutableStateOf(false) }
  var targetAudience by remember { mutableStateOf("All School") }
  var isTargetAllClasses by remember { mutableStateOf(true) }
  var selectedClasses by remember { mutableStateOf<List<String>>(emptyList()) }
  var isAiDrafting by remember { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth().testTag("pane_whole_school")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Campaign, contentDescription = null, tint = SchoolMaroonPrimary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Create Whole-School Circular & Push Notification",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Category Dropdown
      ExposedDropdownMenuBox(
        expanded = categoryDropdownExpanded,
        onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
        modifier = Modifier.fillMaxWidth()
      ) {
        OutlinedTextField(
          value = selectedCategory.displayName,
          onValueChange = {},
          readOnly = true,
          label = { Text("Circular Category") },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
          modifier = Modifier.menuAnchor().fillMaxWidth().testTag("circular_category_dropdown")
        )
        ExposedDropdownMenu(
          expanded = categoryDropdownExpanded,
          onDismissRequest = { categoryDropdownExpanded = false }
        ) {
          NoticeCategory.values().forEach { cat ->
            DropdownMenuItem(
              text = { Text(cat.displayName) },
              onClick = {
                selectedCategory = cat
                categoryDropdownExpanded = false
              }
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Target Audience Selection
      Text(
        text = "Target Audience:",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFF334155)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        listOf("All School", "Parents Only", "Teachers Only", "Staff Only").forEach { aud ->
          val isSel = targetAudience == aud
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isSel) SchoolMaroonPrimary else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, if (isSel) GoldAccent else Color(0xFFCBD5E1)),
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(8.dp))
              .clickable { targetAudience = aud }
          ) {
            Text(
              text = aud,
              fontSize = 11.sp,
              fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
              color = if (isSel) Color.White else Color(0xFF334155),
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(vertical = 7.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Class Targeting (All Classes vs Specific Classes)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (isTargetAllClasses) "Scope: Entire Institution (Pre-KG to 12th)" else "Scope: Specific Classes Selected (${selectedClasses.size})",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
        TextButton(
          onClick = { isTargetAllClasses = !isTargetAllClasses },
          modifier = Modifier.testTag("toggle_class_scope_btn")
        ) {
          Text(if (isTargetAllClasses) "Select Specific Classes" else "Target All School", fontSize = 11.sp)
        }
      }

      if (!isTargetAllClasses) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          standardClasses.forEach { cls ->
            val isSelected = selectedClasses.contains(cls)
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (isSelected) GoldContainer else Color(0xFFF1F5F9),
              border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color(0xFFCBD5E1)),
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  selectedClasses = if (isSelected) selectedClasses.filter { it != cls } else selectedClasses + cls
                }
            ) {
              Text(
                text = cls,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) SchoolMaroonDark else Color(0xFF334155),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      Spacer(modifier = Modifier.height(6.dp))

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Circular Title *") },
        placeholder = { Text("e.g. Annual Sports Meet 2026 or Term 2 Holiday Notice") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("circular_title_input")
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = content,
        onValueChange = { content = it },
        label = { Text("Circular Message / Content *") },
        placeholder = { Text("Enter detailed notification content...") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth().testTag("circular_content_input")
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Gemini AI Draft Button
      if (onAiDraft != null) {
        OutlinedButton(
          onClick = {
            if (title.isNotBlank()) {
              isAiDrafting = true
              onAiDraft(title) { drafted ->
                content = drafted
                isAiDrafting = false
              }
            }
          },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth().testTag("ai_draft_circular_btn")
        ) {
          Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isAiDrafting) "Drafting with Gemini..." else "✨ Draft Announcement with Gemini AI", fontSize = 12.sp, color = SchoolMaroonDark)
        }
        Spacer(modifier = Modifier.height(10.dp))
      }

      Button(
        onClick = {
          val classesToSend = if (isTargetAllClasses || selectedClasses.isEmpty()) listOf("All") else selectedClasses
          onPublish(title.trim(), content.trim(), selectedCategory, targetAudience, classesToSend)
          title = ""
          content = ""
        },
        enabled = title.isNotBlank() && content.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dispatch_circular_push_btn")
      ) {
        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Dispatch Whole-School Push Notification", fontWeight = FontWeight.Bold, fontSize = 13.sp)
      }
    }
  }
}

/**
 * Sub-Pane 2: Class-Targeted Homework Dispatcher
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClassTargetedHomeworkPane(
  standardClasses: List<String>,
  onAssignHomework: (title: String, subject: String, description: String, targetClasses: List<String>, dueDate: String, priority: String) -> Unit,
  onAiDraft: ((prompt: String, onComplete: (String) -> Unit) -> Unit)?
) {
  var selectedClasses by remember { mutableStateOf(listOf("10-A")) }
  var subject by remember { mutableStateOf("Mathematics") }
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var dueDate by remember { mutableStateOf("Tomorrow (09:00 AM)") }
  var priority by remember { mutableStateOf("NORMAL") }
  var isAiDrafting by remember { mutableStateOf(false) }

  val commonSubjects = listOf("Mathematics", "Science", "Social Studies", "English", "Tamil", "Physics", "Chemistry", "Computer Science", "Biology")

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth().testTag("pane_class_homework")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.MenuBook, contentDescription = null, tint = SchoolMaroonPrimary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Target Specific Classes for Homework",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Target Classes Multi-Selection
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Selected Classes: ${selectedClasses.size} (${selectedClasses.joinToString(", ")})",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
        Row {
          TextButton(onClick = { selectedClasses = listOf("10-A", "10-B") }) {
            Text("10th", fontSize = 10.sp)
          }
          TextButton(onClick = { selectedClasses = listOf("12-A", "12-B") }) {
            Text("12th", fontSize = 10.sp)
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        standardClasses.forEach { cls ->
          val isSelected = selectedClasses.contains(cls)
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isSelected) SchoolMaroonPrimary else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color(0xFFCBD5E1)),
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable {
                selectedClasses = if (isSelected) selectedClasses.filter { it != cls } else selectedClasses + cls
              }
              .testTag("hw_target_class_$cls")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (isSelected) {
                Icon(Icons.Default.Check, null, tint = GoldAccent, modifier = Modifier.size(11.dp))
                Spacer(modifier = Modifier.width(3.dp))
              }
              Text(
                text = cls,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else Color(0xFF334155)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Subject Selector
      Text(
        text = "Select Subject:",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFF334155)
      )
      Spacer(modifier = Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        commonSubjects.forEach { subj ->
          val isSelected = subject == subj
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isSelected) GoldContainer else Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color(0xFFCBD5E1)),
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { subject = subj }
          ) {
            Text(
              text = subj,
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
              color = if (isSelected) SchoolMaroonDark else Color(0xFF334155),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text("Homework Title *") },
        placeholder = { Text("e.g. Chapter 4 Trigonometry Problem Set 4.2") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("hw_title_input")
      )

      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = description,
        onValueChange = { description = it },
        label = { Text("Assignment Instructions / Problems *") },
        placeholder = { Text("Solve questions 1 through 10 in fair notebook...") },
        minLines = 3,
        modifier = Modifier.fillMaxWidth().testTag("hw_desc_input")
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = dueDate,
          onValueChange = { dueDate = it },
          label = { Text("Due Date / Time") },
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("hw_due_date_input")
        )

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (priority == "URGENT") Color(0xFFFEE2E2) else Color(0xFFF1F5F9),
          border = BorderStroke(1.dp, if (priority == "URGENT") Color(0xFFEF4444) else Color(0xFFCBD5E1)),
          modifier = Modifier
            .weight(0.7f)
            .height(56.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { priority = if (priority == "NORMAL") "URGENT" else "NORMAL" }
        ) {
          Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Text(text = "Priority", fontSize = 10.sp, color = Color(0xFF475569))
            Text(
              text = priority,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = if (priority == "URGENT") Color(0xFFDC2626) else SchoolMaroonDark
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      if (onAiDraft != null) {
        OutlinedButton(
          onClick = {
            if (title.isNotBlank()) {
              isAiDrafting = true
              onAiDraft("Homework prompt for $subject: $title") { generated ->
                description = generated
                isAiDrafting = false
              }
            }
          },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Default.AutoAwesome, null, tint = GoldAccent, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isAiDrafting) "Generating with Gemini..." else "✨ Generate Problems with Gemini AI", fontSize = 12.sp, color = SchoolMaroonDark)
        }
        Spacer(modifier = Modifier.height(10.dp))
      }

      Button(
        onClick = {
          onAssignHomework(title.trim(), subject, description.trim(), selectedClasses, dueDate, priority)
          title = ""
          description = ""
        },
        enabled = title.isNotBlank() && description.isNotBlank() && selectedClasses.isNotEmpty(),
        colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dispatch_class_hw_btn")
      ) {
        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Dispatch Homework Push to Selected Classes", fontWeight = FontWeight.Bold, fontSize = 13.sp)
      }
    }
  }
}

/**
 * Sub-Pane 3: Van-Route Delay & Transport Alerts
 */
@Composable
private fun VanRouteDelayAlertPane(
  vanRoutes: List<VanRoute>,
  students: List<Student>,
  onDispatchVanAlert: (routeId: String, delayMessage: String) -> Unit
) {
  var selectedRouteId by remember { mutableStateOf(vanRoutes.firstOrNull()?.id ?: "route-4") }
  val activeRoute = vanRoutes.firstOrNull { it.id == selectedRouteId } ?: vanRoutes.firstOrNull()

  var delayReason by remember { mutableStateOf("15 min delay due to heavy traffic on Palladam Road") }
  val passengersCount = students.count { it.vanRouteId == selectedRouteId }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth().testTag("pane_van_delays")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = SchoolMaroonPrimary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Van-Route Specific Transport Delay Dispatcher",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Only students and parents assigned to the selected school van will receive this alert.",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Van Route Selection Chips
      Text(
        text = "Select School Van Route:",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFF334155)
      )
      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        vanRoutes.forEach { route ->
          val isSelected = route.id == selectedRouteId
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isSelected) SchoolMaroonPrimary else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color(0xFFCBD5E1)),
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .clickable { selectedRouteId = route.id }
              .testTag("select_van_route_${route.id}")
          ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
              Text(
                text = route.routeName,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color.White else Color(0xFF1E293B)
              )
              Text(
                text = "${route.vehicleNumber} • Driver: ${route.driverName}",
                fontSize = 9.sp,
                color = if (isSelected) GoldContainer else Color(0xFF64748B)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Active Van Status Card
      if (activeRoute != null) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "Targeted Fleet: ${activeRoute.routeName}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(
                text = "Driver: ${activeRoute.driverName} (${activeRoute.driverPhone})",
                fontSize = 11.sp,
                color = Color(0xFF475569)
              )
              Text(
                text = "Next Designated Stop: ${activeRoute.nextStop}",
                fontSize = 10.sp,
                color = Color(0xFF64748B)
              )
            }
            Surface(shape = RoundedCornerShape(8.dp), color = GoldContainer) {
              Text(
                text = "$passengersCount Students",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SchoolMaroonDark,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
      }

      // Quick 1-Tap Delay Presets
      Text(
        text = "Quick Delay Presets:",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFF334155)
      )
      Spacer(modifier = Modifier.height(6.dp))

      val delayPresets = listOf(
        "⏱️ 10-15 Min Delay: Heavy traffic on Palladam Road",
        "⏱️ 20-25 Min Delay: Rain & slow morning transit",
        "🔧 Mechanical check: Alternate van deployed, 15 min delay",
        "🚦 Route Diversion: Approaching via Arulpuram Ring Road",
        "✅ Van arrived safely at JMHSS campus depot"
      )

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        delayPresets.forEach { preset ->
          val isSelected = delayReason == preset
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isSelected) GoldContainer else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color(0xFFE2E8F0)),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .clickable { delayReason = preset }
          ) {
            Text(
              text = preset,
              fontSize = 11.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
              color = if (isSelected) SchoolMaroonDark else Color(0xFF334155),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = delayReason,
        onValueChange = { delayReason = it },
        label = { Text("Custom Delay Message / Van Alert *") },
        placeholder = { Text("Enter specific delay reason and expected arrival time...") },
        minLines = 2,
        modifier = Modifier.fillMaxWidth().testTag("van_delay_custom_input")
      )

      Spacer(modifier = Modifier.height(12.dp))

      Button(
        onClick = {
          onDispatchVanAlert(selectedRouteId, delayReason.trim())
        },
        enabled = delayReason.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dispatch_van_delay_push_btn")
      ) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Dispatch Van Alert to Route Passengers & Parents",
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = Color.White
        )
      }
    }
  }
}

/**
 * Sub-Pane 4: Dispatch Log & History
 */
@Composable
private fun DispatchLogHistoryPane(notices: List<SchoolNotice>) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth().testTag("pane_dispatch_history")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.History, contentDescription = null, tint = SchoolMaroonPrimary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Broadcast & Push Notification History",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
      }
      Spacer(modifier = Modifier.height(10.dp))

      if (notices.isEmpty()) {
        Text("No recent broadcasts recorded.", fontSize = 12.sp, color = Color(0xFF64748B))
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          notices.take(8).forEach { notice ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = GoldContainer
                  ) {
                    Text(
                      text = notice.noticeCategory.displayName,
                      fontSize = 9.sp,
                      fontWeight = FontWeight.Bold,
                      color = SchoolMaroonDark,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                  Text(
                    text = "Delivered ✓",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = StatusPresentGreen
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = notice.title,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  color = Color(0xFF1E293B)
                )
                Text(
                  text = notice.content,
                  fontSize = 11.sp,
                  color = Color(0xFF475569),
                  maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Audience: ${notice.targetAudience} • Target: ${if (notice.targetClasses.isEmpty()) "All School" else notice.targetClasses.joinToString()}",
                  fontSize = 10.sp,
                  color = Color(0xFF64748B)
                )
              }
            }
          }
        }
      }
    }
  }
}
