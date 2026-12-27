package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.NoticeCategory
import com.example.data.model.SchoolNotice
import com.example.data.model.Student
import com.example.data.model.VanRoute
import com.example.ui.theme.appColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class NavMode(val index: Int, val label: String, val icon: ImageVector, val tag: String)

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
  var activeMode by remember { mutableIntStateOf(0) }

  val standardClasses = listOf(
    "Pre-KG", "LKG-A", "LKG-B", "UKG-A", "UKG-B",
    "1-A", "1-B", "2-A", "3-A", "4-A", "5-A",
    "6-A", "6-B", "7-A", "7-B", "8-A", "8-B",
    "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B"
  )

  Column(modifier = modifier.fillMaxWidth()) {
    PremiumRoleHeader(
      title = "Unified Notification Dispatcher",
      subtitle = "Targeted school circulars, class homework, and van transit alerts",
      roleLabel = "Broadcast Center",
      icon = Icons.Outlined.Campaign,
      modifier = Modifier.testTag("unified_notification_banner")
    )

    Spacer(modifier = Modifier.height(14.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      val modes = listOf(
        NavMode(0, "Whole School", Icons.Outlined.Campaign, "tab_mode_school"),
        NavMode(1, "Class Homework", androidx.compose.material.icons.Icons.AutoMirrored.Outlined.MenuBook, "tab_mode_homework"),
        NavMode(2, "Van Delays", Icons.Outlined.DirectionsBus, "tab_mode_van"),
        NavMode(3, "Dispatch Log", Icons.Outlined.History, "tab_mode_history")
      )

      modes.forEach { item ->
        PremiumChip(
          label = item.label,
          selected = activeMode == item.index,
          onClick = { activeMode = item.index },
          icon = item.icon,
          modifier = Modifier.testTag(item.tag)
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    when (activeMode) {
      0 -> WholeSchoolAnnouncementPane(
        standardClasses = standardClasses,
        onPublish = onPublishWholeSchoolCircular,
        onAiDraft = onAiDraftRequest
      )
      1 -> ClassTargetedHomeworkPane(
        standardClasses = standardClasses,
        onAssignHomework = onAssignClassHomework,
        onAiDraft = onAiDraftRequest
      )
      2 -> VanRouteDelayAlertPane(
        vanRoutes = vanRoutes,
        students = students,
        onDispatchVanAlert = onDispatchVanDelayAlert
      )
      3 -> DispatchLogHistoryPane(notices = recentNotices)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WholeSchoolAnnouncementPane(
  standardClasses: List<String>,
  onPublish: (title: String, content: String, category: NoticeCategory, audience: String, targetClasses: List<String>) -> Unit,
  onAiDraft: ((prompt: String, onComplete: (String) -> Unit) -> Unit)?
) {
  val colors = MaterialTheme.appColors
  var title by remember { mutableStateOf("") }
  var content by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(NoticeCategory.CIRCULAR) }
  var categoryDropdownExpanded by remember { mutableStateOf(false) }
  var targetAudience by remember { mutableStateOf("All School") }
  var isTargetAllClasses by remember { mutableStateOf(true) }
  var selectedClasses by remember { mutableStateOf<List<String>>(emptyList()) }
  var isAiDrafting by remember { mutableStateOf(false) }

  PremiumCard(modifier = Modifier.testTag("pane_whole_school")) {
    SectionHeader(
      title = "Whole-School Circular",
      subtitle = "Push notification & official announcement",
      icon = Icons.Outlined.Campaign
    )

    Spacer(modifier = Modifier.height(14.dp))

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
        shape = RoundedCornerShape(12.dp),
        colors = premiumOutlinedTextFieldColors(),
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
        modifier = Modifier
          .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
          .fillMaxWidth()
          .testTag("circular_category_dropdown")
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

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Target Audience",
      style = MaterialTheme.typography.labelMedium,
      color = colors.textSecondary
    )
    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      listOf("All School", "Parents Only", "Teachers Only", "Staff Only").forEach { aud ->
        PremiumChip(
          label = aud,
          selected = targetAudience == aud,
          onClick = { targetAudience = aud }
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = if (isTargetAllClasses) "Scope: Entire Institution" else "Scope: ${selectedClasses.size} Classes Selected",
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = colors.textPrimary
      )
      TextButton(
        onClick = { isTargetAllClasses = !isTargetAllClasses },
        modifier = Modifier.testTag("toggle_class_scope_btn")
      ) {
        Text(
          text = if (isTargetAllClasses) "Select Classes" else "Target All",
          style = MaterialTheme.typography.labelMedium
        )
      }
    }

    if (!isTargetAllClasses) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        standardClasses.forEach { cls ->
          val isSelected = selectedClasses.contains(cls)
          PremiumChip(
            label = cls,
            selected = isSelected,
            onClick = {
              selectedClasses = if (isSelected) selectedClasses.filter { it != cls } else selectedClasses + cls
            }
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
    }

    OutlinedTextField(
      value = title,
      onValueChange = { title = it },
      label = { Text("Circular Title *") },
      placeholder = { Text("e.g. Annual Sports Meet 2026") },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = premiumOutlinedTextFieldColors(),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("circular_title_input")
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
      value = content,
      onValueChange = { content = it },
      label = { Text("Circular Message *") },
      placeholder = { Text("Enter official circular content...") },
      minLines = 3,
      shape = RoundedCornerShape(12.dp),
      colors = premiumOutlinedTextFieldColors(),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("circular_content_input")
    )

    if (onAiDraft != null) {
      Spacer(modifier = Modifier.height(10.dp))
      PremiumSecondaryButton(
        text = if (isAiDrafting) "Drafting..." else "Draft Circular with AI",
        onClick = {
          if (title.isNotBlank()) {
            isAiDrafting = true
            onAiDraft(title) { drafted ->
              content = drafted
              isAiDrafting = false
            }
          }
        },
        icon = Icons.Outlined.AutoAwesome,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("ai_draft_circular_btn")
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    PremiumPrimaryButton(
      text = "Dispatch Circular Push",
      onClick = {
        val classesToSend = if (isTargetAllClasses || selectedClasses.isEmpty()) listOf("All") else selectedClasses
        onPublish(title.trim(), content.trim(), selectedCategory, targetAudience, classesToSend)
        title = ""
        content = ""
      },
      enabled = title.isNotBlank() && content.isNotBlank(),
      icon = Icons.AutoMirrored.Outlined.Send,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dispatch_circular_push_btn")
    )
  }
}

@Composable
private fun ClassTargetedHomeworkPane(
  standardClasses: List<String>,
  onAssignHomework: (title: String, subject: String, description: String, targetClasses: List<String>, dueDate: String, priority: String) -> Unit,
  onAiDraft: ((prompt: String, onComplete: (String) -> Unit) -> Unit)?
) {
  val colors = MaterialTheme.appColors
  var selectedClasses by remember { mutableStateOf<List<String>>(emptyList()) }
  var subject by remember { mutableStateOf("") }
  var title by remember { mutableStateOf("") }
  var description by remember { mutableStateOf("") }
  var dueDate by remember {
    mutableStateOf(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()))
  }
  var priority by remember { mutableStateOf("NORMAL") }
  var isAiDrafting by remember { mutableStateOf(false) }

  val commonSubjects = listOf(
    "Mathematics", "Science", "Social Studies", "English",
    "Tamil", "Physics", "Chemistry", "Computer Science", "Biology"
  )

  PremiumCard(modifier = Modifier.testTag("pane_class_homework")) {
    SectionHeader(
      title = "Class-Targeted Homework",
      subtitle = "Assign tasks directly to specific classes",
      icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.MenuBook
    )

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Selected: ${selectedClasses.size} ${if (selectedClasses.isNotEmpty()) "(${selectedClasses.joinToString(", ")})" else ""}",
        style = MaterialTheme.typography.labelMedium,
        color = colors.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f)
      )
      Row {
        TextButton(onClick = { selectedClasses = listOf("10-A", "10-B") }) {
          Text("10th", style = MaterialTheme.typography.labelSmall)
        }
        TextButton(onClick = { selectedClasses = listOf("12-A", "12-B") }) {
          Text("12th", style = MaterialTheme.typography.labelSmall)
        }
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      standardClasses.forEach { cls ->
        val isSelected = selectedClasses.contains(cls)
        PremiumChip(
          label = cls,
          selected = isSelected,
          onClick = {
            selectedClasses = if (isSelected) selectedClasses.filter { it != cls } else selectedClasses + cls
          },
          modifier = Modifier.testTag("hw_target_class_$cls")
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Subject",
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
      commonSubjects.forEach { subj ->
        PremiumChip(
          label = subj,
          selected = subject == subj,
          onClick = { subject = subj }
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
      value = title,
      onValueChange = { title = it },
      label = { Text("Homework Title *") },
      placeholder = { Text("e.g. Chapter 4 Trigonometry Exercise 4.2") },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = premiumOutlinedTextFieldColors(),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("hw_title_input")
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
      value = description,
      onValueChange = { description = it },
      label = { Text("Instructions *") },
      placeholder = { Text("Solve questions 1 to 10 in fair notebook...") },
      minLines = 3,
      shape = RoundedCornerShape(12.dp),
      colors = premiumOutlinedTextFieldColors(),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("hw_desc_input")
    )

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedTextField(
        value = dueDate,
        onValueChange = { dueDate = it },
        label = { Text("Due Date") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = premiumOutlinedTextFieldColors(),
        modifier = Modifier
          .weight(1f)
          .testTag("hw_due_date_input")
      )

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (priority == "URGENT") colors.errorContainer else colors.subCardBackground,
        border = BorderStroke(1.dp, if (priority == "URGENT") colors.error else colors.border),
        modifier = Modifier
          .weight(0.75f)
          .height(56.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { priority = if (priority == "NORMAL") "URGENT" else "NORMAL" }
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(
            text = "Priority",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
          )
          Text(
            text = priority,
            style = MaterialTheme.typography.labelLarge,
            color = if (priority == "URGENT") colors.error else colors.textPrimary
          )
        }
      }
    }

    if (onAiDraft != null) {
      Spacer(modifier = Modifier.height(10.dp))
      PremiumSecondaryButton(
        text = if (isAiDrafting) "Generating..." else "Generate Problems with AI",
        onClick = {
          if (title.isNotBlank()) {
            isAiDrafting = true
            onAiDraft("Homework prompt for $subject: $title") { generated ->
              description = generated
              isAiDrafting = false
            }
          }
        },
        icon = Icons.Outlined.AutoAwesome,
        modifier = Modifier.fillMaxWidth()
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    PremiumPrimaryButton(
      text = "Dispatch Homework Notification",
      onClick = {
        onAssignHomework(title.trim(), subject.trim(), description.trim(), selectedClasses, dueDate.trim(), priority)
        title = ""
        description = ""
      },
      enabled = title.isNotBlank() && subject.isNotBlank() && description.isNotBlank() && selectedClasses.isNotEmpty(),
      icon = Icons.AutoMirrored.Outlined.Send,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dispatch_class_hw_btn")
    )
  }
}

@Composable
private fun VanRouteDelayAlertPane(
  vanRoutes: List<VanRoute>,
  students: List<Student>,
  onDispatchVanAlert: (routeId: String, delayMessage: String) -> Unit
) {
  val colors = MaterialTheme.appColors
  var selectedRouteId by remember(vanRoutes) { mutableStateOf(vanRoutes.firstOrNull()?.id ?: "") }
  val activeRoute = vanRoutes.firstOrNull { it.id == selectedRouteId } ?: vanRoutes.firstOrNull()

  var delayReason by remember { mutableStateOf("") }
  val passengersCount = students.count { it.vanRouteId == (activeRoute?.id ?: selectedRouteId) && selectedRouteId.isNotBlank() }

  PremiumCard(modifier = Modifier.testTag("pane_van_delays")) {
    SectionHeader(
      title = "Van Transit & Delay Alerts",
      subtitle = "Alerts reach only students and parents assigned to the selected van",
      icon = Icons.Outlined.DirectionsBus
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Select School Van",
      style = MaterialTheme.typography.labelMedium,
      color = colors.textSecondary
    )
    Spacer(modifier = Modifier.height(6.dp))

    if (vanRoutes.isEmpty()) {
      Text(
        text = "No school vans registered yet. Drivers or routes added by the Principal will appear here.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary
      )
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        vanRoutes.forEach { route ->
          val isSelected = route.id == (activeRoute?.id ?: selectedRouteId)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) MaterialTheme.colorScheme.primary else colors.subCardBackground,
            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else colors.border),
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .clickable { selectedRouteId = route.id }
              .testTag("select_van_route_${route.id}")
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
              Text(
                text = route.displayBusName,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary
              )
              Text(
                text = "${route.vehicleNumber} · ${route.driverName}",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else colors.textSecondary
              )
            }
          }
        }
      }
    }

    if (activeRoute != null) {
      Spacer(modifier = Modifier.height(12.dp))
      PremiumSubCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = activeRoute.displayBusName,
              style = MaterialTheme.typography.titleSmall,
              color = colors.textPrimary
            )
            Text(
              text = "Driver: ${activeRoute.driverName} (${activeRoute.driverPhone})",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
            Text(
              text = "Next Stop: ${activeRoute.nextStop}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.textSecondary
            )
          }
          StatusBadgePill(text = "$passengersCount Students", tone = BadgeTone.NAVY)
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Quick Presets",
      style = MaterialTheme.typography.labelMedium,
      color = colors.textSecondary
    )
    Spacer(modifier = Modifier.height(6.dp))

    val delayPresets = listOf(
      "10-15 Min Delay: Heavy traffic on Palladam Road",
      "20-25 Min Delay: Rain and slow morning transit",
      "Mechanical check: Alternate van deployed, 15 min delay",
      "Route Diversion: Approaching via Arulpuram Ring Road",
      "Van arrived safely at JMHSS campus depot"
    )

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      delayPresets.forEach { preset ->
        val isSelected = delayReason == preset
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (isSelected) colors.secondaryBlueContainer else colors.subCardBackground,
          border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else colors.border),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { delayReason = preset }
        ) {
          Text(
            text = preset,
            style = MaterialTheme.typography.bodySmall.copy(
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (isSelected) MaterialTheme.colorScheme.primary else colors.textPrimary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
      value = delayReason,
      onValueChange = { delayReason = it },
      label = { Text("Delay Message / Van Alert *") },
      placeholder = { Text("Enter delay reason and expected arrival...") },
      minLines = 2,
      shape = RoundedCornerShape(12.dp),
      colors = premiumOutlinedTextFieldColors(),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("van_delay_custom_input")
    )

    Spacer(modifier = Modifier.height(12.dp))

    PremiumPrimaryButton(
      text = "Send Van Alert to Passengers",
      onClick = {
        val targetId = activeRoute?.id ?: selectedRouteId
        if (targetId.isNotBlank()) {
          onDispatchVanAlert(targetId, delayReason.trim())
          delayReason = ""
        }
      },
      enabled = activeRoute != null && delayReason.isNotBlank(),
      icon = Icons.Outlined.WarningAmber,
      containerColor = colors.warning,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dispatch_van_delay_push_btn")
    )
  }
}

@Composable
private fun DispatchLogHistoryPane(notices: List<SchoolNotice>) {
  val colors = MaterialTheme.appColors
  PremiumCard(modifier = Modifier.testTag("pane_dispatch_history")) {
    SectionHeader(
      title = "Dispatch History",
      subtitle = "Recent school broadcasts & push logs",
      icon = Icons.Outlined.History
    )

    Spacer(modifier = Modifier.height(12.dp))

    if (notices.isEmpty()) {
      Text(
        text = "No recent broadcasts recorded.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary
      )
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        notices.take(8).forEach { notice ->
          PremiumSubCard {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              StatusBadgePill(text = notice.noticeCategory.displayName, tone = BadgeTone.NAVY)
              StatusBadgePill(text = "Delivered", tone = BadgeTone.SUCCESS)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = notice.title,
              style = MaterialTheme.typography.titleSmall,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = notice.content,
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Audience: ${notice.targetAudience} · Scope: ${if (notice.targetClasses.isEmpty()) "All School" else notice.targetClasses.joinToString()}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.textSecondary
            )
          }
        }
      }
    }
  }
}
