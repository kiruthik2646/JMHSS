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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
  currentLanguage: AppLanguage = AppLanguage.ENGLISH,
  existingUsers: List<UserProfile> = emptyList(),
  onLanguageChange: (AppLanguage) -> Unit = {},
  onLogin: (identifier: String, role: UserRole) -> Unit,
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
    subjectClasses: List<String>
  ) -> Unit,
  onGoogleSignIn: () -> Unit,
  onQuickDemoSwitch: (UserRole) -> Unit,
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
  onLogin: (identifier: String, role: UserRole) -> Unit,
  onGoogleSignIn: () -> Unit,
  onQuickRoleLogin: (UserRole) -> Unit = {}
) {
  var identifier by remember { mutableStateOf("") }
  var selectedRole by remember { mutableStateOf(UserRole.PARENT) }
  var roleDropdownExpanded by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth()) {
    // 1. Role Selection Portal Cards (Direct 1-tap authenticated portal access)
    Text(
      text = "Select Portal to Sign In",
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = SchoolMaroonPrimary
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = "Only authorized personnel and parents have access to their assigned portal:",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(12.dp))

    // List of 6 Role Access Cards
    val roleConfigs = listOf(
      Triple(UserRole.PARENT, "Parent Portal", "Murugan P. • 2 Linked Children (Kavin & Nithya)"),
      Triple(UserRole.TEACHER, "Faculty Portal", "Mrs. Revathi Ramanathan • Class Teacher (10-A) & Maths"),
      Triple(UserRole.DRIVER, "Driver Console", "Thiru. Shanmugam K. • Route #04 Salem"),
      Triple(UserRole.PRINCIPAL, "Principal Executive Portal", "Dr. A. Senthil Kumar • Master Oversight"),
      Triple(UserRole.MANAGEMENT, "School Office Staff Portal", "Thiru. S. Ramanathan • Administrative Office (Admissions & Fees)"),
      Triple(UserRole.CORRESPONDENT, "Correspondent & Trust Board", "Thiru. S. Jayanthi Chettiar • Institutional Governance & Trust")
    )

    roleConfigs.forEach { (role, title, subtitle) ->
      Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (selectedRole == role) SchoolMaroonPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
          width = if (selectedRole == role) 2.dp else 1.dp,
          color = if (selectedRole == role) SchoolMaroonPrimary else Color(0xFFE2E8F0)
        ),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
          .clickable {
            selectedRole = role
            onQuickRoleLogin(role)
          }
          .testTag("portal_card_${role.name.lowercase()}")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(if (selectedRole == role) SchoolMaroonPrimary else GoldContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = when (role) {
                UserRole.PARENT -> Icons.Default.Person
                UserRole.TEACHER -> Icons.Default.School
                UserRole.DRIVER -> Icons.Default.DirectionsBus
                UserRole.PRINCIPAL -> Icons.Default.Security
                UserRole.MANAGEMENT -> Icons.Default.Badge
                UserRole.CORRESPONDENT -> Icons.Default.AccountBalance
              },
              contentDescription = null,
              tint = if (selectedRole == role) Color.White else SchoolMaroonDark,
              modifier = Modifier.size(20.dp)
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = title,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
              color = if (selectedRole == role) SchoolMaroonPrimary else MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = subtitle,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (selectedRole == role) SchoolMaroonPrimary else Color(0xFFF1F5F9)
          ) {
            Text(
              text = "Enter",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (selectedRole == role) Color.White else Color(0xFF475569),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // 2. Or Manual Credentials Sign-In
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "Or Sign In with Credentials",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = SchoolMaroonPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = identifier,
          onValueChange = { identifier = it },
          label = { Text("Admission No / Phone / Email") },
          placeholder = { Text("e.g. JMHSS-2024-1001 or 9842154321") },
          leadingIcon = {
            Icon(Icons.Default.Badge, contentDescription = null, tint = SchoolMaroonPrimary)
          },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("login_identifier_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Role selector dropdown
        ExposedDropdownMenuBox(
          expanded = roleDropdownExpanded,
          onExpandedChange = { roleDropdownExpanded = !roleDropdownExpanded }
        ) {
          OutlinedTextField(
            value = selectedRole.displayName,
            onValueChange = {},
            readOnly = true,
            label = { Text("Selected Role") },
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
            UserRole.values().forEach { role ->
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

        Spacer(modifier = Modifier.height(14.dp))

        Button(
          onClick = { onLogin(identifier, selectedRole) },
          colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("login_submit_btn")
        ) {
          Text("Sign In to ${selectedRole.displayName} Portal", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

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
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterContent(
  currentLanguage: AppLanguage = AppLanguage.ENGLISH,
  existingUsers: List<UserProfile> = emptyList(),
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
    subjectClasses: List<String>
  ) -> Unit
) {
  val hasPrincipalAccount = existingUsers.any { it.userRole == UserRole.PRINCIPAL }
  val availableRoles = remember(hasPrincipalAccount) {
    if (hasPrincipalAccount) {
      UserRole.entries.filter { it != UserRole.PRINCIPAL }
    } else {
      UserRole.entries
    }
  }

  var selectedLanguage by remember { mutableStateOf(currentLanguage) }
  var name by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var selectedRole by remember { mutableStateOf(if (hasPrincipalAccount) UserRole.PARENT else UserRole.PARENT) }
  var assignedClass by remember { mutableStateOf("10-A") }
  var roleDropdownExpanded by remember { mutableStateOf(false) }

  // Teacher specific multi-class state
  var isClassTeacher by remember { mutableStateOf(true) }
  var classTeacherFor by remember { mutableStateOf("10-A") }
  var subjectSpecialization by remember { mutableStateOf("Mathematics") }
  var selectedSubjectClasses by remember { mutableStateOf(listOf("9-A", "9-B", "10-A", "10-B")) }

  // Driver vehicle details
  var driverVanDetails by remember { mutableStateOf("Van 04 - TN 30 BD 4589") }

  // Default child templates for up to 5 children
  val initialChildTemplates = remember {
    listOf(
      ChildRegistrationData(
        name = "Kavin M.",
        admissionNo = "JMHSS-2024-1001",
        dob = "2010-10-28",
        grade = "10",
        section = "A",
        gender = "Male",
        usesSchoolVan = true,
        vanStop = "Ammapet Main Road"
      ),
      ChildRegistrationData(
        name = "Nithya M.",
        admissionNo = "JMHSS-2024-1002",
        dob = "2014-04-15",
        grade = "6",
        section = "B",
        gender = "Female",
        usesSchoolVan = false,
        vanStop = ""
      ),
      ChildRegistrationData(
        name = "Ananya M.",
        admissionNo = "JMHSS-2024-1006",
        dob = "2019-07-22",
        grade = "1",
        section = "A",
        gender = "Female",
        usesSchoolVan = false,
        vanStop = ""
      ),
      ChildRegistrationData(
        name = "Tharun M.",
        admissionNo = "JMHSS-2024-1007",
        dob = "2008-01-18",
        grade = "12",
        section = "B",
        gender = "Male",
        usesSchoolVan = true,
        vanStop = "Salem Old Bus Stand"
      ),
      ChildRegistrationData(
        name = "Yazhini M.",
        admissionNo = "JMHSS-2024-1008",
        dob = "2016-09-10",
        grade = "4",
        section = "C",
        gender = "Female",
        usesSchoolVan = false,
        vanStop = ""
      )
    )
  }

  // Parent Multi-Child Registration State (Up to 5 Children)
  var registeredChildren by remember {
    mutableStateOf(initialChildTemplates.take(2))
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
        text = "Register School Account",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = SchoolMaroonPrimary
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Submitted details will be sent directly to the Principal for verification and role approval.",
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
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            AppLanguage.entries.forEach { lang ->
              val isSelected = lang == selectedLanguage
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) SchoolMaroonPrimary else MaterialTheme.colorScheme.surface,
                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .clickable {
                    selectedLanguage = lang
                    onLanguageChange(lang)
                  }
                  .testTag("reg_lang_${lang.code}")
                  .testTag("auth_lang_${lang.code}")
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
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
                    text = lang.nativeName,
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

      if (hasPrincipalAccount) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF1F5F9),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
          modifier = Modifier.fillMaxWidth().testTag("principal_account_locked_banner")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Security,
              contentDescription = null,
              tint = SchoolMaroonPrimary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Principal account registered (Dr. Senthil Kumar). Duplicate Principal creation is restricted.",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
              color = Color(0xFF334155)
            )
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
        label = { Text(if (selectedRole == UserRole.PARENT) "Parent / Guardian Full Name" else "Full Name") },
        placeholder = { Text("e.g. Murugan P.") },
        leadingIcon = { Icon(Icons.Default.Person, null, tint = SchoolMaroonPrimary) },
        singleLine = true,
        textStyle = regFieldTextStyle,
        colors = regFieldColors,
        modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Mobile Number (for SMS & Alerts)") },
        placeholder = { Text("e.g. 9842154321") },
        leadingIcon = { Icon(Icons.Default.Phone, null, tint = SchoolMaroonPrimary) },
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
        placeholder = { Text("e.g. parent@gmail.com (Optional)") },
        supportingText = { Text("Optional - Mobile number is used for SMS & school alerts", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        leadingIcon = { Icon(Icons.Default.Email, null, tint = SchoolMaroonPrimary) },
        singleLine = true,
        textStyle = regFieldTextStyle,
        colors = regFieldColors,
        modifier = Modifier.fillMaxWidth().testTag("reg_email_input")
      )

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
              val standardClasses = listOf("6-A", "6-B", "7-A", "7-B", "8-A", "8-B", "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B")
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

            val allTeachingOptions = listOf("6-A", "6-B", "7-A", "7-B", "8-A", "8-B", "9-A", "9-B", "10-A", "10-B", "11-A", "11-B", "12-A", "12-B")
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
          }
        }
      }

      // --- PARENT SPECIFIC: MULTI-CHILD REGISTRATION WITH DOB & VAN CHOICE (UP TO 5 CHILDREN) ---
      if (selectedRole == UserRole.PARENT) {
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
                        val additional = initialChildTemplates.drop(registeredChildren.size).take(needed)
                        val extra = if (additional.size < needed) {
                          (additional.size until needed).map { idx ->
                            val childIndex = registeredChildren.size + additional.size + idx + 1
                            ChildRegistrationData(
                              name = "Child $childIndex",
                              admissionNo = "JMHSS-2024-${8000 + childIndex}",
                              dob = "2015-06-15",
                              grade = "5",
                              section = "A",
                              gender = if (childIndex % 2 == 1) "Male" else "Female",
                              usesSchoolVan = false,
                              vanStop = ""
                            )
                          }
                        } else emptyList()
                        registeredChildren = registeredChildren + additional + extra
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
                label = { Text("Child $childNum Full Name (Visible in Tab)") },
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
                    registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(admissionNo = newAdm) else c }
                  },
                  label = { Text("Admission No") },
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

              // School Van Switch
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Travels by School Van",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                  )
                  Text(
                    text = if (child.usesSchoolVan) "Live GPS & 500m geofence alerts enabled" else "Private commute / Walk / Cycle (No van info)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                Switch(
                  checked = child.usesSchoolVan,
                  onCheckedChange = { isChecked ->
                    registeredChildren = registeredChildren.mapIndexed { i, c ->
                      if (i == index) c.copy(usesSchoolVan = isChecked, vanStop = if (isChecked && c.vanStop.isBlank()) "Ammapet Main Road" else c.vanStop) else c
                    }
                  },
                  colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SchoolMaroonPrimary),
                  modifier = Modifier.testTag("child${childNum}_van_switch")
                )
              }

              if (child.usesSchoolVan) {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                  value = child.vanStop,
                  onValueChange = { newStop ->
                    registeredChildren = registeredChildren.mapIndexed { i, c -> if (i == index) c.copy(vanStop = newStop) else c }
                  },
                  label = { Text("Designated Bus Stop") },
                  placeholder = { Text("e.g. Ammapet Main Road") },
                  singleLine = true,
                  textStyle = childFieldTextStyle,
                  colors = childFieldColors,
                  modifier = Modifier.fillMaxWidth().testTag("child${childNum}_stop_input")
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
              val template = initialChildTemplates.getOrNull(nextIdx) ?: ChildRegistrationData(
                name = "Child ${nextIdx + 1}",
                admissionNo = "JMHSS-2024-${8000 + nextIdx + 1}",
                dob = "2015-08-20",
                grade = "5",
                section = "A",
                gender = if (nextIdx % 2 == 0) "Male" else "Female",
                usesSchoolVan = false,
                vanStop = ""
              )
              registeredChildren = registeredChildren + template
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

      Button(
        onClick = {
          val childrenList = if (selectedRole == UserRole.PARENT) registeredChildren else emptyList()

          onRegister(
            name,
            phone,
            email,
            if (selectedRole == UserRole.PARENT) (registeredChildren.firstOrNull()?.admissionNo ?: "") else "",
            selectedRole,
            if (selectedRole == UserRole.TEACHER && isClassTeacher) classTeacherFor else assignedClass,
            selectedLanguage,
            childrenList,
            driverVanDetails,
            if (isClassTeacher) classTeacherFor else "",
            subjectSpecialization,
            selectedSubjectClasses
          )
        },
        enabled = name.isNotBlank() && phone.isNotBlank(),
        colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("reg_submit_btn")
      ) {
        Text("Submit Registration to Principal", fontSize = 15.sp, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun PendingApprovalScreen(
  user: UserProfile,
  onSwitchToDemo: (UserRole) -> Unit,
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
          text = "Hello ${user.name},\nYour registration request for ${user.userRole.displayName} role has been forwarded to Principal Dr. A. Senthil Kumar.",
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

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
          onClick = { onSwitchToDemo(user.userRole) },
          modifier = Modifier.testTag("unlock_demo_btn")
        ) {
          Text("Switch to Active Demo Session (Instant Review)")
        }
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
