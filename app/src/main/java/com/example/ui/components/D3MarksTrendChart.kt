package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.ExamMark
import com.example.ui.theme.appColors

data class TermDataPoint(
  val examName: String,
  val percentage: Float,
  val totalMarks: Int,
  val maxMarks: Int,
  val gradeLetter: String
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun D3MarksTrendChart(
  studentName: String,
  examMarks: List<ExamMark>,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.appColors
  val dataPoints = remember(examMarks) {
    examMarks.map {
      TermDataPoint(
        examName = it.examName.ifBlank { "Exam" },
        percentage = if (it.percentage > 0) it.percentage else if (it.maxMarks > 0) (it.totalMarks.toFloat() / it.maxMarks) * 100f else 0f,
        totalMarks = it.totalMarks,
        maxMarks = if (it.maxMarks > 0) it.maxMarks else 500,
        gradeLetter = it.gradeLetter
      )
    }
  }

  if (dataPoints.isEmpty()) {
    EmptyStateCard(
      icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.ShowChart,
      title = "Academic Progress Trend",
      description = "No exam marks published yet for $studentName. Marks entered by teachers will appear on this trend chart.",
      modifier = modifier.testTag("d3_marks_trend_card")
    )
    return
  }

  val avgPercentage = remember(dataPoints) {
    if (dataPoints.isNotEmpty()) dataPoints.map { it.percentage }.average().toFloat() else 0f
  }
  val latestTerm = dataPoints.lastOrNull()
  val firstTerm = dataPoints.firstOrNull()
  val diff = if (latestTerm != null && firstTerm != null) latestTerm.percentage - firstTerm.percentage else 0f
  val trendText = if (diff >= 0) "+${String.format("%.1f", diff)}%" else "${String.format("%.1f", diff)}%"

  val isDark = colors.isDark
  val d3Html = remember(dataPoints, studentName, isDark) {
    val jsonPoints = dataPoints.joinToString(separator = ",", prefix = "[", postfix = "]") {
      """{"exam": "${it.examName.replace("\"", "\\\"")}", "pct": ${it.percentage}, "score": ${it.totalMarks}, "max": ${it.maxMarks}, "grade": "${it.gradeLetter}"}"""
    }
    val bgHex = if (isDark) "#132033" else "#FFFFFF"
    val gridHex = if (isDark) "#24354D" else "#E7EBF0"
    val axisHex = if (isDark) "#9AA8BC" else "#778397"
    val lineStartHex = if (isDark) "#8FB4DF" else "#14243A"
    val lineEndHex = if (isDark) "#6B99CC" else "#315E91"
    val dotFillHex = if (isDark) "#132033" else "#FFFFFF"
    val dotStrokeHex = if (isDark) "#8FB4DF" else "#14243A"
    val tooltipBgHex = if (isDark) "#0C1522" else "#14243A"

    """
    <!DOCTYPE html>
    <html>
    <head>
      <meta charset="utf-8">
      <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
      <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Inter', -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif; }
        body { background: $bgHex; padding: 4px; overflow: hidden; -webkit-tap-highlight-color: transparent; }
        .chart-container { width: 100%; height: 214px; position: relative; }
        svg { width: 100%; height: 100%; overflow: visible; }
        .grid-line { stroke: $gridHex; stroke-width: 1px; stroke-dasharray: 4,4; }
        .axis-label { fill: $axisHex; font-size: 10px; font-weight: 500; text-anchor: middle; }
        .y-label { fill: $axisHex; font-size: 9px; font-weight: 500; text-anchor: end; }
        .line-path { fill: none; stroke: url(#navyBlueGradient); stroke-width: 3px; stroke-linecap: round; stroke-linejoin: round; }
        .area-path { fill: url(#areaGradient); opacity: 0.25; }
        .data-dot { fill: $dotFillHex; stroke: $dotStrokeHex; stroke-width: 2.5px; cursor: pointer; transition: all 0.2s ease; }
        .data-dot:hover, .data-dot.active { fill: $lineEndHex; stroke: $dotStrokeHex; stroke-width: 3px; r: 6px; }
        .dot-pulse { fill: $lineEndHex; opacity: 0.25; animation: pulse 2s infinite; }
        @keyframes pulse { 0% { r: 5px; opacity: 0.55; } 100% { r: 12px; opacity: 0; } }
        .tooltip {
          position: absolute; display: none; background: $tooltipBgHex; color: #FFFFFF;
          padding: 6px 10px; border-radius: 8px; font-size: 11px; font-weight: 600;
          pointer-events: none; box-shadow: 0 4px 12px rgba(20,36,58,0.22); border: 1px solid #315E91;
          transform: translate(-50%, -120%); white-space: nowrap; z-index: 10;
        }
        .tooltip::after {
          content: ''; position: absolute; top: 100%; left: 50%; margin-left: -5px;
          border-width: 5px; border-style: solid; border-color: $tooltipBgHex transparent transparent transparent;
        }
      </style>
    </head>
    <body>
      <div class="chart-container" id="chart">
        <div id="tooltip" class="tooltip"></div>
      </div>

      <script>
        const data = $jsonPoints;
        const container = document.getElementById('chart');
        const tooltip = document.getElementById('tooltip');

        function renderChart() {
          const w = container.clientWidth || 320;
          const h = 206;
          const padL = 34;
          const padR = 18;
          const padT = 18;
          const padB = 36;
          const innerW = w - padL - padR;
          const innerH = h - padT - padB;

          container.querySelectorAll('svg').forEach(el => el.remove());

          const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
          svg.setAttribute('viewBox', `0 0 ${'$'}{w} ${'$'}{h}`);

          const defs = document.createElementNS('http://www.w3.org/2000/svg', 'defs');
          defs.innerHTML = `
            <linearGradient id="navyBlueGradient" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stop-color="$lineStartHex" />
              <stop offset="100%" stop-color="$lineEndHex" />
            </linearGradient>
            <linearGradient id="areaGradient" x1="0%" y1="0%" x2="0%" y2="100%">
              <stop offset="0%" stop-color="$lineEndHex" stop-opacity="0.45" />
              <stop offset="100%" stop-color="$bgHex" stop-opacity="0" />
            </linearGradient>
          `;
          svg.appendChild(defs);

          [50, 75, 100].forEach(level => {
            const y = padT + innerH - (level / 100 * innerH);
            const line = document.createElementNS('http://www.w3.org/2000/svg', 'line');
            line.setAttribute('x1', padL);
            line.setAttribute('y1', y);
            line.setAttribute('x2', w - padR);
            line.setAttribute('y2', y);
            line.setAttribute('class', 'grid-line');
            svg.appendChild(line);

            const txt = document.createElementNS('http://www.w3.org/2000/svg', 'text');
            txt.setAttribute('x', padL - 5);
            txt.setAttribute('y', y + 3);
            txt.setAttribute('class', 'y-label');
            txt.textContent = level + '%';
            svg.appendChild(txt);
          });

          const n = data.length;
          const points = data.map((d, i) => {
            const x = padL + (n > 1 ? (i / (n - 1)) * innerW : innerW / 2);
            const y = padT + innerH - ((Math.min(Math.max(d.pct, 0), 100) / 100) * innerH);
            return { x, y, d };
          });

          let pathD = '';
          if (points.length > 0) {
            pathD = `M ${'$'}{points[0].x} ${'$'}{points[0].y}`;
            for (let i = 0; i < points.length - 1; i++) {
              const p0 = points[i];
              const p1 = points[i + 1];
              const mx = (p0.x + p1.x) / 2;
              pathD += ` C ${'$'}{mx} ${'$'}{p0.y}, ${'$'}{mx} ${'$'}{p1.y}, ${'$'}{p1.x} ${'$'}{p1.y}`;
            }
          }

          if (points.length > 0) {
            const areaD = `${'$'}{pathD} L ${'$'}{points[points.length - 1].x} ${'$'}{padT + innerH} L ${'$'}{points[0].x} ${'$'}{padT + innerH} Z`;
            const areaPath = document.createElementNS('http://www.w3.org/2000/svg', 'path');
            areaPath.setAttribute('d', areaD);
            areaPath.setAttribute('class', 'area-path');
            svg.appendChild(areaPath);
          }

          const linePath = document.createElementNS('http://www.w3.org/2000/svg', 'path');
          linePath.setAttribute('d', pathD);
          linePath.setAttribute('class', 'line-path');
          svg.appendChild(linePath);

          points.forEach((pt, idx) => {
            if (idx === points.length - 1) {
              const pulse = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
              pulse.setAttribute('cx', pt.x);
              pulse.setAttribute('cy', pt.y);
              pulse.setAttribute('class', 'dot-pulse');
              svg.appendChild(pulse);
            }

            const circle = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
            circle.setAttribute('cx', pt.x);
            circle.setAttribute('cy', pt.y);
            circle.setAttribute('r', '5');
            circle.setAttribute('class', 'data-dot');

            const showTip = () => {
              tooltip.style.display = 'block';
              tooltip.innerHTML = `<strong>${'$'}{pt.d.exam}</strong><br>${'$'}{pt.d.pct.toFixed(1)}% · Grade ${'$'}{pt.d.grade}`;
              tooltip.style.left = pt.x + 'px';
              tooltip.style.top = (pt.y - 10) + 'px';
            };

            circle.addEventListener('click', showTip);
            circle.addEventListener('touchstart', showTip);
            svg.appendChild(circle);

            const lbl = document.createElementNS('http://www.w3.org/2000/svg', 'text');
            lbl.setAttribute('x', pt.x);
            lbl.setAttribute('y', padT + innerH + 18);
            lbl.setAttribute('class', 'axis-label');
            const shortName = pt.d.exam.replace('Examination', 'Exam').replace('Assessment', 'Test');
            lbl.textContent = shortName.length > 10 ? shortName.substring(0, 9) + '..' : shortName;
            svg.appendChild(lbl);
          });

          container.appendChild(svg);
        }

        renderChart();
        window.addEventListener('resize', renderChart);
      </script>
    </body>
    </html>
    """.trimIndent()
  }

  PremiumCard(modifier = modifier.testTag("d3_marks_trend_card")) {
    SectionHeader(
      title = "Academic Progress Trend",
      subtitle = "$studentName · Performance curve across terms",
      icon = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.ShowChart,
      trailing = {
        StatusBadgePill(text = "Interactive", tone = BadgeTone.INFO)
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
          text = "Term Avg",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "${String.format("%.1f", avgPercentage)}%",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.textPrimary
        )
      }

      PremiumSubCard(
        contentPadding = PaddingValues(10.dp),
        modifier = Modifier.weight(1f)
      ) {
        Text(
          text = "Latest",
          style = MaterialTheme.typography.labelSmall,
          color = colors.textSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = latestTerm?.let { "${it.gradeLetter} · ${String.format("%.0f", it.percentage)}%" } ?: "N/A",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.success,
          maxLines = 1
        )
      }

      PremiumSubCard(
        contentPadding = PaddingValues(10.dp),
        containerColor = if (diff >= 0) colors.successContainer else colors.errorContainer,
        borderColor = (if (diff >= 0) colors.success else colors.error).copy(alpha = 0.25f),
        modifier = Modifier.weight(1f)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "Delta",
            style = MaterialTheme.typography.labelSmall,
            color = if (diff >= 0) colors.success else colors.error
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = trendText,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = if (diff >= 0) colors.success else colors.error,
          maxLines = 1
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(220.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(colors.cardBackground)
    ) {
      AndroidView(
        factory = { ctx ->
          WebView(ctx).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            setBackgroundColor(0)
            loadDataWithBaseURL("https://jayanthimatric.edu.in", d3Html, "text/html", "UTF-8", null)
          }
        },
        update = { webView ->
          webView.loadDataWithBaseURL("https://jayanthimatric.edu.in", d3Html, "text/html", "UTF-8", null)
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(220.dp)
          .testTag("d3_webview_chart")
      )
    }

    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.align(Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Outlined.TrendingUp,
        contentDescription = null,
        tint = colors.textSecondary,
        modifier = Modifier.padding(end = 4.dp).height(14.dp)
      )
      Text(
        text = "Tap any point on the chart to inspect term score details",
        style = MaterialTheme.typography.labelSmall,
        color = colors.textSecondary
      )
    }
  }
}
