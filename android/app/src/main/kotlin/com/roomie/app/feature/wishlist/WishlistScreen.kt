package com.roomie.app.feature.wishlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityPill
import com.roomie.app.core.components.RoomieEmptyState
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.engine.CompatibilityCalculator
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.WishlistTargetType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
  appState: RoomieAppState,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val me = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  var tabIndex by rememberSaveable { mutableIntStateOf(0) }

  val savedProfiles = remember(appState.wishlists, appState.users, me.id) {
    val ids = appState.wishlists
      .filter { it.userId == me.id && it.targetType == WishlistTargetType.PROFILE }
      .map { it.targetId }
      .toSet()
    appState.users.filter { it.id in ids }
  }
  val savedRooms = remember(appState.wishlists, appState.rooms, me.id) {
    val ids = appState.wishlists
      .filter { it.userId == me.id && it.targetType == WishlistTargetType.ROOM }
      .map { it.targetId }
      .toSet()
    appState.rooms.filter { it.id in ids }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("Saved Wishlist") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .consumeWindowInsets(innerPadding),
    ) {
      SingleChoiceSegmentedButtonRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
      ) {
        SegmentedButton(
          selected = tabIndex == 0,
          onClick = { tabIndex = 0 },
          shape = SegmentedButtonDefaults.itemShape(0, 2),
        ) {
          Text("Profiles (${savedProfiles.size})")
        }
        SegmentedButton(
          selected = tabIndex == 1,
          onClick = { tabIndex = 1 },
          shape = SegmentedButtonDefaults.itemShape(1, 2),
        ) {
          Text("Rooms (${savedRooms.size})")
        }
      }

      if (tabIndex == 0) {
        if (savedProfiles.isEmpty()) {
          RoomieEmptyState(
            icon = Icons.Rounded.Bookmark,
            title = "No saved profiles yet",
            subtitle = "Tap the bookmark icon on any Discover card to shortlist flatmates.",
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(savedProfiles, key = { it.id }) { profile ->
              val score = CompatibilityCalculator.evaluate(me, profile).score
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                  RoomiePhoto(
                    uri = profile.photoUrls.firstOrNull(),
                    label = profile.fullName,
                    modifier = Modifier.size(52.dp).clip(CircleShape),
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                      Text("${profile.firstName}, ${profile.age}", style = MaterialTheme.typography.titleMedium)
                      CompatibilityPill(score = score, compact = true)
                    }
                    Text("${profile.city} · ₹${profile.budgetMin}–₹${profile.budgetMax}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  IconButton(onClick = {
                    scope.launch { repository.toggleWishlist(WishlistTargetType.PROFILE, profile.id) }
                  }) {
                    Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove from saved")
                  }
                }
              }
            }
          }
        }
      } else {
        if (savedRooms.isEmpty()) {
          RoomieEmptyState(
            icon = Icons.Rounded.Bookmark,
            title = "No saved rooms yet",
            subtitle = "Bookmark vacant flats in Explore Flats to compare rent & compatibility.",
          )
        } else {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(savedRooms, key = { it.id }) { room ->
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                  RoomiePhoto(
                    uri = room.photoUrls.firstOrNull(),
                    label = room.title,
                    isRoom = true,
                    cornerRadius = 12.dp,
                    modifier = Modifier.size(56.dp),
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(room.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                    Text("${room.locality}, ${room.city} · ₹${room.monthlyRent}/mo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                  }
                  IconButton(onClick = {
                    scope.launch { repository.toggleWishlist(WishlistTargetType.ROOM, room.id) }
                  }) {
                    Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove room")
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
