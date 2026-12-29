package com.roomie.app.feature.rooms

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityBreakdownCard
import com.roomie.app.core.components.CompatibilityPill
import com.roomie.app.core.components.CompatibilityRingGauge
import com.roomie.app.core.components.DoubleBezelCard
import com.roomie.app.core.components.GlassPillBadge
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomieCircleIconButton
import com.roomie.app.core.components.RoomieEmptyState
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.components.VerificationBadge
import com.roomie.app.core.media.RoomiePhotoCatalog
import com.roomie.app.core.motion.RoomieMotion
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieTheme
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
  onOpenWishlist: () -> Unit,
  onOpenMatchChat: (String) -> Unit,
  onReportTarget: (targetType: String, targetId: String, targetLabel: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val me = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val extended = RoomieTheme.extendedColors

  var modeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Browse, 1 = My Flats & Applicants
  var selectedCity by rememberSaveable(me.id) { mutableStateOf<String?>(me.city) }
  var showCitySheet by remember { mutableStateOf(false) }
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
        if (me.womenOnlyMode) {
          host?.gender == Gender.FEMALE && (room.genderPreference == GenderPreference.WOMEN_ONLY || room.genderPreference == GenderPreference.ANY)
        } else if (host?.womenOnlyMode == true && me.gender != Gender.FEMALE) {
          false
        } else {
          true
        }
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

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding(),
  ) {
    // 1. Sleek Airbnb-Grade Editorial Header (City selector + Post Room + Saved — no overlapping FAB!)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Flats",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Surface(
          color = extended.cardCore,
          contentColor = MaterialTheme.colorScheme.onSurface,
          shape = CircleShape,
          border = BorderStroke(0.75.dp, extended.hairlineBorder),
          shadowElevation = 1.dp,
          modifier = Modifier
            .clip(CircleShape)
            .roomieBouncyClick(role = Role.Button) { showCitySheet = true },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = extended.coralAccent, modifier = Modifier.size(14.dp))
            Text(
              text = selectedCity ?: "All Cities",
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Select city", modifier = Modifier.size(15.dp))
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          color = extended.coralAccent,
          contentColor = Color.White,
          shape = CircleShape,
          shadowElevation = 2.dp,
          modifier = Modifier
            .clip(CircleShape)
            .roomieBouncyClick(role = Role.Button) { showPostRoomSheet = true },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Text("List Room", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
          }
        }
        RoomieCircleIconButton(
          icon = Icons.Outlined.BookmarkBorder,
          contentDescription = "Open Saved Wishlist",
          badgeDot = savedRoomIds.isNotEmpty(),
          onClick = onOpenWishlist,
        )
      }
    }

    // 2. Tactile Mode Pill Switcher
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 4.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(extended.bezelOuter)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      FlatsModePill(
        label = "Explore (${browseRooms.size})",
        selected = modeTab == 0,
        onClick = { modeTab = 0 },
        modifier = Modifier.weight(1f),
      )
      FlatsModePill(
        label = if (pendingApplicantCount > 0) "My Flats · $pendingApplicantCount New" else "My Flats (${myRooms.size})",
        selected = modeTab == 1,
        onClick = { modeTab = 1 },
        modifier = Modifier.weight(1f),
      )
    }

    if (modeTab == 0) {
      if (browseRooms.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(bottom = contentPadding.calculateBottomPadding()),
          contentAlignment = Alignment.Center,
        ) {
          RoomieEmptyState(
            icon = Icons.Rounded.Apartment,
            title = "No vacant rooms in ${selectedCity ?: "this filter"}",
            subtitle = "Switch to All Cities or list your own spare room with ₹0 brokerage.",
            action = {
              RoomiePrimaryButton(text = "Show All Cities", onClick = { selectedCity = null })
            },
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp,
          ),
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          items(
            items = browseRooms,
            key = { it.first.id },
            contentType = { "airbnb_room_card" },
          ) { (room, host, compat) ->
            AirbnbRoomListingCard(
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
      // Host My Listings & Ranked Applicants Inbox
      if (myRooms.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(bottom = contentPadding.calculateBottomPadding()),
          contentAlignment = Alignment.Center,
        ) {
          RoomieEmptyState(
            icon = Icons.Rounded.Apartment,
            title = "No rooms listed yet",
            subtitle = "Have a vacant room in your flat? Post it in 60 seconds with ₹0 brokerage and rank applicants by compatibility.",
            action = {
              RoomiePrimaryButton(
                text = "Post a Vacant Room",
                leadingIcon = Icons.Rounded.Add,
                onClick = { showPostRoomSheet = true },
              )
            },
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp,
          ),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          items(
            items = myRooms,
            key = { it.id },
            contentType = { "host_room_card" },
          ) { room ->
            val requests = appState.roomRequests
              .filter { it.roomId == room.id }
              .mapNotNull { req ->
                val seeker = usersById[req.seekerId] ?: return@mapNotNull null
                val compat = CompatibilityCalculator.evaluate(me, seeker, enforceCityMatch = false)
                Triple(req, seeker, compat)
              }
              .sortedByDescending { it.third.score }

            DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  RoomiePhoto(
                    uri = room.photoUrls.firstOrNull(),
                    label = room.title,
                    isRoom = true,
                    cornerRadius = 14.dp,
                    modifier = Modifier.size(64.dp),
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(room.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                      text = "${room.locality} · ₹${room.monthlyRent}/mo",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.primary,
                    )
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
                  text = "Compatibility-Ranked Applicants (${requests.size})",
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
                      shape = RoundedCornerShape(18.dp),
                      border = BorderStroke(0.75.dp, extended.hairlineBorder),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          RoomiePhoto(
                            uri = seeker.photoUrls.firstOrNull(),
                            label = seeker.fullName,
                            modifier = Modifier.size(46.dp).clip(CircleShape),
                          )
                          Spacer(modifier = Modifier.width(10.dp))
                          Column(modifier = Modifier.weight(1f)) {
                            Text("${seeker.firstName}, ${seeker.age}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(seeker.organizationName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                          }
                          CompatibilityRingGauge(score = compat.score, size = 46.dp, strokeWidth = 3.8.dp)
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
                              modifier = Modifier.weight(1f).height(46.dp),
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
                              modifier = Modifier.weight(1.35f).height(46.dp),
                            )
                          }
                        } else {
                          LifestyleTagChip(req.status.label, emphasized = req.status == RoomRequestStatus.ACCEPTED)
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

  // City Selector Bottom Sheet
  if (showCitySheet) {
    ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Filter Rooms by City", style = MaterialTheme.typography.headlineSmall)
        val options: List<Pair<String?, String>> = listOf(null to "All Cities") + RoomieCatalog.cities.map { it to it }
        options.forEach { (cityVal, label) ->
          val active = selectedCity == cityVal
          Surface(
            color = if (active) MaterialTheme.colorScheme.primaryContainer else extended.cardCore,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(0.75.dp, if (active) MaterialTheme.colorScheme.primary else extended.hairlineBorder),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .roomieBouncyClick(role = Role.RadioButton) {
                selectedCity = cityVal
                showCitySheet = false
              },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
              if (active) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
            }
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
      }
    }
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

@Composable
private fun FlatsModePill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RoomieTheme.extendedColors
  val bg by animateColorAsState(
    targetValue = if (selected) extended.cardCore else Color.Transparent,
    animationSpec = RoomieMotion.spatialFastSpec(),
    label = "flatsPillBg",
  )
  val fg by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    animationSpec = RoomieMotion.spatialFastSpec(),
    label = "flatsPillFg",
  )

  Surface(
    color = bg,
    contentColor = fg,
    shape = RoundedCornerShape(14.dp),
    shadowElevation = if (selected) 2.dp else 0.dp,
    modifier = modifier
      .height(40.dp)
      .clip(RoundedCornerShape(14.dp))
      .roomieBouncyClick(role = Role.Tab, onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AirbnbRoomListingCard(
  room: RoomListing,
  host: UserProfile?,
  compatibilityScore: Int,
  isOwnRoom: Boolean,
  isSaved: Boolean,
  onClick: () -> Unit,
  onToggleSave: () -> Unit,
) {
  val extended = RoomieTheme.extendedColors
  val gallery = remember(room.id, room.photoUrls) { RoomiePhotoCatalog.galleryForRoom(room) }
  val pagerState = rememberPagerState(pageCount = { gallery.size })

  DoubleBezelCard(
    outerRadius = 28.dp,
    bezelPadding = 4.dp,
    innerPadding = PaddingValues(0.dp),
    onClick = onClick,
  ) {
    Column {
      // 1. Airbnb-Style Swipeable HorizontalPager Room Gallery
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(216.dp),
      ) {
        HorizontalPager(
          state = pagerState,
          key = { gallery[it] },
          modifier = Modifier.fillMaxSize(),
        ) { page ->
          RoomiePhoto(
            uri = gallery[page],
            label = room.title,
            isRoom = true,
            modifier = Modifier.fillMaxSize(),
          )
        }

        // Subtle top & bottom gradient scrims for badges and dots
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0f to Color.Black.copy(alpha = 0.34f),
                0.35f to Color.Transparent,
                0.68f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.65f),
              ),
            ),
        )

        // Top Row: ₹0 Brokerage + Save Heart/Bookmark
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          GlassPillBadge(
            text = if (room.brokerage == 0) "₹0 Brokerage" else "Brokerage ₹${room.brokerage}",
            icon = Icons.Rounded.Shield,
            containerColor = Color(0xCC064E3B),
            contentColor = Color(0xFFD1FAE5),
            borderColor = Color(0x5534D399),
          )

          Surface(
            color = Color(0x99141210),
            contentColor = if (isSaved) extended.coralAccentBright else Color.White,
            shape = CircleShape,
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .roomieBouncyClick(role = Role.Button, onClick = onToggleSave),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (isSaved) "Remove saved room" else "Save room",
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }

        // Bottom Row over Photo: Host Passport Pill + Morphing Pager Dots
        Row(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          if (host != null) {
            Surface(
              color = Color(0xD9141210),
              contentColor = Color.White,
              shape = CircleShape,
              border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.20f)),
            ) {
              Row(
                modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                RoomiePhoto(
                  uri = host.photoUrls.firstOrNull(),
                  label = host.fullName,
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White, CircleShape),
                )
                Column {
                  Text(
                    text = if (isOwnRoom) "Listed by You" else "${host.firstName}, ${host.age}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                  )
                  if (!isOwnRoom) {
                    Text(
                      text = "$compatibilityScore% flatmate match",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF6EE7B7),
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          } else {
            Spacer(modifier = Modifier.width(1.dp))
          }

          // Morphing pill page indicator dots
          Row(
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.45f))
              .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            repeat(gallery.size) { idx ->
              Box(
                modifier = Modifier
                  .size(width = if (pagerState.currentPage == idx) 16.dp else 5.dp, height = 5.dp)
                  .clip(CircleShape)
                  .background(if (pagerState.currentPage == idx) Color.White else Color.White.copy(alpha = 0.45f)),
              )
            }
          }
        }
      }

      // 2. Crisp Editorial Room Metadata & Rent Footer
      Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = room.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = extended.coralAccent, modifier = Modifier.size(14.dp))
              Text(
                text = "${room.locality}, ${room.city} · ${room.furnishing}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          if (!isOwnRoom) {
            Spacer(modifier = Modifier.width(8.dp))
            CompatibilityPill(score = compatibilityScore, compact = true)
          }
        }

        // Clean single-line highlight strip
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          LifestyleTagChip(room.roomType)
          room.amenities.take(3).forEach { LifestyleTagChip(it) }
        }

        // Price & Deposit row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Row(verticalAlignment = Alignment.Bottom) {
            Text(
              text = "₹${room.monthlyRent}",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = " /month",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(bottom = 2.dp),
            )
          }
          Text(
            text = "Deposit ₹${room.securityDeposit} · ${room.availableFrom}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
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
  val gallery = remember(room.id, room.photoUrls) { RoomiePhotoCatalog.galleryForRoom(room) }
  val pagerState = rememberPagerState(pageCount = { gallery.size })
  val extended = RoomieTheme.extendedColors

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Full-bleed swipeable gallery
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(220.dp)
        .clip(RoundedCornerShape(24.dp)),
    ) {
      HorizontalPager(
        state = pagerState,
        key = { gallery[it] },
        modifier = Modifier.fillMaxSize(),
      ) { page ->
        RoomiePhoto(
          uri = gallery[page],
          label = room.title,
          isRoom = true,
          modifier = Modifier.fillMaxSize(),
        )
      }
      Row(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RoomieCircleIconButton(icon = Icons.Rounded.Share, contentDescription = "Share room", onClick = onShare)
        RoomieCircleIconButton(
          icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
          contentDescription = "Save room",
          active = isSaved,
          onClick = onToggleSave,
        )
      }
      Row(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(12.dp)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.45f))
          .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        repeat(gallery.size) { idx ->
          Box(
            modifier = Modifier
              .size(width = if (pagerState.currentPage == idx) 16.dp else 5.dp, height = 5.dp)
              .clip(CircleShape)
              .background(if (pagerState.currentPage == idx) Color.White else Color.White.copy(alpha = 0.45f)),
          )
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(room.title, style = MaterialTheme.typography.headlineSmall)
      Text(
        text = "${room.locality}, ${room.city} · ${room.propertyType} · ${room.furnishing}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
      )
    }

    // 2x2 Bento Transparent Financial Grid
    DoubleBezelCard(innerPadding = PaddingValues(14.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          BentoCostTile("Monthly Rent", "₹${room.monthlyRent}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
          BentoCostTile("Security Deposit", "₹${room.securityDeposit}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          BentoCostTile("Maintenance/mo", "₹${room.maintenanceMonthly}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
          BentoCostTile(
            label = "Brokerage",
            value = if (room.brokerage == 0) "₹0 (Direct)" else "₹${room.brokerage}",
            valueColor = if (room.brokerage == 0) extended.emeraldAccent else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    Text(room.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text("Amenities", style = MaterialTheme.typography.titleSmall)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        room.amenities.forEach { LifestyleTagChip(it) }
      }
    }

    if (room.houseRules.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Society & House Rules", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          room.houseRules.forEach { LifestyleTagChip(it, emphasized = true) }
        }
      }
    }

    if (host != null && !isOwnRoom) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Meet Your Future Flatmate", style = MaterialTheme.typography.titleMedium)
        DoubleBezelCard(innerPadding = PaddingValues(14.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RoomiePhoto(
              uri = host.photoUrls.firstOrNull(),
              label = host.fullName,
              modifier = Modifier.size(52.dp).clip(CircleShape),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text("${host.fullName}, ${host.age}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text(host.organizationName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            host.verificationLabel?.let { VerificationBadge("Verified") }
          }
        }
        CompatibilityBreakdownCard(result = compatibility, title = "Compatibility with ${host.firstName}")
      }

      if (existingStatus != null) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Request Status: ${existingStatus.label}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(16.dp),
          )
        }
      } else {
        OutlinedTextField(
          value = introNote,
          onValueChange = { introNote = it },
          label = { Text("Quick intro note to ${host.firstName} (optional)") },
          placeholder = { Text("e.g., Moving to ${room.city} next week, clean & WFH hybrid...") },
          shape = RoundedCornerShape(15.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        RoomiePrimaryButton(
          text = "₹${room.monthlyRent}/mo · Request to Match",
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
private fun BentoCostTile(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = valueColor)
    }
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
  var locality by rememberSaveable {
    mutableStateOf(host.preferredLocalities.firstOrNull() ?: RoomieCatalog.localitiesByCity[host.city]?.firstOrNull().orEmpty())
  }
  var rentText by rememberSaveable { mutableStateOf("10000") }
  var depositText by rememberSaveable { mutableStateOf("25000") }
  var maintText by rememberSaveable { mutableStateOf("1000") }
  var roomType by rememberSaveable { mutableStateOf("Private · Attached Bath") }
  var furnishing by rememberSaveable { mutableStateOf("Semi-Furnished") }
  var genderPref by rememberSaveable { mutableStateOf(host.lifestyle.preferredRoommateGender) }
  var amenities by remember { mutableStateOf(listOf("Wi-Fi", "Washing Machine", "Fridge", "Power Backup")) }
  var photoUri by rememberSaveable { mutableStateOf("roomie://res/room_1") }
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
    Text("Post a Vacant Room (₹0 Brokerage)", style = MaterialTheme.typography.headlineSmall)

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
      shape = RoundedCornerShape(15.dp),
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
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier.weight(1f),
      )
      OutlinedTextField(
        value = depositText,
        onValueChange = { depositText = it.filter(Char::isDigit) },
        label = { Text("Deposit (₹)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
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
      shape = RoundedCornerShape(15.dp),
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
