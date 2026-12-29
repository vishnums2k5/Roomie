package com.roomie.app.feature.rooms

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityBreakdownCard
import com.roomie.app.core.components.CompatibilityPill
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomieEmptyState
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.components.VerificationBadge
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.engine.CompatibilityCalculator
import com.roomie.app.domain.model.CompatibilityResult
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.GenderPreference
import com.roomie.app.domain.model.RoomListing
import com.roomie.app.domain.model.RoomRequestStatus
import com.roomie.app.domain.model.RoomStatus
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.RoomieCatalog
import com.roomie.app.domain.model.UserProfile
import com.roomie.app.domain.model.WishlistTargetType
import java.util.UUID
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreFlatsScreen(
  appState: RoomieAppState,
  contentPadding: PaddingValues,
  onOpenMatchChat: (String) -> Unit,
  onReportTarget: (targetType: String, targetId: String, targetLabel: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val me = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  var modeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Browse, 1 = My Listings & Applicants
  var selectedCity by rememberSaveable(me.id) { mutableStateOf<String?>(me.city) }
  var selectedRoom by remember { mutableStateOf<RoomListing?>(null) }
  var showPostRoomSheet by remember { mutableStateOf(false) }

  val usersById = remember(appState.users) { appState.users.associateBy { it.id } }
  val blockedIds = remember(appState.blocks, me.id) {
    appState.blocks
      .filter { it.blockerId == me.id || it.blockedId == me.id }
      .flatMap { listOf(it.blockerId, it.blockedId) }
      .toSet()
  }
  val savedRoomIds = remember(appState.wishlists, me.id) {
    appState.wishlists
      .filter { it.userId == me.id && it.targetType == WishlistTargetType.ROOM }
      .map { it.targetId }
      .toSet()
  }

  val myRooms = remember(appState.rooms, me.id) {
    appState.rooms.filter { it.hostId == me.id }
  }
  val pendingApplicantCount = remember(appState.roomRequests, myRooms) {
    val myRoomIds = myRooms.map { it.id }.toSet()
    appState.roomRequests.count { it.roomId in myRoomIds && it.status == RoomRequestStatus.PENDING }
  }

  val browseRooms = remember(appState.rooms, usersById, me, selectedCity, blockedIds) {
    appState.rooms
      .asSequence()
      .filter { it.status == RoomStatus.AVAILABLE }
      .filter { it.hostId !in blockedIds }
      .filter { selectedCity == null || it.city.equals(selectedCity, ignoreCase = true) }
      .filter { room ->
        val host = usersById[room.hostId]
        val womenOnlyRespect = if (me.womenOnlyMode) {
          host?.gender == Gender.FEMALE && (room.genderPreference == GenderPreference.WOMEN_ONLY || room.genderPreference == GenderPreference.ANY)
        } else if (host?.womenOnlyMode == true && me.gender != Gender.FEMALE) {
          false
        } else {
          true
        }
        womenOnlyRespect
      }
      .map { room ->
        val host = usersById[room.hostId]
        val compat = if (host != null && host.id != me.id) {
          CompatibilityCalculator.evaluate(me, host, enforceCityMatch = false)
        } else {
          CompatibilityResult(score = 100, passedDealbreakers = true)
        }
        Triple(room, host, compat)
      }
      .sortedByDescending { it.third.score }
      .toList()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .padding(
        top = contentPadding.calculateTopPadding(),
        bottom = contentPadding.calculateBottomPadding(),
      ),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      SingleChoiceSegmentedButtonRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        SegmentedButton(
          selected = modeTab == 0,
          onClick = { modeTab = 0 },
          shape = SegmentedButtonDefaults.itemShape(0, 2),
        ) {
          Text("Explore Rooms (${browseRooms.size})")
        }
        SegmentedButton(
          selected = modeTab == 1,
          onClick = { modeTab = 1 },
          shape = SegmentedButtonDefaults.itemShape(1, 2),
        ) {
          Text(
            if (pendingApplicantCount > 0) "My Flats · $pendingApplicantCount New" else "My Flats (${myRooms.size})",
          )
        }
      }

      if (modeTab == 0) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          item {
            FilterChip(
              selected = selectedCity == null,
              onClick = { selectedCity = null },
              label = { Text("All Cities") },
            )
          }
          items(RoomieCatalog.cities, key = { it }) { city ->
            FilterChip(
              selected = selectedCity == city,
              onClick = { selectedCity = city },
              label = { Text(city) },
            )
          }
        }

        if (browseRooms.isEmpty()) {
          RoomieEmptyState(
            icon = Icons.Rounded.Apartment,
            title = "No vacant rooms in ${selectedCity ?: "this filter"}",
            subtitle = "Try switching to All Cities or post your own vacant room with zero brokerage.",
            action = {
              RoomiePrimaryButton(text = "Show All Cities", onClick = { selectedCity = null })
            },
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            items(browseRooms, key = { it.first.id }) { (room, host, compat) ->
              RoomListingCard(
                room = room,
                host = host,
                compatibilityScore = compat.score,
                isOwnRoom = room.hostId == me.id,
                isSaved = room.id in savedRoomIds,
                onClick = { selectedRoom = room },
                onToggleSave = {
                  scope.launch { repository.toggleWishlist(WishlistTargetType.ROOM, room.id) }
                },
              )
            }
          }
        }
      } else {
        // Host My Listings & Applicants Inbox
        if (myRooms.isEmpty()) {
          RoomieEmptyState(
            icon = Icons.Rounded.Apartment,
            title = "You haven't posted a vacant room yet",
            subtitle = "Have a spare bedroom in your flat? List it in 60 seconds with ₹0 brokerage and rank applicants by compatibility.",
            action = {
              RoomiePrimaryButton(
                text = "Post a Vacant Room",
                leadingIcon = Icons.Rounded.Add,
                onClick = { showPostRoomSheet = true },
              )
            },
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            items(myRooms, key = { it.id }) { room ->
              val requests = appState.roomRequests
                .filter { it.roomId == room.id }
                .mapNotNull { req ->
                  val seeker = usersById[req.seekerId] ?: return@mapNotNull null
                  val compat = CompatibilityCalculator.evaluate(me, seeker, enforceCityMatch = false)
                  Triple(req, seeker, compat)
                }
                .sortedByDescending { it.third.score }

              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(room.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                      Text("${room.locality}, ${room.city} · ₹${room.monthlyRent}/mo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    LifestyleTagChip(
                      label = room.status.label,
                      emphasized = room.status == RoomStatus.AVAILABLE,
                    )
                  }

                  if (room.status == RoomStatus.AVAILABLE) {
                    OutlinedButton(
                      onClick = { scope.launch { repository.markRoomFilled(room.id) } },
                      shape = RoundedCornerShape(12.dp),
                    ) {
                      Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("Mark Room Filled")
                    }
                  }

                  Text(
                    text = "Applicants (${requests.size})",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  if (requests.isEmpty()) {
                    Text(
                      text = "No requests yet. Seekers in ${room.city} will appear here ranked by Compatibility %.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  } else {
                    requests.forEach { (req, seeker, compat) ->
                      Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                      ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                          Row(verticalAlignment = Alignment.CenterVertically) {
                            RoomiePhoto(
                              uri = seeker.photoUrls.firstOrNull(),
                              label = seeker.fullName,
                              modifier = Modifier.size(44.dp).clip(CircleShape),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${seeker.firstName}, ${seeker.age}", style = MaterialTheme.typography.titleSmall)
                                CompatibilityPill(score = compat.score, compact = true)
                              }
                              Text(seeker.organizationName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            LifestyleTagChip(req.status.label, emphasized = req.status == RoomRequestStatus.ACCEPTED)
                          }
                          if (req.introNote.isNotBlank()) {
                            Text(
                              text = "\"${req.introNote}\"",
                              style = MaterialTheme.typography.bodySmall,
                              color = MaterialTheme.colorScheme.onSurface,
                            )
                          }
                          if (req.status == RoomRequestStatus.PENDING) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                              OutlinedButton(
                                onClick = { scope.launch { repository.declineRoomRequest(req.id) } },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                              ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Decline")
                              }
                              RoomiePrimaryButton(
                                text = "Accept & Chat",
                                leadingIcon = Icons.Rounded.Check,
                                onClick = {
                                  scope.launch {
                                    val match = repository.acceptRoomRequest(req.id, compat.score)
                                    if (match != null) onOpenMatchChat(match.id)
                                  }
                                },
                                modifier = Modifier.weight(1.3f),
                              )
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
        }
      }
    }

    ExtendedFloatingActionButton(
      onClick = { showPostRoomSheet = true },
      icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
      text = { Text("Post Room") },
      containerColor = MaterialTheme.colorScheme.primaryContainer,
      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp),
    )
  }

  // Room Detail Bottom Sheet
  selectedRoom?.let { room ->
    val host = usersById[room.hostId]
    val compat = if (host != null && host.id != me.id) {
      CompatibilityCalculator.evaluate(me, host, enforceCityMatch = false)
    } else {
      CompatibilityResult(score = 100, passedDealbreakers = true)
    }
    val existingReq = appState.roomRequests.firstOrNull { it.roomId == room.id && it.seekerId == me.id }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
      onDismissRequest = { selectedRoom = null },
      sheetState = sheetState,
    ) {
      RoomDetailSheetContent(
        room = room,
        host = host,
        compatibility = compat,
        isOwnRoom = room.hostId == me.id,
        existingStatus = existingReq?.status,
        isSaved = room.id in savedRoomIds,
        onToggleSave = { scope.launch { repository.toggleWishlist(WishlistTargetType.ROOM, room.id) } },
        onShare = {
          val shareText = "Check out this ₹0 brokerage room on Roomie: ${room.title} in ${room.locality}, ${room.city} · ₹${room.monthlyRent}/mo (${room.roomType})."
          val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
          }
          context.startActivity(Intent.createChooser(intent, "Share Room via"))
        },
        onSubmitRequest = { note ->
          scope.launch {
            repository.requestRoom(room.id, note)
            selectedRoom = null
          }
        },
        onReport = {
          selectedRoom = null
          onReportTarget("ROOM", room.id, room.title)
        },
      )
    }
  }

  // Post a Vacant Room Sheet
  if (showPostRoomSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showPostRoomSheet = false },
      sheetState = sheetState,
    ) {
      PostRoomSheetContent(
        host = me,
        onPublish = { newRoom ->
          scope.launch {
            repository.upsertRoom(newRoom)
            showPostRoomSheet = false
            modeTab = 1
          }
        },
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoomListingCard(
  room: RoomListing,
  host: UserProfile?,
  compatibilityScore: Int,
  isOwnRoom: Boolean,
  isSaved: Boolean,
  onClick: () -> Unit,
  onToggleSave: () -> Unit,
) {
  Card(
    onClick = onClick,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    shape = RoundedCornerShape(24.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(176.dp),
      ) {
        RoomiePhoto(
          uri = room.photoUrls.firstOrNull(),
          label = room.title,
          isRoom = true,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0f to Color.Black.copy(alpha = 0.25f),
                0.5f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.72f),
              ),
            ),
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            shape = CircleShape,
          ) {
            Text(
              text = if (room.brokerage == 0) "₹0 Brokerage" else "Brokerage ₹${room.brokerage}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!isOwnRoom) {
              CompatibilityPill(score = compatibilityScore, compact = true)
            }
            Surface(
              onClick = onToggleSave,
              color = Color.Black.copy(alpha = 0.45f),
              contentColor = Color.White,
              shape = CircleShape,
              modifier = Modifier.size(36.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                  contentDescription = "Save room",
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
        ) {
          Text(
            text = "₹${room.monthlyRent}/mo",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${room.roomType} · ${room.furnishing}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }

      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(room.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
          Text(
            text = "${room.locality}, ${room.city} · Deposit ₹${room.securityDeposit}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          room.amenities.take(4).forEach { LifestyleTagChip(it) }
        }

        if (host != null) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RoomiePhoto(
                uri = host.photoUrls.firstOrNull(),
                label = host.fullName,
                modifier = Modifier.size(36.dp).clip(CircleShape),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isOwnRoom) "Listed by You" else "Flatmate: ${host.firstName}, ${host.age} · ${host.organizationName}",
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${host.lifestyle.foodPref.label} · ${host.lifestyle.sleepSchedule.label} · Clean ${host.lifestyle.cleanlinessLevel}/5",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun RoomDetailSheetContent(
  room: RoomListing,
  host: UserProfile?,
  compatibility: CompatibilityResult,
  isOwnRoom: Boolean,
  existingStatus: RoomRequestStatus?,
  isSaved: Boolean,
  onToggleSave: () -> Unit,
  onShare: () -> Unit,
  onSubmitRequest: (String) -> Unit,
  onReport: () -> Unit,
) {
  var introNote by rememberSaveable(room.id) { mutableStateOf("") }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    RoomiePhoto(
      uri = room.photoUrls.firstOrNull(),
      label = room.title,
      isRoom = true,
      cornerRadius = 20.dp,
      modifier = Modifier
        .fillMaxWidth()
        .height(190.dp),
    )

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
      Column(modifier = Modifier.weight(1f)) {
        Text(room.title, style = MaterialTheme.typography.titleLarge)
        Text("${room.locality}, ${room.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
      }
      Row {
        IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, contentDescription = "Share room") }
        IconButton(onClick = onToggleSave) {
          Icon(
            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = "Save room",
          )
        }
      }
    }

    // Transparent Financial Summary
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        FinanceStat("Rent/mo", "₹${room.monthlyRent}")
        FinanceStat("Deposit", "₹${room.securityDeposit}")
        FinanceStat("Maint./mo", "₹${room.maintenanceMonthly}")
        FinanceStat("Brokerage", "₹${room.brokerage}")
      }
    }

    Text(room.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Amenities", style = MaterialTheme.typography.titleSmall)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        room.amenities.forEach { LifestyleTagChip(it) }
      }
    }

    if (room.houseRules.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Society & House Rules", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          room.houseRules.forEach { LifestyleTagChip(it, emphasized = true) }
        }
      }
    }

    if (host != null && !isOwnRoom) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Meet Your Future Flatmate", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          RoomiePhoto(
            uri = host.photoUrls.firstOrNull(),
            label = host.fullName,
            modifier = Modifier.size(48.dp).clip(CircleShape),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text("${host.fullName}, ${host.age}", style = MaterialTheme.typography.titleSmall)
            Text(host.organizationName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          host.verificationLabel?.let { VerificationBadge("Verified") }
        }
        CompatibilityBreakdownCard(result = compatibility, title = "Compatibility with ${host.firstName}")
      }

      if (existingStatus != null) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Request Status: ${existingStatus.label}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(14.dp),
          )
        }
      } else {
        OutlinedTextField(
          value = introNote,
          onValueChange = { introNote = it },
          label = { Text("Quick intro note to ${host.firstName} (optional)") },
          placeholder = { Text("e.g., Moving to ${room.city} next week, clean & WFH hybrid...") },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        RoomiePrimaryButton(
          text = "Request to Match with ${host.firstName}",
          onClick = { onSubmitRequest(introNote) },
          modifier = Modifier.fillMaxWidth(),
        )
      }

      TextButton(onClick = onReport) {
        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Report Listing / Suspected Broker")
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
  }
}

@Composable
private fun FinanceStat(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PostRoomSheetContent(
  host: UserProfile,
  onPublish: (RoomListing) -> Unit,
) {
  var title by rememberSaveable { mutableStateOf("") }
  var description by rememberSaveable { mutableStateOf("") }
  var city by rememberSaveable { mutableStateOf(host.city) }
  var locality by rememberSaveable { mutableStateOf(host.preferredLocalities.firstOrNull() ?: RoomieCatalog.localitiesByCity[host.city]?.firstOrNull().orEmpty()) }
  var rentText by rememberSaveable { mutableStateOf("10000") }
  var depositText by rememberSaveable { mutableStateOf("25000") }
  var maintText by rememberSaveable { mutableStateOf("1000") }
  var roomType by rememberSaveable { mutableStateOf("Private · Attached Bath") }
  var furnishing by rememberSaveable { mutableStateOf("Semi-Furnished") }
  var genderPref by rememberSaveable { mutableStateOf(host.lifestyle.preferredRoommateGender) }
  var amenities by remember { mutableStateOf(listOf("Wi-Fi", "Washing Machine", "Fridge", "Power Backup")) }
  var photoUri by rememberSaveable { mutableStateOf("roomie://room/custom_${UUID.randomUUID().toString().take(6)}") }
  var error by rememberSaveable { mutableStateOf<String?>(null) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) photoUri = uri.toString()
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text("Post a Vacant Room (₹0 Brokerage)", style = MaterialTheme.typography.titleLarge)

    OutlinedButton(
      onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(if (photoUri.startsWith("roomie://")) "Add Room Photo (Optional)" else "Room Photo Selected ✓")
    }

    OutlinedTextField(
      value = title,
      onValueChange = { title = it; error = null },
      label = { Text("Listing Title") },
      placeholder = { Text("e.g., Sunny Private Room near Infopark") },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      RoomieCatalog.cities.forEach { c ->
        FilterChip(
          selected = city == c,
          onClick = {
            city = c
            locality = RoomieCatalog.localitiesByCity[c]?.firstOrNull().orEmpty()
          },
          label = { Text(c) },
        )
      }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      RoomieCatalog.localitiesByCity[city].orEmpty().forEach { loc ->
        FilterChip(selected = locality == loc, onClick = { locality = loc }, label = { Text(loc) })
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      OutlinedTextField(
        value = rentText,
        onValueChange = { rentText = it.filter(Char::isDigit) },
        label = { Text("Rent (₹/mo)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = depositText,
        onValueChange = { depositText = it.filter(Char::isDigit) },
        label = { Text("Deposit (₹)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.weight(1f),
      )
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf("Private · Attached Bath", "Private · Shared Bath", "Shared Room").forEach { rt ->
        FilterChip(selected = roomType == rt, onClick = { roomType = rt }, label = { Text(rt) })
      }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf("Unfurnished", "Semi-Furnished", "Fully Furnished").forEach { f ->
        FilterChip(selected = furnishing == f, onClick = { furnishing = f }, label = { Text(f) })
      }
    }

    Text("Amenities", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      RoomieCatalog.roomAmenities.forEach { a ->
        val active = a in amenities
        FilterChip(
          selected = active,
          onClick = { amenities = if (active) amenities - a else amenities + a },
          label = { Text(a) },
        )
      }
    }

    OutlinedTextField(
      value = description,
      onValueChange = { description = it },
      label = { Text("Description & House Rules") },
      placeholder = { Text("Mention flatmates, cook/maid, commute, society rules...") },
      minLines = 2,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    if (error != null) {
      Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }

    RoomiePrimaryButton(
      text = "Publish Vacant Room",
      onClick = {
        val rent = rentText.toIntOrNull() ?: 0
        if (title.isBlank() || rent < 1000) {
          error = "Enter a clear title and valid monthly rent."
          return@RoomiePrimaryButton
        }
        onPublish(
          RoomListing(
            id = "r_${UUID.randomUUID().toString().take(8)}",
            hostId = host.id,
            title = title.trim(),
            description = description.trim().ifBlank { "Zero-brokerage peer listing posted by ${host.firstName}." },
            city = city,
            locality = locality.ifBlank { city },
            monthlyRent = rent,
            securityDeposit = depositText.toIntOrNull() ?: 0,
            maintenanceMonthly = maintText.toIntOrNull() ?: 0,
            brokerage = 0,
            propertyType = "Apartment Flat",
            roomType = roomType,
            furnishing = furnishing,
            availableFrom = "Immediate",
            amenities = amenities,
            houseRules = listOf("Zero Brokerage", host.lifestyle.smoking.label, host.lifestyle.foodPref.label),
            photoUrls = listOf(photoUri),
            genderPreference = genderPref,
          ),
        )
      },
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(modifier = Modifier.height(12.dp))
  }
}
