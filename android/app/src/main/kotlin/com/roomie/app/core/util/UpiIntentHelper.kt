package com.roomie.app.core.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.Locale

object UpiIntentHelper {

  fun buildUpiUri(
    receiverUpiId: String,
    receiverName: String,
    amountInr: Double,
    note: String = "Roomie Flat Split",
  ): Uri {
    val cleanUpi = receiverUpiId.ifBlank { "roomie.flat@okaxis" }
    val formattedAmount = String.format(Locale.US, "%.2f", amountInr)
    return Uri.Builder()
      .scheme("upi")
      .authority("pay")
      .appendQueryParameter("pa", cleanUpi)
      .appendQueryParameter("pn", receiverName)
      .appendQueryParameter("am", formattedAmount)
      .appendQueryParameter("cu", "INR")
      .appendQueryParameter("tn", note)
      .build()
  }

  /**
   * Attempts to launch any installed UPI payment app (GPay, PhonePe, Paytm, BHIM).
   * Explicitly queries for UPI handlers before launching so devices without UPI apps
   * (such as emulators) cleanly display Roomie's Material 3 fallback dialog instead of a dead chooser.
   */
  fun launchUpiPayment(
    context: Context,
    receiverUpiId: String,
    receiverName: String,
    amountInr: Double,
    note: String = "Roomie Flat Split",
  ): Boolean {
    val uri = buildUpiUri(receiverUpiId, receiverName, amountInr, note)
    val intent = Intent(Intent.ACTION_VIEW, uri)
    val handlers = context.packageManager.queryIntentActivities(intent, 0)
    if (handlers.isEmpty()) return false
    return try {
      context.startActivity(Intent.createChooser(intent, "Pay ₹${String.format(Locale.US, "%.0f", amountInr)} via UPI"))
      true
    } catch (_: ActivityNotFoundException) {
      false
    }
  }
}
