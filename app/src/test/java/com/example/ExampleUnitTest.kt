package com.example

import com.example.data.Config
import com.example.data.ProductData
import com.example.data.SortOption
import com.example.data.filterProducts
import com.example.model.Cart
import com.example.model.Category
import com.example.model.buildWhatsAppOrderMessage
import com.example.model.buildWhatsAppUrl
import com.example.model.encodeUrlQueryValue
import com.example.model.formatRupiah
import com.example.model.validateOrderInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pengujian unit lokal untuk memvalidasi data produk Kopi Bukit,
 * logika penyaringan [filterProducts], model [Cart], dan fungsi pemesanan di Order.kt.
 */
class ExampleUnitTest {

  @Test
  fun formatRupiah_menghasilkanFormatIndonesia() {
    assertEquals("Rp48.000", formatRupiah(48000))
    assertEquals("Rp18.000", formatRupiah(18000))
    assertEquals("Rp0", formatRupiah(0))
  }

  @Test
  fun productData_memilikiDelapanProdukLengkap() {
    val produk = ProductData.products
    assertEquals(8, produk.size)
    assertEquals(3, produk.count { it.category == Category.KOPI })
    assertEquals(3, produk.count { it.category == Category.CAMILAN })
    assertEquals(2, produk.count { it.category == Category.PERALATAN })
    assertTrue(produk.all { it.description.isNotBlank() && it.price > 0 })
  }

  @Test
  fun filterProducts_tanpaFilter_mengembalikanUrutanAwal() {
    val hasil = filterProducts(ProductData.products)
    assertEquals(ProductData.products.map { it.id }, hasil.map { it.id })
  }

  @Test
  fun filterProducts_kategoriDanPencarianTidakPekaHurufBesarKecil() {
    val hasil =
      filterProducts(
        products = ProductData.products,
        selectedCategory = Category.CAMILAN,
        query = "kErIpIk",
        sortOption = SortOption.PRICE_ASC,
      )
    assertEquals(
      listOf("Keripik Tempe Pedas 180 g", "Keripik Pisang Cokelat 200 g"),
      hasil.map { it.name },
    )
  }

  @Test
  fun filterProducts_urutanHargaTertinggiDanNamaAZ() {
    val hargaTertinggi =
      filterProducts(
        products = ProductData.products,
        selectedCategory = Category.KOPI,
        sortOption = SortOption.PRICE_DESC,
      )
    assertEquals(listOf(48000, 45000, 32000), hargaTertinggi.map { it.price })

    val namaAZ =
      filterProducts(
        products = ProductData.products,
        sortOption = SortOption.NAME_AZ,
      )
    assertEquals("Gelas Keramik Bukit", namaAZ.first().name)
    assertEquals("Saringan Kopi Tubruk", namaAZ.last().name)
  }

  @Test
  fun filterProducts_tidakCocok_mengembalikanDaftarKosong() {
    val hasil =
      filterProducts(
        products = ProductData.products,
        selectedCategory = Category.PERALATAN,
        query = "keripik",
      )
    assertTrue(hasil.isEmpty())
  }

  @Test
  fun cart_immutableTambahKurangHapusDanBatasMaksimal() {
    val awal = Cart()
    val setelahTambah = awal.add(1)
    assertNotSame(awal, setelahTambah)
    assertEquals(0, awal.totalItems)
    assertEquals(1, setelahTambah.quantityOf(1))

    // Kurangi sampai 0 menghapus item dari keranjang
    val setelahKurang = setelahTambah.decrement(1)
    assertEquals(0, setelahKurang.totalItems)
    assertTrue(setelahKurang.items.isEmpty())

    // Batas maksimal per produk adalah 99
    val penuh = Cart().updateQuantity(2, 120).increment(2)
    assertEquals(99, penuh.quantityOf(2))
  }

  @Test
  fun cart_subtotalDanEncodeDecode() {
    val keranjang = Cart().add(1).add(1).add(5) // 2x 48000 + 1x 18000 = 114000
    assertEquals(114000, keranjang.subtotal(ProductData.products))

    val teks = keranjang.encode()
    assertEquals("1:2,5:1", teks)
    assertEquals(keranjang, Cart.decode(teks))

    // Mengabaikan entri rusak dan membatasi jumlah maksimal 99 saat decode
    val hasilDecodeRusak = Cart.decode("invalid, 1:150, 2:0, 3:-4, 4:3")
    assertEquals(Cart(mapOf(1 to 99, 4 to 3)), hasilDecodeRusak)
    assertEquals(Cart(), Cart.decode(""))
  }

  @Test
  fun validateOrderInput_memeriksaPanjangNamaDanAlamat() {
    val kosong = validateOrderInput("  ", "")
    assertFalse(kosong.isValid)
    assertEquals("Nama wajib diisi", kosong.nameError)
    assertEquals("Alamat lengkap wajib diisi", kosong.addressError)

    val terlaluPendek = validateOrderInput("AB", "Jl. Mawar")
    assertFalse(terlaluPendek.isValid)
    assertEquals("Nama minimal 3 karakter", terlaluPendek.nameError)
    assertEquals("Alamat lengkap minimal 10 karakter", terlaluPendek.addressError)

    val valid = validateOrderInput("Budi", "Jl. Raden Intan No. 12, Bandar Lampung")
    assertTrue(valid.isValid)
    assertNull(valid.nameError)
    assertNull(valid.addressError)
  }

  @Test
  fun buildWhatsAppOrderMessage_danBuildWhatsAppUrl_menggunakanPersen20() {
    val keranjang = Cart().add(1).add(1).add(5)
    val pesan =
      buildWhatsAppOrderMessage(
        storeName = Config.STORE_NAME,
        products = ProductData.products,
        cart = keranjang,
        recipientName = "Budi Santoso",
        recipientAddress = "Jl. Raden Intan No. 12, Lampung",
      )

    assertTrue(pesan.contains("Kopi Bukit"))
    assertTrue(pesan.contains("1. Robusta Sangrai Biji 250 g x2 = Rp96.000"))
    assertTrue(pesan.contains("2. Kemplang Panggang 150 g x1 = Rp18.000"))
    assertTrue(pesan.contains("Total: Rp114.000"))
    assertTrue(pesan.contains("Nama: Budi Santoso"))
    assertTrue(pesan.contains("Alamat: Jl. Raden Intan No. 12, Lampung"))

    assertEquals("Kopi%20Bukit", encodeUrlQueryValue("Kopi Bukit"))

    val url = buildWhatsAppUrl(Config.WHATSAPP_NUMBER, pesan)
    assertTrue(url.startsWith("https://wa.me/${Config.WHATSAPP_NUMBER}?text="))
    assertFalse(url.contains(" "))
    assertFalse(url.contains("+"))
    assertTrue(url.contains("Kopi%20Bukit"))
  }
}
