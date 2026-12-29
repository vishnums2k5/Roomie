package com.roomie.app.domain.engine

import androidx.compose.runtime.Immutable
import com.roomie.app.domain.model.FlatExpense
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToLong

@Immutable
data class SettlementTransfer(
  val fromUserId: String,
  val toUserId: String,
  val amountInr: Double,
)

@Immutable
data class ExpenseLedgerSummary(
  val totalSpendInr: Double,
  val netBalanceByUser: Map<String, Double>,
  val settlements: List<SettlementTransfer>,
)

/**
 * Pure Kotlin expense ledger & greedy minimum-cash-flow debt simplifier.
 * Positive net balance = user is owed money. Negative net balance = user owes money.
 */
object ExpenseSplitCalculator {

  fun summarize(memberIds: List<String>, expenses: List<FlatExpense>): ExpenseLedgerSummary {
    val netPaise = memberIds.associateWith { 0L }.toMutableMap()
    var totalSpend = 0.0

    for (expense in expenses) {
      totalSpend += expense.amountInr
      for (split in expense.splits) {
        if (split.isSettled || split.userId == expense.paidByUserId) continue
        val sharePaise = (split.shareInr * 100.0).roundToLong()
        if (sharePaise <= 0L) continue
        netPaise[expense.paidByUserId] = (netPaise[expense.paidByUserId] ?: 0L) + sharePaise
        netPaise[split.userId] = (netPaise[split.userId] ?: 0L) - sharePaise
      }
    }

    val creditors = netPaise
      .filter { it.value > 0L }
      .map { it.key to it.value }
      .sortedByDescending { it.second }
      .toMutableList()

    val debtors = netPaise
      .filter { it.value < 0L }
      .map { it.key to abs(it.value) }
      .sortedByDescending { it.second }
      .toMutableList()

    val settlements = mutableListOf<SettlementTransfer>()
    var cIdx = 0
    var dIdx = 0
    while (cIdx < creditors.size && dIdx < debtors.size) {
      val (creditorId, creditAmt) = creditors[cIdx]
      val (debtorId, debtAmt) = debtors[dIdx]
      val transferPaise = min(creditAmt, debtAmt)
      if (transferPaise > 0L) {
        settlements += SettlementTransfer(
          fromUserId = debtorId,
          toUserId = creditorId,
          amountInr = transferPaise / 100.0,
        )
      }
      val remCredit = creditAmt - transferPaise
      val remDebt = debtAmt - transferPaise
      if (remCredit == 0L) cIdx++ else creditors[cIdx] = creditorId to remCredit
      if (remDebt == 0L) dIdx++ else debtors[dIdx] = debtorId to remDebt
    }

    return ExpenseLedgerSummary(
      totalSpendInr = totalSpend,
      netBalanceByUser = netPaise.mapValues { it.value / 100.0 },
      settlements = settlements,
    )
  }

  fun equalSplits(memberIds: List<String>, totalInr: Double): Map<String, Double> {
    if (memberIds.isEmpty()) return emptyMap()
    val totalPaise = (totalInr * 100.0).roundToLong()
    val base = totalPaise / memberIds.size
    var remainder = (totalPaise % memberIds.size).toInt()
    return memberIds.associateWith {
      val extra = if (remainder > 0) {
        remainder -= 1
        1L
      } else {
        0L
      }
      (base + extra) / 100.0
    }
  }
}
