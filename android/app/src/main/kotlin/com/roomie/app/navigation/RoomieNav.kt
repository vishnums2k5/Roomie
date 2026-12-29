package com.roomie.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roomie.app.core.components.RoomieEmptyState
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.feature.auth.AuthWelcomeScreen
import com.roomie.app.feature.auth.OnboardingWizardScreen
import com.roomie.app.feature.discover.DiscoverScreen
import com.roomie.app.feature.matches.ChatDetailScreen
import com.roomie.app.feature.matches.MatchesInboxScreen
import com.roomie.app.feature.profile.ProfileScreen
import com.roomie.app.feature.rooms.ExploreFlatsScreen
import com.roomie.app.feature.wishlist.WishlistScreen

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

  var selectedTab by rememberSaveable { mutableStateOf(RoomieTab.DISCOVER) }
  var isEditingProfile by rememberSaveable { mutableStateOf(false) }
  var showWishlist by rememberSaveable { mutableStateOf(false) }
  var activeChatMatchId by rememberSaveable { mutableStateOf<String?>(null) }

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
        onReportTarget = { _, _, _ -> },
      )
    }
    showWishlist -> {
      WishlistScreen(
        appState = appState,
        onBack = { showWishlist = false },
      )
    }
    else -> {
      Scaffold(
        topBar = {
          TopAppBar(
            title = {
              Text(
                text = if (selectedTab == RoomieTab.DISCOVER) "Roomie" else selectedTab.label,
                style = MaterialTheme.typography.headlineSmall,
              )
            },
            actions = {
              if (selectedTab == RoomieTab.DISCOVER || selectedTab == RoomieTab.FLATS) {
                IconButton(onClick = { showWishlist = true }) {
                  Icon(Icons.Outlined.BookmarkBorder, contentDescription = "Open Saved Wishlist")
                }
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
            ),
          )
        },
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
          ) {
            RoomieTab.entries.forEach { tab ->
              val selected = tab == selectedTab
              NavigationBarItem(
                selected = selected,
                onClick = { selectedTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = {
                  Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                  )
                },
              )
            }
          }
        },
      ) { innerPadding ->
        when (selectedTab) {
          RoomieTab.DISCOVER -> {
            DiscoverScreen(
              appState = appState,
              contentPadding = innerPadding,
              onOpenMatchChat = { matchId ->
                selectedTab = RoomieTab.MATCHES
                activeChatMatchId = matchId
              },
              onReportTarget = { _, _, _ -> },
            )
          }
          RoomieTab.FLATS -> {
            ExploreFlatsScreen(
              appState = appState,
              contentPadding = innerPadding,
              onOpenMatchChat = { matchId ->
                selectedTab = RoomieTab.MATCHES
                activeChatMatchId = matchId
              },
              onReportTarget = { _, _, _ -> },
            )
          }
          RoomieTab.MATCHES -> {
            MatchesInboxScreen(
              appState = appState,
              contentPadding = innerPadding,
              onOpenChat = { matchId -> activeChatMatchId = matchId },
            )
          }
          RoomieTab.PROFILE -> {
            ProfileScreen(
              appState = appState,
              contentPadding = innerPadding,
              onEditProfile = { isEditingProfile = true },
              onOpenWishlist = { showWishlist = true },
              onOpenSafetyCenter = {},
            )
          }
          else -> {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
              contentAlignment = Alignment.Center,
            ) {
              RoomieEmptyState(
                icon = selectedTab.selectedIcon,
                title = selectedTab.label,
                subtitle = "${selectedTab.subtitle}\n\nSigned in as ${currentUser.fullName} (${currentUser.city}).",
              )
            }
          }
        }
      }
    }
  }
}
