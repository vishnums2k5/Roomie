package com.roomie.app.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.data.seed.RoomieSeedData
import com.roomie.app.di.LocalRoomieContainer
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthWelcomeScreen(
  modifier: Modifier = Modifier,
) {
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()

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
      .safeDrawingPadding()
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 20.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // Expressive Brand Hero Card
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer,
      shape = RoundedCornerShape(28.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.HomeWork,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
              )
            }
          }
          Column {
            Text(
              text = "Roomie",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Kochi · Bengaluru · Chennai · Hyderabad",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
            )
          }
        }

        Text(
          text = "Find a flatmate you actually vibe with.",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LifestyleTagChip(
            label = "Transparent Score",
            icon = Icons.Rounded.AutoAwesome,
            emphasized = true,
          )
          LifestyleTagChip(
            label = "Zero Brokerage",
            icon = Icons.Rounded.Shield,
            emphasized = true,
          )
        }
      }
    }

    // Auth Mode Toggle & Form Card
    Card(
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
      shape = RoundedCornerShape(24.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = !isSignUp,
            onClick = {
              isSignUp = false
              errorMessage = null
            },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          ) {
            Text("Sign In")
          }
          SegmentedButton(
            selected = isSignUp,
            onClick = {
              isSignUp = true
              if (email == "ananya.demo@roomie.app") {
                email = ""
                password = ""
              }
              errorMessage = null
            },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          ) {
            Text("Create Account")
          }
        }

        if (isSignUp) {
          OutlinedTextField(
            value = fullName,
            onValueChange = {
              fullName = it
              errorMessage = null
            },
            label = { Text("Full Name") },
            placeholder = { Text("e.g., Vishnu Sajeev") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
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
          shape = RoundedCornerShape(14.dp),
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
          shape = RoundedCornerShape(14.dp),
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

    // One-Tap Demo Accounts for Fast OJT Viva & Two-User Testing
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        HorizontalDivider(modifier = Modifier.weight(1f))
        Text(
          text = "QUICK DEMO ACCOUNTS",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(modifier = Modifier.weight(1f))
      }

      DemoAccountCard(
        name = "Ananya Nair · Looking for Room",
        subtitle = "Kochi · ₹7k–₹13k · Verified · Active Match & Flat OS",
        avatarUri = "roomie://avatar/ananya",
        onClick = {
          scope.launch { repository.signInDemoAccount(RoomieSeedData.DEMO_ANANYA_ID) }
        },
      )
      DemoAccountCard(
        name = "Arjun Menon · Have a Room",
        subtitle = "Kakkanad 3BHK Host · 2 Pending Applicants",
        avatarUri = "roomie://avatar/arjun",
        onClick = {
          scope.launch { repository.signInDemoAccount(RoomieSeedData.DEMO_ARJUN_ID) }
        },
      )
      DemoAccountCard(
        name = "Meera Krishnan · Women-Only Host",
        subtitle = "Kochi SmartCity · Women-Only Mode Enabled",
        avatarUri = "roomie://avatar/meera",
        onClick = {
          scope.launch { repository.signInDemoAccount(RoomieSeedData.DEMO_MEERA_ID) }
        },
      )
    }

    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun DemoAccountCard(
  name: String,
  subtitle: String,
  avatarUri: String,
  onClick: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      RoomiePhoto(
        uri = avatarUri,
        label = name,
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = name,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = "Sign in as $name",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
