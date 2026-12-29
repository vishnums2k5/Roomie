package com.roomie.app.feature.wishlist

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityPill
import com.roomie.app.core.components.DoubleBezelCard
import com.roomie.app.core.components.RoomieCircleIconButton
import com.roomie.app.core.components.RoomieEditorialHeader
import com.roomie.app.core.components.RoomieEmptyState
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.motion.RoomieMotion
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.engine.CompatibilityCalculator
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.WishlistTargetType
import kotlinx.coroutines.launch

@Composable
fun WishlistScreen(
  appState: RoomieAppState,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val me = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val extended = RoomieTheme.extendedColors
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

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .navigationBarsPadding(),
  ) {
    RoomieEditorialHeader(
      title = "Saved Wishlist",
      subtitle = "Shortlisted flatmates & rooms",
      leading = {
        RoomieCircleIconButton(
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          onClick = onBack,
        )
      },
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 6.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(extended.bezelOuter)
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      listOf("Profiles (${savedProfiles.size})", "Rooms (${savedRooms.size})").forEachIndexed { idx, label ->
        val selected = tabIndex == idx
        val bg by animateColorAsState(
          targetValue = if (selected) extended.cardCore else Color.Transparent,
          animationSpec = RoomieMotion.spatialFastSpec(),
          label = "wishTabBg",
        )
        val fg by animateColorAsState(
          targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
          animationSpec = RoomieMotion.spatialFastSpec(),
          label = "wishTabFg",
        )
        Surface(
          color = bg,
          contentColor = fg,
          shape = RoundedCornerShape(14.dp),
          shadowElevation = if (selected) 2.dp else 0.dp,
          modifier = Modifier
            .weight(1f)
            .height(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .roomieBouncyClick(role = Role.Tab) { tabIndex = idx },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
          }
        }
      }
    }

    if (tabIndex == 0) {
      if (savedProfiles.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          RoomieEmptyState(
            icon = Icons.Rounded.Bookmark,
            title = "No saved profiles yet",
            subtitle = "Tap the bookmark icon on any Discover card to shortlist flatmates.",
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(
            items = savedProfiles,
            key = { it.id },
            contentType = { "saved_profile" },
          ) { profile ->
            val score = remember(me, profile) { CompatibilityCalculator.evaluate(me, profile).score }
            DoubleBezelCard(innerPadding = PaddingValues(14.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                RoomiePhoto(
                  uri = profile.photoUrls.firstOrNull(),
                  label = profile.fullName,
                  modifier = Modifier.size(54.dp).clip(CircleShape),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${profile.firstName}, ${profile.age}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    CompatibilityPill(score = score, compact = true)
                  }
                  Text(
                    text = "${profile.city} · ₹${profile.budgetMin}–₹${profile.budgetMax}/mo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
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
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          RoomieEmptyState(
            icon = Icons.Rounded.Bookmark,
            title = "No saved rooms yet",
            subtitle = "Bookmark vacant flats in Flats to compare rent & compatibility.",
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(
            items = savedRooms,
            key = { it.id },
            contentType = { "saved_room" },
          ) { room ->
            DoubleBezelCard(innerPadding = PaddingValues(14.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                RoomiePhoto(
                  uri = room.photoUrls.firstOrNull(),
                  label = room.title,
                  isRoom = true,
                  cornerRadius = 14.dp,
                  modifier = Modifier.size(58.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(room.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(
                    text = "${room.locality}, ${room.city} · ₹${room.monthlyRent}/mo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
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
