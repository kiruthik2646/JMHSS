package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.example.data.model.Student
import com.example.data.model.TiruppurTransportLocations
import com.example.data.model.VanRoute
import com.example.service.BusGeofenceNotificationHelper
import com.example.ui.theme.appColors
import org.json.JSONObject

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SchoolBusGoogleMap(
  student: Student,
  route: VanRoute?,
  isAssignedToThisBus: Boolean,
  isPrincipalFleetView: Boolean = false,
  onChangeBusClick: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.appColors
  val isEligible = isPrincipalFleetView || (student.usesSchoolVan && isAssignedToThisBus && route != null)

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("school_bus_google_map_card"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
    border = BorderStroke(1.dp, colors.border)
  ) {
    Column {
      if (!isEligible || route == null) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(if (student.usesSchoolVan) colors.secondaryBlueContainer else colors.subCardBackground),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (student.usesSchoolVan) Icons.Outlined.Lock else Icons.Outlined.DirectionsBus,
              contentDescription = null,
              tint = if (student.usesSchoolVan) MaterialTheme.colorScheme.primary else colors.textSecondary,
              modifier = Modifier.size(24.dp)
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = if (!student.usesSchoolVan) "Private Commute · GPS Gated" else "Different Bus Assigned",
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = if (!student.usesSchoolVan) {
              "${student.name} (Class ${student.grade}-${student.section}) is registered for Private Transport. Under school transit safety policies, live GPS telemetry is restricted to students riding an active JMHSS School Van."
            } else {
              "${student.name} is enrolled in ${student.vanName.ifBlank { "a different bus" }}. Parents receive live GPS tracking only for their child's assigned vehicle."
            },
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
          )

          Spacer(modifier = Modifier.height(16.dp))

          PremiumSecondaryButton(
            text = if (!student.usesSchoolVan) "Enroll in School Van" else "Switch Child's Bus",
            onClick = onChangeBusClick,
            icon = Icons.Outlined.Edit,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("change_bus_settings_btn")
          )
        }
      } else {
        val assignedRoute = route
        val studentStopName = student.vanStop.ifBlank { "School Pickup Stop" }
        val (pickupLat, pickupLng) = TiruppurTransportLocations.getCoordinatesForStop(studentStopName)
        val distanceMeters = BusGeofenceNotificationHelper.calculateDistanceMeters(
          lat1 = assignedRoute.currentLat,
          lon1 = assignedRoute.currentLng,
          lat2 = pickupLat,
          lon2 = pickupLng
        )
        val etaMinutes = ((distanceMeters / 300).toInt()).coerceAtLeast(1)
        val mapsApiKey = remember {
          BuildConfig.MAPS_API_KEY.trim().takeIf {
            it.startsWith("AIza") && it.length >= 30
          }.orEmpty()
        }

        // Clean Navy Navigation Header HUD
        Surface(
          color = colors.headerNavy,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Outlined.Navigation,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = if (isPrincipalFleetView) "Fleet: ${assignedRoute.displayBusName}" else "Live: ${assignedRoute.displayBusName}",
                  style = MaterialTheme.typography.titleSmall,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "Next: ${assignedRoute.nextStop.ifBlank { assignedRoute.routeName.ifBlank { "In transit" } }} · ${"%.4f".format(assignedRoute.currentLat)}, ${"%.4f".format(assignedRoute.currentLng)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.headerSubtleText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color.White.copy(alpha = 0.14f)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Outlined.Speed, null, tint = Color.White, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "${assignedRoute.speedKmh} km/h",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = Color.White
                )
              }
            }
          }
        }

        // Interactive Live Map: Native Compose GoogleMap when MAPS_API_KEY is provided, otherwise Leaflet/WebView Radar
        val isRobolectric = remember { Build.FINGERPRINT.contains("robolectric", ignoreCase = true) }

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(265.dp)
            .background(colors.subCardBackground)
        ) {
          if (mapsApiKey.isNotBlank() && !isRobolectric) {
            LaunchedEffect(mapsApiKey) {
              try {
                MapsInitializer.initialize(context.applicationContext, MapsInitializer.Renderer.LATEST) {}
              } catch (_: Exception) {}
            }
            val scope = rememberCoroutineScope()
            val busLatLng = LatLng(assignedRoute.currentLat, assignedRoute.currentLng)
            val pickupLatLng = LatLng(pickupLat, pickupLng)
            val campusLatLng = LatLng(11.0545, 77.3482)
            var isSatellite by remember { mutableStateOf(false) }
            var showTraffic by remember { mutableStateOf(true) }

            val cameraPositionState = rememberCameraPositionState {
              position = CameraPosition.fromLatLngZoom(busLatLng, 14f)
            }
            LaunchedEffect(assignedRoute.currentLat, assignedRoute.currentLng) {
              cameraPositionState.animate(CameraUpdateFactory.newLatLng(busLatLng))
            }

            GoogleMap(
              modifier = Modifier.fillMaxSize(),
              cameraPositionState = cameraPositionState,
              properties = MapProperties(
                mapType = if (isSatellite) MapType.HYBRID else MapType.NORMAL,
                isTrafficEnabled = showTraffic
              ),
              uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                compassEnabled = true,
                mapToolbarEnabled = false
              )
            ) {
              Marker(
                state = MarkerState(position = busLatLng),
                title = assignedRoute.displayBusName,
                snippet = "${assignedRoute.vehicleNumber} · ${assignedRoute.speedKmh} km/h · Driver: ${assignedRoute.driverName}",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
              )
              Marker(
                state = MarkerState(position = pickupLatLng),
                title = "${student.name} Pickup Stop",
                snippet = studentStopName,
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)
              )
              Marker(
                state = MarkerState(position = campusLatLng),
                title = "JMHSS Campus",
                snippet = "Tiruppur, Tamil Nadu",
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)
              )
              Circle(
                center = pickupLatLng,
                radius = 500.0,
                strokeColor = Color(0xFF315E91),
                strokeWidth = 3f,
                fillColor = Color(0x24315E91)
              )
              Polyline(
                points = listOf(pickupLatLng, busLatLng, campusLatLng),
                color = Color(0xFF315E91),
                width = 9f
              )
            }

            // Compact Navy Overlay Controls (Map / Satellite / Traffic + Recenter)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .align(Alignment.TopStart),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.cardBackground.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, colors.border)
              ) {
                Row(
                  modifier = Modifier.padding(4.dp),
                  horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  PremiumChip(
                    label = "Map",
                    selected = !isSatellite,
                    onClick = { isSatellite = false }
                  )
                  PremiumChip(
                    label = "Satellite",
                    selected = isSatellite,
                    onClick = { isSatellite = true }
                  )
                  PremiumChip(
                    label = "Traffic",
                    selected = showTraffic,
                    onClick = { showTraffic = !showTraffic }
                  )
                }
              }

              OutlinedButton(
                onClick = {
                  scope.launch {
                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(busLatLng, 15f))
                  }
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.border),
                colors = ButtonDefaults.outlinedButtonColors(
                  containerColor = colors.cardBackground.copy(alpha = 0.95f),
                  contentColor = colors.textPrimary
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.defaultMinSize(minHeight = 36.dp)
              ) {
                Text("Recenter", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold))
              }
            }
          } else {
            var webViewLoaded by remember(assignedRoute.id, mapsApiKey) { mutableStateOf(false) }
            val initialMapHtml = remember(assignedRoute.id, student.id, studentStopName, mapsApiKey) {
              generateGoogleMapsHtml(
                apiKey = mapsApiKey,
                busLat = assignedRoute.currentLat,
                busLng = assignedRoute.currentLng,
                busName = assignedRoute.displayBusName,
                vehicleNumber = assignedRoute.vehicleNumber,
                driverName = assignedRoute.driverName,
                speedKmh = assignedRoute.speedKmh,
                studentName = student.name,
                studentStop = studentStopName,
                pickupLat = pickupLat,
                pickupLng = pickupLng,
                distanceMeters = distanceMeters.toInt(),
                etaMinutes = etaMinutes
              )
            }

            AndroidView(
              factory = { ctx ->
                WebView(ctx).apply {
                  settings.javaScriptEnabled = true
                  settings.domStorageEnabled = true
                  settings.cacheMode = WebSettings.LOAD_NO_CACHE
                  webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                      super.onPageFinished(view, url)
                      webViewLoaded = true
                    }
                  }
                  loadDataWithBaseURL("https://maps.googleapis.com", initialMapHtml, "text/html", "UTF-8", null)
                }
              },
              update = { webView ->
                if (webViewLoaded) {
                  val safeBusName = JSONObject.quote(assignedRoute.displayBusName)
                  val safeStopName = JSONObject.quote(studentStopName)
                  webView.evaluateJavascript(
                    "if (window.updateBusTelemetry) { window.updateBusTelemetry(${assignedRoute.currentLat}, ${assignedRoute.currentLng}, ${assignedRoute.speedKmh}, ${distanceMeters.toInt()}, $etaMinutes, $safeBusName, $safeStopName); }",
                    null
                  )
                }
              },
              modifier = Modifier.fillMaxSize()
            )
          }
        }

        // Telemetry & Action Footer
        Column(modifier = Modifier.padding(14.dp)) {
          if (mapsApiKey.isBlank()) {
            PremiumSubCard(
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
              containerColor = colors.infoContainer,
              borderColor = colors.secondaryBlue.copy(alpha = 0.25f),
              modifier = Modifier.padding(bottom = 10.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Outlined.Info,
                  contentDescription = null,
                  tint = colors.secondaryBlue,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Tiruppur GPS Radar active. Add a Google Maps API key (AIza...) in AI Studio Secrets for live Google Traffic.",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.textPrimary
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isPrincipalFleetView) "Current Sector" else "Pickup Stop",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
              )
              Text(
                text = if (isPrincipalFleetView) assignedRoute.nextStop.ifBlank { studentStopName } else studentStopName,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            Spacer(modifier = Modifier.width(8.dp))

            StatusBadgePill(
              text = if (distanceMeters <= 500) "Approaching · ~${distanceMeters.toInt()}m" else "~${distanceMeters.toInt()}m · ETA ${etaMinutes}m",
              tone = if (distanceMeters <= 500) BadgeTone.SUCCESS else BadgeTone.INFO
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Driver Contact, Google Maps & Change Bus Action Row (Responsive 360dp-safe)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = {
                try {
                  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${assignedRoute.driverPhone}"))
                  context.startActivity(intent)
                } catch (_: Exception) {
                  Toast.makeText(context, "Call: ${assignedRoute.driverPhone}", Toast.LENGTH_SHORT).show()
                }
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = colors.success,
                contentColor = Color.White
              ),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("call_driver_btn")
            ) {
              Icon(Icons.Outlined.Call, null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "Call",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1
              )
            }

            OutlinedButton(
              onClick = {
                try {
                  val label = Uri.encode("${assignedRoute.displayBusName} (${assignedRoute.vehicleNumber})")
                  val gmmIntentUri = Uri.parse("geo:${assignedRoute.currentLat},${assignedRoute.currentLng}?q=${assignedRoute.currentLat},${assignedRoute.currentLng}($label)")
                  val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                    setPackage("com.google.android.apps.maps")
                  }
                  context.startActivity(mapIntent)
                } catch (_: Exception) {
                  try {
                    val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${assignedRoute.currentLat},${assignedRoute.currentLng}")
                    context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                  } catch (_: Exception) {
                    Toast.makeText(context, "GPS: ${assignedRoute.currentLat}, ${assignedRoute.currentLng}", Toast.LENGTH_SHORT).show()
                  }
                }
              },
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, colors.secondaryBlue),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.secondaryBlue),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 46.dp)
                .testTag("open_google_maps_btn")
            ) {
              Icon(Icons.Outlined.Map, null, tint = colors.secondaryBlue, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "Maps",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.secondaryBlue,
                maxLines = 1
              )
            }

            if (!isPrincipalFleetView) {
              OutlinedButton(
                onClick = onChangeBusClick,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, colors.border),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textPrimary),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1.1f)
                  .defaultMinSize(minHeight = 46.dp)
                  .testTag("change_bus_parent_btn")
              ) {
                Icon(
                  Icons.Outlined.Edit,
                  contentDescription = null,
                  tint = colors.textPrimary,
                  modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "Bus",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = colors.textPrimary,
                  maxLines = 1
                )
              }
            }
          }
        }
      }
    }
  }
}

private fun generateGoogleMapsHtml(
  apiKey: String,
  busLat: Double,
  busLng: Double,
  busName: String,
  vehicleNumber: String,
  driverName: String,
  speedKmh: Int,
  studentName: String,
  studentStop: String,
  pickupLat: Double,
  pickupLng: Double,
  distanceMeters: Int,
  etaMinutes: Int
): String {
  val jsBusName = JSONObject.quote(busName)
  val jsVehicle = JSONObject.quote(vehicleNumber)
  val jsDriver = JSONObject.quote(driverName)
  val jsStudent = JSONObject.quote(studentName)
  val jsStop = JSONObject.quote(studentStop)
  val hasGoogleKey = apiKey.isNotBlank()

  return """
    <!DOCTYPE html>
    <html>
    <head>
      <meta charset="utf-8" />
      <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
      <style>
        body, html { margin: 0; padding: 0; width: 100%; height: 100%; font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif; overflow: hidden; }
        #map { width: 100%; height: 100%; background: #EEF3F9; }
        .gm-top-controls {
          position: absolute;
          top: 10px;
          left: 10px;
          right: 10px;
          display: flex;
          justify-content: space-between;
          align-items: center;
          z-index: 1000;
          pointer-events: none;
        }
        .gm-pill-group {
          display: flex;
          gap: 3px;
          background: rgba(255, 255, 255, 0.96);
          padding: 3px;
          border-radius: 10px;
          border: 1px solid #E7EBF0;
          box-shadow: 0 2px 8px rgba(20,36,58,0.12);
          pointer-events: auto;
        }
        .gm-btn {
          border: none;
          background: transparent;
          color: #202B3C;
          font-size: 10px;
          font-weight: 600;
          padding: 5px 9px;
          border-radius: 8px;
          cursor: pointer;
        }
        .gm-btn.active {
          background: #14243A;
          color: #FFFFFF;
        }
        .gm-side-controls {
          position: absolute;
          right: 10px;
          bottom: 48px;
          display: flex;
          flex-direction: column;
          gap: 6px;
          z-index: 1000;
        }
        .gm-circle-btn {
          width: 34px;
          height: 34px;
          border-radius: 10px;
          border: 1px solid #E7EBF0;
          background: rgba(255,255,255,0.96);
          color: #14243A;
          font-size: 15px;
          font-weight: 700;
          box-shadow: 0 2px 8px rgba(20,36,58,0.14);
          cursor: pointer;
          display: flex;
          align-items: center;
          justify-content: center;
        }
        .bus-marker {
          background: #14243A;
          color: #FFFFFF;
          border: 2.5px solid #FFFFFF;
          border-radius: 50%;
          width: 34px;
          height: 34px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 11px;
          font-weight: 700;
          box-shadow: 0 4px 10px rgba(20, 36, 58, 0.45);
          position: relative;
        }
        .bus-pulse {
          position: absolute;
          width: 48px;
          height: 48px;
          border-radius: 50%;
          background: rgba(49, 94, 145, 0.35);
          animation: pulse 1.6s infinite ease-out;
        }
        @keyframes pulse {
          0% { transform: scale(0.55); opacity: 0.95; }
          100% { transform: scale(1.9); opacity: 0; }
        }
        .pickup-marker {
          background: #27845B;
          color: #FFFFFF;
          border: 2px solid #FFFFFF;
          border-radius: 50%;
          width: 24px;
          height: 24px;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 10px;
          font-weight: 700;
          box-shadow: 0 3px 8px rgba(0,0,0,0.25);
        }
        .hud-badge {
          position: absolute;
          bottom: 10px;
          left: 10px;
          background: rgba(20, 36, 58, 0.92);
          color: #FFFFFF;
          padding: 6px 12px;
          border-radius: 10px;
          font-size: 11px;
          font-weight: 600;
          z-index: 1000;
          box-shadow: 0 2px 8px rgba(20,36,58,0.22);
        }
        .gmaps-watermark {
          background: rgba(255, 255, 255, 0.96);
          color: #315E91;
          padding: 5px 10px;
          border-radius: 10px;
          border: 1px solid #E7EBF0;
          font-size: 9px;
          font-weight: 700;
          letter-spacing: 0.4px;
          box-shadow: 0 2px 6px rgba(20,36,58,0.12);
          pointer-events: auto;
        }
      </style>
    </head>
    <body>
      <div id="map">
        <svg viewBox="0 0 400 260" style="width:100%; height:100%; display:block; background:#EEF3F9;">
          <defs>
            <pattern id="wGrid" width="24" height="24" patternUnits="userSpaceOnUse">
              <path d="M 24 0 L 0 0 0 24" fill="none" stroke="#DCE5F0" stroke-width="1"/>
            </pattern>
          </defs>
          <rect width="400" height="260" fill="url(#wGrid)" />
          <circle cx="110" cy="145" r="34" fill="rgba(49,94,145,0.14)" stroke="#315E91" stroke-dasharray="5,5" stroke-width="1.5" />
          <polyline fill="none" stroke="#315E91" stroke-width="3.5" points="110,145 205,115 305,150" />
          <circle cx="305" cy="150" r="7" fill="#6D28D9" stroke="#FFF" stroke-width="2" />
          <text x="305" y="138" text-anchor="middle" font-size="10" font-weight="700" fill="#14243A">JMHSS Campus</text>
          <circle cx="110" cy="145" r="7" fill="#27845B" stroke="#FFF" stroke-width="2" />
          <text x="110" y="168" text-anchor="middle" font-size="10" font-weight="700" fill="#27845B">$studentStop</text>
          <circle cx="205" cy="115" r="10" fill="#14243A" stroke="#FFF" stroke-width="2" />
          <text x="205" y="98" text-anchor="middle" font-size="11" font-weight="700" fill="#14243A">$busName</text>
        </svg>
      </div>

      <div class="gm-top-controls">
        <div class="gm-pill-group">
          <button class="gm-btn active" id="btnRoad" onclick="setMapMode('roadmap')">Map</button>
          <button class="gm-btn" id="btnSat" onclick="setMapMode('hybrid')">Satellite</button>
          <button class="gm-btn" id="btnTraffic" onclick="toggleTraffic()">Traffic</button>
        </div>
        <div class="gmaps-watermark" id="mapEngineBadge">${if (hasGoogleKey) "GOOGLE MAPS LIVE" else "TIRUPPUR GPS"}</div>
      </div>

      <div class="gm-side-controls">
        <button class="gm-circle-btn" onclick="zoomMap(1)" title="Zoom In">+</button>
        <button class="gm-circle-btn" onclick="zoomMap(-1)" title="Zoom Out">-</button>
        <button class="gm-circle-btn" onclick="recenterBus()" title="Recenter on Bus">◎</button>
      </div>

      <div class="hud-badge" id="hudBadge">~$distanceMeters m to $studentStop · ETA ${etaMinutes}m</div>

      <script>
        var busPos = [$busLat, $busLng];
        var pickupPos = [$pickupLat, $pickupLng];
        var campusPos = [11.0545, 77.3482];
        var busLabel = $jsBusName;
        var vehicleNo = $jsVehicle;
        var driverLabel = $jsDriver;
        var studentLabel = $jsStudent;
        var stopLabel = $jsStop;
        var gMap = null, gBusMarker = null, gPickupMarker = null, gPolyline = null, gTrafficLayer = null, gCircle = null;
        var trafficEnabled = true;
        var lMap = null, lBusMarker = null, lPolyline = null, lRoadLayer = null, lSatLayer = null;

        function setMapMode(mode) {
          document.getElementById('btnRoad').classList.toggle('active', mode === 'roadmap');
          document.getElementById('btnSat').classList.toggle('active', mode !== 'roadmap');
          if (gMap) {
            gMap.setMapTypeId(mode === 'roadmap' ? google.maps.MapTypeId.ROADMAP : google.maps.MapTypeId.HYBRID);
          } else if (lMap && lRoadLayer && lSatLayer) {
            if (mode === 'roadmap') {
              lMap.removeLayer(lSatLayer);
              lRoadLayer.addTo(lMap);
            } else {
              lMap.removeLayer(lRoadLayer);
              lSatLayer.addTo(lMap);
            }
          }
        }

        function toggleTraffic() {
          trafficEnabled = !trafficEnabled;
          document.getElementById('btnTraffic').classList.toggle('active', trafficEnabled);
          if (gTrafficLayer) {
            gTrafficLayer.setMap(trafficEnabled ? gMap : null);
          }
        }

        function zoomMap(delta) {
          if (gMap) {
            gMap.setZoom((gMap.getZoom() || 14) + delta);
          } else if (lMap) {
            delta > 0 ? lMap.zoomIn() : lMap.zoomOut();
          }
        }

        function recenterBus() {
          if (gMap) {
            gMap.panTo({ lat: busPos[0], lng: busPos[1] });
            gMap.setZoom(15);
          } else if (lMap) {
            lMap.setView(busPos, 15, { animate: true });
          }
        }

        var leafletRequested = false;
        function initFallbackMap() {
          if (lMap) return;
          if (typeof L === 'undefined') {
            if (leafletRequested) return;
            leafletRequested = true;
            var css = document.createElement('link');
            css.rel = 'stylesheet';
            css.href = 'https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css';
            document.head.appendChild(css);
            var s = document.createElement('script');
            s.src = 'https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js';
            s.async = true;
            s.onload = function() { initFallbackMap(); };
            document.head.appendChild(s);
            return;
          }
          document.getElementById('mapEngineBadge').innerText = 'LIVE GPS';
          document.getElementById('btnTraffic').style.display = 'none';
          document.getElementById('map').innerHTML = '';
          lMap = L.map('map', { zoomControl: false, attributionControl: false }).setView(busPos, 14);
          lRoadLayer = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19 }).addTo(lMap);
          lSatLayer = L.tileLayer('https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}', { maxZoom: 19 });

          lPolyline = L.polyline([pickupPos, busPos, campusPos], { color: '#315E91', weight: 4.5, opacity: 0.9 }).addTo(lMap);
          L.circle(pickupPos, { radius: 500, color: '#315E91', fillColor: '#315E91', fillOpacity: 0.12, weight: 1.5, dashArray: '6,6' }).addTo(lMap);

          var busIcon = L.divIcon({
            className: 'custom-bus',
            html: '<div style="position:relative; display:flex; align-items:center; justify-content:center;"><div class="bus-pulse"></div><div class="bus-marker">BUS</div></div>',
            iconSize: [34, 34], iconAnchor: [17, 17]
          });
          lBusMarker = L.marker(busPos, { icon: busIcon }).addTo(lMap)
            .bindPopup('<b>' + busLabel + '</b><br>' + vehicleNo + ' · Driver: ' + driverLabel + '<br>Speed: $speedKmh km/h');

          var pickupIcon = L.divIcon({
            className: 'custom-pickup',
            html: '<div class="pickup-marker">S</div>',
            iconSize: [24, 24], iconAnchor: [12, 12]
          });
          L.marker(pickupPos, { icon: pickupIcon }).addTo(lMap)
            .bindPopup('<b>' + studentLabel + ' Stop</b><br>' + stopLabel);

          lMap.fitBounds(L.latLngBounds([busPos, pickupPos]), { padding: [36, 36] });
        }

        function initGoogleMap() {
          try {
            var gBus = { lat: busPos[0], lng: busPos[1] };
            var gPickup = { lat: pickupPos[0], lng: pickupPos[1] };
            var gCampus = { lat: campusPos[0], lng: campusPos[1] };
            gMap = new google.maps.Map(document.getElementById('map'), {
              center: gBus,
              zoom: 14,
              mapTypeControl: false,
              streetViewControl: false,
              fullscreenControl: false,
              zoomControl: false,
              gestureHandling: 'greedy'
            });
            gTrafficLayer = new google.maps.TrafficLayer();
            gTrafficLayer.setMap(gMap);
            document.getElementById('btnTraffic').classList.add('active');

            var busSvgIcon = {
              path: 'M4 16c0 .88.39 1.67 1 2.22V20c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h8v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1.78c.61-.55 1-1.34 1-2.22V6c0-3.5-3.58-4-8-4s-8 .5-8 4v10zm3.5 1c-.83 0-1.5-.67-1.5-1.5S6.67 14 7.5 14s1.5.67 1.5 1.5S8.33 17 7.5 17zm9 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zm1.5-6H6V6h12v5z',
              fillColor: '#14243A',
              fillOpacity: 1,
              strokeColor: '#FFFFFF',
              strokeWeight: 1.5,
              scale: 1.5,
              anchor: new google.maps.Point(12, 12)
            };

            gBusMarker = new google.maps.Marker({
              position: gBus,
              map: gMap,
              icon: busSvgIcon,
              title: busLabel + ' (' + vehicleNo + ')'
            });
            var busInfo = new google.maps.InfoWindow({
              content: '<div style="font-size:12px;"><b>' + busLabel + '</b><br>' + vehicleNo + ' · ' + driverLabel + '<br>Speed: $speedKmh km/h</div>'
            });
            gBusMarker.addListener('click', function() { busInfo.open(gMap, gBusMarker); });

            gPickupMarker = new google.maps.Marker({
              position: gPickup,
              map: gMap,
              title: stopLabel,
              label: { text: 'STOP', fontSize: '10px', color: '#14243A', fontWeight: 'bold' }
            });
            new google.maps.Marker({
              position: gCampus,
              map: gMap,
              title: 'JMHSS Campus, Tiruppur',
              label: { text: 'JMHSS', fontSize: '10px', color: '#14243A', fontWeight: 'bold' }
            });
            gCircle = new google.maps.Circle({
              strokeColor: '#315E91',
              strokeOpacity: 0.7,
              strokeWeight: 1.5,
              fillColor: '#315E91',
              fillOpacity: 0.14,
              map: gMap,
              center: gPickup,
              radius: 500
            });
            gPolyline = new google.maps.Polyline({
              path: [gPickup, gBus, gCampus],
              geodesic: true,
              strokeColor: '#315E91',
              strokeOpacity: 0.95,
              strokeWeight: 4.5,
              map: gMap
            });
            var bounds = new google.maps.LatLngBounds();
            bounds.extend(gBus);
            bounds.extend(gPickup);
            gMap.fitBounds(bounds);
          } catch (e) {
            initFallbackMap();
          }
        }

        window.gm_authFailure = function() {
          initFallbackMap();
        };

        window.updateBusTelemetry = function(lat, lng, speed, dist, eta, newBusName, newStop) {
          busPos = [lat, lng];
          document.getElementById('hudBadge').innerText = '~' + dist + ' m to ' + newStop + ' · ETA ' + eta + 'm';
          if (gMap && gBusMarker) {
            var pos = { lat: lat, lng: lng };
            gBusMarker.setPosition(pos);
            gBusMarker.setTitle(newBusName + ' (' + speed + ' km/h)');
            if (gPolyline) {
              gPolyline.setPath([{ lat: pickupPos[0], lng: pickupPos[1] }, pos, { lat: campusPos[0], lng: campusPos[1] }]);
            }
            gMap.panTo(pos);
          } else if (lMap && lBusMarker) {
            lBusMarker.setLatLng(busPos);
            lBusMarker.setPopupContent('<b>' + newBusName + '</b><br>Speed: ' + speed + ' km/h');
            if (lPolyline) {
              lPolyline.setLatLngs([pickupPos, busPos, campusPos]);
            }
            lMap.panTo(busPos);
          }
        };

        ${if (hasGoogleKey) {
          """
          var script = document.createElement('script');
          script.src = 'https://maps.googleapis.com/maps/api/js?key=${Uri.encode(apiKey)}&callback=initGoogleMap';
          script.async = true;
          script.onerror = initFallbackMap;
          document.head.appendChild(script);
          """
        } else {
          "initFallbackMap();"
        }}
      </script>
    </body>
    </html>
  """.trimIndent()
}
