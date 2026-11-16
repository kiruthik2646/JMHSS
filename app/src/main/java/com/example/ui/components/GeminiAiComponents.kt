package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Student
import com.example.ui.theme.appColors

sealed interface AiUiState {
  data object Idle : AiUiState
  data object Loading : AiUiState
  data class Success(val response: String) : AiUiState
  data class Error(val message: String) : AiUiState
}

@Composable
fun GeminiAcademicInsightsDialog(
  student: Student,
  uiState: AiUiState,
  onDismiss: () -> Unit,
  onRetry: () -> Unit
) {
  val colors = MaterialTheme.appColors
  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
      border = BorderStroke(1.dp, colors.border),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("gemini_academic_insights_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
      ) {
        DialogHeader(
          title = "Academic Advisor",
          subtitle = "Term performance & revision analysis",
          icon = Icons.Outlined.AutoAwesome,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(14.dp))

        PremiumSubCard(contentPadding = PaddingValues(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Outlined.School,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "${student.name} · Class ${student.classSection} (Roll No. ${student.rollNo})",
              style = MaterialTheme.typography.labelLarge,
              color = colors.textPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (uiState) {
          is AiUiState.Loading -> {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 36.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(36.dp)
              )
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = "Analyzing student marks & attendance...",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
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
                color = colors.error
              )
              Spacer(modifier = Modifier.height(14.dp))
              PremiumPrimaryButton(
                text = "Retry Analysis",
                onClick = onRetry
              )
            }
          }

          is AiUiState.Success -> {
            val scrollState = rememberScrollState()
            Box(
              modifier = Modifier
                .weight(1f, fill = false)
                .height(340.dp)
                .verticalScroll(scrollState)
            ) {
              Text(
                text = uiState.response,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary
              )
            }
          }

          is AiUiState.Idle -> {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp),
              contentAlignment = Alignment.Center
            ) {
              PremiumPrimaryButton(
                text = "Generate Report",
                onClick = onRetry,
                icon = Icons.Outlined.AutoAwesome
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        PremiumPrimaryButton(
          text = "Done",
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

@Composable
fun GeminiStudyAssistantDialog(
  studentClass: String,
  streamingResponse: String,
  isLoading: Boolean,
  onAskQuestion: (subject: String, question: String) -> Unit,
  onDismiss: () -> Unit
) {
  val colors = MaterialTheme.appColors
  var selectedSubject by remember { mutableStateOf("Mathematics") }
  var questionText by remember { mutableStateOf("") }
  val subjects = listOf("Mathematics", "Science", "Tamil", "English", "Social Science")

  Dialog(onDismissRequest = onDismiss) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = colors.cardBackground),
      border = BorderStroke(1.dp, colors.border),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("gemini_study_assistant_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
      ) {
        DialogHeader(
          title = "Study Assistant",
          subtitle = "Class $studentClass · Tamil Nadu Curriculum",
          icon = Icons.Outlined.Psychology,
          onClose = onDismiss,
          closeIcon = Icons.Outlined.Close
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          subjects.forEach { sub ->
            PremiumChip(
              label = sub,
              selected = selectedSubject == sub,
              onClick = { selectedSubject = sub }
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = questionText,
          onValueChange = { questionText = it },
          label = { Text("Ask a homework or concept question") },
          placeholder = { Text("e.g. Explain Pythagoras theorem steps") },
          shape = RoundedCornerShape(12.dp),
          colors = premiumOutlinedTextFieldColors(),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("gemini_study_question_input"),
          maxLines = 3,
          trailingIcon = {
            if (isLoading) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
              )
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
                  Icons.AutoMirrored.Outlined.Send,
                  contentDescription = "Send",
                  tint = if (questionText.isNotBlank()) MaterialTheme.colorScheme.primary else colors.textSecondary
                )
              }
            }
          }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = colors.subCardBackground,
          border = BorderStroke(1.dp, colors.border),
          modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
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
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary
              )
            } else if (isLoading) {
              Text(
                text = "Preparing a step-by-step explanation...",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            } else {
              Text(
                text = "Select a subject above, enter your question, and tap Send for guided homework support.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        PremiumPrimaryButton(
          text = "Close",
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}
