package com.roomie.app.core.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.roomie.app.R

object RoomieNotificationHelper {

  const val CHANNEL_MATCHES = "roomie_matches"
  const val CHANNEL_CHAT = "roomie_chat"
  const val CHANNEL_FLAT_OS = "roomie_flat_os"

  fun registerChannels(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channels = listOf(
      NotificationChannel(CHANNEL_MATCHES, "Roomie Matches", NotificationManager.IMPORTANCE_HIGH).apply {
        description = "Alerts when you get a mutual flatmate match or room request acceptance."
      },
      NotificationChannel(CHANNEL_CHAT, "Flatmate Messages & Visits", NotificationManager.IMPORTANCE_DEFAULT).apply {
        description = "Real-time chat messages and flat visit proposals."
      },
      NotificationChannel(CHANNEL_FLAT_OS, "Flat OS Expenses & Rules", NotificationManager.IMPORTANCE_DEFAULT).apply {
        description = "Shared rent/utility expense updates and house rule agreements."
      },
    )
    channels.forEach { manager.createNotificationChannel(it) }
  }

  fun notify(
    context: Context,
    channelId: String,
    title: String,
    message: String,
    notificationId: Int = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
  ) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
      if (!granted) return
    }
    val notification = NotificationCompat.Builder(context, channelId)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(message))
      .setAutoCancel(true)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .build()
    runCatching {
      NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
  }
}
