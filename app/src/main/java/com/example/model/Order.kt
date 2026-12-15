package com.example.model

/**
 * Hasil validasi input form pemesanan pelanggan sebelum dikirim ke WhatsApp.
 *
 * @property nameError Pesan galat untuk kolom nama penerima, atau null jika valid.
 * @property addressError Pesan galat untuk kolom alamat lengkap, atau null jika valid.
 */
data class OrderValidationResult(
  val nameError: String? = null,
  val addressError: String? = null,
) {
  /** Bernilai true apabila seluruh kolom form lolos validasi. */
  val isValid: Boolean
    get() = nameError == null && addressError == null
}

/**
 * Mengubah angka harga bertipe Int menjadi format Rupiah Indonesia,
 * misalnya 48000 menjadi "Rp48.000".
 */
fun formatRupiah(nominal: Int): String {
  val tanda = if (nominal < 0) "-" else ""
  val angkaStr = kotlin.math.abs(nominal).toString()
  val hasil = StringBuilder()
  var hitung = 0

  for (i in angkaStr.length - 1 downTo 0) {
    hasil.append(angkaStr[i])
    hitung++
    if (hitung % 3 == 0 && i != 0) {
      hasil.append('.')
    }
  }

  return "${tanda}Rp${hasil.reverse()}"
}

/**
 * Memvalidasi nama penerima (minimal 3 karakter) dan alamat lengkap (minimal 10 karakter).
 * Fungsi murni Kotlin tanpa ketergantungan Android.
 */
fun validateOrderInput(
  recipientName: String,
  recipientAddress: String,
): OrderValidationResult {
  val nama = recipientName.trim()
  val alamat = recipientAddress.trim()

  val galatNama =
    when {
      nama.isEmpty() -> "Nama wajib diisi"
      nama.length < 3 -> "Nama minimal 3 karakter"
      else -> null
    }

  val galatAlamat =
    when {
      alamat.isEmpty() -> "Alamat lengkap wajib diisi"
      alamat.length < 10 -> "Alamat lengkap minimal 10 karakter"
      else -> null
    }

  return OrderValidationResult(
    nameError = galatNama,
    addressError = galatAlamat,
  )
}

/**
 * Menyusun teks pesan pesanan WhatsApp yang berisi daftar produk bernomor,
 * jumlah tiap item, subtotal per item, total belanja, nama penerima, dan alamat lengkap.
 */
fun buildWhatsAppOrderMessage(
  storeName: String,
  products: List<Product>,
  cart: Cart,
  recipientName: String,
  recipientAddress: String,
): String {
  val produkPerId = products.associateBy { it.id }
  val daftarItem =
    cart.items.entries
      .sortedBy { it.key }
      .mapNotNull { (productId, qty) ->
        val produk = produkPerId[productId]
        if (produk != null && qty > 0) produk to qty else null
      }

  val builder = StringBuilder()
  builder.append("Halo ").append(storeName).append(", saya ingin memesan:\n\n")

  daftarItem.forEachIndexed { index, (produk, qty) ->
    val subtotalItem = produk.price * qty
    builder
      .append(index + 1)
      .append(". ")
      .append(produk.name)
      .append(" x")
      .append(qty)
      .append(" = ")
      .append(formatRupiah(subtotalItem))
      .append('\n')
  }

  val totalBelanja = cart.subtotal(products)
  builder
    .append('\n')
    .append("Total: ")
    .append(formatRupiah(totalBelanja))
    .append('\n')
    .append("Nama: ")
    .append(recipientName.trim())
    .append('\n')
    .append("Alamat: ")
    .append(recipientAddress.trim())

  return builder.toString()
}

/**
 * Melakukan URL-encoding UTF-8 berbasis Kotlin murni dengan spasi menjadi "%20".
 */
fun encodeUrlQueryValue(text: String): String {
  val hexDigits = "0123456789ABCDEF"
  val bytes = text.encodeToByteArray()
  val hasil = StringBuilder(bytes.size * 2)

  for (byte in bytes) {
    val kode = byte.toInt() and 0xFF
    val karakter = kode.toChar()
    val aman =
      karakter in 'A'..'Z' ||
        karakter in 'a'..'z' ||
        karakter in '0'..'9' ||
        karakter == '-' ||
        karakter == '_' ||
        karakter == '.' ||
        karakter == '~'
    if (aman) {
      hasil.append(karakter)
    } else {
      hasil.append('%')
      hasil.append(hexDigits[(kode ushr 4) and 0x0F])
      hasil.append(hexDigits[kode and 0x0F])
    }
  }

  return hasil.toString()
}

/**
 * Membentuk tautan pemesanan WhatsApp resmi dalam format https://wa.me/<nomor>?text=<pesan>
 * dengan teks pesan yang sudah di-URL-encode (spasi menjadi %20).
 */
fun buildWhatsAppUrl(
  phoneNumber: String,
  message: String,
): String {
  val nomorBersih = phoneNumber.filter { it.isDigit() }
  val pesanTerkode = encodeUrlQueryValue(message)
  return "https://wa.me/$nomorBersih?text=$pesanTerkode"
}
