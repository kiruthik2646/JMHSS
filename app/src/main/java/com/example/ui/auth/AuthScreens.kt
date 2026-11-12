package com.example.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.window.Dialog
import com.example.data.model.AccountStatus
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusPendingAmber
import com.example.ui.theme.StatusPendingBg
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.example.data.model.AppLanguage
import com.example.data.model.ChildRegistrationData
import com.example.data.model.SchoolLanguageStrings
import com.example.ui.theme.StatusPresentGreen
import com.example.ui.theme.StatusAbsentRed
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.FactCheck
import com.example.data.model.AccountCreationLog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
  currentLanguage: AppLanguage = AppLanguage.ENGLISH,
  existingUsers: List<UserProfile> = emptyList(),
  activeBusNames: List<String> = emptyList(),
  staffContacts: List<com.example.data.model.StaffContact> = emptyList(),
  onLanguageChange: (AppLanguage) -> Unit = {},
  onLogin: (identifier: String, role: UserRole, enteredBusName: String) -> Unit,
  onRegister: (
    name: String,
    phone: String,
    email: String,
    admissionNo: String,
    role: UserRole,
    assignedClass: String,
    language: AppLanguage,
    children: List<ChildRegistrationData>,
    driverVanDetails: String,
    classTeacherFor: String,
    subjectSpecialization: String,
    subjectClasses: List<String>,
    customRole: String,
    dob: String,
    usesSchoolVan: Boolean,
    vanName: String,
    isAlsoParent: Boolean,
    classSubjectsMap: Map<String, String>
  ) -> Unit,

  onGoogleSignIn: () -> Unit,
  onQuickDemoSwitch: (UserRole) -> Unit = {},
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Login, 1: Register
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {

      // Jayanthi Matric Hr. Sec. School Official Crest
      Surface(
        modifier = Modifier
          .size(92.dp)
          .clip(CircleShape),
        shadowElevation = 4.dp,
        color = Color.White
      ) {
        Image(
          painter = painterResource(id = R.drawable.school_logo),
          contentDescription = "Jayanthi Matric Hr. Sec. School Logo",
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "JAYANTHI MATRIC",
        style = MaterialTheme.typography.headlineMedium.copy(
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 1.5.sp
        ),
        color = SchoolMaroonPrimary
      )

      Text(
        text = SchoolLanguageStrings.appTitle(currentLanguage),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = SchoolLanguageStrings.tagline(currentLanguage),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(18.dp))

      // Tab selector: Login vs Register
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = SchoolMaroonPrimary,
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .fillMaxWidth()
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text(SchoolLanguageStrings.signIn(currentLanguage), fontWeight = FontWeight.Bold) },
          modifier = Modifier.testTag("tab_login")
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text(SchoolLanguageStrings.newRegistration(currentLanguage), fontWeight = FontWeight.Bold) },
          modifier = Modifier.testTag("tab_register")
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      if (selectedTab == 0) {
        LoginContent(
          onLogin = onLogin,
          onGoogleSignIn = onGoogleSignIn,
          onQuickRoleLogin = onQuickDemoSwitch
        )
      } else {
        RegisterContent(
          currentLanguage = currentLanguage,
          existingUsers = existingUsers,
          activeBusNames = activeBusNames,
          staffContacts = staffContacts,
          onLanguageChange = onLanguageChange,
          onRegister = onRegister
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginContent(
  onLogin: (identifier: String, role: UserRole, enteredBusName: String) -> Unit,
  onGoogleSignIn: () -> Unit,
  onQuickRoleLogin: (UserRole) -> Unit = {}
) {
  var identifier by remember { mutableStateOf("") }
  var selectedRole by remember { mutableStateOf(UserRole.PARENT) }
  var enteredDriverBusName by remember { mutableStateOf("Van 01 - Palladam Route") }
  var roleDropdownExpanded by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth()) {
    // Real Institutional Credential Sign-In Card
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(SchoolMaroonPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = when (selectedRole) {
                UserRole.PARENT -> Icons.Default.Person
                UserRole.TEACHER -> Icons.Default.School
                UserRole.DRIVER -> Icons.Default.DirectionsBus
                UserRole.PRINCIPAL -> Icons.Default.Security
                UserRole.MANAGEMENT -> Icons.Default.Badge
                UserRole.CORRESPONDENT -> Icons.Default.AccountBalance
              },
              contentDescription = null,
              tint = SchoolMaroonPrimary,
              modifier = Modifier.size(24.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Sign In to School Portal",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text(
              text = "Enter your registered credentials below",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Role selector dropdown
        ExposedDropdownMenuBox(
          expanded = roleDropdownExpanded,
          onExpandedChange = { roleDropdownExpanded = !roleDropdownExpanded }
        ) {
          OutlinedTextField(
            value = selectedRole.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Portal Role") },
            leadingIcon = {
              Icon(
                imageVector = when (selectedRole) {
                  UserRole.PARENT -> Icons.Default.Person
                  UserRole.TEACHER -> Icons.Default.School
                  UserRole.DRIVER -> Icons.Default.DirectionsBus
                  UserRole.PRINCIPAL -> Icons.Default.Security
                  UserRole.MANAGEMENT -> Icons.Default.Badge
                  UserRole.CORRESPONDENT -> Icons.Default.AccountBalance
                },
                contentDescription = null,
                tint = SchoolMaroonPrimary
              )
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleDropdownExpanded) },
            modifier = Modifier
              .menuAnchor()
              .fillMaxWidth()
              .testTag("login_role_dropdown")
          )
          ExposedDropdownMenu(
            expanded = roleDropdownExpanded,
            onDismissRequest = { roleDropdownExpanded = false }
          ) {
            UserRole.entries.forEach { role ->
              DropdownMenuItem(
                text = {
                  Column {
                    Text(role.displayName, fontWeight = FontWeight.Bold)
                    Text(role.roleDescription, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                },
                onClick = {
                  selectedRole = role
                  roleDropdownExpanded = false
                }
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = identifier,
          onValueChange = { identifier = it },
          label = {
            Text(
              when (selectedRole) {
                UserRole.PARENT -> "Your Name / Mobile / Admission No"
                UserRole.TEACHER -> "Teacher Name / Phone / Email"
                UserRole.DRIVER -> "Driver Name / Phone"
                UserRole.PRINCIPAL -> "Principal Name / Email / Phone"
                UserRole.MANAGEMENT -> "Staff Name / Phone / Email"
                UserRole.CORRESPONDENT -> "Correspondent Name / Phone"
              }
            )
          },
          placeholder = {
            Text(
              when (selectedRole) {
                UserRole.PARENT -> "e.g. Murugan P. or 9842154321"
                UserRole.TEACHER -> "e.g. Mrs. Revathi or 9443211223"
                UserRole.DRIVER -> "e.g. Shanmugam or 9789033445"
                UserRole.PRINCIPAL -> "e.g. Dr. Senthil Kumar or 9840099881"
                UserRole.MANAGEMENT -> "e.g. S. Ramanathan or 9444055667"
                UserRole.CORRESPONDENT -> "e.g. Jayanthi Chettiar or 9443200001"
              }
            )
          },
          leadingIcon = {
            Icon(Icons.Default.Badge, contentDescription = null, tint = SchoolMaroonPrimary)
          },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("login_identifier_input")
        )

        if (selectedRole == UserRole.DRIVER) {
          Spacer(modifier = Modifier.height(12.dp))
          OutlinedTextField(
            value = enteredDriverBusName,
            onValueChange = { enteredDriverBusName = it },
            label = { Text("Driver Bus / Van Name *") },
            placeholder = { Text("e.g. Van 01 - Palladam Route or 4A") },
            supportingText = { Text("This bus name will be collected and offered in Parent Quick Select.", fontSize = 11.sp) },
            leadingIcon = {
              Icon(Icons.Default.DirectionsBus, contentDescription = null, tint = SchoolMaroonPrimary)
            },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("driver_login_bus_name_input")
          )

          Spacer(modifier = Modifier.height(4.dp))
          Text(text = "Quick Select Bus Name:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonPrimary)
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf("Van 01 - Palladam Route", "Van 02 - Arulpuram Route", "Van 03 - Veerapandi Route", "Van 04 - Tiruppur Town Route", "Van 05 - Kangeyam Road").forEach { bOpt ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (enteredDriverBusName == bOpt) GoldContainer else Color(0xFFF1F5F9),
                border = BorderStroke(1.dp, if (enteredDriverBusName == bOpt) GoldAccent else Color(0xFFCBD5E1)),
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { enteredDriverBusName = bOpt }
              ) {
                Text(
                  text = bOpt,
                  fontSize = 11.sp,
                  fontWeight = if (enteredDriverBusName == bOpt) FontWeight.Bold else FontWeight.Normal,
                  color = if (enteredDriverBusName == bOpt) SchoolMaroonDark else Color(0xFF334155),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
          onClick = { onLogin(identifier, selectedRole, if (selectedRole == UserRole.DRIVER) enteredDriverBusName else "") },
          colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("login_submit_btn")
        ) {
          Text("Sign In to ${selectedRole.displayName} Portal", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Divider(modifier = Modifier.weight(1f))
          Text(
            text = "  OR  ",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Divider(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Google Sign-In with Credential Manager
        OutlinedButton(
          onClick = onGoogleSignIn,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("google_signin_btn")
        ) {
          Icon(
            imageVector = Icons.Default.Email,
            contentDescription = "Google",
            tint = SchoolMaroonPrimary
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Sign in with Google",
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Institutional Notice & Credentials Reference Card
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(0xFFF8FAFC),
      border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Info, contentDescription = null, tint = SchoolMaroonPrimary, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Institutional Portal Access Guide",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "• Enrolled Parents: Enter student Admission No (e.g. JMHSS-2024-1001) or registered mobile (+91 98421 54321).\n• Teaching Faculty: Enter staff email (e.g. revathi.teacher@jmhss.edu.in) or mobile.\n• Transport Drivers: Enter driver mobile (+91 97890 33445).\n• First-Time Institutional Setup: Register the Principal or Correspondent account via 'New Registration' above. Once created, institutional head accounts are locked.",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF475569),
          lineHeight = 18.sp
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Direct Chrome APK Download & Distribution Guide Card
    var showDownloadGuideDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color(0xFFEFF6FF),
      border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("chrome_download_card")
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Chrome Direct APK Download & Sharing",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF1E40AF)
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Install JMHSS directly on parents', teachers', or drivers' phones by searching in Chrome or downloading via the official school portal.",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF1E3A8A),
          lineHeight = 17.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = {
              val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                  Intent.EXTRA_SUBJECT,
                  "Jayanthi Matric Higher Secondary School App Download"
                )
                putExtra(
                  Intent.EXTRA_TEXT,
                  "Download the official Jayanthi Matric Higher Secondary School (JMHSS) Android App directly from Chrome:\n\n🌐 Search 'Jayanthi Matric Higher Secondary School' in Chrome or open: https://jayanthimatric.edu.in/download\n\nDirect APK download link: https://jayanthimatric.edu.in/JMHSS-School-app-debug.apk\n\nFeatures: Live School Bus GPS tracking, student attendance, birthday greetings, and digital exam marks!"
                )
              }
              context.startActivity(Intent.createChooser(shareIntent, "Share JMHSS Download Link"))
            },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .weight(1f)
              .height(40.dp)
              .testTag("share_apk_btn")
          ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF1D4ED8))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share Link", fontSize = 12.sp, color = Color(0xFF1D4ED8), fontWeight = FontWeight.SemiBold)
          }

          Button(
            onClick = { showDownloadGuideDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
              .weight(1f)
              .height(40.dp)
              .testTag("how_to_install_btn")
          ) {
            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Chrome Guide", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }

    if (showDownloadGuideDialog) {
      Dialog(onDismissRequest = { showDownloadGuideDialog = false }) {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
        ) {
          Column(
            modifier = Modifier
              .padding(20.dp)
              .verticalScroll(rememberScrollState())
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(Color(0xFFDBEAFE)),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF1D4ED8))
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  "Chrome Direct APK Guide",
                  fontWeight = FontWeight.Bold,
                  fontSize = 16.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  "Jayanthi Matric Hr. Sec. School",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "How to download & install on other Android phones:",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            val steps = listOf(
              "1. Search 'Jayanthi Matric Higher Secondary School' in Google Chrome or open the school portal link.",
              "2. Tap 'Download APK Directly' (JMHSS-School-app-debug.apk).",
              "3. When Chrome asks 'File might be harmful. Do you want to download anyway?', tap 'Download anyway'.",
              "4. Once downloaded, tap 'Open'. If Chrome asks for permission to install, tap 'Settings' -> enable 'Allow from this source'.",
              "5. Tap 'Install'. Once installed, open JMHSS and sign in using your mobile number or admission number!"
            )

            steps.forEach { step ->
              Text(
                text = step,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp),
                lineHeight = 18.sp
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
              onClick = { showDownloadGuideDialog = false },
              colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("close_download_guide_btn")
            ) {
              Text("Understood", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterContent(
  currentLanguage: AppLanguage = AppLanguage.ENGLISH,
  existingUsers: List<UserProfile> = emptyList(),
  activeBusNames: List<String> = emptyList(),
  staffContacts: List<com.example.data.model.StaffContact> = emptyList(),
  onLanguageChange: (AppLanguage) -> Unit = {},
  onRegister: (
    name: String,
    phone: String,
    email: String,
    admissionNo: String,
    role: UserRole,
    assignedClass: String,
    language: AppLanguage,
    children: List<ChildRegistrationData>,
    driverVanDetails: String,
    classTeacherFor: String,
    subjectSpecialization: String,
    subjectClasses: List<String>,
    customRole: String,
    dob: String,
    usesSchoolVan: Boolean,
    vanName: String,
    isAlsoParent: Boolean,
    classSubjectsMap: Map<String, String>
  ) -> Unit
) {

  val hasPrincipalAccount = existingUsers.any {
    it.userRole == UserRole.PRINCIPAL ||
    it.role.equals("PRINCIPAL", ignoreCase = true) ||
    it.customRoleTitle.contains("Principal", ignoreCase = true)
  }
  val hasCorrespondentAccount = existingUsers.any {
    it.userRole == UserRole.CORRESPONDENT ||
    it.role.equals("CORRESPONDENT", ignoreCase = true) ||
    it.customRoleTitle.contains("Correspondent", ignoreCase = true)
  }
  val availableRoles = remember(hasPrincipalAccount, hasCorrespondentAccount) {
    UserRole.entries.filter { role ->
      !(role == UserRole.PRINCIPAL && hasPrincipalAccount) &&
      !(role == UserRole.CORRESPONDENT && hasCorrespondentAccount)
    }
  }

  var selectedLanguage by remember { mutableStateOf(currentLanguage) }
  var name by remember { mutableStateOf("") }
  var dob by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var selectedRole by remember(availableRoles) {
    mutableStateOf(
      if (availableRoles.contains(UserRole.PARENT)) UserRole.PARENT
      else availableRoles.firstOrNull() ?: UserRole.TEACHER
    )
  }

  androidx.compose.runtime.LaunchedEffect(hasPrincipalAccount, hasCorrespondentAccount) {
    if (hasPrincipalAccount && selectedRole == UserRole.PRINCIPAL) {
      selectedRole = availableRoles.firstOrNull { it != UserRole.PRINCIPAL } ?: UserRole.PARENT
    }
    if (hasCorrespondentAccount && selectedRole == UserRole.CORRESPONDENT) {
      selectedRole = availableRoles.firstOrNull { it != UserRole.CORRESPONDENT } ?: UserRole.PARENT
    }
  }
  var assignedClass by remember { mutableStateOf("10-A") }
  var roleDropdownExpanded by remember { mutableStateOf(false) }
  var isCustomRoleMode by remember { mutableStateOf(false) }
  var customRoleInput by remember { mutableStateOf("") }
  var isAlsoParent by remember { mutableStateOf(false) }
  var usesSchoolVan by remember { mutableStateOf(false) }
  var vanName by remember { mutableStateOf("Van 01 - Palladam Route") }

  // Teacher specific multi-class state
  var isClassTeacher by remember { mutableStateOf(true) }
  var classTeacherFor by remember { mutableStateOf("10-A") }
  var subjectSpecialization by remember { mutableStateOf("Mathematics") }
  var selectedSubjectClasses by remember { mutableStateOf(listOf("9-A", "9-B", "10-A", "10-B")) }
  var classSubjectsMap by remember {
    mutableStateOf(
      mapOf(
        "10-A" to "Mathematics",
        "10-B" to "Mathematics",
        "9-A" to "Physics",
        "9-B" to "Science"
      )
    )
  }

  // Dialog state for parents viewing their children's teachers contact
  var viewingTeachersForChild by remember { mutableStateOf<ChildRegistrationData?>(null) }

  // Driver vehicle details
  var driverVanDetails by remember { mutableStateOf("Van 04 - TN 30 BD 4589") }

  // Parent child registration state (Starts with 1 clean child, expandable up to 5)
  val createBlankChild: (Int) -> ChildRegistrationData = { idx ->
    ChildRegistrationData(
      name = "",
      admissionNo = "",
      dob = "",
      grade = "Pre-KG",
      section = "A",
      gender = if (idx % 2 == 0) "Male" else "Female",
      usesSchoolVan = false,
      vanStop = ""
    )
  }

  var registeredChildren by remember {
    mutableStateOf(listOf(createBlankChild(0)))
  }
  var activeChildTabIndex by remember { mutableStateOf(0) }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Text(
        text = SchoolLanguageStrings.newRegistration(selectedLanguage),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = SchoolMaroonPrimary
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Please enter your details to create an official school account.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(14.dp))

      // --- LANGUAGE SELECTION SECTION (Selected once during account creation) ---
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = SchoolMaroonPrimary.copy(alpha = 0.04f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("reg_language_selector")
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Language,
              contentDescription = "Language",
              tint = SchoolMaroonPrimary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Choose Preferred Language / மொழி / भाषा",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            AppLanguage.entries.forEach { lang ->
              val isSelected = lang == selectedLanguage
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.surface,
                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    selectedLanguage = lang
                    onLanguageChange(lang)
                  }
                  .testTag("reg_lang_${lang.code}")
                  .testTag("auth_lang_${lang.code}")
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = null,
                      tint = GoldAccent,
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                  }
                  Text(
                    text = "${lang.nativeName} (${lang.label})",
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                  )
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Role Selection Mode: Standard Dropdown vs Custom Typed Role
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (!isCustomRoleMode) SchoolMaroonPrimary else Color(0xFFF1F5F9),
          border = BorderStroke(1.dp, if (!isCustomRoleMode) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .clickable { isCustomRoleMode = false }
            .testTag("role_mode_select")
        ) {
          Text(
            text = "Select Standard Role",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (!isCustomRoleMode) Color.White else Color(0xFF334155),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (isCustomRoleMode) SchoolMaroonPrimary else Color(0xFFF1F5F9),
          border = BorderStroke(1.dp, if (isCustomRoleMode) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .clickable { isCustomRoleMode = true }
            .testTag("role_mode_custom")
        ) {
          Text(
            text = "Type Custom Role ✍️",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (isCustomRoleMode) Color.White else Color(0xFF334155),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (isCustomRoleMode) {
        val isDuplicatePrincipal = customRoleInput.contains("Principal", ignoreCase = true) && hasPrincipalAccount
        val isDuplicateCorrespondent = customRoleInput.contains("Correspondent", ignoreCase = true) && hasCorrespondentAccount

        OutlinedTextField(
          value = customRoleInput,
          onValueChange = { customRoleInput = it },
          label = { Text("Custom Role Title / Designation *") },
          placeholder = { Text("e.g. Librarian, PET Master, Lab Assistant, Accountant") },
          supportingText = {
            if (isDuplicatePrincipal) {
              Text("Principal already registered. Only 1 Principal allowed.", color = StatusAbsentRed)
            } else if (isDuplicateCorrespondent) {
              Text("Correspondent already registered. Only 1 Correspondent allowed.", color = StatusAbsentRed)
            } else {
              Text("Type your exact institutional designation", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          },
          isError = isDuplicatePrincipal || isDuplicateCorrespondent,
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("custom_role_input")
        )
      } else {
        // Requested Role Dropdown
        ExposedDropdownMenuBox(
          expanded = roleDropdownExpanded,
          onExpandedChange = { roleDropdownExpanded = !roleDropdownExpanded }
        ) {
          OutlinedTextField(
            value = selectedRole.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Account Role") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleDropdownExpanded) },
            modifier = Modifier
              .menuAnchor()
              .fillMaxWidth()
              .testTag("reg_role_dropdown")
          )
          ExposedDropdownMenu(
            expanded = roleDropdownExpanded,
            onDismissRequest = { roleDropdownExpanded = false }
          ) {
            availableRoles.forEach { role ->
              DropdownMenuItem(
                text = { Text(role.displayName) },
                onClick = {
                  selectedRole = role
                  roleDropdownExpanded = false
                }
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))


      val regFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF0F172A),
        unfocusedTextColor = Color(0xFF0F172A),
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        cursorColor = SchoolMaroonPrimary,
        focusedBorderColor = SchoolMaroonPrimary,
        unfocusedBorderColor = Color(0xFF94A3B8),
        focusedLabelColor = SchoolMaroonPrimary,
        unfocusedLabelColor = Color(0xFF475569)
      )
      val regFieldTextStyle = androidx.compose.ui.text.TextStyle(
        color = Color(0xFF0F172A),
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold
      )

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = {
          Text(
            when (selectedRole) {
              UserRole.PARENT -> "Your Full Name (Parent / Guardian) *"
              UserRole.TEACHER -> "Teacher Full Name *"
              UserRole.DRIVER -> "Driver Full Name *"
              UserRole.PRINCIPAL -> "Principal Full Name *"
              UserRole.CORRESPONDENT -> "Correspondent Full Name *"
              UserRole.MANAGEMENT -> "Staff Full Name *"
            }
          )
        },
        placeholder = {
          Text(
            when (selectedRole) {
              UserRole.PARENT -> "Enter your full name (e.g. Murugan P.)"
              UserRole.TEACHER -> "Enter teacher name (e.g. Mrs. Revathi Ramanathan)"
              UserRole.DRIVER -> "Enter driver name (e.g. Shanmugam K.)"
              UserRole.PRINCIPAL -> "Enter principal name (e.g. Dr. A. Senthil Kumar)"
              UserRole.CORRESPONDENT -> "Enter correspondent name (e.g. Thiru. S. Jayanthi Chettiar)"
              UserRole.MANAGEMENT -> "Enter staff name (e.g. Thiru. S. Ramanathan)"
            }
          )
        },
        supportingText = {
          Text(
            if (name.isBlank()) "Required: Please enter your full name" else "Your registered name will appear on school records",
            fontSize = 11.sp,
            color = if (name.isBlank()) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant
          )
        },
        isError = name.isBlank() && phone.isNotBlank(),
        leadingIcon = { Icon(Icons.Default.Person, null, tint = SchoolMaroonPrimary) },
        singleLine = true,
        textStyle = regFieldTextStyle,
        colors = regFieldColors,
        modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = dob,
        onValueChange = { dob = it },
        label = { Text("Birthday Date / பிறந்த தேதி (YYYY-MM-DD) *") },
        placeholder = { Text("e.g. 1990-05-18") },
        supportingText = {
          Text("🎂 You will receive a personalized birthday push notification on your birthday!", fontSize = 11.sp, color = Color(0xFFD97706))
        },
        leadingIcon = { Icon(Icons.Default.CalendarMonth, null, tint = SchoolMaroonPrimary) },
        singleLine = true,
        textStyle = regFieldTextStyle,
        colors = regFieldColors,
        modifier = Modifier.fillMaxWidth().testTag("reg_dob_input")
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Mobile Number (for SMS & Alerts) *") },
        placeholder = { Text("e.g. 9842154321") },
        leadingIcon = { Icon(Icons.Default.Phone, null, tint = SchoolMaroonPrimary) },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone),
        singleLine = true,
        textStyle = regFieldTextStyle,
        colors = regFieldColors,
        modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email Address (Optional)") },
        placeholder = { Text("e.g. user@jayanthimatric.edu.in (Optional)") },
        supportingText = { Text("Optional - Mobile number is used for SMS & school alerts", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        leadingIcon = { Icon(Icons.Default.Email, null, tint = SchoolMaroonPrimary) },
        singleLine = true,
        textStyle = regFieldTextStyle,
        colors = regFieldColors,
        modifier = Modifier.fillMaxWidth().testTag("reg_email_input")
      )

      val isOfficeOrHeadRole = selectedRole == UserRole.PRINCIPAL ||
          selectedRole == UserRole.CORRESPONDENT ||
          selectedRole == UserRole.MANAGEMENT ||
          (isCustomRoleMode && (
            customRoleInput.contains("Principal", ignoreCase = true) ||
            customRoleInput.contains("Correspondent", ignoreCase = true) ||
            customRoleInput.contains("Office", ignoreCase = true) ||
            customRoleInput.contains("Staff", ignoreCase = true) ||
            customRoleInput.contains("Management", ignoreCase = true) ||
            customRoleInput.contains("Admin", ignoreCase = true)
          ))

      // Class Field Visibility Rule: If office staff, principal, or correspondent, DO NOT ASK CLASS!
      if (isOfficeOrHeadRole) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF1F5F9),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Security, contentDescription = null, tint = SchoolMaroonPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Institutional Leadership & Office Staff",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(
                text = "No class assignment required for this role.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF475569)
              )
            }
          }
        }
      } else if (selectedRole != UserRole.TEACHER && selectedRole != UserRole.DRIVER && selectedRole != UserRole.PARENT) {
        // Only ask class for roles that are not office staff, principal, correspondent, teacher, driver, or parent
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = assignedClass,
          onValueChange = { assignedClass = it },
          label = { Text("Class / Grade Assigned *") },
          placeholder = { Text("e.g. 10-A") },
          singleLine = true,
          textStyle = regFieldTextStyle,
          colors = regFieldColors,
          modifier = Modifier.fillMaxWidth().testTag("reg_assigned_class_input")
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "Quick Select Grade (All Classes):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          listOf("Pre-KG", "LKG", "UKG", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12").forEach { gr ->
            val isCur = assignedClass.startsWith(gr)
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (isCur) SchoolMaroonPrimary else Color(0xFFF1F5F9),
              border = BorderStroke(1.dp, if (isCur) GoldAccent else Color(0xFFCBD5E1)),
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  assignedClass = if (gr.contains("KG")) "$gr-A" else "$gr-A"
                }
                .testTag("reg_quick_grade_${gr.lowercase()}")
            ) {
              Text(
                text = gr,
                fontSize = 11.sp,
                fontWeight = if (isCur) FontWeight.Bold else FontWeight.Medium,
                color = if (isCur) Color.White else Color(0xFF1E293B),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }
      }

      // Dual Persona Option: Faculty, Drivers, and Office Staff who also have children in school
      if (selectedRole != UserRole.PARENT) {
        Spacer(modifier = Modifier.height(12.dp))
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = if (isAlsoParent) GoldContainer.copy(alpha = 0.5f) else Color(0xFFF8FAFC)),
          border = BorderStroke(1.dp, if (isAlsoParent) GoldAccent else Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "I also have children studying at JMHSS (Parent)",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isAlsoParent) SchoolMaroonDark else MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Enrolls your children and links student records to your staff account for homework, attendance & van alerts.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Switch(
              checked = isAlsoParent,
              onCheckedChange = { isAlsoParent = it },
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SchoolMaroonPrimary
              ),
              modifier = Modifier.testTag("dual_role_parent_switch")
            )
          }
        }
      }

      // --- DRIVER SPECIFIC FIELDS ---
      if (selectedRole == UserRole.DRIVER) {
        Spacer(modifier = Modifier.height(14.dp))
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SchoolMaroonPrimary.copy(alpha = 0.05f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Text(
              text = "School Van Assignment",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Enter your vehicle name or registration number. This van will be mapped directly to your Driver Console:",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
              value = driverVanDetails,
              onValueChange = { driverVanDetails = it },
              label = { Text("School Van Name / Vehicle Number") },
              placeholder = { Text("e.g. Van 04 - TN 30 BD 4589") },
              leadingIcon = { Icon(Icons.Default.DirectionsBus, null, tint = SchoolMaroonPrimary) },
              singleLine = true,
              textStyle = regFieldTextStyle,
              colors = regFieldColors,
              modifier = Modifier.fillMaxWidth().testTag("reg_driver_van_input")
            )
          }
        }
      }

      // --- TEACHER SPECIFIC FIELDS (Class Teacher + Multiple Subject Classes) ---
      if (selectedRole == UserRole.TEACHER) {
        Spacer(modifier = Modifier.height(14.dp))
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = SchoolMaroonPrimary.copy(alpha = 0.04f)),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth().testTag("reg_teacher_class_section")
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            // 1. Class Teacher Role
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Class Teacher Designation",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = SchoolMaroonPrimary
                )
                Text(
                  text = "Are you assigned as the primary Class Teacher for a class?",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Switch(
                checked = isClassTeacher,
                onCheckedChange = { isClassTeacher = it },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = SchoolMaroonPrimary
                ),
                modifier = Modifier.testTag("reg_is_class_teacher_switch")
              )
            }

            if (isClassTeacher) {
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "Select Class Teacher Class:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))
              val standardClasses = listOf("Pre-KG-A", "LKG-A", "LKG-B", "UKG-A", "UKG-B", "1-A", "1-B", "6-A", "6-B", "7-A", "7-B", "8-A", "8-B", "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B")
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                standardClasses.forEach { cls ->
                  val isSelected = classTeacherFor == cls
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.surface,
                    border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .clickable { classTeacherFor = cls }
                      .testTag("reg_ct_class_$cls")
                  ) {
                    Text(
                      text = cls,
                      fontSize = 11.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(14.dp))

            // 2. Subject Specialization
            Text(
              text = "Subject Specialization & Teaching Classes",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "What subject do you teach and which classes do you handle as a Subject Teacher?",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
              value = subjectSpecialization,
              onValueChange = { subjectSpecialization = it },
              label = { Text("Primary Subject Taught") },
              placeholder = { Text("e.g. Mathematics, Physics, English, Tamil") },
              leadingIcon = { Icon(Icons.Default.School, null, tint = SchoolMaroonPrimary) },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("reg_subject_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = "Subject Classes Handled (Tap to toggle multiple classes):",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))

            val allTeachingOptions = listOf("Pre-KG-A", "LKG-A", "LKG-B", "UKG-A", "UKG-B", "1-A", "1-B", "6-A", "6-B", "7-A", "7-B", "8-A", "8-B", "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B")
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              allTeachingOptions.forEach { cls ->
                val isSelected = selectedSubjectClasses.contains(cls)
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (isSelected) GoldContainer else MaterialTheme.colorScheme.surface,
                  border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) GoldAccent else Color(0xFFCBD5E1)),
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                      selectedSubjectClasses = if (isSelected) {
                        selectedSubjectClasses.filter { it != cls }
                      } else {
                        selectedSubjectClasses + cls
                      }
                    }
                    .testTag("reg_subject_class_$cls")
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    if (isSelected) {
                      Icon(Icons.Default.CheckCircle, null, tint = SchoolMaroonDark, modifier = Modifier.size(12.dp))
                      Spacer(modifier = Modifier.width(3.dp))
                    }
                    Text(
                      text = cls,
                      fontSize = 11.sp,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color = if (isSelected) SchoolMaroonDark else MaterialTheme.colorScheme.onSurface
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xFFF1F5F9),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = "Assigned Teaching Load: ${selectedSubjectClasses.size} Classes (${if (selectedSubjectClasses.isEmpty()) "None selected" else selectedSubjectClasses.joinToString(", ")})",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF475569),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }

            // Customize subject per class: "the teachers can teach different subject to different classes so add a option for teachers"
            if (selectedSubjectClasses.isNotEmpty()) {
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "Subject Taught in Each Class (Different Subject per Class):",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Spacer(modifier = Modifier.height(6.dp))

              selectedSubjectClasses.forEach { cls ->
                val currentSubj = classSubjectsMap[cls] ?: subjectSpecialization.ifBlank { "Mathematics" }
                Card(
                  shape = RoundedCornerShape(8.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                  modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = SchoolMaroonPrimary
                    ) {
                      Text(
                        text = "Class $cls",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                      value = currentSubj,
                      onValueChange = { newSubj ->
                        classSubjectsMap = classSubjectsMap + (cls to newSubj)
                      },
                      placeholder = { Text("Subject e.g. Mathematics, Science") },
                      singleLine = true,
                      modifier = Modifier.weight(1f).testTag("teacher_class_${cls}_subj")
                    )
                  }
                }
              }
            }
          }
        }
      }

      // --- MULTI-CHILD REGISTRATION WITH DOB & VAN CHOICE (FOR PARENTS & DUAL-ROLE FACULTY) ---
      if (selectedRole == UserRole.PARENT || isAlsoParent) {
        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = Color(0xFFE2E8F0))
        Spacer(modifier = Modifier.height(12.dp))

        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = SchoolMaroonPrimary.copy(alpha = 0.04f)),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Enrolling Children (${registeredChildren.size} of 5)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = GoldContainer
              ) {
                Text(
                  text = "Up to 5 Children",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = SchoolMaroonDark,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Choose number of children to link under this parent account:",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            // 5 segmented buttons: 1, 2, 3, 4, 5
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              (1..5).forEach { count ->
                val isSelected = registeredChildren.size == count
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.surface,
                  border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                      if (count > registeredChildren.size) {
                        val needed = count - registeredChildren.size
                        val extra = (0 until needed).map { idx ->
                          createBlankChild(registeredChildren.size + idx)
                        }
                        registeredChildren = registeredChildren + extra
                      } else if (count < registeredChildren.size) {
                        registeredChildren = registeredChildren.take(count)
                      }
                      if (activeChildTabIndex >= count) {
                        activeChildTabIndex = (count - 1).coerceAtLeast(0)
                      }
                    }
                    .testTag("child_count_${count}_btn")
                ) {
                  Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Text(
                      text = "$count",
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                      text = if (count == 1) "Child" else "Kids",
                      fontSize = 10.sp,
                      color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- INTERACTIVE CHILD REGISTRATION TABS (Updates live as letters are typed!) ---
        val safeActiveIndex = activeChildTabIndex.coerceIn(0, (registeredChildren.size - 1).coerceAtLeast(0))
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color(0xFFF1F5F9),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
          modifier = Modifier.fillMaxWidth().testTag("child_registration_tabs_container")
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Child Registration Tabs:",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(
                text = "Live Name Sync",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0284C7)
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              registeredChildren.forEachIndexed { idx, child ->
                val isTabActive = safeActiveIndex == idx
                val displayName = child.name.trim().ifEmpty { "Child ${idx + 1}" }
                val genderEmoji = if (child.gender == "Male") "👦" else "👧"

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (isTabActive) SchoolMaroonPrimary else Color.White,
                  border = androidx.compose.foundation.BorderStroke(
                    if (isTabActive) 1.5.dp else 1.dp,
                    if (isTabActive) GoldAccent else Color(0xFFCBD5E1)
                  ),
                  shadowElevation = if (isTabActive) 3.dp else 1.dp,
                  modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { activeChildTabIndex = idx }
                    .testTag("child_tab_$idx")
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "$genderEmoji $displayName",
                      style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isTabActive) FontWeight.ExtraBold else FontWeight.SemiBold
                      ),
                      color = if (isTabActive) Color.White else Color(0xFF1E293B)
                    )
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Common high-contrast styling so letters are 100% visible when typed
        val childFieldColors = OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color(0xFF0F172A),
          unfocusedTextColor = Color(0xFF0F172A),
          focusedContainerColor = Color.White,
          unfocusedContainerColor = Color.White,
          cursorColor = SchoolMaroonPrimary,
          focusedBorderColor = SchoolMaroonPrimary,
          unfocusedBorderColor = Color(0xFF94A3B8),
          focusedLabelColor = SchoolMaroonPrimary,
          unfocusedLabelColor = Color(0xFF475569)
        )
        val childFieldTextStyle = androidx.compose.ui.text.TextStyle(
          color = Color(0xFF0F172A),
          fontSize = 15.sp,
          fontWeight = FontWeight.SemiBold
        )

        // Dynamic Child Cards (Up to 5)
        registeredChildren.forEachIndexed { index, child ->
          val childNum = index + 1
          val isHighlighted = safeActiveIndex == index
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = if (isHighlighted) Color.White else Color(0xFFF8FAFC)),
            border = androidx.compose.foundation.BorderStroke(
              if (isHighlighted) 2.dp else 1.dp,
              if (isHighlighted) SchoolMaroonPrimary else Color(0xFFE2E8F0)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isHighlighted) 3.dp else 1.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 14.dp)
              .testTag("child_${childNum}_form")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SchoolMaroonPrimary
                  ) {
                    Text(
                      text = "TAB #$childNum",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.ExtraBold,
                      color = Color.White,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = child.name.trim().ifEmpty { "Child $childNum Details" },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (child.gender == "Male") Color(0xFFE0F2FE) else Color(0xFFFCE7F3)
                  ) {
                    Text(
                      text = if (child.gender == "Male") "👦 Boy" else "👧 Girl",
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (child.gender == "Male") Color(0xFF0284C7) else Color(0xFFDB2777),
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }

                if (registeredChildren.size > 1) {
                  TextButton(
                    onClick = {
                      registeredChildren = registeredChildren.filterIndexed { i, _ -> i != index }
                      if (activeChildTabIndex >= registeredChildren.size) {
                        activeChildTabIndex = (registeredChildren.size - 1).coerceAtLeast(0)
                      }
                    },
                    modifier = Modifier.testTag("remove_child_$childNum")
                  ) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove Child", tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remove", color = Color(0xFFDC2626), fontSize = 12.sp)
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = child.name,
                onValueChange = { newName ->
                  registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(name = newName) else c }
                },
                label = { Text("Child $childNum Full Name *") },
                placeholder = { Text("Enter student name (e.g. Kavin M.)") },
                supportingText = { Text("Used for marks, student roster & birthday alerts", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                singleLine = true,
                textStyle = childFieldTextStyle,
                colors = childFieldColors,
                modifier = Modifier.fillMaxWidth().testTag("child${childNum}_name_input")
              )
              Spacer(modifier = Modifier.height(8.dp))

              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = child.admissionNo,
                  onValueChange = { newAdm ->
                    val digitsOnly = newAdm.filter { it.isDigit() }
                    registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(admissionNo = digitsOnly) else c }
                  },
                  label = { Text("Admission No (Numbers only) *") },
                  placeholder = { Text("e.g. 8421") },
                  supportingText = { Text("Digits only", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                  keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                  singleLine = true,
                  textStyle = childFieldTextStyle,
                  colors = childFieldColors,
                  modifier = Modifier.weight(1f).testTag("child${childNum}_admission_input")
                )

                OutlinedTextField(
                  value = "${child.grade}-${child.section}",
                  onValueChange = { newClassSec ->
                    val parts = newClassSec.split("-")
                    val newG = if (parts.isNotEmpty()) parts[0] else child.grade
                    val newS = if (parts.size > 1) parts[1] else child.section
                    registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(grade = newG, section = newS) else c }
                  },
                  label = { Text("Class-Sec") },
                  singleLine = true,
                  textStyle = childFieldTextStyle,
                  colors = childFieldColors,
                  modifier = Modifier.weight(0.7f).testTag("child${childNum}_class_input")
                )
              }
              Spacer(modifier = Modifier.height(6.dp))

              // Quick Grade Selector Chips (Includes Pre-KG, LKG, UKG)
              Text(text = "Quick Select Grade (All Classes):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonPrimary)
              Spacer(modifier = Modifier.height(4.dp))
              Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                listOf("Pre-KG", "LKG", "UKG", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12").forEach { gr ->
                  val isCurGrade = child.grade.equals(gr, ignoreCase = true)
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCurGrade) SchoolMaroonPrimary else Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, if (isCurGrade) GoldAccent else Color(0xFFCBD5E1)),
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .clickable {
                        registeredChildren = registeredChildren.mapIndexed { i, c ->
                          if (i == index) c.copy(grade = gr, section = c.section.ifBlank { "A" }) else c
                        }
                      }
                      .testTag("child${childNum}_grade_${gr.lowercase()}")
                  ) {
                    Text(
                      text = gr,
                      fontSize = 11.sp,
                      fontWeight = if (isCurGrade) FontWeight.Bold else FontWeight.Medium,
                      color = if (isCurGrade) Color.White else Color(0xFF1E293B),
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(8.dp))

              // Gender Selector
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(text = "Gender", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (child.gender == "Male") Color(0xFF0284C7) else Color(0xFFE2E8F0),
                    modifier = Modifier
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(gender = "Male") else c }
                      }
                      .testTag("child${childNum}_gender_boy")
                  ) {
                    Text(
                      text = "👦 Boy",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (child.gender == "Male") Color.White else Color(0xFF475569),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                  }
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (child.gender == "Female") Color(0xFFDB2777) else Color(0xFFE2E8F0),
                    modifier = Modifier
                      .clip(RoundedCornerShape(12.dp))
                      .clickable {
                        registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(gender = "Female") else c }
                      }
                      .testTag("child${childNum}_gender_girl")
                  ) {
                    Text(
                      text = "👧 Girl",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (child.gender == "Female") Color.White else Color(0xFF475569),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(8.dp))

              // Child Date of Birth
              OutlinedTextField(
                value = child.dob,
                onValueChange = { newDob ->
                  registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(dob = newDob) else c }
                },
                label = { Text("Date of Birth (YYYY-MM-DD)") },
                placeholder = { Text("e.g. 2012-05-18") },
                leadingIcon = { Icon(Icons.Default.CalendarMonth, null, tint = SchoolMaroonPrimary) },
                supportingText = { Text("Personalized birthday push alert delivered to your phone") },
                singleLine = true,
                textStyle = childFieldTextStyle,
                colors = childFieldColors,
                modifier = Modifier.fillMaxWidth().testTag("child${childNum}_dob_input")
              )
              Spacer(modifier = Modifier.height(8.dp))

              Text(
                text = "Mode of Daily School Commute *",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (child.usesSchoolVan) SchoolMaroonPrimary else Color(0xFFF1F5F9),
                  border = BorderStroke(1.dp, if (child.usesSchoolVan) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                      registeredChildren = registeredChildren.mapIndexed { i, c ->
                        if (i == index) c.copy(usesSchoolVan = true, vanName = if (c.vanName.isBlank()) "Van 01" else c.vanName, vanStop = "") else c
                      }
                    }
                    .testTag("child${childNum}_transport_van")
                ) {
                  Row(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = Icons.Default.DirectionsBus,
                      contentDescription = null,
                      tint = if (child.usesSchoolVan) Color.White else SchoolMaroonPrimary,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "🚌 School Van",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = if (child.usesSchoolVan) Color.White else Color(0xFF1E293B)
                    )
                  }
                }

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = if (!child.usesSchoolVan) SchoolMaroonPrimary else Color(0xFFF1F5F9),
                  border = BorderStroke(1.dp, if (!child.usesSchoolVan) SchoolMaroonPrimary else Color(0xFFCBD5E1)),
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable {
                      registeredChildren = registeredChildren.mapIndexed { i, c ->
                        if (i == index) c.copy(usesSchoolVan = false) else c
                      }
                    }
                    .testTag("child${childNum}_transport_private")
                ) {
                  Row(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "🚗 Private Transport",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = if (!child.usesSchoolVan) Color.White else Color(0xFF1E293B)
                    )
                  }
                }
              }

              if (child.usesSchoolVan) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                  value = child.vanName,
                  onValueChange = { newVan ->
                    registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(vanName = newVan) else c }
                  },
                  label = { Text("School Van Name or Number (Letters or Numbers) *") },
                  placeholder = { Text("e.g. Van 3, Route 4A, Van 01, or 12B") },
                  supportingText = { Text("Enter van name or number (supports numbers and letters). Route alerts are dispatched for this van.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                  leadingIcon = { Icon(Icons.Default.DirectionsBus, null, tint = SchoolMaroonPrimary) },
                  singleLine = true,
                  textStyle = childFieldTextStyle,
                  colors = childFieldColors,
                  modifier = Modifier.fillMaxWidth().testTag("child${childNum}_van_name_input")
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Quick Select Van (Active Routes & Drivers Fleet):", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SchoolMaroonPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                val availableVanOptions = if (activeBusNames.isNotEmpty()) activeBusNames else listOf("Van 01 - Palladam Route", "Van 02 - Arulpuram Route", "Van 03 - Veerapandi Route", "Van 04 - Tiruppur Town Route", "Van 05 - Kangeyam Road")
                Row(
                  modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  availableVanOptions.forEach { vOption ->
                    val isCur = child.vanName == vOption
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = if (isCur) GoldContainer else Color(0xFFF1F5F9),
                      border = BorderStroke(1.dp, if (isCur) GoldAccent else Color(0xFFCBD5E1)),
                      modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                          registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(vanName = vOption) else c }
                        }
                    ) {
                      Text(
                        text = vOption,
                        fontSize = 11.sp,
                        fontWeight = if (isCur) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCur) SchoolMaroonDark else Color(0xFF334155),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                      )
                    }
                  }
                }
              } else {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = Color(0xFFF1F5F9),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Text(
                    text = "✓ Self drop and pickup. Child will not be assigned to school van routes.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                  )
                }
              }

              // "Add a option to parent for new registration to see the contact of their children's teachers"
              Spacer(modifier = Modifier.height(12.dp))
              OutlinedButton(
                onClick = { viewingTeachersForChild = child },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SchoolMaroonPrimary),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("child${childNum}_view_teachers_btn")
              ) {
                Icon(Icons.Default.School, contentDescription = null, tint = SchoolMaroonPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "👨‍🏫 View Class ${child.grade}-${child.section} Teachers Contact",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = SchoolMaroonPrimary
                )
              }
            }
          }
        }

        // Add Child Button (if < 5 children)
        if (registeredChildren.size < 5) {
          OutlinedButton(
            onClick = {
              val nextIdx = registeredChildren.size
              registeredChildren = registeredChildren + createBlankChild(nextIdx)
              activeChildTabIndex = nextIdx
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("add_child_btn")
          ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = SchoolMaroonPrimary)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "+ Add Another Child (${registeredChildren.size}/5)",
              fontWeight = FontWeight.Bold,
              color = SchoolMaroonPrimary
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      val isCustomRoleDuplicate = isCustomRoleMode && (
        (customRoleInput.contains("Principal", ignoreCase = true) && hasPrincipalAccount) ||
        (customRoleInput.contains("Correspondent", ignoreCase = true) && hasCorrespondentAccount)
      )
      val isSelectedRoleDuplicate = !isCustomRoleMode && (
        (selectedRole == UserRole.PRINCIPAL && hasPrincipalAccount) ||
        (selectedRole == UserRole.CORRESPONDENT && hasCorrespondentAccount)
      )

      Button(
        onClick = {
          if (isCustomRoleDuplicate || isSelectedRoleDuplicate) return@Button
          val hasChildrenToRegister = selectedRole == UserRole.PARENT || isAlsoParent
          val childrenList = if (hasChildrenToRegister) {
            registeredChildren.mapIndexed { idx, c ->
              val childName = c.name.trim().ifEmpty { "Child ${idx + 1}" }
              val digitsAdm = c.admissionNo.filter { it.isDigit() }
              val childAdm = digitsAdm.ifEmpty { "${8000 + (100..999).random()}" }
              val childDob = c.dob.trim().ifEmpty { "2015-05-15" }
              val childVan = if (c.usesSchoolVan) (if (c.vanName.isNotBlank()) c.vanName else "Van 01") else ""
              val childStop = ""
              c.copy(name = childName, admissionNo = childAdm, dob = childDob, vanName = childVan, vanStop = childStop)
            }
          } else emptyList()

          val finalRole = if (isCustomRoleMode) {
            if (customRoleInput.contains("Teacher", ignoreCase = true)) UserRole.TEACHER
            else if (customRoleInput.contains("Driver", ignoreCase = true)) UserRole.DRIVER
            else UserRole.MANAGEMENT
          } else selectedRole

          onRegister(
            name,
            phone,
            email,
            if (hasChildrenToRegister) (childrenList.firstOrNull()?.admissionNo ?: "") else "",
            finalRole,
            if (isOfficeOrHeadRole) "" else if (selectedRole == UserRole.TEACHER && isClassTeacher) classTeacherFor else assignedClass,
            selectedLanguage,
            childrenList,
            driverVanDetails,
            if (isClassTeacher) classTeacherFor else "",
            subjectSpecialization,
            selectedSubjectClasses,
            if (isCustomRoleMode) customRoleInput.trim() else "",
            dob,
            usesSchoolVan,
            vanName,
            isAlsoParent,
            classSubjectsMap
          )
        },
        enabled = name.isNotBlank() && phone.isNotBlank() && (!isCustomRoleMode || customRoleInput.isNotBlank()) && !isCustomRoleDuplicate && !isSelectedRoleDuplicate,
        colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("reg_submit_btn")
      ) {
        val buttonLabel = when {
          isCustomRoleMode -> "Register ${customRoleInput.ifBlank { "Custom Staff" }}"
          selectedRole == UserRole.PRINCIPAL -> "Activate Principal Master Account"
          selectedRole == UserRole.CORRESPONDENT -> "Activate Correspondent Trustee Account"
          selectedRole == UserRole.TEACHER -> "Submit Teacher Registration"
          selectedRole == UserRole.DRIVER -> "Submit Driver Registration"
          selectedRole == UserRole.PARENT -> "Complete Parent Registration"
          else -> "Submit Registration"
        }
        Text(buttonLabel, fontSize = 15.sp, fontWeight = FontWeight.Bold)
      }

    }
  }

  viewingTeachersForChild?.let { child ->
    ChildTeachersContactDialog(
      child = child,
      staffContacts = staffContacts,
      onDismiss = { viewingTeachersForChild = null }
    )
  }
}

@Composable
fun ChildTeachersContactDialog(
  child: ChildRegistrationData,
  staffContacts: List<com.example.data.model.StaffContact>,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val childClassFormatted = "${child.grade}-${child.section}"

  // Filter teachers for this child's class or display institutional faculty directory
  val matchingFaculty = staffContacts.filter {
    it.assignedClass.equals(childClassFormatted, ignoreCase = true) ||
    it.assignedClass.startsWith(child.grade, ignoreCase = true) ||
    it.subjects.contains(child.grade, ignoreCase = true)
  }.ifEmpty { staffContacts.take(5) }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("child_teachers_contact_dialog")
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(SchoolMaroonPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.School, contentDescription = null, tint = SchoolMaroonPrimary, modifier = Modifier.size(22.dp))
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Teachers Directory",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text(
              text = "${child.name.ifBlank { "Child" }} • Class $childClassFormatted",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = "Faculty & Subject Teachers for Class $childClassFormatted:",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        matchingFaculty.forEach { staff ->
          Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = staff.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SchoolMaroonPrimary)
                  Text(text = staff.designation, style = MaterialTheme.typography.labelSmall, color = Color(0xFF475569))
                  Text(text = "Subject: ${staff.subjects}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = GoldAccent)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  if (staff.phone.isNotBlank()) {
                    OutlinedButton(
                      onClick = {
                        try {
                          val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${staff.phone}"))
                          context.startActivity(dial)
                        } catch (_: Exception) {}
                      },
                      shape = RoundedCornerShape(8.dp),
                      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                      modifier = Modifier.height(34.dp)
                    ) {
                      Icon(Icons.Default.Phone, null, modifier = Modifier.size(14.dp), tint = SchoolMaroonPrimary)
                      Spacer(modifier = Modifier.width(3.dp))
                      Text("Call", fontSize = 11.sp, color = SchoolMaroonPrimary)
                    }
                  }

                  if (staff.email.isNotBlank()) {
                    OutlinedButton(
                      onClick = {
                        try {
                          val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${staff.email}"))
                          context.startActivity(mail)
                        } catch (_: Exception) {}
                      },
                      shape = RoundedCornerShape(8.dp),
                      contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                      modifier = Modifier.height(34.dp)
                    ) {
                      Icon(Icons.Default.Email, null, modifier = Modifier.size(14.dp), tint = SchoolMaroonPrimary)
                      Spacer(modifier = Modifier.width(3.dp))
                      Text("Mail", fontSize = 11.sp, color = SchoolMaroonPrimary)
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(4.dp))
              Text(text = "Available: ${staff.availableTime} • Phone: ${staff.phone}", fontSize = 10.sp, color = Color(0xFF64748B))
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
            shape = RoundedCornerShape(8.dp)
          ) {
            Text("Close")
          }
        }
      }
    }
  }
}

@Composable
fun PendingApprovalScreen(
  user: UserProfile,
  onSwitchToDemo: (UserRole) -> Unit = {},
  onRefreshStatus: () -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("pending_approval_card")
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(StatusPendingBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.HourglassTop,
            contentDescription = "Pending Review",
            tint = StatusPendingAmber,
            modifier = Modifier.size(36.dp)
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "Approval Pending",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = "Hello ${user.name},\nYour registration request for ${user.userRole.displayName} role has been forwarded to Principal Dr. A. Senthil Kumar for verification.",
          textAlign = TextAlign.Center,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFFF8FAFC),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "Phone: ${user.phone}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Email: ${user.email}", style = MaterialTheme.typography.bodySmall)
            if (user.admissionNo.isNotBlank()) {
              Text(text = "Admission No: ${user.admissionNo}", style = MaterialTheme.typography.bodySmall)
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
          onClick = onRefreshStatus,
          colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("check_status_btn")
        ) {
          Text("Check Approval Status")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "Jayanthi Matric Hr. Sec. School Office: +91 94440 55667\nTirupur - 5, Tamil Nadu",
          style = MaterialTheme.typography.labelSmall,
          textAlign = TextAlign.Center,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
fun RoleSwitcherDialog(
  currentRole: UserRole,
  onSelectRole: (UserRole) -> Unit,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("role_switcher_dialog")
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Switch Active Portal",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
          TextButton(onClick = onDismiss) {
            Text("Close")
          }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Select any institutional persona to explore their dedicated features:",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        UserRole.values().forEach { role ->
          val isSelected = role == currentRole
          val icon = when (role) {
            UserRole.PARENT -> Icons.Default.Person
            UserRole.TEACHER -> Icons.Default.School
            UserRole.DRIVER -> Icons.Default.DirectionsBus
            UserRole.PRINCIPAL -> Icons.Default.Security
            UserRole.MANAGEMENT -> Icons.Default.Badge
            UserRole.CORRESPONDENT -> Icons.Default.AccountBalance
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) SchoolMaroonPrimary.copy(alpha = 0.1f) else Color.Transparent,
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                onSelectRole(role)
                onDismiss()
              }
              .padding(vertical = 4.dp)
              .testTag("role_item_${role.name.lowercase()}")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(if (isSelected) SchoolMaroonPrimary else Color(0xFFF1F5F9)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = if (isSelected) Color.White else SchoolMaroonPrimary,
                  modifier = Modifier.size(20.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = role.displayName,
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                  ),
                  color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = when (role) {
                    UserRole.PARENT -> "2 Children, Van tracking, Attendance, Marks, Leaves"
                    UserRole.TEACHER -> "Attendance, Mark Entry, Leave Review, Homework"
                    UserRole.DRIVER -> "Start/End Trip, Live GPS, Route Stops, Handoff"
                    UserRole.PRINCIPAL -> "Executive Stats, Leave Sanction, Role Approvals"
                    UserRole.MANAGEMENT -> "School Circulars, Events, Institutional Notices"
                    UserRole.CORRESPONDENT -> "Trustee Oversight, Institutional Governance & Capital Projects"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Selected",
                  tint = SchoolMaroonPrimary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
