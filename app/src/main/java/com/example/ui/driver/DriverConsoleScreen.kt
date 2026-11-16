package com.example.ui.driver

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableIntStateOf
import com.example.BuildConfig
import com.example.data.local.CachedTripEvent
import com.example.data.model.Student
import com.example.data.model.TiruppurTransportLocations
import com.example.data.model.UserProfile
import com.example.data.model.VanRoute
import com.example.ui.components.BadgeTone
import com.example.ui.components.PremiumCard
import com.example.ui.components.PremiumRoleHeader
import com.example.ui.components.PremiumSecondaryButton
import com.example.ui.components.PremiumSubCard
import com.example.ui.components.SchoolBusGoogleMap
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.premiumOutlinedTextFieldColors
import com.example.ui.theme.appColors
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

@SuppressLint("MissingPermission")
@Composable
fun DriverConsoleScreen(
  driver: UserProfile,
  route: VanRoute,
  routeStudents: List<Student> = emptyList(),
  isDemoMode: Boolean = BuildConfig.IS_DEMO_MODE,
  isOfflineMode: Boolean = false,
  pendingSyncCount: Int = 0,
  cachedEvents: List<CachedTripEvent> = emptyList(),
  onToggleOfflineMode: (Boolean) -> Unit = {},
  onSyncOfflineEvents: () -> Unit = {},
  onStartTrip: (routeId: String) -> Unit,
  onEndTrip: (routeId: String) -> Unit,
  onAdvanceStop: (routeId: String) -> Unit = {},
  onToggleStudentBoarding: (routeId: String, studentName: String) -> Unit = { _, _ -> },
  onUpdateLiveGps: (routeId: String, lat: Double, lng: Double, speedKmh: Int) -> Unit = { _, _, _, _ -> },
  onChangeBusName: (driverId: String, newBusName: String) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.appColors
  val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

  var hasLocationPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
      ) == PackageManager.PERMISSION_GRANTED
    )
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { isGranted ->
    hasLocationPermission = isGranted
    if (isGranted) {
      onStartTrip(route.id)
    }
  }

  // Real-time FusedLocationProviderClient GPS streaming while trip is active
  DisposableEffect(route.id, route.isActive, hasLocationPermission) {
    if (route.isActive && hasLocationPermission) {
      val fusedClient = LocationServices.getFusedLocationProviderClient(context)
      val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
        .setMinUpdateIntervalMillis(3000L)
        .build()

      val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
          val loc = result.lastLocation ?: return
          val speedKmh = if (loc.hasSpeed()) (loc.speed * 3.6f).toInt().coerceAtLeast(0) else 25
          onUpdateLiveGps(route.id, loc.latitude, loc.longitude, speedKmh)
        }
      }

      try {
        fusedClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
      } catch (_: SecurityException) {}

      onDispose {
        try {
          fusedClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {}
      }
    } else {
      onDispose { }
    }
  }

  val busTitle = driver.vanName.ifBlank { route.displayBusName }.ifBlank { "School Van" }
  var showChangeBusDialog by remember { mutableStateOf(false) }
  var newBusInput by remember(busTitle) { mutableStateOf(busTitle) }
  var demoWaypointIndex by remember { mutableIntStateOf(0) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(14.dp))

    // Role & Vehicle Header
    PremiumRoleHeader(
      roleLabel = "Fleet Driver Console",
      title = busTitle,
      subtitle = "${route.vehicleNumber.ifBlank { "Assigned Vehicle" }} • Driver: ${driver.name}",
      icon = Icons.Outlined.DirectionsBus,
      trailingContent = {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (route.isActive) colors.success else Color.White.copy(alpha = 0.16f)
        ) {
          Text(
            text = if (route.isActive) "LIVE TRIP" else "IDLE",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.5.sp
            ),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Live GPS Telemetry Strip
    PremiumCard(contentPadding = PaddingValues(14.dp)) {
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
              .background(colors.secondaryBlueContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Outlined.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Live GPS Coordinates",
              style = MaterialTheme.typography.labelSmall,
              color = colors.textSecondary
            )
            Text(
              text = "${"%.4f".format(route.currentLat)}° N, ${"%.4f".format(route.currentLng)}° E",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = colors.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Spacer(modifier = Modifier.width(10.dp))

        StatusBadgePill(
          text = "${route.speedKmh} km/h",
          tone = if (route.isActive) BadgeTone.INFO else BadgeTone.NEUTRAL,
          icon = Icons.Outlined.Speed
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedButton(
          onClick = {
            newBusInput = busTitle
            showChangeBusDialog = true
          },
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, colors.border),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 44.dp)
            .testTag("change_driver_bus_btn")
        ) {
          Icon(Icons.Outlined.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Change Bus ($busTitle)", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        if (isDemoMode) {
          Button(
            onClick = {
              val stopsList = TiruppurTransportLocations.STOPS.entries.toList()
              if (stopsList.isNotEmpty()) {
                demoWaypointIndex = (demoWaypointIndex + 1) % stopsList.size
                val nextStopEntry = stopsList[demoWaypointIndex]
                onUpdateLiveGps(route.id, nextStopEntry.value.latitude, nextStopEntry.value.longitude, 32)
              }
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = colors.secondaryBlue,
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 44.dp)
              .testTag("simulate_gps_step_btn")
          ) {
            Text("Simulate GPS Step (Demo)", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Live Driver GPS Route Map Preview
    SchoolBusGoogleMap(
      student = Student(
        id = "driver-preview-${route.id}",
        name = route.driverName.ifBlank { driver.name },
        usesSchoolVan = true,
        vanRouteId = route.id,
        vanName = busTitle,
        vanStop = route.nextStop.ifBlank { "JMHSS Campus" }
      ),
      route = route,
      isAssignedToThisBus = true,
      isPrincipalFleetView = true
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Primary Trip Control Action
    if (!route.isActive) {
      Button(
        onClick = {
          if (hasLocationPermission) {
            onStartTrip(route.id)
          } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
          }
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = colors.success,
          contentColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 76.dp)
          .testTag("driver_start_trip_btn")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Outlined.PlayArrow,
              contentDescription = "Start Trip",
              tint = Color.White,
              modifier = Modifier.size(26.dp)
            )
          }
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "START TRIP",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
              ),
              color = Color.White
            )
            Text(
              text = "Tap to begin route & stream live GPS",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.9f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    } else {
      Button(
        onClick = { onEndTrip(route.id) },
        colors = ButtonDefaults.buttonColors(
          containerColor = colors.error,
          contentColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 76.dp)
          .testTag("driver_end_trip_btn")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Outlined.Stop,
              contentDescription = "End Trip",
              tint = Color.White,
              modifier = Modifier.size(26.dp)
            )
          }
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "END TRIP",
              style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp
              ),
              color = Color.White
            )
            Text(
              text = "Arrived at campus • Tap to stop GPS",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.9f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      PremiumSecondaryButton(
        text = "Advance to Next Stop (${route.nextStop.ifBlank { "Next Stop" }})",
        onClick = { onAdvanceStop(route.id) },
        icon = Icons.Outlined.LocationOn,
        borderColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("driver_advance_stop_btn")
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Route Waypoints Card
    PremiumCard {
      SectionHeader(
        title = "Route Waypoints",
        subtitle = if (route.isActive) "Active trip checkpoints" else "Scheduled transit corridor",
        icon = Icons.Outlined.Route
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = if (route.stops.isNotEmpty()) {
          route.stops.joinToString("  •  ")
        } else {
          "Arulpuram Bus Stop  •  Palladam Road  •  JMHSS Campus"
        },
        style = MaterialTheme.typography.bodyMedium,
        color = colors.textPrimary
      )

      Spacer(modifier = Modifier.height(12.dp))
      PremiumSubCard(
        containerColor = if (route.isActive) colors.successContainer else colors.subCardBackground,
        borderColor = if (route.isActive) colors.success.copy(alpha = 0.35f) else colors.border,
        contentPadding = PaddingValues(12.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = if (route.isActive) Icons.Outlined.CheckCircle else Icons.Outlined.DirectionsBus,
            contentDescription = null,
            tint = if (route.isActive) colors.success else colors.textSecondary,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = if (route.isActive) {
              "Live GPS coordinates are streaming to Firestore and assigned parents' Google Maps."
            } else {
              "Van is parked and ready. Tap START TRIP when departing."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (route.isActive) colors.success else colors.textSecondary
          )
        }
      }
    }

    if (routeStudents.isNotEmpty()) {
      Spacer(modifier = Modifier.height(14.dp))
      PremiumCard {
        SectionHeader(
          title = "Assigned Bus Passengers (${routeStudents.size})",
          subtitle = "Tap a student row to update boarding status",
          icon = Icons.Outlined.People
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          routeStudents.forEach { st ->
            val isOnBoard = route.studentsOnBoard.contains(st.name)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (isOnBoard) colors.successContainer else colors.subCardBackground,
              border = BorderStroke(
                1.dp,
                if (isOnBoard) colors.success.copy(alpha = 0.4f) else colors.border
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onToggleStudentBoarding(route.id, st.name) }
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = st.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "Class ${st.classSection} • ${st.vanStop.ifBlank { "Assigned Stop" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadgePill(
                  text = if (isOnBoard) "On-Board" else "Tap to Board",
                  tone = if (isOnBoard) BadgeTone.SUCCESS else BadgeTone.NEUTRAL,
                  icon = if (isOnBoard) Icons.Outlined.CheckCircle else null
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp + navBarBottom))
  }

  if (showChangeBusDialog) {
    AlertDialog(
      onDismissRequest = { showChangeBusDialog = false },
      containerColor = colors.cardBackground,
      title = {
        Text(
          text = "Update Assigned Bus Name",
          style = MaterialTheme.typography.titleMedium,
          color = colors.textPrimary
        )
      },
      text = {
        Column {
          Text(
            text = "Updating your bus name immediately syncs across live GPS tracking and Parent Quick Select.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = newBusInput,
            onValueChange = { newBusInput = it },
            label = { Text("Bus / Van Name *") },
            placeholder = { Text("e.g. Van 1, Van 4") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = premiumOutlinedTextFieldColors(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("driver_change_bus_input")
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newBusInput.isNotBlank()) {
              onChangeBusName(driver.id, newBusInput.trim())
              showChangeBusDialog = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("confirm_change_driver_bus_btn")
        ) {
          Text("Save Bus Name", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
      },
      dismissButton = {
        OutlinedButton(
          onClick = { showChangeBusDialog = false },
          shape = RoundedCornerShape(10.dp)
        ) {
          Text("Cancel")
        }
      }
    )
  }
}
