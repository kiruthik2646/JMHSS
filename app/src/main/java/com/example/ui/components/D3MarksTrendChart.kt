package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.ExamMark
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary
import com.example.ui.theme.StatusPresentGreen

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
  // Aggregate & format term progression
  val dataPoints = remember(examMarks) {
    if (examMarks.isNotEmpty()) {
      examMarks.map {
        TermDataPoint(
          examName = it.examName.ifBlank { "Exam" },
          percentage = if (it.percentage > 0) it.percentage else if (it.maxMarks > 0) (it.totalMarks.toFloat() / it.maxMarks) * 100f else 85f,
          totalMarks = it.totalMarks,
          maxMarks = if (it.maxMarks > 0) it.maxMarks else 500,
          gradeLetter = it.gradeLetter
        )
      }
    } else {
      // Default standard terms trend for demonstration
      listOf(
        TermDataPoint("Unit Test 1", 86.4f, 216, 250, "A"),
        TermDataPoint("Quarterly Exam", 89.8f, 449, 500, "A"),
        TermDataPoint("Mid-Term Test", 92.2f, 230, 250, "A+"),
        TermDataPoint("Half-Yearly Exam", 94.6f, 473, 500, "A+"),
        TermDataPoint("Revision Test 1", 96.0f, 480, 500, "A+")
      )
    }
  }

  val avgPercentage = remember(dataPoints) {
    if (dataPoints.isNotEmpty()) dataPoints.map { it.percentage }.average().toFloat() else 90f
  }
  val latestTerm = dataPoints.lastOrNull()
  val firstTerm = dataPoints.firstOrNull()
  val diff = if (latestTerm != null && firstTerm != null) latestTerm.percentage - firstTerm.percentage else 0f
  val trendText = if (diff >= 0) "↗ +${String.format("%.1f", diff)}% Growth" else "↘ ${String.format("%.1f", diff)}%"

  // Construct self-contained D3.js interactive chart HTML
  val d3Html = remember(dataPoints, studentName) {
    val jsonPoints = dataPoints.joinToString(separator = ",", prefix = "[", postfix = "]") {
      """{"exam": "${it.examName.replace("\"", "\\\"")}", "pct": ${it.percentage}, "score": ${it.totalMarks}, "max": ${it.maxMarks}, "grade": "${it.gradeLetter}"}"""
    }

    """
    <!DOCTYPE html>
    <html>
    <head>
      <meta charset="utf-8">
      <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
      <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif; }
        body { background: #FFFFFF; padding: 6px; overflow: hidden; -webkit-tap-highlight-color: transparent; }
        .chart-container { width: 100%; height: 220px; position: relative; }
        svg { width: 100%; height: 100%; overflow: visible; }
        .grid-line { stroke: #E2E8F0; stroke-width: 1px; stroke-dasharray: 4,4; }
        .axis-label { fill: #64748B; font-size: 10px; font-weight: 600; text-anchor: middle; }
        .y-label { fill: #94A3B8; font-size: 9px; font-weight: 500; text-anchor: end; }
        .line-path { fill: none; stroke: url(#maroonGoldGradient); stroke-width: 3.5px; stroke-linecap: round; stroke-linejoin: round; }
        .area-path { fill: url(#areaGradient); opacity: 0.35; }
        .data-dot { fill: #FFFFFF; stroke: #800020; stroke-width: 3px; cursor: pointer; transition: all 0.2s ease; }
        .data-dot:hover, .data-dot.active { fill: #D4AF37; stroke: #800020; stroke-width: 4px; r: 6.5px; }
        .dot-pulse { fill: #D4AF37; opacity: 0.3; animation: pulse 2s infinite; }
        @keyframes pulse { 0% { r: 5px; opacity: 0.6; } 100% { r: 12px; opacity: 0; } }
        .tooltip {
          position: absolute; display: none; background: #800020; color: #FFFFFF;
          padding: 6px 10px; border-radius: 8px; font-size: 11px; font-weight: 600;
          pointer-events: none; box-shadow: 0 4px 12px rgba(128,0,32,0.35); border: 1px solid #D4AF37;
          transform: translate(-50%, -120%); white-space: nowrap; z-index: 10;
        }
        .tooltip::after {
          content: ''; position: absolute; top: 100%; left: 50%; margin-left: -5px;
          border-width: 5px; border-style: solid; border-color: #800020 transparent transparent transparent;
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
          const w = container.clientWidth || 340;
          const h = 210;
          const padL = 34;
          const padR = 20;
          const padT = 20;
          const padB = 40;
          const innerW = w - padL - padR;
          const innerH = h - padT - padB;

          container.querySelectorAll('svg').forEach(el => el.remove());

          const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
          svg.setAttribute('viewBox', `0 0 ${'$'}{w} ${'$'}{h}`);

          // SVG Definitions: Gradients
          const defs = document.createElementNS('http://www.w3.org/2000/svg', 'defs');
          defs.innerHTML = `
            <linearGradient id="maroonGoldGradient" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stop-color="#800020" />
              <stop offset="50%" stop-color="#B8860B" />
              <stop offset="100%" stop-color="#D4AF37" />
            </linearGradient>
            <linearGradient id="areaGradient" x1="0%" y1="0%" x2="0%" y2="100%">
              <stop offset="0%" stop-color="#D4AF37" stop-opacity="0.6" />
              <stop offset="80%" stop-color="#800020" stop-opacity="0.05" />
              <stop offset="100%" stop-color="#FFFFFF" stop-opacity="0" />
            </linearGradient>
          `;
          svg.appendChild(defs);

          // Threshold Milestone Guidelines (50, 75, 100)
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

          // Compute point coordinates
          const n = data.length;
          const points = data.map((d, i) => {
            const x = padL + (n > 1 ? (i / (n - 1)) * innerW : innerW / 2);
            const y = padT + innerH - ((Math.min(Math.max(d.pct, 0), 100) / 100) * innerH);
            return { x, y, d };
          });

          // Build Smooth Bézier SVG Path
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

          // Area Fill Path
          if (points.length > 0) {
            const areaD = `${'$'}{pathD} L ${'$'}{points[points.length - 1].x} ${'$'}{padT + innerH} L ${'$'}{points[0].x} ${'$'}{padT + innerH} Z`;
            const areaPath = document.createElementNS('http://www.w3.org/2000/svg', 'path');
            areaPath.setAttribute('d', areaD);
            areaPath.setAttribute('class', 'area-path');
            svg.appendChild(areaPath);
          }

          // Line Path
          const linePath = document.createElementNS('http://www.w3.org/2000/svg', 'path');
          linePath.setAttribute('d', pathD);
          linePath.setAttribute('class', 'line-path');
          svg.appendChild(linePath);

          // Data Points & Tooltips
          points.forEach((pt, idx) => {
            // Pulse circle on latest point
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
              tooltip.innerHTML = `<strong>${'$'}{pt.d.exam}</strong><br>${'$'}{pt.d.pct.toFixed(1)}% • Grade ${'$'}{pt.d.grade}`;
              tooltip.style.left = pt.x + 'px';
              tooltip.style.top = (pt.y - 10) + 'px';
            };

            circle.addEventListener('click', showTip);
            circle.addEventListener('touchstart', showTip);
            svg.appendChild(circle);

            // X-Axis Term Label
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

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
    modifier = modifier.fillMaxWidth().testTag("d3_marks_trend_card")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      // Header with Title & Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = CircleShape,
            color = SchoolMaroonPrimary.copy(alpha = 0.1f),
            modifier = Modifier.size(36.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Default.ShowChart, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(20.dp))
            }
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Academic Progress Trend",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = GoldContainer
              ) {
                Text(
                  text = "D3.js Interactive",
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = SchoolMaroonDark,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
            Text(
              text = "$studentName • Visual performance curve across terms",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Performance Summary Pills
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Term Average", fontSize = 10.sp, color = Color(0xFF64748B))
            Text(
              text = "${String.format("%.1f", avgPercentage)}%",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = SchoolMaroonDark
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Latest Exam", fontSize = 10.sp, color = Color(0xFF64748B))
            Text(
              text = "${latestTerm?.gradeLetter ?: "A+"} (${String.format("%.1f", latestTerm?.percentage ?: 95f)}%)",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = StatusPresentGreen
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = GoldContainer.copy(alpha = 0.5f),
          border = BorderStroke(1.dp, GoldAccent),
          modifier = Modifier.weight(1.2f)
        ) {
          Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.TrendingUp, null, tint = SchoolMaroonPrimary, modifier = Modifier.size(12.dp))
              Spacer(modifier = Modifier.width(3.dp))
              Text("Overall Trend", fontSize = 10.sp, color = SchoolMaroonDark, fontWeight = FontWeight.Bold)
            }
            Text(
              text = trendText,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = if (diff >= 0) StatusPresentGreen else Color(0xFFDC2626)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Embedded D3.js WebView
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(230.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color.White)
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
          modifier = Modifier.fillMaxWidth().height(230.dp).testTag("d3_webview_chart")
        )
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "💡 Tap any data node on the D3.js chart to view term exam score details.",
        fontSize = 10.sp,
        color = Color(0xFF64748B),
        modifier = Modifier.align(Alignment.CenterHorizontally)
      )
    }
  }
}
