package com.example.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.KopiBukitTheme
import com.example.viewmodel.AdminDescriptionViewModel
import com.example.viewmodel.DescriptionAiUiState
import kotlinx.coroutines.launch

/**
 * Layar admin sederhana untuk membuat deskripsi produk katalog Kopi Bukit
 * menggunakan Gemini lewat Firebase AI Logic.
 */
@Composable
fun AdminDescriptionScreen(
  onBackClick: () -> Unit,
  viewModel: AdminDescriptionViewModel = viewModel(),
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  // Tangani tombol kembali sistem agar kembali ke layar katalog
  BackHandler(onBack = onBackClick)

  AdminDescriptionContent(
    uiState = uiState,
    onGenerateClick = { productName, mainIngredients ->
      viewModel.generateProductDescription(productName, mainIngredients)
    },
    onBackClick = onBackClick,
    modifier = modifier,
  )
}

/**
 * Konten antarmuka layar admin pembuat deskripsi produk dengan AI.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AdminDescriptionContent(
  uiState: DescriptionAiUiState,
  onGenerateClick: (String, String) -> Unit,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var productName by rememberSaveable { mutableStateOf("") }
  var mainIngredients by rememberSaveable { mutableStateOf("") }
  var nameError by rememberSaveable { mutableStateOf<String?>(null) }
  var ingredientsError by rememberSaveable { mutableStateOf<String?>(null) }

  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  @Suppress("DEPRECATION")
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current

  val isGenerating =
    uiState is DescriptionAiUiState.Loading || uiState is DescriptionAiUiState.Streaming

  val kirimPermintaanAi = {
    val namaBersih = productName.trim()
    val bahanBersih = mainIngredients.trim()

    nameError =
      if (namaBersih.isEmpty()) {
        context.getString(R.string.galat_admin_nama_kosong)
      } else {
        null
      }
    ingredientsError =
      if (bahanBersih.isEmpty()) {
        context.getString(R.string.galat_admin_bahan_kosong)
      } else {
        null
      }

    if (nameError == null && ingredientsError == null) {
      onGenerateClick(namaBersih, bahanBersih)
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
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
          navigationIcon = {
            IconButton(
              onClick = onBackClick,
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .testTag("admin_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_kembali_katalog),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          },
          title = {
            Text(
              text = stringResource(R.string.judul_admin_ai),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          },
        )
      }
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
      Column(
        modifier =
          Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = stringResource(R.string.subjudul_admin_ai),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(
          shape = MaterialTheme.shapes.medium,
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedTextField(
              value = productName,
              onValueChange = { nilaiBaru ->
                productName = nilaiBaru
                if (nameError != null) nameError = null
              },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .testTag("admin_product_name_input"),
              label = { Text(text = stringResource(R.string.label_admin_nama_produk)) },
              placeholder = { Text(text = stringResource(R.string.placeholder_admin_nama_produk)) },
              isError = nameError != null,
              supportingText =
                nameError?.let { errorText ->
                  { Text(text = errorText) }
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
              value = mainIngredients,
              onValueChange = { nilaiBaru ->
                mainIngredients = nilaiBaru
                if (ingredientsError != null) ingredientsError = null
              },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .testTag("admin_ingredients_input"),
              label = { Text(text = stringResource(R.string.label_admin_bahan_utama)) },
              placeholder = { Text(text = stringResource(R.string.placeholder_admin_bahan_utama)) },
              isError = ingredientsError != null,
              supportingText =
                ingredientsError?.let { errorText ->
                  { Text(text = errorText) }
                },
              minLines = 2,
              maxLines = 4,
              keyboardOptions =
                KeyboardOptions(
                  capitalization = KeyboardCapitalization.Sentences,
                  imeAction = ImeAction.Done,
                ),
              shape = MaterialTheme.shapes.small,
            )

            Button(
              onClick = kirimPermintaanAi,
              enabled = !isGenerating,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("generate_ai_description_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              if (isGenerating) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.status_membuat_deskripsi),
                  style = MaterialTheme.typography.labelLarge,
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.tombol_buat_deskripsi_ai),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }

        // Tampilkan hasil deskripsi AI, status pemrosesan, atau pesan galat autentik
        when (uiState) {
          is DescriptionAiUiState.Idle -> Unit

          is DescriptionAiUiState.Loading -> {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  strokeWidth = 2.5.dp,
                )
                Text(
                  text = stringResource(R.string.status_membuat_deskripsi),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          is DescriptionAiUiState.Streaming,
          is DescriptionAiUiState.Success -> {
            val generatedText =
              when (uiState) {
                is DescriptionAiUiState.Streaming -> uiState.text
                is DescriptionAiUiState.Success -> uiState.text
                else -> ""
              }
            val wordCount =
              generatedText
                .trim()
                .split(Regex("\\s+"))
                .count { it.isNotBlank() }

            Card(
              shape = MaterialTheme.shapes.medium,
              colors =
                CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surface,
                ),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            ) {
              Column(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                FlowRow(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = stringResource(R.string.judul_hasil_deskripsi_ai),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.small,
                  ) {
                    Text(
                      text = stringResource(R.string.jumlah_kata_deskripsi, wordCount),
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }

                SelectionContainer {
                  Text(
                    text = generatedText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("ai_generated_description_text"),
                  )
                }

                if (uiState is DescriptionAiUiState.Success) {
                  Spacer(modifier = Modifier.height(2.dp))
                  OutlinedButton(
                    onClick = {
                      clipboardManager.setText(AnnotatedString(generatedText))
                      val pesanSalin = context.getString(R.string.snackbar_deskripsi_disalin)
                      coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                          message = pesanSalin,
                          duration = SnackbarDuration.Short,
                        )
                      }
                    },
                    modifier =
                      Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("copy_ai_description_button"),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.ContentCopy,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = stringResource(R.string.tombol_salin_deskripsi),
                      style = MaterialTheme.typography.labelLarge,
                    )
                  }
                }
              }
            }
          }

          is DescriptionAiUiState.Error -> {
            Card(
              shape = MaterialTheme.shapes.medium,
              colors =
                CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.errorContainer,
                ),
              modifier = Modifier.testTag("ai_error_card"),
            ) {
              Column(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Text(
                  text = uiState.message,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                OutlinedButton(
                  onClick = kirimPermintaanAi,
                  modifier =
                    Modifier
                      .defaultMinSize(minHeight = 48.dp)
                      .testTag("retry_ai_button"),
                  shape = MaterialTheme.shapes.small,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.onErrorContainer),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = stringResource(R.string.tombol_coba_lagi),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun AdminDescriptionPreview() {
  KopiBukitTheme {
    AdminDescriptionContent(
      uiState =
        DescriptionAiUiState.Success(
          "Biji kopi lanang Lampung pilihan dengan aroma cokelat panggang yang hangat dan pekat.",
        ),
      onGenerateClick = { _, _ -> },
      onBackClick = {},
    )
  }
}
