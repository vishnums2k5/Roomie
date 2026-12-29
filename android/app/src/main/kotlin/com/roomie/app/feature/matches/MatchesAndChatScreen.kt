package com.roomie.app.feature.matches

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.ShareLocation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityPill
import com.roomie.app.core.components.DoubleBezelCard
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomieCircleIconButton
import com.roomie.app.core.components.RoomieEmptyState
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.engine.CompatibilityCalculator
import com.roomie.app.domain.engine.ScamKeywordDetector
import com.roomie.app.domain.model.ChatMessage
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
  val extended = RoomieTheme.extendedColors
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
  val newMatches = remember(activeMatches, messagesByMatch) {
    activeMatches.filter { messagesByMatch[it.id].isNullOrEmpty() }
  }
  val conversationMatches = remember(activeMatches, messagesByMatch) {
    activeMatches.filter { !messagesByMatch[it.id].isNullOrEmpty() }
  }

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
        subtitle = "Like flatmates in Discover or request a room in Flats. Private chat unlocks only when both people agree.",
      )
    }
    return
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(
      start = 16.dp,
      end = 16.dp,
      top = contentPadding.calculateTopPadding() + 6.dp,
      bottom = contentPadding.calculateBottomPadding() + 20.dp,
    ),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Privacy assurance pill
    item(key = "privacy_pill", contentType = "banner") {
      Surface(
        color = extended.matchHighContainer.copy(alpha = 0.55f),
        contentColor = extended.onMatchHighContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
          Text(
            text = "Phone numbers hidden · Anti-Scam Shield active",
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }

    if (newMatches.isNotEmpty()) {
      item(key = "new_matches_strip", contentType = "new_matches") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "New Matches (${newMatches.size})",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(
              items = newMatches,
              key = { it.id },
              contentType = { "match_ring_avatar" },
            ) { match ->
              val peer = usersById[match.otherUserId(me.id)] ?: return@items
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                  .width(78.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .roomieBouncyClick(role = Role.Button) { onOpenChat(match.id) }
                  .padding(vertical = 4.dp),
              ) {
                Box(contentAlignment = Alignment.BottomCenter) {
                  Box(
                    modifier = Modifier
                      .size(70.dp)
                      .clip(CircleShape)
                      .border(
                        width = 2.5.dp,
                        brush = Brush.sweepGradient(listOf(extended.emeraldAccent, extended.coralAccent, extended.emeraldAccent)),
                        shape = CircleShape,
                      )
                      .padding(3.5.dp),
                  ) {
                    RoomiePhoto(
                      uri = peer.photoUrls.firstOrNull(),
                      label = peer.fullName,
                      modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                  }
                  Surface(
                    color = extended.emeraldAccent,
                    contentColor = Color.White,
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.background),
                  ) {
                    Text(
                      text = "${match.compatibilityScore}%",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.ExtraBold,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                  }
                }
                Text(
                  text = peer.firstName,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }

    item(key = "messages_heading", contentType = "section_header") {
      Text(
        text = if (conversationMatches.isNotEmpty()) "Messages" else "Tap a match above to start chatting",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
    }

    items(
      items = conversationMatches,
      key = { it.id },
      contentType = { "conversation_card" },
    ) { match ->
      val peer = usersById[match.otherUserId(me.id)] ?: return@items
      val msgs = messagesByMatch[match.id].orEmpty().sortedBy { it.createdAtMillis }
      val lastMsg = msgs.lastOrNull()
      val unreadCount = msgs.count { it.senderId != me.id && !it.isRead }
      val linkedRoom = match.roomId?.let { roomsById[it] }

      DoubleBezelCard(
        outerRadius = 24.dp,
        bezelPadding = 4.dp,
        innerPadding = PaddingValues(14.dp),
        onClick = { onOpenChat(match.id) },
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(58.dp)
              .clip(CircleShape)
              .border(
                width = if (unreadCount > 0) 2.dp else 0.75.dp,
                color = if (unreadCount > 0) extended.coralAccent else extended.hairlineBorder,
                shape = CircleShape,
              )
              .padding(2.dp),
          ) {
            RoomiePhoto(
              uri = peer.photoUrls.firstOrNull(),
              label = peer.fullName,
              modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Text(
                  text = peer.fullName,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                CompatibilityPill(score = match.compatibilityScore, compact = true)
              }
              if (lastMsg != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = formatClock(lastMsg.createdAtMillis),
                  style = MaterialTheme.typography.labelSmall,
                  color = if (unreadCount > 0) extended.coralAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = if (unreadCount > 0) FontWeight.Bold else FontWeight.Medium,
                )
              }
            }

            if (linkedRoom != null) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Apartment, contentDescription = null, tint = extended.emeraldAccent, modifier = Modifier.size(13.dp))
                Text(
                  text = "${linkedRoom.locality} · ₹${linkedRoom.monthlyRent}/mo",
                  style = MaterialTheme.typography.labelSmall,
                  color = extended.emeraldAccent,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = if (lastMsg?.type == MessageType.MEETUP_CARD) {
                  "Flat Visit Pass · ${lastMsg.meetup?.dateLabel ?: "Scheduled"}"
                } else {
                  lastMsg?.body ?: "Say hello!"
                },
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
                  color = extended.coralAccent,
                  contentColor = Color.White,
                  shape = CircleShape,
                  modifier = Modifier.size(22.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text("$unreadCount", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    // 1. Sleek Elevated Editorial Chat Header
    Surface(
      color = extended.cardCore,
      border = BorderStroke(0.75.dp, extended.hairlineBorder),
      shadowElevation = 2.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RoomieCircleIconButton(
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back to matches",
          onClick = onBack,
        )

        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .border(2.dp, extended.emeraldAccent, CircleShape)
              .padding(2.dp),
          ) {
            RoomiePhoto(
              uri = peer.photoUrls.firstOrNull(),
              label = peer.fullName,
              modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = peer.firstName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              CompatibilityPill(score = match.compatibilityScore, compact = true)
            }
            Text(
              text = "Phone hidden · ${peer.city}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }

        RoomieCircleIconButton(
          icon = Icons.Rounded.CalendarMonth,
          contentDescription = "Propose flat visit",
          onClick = { showMeetupSheet = true },
        )

        Box {
          RoomieCircleIconButton(
            icon = Icons.Rounded.MoreVert,
            contentDescription = "Chat options",
            onClick = { showOverflow = true },
          )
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
      }
    }

    // 2. Animated Anti-Scam Safety Shield Banner
    AnimatedVisibility(
      visible = scamWarningTriggered && !dismissScamWarning,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      Surface(
        color = extended.warningContainer,
        contentColor = extended.onWarningContainer,
        border = BorderStroke(1.dp, extended.onWarningContainer.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 8.dp),
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = extended.onWarningContainer.copy(alpha = 0.14f),
            shape = CircleShape,
            modifier = Modifier.size(32.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.WarningAmber, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Anti-Scam Safety Shield", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(
              text = "Never pay token money, visiting charges, or advance deposits over UPI before physically visiting the flat.",
              style = MaterialTheme.typography.bodySmall,
            )
          }
          IconButton(onClick = { dismissScamWarning = true }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = "Dismiss safety warning", modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    // 3. Messages Stream (Grouped iMessage Bubbles + Apple Wallet Ticket-Stub Flat Visit Pass)
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (messages.isEmpty()) {
        item(key = "icebreakers", contentType = "icebreakers") {
          DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = extended.coralAccent, modifier = Modifier.size(18.dp))
                Text("Smart Compatibility Icebreakers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              }
              Text(
                text = "Tap any prompt to start chatting with ${peer.firstName}:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              compatibility.suggestedIcebreakers.forEach { prompt ->
                Surface(
                  color = MaterialTheme.colorScheme.surfaceContainerLow,
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(0.75.dp, extended.hairlineBorder),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .roomieBouncyClick(role = Role.Button) {
                      scope.launch { repository.sendTextMessage(matchId, prompt) }
                    },
                ) {
                  Text(
                    text = prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp),
                  )
                }
              }
            }
          }
        }
      }

      itemsIndexed(
        items = messages,
        key = { _, msg -> msg.id },
        contentType = { _, msg -> msg.type.name },
      ) { index, msg ->
        val isMine = msg.senderId == me.id
        val prevSameSender = index > 0 &&
          messages[index - 1].senderId == msg.senderId &&
          messages[index - 1].type != MessageType.MEETUP_CARD
        val nextSameSender = index < messages.lastIndex &&
          messages[index + 1].senderId == msg.senderId &&
          messages[index + 1].type != MessageType.MEETUP_CARD

        if (msg.type == MessageType.MEETUP_CARD && msg.meetup != null) {
          Spacer(modifier = Modifier.height(6.dp))
          TicketStubFlatVisitPass(
            meetup = msg.meetup,
            isMine = isMine,
            currentUser = me,
            onAccept = { scope.launch { repository.updateMeetupStatus(msg.id, MeetupStatus.ACCEPTED) } },
            onDecline = { scope.launch { repository.updateMeetupStatus(msg.id, MeetupStatus.DECLINED) } },
            onShareSafely = { meetup ->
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
          Spacer(modifier = Modifier.height(4.dp))
        } else {
          GroupedChatBubble(
            message = msg,
            isMine = isMine,
            prevSameSender = prevSameSender,
            nextSameSender = nextSameSender,
          )
        }
      }
    }

    // 4. Floating Pill Composer Bar
    Surface(
      color = extended.cardCore,
      border = BorderStroke(0.75.dp, extended.hairlineBorder),
      shadowElevation = 6.dp,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RoomieCircleIconButton(
          icon = Icons.Rounded.AddPhotoAlternate,
          contentDescription = "Send photo",
          onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        )
        OutlinedTextField(
          value = composerText,
          onValueChange = { composerText = it },
          placeholder = { Text("Message ${peer.firstName}...") },
          shape = RoundedCornerShape(24.dp),
          maxLines = 4,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f),
          ),
          modifier = Modifier.weight(1f),
        )
        Surface(
          color = extended.coralAccent,
          contentColor = Color.White,
          shape = CircleShape,
          shadowElevation = 3.dp,
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .roomieBouncyClick(role = Role.Button) {
              val text = composerText.trim()
              if (text.isNotEmpty()) {
                composerText = ""
                scope.launch { repository.sendTextMessage(matchId, text) }
              }
            },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send message", modifier = Modifier.size(20.dp))
          }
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
private fun GroupedChatBubble(
  message: ChatMessage,
  isMine: Boolean,
  prevSameSender: Boolean,
  nextSameSender: Boolean,
) {
  val extended = RoomieTheme.extendedColors
  val bubbleShape = RoundedCornerShape(
    topStart = if (!isMine && prevSameSender) 6.dp else 20.dp,
    topEnd = if (isMine && prevSameSender) 6.dp else 20.dp,
    bottomStart = if (!isMine && nextSameSender) 6.dp else if (!isMine) 6.dp else 20.dp,
    bottomEnd = if (isMine && nextSameSender) 6.dp else if (isMine) 6.dp else 20.dp,
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = if (prevSameSender) 0.dp else 6.dp),
    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
  ) {
    val boxModifier = if (isMine) {
      Modifier
        .widthIn(max = 290.dp)
        .clip(bubbleShape)
        .background(
          Brush.linearGradient(
            listOf(extended.coralAccent, extended.coralAccentBright),
          ),
        )
    } else {
      Modifier
        .widthIn(max = 290.dp)
        .clip(bubbleShape)
        .background(extended.cardCore)
        .border(0.75.dp, extended.hairlineBorder, bubbleShape)
    }

    Column(
      modifier = boxModifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      if (message.type == MessageType.IMAGE && !message.mediaUrl.isNullOrBlank()) {
        RoomiePhoto(
          uri = message.mediaUrl,
          label = "Chat photo",
          isRoom = true,
          cornerRadius = 12.dp,
          modifier = Modifier.fillMaxWidth().height(160.dp),
        )
      }
      Text(
        text = message.body,
        style = MaterialTheme.typography.bodyMedium,
        color = if (isMine) Color.White else MaterialTheme.colorScheme.onSurface,
      )
      if (!nextSameSender) {
        Text(
          text = formatClock(message.createdAtMillis),
          style = MaterialTheme.typography.labelSmall,
          color = if (isMine) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.align(Alignment.End),
        )
      }
    }
  }
}

/**
 * Apple Wallet / Boarding-Pass style Perforated Ticket-Stub Flat Visit Pass.
 * Uses Modifier.drawWithCache to cache notch & dashed tear-line geometry cleanly.
 */
@Composable
private fun TicketStubFlatVisitPass(
  meetup: MeetupPayload,
  isMine: Boolean,
  currentUser: UserProfile,
  onAccept: () -> Unit,
  onDecline: () -> Unit,
  onShareSafely: (MeetupPayload) -> Unit,
) {
  val extended = RoomieTheme.extendedColors
  val canvasBg = MaterialTheme.colorScheme.background
  val dashColor = MaterialTheme.colorScheme.outlineVariant

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
  ) {
    Surface(
      color = extended.cardCore,
      shape = RoundedCornerShape(24.dp),
      border = BorderStroke(1.dp, extended.emeraldAccent.copy(alpha = 0.40f)),
      shadowElevation = 4.dp,
      modifier = Modifier.widthIn(max = 324.dp),
    ) {
      Column {
        // Top Ticket Stub (Dark Obsidian-Emerald Pass Header)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              Brush.linearGradient(
                listOf(extended.obsidianSurface, Color(0xFF0A3A31)),
              ),
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(16.dp))
                Text(
                  text = meetup.meetupType.label.uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF6EE7B7),
                  fontWeight = FontWeight.ExtraBold,
                )
              }
              Surface(
                color = when (meetup.status) {
                  MeetupStatus.ACCEPTED -> Color(0x3334D399)
                  MeetupStatus.DECLINED -> Color(0x33F87171)
                  MeetupStatus.PROPOSED -> Color(0x33FBBF24)
                },
                contentColor = when (meetup.status) {
                  MeetupStatus.ACCEPTED -> Color(0xFF6EE7B7)
                  MeetupStatus.DECLINED -> Color(0xFFFCA5A5)
                  MeetupStatus.PROPOSED -> Color(0xFFFDE68A)
                },
                shape = CircleShape,
              ) {
                Text(
                  text = meetup.status.label,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Bottom,
            ) {
              Text(
                text = meetup.dateLabel,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = meetup.timeLabel,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFFFD6C7),
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        // Perforated Tear-Line Divider with Semicircular Side Notches (drawWithCache)
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(18.dp)
            .drawWithCache {
              val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
              val notchRadius = 9.dp.toPx()
              val midY = size.height / 2f
              onDrawBehind {
                drawLine(
                  color = dashColor,
                  start = Offset(notchRadius + 6f, midY),
                  end = Offset(size.width - notchRadius - 6f, midY),
                  strokeWidth = 2f,
                  pathEffect = dashEffect,
                )
                drawCircle(color = canvasBg, radius = notchRadius, center = Offset(0f, midY))
                drawCircle(color = canvasBg, radius = notchRadius, center = Offset(size.width, midY))
              }
            },
        )

        // Bottom Ticket Body: Landmark + Safe Visit Check-In CTA
        Column(
          modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = extended.coralAccent, modifier = Modifier.size(16.dp).padding(top = 2.dp))
            Text(
              text = meetup.location,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          if (!isMine && meetup.status == MeetupStatus.PROPOSED) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              OutlinedButton(onClick = onDecline, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                Text("Decline")
              }
              RoomiePrimaryButton(text = "Accept", leadingIcon = Icons.Rounded.Check, onClick = onAccept, modifier = Modifier.weight(1.1f))
            }
          }

          if (meetup.status == MeetupStatus.ACCEPTED) {
            Surface(
              color = extended.matchHighContainer,
              contentColor = extended.onMatchHighContainer,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .roomieBouncyClick(role = Role.Button) { onShareSafely(meetup) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Rounded.ShareLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (currentUser.emergencyContactName.isNotBlank()) {
                    "Share Visit with ${currentUser.emergencyContactName.substringBefore(" ")}"
                  } else {
                    "Share Visit Safely"
                  },
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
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
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(Icons.Rounded.Shield, contentDescription = null, tint = RoomieTheme.extendedColors.emeraldAccent)
      Text("Schedule a Flat Visit Pass", style = MaterialTheme.typography.headlineSmall)
    }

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
      shape = RoundedCornerShape(15.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    RoomiePrimaryButton(
      text = "Send Flat Visit Pass",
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
