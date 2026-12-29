package com.roomie.app.feature.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomieSectionHeader
import com.roomie.app.core.components.VerificationBadge
import com.roomie.app.data.seed.RoomieSeedData
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.UserProfile
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  appState: RoomieAppState,
  contentPadding: PaddingValues,
  onEditProfile: () -> Unit,
  onOpenWishlist: () -> Unit,
  onOpenSafetyCenter: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val user = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  var showSwitchAccountDialog by remember { mutableStateOf(false) }

  val completeness = computeCompleteness(user)
  val savedCount = appState.wishlists.count { it.userId == user.id }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(
      start = 16.dp,
      end = 16.dp,
      top = contentPadding.calculateTopPadding() + 8.dp,
      bottom = contentPadding.calculateBottomPadding() + 24.dp,
    ),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Hero Profile Header Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            RoomiePhoto(
              uri = user.photoUrls.firstOrNull(),
              label = user.fullName,
              modifier = Modifier
                .size(72.dp)
                .clip(CircleShape),
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = "${user.fullName}, ${user.age}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                  Icons.Rounded.Work,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = user.organizationName.ifBlank { user.occupationType.label },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                  Icons.Rounded.LocationOn,
                  contentDescription = null,
                  modifier = Modifier.size(14.dp),
                  tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = "${user.city} · ₹${user.budgetMin}–₹${user.budgetMax}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LifestyleTagChip(label = user.intent.label, emphasized = true)
            user.verificationLabel?.let { VerificationBadge(label = it) }
            if (user.womenOnlyMode) {
              LifestyleTagChip(label = "Women-Only Active", icon = Icons.Rounded.Shield, emphasized = true)
            }
          }

          // Profile completeness bar
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Profile Completeness", style = MaterialTheme.typography.labelMedium)
              Text("$completeness%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            }
            LinearProgressIndicator(
              progress = { completeness / 100f },
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
              color = MaterialTheme.colorScheme.secondary,
            )
          }

          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
              onClick = onEditProfile,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Edit Profile")
            }
            OutlinedButton(
              onClick = onOpenWishlist,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Saved ($savedCount)")
            }
          }
        }
      }
    }

    // Lifestyle Snapshot
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          RoomieSectionHeader(title = "Lifestyle & Habits", subtitle = "Powers your transparent compatibility score")
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LifestyleTagChip(user.lifestyle.foodPref.label)
            LifestyleTagChip(user.lifestyle.smoking.label)
            LifestyleTagChip(user.lifestyle.sleepSchedule.label)
            LifestyleTagChip("Cleanliness ${user.lifestyle.cleanlinessLevel}/5")
            LifestyleTagChip(user.lifestyle.workRoutine.label)
            LifestyleTagChip(user.lifestyle.socialEnergy.label)
            LifestyleTagChip("Guests: ${user.lifestyle.guestPolicy.label}")
          }
          if (user.bio.isNotBlank()) {
            Text(
              text = user.bio,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Controls & Visibility
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          RoomieSectionHeader(title = "Visibility, Safety & Preferences")

          ProfileActionRow(
            icon = Icons.Rounded.Shield,
            title = "Trust, Verification & Safety Center",
            subtitle = "Campus email, ID badge, Emergency Contact, Helplines",
            onClick = onOpenSafetyCenter,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Rounded.PauseCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text("Pause Profile (Found a Flatmate)", style = MaterialTheme.typography.titleSmall)
                Text(
                  "Hide from Discover while keeping chats & Flat OS",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Switch(
              checked = user.isPaused,
              onCheckedChange = { paused -> scope.launch { repository.togglePaused(paused) } },
            )
          }

          if (user.gender == Gender.FEMALE) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text("Women-Only Safety Mode", style = MaterialTheme.typography.titleSmall)
                  Text(
                    "Show & be visible strictly to female flatmates",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = user.womenOnlyMode,
                onCheckedChange = { enabled -> scope.launch { repository.toggleWomenOnlyMode(enabled) } },
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text("Dark Theme", style = MaterialTheme.typography.titleSmall)
                Text(
                  "Toggle Material 3 dark charcoal palette",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Switch(
              checked = appState.darkModeOverride == true,
              onCheckedChange = { dark -> scope.launch { repository.setDarkModeOverride(dark) } },
            )
          }

          ProfileActionRow(
            icon = Icons.Rounded.SwapHoriz,
            title = "Switch Demo Account (OJT Tester)",
            subtitle = "Test Seeker vs Host flows live in seconds",
            onClick = { showSwitchAccountDialog = true },
          )

          ProfileActionRow(
            icon = Icons.Rounded.RestartAlt,
            title = "Reset Demo Seed Data",
            subtitle = "Restore all 25 seeded profiles & 12 rooms",
            onClick = { scope.launch { repository.resetDemoData() } },
          )

          ProfileActionRow(
            icon = Icons.AutoMirrored.Rounded.Logout,
            title = "Sign Out",
            subtitle = "Return to Welcome screen",
            onClick = { scope.launch { repository.signOut() } },
          )
        }
      }
    }
  }

  if (showSwitchAccountDialog) {
    AlertDialog(
      onDismissRequest = { showSwitchAccountDialog = false },
      title = { Text("Switch Demo Account") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Pick an account to test two-sided matching, room requests, chat, and Flat OS:")
          listOf(
            RoomieSeedData.DEMO_ANANYA_ID to "Ananya Nair (Looking for Room · Kochi)",
            RoomieSeedData.DEMO_ARJUN_ID to "Arjun Menon (Have a Room · Kakkanad)",
            RoomieSeedData.DEMO_MEERA_ID to "Meera Krishnan (Women-Only Host · Kochi)",
          ).forEach { (id, label) ->
            OutlinedButton(
              onClick = {
                showSwitchAccountDialog = false
                scope.launch { repository.signInDemoAccount(id) }
              },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
            ) {
              Text(label)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showSwitchAccountDialog = false }) { Text("Close") }
      },
    )
  }
}

@Composable
private fun ProfileActionRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

private fun computeCompleteness(user: UserProfile): Int {
  var score = 20
  if (user.bio.isNotBlank()) score += 15
  if (user.organizationName.isNotBlank()) score += 15
  if (user.preferredLocalities.isNotEmpty()) score += 10
  if (user.lifestyle.interests.size >= 3) score += 10
  if (user.lifestyle.prompts.any { it.answer.isNotBlank() }) score += 10
  if (user.isVerified) score += 10
  if (user.emergencyContactPhone.isNotBlank()) score += 10
  return score.coerceAtMost(100)
}
