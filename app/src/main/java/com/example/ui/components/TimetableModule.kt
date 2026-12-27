package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TimetableDay
import com.example.data.model.TimetableEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun TimetableScheduleView(
  entries: List<TimetableEntry>,
  availableClasses: List<String>,
  initialClassSection: String,
  canEdit: Boolean,
  currentTeacherId: String = "",
  currentTeacherName: String = "",
  onSaveEntry: (TimetableEntry) -> Unit = {},
  onDeleteEntry: (String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val classList = remember(availableClasses, entries, initialClassSection) {
    (availableClasses + entries.map { it.classSection } + listOf(initialClassSection))
      .map { it.trim() }
      .filter { it.isNotBlank() }
      .distinct()
      .sorted()
      .ifEmpty { listOf("10-A") }
  }

  var selectedClass by remember(initialClassSection, classList) {
    mutableStateOf(
      if (initialClassSection.isNotBlank() && classList.contains(initialClassSection)) initialClassSection
      else classList.first()
    )
  }

  val todayDay = remember {
    TimetableDay.fromCalendarDay(Calendar.getInstance().get(Calendar.DAY_OF_WEEK))
  }
  var selectedDay by remember { mutableStateOf(todayDay) }
  var editingEntry by remember { mutableStateOf<TimetableEntry?>(null) }
  var showEditorDialog by remember { mutableStateOf(false) }

  val filteredEntries = remember(entries, selectedClass, selectedDay) {
    entries
      .filter {
        it.classSection.equals(selectedClass, ignoreCase = true) &&
          it.dayOfWeek.equals(selectedDay.shortCode, ignoreCase = true)
      }
      .sortedBy { it.periodNumber }
  }

  val currentMinutesNow = remember {
    val cal = Calendar.getInstance()
    cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
  }

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Class Timetable",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "Class $selectedClass • ${selectedDay.displayName}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      if (canEdit) {
        Button(
          onClick = {
            editingEntry = TimetableEntry(
              classSection = selectedClass,
              dayOfWeek = selectedDay.shortCode,
              periodNumber = (filteredEntries.maxOfOrNull { it.periodNumber } ?: 0) + 1,
              startTime = suggestStartTime((filteredEntries.maxOfOrNull { it.periodNumber } ?: 0) + 1),
              endTime = suggestEndTime((filteredEntries.maxOfOrNull { it.periodNumber } ?: 0) + 1),
              teacherName = currentTeacherName,
              teacherId = currentTeacherId
            )
            showEditorDialog = true
          },
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("add_timetable_entry_button")
        ) {
          Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Add Period")
        }
      }
    }

    if (classList.size > 1) {
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        classList.forEach { cls ->
          val active = cls.equals(selectedClass, ignoreCase = true)
          FilterChip(
            selected = active,
            onClick = { selectedClass = cls },
            label = { Text("Class $cls", fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("timetable_class_chip_$cls")
          )
        }
      }
    }

    Spacer(Modifier.height(10.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      TimetableDay.entries.forEach { day ->
        val active = day == selectedDay
        FilterChip(
          selected = active,
          onClick = { selectedDay = day },
          label = {
            Text(
              text = if (day == todayDay) "${day.shortCode} •" else day.shortCode,
              fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
          ),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("timetable_day_chip_${day.shortCode}")
        )
      }
    }

    Spacer(Modifier.height(14.dp))

    AnimatedContent(targetState = filteredEntries, label = "timetable_day_transition") { list ->
      if (list.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              Icons.Outlined.Schedule,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
              text = "No periods scheduled for ${selectedDay.displayName}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = if (canEdit) "Tap Add Period to publish the period schedule for Class $selectedClass."
              else "The school office will update Class $selectedClass schedule shortly.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          list.forEach { entry ->
            val isLiveNow = selectedDay == todayDay && isTimeWindowActive(entry.startTime, entry.endTime, currentMinutesNow)
            TimetablePeriodCard(
              entry = entry,
              isLiveNow = isLiveNow,
              canEdit = canEdit,
              onEdit = {
                editingEntry = entry
                showEditorDialog = true
              },
              onDelete = { onDeleteEntry(entry.id) }
            )
          }
        }
      }
    }
  }

  if (showEditorDialog && editingEntry != null) {
    TimetableEntryEditorDialog(
      initial = editingEntry!!,
      onDismiss = {
        showEditorDialog = false
        editingEntry = null
      },
      onSave = { updated ->
        onSaveEntry(updated)
        showEditorDialog = false
        editingEntry = null
      }
    )
  }
}

@Composable
private fun TimetablePeriodCard(
  entry: TimetableEntry,
  isLiveNow: Boolean,
  canEdit: Boolean,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  val containerColor = when {
    isLiveNow -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    entry.isBreak -> MaterialTheme.colorScheme.surfaceContainerLow
    else -> MaterialTheme.colorScheme.surface
  }
  val borderColor = if (isLiveNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    border = BorderStroke(if (isLiveNow) 1.5.dp else 1.dp, borderColor),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("timetable_period_card_${entry.periodNumber}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .background(
            color = if (entry.isBreak) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(12.dp)
          ),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = if (entry.isBreak) "BRK" else "P${entry.periodNumber}",
          color = if (entry.isBreak) MaterialTheme.colorScheme.onSecondaryContainer
          else MaterialTheme.colorScheme.onPrimary,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp
        )
      }

      Spacer(Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = entry.subject.ifBlank { if (entry.isBreak) "Break / Interval" else "Subject" },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          if (isLiveNow) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = MaterialTheme.colorScheme.primary
            ) {
              Text(
                text = "NOW",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
              )
            }
          }
        }
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            text = "${entry.startTime} – ${entry.endTime}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        if (!entry.isBreak && (entry.teacherName.isNotBlank() || entry.roomNumber.isNotBlank())) {
          Spacer(Modifier.height(3.dp))
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (entry.teacherName.isNotBlank()) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.PersonOutline, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(entry.teacherName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            if (entry.roomNumber.isNotBlank()) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Outlined.MeetingRoom, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(entry.roomNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }

      if (canEdit) {
        IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_period_${entry.periodNumber}")) {
          Icon(Icons.Outlined.Edit, contentDescription = "Edit period", tint = MaterialTheme.colorScheme.primary)
        }
        IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_period_${entry.periodNumber}")) {
          Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete period", tint = MaterialTheme.colorScheme.error)
        }
      }
    }
  }
}

@Composable
private fun TimetableEntryEditorDialog(
  initial: TimetableEntry,
  onDismiss: () -> Unit,
  onSave: (TimetableEntry) -> Unit
) {
  var periodText by remember { mutableStateOf(initial.periodNumber.toString()) }
  var startTime by remember { mutableStateOf(initial.startTime) }
  var endTime by remember { mutableStateOf(initial.endTime) }
  var subject by remember { mutableStateOf(initial.subject) }
  var teacherName by remember { mutableStateOf(initial.teacherName) }
  var roomNumber by remember { mutableStateOf(initial.roomNumber) }
  var isBreak by remember { mutableStateOf(initial.isBreak) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial.id.isBlank()) "Add Timetable Period" else "Edit Timetable Period") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "Class ${initial.classSection} • ${initial.dayEnum.displayName}",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary
        )
        OutlinedTextField(
          value = periodText,
          onValueChange = { periodText = it.filter(Char::isDigit).take(2) },
          label = { Text("Period Number (1-12)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = startTime,
            onValueChange = { startTime = it },
            label = { Text("Start") },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )
          OutlinedTextField(
            value = endTime,
            onValueChange = { endTime = it },
            label = { Text("End") },
            singleLine = true,
            modifier = Modifier.weight(1f)
          )
        }
        OutlinedTextField(
          value = subject,
          onValueChange = { subject = it },
          label = { Text(if (isBreak) "Break Label" else "Subject") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("timetable_subject_input")
        )
        if (!isBreak) {
          OutlinedTextField(
            value = teacherName,
            onValueChange = { teacherName = it },
            label = { Text("Teacher Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = roomNumber,
            onValueChange = { roomNumber = it },
            label = { Text("Room / Lab") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = isBreak, onCheckedChange = { isBreak = it })
          Text("Mark as Break / Lunch Interval", style = MaterialTheme.typography.bodyMedium)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val period = (periodText.toIntOrNull() ?: initial.periodNumber).coerceIn(1, 12)
          onSave(
            initial.copy(
              periodNumber = period,
              startTime = startTime.trim().ifBlank { "09:00 AM" },
              endTime = endTime.trim().ifBlank { "09:45 AM" },
              subject = subject.trim().ifBlank { if (isBreak) "Break" else "General Study" },
              teacherName = if (isBreak) "" else teacherName.trim(),
              roomNumber = if (isBreak) "" else roomNumber.trim(),
              isBreak = isBreak
            )
          )
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("save_timetable_period_button")
      ) { Text("Save") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
    }
  )
}

private fun suggestStartTime(period: Int): String = when (period) {
  1 -> "09:00 AM"
  2 -> "09:45 AM"
  3 -> "10:45 AM"
  4 -> "11:30 AM"
  5 -> "01:00 PM"
  6 -> "01:45 PM"
  7 -> "02:30 PM"
  else -> "03:15 PM"
}

private fun suggestEndTime(period: Int): String = when (period) {
  1 -> "09:45 AM"
  2 -> "10:30 AM"
  3 -> "11:30 AM"
  4 -> "12:15 PM"
  5 -> "01:45 PM"
  6 -> "02:30 PM"
  7 -> "03:15 PM"
  else -> "04:00 PM"
}

private fun isTimeWindowActive(start: String, end: String, minutesNow: Int): Boolean {
  val fmt = SimpleDateFormat("hh:mm a", Locale.US)
  return try {
    val sDate = fmt.parse(start.trim()) ?: return false
    val eDate = fmt.parse(end.trim()) ?: return false
    val sCal = Calendar.getInstance().apply { time = sDate }
    val eCal = Calendar.getInstance().apply { time = eDate }
    val sMin = sCal.get(Calendar.HOUR_OF_DAY) * 60 + sCal.get(Calendar.MINUTE)
    val eMin = eCal.get(Calendar.HOUR_OF_DAY) * 60 + eCal.get(Calendar.MINUTE)
    minutesNow in sMin..eMin
  } catch (_: Exception) {
    false
  }
}
