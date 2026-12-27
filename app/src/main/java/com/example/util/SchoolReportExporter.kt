package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.AttendanceRecord
import com.example.data.model.DigitalProgressReport
import com.example.data.model.ExamMark
import com.example.data.model.SchoolConstants
import com.example.data.model.Student
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportResult(
  val file: File,
  val mimeType: String,
  val displayTitle: String
)

object SchoolReportExporter {

  private const val PAGE_WIDTH = 595 // A4 width in points (72 dpi)
  private const val PAGE_HEIGHT = 842 // A4 height in points (72 dpi)
  private const val MARGIN_X = 40f

  private fun exportsDir(context: Context): File {
    val dir = File(context.filesDir, "exports")
    if (!dir.exists()) dir.mkdirs()
    return dir
  }

  private fun sanitizeFileName(raw: String): String =
    raw.lowercase(Locale.ROOT)
      .replace(Regex("[^a-z0-9]+"), "_")
      .trim('_')
      .take(48)
      .ifBlank { "jmhss_export" }

  private fun escapeCsv(value: String): String {
    val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
    val escaped = value.replace("\"", "\"\"")
    return if (needsQuotes) "\"$escaped\"" else escaped
  }

  private fun nowStamp(): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

  private fun fileStamp(): String =
    SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())

  fun exportProgressReportPdf(
    context: Context,
    report: DigitalProgressReport
  ): ExportResult {
    val outFile = File(exportsDir(context), "report_${sanitizeFileName(report.studentName)}_${fileStamp()}.pdf")
    try {
      val doc = PdfDocument()
      val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
      val page = doc.startPage(pageInfo)
      val canvas = page.canvas

      val navyPaint = Paint().apply {
        color = Color.rgb(16, 44, 87)
        style = Paint.Style.FILL
      }
      val headerTitlePaint = Paint().apply {
        color = Color.WHITE
        textSize = 16f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
      val headerSubPaint = Paint().apply {
        color = Color.rgb(219, 234, 254)
        textSize = 10f
        isAntiAlias = true
      }
      val sectionPaint = Paint().apply {
        color = Color.rgb(16, 44, 87)
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
      val labelPaint = Paint().apply {
        color = Color.rgb(71, 85, 105)
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
      }
      val bodyPaint = Paint().apply {
        color = Color.rgb(15, 23, 42)
        textSize = 10.5f
        isAntiAlias = true
      }
      val linePaint = Paint().apply {
        color = Color.rgb(203, 213, 225)
        strokeWidth = 1f
      }
      val altRowPaint = Paint().apply {
        color = Color.rgb(241, 245, 249)
        style = Paint.Style.FILL
      }

      canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 96f, navyPaint)
      canvas.drawText(SchoolConstants.SCHOOL_NAME, MARGIN_X, 34f, headerTitlePaint)
      canvas.drawText("Arulpuram, Palladam Road, Tiruppur – 641605 • ${SchoolConstants.MOTTO}", MARGIN_X, 54f, headerSubPaint)
      canvas.drawText("OFFICIAL DIGITAL PROGRESS REPORT CARD", MARGIN_X, 74f, headerSubPaint)

      var y = 128f
      canvas.drawText("Student Details", MARGIN_X, y, sectionPaint)
      y += 10f
      canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
      y += 20f

      canvas.drawText("Student Name:", MARGIN_X, y, labelPaint)
      canvas.drawText(report.studentName.ifBlank { "Student" }, 145f, y, bodyPaint)
      canvas.drawText("Class & Section:", 330f, y, labelPaint)
      canvas.drawText("${report.grade}-${report.section}", 430f, y, bodyPaint)
      y += 18f

      canvas.drawText("Examination:", MARGIN_X, y, labelPaint)
      canvas.drawText(report.examName, 145f, y, bodyPaint)
      canvas.drawText("Term:", 330f, y, labelPaint)
      canvas.drawText(report.term, 430f, y, bodyPaint)
      y += 18f

      canvas.drawText("Report Date:", MARGIN_X, y, labelPaint)
      canvas.drawText(report.reportDate.ifBlank { nowStamp() }, 145f, y, bodyPaint)
      canvas.drawText("Grade Awarded:", 330f, y, labelPaint)
      canvas.drawText(report.gradeLetter, 430f, y, sectionPaint)
      y += 30f

      canvas.drawText("Subject-Wise Performance", MARGIN_X, y, sectionPaint)
      y += 10f
      canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 24f, navyPaint)
      canvas.drawText("Subject", MARGIN_X + 12f, y + 16f, headerSubPaint)
      canvas.drawText("Marks Obtained", 330f, y + 16f, headerSubPaint)
      canvas.drawText("Max Marks", 460f, y + 16f, headerSubPaint)
      y += 24f

      val subjects = report.subjectMarks.entries.toList()
      val maxPerSubject = if (subjects.isNotEmpty() && report.maxMarks > 0) {
        (report.maxMarks / subjects.size).coerceAtLeast(1)
      } else 100

      subjects.forEachIndexed { idx, (subject, marks) ->
        if (idx % 2 == 1) {
          canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 22f, altRowPaint)
        }
        canvas.drawText(subject, MARGIN_X + 12f, y + 15f, bodyPaint)
        canvas.drawText(marks.toString(), 350f, y + 15f, bodyPaint)
        canvas.drawText(maxPerSubject.toString(), 475f, y + 15f, bodyPaint)
        y += 22f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
      }

      if (subjects.isEmpty()) {
        canvas.drawText("No subject marks recorded yet.", MARGIN_X + 12f, y + 16f, bodyPaint)
        y += 24f
      }

      canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 26f, altRowPaint)
      canvas.drawText("TOTAL", MARGIN_X + 12f, y + 17f, labelPaint)
      canvas.drawText("${report.totalMarks} / ${report.maxMarks}", 330f, y + 17f, sectionPaint)
      canvas.drawText(String.format(Locale.US, "%.1f%%", report.percentage), 460f, y + 17f, sectionPaint)
      y += 46f

      canvas.drawText("Teacher Evaluation & Remarks", MARGIN_X, y, sectionPaint)
      y += 10f
      canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
      y += 18f

      y = drawWrappedText(canvas, "Feedback: ${report.qualitativeFeedback.ifBlank { "Good consistent academic progress." }}", MARGIN_X, y, PAGE_WIDTH - MARGIN_X * 2, bodyPaint)
      y = drawWrappedText(canvas, "Strengths: ${report.academicStrengths.ifBlank { "Active class participation." }}", MARGIN_X, y + 4f, PAGE_WIDTH - MARGIN_X * 2, bodyPaint)
      y = drawWrappedText(canvas, "Areas to Improve: ${report.areasForImprovement.ifBlank { "Continue regular revision." }}", MARGIN_X, y + 4f, PAGE_WIDTH - MARGIN_X * 2, bodyPaint)
      drawWrappedText(canvas, "Conduct: ${report.teacherConductRemarks.ifBlank { "Satisfactory." }}", MARGIN_X, y + 4f, PAGE_WIDTH - MARGIN_X * 2, bodyPaint)

      val sigY = (PAGE_HEIGHT - 95).toFloat()
      canvas.drawLine(MARGIN_X, sigY, 190f, sigY, linePaint)
      canvas.drawText("Class Teacher: ${report.teacherName.ifBlank { "Faculty" }}", MARGIN_X, sigY + 14f, labelPaint)

      canvas.drawLine(PAGE_WIDTH - 210f, sigY, PAGE_WIDTH - MARGIN_X, sigY, linePaint)
      val principalStatus = if (report.principalSignature) "Principal (Digitally Verified)" else "Principal Signature"
      canvas.drawText(principalStatus, PAGE_WIDTH - 210f, sigY + 14f, labelPaint)

      canvas.drawText("Generated from JMHSS Official App • ${nowStamp()}", MARGIN_X, PAGE_HEIGHT - 36f, labelPaint)

      doc.finishPage(page)
      FileOutputStream(outFile).use { doc.writeTo(it) }
      doc.close()
    } catch (_: Throwable) {
      val lines = buildList {
        add(SchoolConstants.SCHOOL_NAME)
        add("Official Digital Progress Report Card")
        add("Student: ${report.studentName} | Class: ${report.grade}-${report.section}")
        add("Exam: ${report.examName} (${report.term}) | Date: ${report.reportDate.ifBlank { nowStamp() }}")
        add("------------------------------------------------")
        report.subjectMarks.forEach { (s, m) -> add("$s: $m") }
        add("Total: ${report.totalMarks} / ${report.maxMarks} (${String.format(Locale.US, "%.1f%%", report.percentage)}) Grade: ${report.gradeLetter}")
        add("Feedback: ${report.qualitativeFeedback}")
        add("Teacher: ${report.teacherName}")
      }
      writeFallbackPdf(outFile, lines)
    }

    return ExportResult(
      file = outFile,
      mimeType = "application/pdf",
      displayTitle = "${report.studentName} – ${report.examName} Report Card"
    )
  }

  fun exportAttendancePdf(
    context: Context,
    title: String,
    subtitle: String,
    records: List<AttendanceRecord>
  ): ExportResult {
    val outFile = File(exportsDir(context), "attendance_${sanitizeFileName(title)}_${fileStamp()}.pdf")
    try {
      val doc = PdfDocument()
      val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
      var page = doc.startPage(pageInfo)
      var canvas = page.canvas

      val navyPaint = Paint().apply { color = Color.rgb(16, 44, 87); style = Paint.Style.FILL }
      val headerTitlePaint = Paint().apply {
        color = Color.WHITE; textSize = 15f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true
      }
      val headerSubPaint = Paint().apply { color = Color.rgb(219, 234, 254); textSize = 10f; isAntiAlias = true }
      val bodyPaint = Paint().apply { color = Color.rgb(15, 23, 42); textSize = 9.5f; isAntiAlias = true }
      val labelPaint = Paint().apply {
        color = Color.rgb(16, 44, 87); textSize = 10f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); isAntiAlias = true
      }
      val altRowPaint = Paint().apply { color = Color.rgb(241, 245, 249); style = Paint.Style.FILL }
      val linePaint = Paint().apply { color = Color.rgb(203, 213, 225); strokeWidth = 0.8f }

      fun drawPageHeader(pageCanvas: android.graphics.Canvas) {
        pageCanvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 84f, navyPaint)
        pageCanvas.drawText(SchoolConstants.SCHOOL_NAME, MARGIN_X, 30f, headerTitlePaint)
        pageCanvas.drawText("$title • $subtitle", MARGIN_X, 50f, headerSubPaint)
        pageCanvas.drawText("Generated: ${nowStamp()}", MARGIN_X, 68f, headerSubPaint)
      }

      fun drawTableHeader(pageCanvas: android.graphics.Canvas, topY: Float): Float {
        pageCanvas.drawRect(MARGIN_X, topY, PAGE_WIDTH - MARGIN_X, topY + 22f, navyPaint)
        pageCanvas.drawText("Date", MARGIN_X + 8f, topY + 15f, headerSubPaint)
        pageCanvas.drawText("Student", 125f, topY + 15f, headerSubPaint)
        pageCanvas.drawText("Class", 275f, topY + 15f, headerSubPaint)
        pageCanvas.drawText("Session", 335f, topY + 15f, headerSubPaint)
        pageCanvas.drawText("Status", 415f, topY + 15f, headerSubPaint)
        pageCanvas.drawText("Remarks", 480f, topY + 15f, headerSubPaint)
        return topY + 22f
      }

      drawPageHeader(canvas)

      val presentCount = records.count { it.status == "PRESENT" }
      val absentCount = records.count { it.status == "ABSENT" }
      val lateCount = records.count { it.status == "LATE" }
      val leaveCount = records.count { it.status == "ON_LEAVE" }
      canvas.drawText(
        "Summary: Total ${records.size}  |  Present: $presentCount  |  Absent: $absentCount  |  Late: $lateCount  |  Leave: $leaveCount",
        MARGIN_X, 108f, labelPaint
      )

      var y = drawTableHeader(canvas, 122f)
      var pageNum = 1

      if (records.isEmpty()) {
        canvas.drawText("No attendance records available for this selection.", MARGIN_X + 8f, y + 18f, bodyPaint)
      } else {
        records.sortedByDescending { it.date }.forEachIndexed { idx, rec ->
          if (y > PAGE_HEIGHT - 60f) {
            doc.finishPage(page)
            pageNum += 1
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            canvas = page.canvas
            drawPageHeader(canvas)
            y = drawTableHeader(canvas, 100f)
          }
          if (idx % 2 == 1) {
            canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 20f, altRowPaint)
          }
          canvas.drawText(rec.date.take(12), MARGIN_X + 8f, y + 14f, bodyPaint)
          canvas.drawText(rec.studentName.take(22), 125f, y + 14f, bodyPaint)
          canvas.drawText("${rec.grade}-${rec.section}".take(8), 275f, y + 14f, bodyPaint)
          canvas.drawText(rec.session.take(10), 335f, y + 14f, bodyPaint)
          canvas.drawText(rec.status.take(10), 415f, y + 14f, bodyPaint)
          canvas.drawText(rec.reason.take(14), 480f, y + 14f, bodyPaint)
          y += 20f
          canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, linePaint)
        }
      }

      doc.finishPage(page)
      FileOutputStream(outFile).use { doc.writeTo(it) }
      doc.close()
    } catch (_: Throwable) {
      val lines = buildList {
        add(SchoolConstants.SCHOOL_NAME)
        add("$title - $subtitle")
        add("Generated: ${nowStamp()}")
        add("------------------------------------------------")
        records.forEach { r ->
          add("${r.date} | ${r.studentName} (${r.grade}-${r.section}) | ${r.status} | ${r.reason}")
        }
      }
      writeFallbackPdf(outFile, lines)
    }

    return ExportResult(
      file = outFile,
      mimeType = "application/pdf",
      displayTitle = "$title – Attendance Report"
    )
  }

  fun exportReportCardsCsv(
    context: Context,
    title: String,
    marks: List<ExamMark>,
    reports: List<DigitalProgressReport> = emptyList()
  ): ExportResult {
    val sb = StringBuilder()
    sb.appendLine("Student Name,Class,Section,Exam,Subject,Marks Obtained,Total Marks,Max Marks,Percentage,Grade,Remarks")
    if (reports.isNotEmpty()) {
      reports.forEach { rep ->
        if (rep.subjectMarks.isEmpty()) {
          sb.appendLine(
            listOf(
              rep.studentName, rep.grade, rep.section, rep.examName, "Overall",
              rep.totalMarks.toString(), rep.totalMarks.toString(), rep.maxMarks.toString(),
              String.format(Locale.US, "%.1f", rep.percentage), rep.gradeLetter, rep.qualitativeFeedback
            ).joinToString(",") { escapeCsv(it) }
          )
        } else {
          rep.subjectMarks.forEach { (subj, score) ->
            sb.appendLine(
              listOf(
                rep.studentName, rep.grade, rep.section, rep.examName, subj,
                score.toString(), rep.totalMarks.toString(), rep.maxMarks.toString(),
                String.format(Locale.US, "%.1f", rep.percentage), rep.gradeLetter, rep.qualitativeFeedback
              ).joinToString(",") { escapeCsv(it) }
            )
          }
        }
      }
    } else {
      marks.forEach { m ->
        if (m.subjectMarks.isEmpty()) {
          sb.appendLine(
            listOf(
              m.studentName, m.grade, m.section, m.examName, "Overall",
              m.totalMarks.toString(), m.totalMarks.toString(), m.maxMarks.toString(),
              String.format(Locale.US, "%.1f", m.percentage), m.gradeLetter, ""
            ).joinToString(",") { escapeCsv(it) }
          )
        } else {
          m.subjectMarks.forEach { (subj, score) ->
            sb.appendLine(
              listOf(
                m.studentName, m.grade, m.section, m.examName, subj,
                score.toString(), m.totalMarks.toString(), m.maxMarks.toString(),
                String.format(Locale.US, "%.1f", m.percentage), m.gradeLetter, ""
              ).joinToString(",") { escapeCsv(it) }
            )
          }
        }
      }
    }

    val outFile = File(exportsDir(context), "report_cards_${sanitizeFileName(title)}_${fileStamp()}.csv")
    outFile.writeText(sb.toString(), Charsets.UTF_8)
    return ExportResult(outFile, "text/csv", "$title – Report Cards CSV")
  }

  fun exportAttendanceCsv(
    context: Context,
    title: String,
    records: List<AttendanceRecord>,
    students: List<Student> = emptyList()
  ): ExportResult {
    val sb = StringBuilder()
    sb.appendLine("Date,Student Name,Grade,Section,Session,Status,Remarks,Marked By")
    records.sortedByDescending { it.date }.forEach { rec ->
      sb.appendLine(
        listOf(
          rec.date, rec.studentName, rec.grade, rec.section,
          rec.session, rec.status, rec.reason, rec.markedByTeacherId
        ).joinToString(",") { escapeCsv(it) }
      )
    }
    if (records.isEmpty() && students.isNotEmpty()) {
      students.forEach { st ->
        sb.appendLine(
          listOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
            st.name, st.grade, st.section, "FULL_DAY",
            if (st.isPresentToday) "PRESENT" else "ABSENT", "", ""
          ).joinToString(",") { escapeCsv(it) }
        )
      }
    }

    val outFile = File(exportsDir(context), "attendance_${sanitizeFileName(title)}_${fileStamp()}.csv")
    outFile.writeText(sb.toString(), Charsets.UTF_8)
    return ExportResult(outFile, "text/csv", "$title – Attendance CSV")
  }

  fun shareExportedFile(context: Context, exportResult: ExportResult) {
    val uri = FileProvider.getUriForFile(
      context,
      "${context.packageName}.fileprovider",
      exportResult.file
    )
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = exportResult.mimeType
      putExtra(Intent.EXTRA_STREAM, uri)
      putExtra(Intent.EXTRA_SUBJECT, exportResult.displayTitle)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(shareIntent, "Share ${exportResult.displayTitle}").apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
  }

  private fun drawWrappedText(
    canvas: android.graphics.Canvas,
    text: String,
    startX: Float,
    startY: Float,
    maxWidth: Float,
    paint: Paint
  ): Float {
    var y = startY
    val words = text.split(" ")
    val line = StringBuilder()
    for (word in words) {
      val candidate = if (line.isEmpty()) word else "$line $word"
      if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
        canvas.drawText(line.toString(), startX, y, paint)
        y += 15f
        line.clear()
        line.append(word)
      } else {
        line.clear()
        line.append(candidate)
      }
    }
    if (line.isNotEmpty()) {
      canvas.drawText(line.toString(), startX, y, paint)
      y += 15f
    }
    return y
  }

  private fun writeFallbackPdf(outFile: File, lines: List<String>) {
    fun escPdf(s: String): String =
      s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)").replace(Regex("[^\\x20-\\x7E]"), " ")

    val streamBody = buildString {
      append("BT /F1 11 Tf 40 790 Td 16 TL\n")
      lines.take(44).forEach { ln ->
        append("(${escPdf(ln)}) Tj T*\n")
      }
      append("ET\n")
    }
    val streamBytes = streamBody.toByteArray(Charsets.US_ASCII)
    val objects = listOf(
      "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n",
      "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n",
      "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n",
      "4 0 obj << /Length ${streamBytes.size} >> stream\n$streamBody\nendstream endobj\n",
      "5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n"
    )
    val pdf = StringBuilder("%PDF-1.4\n")
    val offsets = mutableListOf(0)
    objects.forEach { obj ->
      offsets.add(pdf.length)
      pdf.append(obj)
    }
    val xrefOffset = pdf.length
    pdf.append("xref\n0 ${objects.size + 1}\n")
    pdf.append("0000000000 65535 f \n")
    offsets.drop(1).forEach { off ->
      pdf.append(String.format(Locale.US, "%010d 00000 n \n", off))
    }
    pdf.append("trailer << /Size ${objects.size + 1} /Root 1 0 R >>\nstartxref\n$xrefOffset\n%%EOF\n")
    outFile.writeText(pdf.toString(), Charsets.US_ASCII)
  }
}
