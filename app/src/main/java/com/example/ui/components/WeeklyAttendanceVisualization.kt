package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.DayAttendanceStatus
import com.example.data.model.Student
import com.example.data.model.WeeklyAttendanceData
import com.example.ui.theme.appColors

@Composable
fun WeeklyAttendanceTrendVisualization(
  student: Student,
  attendanceRecords: List<AttendanceRecord>,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors

  val weeklyTrends = remember(student.id, student.isPresentToday) {
    listOf(
      WeeklyAttendanceData("W1 (Sep 29)", "Sep 29 - Oct 04", 5, 5, 100.0f),
      WeeklyAttendanceData("W2 (Oct 06)", "Oct 06 - Oct 11", 5, 5, 100.0f),
      WeeklyAttendanceData("W3 (Oct 13)", "Oct 13 - Oct 18", 4, 5, 80.0f),
      WeeklyAttendanceData("W4 (Oct 20)", "Oct 20 - Oct 25", 5, 5, 100.0f),
      WeeklyAttendanceData(
        "Current Week",
        "Oct 27 - Nov 01",
        if (student.isPresentToday) 5 else 4,
        5,
        if (student.isPresentToday) 100.0f else 80.0f,
        isCurrentWeek = true
      )
    )
  }

  var selectedWeekIndex by remember { mutableIntStateOf(weeklyTrends.lastIndex) }
  val activeWeek = weeklyTrends.getOrElse(selectedWeekIndex) { weeklyTrends.last() }

  val recordedPresentCount = attendanceRecords.count {
    it.studentId == student.id && (it.attendanceStatus == AttendanceStatus.PRESENT || it.attendanceStatus == AttendanceStatus.LATE)
  }
  val recordedAbsentCount = attendanceRecords.count {
    it.studentId == student.id && it.attendanceStatus == AttendanceStatus.ABSENT
  }
  val recordedLeaveCount = attendanceRecords.count {
    it.studentId == student.id && it.attendanceStatus == AttendanceStatus.ON_LEAVE
  }
  val monthlyPresentDays = (19 + recordedPresentCount).coerceAtMost(26)
  val monthlyTotalDays = (20 + recordedPresentCount + recordedAbsentCount + recordedLeaveCount).coerceAtLeast(monthlyPresentDays)
  val monthlyPercentage = student.attendanceRate

  val currentWeekDays = remember(student.id, student.isPresentToday, selectedWeekIndex) {
    if (selectedWeekIndex == 2) {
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
        DayAttendanceStatus("Thu", "30 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Fri", "31 Oct", AttendanceStatus.PRESENT),
        DayAttendanceStatus("Today", "Live", if (student.isPresentToday) AttendanceStatus.PRESENT else AttendanceStatus.ABSENT)
      )
    }
  }

  val primaryBarColor = MaterialTheme.colorScheme.primary
  val secondaryBarColor = colors.secondaryBlue.copy(alpha = 0.55f)
  val guideLineColor = colors.border
  val warningLineColor = colors.warning.copy(alpha = 0.55f)
  val curveColor = colors.secondaryBlue.copy(alpha = 0.45f)

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("attendance_trend_visualization")
  ) {
    // 1. High-Level Summary Metric Card
    PremiumCard {
      SectionHeader(
        title = "Weekly Attendance",
        subtitle = "${student.name} · Class ${student.classSection}",
        icon = Icons.Outlined.Timeline,
        trailing = {
          StatusBadgePill(
            text = "${student.attendanceRate}% Avg",
            tone = if (student.attendanceRate >= 85f) BadgeTone.SUCCESS else BadgeTone.ERROR,
            icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.TrendingUp
          )
        }
      )

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        PremiumSubCard(
          contentPadding = PaddingValues(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          Text(
            text = "This Week",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${activeWeek.daysPresent} / ${activeWeek.totalDays}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.success
          )
          Text(
            text = "Days present",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
          )
        }

        PremiumSubCard(
          contentPadding = PaddingValues(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          Text(
            text = "Monthly",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${monthlyPercentage.toInt()}%",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (monthlyPercentage >= 85f) colors.textPrimary else colors.error
          )
          Text(
            text = "$monthlyPresentDays/$monthlyTotalDays days",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            maxLines = 1
          )
        }

        PremiumSubCard(
          contentPadding = PaddingValues(10.dp),
          modifier = Modifier.weight(1f)
        ) {
          Text(
            text = "Status",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = if (monthlyPercentage >= 85f) "Eligible" else "Review",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (monthlyPercentage >= 85f) colors.success else colors.error
          )
          Text(
            text = "Min 85% req",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      PremiumSubCard(
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.testTag("monthly_attendance_percentage_card")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Monthly Attendance Rate",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary
          )
          Text(
            text = "${monthlyPercentage}% · ${if (student.isPresentToday) "Present Today" else "Absent Today"}",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (student.isPresentToday) colors.success else colors.error
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
          progress = { (monthlyPercentage / 100f).coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(4.dp)),
          color = if (monthlyPercentage >= 85f) colors.success else colors.error,
          trackColor = colors.border
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 2. Interactive Multi-Week Bar & Trend Chart
    PremiumCard(modifier = Modifier.testTag("weekly_trend_chart")) {
      SectionHeader(
        title = "5-Week Progression",
        subtitle = "Tap a week pill below to inspect daily attendance",
        trailing = {
          StatusBadgePill(text = "5 Weeks", tone = BadgeTone.NAVY)
        }
      )

      Spacer(modifier = Modifier.height(16.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(128.dp)
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val canvasWidth = size.width
          val canvasHeight = size.height - 20.dp.toPx()
          val barCount = weeklyTrends.size
          val barWidth = 28.dp.toPx()
          val spacing = (canvasWidth - (barWidth * barCount)) / (barCount + 1)

          val y100 = 10.dp.toPx()
          val y85 = y100 + (canvasHeight - y100) * 0.15f

          drawLine(
            color = guideLineColor,
            start = Offset(0f, y100),
            end = Offset(canvasWidth, y100),
            strokeWidth = 1.dp.toPx()
          )
          drawLine(
            color = warningLineColor,
            start = Offset(0f, y85),
            end = Offset(canvasWidth, y85),
            strokeWidth = 1.dp.toPx()
          )

          val trendPath = Path()
          val points = weeklyTrends.mapIndexed { i, week ->
            val centerX = spacing * (i + 1) + barWidth * i + barWidth / 2
            val fraction = (week.percentage / 100.0f).coerceIn(0f, 1f)
            val barH = canvasHeight * fraction
            val topY = canvasHeight - barH + y100
            Offset(centerX, topY)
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
              color = curveColor,
              style = Stroke(width = 2.5.dp.toPx())
            )
          }

          weeklyTrends.forEachIndexed { index, week ->
            val isSelected = index == selectedWeekIndex
            val x = spacing * (index + 1) + barWidth * index
            val fraction = (week.percentage / 100.0f).coerceIn(0f, 1f)
            val barH = canvasHeight * fraction
            val y = canvasHeight - barH + y100

            drawRoundRect(
              color = if (isSelected) primaryBarColor else secondaryBarColor,
              topLeft = Offset(x, y),
              size = Size(barWidth, barH),
              cornerRadius = CornerRadius(8f, 8f)
            )

            drawCircle(
              color = if (isSelected) primaryBarColor else colors.secondaryBlue,
              radius = if (isSelected) 4.5.dp.toPx() else 3.dp.toPx(),
              center = Offset(x + barWidth / 2, y)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        weeklyTrends.forEachIndexed { index, week ->
          val isSelected = index == selectedWeekIndex
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isSelected) MaterialTheme.colorScheme.primary else colors.subCardBackground,
            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else colors.border),
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable { selectedWeekIndex = index }
              .testTag("weekly_bar_$index")
          ) {
            Column(
              modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "W${index + 1}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else colors.textPrimary
              )
              Text(
                text = "${week.percentage.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f) else colors.success
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 3. Day-by-Day Matrix
    PremiumCard(modifier = Modifier.testTag("day_status_row")) {
      SectionHeader(
        title = "Daily Breakdown · ${activeWeek.weekLabel}",
        subtitle = activeWeek.dateRangeLabel,
        trailing = {
          StatusBadgePill(
            text = if (activeWeek.percentage == 100f) "100% Present" else "${activeWeek.daysPresent} Days",
            tone = if (activeWeek.percentage == 100f) BadgeTone.SUCCESS else BadgeTone.INFO
          )
        }
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        currentWeekDays.forEach { day ->
          val isPresent = day.status == AttendanceStatus.PRESENT
          val isLeave = day.status == AttendanceStatus.ON_LEAVE

          val bg = when {
            isPresent -> colors.successContainer
            isLeave -> colors.warningContainer
            else -> colors.errorContainer
          }
          val textCol = when {
            isPresent -> colors.success
            isLeave -> colors.warning
            else -> colors.error
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = bg,
            border = BorderStroke(1.dp, textCol.copy(alpha = 0.3f)),
            modifier = Modifier.width(58.dp)
          ) {
            Column(
              modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = day.dayName,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary
              )
              Text(
                text = day.dateStr.take(2),
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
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
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = day.session.take(4),
                fontSize = 10.sp,
                color = textCol,
                fontWeight = FontWeight.Medium
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    PremiumSubCard {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = colors.success,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "JMHSS Standard: Minimum 85% cumulative attendance required for term exam eligibility. Synced with Class Teacher registers.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.textSecondary
        )
      }
    }
  }
}
