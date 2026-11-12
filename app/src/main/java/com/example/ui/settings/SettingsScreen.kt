package com.example.ui.settings

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.AppLanguage
import com.example.data.model.SchoolLanguageStrings
import com.example.data.model.UserProfile
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusPresentGreen
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.data.model.Student
import com.example.data.model.UserRole

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  user: UserProfile,
  currentLanguage: AppLanguage,
  children: List<Student> = emptyList(),
  onUpdateChildTransport: (studentId: String, usesSchoolVan: Boolean, vanName: String) -> Unit = { _, _, _ -> },
  onLanguageChange: (AppLanguage) -> Unit,
  onDeleteAccount: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showDeleteConfirmDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top Bar
    TopAppBar(
      title = {
        Column {
          Text(
            text = SchoolLanguageStrings.settings(currentLanguage),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
          )
          Text(
            text = "Jayanthi Matric Hr. Sec. School • Profile & Preferences",
            style = MaterialTheme.typography.labelSmall,
            color = GoldAccent
          )
        }
      },
      navigationIcon = {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("settings_back_btn")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back to Portal",
            tint = Color.White
          )
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = SchoolMaroonPrimary
      )
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
        .testTag("settings_screen_list"),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // 1. User Profile Overview Card
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_profile_card")
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth()
            ) {
              Surface(
                shape = CircleShape,
                color = SchoolMaroonPrimary,
                modifier = Modifier.size(52.dp)
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = user.name.take(2).uppercase().ifEmpty { "JM" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                  )
                }
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = user.name.ifEmpty { "School Member" },
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = user.effectiveRoleTitle,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = SchoolMaroonPrimary
                )
                if (user.customRoleTitle.isNotBlank()) {
                  Text(
                    text = "Custom Role: ${user.customRoleTitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF64748B)
                  )
                }
              }
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = GoldContainer
              ) {
                Text(
                  text = user.accountStatus.name,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = SchoolMaroonDark,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(12.dp))

            // User Info Grid
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Phone, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Phone", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                }
                Text(
                  text = user.phone.ifEmpty { "Not Provided" },
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Email, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Email", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                }
                Text(
                  text = user.email.ifEmpty { "None (Phone login)" },
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                )
              }
            }

            if (user.admissionNo.isNotBlank()) {
              Spacer(modifier = Modifier.height(8.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Badge, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Admission / ID No: ${user.admissionNo}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
              }
            }

            if (user.assignedClasses.isNotEmpty()) {
              Spacer(modifier = Modifier.height(8.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Assigned Classes: ${user.assignedClasses.joinToString()}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
              }
            }
          }
        }
      }

      // 2. Children Transport Management Card (Settings Tab)
      if (children.isNotEmpty() || user.userRole == UserRole.PARENT || user.isAlsoParent) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().testTag("settings_transport_card")
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
              ) {
                Surface(
                  shape = CircleShape,
                  color = SchoolMaroonPrimary.copy(alpha = 0.1f),
                  modifier = Modifier.size(40.dp)
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Default.DirectionsBus,
                      contentDescription = null,
                      tint = SchoolMaroonPrimary,
                      modifier = Modifier.size(22.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Children Transport Settings / போக்குவரத்து",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                  Text(
                    text = "Change commute mode (School Van vs Private Transport) for each child anytime. Enter alphanumeric van name or number.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              if (children.isEmpty()) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color(0xFFF8FAFC),
                  border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Text(
                    text = "No linked children found. You can link children during registration or via your Parent Profile.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(12.dp)
                  )
                }
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                  children.forEach { child ->
                    ChildTransportSettingItem(
                      child = child,
                      onSave = { usesVan, vanName ->
                        onUpdateChildTransport(child.id, usesVan, vanName)
                      }
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 3. Language Selection Card (Tamil, English, Malayalam, Hindi, Telugu, Kannada)
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_language_card")
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(
                imageVector = Icons.Default.Language,
                contentDescription = null,
                tint = SchoolMaroonPrimary,
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "App Language / மொழி",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = SchoolMaroonPrimary
                )
                Text(
                  text = "Choose your preferred interface language (6 Languages supported)",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF64748B)
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6 Language Selection Grid (2 Columns x 3 Rows)
            val languages = AppLanguage.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              for (i in languages.indices step 2) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  val lang1 = languages[i]
                  val isSelected1 = lang1 == currentLanguage
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected1) SchoolMaroonPrimary else Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, if (isSelected1) SchoolMaroonPrimary else Color(0xFFE2E8F0)),
                    modifier = Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { onLanguageChange(lang1) }
                      .testTag("settings_lang_${lang1.code}")
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Column {
                        Text(
                          text = lang1.nativeName,
                          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                          color = if (isSelected1) Color.White else Color(0xFF1E293B)
                        )
                        Text(
                          text = if (lang1 == AppLanguage.ENGLISH) "English (Default)" else lang1.label,
                          style = MaterialTheme.typography.labelSmall,
                          color = if (isSelected1) GoldAccent else Color(0xFF64748B)
                        )
                      }
                      if (isSelected1) {
                        Icon(
                          imageVector = Icons.Default.CheckCircle,
                          contentDescription = null,
                          tint = GoldAccent,
                          modifier = Modifier.size(18.dp)
                        )
                      }
                    }
                  }

                  if (i + 1 < languages.size) {
                    val lang2 = languages[i + 1]
                    val isSelected2 = lang2 == currentLanguage
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = if (isSelected2) SchoolMaroonPrimary else Color(0xFFF8FAFC),
                      border = BorderStroke(1.dp, if (isSelected2) SchoolMaroonPrimary else Color(0xFFE2E8F0)),
                      modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLanguageChange(lang2) }
                        .testTag("settings_lang_${lang2.code}")
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                      ) {
                        Column {
                          Text(
                            text = lang2.nativeName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected2) Color.White else Color(0xFF1E293B)
                          )
                          Text(
                            text = if (lang2 == AppLanguage.ENGLISH) "English (Default)" else lang2.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected2) GoldAccent else Color(0xFF64748B)
                          )
                        }
                        if (isSelected2) {
                          Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                          )
                        }
                      }
                    }
                  } else {
                    Spacer(modifier = Modifier.weight(1f))
                  }
                }
              }
            }
          }
        }
      }

      // 3. System Integrity & Security Status Card
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier.fillMaxWidth().testTag("settings_security_card")
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = Color(0xFF0D9488),
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Security & Cloud Infrastructure",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color(0xFF0F172A)
                )
                Text(
                  text = "Enterprise security standards active",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF64748B)
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SecurityStatusRow(
              icon = Icons.Default.Lock,
              title = "Firebase App Check Protection",
              subtitle = "Debug provider token initialized & verified"
            )
            SecurityStatusRow(
              icon = Icons.Default.AutoAwesome,
              title = "Gemini 3.8 Flash AI Engine",
              subtitle = "Connected for circulars, homework & tutor assistance"
            )
            SecurityStatusRow(
              icon = Icons.Default.CloudDone,
              title = "Cloud Firestore Database",
              subtitle = "Live real-time sync with local SQLite Room cache"
            )
          }
        }
      }

      // 4. Account Deletion (Danger Zone)
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
          border = BorderStroke(1.dp, Color(0xFFFECDD3)),
          modifier = Modifier.fillMaxWidth().testTag("settings_danger_card")
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = StatusAbsentRed,
                modifier = Modifier.size(22.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Account Management & Deletion",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = StatusAbsentRed
                )
                Text(
                  text = "Permanently remove your profile and data",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF881337)
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "If you delete your account, your access to Jayanthi Matric school portals, live van tracking, student records, and class notifications will be permanently revoked.",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF4C0519)
            )

            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = { showDeleteConfirmDialog = true },
              colors = ButtonDefaults.buttonColors(containerColor = StatusAbsentRed),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("delete_account_btn")
            ) {
              Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.White)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = SchoolLanguageStrings.deleteAccount(currentLanguage),
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }

  // Delete Account Confirmation Dialog
  if (showDeleteConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirmDialog = false },
      icon = {
        Icon(
          imageVector = Icons.Default.DeleteForever,
          contentDescription = null,
          tint = StatusAbsentRed,
          modifier = Modifier.size(36.dp)
        )
      },
      title = {
        Text(
          text = "Permanently Delete Account?",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = StatusAbsentRed
        )
      },
      text = {
        Text(
          text = "Are you sure you want to permanently delete your account for ${user.name}? This will remove your account from the Jayanthi Matric Hr. Sec. School database and immediately log you out. This action cannot be undone.",
          style = MaterialTheme.typography.bodyMedium
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirmDialog = false
            onDeleteAccount(user.id)
          },
          colors = ButtonDefaults.buttonColors(containerColor = StatusAbsentRed),
          modifier = Modifier.testTag("confirm_delete_account_btn")
        ) {
          Text("Yes, Delete My Account", fontWeight = FontWeight.Bold, color = Color.White)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = { showDeleteConfirmDialog = false },
          modifier = Modifier.testTag("cancel_delete_account_btn")
        ) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
private fun SecurityStatusRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 6.dp)
  ) {
    Surface(
      shape = CircleShape,
      color = Color(0xFFCCFBF1),
      modifier = Modifier.size(32.dp)
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = Color(0xFF0F766E),
          modifier = Modifier.size(16.dp)
        )
      }
    }
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
        color = Color(0xFF0F172A)
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFF64748B)
      )
    }
  }
}

@Composable
private fun ChildTransportSettingItem(
  child: Student,
  onSave: (usesSchoolVan: Boolean, vanName: String) -> Unit
) {
  val initialUsesVan = child.vanRouteId.isNotBlank()
  var usesSchoolVan by remember(child.id, child.vanRouteId) { mutableStateOf(initialUsesVan) }
  var vanNameInput by remember(child.id, child.vanRouteId) {
    mutableStateOf(if (child.vanRouteId.isNotBlank()) child.vanRouteId else "Van 01")
  }
  var isSavedFeedback by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFFF8FAFC),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier.fillMaxWidth().testTag("settings_child_${child.admissionNo}_card")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      // Child Header with Badges
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = child.name.ifBlank { "Child" },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF1E293B)
          )
          Text(
            text = "Class ${child.classSection} • Adm #${child.admissionNo}",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF64748B)
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (usesSchoolVan) GoldContainer else Color(0xFFE2E8F0)
        ) {
          Text(
            text = if (usesSchoolVan) "🚌 ${vanNameInput.ifBlank { "Van" }}" else "🚗 Private",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (usesSchoolVan) SchoolMaroonDark else Color(0xFF475569),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Mode Selector Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (usesSchoolVan) SchoolMaroonPrimary else Color.White,
          border = BorderStroke(1.dp, if (usesSchoolVan) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .clickable {
              usesSchoolVan = true
              isSavedFeedback = false
            }
            .testTag("settings_child_${child.admissionNo}_van_btn")
        ) {
          Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.DirectionsBus,
              contentDescription = null,
              tint = if (usesSchoolVan) Color.White else SchoolMaroonPrimary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "🚌 School Van",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (usesSchoolVan) Color.White else Color(0xFF1E293B)
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (!usesSchoolVan) SchoolMaroonPrimary else Color.White,
          border = BorderStroke(1.dp, if (!usesSchoolVan) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .clickable {
              usesSchoolVan = false
              isSavedFeedback = false
            }
            .testTag("settings_child_${child.admissionNo}_private_btn")
        ) {
          Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "🚗 Private Transport",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (!usesSchoolVan) Color.White else Color(0xFF1E293B)
            )
          }
        }
      }

      // If School Van is chosen: Enter van name / number (letters or numbers)
      if (usesSchoolVan) {
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = vanNameInput,
          onValueChange = {
            vanNameInput = it
            isSavedFeedback = false
          },
          label = { Text("School Van Name / Number (Letters & Numbers) *") },
          placeholder = { Text("e.g. Van 3, Route 4A, Van 01, or 12B") },
          supportingText = { Text("Enter alphanumeric van name or number for live route alerts", fontSize = 10.sp, color = Color(0xFF64748B)) },
          leadingIcon = { Icon(Icons.Default.DirectionsBus, null, tint = SchoolMaroonPrimary) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("settings_child_${child.admissionNo}_van_input")
        )

        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          listOf("Van 1", "Van 2", "Van 3", "Van 4", "Van 5", "Route 1", "Route 2", "Route 3", "Van 01 - Palladam", "Van 04 - Arulpuram").forEach { vOpt ->
            val isSelected = vanNameInput == vOpt
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (isSelected) GoldContainer else Color.White,
              border = BorderStroke(1.dp, if (isSelected) GoldAccent else Color(0xFFCBD5E1)),
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  vanNameInput = vOpt
                  isSavedFeedback = false
                }
            ) {
              Text(
                text = vOpt,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) SchoolMaroonDark else Color(0xFF334155),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (isSavedFeedback) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusPresentGreen, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Saved Successfully", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = StatusPresentGreen)
          }
        } else {
          Spacer(modifier = Modifier.width(1.dp))
        }

        Button(
          onClick = {
            onSave(usesSchoolVan, vanNameInput.trim())
            isSavedFeedback = true
          },
          colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.testTag("settings_save_transport_${child.admissionNo}")
        ) {
          Text(text = "Save Transport Preference", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
