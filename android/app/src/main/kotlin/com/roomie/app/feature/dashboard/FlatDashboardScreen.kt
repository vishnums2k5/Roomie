package com.roomie.app.feature.dashboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roomie.app.core.components.CompatibilityRingGauge
import com.roomie.app.core.components.DoubleBezelCard
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.motion.RoomieMotion
import com.roomie.app.core.motion.roomieBouncyClick
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.core.util.UpiIntentHelper
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.engine.ExpenseSplitCalculator
import com.roomie.app.domain.engine.SettlementTransfer
import com.roomie.app.domain.model.ExpenseCategory
import com.roomie.app.domain.model.ExpenseSplit
import com.roomie.app.domain.model.FlatExpense
import com.roomie.app.domain.model.FlatGroup
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.RoomieCatalog
import com.roomie.app.domain.model.UserProfile
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FlatDashboardScreen(
  appState: RoomieAppState,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier,
) {
  val me = appState.currentUser ?: return
  val repository = LocalRoomieContainer.current.repository
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val extended = RoomieTheme.extendedColors

  val myFlat = remember(appState.flatGroups, me.id) {
    appState.flatGroups.firstOrNull { me.id in it.memberIds }
  }

  if (myFlat == null) {
    FlatSetupOnboardingState(
      me = me,
      contentPadding = contentPadding,
      onCreateFlat = { name, city, locality, rent ->
        scope.launch { repository.createFlatGroup(name, city, locality, rent, emptyList()) }
      },
      onJoinCode = { code, onError ->
        scope.launch {
          repository.joinFlatByCode(code).onFailure { onError(it.message ?: "Invalid code") }
        }
      },
      modifier = modifier,
    )
    return
  }

  val usersById = remember(appState.users) { appState.users.associateBy { it.id } }
  val members = remember(myFlat.memberIds, usersById) { myFlat.memberIds.mapNotNull { usersById[it] } }
  val flatExpenses = remember(appState.expenses, myFlat.id) { appState.expenses.filter { it.flatId == myFlat.id } }
  val flatRules = remember(appState.houseRules, myFlat.id) { appState.houseRules.filter { it.flatId == myFlat.id } }
  val flatMoveIn = remember(appState.moveInItems, myFlat.id) { appState.moveInItems.filter { it.flatId == myFlat.id } }
  val ledger = remember(myFlat.memberIds, flatExpenses) {
    ExpenseSplitCalculator.summarize(myFlat.memberIds, flatExpenses)
  }

  var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Expenses, 1 = Pact, 2 = Move-In
  var showAddExpenseSheet by remember { mutableStateOf(false) }
  var showAddRuleDialog by remember { mutableStateOf(false) }
  var upiFallbackTransfer by remember { mutableStateOf<Pair<SettlementTransfer, UserProfile>?>(null) }
  var copiedJoinCode by remember { mutableStateOf(false) }
  var pendingPhotoMoveInId by remember { mutableStateOf<String?>(null) }

  val moveInPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
    val targetId = pendingPhotoMoveInId
    if (uri != null && targetId != null) {
      scope.launch { repository.attachMoveInPhoto(targetId, uri.toString()) }
    }
    pendingPhotoMoveInId = null
  }

  val myNet = ledger.netBalanceByUser[me.id] ?: 0.0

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
    // 1. CRED / Monzo Metallic Obsidian Hero Flat Card
    item(key = "hero_flat_card", contentType = "obsidian_hero") {
      ObsidianFlatHeroCard(
        flat = myFlat,
        members = members,
        myId = me.id,
        myNet = myNet,
        totalSpend = ledger.totalSpendInr,
        copiedJoinCode = copiedJoinCode,
        onCopyCode = {
          val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
          cb?.setPrimaryClip(ClipData.newPlainText("Roomie Join Code", myFlat.joinCode))
          copiedJoinCode = true
        },
        onAddExpense = { showAddExpenseSheet = true },
      )
    }

    // 2. Tactile 3-Pill Mode Switcher
    item(key = "subtab_switcher", contentType = "switcher") {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(extended.bezelOuter)
          .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        listOf("Expenses", "House Pact", "Move-In").forEachIndexed { idx, label ->
          val selected = subTab == idx
          val bg by animateColorAsState(
            targetValue = if (selected) extended.cardCore else Color.Transparent,
            animationSpec = RoomieMotion.spatialFastSpec(),
            label = "flatTabBg",
          )
          val fg by animateColorAsState(
            targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            animationSpec = RoomieMotion.spatialFastSpec(),
            label = "flatTabFg",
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
              .roomieBouncyClick(role = Role.Tab) { subTab = idx },
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
              )
            }
          }
        }
      }
    }

    when (subTab) {
      0 -> {
        // Category Spending Donut Chart (drawWithCache)
        if (flatExpenses.isNotEmpty()) {
          item(key = "spending_donut", contentType = "donut_chart") {
            SpendingDonutCard(expenses = flatExpenses, totalSpend = ledger.totalSpendInr)
          }
        }

        // Simplified Settlements with 1-Tap UPI
        item(key = "settlements_header", contentType = "section_header") {
          Text(
            text = "Simplified Settlements (${ledger.settlements.size})",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }

        if (ledger.settlements.isEmpty()) {
          item(key = "all_settled", contentType = "settled_banner") {
            Surface(
              color = extended.matchHighContainer,
              contentColor = extended.onMatchHighContainer,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Text("Everyone in ${myFlat.name} is completely settled up!", style = MaterialTheme.typography.titleSmall)
              }
            }
          }
        } else {
          items(
            items = ledger.settlements,
            key = { "${it.fromUserId}_${it.toUserId}" },
            contentType = { "settlement_card" },
          ) { transfer ->
            val fromUser = usersById[transfer.fromUserId]
            val toUser = usersById[transfer.toUserId]
            val involvesMe = transfer.fromUserId == me.id || transfer.toUserId == me.id

            DoubleBezelCard(innerPadding = PaddingValues(15.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    // Overlapping From -> To portrait pair
                    Box(modifier = Modifier.width(54.dp).height(36.dp)) {
                      if (fromUser != null) {
                        RoomiePhoto(
                          uri = fromUser.photoUrls.firstOrNull(),
                          label = fromUser.fullName,
                          modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(2.dp, extended.cardCore, CircleShape),
                        )
                      }
                      if (toUser != null) {
                        RoomiePhoto(
                          uri = toUser.photoUrls.firstOrNull(),
                          label = toUser.fullName,
                          modifier = Modifier
                            .offset(x = 20.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(2.dp, extended.emeraldAccent, CircleShape),
                        )
                      }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                      val payerLabel = if (fromUser?.id == me.id) "You" else fromUser?.firstName ?: "Member"
                      val payeeLabel = if (toUser?.id == me.id) "You" else toUser?.firstName ?: "Member"
                      val verb = if (fromUser?.id == me.id) "pay" else "pays"
                      Text(
                        text = "$payerLabel $verb $payeeLabel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = toUser?.upiId?.ifBlank { "roomie.flat@okaxis" } ?: "roomie.flat@okaxis",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                  Text(
                    text = "₹${formatInr(transfer.amountInr)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                  )
                }

                if (involvesMe && toUser != null) {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    if (transfer.fromUserId == me.id) {
                      RoomiePrimaryButton(
                        text = "Pay via UPI",
                        leadingIcon = Icons.Rounded.Payments,
                        onClick = {
                          val launched = UpiIntentHelper.launchUpiPayment(
                            context = context,
                            receiverUpiId = toUser.upiId,
                            receiverName = toUser.fullName,
                            amountInr = transfer.amountInr,
                            note = "${myFlat.name} Split",
                          )
                          if (!launched) {
                            upiFallbackTransfer = transfer to toUser
                          }
                        },
                        modifier = Modifier.weight(1.15f),
                      )
                    }
                    OutlinedButton(
                      onClick = {
                        scope.launch { repository.settleAllBetween(myFlat.id, transfer.fromUserId, transfer.toUserId) }
                      },
                      shape = RoundedCornerShape(16.dp),
                      modifier = Modifier.weight(1f).height(52.dp),
                    ) {
                      Text("Mark Settled", style = MaterialTheme.typography.labelLarge)
                    }
                  }
                }
              }
            }
          }
        }

        // Expense History
        item(key = "history_header", contentType = "section_header") {
          Text(
            text = "Shared Expense Ledger (${flatExpenses.size})",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }

        items(
          items = flatExpenses,
          key = { it.id },
          contentType = { "expense_row" },
        ) { exp ->
          val payer = usersById[exp.paidByUserId]
          val allSettled = exp.splits.all { it.isSettled }
          val catColor = categoryColor(exp.category)

          DoubleBezelCard(outerRadius = 22.dp, innerPadding = PaddingValues(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                  color = catColor.copy(alpha = 0.14f),
                  contentColor = catColor,
                  shape = RoundedCornerShape(13.dp),
                  modifier = Modifier.size(44.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp))
                  }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(exp.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(
                    text = "${exp.category.label} · Paid by ${if (payer?.id == me.id) "You" else payer?.firstName ?: "Member"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(horizontalAlignment = Alignment.End) {
                Text("₹${formatInr(exp.amountInr)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                Text(
                  text = if (allSettled) "Settled" else "Split ${exp.splits.size} ways",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (allSettled) extended.emeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }

      1 -> {
        // Flatmate Pact (House Rules)
        val unanimous = flatRules.count { rule -> myFlat.memberIds.all { it in rule.agreedUserIds } }
        val pct = if (flatRules.isEmpty()) 100 else (unanimous * 100) / flatRules.size

        item(key = "pact_summary", contentType = "pact_summary") {
          DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                CompatibilityRingGauge(score = pct, size = 56.dp, strokeWidth = 4.5.dp)
                Column {
                  Text("Flatmate House Pact", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                  Text("$unanimous of ${flatRules.size} rules unanimously signed", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = CircleShape,
                modifier = Modifier
                  .clip(CircleShape)
                  .roomieBouncyClick(role = Role.Button) { showAddRuleDialog = true },
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Text("Add Rule", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }

        items(
          items = flatRules,
          key = { it.id },
          contentType = { "house_rule_card" },
        ) { rule ->
          val iAgreed = me.id in rule.agreedUserIds
          val allAgreed = myFlat.memberIds.all { it in rule.agreedUserIds }

          DoubleBezelCard(
            outerColor = if (allAgreed) extended.emeraldAccent.copy(alpha = 0.16f) else extended.bezelOuter,
            innerPadding = PaddingValues(15.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(rule.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                LifestyleTagChip(
                  label = if (allAgreed) "Unanimous" else "${rule.agreedUserIds.size}/${myFlat.memberIds.size} Signed",
                  emphasized = allAgreed,
                )
              }
              Text(rule.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                // Member sign-off avatar stack
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  rule.agreedUserIds.mapNotNull { usersById[it] }.forEach { signer ->
                    RoomiePhoto(
                      uri = signer.photoUrls.firstOrNull(),
                      label = signer.fullName,
                      modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, extended.emeraldAccent, CircleShape),
                    )
                  }
                  if (rule.agreedUserIds.isEmpty()) {
                    Text("No sign-offs yet", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }

                Surface(
                  color = if (iAgreed) extended.matchHighContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                  contentColor = if (iAgreed) extended.onMatchHighContainer else MaterialTheme.colorScheme.onSurface,
                  shape = CircleShape,
                  modifier = Modifier
                    .clip(CircleShape)
                    .roomieBouncyClick(role = Role.Checkbox) {
                      scope.launch { repository.toggleHouseRuleAgreement(rule.id) }
                    },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                  ) {
                    if (iAgreed) Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                    Text(if (iAgreed) "Signed" else "Tap to Sign", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }

      else -> {
        // Move-In Deposit Protection Vault
        val doneCount = flatMoveIn.count { it.isCompleted }
        val pct = if (flatMoveIn.isEmpty()) 100 else (doneCount * 100) / flatMoveIn.size

        item(key = "vault_summary", contentType = "vault_summary") {
          DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              CompatibilityRingGauge(score = pct, size = 60.dp, strokeWidth = 5.dp)
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Move-In Protection Vault", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                  text = "$doneCount of ${flatMoveIn.size} steps verified to protect your security deposit & BNS §223 compliance.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        items(
          items = flatMoveIn,
          key = { it.id },
          contentType = { "move_in_card" },
        ) { item ->
          DoubleBezelCard(innerPadding = PaddingValues(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.Top) {
                Checkbox(
                  checked = item.isCompleted,
                  onCheckedChange = { scope.launch { repository.toggleMoveInItem(item.id) } },
                )
                Column(modifier = Modifier.weight(1f).padding(top = 10.dp)) {
                  Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (item.photoUri != null) {
                  Spacer(modifier = Modifier.width(8.dp))
                  RoomiePhoto(
                    uri = item.photoUri,
                    label = item.title,
                    isRoom = true,
                    cornerRadius = 10.dp,
                    modifier = Modifier.size(48.dp),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth().padding(start = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (!item.externalLink.isNullOrBlank()) {
                  OutlinedButton(
                    onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.externalLink))) },
                    shape = RoundedCornerShape(12.dp),
                  ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Police Portal")
                  }
                }
                if (item.title.contains("Photo", ignoreCase = true) || item.title.contains("Receipt", ignoreCase = true)) {
                  OutlinedButton(
                    onClick = {
                      pendingPhotoMoveInId = item.id
                      moveInPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(12.dp),
                  ) {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (item.photoUri != null) "Proof Saved ✓" else "Attach Photo")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showAddExpenseSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = { showAddExpenseSheet = false }, sheetState = sheetState) {
      AddExpenseSheetContent(
        members = members,
        currentUserId = me.id,
        onSave = { title, category, amount, paidBy, splits ->
          showAddExpenseSheet = false
          scope.launch { repository.addExpense(myFlat.id, title, category, amount, paidBy, splits) }
        },
      )
    }
  }

  if (showAddRuleDialog) {
    var ruleTitle by remember { mutableStateOf("") }
    var ruleDesc by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showAddRuleDialog = false },
      title = { Text("Add House Rule") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = ruleTitle,
            onValueChange = { ruleTitle = it },
            label = { Text("Rule Title") },
            placeholder = { Text("e.g., Rotate water-can orders weekly") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = ruleDesc,
            onValueChange = { ruleDesc = it },
            label = { Text("Details") },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (ruleTitle.isNotBlank()) {
              showAddRuleDialog = false
              scope.launch { repository.addHouseRule(myFlat.id, ruleTitle, ruleDesc) }
            }
          },
        ) { Text("Add") }
      },
      dismissButton = {
        TextButton(onClick = { showAddRuleDialog = false }) { Text("Cancel") }
      },
    )
  }

  upiFallbackTransfer?.let { (transfer, receiver) ->
    val upiId = receiver.upiId.ifBlank { "roomie.flat@okaxis" }
    AlertDialog(
      onDismissRequest = { upiFallbackTransfer = null },
      icon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
      title = { Text("Settle ₹${formatInr(transfer.amountInr)} via UPI") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("No UPI app is installed on this device (common on Android emulators). Copy ${receiver.firstName}'s UPI ID below to pay from any phone:")
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "$upiId  (₹${formatInr(transfer.amountInr)})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      },
      confirmButton = {
        RoomiePrimaryButton(
          text = "Copy UPI & Mark Settled",
          onClick = {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText("UPI ID", upiId))
            upiFallbackTransfer = null
            scope.launch { repository.settleAllBetween(myFlat.id, transfer.fromUserId, transfer.toUserId) }
          },
        )
      },
      dismissButton = {
        TextButton(onClick = { upiFallbackTransfer = null }) { Text("Close") }
      },
    )
  }
}

@Composable
private fun ObsidianFlatHeroCard(
  flat: FlatGroup,
  members: List<UserProfile>,
  myId: String,
  myNet: Double,
  totalSpend: Double,
  copiedJoinCode: Boolean,
  onCopyCode: () -> Unit,
  onAddExpense: () -> Unit,
) {
  val extended = RoomieTheme.extendedColors
  val (balanceLabel, balanceAmount, balanceTint) = when {
    myNet > 0.5 -> Triple("YOU ARE OWED", "₹${formatInr(myNet)}", Color(0xFF6EE7B7))
    myNet < -0.5 -> Triple("YOU OWE", "₹${formatInr(abs(myNet))}", Color(0xFFFF967D))
    else -> Triple("FLAT BALANCE", "All Settled", Color(0xFF6EE7B7))
  }

  Surface(
    shape = RoundedCornerShape(28.dp),
    color = extended.obsidianSurface,
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
    modifier = Modifier
      .fillMaxWidth()
      .shadow(
        elevation = 12.dp,
        shape = RoundedCornerShape(28.dp),
        ambientColor = Color.Black.copy(alpha = 0.30f),
      ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .drawWithCache {
          val emeraldGlow = Brush.radialGradient(
            colors = listOf(Color(0x380B6E5B), Color.Transparent),
            center = Offset(size.width * 0.92f, size.height * 0.12f),
            radius = size.width * 0.75f,
          )
          val coralGlow = Brush.radialGradient(
            colors = listOf(Color(0x28E04A2B), Color.Transparent),
            center = Offset(size.width * 0.08f, size.height * 0.95f),
            radius = size.width * 0.65f,
          )
          onDrawBehind {
            drawRect(emeraldGlow)
            drawRect(coralGlow)
          }
        }
        .padding(20.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Header Row: Flat Identity + Copyable Join Code Pill
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = flat.name,
              style = MaterialTheme.typography.titleLarge,
              color = extended.obsidianInk,
              fontWeight = FontWeight.ExtraBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${flat.locality} · ₹${flat.monthlyRent}/mo",
              style = MaterialTheme.typography.bodySmall,
              color = extended.obsidianMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            color = Color.White.copy(alpha = 0.10f),
            contentColor = Color.White,
            shape = CircleShape,
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.18f)),
            modifier = Modifier
              .clip(CircleShape)
              .roomieBouncyClick(role = Role.Button, onClick = onCopyCode),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = if (copiedJoinCode) "Copied!" else flat.joinCode,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
              )
              Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy join code", modifier = Modifier.size(13.dp))
            }
          }
        }

        // Fintech Balance Metric Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = balanceLabel,
              style = MaterialTheme.typography.labelSmall,
              color = extended.obsidianMuted,
              letterSpacing = 1.sp,
            )
            Text(
              text = balanceAmount,
              style = MaterialTheme.typography.displaySmall,
              fontSize = 31.sp,
              color = balanceTint,
              fontWeight = FontWeight.ExtraBold,
            )
          }
          Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "TOTAL SPEND",
              style = MaterialTheme.typography.labelSmall,
              color = extended.obsidianMuted,
              letterSpacing = 0.8.sp,
            )
            Text(
              text = "₹${formatInr(totalSpend)}",
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        // Footer: Member Avatar Stack + Inline Add Expense CTA
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(modifier = Modifier.width((26 * members.size + 14).dp).height(34.dp)) {
              members.forEachIndexed { idx, member ->
                RoomiePhoto(
                  uri = member.photoUrls.firstOrNull(),
                  label = member.fullName,
                  modifier = Modifier
                    .offset(x = (idx * 22).dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(2.dp, extended.obsidianSurface, CircleShape),
                )
              }
            }
            Text(
              text = "${members.size} flatmates",
              style = MaterialTheme.typography.labelSmall,
              color = extended.obsidianMuted,
            )
          }

          Surface(
            color = extended.coralAccent,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
              .clip(CircleShape)
              .roomieBouncyClick(role = Role.Button, onClick = onAddExpense),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Text("Add Expense", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

/**
 * Interactive Category Spending Donut Chart built cleanly with Modifier.drawWithCache.
 */
@Composable
private fun SpendingDonutCard(
  expenses: List<FlatExpense>,
  totalSpend: Double,
) {
  val slices = remember(expenses, totalSpend) {
    if (totalSpend <= 0.0) return@remember emptyList()
    expenses
      .groupBy { it.category }
      .map { (cat, list) ->
        val amt = list.sumOf { it.amountInr }
        Triple(cat, amt, (amt / totalSpend).toFloat())
      }
      .sortedByDescending { it.second }
  }

  DoubleBezelCard(innerPadding = PaddingValues(16.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text("Monthly Spend Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Box(
          modifier = Modifier
            .size(106.dp)
            .drawWithCache {
              val strokePx = 13.dp.toPx()
              val inset = strokePx / 2f + 2.dp.toPx()
              val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
              val topLeft = Offset(inset, inset)
              val stroke = Stroke(width = strokePx, cap = StrokeCap.Butt)
              onDrawBehind {
                var startAngle = -90f
                val gap = if (slices.size > 1) 4f else 0f
                slices.forEach { (cat, _, fraction) ->
                  val sweep = (fraction * 360f - gap).coerceAtLeast(4f)
                  drawArc(
                    color = categoryColor(cat),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = stroke,
                  )
                  startAngle += fraction * 360f
                }
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "${slices.size}",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = "categories",
              fontSize = 10.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          slices.take(4).forEach { (cat, amt, frac) ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(categoryColor(cat)),
                )
                Text(
                  text = cat.label,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Medium,
                  maxLines = 1,
                )
              }
              Text(
                text = "₹${formatInr(amt)} (${(frac * 100f).roundToInt()}%)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}

private fun categoryColor(cat: ExpenseCategory): Color = when (cat) {
  ExpenseCategory.RENT -> Color(0xFFD94426)
  ExpenseCategory.MAID_COOK -> Color(0xFF0B6E5B)
  ExpenseCategory.WIFI -> Color(0xFF2563EB)
  ExpenseCategory.ELECTRICITY -> Color(0xFFD97706)
  ExpenseCategory.GROCERIES -> Color(0xFF7C3AED)
  ExpenseCategory.WATER -> Color(0xFF0891B2)
  ExpenseCategory.MAINTENANCE -> Color(0xFF6B7280)
  ExpenseCategory.OTHER -> Color(0xFFDB2777)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlatSetupOnboardingState(
  me: UserProfile,
  contentPadding: PaddingValues,
  onCreateFlat: (String, String, String, Int) -> Unit,
  onJoinCode: (String, (String) -> Unit) -> Unit,
  modifier: Modifier = Modifier,
) {
  var joinCode by rememberSaveable { mutableStateOf("RM4K9A") }
  var joinError by rememberSaveable { mutableStateOf<String?>(null) }
  var flatName by rememberSaveable { mutableStateOf("${me.firstName}'s Flat") }
  var flatCity by rememberSaveable { mutableStateOf(me.city) }
  var flatRent by rememberSaveable { mutableStateOf("24000") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(contentPadding)
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    DoubleBezelCard(innerPadding = PaddingValues(18.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Join Existing Flat OS", style = MaterialTheme.typography.titleLarge)
        Text(
          "Enter your flatmate's 6-character code (Demo flat code: RM4K9A).",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = joinCode,
          onValueChange = { joinCode = it.uppercase(); joinError = null },
          label = { Text("Flat Join Code") },
          singleLine = true,
          shape = RoundedCornerShape(15.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        if (joinError != null) {
          Text(joinError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        RoomiePrimaryButton(
          text = "Join Flat OS",
          onClick = { onJoinCode(joinCode) { joinError = it } },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }

    DoubleBezelCard(innerPadding = PaddingValues(18.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Or Create a New Flat", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(
          value = flatName,
          onValueChange = { flatName = it },
          label = { Text("Flat Name") },
          singleLine = true,
          shape = RoundedCornerShape(15.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          RoomieCatalog.cities.forEach { c ->
            FilterChip(selected = flatCity == c, onClick = { flatCity = c }, label = { Text(c) })
          }
        }
        OutlinedTextField(
          value = flatRent,
          onValueChange = { flatRent = it.filter(Char::isDigit) },
          label = { Text("Total Monthly Flat Rent (₹)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          shape = RoundedCornerShape(15.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(
          onClick = {
            val loc = RoomieCatalog.localitiesByCity[flatCity]?.firstOrNull() ?: flatCity
            onCreateFlat(flatName.ifBlank { "My Flat" }, flatCity, loc, flatRent.toIntOrNull() ?: 20000)
          },
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
          Text("Create New Flat Workspace", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddExpenseSheetContent(
  members: List<UserProfile>,
  currentUserId: String,
  onSave: (String, ExpenseCategory, Double, String, List<ExpenseSplit>) -> Unit,
) {
  var title by rememberSaveable { mutableStateOf("") }
  var amountText by rememberSaveable { mutableStateOf("") }
  var category by rememberSaveable { mutableStateOf(ExpenseCategory.ELECTRICITY) }
  var paidById by rememberSaveable { mutableStateOf(currentUserId) }
  var customSplit by rememberSaveable { mutableStateOf(false) }
  val customAmounts = remember(members) { mutableStateMapOf<String, String>() }
  var error by rememberSaveable { mutableStateOf<String?>(null) }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 20.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text("Add Shared Flat Expense", style = MaterialTheme.typography.headlineSmall)

    OutlinedTextField(
      value = title,
      onValueChange = { title = it; error = null },
      label = { Text("Expense Title") },
      placeholder = { Text("e.g., KSEB Electricity Bill / Groceries") },
      singleLine = true,
      shape = RoundedCornerShape(15.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    OutlinedTextField(
      value = amountText,
      onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null },
      label = { Text("Total Amount (₹)") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
      singleLine = true,
      shape = RoundedCornerShape(15.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    Text("Category", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      ExpenseCategory.entries.forEach { cat ->
        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
      }
    }

    Text("Paid By", style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      members.forEach { m ->
        FilterChip(
          selected = paidById == m.id,
          onClick = { paidById = m.id },
          label = { Text(if (m.id == currentUserId) "You" else m.firstName) },
        )
      }
    }

    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
      SegmentedButton(
        selected = !customSplit,
        onClick = { customSplit = false },
        shape = SegmentedButtonDefaults.itemShape(0, 2),
      ) { Text("Equal Split") }
      SegmentedButton(
        selected = customSplit,
        onClick = { customSplit = true },
        shape = SegmentedButtonDefaults.itemShape(1, 2),
      ) { Text("Custom Amounts") }
    }

    if (customSplit) {
      members.forEach { m ->
        OutlinedTextField(
          value = customAmounts[m.id] ?: "",
          onValueChange = { customAmounts[m.id] = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null },
          label = { Text("${if (m.id == currentUserId) "Your" else "${m.firstName}'s"} Share (₹)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          shape = RoundedCornerShape(15.dp),
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }

    if (error != null) {
      Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }

    RoomiePrimaryButton(
      text = "Save Expense & Recalculate",
      onClick = {
        val total = amountText.toDoubleOrNull() ?: 0.0
        if (title.isBlank() || total <= 0.0) {
          error = "Enter a valid title and amount greater than ₹0."
          return@RoomiePrimaryButton
        }
        val splits = if (!customSplit) {
          val map = ExpenseSplitCalculator.equalSplits(members.map { it.id }, total)
          members.map { m -> ExpenseSplit(m.id, map[m.id] ?: 0.0) }
        } else {
          val parsed = members.map { m -> ExpenseSplit(m.id, customAmounts[m.id]?.toDoubleOrNull() ?: 0.0) }
          val sum = parsed.sumOf { it.shareInr }
          if (abs(sum - total) > 1.0) {
            error = "Custom shares (₹${formatInr(sum)}) must add up to ₹${formatInr(total)}."
            return@RoomiePrimaryButton
          }
          parsed
        }
        onSave(title.trim(), category, total, paidById, splits)
      },
      modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(10.dp))
  }
}

private fun formatInr(amount: Double): String {
  return if (amount % 1.0 == 0.0) {
    String.format(Locale.US, "%,.0f", amount)
  } else {
    String.format(Locale.US, "%,.2f", amount)
  }
}
