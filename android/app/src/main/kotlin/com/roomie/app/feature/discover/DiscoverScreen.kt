package com.roomie.app.feature.discover

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityBreakdownCard
import com.roomie.app.core.components.CompatibilityPill
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomieEmptyState
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.components.VerificationBadge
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

@Immutable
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
  onOpenMatchChat: (String) -> Unit,
  onReportTarget: (targetType: String, targetId: String, targetLabel: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentUser = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()

  var isListView by rememberSaveable { mutableStateOf(false) }
  var showFilterSheet by remember { mutableStateOf(false) }
  var filters by remember(currentUser.id) { mutableStateOf(DiscoverFilters(city = currentUser.city)) }
  var sortMode by rememberSaveable { mutableStateOf(ListSortMode.BEST_MATCH) }
  var selectedCandidate by remember { mutableStateOf<RankedCandidate?>(null) }
  var celebratedMatch by remember { mutableStateOf<Pair<MatchRecord, UserProfile>?>(null) }
  val passedStack = remember(currentUser.id) { mutableStateListOf<String>() }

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
          // Intent-aware complementary matching by default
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
      .padding(
        top = contentPadding.calculateTopPadding(),
        bottom = contentPadding.calculateBottomPadding(),
      ),
  ) {
    // Quick Controls Bar: City chips + Swipe/List switcher + Filters
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      LazyRow(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        item {
          FilterChip(
            selected = filters.city == null,
            onClick = { filters = filters.copy(city = null) },
            label = { Text("All Cities") },
          )
        }
        items(RoomieCatalog.cities, key = { it }) { city ->
          FilterChip(
            selected = filters.city == city,
            onClick = { filters = filters.copy(city = city) },
            label = { Text(city) },
          )
        }
      }

      IconButton(onClick = { isListView = !isListView }) {
        Icon(
          imageVector = if (isListView) Icons.Rounded.Style else Icons.AutoMirrored.Rounded.ViewList,
          contentDescription = if (isListView) "Switch to Swipe Deck" else "Switch to List View",
        )
      }
      IconButton(onClick = { showFilterSheet = true }) {
        Icon(
          imageVector = Icons.Rounded.FilterList,
          contentDescription = "Open Discovery Filters",
        )
      }
    }

    if (candidates.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        RoomieEmptyState(
          icon = Icons.Rounded.Explore,
          title = "No more flatmates right here",
          subtitle = "Broaden your city or budget filters, or undo your last skip to keep exploring.",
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
                text = "Show All Cities",
                onClick = { filters = DiscoverFilters(city = null) },
              )
            }
          },
        )
      }
    } else if (isListView) {
      Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(ListSortMode.entries, key = { it.name }) { mode ->
            FilterChip(
              selected = sortMode == mode,
              onClick = { sortMode = mode },
              label = { Text(mode.label) },
            )
          }
        }
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(candidates, key = { it.profile.id }) { item ->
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
      // Swipe Deck View
      val topCandidate = candidates.first()
      val nextCandidate = candidates.getOrNull(1)

      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          contentAlignment = Alignment.Center,
        ) {
          // Next card preview underneath
          if (nextCandidate != null) {
            SwipeCardVisual(
              item = nextCandidate,
              modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                  scaleX = 0.95f
                  scaleY = 0.95f
                  translationY = 18f
                  alpha = 0.72f
                },
            )
          }

          key(topCandidate.profile.id) {
            SwipeableProfileCard(
              item = topCandidate,
              onSwiped = { dir -> performSwipe(topCandidate, dir) },
              onTapCard = { selectedCandidate = topCandidate },
              modifier = Modifier.fillMaxSize(),
            )
          }
        }

        // Accessible Action Buttons Row (48dp+ touch targets)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DeckCircleButton(
            icon = Icons.Rounded.Replay,
            contentDescription = "Undo last skip",
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            enabled = passedStack.isNotEmpty(),
            sizeDp = 50,
            onClick = {
              if (passedStack.isNotEmpty()) {
                val lastId = passedStack.removeAt(passedStack.lastIndex)
                scope.launch { repository.undoLastPass(lastId) }
              }
            },
          )
          DeckCircleButton(
            icon = Icons.Rounded.Close,
            contentDescription = "Skip ${topCandidate.profile.firstName}",
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.error,
            sizeDp = 62,
            onClick = { performSwipe(topCandidate, SwipeDirection.PASS) },
          )
          val topSaved = topCandidate.profile.id in savedProfileIds
          DeckCircleButton(
            icon = if (topSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (topSaved) "Remove from Wishlist" else "Save to Wishlist",
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            sizeDp = 50,
            onClick = {
              scope.launch { repository.toggleWishlist(WishlistTargetType.PROFILE, topCandidate.profile.id) }
            },
          )
          DeckCircleButton(
            icon = Icons.Rounded.Favorite,
            contentDescription = "Like ${topCandidate.profile.firstName}",
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            sizeDp = 62,
            onClick = { performSwipe(topCandidate, SwipeDirection.LIKE) },
          )
        }
      }
    }
  }

  // Full Profile + Transparent Compatibility Breakdown Sheet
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

  // Celebratory Reciprocal Match Dialog
  celebratedMatch?.let { (match, matchedUser) ->
    AlertDialog(
      onDismissRequest = { celebratedMatch = null },
      icon = {
        Icon(
          Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(32.dp),
        )
      },
      title = { Text("It's a Roomie Match!") },
      text = {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            RoomiePhoto(
              uri = currentUser.photoUrls.firstOrNull(),
              label = currentUser.fullName,
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape),
            )
            RoomiePhoto(
              uri = matchedUser.photoUrls.firstOrNull(),
              label = matchedUser.fullName,
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape),
            )
          }
          CompatibilityPill(score = match.compatibilityScore)
          Text(
            text = "You and ${matchedUser.firstName} mutually liked each other! Chat is now unlocked with zero brokerage & hidden phone numbers.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        RoomiePrimaryButton(
          text = "Start Chatting",
          onClick = {
            celebratedMatch = null
            onOpenMatchChat(match.id)
          },
        )
      },
      dismissButton = {
        TextButton(onClick = { celebratedMatch = null }) { Text("Keep Swiping") }
      },
    )
  }
}

@Composable
private fun SwipeableProfileCard(
  item: RankedCandidate,
  onSwiped: (SwipeDirection) -> Unit,
  onTapCard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val offsetX = remember { Animatable(0f) }
  val scope = rememberCoroutineScope()
  val swipeThresholdPx = with(LocalDensity.current) { 120.dp.toPx() }
  val exitDistancePx = with(LocalDensity.current) { 460.dp.toPx() }
  val extended = RoomieTheme.extendedColors

  Box(
    modifier = modifier
      .graphicsLayer {
        translationX = offsetX.value
        rotationZ = (offsetX.value / 32f).coerceIn(-12f, 12f)
      }
      .pointerInput(item.profile.id) {
        detectHorizontalDragGestures(
          onDragEnd = {
            val current = offsetX.value
            scope.launch {
              when {
                current > swipeThresholdPx -> {
                  offsetX.animateTo(exitDistancePx, tween(220))
                  onSwiped(SwipeDirection.LIKE)
                }
                current < -swipeThresholdPx -> {
                  offsetX.animateTo(-exitDistancePx, tween(220))
                  onSwiped(SwipeDirection.PASS)
                }
                else -> {
                  offsetX.animateTo(0f, spring(dampingRatio = 0.65f))
                }
              }
            }
          },
          onDragCancel = {
            scope.launch { offsetX.animateTo(0f, spring(dampingRatio = 0.7f)) }
          },
          onHorizontalDrag = { _, dragAmount ->
            scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
          },
        )
      }
      .clickable(onClick = onTapCard),
  ) {
    SwipeCardVisual(item = item, modifier = Modifier.fillMaxSize())

    // Dynamic LIKE / SKIP feedback stamps
    val progress = (abs(offsetX.value) / swipeThresholdPx).coerceIn(0f, 1f)
    if (offsetX.value > 24f) {
      Surface(
        color = extended.matchHighContainer.copy(alpha = 0.92f),
        contentColor = extended.onMatchHighContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, extended.onMatchHighContainer),
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(20.dp)
          .graphicsLayer { alpha = progress },
      ) {
        Text(
          text = "INTERESTED",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
      }
    } else if (offsetX.value < -24f) {
      Surface(
        color = extended.matchLowContainer.copy(alpha = 0.92f),
        contentColor = extended.onMatchLowContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, extended.onMatchLowContainer),
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(20.dp)
          .graphicsLayer { alpha = progress },
      ) {
        Text(
          text = "SKIP",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SwipeCardVisual(
  item: RankedCandidate,
  modifier: Modifier = Modifier,
) {
  val p = item.profile
  Card(
    modifier = modifier,
    shape = RoundedCornerShape(28.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      RoomiePhoto(
        uri = p.photoUrls.firstOrNull(),
        label = p.fullName,
        modifier = Modifier.fillMaxSize(),
      )

      // High-contrast dark readability gradient scrim
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to Color.Black.copy(alpha = 0.25f),
              0.42f to Color.Transparent,
              0.62f to Color.Black.copy(alpha = 0.65f),
              1.0f to Color.Black.copy(alpha = 0.92f),
            ),
          ),
      )

      // Top overlay: Intent + Compatibility Pill
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = Color.Black.copy(alpha = 0.48f),
          contentColor = Color.White,
          shape = CircleShape,
        ) {
          Text(
            text = p.intent.label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
        CompatibilityPill(score = item.compatibility.score)
      }

      // Bottom Identity & Compatibility Highlights
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "${p.firstName}, ${p.age}",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
          )
          p.verificationLabel?.let { VerificationBadge(label = if (p.idVerificationStatus.name == "VERIFIED") "Verified" else "Campus/Work") }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Rounded.Work, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
          Text(
            text = p.organizationName.ifBlank { p.occupationType.label },
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.92f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFFFFB4A4), modifier = Modifier.size(15.dp))
          Text(
            text = "${p.preferredLocalities.firstOrNull() ?: p.city}, ${p.city} · ₹${p.budgetMin}–₹${p.budgetMax}",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(
            p.lifestyle.foodPref.label,
            p.lifestyle.sleepSchedule.label,
            p.lifestyle.smoking.label,
            "Cleanliness ${p.lifestyle.cleanlinessLevel}/5",
          ).forEach { tag ->
            Surface(
              color = Color.White.copy(alpha = 0.18f),
              contentColor = Color.White,
              shape = CircleShape,
            ) {
              Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        item.compatibility.greatMatches.firstOrNull()?.let { highlight ->
          Text(
            text = "Top Match: $highlight · Tap card for full breakdown",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFA7F3D0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun DeckCircleButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  containerColor: Color,
  contentColor: Color,
  sizeDp: Int,
  enabled: Boolean = true,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    enabled = enabled,
    color = if (enabled) containerColor else containerColor.copy(alpha = 0.45f),
    contentColor = if (enabled) contentColor else contentColor.copy(alpha = 0.45f),
    shape = CircleShape,
    shadowElevation = if (enabled) 3.dp else 0.dp,
    modifier = Modifier.size(sizeDp.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        modifier = Modifier.size((sizeDp * 0.46f).dp),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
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
  Card(
    onClick = onClick,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        RoomiePhoto(
          uri = p.photoUrls.firstOrNull(),
          label = p.fullName,
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${p.firstName}, ${p.age}", style = MaterialTheme.typography.titleMedium)
            CompatibilityPill(score = item.compatibility.score, compact = true)
          }
          Text(
            text = "${p.organizationName} · ${p.preferredLocalities.firstOrNull() ?: p.city}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${p.intent.label} · ₹${p.budgetMin}–₹${p.budgetMax}/mo",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(onClick = onToggleSave) {
          Icon(
            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (isSaved) "Remove saved" else "Save profile",
            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LifestyleTagChip(p.lifestyle.foodPref.label)
        LifestyleTagChip(p.lifestyle.sleepSchedule.label)
        LifestyleTagChip("Clean ${p.lifestyle.cleanlinessLevel}/5")
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
          onClick = onPass,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Skip")
        }
        RoomiePrimaryButton(
          text = "Interested",
          leadingIcon = Icons.Rounded.Favorite,
          onClick = onLike,
          modifier = Modifier.weight(1f),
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
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      RoomiePhoto(
        uri = p.photoUrls.firstOrNull(),
        label = p.fullName,
        modifier = Modifier
          .size(68.dp)
          .clip(CircleShape),
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("${p.fullName}, ${p.age}", style = MaterialTheme.typography.titleLarge)
        Text("${p.organizationName} · ${p.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("₹${p.budgetMin}–₹${p.budgetMax}/mo · ${p.moveInTimeline}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
      }
      IconButton(onClick = onToggleSave) {
        Icon(
          imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
          contentDescription = "Save profile",
        )
      }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      LifestyleTagChip(p.intent.label, emphasized = true)
      p.verificationLabel?.let { VerificationBadge(it) }
    }

    CompatibilityBreakdownCard(result = item.compatibility)

    if (p.bio.isNotBlank()) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("About ${p.firstName}", style = MaterialTheme.typography.titleSmall)
        Text(p.bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }

    p.lifestyle.prompts.filter { it.answer.isNotBlank() }.forEach { prompt ->
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(prompt.question, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
          Text(prompt.answer, style = MaterialTheme.typography.bodyMedium)
        }
      }
    }

    if (p.lifestyle.interests.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Interests & Hobbies", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          p.lifestyle.interests.forEach { LifestyleTagChip(it) }
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
      OutlinedButton(onClick = onPass, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f).height(50.dp)) {
        Text("Skip")
      }
      RoomiePrimaryButton(
        text = "Like ${p.firstName}",
        leadingIcon = Icons.Rounded.Favorite,
        onClick = onLike,
        modifier = Modifier.weight(1f),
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
      Text("Filter Flatmates", style = MaterialTheme.typography.titleLarge)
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
