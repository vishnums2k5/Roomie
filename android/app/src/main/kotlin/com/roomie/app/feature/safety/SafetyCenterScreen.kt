package com.roomie.app.feature.safety

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.CompatibilityRingGauge
import com.roomie.app.core.components.DoubleBezelCard
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomieCircleIconButton
import com.roomie.app.core.components.RoomieEditorialHeader
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.components.VerificationBadge
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.core.util.RoomieNotificationHelper
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.model.Gender
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.RoomieCatalog
import com.roomie.app.domain.model.VerificationStatus
import kotlinx.coroutines.launch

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
  val extended = RoomieTheme.extendedColors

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

  val trustStepsDone = remember(me) {
    var n = 0
    if (me.emailVerifiedBadge) n++
    if (me.idVerificationStatus == VerificationStatus.VERIFIED) n++
    if (me.emergencyContactPhone.isNotBlank()) n++
    n
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    RoomieEditorialHeader(
      title = "Safety Center",
      subtitle = "Verification, privacy & quick helplines",
      leading = {
        RoomieCircleIconButton(
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          onClick = onBack,
        )
      },
    )

    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .imePadding(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Visual 3-Step Trust Ladder Banner
      item(key = "trust_ladder", contentType = "ladder") {
        DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            CompatibilityRingGauge(score = (trustStepsDone * 100) / 3, size = 60.dp, strokeWidth = 5.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("Trust Tier · $trustStepsDone of 3 Verified", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(
                text = "1. Campus/Work Email  ·  2. Masked ID  ·  3. Emergency Contact",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // 1. Campus / Work Email Badge
      item(key = "email_badge", contentType = "verification_card") {
        DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = extended.emeraldAccent)
              Text("Campus / Work Email Badge", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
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
                shape = RoundedCornerShape(15.dp),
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
      item(key = "id_verification", contentType = "verification_card") {
        DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Badge, contentDescription = null, tint = extended.coralAccent)
                Text("Student / Masked ID Badge", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              }
              LifestyleTagChip(me.idVerificationStatus.label, emphasized = me.idVerificationStatus == VerificationStatus.VERIFIED)
            }
            Text(
              text = "Upload a masked College ID or Govt ID for reviewer approval. Raw ID images stay private.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when (me.idVerificationStatus) {
              VerificationStatus.VERIFIED -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = extended.emeraldAccent, modifier = Modifier.size(18.dp))
                  Text("Your ID badge is active across Discover & Flats.", style = MaterialTheme.typography.bodySmall)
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
                    shape = RoundedCornerShape(15.dp),
                    modifier = Modifier.weight(1f).height(52.dp),
                  ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick ID")
                  }
                  RoomiePrimaryButton(
                    text = "Submit Demo ID",
                    onClick = { scope.launch { repository.submitIdVerification("roomie://id/demo_student_id") } },
                    modifier = Modifier.weight(1.2f),
                  )
                }
              }
            }
          }
        }
      }

      // 3. Women-Only Safety Mode
      if (me.gender == Gender.FEMALE) {
        item(key = "women_only", contentType = "toggle_card") {
          DoubleBezelCard(
            outerColor = extended.emeraldAccent.copy(alpha = 0.16f),
            innerPadding = PaddingValues(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = extended.emeraldAccent)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text("Women-Only Safety Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  Text(
                    "Restricts Discover & Flats visibility strictly to female flatmates.",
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

      // 4. Emergency Contact
      item(key = "emergency_contact", contentType = "form_card") {
        DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Trusted Emergency Contact", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
              text = "Included automatically whenever you tap \"Share Visit Safely\" on a Flat Visit Pass.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
              value = emergencyName,
              onValueChange = { emergencyName = it; emergencySaved = false },
              label = { Text("Contact Name") },
              placeholder = { Text("e.g., Mom / Best Friend") },
              singleLine = true,
              shape = RoundedCornerShape(15.dp),
              modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
              value = emergencyPhone,
              onValueChange = { emergencyPhone = it; emergencySaved = false },
              label = { Text("Phone Number") },
              placeholder = { Text("+91 98470 XXXXX") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              singleLine = true,
              shape = RoundedCornerShape(15.dp),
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

      // 5. Indian Emergency Helplines
      item(key = "helplines", contentType = "helplines") {
        DoubleBezelCard(
          outerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
          innerPadding = PaddingValues(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("India Safety Helplines (Quick Dial)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              HelplineTile("112", "Emergency", Modifier.weight(1f)) { num ->
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")))
              }
              HelplineTile("181", "Women", Modifier.weight(1f)) { num ->
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")))
              }
              HelplineTile("1930", "Cyber Fraud", Modifier.weight(1f)) { num ->
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")))
              }
            }
          }
        }
      }

      // 6. Notifications Test
      item(key = "notifications", contentType = "toggle_card") {
        DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = extended.coralAccent)
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text("Android Push Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Matches, visit passes & Flat OS splits", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
              shape = RoundedCornerShape(13.dp),
            ) {
              Text("Test Alert")
            }
          }
        }
      }

      // 7. Blocked Users & Submitted Reports
      item(key = "blocks_reports", contentType = "list_card") {
        DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Blocked Users (${myBlocks.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
              Text("Submitted Reports (${myReports.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
private fun HelplineTile(
  number: String,
  label: String,
  modifier: Modifier = Modifier,
  onDial: (String) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .roomieBouncyClick(role = Role.Button) { onDial(number) },
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.error,
        contentColor = Color.White,
        shape = CircleShape,
        modifier = Modifier.size(30.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(15.dp))
        }
      }
      Text(number, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    Text("Report $targetLabel", style = MaterialTheme.typography.headlineSmall)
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
      shape = RoundedCornerShape(15.dp),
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
