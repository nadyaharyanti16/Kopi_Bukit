package com.example.data

import com.example.model.Category
import com.example.model.Product

/**
 * Sumber data lokal berisi daftar produk UMKM Kopi Bukit khas Lampung.
 * Seluruh data tersimpan di memori tanpa membutuhkan koneksi internet atau backend.
 */
object ProductData {

  /** Daftar lengkap produk kopi, camilan, dan peralatan seduh khas Lampung. */
  val products: List<Product> =
    listOf(
      Product(
        id = 1,
        name = "Robusta Sangrai Biji 250 g",
        category = Category.KOPI,
        price = 48000,
        emoji = "🫘",
        description =
          "Biji kopi robusta lereng Lampung sangrai medium beraroma harum dan mantap.",
      ),
      Product(
        id = 2,
        name = "Robusta Bubuk Halus 250 g",
        category = Category.KOPI,
        price = 45000,
        emoji = "☕",
        description =
          "Bubuk robusta gilingan halus siap seduh tubruk dengan rasa pekat cokelat.",
      ),
      Product(
        id = 3,
        name = "Kopi Gula Aren Sachet (isi 10)",
        category = Category.KOPI,
        price = 32000,
        emoji = "🍯",
        description =
          "Paduan kopi robusta Lampung dan gula aren asli dalam sepuluh sachet praktis.",
      ),
      Product(
        id = 4,
        name = "Keripik Pisang Cokelat 200 g",
        category = Category.CAMILAN,
        price = 22000,
        emoji = "🍌",
        description =
          "Keripik pisang kepok Lampung renyah berbalut cokelat manis yang legit.",
      ),
      Product(
        id = 5,
        name = "Kemplang Panggang 150 g",
        category = Category.CAMILAN,
        price = 18000,
        emoji = "🍘",
        description =
          "Kerupuk ikan tenggiri panggang khas pesisir Lampung yang gurih dan renyah.",
      ),
      Product(
        id = 6,
        name = "Keripik Tempe Pedas 180 g",
        category = Category.CAMILAN,
        price = 20000,
        emoji = "🌶️",
        description =
          "Tempe goreng tipis garing dengan bumbu cabai dan daun jeruk pedas gurih.",
      ),
      Product(
        id = 7,
        name = "Gelas Keramik Bukit",
        category = Category.PERALATAN,
        price = 35000,
        emoji = "🍵",
        description =
          "Gelas keramik tebal buatan pengrajin lokal agar kopi tetap hangat lebih lama.",
      ),
      Product(
        id = 8,
        name = "Saringan Kopi Tubruk",
        category = Category.PERALATAN,
        price = 28000,
        emoji = "🫖",
        description =
          "Saringan baja halus praktis untuk menyaring ampas kopi tubruk hingga bersih.",
      ),
    )
}
