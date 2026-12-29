package com.roomie.app.feature.dashboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.roomie.app.core.components.LifestyleTagChip
import com.roomie.app.core.components.RoomiePhoto
import com.roomie.app.core.components.RoomiePrimaryButton
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.core.util.UpiIntentHelper
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.domain.engine.ExpenseSplitCalculator
import com.roomie.app.domain.engine.SettlementTransfer
import com.roomie.app.domain.model.ExpenseCategory
import com.roomie.app.domain.model.ExpenseSplit
import com.roomie.app.domain.model.FlatGroup
import com.roomie.app.domain.model.RoomieAppState
import com.roomie.app.domain.model.RoomieCatalog
import com.roomie.app.domain.model.UserProfile
import java.util.Locale
import kotlin.math.abs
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

  val myFlat = remember(appState.flatGroups, me.id) {
    appState.flatGroups.firstOrNull { me.id in it.memberIds }
  }

  if (myFlat == null) {
    FlatSetupOnboardingState(
      me = me,
      contentPadding = contentPadding,
      onCreateFlat = { name, city, locality, rent ->
        scope.launch {
          repository.createFlatGroup(name, city, locality, rent, emptyList())
        }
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

  var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Expenses, 1 = House Rules, 2 = Move-In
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

  val extended = RoomieTheme.extendedColors
  val myNet = ledger.netBalanceByUser[me.id] ?: 0.0

  Box(
    modifier = modifier
      .fillMaxSize()
      .padding(
        top = contentPadding.calculateTopPadding(),
        bottom = contentPadding.calculateBottomPadding(),
      ),
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Active Flat Workspace Header Card
      item {
        Card(
          modifier = Modifier.fillMaxWidth(),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
          shape = RoundedCornerShape(24.dp),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(myFlat.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                  text = "${myFlat.locality}, ${myFlat.city} · Rent ₹${myFlat.monthlyRent}/mo",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
              }
              Surface(
                onClick = {
                  val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                  cb?.setPrimaryClip(ClipData.newPlainText("Roomie Join Code", myFlat.joinCode))
                  copiedJoinCode = true
                },
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = CircleShape,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = if (copiedJoinCode) "Copied!" else myFlat.joinCode,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy join code", modifier = Modifier.size(14.dp))
                }
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              members.forEach { member ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                  RoomiePhoto(
                    uri = member.photoUrls.firstOrNull(),
                    label = member.fullName,
                    modifier = Modifier.size(28.dp).clip(CircleShape),
                  )
                  Text(
                    text = if (member.id == me.id) "You" else member.firstName,
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
              }
            }
          }
        }
      }

      // Sub-tab Switcher
      item {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          listOf("Expenses", "House Rules", "Move-In").forEachIndexed { idx, label ->
            SegmentedButton(
              selected = subTab == idx,
              onClick = { subTab = idx },
              shape = SegmentedButtonDefaults.itemShape(idx, 3),
            ) {
              Text(label, maxLines = 1)
            }
          }
        }
      }

      when (subTab) {
        0 -> {
          // Net Balance Banner
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
              shape = RoundedCornerShape(22.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text("Your Net Balance", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  val (balanceText, color) = when {
                    myNet > 0.5 -> "Owed ₹${formatInr(myNet)}" to extended.onMatchHighContainer
                    myNet < -0.5 -> "You owe ₹${formatInr(abs(myNet))}" to MaterialTheme.colorScheme.error
                    else -> "All Settled Up!" to MaterialTheme.colorScheme.secondary
                  }
                  Text(balanceText, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text("Total Flat Spend", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text("₹${formatInr(ledger.totalSpendInr)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
              }
            }
          }

          // Simplified Debt Transfers with 1-Tap UPI Pay
          item {
            Text(
              text = "Simplified Settlements (${ledger.settlements.size})",
              style = MaterialTheme.typography.titleMedium,
            )
          }

          if (ledger.settlements.isEmpty()) {
            item {
              Surface(
                color = extended.matchHighContainer,
                contentColor = extended.onMatchHighContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                  Text("Everyone in ${myFlat.name} is completely settled up!", style = MaterialTheme.typography.titleSmall)
                }
              }
            }
          } else {
            items(ledger.settlements, key = { "${it.fromUserId}_${it.toUserId}" }) { transfer ->
              val fromUser = usersById[transfer.fromUserId]
              val toUser = usersById[transfer.toUserId]
              val involvesMe = transfer.fromUserId == me.id || transfer.toUserId == me.id

              Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "${if (fromUser?.id == me.id) "You" else fromUser?.firstName ?: "Member"} → ${if (toUser?.id == me.id) "You" else toUser?.firstName ?: "Member"}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                      )
                      Text(
                        text = "UPI: ${toUser?.upiId?.ifBlank { "roomie.flat@okaxis" } ?: "roomie.flat@okaxis"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Text(
                      text = "₹${formatInr(transfer.amountInr)}",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.primary,
                      fontWeight = FontWeight.Bold,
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
                          modifier = Modifier.weight(1.1f),
                        )
                      }
                      OutlinedButton(
                        onClick = {
                          scope.launch {
                            repository.settleAllBetween(myFlat.id, transfer.fromUserId, transfer.toUserId)
                          }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(50.dp),
                      ) {
                        Text("Mark Settled")
                      }
                    }
                  }
                }
              }
            }
          }

          // Expense History
          item {
            Text("Shared Expense History (${flatExpenses.size})", style = MaterialTheme.typography.titleMedium)
          }

          items(flatExpenses, key = { it.id }) { exp ->
            val payer = usersById[exp.paidByUserId]
            val allSettled = exp.splits.all { it.isSettled }
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(42.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(exp.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                      text = "${exp.category.label} · Paid by ${if (payer?.id == me.id) "You" else payer?.firstName ?: "Member"}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text("₹${formatInr(exp.amountInr)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  Text(
                    text = if (allSettled) "Settled" else "Split ${exp.splits.size} ways",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (allSettled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        1 -> {
          // House Rules Agreement Checklist
          val unanimous = flatRules.count { rule -> myFlat.memberIds.all { it in rule.agreedUserIds } }
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
              shape = RoundedCornerShape(20.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text("Shared House Rules", style = MaterialTheme.typography.titleMedium)
                  Text("$unanimous of ${flatRules.size} rules agreed by everyone", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { showAddRuleDialog = true }, shape = RoundedCornerShape(12.dp)) {
                  Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Rule")
                }
              }
            }
          }

          items(flatRules, key = { it.id }) { rule ->
            val iAgreed = me.id in rule.agreedUserIds
            val allAgreed = myFlat.memberIds.all { it in rule.agreedUserIds }
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, if (allAgreed) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(rule.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                  LifestyleTagChip(
                    label = if (allAgreed) "All Agreed" else "${rule.agreedUserIds.size}/${myFlat.memberIds.size} Agreed",
                    emphasized = allAgreed,
                  )
                }
                Text(rule.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = rule.agreedUserIds.mapNotNull { id -> usersById[id]?.firstName }.joinToString(", ").ifBlank { "No sign-offs yet" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  FilterChip(
                    selected = iAgreed,
                    onClick = { scope.launch { repository.toggleHouseRuleAgreement(rule.id) } },
                    label = { Text(if (iAgreed) "You Agreed" else "Tap to Agree") },
                  )
                }
              }
            }
          }
        }

        else -> {
          // Move-In Checklist & Deposit Protection Vault
          val doneCount = flatMoveIn.count { it.isCompleted }
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
              shape = RoundedCornerShape(20.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                  Text("Move-In Readiness", style = MaterialTheme.typography.titleMedium)
                  Text("$doneCount / ${flatMoveIn.size} Done", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                }
                LinearProgressIndicator(
                  progress = { if (flatMoveIn.isEmpty()) 0f else doneCount.toFloat() / flatMoveIn.size.toFloat() },
                  modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
            }
          }

          items(flatMoveIn, key = { it.id }) { item ->
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
              shape = RoundedCornerShape(18.dp),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                  Checkbox(
                    checked = item.isCompleted,
                    onCheckedChange = { scope.launch { repository.toggleMoveInItem(item.id) } },
                  )
                  Column(modifier = Modifier.weight(1f).padding(top = 10.dp)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
                Row(
                  modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  if (!item.externalLink.isNullOrBlank()) {
                    OutlinedButton(
                      onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.externalLink)))
                      },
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

    if (subTab == 0) {
      ExtendedFloatingActionButton(
        onClick = { showAddExpenseSheet = true },
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text("Add Expense") },
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(16.dp),
      )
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
          scope.launch {
            repository.addExpense(myFlat.id, title, category, amount, paidBy, splits)
          }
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

  // Graceful UPI Fallback Dialog (ideal on emulators without GPay/PhonePe installed)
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
            scope.launch {
              repository.settleAllBetween(myFlat.id, transfer.fromUserId, transfer.toUserId)
            }
          },
        )
      },
      dismissButton = {
        TextButton(onClick = { upiFallbackTransfer = null }) { Text("Close") }
      },
    )
  }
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
    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Join Existing Flat Workspace", style = MaterialTheme.typography.titleMedium)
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
          shape = RoundedCornerShape(14.dp),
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

    Card(
      modifier = Modifier.fillMaxWidth(),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Or Create a New Flat", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
          value = flatName,
          onValueChange = { flatName = it },
          label = { Text("Flat Name") },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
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
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedButton(
          onClick = {
            val loc = RoomieCatalog.localitiesByCity[flatCity]?.firstOrNull() ?: flatCity
            onCreateFlat(flatName.ifBlank { "My Flat" }, flatCity, loc, flatRent.toIntOrNull() ?: 20000)
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp),
        ) {
          Text("Create New Flat Workspace")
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
    Text("Add Shared Flat Expense", style = MaterialTheme.typography.titleLarge)

    OutlinedTextField(
      value = title,
      onValueChange = { title = it; error = null },
      label = { Text("Expense Title") },
      placeholder = { Text("e.g., KSEB Electricity Bill / Groceries") },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    )

    OutlinedTextField(
      value = amountText,
      onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null },
      label = { Text("Total Amount (₹)") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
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
          shape = RoundedCornerShape(14.dp),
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
