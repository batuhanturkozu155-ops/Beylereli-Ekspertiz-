package com.example

import android.graphics.Bitmap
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
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data object Loading : ScanUiState
    data class Success(val item: RosaryItem) : ScanUiState
    data class Error(val message: String) : ScanUiState
}

class AiViewModel : ViewModel() {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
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
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun analyzeRosaryPhoto(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = ScanUiState.Loading
            try {
                val jsonString = runWithFallback { model ->
                    val prompt = content {
                        text("""Sen bir tesbih uzmanı ve mezat asistanısın. Gönderilen fotoğraftaki tesbihi incele ve yalnızca şu JSON formatında Türkçe yanıt ver:
{
  "name": "En olası tesbih türü (ör. Kuka Tesbih, Deve Kemiği Tesbih, Gürcü Oltusu, Erzurum Oltusu, Ateş Kehribar, Sıkma Kehribar / Katalin vb.)",
  "cat": "Kategori (Ağaç / Organik, Organik, Doğal Taş veya Kehribar / Reçine)",
  "conf": "Yüksek veya Orta veya İkinci Fotoğraf Önerilir",
  "ok": true,
  "alts": "Yakın ihtimaller",
  "summary": "Kısa ve net açıklama",
  "tip": "Gerekirse ikinci fotoğrafta neyin nasıl çekilmesi gerektiği",
  "care": ["Bakım adımı 1", "Bakım adımı 2"],
  "warn": ["Uyarı 1", "Uyarı 2"]
}
Tek fotoğraftan kesin ayrım yapılamayan durumlarda dürüstçe yakın ihtimalleri belirt. Markdown kod blokları olmadan ham JSON ver.""")
                        image(bitmap)
                    }
                    val response = model.generateContent(prompt)
                    response.text.orEmpty()
                }

                val cleanJson = jsonString.trim().removeSurrounding("```json", "```").removeSurrounding("```", "").trim()
                val jsonMatch = cleanJson.indexOf('{').let { start ->
                    val end = cleanJson.lastIndexOf('}')
                    if (start >= 0 && end > start) cleanJson.substring(start, end + 1) else cleanJson
                }

                val json = JSONObject(jsonMatch)
                val name = json.optString("name", "Tesbih Türü")
                val cat = json.optString("cat", "Genel")
                val conf = json.optString("conf", "Orta")
                val ok = json.optBoolean("ok", false)
                val alts = json.optString("alts", "Yakın türler için ikinci açı önerilir")
                val summary = json.optString("summary", "")
                val tip = json.optString("tip", "Farklı ışıkta yakın çekim deneyin.")
                
                val careArr = json.optJSONArray("care")
                val careList = mutableListOf<String>()
                if (careArr != null) {
                    for (i in 0 until careArr.length()) {
                        careList.add(careArr.getString(i))
                    }
                }
                if (careList.isEmpty()) careList.add("Kuru yumuşak bezle silin.")

                val warnArr = json.optJSONArray("warn")
                val warnList = mutableListOf<String>()
                if (warnArr != null) {
                    for (i in 0 until warnArr.length()) {
                        warnList.add(warnArr.getString(i))
                    }
                }
                if (warnList.isEmpty()) warnList.add("Kimyasal ve aşırı ısıdan kaçının.")

                val item = RosaryItem(
                    id = "ai_result",
                    name = name,
                    cat = cat,
                    conf = conf,
                    ok = ok,
                    alts = alts,
                    tip = tip,
                    summary = summary,
                    care = careList,
                    warn = warnList
                )
                _uiState.value = ScanUiState.Success(item)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Analysis timed out", e)
                _uiState.value = ScanUiState.Error("Analiz zaman aşımına uğradı. Lütfen tekrar deneyin.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Analysis failed", e)
                _uiState.value = ScanUiState.Error(e.localizedMessage ?: "Fotoğraf analizi başarısız oldu.")
            }
        }
    }

    fun selectPresetItem(item: RosaryItem) {
        _uiState.value = ScanUiState.Success(item)
    }

    fun resetState() {
        _uiState.value = ScanUiState.Idle
    }
}
