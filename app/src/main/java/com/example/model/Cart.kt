package com.example.model

/**
 * Representasi keranjang belanja yang bersifat immutable (tidak dapat diubah langsung).
 * Setiap operasi perubahan menghasilkan objek [Cart] baru sehingga aman untuk manajemen state.
 *
 * @property items Peta pasangan ID produk dan jumlah unitnya (1 sampai 99).
 */
data class Cart(
  val items: Map<Int, Int> = emptyMap(),
) {

  /** Jumlah total seluruh unit produk di dalam keranjang. */
  val totalItems: Int
    get() = items.values.sum()

  /** Mengembalikan jumlah unit untuk produk tertentu, atau 0 jika belum ada di keranjang. */
  fun quantityOf(productId: Int): Int = items[productId] ?: 0

  /**
   * Menambahkan 1 unit produk ke keranjang (maksimal [MAX_QUANTITY] per produk).
   * Menghasilkan objek [Cart] baru.
   */
  fun add(productId: Int): Cart = updateQuantity(productId, quantityOf(productId) + 1)

  /**
   * Menambah 1 unit produk yang ada di keranjang (maksimal [MAX_QUANTITY] per produk).
   * Menghasilkan objek [Cart] baru.
   */
  fun increment(productId: Int): Cart = add(productId)

  /**
   * Mengurangi 1 unit produk dari keranjang.
   * Jika jumlah menjadi 0 atau kurang, produk otomatis dihapus dari keranjang.
   */
  fun decrement(productId: Int): Cart = updateQuantity(productId, quantityOf(productId) - 1)

  /**
   * Mengatur jumlah unit produk tertentu.
   * Jumlah <= 0 akan menghapus produk, sedangkan jumlah > 99 dibatasi maksimal 99.
   */
  fun updateQuantity(
    productId: Int,
    quantity: Int,
  ): Cart {
    val petaBaru = items.toMutableMap()
    if (quantity <= 0) {
      petaBaru.remove(productId)
    } else {
      petaBaru[productId] = quantity.coerceAtMost(MAX_QUANTITY)
    }
    return Cart(items = petaBaru.toMap())
  }

  /** Menghasilkan objek [Cart] baru yang kosong. */
  fun clear(): Cart = Cart()

  /**
   * Menghitung subtotal harga seluruh item di keranjang dalam satuan Rupiah utuh
   * berdasarkan daftar produk yang tersedia.
   */
  fun subtotal(products: List<Product>): Int {
    val hargaPerId = products.associate { it.id to it.price }
    return items.entries.sumOf { (productId, qty) ->
      (hargaPerId[productId] ?: 0) * qty
    }
  }

  /**
   * Mengubah isi keranjang menjadi teks sederhana berformat "id:jumlah,id:jumlah"
   * agar mudah disimpan ke penyimpanan lokal.
   */
  fun encode(): String {
    if (items.isEmpty()) return ""
    return items.entries
      .sortedBy { it.key }
      .joinToString(separator = ",") { (productId, qty) -> "$productId:$qty" }
  }

  companion object {
    /** Batas maksimal jumlah unit untuk setiap jenis produk di keranjang. */
    const val MAX_QUANTITY = 99

    /**
     * Membaca kembali teks hasil [encode] menjadi objek [Cart].
     * Potongan teks yang tidak valid akan diabaikan dengan aman.
     */
    fun decode(raw: String?): Cart {
      if (raw.isNullOrBlank()) return Cart()

      val peta = linkedMapOf<Int, Int>()
      raw.split(",").forEach { entry ->
        val bagian = entry.trim().split(":")
        if (bagian.size == 2) {
          val id = bagian[0].trim().toIntOrNull()
          val qty = bagian[1].trim().toIntOrNull()
          if (id != null && qty != null && qty > 0) {
            peta[id] = qty.coerceAtMost(MAX_QUANTITY)
          }
        }
      }
      return Cart(items = peta.toMap())
    }
  }
}
