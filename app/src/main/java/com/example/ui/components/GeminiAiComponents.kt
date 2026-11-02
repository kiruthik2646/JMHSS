package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Student
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.SchoolMaroonDark
import com.example.ui.theme.SchoolMaroonPrimary

/**
 * UI State for Gemini API Operations
 */
sealed interface AiUiState {
  data object Idle : AiUiState
  data object Loading : AiUiState
  data class Success(val response: String) : AiUiState
  data class Error(val message: String) : AiUiState
}

/**
 * Dialog displaying Gemini-powered student academic analysis & revision guidance.
 */
@Composable
fun GeminiAcademicInsightsDialog(
  student: Student,
  uiState: AiUiState,
  onDismiss: () -> Unit,
  onRetry: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("gemini_academic_insights_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(
                    listOf(SchoolMaroonPrimary, Color(0xFF9333EA), GoldAccent)
                  )
                ),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Gemini AI",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Gemini Academic Advisor",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(
                text = "Powered by Gemini 3.8 Flash • JMHSS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Student Mini Badge
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = GoldContainer.copy(alpha = 0.5f),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("🎓", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "${student.name} • Class ${student.classSection} (Roll No. ${student.rollNo})",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = SchoolMaroonDark
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Content Body
        when (uiState) {
          is AiUiState.Loading -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              CircularProgressIndicator(
                color = SchoolMaroonPrimary,
                modifier = Modifier.size(42.dp)
              )
              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = "Analyzing student marks & attendance with Gemini AI...",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          is AiUiState.Error -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "Analysis Notice: ${uiState.message}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
              )
              Spacer(modifier = Modifier.height(14.dp))
              Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary)
              ) {
                Text("Retry Analysis")
              }
            }
          }

          is AiUiState.Success -> {
            val scrollState = rememberScrollState()
            Box(
              modifier = Modifier
                .weight(1f, fill = false)
                .height(380.dp)
                .verticalScroll(scrollState)
            ) {
              Text(
                text = uiState.response,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }

          is AiUiState.Idle -> {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 30.dp),
              contentAlignment = Alignment.Center
            ) {
              Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary)
              ) {
                Icon(Icons.Default.AutoAwesome, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate AI Report")
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Done")
        }
      }
    }
  }
}

/**
 * AI Homework & Study Assistant Sheet/Dialog with streaming Gemini response.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiStudyAssistantDialog(
  studentClass: String,
  streamingResponse: String,
  isLoading: Boolean,
  onAskQuestion: (subject: String, question: String) -> Unit,
  onDismiss: () -> Unit
) {
  var selectedSubject by remember { mutableStateOf("Mathematics") }
  var questionText by remember { mutableStateOf("") }
  val subjects = listOf("Mathematics", "Science", "Tamil", "English", "Social Science")

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("gemini_study_assistant_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF9333EA)))),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Psychology, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Gemini Study Assistant",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SchoolMaroonPrimary
              )
              Text(
                text = "Class $studentClass • Tamil Nadu Curriculum",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close")
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Subject selector pills
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          subjects.take(3).forEach { sub ->
            FilterChip(
              selected = selectedSubject == sub,
              onClick = { selectedSubject = sub },
              label = { Text(sub, fontSize = 11.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = SchoolMaroonPrimary,
                selectedLabelColor = Color.White
              )
            )
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          subjects.drop(3).forEach { sub ->
            FilterChip(
              selected = selectedSubject == sub,
              onClick = { selectedSubject = sub },
              label = { Text(sub, fontSize = 11.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = SchoolMaroonPrimary,
                selectedLabelColor = Color.White
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Question Input
        OutlinedTextField(
          value = questionText,
          onValueChange = { questionText = it },
          label = { Text("Ask a homework or concept question...") },
          placeholder = { Text("e.g. Explain Pythagoras theorem or Photosynthesis steps") },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gemini_study_question_input"),
          maxLines = 3,
          trailingIcon = {
            if (isLoading) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
              IconButton(
                onClick = {
                  if (questionText.isNotBlank()) {
                    onAskQuestion(selectedSubject, questionText)
                  }
                },
                enabled = questionText.isNotBlank()
              ) {
                Icon(
                  Icons.AutoMirrored.Filled.Send,
                  contentDescription = "Send",
                  tint = if (questionText.isNotBlank()) SchoolMaroonPrimary else Color.Gray
                )
              }
            }
          }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Streaming Response Output
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
        ) {
          val scroll = rememberScrollState()
          Box(
            modifier = Modifier
              .fillMaxSize()
              .padding(12.dp)
              .verticalScroll(scroll)
          ) {
            if (streamingResponse.isNotBlank()) {
              Text(
                text = streamingResponse,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 18.sp),
                color = MaterialTheme.colorScheme.onSurface
              )
            } else if (isLoading) {
              Text(
                text = "Gemini is preparing a step-by-step explanation...",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
              )
            } else {
              Text(
                text = "Select a subject above, enter your question, and tap Send to receive immediate tutoring powered by Gemini AI.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = SchoolMaroonPrimary),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Close")
        }
      }
    }
  }
}
