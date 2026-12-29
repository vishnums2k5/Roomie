package com.roomie.app.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roomie.app.core.components.FloatingNavItem
import com.roomie.app.core.components.RoomieCircleIconButton
import com.roomie.app.core.components.RoomieEditorialHeader
import com.roomie.app.core.components.RoomieFloatingNavBar
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.feature.auth.AuthWelcomeScreen
import com.roomie.app.feature.auth.OnboardingWizardScreen
import com.roomie.app.feature.dashboard.FlatDashboardScreen
import com.roomie.app.feature.discover.DiscoverScreen
import com.roomie.app.feature.matches.ChatDetailScreen
import com.roomie.app.feature.matches.MatchesInboxScreen
import com.roomie.app.feature.profile.ProfileScreen
import com.roomie.app.feature.rooms.ExploreFlatsScreen
import com.roomie.app.feature.safety.ReportTargetSheetContent
import com.roomie.app.feature.safety.SafetyCenterScreen
import com.roomie.app.feature.wishlist.WishlistScreen
import kotlinx.coroutines.launch

enum class RoomieTab(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val subtitle: String,
) {
  DISCOVER(
    label = "Discover",
    selectedIcon = Icons.Rounded.Explore,
    unselectedIcon = Icons.Outlined.Explore,
    subtitle = "Swipe compatibility-ranked flatmates in your city.",
  ),
  FLATS(
    label = "Flats",
    selectedIcon = Icons.Rounded.Apartment,
    unselectedIcon = Icons.Outlined.Apartment,
    subtitle = "Explore vacant rooms with live host compatibility scores.",
  ),
  MATCHES(
    label = "Matches",
    selectedIcon = Icons.Rounded.ChatBubble,
    unselectedIcon = Icons.Outlined.ChatBubbleOutline,
    subtitle = "Chat safely with mutual matches and schedule flat visits.",
  ),
  DASHBOARD(
    label = "Flat OS",
    selectedIcon = Icons.Rounded.Dashboard,
    unselectedIcon = Icons.Outlined.Dashboard,
    subtitle = "Split expenses via UPI, agree on house rules, track move-in.",
  ),
  PROFILE(
    label = "Profile",
    selectedIcon = Icons.Rounded.Person,
    unselectedIcon = Icons.Outlined.PersonOutline,
    subtitle = "Manage lifestyle preferences, verification, and safety settings.",
  ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomieRootShell() {
  val repository = LocalRoomieContainer.current.repository
  val appState by repository.state.collectAsStateWithLifecycle()
  val currentUser = appState.currentUser

  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val tabStateHolder = rememberSaveableStateHolder()
  var selectedTab by rememberSaveable { mutableStateOf(RoomieTab.DISCOVER) }
  var isEditingProfile by rememberSaveable { mutableStateOf(false) }
  var showWishlist by rememberSaveable { mutableStateOf(false) }
  var showSafetyCenter by rememberSaveable { mutableStateOf(false) }
  var activeChatMatchId by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingReport by remember { mutableStateOf<Triple<String, String, String>?>(null) }

  when {
    currentUser == null -> {
      AuthWelcomeScreen()
    }
    !currentUser.onboardingCompleted || isEditingProfile -> {
      OnboardingWizardScreen(
        initialProfile = currentUser,
        isEditingExisting = currentUser.onboardingCompleted,
        onFinished = { isEditingProfile = false },
      )
    }
    activeChatMatchId != null -> {
      ChatDetailScreen(
        matchId = activeChatMatchId!!,
        appState = appState,
        onBack = { activeChatMatchId = null },
        onReportTarget = { type, id, label -> pendingReport = Triple(type, id, label) },
      )
    }
    showSafetyCenter -> {
      SafetyCenterScreen(
        appState = appState,
        onBack = { showSafetyCenter = false },
      )
    }
    showWishlist -> {
      WishlistScreen(
        appState = appState,
        onBack = { showWishlist = false },
      )
    }
    else -> {
      val unreadMatchesCount = remember(appState.messages, appState.matches, currentUser.id) {
        val myMatchIds = appState.matches
          .filter { it.userAId == currentUser.id || it.userBId == currentUser.id }
          .map { it.id }
          .toSet()
        appState.messages.count { it.matchId in myMatchIds && it.senderId != currentUser.id && !it.isRead }
      }

      val navItems = remember(unreadMatchesCount) {
        RoomieTab.entries.map { tab ->
          FloatingNavItem(
            label = tab.label,
            selectedIcon = tab.selectedIcon,
            unselectedIcon = tab.unselectedIcon,
            badgeCount = if (tab == RoomieTab.MATCHES) unreadMatchesCount else 0,
          )
        }
      }

      val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
      val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
      // Reserve space for the floating dark island dock (~78dp + nav bar inset) so lists scroll cleanly past it
      val dockClearance = navBottom + 86.dp
      val headerPlusStatus = statusTop + 64.dp

      Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
          targetState = selectedTab,
          animationSpec = tween(durationMillis = 140),
          label = "tabCrossfade",
        ) { tab ->
          tabStateHolder.SaveableStateProvider(key = tab.name) {
            val standardPadding = PaddingValues(top = headerPlusStatus, bottom = dockClearance)
            when (tab) {
              RoomieTab.DISCOVER -> {
                Box(modifier = Modifier.fillMaxSize()) {
                  DiscoverScreen(
                    appState = appState,
                    contentPadding = standardPadding,
                    onOpenMatchChat = { matchId ->
                      selectedTab = RoomieTab.MATCHES
                      activeChatMatchId = matchId
                    },
                    onReportTarget = { type, id, label -> pendingReport = Triple(type, id, label) },
                  )
                  RoomieEditorialHeader(
                    title = "Roomie",
                    actions = {
                      RoomieCircleIconButton(
                        icon = Icons.Outlined.BookmarkBorder,
                        contentDescription = "Open Saved Wishlist",
                        onClick = { showWishlist = true },
                      )
                    },
                  )
                }
              }
              RoomieTab.FLATS -> {
                Box(modifier = Modifier.fillMaxSize()) {
                  ExploreFlatsScreen(
                    appState = appState,
                    contentPadding = standardPadding,
                    onOpenMatchChat = { matchId ->
                      selectedTab = RoomieTab.MATCHES
                      activeChatMatchId = matchId
                    },
                    onReportTarget = { type, id, label -> pendingReport = Triple(type, id, label) },
                  )
                  RoomieEditorialHeader(
                    title = "Flats",
                    actions = {
                      RoomieCircleIconButton(
                        icon = Icons.Outlined.BookmarkBorder,
                        contentDescription = "Open Saved Wishlist",
                        onClick = { showWishlist = true },
                      )
                    },
                  )
                }
              }
              RoomieTab.MATCHES -> {
                Box(modifier = Modifier.fillMaxSize()) {
                  MatchesInboxScreen(
                    appState = appState,
                    contentPadding = standardPadding,
                    onOpenChat = { matchId -> activeChatMatchId = matchId },
                  )
                  RoomieEditorialHeader(title = "Matches")
                }
              }
              RoomieTab.DASHBOARD -> {
                Box(modifier = Modifier.fillMaxSize()) {
                  FlatDashboardScreen(
                    appState = appState,
                    contentPadding = standardPadding,
                  )
                  RoomieEditorialHeader(title = "Flat OS")
                }
              }
              RoomieTab.PROFILE -> {
                Box(modifier = Modifier.fillMaxSize()) {
                  ProfileScreen(
                    appState = appState,
                    contentPadding = standardPadding,
                    onEditProfile = { isEditingProfile = true },
                    onOpenWishlist = { showWishlist = true },
                    onOpenSafetyCenter = { showSafetyCenter = true },
                  )
                  RoomieEditorialHeader(title = "Profile")
                }
              }
            }
          }
        }

        SnackbarHost(
          hostState = snackbarHostState,
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = dockClearance),
        )

        RoomieFloatingNavBar(
          items = navItems,
          selectedIndex = selectedTab.ordinal,
          onSelect = { idx -> selectedTab = RoomieTab.entries[idx] },
          modifier = Modifier.align(Alignment.BottomCenter),
        )
      }
    }
  }

  pendingReport?.let { (type, id, label) ->
    ModalBottomSheet(onDismissRequest = { pendingReport = null }) {
      ReportTargetSheetContent(
        targetLabel = label,
        onSubmit = { reason, details ->
          pendingReport = null
          scope.launch {
            repository.submitReport(type, id, reason, details)
            snackbarHostState.showSnackbar("Safety report submitted for review.")
          }
        },
      )
    }
  }
}
