package com.example.model

/**
 * Kategori produk yang tersedia di toko UMKM Kopi Bukit.
 *
 * @property label Nama kategori dalam bahasa Indonesia untuk ditampilkan di UI.
 * @property emoji Ikon emoji pendukung untuk memperjelas kategori produk.
 */
enum class Category(
  val label: String,
  val emoji: String,
) {
  KOPI(label = "Kopi", emoji = "☕"),
  CAMILAN(label = "Camilan", emoji = "🍌"),
  PERALATAN(label = "Peralatan", emoji = "🫖"),
}

/**
 * Model data untuk satu item produk di katalog Kopi Bukit.
 *
 * @property id Pengenal unik produk.
 * @property name Nama produk lengkap beserta takaran atau isi.
 * @property category Kategori produk ([Category]).
 * @property price Harga produk dalam satuan Rupiah utuh (tanpa desimal).
 * @property emoji Emoji yang berfungsi sebagai pengganti foto produk.
 * @property description Deskripsi singkat satu kalimat mengenai produk.
 */
data class Product(
  val id: Int,
  val name: String,
  val category: Category,
  val price: Int,
  val emoji: String,
  val description: String,
)
