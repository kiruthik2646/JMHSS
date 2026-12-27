package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DirectMessage
import com.example.data.model.DirectMessageThread
import com.example.data.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MessageContactOption(
  val uid: String,
  val name: String,
  val role: String,
  val subtitle: String = "",
  val studentName: String = "",
  val classSection: String = ""
)

@Composable
fun DirectMessagingView(
  currentUser: UserProfile,
  threads: List<DirectMessageThread>,
  messagesByThread: Map<String, List<DirectMessage>>,
  contacts: List<MessageContactOption>,
  onStartThread: (contact: MessageContactOption, subject: String, initialMessage: String) -> DirectMessageThread?,
  onSendMessage: (threadId: String, text: String) -> Unit,
  onMarkThreadRead: (threadId: String) -> Unit,
  modifier: Modifier = Modifier
) {
  var activeThreadId by remember { mutableStateOf<String?>(null) }
  var showNewThreadDialog by remember { mutableStateOf(false) }
  var composerText by remember { mutableStateOf("") }

  val myThreads = remember(threads, currentUser.id) {
    threads
      .filter { it.participantUids.contains(currentUser.id) || currentUser.userRole.name == "PRINCIPAL" }
      .sortedByDescending { it.lastMessageTime }
  }

  val activeThread = remember(myThreads, activeThreadId) {
    myThreads.firstOrNull { it.id == activeThreadId }
  }

  LaunchedEffect(activeThread?.id) {
    activeThread?.let {
      if (it.isUnreadFor(currentUser.id)) {
        onMarkThreadRead(it.id)
      }
    }
  }

  Column(modifier = modifier.fillMaxWidth()) {
    if (activeThread == null) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Messages",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          val unreadCount = myThreads.count { it.isUnreadFor(currentUser.id) }
          Text(
            text = if (unreadCount > 0) "$unreadCount unread conversation${if (unreadCount > 1) "s" else ""}"
            else "Direct parent–teacher conversations",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        if (contacts.isNotEmpty()) {
          Button(
            onClick = { showNewThreadDialog = true },
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("new_message_thread_button")
          ) {
            Icon(Icons.Outlined.AddComment, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("New Chat")
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      if (myThreads.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Icon(
              Icons.Outlined.Forum,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
              text = "No conversations yet",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Start a private chat regarding academics, homework, or student wellbeing.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          myThreads.forEach { thread ->
            val unread = thread.isUnreadFor(currentUser.id)
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (unread) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
              else MaterialTheme.colorScheme.surface,
              border = BorderStroke(
                width = if (unread) 1.5.dp else 1.dp,
                color = if (unread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clickable { activeThreadId = thread.id }
                .testTag("message_thread_card_${thread.id}")
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    Icons.Outlined.PersonOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = thread.otherParticipantName(currentUser.id),
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = formatMsgTime(thread.lastMessageTime),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  if (thread.subject.isNotBlank() || thread.studentName.isNotBlank()) {
                    Text(
                      text = listOf(thread.subject, thread.studentName.takeIf { it.isNotBlank() }?.let { "Re: $it" })
                        .filterNotNull()
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                  Spacer(Modifier.height(2.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = thread.lastMessageText.ifBlank { "Tap to open conversation" },
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f)
                    )
                    if (unread) {
                      Spacer(Modifier.width(8.dp))
                      Box(
                        modifier = Modifier
                          .size(10.dp)
                          .background(MaterialTheme.colorScheme.primary, CircleShape)
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }
    } else {
      val threadMessages = messagesByThread[activeThread.id].orEmpty().sortedBy { it.sentAtMillis }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = { activeThreadId = null },
            modifier = Modifier.testTag("messages_back_button")
          ) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to messages")
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = activeThread.otherParticipantName(currentUser.id),
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = listOf(
                activeThread.otherParticipantRole(currentUser.id),
                activeThread.subject,
                activeThread.classSection
              ).filter { it.isNotBlank() }.joinToString(" • "),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      AnimatedVisibility(visible = threadMessages.isEmpty()) {
        Text(
          text = "Send the first message below.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(vertical = 16.dp)
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        threadMessages.forEach { msg ->
          val isMine = msg.senderUid == currentUser.id
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
          ) {
            Surface(
              shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMine) 16.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 16.dp
              ),
              color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
              modifier = Modifier.widthIn(max = 290.dp)
            ) {
              Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                if (!isMine) {
                  Text(
                    text = msg.senderName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
                Text(
                  text = msg.text,
                  style = MaterialTheme.typography.bodyMedium,
                  color = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = formatMsgTime(msg.sentAtMillis),
                  fontSize = 10.sp,
                  color = if (isMine) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                  else MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = composerText,
          onValueChange = { composerText = it },
          placeholder = { Text("Type a message…") },
          maxLines = 3,
          modifier = Modifier
            .weight(1f)
            .testTag("direct_message_input")
        )
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(48.dp)
        ) {
          IconButton(
            onClick = {
              val trimmed = composerText.trim()
              if (trimmed.isNotEmpty()) {
                onSendMessage(activeThread.id, trimmed)
                composerText = ""
              }
            },
            modifier = Modifier.testTag("direct_message_send_button")
          ) {
            Icon(
              Icons.AutoMirrored.Outlined.Send,
              contentDescription = "Send message",
              tint = MaterialTheme.colorScheme.onPrimary
            )
          }
        }
      }
    }
  }

  if (showNewThreadDialog) {
    NewDirectMessageDialog(
      contacts = contacts,
      onDismiss = { showNewThreadDialog = false },
      onCreate = { contact, subject, message ->
        val created = onStartThread(contact, subject, message)
        showNewThreadDialog = false
        if (created != null) {
          activeThreadId = created.id
        }
      }
    )
  }
}

@Composable
private fun NewDirectMessageDialog(
  contacts: List<MessageContactOption>,
  onDismiss: () -> Unit,
  onCreate: (MessageContactOption, String, String) -> Unit
) {
  var selected by remember { mutableStateOf(contacts.firstOrNull()) }
  var subject by remember { mutableStateOf("") }
  var initialMessage by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Start New Conversation") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Select Recipient", style = MaterialTheme.typography.labelLarge)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          contacts.take(6).forEach { option ->
            val isChosen = selected?.uid == option.uid
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (isChosen) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
              border = BorderStroke(1.dp, if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { selected = option }
            ) {
              Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(option.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                Text(
                  listOf(option.role, option.subtitle).filter { it.isNotBlank() }.joinToString(" • "),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
        OutlinedTextField(
          value = subject,
          onValueChange = { subject = it },
          label = { Text("Topic (e.g., Homework, Attendance)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = initialMessage,
          onValueChange = { initialMessage = it },
          label = { Text("Message") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("new_thread_message_input")
        )
      }
    },
    confirmButton = {
      Button(
        enabled = selected != null && initialMessage.isNotBlank(),
        onClick = {
          val target = selected ?: return@Button
          onCreate(target, subject.trim().ifBlank { "School Inquiry" }, initialMessage.trim())
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("create_thread_confirm_button")
      ) { Text("Send") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
    }
  )
}

private fun formatMsgTime(epochMillis: Long): String {
  return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(epochMillis))
}
