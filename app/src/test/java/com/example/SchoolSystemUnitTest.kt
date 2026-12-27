package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AttendanceStatus
import com.example.data.model.ChildRegistrationData
import com.example.data.model.DigitalProgressReport
import com.example.data.model.ExamScheduleItem
import com.example.data.model.LeaveApplication
import com.example.data.model.LeaveStatus
import com.example.data.model.MessagePriority
import com.example.data.model.NoticeCategory
import com.example.data.model.TiruppurTransportLocations
import com.example.data.model.SchoolLanguageStrings
import com.example.data.model.Student
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SchoolSystemUnitTest {

  @Before
  fun clearPersistedRepositoryFiles() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.filesDir.listFiles()?.filter { it.name.startsWith("jmhss_") && it.name.endsWith(".json") }?.forEach {
      it.delete()
    }
  }

  @Test
  fun testInitialRepositoryStateHasZeroDemoData() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    assertNull("No user should be signed in initially", repository.currentUser.value)
    assertTrue("No pre-seeded users should exist", repository.allUsers.value.isEmpty())
    assertTrue("No pre-seeded students should exist", repository.students.value.isEmpty())
    assertTrue("No pre-seeded van routes should exist", repository.vanRoutes.value.isEmpty())
    assertTrue("No pre-seeded bus names should exist", repository.allActiveBusNames.value.isEmpty())
    assertTrue("No pre-seeded exam marks should exist", repository.examMarks.value.isEmpty())
    assertTrue("No pre-seeded notices should exist", repository.notices.value.isEmpty())
    assertTrue("No pre-seeded staff contacts should exist", repository.staffContacts.value.isEmpty())
    assertTrue("No pre-seeded leaves should exist", repository.leaves.value.isEmpty())
  }

  @Test
  fun testBirthdayDetection() {
    val student = Student(
      id = "stud-1",
      name = "Ananya R.",
      dob = "2010-10-27"
    )
    assertTrue("Birthday should match 10-27", student.isBirthdayToday("10-27"))
    assertFalse("Birthday should not match 10-28", student.isBirthdayToday("10-28"))
  }

  @Test
  fun testLeaveStateLifecycle() {
    val leave = LeaveApplication(
      id = "leave-test",
      studentId = "stud-1",
      studentName = "Student A",
      status = LeaveStatus.PENDING_TEACHER.name
    )
    assertEquals(LeaveStatus.PENDING_TEACHER, leave.leaveStatus)

    val teacherReviewed = leave.copy(
      status = LeaveStatus.PENDING_PRINCIPAL.name,
      teacherRemarks = "Recommended medical leave."
    )
    assertEquals(LeaveStatus.PENDING_PRINCIPAL, teacherReviewed.leaveStatus)

    val principalSanctioned = teacherReviewed.copy(
      status = LeaveStatus.APPROVED.name,
      principalRemarks = "Sanctioned."
    )
    assertEquals(LeaveStatus.APPROVED, principalSanctioned.leaveStatus)

    val declinedLeave = leave.copy(
      status = LeaveStatus.REJECTED.name,
      teacherRemarks = "Declined due to exams."
    )
    assertEquals(LeaveStatus.REJECTED, declinedLeave.leaveStatus)
  }

  @Test
  fun testRepositoryMultiTierLeaveWorkflow() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    repository.registerAccount(
      name = "Parent User",
      phone = "9842200011",
      email = "parent1@example.com",
      admissionNo = "202601",
      requestedRole = UserRole.PARENT,
      children = listOf(
        ChildRegistrationData(
          name = "Pranav S.",
          admissionNo = "202601",
          dob = "2012-04-12",
          grade = "9",
          section = "A",
          usesSchoolVan = false
        )
      )
    )
    val student = repository.students.value.first()

    repository.submitLeaveApplication(
      student = student,
      startDate = "01 Nov 2026",
      endDate = "02 Nov 2026",
      reason = "Family function"
    )

    val submitted = repository.leaves.value.firstOrNull { it.studentId == student.id && it.reason == "Family function" }
    assertNotNull("Submitted leave should exist", submitted)
    assertEquals(LeaveStatus.PENDING_TEACHER, submitted!!.leaveStatus)

    // Step 2: Teacher reviews and recommends
    repository.teacherReviewLeave(submitted.id, approved = true, remarks = "Recommended by Class Teacher")
    val teacherApproved = repository.leaves.value.first { it.id == submitted.id }
    assertEquals(LeaveStatus.PENDING_PRINCIPAL, teacherApproved.leaveStatus)
    assertEquals("Recommended by Class Teacher", teacherApproved.teacherRemarks)

    // Step 3: Principal sanctions
    repository.principalSanctionLeave(submitted.id, approved = true, remarks = "Sanctioned by Principal")
    val principalApproved = repository.leaves.value.first { it.id == submitted.id }
    assertEquals(LeaveStatus.APPROVED, principalApproved.leaveStatus)
    assertEquals("Sanctioned by Principal", principalApproved.principalRemarks)
  }

  @Test
  fun testVanTripLifecycleAndArrival() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val addedRoute = repository.addVanRoute(
      busName = "Van 4",
      vehicleNumber = "TN 39 AB 4589",
      driverName = "Selvam R.",
      driverPhone = "9842211122"
    )
    assertNotNull("Added route must not be null", addedRoute)
    val routeId = addedRoute!!.id

    repository.startTrip(routeId)
    val startedRoute = repository.vanRoutes.value.first { it.id == routeId }
    assertTrue("Route should be active", startedRoute.isActive)
    assertFalse("Route should not be arrived initially", startedRoute.isArrivedAtSchool)

    val boardingStudent = "Dharshan K."
    repository.toggleStudentBoarding(routeId, boardingStudent)
    val routeWithBoarded = repository.vanRoutes.value.first { it.id == routeId }
    assertTrue(routeWithBoarded.studentsOnBoard.contains(boardingStudent))

    repository.endTrip(routeId)
    val endedRoute = repository.vanRoutes.value.first { it.id == routeId }
    assertFalse("Route should be inactive after endTrip", endedRoute.isActive)
    assertTrue("Route should be arrived at school", endedRoute.isArrivedAtSchool)
  }

  @Test
  fun testExamMarkCalculation() {
    val subjects = mapOf(
      "Tamil" to 92,
      "English" to 88,
      "Mathematics" to 96,
      "Science" to 94,
      "Social Science" to 90
    )
    val total = subjects.values.sum()
    val max = subjects.size * 100
    val percentage = (total.toFloat() / max) * 100f

    assertEquals(460, total)
    assertEquals(500, max)
    assertEquals(92.0f, percentage, 0.01f)

    val grade = when {
      percentage >= 90f -> "A+"
      percentage >= 80f -> "A"
      else -> "B"
    }
    assertEquals("A+", grade)
  }

  @Test
  fun testUserRolesDisplay() {
    assertEquals("Parent", UserRole.PARENT.displayName)
    assertEquals("Teacher", UserRole.TEACHER.displayName)
    assertEquals("School Van Driver", UserRole.DRIVER.displayName)
    assertEquals("Principal", UserRole.PRINCIPAL.displayName)
    assertEquals("School Office Staff", UserRole.MANAGEMENT.displayName)
    assertEquals("School Correspondent", UserRole.CORRESPONDENT.displayName)
  }

  @Test
  fun testBirthdayNotificationHelperIdentification() {
    val students = listOf(
      Student(id = "s1", name = "A", dob = "2010-05-15"),
      Student(id = "s2", name = "B", dob = "2011-10-28"),
      Student(id = "s3", name = "C", dob = "2012-01-01")
    )

    val birthdayStudents = com.example.service.BirthdayNotificationHelper.identifyBirthdaysForToday(
      students = students,
      customDateMmDd = "10-28"
    )

    assertEquals(1, birthdayStudents.size)
    assertEquals("B", birthdayStudents.first().name)
  }

  @Test
  fun testRepositoryBirthdayTriggerDispatchesNotification() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

    val repository = SchoolRepository(app)
    val todayMmDd = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
    val dobForToday = "2012-$todayMmDd"

    repository.registerAccount(
      name = "Lakshmi P.",
      phone = "9842233110",
      email = "",
      admissionNo = "202609",
      requestedRole = UserRole.PARENT,
      children = listOf(
        ChildRegistrationData(
          name = "Harish P.",
          admissionNo = "202609",
          dob = dobForToday,
          grade = "8",
          section = "A"
        )
      )
    )
    val student = repository.students.value.first()

    val dispatched = repository.checkAndSendBirthdayNotification(studentId = student.id, forceResend = true)
    assertTrue("Should dispatch birthday push notification", dispatched)

    val latestNotification = repository.notifications.value.first()
    assertTrue(
      "Notification list should reflect birthday push",
      latestNotification.contains("Birthday Push Sent") || latestNotification.contains("Harish P.")
    )
  }

  @Test
  fun testStudentAgeTurningCalculation() {
    val student = Student(
      id = "s-test",
      name = "Harish",
      dob = "2010-05-18"
    )
    assertTrue("Student age should be calculated correctly", student.ageTurning >= 14)
  }

  @Test
  fun testStudentBirthdayBackgroundServiceTrigger() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

    com.example.service.BirthdayNotificationHelper.ensureNotificationChannel(app)
    val notificationManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val channel = notificationManager.getNotificationChannel(com.example.service.BirthdayNotificationHelper.CHANNEL_ID)
    assertNotNull("Birthday notification channel must exist", channel)

    val todayMmDd = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date())
    val birthdayStudent = Student(
      id = "bday-1",
      name = "Divya K.",
      grade = "5",
      section = "A",
      dob = "2015-$todayMmDd",
      parentName = "Karthik M."
    )

    com.example.service.StudentBirthdayBackgroundService.triggerImmediateCheck(
      context = app,
      force = true,
      students = listOf(birthdayStudent)
    )

    val shadowNotificationManager = org.robolectric.Shadows.shadowOf(notificationManager)
    val notifications = shadowNotificationManager.allNotifications
    assertTrue("At least one birthday push notification should be posted", notifications.isNotEmpty())
  }

  @Test
  fun testParentRegistrationWithMultipleChildrenAndVanName() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val vanRoute = repository.addVanRoute("Van 1A", "TN 39 BZ 1001", "Muthu K.", "9842244556")
    assertNotNull(vanRoute)

    val children = listOf(
      ChildRegistrationData(
        name = "Aarav Kumar",
        admissionNo = "20249001",
        dob = "2011-03-22",
        grade = "9",
        section = "A",
        usesSchoolVan = true,
        vanName = "Van 1A"
      ),
      ChildRegistrationData(
        name = "Diya Kumar",
        admissionNo = "20249002",
        dob = "2015-07-14",
        grade = "5",
        section = "B",
        usesSchoolVan = false,
        vanName = ""
      )
    )

    val success = repository.registerAccount(
      name = "Suresh Kumar",
      phone = "+91 98888 12345",
      email = "suresh.kumar@gmail.com",
      admissionNo = "20249001",
      requestedRole = UserRole.PARENT,
      language = AppLanguage.TAMIL,
      children = children
    )

    assertTrue("Parent registration should succeed", success)
    val user = repository.currentUser.value
    assertNotNull("Current user should be populated", user)
    assertEquals(UserRole.PARENT, user!!.userRole)
    assertEquals("ta", user.language)
    assertEquals(2, user.linkedStudentIds.size)

    val createdStudents = repository.students.value.filter { user.linkedStudentIds.contains(it.id) }
    assertEquals(2, createdStudents.size)

    val childWithVan = createdStudents.first { it.name == "Aarav Kumar" }
    assertEquals(vanRoute!!.id, childWithVan.vanRouteId)
    assertEquals("Van 1A", childWithVan.vanName)
    assertTrue(childWithVan.usesSchoolVan)
    assertEquals("2011-03-22", childWithVan.dob)

    val childWithoutVan = createdStudents.first { it.name == "Diya Kumar" }
    assertFalse("Child 2 should have usesSchoolVan = false", childWithoutVan.usesSchoolVan)
    assertTrue("Child 2 should have empty vanRouteId for private transport", childWithoutVan.vanRouteId.isEmpty())
    assertTrue(childWithoutVan.vanName.isEmpty())
    assertEquals("2015-07-14", childWithoutVan.dob)
  }

  @Test
  fun testDriverRegistrationWithCustomVanName() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val customVan = "Van 07 - TN 39 CE 9900"
    val success = repository.registerAccount(
      name = "Velumani S.",
      phone = "+91 97777 55555",
      email = "velumani.driver@jmhss.edu.in",
      admissionNo = "",
      requestedRole = UserRole.DRIVER,
      driverVanDetails = customVan
    )

    assertTrue("Driver registration should succeed", success)
    val driverUser = repository.currentUser.value
    assertNotNull(driverUser)
    assertEquals(UserRole.DRIVER, driverUser!!.userRole)

    val assignedRoute = repository.vanRoutes.value.firstOrNull { it.id == driverUser.assignedRouteId }
    assertNotNull("Driver route should be registered", assignedRoute)
    assertEquals(customVan, assignedRoute!!.busName)
    assertEquals("Velumani S.", assignedRoute.driverName)
    assertTrue(repository.allActiveBusNames.value.contains(customVan))
  }

  @Test
  fun testLanguageSelectionAndLocalizedStrings() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    repository.setLanguage(AppLanguage.TAMIL)
    assertEquals(AppLanguage.TAMIL, repository.currentLanguage.value)
    assertEquals("ஜெயந்தி மெட்ரிக் மேல்நிலைப் பள்ளி", SchoolLanguageStrings.appTitle(AppLanguage.TAMIL))

    repository.setLanguage(AppLanguage.HINDI)
    assertEquals(AppLanguage.HINDI, repository.currentLanguage.value)
    assertEquals("जयंती मैट्रिक उच्च माध्यमिक विद्यालय", SchoolLanguageStrings.appTitle(AppLanguage.HINDI))

    repository.setLanguage(AppLanguage.ENGLISH)
    assertEquals(AppLanguage.ENGLISH, repository.currentLanguage.value)
    assertEquals("Jayanthi Matric Hr. Sec. School", SchoolLanguageStrings.appTitle(AppLanguage.ENGLISH))
  }

  @Test
  fun testGeofenceDistanceCalculationAndRadiusDetection() {
    val (arulpuramLat, arulpuramLng) = TiruppurTransportLocations.getCoordinatesForStop("Arulpuram Bus Stop")

    val nearbyLat = arulpuramLat + 0.0022
    val nearbyLng = arulpuramLng + 0.0015
    val distanceNearby = com.example.service.BusGeofenceNotificationHelper.calculateDistanceMeters(
      nearbyLat, nearbyLng, arulpuramLat, arulpuramLng
    )
    assertTrue("Distance should be around 200-450 meters", distanceNearby in 150f..480f)
    assertTrue(
      "Should be detected inside 500m geofence",
      com.example.service.BusGeofenceNotificationHelper.isInsideGeofence(nearbyLat, nearbyLng, arulpuramLat, arulpuramLng, 500.0)
    )

    val (campusLat, campusLng) = TiruppurTransportLocations.getCoordinatesForStop("Tiruppur Old Bus Stand")
    val distanceFar = com.example.service.BusGeofenceNotificationHelper.calculateDistanceMeters(
      campusLat, campusLng, arulpuramLat, arulpuramLng
    )
    assertTrue("Distance should be > 1000m", distanceFar > 1000f)
    assertFalse(
      "Should not be inside 500m geofence",
      com.example.service.BusGeofenceNotificationHelper.isInsideGeofence(campusLat, campusLng, arulpuramLat, arulpuramLng, 500.0)
    )
  }

  @Test
  fun testBusGeofencePushNotificationDispatch() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

    val notificationManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val shadowNotificationManager = org.robolectric.Shadows.shadowOf(notificationManager)

    val dispatched = com.example.service.BusGeofenceNotificationHelper.sendBusGeofencePushNotification(
      context = app,
      routeNumber = "Van 04",
      vehicleNumber = "TN 39 BD 4589",
      stopName = "Arulpuram Bus Stop",
      studentName = "Arjun M.",
      distanceMeters = 380f,
      tripId = "test-trip-1",
      studentId = "stud-1",
      forceResend = true
    )

    assertTrue("Geofence notification should be posted", dispatched)

    val channel = notificationManager.getNotificationChannel(com.example.service.BusGeofenceNotificationHelper.CHANNEL_ID)
    assertNotNull("Notification channel should exist", channel)
    assertEquals(android.app.NotificationManager.IMPORTANCE_HIGH, channel.importance)

    val notifications = shadowNotificationManager.allNotifications
    assertTrue("At least one notification should be present", notifications.isNotEmpty())
    val geofenceNotif = notifications.last()
    val shadowNotif = org.robolectric.Shadows.shadowOf(geofenceNotif)
    val title = shadowNotif.contentTitle.toString()
    assertTrue("Notification title should mention Van 04", title.contains("Van 04"))
  }

  @Test
  fun testRoomTripEventDaoInsertAndSync() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val inMemoryDb = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.SchoolDatabase::class.java
    ).allowMainThreadQueries().build()
    val dao = inMemoryDb.tripEventDao()

    val event1 = com.example.data.local.CachedTripEvent(
      id = "event-1",
      eventType = "START_TRIP",
      routeId = "route-van4",
      routeNumber = "Van 04",
      vehicleNumber = "TN 39 BD 4589",
      driverName = "Selvam R.",
      stopName = "Arulpuram Bus Stop",
      isSynced = false
    )
    val event2 = com.example.data.local.CachedTripEvent(
      id = "event-2",
      eventType = "END_TRIP",
      routeId = "route-van4",
      routeNumber = "Van 04",
      vehicleNumber = "TN 39 BD 4589",
      driverName = "Selvam R.",
      stopName = "JMHSS Campus",
      isSynced = false
    )

    dao.insertEvent(event1)
    dao.insertEvent(event2)

    val unsynced = dao.getUnsyncedEvents()
    assertEquals(2, unsynced.size)

    dao.markEventSynced("event-1")
    val remainingUnsynced = dao.getUnsyncedEvents()
    assertEquals(1, remainingUnsynced.size)
    assertEquals("event-2", remainingUnsynced.first().id)

    inMemoryDb.close()
  }

  @Test
  fun testOfflineTripCachingAndOnlineSyncWorkflow() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)
    val route = repository.addVanRoute("Van 04", "TN 39 BD 4589", "Selvam R.", "9842211122")!!

    repository.tripEventDao.clearAll()

    repository.setOfflineMode(true)
    assertTrue("Repository should report offline mode", repository.isOfflineMode.value)

    repository.startTrip(route.id)
    kotlinx.coroutines.delay(150)

    val unsyncedAfterStart = repository.tripEventDao.getUnsyncedEvents()
    assertTrue("Should have cached offline start trip event in Room", unsyncedAfterStart.isNotEmpty())
    val startEvent = unsyncedAfterStart.firstOrNull { it.eventType == "START_TRIP" }
    assertNotNull("Start trip event should be in Room database", startEvent)
    assertFalse("Event should be unsynced while offline", startEvent!!.isSynced)

    repository.advanceTripStop(route.id)
    kotlinx.coroutines.delay(150)

    repository.endTrip(route.id)
    kotlinx.coroutines.delay(150)

    val unsyncedEvents = repository.tripEventDao.getUnsyncedEvents()
    assertTrue("Multiple events should be queued offline", unsyncedEvents.size >= 2)

    repository.setOfflineMode(false)
    assertFalse(repository.isOfflineMode.value)

    repository.syncPendingOfflineEvents()
    kotlinx.coroutines.delay(250)

    val remainingAfterSync = repository.tripEventDao.getUnsyncedEvents()
    assertEquals("All events should be marked synced once back online", 0, remainingAfterSync.size)
  }

  @Test
  fun testMultiChildRegistrationIncludingKindergartenAndTransportModes() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)
    repository.addVanRoute("Van 101", "TN 39 XX 1010", "Driver K", "9842201010")

    val registered = repository.registerAccount(
      name = "Soundararajan V.",
      phone = "9842233445",
      email = "soundar.parent@gmail.com",
      admissionNo = "20248899",
      requestedRole = UserRole.PARENT,
      assignedClass = "",
      language = AppLanguage.TAMIL,
      children = listOf(
        ChildRegistrationData(
          name = "Diya S.",
          admissionNo = "20243001",
          dob = "2022-03-21",
          grade = "Pre-KG",
          section = "A",
          gender = "Female",
          usesSchoolVan = true,
          vanName = "Van 101"
        ),
        ChildRegistrationData(
          name = "Meera S.",
          admissionNo = "20243002",
          dob = "2021-11-14",
          grade = "LKG",
          section = "A",
          gender = "Female",
          usesSchoolVan = false,
          vanName = ""
        ),
        ChildRegistrationData(
          name = "Siddharth S.",
          admissionNo = "20243003",
          dob = "2020-08-09",
          grade = "UKG",
          section = "B",
          gender = "Male",
          usesSchoolVan = true,
          vanName = "Van 101"
        ),
        ChildRegistrationData(
          name = "Kavya S.",
          admissionNo = "20243004",
          dob = "2019-02-12",
          grade = "1",
          section = "B",
          gender = "Female",
          usesSchoolVan = false,
          vanName = ""
        ),
        ChildRegistrationData(
          name = "Ganesh S.",
          admissionNo = "20243005",
          dob = "2010-05-25",
          grade = "12",
          section = "A",
          gender = "Male",
          usesSchoolVan = true,
          vanName = "Van 101"
        )
      )
    )

    assertTrue("Parent registration with 5 children should succeed", registered)
    val regUser = repository.currentUser.value!!
    assertEquals(5, regUser.linkedStudentIds.size)

    val registeredStudents = repository.students.value.filter { regUser.linkedStudentIds.contains(it.id) }
    assertEquals(5, registeredStudents.size)

    val preKg = registeredStudents.first { it.admissionNo == "20243001" }
    assertEquals("Pre-Kindergarten", preKg.gradeLevel)
    assertTrue(preKg.usesSchoolVan)

    val lkg = registeredStudents.first { it.admissionNo == "20243002" }
    assertEquals("Lower Kindergarten (LKG)", lkg.gradeLevel)
    assertFalse(lkg.usesSchoolVan)
    assertTrue(lkg.vanRouteId.isBlank())

    val g12 = registeredStudents.first { it.admissionNo == "20243005" }
    assertEquals("Grade 12", g12.gradeLevel)
    assertTrue(g12.isBoy)
  }

  @Test
  fun testRealLifeRoleFeatureMatrix() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val van = repository.addVanRoute("Bus 2B", "TN 39 ZZ 2222", "Driver B", "9842202222")!!
    repository.registerAccount(
      name = "Parent Two",
      phone = "9842209999",
      email = "parent2@example.com",
      admissionNo = "202655",
      requestedRole = UserRole.PARENT,
      children = listOf(
        ChildRegistrationData(
          name = "Karthik M.",
          admissionNo = "202655",
          dob = "2009-02-10",
          grade = "12",
          section = "A",
          usesSchoolVan = true,
          vanName = "Bus 2B"
        )
      )
    )
    val pendingParent = repository.allUsers.value.first { it.phone == "9842209999" }
    assertEquals(AccountStatus.PENDING, pendingParent.accountStatus)
    repository.approveRegistration(pendingParent.id)
    assertEquals(AccountStatus.APPROVED, repository.allUsers.value.first { it.id == pendingParent.id }.accountStatus)

    val student = repository.students.value.first { it.admissionNo == "202655" }

    // Attendance marking
    repository.markAttendance(student.id, AttendanceStatus.ABSENT, "Sick leave")
    assertFalse(repository.students.value.first { it.id == student.id }.isPresentToday)
    repository.markAttendance(student.id, AttendanceStatus.PRESENT, "")
    assertTrue(repository.students.value.first { it.id == student.id }.isPresentToday)

    // Multi-tier leave workflow
    repository.submitLeaveApplication(student, "10 Nov 2026", "11 Nov 2026", "Practical Prep")
    val submittedLeave = repository.leaves.value.first()
    repository.teacherReviewLeave(submittedLeave.id, true, "Recommended")
    assertEquals(LeaveStatus.PENDING_PRINCIPAL, repository.leaves.value.first { it.id == submittedLeave.id }.leaveStatus)
    repository.principalSanctionLeave(submittedLeave.id, true, "Sanctioned")
    assertEquals(LeaveStatus.APPROVED, repository.leaves.value.first { it.id == submittedLeave.id }.leaveStatus)

    // Driver trip controls
    repository.startTrip(van.id)
    assertTrue(repository.vanRoutes.value.first { it.id == van.id }.isActive)
    repository.toggleStudentBoarding(van.id, student.name)
    assertTrue(repository.vanRoutes.value.first { it.id == van.id }.studentsOnBoard.contains(student.name))
    repository.endTrip(van.id)
    assertFalse(repository.vanRoutes.value.first { it.id == van.id }.isActive)

    // Notice publishing
    repository.publishNotice(
      title = "Annual Sports Day 2026",
      content = "All parents and students are invited.",
      category = NoticeCategory.EVENT,
      targetAudience = "ALL",
      eventDate = "25 Nov 2026"
    )
    assertEquals("Annual Sports Day 2026", repository.notices.value.first().title)
  }

  @Test
  fun testRegistrationWithOptionalEmailAndLoginViaPhone() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val registered = repository.registerAccount(
      name = "Kavitha R.",
      phone = "9842199887",
      email = "",
      admissionNo = "20249988",
      requestedRole = UserRole.PARENT,
      language = AppLanguage.TAMIL,
      children = listOf(
        ChildRegistrationData(
          name = "Dhanush K.",
          admissionNo = "20249988",
          dob = "2013-05-10",
          grade = "7",
          section = "A",
          gender = "Male",
          usesSchoolVan = false
        )
      )
    )

    assertTrue("Registration without email should succeed", registered)
    val user = repository.currentUser.value!!
    assertEquals("Kavitha R.", user.name)
    assertEquals("", user.email)

    assertTrue(repository.loginWithIdentifier("9842199887", UserRole.PARENT))
    assertEquals("Kavitha R.", repository.currentUser.value?.name)

    assertTrue(repository.loginWithIdentifier("20249988", UserRole.PARENT))
    assertTrue(repository.loginWithIdentifier("Kavitha R.", UserRole.PARENT))
  }

  @Test
  fun testTeacherRegistrationWithClassTeacherAndMultiSubjectClasses() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val registered = repository.registerAccount(
      name = "Faculty Physics",
      phone = "9842112345",
      email = "physics@jmhss.edu.in",
      admissionNo = "",
      requestedRole = UserRole.TEACHER,
      assignedClass = "11-A",
      language = AppLanguage.ENGLISH,
      classTeacherFor = "11-A",
      subjectSpecialization = "Physics",
      subjectClasses = listOf("10-A", "10-B", "11-A", "11-B", "12-A"),
      classSubjectsMap = mapOf("10-A" to "Physics", "11-A" to "Physics")
    )

    assertTrue(registered)
    val teacherUser = repository.currentUser.value!!
    assertEquals("11-A", teacherUser.classTeacherFor)
    assertEquals("Physics", teacherUser.subjectSpecialization)
    assertEquals(5, teacherUser.allTeachingClasses.size)
  }

  @Test
  fun testPrincipalCanChangeUserRoleAndClassAssignments() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    repository.registerAccount(
      name = "Faculty Maths",
      phone = "9443211223",
      email = "maths@jmhss.edu.in",
      admissionNo = "2001",
      requestedRole = UserRole.TEACHER,
      classTeacherFor = "10-A",
      subjectSpecialization = "Mathematics"
    )
    val teacherUser = repository.allUsers.value.first { it.userRole == UserRole.TEACHER }

    repository.updateUserRole(
      userId = teacherUser.id,
      newRole = UserRole.MANAGEMENT,
      classTeacherFor = "",
      subjectSpecialization = "School Administration",
      subjectClasses = emptyList(),
      assignedRouteId = ""
    )

    val updatedUser = repository.allUsers.value.first { it.id == teacherUser.id }
    assertEquals(UserRole.MANAGEMENT, updatedUser.userRole)
    assertEquals("School Office Staff", updatedUser.userRole.displayName)
    assertEquals("School Administration", updatedUser.subjectSpecialization)
  }

  @Test
  fun testDigitalProgressReportGenerationWithQualitativeFeedback() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val report = DigitalProgressReport(
      id = "rep-test-1",
      studentId = "stud-1",
      studentName = "Student One",
      grade = "10",
      section = "A",
      term = "Term 1 Assessment 2026",
      percentage = 93.6f,
      gradeLetter = "A+",
      qualitativeFeedback = "Strong analytical skills and active classroom participation.",
      academicStrengths = "Problem solving in Mathematics",
      areasForImprovement = "Essay structuring in English",
      subjectMarks = mapOf("Tamil" to 92, "English" to 88, "Mathematics" to 99, "Science" to 97, "Social Science" to 92),
      teacherName = "Class Teacher",
      reportDate = "30 Oct 2026"
    )

    repository.generateProgressReport(report)
    val savedReport = repository.progressReports.value.firstOrNull { it.id == "rep-test-1" }
    assertNotNull(savedReport)
    assertEquals(93.6f, savedReport!!.percentage, 0.01f)
    assertEquals("A+", savedReport.gradeLetter)
    assertEquals(99, savedReport.subjectMarks["Mathematics"])
  }

  @Test
  fun testInternalGradeAnnouncementPublishingWithPriorities() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    repository.publishGradeAnnouncement(
      title = "Urgent: Hall Ticket Verification",
      message = "Grade 10 students please verify hall tickets tomorrow.",
      targetGrade = "10",
      targetSection = "ALL",
      priority = MessagePriority.URGENT,
      senderName = "Administrative Office",
      senderRole = UserRole.MANAGEMENT
    )

    val latestAnnouncement = repository.gradeAnnouncements.value.first()
    assertEquals("Urgent: Hall Ticket Verification", latestAnnouncement.title)
    assertEquals("10", latestAnnouncement.targetGrade)
    assertEquals(MessagePriority.URGENT, latestAnnouncement.messagePriority)
  }

  @Test
  fun testExamScheduleRetrievalAndAddition() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val newSchedule = ExamScheduleItem(
      id = "sched-unit-test",
      examTitle = "Revision Test II",
      grade = "10",
      subject = "Computer Science",
      examDate = "22 Dec 2026",
      sessionTime = "10:00 AM - 01:00 PM",
      roomNumber = "Computer Lab 1",
      syllabusScope = "Python Basics and Functions"
    )

    repository.addExamSchedule(newSchedule)
    val savedSchedule = repository.examSchedules.value.firstOrNull { it.id == "sched-unit-test" }
    assertNotNull(savedSchedule)
    assertEquals("Computer Science", savedSchedule!!.subject)
  }

  @Test
  fun testStaffContactsBuiltWhenStaffRegisterAndApproved() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    assertTrue("Staff contacts should start empty", repository.staffContacts.value.isEmpty())

    repository.registerAccount(
      name = "Principal Head",
      phone = "9842200001",
      email = "principal@jayanthimatric.edu.in",
      admissionNo = "",
      requestedRole = UserRole.PRINCIPAL
    )
    repository.registerAccount(
      name = "Teacher One",
      phone = "9842200002",
      email = "teacher1@jayanthimatric.edu.in",
      admissionNo = "",
      requestedRole = UserRole.TEACHER,
      classTeacherFor = "10-A",
      subjectSpecialization = "Mathematics",
      subjectClasses = listOf("10-A"),
      classSubjectsMap = mapOf("10-A" to "Mathematics")
    )

    val contacts = repository.staffContacts.value
    assertEquals(2, contacts.size)
    assertNotNull(contacts.firstOrNull { it.role == UserRole.PRINCIPAL })
    assertNotNull(contacts.firstOrNull { it.role == UserRole.TEACHER && it.designation.contains("Class Teacher") })
  }

  @Test
  fun testSinglePrincipalAndCorrespondentConstraint() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val p1Success = repository.registerAccount(
      name = "Principal Primary",
      phone = "+91 98400 99881",
      email = "principal@jmhss.edu.in",
      admissionNo = "01",
      requestedRole = UserRole.PRINCIPAL
    )
    assertTrue("First Principal registration must succeed", p1Success)
    assertEquals(AccountStatus.APPROVED, repository.allUsers.value.first { it.userRole == UserRole.PRINCIPAL }.accountStatus)

    val p2Success = repository.registerAccount(
      name = "Second Principal",
      phone = "+91 99999 00000",
      email = "second.principal@gmail.com",
      admissionNo = "02",
      requestedRole = UserRole.PRINCIPAL
    )
    assertFalse("Second Principal registration must be strictly rejected", p2Success)

    val c1Success = repository.registerAccount(
      name = "Correspondent Primary",
      phone = "+91 94432 00001",
      email = "correspondent@jmhss.edu.in",
      admissionNo = "03",
      requestedRole = UserRole.CORRESPONDENT
    )
    assertTrue("First Correspondent registration must succeed", c1Success)
    assertEquals(AccountStatus.APPROVED, repository.allUsers.value.first { it.userRole == UserRole.CORRESPONDENT }.accountStatus)

    val c2Success = repository.registerAccount(
      name = "Second Correspondent",
      phone = "+91 99999 11111",
      email = "second.corr@gmail.com",
      admissionNo = "04",
      requestedRole = UserRole.CORRESPONDENT
    )
    assertFalse("Second Correspondent registration must be strictly rejected", c2Success)
  }

  @Test
  fun testKindergartenGradeModels() {
    val preKg = Student(id = "pkg-1", name = "Diya", grade = "Pre-KG")
    assertEquals("Pre-Kindergarten", preKg.gradeLevel)

    val lkg = Student(id = "lkg-1", name = "Aarav", grade = "LKG")
    assertEquals("Lower Kindergarten (LKG)", lkg.gradeLevel)

    val ukg = Student(id = "ukg-1", name = "Kavya", grade = "UKG")
    assertEquals("Upper Kindergarten (UKG)", ukg.gradeLevel)

    val std10 = Student(id = "std-10", name = "Kavin", grade = "10")
    assertEquals("Grade 10", std10.gradeLevel)
  }

  @Test
  fun testTeacherHomeworkAndCircularMultiClassAssignment() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    repository.assignHomework(
      title = "Science Model Preparation",
      subject = "Science",
      description = "Prepare solar system chart with labels",
      targetClasses = listOf("LKG", "UKG", "10-A"),
      dueDate = "2026-11-10",
      priority = "HIGH",
      aiAssistance = ""
    )

    val createdHw = repository.homework.value.firstOrNull { it.title == "Science Model Preparation" }
    assertNotNull(createdHw)
    assertTrue(createdHw!!.isForClass("LKG"))
    assertTrue(createdHw.isForClass("UKG"))
    assertTrue(createdHw.isForClass("10-A"))
    assertFalse(createdHw.isForClass("5-B"))

    repository.deleteHomework(createdHw.id)
    assertFalse(repository.homework.value.any { it.id == createdHw.id })
  }

  @Test
  fun testDriverLoginCollectsBusNameIntoParentQuickSelect() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    repository.registerAccount(
      name = "Shanmugam Driver",
      phone = "9789033445",
      email = "shanmugam.driver@jmhss.edu.in",
      admissionNo = "",
      requestedRole = UserRole.DRIVER,
      driverVanDetails = "Van 04"
    )
    val driver = repository.allUsers.value.first { it.userRole == UserRole.DRIVER && it.phone == "9789033445" }
    val customBusName = "Bus 99 - Arulpuram Special"
    val loggedIn = repository.loginWithIdentifier(driver.phone, UserRole.DRIVER, enteredBusName = customBusName)

    assertTrue("Driver login should succeed", loggedIn)
    assertTrue(
      "Entered bus name should be collected into allActiveBusNames for Parent Quick Select",
      repository.allActiveBusNames.value.contains(customBusName)
    )
    assertEquals(customBusName, repository.currentUser.value?.vanName)
  }

  @Test
  fun testPrincipalRenameBusUpdatesRouteAndQuickSelect() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val firstRoute = repository.addVanRoute("Van 01", "TN 39 AA 1111", "Driver A", "9842211111")!!
    val renamed = repository.updateBusNameByPrincipal(firstRoute.id, "Van 10 - Tiruppur Express")
    assertTrue("Principal should be able to rename bus", renamed)

    val updatedRoute = repository.vanRoutes.value.first { it.id == firstRoute.id }
    assertEquals("Van 10 - Tiruppur Express", updatedRoute.busName)
    assertTrue(repository.allActiveBusNames.value.contains("Van 10 - Tiruppur Express"))
  }

  @Test
  fun testParentChangeBusAndPrivacyGateEligibility() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)
    val vanRoute = repository.addVanRoute("Van 02", "TN 39 BB 2222", "Driver B", "9842222222")!!

    repository.registerAccount(
      name = "Parent Privacy",
      phone = "9842288888",
      email = "",
      admissionNo = "202699",
      requestedRole = UserRole.PARENT,
      children = listOf(
        ChildRegistrationData(
          name = "Child A",
          admissionNo = "202699",
          dob = "2014-01-01",
          grade = "6",
          section = "A",
          usesSchoolVan = true,
          vanName = "Van 02"
        )
      )
    )
    val student = repository.students.value.first()

    val switchedPrivate = repository.updateStudentTransport(student.id, usesVan = false, newVanName = "", newStop = "")
    assertTrue(switchedPrivate)
    val privateStudent = repository.students.value.first { it.id == student.id }
    assertFalse("Private student must NOT have usesSchoolVan enabled", privateStudent.usesSchoolVan)
    assertTrue("Private student must have blank vanRouteId", privateStudent.vanRouteId.isBlank())

    val switchedVan = repository.updateStudentTransport(student.id, usesVan = true, newVanName = "Van 02", newStop = "Arulpuram Bus Stop")
    assertTrue(switchedVan)
    val vanStudent = repository.students.value.first { it.id == student.id }
    assertTrue("Enrolled bus rider should have usesSchoolVan enabled", vanStudent.usesSchoolVan)
    assertEquals(vanRoute.id, vanStudent.vanRouteId)
    assertEquals("Van 02", vanStudent.vanName)
  }

  @Test
  fun testIndiaDatabaseRegionClosestToTiruppur() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    assertTrue(
      "Database region should be asia-south1 (Mumbai/South India nearest Tiruppur)",
      repository.databaseRegion.contains("asia-south1") && repository.databaseRegion.contains("Tiruppur")
    )
  }

  @Test
  fun testTeacherMultiSubjectRegistrationAndContactDirectory() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val classSubjects = mapOf("10-A" to "Mathematics", "9-B" to "Physics", "8-A" to "Computer Science")
    val ok = repository.registerAccount(
      name = "Prof. K. Sundararajan",
      phone = "9842211229",
      email = "sundar@jayanthimatric.edu.in",
      admissionNo = "",
      requestedRole = UserRole.TEACHER,
      classTeacherFor = "10-A",
      subjectSpecialization = "Mathematics",
      subjectClasses = listOf("10-A", "9-B", "8-A"),
      classSubjectsMap = classSubjects
    )
    assertTrue("Teacher registration should succeed", ok)

    val teacher = repository.allUsers.value.first { it.name == "Prof. K. Sundararajan" }
    assertEquals("Physics", teacher.classSubjectsMap["9-B"])
    assertEquals("Computer Science", teacher.classSubjectsMap["8-A"])

    val staffEntry = repository.staffContacts.value.firstOrNull { it.name == "Prof. K. Sundararajan" }
    assertNotNull("Teacher should be added to staffContacts directory for parent visibility", staffEntry)
    assertTrue(staffEntry!!.subjects.contains("10-A: Mathematics"))
    assertTrue(staffEntry.subjects.contains("9-B: Physics"))
  }

  @Test
  fun testSettingsTransportUpdateTogglesUsesSchoolVanCorrectly() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)
    val route = repository.addVanRoute("Van 04", "TN 39 DD 4444", "Driver D", "9842244444")!!

    repository.registerAccount(
      name = "Parent Settings",
      phone = "9842266666",
      email = "",
      admissionNo = "202677",
      requestedRole = UserRole.PARENT,
      children = listOf(
        ChildRegistrationData(
          name = "Child Settings",
          admissionNo = "202677",
          dob = "2013-02-02",
          grade = "7",
          section = "A",
          usesSchoolVan = true,
          vanName = "Van 04"
        )
      )
    )
    val student = repository.students.value.first()

    val disabled = repository.updateStudentTransport(student.id, usesSchoolVan = false, vanName = "")
    assertTrue(disabled)
    val privateStudent = repository.students.value.first { it.id == student.id }
    assertFalse(privateStudent.usesSchoolVan)
    assertTrue(privateStudent.vanRouteId.isBlank())
    assertTrue(privateStudent.vanName.isBlank())

    val enabled = repository.updateStudentTransport(student.id, usesSchoolVan = true, vanName = "Van 04")
    assertTrue(enabled)
    val busStudent = repository.students.value.first { it.id == student.id }
    assertTrue(busStudent.usesSchoolVan)
    assertEquals(route.id, busStudent.vanRouteId)
    assertEquals("Van 04", busStudent.vanName)
  }

  @Test
  fun testLiveDriverGpsUpdatesCoordinatesAndPreservesStopIndex() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)
    val initialRoute = repository.addVanRoute("Van 04", "TN 39 DD 4444", "Driver D", "9842244444")!!
    val originalStopIdx = initialRoute.currentStopIndex

    val newLat = 11.0545
    val newLng = 77.3482
    repository.updateTripLocation(initialRoute.id, newLat, newLng, speed = 38, stopIndex = -1)

    val updated = repository.vanRoutes.value.first { it.id == initialRoute.id }
    assertEquals(newLat, updated.currentLat, 0.0001)
    assertEquals(newLng, updated.currentLng, 0.0001)
    assertEquals(38, updated.speedKmh)
    assertEquals(originalStopIdx, updated.currentStopIndex)
  }

  @Test
  fun testAttendanceMarkingUpdatesMonthlyPercentageAndDispatchesPush() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    repository.registerAccount(
      name = "Parent Att",
      phone = "9842233333",
      email = "",
      admissionNo = "202633",
      requestedRole = UserRole.PARENT,
      children = listOf(
        ChildRegistrationData(
          name = "Student Att",
          admissionNo = "202633",
          dob = "2012-03-03",
          grade = "8",
          section = "A"
        )
      )
    )
    val student = repository.students.value.first()
    repository.markAttendance(student.id, AttendanceStatus.ABSENT, "Medical appointment")

    val updatedStudent = repository.students.value.first { it.id == student.id }
    assertFalse("Marking ABSENT should update isPresentToday to false", updatedStudent.isPresentToday)
    val computedPct = repository.computeMonthlyAttendancePercentage(student.id)
    assertEquals(computedPct, updatedStudent.attendanceRate, 0.1f)
    assertTrue(
      "Parent notification should be dispatched when attendance is marked",
      repository.notifications.value.any { it.contains("Parent Notified") && it.contains(student.name) }
    )
  }

  @Test
  fun testPrincipalEmergencyNotificationBroadcast() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)
    val initialNoticeCount = repository.notices.value.size

    repository.sendEmergencyNotification(
      title = "Heavy Rain Closure",
      message = "All school vans departing early at 2:30 PM today."
    )

    assertTrue(repository.notices.value.size > initialNoticeCount)
    assertTrue(repository.notices.value.first().title.contains("EMERGENCY"))
    assertTrue(repository.notifications.value.any { it.contains("EMERGENCY BROADCAST SENT") })
  }

  @Test
  fun testAutomaticAndManualBackupSync() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val initialCount = repository.backupSnapshotCount.value
    val success = repository.performAutomaticBackup(manualTrigger = true, reason = "Manual Test Backup")

    assertTrue(success)
    assertEquals(initialCount + 1, repository.backupSnapshotCount.value)
    assertTrue(repository.notifications.value.any { it.contains("Cloud & Local Auto-Backup completed") })

    repository.setAutoBackupEnabled(false)
    assertFalse(repository.autoBackupEnabled.value)
    repository.setAutoBackupEnabled(true)
    assertTrue(repository.autoBackupEnabled.value)
  }

  @Test
  fun testThemePreferenceManagerPersistence() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = com.example.ui.theme.ThemePreferenceManager(context)

    manager.setThemeMode(com.example.ui.theme.ThemeMode.DARK)
    assertEquals(com.example.ui.theme.ThemeMode.DARK, manager.themeModeFlow.first())

    manager.setThemeMode(com.example.ui.theme.ThemeMode.LIGHT)
    assertEquals(com.example.ui.theme.ThemeMode.LIGHT, manager.themeModeFlow.first())
  }

  @Test
  fun testBackupAndRestoreSnapshotRecovery() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context, isDemoMode = false)

    repository.registerAccount(
      name = "Backup Parent",
      phone = "9842299001",
      email = "backup.parent@jmhss.edu.in",
      admissionNo = "4051",
      requestedRole = UserRole.PARENT,
      children = listOf(
        ChildRegistrationData(
          name = "Backup Student",
          admissionNo = "4051",
          dob = "2013-08-15",
          grade = "7",
          section = "A",
          usesSchoolVan = true,
          vanName = "Van 7"
        )
      )
    )
    assertTrue(repository.students.value.any { it.name == "Backup Student" })
    assertTrue(repository.performAutomaticBackup(manualTrigger = true, reason = "Snapshot Verify"))

    val parentId = repository.allUsers.value.first { it.phone == "9842299001" }.id
    assertTrue(repository.deleteAccount(parentId))
    assertFalse(repository.allUsers.value.any { it.id == parentId })

    val restored = repository.restoreLatestBackup()
    assertTrue("Restore should succeed from saved backup snapshot", restored)
    assertTrue(
      "Restored snapshot must recover registered parent",
      repository.allUsers.value.any { it.phone == "9842299001" }
    )
    assertTrue(
      "Restored snapshot must recover linked student",
      repository.students.value.any { it.name == "Backup Student" }
    )
  }

  @Test
  fun testUpdateDriverBusNameSyncsAcrossFleetAndQuickSelect() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context, isDemoMode = false)

    repository.registerAccount(
      name = "Driver Muthu",
      phone = "9789011223",
      email = "muthu@jmhss.edu.in",
      admissionNo = "",
      requestedRole = UserRole.DRIVER,
      driverVanDetails = "Van 11"
    )
    val driver = repository.allUsers.value.first { it.phone == "9789011223" }

    val updated = repository.updateDriverBusName(driver.id, "Van 18")
    assertTrue("Driver bus rename should succeed", updated)
    assertEquals("Van 18", repository.allUsers.value.first { it.id == driver.id }.vanName)
    assertTrue(
      "Quick Select must include newly renamed Van 18",
      repository.allActiveBusNames.value.contains("Van 18")
    )
  }

  @Test
  fun testDemoModeSeedsTiruppurWhileRealModeIsEmpty() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val realRepo = SchoolRepository(context, isDemoMode = false)
    assertTrue("Real mode must start completely empty", realRepo.allUsers.value.isEmpty())
    assertTrue("Real mode must have zero sample students", realRepo.students.value.isEmpty())

    val demoRepo = SchoolRepository(context, isDemoMode = true)
    assertFalse("Demo mode must seed Tiruppur users", demoRepo.allUsers.value.isEmpty())
    assertFalse("Demo mode must seed Tiruppur vans", demoRepo.vanRoutes.value.isEmpty())
    assertFalse("Demo mode must seed Tiruppur students", demoRepo.students.value.isEmpty())
    assertTrue(demoRepo.allActiveBusNames.value.contains("Van 1"))
  }

  @Test
  fun testInAppSharedLinkApkResolution() {
    val devPortal = com.example.util.InAppApkDownloader.OFFICIAL_DEV_PORTAL
    val sharedPortal = com.example.util.InAppApkDownloader.OFFICIAL_SHARED_PORTAL
    val realFromPortal = com.example.util.InAppApkDownloader.resolveSharedApkTargets(sharedPortal, isDemo = false)
    assertEquals("${devPortal}JMHSS-Real-App.apk", realFromPortal.primaryApkUrl)
    assertTrue(realFromPortal.fallbackApkUrls.contains("http://10.0.2.2:3000/JMHSS-Real-App.apk"))
    assertTrue(realFromPortal.fallbackApkUrls.contains("${sharedPortal}JMHSS-Real-App.apk"))
    assertEquals("JMHSS-Real-App.apk", realFromPortal.fileName)
    assertEquals(devPortal, realFromPortal.portalPageUrl)

    val demoFromHtml = com.example.util.InAppApkDownloader.resolveSharedApkTargets(
      "${devPortal}index.html",
      isDemo = true
    )
    assertEquals("${devPortal}JMHSS-Demo-App.apk", demoFromHtml.primaryApkUrl)
    assertEquals("JMHSS-Demo-App.apk", demoFromHtml.fileName)

    val ghReal = com.example.util.InAppApkDownloader.resolveSharedApkTargets(
      "https://github.com/kiruthik/jmhss-school",
      isDemo = false
    )
    assertEquals("https://github.com/kiruthik/jmhss-school/raw/main/real-app/JMHSS-Real-App.apk", ghReal.primaryApkUrl)
    assertTrue(ghReal.fallbackApkUrls.contains("https://github.com/kiruthik/jmhss-school/releases/latest/download/JMHSS-Real-App.apk"))

    val ghDemo = com.example.util.InAppApkDownloader.resolveSharedApkTargets(
      "kiruthik/jmhss-school",
      isDemo = true
    )
    assertEquals("https://github.com/kiruthik/jmhss-school/raw/main/demo-app/JMHSS-Demo-App.apk", ghDemo.primaryApkUrl)

    val directApk = com.example.util.InAppApkDownloader.resolveSharedApkTargets(
      "https://cdn.example.com/builds/JMHSS-Real-App.apk?v=2",
      isDemo = false
    )
    assertEquals("https://cdn.example.com/builds/JMHSS-Real-App.apk?v=2", directApk.primaryApkUrl)
  }

  @Test
  fun testRealModeGoogleSignInEmailAcrossRoles() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val realRepo = SchoolRepository(context, isDemoMode = false)

    realRepo.registerAccount(
      name = "Principal Selvam",
      phone = "9842211122",
      email = "principal@jmhss.edu.in",
      admissionNo = "",
      requestedRole = UserRole.PRINCIPAL
    )

    val matched = realRepo.loginWithGoogleEmail("PRINCIPAL@jmhss.edu.in")
    assertNotNull("Registered Principal must log in via Google email regardless of case", matched)
    assertEquals(UserRole.PRINCIPAL, realRepo.currentUser.value?.userRole)
    assertNull(
      "Unregistered Google email must return null so UI routes to Registration prefill",
      realRepo.loginWithGoogleEmail("new.parent@gmail.com")
    )
  }

  @Test
  fun testRealModeMainActivityLaunchAndDeepLink() {
    assertFalse("Default build must run in Real Mode (IS_DEMO_MODE=false)", BuildConfig.IS_DEMO_MODE)
    val intent = android.content.Intent(
      android.content.Intent.ACTION_VIEW,
      android.net.Uri.parse(com.example.util.InAppApkDownloader.OFFICIAL_SHARED_PORTAL)
    )
    val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java, intent)
    val activity = controller.create().start().resume().get()
    assertNotNull("MainActivity must launch cleanly in Real Mode", activity)
    assertEquals(
      com.example.util.InAppApkDownloader.OFFICIAL_SHARED_PORTAL,
      activity.intent?.dataString
    )
    controller.pause().stop().destroy()
  }

  @Test
  fun testRealModeFullEndToEndSchoolLifecycle() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = SchoolRepository(context, isDemoMode = false)

    // 1. Real mode starts completely empty
    assertTrue(repo.allUsers.value.isEmpty())
    assertTrue(repo.students.value.isEmpty())

    // 2. Principal registers & is auto-approved (single-principal invariant)
    assertTrue(
      repo.registerAccount(
        name = "Dr. Kavitha S.",
        phone = "9842200001",
        email = "principal@jmhss.edu.in",
        admissionNo = "",
        requestedRole = UserRole.PRINCIPAL
      )
    )
    val principal = repo.allUsers.value.first { it.userRole == UserRole.PRINCIPAL }
    assertEquals(AccountStatus.APPROVED, principal.accountStatus)

    // 3. Teacher, Driver, Management, Parent register as PENDING until Principal approves
    assertTrue(
      repo.registerAccount(
        name = "Priya Anand",
        phone = "9842200002",
        email = "priya@jmhss.edu.in",
        admissionNo = "",
        requestedRole = UserRole.TEACHER,
        classTeacherFor = "10-A",
        subjectSpecialization = "Mathematics",
        subjectClasses = listOf("10-A")
      )
    )
    assertTrue(
      repo.registerAccount(
        name = "Senthil Kumar",
        phone = "9842200003",
        email = "senthil@jmhss.edu.in",
        admissionNo = "",
        requestedRole = UserRole.DRIVER,
        driverVanDetails = "Van 7"
      )
    )
    assertTrue(
      repo.registerAccount(
        name = "Lakshmi Narayanan",
        phone = "9842200004",
        email = "parent@jmhss.edu.in",
        admissionNo = "JMHSS-2026-01",
        requestedRole = UserRole.PARENT,
        children = listOf(
          ChildRegistrationData(
            name = "Arjun L.",
            admissionNo = "JMHSS-2026-01",
            dob = "2011-08-15",
            grade = "10",
            section = "A",
            usesSchoolVan = true,
            vanName = "Van 7",
            vanStop = "Avinashi Road"
          )
        )
      )
    )

    val pendingUsers = repo.allUsers.value.filter { it.accountStatus == AccountStatus.PENDING }
    assertEquals(3, pendingUsers.size)

    // Principal approves all pending accounts
    pendingUsers.forEach { repo.approveRegistration(it.id, it.userRole) }
    assertTrue(repo.allUsers.value.all { it.accountStatus == AccountStatus.APPROVED })

    // 4. Driver login, live GPS update & Trip start/arrival
    assertTrue(repo.loginWithIdentifier("9842200003", UserRole.DRIVER, "Van 7"))
    val route = repo.vanRoutes.value.first()
    repo.startTrip(route.id)
    repo.updateTripLocation(route.id, 11.1085, 77.3411, speed = 34, stopIndex = -1)
    assertTrue(repo.vanRoutes.value.first { it.id == route.id }.isActive)
    assertEquals(34, repo.vanRoutes.value.first { it.id == route.id }.speedKmh)
    repo.endTrip(route.id)
    assertFalse(repo.vanRoutes.value.first { it.id == route.id }.isActive)

    // 5. Teacher attendance, marks, homework, progress report & notice
    assertTrue(repo.loginWithIdentifier("priya@jmhss.edu.in", UserRole.TEACHER))
    val student = repo.students.value.first()
    repo.markAttendance(student.id, AttendanceStatus.PRESENT, "On time")
    assertEquals(100f, repo.computeMonthlyAttendancePercentage(student.id))
    repo.addExamMarks(student.id, "Midterm", mapOf("Mathematics" to 96))
    repo.assignHomework("Algebra Set", "Mathematics", "Complete Ex 3.1", listOf("10-A"), "2026-11-20")
    assertEquals(1, repo.examMarks.value.size)
    assertEquals(1, repo.homework.value.size)

    // 6. Leave 2-tier approval + Manual backup & Shared Drive link test
    repo.submitLeaveApplication(student, "2026-11-21", "2026-11-22", "Family function")
    val leave = repo.leaves.value.last()
    repo.teacherReviewLeave(leave.id, true, "Recommended")
    repo.principalSanctionLeave(leave.id, true, "Approved")
    assertEquals(LeaveStatus.APPROVED, repo.leaves.value.first { it.id == leave.id }.leaveStatus)
    assertTrue(repo.performAutomaticBackup(manualTrigger = true, reason = "Real End-to-End Verify"))

    val driveTarget = com.example.util.InAppApkDownloader.resolveSharedApkTargets(
      "https://drive.google.com/file/d/1AbCdEfGhIjK/view?usp=sharing",
      isDemo = false
    )
    assertEquals("https://drive.google.com/uc?export=download&id=1AbCdEfGhIjK", driveTarget.primaryApkUrl)
  }

  @Test
  fun testTimetableCrudAndRealModeIsolation() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = SchoolRepository(context)

    if (!com.example.BuildConfig.IS_DEMO_MODE) {
      assertTrue("Real mode must start with empty timetable", repo.timetableEntries.value.isEmpty())
      assertTrue("Real mode must start with empty direct message threads", repo.messageThreads.value.isEmpty())
    }

    val saved = repo.addOrUpdateTimetableEntry(
      com.example.data.model.TimetableEntry(
        classSection = "10-A",
        dayOfWeek = "MON",
        periodNumber = 1,
        startTime = "09:00 AM",
        endTime = "09:45 AM",
        subject = "Mathematics",
        teacherName = "Prof. Sundararajan",
        roomNumber = "Room 201"
      )
    )
    assertTrue(repo.timetableEntries.value.any { it.id == saved.id && it.subject == "Mathematics" })

    repo.deleteTimetableEntry(saved.id)
    assertFalse(repo.timetableEntries.value.any { it.id == saved.id })
  }

  @Test
  fun testDirectMessagingThreadUnreadAndReplyFlow() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = SchoolRepository(context)

    repo.registerAccount(
      name = "Parent Msg Test",
      phone = "9842290001",
      email = "parent.msg@jmhss.edu.in",
      admissionNo = "2026901",
      requestedRole = UserRole.PARENT
    )
    val parent = repo.currentUser.value!!

    val thread = repo.startOrGetMessageThread(
      otherUid = "teacher-msg-1",
      otherName = "Mrs. Meenakshi",
      otherRole = "TEACHER",
      subject = "Unit Test Portion",
      studentName = "Aarav",
      classSection = "10-A",
      initialMessage = "Could you share the Science unit test syllabus?"
    )
    assertNotNull(thread)
    assertTrue(thread!!.unreadByUids.contains("teacher-msg-1"))
    assertEquals(1, repo.messagesByThread.value[thread.id]?.size)

    repo.sendDirectMessage(thread.id, "Thank you ma'am!")
    assertEquals(2, repo.messagesByThread.value[thread.id]?.size)
    assertEquals("Thank you ma'am!", repo.messageThreads.value.first { it.id == thread.id }.lastMessageText)
    assertEquals(parent.id, repo.messagesByThread.value[thread.id]?.first()?.senderUid)

    repo.markThreadRead(thread.id)
    assertFalse(repo.messageThreads.value.first { it.id == thread.id }.isUnreadFor(parent.id))
  }

  @Test
  fun testPdfAndCsvReportExportersGenerateValidFiles() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val report = DigitalProgressReport(
      id = "rep-export-1",
      studentId = "stud-export-1",
      studentName = "Kavin R.",
      grade = "10",
      section = "A",
      examName = "Half-Yearly Exam",
      term = "Term 2 (2026)",
      subjectMarks = mapOf("Mathematics" to 96, "Science" to 92, "English" to 89),
      totalMarks = 277,
      maxMarks = 300,
      percentage = 92.3f,
      gradeLetter = "A+",
      qualitativeFeedback = "Outstanding analytical ability",
      teacherName = "Prof. K. Sundararajan",
      reportDate = "27 Dec 2026"
    )
    val records = listOf(
      com.example.data.model.AttendanceRecord(
        id = "att-export-1",
        studentId = "stud-export-1",
        studentName = "Kavin R.",
        grade = "10",
        section = "A",
        date = "2026-12-27",
        session = "FULL_DAY",
        status = "PRESENT",
        reason = "On time"
      )
    )

    val reportPdf = com.example.util.SchoolReportExporter.exportProgressReportPdf(context, report)
    assertTrue("Report PDF must exist", reportPdf.file.exists())
    assertTrue("Report PDF must be non-empty", reportPdf.file.length() > 100L)
    assertEquals("application/pdf", reportPdf.mimeType)

    val attPdf = com.example.util.SchoolReportExporter.exportAttendancePdf(context, "Class 10-A", "Summary", records)
    assertTrue("Attendance PDF must exist", attPdf.file.exists())
    assertTrue("Attendance PDF must be non-empty", attPdf.file.length() > 100L)

    val reportCsv = com.example.util.SchoolReportExporter.exportReportCardsCsv(context, "10A", emptyList(), listOf(report))
    val reportCsvText = reportCsv.file.readText()
    assertTrue(reportCsvText.startsWith("Student Name,Class,Section,Exam,Subject"))
    assertTrue(reportCsvText.contains("Mathematics"))
    assertTrue(reportCsvText.contains("Kavin R."))

    val attCsv = com.example.util.SchoolReportExporter.exportAttendanceCsv(context, "10A", records)
    val attCsvText = attCsv.file.readText()
    assertTrue(attCsvText.startsWith("Date,Student Name,Grade,Section,Session,Status"))
    assertTrue(attCsvText.contains("PRESENT"))
  }
}
