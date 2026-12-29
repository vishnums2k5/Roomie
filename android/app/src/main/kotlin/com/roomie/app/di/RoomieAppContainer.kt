package com.roomie.app.di

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.roomie.app.data.local.RoomieLocalDatabase
import com.roomie.app.data.repository.LocalRoomieRepository
import com.roomie.app.domain.repository.RoomieRepository

class RoomieAppContainer(context: Context) {
  private val localDb = RoomieLocalDatabase(context.applicationContext)
  val repository: RoomieRepository = LocalRoomieRepository(localDb)
}

val LocalRoomieContainer = staticCompositionLocalOf<RoomieAppContainer> {
  error("RoomieAppContainer not provided")
}
