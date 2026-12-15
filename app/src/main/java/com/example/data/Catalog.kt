package com.example.data

import com.example.model.Category
import com.example.model.Product

/**
 * Pilihan urutan tampilan produk pada katalog Kopi Bukit.
 *
 * @property label Label pilihan urutan dalam bahasa Indonesia untuk ditampilkan di menu.
 */
enum class SortOption(val label: String) {
  DEFAULT("Urutan awal"),
  PRICE_ASC("Harga terendah"),
  PRICE_DESC("Harga tertinggi"),
  NAME_AZ("Nama A–Z"),
}

/**
 * Menyaring dan mengurutkan daftar produk berdasarkan kategori, kata kunci nama produk,
 * dan pilihan urutan secara bersamaan.
 * Fungsi ini murni Kotlin tanpa ketergantungan Android agar mudah diuji secara unit.
 *
 * @param products Daftar produk awal.
 * @param selectedCategory Kategori yang dipilih, atau null untuk menampilkan semua kategori.
 * @param query Kata kunci pencarian nama produk (tidak membedakan huruf besar/kecil).
 * @param sortOption Pilihan pengurutan hasil penyaringan.
 */
fun filterProducts(
  products: List<Product>,
  selectedCategory: Category? = null,
  query: String = "",
  sortOption: SortOption = SortOption.DEFAULT,
): List<Product> {
  val kataKunci = query.trim()

  val hasilFilter =
    products.filter { produk ->
      val cocokKategori = selectedCategory == null || produk.category == selectedCategory
      val cocokPencarian =
        kataKunci.isEmpty() || produk.name.contains(kataKunci, ignoreCase = true)
      cocokKategori && cocokPencarian
    }

  return when (sortOption) {
    SortOption.DEFAULT -> hasilFilter
    SortOption.PRICE_ASC -> hasilFilter.sortedBy { it.price }
    SortOption.PRICE_DESC -> hasilFilter.sortedByDescending { it.price }
    SortOption.NAME_AZ -> hasilFilter.sortedBy { it.name.lowercase() }
  }
}
