package com.example.ui.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.ChildRegistrationData
import com.example.data.model.SchoolLanguageStrings
import com.example.data.model.StaffContact
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.BadgeTone
import com.example.ui.components.DialogHeader
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumChip
import com.example.ui.components.PremiumFixedTabBar
import com.example.ui.components.PremiumPrimaryButton
import com.example.ui.components.PremiumSecondaryButton
import com.example.ui.components.PremiumSubCard
import com.example.ui.components.PremiumTabItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.premiumOutlinedTextFieldColors
import com.example.ui.theme.appColors

@Composable
fun AuthScreen(
  currentLanguage: AppLanguage = AppLanguage.ENGLISH,
  existingUsers: List<UserProfile> = emptyList(),
  activeBusNames: List<String> = emptyList(),
  staffContacts: List<StaffContact> = emptyList(),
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
  modifier: Modifier = Modifier
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val scrollState = rememberScrollState()
  val colors = MaterialTheme.appColors

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .imePadding()
        .padding(horizontal = 20.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Spacer(modifier = Modifier.height(6.dp))

      // Official School Crest
      Surface(
        modifier = Modifier
          .size(82.dp)
          .clip(CircleShape),
        color = Color.White,
        border = BorderStroke(1.dp, colors.border),
        shadowElevation = 1.dp
      ) {
        Image(
          painter = painterResource(id = R.drawable.school_logo),
          contentDescription = "Jayanthi Matric Hr. Sec. School Logo",
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "JAYANTHI MATRIC",
        style = MaterialTheme.typography.headlineSmall.copy(
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp
        ),
        color = colors.textPrimary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(2.dp))

      Text(
        text = SchoolLanguageStrings.appTitle(currentLanguage),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = colors.textPrimary,
        textAlign = TextAlign.Center
      )
      Text(
        text = SchoolLanguageStrings.tagline(currentLanguage),
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(20.dp))

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth()
      ) {
        PremiumFixedTabBar(
          tabs = listOf(
            PremiumTabItem(
              title = SchoolLanguageStrings.signIn(currentLanguage),
              icon = Icons.AutoMirrored.Outlined.Login,
              testTag = "tab_login"
            ),
            PremiumTabItem(
              title = SchoolLanguageStrings.newRegistration(currentLanguage),
              icon = Icons.Outlined.PersonAdd,
              testTag = "tab_register"
            )
          ),
          selectedIndex = selectedTab,
          onSelectTab = { selectedTab = it }
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      if (selectedTab == 0) {
        LoginContent(
          activeBusNames = activeBusNames,
          onLogin = onLogin,
          onGoogleSignIn = onGoogleSignIn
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

      Spacer(modifier = Modifier.height(20.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginContent(
  activeBusNames: List<String> = emptyList(),
  onLogin: (identifier: String, role: UserRole, enteredBusName: String) -> Unit,
  onGoogleSignIn: () -> Unit
) {
  val colors = MaterialTheme.appColors
  var identifier by remember { mutableStateOf("") }
  var selectedRole by remember { mutableStateOf(UserRole.PARENT) }
  var enteredDriverBusName by remember { mutableStateOf("") }
  var roleDropdownExpanded by remember { mutableStateOf(false) }

  val roleIcon = when (selectedRole) {
    UserRole.PARENT -> Icons.Outlined.Person
    UserRole.TEACHER -> Icons.Outlined.School
    UserRole.DRIVER -> Icons.Outlined.DirectionsBus
    UserRole.PRINCIPAL -> Icons.Outlined.Security
    UserRole.MANAGEMENT -> Icons.Outlined.Badge
    UserRole.CORRESPONDENT -> Icons.Outlined.AccountBalance
  }

  Column(modifier = Modifier.fillMaxWidth()) {
    PremiumCard {
      SectionHeader(
        title = "Sign In to Portal",
        subtitle = "Enter your registered school credentials",
        icon = roleIcon
      )

      Spacer(modifier = Modifier.height(16.dp))

      ExposedDropdownMenuBox(
        expanded = roleDropdownExpanded,
        onExpandedChange = { roleDropdownExpanded = !roleDropdownExpanded }
      ) {
        OutlinedTextField(
          value = selectedRole.displayName,
          onValueChange = {},
          readOnly = true,
          label = { Text("Portal Role") },
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          leadingIcon = {
            Icon(
              imageVector = roleIcon,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary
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
                  Text(role.displayName, style = MaterialTheme.typography.titleSmall)
                  Text(
                    role.roleDescription,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                  )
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
              UserRole.PARENT -> "Name / Mobile / Admission No"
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
              UserRole.PARENT -> "Registered full name, mobile, or admission no"
              UserRole.TEACHER -> "Registered teacher name, phone, or email"
              UserRole.DRIVER -> "Registered driver name or mobile"
              UserRole.PRINCIPAL -> "Registered Principal name, phone, or email"
              UserRole.MANAGEMENT -> "Registered staff name, phone, or email"
              UserRole.CORRESPONDENT -> "Registered Correspondent name or mobile"
            }
          )
        },
        leadingIcon = {
          Icon(Icons.Outlined.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = premiumOutlinedTextFieldColors(),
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
          placeholder = { Text("e.g. Van 1, 4A") },
          supportingText = {
            Text(
              "This bus name is synced to Parent Quick Select.",
              style = MaterialTheme.typography.labelSmall
            )
          },
          leadingIcon = {
            Icon(Icons.Outlined.DirectionsBus, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
          },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("driver_login_bus_name_input")
        )

        if (activeBusNames.isNotEmpty()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Registered School Buses",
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
            activeBusNames.distinct().forEach { bOpt ->
              PremiumChip(
                label = bOpt,
                selected = enteredDriverBusName.equals(bOpt, ignoreCase = true),
                onClick = { enteredDriverBusName = bOpt }
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      PremiumPrimaryButton(
        text = "Sign In to ${selectedRole.displayName}",
        onClick = { onLogin(identifier, selectedRole, if (selectedRole == UserRole.DRIVER) enteredDriverBusName else "") },
        modifier = Modifier
          .fillMaxWidth()
          .testTag("login_submit_btn")
      )

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
        Text(
          text = "  OR  ",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textSecondary
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
      }

      Spacer(modifier = Modifier.height(14.dp))

      PremiumSecondaryButton(
        text = "Sign in with Google",
        onClick = onGoogleSignIn,
        icon = Icons.Outlined.Email,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("google_signin_btn")
      )
    }

    if (BuildConfig.IS_DEMO_MODE) {
      Spacer(modifier = Modifier.height(14.dp))
      PremiumCard(modifier = Modifier.testTag("demo_quick_role_switcher")) {
        SectionHeader(
          title = "Demo Quick Role Switcher",
          subtitle = "1-tap sign in with preloaded Tiruppur sample accounts",
          icon = Icons.Outlined.Security
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          PremiumSecondaryButton(
            text = "Parent Demo",
            onClick = { onLogin("9842255661", UserRole.PARENT, "") },
            modifier = Modifier
              .weight(1f)
              .testTag("demo_login_parent_btn")
          )
          PremiumSecondaryButton(
            text = "Teacher Demo",
            onClick = { onLogin("9842211229", UserRole.TEACHER, "") },
            modifier = Modifier
              .weight(1f)
              .testTag("demo_login_teacher_btn")
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          PremiumSecondaryButton(
            text = "Driver Demo",
            onClick = { onLogin("9789033445", UserRole.DRIVER, "Van 1") },
            modifier = Modifier
              .weight(1f)
              .testTag("demo_login_driver_btn")
          )
          PremiumSecondaryButton(
            text = "Principal Demo",
            onClick = { onLogin("9842201001", UserRole.PRINCIPAL, "") },
            modifier = Modifier
              .weight(1f)
              .testTag("demo_login_principal_btn")
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          PremiumSecondaryButton(
            text = "Office Staff",
            onClick = { onLogin("9842201003", UserRole.MANAGEMENT, "") },
            modifier = Modifier
              .weight(1f)
              .testTag("demo_login_management_btn")
          )
          PremiumSecondaryButton(
            text = "Correspondent",
            onClick = { onLogin("9842201002", UserRole.CORRESPONDENT, "") },
            modifier = Modifier
              .weight(1f)
              .testTag("demo_login_correspondent_btn")
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    PremiumCard {
      SectionHeader(
        title = "Portal Access Guide",
        icon = Icons.Outlined.Info
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "• Parents: Sign in with your registered mobile number, full name, or student Admission No.\n" +
          "• Faculty & Staff: Sign in with your registered email or mobile number.\n" +
          "• Drivers: Enter your mobile number and assigned Bus Name to start live GPS tracking.\n" +
          "• First-Time Setup: Use 'New Registration' above. Principal and Correspondent allow 1 master account each.",
        style = MaterialTheme.typography.bodySmall,
        color = colors.textSecondary
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    var showDownloadGuideDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    PremiumCard(modifier = Modifier.testTag("chrome_download_card")) {
      SectionHeader(
        title = "App Download & Sharing",
        subtitle = "Distribute official APK to parents, staff, and drivers",
        icon = Icons.Outlined.Download
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        PremiumSecondaryButton(
          text = "Share Link",
          onClick = {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(
                Intent.EXTRA_SUBJECT,
                "Jayanthi Matric Higher Secondary School App Download"
              )
              putExtra(
                Intent.EXTRA_TEXT,
                "Download the official Jayanthi Matric Higher Secondary School (JMHSS) Android App & Web Portal:\n\nPortal: https://ais-dev-rfqoyo2whu73gsqmvuxmy4-785768679469.asia-northeast1.run.app/\n\nReal Working APK: https://ais-dev-rfqoyo2whu73gsqmvuxmy4-785768679469.asia-northeast1.run.app/JMHSS-Real-App.apk\nInteractive Demo APK: https://ais-dev-rfqoyo2whu73gsqmvuxmy4-785768679469.asia-northeast1.run.app/JMHSS-Demo-App.apk"
              )
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share JMHSS Download Link"))
          },
          icon = Icons.Outlined.Share,
          modifier = Modifier
            .weight(1f)
            .testTag("share_apk_btn")
        )

        PremiumPrimaryButton(
          text = "Chrome Guide",
          onClick = { showDownloadGuideDialog = true },
          icon = Icons.Outlined.Language,
          modifier = Modifier
            .weight(1f)
            .testTag("how_to_install_btn")
        )
      }
    }

    if (showDownloadGuideDialog) {
      Dialog(onDismissRequest = { showDownloadGuideDialog = false }) {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
          border = BorderStroke(1.dp, colors.border),
          modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
        ) {
          Column(
            modifier = Modifier
              .padding(20.dp)
              .verticalScroll(rememberScrollState())
          ) {
            DialogHeader(
              title = "Chrome Direct APK Guide",
              subtitle = "Jayanthi Matric Hr. Sec. School",
              icon = Icons.Outlined.Download,
              onClose = { showDownloadGuideDialog = false },
              closeIcon = Icons.Outlined.Close
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = "Install steps on Android devices:",
              style = MaterialTheme.typography.titleSmall,
              color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            val steps = listOf(
              "1. Search 'Jayanthi School App' or 'Jayanthi Matric Higher Secondary School' in Google Chrome or open the official portal link.",
              "2. Tap 'Download Real Working APK' (JMHSS-Real-App.apk) for live school use, or try the Interactive Demo.",
              "3. If prompted with 'File might be harmful', tap 'Download anyway'.",
              "4. Open the downloaded file and allow installation from Chrome if requested.",
              "5. Tap 'Install', then open JMHSS and register or sign in with your school mobile number."
            )

            steps.forEach { step ->
              Text(
                text = step,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                modifier = Modifier.padding(vertical = 4.dp)
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            PremiumPrimaryButton(
              text = "Understood",
              onClick = { showDownloadGuideDialog = false },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("close_download_guide_btn")
            )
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
  staffContacts: List<StaffContact> = emptyList(),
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
  val colors = MaterialTheme.appColors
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

  LaunchedEffect(hasPrincipalAccount, hasCorrespondentAccount) {
    if (hasPrincipalAccount && selectedRole == UserRole.PRINCIPAL) {
      selectedRole = availableRoles.firstOrNull { it != UserRole.PRINCIPAL } ?: UserRole.PARENT
    }
    if (hasCorrespondentAccount && selectedRole == UserRole.CORRESPONDENT) {
      selectedRole = availableRoles.firstOrNull { it != UserRole.CORRESPONDENT } ?: UserRole.PARENT
    }
  }

  var assignedClass by remember { mutableStateOf("") }
  var roleDropdownExpanded by remember { mutableStateOf(false) }
  var isCustomRoleMode by remember { mutableStateOf(false) }
  var customRoleInput by remember { mutableStateOf("") }
  var isAlsoParent by remember { mutableStateOf(false) }
  var usesSchoolVan by remember { mutableStateOf(false) }
  var vanName by remember { mutableStateOf("") }

  var isClassTeacher by remember { mutableStateOf(false) }
  var classTeacherFor by remember { mutableStateOf("") }
  var subjectSpecialization by remember { mutableStateOf("") }
  var selectedSubjectClasses by remember { mutableStateOf(emptyList<String>()) }
  var classSubjectsMap by remember { mutableStateOf(emptyMap<String, String>()) }
  var viewingTeachersForChild by remember { mutableStateOf<ChildRegistrationData?>(null) }
  var driverVanDetails by remember { mutableStateOf("") }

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

  val fieldColors = premiumOutlinedTextFieldColors()

  PremiumCard {
    SectionHeader(
      title = SchoolLanguageStrings.newRegistration(selectedLanguage),
      subtitle = "Create an official JMHSS school portal account",
      icon = Icons.Outlined.PersonAdd
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Language Selection
    PremiumSubCard(modifier = Modifier.testTag("reg_language_selector")) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Language,
          contentDescription = "Language",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Preferred Language / மொழி / भाषा",
          style = MaterialTheme.typography.labelLarge,
          color = colors.textPrimary
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        AppLanguage.entries.forEach { lang ->
          PremiumChip(
            label = "${lang.nativeName} (${lang.label})",
            selected = lang == selectedLanguage,
            onClick = {
              selectedLanguage = lang
              onLanguageChange(lang)
            },
            modifier = Modifier.testTag("auth_lang_${lang.code}")
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Role Selection Mode
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      PremiumChip(
        label = "Standard Role",
        selected = !isCustomRoleMode,
        onClick = { isCustomRoleMode = false },
        modifier = Modifier
          .weight(1f)
          .testTag("role_mode_select")
      )
      PremiumChip(
        label = "Custom Role",
        selected = isCustomRoleMode,
        onClick = { isCustomRoleMode = true },
        modifier = Modifier
          .weight(1f)
          .testTag("role_mode_custom")
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    if (isCustomRoleMode) {
      val isDuplicatePrincipal = customRoleInput.contains("Principal", ignoreCase = true) && hasPrincipalAccount
      val isDuplicateCorrespondent = customRoleInput.contains("Correspondent", ignoreCase = true) && hasCorrespondentAccount

      OutlinedTextField(
        value = customRoleInput,
        onValueChange = { customRoleInput = it },
        label = { Text("Custom Role Designation *") },
        placeholder = { Text("e.g. Librarian, PET Master, Accountant") },
        supportingText = {
          if (isDuplicatePrincipal) {
            Text("Principal already registered. Only 1 Principal allowed.", color = colors.error)
          } else if (isDuplicateCorrespondent) {
            Text("Correspondent already registered. Only 1 Correspondent allowed.", color = colors.error)
          } else {
            Text("Type your institutional designation", color = colors.textSecondary)
          }
        },
        isError = isDuplicatePrincipal || isDuplicateCorrespondent,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = fieldColors,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("custom_role_input")
      )
    } else {
      ExposedDropdownMenuBox(
        expanded = roleDropdownExpanded,
        onExpandedChange = { roleDropdownExpanded = !roleDropdownExpanded }
      ) {
        OutlinedTextField(
          value = selectedRole.displayName,
          onValueChange = {},
          readOnly = true,
          label = { Text("Account Role") },
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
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

    OutlinedTextField(
      value = name,
      onValueChange = { name = it },
      label = {
        Text(
          when (selectedRole) {
            UserRole.PARENT -> "Full Name (Parent / Guardian) *"
            UserRole.TEACHER -> "Teacher Full Name *"
            UserRole.DRIVER -> "Driver Full Name *"
            UserRole.PRINCIPAL -> "Principal Full Name *"
            UserRole.CORRESPONDENT -> "Correspondent Full Name *"
            UserRole.MANAGEMENT -> "Staff Full Name *"
          }
        )
      },
      placeholder = { Text("Enter full name") },
      supportingText = {
        Text(
          if (name.isBlank()) "Required for school records" else "Verified display name",
          style = MaterialTheme.typography.labelSmall,
          color = if (name.isBlank()) colors.textSecondary else colors.success
        )
      },
      isError = name.isBlank() && phone.isNotBlank(),
      leadingIcon = { Icon(Icons.Outlined.Person, null, tint = MaterialTheme.colorScheme.primary) },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = fieldColors,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("reg_name_input")
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
      value = dob,
      onValueChange = { dob = it },
      label = { Text("Date of Birth (YYYY-MM-DD) *") },
      placeholder = { Text("e.g. 1990-05-18") },
      supportingText = {
        Text(
          "Used for birthday greetings and verification",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textSecondary
        )
      },
      leadingIcon = { Icon(Icons.Outlined.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary) },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = fieldColors,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("reg_dob_input")
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
      value = phone,
      onValueChange = { phone = it },
      label = { Text("Mobile Number (SMS & Alerts) *") },
      placeholder = { Text("e.g. 9842154321") },
      leadingIcon = { Icon(Icons.Outlined.Phone, null, tint = MaterialTheme.colorScheme.primary) },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = fieldColors,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("reg_phone_input")
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
      value = email,
      onValueChange = { email = it },
      label = { Text("Email Address (Optional)") },
      placeholder = { Text("e.g. user@jayanthimatric.edu.in") },
      leadingIcon = { Icon(Icons.Outlined.Email, null, tint = MaterialTheme.colorScheme.primary) },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = fieldColors,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("reg_email_input")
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

    if (isOfficeOrHeadRole) {
      Spacer(modifier = Modifier.height(12.dp))
      PremiumSubCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Outlined.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Institutional Leadership & Office Staff",
              style = MaterialTheme.typography.labelLarge,
              color = colors.textPrimary
            )
            Text(
              text = "No class assignment required for this role.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
          }
        }
      }
    } else if (selectedRole != UserRole.TEACHER && selectedRole != UserRole.DRIVER && selectedRole != UserRole.PARENT) {
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = assignedClass,
        onValueChange = { assignedClass = it },
        label = { Text("Class / Grade Assigned *") },
        placeholder = { Text("e.g. 10-A") },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = fieldColors,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("reg_assigned_class_input")
      )

      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Quick Select Grade",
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
        listOf("Pre-KG", "LKG", "UKG", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12").forEach { gr ->
          val isCur = assignedClass.startsWith(gr)
          PremiumChip(
            label = gr,
            selected = isCur,
            onClick = { assignedClass = "$gr-A" },
            modifier = Modifier.testTag("reg_quick_grade_${gr.lowercase()}")
          )
        }
      }
    }

    // Dual Persona Switch
    if (selectedRole != UserRole.PARENT) {
      Spacer(modifier = Modifier.height(12.dp))
      PremiumSubCard(
        containerColor = if (isAlsoParent) colors.secondaryBlueContainer else colors.subCardBackground,
        borderColor = if (isAlsoParent) MaterialTheme.colorScheme.primary else colors.border
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Also a JMHSS Parent",
              style = MaterialTheme.typography.titleSmall,
              color = colors.textPrimary
            )
            Text(
              text = "Link your children to access homework, attendance & van alerts.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Switch(
            checked = isAlsoParent,
            onCheckedChange = { isAlsoParent = it },
            colors = SwitchDefaults.colors(
              checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
              checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag("dual_role_parent_switch")
          )
        }
      }
    }

    // Driver Specific Fields
    if (selectedRole == UserRole.DRIVER) {
      Spacer(modifier = Modifier.height(14.dp))
      PremiumSubCard {
        Text(
          text = "School Van Assignment",
          style = MaterialTheme.typography.titleSmall,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Enter your bus name or vehicle registration number mapped to your Driver Console.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = driverVanDetails,
          onValueChange = { driverVanDetails = it },
          label = { Text("School Van Name / Vehicle Number") },
          placeholder = { Text("e.g. Van 04 - TN 30 BD 4589") },
          leadingIcon = { Icon(Icons.Outlined.DirectionsBus, null, tint = MaterialTheme.colorScheme.primary) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("reg_driver_van_input")
        )
      }
    }

    // Teacher Specific Fields
    if (selectedRole == UserRole.TEACHER) {
      Spacer(modifier = Modifier.height(14.dp))
      PremiumSubCard(modifier = Modifier.testTag("reg_teacher_class_section")) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Class Teacher Designation",
              style = MaterialTheme.typography.titleSmall,
              color = colors.textPrimary
            )
            Text(
              text = "Primary Class Teacher for a section",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
          }
          Switch(
            checked = isClassTeacher,
            onCheckedChange = { isClassTeacher = it },
            colors = SwitchDefaults.colors(
              checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
              checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag("reg_is_class_teacher_switch")
          )
        }

        if (isClassTeacher) {
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Class Teacher Class",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
          )
          Spacer(modifier = Modifier.height(6.dp))
          val standardClasses = listOf(
            "Pre-KG", "LKG-A", "LKG-B", "UKG-A", "UKG-B",
            "1-A", "1-B", "2-A", "2-B", "3-A", "3-B", "4-A", "4-B",
            "5-A", "5-B", "6-A", "6-B", "7-A", "7-B", "8-A", "8-B",
            "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B"
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            standardClasses.forEach { cls ->
              PremiumChip(
                label = cls,
                selected = classTeacherFor == cls,
                onClick = { classTeacherFor = cls },
                modifier = Modifier.testTag("reg_ct_class_$cls")
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = colors.border)
        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = "Subject Specialization & Classes",
          style = MaterialTheme.typography.titleSmall,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Configure primary subject and classes taught",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = subjectSpecialization,
          onValueChange = { subjectSpecialization = it },
          label = { Text("Primary Subject Taught") },
          placeholder = { Text("e.g. Mathematics, Physics, Tamil") },
          leadingIcon = { Icon(Icons.Outlined.School, null, tint = MaterialTheme.colorScheme.primary) },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("reg_subject_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "Classes Taught (Tap to select multiple)",
          style = MaterialTheme.typography.labelMedium,
          color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))

        val allTeachingOptions = listOf(
          "Pre-KG", "LKG-A", "LKG-B", "UKG-A", "UKG-B",
          "1-A", "1-B", "2-A", "2-B", "3-A", "3-B", "4-A", "4-B",
          "5-A", "5-B", "6-A", "6-B", "7-A", "7-B", "8-A", "8-B",
          "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B"
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          allTeachingOptions.forEach { cls ->
            val isSelected = selectedSubjectClasses.contains(cls)
            PremiumChip(
              label = cls,
              selected = isSelected,
              onClick = {
                selectedSubjectClasses = if (isSelected) {
                  selectedSubjectClasses.filter { it != cls }
                } else {
                  selectedSubjectClasses + cls
                }
              },
              modifier = Modifier.testTag("reg_subject_class_$cls")
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = "Selected Load: ${selectedSubjectClasses.size} Classes (${if (selectedSubjectClasses.isEmpty()) "None" else selectedSubjectClasses.joinToString(", ")})",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textSecondary
        )

        if (selectedSubjectClasses.isNotEmpty()) {
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Subject per Class",
            style = MaterialTheme.typography.labelMedium,
            color = colors.textPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))

          selectedSubjectClasses.forEach { cls ->
            val currentSubj = classSubjectsMap[cls] ?: subjectSpecialization
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              StatusBadgePill(text = cls, tone = BadgeTone.NAVY)
              Spacer(modifier = Modifier.width(8.dp))
              OutlinedTextField(
                value = currentSubj,
                onValueChange = { newSubj ->
                  classSubjectsMap = classSubjectsMap + (cls to newSubj)
                },
                placeholder = { Text("Subject for $cls") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                modifier = Modifier
                  .weight(1f)
                  .testTag("teacher_class_${cls}_subj")
              )
            }
          }
        }
      }
    }

    // Multi-Child Registration
    if (selectedRole == UserRole.PARENT || isAlsoParent) {
      Spacer(modifier = Modifier.height(16.dp))
      HorizontalDivider(color = colors.border)
      Spacer(modifier = Modifier.height(14.dp))

      PremiumSubCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Enrolling Children (${registeredChildren.size}/5)",
            style = MaterialTheme.typography.titleSmall,
            color = colors.textPrimary
          )
          StatusBadgePill(text = "Up to 5", tone = BadgeTone.INFO)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Select number of children to link under this account:",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          (1..5).forEach { count ->
            val isSelected = registeredChildren.size == count
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isSelected) MaterialTheme.colorScheme.primary else colors.cardBackground,
              border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else colors.border),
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
                  color = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary
                )
                Text(
                  text = if (count == 1) "Child" else "Children",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else colors.textSecondary
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      val safeActiveIndex = activeChildTabIndex.coerceIn(0, (registeredChildren.size - 1).coerceAtLeast(0))
      PremiumSubCard(modifier = Modifier.testTag("child_registration_tabs_container")) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Child Tabs",
            style = MaterialTheme.typography.labelLarge,
            color = colors.textPrimary
          )
          StatusBadgePill(text = "Live Sync", tone = BadgeTone.INFO)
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
            PremiumChip(
              label = displayName,
              selected = isTabActive,
              onClick = { activeChildTabIndex = idx },
              icon = Icons.Outlined.Person,
              modifier = Modifier.testTag("child_tab_$idx")
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      registeredChildren.forEachIndexed { index, child ->
        val childNum = index + 1
        val isHighlighted = safeActiveIndex == index
        PremiumCard(
          containerColor = colors.cardBackground,
          borderColor = if (isHighlighted) MaterialTheme.colorScheme.primary else colors.border,
          modifier = Modifier
            .padding(bottom = 14.dp)
            .testTag("child_${childNum}_form")
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              StatusBadgePill(text = "Child $childNum", tone = BadgeTone.NAVY)
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = child.name.trim().ifEmpty { "Details" },
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary
              )
              Spacer(modifier = Modifier.width(6.dp))
              StatusBadgePill(
                text = if (child.gender == "Male") "Boy" else "Girl",
                tone = BadgeTone.INFO
              )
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
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove Child", tint = colors.error, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Remove", color = colors.error, style = MaterialTheme.typography.labelMedium)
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
            placeholder = { Text("e.g. Kavin M.") },
            supportingText = {
              Text("Used for marks, attendance & alerts", style = MaterialTheme.typography.labelSmall)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("child${childNum}_name_input")
          )

          Spacer(modifier = Modifier.height(8.dp))

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = child.admissionNo,
              onValueChange = { newAdm ->
                val digitsOnly = newAdm.filter { it.isDigit() }
                registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(admissionNo = digitsOnly) else c }
              },
              label = { Text("Admission No *") },
              placeholder = { Text("e.g. 8421") },
              supportingText = { Text("Numbers only", style = MaterialTheme.typography.labelSmall) },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = fieldColors,
              modifier = Modifier
                .weight(1f)
                .testTag("child${childNum}_admission_input")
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
              shape = RoundedCornerShape(12.dp),
              colors = fieldColors,
              modifier = Modifier
                .weight(0.75f)
                .testTag("child${childNum}_class_input")
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = "Quick Select Grade",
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
            listOf("Pre-KG", "LKG", "UKG", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12").forEach { gr ->
              val isCurGrade = child.grade.equals(gr, ignoreCase = true)
              PremiumChip(
                label = gr,
                selected = isCurGrade,
                onClick = {
                  registeredChildren = registeredChildren.mapIndexed { i, c ->
                    if (i == index) c.copy(grade = gr, section = c.section.ifBlank { "A" }) else c
                  }
                },
                modifier = Modifier.testTag("child${childNum}_grade_${gr.lowercase()}")
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(text = "Gender", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              PremiumChip(
                label = "Boy",
                selected = child.gender == "Male",
                onClick = {
                  registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(gender = "Male") else c }
                },
                modifier = Modifier.testTag("child${childNum}_gender_boy")
              )
              PremiumChip(
                label = "Girl",
                selected = child.gender == "Female",
                onClick = {
                  registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(gender = "Female") else c }
                },
                modifier = Modifier.testTag("child${childNum}_gender_girl")
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = child.dob,
            onValueChange = { newDob ->
              registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(dob = newDob) else c }
            },
            label = { Text("Date of Birth (YYYY-MM-DD)") },
            placeholder = { Text("e.g. 2012-05-18") },
            leadingIcon = { Icon(Icons.Outlined.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary) },
            supportingText = { Text("For student records and birthday alerts", style = MaterialTheme.typography.labelSmall) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("child${childNum}_dob_input")
          )

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "Daily School Commute *",
            style = MaterialTheme.typography.labelLarge,
            color = colors.textPrimary
          )
          Spacer(modifier = Modifier.height(6.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            PremiumChip(
              label = "School Van",
              selected = child.usesSchoolVan,
              onClick = {
                registeredChildren = registeredChildren.mapIndexed { i, c ->
                  if (i == index) c.copy(usesSchoolVan = true, vanStop = "") else c
                }
              },
              icon = Icons.Outlined.DirectionsBus,
              modifier = Modifier
                .weight(1f)
                .testTag("child${childNum}_transport_van")
            )

            PremiumChip(
              label = "Private",
              selected = !child.usesSchoolVan,
              onClick = {
                registeredChildren = registeredChildren.mapIndexed { i, c ->
                  if (i == index) c.copy(usesSchoolVan = false) else c
                }
              },
              icon = Icons.Outlined.DirectionsCar,
              modifier = Modifier
                .weight(1f)
                .testTag("child${childNum}_transport_private")
            )
          }

          if (child.usesSchoolVan) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
              value = child.vanName,
              onValueChange = { newVan ->
                registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(vanName = newVan) else c }
              },
              label = { Text("School Van Name or Number *") },
              placeholder = { Text("e.g. Van 1, Van 4, 4A, 12B") },
              supportingText = {
                Text("Live GPS tracking & van alerts match this bus name.", style = MaterialTheme.typography.labelSmall)
              },
              leadingIcon = { Icon(Icons.Outlined.DirectionsBus, null, tint = MaterialTheme.colorScheme.primary) },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              colors = fieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("child${childNum}_van_name_input")
            )

            val availableVanOptions = activeBusNames.distinct()
            if (availableVanOptions.isNotEmpty()) {
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Quick Select Van Name",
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
                availableVanOptions.forEach { vOption ->
                  PremiumChip(
                    label = vOption,
                    selected = child.vanName == vOption,
                    onClick = {
                      registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(vanName = vOption) else c }
                    }
                  )
                }
              }
            }
          } else {
            Spacer(modifier = Modifier.height(8.dp))
            PremiumSubCard(contentPadding = PaddingValues(10.dp)) {
              Text(
                text = "Self drop and pickup. Not assigned to any school van.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))
          PremiumSecondaryButton(
            text = "View Class ${child.grade}-${child.section} Teachers",
            onClick = { viewingTeachersForChild = child },
            icon = Icons.Outlined.School,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("child${childNum}_view_teachers_btn")
          )
        }
      }

      if (registeredChildren.size < 5) {
        PremiumSecondaryButton(
          text = "Add Another Child (${registeredChildren.size}/5)",
          onClick = {
            val nextIdx = registeredChildren.size
            registeredChildren = registeredChildren + createBlankChild(nextIdx)
            activeChildTabIndex = nextIdx
          },
          icon = Icons.Outlined.Add,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_child_btn")
        )
        Spacer(modifier = Modifier.height(14.dp))
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    val isCustomRoleDuplicate = isCustomRoleMode && (
      (customRoleInput.contains("Principal", ignoreCase = true) && hasPrincipalAccount) ||
        (customRoleInput.contains("Correspondent", ignoreCase = true) && hasCorrespondentAccount)
      )
    val isSelectedRoleDuplicate = !isCustomRoleMode && (
      (selectedRole == UserRole.PRINCIPAL && hasPrincipalAccount) ||
        (selectedRole == UserRole.CORRESPONDENT && hasCorrespondentAccount)
      )

    val buttonLabel = when {
      isCustomRoleMode -> "Register ${customRoleInput.ifBlank { "Custom Staff" }}"
      selectedRole == UserRole.PRINCIPAL -> "Activate Principal Account"
      selectedRole == UserRole.CORRESPONDENT -> "Activate Correspondent Account"
      selectedRole == UserRole.TEACHER -> "Submit Teacher Registration"
      selectedRole == UserRole.DRIVER -> "Submit Driver Registration"
      selectedRole == UserRole.PARENT -> "Complete Parent Registration"
      else -> "Submit Registration"
    }

    PremiumPrimaryButton(
      text = buttonLabel,
      onClick = {
        if (isCustomRoleDuplicate || isSelectedRoleDuplicate) return@PremiumPrimaryButton
        val hasChildrenToRegister = selectedRole == UserRole.PARENT || isAlsoParent
        val childrenList = if (hasChildrenToRegister) {
          registeredChildren.mapIndexed { idx, c ->
            val childName = c.name.trim().ifEmpty { "Child ${idx + 1}" }
            val digitsAdm = c.admissionNo.filter { it.isDigit() }
            val childDob = c.dob.trim()
            val childVan = if (c.usesSchoolVan) c.vanName.trim() else ""
            c.copy(name = childName, admissionNo = digitsAdm, dob = childDob, vanName = childVan, vanStop = c.vanStop.trim())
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
      modifier = Modifier
        .fillMaxWidth()
        .testTag("reg_submit_btn")
    )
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
  staffContacts: List<StaffContact>,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val colors = MaterialTheme.appColors
  val childClassFormatted = "${child.grade}-${child.section}"

  val gradeRegex = Regex("(^|[^0-9A-Za-z])${Regex.escape(child.grade)}([^0-9A-Za-z]|$)", RegexOption.IGNORE_CASE)
  val matchingFaculty = staffContacts.filter {
    it.assignedClass.contains(childClassFormatted, ignoreCase = true) ||
      gradeRegex.containsMatchIn(it.assignedClass) ||
      gradeRegex.containsMatchIn(it.subjects)
  }

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
      border = BorderStroke(1.dp, colors.border),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("child_teachers_contact_dialog")
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        DialogHeader(
          title = "Teachers Directory",
          subtitle = "${child.name.ifBlank { "Child" }} · Class $childClassFormatted",
          icon = Icons.Outlined.School,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = "Class & Subject Teachers for Class $childClassFormatted",
          style = MaterialTheme.typography.labelLarge,
          color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (matchingFaculty.isEmpty()) {
          PremiumSubCard {
            Text(
              text = "No teachers registered yet for Class $childClassFormatted. Once teachers register and assign their classes, their contact details will appear here.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textSecondary
            )
          }
        }

        matchingFaculty.forEach { staff ->
          PremiumSubCard(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(text = staff.name, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
            Text(text = staff.designation, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            StatusBadgePill(text = "Subject: ${staff.subjects}", tone = BadgeTone.INFO)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Available: ${staff.availableTime} · ${staff.phone}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              if (staff.phone.isNotBlank()) {
                PremiumSecondaryButton(
                  text = "Call",
                  onClick = {
                    try {
                      val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${staff.phone}"))
                      context.startActivity(dial)
                    } catch (_: Exception) {}
                  },
                  icon = Icons.Outlined.Phone,
                  modifier = Modifier.weight(1f)
                )
              }
              if (staff.email.isNotBlank()) {
                PremiumSecondaryButton(
                  text = "Email",
                  onClick = {
                    try {
                      val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${staff.email}"))
                      context.startActivity(mail)
                    } catch (_: Exception) {}
                  },
                  icon = Icons.Outlined.Email,
                  modifier = Modifier.weight(1f)
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PremiumPrimaryButton(
          text = "Close",
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

@Composable
fun PendingApprovalScreen(
  user: UserProfile,
  onRefreshStatus: () -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    PremiumCard(
      contentPadding = PaddingValues(24.dp),
      modifier = Modifier.testTag("pending_approval_card")
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(colors.warningContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Outlined.HourglassTop,
            contentDescription = "Pending Review",
            tint = colors.warning,
            modifier = Modifier.size(30.dp)
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "Approval Pending",
          style = MaterialTheme.typography.headlineSmall,
          color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = "Hello ${user.name},\nYour registration for ${user.userRole.displayName} has been forwarded to the School Principal for verification.",
          textAlign = TextAlign.Center,
          style = MaterialTheme.typography.bodyMedium,
          color = colors.textSecondary
        )

        Spacer(modifier = Modifier.height(16.dp))

        PremiumSubCard {
          Text(
            text = "Phone: ${user.phone}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary
          )
          if (user.email.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Email: ${user.email}",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textPrimary
            )
          }
          if (user.admissionNo.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Admission No: ${user.admissionNo}",
              style = MaterialTheme.typography.bodySmall,
              color = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        PremiumPrimaryButton(
          text = "Check Approval Status",
          onClick = onRefreshStatus,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("check_status_btn")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "Jayanthi Matric Higher Secondary School\nTiruppur - 5, Tamil Nadu",
          style = MaterialTheme.typography.labelSmall,
          textAlign = TextAlign.Center,
          color = colors.textSecondary
        )
      }
    }
  }
}
