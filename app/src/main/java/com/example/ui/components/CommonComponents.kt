package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import com.example.data.model.Student
import androidx.compose.ui.res.painterResource
import com.example.R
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import java.util.Locale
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceStatus
import com.example.data.model.LeaveStatus
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Sensors
import com.example.service.BusGeofenceNotificationHelper
import com.example.data.model.SalemTransportLocations
import com.example.data.model.AppLanguage
import com.example.data.model.UserProfile
import com.example.data.model.VanRoute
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
fun JmhssTopBar(
  currentUser: UserProfile,
  notificationCount: Int,
  currentLanguage: AppLanguage = AppLanguage.ENGLISH,
  onChangeLanguage: (AppLanguage) -> Unit = {},
  onOpenNotifications: () -> Unit,
  onOpenSettings: () -> Unit = {},
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showSignOutConfirm by remember { mutableStateOf(false) }
  var showLanguageDialog by remember { mutableStateOf(false) }

  Surface(
    color = SchoolMaroonPrimary,
    shadowElevation = 4.dp,
    modifier = modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Surface(
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape),
          color = Color.White,
          shadowElevation = 2.dp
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
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.5.sp
            ),
            color = Color.White
          )
          Text(
            text = "Tirupur-5 • ${currentUser.effectiveRoleTitle} Portal",
            style = MaterialTheme.typography.bodySmall,
            color = GoldAccent
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        // App Settings & Language Switcher Action
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color.White.copy(alpha = 0.2f),
          modifier = Modifier
            .testTag("language_switch_btn")
            .clip(RoundedCornerShape(16.dp))
            .clickable { showLanguageDialog = true }
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Language,
              contentDescription = "App Settings and Language",
              tint = GoldAccent,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = currentLanguage.nativeName,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Dedicated Settings Gear Button
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.testTag("settings_btn").testTag("settings_gear_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "App Settings & Account Deletion",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
          )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Notifications Bell
        IconButton(
          onClick = onOpenNotifications,
          modifier = Modifier.testTag("notification_bell_btn")
        ) {
          BadgedBox(
            badge = {
              if (notificationCount > 0) {
                Badge(
                  containerColor = GoldAccent,
                  contentColor = Color.White
                ) {
                  Text("$notificationCount")
                }
              }
            }
          ) {
            Icon(
              imageVector = Icons.Default.Notifications,
              contentDescription = "Notifications",
              tint = Color.White
            )
          }
        }


        Spacer(modifier = Modifier.width(6.dp))

        // Sign Out Button
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = Color.White.copy(alpha = 0.18f),
          modifier = Modifier
            .testTag("sign_out_btn")
            .clip(RoundedCornerShape(18.dp))
            .clickable { showSignOutConfirm = true }
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Logout,
              contentDescription = "Sign Out",
              tint = Color.White,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Sign Out",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color.White
            )
          }
        }
      }
    }
  }

  if (showSignOutConfirm) {
    androidx.compose.material3.AlertDialog(
      onDismissRequest = { showSignOutConfirm = false },
      title = { Text("Sign Out of Portal?", fontWeight = FontWeight.Bold) },
      text = { Text("Are you sure you want to sign out from ${currentUser.name} (${currentUser.userRole.displayName})?") },
      confirmButton = {
        androidx.compose.material3.Button(
          onClick = {
            showSignOutConfirm = false
            onSignOut()
          },
          colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary)
        ) {
          Text("Sign Out")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutConfirm = false }) {
          Text("Cancel")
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
  androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("settings_dialog")
        .testTag("language_dialog")
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Language, contentDescription = null, tint = SchoolMaroonPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "App Settings / அமைப்புகள் / सेटिंग्स",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
          }
          TextButton(onClick = onDismiss) {
            Text("Close")
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Choose your preferred language (can be switched anytime in App Settings):",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        AppLanguage.entries.forEach { lang ->
          val isSelected = lang == currentLanguage
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) SchoolMaroonPrimary.copy(alpha = 0.08f) else Color.Transparent,
            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, SchoolMaroonPrimary) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                onSelectLanguage(lang)
                onDismiss()
              }
              .padding(vertical = 4.dp)
              .testTag("lang_option_${lang.code}")
              .testTag("settings_lang_${lang.code}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = lang.nativeName,
                  style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                  color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = lang.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Selected",
                  tint = SchoolMaroonPrimary,
                  modifier = Modifier.size(22.dp)
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Divider(color = Color(0xFFE2E8F0))
        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "GPS Geofence & Proximity Alerts",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "Active (500m)",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Offline Mode Storage",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "Room SQLite Active",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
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
  val infiniteTransition = rememberInfiniteTransition(label = "sparkle")
  val sparkleAlpha by infiniteTransition.animateFloat(
    initialValue = 0.4f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "sparkleAlpha"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("birthday_card"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
  ) {
    Box(
      modifier = Modifier
        .background(
          Brush.horizontalGradient(
            listOf(
              Color(0xFF831843),
              Color(0xFFBE185D),
              GoldAccent
            )
          )
        )
        .padding(16.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Cake,
              contentDescription = "Birthday",
              tint = GoldContainer,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "🎉 Happy Birthday!",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = GoldContainer
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Wishing $studentName a glorious and successful year ahead! Hearty wishes from JMHSS Management & Teachers.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.95f)
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(GoldContainer.copy(alpha = sparkleAlpha)),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "🎂",
            fontSize = 28.sp
          )
        }
      }
    }
  }
}

/**
 * High-fidelity Celebratory Birthday Banner displayed prominently on the Home Screen.
 * Features festive animated gradient, shimmer, personalized management blessings,
 * and direct push alert trigger & greeting card view.
 */
@Composable
fun CelebratoryBirthdayBanner(
  student: Student,
  onResendPush: () -> Unit = {},
  onViewCard: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "bday_sparkle")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulseScale"
  )
  val sparkleGlow by infiniteTransition.animateFloat(
    initialValue = 0.6f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "sparkleGlow"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("celebratory_birthday_banner"),
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
  ) {
    Box(
      modifier = Modifier
        .background(
          Brush.linearGradient(
            colors = listOf(
              Color(0xFF701A75), // Royal Plum
              Color(0xFF831843), // School Deep Maroon
              Color(0xFF9D174D), // Magenta
              Color(0xFFBE185D), // Radiant Rose
              Color(0xFFB45309)  // Shimmering Amber Gold
            )
          )
        )
        .padding(18.dp)
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Top Badges Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = GoldContainer.copy(alpha = 0.95f),
            shadowElevation = 2.dp
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text("✨", fontSize = 12.sp)
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "SPECIAL CELEBRATION TODAY",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = SchoolMaroonDark,
                letterSpacing = 0.6.sp
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.22f)
          ) {
            Text(
              text = "Turning ${student.ageTurning} Years 🎂",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Center Student Greeting
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(GoldContainer.copy(alpha = sparkleGlow))
              .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale),
            contentAlignment = Alignment.Center
          ) {
            Text(text = "🎂", fontSize = 34.sp)
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Happy Birthday, ${student.name}! 🎉",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp
              ),
              color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Class ${student.classSection} • Roll No. ${student.rollNo} • JMHSS Scholar",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = GoldContainer
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Official Management & Principal Blessing Text
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.Black.copy(alpha = 0.22f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "“The Management, Principal Dr. A. Senthil Kumar, and Teachers of Jayanthi Matric warmly wish ${student.name} joyful birthday blessings, brilliant health, and sterling success in this academic year!”",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = Color.White.copy(alpha = 0.95f),
            modifier = Modifier.padding(10.dp)
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Notification Status & Interactive Buttons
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
              imageVector = Icons.Default.NotificationsActive,
              contentDescription = null,
              tint = GoldAccent,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Push alert delivered to parent device 📲",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.92f)
            )
          }

          Row {
            OutlinedButton(
              onClick = onViewCard,
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White.copy(alpha = 0.15f),
                contentColor = Color.White
              ),
              border = BorderStroke(1.dp, GoldAccent),
              contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.testTag("view_birthday_card_btn")
            ) {
              Text("Card 🎁", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
              onClick = onResendPush,
              shape = RoundedCornerShape(16.dp),
              colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
              contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.testTag("resend_birthday_push_btn")
            ) {
              Text("Re-send 🔔", fontSize = 11.sp, color = SchoolMaroonDark, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

/**
 * Elegant Birthday Greeting Card Dialog with school crest and official signatures.
 */
@Composable
fun BirthdayGreetingCardDialog(
  student: Student,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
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
        // School crest logo
        Surface(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape),
          color = SchoolMaroonPrimary.copy(alpha = 0.1f)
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
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary,
          letterSpacing = 0.8.sp
        )
        Text(
          text = "Tirupur-5 • Established 1994",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Decorative birthday banner
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = GoldContainer,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text("🎉 HAPPY BIRTHDAY! 🎉", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = SchoolMaroonDark)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = student.name,
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = SchoolMaroonPrimary
            )
            Text(
              text = "Class ${student.grade}-${student.section} • Roll No. ${student.rollNo} • Turning ${student.ageTurning}",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = SchoolMaroonDark
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "On this joyous occasion of your birthday, the Jayanthi Matric school family conveys its heartfelt greetings and warmest blessings. May your academic pursuit shine bright with wisdom, dedication, and golden laurels.",
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
          color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Signatures
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(horizontalAlignment = Alignment.Start) {
            Text(
              text = "Dr. A. Senthil Kumar",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text("Principal, JMHSS", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
          }

          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "Thiru. S. Jayanthi",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text("Correspondent & Trustee", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("close_birthday_dialog_btn")
        ) {
          Text("Close Card")
        }
      }
    }
  }
}

@Composable
fun AttendanceBadge(status: AttendanceStatus, modifier: Modifier = Modifier) {
  val (bgColor, textColor, label) = when (status) {
    AttendanceStatus.PRESENT -> Triple(StatusPresentBg, StatusPresentGreen, "Present")
    AttendanceStatus.ABSENT -> Triple(StatusAbsentBg, StatusAbsentRed, "Absent")
    AttendanceStatus.LATE -> Triple(StatusPendingBg, StatusPendingAmber, "Late")
    AttendanceStatus.ON_LEAVE -> Triple(SchoolMaroonContainer, SchoolMaroonPrimary, "On Leave")
  }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
    modifier = modifier
  ) {
    Text(
      text = label,
      color = textColor,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
  }
}

@Composable
fun LeaveStatusBadge(status: LeaveStatus, modifier: Modifier = Modifier) {
  val (bgColor, textColor) = when (status) {
    LeaveStatus.APPROVED -> Pair(StatusPresentBg, StatusPresentGreen)
    LeaveStatus.REJECTED -> Pair(StatusAbsentBg, StatusAbsentRed)
    LeaveStatus.PENDING_TEACHER -> Pair(StatusPendingBg, StatusPendingAmber)
    LeaveStatus.PENDING_PRINCIPAL -> Pair(StatusVanActiveBg, StatusVanActive)
  }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
    modifier = modifier
  ) {
    Text(
      text = status.displayLabel,
      color = textColor,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
  }
}

/**
 * Google Maps Styled School Van Navigation Interface
 * Provides a realistic navigation experience with turn banner, vector street map canvas,
 * route polyline, live pulsing GPS beacon, and Google Maps ETA HUD.
 */
@Composable
fun SchoolVanInteractiveMap(
  route: VanRoute,
  onSimulateNextStop: () -> Unit,
  studentPickupStop: String = "Ammapet Main Road",
  studentName: String = "Kavin M.",
  studentId: String = "stud-1",
  onTriggerGeofenceTestPush: () -> Unit = {},
  onSimulateBusApproaching: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "gps_radar")
  val pulseRadius by infiniteTransition.animateFloat(
    initialValue = 10f,
    targetValue = 26f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "pulseRadius"
  )
  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.7f,
    targetValue = 0f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "pulseAlpha"
  )

  var selectedRadiusMeters by remember { mutableStateOf(500.0) }

  // Calculate live distance between bus GPS and the student's designated pickup stop
  val (pickupLat, pickupLng) = SalemTransportLocations.getCoordinatesForStop(studentPickupStop)
  val distanceMeters = BusGeofenceNotificationHelper.calculateDistanceMeters(
    lat1 = route.currentLat,
    lon1 = route.currentLng,
    lat2 = pickupLat,
    lon2 = pickupLng
  )
  val isInsideGeofence = distanceMeters <= selectedRadiusMeters

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("van_interactive_map"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
  ) {
    Column {
      // 1. Google Maps Navigation Header (Turn Instruction Banner)
      Surface(
        color = Color(0xFF0F5132), // Google Maps navigation dark green
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Navigation,
                contentDescription = "Turn Next",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Next: ${route.nextStop}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
              Text(
                text = "Route 04 • Salem Junction Sector • Traffic Normal 🟢",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
              )
            }
          }

          // Speedometer pill
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.18f)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Speed,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${route.speedKmh} km/h",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
            }
          }
        }
      }

      // 2. Realistic Google Maps Canvas with Streets, Route Polyline, Geofenced Radius & Live GPS Beacon
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(220.dp)
          .background(Color(0xFFE8ECEF)) // Google Maps road grey
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val canvasW = size.width
          val canvasH = size.height

          // A. Draw green park area (like Gandhi Stadium / Salem Municipal Park)
          drawRect(
            color = Color(0xFFDCFCE7),
            topLeft = Offset(canvasW * 0.05f, canvasH * 0.1f),
            size = androidx.compose.ui.geometry.Size(canvasW * 0.28f, canvasH * 0.35f)
          )

          // B. Draw water canal / river (Thirumanimutharu River channel)
          val riverPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(canvasW * 0.65f, 0f)
            cubicTo(
              canvasW * 0.7f, canvasH * 0.35f,
              canvasW * 0.55f, canvasH * 0.65f,
              canvasW * 0.6f, canvasH
            )
          }
          drawPath(
            path = riverPath,
            color = Color(0xFFBAE6FD),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 14.dp.toPx())
          )

          // C. Urban street grid (white roads with grey casing)
          val roadStroke = 7.dp.toPx()
          val roadColor = Color.White
          drawLine(roadColor, Offset(0f, canvasH * 0.3f), Offset(canvasW, canvasH * 0.3f), roadStroke)
          drawLine(roadColor, Offset(0f, canvasH * 0.7f), Offset(canvasW, canvasH * 0.7f), roadStroke)
          drawLine(roadColor, Offset(canvasW * 0.35f, 0f), Offset(canvasW * 0.35f, canvasH), roadStroke)
          drawLine(roadColor, Offset(canvasW * 0.82f, 0f), Offset(canvasW * 0.82f, canvasH), roadStroke)

          // D. Arterial School Route Waypoints
          val routePoints = listOf(
            Offset(canvasW * 0.1f, canvasH * 0.85f),  // Stop 0: Depot / Old Bus Stand
            Offset(canvasW * 0.3f, canvasH * 0.68f),  // Stop 1: Salem Old Bus Stand
            Offset(canvasW * 0.5f, canvasH * 0.5f),   // Stop 2: Ammapet Main Road (Default Pickup)
            Offset(canvasW * 0.72f, canvasH * 0.38f), // Stop 3: Ponnammapet Gate
            Offset(canvasW * 0.9f, canvasH * 0.18f)   // Campus Destination
          )

          // Route base line
          for (i in 0 until routePoints.size - 1) {
            drawLine(
              color = Color.White,
              start = routePoints[i],
              end = routePoints[i + 1],
              strokeWidth = 16.dp.toPx()
            )
          }

          // Route polyline (completed in grey, upcoming in Google blue)
          for (i in 0 until routePoints.size - 1) {
            val isCompleted = i < route.currentStopIndex
            drawLine(
              color = if (isCompleted) Color(0xFF64748B) else Color(0xFF1A73E8),
              start = routePoints[i],
              end = routePoints[i + 1],
              strokeWidth = 7.dp.toPx()
            )
          }

          // Determine pickup point position on canvas
          val pickupIndex = when {
            studentPickupStop.contains("Salem Old Bus", ignoreCase = true) -> 1
            studentPickupStop.contains("Ponnammapet", ignoreCase = true) -> 3
            studentPickupStop.contains("Ayothiya", ignoreCase = true) -> 3
            else -> 2 // Ammapet Main Road
          }
          val pickupPoint = routePoints.getOrElse(pickupIndex) { routePoints[2] }

          // --- E. Predefined Geofenced Radius Overlay Circle around Pickup Stop ---
          val geofenceCanvasRadius = when (selectedRadiusMeters) {
            300.0 -> 28.dp.toPx()
            1000.0 -> 48.dp.toPx()
            else -> 36.dp.toPx() // 500m default
          }

          // Translucent geofence fill
          drawCircle(
            color = if (isInsideGeofence) Color(0x3810B981) else Color(0x221A73E8),
            radius = geofenceCanvasRadius,
            center = pickupPoint
          )

          // Dashed geofence boundary ring
          drawCircle(
            color = if (isInsideGeofence) Color(0xFF10B981) else Color(0xFF1A73E8),
            radius = geofenceCanvasRadius,
            center = pickupPoint,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
              width = 2.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )
          )

          // Route Waypoint Stop Markers
          routePoints.forEachIndexed { idx, pt ->
            val isPassed = idx <= route.currentStopIndex
            val isCampus = idx == routePoints.size - 1
            val isPickup = idx == pickupIndex

            when {
              isCampus -> {
                // JMHSS Campus destination pin
                drawCircle(color = Color(0xFFEA4335), radius = 12.dp.toPx(), center = pt)
                drawCircle(color = Color.White, radius = 6.dp.toPx(), center = pt)
              }
              isPickup -> {
                // Designated Student Pickup Pin (Gold & Maroon)
                drawCircle(color = Color(0xFFD4AF37), radius = 11.dp.toPx(), center = pt)
                drawCircle(color = Color(0xFF6B0F24), radius = 6.dp.toPx(), center = pt)
                drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = pt)
              }
              else -> {
                drawCircle(color = if (isPassed) Color(0xFF10B981) else Color(0xFF94A3B8), radius = 8.dp.toPx(), center = pt)
                drawCircle(color = Color.White, radius = 4.dp.toPx(), center = pt)
              }
            }
          }

          // F. Live Van GPS Beacon
          val currentStopIdx = route.currentStopIndex.coerceIn(0, routePoints.size - 1)
          val busPos = routePoints[currentStopIdx]

          // Pulsing radar ring
          if (route.isActive) {
            drawCircle(
              color = (if (isInsideGeofence) Color(0xFF10B981) else Color(0xFF1A73E8)).copy(alpha = pulseAlpha),
              radius = pulseRadius.dp.toPx(),
              center = busPos
            )
          }

          // Solid navigation beacon puck
          drawCircle(color = Color.White, radius = 12.dp.toPx(), center = busPos)
          drawCircle(
            color = if (isInsideGeofence) Color(0xFF10B981) else Color(0xFF1A73E8),
            radius = 9.dp.toPx(),
            center = busPos
          )
          drawCircle(color = Color.White, radius = 4.dp.toPx(), center = busPos)
        }

        // Floating Map Overlay Status Chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // Live GPS indicator
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = Color.White.copy(alpha = 0.95f),
              shadowElevation = 2.dp
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (route.isActive) Color(0xFF10B981) else Color(0xFF94A3B8))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (route.isActive) "Live GPS" else "Depot Idle",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (route.isActive) Color(0xFF0F5132) else Color(0xFF475569)
                )
              }
            }

            // Geofence Status Pill
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (isInsideGeofence) Color(0xFFDCFCE7) else Color.White.copy(alpha = 0.95f),
              border = if (isInsideGeofence) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)) else null,
              shadowElevation = 2.dp
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = if (isInsideGeofence) Icons.Default.NotificationsActive else Icons.Default.Sensors,
                  contentDescription = null,
                  tint = if (isInsideGeofence) Color(0xFF047857) else Color(0xFF1A73E8),
                  modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (isInsideGeofence) "In 500m Geofence! 🔔" else "Geofence Armed",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (isInsideGeofence) Color(0xFF047857) else Color(0xFF1E293B)
                )
              }
            }
          }

          // Campus Pin Label
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF6B0F24),
            shadowElevation = 2.dp
          ) {
            Text(
              text = "🏫 JMHSS Campus",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
          }
        }
      }

      // 3. Predefined Geofenced Radius Proximity Alert Banner
      Surface(
        color = if (isInsideGeofence) Color(0xFFDCFCE7) else Color(0xFFF8FAFC),
        shape = RoundedCornerShape(bottomStart = 0.dp, bottomEnd = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
          1.dp,
          if (isInsideGeofence) Color(0xFF10B981) else Color(0xFFE2E8F0)
        ),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(if (isInsideGeofence) Color(0xFF10B981) else SchoolMaroonPrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (isInsideGeofence) Icons.Default.NotificationsActive else Icons.Default.Place,
                  contentDescription = null,
                  tint = if (isInsideGeofence) Color.White else SchoolMaroonPrimary,
                  modifier = Modifier.size(20.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = if (isInsideGeofence) "🔔 GEOFENCE TRIGGERED: Bus Approaching!" else "Pickup Stop: $studentPickupStop",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = if (isInsideGeofence) Color(0xFF065F46) else SchoolMaroonPrimary
                )
                Text(
                  text = if (isInsideGeofence) {
                    "Bus is within 500m of your stop (~${distanceMeters.toInt()}m). Push notification delivered to parent device!"
                  } else {
                    "Distance: ~${distanceMeters.toInt()}m away • Predefined 500m geofence active"
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = if (isInsideGeofence) Color(0xFF047857) else Color(0xFF475569)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Geofence Radius Selector (300m / 500m / 1000m)
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "Geofence Radius:",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = Color(0xFF475569)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf(300.0 to "300m", 500.0 to "500m (Default)", 1000.0 to "1 km").forEach { (rad, label) ->
                val isSelected = selectedRadiusMeters == rad
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isSelected) SchoolMaroonPrimary else Color.White,
                  border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
                  modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { selectedRadiusMeters = rad }
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                    color = if (isSelected) Color.White else Color(0xFF334155),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }
            }
          }
        }
      }

      // 4. Google Maps Bottom ETA Card & Interactive Testing Controls
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Row(verticalAlignment = Alignment.Bottom) {
              Text(
                text = if (route.isArrivedAtSchool) "Arrived" else if (route.isActive) "${(distanceMeters / 250).toInt().coerceAtLeast(1)} min" else "Scheduled",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = if (route.isArrivedAtSchool) StatusPresentGreen else if (route.isActive) Color(0xFF188038) else Color(0xFF475569)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = if (route.isArrivedAtSchool) "Campus Gate" else "${distanceMeters.toInt()}m away",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Text(
              text = "${route.routeNumber} • Vehicle: ${route.vehicleNumber}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (route.isArrivedAtSchool) StatusPresentBg else if (route.isActive) StatusVanActiveBg else Color(0xFFF1F5F9)
          ) {
            Text(
              text = if (route.isArrivedAtSchool) "At School 🏫" else if (route.isActive) "In Transit 🚌" else "Idle / Standby",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (route.isArrivedAtSchool) StatusPresentGreen else if (route.isActive) StatusVanActive else Color(0xFF64748B),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Divider(color = Color(0xFFF1F5F9))
        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons Row: Test Push & Simulation Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // 1. Instant Geofence Push Test
          OutlinedButton(
            onClick = onTriggerGeofenceTestPush,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("btn_test_geofence_push")
          ) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp), tint = SchoolMaroonPrimary)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Test Push 🔔", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonPrimary)
          }

          // 2. Simulate Bus entering 500m geofence radius
          OutlinedButton(
            onClick = onSimulateBusApproaching,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("btn_simulate_geofence_approach")
          ) {
            Icon(Icons.Default.DirectionsBus, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF059669))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Simulate 350m 🚍", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669))
          }

          // 3. Advance to next stop
          if (route.isActive && !route.isArrivedAtSchool) {
            Button(
              onClick = onSimulateNextStop,
              colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("simulate_van_progress_btn")
            ) {
              Text("Next Stop ⏩", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }

        AnimatedVisibility(visible = route.isArrivedAtSchool) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 10.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(StatusPresentBg)
              .padding(10.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = StatusPresentGreen
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Van arrived safely at JMHSS school campus. Handover complete.",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = StatusPresentGreen
              )
            }
          }
        }
      }
    }
  }
}

