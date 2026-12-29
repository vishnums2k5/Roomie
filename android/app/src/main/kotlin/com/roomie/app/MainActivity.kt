package com.roomie.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roomie.app.core.theme.RoomieTheme
import com.roomie.app.di.LocalRoomieContainer
import com.roomie.app.navigation.RoomieRootShell

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      window.isNavigationBarContrastEnforced = false
    }

    val container = (application as RoomieApplication).container

    setContent {
      val appState by container.repository.state.collectAsStateWithLifecycle()
      val useDarkTheme = appState.darkModeOverride ?: isSystemInDarkTheme()

      CompositionLocalProvider(LocalRoomieContainer provides container) {
        RoomieTheme(darkTheme = useDarkTheme) {
          Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
          ) {
            RoomieRootShell()
          }
        }
      }
    }
  }
}
