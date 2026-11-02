package com.example.ui.driver

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.CachedTripEvent
import com.example.data.model.Student
import com.example.data.model.UserProfile
import com.example.data.model.VanRoute
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusPresentGreen
import com.example.ui.theme.StatusVanActive
import com.example.ui.theme.StatusVanActiveBg

@Composable
fun DriverConsoleScreen(
  driver: UserProfile,
  route: VanRoute,
  routeStudents: List<Student> = emptyList(),
  isOfflineMode: Boolean = false,
  pendingSyncCount: Int = 0,
  cachedEvents: List<CachedTripEvent> = emptyList(),
  onToggleOfflineMode: (Boolean) -> Unit = {},
  onSyncOfflineEvents: () -> Unit = {},
  onStartTrip: (routeId: String) -> Unit,
  onEndTrip: (routeId: String) -> Unit,
  onAdvanceStop: (routeId: String) -> Unit = {},
  onToggleStudentBoarding: (routeId: String, studentName: String) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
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

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 20.dp)
      .verticalScroll(rememberScrollState())
  ) {
    Spacer(modifier = Modifier.height(20.dp))

    // Vehicle & Driver Details Card
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(SchoolMaroonPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.DirectionsBus,
              contentDescription = "School Van",
              tint = SchoolMaroonPrimary,
              modifier = Modifier.size(30.dp)
            )
          }
          Spacer(modifier = Modifier.width(14.dp))
          Column {
            Text(
              text = route.vehicleNumber,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonDark
            )
            Text(
              text = "${route.routeNumber} • Driver: ${driver.name}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (route.isActive) StatusVanActiveBg else Color(0xFFF1F5F9)
        ) {
          Text(
            text = if (route.isActive) "● LIVE TRIP" else "○ IDLE",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = if (route.isActive) StatusVanActive else Color(0xFF64748B),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // MAIN BIG BUTTON: START TRIP OR END TRIP (Ultra simple for drivers)
    if (!route.isActive) {
      Button(
        onClick = {
          if (hasLocationPermission) {
            onStartTrip(route.id)
          } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = StatusPresentGreen),
        shape = RoundedCornerShape(24.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(110.dp)
          .testTag("driver_start_trip_btn")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Start Trip Icon",
              tint = Color.White,
              modifier = Modifier.size(46.dp)
            )
          }
          Spacer(modifier = Modifier.width(18.dp))
          Column {
            Text(
              text = "START TRIP",
              fontSize = 28.sp,
              fontWeight = FontWeight.Black,
              letterSpacing = 1.sp,
              color = Color.White
            )
            Text(
              text = "Tap to begin journey & share GPS",
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = Color.White.copy(alpha = 0.95f)
            )
          }
        }
      }
    } else {
      Button(
        onClick = { onEndTrip(route.id) },
        colors = ButtonDefaults.buttonColors(containerColor = StatusAbsentRed),
        shape = RoundedCornerShape(24.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(110.dp)
          .testTag("driver_end_trip_btn")
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxWidth()
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Stop,
              contentDescription = "End Trip Icon",
              tint = Color.White,
              modifier = Modifier.size(46.dp)
            )
          }
          Spacer(modifier = Modifier.width(18.dp))
          Column {
            Text(
              text = "END TRIP",
              fontSize = 28.sp,
              fontWeight = FontWeight.Black,
              letterSpacing = 1.sp,
              color = Color.White
            )
            Text(
              text = "Arrived at destination • Tap to end",
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = Color.White.copy(alpha = 0.95f)
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))

    // Simple Route Information Card
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = SchoolMaroonPrimary,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Route Waypoints",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = SchoolMaroonDark
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = if (route.stops.isNotEmpty()) {
            route.stops.joinToString(" ➔ ")
          } else {
            "Main Bus Stand ➔ Ammapet ➔ JMHSS Campus"
          },
          style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
          color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(14.dp))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = if (route.isActive) Color(0xFFF0FDF4) else Color(0xFFF8FAFC),
          border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (route.isActive) Color(0xFF86EFAC) else Color(0xFFE2E8F0)
          ),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = if (route.isActive) Icons.Default.CheckCircle else Icons.Default.DirectionsBus,
              contentDescription = null,
              tint = if (route.isActive) StatusPresentGreen else Color(0xFF64748B),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = if (route.isActive) {
                "Trip is currently in progress. Live GPS is broadcast to school and parents."
              } else {
                "Van is parked and ready. Tap START TRIP when departing."
              },
              style = MaterialTheme.typography.bodySmall,
              color = if (route.isActive) Color(0xFF166534) else Color(0xFF475569)
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(32.dp))
  }
}
