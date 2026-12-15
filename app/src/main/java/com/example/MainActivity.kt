package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.firebase.configureAppCheck
import com.example.ui.screen.AdminDescriptionScreen
import com.example.ui.screen.HomeScreen
import com.example.ui.theme.KopiBukitTheme

/**
 * Activity tunggal aplikasi katalog UMKM Kopi Bukit.
 * Mengonfigurasi Firebase App Check sebelum setContent, mengaktifkan edge-to-edge,
 * serta mengatur perpindahan antara layar katalog [HomeScreen] dan layar admin [AdminDescriptionScreen].
 */
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()
    setContent {
      KopiBukitTheme {
        var showAdminScreen by rememberSaveable { mutableStateOf(false) }

        if (showAdminScreen) {
          AdminDescriptionScreen(
            onBackClick = { showAdminScreen = false },
          )
        } else {
          HomeScreen(
            onOpenAdminClick = { showAdminScreen = true },
          )
        }
      }
    }
  }
}
