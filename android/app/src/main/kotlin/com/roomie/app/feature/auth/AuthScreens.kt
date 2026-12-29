package com.roomie.app.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomie.app.core.components.DoubleBezelCard
import com.roomie.app.core.components.GlassPillBadge
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.motion.RoomieMotion
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieFonts
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.data.seed.RoomieSeedData
import com.roomie.app.di.LocalRoomieContainer
import kotlinx.coroutines.launch

@Composable
fun AuthWelcomeScreen(
  modifier: Modifier = Modifier,
) {
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val extended = RoomieTheme.extendedColors

  var isSignUp by rememberSaveable { mutableStateOf(false) }
  var fullName by rememberSaveable { mutableStateOf("") }
  var email by rememberSaveable { mutableStateOf("ananya.demo@roomie.app") }
  var password by rememberSaveable { mutableStateOf("roomie123") }
  var passwordVisible by rememberSaveable { mutableStateOf(false) }
  var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .imePadding()
      .verticalScroll(rememberScrollState()),
  ) {
    // 1. Full-bleed sunlit apartment photography hero (extends cleanly behind status bar)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(310.dp),
    ) {
      RoomiePhoto(
        uri = "roomie://res/hero_living",
        label = "Sunlit modern apartment living room",
        isRoom = true,
        modifier = Modifier.fillMaxSize(),
      )

      // Atmospheric cinematic readability scrim
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to Color.Black.copy(alpha = 0.42f),
              0.38f to Color.Black.copy(alpha = 0.16f),
              0.72f to Color.Black.copy(alpha = 0.68f),
              1.0f to Color.Black.copy(alpha = 0.88f),
            ),
          ),
      )

      // Top brand bar over photography
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = extended.coralAccent,
            contentColor = Color.White,
            shape = RoundedCornerShape(13.dp),
            shadowElevation = 4.dp,
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.HomeWork,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
            }
          }
          Text(
            text = "Roomie",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
          )
        }

        GlassPillBadge(
          text = "Kochi · BLR · CHN · HYD",
          containerColor = Color(0x88141210),
        )
      }

      // Editorial Hero Headline (Hero Moment #1: Plus Jakarta ExtraBold + Instrument Serif Italic)
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(start = 22.dp, end = 22.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Column {
          Text(
            text = "Find a flatmate",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
          )
          Text(
            text = "you actually vibe with.",
            fontFamily = RoomieFonts.EditorialSerif,
            fontStyle = FontStyle.Italic,
            fontSize = 36.sp,
            lineHeight = 38.sp,
            color = Color(0xFFFFE4D6),
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassPillBadge(
            text = "5-Pillar Score",
            icon = Icons.Rounded.AutoAwesome,
            containerColor = Color(0xB80A473A),
            contentColor = Color(0xFFD1FAE5),
            borderColor = Color(0x4D6EE7B7),
          )
          GlassPillBadge(
            text = "₹0 Brokerage",
            icon = Icons.Rounded.Shield,
            containerColor = Color(0x9E141210),
          )
        }
      }
    }

    // 2. Elevated Rounded Sheet rising seamlessly over the hero edge
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .offset(y = (-24).dp),
      shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
      color = MaterialTheme.colorScheme.background,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Double-Bezel Auth Card
        DoubleBezelCard(
          outerRadius = 26.dp,
          bezelPadding = 4.dp,
          innerPadding = PaddingValues(18.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Custom Tactile Mode Pill Switcher
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              AuthModeTab(
                label = "Sign In",
                selected = !isSignUp,
                onClick = {
                  isSignUp = false
                  errorMessage = null
                },
                modifier = Modifier.weight(1f),
              )
              AuthModeTab(
                label = "Create Account",
                selected = isSignUp,
                onClick = {
                  isSignUp = true
                  if (email == "ananya.demo@roomie.app") {
                    email = ""
                    password = ""
                  }
                  errorMessage = null
                },
                modifier = Modifier.weight(1f),
              )
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f),
            )

            AnimatedVisibility(
              visible = isSignUp,
              enter = fadeIn() + expandVertically(),
              exit = fadeOut() + shrinkVertically(),
            ) {
              OutlinedTextField(
                value = fullName,
                onValueChange = {
                  fullName = it
                  errorMessage = null
                },
                label = { Text("Full Name") },
                placeholder = { Text("e.g., Vishnu Sajeev") },
                singleLine = true,
                shape = RoundedCornerShape(15.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth(),
              )
            }

            OutlinedTextField(
              value = email,
              onValueChange = {
                email = it
                errorMessage = null
              },
              label = { Text("Email Address") },
              placeholder = { Text("you@college.ac.in") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              shape = RoundedCornerShape(15.dp),
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
              value = password,
              onValueChange = {
                password = it
                errorMessage = null
              },
              label = { Text("Password") },
              singleLine = true,
              visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
              trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                  Icon(
                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                  )
                }
              },
              shape = RoundedCornerShape(15.dp),
              colors = fieldColors,
              modifier = Modifier.fillMaxWidth(),
            )

            if (errorMessage != null) {
              Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = errorMessage!!,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            RoomiePrimaryButton(
              text = if (isSignUp) "Continue to Onboarding" else "Sign In to Roomie",
              onClick = {
                scope.launch {
                  val result = if (isSignUp) {
                    repository.signUp(email, password, fullName)
                  } else {
                    repository.signInWithEmail(email, password)
                  }
                  result.onFailure { err -> errorMessage = err.message ?: "Authentication failed." }
                }
              },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        // 3. Compact 1-Tap Avatar Demo Strip (for instant OJT Viva & Seeker/Host switching)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Instant Demo Accounts",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "1-tap sign in",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            DemoAvatarPill(
              name = "Ananya",
              role = "Seeker · Kochi",
              avatarUri = "roomie://avatar/ananya",
              ringColor = extended.coralAccent,
              onClick = { scope.launch { repository.signInDemoAccount(RoomieSeedData.DEMO_ANANYA_ID) } },
              modifier = Modifier.weight(1f),
            )
            DemoAvatarPill(
              name = "Arjun",
              role = "3BHK Host",
              avatarUri = "roomie://avatar/arjun",
              ringColor = extended.emeraldAccent,
              onClick = { scope.launch { repository.signInDemoAccount(RoomieSeedData.DEMO_ARJUN_ID) } },
              modifier = Modifier.weight(1f),
            )
            DemoAvatarPill(
              name = "Meera",
              role = "Women-Only",
              avatarUri = "roomie://avatar/meera",
              ringColor = MaterialTheme.colorScheme.tertiary,
              onClick = { scope.launch { repository.signInDemoAccount(RoomieSeedData.DEMO_MEERA_ID) } },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AuthModeTab(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RoomieTheme.extendedColors
  val bg by animateColorAsState(
    targetValue = if (selected) extended.cardCore else Color.Transparent,
    animationSpec = RoomieMotion.spatialFastSpec(),
    label = "authTabBg",
  )
  val fg by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    animationSpec = RoomieMotion.spatialFastSpec(),
    label = "authTabFg",
  )

  Surface(
    modifier = modifier
      .height(42.dp)
      .clip(RoundedCornerShape(13.dp))
      .roomieBouncyClick(role = Role.Tab, onClick = onClick),
    color = bg,
    shape = RoundedCornerShape(13.dp),
    shadowElevation = if (selected) 2.dp else 0.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = fg,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      )
    }
  }
}

@Composable
private fun DemoAvatarPill(
  name: String,
  role: String,
  avatarUri: String,
  ringColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = RoomieTheme.extendedColors
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(20.dp))
      .roomieBouncyClick(role = Role.Button, onClick = onClick),
    color = extended.cardCore,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(0.75.dp, extended.hairlineBorder),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier = Modifier
          .size(54.dp)
          .clip(CircleShape)
          .border(2.dp, ringColor, CircleShape)
          .padding(3.dp),
      ) {
        RoomiePhoto(
          uri = avatarUri,
          label = name,
          modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape),
        )
      }
      Text(
        text = name,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = role,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
