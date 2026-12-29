package com.roomie.app.feature.discover

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.roomie.app.core.components.CompatibilityBreakdownCard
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
import com.roomie.app.core.theme.RoomieFonts
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.engine.CompatibilityCalculator
import com.roomie.app.domain.model.CompatibilityResult
import com.roomie.app.domain.model.DiscoverFilters
import com.roomie.app.domain.model.FoodPreference
import com.roomie.app.domain.model.MatchRecord
import com.roomie.app.domain.model.RenterIntent
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.RoomieCatalog
import com.roomie.app.domain.model.SmokingHabit
import com.roomie.app.domain.model.SwipeDirection
import com.roomie.app.domain.model.UserProfile
import com.roomie.app.domain.model.WishlistTargetType
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

data class RankedCandidate(
  val profile: UserProfile,
  val compatibility: CompatibilityResult,
)

enum class ListSortMode(val label: String) {
  BEST_MATCH("Best Match"),
  LOWEST_BUDGET("Lowest Budget"),
  VERIFIED_FIRST("Verified First"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
  appState: RoomieAppState,
  contentPadding: PaddingValues,
  onOpenWishlist: () -> Unit,
  onOpenMatchChat: (String) -> Unit,
  onReportTarget: (targetType: String, targetId: String, targetLabel: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentUser = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current
  val extended = RoomieTheme.extendedColors

  var isListView by rememberSaveable { mutableStateOf(false) }
  var showCitySheet by remember { mutableStateOf(false) }
  var showFilterSheet by remember { mutableStateOf(false) }
  var filters by remember(currentUser.id) { mutableStateOf(DiscoverFilters(city = currentUser.city)) }
  var sortMode by rememberSaveable { mutableStateOf(ListSortMode.BEST_MATCH) }
  var selectedCandidate by remember { mutableStateOf<RankedCandidate?>(null) }
  var celebratedMatch by remember { mutableStateOf<Pair<MatchRecord, UserProfile>?>(null) }
  val passedStack = remember(currentUser.id) { mutableStateListOf<String>() }

  val hasCustomFilters = remember(filters) {
    filters.intent != null ||
      filters.maxBudget < 35000 ||
      filters.foodPref != null ||
      filters.smoking != null ||
      filters.verifiedOnly ||
      filters.minCompatibility > 0
  }

  val blockedIds = remember(appState.blocks, currentUser.id) {
    appState.blocks
      .filter { it.blockerId == currentUser.id || it.blockedId == currentUser.id }
      .flatMap { listOf(it.blockerId, it.blockedId) }
      .toSet()
  }
  val swipedIds = remember(appState.swipes, currentUser.id) {
    appState.swipes.filter { it.swiperId == currentUser.id }.map { it.targetId }.toSet()
  }
  val savedProfileIds = remember(appState.wishlists, currentUser.id) {
    appState.wishlists
      .filter { it.userId == currentUser.id && it.targetType == WishlistTargetType.PROFILE }
      .map { it.targetId }
      .toSet()
  }

  val candidates = remember(appState.users, currentUser, blockedIds, swipedIds, filters, sortMode) {
    appState.users
      .asSequence()
      .filter { it.id != currentUser.id }
      .filter { !it.isPaused && it.onboardingCompleted }
      .filter { it.id !in blockedIds && it.id !in swipedIds }
      .filter { candidate ->
        val cityOk = filters.city == null || candidate.city.equals(filters.city, ignoreCase = true)
        val intentOk = if (filters.intent != null) {
          candidate.intent == filters.intent
        } else {
          when (currentUser.intent) {
            RenterIntent.LOOKING_FOR_ROOM -> candidate.intent != RenterIntent.LOOKING_FOR_ROOM || candidate.city == currentUser.city
            RenterIntent.HAVE_A_ROOM -> candidate.intent != RenterIntent.HAVE_A_ROOM
            RenterIntent.TEAM_UP -> true
          }
        }
        val budgetOk = candidate.budgetMin <= filters.maxBudget
        val foodOk = filters.foodPref == null || candidate.lifestyle.foodPref == filters.foodPref
        val smokeOk = filters.smoking == null || candidate.lifestyle.smoking == filters.smoking
        val verifiedOk = !filters.verifiedOnly || candidate.isVerified
        cityOk && intentOk && budgetOk && foodOk && smokeOk && verifiedOk
      }
      .map { candidate ->
        RankedCandidate(
          profile = candidate,
          compatibility = CompatibilityCalculator.evaluate(
            a = currentUser,
            b = candidate,
            enforceCityMatch = filters.city != null,
          ),
        )
      }
      .filter { it.compatibility.passedDealbreakers && it.compatibility.score >= filters.minCompatibility }
      .let { seq ->
        when (sortMode) {
          ListSortMode.BEST_MATCH -> seq.sortedByDescending { it.compatibility.score }
          ListSortMode.LOWEST_BUDGET -> seq.sortedBy { it.profile.budgetMin }
          ListSortMode.VERIFIED_FIRST -> seq.sortedWith(
            compareByDescending<RankedCandidate> { it.profile.isVerified }.thenByDescending { it.compatibility.score },
          )
        }
      }
      .toList()
  }

  fun performSwipe(candidate: RankedCandidate, direction: SwipeDirection) {
    haptic.performHapticFeedback(
      if (direction == SwipeDirection.LIKE) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
    )
    scope.launch {
      if (direction == SwipeDirection.PASS) {
        passedStack.add(candidate.profile.id)
      }
      val match = repository.recordSwipe(
        targetUserId = candidate.profile.id,
        direction = direction,
        compatibilityScore = candidate.compatibility.score,
      )
      if (match != null) {
        celebratedMatch = match to candidate.profile
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
      .padding(bottom = contentPadding.calculateBottomPadding()),
  ) {
    // 1. Single Compact Editorial Header (Replaces 140dp double bar -> frees +85dp for hero photo!)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          color = extended.coralAccent,
          contentColor = Color.White,
          shape = RoundedCornerShape(11.dp),
          modifier = Modifier.size(34.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.HomeWork, contentDescription = null, modifier = Modifier.size(18.dp))
          }
        }

        // Tappable City Selector Pill ("Kochi ▾")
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.LocationOn,
              contentDescription = null,
              tint = extended.coralAccent,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = filters.city ?: "All Cities",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowDown,
              contentDescription = "Choose city",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        RoomieCircleIconButton(
          icon = if (isListView) Icons.Rounded.Style else Icons.AutoMirrored.Rounded.ViewList,
          contentDescription = if (isListView) "Switch to Swipe Deck" else "Switch to List View",
          active = isListView,
          onClick = { isListView = !isListView },
        )
        RoomieCircleIconButton(
          icon = Icons.Rounded.Tune,
          contentDescription = "Open Discovery Filters",
          badgeDot = hasCustomFilters,
          onClick = { showFilterSheet = true },
        )
        RoomieCircleIconButton(
          icon = Icons.Outlined.BookmarkBorder,
          contentDescription = "Open Saved Wishlist",
          badgeDot = savedProfileIds.isNotEmpty(),
          onClick = onOpenWishlist,
        )
      }
    }

    if (candidates.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        RoomieEmptyState(
          icon = Icons.Rounded.Explore,
          title = "You've seen everyone here",
          subtitle = "Switch cities, broaden filters, or undo your last skip to keep exploring flatmates.",
          action = {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              if (passedStack.isNotEmpty()) {
                OutlinedButton(
                  onClick = {
                    val lastId = passedStack.removeAt(passedStack.lastIndex)
                    scope.launch { repository.undoLastPass(lastId) }
                  },
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Undo Skip")
                }
              }
              RoomiePrimaryButton(
                text = "Explore All Cities",
                onClick = { filters = DiscoverFilters(city = null) },
              )
            }
          },
        )
      }
    } else if (isListView) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Bounded 3-item sort strip -> standard Row (zero LazyRow virtualization overhead)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ListSortMode.entries.forEach { mode ->
            val selected = sortMode == mode
            val bg by animateColorAsState(
              targetValue = if (selected) MaterialTheme.colorScheme.onBackground else extended.cardCore,
              animationSpec = RoomieMotion.spatialFastSpec(),
              label = "sortBg",
            )
            val fg by animateColorAsState(
              targetValue = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
              animationSpec = RoomieMotion.spatialFastSpec(),
              label = "sortFg",
            )
            Surface(
              color = bg,
              contentColor = fg,
              shape = CircleShape,
              border = if (selected) null else BorderStroke(0.75.dp, extended.hairlineBorder),
              modifier = Modifier
                .clip(CircleShape)
                .roomieBouncyClick(role = Role.Tab) { sortMode = mode },
            ) {
              Text(
                text = mode.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              )
            }
          }
        }

        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(
            items = candidates,
            key = { it.profile.id },
            contentType = { "candidate_bento_card" },
          ) { item ->
            CandidateListCard(
              item = item,
              isSaved = item.profile.id in savedProfileIds,
              onClick = { selectedCandidate = item },
              onToggleSave = {
                scope.launch { repository.toggleWishlist(WishlistTargetType.PROFILE, item.profile.id) }
              },
              onLike = { performSwipe(item, SwipeDirection.LIKE) },
              onPass = { performSwipe(item, SwipeDirection.PASS) },
            )
          }
        }
      }
    } else {
      // 2. Hero Multi-Photo Story Swipe Deck + Drag-Reactive Action Dock
      val topCandidate = candidates.first()
      val nextCandidate = candidates.getOrNull(1)
      val swipeThresholdPx = with(LocalDensity.current) { 115.dp.toPx() }
      val exitDistancePx = with(LocalDensity.current) { 480.dp.toPx() }
      val dragOffsetX = remember(topCandidate.profile.id) { Animatable(0f) }

      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          contentAlignment = Alignment.Center,
        ) {
          // Next card smoothly scales up as you drag the top card (deferred to graphicsLayer!)
          if (nextCandidate != null) {
            SwipeCardVisual(
              item = nextCandidate,
              slideIndex = 0,
              onOpenBreakdown = {},
              modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                  val dragFrac = (abs(dragOffsetX.value) / swipeThresholdPx).coerceIn(0f, 1f)
                  val s = 0.94f + (0.06f * dragFrac)
                  scaleX = s
                  scaleY = s
                  translationY = (1f - dragFrac) * 18.dp.toPx()
                  alpha = 0.72f + (0.28f * dragFrac)
                },
            )
          }

          key(topCandidate.profile.id) {
            SwipeableStoryCard(
              item = topCandidate,
              offsetX = dragOffsetX,
              swipeThresholdPx = swipeThresholdPx,
              exitDistancePx = exitDistancePx,
              onSwiped = { dir -> performSwipe(topCandidate, dir) },
              onOpenBreakdown = { selectedCandidate = topCandidate },
              modifier = Modifier.fillMaxSize(),
            )
          }
        }

        // 3. Drag-Reactive Floating Action Dock (reads dragOffsetX exclusively in graphicsLayer)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DeckActionCircle(
            icon = Icons.Rounded.Replay,
            contentDescription = "Undo last skip",
            containerColor = extended.cardCore,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            borderColor = extended.hairlineBorder,
            enabled = passedStack.isNotEmpty(),
            sizeDp = 48,
            onClick = {
              if (passedStack.isNotEmpty()) {
                val lastId = passedStack.removeAt(passedStack.lastIndex)
                scope.launch { repository.undoLastPass(lastId) }
              }
            },
          )
          DeckActionCircle(
            icon = Icons.Rounded.Close,
            contentDescription = "Skip ${topCandidate.profile.firstName}",
            containerColor = extended.cardCore,
            contentColor = MaterialTheme.colorScheme.error,
            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
            sizeDp = 62,
            dragBoostProvider = { (-dragOffsetX.value / swipeThresholdPx).coerceIn(0f, 1f) },
            onClick = {
              scope.launch {
                dragOffsetX.animateTo(-exitDistancePx, tween(210))
                performSwipe(topCandidate, SwipeDirection.PASS)
              }
            },
          )
          val topSaved = topCandidate.profile.id in savedProfileIds
          DeckActionCircle(
            icon = if (topSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (topSaved) "Remove from Wishlist" else "Save to Wishlist",
            containerColor = if (topSaved) MaterialTheme.colorScheme.secondaryContainer else extended.cardCore,
            contentColor = if (topSaved) MaterialTheme.colorScheme.onSecondaryContainer else extended.emeraldAccent,
            borderColor = extended.hairlineBorder,
            sizeDp = 48,
            onClick = {
              scope.launch { repository.toggleWishlist(WishlistTargetType.PROFILE, topCandidate.profile.id) }
            },
          )
          DeckActionCircle(
            icon = Icons.Rounded.Favorite,
            contentDescription = "Like ${topCandidate.profile.firstName}",
            containerColor = extended.coralAccent,
            contentColor = Color.White,
            borderColor = Color.Transparent,
            sizeDp = 62,
            dragBoostProvider = { (dragOffsetX.value / swipeThresholdPx).coerceIn(0f, 1f) },
            onClick = {
              scope.launch {
                dragOffsetX.animateTo(exitDistancePx, tween(210))
                performSwipe(topCandidate, SwipeDirection.LIKE)
              }
            },
          )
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
        Text("Choose City", style = MaterialTheme.typography.headlineSmall)
        Text(
          "Filter flatmates by city or explore across all 4 hubs.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val cityOptions: List<Pair<String?, String>> = listOf(null to "All Cities (Kochi · BLR · CHN · HYD)") +
          RoomieCatalog.cities.map { it to it }
        cityOptions.forEach { (cityVal, label) ->
          val active = filters.city == cityVal
          Surface(
            color = if (active) MaterialTheme.colorScheme.primaryContainer else extended.cardCore,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(0.75.dp, if (active) MaterialTheme.colorScheme.primary else extended.hairlineBorder),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .roomieBouncyClick(role = Role.RadioButton) {
                filters = filters.copy(city = cityVal)
                showCitySheet = false
              },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
              )
              if (active) {
                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }

  // Full Profile + 5-Pillar Compatibility Breakdown Sheet
  selectedCandidate?.let { item ->
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { selectedCandidate = null },
      sheetState = sheetState,
    ) {
      CandidateDetailSheetContent(
        item = item,
        isSaved = item.profile.id in savedProfileIds,
        onToggleSave = {
          scope.launch { repository.toggleWishlist(WishlistTargetType.PROFILE, item.profile.id) }
        },
        onLike = {
          selectedCandidate = null
          performSwipe(item, SwipeDirection.LIKE)
        },
        onPass = {
          selectedCandidate = null
          performSwipe(item, SwipeDirection.PASS)
        },
        onReport = {
          selectedCandidate = null
          onReportTarget("PROFILE", item.profile.id, item.profile.fullName)
        },
        onBlock = {
          selectedCandidate = null
          scope.launch { repository.blockUser(item.profile.id) }
        },
      )
    }
  }

  // Filter Sheet
  if (showFilterSheet) {
    ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
      DiscoverFilterSheetContent(
        current = filters,
        onApply = {
          filters = it
          showFilterSheet = false
        },
        onReset = {
          filters = DiscoverFilters(city = currentUser.city)
          showFilterSheet = false
        },
      )
    }
  }

  // Hero Moment #2: Full-Screen Editorial Match Celebration Overlay with Inline Quick-Reply
  celebratedMatch?.let { (match, matchedUser) ->
    MatchCelebrationOverlay(
      currentUser = currentUser,
      matchedUser = matchedUser,
      score = match.compatibilityScore,
      onSendQuickReply = { quickMsg ->
        celebratedMatch = null
        scope.launch {
          if (quickMsg.isNotBlank()) {
            repository.sendTextMessage(match.id, quickMsg.trim())
          }
          onOpenMatchChat(match.id)
        }
      },
      onDismiss = { celebratedMatch = null },
    )
  }
}

@Composable
private fun SwipeableStoryCard(
  item: RankedCandidate,
  offsetX: Animatable<Float, *>,
  swipeThresholdPx: Float,
  exitDistancePx: Float,
  onSwiped: (SwipeDirection) -> Unit,
  onOpenBreakdown: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current
  val extended = RoomieTheme.extendedColors
  var slideIndex by remember(item.profile.id) { mutableIntStateOf(0) }
  val totalSlides = 3

  Box(
    modifier = modifier
      .graphicsLayer {
        translationX = offsetX.value
        rotationZ = (offsetX.value / 30f).coerceIn(-11f, 11f)
      }
      .pointerInput(item.profile.id) {
        detectHorizontalDragGestures(
          onDragEnd = {
            val current = offsetX.value
            scope.launch {
              when {
                current > swipeThresholdPx -> {
                  offsetX.animateTo(exitDistancePx, tween(200))
                  onSwiped(SwipeDirection.LIKE)
                }
                current < -swipeThresholdPx -> {
                  offsetX.animateTo(-exitDistancePx, tween(200))
                  onSwiped(SwipeDirection.PASS)
                }
                else -> {
                  offsetX.animateTo(0f, RoomieMotion.SpatialExpressive)
                }
              }
            }
          },
          onDragCancel = {
            scope.launch { offsetX.animateTo(0f, RoomieMotion.SpatialDefault) }
          },
          onHorizontalDrag = { _, dragAmount ->
            scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
          },
        )
      }
      .pointerInput(item.profile.id) {
        detectTapGestures { pos ->
          val h = size.height.toFloat()
          val w = size.width.toFloat()
          if (pos.y > h * 0.64f) {
            // Tapping the bottom identity/insight region opens full 5-pillar breakdown sheet
            onOpenBreakdown()
          } else if (pos.x < w * 0.36f) {
            if (slideIndex > 0) {
              slideIndex -= 1
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
          } else if (pos.x > w * 0.64f) {
            if (slideIndex < totalSlides - 1) {
              slideIndex += 1
              haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
          } else {
            onOpenBreakdown()
          }
        }
      },
  ) {
    SwipeCardVisual(
      item = item,
      slideIndex = slideIndex,
      onOpenBreakdown = onOpenBreakdown,
      modifier = Modifier.fillMaxSize(),
    )

    // Dynamic INTERESTED / SKIP stamps driven cleanly in graphicsLayer
    Surface(
      color = extended.matchHighContainer.copy(alpha = 0.94f),
      contentColor = extended.onMatchHighContainer,
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(2.dp, extended.onMatchHighContainer),
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(top = 66.dp, start = 20.dp)
        .graphicsLayer {
          val p = ((offsetX.value - 24f) / swipeThresholdPx).coerceIn(0f, 1f)
          alpha = p
          rotationZ = -10f
          scaleX = 0.85f + 0.15f * p
          scaleY = 0.85f + 0.15f * p
        },
    ) {
      Text(
        text = "INTERESTED",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }

    Surface(
      color = extended.matchLowContainer.copy(alpha = 0.94f),
      contentColor = extended.onMatchLowContainer,
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(2.dp, extended.onMatchLowContainer),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 66.dp, end = 20.dp)
        .graphicsLayer {
          val p = ((-offsetX.value - 24f) / swipeThresholdPx).coerceIn(0f, 1f)
          alpha = p
          rotationZ = 10f
          scaleX = 0.85f + 0.15f * p
          scaleY = 0.85f + 0.15f * p
        },
    ) {
      Text(
        text = "SKIP",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
      )
    }
  }
}

@Composable
private fun SwipeCardVisual(
  item: RankedCandidate,
  slideIndex: Int,
  onOpenBreakdown: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val p = item.profile
  val storyPhotos = remember(p.id, p.photoUrls) { RoomiePhotoCatalog.storyPhotosForProfile(p) }
  val activePhoto = storyPhotos.getOrElse(slideIndex) { storyPhotos.firstOrNull() }
  val isRoomSlide = slideIndex > 0

  Surface(
    modifier = modifier.shadow(
      elevation = 10.dp,
      shape = RoundedCornerShape(30.dp),
      ambientColor = Color.Black.copy(alpha = 0.18f),
      spotColor = Color.Black.copy(alpha = 0.20f),
    ),
    shape = RoundedCornerShape(30.dp),
    color = Color(0xFF141210),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      RoomiePhoto(
        uri = activePhoto,
        label = p.fullName,
        isRoom = isRoomSlide,
        modifier = Modifier.fillMaxSize(),
      )

      // Multi-stop cinema scrim tuned for daylight photography legibility
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to Color.Black.copy(alpha = 0.42f),
              0.18f to Color.Transparent,
              0.50f to Color.Black.copy(alpha = 0.15f),
              0.72f to Color.Black.copy(alpha = 0.72f),
              1.0f to Color.Black.copy(alpha = 0.94f),
            ),
          ),
      )

      // Top Story Progress Bars (Hinge / Bumble style)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        repeat(storyPhotos.size) { idx ->
          Box(
            modifier = Modifier
              .weight(1f)
              .height(3.5.dp)
              .clip(CircleShape)
              .background(
                if (idx == slideIndex) Color.White else Color.White.copy(alpha = 0.35f),
              ),
          )
        }
      }

      // Top Overlay: Intent Glass Pill + Animated Radial Compatibility Ring Gauge
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 16.dp, end = 16.dp, top = 26.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          GlassPillBadge(text = p.intent.label)
          if (slideIndex == 1) {
            GlassPillBadge(
              text = "Living Prompt",
              icon = Icons.Rounded.AutoAwesome,
              containerColor = Color(0xCC0B6E5B),
            )
          } else if (slideIndex == 2) {
            GlassPillBadge(
              text = "Home Vibe",
              containerColor = Color(0xB82D2A27),
            )
          }
        }

        CompatibilityRingGauge(
          score = item.compatibility.score,
          size = 62.dp,
          strokeWidth = 4.5.dp,
          darkBackdrop = true,
          showMatchLabel = true,
        )
      }

      // Slide 1: Hinge-style Floating Prompt Spotlight Card over Room Photo
      if (slideIndex == 1 && p.lifestyle.prompts.isNotEmpty()) {
        val prompt = p.lifestyle.prompts.first()
        Surface(
          color = Color(0xE6161412),
          contentColor = Color.White,
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
          modifier = Modifier
            .align(Alignment.Center)
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        ) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = prompt.question.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFFF967D),
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "\"${prompt.answer}\"",
              fontFamily = RoomieFonts.EditorialSerif,
              fontStyle = FontStyle.Italic,
              fontSize = 24.sp,
              lineHeight = 30.sp,
              color = Color.White,
            )
          }
        }
      }

      // Bottom Identity & Zero-Truncation Insight Strip
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "${p.firstName}, ${p.age}",
            style = MaterialTheme.typography.displaySmall,
            fontSize = 29.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          p.verificationLabel?.let {
            VerificationBadge(
              label = if (p.idVerificationStatus.name == "VERIFIED") "Verified" else "Campus/Work",
              onDarkPhoto = true,
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.Work, contentDescription = null, tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(14.dp))
            Text(
              text = p.organizationName.ifBlank { p.occupationType.label },
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.90f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFFFF8F73), modifier = Modifier.size(14.dp))
            Text(
              text = "${p.preferredLocalities.firstOrNull() ?: p.city} · ₹${p.budgetMin}–₹${p.budgetMax}/mo",
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Crisp Single-Row 3-Pill Lifestyle Strip (zero messy wrapping)
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          listOf(
            p.lifestyle.foodPref.label,
            p.lifestyle.sleepSchedule.label,
            "Clean ${p.lifestyle.cleanlinessLevel}/5",
          ).forEach { tag ->
            Surface(
              color = Color.White.copy(alpha = 0.16f),
              contentColor = Color.White,
              shape = CircleShape,
              border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.22f)),
            ) {
              Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        // Crisp Non-Truncating Breakdown Insight Pill
        Surface(
          color = Color(0xCC064E3B),
          contentColor = Color(0xFFD1FAE5),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(0.75.dp, Color(0x5534D399)),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenBreakdown),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
              Text(
                text = item.compatibility.greatMatches.firstOrNull() ?: "See 5-pillar compatibility breakdown",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = "View breakdown", modifier = Modifier.size(18.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun DeckActionCircle(
  icon: ImageVector,
  contentDescription: String,
  containerColor: Color,
  contentColor: Color,
  borderColor: Color,
  sizeDp: Int,
  enabled: Boolean = true,
  dragBoostProvider: () -> Float = { 0f },
  onClick: () -> Unit,
) {
  Surface(
    color = if (enabled) containerColor else containerColor.copy(alpha = 0.45f),
    contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
    shape = CircleShape,
    border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
    shadowElevation = if (enabled) 6.dp else 0.dp,
    modifier = Modifier
      .size(sizeDp.dp)
      .graphicsLayer {
        val boost = dragBoostProvider()
        val s = 1f + (boost * 0.16f)
        scaleX = s
        scaleY = s
      }
      .clip(CircleShape)
      .roomieBouncyClick(enabled = enabled, pressedScale = 0.90f, role = Role.Button, onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        modifier = Modifier.size((sizeDp * 0.44f).dp),
      )
    }
  }
}

@Composable
private fun MatchCelebrationOverlay(
  currentUser: UserProfile,
  matchedUser: UserProfile,
  score: Int,
  onSendQuickReply: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val extended = RoomieTheme.extendedColors
  var quickReply by rememberSaveable(matchedUser.id) { mutableStateOf("") }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false,
    ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(Color(0xF212100E), Color(0xFA1B1310), Color(0xF50E1614)),
          ),
        )
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
        .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
      IconButton(
        onClick = onDismiss,
        modifier = Modifier.align(Alignment.TopEnd),
      ) {
        Icon(Icons.Rounded.Close, contentDescription = "Close match overlay", tint = Color.White)
      }

      Column(
        modifier = Modifier
          .align(Alignment.Center)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "MUTUAL FLATMATE MATCH",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF6EE7B7),
            letterSpacing = 1.6.sp,
          )
          Text(
            text = "It's a Match!",
            fontFamily = RoomieFonts.EditorialSerif,
            fontStyle = FontStyle.Italic,
            fontSize = 48.sp,
            color = Color.White,
          )
        }

        // Colliding tilted portrait cards + centered radial Compatibility Ring
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(3.dp, Color.White),
            shadowElevation = 12.dp,
            modifier = Modifier
              .size(width = 132.dp, height = 172.dp)
              .graphicsLayer {
                translationX = -56.dp.toPx()
                rotationZ = -8f
              },
          ) {
            RoomiePhoto(
              uri = currentUser.photoUrls.firstOrNull(),
              label = currentUser.fullName,
              modifier = Modifier.fillMaxSize(),
            )
          }

          Surface(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(3.dp, Color.White),
            shadowElevation = 12.dp,
            modifier = Modifier
              .size(width = 132.dp, height = 172.dp)
              .graphicsLayer {
                translationX = 56.dp.toPx()
                rotationZ = 8f
              },
          ) {
            RoomiePhoto(
              uri = matchedUser.photoUrls.firstOrNull(),
              label = matchedUser.fullName,
              modifier = Modifier.fillMaxSize(),
            )
          }

          CompatibilityRingGauge(
            score = score,
            size = 74.dp,
            strokeWidth = 5.5.dp,
            darkBackdrop = true,
            showMatchLabel = true,
          )
        }

        Text(
          text = "You and ${matchedUser.firstName} mutually clicked! Private chat is now unlocked with phone numbers hidden.",
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White.copy(alpha = 0.84f),
          textAlign = TextAlign.Center,
        )

        // Direct Inline Quick-Reply Composer
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = quickReply,
            onValueChange = { quickReply = it },
            placeholder = { Text("Say hi to ${matchedUser.firstName}...", color = Color.White.copy(alpha = 0.6f)) },
            singleLine = true,
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
              focusedTextColor = Color.White,
              unfocusedTextColor = Color.White,
              focusedBorderColor = extended.coralAccentBright,
              unfocusedBorderColor = Color.White.copy(alpha = 0.28f),
              focusedContainerColor = Color.White.copy(alpha = 0.10f),
              unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
            ),
            modifier = Modifier.weight(1f),
          )
          Surface(
            color = extended.coralAccent,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
              .size(54.dp)
              .clip(CircleShape)
              .roomieBouncyClick(role = Role.Button) {
                onSendQuickReply(quickReply)
              },
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Start chat", modifier = Modifier.size(22.dp))
            }
          }
        }

        TextButton(onClick = onDismiss) {
          Text("Keep Swiping", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun CandidateListCard(
  item: RankedCandidate,
  isSaved: Boolean,
  onClick: () -> Unit,
  onToggleSave: () -> Unit,
  onLike: () -> Unit,
  onPass: () -> Unit,
) {
  val p = item.profile
  val extended = RoomieTheme.extendedColors

  DoubleBezelCard(
    outerRadius = 24.dp,
    bezelPadding = 4.dp,
    innerPadding = PaddingValues(14.dp),
    onClick = onClick,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        RoomiePhoto(
          uri = p.photoUrls.firstOrNull(),
          label = p.fullName,
          cornerRadius = 16.dp,
          modifier = Modifier.size(width = 72.dp, height = 88.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = "${p.firstName}, ${p.age}",
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${p.organizationName} · ${p.preferredLocalities.firstOrNull() ?: p.city}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "₹${p.budgetMin}–₹${p.budgetMax}/mo · ${p.intent.label}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LifestyleTagChip(p.lifestyle.foodPref.label)
            LifestyleTagChip(p.lifestyle.sleepSchedule.label)
          }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CompatibilityRingGauge(score = item.compatibility.score, size = 48.dp, strokeWidth = 4.dp)
          IconButton(onClick = onToggleSave, modifier = Modifier.size(32.dp)) {
            Icon(
              imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = if (isSaved) "Remove saved" else "Save profile",
              tint = if (isSaved) extended.coralAccent else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = onPass,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(46.dp),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Skip")
        }
        RoomiePrimaryButton(
          text = "Interested",
          leadingIcon = Icons.Rounded.Favorite,
          onClick = onLike,
          modifier = Modifier.weight(1.1f).height(46.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CandidateDetailSheetContent(
  item: RankedCandidate,
  isSaved: Boolean,
  onToggleSave: () -> Unit,
  onLike: () -> Unit,
  onPass: () -> Unit,
  onReport: () -> Unit,
  onBlock: () -> Unit,
) {
  val p = item.profile
  val storyPhotos = remember(p.id, p.photoUrls) { RoomiePhotoCatalog.storyPhotosForProfile(p) }
  val pagerState = rememberPagerState(pageCount = { storyPhotos.size })

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Swipeable Hero Photo Carousel
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(250.dp)
        .clip(RoundedCornerShape(24.dp)),
    ) {
      HorizontalPager(
        state = pagerState,
        key = { storyPhotos[it] },
        modifier = Modifier.fillMaxSize(),
      ) { page ->
        RoomiePhoto(
          uri = storyPhotos[page],
          label = p.fullName,
          isRoom = page > 0,
          modifier = Modifier.fillMaxSize(),
        )
      }
      Row(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(12.dp)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.45f))
          .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        repeat(storyPhotos.size) { idx ->
          Box(
            modifier = Modifier
              .size(width = if (pagerState.currentPage == idx) 18.dp else 6.dp, height = 6.dp)
              .clip(CircleShape)
              .background(if (pagerState.currentPage == idx) Color.White else Color.White.copy(alpha = 0.45f)),
          )
        }
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("${p.fullName}, ${p.age}", style = MaterialTheme.typography.headlineSmall)
        Text("${p.organizationName} · ${p.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("₹${p.budgetMin}–₹${p.budgetMax}/mo · ${p.moveInTimeline}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
      }
      RoomieCircleIconButton(
        icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
        contentDescription = "Save profile",
        active = isSaved,
        onClick = onToggleSave,
      )
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      LifestyleTagChip(p.intent.label, emphasized = true)
      p.verificationLabel?.let { VerificationBadge(it) }
    }

    // Upgraded 5-Pillar Compatibility Breakdown Card!
    CompatibilityBreakdownCard(result = item.compatibility)

    if (p.bio.isNotBlank()) {
      DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("About ${p.firstName}", style = MaterialTheme.typography.titleSmall)
          Text(p.bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }

    p.lifestyle.prompts.filter { it.answer.isNotBlank() }.forEach { prompt ->
      DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = prompt.question,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "\"${prompt.answer}\"",
            fontFamily = RoomieFonts.EditorialSerif,
            fontStyle = FontStyle.Italic,
            fontSize = 21.sp,
            lineHeight = 26.sp,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    if (p.lifestyle.interests.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Interests & Hobbies", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          p.lifestyle.interests.forEach { LifestyleTagChip(it) }
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      OutlinedButton(onClick = onPass, shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f).height(52.dp)) {
        Text("Skip")
      }
      RoomiePrimaryButton(
        text = "Like ${p.firstName}",
        leadingIcon = Icons.Rounded.Favorite,
        onClick = onLike,
        modifier = Modifier.weight(1.2f),
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      TextButton(onClick = onReport) {
        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Report Profile")
      }
      TextButton(onClick = onBlock) {
        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.width(6.dp))
        Text("Block User", color = MaterialTheme.colorScheme.error)
      }
    }

    Spacer(modifier = Modifier.height(12.dp))
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiscoverFilterSheetContent(
  current: DiscoverFilters,
  onApply: (DiscoverFilters) -> Unit,
  onReset: () -> Unit,
) {
  var draft by remember(current) { mutableStateOf(current) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text("Filter Flatmates", style = MaterialTheme.typography.headlineSmall)
      TextButton(onClick = onReset) { Text("Reset") }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Renter Intent", style = MaterialTheme.typography.titleSmall)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = draft.intent == null, onClick = { draft = draft.copy(intent = null) }, label = { Text("Smart Default") })
        RenterIntent.entries.forEach { intent ->
          FilterChip(selected = draft.intent == intent, onClick = { draft = draft.copy(intent = intent) }, label = { Text(intent.label) })
        }
      }
    }

    Column {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Max Monthly Budget", style = MaterialTheme.typography.titleSmall)
        Text("Up to ₹${draft.maxBudget}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
      }
      Slider(
        value = draft.maxBudget.toFloat(),
        onValueChange = { draft = draft.copy(maxBudget = (it / 1000f).roundToInt() * 1000) },
        valueRange = 6000f..35000f,
      )
    }

    Column {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Minimum Compatibility Score", style = MaterialTheme.typography.titleSmall)
        Text("${draft.minCompatibility}%+", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
      }
      Slider(
        value = draft.minCompatibility.toFloat(),
        onValueChange = { draft = draft.copy(minCompatibility = (it / 5f).roundToInt() * 5) },
        valueRange = 0f..90f,
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Food Preference", style = MaterialTheme.typography.titleSmall)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = draft.foodPref == null, onClick = { draft = draft.copy(foodPref = null) }, label = { Text("Any") })
        FoodPreference.entries.forEach { food ->
          FilterChip(selected = draft.foodPref == food, onClick = { draft = draft.copy(foodPref = food) }, label = { Text(food.label) })
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text("Smoking", style = MaterialTheme.typography.titleSmall)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = draft.smoking == null, onClick = { draft = draft.copy(smoking = null) }, label = { Text("Any") })
        SmokingHabit.entries.forEach { s ->
          FilterChip(selected = draft.smoking == s, onClick = { draft = draft.copy(smoking = s) }, label = { Text(s.label) })
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
      Column {
        Text("Verified Profiles Only", style = MaterialTheme.typography.titleSmall)
        Text("Campus/Work email or ID verified", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Switch(checked = draft.verifiedOnly, onCheckedChange = { draft = draft.copy(verifiedOnly = it) })
    }

    RoomiePrimaryButton(
      text = "Apply Filters",
      onClick = { onApply(draft) },
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
  }
}
