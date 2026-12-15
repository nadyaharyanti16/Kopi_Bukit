package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screen.HomeScreen
import com.example.ui.theme.KopiBukitTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Pengujian Robolectric untuk memastikan nama aplikasi dan alur tambah ke keranjang berjalan benar. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun namaAplikasi_adalahKopiBukit() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Kopi Bukit", appName)
  }

  @Test
  fun tekanTambah_menaikkanKeranjangDanMenampilkanSnackbar() {
    composeTestRule.setContent {
      KopiBukitTheme {
        HomeScreen()
      }
    }

    composeTestRule.onNodeWithText("Keranjang (0)").assertIsDisplayed()
    composeTestRule.onNodeWithTag("add_button_1").performClick()

    composeTestRule.onNodeWithText("Keranjang (1)").assertIsDisplayed()
    composeTestRule.onNodeWithText("Robusta Sangrai Biji 250 g masuk keranjang").assertIsDisplayed()
  }
}
