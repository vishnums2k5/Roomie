package com.roomie.app.feature.safety

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.components.VerificationBadge
import com.roomie.app.core.util.RoomieNotificationHelper
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.RoomieCatalog
import com.roomie.app.domain.model.VerificationStatus
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyCenterScreen(
  appState: RoomieAppState,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val me = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  var workEmail by rememberSaveable(me.id) { mutableStateOf("") }
  var emailStatusMsg by rememberSaveable(me.id) { mutableStateOf<String?>(null) }
  var emergencyName by rememberSaveable(me.id) { mutableStateOf(me.emergencyContactName) }
  var emergencyPhone by rememberSaveable(me.id) { mutableStateOf(me.emergencyContactPhone) }
  var emergencySaved by rememberSaveable(me.id) { mutableStateOf(false) }

  val idDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    if (uri != null) {
      scope.launch { repository.submitIdVerification(uri.toString()) }
    }
  }

  val notificationPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
    if (granted) {
      RoomieNotificationHelper.notify(
        context = context,
        channelId = RoomieNotificationHelper.CHANNEL_MATCHES,
        title = "Roomie Notifications Active",
        message = "You'll now receive alerts for matches, visit requests, and Flat OS bills.",
      )
    }
  }

  val myBlocks = remember(appState.blocks, appState.users, me.id) {
    val usersById = appState.users.associateBy { it.id }
    appState.blocks.filter { it.blockerId == me.id }.mapNotNull { usersById[it.blockedId] }
  }
  val myReports = remember(appState.reports, me.id) {
    appState.reports.filter { it.reporterId == me.id }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = { Text("Trust & Safety Center") },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .consumeWindowInsets(innerPadding)
        .imePadding(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 1. Verification Badges
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
              Text("Campus / Work Email Badge", style = MaterialTheme.typography.titleMedium)
            }
            if (me.emailVerifiedBadge) {
              VerificationBadge(label = "Verified · ${me.verifiedDomain ?: "Campus/Work"}")
            } else {
              Text(
                text = "Verify your .ac.in, .edu, or company email to earn a trusted badge.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              OutlinedTextField(
                value = workEmail,
                onValueChange = { workEmail = it; emailStatusMsg = null },
                label = { Text("College or Company Email") },
                placeholder = { Text("name@cusat.ac.in or name@company.com") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
              )
              if (emailStatusMsg != null) {
                Text(emailStatusMsg!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
              }
              RoomiePrimaryButton(
                text = "Verify Email Instantly",
                onClick = {
                  scope.launch {
                    repository.verifyWorkOrCampusEmail(workEmail)
                      .onSuccess { emailStatusMsg = null; workEmail = "" }
                      .onFailure { emailStatusMsg = it.message }
                  }
                },
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      }

      // 2. ID Verification Upload
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Student / Masked ID Badge", style = MaterialTheme.typography.titleMedium)
              }
              LifestyleTagChip(me.idVerificationStatus.label, emphasized = me.idVerificationStatus == VerificationStatus.VERIFIED)
            }
            Text(
              text = "Upload a masked College ID or Govt ID for reviewer approval. Raw ID images are kept private.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when (me.idVerificationStatus) {
              VerificationStatus.VERIFIED -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                  Text("Your ID badge is active on Discover & Explore Flats.", style = MaterialTheme.typography.bodySmall)
                }
              }
              VerificationStatus.PENDING -> {
                Text(
                  text = "Submission received and awaiting moderation review.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
                OutlinedButton(
                  onClick = { scope.launch { repository.approvePendingIdVerificationForDemo() } },
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text("Approve ID (OJT Admin Demo Action)")
                }
              }
              else -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                  OutlinedButton(
                    onClick = { idDocPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick ID Photo")
                  }
                  RoomiePrimaryButton(
                    text = "Submit Demo ID",
                    onClick = { scope.launch { repository.submitIdVerification("roomie://id/demo_student_id") } },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
        }
      }

      // 3. Women-Only Safety Mode
      if (me.gender == Gender.FEMALE) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(20.dp),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text("Women-Only Safety Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  Text(
                    "Restricts Discover & Explore Flats visibility strictly to female flatmates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = me.womenOnlyMode,
                onCheckedChange = { enabled -> scope.launch { repository.toggleWomenOnlyMode(enabled) } },
              )
            }
          }
        }
      }

      // 4. Emergency Contact & Helplines
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Trusted Emergency Contact", style = MaterialTheme.typography.titleMedium)
            Text(
              text = "Included automatically whenever you tap \"Share Visit Safely\" on a Flat Visit card in Chat.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
              value = emergencyName,
              onValueChange = { emergencyName = it; emergencySaved = false },
              label = { Text("Contact Name") },
              placeholder = { Text("e.g., Mom / Best Friend") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
              value = emergencyPhone,
              onValueChange = { emergencyPhone = it; emergencySaved = false },
              label = { Text("Phone Number") },
              placeholder = { Text("+91 98470 XXXXX") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth(),
            )
            RoomiePrimaryButton(
              text = if (emergencySaved) "Emergency Contact Saved ✓" else "Save Emergency Contact",
              onClick = {
                scope.launch {
                  repository.saveEmergencyContact(emergencyName, emergencyPhone)
                  emergencySaved = true
                }
              },
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }
      }

      // 5. Indian Emergency Helplines (Quick Dial)
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)),
          shape = RoundedCornerShape(20.dp),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("India Safety Helplines (Quick Dial)", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              HelplineButton("112 Emergency", "112", Modifier.weight(1f)) { num ->
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")))
              }
              HelplineButton("181 Women", "181", Modifier.weight(1f)) { num ->
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")))
              }
              HelplineButton("1930 Cyber", "1930", Modifier.weight(1f)) { num ->
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")))
              }
            }
          }
        }
      }

      // 6. Notifications Test & Channels
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text("Android Push Alerts", style = MaterialTheme.typography.titleSmall)
                Text("Matches, visit proposals & Flat OS splits", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            OutlinedButton(
              onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                  notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                  RoomieNotificationHelper.notify(
                    context = context,
                    channelId = RoomieNotificationHelper.CHANNEL_MATCHES,
                    title = "Roomie Match Alert",
                    message = "Notifications are active for Matches, Chat, and Flat OS.",
                  )
                }
              },
              shape = RoundedCornerShape(12.dp),
            ) {
              Text("Test Alert")
            }
          }
        }
      }

      // 7. Blocked Users & Submitted Reports
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Blocked Users (${myBlocks.size})", style = MaterialTheme.typography.titleSmall)
            if (myBlocks.isEmpty()) {
              Text("No blocked users.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
              myBlocks.forEach { blocked ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(blocked.fullName, style = MaterialTheme.typography.bodyMedium)
                  TextButton(onClick = { scope.launch { repository.unblockUser(blocked.id) } }) {
                    Text("Unblock")
                  }
                }
              }
            }

            if (myReports.isNotEmpty()) {
              Text("Submitted Reports (${myReports.size})", style = MaterialTheme.typography.titleSmall)
              myReports.forEach { rep ->
                Text(
                  text = "• ${rep.reason} (${rep.targetType})",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HelplineButton(
  label: String,
  number: String,
  modifier: Modifier = Modifier,
  onDial: (String) -> Unit,
) {
  Surface(
    onClick = { onDial(number) },
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(Icons.Rounded.Call, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
      Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportTargetSheetContent(
  targetLabel: String,
  onSubmit: (reason: String, details: String) -> Unit,
) {
  var selectedReason by rememberSaveable { mutableStateOf(RoomieCatalog.reportReasons.first()) }
  var details by rememberSaveable { mutableStateOf("") }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .imePadding()
      .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text("Report $targetLabel", style = MaterialTheme.typography.titleLarge)
    Text(
      text = "Reports help keep Roomie broker-free and safe. Select a reason:",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      RoomieCatalog.reportReasons.forEach { reason ->
        FilterChip(
          selected = selectedReason == reason,
          onClick = { selectedReason = reason },
          label = { Text(reason) },
        )
      }
    }
    OutlinedTextField(
      value = details,
      onValueChange = { details = it },
      label = { Text("Additional details (optional)") },
      minLines = 2,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )
    RoomiePrimaryButton(
      text = "Submit Safety Report",
      onClick = { onSubmit(selectedReason, details) },
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
  }
}
