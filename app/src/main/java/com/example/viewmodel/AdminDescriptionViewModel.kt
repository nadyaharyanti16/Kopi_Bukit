package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AdminDescriptionVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

/**
 * State UI untuk proses pembuatan deskripsi produk menggunakan Gemini via Firebase AI Logic.
 */
sealed interface DescriptionAiUiState {
  data object Idle : DescriptionAiUiState

  data object Loading : DescriptionAiUiState

  data class Streaming(val text: String) : DescriptionAiUiState

  data class Success(val text: String) : DescriptionAiUiState

  data class Error(val message: String) : DescriptionAiUiState
}

/**
 * ViewModel layar admin pembuat deskripsi produk dengan Gemini melalui Firebase AI Logic.
 * Menggunakan model utama gemini-4-hydrogen (ThinkingLevel.LOW) dengan cadangan otomatis
 * ke gemini-3.5-flash-lite (ThinkingLevel.MINIMAL) saat terjadi kendala sementara.
 */
class AdminDescriptionViewModel : ViewModel() {

  private val systemInstructionContent =
    content {
      text(
        "Kamu adalah penulis katalog untuk toko UMKM Kopi Bukit khas Lampung. " +
          "Tulis tepat satu kalimat deskripsi produk yang hangat, menggugah selera, dan menarik " +
          "dalam bahasa Indonesia dengan maksimal 20 kata. " +
          "Keluarkan hanya kalimat deskripsi polos tanpa tanda kutip, tanpa label, dan tanpa daftar bullet.",
      )
    }

  private fun createModel(
    modelName: String,
    level: ThinkingLevel,
  ): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          thinkingConfig =
            thinkingConfig {
              thinkingLevel = level
            }
        },
      systemInstruction = systemInstructionContent,
    )

  // Inisialisasi lazy agar Firebase.ai hanya dievaluasi saat inferensi pertama dijalankan.
  private val primaryModel by lazy {
    createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
  }

  private val _uiState = MutableStateFlow<DescriptionAiUiState>(DescriptionAiUiState.Idle)

  /** Aliran state hasil pembuatan deskripsi AI yang diamati oleh layar admin. */
  val uiState: StateFlow<DescriptionAiUiState> = _uiState.asStateFlow()

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Model utama melewati batas waktu ${PRIMARY_TIMEOUT_MS}ms; beralih ke cadangan", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Model utama mengalami kendala sementara; beralih ke cadangan", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  /**
   * Memanggil Gemini secara streaming untuk menghasilkan satu kalimat deskripsi produk
   * dalam bahasa Indonesia (maksimal 20 kata) berdasarkan nama produk dan bahan utama.
   */
  fun generateProductDescription(
    productName: String,
    mainIngredients: String,
  ) {
    val namaBersih = productName.trim()
    val bahanBersih = mainIngredients.trim()
    if (namaBersih.isEmpty() || bahanBersih.isEmpty()) return

    val prompt =
      "Buatkan tepat satu kalimat deskripsi produk yang menarik dalam bahasa Indonesia " +
        "(maksimal 20 kata) untuk katalog Kopi Bukit.\n" +
        "Nama produk: $namaBersih\n" +
        "Bahan utama: $bahanBersih"

    viewModelScope.launch {
      _uiState.value = DescriptionAiUiState.Loading
      try {
        val fullText =
          runWithFallback { model ->
            _uiState.value = DescriptionAiUiState.Loading
            val accumulatedText = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
              val delta = chunk.text
              if (!delta.isNullOrEmpty()) {
                accumulatedText.append(delta)
                _uiState.value = DescriptionAiUiState.Streaming(accumulatedText.toString().trim())
              }
            }
            accumulatedText.toString().trim()
          }

        if (fullText.isNotBlank()) {
          _uiState.value = DescriptionAiUiState.Success(fullText)
        } else {
          _uiState.value =
            DescriptionAiUiState.Error(
              "Gemini mengembalikan deskripsi kosong. Silakan coba lagi.",
            )
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Pembuatan deskripsi melewati batas waktu setelah model cadangan", e)
        _uiState.value =
          DescriptionAiUiState.Error(
            "Permintaan melewati batas waktu. Periksa koneksi internet lalu coba lagi.",
          )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Gagal membuat deskripsi produk lewat Firebase AI Logic", e)
        _uiState.value =
          DescriptionAiUiState.Error(
            e.localizedMessage ?: "Gagal terhubung ke layanan Gemini. Silakan coba lagi.",
          )
      }
    }
  }
}
