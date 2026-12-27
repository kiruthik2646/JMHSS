package com.example.ui.settings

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.SchoolLanguageStrings
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.ApkDownloadGitHubCard
import com.example.ui.components.BadgeTone
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumChip
import com.example.ui.components.PremiumPrimaryButton
import com.example.ui.components.PremiumSubCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.premiumOutlinedTextFieldColors
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.appColors

@Composable
fun SettingsScreen(
  user: UserProfile,
  currentLanguage: AppLanguage,
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  onThemeModeChange: (ThemeMode) -> Unit = {},
  isDemoMode: Boolean = false,
  autoBackupEnabled: Boolean = true,
  lastBackupTimestamp: String = "",
  backupSnapshotCount: Int = 1,
  onToggleAutoBackup: (Boolean) -> Unit = {},
  onBackupNowClick: () -> Unit = {},
  onRestoreBackupClick: () -> Unit = {},
  onResetDemoClick: () -> Unit = {},
  children: List<Student> = emptyList(),
  activeBusNames: List<String> = emptyList(),
  onUpdateChildTransport: (studentId: String, usesSchoolVan: Boolean, vanName: String) -> Unit = { _, _, _ -> },
  onLanguageChange: (AppLanguage) -> Unit,
  onDeleteAccount: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
  var showDeleteConfirmDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Clean Navigation Sub-Header (inside MainActivity Scaffold)
    Surface(
      color = colors.cardBackground,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier
              .size(48.dp)
              .testTag("settings_back_btn")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = "Back to Portal",
              tint = colors.textPrimary
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = SchoolLanguageStrings.settings(currentLanguage),
              style = MaterialTheme.typography.titleMedium,
              color = colors.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Profile, Appearance, Transport & Security",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          StatusBadgePill(
            text = if (isDemoMode) "INTERACTIVE DEMO" else "LIVE PRODUCTION",
            tone = if (isDemoMode) BadgeTone.WARNING else BadgeTone.SUCCESS
          )
        }
        HorizontalDivider(thickness = 1.dp, color = colors.border)
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("settings_screen_list"),
      contentPadding = PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = 16.dp,
        bottom = 24.dp + navBarBottom
      ),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // 1. User Profile Overview Card
      item {
        PremiumCard(modifier = Modifier.testTag("settings_profile_card")) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(48.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = user.name.take(2).uppercase().ifEmpty { "JM" },
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onPrimary
                )
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = user.name.ifEmpty { "School Member" },
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = user.effectiveRoleTitle,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.secondaryBlue
              )
              if (user.customRoleTitle.isNotBlank()) {
                Text(
                  text = "Custom Role: ${user.customRoleTitle}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textSecondary
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadgePill(
              text = user.accountStatus.name,
              tone = BadgeTone.NAVY
            )
          }

          Spacer(modifier = Modifier.height(14.dp))
          HorizontalDivider(thickness = 1.dp, color = colors.border)
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.Phone,
                  contentDescription = null,
                  tint = colors.secondaryBlue,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Phone", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = user.phone.ifEmpty { "Not Provided" },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colors.textPrimary
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.Email,
                  contentDescription = null,
                  tint = colors.secondaryBlue,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Email", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = user.email.ifEmpty { "None (Phone login)" },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          if (user.admissionNo.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.Badge,
                contentDescription = null,
                tint = colors.secondaryBlue,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Admission / ID No: ${user.admissionNo}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colors.textPrimary
              )
            }
          }

          if (user.assignedClasses.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.School,
                contentDescription = null,
                tint = colors.secondaryBlue,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Assigned Classes: ${user.assignedClasses.joinToString()}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = colors.textPrimary
              )
            }
          }
        }
      }

      // 2. Appearance & Dark Mode Card
      item {
        PremiumCard(modifier = Modifier.testTag("settings_theme_card")) {
          SectionHeader(
            title = "Appearance & Dark Mode",
            subtitle = "Navy & White palette with adaptive dark theme",
            icon = Icons.Outlined.Brightness6
          )
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            listOf(
              ThemeMode.SYSTEM to "System",
              ThemeMode.LIGHT to "Navy & White",
              ThemeMode.DARK to "Dark Mode"
            ).forEach { (mode, label) ->
              val isSelected = themeMode == mode
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary else colors.subCardBackground,
                border = BorderStroke(
                  1.dp,
                  if (isSelected) MaterialTheme.colorScheme.primary else colors.border
                ),
                modifier = Modifier
                  .weight(1f)
                  .defaultMinSize(minHeight = 44.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onThemeModeChange(mode) }
                  .testTag("theme_mode_${mode.name.lowercase()}")
              ) {
                Box(
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }
          }
        }
      }

      // 3. Automatic Data Backup Card
      item {
        PremiumCard(modifier = Modifier.testTag("settings_backup_card")) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(colors.successContainer),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Outlined.Backup,
                  contentDescription = null,
                  tint = colors.success,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Automatic Data Backup",
                  style = MaterialTheme.typography.titleSmall,
                  color = colors.textPrimary
                )
                Text(
                  text = "Auto-syncs attendance, marks & records",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
              checked = autoBackupEnabled,
              onCheckedChange = onToggleAutoBackup,
              modifier = Modifier.testTag("auto_backup_switch")
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Last Backup: ${lastBackupTimestamp.ifBlank { "Auto-synced now" }}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = "Verified Snapshots: $backupSnapshotCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.success
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                  onClick = onBackupNowClick,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                  ),
                  shape = RoundedCornerShape(10.dp),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                  modifier = Modifier
                    .defaultMinSize(minHeight = 40.dp)
                    .testTag("backup_now_btn")
                ) {
                  Text(
                    text = "Back Up Now",
                    style = MaterialTheme.typography.labelMedium
                  )
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedButton(
                  onClick = onRestoreBackupClick,
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, colors.border),
                  modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 42.dp)
                    .testTag("restore_backup_btn")
                ) {
                  Text(
                    text = "Restore Snapshot",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary
                  )
                }
                if (isDemoMode) {
                  OutlinedButton(
                    onClick = onResetDemoClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.5f)),
                    modifier = Modifier
                      .weight(1f)
                      .defaultMinSize(minHeight = 42.dp)
                      .testTag("reset_demo_data_btn")
                  ) {
                    Text(
                      text = "Reset Demo Data",
                      style = MaterialTheme.typography.labelMedium,
                      color = colors.warning
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 4. Children Transport Management Card
      if (children.isNotEmpty() || user.userRole == UserRole.PARENT || user.isAlsoParent) {
        item {
          PremiumCard(modifier = Modifier.testTag("settings_transport_card")) {
            SectionHeader(
              title = "Children Transport Settings",
              subtitle = "Switch between School Van and Private Transport anytime",
              icon = Icons.Outlined.DirectionsBus
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (children.isEmpty()) {
              PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
                Text(
                  text = "No linked children found. Link children during registration or via your Parent Portal.",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
              }
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                children.forEach { child ->
                  ChildTransportSettingItem(
                    child = child,
                    activeBusNames = activeBusNames,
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

      // 5. Language Selection Card
      item {
        PremiumCard(modifier = Modifier.testTag("settings_language_card")) {
          SectionHeader(
            title = "App Language",
            subtitle = "Choose your preferred interface language",
            icon = Icons.Outlined.Language
          )
          Spacer(modifier = Modifier.height(12.dp))

          val languages = AppLanguage.entries
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (i in languages.indices step 2) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                val lang1 = languages[i]
                LanguageOptionTile(
                  lang = lang1,
                  isSelected = lang1 == currentLanguage,
                  onClick = { onLanguageChange(lang1) },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("settings_lang_${lang1.code}")
                )

                if (i + 1 < languages.size) {
                  val lang2 = languages[i + 1]
                  LanguageOptionTile(
                    lang = lang2,
                    isSelected = lang2 == currentLanguage,
                    onClick = { onLanguageChange(lang2) },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("settings_lang_${lang2.code}")
                  )
                } else {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }

      // 6. Security & Cloud Infrastructure Card
      item {
        PremiumCard(modifier = Modifier.testTag("settings_security_card")) {
          SectionHeader(
            title = "Security & Cloud Infrastructure",
            subtitle = "Institutional data protection active",
            icon = Icons.Outlined.Security
          )
          Spacer(modifier = Modifier.height(12.dp))

          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SecurityStatusRow(
              icon = Icons.Outlined.Lock,
              title = "Firebase App Check Protection",
              subtitle = "Verified app integrity & authenticated requests"
            )
            SecurityStatusRow(
              icon = Icons.Outlined.AutoAwesome,
              title = "Gemini AI Academic Engine",
              subtitle = "Connected for circulars, homework & study assistance"
            )
            SecurityStatusRow(
              icon = Icons.Outlined.CloudDone,
              title = "Cloud Firestore Database (Asia-South1)",
              subtitle = "Real-time sync with local Room cache & backup"
            )
          }
        }
      }

      // 7. GitHub & Direct APK Download Card
      item {
        ApkDownloadGitHubCard()
      }

      // 8. Account Deletion (Danger Zone)
      item {
        PremiumCard(
          containerColor = colors.errorContainer,
          borderColor = colors.error.copy(alpha = 0.35f),
          modifier = Modifier.testTag("settings_danger_card")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(
              imageVector = Icons.Outlined.Warning,
              contentDescription = null,
              tint = colors.error,
              modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Account Management & Deletion",
                style = MaterialTheme.typography.titleSmall,
                color = colors.error
              )
              Text(
                text = "Permanently remove your profile and data",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "If you delete your account, your access to Jayanthi Matric school portals, live van tracking, student records, and notifications will be permanently revoked.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary
          )

          Spacer(modifier = Modifier.height(14.dp))
          PremiumPrimaryButton(
            text = SchoolLanguageStrings.deleteAccount(currentLanguage),
            onClick = { showDeleteConfirmDialog = true },
            icon = Icons.Outlined.DeleteForever,
            containerColor = colors.error,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("delete_account_btn")
          )
        }
      }
    }
  }

  if (showDeleteConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteConfirmDialog = false },
      containerColor = colors.cardBackground,
      icon = {
        Icon(
          imageVector = Icons.Outlined.DeleteForever,
          contentDescription = null,
          tint = colors.error,
          modifier = Modifier.size(32.dp)
        )
      },
      title = {
        Text(
          text = "Permanently Delete Account?",
          style = MaterialTheme.typography.titleMedium,
          color = colors.error
        )
      },
      text = {
        Text(
          text = "Are you sure you want to permanently delete your account for ${user.name}? This removes your account from the Jayanthi Matric Hr. Sec. School database and signs you out immediately.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textSecondary
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteConfirmDialog = false
            onDeleteAccount(user.id)
          },
          colors = ButtonDefaults.buttonColors(containerColor = colors.error),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("confirm_delete_account_btn")
        ) {
          Text("Yes, Delete", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = { showDeleteConfirmDialog = false },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("cancel_delete_account_btn")
        ) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
private fun LanguageOptionTile(
  lang: AppLanguage,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (isSelected) MaterialTheme.colorScheme.primary else colors.subCardBackground,
    border = BorderStroke(
      1.dp,
      if (isSelected) MaterialTheme.colorScheme.primary else colors.border
    ),
    modifier = modifier
      .defaultMinSize(minHeight = 52.dp)
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = lang.nativeName,
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
          color = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = if (lang == AppLanguage.ENGLISH) "English (Default)" else lang.label,
          style = MaterialTheme.typography.labelSmall,
          color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else colors.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      if (isSelected) {
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

@Composable
private fun SecurityStatusRow(
  icon: ImageVector,
  title: String,
  subtitle: String
) {
  val colors = MaterialTheme.appColors
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = Modifier.fillMaxWidth()
  ) {
    Box(
      modifier = Modifier
        .size(34.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(colors.successContainer),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = colors.success,
        modifier = Modifier.size(17.dp)
      )
    }
    Spacer(modifier = Modifier.width(10.dp))
    Column {
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
        color = colors.textPrimary
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = colors.textSecondary
      )
    }
  }
}

@Composable
private fun ChildTransportSettingItem(
  child: Student,
  activeBusNames: List<String> = emptyList(),
  onSave: (usesSchoolVan: Boolean, vanName: String) -> Unit
) {
  val colors = MaterialTheme.appColors
  val initialUsesVan = child.usesSchoolVan && (child.vanRouteId.isNotBlank() || child.vanName.isNotBlank())
  var usesSchoolVan by remember(child.id, child.usesSchoolVan, child.vanRouteId, child.vanName) {
    mutableStateOf(initialUsesVan)
  }
  var vanNameInput by remember(child.id, child.vanRouteId, child.vanName) {
    mutableStateOf(child.vanName.ifBlank { child.vanRouteId })
  }
  var isSavedFeedback by remember { mutableStateOf(false) }

  PremiumSubCard(
    contentPadding = PaddingValues(14.dp),
    modifier = Modifier.testTag("settings_child_${child.admissionNo}_card")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = child.name.ifBlank { "Child" },
          style = MaterialTheme.typography.titleSmall,
          color = colors.textPrimary
        )
        Text(
          text = "Class ${child.classSection} • Adm #${child.admissionNo}",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      StatusBadgePill(
        text = if (usesSchoolVan) vanNameInput.ifBlank { "School Van" } else "Private",
        tone = if (usesSchoolVan) BadgeTone.NAVY else BadgeTone.NEUTRAL
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      PremiumChip(
        label = "School Van",
        selected = usesSchoolVan,
        onClick = {
          usesSchoolVan = true
          isSavedFeedback = false
        },
        icon = Icons.Outlined.DirectionsBus,
        modifier = Modifier
          .weight(1f)
          .testTag("settings_child_${child.admissionNo}_van_btn")
      )
      PremiumChip(
        label = "Private",
        selected = !usesSchoolVan,
        onClick = {
          usesSchoolVan = false
          isSavedFeedback = false
        },
        icon = Icons.Outlined.DirectionsCar,
        modifier = Modifier
          .weight(1f)
          .testTag("settings_child_${child.admissionNo}_private_btn")
      )
    }

    if (usesSchoolVan) {
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = vanNameInput,
        onValueChange = {
          vanNameInput = it
          isSavedFeedback = false
        },
        label = { Text("School Van Name / Number *") },
        placeholder = { Text("e.g. Van 1, Van 4, 4A") },
        supportingText = {
          Text(
            text = "Enter alphanumeric van name or number for live GPS",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
          )
        },
        leadingIcon = { Icon(Icons.Outlined.DirectionsBus, null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = premiumOutlinedTextFieldColors(),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("settings_child_${child.admissionNo}_van_input")
      )

      val busQuickList = activeBusNames.distinct()
      if (busQuickList.isNotEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Quick Select Van Name",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          busQuickList.forEach { vOpt ->
            val isSelected = vanNameInput.equals(vOpt, ignoreCase = true)
            PremiumChip(
              label = vOpt,
              selected = isSelected,
              onClick = {
                vanNameInput = vOpt
                isSavedFeedback = false
              }
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (isSavedFeedback) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = colors.success,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Saved",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.success
          )
        }
      } else {
        Spacer(modifier = Modifier.width(1.dp))
      }

      Button(
        onClick = {
          onSave(usesSchoolVan, vanNameInput.trim())
          isSavedFeedback = true
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .defaultMinSize(minHeight = 44.dp)
          .testTag("settings_save_transport_${child.admissionNo}")
      ) {
        Text(
          text = "Save Preference",
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
        )
      }
    }
  }
}
