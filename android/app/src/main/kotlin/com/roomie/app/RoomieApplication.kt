package com.roomie.app

import android.app.Application
import com.roomie.app.core.util.RoomieNotificationHelper
import com.roomie.app.di.RoomieAppContainer

class RoomieApplication : Application() {
  lateinit var container: RoomieAppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = RoomieAppContainer(this)
    RoomieNotificationHelper.registerChannels(this)
  }
}
