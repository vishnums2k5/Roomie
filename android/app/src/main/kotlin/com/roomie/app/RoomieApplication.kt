package com.roomie.app

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.memory.MemoryCache
import com.roomie.app.core.media.RoomiePhotoCatalog
import com.roomie.app.core.util.RoomieNotificationHelper
import com.roomie.app.di.RoomieAppContainer

class RoomieApplication : Application(), SingletonImageLoader.Factory {
  lateinit var container: RoomieAppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = RoomieAppContainer(this)
    RoomieNotificationHelper.registerChannels(this)
    RoomiePhotoCatalog.prewarmInitialAssets(this)
  }

  override fun newImageLoader(context: PlatformContext): ImageLoader =
    ImageLoader.Builder(context)
      .memoryCache {
        MemoryCache.Builder()
          .maxSizePercent(context, 0.25)
          .build()
      }
      .build()
}
