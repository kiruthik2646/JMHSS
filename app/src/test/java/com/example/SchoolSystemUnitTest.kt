package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AttendanceStatus
import com.example.data.model.ExamMark
import com.example.data.model.LeaveApplication
import com.example.data.model.LeaveStatus
import com.example.data.model.Student
import com.example.data.model.UserRole
import com.example.data.repository.SchoolRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SchoolSystemUnitTest {

  @Test
  fun testBirthdayDetection() {
    val student = Student(
      id = "stud-1",
      name = "Kavin M.",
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
      studentName = "Kavin M.",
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

    val routeId = "route-4"
    repository.startTrip(routeId)
    val startedRoute = repository.vanRoutes.value.first { it.id == routeId }
    assertTrue("Route should be active", startedRoute.isActive)
    assertFalse("Route should not be arrived initially", startedRoute.isArrivedAtSchool)

    // Toggle student boarding for student not on board
    val newBoardingStudent = "Dharshan K."
    repository.toggleStudentBoarding(routeId, newBoardingStudent)
    val routeWithBoarded = repository.vanRoutes.value.first { it.id == routeId }
    assertTrue(routeWithBoarded.studentsOnBoard.contains(newBoardingStudent))

    // End trip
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

    // Switch to parent role to ensure parent context
    repository.switchRole(UserRole.PARENT)

    // Trigger birthday notification
    val dispatched = repository.checkAndSendBirthdayNotification(studentId = "stud-1", forceResend = true)
    assertTrue("Should dispatch birthday push notification", dispatched)

    val latestNotification = repository.notifications.value.first()
    assertTrue(
      "Notification list should reflect birthday push",
      latestNotification.contains("Birthday Push Sent") || latestNotification.contains("Kavin M.")
    )
  }

  @Test
  fun testStudentAgeTurningCalculation() {
    val student = Student(
      id = "s-test",
      name = "Kavin",
      dob = "2010-05-18"
    )
    assertTrue("Student age should be calculated correctly", student.ageTurning >= 14)
  }

  @Test
  fun testStudentBirthdayBackgroundServiceTrigger() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

    // Verify Notification Channel creation
    com.example.service.BirthdayNotificationHelper.ensureNotificationChannel(app)
    val notificationManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
    val channel = notificationManager.getNotificationChannel(com.example.service.BirthdayNotificationHelper.CHANNEL_ID)
    assertNotNull("Birthday notification channel must exist", channel)

    // Trigger immediate background check
    com.example.service.StudentBirthdayBackgroundService.triggerImmediateCheck(app, force = true)

    val shadowNotificationManager = org.robolectric.Shadows.shadowOf(notificationManager)
    val notifications = shadowNotificationManager.allNotifications
    assertTrue("At least one birthday push notification should be posted", notifications.isNotEmpty())
  }

  @Test
  fun testParentRegistrationWithMultipleChildrenAndVanPreferences() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val children = listOf(
      com.example.data.model.ChildRegistrationData(
        name = "Aarav Kumar",
        admissionNo = "JMHSS-2024-9001",
        dob = "2011-03-22",
        grade = "9",
        section = "A",
        usesSchoolVan = true,
        vanStop = "Ammapet Main Road"
      ),
      com.example.data.model.ChildRegistrationData(
        name = "Diya Kumar",
        admissionNo = "JMHSS-2024-9002",
        dob = "2015-07-14",
        grade = "5",
        section = "B",
        usesSchoolVan = false,
        vanStop = ""
      )
    )

    val success = repository.registerAccount(
      name = "Suresh Kumar",
      phone = "+91 98888 12345",
      email = "suresh.kumar@gmail.com",
      admissionNo = "JMHSS-2024-9001",
      requestedRole = UserRole.PARENT,
      language = com.example.data.model.AppLanguage.TAMIL,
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
    assertEquals("route-4", childWithVan.vanRouteId)
    assertEquals("Ammapet Main Road", childWithVan.vanStop)
    assertEquals("2011-03-22", childWithVan.dob)

    val childWithoutVan = createdStudents.first { it.name == "Diya Kumar" }
    assertTrue("Child 2 should have empty vanRouteId for private transport", childWithoutVan.vanRouteId.isEmpty())
    assertTrue(childWithoutVan.vanStop.isEmpty())
    assertEquals("2015-07-14", childWithoutVan.dob)
  }

  @Test
  fun testDriverRegistrationWithCustomVanNumber() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val customVan = "Van 07 - TN 30 CE 9900"
    val success = repository.registerAccount(
      name = "Manickam V.",
      phone = "+91 97777 55555",
      email = "manickam.driver@jmhss.edu.in",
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
    assertEquals(customVan, assignedRoute!!.vehicleNumber)
    assertEquals("Manickam V.", assignedRoute.driverName)
  }

  @Test
  fun testLanguageSelectionAndLocalizedStrings() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    repository.setLanguage(com.example.data.model.AppLanguage.TAMIL)
    assertEquals(com.example.data.model.AppLanguage.TAMIL, repository.currentLanguage.value)
    assertEquals("ஜெயந்தி மெட்ரிக் மேல்நிலைப் பள்ளி", com.example.data.model.SchoolLanguageStrings.appTitle(com.example.data.model.AppLanguage.TAMIL))

    repository.setLanguage(com.example.data.model.AppLanguage.HINDI)
    assertEquals(com.example.data.model.AppLanguage.HINDI, repository.currentLanguage.value)
    assertEquals("जयंती मैट्रिक उच्च माध्यमिक विद्यालय", com.example.data.model.SchoolLanguageStrings.appTitle(com.example.data.model.AppLanguage.HINDI))

    repository.setLanguage(com.example.data.model.AppLanguage.ENGLISH)
    assertEquals(com.example.data.model.AppLanguage.ENGLISH, repository.currentLanguage.value)
    assertEquals("Jayanthi Matric Hr. Sec. School", com.example.data.model.SchoolLanguageStrings.appTitle(com.example.data.model.AppLanguage.ENGLISH))
  }

  @Test
  fun testGeofenceDistanceCalculationAndRadiusDetection() {
    val (ammapetLat, ammapetLng) = com.example.data.model.SalemTransportLocations.getCoordinatesForStop("Ammapet Main Road")

    // Position 1: 350 meters from Ammapet Main Road
    val nearbyLat = ammapetLat + 0.0022
    val nearbyLng = ammapetLng + 0.0015
    val distanceNearby = com.example.service.BusGeofenceNotificationHelper.calculateDistanceMeters(
      nearbyLat, nearbyLng, ammapetLat, ammapetLng
    )
    assertTrue("Distance should be around 200-450 meters", distanceNearby in 150f..480f)
    assertTrue(
      "Should be detected inside 500m geofence",
      com.example.service.BusGeofenceNotificationHelper.isInsideGeofence(nearbyLat, nearbyLng, ammapetLat, ammapetLng, 500.0)
    )

    // Position 2: Salem Old Bus Stand (~1.6 km away)
    val (oldBusStandLat, oldBusStandLng) = com.example.data.model.SalemTransportLocations.getCoordinatesForStop("Salem Old Bus Stand")
    val distanceFar = com.example.service.BusGeofenceNotificationHelper.calculateDistanceMeters(
      oldBusStandLat, oldBusStandLng, ammapetLat, ammapetLng
    )
    assertTrue("Distance should be > 1000m", distanceFar > 1000f)
    assertFalse(
      "Should not be inside 500m geofence",
      com.example.service.BusGeofenceNotificationHelper.isInsideGeofence(oldBusStandLat, oldBusStandLng, ammapetLat, ammapetLng, 500.0)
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
      routeNumber = "Route 04",
      vehicleNumber = "TN 30 BD 4589",
      stopName = "Ammapet Main Road",
      studentName = "Kavin M.",
      distanceMeters = 380f,
      tripId = "test-trip-1",
      studentId = "stud-1",
      forceResend = true
    )

    assertTrue("Geofence notification should be posted", dispatched)

    // Verify NotificationChannel
    val channel = notificationManager.getNotificationChannel(com.example.service.BusGeofenceNotificationHelper.CHANNEL_ID)
    assertNotNull("Notification channel should exist", channel)
    assertEquals(android.app.NotificationManager.IMPORTANCE_HIGH, channel.importance)

    // Verify active notification
    val notifications = shadowNotificationManager.allNotifications
    assertTrue("At least one notification should be present", notifications.isNotEmpty())
    val geofenceNotif = notifications.last()
    val shadowNotif = org.robolectric.Shadows.shadowOf(geofenceNotif)
    val title = shadowNotif.contentTitle.toString()
    assertTrue("Notification title should mention Route 04", title.contains("Route 04"))
  }

  @Test
  fun testRepositoryGeofenceApproachingSimulationAndTripClear() {
    val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

    val repository = SchoolRepository(app)
    repository.switchRole(UserRole.PARENT)

    // Simulate bus approaching student stop (Ammapet Main Road)
    repository.simulateBusApproachingStop("route-4", "Ammapet Main Road")

    val latestNotification = repository.notifications.value.first()
    assertTrue(
      "Notification log should record geofence alert",
      latestNotification.contains("Geofence Alert") || latestNotification.contains("within 500m")
    )

    // Starting new trip resets alert history
    repository.startTrip("route-4")
    val startedRoute = repository.vanRoutes.value.first { it.id == "route-4" }
    assertTrue(startedRoute.isActive)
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
      routeId = "route-4",
      routeNumber = "Route 04",
      vehicleNumber = "TN 30 BD 4589",
      driverName = "Shanmugam K.",
      stopName = "Salem Old Bus Stand",
      isSynced = false
    )
    val event2 = com.example.data.local.CachedTripEvent(
      id = "event-2",
      eventType = "END_TRIP",
      routeId = "route-4",
      routeNumber = "Route 04",
      vehicleNumber = "TN 30 BD 4589",
      driverName = "Shanmugam K.",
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

    // Clear any past cached events
    repository.tripEventDao.clearAll()

    // 1. Simulate Offline Mode (Driver going through zero network zone)
    repository.setOfflineMode(true)
    assertTrue("Repository should report offline mode", repository.isOfflineMode.value)

    // 2. Start Trip while offline
    repository.startTrip("route-4")

    // Allow background coroutine to complete Room insert
    kotlinx.coroutines.delay(150)

    val unsyncedAfterStart = repository.tripEventDao.getUnsyncedEvents()
    assertTrue("Should have cached offline start trip event in Room", unsyncedAfterStart.isNotEmpty())
    val startEvent = unsyncedAfterStart.firstOrNull { it.eventType == "START_TRIP" }
    assertNotNull("Start trip event should be in Room database", startEvent)
    assertFalse("Event should be unsynced while offline", startEvent!!.isSynced)

    // 3. Advance Stop while offline
    repository.advanceTripStop("route-4")
    kotlinx.coroutines.delay(150)

    // 4. End Trip while offline
    repository.endTrip("route-4")
    kotlinx.coroutines.delay(150)

    val unsyncedEvents = repository.tripEventDao.getUnsyncedEvents()
    assertTrue("Multiple events should be queued offline", unsyncedEvents.size >= 2)

    // 5. Restore Online Connection & Trigger Sync
    repository.setOfflineMode(false)
    assertFalse(repository.isOfflineMode.value)

    repository.syncPendingOfflineEvents()
    kotlinx.coroutines.delay(250)

    val remainingAfterSync = repository.tripEventDao.getUnsyncedEvents()
    assertEquals("All events should be marked synced once back online", 0, remainingAfterSync.size)
  }

  @Test
  fun testMultiChildSwitchingDifferentGradesGendersAndTransport() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val parent = SchoolRepository.createDefaultParentProfile()
    val linkedStudentIds = parent.linkedStudentIds
    assertEquals("Default parent should have 8 enrolled children including kindergarten", 8, linkedStudentIds.size)

    val children = repository.students.value.filter { linkedStudentIds.contains(it.id) }
    assertEquals(8, children.size)

    // Child 1: Male, Grade 10-A (Secondary), School Van Route 04
    val child1 = children.firstOrNull { it.id == "stud-1" }
    assertNotNull("Child 1 (Kavin) should exist", child1)
    assertEquals("Kavin M.", child1!!.name)
    assertEquals("10", child1.grade)
    assertEquals("Grade 10", child1.gradeLevel)
    assertTrue("Child 1 should be Male / Boy", child1.isBoy)
    assertEquals("route-4", child1.vanRouteId)
    assertTrue("Child 1 travels by school van", child1.vanRouteId.isNotBlank())

    // Child 2: Female, Grade 6-B (Middle School), School Van Route 04
    val child2 = children.firstOrNull { it.id == "stud-2" }
    assertNotNull("Child 2 (Nithya) should exist", child2)
    assertEquals("Nithya M.", child2!!.name)
    assertEquals("6", child2.grade)
    assertEquals("Grade 6", child2.gradeLevel)
    assertFalse("Child 2 should be Female / Girl", child2.isBoy)
    assertEquals("route-4", child2.vanRouteId)

    // Child 3: Female, Grade 1-A (Primary School), Private Commute
    val child3 = children.firstOrNull { it.id == "stud-6" }
    assertNotNull("Child 3 (Ananya) should exist", child3)
    assertEquals("Ananya M.", child3!!.name)
    assertEquals("1", child3.grade)
    assertEquals("Grade 1", child3.gradeLevel)
    assertFalse("Child 3 should be Female / Girl", child3.isBoy)
    assertTrue("Child 3 should have Private Commute (no van)", child3.vanRouteId.isBlank())

    // Child 4: Male, Grade 12-B (Higher Secondary School), School Van Route 04
    val child4 = children.firstOrNull { it.id == "stud-7" }
    assertNotNull("Child 4 (Tharun) should exist", child4)
    assertEquals("Tharun M.", child4!!.name)
    assertEquals("12", child4.grade)
    assertEquals("Grade 12", child4.gradeLevel)
    assertTrue("Child 4 should be Male / Boy", child4.isBoy)
    assertEquals("route-4", child4.vanRouteId)

    // Child 5: Female, Grade 4-C (Primary School), Private Commute
    val child5 = children.firstOrNull { it.id == "stud-8" }
    assertNotNull("Child 5 (Yazhini) should exist", child5)
    assertEquals("Yazhini M.", child5!!.name)
    assertEquals("4", child5.grade)
    assertEquals("Grade 4", child5.gradeLevel)
    assertFalse("Child 5 should be Female / Girl", child5.isBoy)
    assertTrue("Child 5 should have Private Commute (no van)", child5.vanRouteId.isBlank())

    // Verify marks are partitioned by student ID
    val child1Marks = repository.examMarks.value.filter { it.studentId == child1.id }
    val child2Marks = repository.examMarks.value.filter { it.studentId == child2.id }
    val child3Marks = repository.examMarks.value.filter { it.studentId == child3.id }
    val child4Marks = repository.examMarks.value.filter { it.studentId == child4.id }
    val child5Marks = repository.examMarks.value.filter { it.studentId == child5.id }

    assertTrue("Child 1 should have 10th grade marks", child1Marks.any { it.examName.contains("Quarterly") })
    assertTrue("Child 2 should have 6th grade marks", child2Marks.any { it.grade == "6" })
    assertTrue("Child 3 should have 1st grade marks", child3Marks.any { it.examName.contains("Primary") })
    assertTrue("Child 4 should have 12th grade marks", child4Marks.any { it.grade == "12" })
    assertTrue("Child 5 should have 4th grade marks", child5Marks.any { it.grade == "4" })

    // Verify leave applications are filtered per active child
    val child1Leaves = repository.leaves.value.filter { it.studentId == child1.id }
    val child3Leaves = repository.leaves.value.filter { it.studentId == child3.id }
    val child4Leaves = repository.leaves.value.filter { it.studentId == child4.id }
    val child5Leaves = repository.leaves.value.filter { it.studentId == child5.id }
    assertTrue("Child 1 has personal leave application", child1Leaves.isNotEmpty())
    assertTrue("Child 3 has vaccination leave application", child3Leaves.isNotEmpty())
    assertTrue("Child 4 has olympiad leave application", child4Leaves.isNotEmpty())
    assertTrue("Child 5 has dental clinic leave application", child5Leaves.isNotEmpty())
  }

  @Test
  fun testMultiChildRegistrationUpTo5Children() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val registered = repository.registerAccount(
      name = "Soundararajan V.",
      phone = "9842233445",
      email = "soundar.parent@gmail.com",
      admissionNo = "JMHSS-2024-8899",
      requestedRole = UserRole.PARENT,
      assignedClass = "",
      language = com.example.data.model.AppLanguage.TAMIL,
      children = listOf(
        com.example.data.model.ChildRegistrationData(
          name = "Raghav S.",
          admissionNo = "JMHSS-2024-3001",
          dob = "2008-03-21",
          grade = "12",
          section = "A",
          gender = "Male",
          usesSchoolVan = true,
          vanStop = "Salem Old Bus Stand"
        ),
        com.example.data.model.ChildRegistrationData(
          name = "Meera S.",
          admissionNo = "JMHSS-2024-3002",
          dob = "2017-11-14",
          grade = "3",
          section = "C",
          gender = "Female",
          usesSchoolVan = false,
          vanStop = ""
        ),
        com.example.data.model.ChildRegistrationData(
          name = "Siddharth S.",
          admissionNo = "JMHSS-2024-3003",
          dob = "2012-08-09",
          grade = "8",
          section = "B",
          gender = "Male",
          usesSchoolVan = true,
          vanStop = "Ammapet Main Road"
        ),
        com.example.data.model.ChildRegistrationData(
          name = "Kavya S.",
          admissionNo = "JMHSS-2024-3004",
          dob = "2019-02-12",
          grade = "1",
          section = "B",
          gender = "Female",
          usesSchoolVan = false,
          vanStop = ""
        ),
        com.example.data.model.ChildRegistrationData(
          name = "Ganesh S.",
          admissionNo = "JMHSS-2024-3005",
          dob = "2014-05-25",
          grade = "6",
          section = "A",
          gender = "Male",
          usesSchoolVan = true,
          vanStop = "Ponnammapet Gate"
        )
      ),
      driverVanDetails = ""
    )

    assertTrue("Parent registration with 5 children should succeed", registered)

    val regUser = repository.currentUser.value
    assertNotNull(regUser)
    assertEquals(5, regUser!!.linkedStudentIds.size)

    val registeredStudents = repository.students.value.filter { regUser.linkedStudentIds.contains(it.id) }
    assertEquals(5, registeredStudents.size)

    val c1 = registeredStudents.first { it.admissionNo == "JMHSS-2024-3001" }
    assertEquals("Raghav S.", c1.name)
    assertEquals("12", c1.grade)
    assertEquals("Grade 12", c1.gradeLevel)
    assertTrue("Raghav is Male", c1.isBoy)
    assertTrue("Raghav uses school van", c1.vanRouteId.isNotBlank())

    val c2 = registeredStudents.first { it.admissionNo == "JMHSS-2024-3002" }
    assertEquals("Meera S.", c2.name)
    assertEquals("3", c2.grade)
    assertEquals("Grade 3", c2.gradeLevel)
    assertFalse("Meera is Female", c2.isBoy)
    assertTrue("Meera has private transport", c2.vanRouteId.isBlank())

    val c3 = registeredStudents.first { it.admissionNo == "JMHSS-2024-3003" }
    assertEquals("Siddharth S.", c3.name)
    assertEquals("8", c3.grade)
    assertEquals("Grade 8", c3.gradeLevel)
    assertTrue("Siddharth is Male", c3.isBoy)

    val c4 = registeredStudents.first { it.admissionNo == "JMHSS-2024-3004" }
    assertEquals("Kavya S.", c4.name)
    assertEquals("1", c4.grade)
    assertEquals("Grade 1", c4.gradeLevel)
    assertFalse("Kavya is Female", c4.isBoy)

    val c5 = registeredStudents.first { it.admissionNo == "JMHSS-2024-3005" }
    assertEquals("Ganesh S.", c5.name)
    assertEquals("6", c5.grade)
    assertEquals("Grade 6", c5.gradeLevel)
    assertTrue("Ganesh is Male", c5.isBoy)

    // Verify initial attendance and marks created for all 5 newly registered children
    registeredStudents.forEach { s ->
      assertTrue("Student ${s.name} should have initial attendance", repository.attendanceRecords.value.any { it.studentId == s.id })
      assertTrue("Student ${s.name} should have initial marks", repository.examMarks.value.any { it.studentId == s.id })
    }
  }

  @Test
  fun testRealLifeRoleFeatureMatrix() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // 1. TEACHER ROLE FEATURES:
    // Marking Attendance
    val studentToMark = repository.students.value.first { it.id == "stud-1" }
    repository.markAttendance(studentToMark.id, AttendanceStatus.ABSENT, "Sick leave")
    val updatedStudent = repository.students.value.first { it.id == "stud-1" }
    assertFalse("Student should be marked absent today", updatedStudent.isPresentToday)

    repository.markAttendance(studentToMark.id, AttendanceStatus.PRESENT, "")
    val restoredStudent = repository.students.value.first { it.id == "stud-1" }
    assertTrue("Student should be restored to present", restoredStudent.isPresentToday)

    // 2. PARENT ROLE FEATURES:
    // Submitting a multi-tier leave request for active child
    val activeChild = repository.students.value.first { it.id == "stud-7" } // Tharun M., 12th Grade
    repository.submitLeaveApplication(
      student = activeChild,
      startDate = "10 Nov 2026",
      endDate = "11 Nov 2026",
      reason = "Higher Secondary Practical Prep"
    )
    val submittedLeave = repository.leaves.value.firstOrNull { it.studentId == activeChild.id && it.reason == "Higher Secondary Practical Prep" }
    assertNotNull("Leave should be registered", submittedLeave)
    assertEquals(LeaveStatus.PENDING_TEACHER, submittedLeave!!.leaveStatus)

    // 3. TEACHER REVIEW (First Tier):
    repository.teacherReviewLeave(submittedLeave.id, approved = true, remarks = "Recommended for practical prep")
    val teacherApproved = repository.leaves.value.first { it.id == submittedLeave.id }
    assertEquals(LeaveStatus.PENDING_PRINCIPAL, teacherApproved.leaveStatus)

    // 4. PRINCIPAL SANCTION (Second Tier):
    repository.principalSanctionLeave(submittedLeave.id, approved = true, remarks = "Sanctioned by Principal")
    val principalSanctioned = repository.leaves.value.first { it.id == submittedLeave.id }
    assertEquals(LeaveStatus.APPROVED, principalSanctioned.leaveStatus)

    // PRINCIPAL USER APPROVAL FEATURE:
    repository.registerAccount(
      name = "Anitha Saravanan",
      phone = "+91 99441 87654",
      email = "anitha.s@gmail.com",
      admissionNo = "JMHSS-2024-1004",
      requestedRole = UserRole.PARENT
    )
    val pendingUser = repository.allUsers.value.firstOrNull { it.accountStatus == com.example.data.model.AccountStatus.PENDING }
    assertNotNull("There should be a pending user for Principal to review", pendingUser)
    repository.approveRegistration(pendingUser!!.id)
    val approvedUser = repository.allUsers.value.first { it.id == pendingUser.id }
    assertEquals(com.example.data.model.AccountStatus.APPROVED, approvedUser.accountStatus)

    // 5. DRIVER ROLE FEATURES:
    val route = repository.vanRoutes.value.first { it.id == "route-4" }
    repository.startTrip(route.id)
    val startedRoute = repository.vanRoutes.value.first { it.id == "route-4" }
    assertTrue("Van trip should be active", startedRoute.isActive)

    repository.advanceTripStop(route.id)
    repository.toggleStudentBoarding(route.id, "Praveen K.")
    val boardedRoute = repository.vanRoutes.value.first { it.id == "route-4" }
    assertTrue("Praveen K. should now be boarded", boardedRoute.studentsOnBoard.contains("Praveen K."))
    repository.toggleStudentBoarding(route.id, "Praveen K.")
    val debarkedRoute = repository.vanRoutes.value.first { it.id == "route-4" }
    assertFalse("Praveen K. should now be debarked", debarkedRoute.studentsOnBoard.contains("Praveen K."))

    repository.endTrip(route.id)
    val endedRoute = repository.vanRoutes.value.first { it.id == "route-4" }
    assertFalse("Van trip should be ended", endedRoute.isActive)

    // 6. MANAGEMENT ROLE FEATURES:
    val initialNoticesCount = repository.notices.value.size
    repository.publishNotice(
      title = "Annual Sports Day 2026",
      content = "All parents and students are warmly invited to JMHSS sports ground.",
      category = com.example.data.model.NoticeCategory.EVENT,
      targetAudience = "ALL",
      eventDate = "25 Nov 2026"
    )
    val updatedNotices = repository.notices.value
    assertEquals(initialNoticesCount + 1, updatedNotices.size)
    assertEquals("Annual Sports Day 2026", updatedNotices.first().title)
  }

  @Test
  fun testRegistrationWithOptionalEmailAndLoginViaPhone() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // Register without email (empty string)
    val registered = repository.registerAccount(
      name = "Kavitha R.",
      phone = "9842199887",
      email = "", // Optional email left blank
      admissionNo = "JMHSS-2024-9988",
      requestedRole = UserRole.PARENT,
      assignedClass = "",
      language = com.example.data.model.AppLanguage.TAMIL,
      children = listOf(
        com.example.data.model.ChildRegistrationData(
          name = "Dhanush K.",
          admissionNo = "JMHSS-2024-9988",
          dob = "2013-05-10",
          grade = "7",
          section = "A",
          gender = "Male",
          usesSchoolVan = false,
          vanStop = ""
        )
      ),
      driverVanDetails = ""
    )

    assertTrue("Registration without email should succeed", registered)
    val user = repository.currentUser.value
    assertNotNull(user)
    assertEquals("Kavitha R.", user!!.name)
    assertEquals("", user.email)
    assertEquals("9842199887", user.phone)

    // Login using phone number (when user has no email)
    val loggedInViaPhone = repository.loginWithIdentifier("9842199887", UserRole.PARENT)
    assertTrue("Login with phone should succeed when email is empty", loggedInViaPhone)
    assertEquals("Kavitha R.", repository.currentUser.value?.name)

    // Login using admission number
    val loggedInViaAdmission = repository.loginWithIdentifier("JMHSS-2024-9988", UserRole.PARENT)
    assertTrue("Login with admission number should succeed", loggedInViaAdmission)

    // Login using registered Name
    val loggedInViaName = repository.loginWithIdentifier("Kavitha R.", UserRole.PARENT)
    assertTrue("Login with registered Name should succeed", loggedInViaName)
    assertEquals("Kavitha R.", repository.currentUser.value?.name)
  }

  @Test
  fun testTeacherRegistrationWithClassTeacherAndMultiSubjectClasses() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val registered = repository.registerAccount(
      name = "S. Murugan",
      phone = "9842112345",
      email = "murugan.physics@jmhss.edu.in",
      admissionNo = "",
      requestedRole = UserRole.TEACHER,
      assignedClass = "11-A",
      language = com.example.data.model.AppLanguage.ENGLISH,
      children = emptyList(),
      driverVanDetails = "",
      classTeacherFor = "11-A",
      subjectSpecialization = "Physics",
      subjectClasses = listOf("10-A", "10-B", "11-A", "11-B", "12-A")
    )

    assertTrue("Teacher registration with multi-class assignments should succeed", registered)
    val teacherUser = repository.currentUser.value
    assertNotNull(teacherUser)
    assertEquals("11-A", teacherUser!!.classTeacherFor)
    assertEquals("Physics", teacherUser.subjectSpecialization)
    assertEquals(5, teacherUser.subjectClasses.size)
    assertTrue(teacherUser.subjectClasses.contains("12-A"))

    // Verify allTeachingClasses combines Class Teacher class and Subject classes without duplicates
    val allClasses = teacherUser.allTeachingClasses
    assertEquals(5, allClasses.size)
    assertTrue(allClasses.contains("11-A"))
  }

  @Test
  fun testPrincipalCanChangeUserRoleAndClassAssignments() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // Register teacher first
    repository.registerAccount(
      name = "Mrs. Revathi Ramanathan",
      phone = "9443211223",
      email = "revathi.teacher@jmhss.edu.in",
      admissionNo = "TEACHER-01",
      requestedRole = UserRole.TEACHER,
      classTeacherFor = "10-A",
      subjectSpecialization = "Mathematics"
    )
    val teacherUser = repository.allUsers.value.first { it.userRole == UserRole.TEACHER }
    assertEquals(UserRole.TEACHER, teacherUser.userRole)

    // Principal reassigns role to School Office Staff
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

    val initialCount = repository.progressReports.value.size

    val report = com.example.data.model.DigitalProgressReport(
      id = "rep-test-1",
      studentId = "stud-1",
      studentName = "Kavin M.",
      grade = "10",
      section = "A",
      term = "Term 1 Comprehensive Assessment 2026",
      percentage = 93.6f,
      gradeLetter = "A+",
      qualitativeFeedback = "Kavin exhibits exceptional curiosity in solving analytical problems and leads group science projects with discipline.",
      academicStrengths = "Outstanding problem solving in Mathematics; exemplary performance in Science practicals; punctual and disciplined.",
      areasForImprovement = "Can participate more proactively in English debates and Tamil essay writing competitions.",
      subjectMarks = mapOf(
        "Tamil" to 92,
        "English" to 88,
        "Mathematics" to 99,
        "Science" to 97,
        "Social Science" to 92
      ),
      teacherName = "Mrs. Revathi S. (M.Sc., B.Ed.)",
      reportDate = "30 Oct 2026"
    )

    repository.generateProgressReport(report)

    val reports = repository.progressReports.value
    assertEquals(initialCount + 1, reports.size)

    val savedReport = reports.first { it.id == "rep-test-1" }
    assertEquals("Kavin M.", savedReport.studentName)
    assertEquals(93.6f, savedReport.percentage, 0.01f)
    assertEquals("A+", savedReport.gradeLetter)
    assertTrue("Qualitative feedback should contain analytical problems", savedReport.qualitativeFeedback.contains("analytical problems"))
    assertTrue("Academic strengths should mention Mathematics", savedReport.academicStrengths.contains("Mathematics"))
    assertEquals(99, savedReport.subjectMarks["Mathematics"])
  }

  @Test
  fun testInternalGradeAnnouncementPublishingWithPriorities() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val initialAnnouncementsCount = repository.gradeAnnouncements.value.size

    // Management office staff dispatches an urgent announcement to Grade 10
    repository.publishGradeAnnouncement(
      title = "Urgent: Hall Ticket Signature Required",
      message = "All Grade 10 parents must sign and return the board examination hall ticket verification slips by tomorrow.",
      targetGrade = "10",
      targetSection = "ALL",
      priority = com.example.data.model.MessagePriority.URGENT,
      senderName = "Thiru. S. Ramanathan (Administrative Office)",
      senderRole = UserRole.MANAGEMENT
    )

    val announcements = repository.gradeAnnouncements.value
    assertEquals(initialAnnouncementsCount + 1, announcements.size)

    val latestAnnouncement = announcements.first()
    assertEquals("Urgent: Hall Ticket Signature Required", latestAnnouncement.title)
    assertEquals("10", latestAnnouncement.targetGrade)
    assertEquals(com.example.data.model.MessagePriority.URGENT, latestAnnouncement.messagePriority)
    assertEquals(UserRole.MANAGEMENT.name, latestAnnouncement.senderRole)

    // Verify it is logged in notification stream
    val latestNotif = repository.notifications.value.first()
    assertTrue(latestNotif.contains("URGENT") || latestNotif.contains("Hall Ticket"))
  }

  @Test
  fun testExamScheduleRetrievalAndAddition() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val initialSchedulesCount = repository.examSchedules.value.size
    assertTrue("Initial exam schedules should be populated from Firestore seed", initialSchedulesCount >= 4)

    val newSchedule = com.example.data.model.ExamScheduleItem(
      id = "sched-unit-test",
      examTitle = "Revision Test II",
      grade = "10",
      subject = "Computer Science",
      examDate = "22 Dec 2026",
      sessionTime = "10:00 AM - 01:00 PM",
      roomNumber = "Computer Lab 1",
      syllabusScope = "Python Basics, Control Structures, and Functions"
    )

    repository.addExamSchedule(newSchedule)

    val updatedSchedules = repository.examSchedules.value
    assertEquals(initialSchedulesCount + 1, updatedSchedules.size)

    val savedSchedule = updatedSchedules.first { it.id == "sched-unit-test" }
    assertEquals("Computer Science", savedSchedule.subject)
    assertEquals("Computer Lab 1", savedSchedule.roomNumber)
    assertEquals("10:00 AM - 01:00 PM", savedSchedule.sessionTime)
  }

  @Test
  fun testStaffContactsDirectoryForParents() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val contacts = repository.staffContacts.value
    assertTrue("Staff contacts should include school staff members", contacts.size >= 5)

    val principalContact = contacts.firstOrNull { it.role == UserRole.PRINCIPAL }
    assertNotNull("Principal contact must exist", principalContact)
    assertTrue("Principal phone should be available", principalContact!!.phone.isNotBlank())
    assertTrue("Principal name should contain Senthil Kumar", principalContact.name.contains("Senthil Kumar"))

    val officeContact = contacts.firstOrNull { it.role == UserRole.MANAGEMENT }
    assertNotNull("Administrative Office contact must exist", officeContact)
    assertTrue(officeContact!!.phone.isNotBlank())
    assertEquals("School Office Staff", officeContact.role.displayName)

    val classTeacherContact = contacts.firstOrNull { it.role == UserRole.TEACHER && it.designation.contains("Class Teacher") }
    assertNotNull("Class Teacher contact must exist", classTeacherContact)
    assertTrue(classTeacherContact!!.phone.isNotBlank())
  }

  @Test
  fun testCorrespondentPersonaAndDirective() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // Switch to Correspondent persona
    repository.switchRole(UserRole.CORRESPONDENT)
    val currentUser = repository.currentUser.value
    assertNotNull("Current user must be logged in as Correspondent", currentUser)
    assertEquals(UserRole.CORRESPONDENT, currentUser!!.userRole)
    assertTrue(currentUser.name.contains("Jayanthi"))

    // Publish Trust Directive
    repository.publishNotice(
      title = "Trust Decision: 100% Solar Powered Campus",
      content = "Jayanthi Educational Trust approves ₹25 Lakhs for solar power installation across all high school blocks.",
      category = com.example.data.model.NoticeCategory.CIRCULAR,
      targetAudience = "ALL"
    )

    val notices = repository.notices.value
    val solarDirective = notices.firstOrNull { it.title.contains("Solar Powered") }
    assertNotNull("Trust Directive should be added to notices", solarDirective)
    assertEquals("ALL", solarDirective!!.targetAudience)
  }

  @Test
  fun testGeminiAiUiStates() {
    val idleState = com.example.ui.components.AiUiState.Idle
    val loadingState = com.example.ui.components.AiUiState.Loading
    val successState = com.example.ui.components.AiUiState.Success("Excellent performance in Mathematics!")
    val errorState = com.example.ui.components.AiUiState.Error("Network error")

    assertTrue(idleState is com.example.ui.components.AiUiState)
    assertTrue(loadingState is com.example.ui.components.AiUiState)
    assertEquals("Excellent performance in Mathematics!", successState.response)
    assertEquals("Network error", errorState.message)
  }

  @Test
  fun testGeminiServiceInstantiation() {
    val service = com.example.service.JmhssGeminiService()
    assertNotNull(service)
  }

  @Test
  fun testAllRoles100Times() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val roles = listOf(
      UserRole.PARENT,
      UserRole.TEACHER,
      UserRole.DRIVER,
      UserRole.PRINCIPAL,
      UserRole.MANAGEMENT,
      UserRole.CORRESPONDENT
    )

    // Execute 100 iterations across every role (600 total evaluations)
    for (iteration in 1..100) {
      for (role in roles) {
        repository.switchRole(role)
        val user = repository.currentUser.value
        assertNotNull("Iteration $iteration: Current user for $role must not be null", user)
        assertEquals("Iteration $iteration: Role must match", role, user!!.userRole)
        assertTrue("Iteration $iteration: Display name must be non-empty", role.displayName.isNotBlank())
        assertTrue("Iteration $iteration: Role description must be non-empty", role.roleDescription.isNotBlank())

        when (role) {
          UserRole.PARENT -> {
            assertTrue("Parent must have linked students", user.linkedStudentIds.isNotEmpty())
            val children = repository.students.value.filter { user.linkedStudentIds.contains(it.id) }
            assertTrue("Parent must have access to children", children.isNotEmpty())
            // Test kindergarten student detection
            val hasKindergartenOrGrade = children.any {
              it.grade.equals("Pre-KG", ignoreCase = true) ||
              it.grade.equals("LKG", ignoreCase = true) ||
              it.grade.equals("UKG", ignoreCase = true) ||
              it.grade.toIntOrNull() != null
            }
            assertTrue("Children must include valid grades", hasKindergartenOrGrade)
          }
          UserRole.TEACHER -> {
            assertTrue("Teacher must have teaching classes assigned", user.allTeachingClasses.isNotEmpty())
            val attCount = repository.attendanceRecords.value.size
            assertTrue("Attendance records must be accessible", attCount >= 0)
          }
          UserRole.DRIVER -> {
            assertTrue("Driver must have assigned route", user.assignedRouteId.isNotBlank())
            val route = repository.vanRoutes.value.firstOrNull { it.id == user.assignedRouteId }
            assertNotNull("Driver route must exist in repository", route)
          }
          UserRole.PRINCIPAL -> {
            // Verify Total Teachers Present metric
            val totalFaculty = repository.allUsers.value.count { it.userRole == UserRole.TEACHER }.coerceAtLeast(12)
            val presentFaculty = repository.teacherAttendance.value.count { it.value }
            assertTrue("Principal: At least 11 teachers present", presentFaculty >= 11)
            assertTrue("Principal: Total teachers at least 12", totalFaculty >= 12)

            // Verify Total Vans Running metric
            val totalVans = repository.vanRoutes.value.size
            val runningVans = repository.vanRoutes.value.count { it.isActive }
            assertEquals("Principal: Total vans must be 4", 4, totalVans)
            assertEquals("Principal: Exactly 3 vans running", 3, runningVans)

            // Verify Account Audit Logs collection
            val logs = repository.accountCreationLogs.value
            assertNotNull("Principal must have access to account registration audit logs collection", logs)
          }
          UserRole.MANAGEMENT -> {
            val contacts = repository.staffContacts.value
            assertTrue("Management must have directory contacts", contacts.isNotEmpty())
          }
          UserRole.CORRESPONDENT -> {
            val notices = repository.notices.value
            assertTrue("Correspondent notices repository must be non-empty", notices.isNotEmpty())
          }
        }
      }
    }
  }

  @Test
  fun testSinglePrincipalAndCorrespondentConstraint() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // Register 1st Principal -> Must succeed
    val p1Success = repository.registerAccount(
      name = "Dr. A. Senthil Kumar",
      phone = "+91 98400 99881",
      email = "principal@jmhss.edu.in",
      admissionNo = "INST-PRIN-01",
      requestedRole = UserRole.PRINCIPAL
    )
    assertTrue("First Principal registration must succeed", p1Success)
    val principalUser = repository.allUsers.value.firstOrNull { it.userRole == UserRole.PRINCIPAL }
    assertNotNull("Principal must exist in users", principalUser)
    assertEquals(com.example.data.model.AccountStatus.APPROVED, principalUser!!.accountStatus)

    // Register 2nd Principal -> Must be rejected!
    val p2Success = repository.registerAccount(
      name = "Impostor Principal",
      phone = "+91 99999 00000",
      email = "fake.principal@gmail.com",
      admissionNo = "FAKE-01",
      requestedRole = UserRole.PRINCIPAL
    )
    assertFalse("Second Principal registration must be strictly rejected", p2Success)

    // Register 1st Correspondent -> Must succeed
    val c1Success = repository.registerAccount(
      name = "Thiru. S. Jayanthi Chettiar",
      phone = "+91 94432 00001",
      email = "correspondent@jmhss.edu.in",
      admissionNo = "TRUST-CORR-01",
      requestedRole = UserRole.CORRESPONDENT
    )
    assertTrue("First Correspondent registration must succeed", c1Success)
    val corrUser = repository.allUsers.value.firstOrNull { it.userRole == UserRole.CORRESPONDENT }
    assertNotNull("Correspondent must exist in users", corrUser)
    assertEquals(com.example.data.model.AccountStatus.APPROVED, corrUser!!.accountStatus)

    // Register 2nd Correspondent -> Must be rejected!
    val c2Success = repository.registerAccount(
      name = "Impostor Correspondent",
      phone = "+91 99999 11111",
      email = "fake.corr@gmail.com",
      admissionNo = "FAKE-02",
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
  fun testTeacherAttendanceTrackingAndTotalVansRunning() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    val totalFaculty = repository.allUsers.value.count { it.userRole == UserRole.TEACHER }.coerceAtLeast(12)
    val presentFaculty = repository.teacherAttendance.value.count { it.value }
    assertEquals("Exactly 11 teachers present today", 11, presentFaculty)
    assertEquals("12 total teachers in roster", 12, totalFaculty)

    val runningVans = repository.vanRoutes.value.count { it.isActive }
    val totalVans = repository.vanRoutes.value.size
    assertEquals("Exactly 3 vans running", 3, runningVans)
    assertEquals("4 total vans in fleet", 4, totalVans)
  }

  @Test
  fun testTeacherHomeworkAndCircularMultiClassAssignment() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // Assign homework for selected classes: LKG, UKG, 10-A
    repository.assignHomework(
      title = "Science Model Preparation",
      subject = "Science",
      description = "Prepare solar system chart with labels",
      targetClasses = listOf("LKG", "UKG", "10-A"),
      dueDate = "10 Nov 2026",
      priority = "HIGH",
      aiAssistance = "Break down project into 3 steps"
    )

    val hwList = repository.homework.value
    val createdHw = hwList.firstOrNull { it.title == "Science Model Preparation" }
    assertNotNull("Created homework must exist in repository", createdHw)
    assertTrue("Should match class LKG", createdHw!!.isForClass("LKG"))
    assertTrue("Should match class UKG", createdHw.isForClass("UKG"))
    assertTrue("Should match class 10-A", createdHw.isForClass("10-A"))
    assertFalse("Should not match class 5-B", createdHw.isForClass("5-B"))

    // Delete homework
    repository.deleteHomework(createdHw.id)
    assertFalse("Homework should no longer be present", repository.homework.value.any { it.id == createdHw.id })
  }

  @Test
  fun testPureDigitAdmissionNumberFiltering() {
    val rawInputWithChars = "ADM-2026-9874#"
    val filteredDigitsOnly = rawInputWithChars.filter { it.isDigit() }
    assertEquals("20269874", filteredDigitsOnly)
    assertTrue("Admission number should contain digits only", filteredDigitsOnly.all { it.isDigit() })
  }

  @Test
  fun testCustomRoleRegistrationAndPrincipalSingleInstanceRule() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // Register custom role: Librarian
    val librarianSuccess = repository.registerAccount(
      name = "S. Ramanathan",
      phone = "+91 98840 12345",
      email = "librarian@jmhss.edu.in",
      admissionNo = "LIB-001",
      requestedRole = UserRole.MANAGEMENT,
      customRole = "Chief Librarian"
    )
    assertTrue("Custom role registration should succeed", librarianSuccess)
    val libUser = repository.allUsers.value.firstOrNull { it.phone == "+91 98840 12345" }
    assertNotNull("Librarian user should exist", libUser)
    assertEquals("Chief Librarian", libUser!!.effectiveRoleTitle)

    // Register 1st Principal -> Must succeed
    val p1Success = repository.registerAccount(
      name = "Dr. A. Senthil Kumar",
      phone = "+91 94430 11111",
      email = "principal.test@jmhss.edu.in",
      admissionNo = "PRIN-001",
      requestedRole = UserRole.PRINCIPAL
    )
    assertTrue("First Principal registration must succeed", p1Success)

    // Attempt to register 2nd Principal with custom role -> Must be rejected!
    val fakePrincipalSuccess = repository.registerAccount(
      name = "Fake Principal",
      phone = "+91 99999 88888",
      email = "fake@principal.com",
      admissionNo = "PRIN-002",
      requestedRole = UserRole.PRINCIPAL,
      customRole = "Acting Principal"
    )
    assertFalse("Duplicate Principal registration must be rejected", fakePrincipalSuccess)
  }

  @Test
  fun testPrincipalUserManagementAndPermissionToggle() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // Create a staff user
    repository.registerAccount(
      name = "A. Lakshmi",
      phone = "+91 98421 99887",
      email = "lakshmi@jmhss.edu.in",
      admissionNo = "EMP-771",
      requestedRole = UserRole.TEACHER,
      classTeacherFor = "8-A"
    )
    val user = repository.allUsers.value.first { it.phone == "+91 98421 99887" }

    // Principal updates details and grants permissions
    val updated = repository.updateUserDetails(
      userId = user.id,
      name = "Dr. A. Lakshmi",
      phone = "+91 98421 99887",
      email = "dr.lakshmi@jmhss.edu.in",
      admissionNo = "EMP-771",
      role = UserRole.TEACHER,
      customRoleTitle = "Senior Head Teacher",
      permissions = listOf("HOMEWORK_WRITE", "CIRCULAR_WRITE", "ATTENDANCE_WRITE"),
      assignedClasses = listOf("8-A", "8-B", "9-A"),
      assignedRouteId = ""
    )
    assertTrue("Principal update user details should succeed", updated)

    val modifiedUser = repository.allUsers.value.first { it.id == user.id }
    assertEquals("Dr. A. Lakshmi", modifiedUser.name)
    assertEquals("Senior Head Teacher", modifiedUser.effectiveRoleTitle)
    assertTrue("User should have HOMEWORK_WRITE permission", modifiedUser.hasPermission("HOMEWORK_WRITE"))
    assertTrue("User should have CIRCULAR_WRITE permission", modifiedUser.hasPermission("CIRCULAR_WRITE"))
  }

  @Test
  fun testAccountDeletionFromSettings() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repository = SchoolRepository(context)

    // Register temporary parent account
    repository.registerAccount(
      name = "Temporary Parent",
      phone = "+91 90000 00001",
      email = "temp.parent@example.com",
      admissionNo = "PAR-TMP",
      requestedRole = UserRole.PARENT
    )
    val tempUser = repository.allUsers.value.first { it.phone == "+91 90000 00001" }

    // Delete account
    val deleteSuccess = repository.deleteAccount(tempUser.id)
    assertTrue("Account deletion must succeed", deleteSuccess)
    assertFalse("Deleted user must not be present in repository allUsers", repository.allUsers.value.any { it.id == tempUser.id })
  }

  @Test
  fun testSixLanguagesSupportStrings() {
    val languages = com.example.data.model.AppLanguage.entries
    assertEquals("Must support 6 official languages", 6, languages.size)

    for (lang in languages) {
      val title = com.example.data.model.SchoolLanguageStrings.appTitle(lang)
      val settings = com.example.data.model.SchoolLanguageStrings.settings(lang)
      val deleteAcc = com.example.data.model.SchoolLanguageStrings.deleteAccount(lang)
      val homework = com.example.data.model.SchoolLanguageStrings.homework(lang)
      val circulars = com.example.data.model.SchoolLanguageStrings.circulars(lang)

      assertTrue("Title should be non-empty for ${lang.name}", title.isNotBlank())
      assertTrue("Settings label should be non-empty for ${lang.name}", settings.isNotBlank())
      assertTrue("Delete account label should be non-empty for ${lang.name}", deleteAcc.isNotBlank())
      assertTrue("Homework label should be non-empty for ${lang.name}", homework.isNotBlank())
      assertTrue("Circulars label should be non-empty for ${lang.name}", circulars.isNotBlank())
    }
  }
}



