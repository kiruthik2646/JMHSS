package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AttendanceStatus
import com.example.data.model.LeaveStatus
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.ui.theme.appColors

@Composable
fun JmhssTopBar(
  currentUser: UserProfile,
  notificationCount: Int,
  currentLanguage: AppLanguage = AppLanguage.ENGLISH,
  isDarkTheme: Boolean = false,
  onToggleDarkMode: () -> Unit = {},
  onChangeLanguage: (AppLanguage) -> Unit = {},
  onOpenNotifications: () -> Unit,
  onOpenSettings: () -> Unit = {},
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showSignOutConfirm by remember { mutableStateOf(false) }
  var showLanguageDialog by remember { mutableStateOf(false) }
  val colors = MaterialTheme.appColors

  val langShortCode = when (currentLanguage) {
    AppLanguage.ENGLISH -> "EN"
    AppLanguage.TAMIL -> "TA"
    AppLanguage.HINDI -> "HI"
    AppLanguage.MALAYALAM -> "ML"
    AppLanguage.TELUGU -> "TE"
    AppLanguage.KANNADA -> "KN"
  }

  Surface(
    color = colors.headerNavy,
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Surface(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape),
          color = Color.White,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
        ) {
          Image(
            painter = painterResource(id = R.drawable.school_logo),
            contentDescription = "Jayanthi Matric School Logo",
            modifier = Modifier
              .fillMaxSize()
              .clip(CircleShape)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "Jayanthi Matric",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.headerOnNavy,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "Tirupur-5 · ${currentUser.effectiveRoleTitle}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.headerSubtleText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp)
      ) {
        // Compact Language Pill
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color.White.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
          modifier = Modifier
            .padding(end = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { showLanguageDialog = true }
            .testTag("language_switch_btn")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Outlined.Language,
              contentDescription = "Select Language",
              tint = colors.headerSubtleText,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = langShortCode,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = colors.headerOnNavy
            )
          }
        }

        // Theme Toggle
        IconButton(
          onClick = onToggleDarkMode,
          modifier = Modifier
            .size(40.dp)
            .testTag("dark_mode_toggle_btn")
        ) {
          Icon(
            imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
            contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme",
            tint = colors.headerOnNavy,
            modifier = Modifier.size(20.dp)
          )
        }

        // Settings
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier
            .size(40.dp)
            .testTag("settings_gear_btn")
        ) {
          Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = "App Settings",
            tint = colors.headerOnNavy,
            modifier = Modifier.size(20.dp)
          )
        }

        // Notifications
        IconButton(
          onClick = onOpenNotifications,
          modifier = Modifier
            .size(40.dp)
            .testTag("notification_bell_btn")
        ) {
          BadgedBox(
            badge = {
              if (notificationCount > 0) {
                Badge(
                  containerColor = colors.error,
                  contentColor = Color.White
                ) {
                  Text(
                    text = if (notificationCount > 9) "9+" else "$notificationCount",
                    fontSize = 9.sp
                  )
                }
              }
            }
          ) {
            Icon(
              imageVector = Icons.Outlined.Notifications,
              contentDescription = "Notifications",
              tint = colors.headerOnNavy,
              modifier = Modifier.size(20.dp)
            )
          }
        }

        // Sign Out
        IconButton(
          onClick = { showSignOutConfirm = true },
          modifier = Modifier
            .size(40.dp)
            .testTag("sign_out_btn")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.Logout,
            contentDescription = "Sign Out",
            tint = colors.headerOnNavy,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }

  if (showSignOutConfirm) {
    AlertDialog(
      onDismissRequest = { showSignOutConfirm = false },
      containerColor = colors.cardBackground,
      shape = RoundedCornerShape(18.dp),
      title = {
        Text(
          text = "Sign Out",
          style = MaterialTheme.typography.titleLarge,
          color = colors.textPrimary
        )
      },
      text = {
        Text(
          text = "Sign out from ${currentUser.name} (${currentUser.effectiveRoleTitle})?",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textSecondary
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showSignOutConfirm = false
            onSignOut()
          },
          shape = RoundedCornerShape(10.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text("Sign Out")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutConfirm = false }) {
          Text("Cancel", color = colors.textSecondary)
        }
      }
    )
  }

  if (showLanguageDialog) {
    LanguageSelectionDialog(
      currentLanguage = currentLanguage,
      onSelectLanguage = onChangeLanguage,
      onDismiss = { showLanguageDialog = false }
    )
  }
}

@Composable
fun LanguageSelectionDialog(
  currentLanguage: AppLanguage,
  onSelectLanguage: (AppLanguage) -> Unit,
  onDismiss: () -> Unit
) {
  val colors = MaterialTheme.appColors
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
      border = BorderStroke(1.dp, colors.border),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("language_dialog")
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        DialogHeader(
          title = "Language Settings",
          subtitle = "English · தமிழ் · हिन्दी",
          icon = Icons.Outlined.Language,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(14.dp))

        AppLanguage.entries.forEach { lang ->
          val isSelected = lang == currentLanguage
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) colors.secondaryBlueContainer else colors.subCardBackground,
            border = BorderStroke(
              1.dp,
              if (isSelected) MaterialTheme.colorScheme.primary else colors.border
            ),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                onSelectLanguage(lang)
                onDismiss()
              }
              .testTag("lang_option_${lang.code}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = lang.nativeName,
                  style = MaterialTheme.typography.titleSmall,
                  color = if (isSelected) MaterialTheme.colorScheme.primary else colors.textPrimary
                )
                Text(
                  text = lang.label,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.textSecondary
                )
              }
              if (isSelected) {
                Icon(
                  imageVector = Icons.Outlined.CheckCircle,
                  contentDescription = "Selected",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = colors.border)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "GPS Geofence Alerts",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
          )
          StatusBadgePill(text = "Active (500m)", tone = BadgeTone.SUCCESS)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Offline Local Cache",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
          )
          StatusBadgePill(text = "Room SQLite", tone = BadgeTone.INFO)
        }
      }
    }
  }
}

@Composable
fun BirthdayCelebrationCard(
  studentName: String,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val infiniteTransition = rememberInfiniteTransition(label = "sparkle")
  val iconAlpha by infiniteTransition.animateFloat(
    initialValue = 0.7f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1100, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "iconAlpha"
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("birthday_card"),
    shape = RoundedCornerShape(16.dp),
    color = colors.headerNavy
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "BIRTHDAY WISHES",
          style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
          color = colors.headerSubtleText
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Happy Birthday, $studentName",
          style = MaterialTheme.typography.titleMedium,
          color = colors.headerOnNavy
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Wishing you a joyful and successful academic year ahead from JMHSS Management & Teachers.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.headerSubtleText
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.14f * iconAlpha)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Outlined.Cake,
          contentDescription = "Birthday",
          tint = Color.White,
          modifier = Modifier.size(24.dp)
        )
      }
    }
  }
}

@Composable
fun CelebratoryBirthdayBanner(
  student: Student,
  onResendPush: () -> Unit = {},
  onViewCard: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val infiniteTransition = rememberInfiniteTransition(label = "bday_pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulseScale"
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("celebratory_birthday_banner"),
    shape = RoundedCornerShape(16.dp),
    color = colors.headerNavy
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color.White.copy(alpha = 0.14f)
        ) {
          Text(
            text = "BIRTHDAY CELEBRATION",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.SemiBold,
              letterSpacing = 0.6.sp
            ),
            color = colors.headerOnNavy,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = colors.secondaryBlue
        ) {
          Text(
            text = "Turning ${student.ageTurning}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Outlined.Cake,
            contentDescription = "Birthday Cake",
            tint = Color.White,
            modifier = Modifier.size(26.dp)
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Happy Birthday, ${student.name}",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Class ${student.classSection} · Roll No. ${student.rollNo}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.headerSubtleText
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.08f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "The Management, Principal, and Teachers of Jayanthi Matric warmly wish ${student.name} good health and bright academic success this year.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.headerOnNavy.copy(alpha = 0.92f),
          modifier = Modifier.padding(12.dp)
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = Icons.Outlined.NotificationsActive,
            contentDescription = null,
            tint = colors.headerSubtleText,
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Greeting alert delivered",
            style = MaterialTheme.typography.labelSmall,
            color = colors.headerSubtleText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onViewCard,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = Color.Transparent,
              contentColor = Color.White
            ),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.testTag("view_birthday_card_btn")
          ) {
            Icon(Icons.Outlined.CardGiftcard, null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Card", style = MaterialTheme.typography.labelMedium)
          }

          Button(
            onClick = onResendPush,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = Color.White,
              contentColor = colors.headerNavy
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.testTag("resend_birthday_push_btn")
          ) {
            Text("Re-send", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
          }
        }
      }
    }
  }
}

@Composable
fun BirthdayGreetingCardDialog(
  student: Student,
  onDismiss: () -> Unit
) {
  val colors = MaterialTheme.appColors
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
      border = BorderStroke(1.dp, colors.border),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("birthday_greeting_card_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Surface(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape),
          color = colors.subCardBackground,
          border = BorderStroke(1.dp, colors.border)
        ) {
          Image(
            painter = painterResource(id = R.drawable.school_logo),
            contentDescription = "School Logo",
            modifier = Modifier
              .fillMaxSize()
              .clip(CircleShape)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "JAYANTHI MATRIC HIGHER SECONDARY SCHOOL",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.7.sp
          ),
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = "Tirupur-5 · Established 1994",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = colors.subCardBackground,
          border = BorderStroke(1.dp, colors.border),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            StatusBadgePill(
              text = "HAPPY BIRTHDAY",
              tone = BadgeTone.NAVY,
              icon = Icons.Outlined.Cake
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = student.name,
              style = MaterialTheme.typography.headlineSmall,
              color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Class ${student.grade}-${student.section} · Roll No. ${student.rollNo} · Turning ${student.ageTurning}",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "On this joyous occasion of your birthday, the Jayanthi Matric school family conveys its heartfelt greetings and warmest blessings. May your academic pursuit shine bright with wisdom and dedication.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(18.dp))
        HorizontalDivider(color = colors.border)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(horizontalAlignment = Alignment.Start) {
            Text(
              text = "Principal",
              style = MaterialTheme.typography.labelLarge,
              color = colors.textPrimary
            )
            Text(
              text = "JMHSS Campus",
              style = MaterialTheme.typography.labelSmall,
              color = colors.textSecondary
            )
          }

          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "Correspondent",
              style = MaterialTheme.typography.labelLarge,
              color = colors.textPrimary
            )
            Text(
              text = "School Management",
              style = MaterialTheme.typography.labelSmall,
              color = colors.textSecondary
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        PremiumPrimaryButton(
          text = "Close Card",
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("close_birthday_dialog_btn")
        )
      }
    }
  }
}

@Composable
fun AttendanceBadge(status: AttendanceStatus, modifier: Modifier = Modifier) {
  val (tone, label) = when (status) {
    AttendanceStatus.PRESENT -> BadgeTone.SUCCESS to "Present"
    AttendanceStatus.ABSENT -> BadgeTone.ERROR to "Absent"
    AttendanceStatus.LATE -> BadgeTone.WARNING to "Late"
    AttendanceStatus.ON_LEAVE -> BadgeTone.INFO to "On Leave"
  }
  StatusBadgePill(text = label, tone = tone, modifier = modifier)
}

@Composable
fun LeaveStatusBadge(status: LeaveStatus, modifier: Modifier = Modifier) {
  val tone = when (status) {
    LeaveStatus.APPROVED -> BadgeTone.SUCCESS
    LeaveStatus.REJECTED -> BadgeTone.ERROR
    LeaveStatus.PENDING_TEACHER -> BadgeTone.WARNING
    LeaveStatus.PENDING_PRINCIPAL -> BadgeTone.INFO
  }
  StatusBadgePill(text = status.displayLabel, tone = tone, modifier = modifier)
}
