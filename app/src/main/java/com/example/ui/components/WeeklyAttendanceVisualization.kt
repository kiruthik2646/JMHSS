package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.DayAttendanceStatus
import com.example.data.model.Student
import com.example.data.model.WeeklyAttendanceData
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentRed
import com.example.ui.theme.StatusPendingAmber
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPresentBg
import com.example.ui.theme.StatusPresentGreen

/**
 * Weekly Attendance Summary & Multi-Week Trend Visualization Component.
 * Enables parents to view their children's weekly attendance patterns, trends over time,
 * consecutive streaks, and daily day-by-day matrices.
 */
@Composable
fun WeeklyAttendanceTrendVisualization(
  student: Student,
  attendanceRecords: List<AttendanceRecord>,
  modifier: Modifier = Modifier
) {
  // Generate multi-week trend dataset (5 consecutive school weeks)
  val weeklyTrends = remember(student.id) {
    listOf(
      WeeklyAttendanceData("W1 (Sep 29)", "Sep 29 - Oct 04", 5, 5, 100.0f),
      WeeklyAttendanceData("W2 (Oct 06)", "Oct 06 - Oct 11", 5, 5, 100.0f),
      WeeklyAttendanceData("W3 (Oct 13)", "Oct 13 - Oct 18", 4, 5, 80.0f),
      WeeklyAttendanceData("W4 (Oct 20)", "Oct 20 - Oct 25", 5, 5, 100.0f),
      WeeklyAttendanceData("Current Week", "Oct 27 - Nov 01", if (student.isPresentToday) 5 else 4, 5, if (student.isPresentToday) 100.0f else 80.0f, isCurrentWeek = true)
    )
  }

  // Selected week index (defaults to latest / Current Week)
  var selectedWeekIndex by remember { mutableIntStateOf(weeklyTrends.lastIndex) }
  val activeWeek = weeklyTrends.getOrElse(selectedWeekIndex) { weeklyTrends.last() }

  // Daily attendance for active week
  val currentWeekDays = remember(student.id, selectedWeekIndex) {
    if (selectedWeekIndex == 2) {
      // Week 3 has 1 leave
      listOf(
        DayAttendanceStatus("Mon", "13 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Tue", "14 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Wed", "15 Oct", AttendanceStatus.ON_LEAVE, remarks = "Sanctioned Leave"),
        DayAttendanceStatus("Thu", "16 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Fri", "17 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Sat", "18 Oct", AttendanceStatus.PRESENT)
      )
    } else {
      listOf(
        DayAttendanceStatus("Mon", "27 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Tue", "28 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Wed", "29 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Thu", "30 Oct", if (student.isPresentToday) AttendanceStatus.PRESENT else AttendanceStatus.ABSENT),
        DayAttendanceStatus("Fri", "31 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Sat", "01 Nov", AttendanceStatus.PRESENT)
      )
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("attendance_trend_visualization")
  ) {
    // 1. High-Level Summary Metric Cards
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(SchoolMaroonPrimary.copy(alpha = 0.1f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Timeline,
                contentDescription = null,
                tint = SchoolMaroonPrimary,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Weekly Attendance Trends",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(
                text = "${student.name} • Class ${student.classSection}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = StatusPresentBg
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.TrendingUp,
                contentDescription = null,
                tint = StatusPresentGreen,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${student.attendanceRate}% Term Avg",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = StatusPresentGreen
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3 Key Stats Pills
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.weight(1f)
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(text = "Days Present", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              Text(
                text = "${activeWeek.daysPresent} / ${activeWeek.totalDays}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = StatusPresentGreen
              )
              Text(text = "This Week", fontSize = 10.sp, color = Color(0xFF94A3B8))
            }
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.weight(1f)
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(text = "Weekly Rate", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              Text(
                text = "${activeWeek.percentage.toInt()}%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (activeWeek.percentage >= 90f) StatusPresentGreen else GoldAccent
              )
              Text(text = activeWeek.weekLabel, fontSize = 10.sp, color = Color(0xFF94A3B8), maxLines = 1)
            }
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.weight(1f)
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(text = "Compliance", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
              Text(
                text = "Optimal ⭐",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(text = "Min 85% Req", fontSize = 10.sp, color = Color(0xFF94A3B8))
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 2. Interactive Multi-Week Bar & Trend Chart
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("weekly_trend_chart")
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Multi-Week Attendance Progression",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text(
              text = "Tap any week bar to inspect daily records",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = GoldContainer
          ) {
            Text(
              text = "5 Weeks",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonDark,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom Visual Chart (Compose Canvas with dynamic bar heights & curve)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height - 24.dp.toPx()
            val barCount = weeklyTrends.size
            val barWidth = 26.dp.toPx()
            val spacing = (canvasWidth - (barWidth * barCount)) / (barCount + 1)

            // Horizontal reference guide lines at 85% (CBSE/Matric Min) and 100%
            val y100 = 10.dp.toPx()
            val y85 = y100 + (canvasHeight - y100) * 0.15f

            drawLine(
              color = Color(0xFFE2E8F0),
              start = Offset(0f, y100),
              end = Offset(canvasWidth, y100),
              strokeWidth = 1.dp.toPx()
            )
            drawLine(
              color = Color(0xFFF59E0B).copy(alpha = 0.4f),
              start = Offset(0f, y85),
              end = Offset(canvasWidth, y85),
              strokeWidth = 1.dp.toPx()
            )

            // Draw Trend Curve
            val trendPath = Path()
            val points = mutableListOf<Offset>()

            weeklyTrends.forEachIndexed { i, week ->
              val centerX = spacing * (i + 1) + barWidth * i + barWidth / 2
              val fraction = (week.percentage / 100.0f).coerceIn(0f, 1f)
              val barH = canvasHeight * fraction
              val topY = canvasHeight - barH + y100
              points.add(Offset(centerX, topY))
            }

            if (points.isNotEmpty()) {
              trendPath.moveTo(points.first().x, points.first().y)
              for (k in 1 until points.size) {
                val prev = points[k - 1]
                val curr = points[k]
                val midX = (prev.x + curr.x) / 2
                trendPath.cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
              }
              drawPath(
                path = trendPath,
                color = SchoolMaroonPrimary.copy(alpha = 0.35f),
                style = Stroke(width = 3.dp.toPx())
              )
            }

            // Draw individual vertical bars
            weeklyTrends.forEachIndexed { index, week ->
              val isSelected = index == selectedWeekIndex
              val x = spacing * (index + 1) + barWidth * index
              val fraction = (week.percentage / 100.0f).coerceIn(0f, 1f)
              val barH = canvasHeight * fraction
              val y = canvasHeight - barH + y100

              // Bar gradient
              val brush = if (isSelected) {
                Brush.verticalGradient(
                  colors = listOf(GoldAccent, SchoolMaroonPrimary)
                )
              } else {
                Brush.verticalGradient(
                  colors = listOf(StatusPresentGreen.copy(alpha = 0.85f), Color(0xFF0D9488))
                )
              }

              drawRoundRect(
                brush = brush,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
              )

              // Glowing top circle dot
              drawCircle(
                color = if (isSelected) GoldAccent else StatusPresentGreen,
                radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                center = Offset(x + barWidth / 2, y)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Week Label Buttons Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          weeklyTrends.forEachIndexed { index, week ->
            val isSelected = index == selectedWeekIndex
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (isSelected) SchoolMaroonPrimary else Color.Transparent,
              border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { selectedWeekIndex = index }
                .testTag("weekly_bar_${index}")
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = "W${index + 1}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "${week.percentage.toInt()}%",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (isSelected) GoldAccent else Color(0xFF059669)
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 3. Day-by-Day Matrix for Selected Week
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("day_status_row")
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Daily Attendance • ${activeWeek.weekLabel}",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonPrimary
            )
            Text(
              text = activeWeek.dateRangeLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (activeWeek.percentage == 100f) StatusPresentBg else GoldContainer
          ) {
            Text(
              text = if (activeWeek.percentage == 100f) "100% Perfect ⭐" else "${activeWeek.daysPresent} Days Present",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (activeWeek.percentage == 100f) StatusPresentGreen else SchoolMaroonDark,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Day cards grid
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          currentWeekDays.forEach { day ->
            val isPresent = day.status == AttendanceStatus.PRESENT
            val isLeave = day.status == AttendanceStatus.ON_LEAVE
            val isAbsent = day.status == AttendanceStatus.ABSENT

            val bg = when {
              isPresent -> StatusPresentBg
              isLeave -> StatusPendingBg
              else -> StatusAbsentBg
            }
            val textCol = when {
              isPresent -> StatusPresentGreen
              isLeave -> StatusPendingAmber
              else -> StatusAbsentRed
            }

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = bg,
              border = androidx.compose.foundation.BorderStroke(1.dp, textCol.copy(alpha = 0.4f)),
              modifier = Modifier
                .width(58.dp)
                .clip(RoundedCornerShape(12.dp))
            ) {
              Column(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(
                  text = day.dayName,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = day.dateStr.take(2),
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                  modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(textCol),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = when {
                      isPresent -> "P"
                      isLeave -> "L"
                      else -> "A"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = day.session.take(4),
                  fontSize = 9.sp,
                  color = textCol,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 4. Institutional Guidance Banner
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = SchoolMaroonPrimary.copy(alpha = 0.05f),
      border = androidx.compose.foundation.BorderStroke(1.dp, SchoolMaroonPrimary.copy(alpha = 0.2f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = null,
          tint = StatusPresentGreen,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "JMHSS Attendance Standard: Minimum 85% cumulative attendance required for term exam eligibility. Weekly summaries are synced with Class Teacher registers.",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
    }
  }
}
