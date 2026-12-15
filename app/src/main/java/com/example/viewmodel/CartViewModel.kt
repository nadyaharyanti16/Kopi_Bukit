package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import com.example.model.Cart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel yang mengelola state keranjang belanja [Cart] dan menyimpannya
 * secara otomatis ke [SharedPreferences] agar tetap bertahan saat layar diputar
 * maupun saat aplikasi ditutup dan dibuka kembali.
 */
class CartViewModel(application: Application) : AndroidViewModel(application) {

  private val preferences: SharedPreferences =
    application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  // Muat isi keranjang tersimpan saat ViewModel pertama kali dibuat
  private val _cart =
    MutableStateFlow(
      Cart.decode(preferences.getString(KEY_CART_DATA, null)),
    )

  /** Aliran state keranjang belanja yang diamati oleh UI Compose. */
  val cart: StateFlow<Cart> = _cart.asStateFlow()

  /** Menambahkan 1 unit produk ke keranjang dan menyimpan perubahan. */
  fun addProduct(productId: Int) {
    perbaruiKeranjang { it.add(productId) }
  }

  /** Menambah 1 unit item yang ada di keranjang dan menyimpan perubahan. */
  fun incrementProduct(productId: Int) {
    perbaruiKeranjang { it.increment(productId) }
  }

  /** Mengurangi 1 unit item (atau menghapus jika 0) dan menyimpan perubahan. */
  fun decrementProduct(productId: Int) {
    perbaruiKeranjang { it.decrement(productId) }
  }

  /** Mengosongkan seluruh isi keranjang dan memperbarui penyimpanan lokal. */
  fun clearCart() {
    perbaruiKeranjang { it.clear() }
  }

  private fun perbaruiKeranjang(transform: (Cart) -> Cart) {
    val keranjangBaru = transform(_cart.value)
    _cart.value = keranjangBaru
    preferences.edit().putString(KEY_CART_DATA, keranjangBaru.encode()).apply()
  }

  private companion object {
    const val PREFS_NAME = "kopi_bukit_cart_prefs"
    const val KEY_CART_DATA = "cart_encoded_state"
  }
}
