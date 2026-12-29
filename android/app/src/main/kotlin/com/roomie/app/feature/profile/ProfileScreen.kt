package com.roomie.app.feature.profile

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityRingGauge
import com.roomie.app.core.components.DoubleBezelCard
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomieSectionHeader
import com.roomie.app.core.components.VerificationBadge
import com.roomie.app.core.motion.RoomieMotion
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.data.seed.RoomieSeedData
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.MatchStatus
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
  val extended = RoomieTheme.extendedColors
  var showSwitchAccountDialog by remember { mutableStateOf(false) }

  val completeness = remember(user) { computeCompleteness(user) }
  val savedCount = remember(appState.wishlists, user.id) {
    appState.wishlists.count { it.userId == user.id }
  }
  val matchCount = remember(appState.matches, user.id) {
    appState.matches.count { it.status == MatchStatus.ACTIVE && (it.userAId == user.id || it.userBId == user.id) }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(
      start = 16.dp,
      end = 16.dp,
      top = contentPadding.calculateTopPadding() + 4.dp,
      bottom = contentPadding.calculateBottomPadding() + 24.dp,
    ),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Editorial Hero Identity Card
    item(key = "profile_hero", contentType = "hero") {
      DoubleBezelCard(innerPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(78.dp)
                .clip(CircleShape)
                .border(2.5.dp, extended.emeraldAccent, CircleShape)
                .padding(3.dp),
            ) {
              RoomiePhoto(
                uri = user.photoUrls.firstOrNull(),
                label = user.fullName,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
              )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Text(
                text = "${user.fullName}, ${user.age}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.Work, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  text = user.organizationName.ifBlank { user.occupationType.label },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = extended.coralAccent)
                Text(
                  text = "${user.city} · ₹${user.budgetMin}–₹${user.budgetMax}/mo",
                  style = MaterialTheme.typography.labelLarge,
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

          OutlinedButton(
            onClick = onEditProfile,
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp),
          ) {
            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Edit Profile & Preferences", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }

    // 2. 2x2 Bento Metrics Grid
    item(key = "bento_metrics", contentType = "bento_grid") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          // Completeness Tile
          DoubleBezelCard(
            outerRadius = 22.dp,
            innerPadding = PaddingValues(14.dp),
            onClick = onEditProfile,
            modifier = Modifier.weight(1f),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              CompatibilityRingGauge(score = completeness, size = 48.dp, strokeWidth = 4.dp)
              Column {
                Text("Profile", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Complete", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              }
            }
          }

          // Active Matches Tile
          DoubleBezelCard(
            outerRadius = 22.dp,
            innerPadding = PaddingValues(14.dp),
            modifier = Modifier.weight(1f),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(
                color = extended.coralAccent.copy(alpha = 0.14f),
                contentColor = extended.coralAccent,
                shape = CircleShape,
                modifier = Modifier.size(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Rounded.ChatBubble, contentDescription = null, modifier = Modifier.size(20.dp))
                }
              }
              Column {
                Text("$matchCount", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Matches", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          // Saved Wishlist Tile
          DoubleBezelCard(
            outerRadius = 22.dp,
            innerPadding = PaddingValues(14.dp),
            onClick = onOpenWishlist,
            modifier = Modifier.weight(1f),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(20.dp))
                }
              }
              Column {
                Text("$savedCount", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Saved Items", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }

          // Trust & Safety Tile
          DoubleBezelCard(
            outerRadius = 22.dp,
            innerPadding = PaddingValues(14.dp),
            onClick = onOpenSafetyCenter,
            modifier = Modifier.weight(1f),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Surface(
                color = extended.verifiedContainer,
                contentColor = extended.onVerifiedContainer,
                shape = CircleShape,
                modifier = Modifier.size(44.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = if (user.isVerified) Icons.Rounded.Verified else Icons.Rounded.Shield,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
              Column {
                Text(
                  text = if (user.isVerified) "Trusted" else "Verify",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.ExtraBold,
                )
                Text("Safety Center", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
      }
    }

    // 3. Appearance Theme Control (3-Way Segmented Pill: System / Light / Dark)
    item(key = "theme_picker", contentType = "theme_card") {
      DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = extended.coralAccent, modifier = Modifier.size(18.dp))
            Text("Appearance Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(MaterialTheme.colorScheme.surfaceContainerLow)
              .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            val themeOptions: List<Pair<Boolean?, String>> = listOf(
              null to "System",
              false to "Light",
              true to "Dark",
            )
            themeOptions.forEach { (overrideVal, label) ->
              val selected = appState.darkModeOverride == overrideVal
              val bg by animateColorAsState(
                targetValue = if (selected) extended.cardCore else Color.Transparent,
                animationSpec = RoomieMotion.spatialFastSpec(),
                label = "themePillBg",
              )
              val fg by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = RoomieMotion.spatialFastSpec(),
                label = "themePillFg",
              )
              Surface(
                color = bg,
                contentColor = fg,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = if (selected) 2.dp else 0.dp,
                modifier = Modifier
                  .weight(1f)
                  .height(38.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .roomieBouncyClick(role = Role.Tab) {
                    scope.launch { repository.setDarkModeOverride(overrideVal) }
                  },
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                }
              }
            }
          }
        }
      }
    }

    // 4. Lifestyle Snapshot
    item(key = "lifestyle_snapshot", contentType = "lifestyle") {
      DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          RoomieSectionHeader(title = "Lifestyle & Habits", subtitle = "Powers your transparent 5-pillar score")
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

    // 5. Inset Grouped Privacy, Safety & Account Controls
    item(key = "controls_card", contentType = "controls") {
      DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          RoomieSectionHeader(title = "Privacy & Account Controls")

          ProfileActionRow(
            icon = Icons.Rounded.Shield,
            title = "Trust, Verification & Safety Center",
            subtitle = "Campus email, ID badge, Emergency Contact, Helplines",
            onClick = onOpenSafetyCenter,
          )

          HorizontalDivider(color = extended.hairlineBorder)

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Rounded.PauseCircle, contentDescription = null, tint = extended.coralAccent)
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
            HorizontalDivider(color = extended.hairlineBorder)
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = extended.emeraldAccent)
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

          HorizontalDivider(color = extended.hairlineBorder)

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
            tint = MaterialTheme.colorScheme.error,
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
            Triple(RoomieSeedData.DEMO_ANANYA_ID, "Ananya Nair · Seeker", "roomie://avatar/ananya"),
            Triple(RoomieSeedData.DEMO_ARJUN_ID, "Arjun Menon · 3BHK Host", "roomie://avatar/arjun"),
            Triple(RoomieSeedData.DEMO_MEERA_ID, "Meera Krishnan · Women-Only", "roomie://avatar/meera"),
          ).forEach { (id, label, avatar) ->
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(0.75.dp, extended.hairlineBorder),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .roomieBouncyClick(role = Role.Button) {
                  showSwitchAccountDialog = false
                  scope.launch { repository.signInDemoAccount(id) }
                },
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                RoomiePhoto(uri = avatar, label = label, modifier = Modifier.size(38.dp).clip(CircleShape))
                Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
              }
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
  tint: Color = MaterialTheme.colorScheme.primary,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f),
    shape = RoundedCornerShape(15.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(15.dp))
      .roomieBouncyClick(role = Role.Button, onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(icon, contentDescription = null, tint = tint)
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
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
