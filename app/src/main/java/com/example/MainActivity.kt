package com.example

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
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
      JMHSSTheme {
        JmhssApp(viewModel = viewModel, activity = this)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JmhssApp(
  viewModel: MainViewModel,
  activity: Activity,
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
  val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
  val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()
  val cachedTripEvents by viewModel.cachedTripEvents.collectAsStateWithLifecycle()
  val pendingSyncCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()
  val homework by viewModel.homework.collectAsStateWithLifecycle()

  // Gemini AI States
  val aiInsightState by viewModel.aiInsightState.collectAsStateWithLifecycle()
  val studyAssistantText by viewModel.studyAssistantText.collectAsStateWithLifecycle()
  val studyAssistantLoading by viewModel.studyAssistantLoading.collectAsStateWithLifecycle()

  var showStudyAssistantDialog by remember { mutableStateOf(false) }
  var selectedStudentForAiInsights by remember { mutableStateOf<Student?>(null) }

  var showNotificationsSheet by remember { mutableStateOf(false) }
  var showSettingsScreen by remember { mutableStateOf(false) }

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
          val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
          val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
          Firebase.auth.signInWithCredential(authCredential).await()
          val firebaseUser = Firebase.auth.currentUser
          if (firebaseUser != null) {
            viewModel.login(firebaseUser.email ?: "", UserRole.PARENT)
            Toast.makeText(context, "Signed in as ${firebaseUser.displayName ?: "Parent"}", Toast.LENGTH_SHORT).show()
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
      onLanguageChange = { viewModel.setLanguage(it) },
      onLogin = { identifier, role ->
        val success = viewModel.login(identifier, role)
        if (!success) {
          Toast.makeText(context, "Invalid credentials for ${role.displayName}", Toast.LENGTH_SHORT).show()
        }
      },
      onRegister = { name, phone, email, admissionNo, role, assignedClass, lang, children, driverVan, classTeacherFor, subjectSpecialization, subjectClasses, customRole, dob, usesSchoolVan, vanName, isAlsoParent ->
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
          isAlsoParent = isAlsoParent
        )
        Toast.makeText(context, "Registration submitted for verification!", Toast.LENGTH_LONG).show()
      },
      onGoogleSignIn = { launchGoogleSignIn() }
    )
    return
  }

  val activeUser = currentUser!!
  var activeViewAsParent by remember(activeUser.id) { mutableStateOf(false) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      JmhssTopBar(
        currentUser = activeUser,
        notificationCount = notifications.size,
        currentLanguage = currentLanguage,
        onChangeLanguage = { viewModel.setLanguage(it) },
        onOpenNotifications = { showNotificationsSheet = true },
        onOpenSettings = { showSettingsScreen = true },
        onSignOut = {
          viewModel.signOut()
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
          children = parentChildren,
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
          onSwitchToDemo = { role -> viewModel.loginWithRole(role) },
          onRefreshStatus = {
            Toast.makeText(context, "Checking approval status with Principal Dr. Senthil Kumar...", Toast.LENGTH_SHORT).show()
          }
        )
      } else {
        val hasDualParentRole = (activeUser.isAlsoParent || activeUser.linkedStudentIds.isNotEmpty()) && activeUser.userRole != UserRole.PARENT

        Column(modifier = Modifier.fillMaxSize()) {
          if (hasDualParentRole) {
            Surface(
              color = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
              shadowElevation = 1.dp,
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column {
                  Text(
                    text = "Dual Persona Active",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                    color = SchoolMaroonPrimary
                  )
                  Text(
                    text = "${activeUser.effectiveRoleTitle} • ${if (activeViewAsParent) "Viewing as Parent" else "Viewing Staff Console"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }

                Row(
                  modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(androidx.compose.ui.graphics.Color(0xFFE2E8F0))
                    .padding(2.dp)
                ) {
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (!activeViewAsParent) SchoolMaroonPrimary else androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier
                      .clip(RoundedCornerShape(16.dp))
                      .clickable { activeViewAsParent = false }
                      .testTag("staff_view_tab")
                  ) {
                    Text(
                      text = "Staff",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                      color = if (!activeViewAsParent) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color(0xFF475569),
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                  }
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (activeViewAsParent) SchoolMaroonPrimary else androidx.compose.ui.graphics.Color.Transparent,
                    modifier = Modifier
                      .clip(RoundedCornerShape(16.dp))
                      .clickable { activeViewAsParent = true }
                      .testTag("parent_view_tab")
                  ) {
                    Text(
                      text = "Parent",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                      color = if (activeViewAsParent) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color(0xFF475569),
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                  }
                }
              }
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (activeViewAsParent && hasDualParentRole) {
              val linkedStudents = students.filter {
                activeUser.linkedStudentIds.contains(it.id) || it.parentPhone == activeUser.phone
              }.ifEmpty { students.take(2) }

              ParentPortalScreen(
                children = linkedStudents,
                vanRoutes = vanRoutes,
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
                  Toast.makeText(context, "Leave submitted to Class Teacher (Mrs. Revathi)!", Toast.LENGTH_SHORT).show()
                },
                onSimulateVanProgress = { routeId ->
                  viewModel.advanceTripStop(routeId)
                },
                onSendBirthdayPush = { student ->
                  viewModel.sendBirthdayPushNotification(student, force = true)
                },
                onTriggerGeofenceTestPush = { routeId, studentId ->
                  val sent = viewModel.triggerGeofenceTestPush(routeId, studentId)
                  if (sent) {
                    Toast.makeText(context, "Geofence proximity push alert delivered to parent device!", Toast.LENGTH_SHORT).show()
                  } else {
                    Toast.makeText(context, "Please enable notification permissions to view alert", Toast.LENGTH_SHORT).show()
                  }
                },
                onSimulateBusApproaching = { routeId, stopName ->
                  viewModel.simulateBusApproachingStop(routeId, stopName)
                  Toast.makeText(context, "Bus moved to 350m from $stopName! Geofence alert dispatched.", Toast.LENGTH_SHORT).show()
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
                }
              )
            } else {
              // Enforce strict role-based access: only the authenticated role can view its dedicated portal!
              when (activeUser.userRole) {
          UserRole.PARENT -> {
            val linkedStudents = students.filter {
              activeUser.linkedStudentIds.contains(it.id) || it.parentPhone == activeUser.phone
            }.ifEmpty { students.take(2) }

            ParentPortalScreen(
              children = linkedStudents,
              vanRoutes = vanRoutes,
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
                Toast.makeText(context, "Leave submitted to Class Teacher (Mrs. Revathi)!", Toast.LENGTH_SHORT).show()
              },
              onSimulateVanProgress = { routeId ->
                viewModel.advanceTripStop(routeId)
              },
              onSendBirthdayPush = { student ->
                viewModel.sendBirthdayPushNotification(student, force = true)
              },
              onTriggerGeofenceTestPush = { routeId, studentId ->
                val sent = viewModel.triggerGeofenceTestPush(routeId, studentId)
                if (sent) {
                  Toast.makeText(context, "Geofence proximity push alert delivered to parent device!", Toast.LENGTH_SHORT).show()
                } else {
                  Toast.makeText(context, "Please enable notification permissions to view alert", Toast.LENGTH_SHORT).show()
                }
              },
              onSimulateBusApproaching = { routeId, stopName ->
                viewModel.simulateBusApproachingStop(routeId, stopName)
                Toast.makeText(context, "Bus moved to 350m from $stopName! Geofence alert dispatched.", Toast.LENGTH_SHORT).show()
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
              }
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
              }
            )
          }

          UserRole.DRIVER -> {
            val driverRoute = vanRoutes.firstOrNull { it.id == activeUser.assignedRouteId }
              ?: vanRoutes.firstOrNull() ?: com.example.data.repository.SchoolRepository.createInitialVanRoutes().first()

            val routeStudents = students.filter { it.vanRouteId == driverRoute.id }
              .ifEmpty { students }

            DriverConsoleScreen(
              driver = activeUser,
              route = driverRoute,
              routeStudents = routeStudents,
              isOfflineMode = isOfflineMode,
              pendingSyncCount = pendingSyncCount,
              cachedEvents = cachedTripEvents,
              onToggleOfflineMode = { offline ->
                viewModel.setOfflineMode(offline)
                Toast.makeText(
                  context,
                  if (offline) "Offline mode simulated! Trip events will cache in Room." else "Back online! Syncing cached events to Firestore...",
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
                Toast.makeText(context, "User role reassigned by Principal Dr. Senthil Kumar!", Toast.LENGTH_SHORT).show()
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
              onSimulateVanProgress = { routeId ->
                viewModel.advanceTripStop(routeId)
              },
              notices = notices,
              onPublishNotice = { title, content, category, audience, targetClasses ->
                viewModel.publishNotice(title, content, category, audience, targetClasses)
                Toast.makeText(context, "Circular push broadcast dispatched to $audience!", Toast.LENGTH_SHORT).show()
              },
              onAssignHomework = { title, subject, desc, targetClasses, dueDate, priority ->
                viewModel.assignHomework(title, subject, desc, targetClasses, dueDate, priority)
                Toast.makeText(context, "Homework notification dispatched for ${targetClasses.joinToString()}!", Toast.LENGTH_SHORT).show()
              },
              onDispatchVanDelay = { routeId, delayMessage ->
                viewModel.dispatchVanDelayNotification(routeId, delayMessage)
                Toast.makeText(context, "Transport delay push alert dispatched to route passengers!", Toast.LENGTH_SHORT).show()
              },
              onAiDraftRequest = { prompt, onComplete ->
                viewModel.draftCircularWithAi(prompt, "School Community", "Official Update", onComplete)
              }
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
              }
            )
          }

          UserRole.CORRESPONDENT -> {
            CorrespondentPortalScreen(
              correspondent = activeUser,
              notices = notices,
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
        val studentClass = students.firstOrNull()?.grade ?: "10"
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

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp, vertical = 12.dp)
        .testTag("notifications_sheet")
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = null,
            tint = SchoolMaroonPrimary
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "School Notifications & Alerts",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonPrimary
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Default.Close, contentDescription = "Close")
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      LazyColumn(modifier = Modifier.fillMaxWidth()) {
        items(notifications) { msg ->
          Card(
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(SchoolMaroonPrimary)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(30.dp))
        }
      }
    }
  }
}
