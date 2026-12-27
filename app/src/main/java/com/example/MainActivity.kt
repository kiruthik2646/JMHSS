package com.example

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import com.example.ui.theme.ThemeMode
import com.example.service.BirthdayNotificationHelper
import com.example.service.StudentBirthdayBackgroundService
import com.example.ui.settings.SettingsScreen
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.ui.components.DialogHeader
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PremiumSubCard
import com.example.ui.theme.appColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AccountStatus
import com.example.data.model.Student
import com.example.data.model.UserRole
import com.example.ui.MainViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.PendingApprovalScreen
import com.example.ui.components.JmhssTopBar
import com.example.ui.driver.DriverConsoleScreen
import com.example.ui.management.ManagementPortalScreen
import com.example.ui.correspondent.CorrespondentPortalScreen
import com.example.ui.parent.ParentPortalScreen
import com.example.ui.principal.PrincipalDashboardScreen
import com.example.ui.teacher.TeacherPortalScreen
import com.example.ui.theme.JMHSSTheme
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.service.configureAppCheck
import com.example.ui.components.AiUiState
import com.example.ui.components.GeminiAcademicInsightsDialog
import com.example.ui.components.GeminiStudyAssistantDialog
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.example.service.JmhssFirebaseMessagingService
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {

  private val viewModel: MainViewModel by viewModels()
  private val incomingSharedUrlState = mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    extractSharedUrlFromIntent(intent)
    enableEdgeToEdge()

    JmhssFirebaseMessagingService.createNotificationChannels(this)
    BirthdayNotificationHelper.ensureNotificationChannel(this)
    StudentBirthdayBackgroundService.startService(this)
    viewModel.sendFirstGeminiRequest()

    try {
      FirebaseMessaging.getInstance().subscribeToTopic("school_announcements")
      FirebaseMessaging.getInstance().subscribeToTopic("bus_arrival_alerts")
      FirebaseMessaging.getInstance().subscribeToTopic("attendance_updates")
    } catch (e: Exception) {
      Log.w("MainActivity", "FCM topic subscription error: ${e.message}")
    }

    setContent {
      val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
      val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
      }
      LaunchedEffect(isDark) {
        enableEdgeToEdge(
          statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
          navigationBarStyle = if (isDark) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
          } else {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
          }
        )
      }
      val incomingSharedUrl by incomingSharedUrlState
      JMHSSTheme(darkTheme = isDark) {
        JmhssApp(
          viewModel = viewModel,
          activity = this,
          isDarkTheme = isDark,
          incomingSharedUrl = incomingSharedUrl,
          onConsumeIncomingSharedUrl = { incomingSharedUrlState.value = null }
        )
      }
    }
  }

  override fun onNewIntent(intent: android.content.Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    extractSharedUrlFromIntent(intent)
  }

  private fun extractSharedUrlFromIntent(intent: android.content.Intent?) {
    val data = intent?.data ?: return
    val scheme = data.scheme?.lowercase().orEmpty()
    val urlStr = data.toString()
    if (scheme == "http" || scheme == "https") {
      incomingSharedUrlState.value = urlStr
    } else if (scheme == "jmhss") {
      val downloadParam = data.getQueryParameter("download") ?: data.getQueryParameter("url")
      if (!downloadParam.isNullOrBlank()) {
        incomingSharedUrlState.value = downloadParam
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JmhssApp(
  viewModel: MainViewModel,
  activity: Activity,
  isDarkTheme: Boolean = false,
  incomingSharedUrl: String? = null,
  onConsumeIncomingSharedUrl: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }

  val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
  val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
  val students by viewModel.students.collectAsStateWithLifecycle()
  val attendanceRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
  val examMarks by viewModel.examMarks.collectAsStateWithLifecycle()
  val leaves by viewModel.leaves.collectAsStateWithLifecycle()
  val vanRoutes by viewModel.vanRoutes.collectAsStateWithLifecycle()
  val notices by viewModel.notices.collectAsStateWithLifecycle()
  val notifications by viewModel.notifications.collectAsStateWithLifecycle()
  val accountCreationLogs by viewModel.accountCreationLogs.collectAsStateWithLifecycle()
  val teacherAttendance by viewModel.teacherAttendance.collectAsStateWithLifecycle()
  val progressReports by viewModel.progressReports.collectAsStateWithLifecycle()
  val examSchedules by viewModel.examSchedules.collectAsStateWithLifecycle()
  val gradeAnnouncements by viewModel.gradeAnnouncements.collectAsStateWithLifecycle()
  val staffContacts by viewModel.staffContacts.collectAsStateWithLifecycle()
  val timetableEntries by viewModel.timetableEntries.collectAsStateWithLifecycle()
  val messageThreads by viewModel.messageThreads.collectAsStateWithLifecycle()
  val messagesByThread by viewModel.messagesByThread.collectAsStateWithLifecycle()
  val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
  val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()
  val cachedTripEvents by viewModel.cachedTripEvents.collectAsStateWithLifecycle()
  val pendingSyncCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()
  val homework by viewModel.homework.collectAsStateWithLifecycle()
  val allActiveBusNames by viewModel.allActiveBusNames.collectAsStateWithLifecycle()
  val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
  val autoBackupEnabled by viewModel.autoBackupEnabled.collectAsStateWithLifecycle()
  val lastBackupTimestamp by viewModel.lastBackupTimestamp.collectAsStateWithLifecycle()
  val backupSnapshotCount by viewModel.backupSnapshotCount.collectAsStateWithLifecycle()

  // Gemini AI States
  val aiInsightState by viewModel.aiInsightState.collectAsStateWithLifecycle()
  val studyAssistantText by viewModel.studyAssistantText.collectAsStateWithLifecycle()
  val studyAssistantLoading by viewModel.studyAssistantLoading.collectAsStateWithLifecycle()

  var showStudyAssistantDialog by remember { mutableStateOf(false) }
  var selectedStudentForAiInsights by remember { mutableStateOf<Student?>(null) }

  var showNotificationsSheet by remember { mutableStateOf(false) }
  var showSettingsScreen by remember { mutableStateOf(false) }
  var dismissedEmergencyKey by remember { mutableStateOf<String?>(null) }
  var googlePrefillName by remember { mutableStateOf("") }
  var googlePrefillEmail by remember { mutableStateOf("") }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    if (isGranted) {
      Log.d("MainActivity", "POST_NOTIFICATIONS permission granted")
    }
  }

  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  // Google Sign-In with Credential Manager
  fun launchGoogleSignIn() {
    val clientId = try {
      context.getString(R.string.default_web_client_id)
    } catch (e: Exception) {
      Log.w("Auth", "default_web_client_id string not found: ${e.message}")
      Toast.makeText(context, "Google Sign-In configuration ready for this device.", Toast.LENGTH_SHORT).show()
      return
    }

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

    coroutineScope.launch {
      try {
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
          val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
          val googleIdToken = googleCred.idToken
          val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
          Firebase.auth.signInWithCredential(authCredential).await()
          val firebaseUser = Firebase.auth.currentUser
          if (firebaseUser != null) {
            val gEmail = firebaseUser.email ?: googleCred.id
            val gName = firebaseUser.displayName ?: googleCred.displayName ?: ""
            val matchedUser = viewModel.loginWithGoogleEmail(gEmail)
            if (matchedUser != null) {
              Toast.makeText(context, "Signed in as ${matchedUser.name} (${matchedUser.userRole.displayName})", Toast.LENGTH_SHORT).show()
            } else {
              googlePrefillName = gName
              googlePrefillEmail = gEmail
              Toast.makeText(context, "Google verified ($gEmail). Complete New Registration below!", Toast.LENGTH_LONG).show()
            }
          }
        }
      } catch (e: GetCredentialCancellationException) {
        Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
      } catch (e: Exception) {
        Log.e("Auth", "Google Sign-In exception: ${e.message}", e)
        Toast.makeText(context, "Sign-in update: ${e.localizedMessage ?: "Please choose your role"}", Toast.LENGTH_SHORT).show()
      }
    }
  }

  // If user is not authenticated, show the LoginScreen
  if (currentUser == null) {
    AuthScreen(
      currentLanguage = currentLanguage,
      existingUsers = allUsers,
      activeBusNames = allActiveBusNames,
      staffContacts = staffContacts,
      onLanguageChange = { viewModel.setLanguage(it) },
      onLogin = { identifier, role, enteredBusName ->
        val success = viewModel.login(identifier, role, enteredBusName)
        if (!success) {
          Toast.makeText(context, "Invalid credentials for ${role.displayName}", Toast.LENGTH_SHORT).show()
        }
      },
      onRegister = { name, phone, email, admissionNo, role, assignedClass, lang, children, driverVan, classTeacherFor, subjectSpecialization, subjectClasses, customRole, dob, usesSchoolVan, vanName, isAlsoParent, classSubjectsMap ->
        viewModel.register(
          name = name,
          phone = phone,
          email = email,
          admissionNo = admissionNo,
          role = role,
          assignedClass = assignedClass,
          language = lang,
          children = children,
          driverVanDetails = driverVan,
          classTeacherFor = classTeacherFor,
          subjectSpecialization = subjectSpecialization,
          subjectClasses = subjectClasses,
          customRole = customRole,
          dob = dob,
          usesSchoolVan = usesSchoolVan,
          vanName = vanName,
          isAlsoParent = isAlsoParent,
          classSubjectsMap = classSubjectsMap
        )
        Toast.makeText(context, "Registration submitted for verification!", Toast.LENGTH_LONG).show()
      },
      onGoogleSignIn = { launchGoogleSignIn() },
      initialSharedUrl = incomingSharedUrl,
      onConsumeInitialSharedUrl = onConsumeIncomingSharedUrl,
      googlePrefillName = googlePrefillName,
      googlePrefillEmail = googlePrefillEmail
    )
    return
  }

  val activeUser = currentUser!!
  var activeViewAsParent by remember(activeUser.id) { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0.dp),
    topBar = {
      JmhssTopBar(
        currentUser = activeUser,
        notificationCount = notifications.size,
        currentLanguage = currentLanguage,
        isDarkTheme = isDarkTheme,
        onToggleDarkMode = {
          val nextMode = if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
          viewModel.setThemeMode(nextMode)
        },
        onChangeLanguage = { viewModel.setLanguage(it) },
        onOpenNotifications = { showNotificationsSheet = true },
        onOpenSettings = { showSettingsScreen = true },
        onSignOut = {
          coroutineScope.launch {
            kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
              try {
                com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
              } catch (_: Exception) {}
              viewModel.signOut()
            }
          }
          Toast.makeText(context, "Signed out successfully", Toast.LENGTH_SHORT).show()
        }
      )
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      if (showSettingsScreen) {
        BackHandler { showSettingsScreen = false }
        val parentChildren = students.filter { activeUser.linkedStudentIds.contains(it.id) || it.parentPhone == activeUser.phone }
        SettingsScreen(
          user = activeUser,
          currentLanguage = currentLanguage,
          themeMode = themeMode,
          onThemeModeChange = { viewModel.setThemeMode(it) },
          isDemoMode = viewModel.isDemoMode,
          autoBackupEnabled = autoBackupEnabled,
          lastBackupTimestamp = lastBackupTimestamp,
          backupSnapshotCount = backupSnapshotCount,
          onToggleAutoBackup = { enabled ->
            viewModel.setAutoBackupEnabled(enabled)
            Toast.makeText(context, if (enabled) "Automatic Data Backup enabled" else "Automatic Data Backup paused", Toast.LENGTH_SHORT).show()
          },
          onBackupNowClick = {
            viewModel.performManualBackup()
            Toast.makeText(context, "Cloud & Local Backup completed!", Toast.LENGTH_SHORT).show()
          },
          onRestoreBackupClick = {
            val restored = viewModel.restoreLatestBackup()
            Toast.makeText(
              context,
              if (restored) "Latest backup snapshot restored!" else "No saved backup snapshot found yet.",
              Toast.LENGTH_SHORT
            ).show()
          },
          onResetDemoClick = {
            viewModel.resetDemoData()
            Toast.makeText(context, "Demo Tiruppur dataset reset to defaults!", Toast.LENGTH_SHORT).show()
          },
          children = parentChildren,
          activeBusNames = allActiveBusNames,
          onUpdateChildTransport = { studentId, usesVan, vanName ->
            viewModel.updateChildTransport(studentId, usesVan, vanName)
            Toast.makeText(context, "Transport mode updated successfully", Toast.LENGTH_SHORT).show()
          },
          onLanguageChange = { viewModel.setLanguage(it) },
          onDeleteAccount = { userId ->
            viewModel.deleteAccount(userId)
            showSettingsScreen = false
            Toast.makeText(context, "Account permanently removed from system", Toast.LENGTH_SHORT).show()
          },
          onBack = { showSettingsScreen = false }
        )
      } else if (activeUser.accountStatus == AccountStatus.PENDING) {
        PendingApprovalScreen(
          user = activeUser,
          onRefreshStatus = {
            Toast.makeText(context, "Checking approval status with School Principal...", Toast.LENGTH_SHORT).show()
          }
        )
      } else {
        val hasDualParentRole = (activeUser.isAlsoParent || activeUser.linkedStudentIds.isNotEmpty()) && activeUser.userRole != UserRole.PARENT

        val latestEmergencyNotice = notices.firstOrNull { it.title.contains("EMERGENCY", ignoreCase = true) }
        val latestUrgentGrade = gradeAnnouncements.firstOrNull { it.messagePriority == com.example.data.model.MessagePriority.URGENT }
        val emergencyBannerKey: String?
        val emergencyTitle: String?
        val emergencyBody: String?
        if (latestEmergencyNotice != null) {
          emergencyBannerKey = "notice_${latestEmergencyNotice.id}_${latestEmergencyNotice.date}"
          emergencyTitle = latestEmergencyNotice.title
          emergencyBody = latestEmergencyNotice.content
        } else if (latestUrgentGrade != null) {
          emergencyBannerKey = "urgent_${latestUrgentGrade.id}_${latestUrgentGrade.timestamp}"
          emergencyTitle = "URGENT: ${latestUrgentGrade.title}"
          emergencyBody = latestUrgentGrade.message
        } else {
          emergencyBannerKey = null
          emergencyTitle = null
          emergencyBody = null
        }

        Column(modifier = Modifier.fillMaxSize()) {
          if (emergencyBannerKey != null && emergencyTitle != null && emergencyBody != null && dismissedEmergencyKey != emergencyBannerKey) {
            val colors = MaterialTheme.appColors
            Surface(
              color = colors.errorContainer,
              border = BorderStroke(1.dp, colors.error.copy(alpha = 0.45f)),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("global_emergency_banner"),
              shape = RoundedCornerShape(12.dp)
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Outlined.Warning,
                  contentDescription = "Emergency Alert",
                  tint = colors.error,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = emergencyTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.error,
                    maxLines = 1
                  )
                  Text(
                    text = emergencyBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary,
                    maxLines = 2
                  )
                }
                IconButton(
                  onClick = { dismissedEmergencyKey = emergencyBannerKey },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("dismiss_emergency_banner_btn")
                ) {
                  Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Dismiss Emergency Alert",
                    tint = colors.textSecondary
                  )
                }
              }
            }
          }

          if (hasDualParentRole) {
            val colors = MaterialTheme.appColors
            Surface(
              color = colors.cardBackground,
              modifier = Modifier.fillMaxWidth()
            ) {
              Column {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Dual Persona Mode",
                      style = MaterialTheme.typography.labelLarge,
                      color = colors.textPrimary
                    )
                    Text(
                      text = "${activeUser.effectiveRoleTitle} · ${if (activeViewAsParent) "Parent Portal" else "Staff Console"}",
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.textSecondary
                    )
                  }

                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.subCardBackground,
                    border = BorderStroke(1.dp, colors.border)
                  ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (!activeViewAsParent) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                        modifier = Modifier
                          .clip(RoundedCornerShape(8.dp))
                          .clickable { activeViewAsParent = false }
                          .testTag("staff_view_tab")
                      ) {
                        Text(
                          text = "Staff",
                          style = MaterialTheme.typography.labelMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                          color = if (!activeViewAsParent) MaterialTheme.colorScheme.onPrimary else colors.textSecondary,
                          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                      }
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (activeViewAsParent) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent,
                        modifier = Modifier
                          .clip(RoundedCornerShape(8.dp))
                          .clickable { activeViewAsParent = true }
                          .testTag("parent_view_tab")
                      ) {
                        Text(
                          text = "Parent",
                          style = MaterialTheme.typography.labelMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                          color = if (activeViewAsParent) MaterialTheme.colorScheme.onPrimary else colors.textSecondary,
                          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                      }
                    }
                  }
                }
                HorizontalDivider(color = colors.border)
              }
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (activeViewAsParent && hasDualParentRole) {
              val linkedStudents = students.filter {
                activeUser.linkedStudentIds.contains(it.id) || it.parentPhone == activeUser.phone
              }

              ParentPortalScreen(
                children = linkedStudents,
                vanRoutes = vanRoutes,
                activeBusNames = allActiveBusNames,
                examMarks = examMarks,
                leaves = leaves,
                notices = notices,
                homework = homework,
                progressReports = progressReports,
                examSchedules = examSchedules,
                announcements = gradeAnnouncements,
                staffContacts = staffContacts,
                attendanceRecords = attendanceRecords,
                onSubmitLeave = { student, from, to, reason ->
                  viewModel.submitLeave(student, from, to, reason)
                  Toast.makeText(context, "Leave submitted to Class Teacher for review!", Toast.LENGTH_SHORT).show()
                },
                onSendBirthdayPush = { student ->
                  viewModel.sendBirthdayPushNotification(student, force = true)
                },
                onRequestAcademicInsights = { student ->
                  selectedStudentForAiInsights = student
                  viewModel.generateStudentAcademicInsights(student)
                },
                onOpenStudyAssistant = {
                  showStudyAssistantDialog = true
                },
                onDraftLeaveWithAi = { student, roughReason, startDate, endDate, onResult ->
                  viewModel.generateLeaveReasonWithAi(student, roughReason, startDate, endDate, onResult)
                },
                onUpdateStudentTransport = { studentId, usesVan, vanName, vanStop ->
                  viewModel.updateStudentTransport(studentId, usesVan, vanName, vanStop)
                  Toast.makeText(context, "Bus transport details updated!", Toast.LENGTH_SHORT).show()
                },
                currentUser = activeUser,
                timetableEntries = timetableEntries,
                messageThreads = messageThreads,
                messagesByThread = messagesByThread,
                onStartDirectMessageThread = { otherUid, otherName, otherRole, subject, studentName, classSection, initialMsg ->
                  viewModel.startDirectMessageThread(otherUid, otherName, otherRole, subject, studentName, classSection, initialMsg)
                },
                onSendDirectMessage = { threadId, text -> viewModel.sendDirectMessage(threadId, text) },
                onMarkThreadRead = { threadId -> viewModel.markThreadRead(threadId) }
              )
            } else {
              // Enforce strict role-based access: only the authenticated role can view its dedicated portal!
              when (activeUser.userRole) {
          UserRole.PARENT -> {
            val linkedStudents = students.filter {
              activeUser.linkedStudentIds.contains(it.id) || it.parentPhone == activeUser.phone
            }

            ParentPortalScreen(
              children = linkedStudents,
              vanRoutes = vanRoutes,
              activeBusNames = allActiveBusNames,
              examMarks = examMarks,
              leaves = leaves,
              notices = notices,
              homework = homework,
              progressReports = progressReports,
              examSchedules = examSchedules,
              announcements = gradeAnnouncements,
              staffContacts = staffContacts,
              attendanceRecords = attendanceRecords,
              onSubmitLeave = { student, from, to, reason ->
                viewModel.submitLeave(student, from, to, reason)
                Toast.makeText(context, "Leave submitted to Class Teacher for review!", Toast.LENGTH_SHORT).show()
              },
              onSendBirthdayPush = { student ->
                viewModel.sendBirthdayPushNotification(student, force = true)
              },
              onRequestAcademicInsights = { student ->
                selectedStudentForAiInsights = student
                viewModel.generateStudentAcademicInsights(student)
              },
              onOpenStudyAssistant = {
                showStudyAssistantDialog = true
              },
              onDraftLeaveWithAi = { student, roughReason, startDate, endDate, onResult ->
                viewModel.generateLeaveReasonWithAi(student, roughReason, startDate, endDate, onResult)
              },
              onUpdateStudentTransport = { studentId, usesVan, vanName, vanStop ->
                viewModel.updateStudentTransport(studentId, usesVan, vanName, vanStop)
                Toast.makeText(context, "Bus transport details updated!", Toast.LENGTH_SHORT).show()
              },
              currentUser = activeUser,
              timetableEntries = timetableEntries,
              messageThreads = messageThreads,
              messagesByThread = messagesByThread,
              onStartDirectMessageThread = { otherUid, otherName, otherRole, subject, studentName, classSection, initialMsg ->
                viewModel.startDirectMessageThread(otherUid, otherName, otherRole, subject, studentName, classSection, initialMsg)
              },
              onSendDirectMessage = { threadId, text -> viewModel.sendDirectMessage(threadId, text) },
              onMarkThreadRead = { threadId -> viewModel.markThreadRead(threadId) }
            )
          }

          UserRole.TEACHER -> {
            TeacherPortalScreen(
              teacher = activeUser,
              students = students,
              attendanceRecords = attendanceRecords,
              leaves = leaves,
              progressReports = progressReports,
              gradeAnnouncements = gradeAnnouncements,
              homework = homework,
              notices = notices,
              examMarks = examMarks,
              onMarkAttendance = { studentId, status, reason ->
                viewModel.markAttendance(studentId, status, reason)
              },
              onAddMarks = { studentId, examName, marks ->
                viewModel.addMarks(studentId, examName, marks)
                Toast.makeText(context, "Marks saved and published!", Toast.LENGTH_SHORT).show()
              },
              onTeacherReviewLeave = { leaveId, approved, remarks ->
                viewModel.teacherReviewLeave(leaveId, approved, remarks)
                Toast.makeText(
                  context,
                  if (approved) "Leave verified and forwarded to Principal!" else "Leave application declined",
                  Toast.LENGTH_SHORT
                ).show()
              },
              onGenerateProgressReport = { report ->
                viewModel.generateProgressReport(report)
                Toast.makeText(context, "Digital Progress Report generated and saved to Firestore!", Toast.LENGTH_SHORT).show()
              },
              onPublishGradeAnnouncement = { title, message, targetGrade, targetSection, priority ->
                viewModel.publishGradeAnnouncement(
                  title = title,
                  message = message,
                  targetGrade = targetGrade,
                  targetSection = targetSection,
                  priority = priority,
                  senderName = activeUser.name,
                  senderRole = activeUser.userRole
                )
                Toast.makeText(context, "Grade announcement broadcast dispatched!", Toast.LENGTH_SHORT).show()
              },
              onAssignHomework = { title, subject, desc, targetClasses, dueDate, priority, aiAssistance ->
                viewModel.assignHomework(
                  title = title,
                  subject = subject,
                  description = desc,
                  targetClasses = targetClasses,
                  dueDate = dueDate,
                  priority = priority,
                  aiAssistance = aiAssistance
                )
                Toast.makeText(context, "Homework assigned for ${targetClasses.joinToString()}!", Toast.LENGTH_SHORT).show()
              },
              onDeleteHomework = { homeworkId ->
                viewModel.deleteHomework(homeworkId)
                Toast.makeText(context, "Homework assignment removed", Toast.LENGTH_SHORT).show()
              },
              onPublishNotice = { title, content, category, audience, targetClasses ->
                viewModel.publishNotice(
                  title = title,
                  content = content,
                  category = category,
                  audience = audience,
                  targetClasses = targetClasses
                )
                Toast.makeText(context, "Circular published to ${targetClasses.ifEmpty { listOf("All") }.joinToString()}!", Toast.LENGTH_SHORT).show()
              },
              onDraftCircularWithAi = { topic, audience, details, onResult ->
                viewModel.draftCircularWithAi(topic, audience, details, onResult)
              },
              onUpdateTeacherAssignments = { isCt, ctClass, subjClasses, subjMap ->
                viewModel.updateTeacherAssignments(activeUser.id, isCt, ctClass, subjClasses, subjMap)
              },
              timetableEntries = timetableEntries,
              allUsers = allUsers,
              messageThreads = messageThreads,
              messagesByThread = messagesByThread,
              onSaveTimetableEntry = { viewModel.saveTimetableEntry(it) },
              onDeleteTimetableEntry = { viewModel.deleteTimetableEntry(it) },
              onStartDirectMessageThread = { otherUid, otherName, otherRole, subject, studentName, classSection, initialMsg ->
                viewModel.startDirectMessageThread(otherUid, otherName, otherRole, subject, studentName, classSection, initialMsg)
              },
              onSendDirectMessage = { threadId, text -> viewModel.sendDirectMessage(threadId, text) },
              onMarkThreadRead = { threadId -> viewModel.markThreadRead(threadId) }
            )
          }

          UserRole.DRIVER -> {
            val driverRoute = vanRoutes.firstOrNull {
              it.id == activeUser.assignedRouteId ||
                it.driverId == activeUser.id ||
                (activeUser.vanName.isNotBlank() && it.busName.equals(activeUser.vanName, ignoreCase = true))
            } ?: com.example.data.model.VanRoute(
              id = activeUser.assignedRouteId.ifBlank { "route_${activeUser.id}" },
              routeNumber = activeUser.vanName.ifBlank { "Unassigned" },
              busName = activeUser.vanName.ifBlank { "Unassigned Van" },
              routeName = activeUser.vanName.ifBlank { "Assigned Van" },
              driverId = activeUser.id,
              driverName = activeUser.name,
              driverPhone = activeUser.phone,
              vehicleNumber = activeUser.vanName,
              currentLat = 11.0545,
              currentLng = 77.3482
            )

            val routeStudents = students.filter {
              it.usesSchoolVan && (
                it.vanRouteId == driverRoute.id ||
                  (driverRoute.busName.isNotBlank() && it.vanName.equals(driverRoute.busName, ignoreCase = true))
                )
            }

            DriverConsoleScreen(
              driver = activeUser,
              route = driverRoute,
              routeStudents = routeStudents,
              isDemoMode = viewModel.isDemoMode,
              isOfflineMode = isOfflineMode,
              pendingSyncCount = pendingSyncCount,
              cachedEvents = cachedTripEvents,
              onToggleOfflineMode = { offline ->
                viewModel.setOfflineMode(offline)
                Toast.makeText(
                  context,
                  if (offline) "Offline mode enabled! Trip events will cache locally in Room." else "Back online! Syncing cached events to Firestore...",
                  Toast.LENGTH_SHORT
                ).show()
              },
              onSyncOfflineEvents = {
                viewModel.syncPendingOfflineEvents()
                Toast.makeText(context, "Syncing offline Room events to Firestore cloud...", Toast.LENGTH_SHORT).show()
              },
              onStartTrip = { routeId ->
                viewModel.startTrip(routeId)
                Toast.makeText(context, "Trip Started! (Cached in Room & synced)", Toast.LENGTH_SHORT).show()
              },
              onEndTrip = { routeId ->
                viewModel.endTrip(routeId)
                Toast.makeText(context, "Trip Ended! (Cached in Room & synced)", Toast.LENGTH_SHORT).show()
              },
              onAdvanceStop = { routeId ->
                viewModel.advanceTripStop(routeId)
              },
              onToggleStudentBoarding = { routeId, studentName ->
                viewModel.toggleStudentBoarding(routeId, studentName)
              },
              onUpdateLiveGps = { routeId, lat, lng, speedKmh ->
                viewModel.updateDriverGpsLocation(routeId, lat, lng, speedKmh)
              },
              onChangeBusName = { driverId, newBusName ->
                val ok = viewModel.updateDriverBusName(driverId, newBusName)
                Toast.makeText(
                  context,
                  if (ok) "Bus name updated to '$newBusName' (Quick Select synced)" else "Please enter a valid bus name",
                  Toast.LENGTH_SHORT
                ).show()
              }
            )
          }

          UserRole.PRINCIPAL -> {
            PrincipalDashboardScreen(
              principal = activeUser,
              allUsers = allUsers,
              students = students,
              attendanceRecords = attendanceRecords,
              leaves = leaves,
              vanRoutes = vanRoutes,
              teacherAttendance = teacherAttendance,
              accountCreationLogs = accountCreationLogs,
              onToggleTeacherAttendance = { viewModel.toggleTeacherAttendance(it) },
              onApproveUser = { userId, role ->
                viewModel.approveRegistration(userId, role)
                Toast.makeText(context, "Account approved and role assigned!", Toast.LENGTH_SHORT).show()
              },
              onRejectUser = { userId ->
                viewModel.rejectRegistration(userId)
                Toast.makeText(context, "Account registration declined.", Toast.LENGTH_SHORT).show()
              },
              onPrincipalSanctionLeave = { leaveId, approved, remarks ->
                viewModel.principalSanctionLeave(leaveId, approved, remarks)
                Toast.makeText(
                  context,
                  if (approved) "Leave officially sanctioned by Principal!" else "Leave declined",
                  Toast.LENGTH_SHORT
                ).show()
              },
              onUpdateUserRole = { userId, newRole, classTeacherFor, subjectSpecialization, subjectClasses, assignedRouteId ->
                viewModel.updateUserRole(
                  userId = userId,
                  newRole = newRole,
                  classTeacherFor = classTeacherFor,
                  subjectSpecialization = subjectSpecialization,
                  subjectClasses = subjectClasses,
                  assignedRouteId = assignedRouteId
                )
                Toast.makeText(context, "User role updated by Principal!", Toast.LENGTH_SHORT).show()
              },
              onUpdateUserDetails = { userId, name, phone, email, admNo, role, customRoleTitle, perms, classes, routeId ->
                viewModel.updateUserDetails(
                  userId = userId,
                  name = name,
                  phone = phone,
                  email = email,
                  admissionNo = admNo,
                  role = role,
                  customRoleTitle = customRoleTitle,
                  permissions = perms,
                  assignedClasses = classes,
                  assignedRouteId = routeId
                )
                Toast.makeText(context, "User details updated by Principal!", Toast.LENGTH_SHORT).show()
              },
              onDeleteUser = { userId ->
                viewModel.deleteAccount(userId)
                Toast.makeText(context, "User account removed from system", Toast.LENGTH_SHORT).show()
              },
              onAddVanRoute = { busName, vehicleNo, driverName, driverPhone, stops ->
                viewModel.addVanRoute(busName, vehicleNo, driverName, driverPhone, stops)
                Toast.makeText(context, "School van '$busName' added to fleet!", Toast.LENGTH_SHORT).show()
              },
              notices = notices,
              examMarks = examMarks,
              staffContacts = staffContacts,
              onPublishNotice = { title, content, category, audience, targetClasses ->
                viewModel.publishNotice(title, content, category, audience, targetClasses)
                Toast.makeText(context, "Circular push broadcast dispatched to $audience!", Toast.LENGTH_SHORT).show()
              },
              onSendEmergencyNotification = { title, message ->
                viewModel.sendEmergencyNotification(title, message)
              },
              onAssignHomework = { title, subject, desc, targetClasses, dueDate, priority ->
                viewModel.assignHomework(title, subject, desc, targetClasses, dueDate, priority)
                Toast.makeText(context, "Homework notification dispatched for ${targetClasses.joinToString()}!", Toast.LENGTH_SHORT).show()
              },
              onDispatchVanDelay = { routeId, delayMessage ->
                viewModel.dispatchVanDelayNotification(routeId, delayMessage)
                Toast.makeText(context, "Transport delay push alert dispatched to route passengers!", Toast.LENGTH_SHORT).show()
              },
              onUpdateBusName = { routeId, newBusName ->
                viewModel.updateBusNameByPrincipal(routeId, newBusName)
                Toast.makeText(context, "Bus name updated to '$newBusName' across fleet and quick select!", Toast.LENGTH_SHORT).show()
              },
              onAiDraftRequest = { prompt, onComplete ->
                viewModel.draftCircularWithAi(prompt, "School Community", "Official Update", onComplete)
              },
              timetableEntries = timetableEntries,
              onSaveTimetableEntry = { viewModel.saveTimetableEntry(it) },
              onDeleteTimetableEntry = { viewModel.deleteTimetableEntry(it) }
            )
          }

          UserRole.MANAGEMENT -> {
            ManagementPortalScreen(
              managementUser = activeUser,
              notices = notices,
              gradeAnnouncements = gradeAnnouncements,
              examSchedules = examSchedules,
              vanRoutes = vanRoutes,
              students = students,
              onPublishNotice = { title, content, category, audience, eventDate ->
                viewModel.publishNotice(title = title, content = content, category = category, audience = audience, eventDate = eventDate)
                Toast.makeText(context, "Official school circular published!", Toast.LENGTH_SHORT).show()
              },
              onPublishGradeAnnouncement = { title, message, targetGrade, targetSection, priority ->
                viewModel.publishGradeAnnouncement(
                  title = title,
                  message = message,
                  targetGrade = targetGrade,
                  targetSection = targetSection,
                  priority = priority,
                  senderName = activeUser.name,
                  senderRole = activeUser.userRole
                )
                Toast.makeText(context, "Office announcement dispatched to grade level!", Toast.LENGTH_SHORT).show()
              },
              onAddExamSchedule = { item ->
                viewModel.addExamSchedule(item)
                Toast.makeText(context, "Exam timetable added to Firestore database!", Toast.LENGTH_SHORT).show()
              },
              onDraftCircularWithAi = { topic, audience, details, onResult ->
                viewModel.draftCircularWithAi(topic, audience, details, onResult)
              },
              onAssignHomework = { title, subject, desc, targetClasses, dueDate, priority ->
                viewModel.assignHomework(title, subject, desc, targetClasses, dueDate, priority)
                Toast.makeText(context, "Homework notification dispatched for ${targetClasses.joinToString()}!", Toast.LENGTH_SHORT).show()
              },
              onDispatchVanDelay = { routeId, delayMessage ->
                viewModel.dispatchVanDelayNotification(routeId, delayMessage)
                Toast.makeText(context, "Transport delay push alert dispatched to route passengers!", Toast.LENGTH_SHORT).show()
              },
              timetableEntries = timetableEntries,
              onSaveTimetableEntry = { viewModel.saveTimetableEntry(it) },
              onDeleteTimetableEntry = { viewModel.deleteTimetableEntry(it) }
            )
          }

          UserRole.CORRESPONDENT -> {
            CorrespondentPortalScreen(
              correspondent = activeUser,
              notices = notices,
              allUsers = allUsers,
              students = students,
              vanRoutes = vanRoutes,
              attendanceRecords = attendanceRecords,
              onPublishDirective = { title, content, audience ->
                viewModel.publishNotice(
                  title = title,
                  content = content,
                  category = com.example.data.model.NoticeCategory.CIRCULAR,
                  audience = audience,
                  eventDate = null
                )
                Toast.makeText(context, "Trust Directive published to all school portals!", Toast.LENGTH_SHORT).show()
              }
            )
          }
        }
      }
    }
  }
}

      if (showNotificationsSheet) {
        NotificationsBottomSheet(
          notifications = notifications,
          onDismiss = { showNotificationsSheet = false }
        )
      }

      if (showStudyAssistantDialog) {
        val studentClass = students.firstOrNull {
          activeUser.linkedStudentIds.contains(it.id) || it.parentPhone == activeUser.phone
        }?.grade ?: activeUser.classTeacherFor.ifBlank { "10" }
        GeminiStudyAssistantDialog(
          studentClass = studentClass,
          streamingResponse = studyAssistantText,
          isLoading = studyAssistantLoading,
          onAskQuestion = { subject, question ->
            viewModel.askStudyAssistant(
              studentClass = studentClass,
              subject = subject,
              question = question
            )
          },
          onDismiss = { showStudyAssistantDialog = false }
        )
      }

      selectedStudentForAiInsights?.let { student ->
        GeminiAcademicInsightsDialog(
          student = student,
          uiState = aiInsightState,
          onDismiss = {
            selectedStudentForAiInsights = null
            viewModel.clearAiInsights()
          },
          onRetry = {
            viewModel.generateStudentAcademicInsights(student)
          }
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
  notifications: List<String>,
  onDismiss: () -> Unit
) {
  val sheetState = rememberModalBottomSheetState()
  val colors = MaterialTheme.appColors

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = colors.cardBackground
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 20.dp, vertical = 8.dp)
        .testTag("notifications_sheet")
    ) {
      DialogHeader(
        title = "Notifications & Alerts",
        subtitle = "${notifications.size} recent updates",
        icon = Icons.Outlined.Notifications,
        onClose = onDismiss,
        closeIcon = Icons.Outlined.Close
      )

      Spacer(modifier = Modifier.height(14.dp))

      if (notifications.isEmpty()) {
        EmptyStateCard(
          icon = Icons.Outlined.Notifications,
          title = "No New Notifications",
          description = "Attendance alerts, circulars, and van updates will appear here."
        )
        Spacer(modifier = Modifier.height(24.dp))
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(notifications) { msg ->
            PremiumSubCard {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.secondaryBlue)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = msg,
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.textPrimary
                )
              }
            }
          }

          item {
            Spacer(modifier = Modifier.height(20.dp))
          }
        }
      }
    }
  }
}
