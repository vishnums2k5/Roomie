package com.roomie.app.feature.matches

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.ShareLocation
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityPill
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomieEmptyState
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.engine.CompatibilityCalculator
import com.roomie.app.domain.engine.ScamKeywordDetector
import com.roomie.app.domain.model.ChatMessage
import com.roomie.app.domain.model.MatchRecord
import com.roomie.app.domain.model.MatchStatus
import com.roomie.app.domain.model.MeetupPayload
import com.roomie.app.domain.model.MeetupStatus
import com.roomie.app.domain.model.MeetupType
import com.roomie.app.domain.model.MessageType
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun MatchesInboxScreen(
  appState: RoomieAppState,
  contentPadding: PaddingValues,
  onOpenChat: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val me = appState.currentUser ?: return
  val usersById = remember(appState.users) { appState.users.associateBy { it.id } }
  val roomsById = remember(appState.rooms) { appState.rooms.associateBy { it.id } }
  val blockedIds = remember(appState.blocks, me.id) {
    appState.blocks
      .filter { it.blockerId == me.id || it.blockedId == me.id }
      .flatMap { listOf(it.blockerId, it.blockedId) }
      .toSet()
  }

  val activeMatches = remember(appState.matches, me.id, blockedIds) {
    appState.matches
      .filter { it.status == MatchStatus.ACTIVE && (it.userAId == me.id || it.userBId == me.id) }
      .filter { it.otherUserId(me.id) !in blockedIds }
      .sortedByDescending { it.lastMessageAtMillis }
  }

  val messagesByMatch = remember(appState.messages) { appState.messages.groupBy { it.matchId } }
  val newMatches = activeMatches.filter { messagesByMatch[it.id].isNullOrEmpty() }
  val conversationMatches = activeMatches.filter { !messagesByMatch[it.id].isNullOrEmpty() }

  if (activeMatches.isEmpty()) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .padding(contentPadding),
      contentAlignment = Alignment.Center,
    ) {
      RoomieEmptyState(
        icon = Icons.Rounded.ChatBubble,
        title = "No mutual matches yet",
        subtitle = "Swipe right in Discover or request a room in Explore Flats. Chat unlocks only when both people agree — zero spam.",
      )
    }
    return
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(
      start = 16.dp,
      end = 16.dp,
      top = contentPadding.calculateTopPadding() + 8.dp,
      bottom = contentPadding.calculateBottomPadding() + 24.dp,
    ),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    if (newMatches.isNotEmpty()) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("New Matches (${newMatches.size})", style = MaterialTheme.typography.titleMedium)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(newMatches, key = { it.id }) { match ->
              val peer = usersById[match.otherUserId(me.id)] ?: return@items
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                  .width(82.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onOpenChat(match.id) }
                  .padding(vertical = 4.dp),
              ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                  RoomiePhoto(
                    uri = peer.photoUrls.firstOrNull(),
                    label = peer.fullName,
                    modifier = Modifier.size(64.dp).clip(CircleShape),
                  )
                  CompatibilityPill(score = match.compatibilityScore, compact = true)
                }
                Text(
                  text = peer.firstName,
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    item {
      Text(
        text = if (conversationMatches.isNotEmpty()) "Messages" else "Tap a match above to start chatting",
        style = MaterialTheme.typography.titleMedium,
      )
    }

    items(conversationMatches, key = { it.id }) { match ->
      val peer = usersById[match.otherUserId(me.id)] ?: return@items
      val msgs = messagesByMatch[match.id].orEmpty().sortedBy { it.createdAtMillis }
      val lastMsg = msgs.lastOrNull()
      val unreadCount = msgs.count { it.senderId != me.id && !it.isRead }
      val linkedRoom = match.roomId?.let { roomsById[it] }

      Card(
        onClick = { onOpenChat(match.id) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          RoomiePhoto(
            uri = peer.photoUrls.firstOrNull(),
            label = peer.fullName,
            modifier = Modifier.size(54.dp).clip(CircleShape),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(peer.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                CompatibilityPill(score = match.compatibilityScore, compact = true)
              }
              if (lastMsg != null) {
                Text(
                  text = formatClock(lastMsg.createdAtMillis),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            if (linkedRoom != null) {
              Text(
                text = "Room · ${linkedRoom.locality} (₹${linkedRoom.monthlyRent}/mo)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = lastMsg?.body ?: "Say hello!",
                style = MaterialTheme.typography.bodySmall,
                color = if (unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              if (unreadCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                  color = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  shape = CircleShape,
                  modifier = Modifier.size(22.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text("$unreadCount", style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatDetailScreen(
  matchId: String,
  appState: RoomieAppState,
  onBack: () -> Unit,
  onReportTarget: (targetType: String, targetId: String, targetLabel: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val me = appState.currentUser ?: return
  val match = appState.matches.firstOrNull { it.id == matchId } ?: return
  val peer = appState.users.firstOrNull { it.id == match.otherUserId(me.id) } ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val extended = RoomieTheme.extendedColors

  val messages = remember(appState.messages, matchId) {
    appState.messages.filter { it.matchId == matchId }.sortedBy { it.createdAtMillis }
  }
  val compatibility = remember(me, peer) { CompatibilityCalculator.evaluate(me, peer) }
  var composerText by rememberSaveable(matchId) { mutableStateOf("") }
  var showOverflow by remember { mutableStateOf(false) }
  var showMeetupSheet by remember { mutableStateOf(false) }
  var dismissScamWarning by rememberSaveable(matchId) { mutableStateOf(false) }

  val scamWarningTriggered = remember(messages, composerText) {
    ScamKeywordDetector.containsScamTrigger(composerText) ||
      messages.any { ScamKeywordDetector.containsScamTrigger(it.body) }
  }

  val listState = rememberLazyListState()
  LaunchedEffect(matchId) {
    repository.markMatchRead(matchId)
  }
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch { repository.sendImageMessage(matchId, uri.toString(), "Shared a photo") }
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to matches")
          }
        },
        title = {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RoomiePhoto(
              uri = peer.photoUrls.firstOrNull(),
              label = peer.fullName,
              modifier = Modifier.size(38.dp).clip(CircleShape),
            )
            Column {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(peer.firstName, style = MaterialTheme.typography.titleMedium)
                CompatibilityPill(score = match.compatibilityScore, compact = true)
              }
              Text(
                text = "Phone hidden · ${peer.city}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
        actions = {
          IconButton(onClick = { showMeetupSheet = true }) {
            Icon(Icons.Rounded.CalendarMonth, contentDescription = "Propose flat visit")
          }
          Box {
            IconButton(onClick = { showOverflow = true }) {
              Icon(Icons.Rounded.MoreVert, contentDescription = "Chat options")
            }
            DropdownMenu(expanded = showOverflow, onDismissRequest = { showOverflow = false }) {
              DropdownMenuItem(
                text = { Text("Propose Flat Visit") },
                onClick = {
                  showOverflow = false
                  showMeetupSheet = true
                },
              )
              DropdownMenuItem(
                text = { Text("Report ${peer.firstName}") },
                onClick = {
                  showOverflow = false
                  onReportTarget("CHAT", peer.id, peer.fullName)
                },
              )
              DropdownMenuItem(
                text = { Text("Block User", color = MaterialTheme.colorScheme.error) },
                onClick = {
                  showOverflow = false
                  scope.launch {
                    repository.blockUser(peer.id)
                    onBack()
                  }
                },
              )
              DropdownMenuItem(
                text = { Text("Unmatch", color = MaterialTheme.colorScheme.error) },
                onClick = {
                  showOverflow = false
                  scope.launch {
                    repository.unmatch(matchId)
                    onBack()
                  }
                },
              )
            }
          }
        },
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 3.dp,
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 10.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Send photo")
          }
          OutlinedTextField(
            value = composerText,
            onValueChange = { composerText = it },
            placeholder = { Text("Message ${peer.firstName}...") },
            shape = RoundedCornerShape(22.dp),
            maxLines = 4,
            modifier = Modifier.weight(1f),
          )
          Surface(
            onClick = {
              val text = composerText.trim()
              if (text.isNotEmpty()) {
                composerText = ""
                scope.launch { repository.sendTextMessage(matchId, text) }
              }
            },
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            modifier = Modifier.size(48.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", modifier = Modifier.size(20.dp))
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .consumeWindowInsets(innerPadding),
    ) {
      // Contextual Anti-Scam Safety Banner
      AnimatedVisibility(visible = scamWarningTriggered && !dismissScamWarning) {
        Surface(
          color = extended.warningContainer,
          contentColor = extended.onWarningContainer,
          border = BorderStroke(1.dp, extended.onWarningContainer.copy(alpha = 0.25f)),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Rounded.WarningAmber, contentDescription = null, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Anti-Scam Safety Alert", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
              Text(
                text = "Never pay token money, visiting charges, or advance deposits over UPI before physically visiting the flat.",
                style = MaterialTheme.typography.bodySmall,
              )
            }
            IconButton(
              onClick = { dismissScamWarning = true },
              modifier = Modifier.size(28.dp),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = "Dismiss safety warning", modifier = Modifier.size(16.dp))
            }
          }
        }
      }

      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (messages.isEmpty()) {
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
              shape = RoundedCornerShape(20.dp),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Smart Compatibility Icebreakers", style = MaterialTheme.typography.titleSmall)
                Text(
                  text = "Tap any prompt to break the ice with ${peer.firstName}:",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                compatibility.suggestedIcebreakers.forEach { prompt ->
                  Surface(
                    onClick = { scope.launch { repository.sendTextMessage(matchId, prompt) } },
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = prompt,
                      style = MaterialTheme.typography.bodySmall,
                      modifier = Modifier.padding(12.dp),
                    )
                  }
                }
              }
            }
          }
        }

        items(messages, key = { it.id }) { msg ->
          val isMine = msg.senderId == me.id
          ChatMessageRow(
            message = msg,
            isMine = isMine,
            peer = peer,
            currentUser = me,
            onAcceptMeetup = {
              scope.launch { repository.updateMeetupStatus(msg.id, MeetupStatus.ACCEPTED) }
            },
            onDeclineMeetup = {
              scope.launch { repository.updateMeetupStatus(msg.id, MeetupStatus.DECLINED) }
            },
            onShareVisitSafely = { meetup ->
              val emergencyNote = if (me.emergencyContactName.isNotBlank()) {
                "Emergency Contact: ${me.emergencyContactName} (${me.emergencyContactPhone})\n"
              } else {
                ""
              }
              val text = buildString {
                append("Roomie Safe Visit Check-In\n")
                append("Meeting: ${peer.fullName} (${peer.city})\n")
                append("Type: ${meetup.meetupType.label}\n")
                append("When: ${meetup.dateLabel} at ${meetup.timeLabel}\n")
                append("Where: ${meetup.location}\n")
                append(emergencyNote)
                append("Sent from Roomie Safety Center (Helplines: 112 / 181)")
              }
              val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
              }
              context.startActivity(Intent.createChooser(share, "Share Safe Visit Details"))
            },
          )
        }
      }
    }
  }

  if (showMeetupSheet) {
    ModalBottomSheet(onDismissRequest = { showMeetupSheet = false }) {
      ProposeMeetupSheet(
        defaultLocation = "${peer.preferredLocalities.firstOrNull() ?: peer.city}, ${peer.city}",
        onSend = { payload ->
          showMeetupSheet = false
          scope.launch { repository.sendMeetupCard(matchId, payload) }
        },
      )
    }
  }
}

@Composable
private fun ChatMessageRow(
  message: ChatMessage,
  isMine: Boolean,
  peer: UserProfile,
  currentUser: UserProfile,
  onAcceptMeetup: () -> Unit,
  onDeclineMeetup: () -> Unit,
  onShareVisitSafely: (MeetupPayload) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
  ) {
    if (message.type == MessageType.MEETUP_CARD && message.meetup != null) {
      val meetup = message.meetup
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
        modifier = Modifier.widthIn(max = 310.dp),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
              Text(meetup.meetupType.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            LifestyleTagChip(meetup.status.label, emphasized = meetup.status == MeetupStatus.ACCEPTED)
          }

          Text("${meetup.dateLabel} · ${meetup.timeLabel}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(meetup.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          if (!isMine && meetup.status == MeetupStatus.PROPOSED) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              OutlinedButton(onClick = onDeclineMeetup, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                Text("Decline")
              }
              RoomiePrimaryButton(text = "Accept", leadingIcon = Icons.Rounded.Check, onClick = onAcceptMeetup, modifier = Modifier.weight(1f))
            }
          }

          if (meetup.status == MeetupStatus.ACCEPTED) {
            OutlinedButton(
              onClick = { onShareVisitSafely(meetup) },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Rounded.ShareLocation, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                if (currentUser.emergencyContactName.isNotBlank()) "Share Visit with ${currentUser.emergencyContactName.substringBefore(" ")}" else "Share Visit Safely",
              )
            }
          }
        }
      }
    } else {
      Surface(
        color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(
          topStart = 18.dp,
          topEnd = 18.dp,
          bottomStart = if (isMine) 18.dp else 4.dp,
          bottomEnd = if (isMine) 4.dp else 18.dp,
        ),
        border = if (isMine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.widthIn(max = 290.dp),
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          if (message.type == MessageType.IMAGE && !message.mediaUrl.isNullOrBlank()) {
            RoomiePhoto(
              uri = message.mediaUrl,
              label = "Chat photo",
              isRoom = true,
              cornerRadius = 12.dp,
              modifier = Modifier.fillMaxWidth().height(160.dp),
            )
          }
          Text(message.body, style = MaterialTheme.typography.bodyMedium)
          Text(
            text = formatClock(message.createdAtMillis),
            style = MaterialTheme.typography.labelSmall,
            color = if (isMine) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProposeMeetupSheet(
  defaultLocation: String,
  onSend: (MeetupPayload) -> Unit,
) {
  var meetupType by rememberSaveable { mutableStateOf(MeetupType.FLAT_VISIT) }
  var dateLabel by rememberSaveable { mutableStateOf("Sat, 3 Jan") }
  var timeLabel by rememberSaveable { mutableStateOf("11:00 AM") }
  var location by rememberSaveable { mutableStateOf(defaultLocation) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .imePadding()
      .padding(horizontal = 20.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Text("Schedule a Meetup / Flat Visit", style = MaterialTheme.typography.titleLarge)

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      MeetupType.entries.forEachIndexed { idx, type ->
        SegmentedButton(
          selected = meetupType == type,
          onClick = { meetupType = type },
          shape = SegmentedButtonDefaults.itemShape(idx, MeetupType.entries.size),
        ) {
          Text(if (type == MeetupType.FLAT_VISIT) "Flat Visit" else "Public Coffee")
        }
      }
    }

    Text("Pick Date", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf("Tomorrow", "Sat, 3 Jan", "Sun, 4 Jan", "Mon, 5 Jan").forEach { d ->
        FilterChip(selected = dateLabel == d, onClick = { dateLabel = d }, label = { Text(d) })
      }
    }

    Text("Pick Time", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf("10:30 AM", "11:00 AM", "4:00 PM", "6:30 PM").forEach { t ->
        FilterChip(selected = timeLabel == t, onClick = { timeLabel = t }, label = { Text(t) })
      }
    }

    OutlinedTextField(
      value = location,
      onValueChange = { location = it },
      label = { Text("Meeting Landmark / Flat Gate") },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    RoomiePrimaryButton(
      text = "Send Visit Invite Card",
      leadingIcon = Icons.Rounded.CalendarMonth,
      onClick = {
        onSend(
          MeetupPayload(
            meetupType = meetupType,
            dateLabel = dateLabel,
            timeLabel = timeLabel,
            location = location.trim().ifBlank { defaultLocation },
            status = MeetupStatus.PROPOSED,
          ),
        )
      },
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
  }
}

private fun formatClock(millis: Long): String {
  val fmt = SimpleDateFormat("h:mm a", Locale.getDefault())
  return fmt.format(Date(millis))
}
