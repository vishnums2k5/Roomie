package com.roomie.app.domain.engine

import com.roomie.app.domain.model.ExpenseCategory
import com.roomie.app.domain.model.ExpenseSplit
import com.roomie.app.domain.model.FlatExpense
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainEnginesTest {

  @Test
  fun scamDetectorCatchesTokenAdvanceAndUpiRequests() {
    assertTrue(ScamKeywordDetector.containsScamTrigger("Please pay token amount of 2000 first"))
    assertTrue(ScamKeywordDetector.containsScamTrigger("Send advance via GPay to hold the room"))
    assertTrue(ScamKeywordDetector.containsScamTrigger("Share UPI payment for visiting pass"))
    assertTrue(ScamKeywordDetector.containsScamTrigger("Pay booking amount before flat visit"))
  }

  @Test
  fun scamDetectorAllowsNormalRoommateMessages() {
    assertFalse(ScamKeywordDetector.containsScamTrigger("Let's meet Saturday at 11 AM near Infopark gate"))
    assertFalse(ScamKeywordDetector.containsScamTrigger("Rent is 9500 per month with Wi-Fi and maid"))
    assertFalse(ScamKeywordDetector.containsScamTrigger(""))
  }

  @Test
  fun expenseCalculatorSimplifiesThreeWayDebtsAccurately() {
    val members = listOf("ananya", "sneha", "meera")
    val expenses = listOf(
      // Sneha paid ₹9,000 rent -> Ananya owes 3000, Meera owes 3000
      FlatExpense(
        id = "e1",
        flatId = "f1",
        title = "Rent",
        category = ExpenseCategory.RENT,
        amountInr = 9000.0,
        paidByUserId = "sneha",
        splits = listOf(
          ExpenseSplit("ananya", 3000.0),
          ExpenseSplit("sneha", 3000.0, isSettled = true),
          ExpenseSplit("meera", 3000.0),
        ),
      ),
      // Meera paid ₹3,000 maid -> Ananya owes 1000, Sneha owes 1000
      FlatExpense(
        id = "e2",
        flatId = "f1",
        title = "Maid",
        category = ExpenseCategory.MAID_COOK,
        amountInr = 3000.0,
        paidByUserId = "meera",
        splits = listOf(
          ExpenseSplit("ananya", 1000.0),
          ExpenseSplit("sneha", 1000.0),
          ExpenseSplit("meera", 1000.0, isSettled = true),
        ),
      ),
    )

    // Net balances:
    // Sneha: +6000 - 1000 = +5000
    // Meera: -3000 + 2000 = -1000
    // Ananya: -3000 - 1000 = -4000
    // Minimal transfers: Ananya -> Sneha ₹4000, Meera -> Sneha ₹1000
    val summary = ExpenseSplitCalculator.summarize(members, expenses)
    assertEquals(12000.0, summary.totalSpendInr, 0.01)
    assertEquals(5000.0, summary.netBalanceByUser["sneha"]!!, 0.01)
    assertEquals(-4000.0, summary.netBalanceByUser["ananya"]!!, 0.01)
    assertEquals(-1000.0, summary.netBalanceByUser["meera"]!!, 0.01)
    assertEquals(2, summary.settlements.size)
    assertEquals(SettlementTransfer("ananya", "sneha", 4000.0), summary.settlements[0])
    assertEquals(SettlementTransfer("meera", "sneha", 1000.0), summary.settlements[1])
  }

  @Test
  fun equalSplitsPreserveExactTotalWithOddRupee() {
    val splits = ExpenseSplitCalculator.equalSplits(listOf("a", "b", "c"), 100.0)
    assertEquals(100.0, splits.values.sum(), 0.001)
    assertEquals(33.34, splits["a"]!!, 0.001)
    assertEquals(33.33, splits["b"]!!, 0.001)
    assertEquals(33.33, splits["c"]!!, 0.001)
  }
}
