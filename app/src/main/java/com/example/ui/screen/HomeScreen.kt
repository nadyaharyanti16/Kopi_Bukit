package com.example.ui.screen

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.Config
import com.example.data.ProductData
import com.example.data.SortOption
import com.example.data.filterProducts
import com.example.model.Cart
import com.example.model.Category
import com.example.model.Product
import com.example.model.buildWhatsAppOrderMessage
import com.example.model.buildWhatsAppUrl
import com.example.model.formatRupiah
import com.example.model.validateOrderInput
import com.example.ui.theme.CoffeeBannerBadge
import com.example.ui.theme.CoffeeBrown
import com.example.ui.theme.CoffeeBrownDark
import com.example.ui.theme.KopiBukitTheme
import com.example.viewmodel.CartViewModel
import kotlinx.coroutines.launch

/**
 * Layar utama katalog produk Kopi Bukit yang terhubung ke [CartViewModel].
 * State keranjang dipertahankan oleh ViewModel dan SharedPreferences.
 */
@Composable
fun HomeScreen(
  products: List<Product> = ProductData.products,
  cartViewModel: CartViewModel = viewModel(),
  onOpenAdminClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val cart by cartViewModel.cart.collectAsStateWithLifecycle()

  HomeScreenContent(
    products = products,
    cart = cart,
    onAddProduct = { productId -> cartViewModel.addProduct(productId) },
    onIncrementProduct = { productId -> cartViewModel.incrementProduct(productId) },
    onDecrementProduct = { productId -> cartViewModel.decrementProduct(productId) },
    onClearCart = { cartViewModel.clearCart() },
    onOpenAdminClick = onOpenAdminClick,
    modifier = modifier,
  )
}

/**
 * Konten antarmuka utama katalog Kopi Bukit beserta bottom sheet detail produk dan keranjang.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreenContent(
  products: List<Product>,
  cart: Cart,
  onAddProduct: (Int) -> Unit,
  onIncrementProduct: (Int) -> Unit,
  onDecrementProduct: (Int) -> Unit,
  onClearCart: () -> Unit,
  onOpenAdminClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  // Menyimpan kategori yang sedang dipilih (null berarti menampilkan semua produk)
  var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
  val selectedCategory =
    remember(selectedCategoryName) {
      selectedCategoryName?.let { nama -> Category.entries.firstOrNull { it.name == nama } }
    }

  // Menyimpan kata kunci pencarian nama produk dan pilihan urutan yang aktif
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedSortName by rememberSaveable { mutableStateOf(SortOption.DEFAULT.name) }
  val selectedSortOption =
    remember(selectedSortName) {
      SortOption.entries.firstOrNull { it.name == selectedSortName } ?: SortOption.DEFAULT
    }

  // Mengatur tampilan panel ringkasan keranjang dan detail produk
  var showCartSheet by rememberSaveable { mutableStateOf(false) }
  var selectedProductId by rememberSaveable { mutableStateOf<Int?>(null) }
  val selectedProduct =
    remember(products, selectedProductId) {
      selectedProductId?.let { id -> products.firstOrNull { it.id == id } }
    }

  // State input form pemesanan disimpan di HomeScreenContent dengan rememberSaveable
  // agar tidak hilang saat layar diputar atau saat bottom sheet dibuka tutup.
  var recipientName by rememberSaveable { mutableStateOf("") }
  var recipientAddress by rememberSaveable { mutableStateOf("") }
  var nameError by rememberSaveable { mutableStateOf<String?>(null) }
  var addressError by rememberSaveable { mutableStateOf<String?>(null) }

  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  val context = LocalContext.current

  // Hitung total unit barang di keranjang untuk label tombol Keranjang (N)
  val totalCartItems = cart.totalItems

  // Saring dan urutkan daftar produk melalui fungsi murni Kotlin filterProducts
  val filteredProducts =
    remember(products, selectedCategory, searchQuery, selectedSortOption) {
      filterProducts(
        products = products,
        selectedCategory = selectedCategory,
        query = searchQuery,
        sortOption = selectedSortOption,
      )
    }

  val tambahDenganSnackbar: (Product) -> Unit = { product ->
    val jumlahSaatIni = cart.quantityOf(product.id)
    val pesan =
      if (jumlahSaatIni >= Cart.MAX_QUANTITY) {
        context.getString(R.string.batas_maksimal_item)
      } else {
        onAddProduct(product.id)
        context.getString(R.string.snackbar_masuk_keranjang, product.name)
      }
    coroutineScope.launch {
      // Tutup snackbar sebelumnya agar pesan terbaru langsung muncul responsif
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(
        message = pesan,
        duration = SnackbarDuration.Short,
      )
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      KopiBukitTopBar(
        totalCartItems = totalCartItems,
        onCartClick = { showCartSheet = true },
        onOpenAdminClick = onOpenAdminClick,
      )
    },
    snackbarHost = {
      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.navigationBarsPadding(),
      ) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          shape = MaterialTheme.shapes.small,
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
      // Grid produk adaptif: pada lebar 360 dp otomatis menjadi 2 kolom yang seimbang,
      // dan bertambah kolomnya pada layar tablet atau orientasi mendatar.
      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        modifier =
          Modifier
            .widthIn(max = 960.dp)
            .fillMaxSize()
            .testTag("product_catalog_grid"),
        contentPadding =
          PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 10.dp,
            bottom = 24.dp + navBottomPadding,
          ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Spanduk sambutan bernuansa bukit dan kopi Lampung
        item(span = { GridItemSpan(maxLineSpan) }) {
          LampungWelcomeBanner()
        }

        // Kolom pencarian, baris chip filter kategori, dan menu pilihan urutan
        item(span = { GridItemSpan(maxLineSpan) }) {
          CatalogFilterControls(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            selectedCategory = selectedCategory,
            onCategorySelected = { category -> selectedCategoryName = category?.name },
            selectedSortOption = selectedSortOption,
            onSortSelected = { option -> selectedSortName = option.name },
            totalVisible = filteredProducts.size,
          )
        }

        if (filteredProducts.isEmpty()) {
          // Tampilan kosong ketika kombinasi pencarian dan kategori tidak menemukan produk
          item(span = { GridItemSpan(maxLineSpan) }) {
            EmptyCatalogState(
              onResetFilters = {
                searchQuery = ""
                selectedCategoryName = null
              },
            )
          }
        } else {
          // Daftar kartu produk dalam grid
          items(
            items = filteredProducts,
            key = { product -> product.id },
          ) { product ->
            ProductCard(
              product = product,
              quantityInCart = cart.quantityOf(product.id),
              onCardClick = { selectedProductId = product.id },
              onAddClick = { tambahDenganSnackbar(product) },
            )
          }
        }
      }
    }
  }

  // Bottom sheet detail produk saat pengguna mengetuk salah satu kartu produk
  if (selectedProduct != null) {
    val detailSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { selectedProductId = null },
      sheetState = detailSheetState,
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
      ProductDetailSheetContent(
        product = selectedProduct,
        quantityInCart = cart.quantityOf(selectedProduct.id),
        onAddToCart = {
          tambahDenganSnackbar(selectedProduct)
          selectedProductId = null
        },
        onClose = { selectedProductId = null },
      )
    }
  }

  // Bottom sheet keranjang belanja saat tombol Keranjang di TopAppBar ditekan
  if (showCartSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showCartSheet = false },
      sheetState = sheetState,
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
      CartSummarySheetContent(
        products = products,
        cart = cart,
        recipientName = recipientName,
        onRecipientNameChange = { nilaiBaru ->
          recipientName = nilaiBaru
          if (nameError != null) nameError = null
        },
        recipientAddress = recipientAddress,
        onRecipientAddressChange = { nilaiBaru ->
          recipientAddress = nilaiBaru
          if (addressError != null) addressError = null
        },
        nameError = nameError,
        addressError = addressError,
        onValidationResult = { hasil ->
          nameError = hasil.nameError
          addressError = hasil.addressError
        },
        onIncrement = { product -> onIncrementProduct(product.id) },
        onDecrement = { product -> onDecrementProduct(product.id) },
        onClearCart = onClearCart,
        onClose = { showCartSheet = false },
      )
    }
  }
}

/**
 * TopAppBar khusus Kopi Bukit yang memuat identitas toko di sisi kiri
 * dan tombol teks "Keranjang (0)" di sisi kanan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KopiBukitTopBar(
  totalCartItems: Int,
  onCartClick: () -> Unit,
  onOpenAdminClick: () -> Unit,
) {
  val cartButtonText = stringResource(R.string.tombol_keranjang, totalCartItems)
  val cartButtonDesc = stringResource(R.string.cd_tombol_keranjang, totalCartItems)

  Surface(
    color = MaterialTheme.colorScheme.background,
    shadowElevation = 2.dp,
  ) {
    TopAppBar(
      colors =
        TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
          titleContentColor = MaterialTheme.colorScheme.onBackground,
        ),
      title = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.LocalCafe,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
          Column {
            Text(
              text = stringResource(R.string.judul_toko),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = stringResource(R.string.subjudul_toko),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      },
      actions = {
        IconButton(
          onClick = onOpenAdminClick,
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .testTag("open_admin_screen_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = stringResource(R.string.cd_buka_admin_ai),
            tint = MaterialTheme.colorScheme.primary,
          )
        }
        TextButton(
          onClick = onCartClick,
          modifier =
            Modifier
              .padding(end = 4.dp)
              .minimumInteractiveComponentSize()
              .testTag("cart_button")
              .semantics { contentDescription = cartButtonDesc },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
          colors =
            ButtonDefaults.textButtonColors(
              contentColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.ShoppingBag,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = cartButtonText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
          )
        }
      },
    )
  }
}

/**
 * Spanduk pembuka bernuansa hangat cokelat kopi dengan siluet bukit Lampung
 * sebagai aksen visual lokal tanpa gambar eksternal.
 */
@Composable
private fun LampungWelcomeBanner() {
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.large)
        .background(
          brush =
            Brush.linearGradient(
              colors = listOf(CoffeeBrownDark, CoffeeBrown),
            ),
        ),
  ) {
    // Gambar siluet bukit berlapis di latar spanduk untuk memperkuat nuansa Kopi Bukit
    Canvas(modifier = Modifier.matchParentSize()) {
      val hillBack =
        Path().apply {
          moveTo(0f, size.height)
          lineTo(0f, size.height * 0.62f)
          quadraticTo(
            size.width * 0.28f,
            size.height * 0.34f,
            size.width * 0.60f,
            size.height * 0.68f,
          )
          quadraticTo(
            size.width * 0.82f,
            size.height * 0.86f,
            size.width,
            size.height * 0.48f,
          )
          lineTo(size.width, size.height)
          close()
        }
      drawPath(path = hillBack, color = Color.White.copy(alpha = 0.08f))

      val hillFront =
        Path().apply {
          moveTo(0f, size.height)
          lineTo(0f, size.height * 0.80f)
          quadraticTo(
            size.width * 0.42f,
            size.height * 0.56f,
            size.width * 0.78f,
            size.height * 0.82f,
          )
          lineTo(size.width, size.height * 0.72f)
          lineTo(size.width, size.height)
          close()
        }
      drawPath(path = hillFront, color = Color.Black.copy(alpha = 0.14f))
    }

    Column(
      modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        color = CoffeeBannerBadge.copy(alpha = 0.78f),
        shape = RoundedCornerShape(50),
      ) {
        Text(
          text = "UMKM Asli Lampung",
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      Text(
        text = stringResource(R.string.banner_judul),
        style = MaterialTheme.typography.headlineSmall,
        color = Color.White,
      )
      Text(
        text = stringResource(R.string.banner_subjudul),
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.94f),
      )
    }
  }
}

/**
 * Panel kontrol di atas grid produk yang berisi kolom pencarian nama produk,
 * baris chip filter kategori ("Semua", "Kopi", "Camilan", "Peralatan"),
 * serta menu pilihan urutan produk.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatalogFilterControls(
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  selectedCategory: Category?,
  onCategorySelected: (Category?) -> Unit,
  selectedSortOption: SortOption,
  onSortSelected: (SortOption) -> Unit,
  totalVisible: Int,
) {
  var sortMenuExpanded by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    // Kolom pencarian nama produk yang bereaksi langsung saat mengetik
    OutlinedTextField(
      value = searchQuery,
      onValueChange = onSearchQueryChange,
      modifier =
        Modifier
          .fillMaxWidth()
          .testTag("search_input"),
      placeholder = {
        Text(
          text = stringResource(R.string.cari_produk_placeholder),
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchQueryChange("") },
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .testTag("clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_bersihkan_pencarian),
            )
          }
        }
      },
      singleLine = true,
      shape = MaterialTheme.shapes.small,
      textStyle = MaterialTheme.typography.bodyMedium,
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
    )

    // Baris chip filter kategori dengan warna aktif yang kontras dan jelas
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(vertical = 2.dp),
    ) {
      item {
        FilterChip(
          selected = selectedCategory == null,
          onClick = { onCategorySelected(null) },
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .testTag("filter_semua"),
          label = {
            Text(
              text = stringResource(R.string.kategori_semua),
              style = MaterialTheme.typography.labelLarge,
            )
          },
          shape = MaterialTheme.shapes.small,
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              containerColor = MaterialTheme.colorScheme.surface,
              labelColor = MaterialTheme.colorScheme.onSurface,
            ),
          border =
            FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selectedCategory == null,
              borderColor = MaterialTheme.colorScheme.outline,
            ),
        )
      }

      items(Category.entries) { category ->
        val isSelected = selectedCategory == category
        FilterChip(
          selected = isSelected,
          onClick = { onCategorySelected(if (isSelected) null else category) },
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .testTag("filter_${category.name.lowercase()}"),
          leadingIcon = {
            Text(
              text = category.emoji,
              fontSize = 14.sp,
              modifier = Modifier.clearAndSetSemantics {},
            )
          },
          label = {
            Text(
              text = category.label,
              style = MaterialTheme.typography.labelLarge,
            )
          },
          shape = MaterialTheme.shapes.small,
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              containerColor = MaterialTheme.colorScheme.surface,
              labelColor = MaterialTheme.colorScheme.onSurface,
            ),
          border =
            FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = isSelected,
              borderColor = MaterialTheme.colorScheme.outline,
            ),
        )
      }
    }

    // FlowRow menjaga jumlah produk dan tombol urutan tetap utuh tanpa terpotong
    // meskipun ukuran huruf sistem diperbesar 1,3x pada layar 360 dp.
    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = stringResource(R.string.jumlah_produk_katalog, totalVisible),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier =
          Modifier
            .align(Alignment.CenterVertically)
            .padding(horizontal = 2.dp),
      )

      Box {
        val sortDesc = stringResource(R.string.cd_menu_urutan)
        OutlinedButton(
          onClick = { sortMenuExpanded = true },
          modifier =
            Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("sort_menu_button")
              .semantics { contentDescription = "$sortDesc: ${selectedSortOption.label}" },
          shape = MaterialTheme.shapes.small,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          colors =
            ButtonDefaults.outlinedButtonColors(
              containerColor = MaterialTheme.colorScheme.surface,
              contentColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Sort,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = selectedSortOption.label,
            style = MaterialTheme.typography.labelLarge,
          )
          Spacer(modifier = Modifier.width(2.dp))
          Icon(
            imageVector = Icons.Rounded.ArrowDropDown,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }

        DropdownMenu(
          expanded = sortMenuExpanded,
          onDismissRequest = { sortMenuExpanded = false },
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          SortOption.entries.forEach { option ->
            val isSelected = option == selectedSortOption
            DropdownMenuItem(
              text = {
                Text(
                  text = option.label,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color =
                    if (isSelected) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.onSurface
                    },
                )
              },
              trailingIcon = {
                if (isSelected) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              },
              onClick = {
                onSortSelected(option)
                sortMenuExpanded = false
              },
              modifier = Modifier.testTag("sort_option_${option.name.lowercase()}"),
            )
          }
        }
      }
    }
  }
}

/**
 * Tampilan ramah ketika pencarian atau kombinasi filter tidak menghasilkan produk.
 */
@Composable
private fun EmptyCatalogState(
  onResetFilters: () -> Unit,
) {
  Card(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp)
        .testTag("empty_catalog_state"),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(text = "🔎", fontSize = 36.sp)
      Text(
        text = stringResource(R.string.pesan_produk_tidak_ditemukan),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
      OutlinedButton(
        onClick = onResetFilters,
        modifier =
          Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("reset_filter_button"),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
      ) {
        Text(
          text = stringResource(R.string.tombol_reset_filter),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

/**
 * Kartu satuan produk pada grid katalog Kopi Bukit.
 * Memuat area emoji sebagai pengganti foto, lencana kategori, nama produk,
 * deskripsi satu kalimat, harga format Rupiah, dan tombol Tambah.
 */
@Composable
private fun ProductCard(
  product: Product,
  quantityInCart: Int,
  onCardClick: () -> Unit,
  onAddClick: () -> Unit,
) {
  val categoryContainerColor =
    when (product.category) {
      Category.KOPI -> MaterialTheme.colorScheme.primaryContainer
      Category.CAMILAN -> MaterialTheme.colorScheme.secondaryContainer
      Category.PERALATAN -> MaterialTheme.colorScheme.tertiaryContainer
    }
  val categoryContentColor =
    when (product.category) {
      Category.KOPI -> MaterialTheme.colorScheme.onPrimaryContainer
      Category.CAMILAN -> MaterialTheme.colorScheme.onSecondaryContainer
      Category.PERALATAN -> MaterialTheme.colorScheme.onTertiaryContainer
    }

  val emojiDescription = stringResource(R.string.cd_emoji_produk, product.name)
  val addDescription = stringResource(R.string.cd_tombol_tambah, product.name)

  Card(
    onClick = onCardClick,
    modifier =
      Modifier
        .fillMaxWidth()
        .testTag("product_card_${product.id}"),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Wadah visual emoji produk dengan latar krem bergradasi hangat
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(96.dp)
            .background(
              brush =
                Brush.verticalGradient(
                  colors =
                    listOf(
                      categoryContainerColor.copy(alpha = 0.65f),
                      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    ),
                ),
            ),
      ) {
        // Lencana kategori di pojok kiri atas
        Surface(
          color = categoryContainerColor,
          shape = RoundedCornerShape(50),
          modifier =
            Modifier
              .align(Alignment.TopStart)
              .padding(8.dp),
        ) {
          Text(
            text = product.category.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = categoryContentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }

        // Penanda jumlah di keranjang bila produk sudah dipilih minimal 1 kali
        val qtyBadgeDesc = stringResource(R.string.cd_jumlah_di_keranjang, quantityInCart)
        androidx.compose.animation.AnimatedVisibility(
          visible = quantityInCart > 0,
          enter = fadeIn(),
          exit = fadeOut(),
          modifier =
            Modifier
              .align(Alignment.TopEnd)
              .padding(8.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text = "${quantityInCart}x",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimary,
              modifier =
                Modifier
                  .padding(horizontal = 7.dp, vertical = 3.dp)
                  .semantics { contentDescription = qtyBadgeDesc },
            )
          }
        }

        // Emoji berukuran besar sebagai pengganti foto produk
        Text(
          text = product.emoji,
          fontSize = 42.sp,
          modifier =
            Modifier
              .align(Alignment.Center)
              .padding(top = 12.dp)
              .semantics { contentDescription = emojiDescription },
        )
      }

      // Isi teks detail produk dan tombol Tambah (tanpa pemotongan teks saat huruf diperbesar 1,3x)
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = product.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          minLines = 2,
        )

        Text(
          text = product.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          minLines = 3,
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = formatRupiah(product.price),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.primary,
        )

        Button(
          onClick = onAddClick,
          modifier =
            Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 48.dp)
              .testTag("add_button_${product.id}")
              .semantics { contentDescription = addDescription },
          shape = MaterialTheme.shapes.small,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.tombol_tambah),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

/**
 * Konten bottom sheet detail produk yang muncul saat kartu produk diketuk.
 * Menampilkan kategori, ilustrasi emoji, nama, harga Rupiah, deskripsi lengkap,
 * serta tombol "Tambah ke keranjang".
 */
@Composable
private fun ProductDetailSheetContent(
  product: Product,
  quantityInCart: Int,
  onAddToCart: () -> Unit,
  onClose: () -> Unit,
) {
  val categoryContainerColor =
    when (product.category) {
      Category.KOPI -> MaterialTheme.colorScheme.primaryContainer
      Category.CAMILAN -> MaterialTheme.colorScheme.secondaryContainer
      Category.PERALATAN -> MaterialTheme.colorScheme.tertiaryContainer
    }
  val categoryContentColor =
    when (product.category) {
      Category.KOPI -> MaterialTheme.colorScheme.onPrimaryContainer
      Category.CAMILAN -> MaterialTheme.colorScheme.onSecondaryContainer
      Category.PERALATAN -> MaterialTheme.colorScheme.onTertiaryContainer
    }

  val emojiDesc = stringResource(R.string.cd_emoji_produk, product.name)
  val addDetailDesc = stringResource(R.string.cd_tombol_tambah, product.name)

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
        .testTag("product_detail_sheet"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Surface(
        color = categoryContainerColor,
        shape = RoundedCornerShape(50),
      ) {
        Text(
          text = "${product.category.emoji} ${product.category.label}",
          style = MaterialTheme.typography.labelLarge,
          color = categoryContentColor,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
      }
      IconButton(
        onClick = onClose,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .testTag("close_detail_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.cd_tutup_detail),
        )
      }
    }

    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(112.dp)
          .clip(MaterialTheme.shapes.medium)
          .background(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    categoryContainerColor.copy(alpha = 0.7f),
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                  ),
              ),
          ),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = product.emoji,
        fontSize = 54.sp,
        modifier = Modifier.semantics { contentDescription = emojiDesc },
      )
    }

    Text(
      text = product.name,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )

    Text(
      text = formatRupiah(product.price),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.ExtraBold,
      color = MaterialTheme.colorScheme.primary,
    )

    Text(
      text = product.description,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (quantityInCart >= Cart.MAX_QUANTITY) {
      Text(
        text = stringResource(R.string.batas_maksimal_item),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
      )
    }

    Spacer(modifier = Modifier.height(4.dp))

    Button(
      onClick = onAddToCart,
      enabled = quantityInCart < Cart.MAX_QUANTITY,
      modifier =
        Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .testTag("detail_add_to_cart_button")
          .semantics { contentDescription = addDetailDesc },
      shape = MaterialTheme.shapes.small,
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = stringResource(R.string.tombol_tambah_ke_keranjang),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

/**
 * Konten bottom sheet untuk menampilkan keranjang belanja dari state [Cart],
 * form data penerima (Nama penerima dan Alamat lengkap), validasi input,
 * serta tombol pemesanan langsung lewat WhatsApp.
 */
@Composable
private fun CartSummarySheetContent(
  products: List<Product>,
  cart: Cart,
  recipientName: String,
  onRecipientNameChange: (String) -> Unit,
  recipientAddress: String,
  onRecipientAddressChange: (String) -> Unit,
  nameError: String?,
  addressError: String?,
  onValidationResult: (com.example.model.OrderValidationResult) -> Unit,
  onIncrement: (Product) -> Unit,
  onDecrement: (Product) -> Unit,
  onClearCart: () -> Unit,
  onClose: () -> Unit,
) {
  val context = LocalContext.current
  val cartItems =
    products.mapNotNull { product ->
      val qty = cart.quantityOf(product.id)
      if (qty > 0) product to qty else null
    }
  val subtotalHarga = cart.subtotal(products)

  // Pesan galat sementara saat peluncuran aplikasi WhatsApp gagal
  var whatsappLaunchError by remember { mutableStateOf<String?>(null) }

  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .imePadding()
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp)
        .testTag("cart_bottom_sheet"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(R.string.judul_ringkasan_keranjang),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      IconButton(
        onClick = onClose,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("close_cart_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.tombol_tutup),
        )
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    if (cartItems.isEmpty()) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "🛍️",
          fontSize = 40.sp,
          modifier = Modifier.clearAndSetSemantics {},
        )
        Text(
          text = stringResource(R.string.keranjang_kosong_pesan),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    } else {
      // Gunakan satu LazyColumn agar daftar item, subtotal, form penerima, dan tombol WhatsApp
      // tetap nyaman digulir pada layar ponsel 360 dp maupun saat papan ketik muncul.
      LazyColumn(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1f, fill = false),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(cartItems, key = { (product, _) -> product.id }) { (product, qty) ->
          val itemEmojiDesc = stringResource(R.string.cd_emoji_produk, product.name)
          val itemQtyDesc = stringResource(R.string.cd_jumlah_item_keranjang, product.name, qty)
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = MaterialTheme.shapes.small,
          ) {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = product.emoji,
                fontSize = 26.sp,
                modifier =
                  Modifier
                    .padding(end = 10.dp)
                    .semantics { contentDescription = itemEmojiDesc },
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = product.name,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = formatRupiah(product.price * qty),
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { onDecrement(product) },
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("cart_minus_${product.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.cd_kurangi_jumlah, product.name),
                  )
                }
                Text(
                  text = qty.toString(),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  modifier =
                    Modifier
                      .padding(horizontal = 4.dp)
                      .testTag("cart_qty_${product.id}")
                      .semantics { contentDescription = itemQtyDesc },
                )
                IconButton(
                  onClick = { onIncrement(product) },
                  enabled = qty < Cart.MAX_QUANTITY,
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("cart_plus_${product.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_tambah_jumlah, product.name),
                  )
                }
              }
            }
          }
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HorizontalDivider(
              modifier = Modifier.padding(top = 4.dp),
              color = MaterialTheme.colorScheme.outlineVariant,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.total_belanja),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = formatRupiah(subtotalHarga),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("cart_subtotal_text"),
              )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
              text = stringResource(R.string.judul_form_pengiriman),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
              value = recipientName,
              onValueChange = { nilaiBaru ->
                onRecipientNameChange(nilaiBaru)
                if (whatsappLaunchError != null) whatsappLaunchError = null
              },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .testTag("recipient_name_input"),
              label = { Text(text = stringResource(R.string.label_nama_penerima)) },
              placeholder = { Text(text = stringResource(R.string.placeholder_nama_penerima)) },
              isError = nameError != null,
              supportingText =
                nameError?.let { errorText ->
                  {
                    Text(
                      text = errorText,
                      modifier = Modifier.testTag("recipient_name_error"),
                    )
                  }
                },
              singleLine = true,
              keyboardOptions =
                KeyboardOptions(
                  capitalization = KeyboardCapitalization.Words,
                  imeAction = ImeAction.Next,
                ),
              shape = MaterialTheme.shapes.small,
            )

            OutlinedTextField(
              value = recipientAddress,
              onValueChange = { nilaiBaru ->
                onRecipientAddressChange(nilaiBaru)
                if (whatsappLaunchError != null) whatsappLaunchError = null
              },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .testTag("recipient_address_input"),
              label = { Text(text = stringResource(R.string.label_alamat_lengkap)) },
              placeholder = { Text(text = stringResource(R.string.placeholder_alamat_lengkap)) },
              isError = addressError != null,
              supportingText =
                addressError?.let { errorText ->
                  {
                    Text(
                      text = errorText,
                      modifier = Modifier.testTag("recipient_address_error"),
                    )
                  }
                },
              minLines = 2,
              maxLines = 3,
              keyboardOptions =
                KeyboardOptions(
                  capitalization = KeyboardCapitalization.Sentences,
                  imeAction = ImeAction.Done,
                ),
              shape = MaterialTheme.shapes.small,
            )

            if (whatsappLaunchError != null) {
              Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.small,
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_error_banner"),
              ) {
                Text(
                  text = whatsappLaunchError.orEmpty(),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            Button(
              onClick = {
                val hasilValidasi = validateOrderInput(recipientName, recipientAddress)
                onValidationResult(hasilValidasi)
                whatsappLaunchError = null

                if (hasilValidasi.isValid) {
                  val pesan =
                    buildWhatsAppOrderMessage(
                      storeName = Config.STORE_NAME,
                      products = products,
                      cart = cart,
                      recipientName = recipientName,
                      recipientAddress = recipientAddress,
                    )
                  val url =
                    buildWhatsAppUrl(
                      phoneNumber = Config.WHATSAPP_NUMBER,
                      message = pesan,
                    )
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                  try {
                    context.startActivity(intent)
                  } catch (_: ActivityNotFoundException) {
                    whatsappLaunchError =
                      context.getString(R.string.galat_whatsapp_tidak_tersedia)
                  }
                }
              },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("whatsapp_order_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.tombol_pesan_whatsapp),
                style = MaterialTheme.typography.labelLarge,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = onClearCart,
                modifier =
                  Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("clear_cart_button"),
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.tombol_kosongkan_keranjang))
              }
              OutlinedButton(
                onClick = onClose,
                modifier =
                  Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp),
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
              ) {
                Text(text = stringResource(R.string.tombol_tutup))
              }
            }
          }
        }
      }
    }
  }
}

@Preview(name = "Ponsel 360dp", showBackground = true, widthDp = 360, heightDp = 780)
@Preview(name = "Ponsel 411dp", showBackground = true, widthDp = 411, heightDp = 891)
@Preview(name = "Tablet 600dp", showBackground = true, widthDp = 600, heightDp = 960)
@Preview(name = "Landscape", showBackground = true, widthDp = 780, heightDp = 360)
@Preview(
  name = "Skala Huruf 1.3x",
  showBackground = true,
  widthDp = 360,
  heightDp = 780,
  fontScale = 1.3f,
)
@Composable
private fun HomeScreenResponsivePreview() {
  KopiBukitTheme {
    HomeScreenContent(
      products = ProductData.products,
      cart = Cart(items = mapOf(1 to 2)),
      onAddProduct = {},
      onIncrementProduct = {},
      onDecrementProduct = {},
      onClearCart = {},
      onOpenAdminClick = {},
    )
  }
}
