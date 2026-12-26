package com.aiscreen.assistant.ui

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aiscreen.assistant.AssistantApp
import com.aiscreen.assistant.ai.AiProvider
import com.aiscreen.assistant.ai.AnthropicProvider
import com.aiscreen.assistant.ai.GeminiProvider
import com.aiscreen.assistant.ai.OpenAiCompatibleProvider
import com.aiscreen.assistant.capture.FrameBus
import com.aiscreen.assistant.data.AnswerHistoryEntity
import com.aiscreen.assistant.domain.AiConfig
import com.aiscreen.assistant.domain.AiProviderType
import com.aiscreen.assistant.domain.AssistantStatus
import com.aiscreen.assistant.ocr.QuestionRecognitionEngine
import com.aiscreen.assistant.overlay.OverlayService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

class AssistantViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AssistantApp
    private val ocrEngine = QuestionRecognitionEngine()

    val config: StateFlow<AiConfig> = app.settings.configFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AiConfig())

    val history = app.database.historyDao().observeRecent(100)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _status = MutableStateFlow<AssistantStatus>(AssistantStatus.Idle)
    val status: StateFlow<AssistantStatus> = _status.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private var lastFingerprint: String = ""
    private var activeRequestJob: Job? = null

    init {
        FrameBus.setListener { bitmap -> handleCapturedFrame(bitmap) }
    }

    fun setRunning(running: Boolean) {
        _isRunning.value = running
        _status.value = if (running) AssistantStatus.Listening else AssistantStatus.Idle
        if (!running) {
            activeRequestJob?.cancel()
            lastFingerprint = ""
        }
    }

    fun saveConfig(updated: AiConfig, rawApiKey: String?) {
        viewModelScope.launch {
            app.settings.saveConfig(updated)
            if (rawApiKey != null) {
                app.credentialStore.saveApiKey(updated.provider.name, rawApiKey)
            }
        }
    }

    fun hasKeyFor(provider: AiProviderType): Boolean = app.credentialStore.hasApiKey(provider.name)

    fun setVerified(id: Long, verified: Boolean?) {
        viewModelScope.launch { app.database.historyDao().setVerified(id, verified) }
    }

    fun clearHistory() {
        viewModelScope.launch { app.database.historyDao().clearAll() }
    }

    private fun handleCapturedFrame(bitmap: Bitmap) {
        if (!_isRunning.value) {
            bitmap.recycle()
            return
        }
        viewModelScope.launch {
            try {
                val cfg = config.value
                val question = ocrEngine.recognizeQuestion(bitmap, cfg.languageMode)
                if (question == null) {
                    if (cfg.autoMinimizeWhenIdle) updateOverlay(active = true, hasQuestion = false)
                    return@launch
                }
                if (question.fingerprint == lastFingerprint) return@launch
                lastFingerprint = question.fingerprint

                if (cfg.enableCache) {
                    val cached = app.database.historyDao().findCached(
                        question.fingerprint,
                        System.currentTimeMillis() - 60 * 60_000L
                    )
                    if (cached != null) {
                        updateOverlay(true, true, cached.suggestedAnswer, (cached.confidence * 100).toInt())
                        return@launch
                    }
                }

                activeRequestJob?.cancel()
                activeRequestJob = launch {
                    _status.value = AssistantStatus.Analyzing
                    val started = System.currentTimeMillis()
                    val provider = providerFor(cfg.provider)
                    val apiKey = app.credentialStore.readApiKey(cfg.provider.name)
                    val result = provider.solveQuestion(question, cfg, apiKey)
                    val elapsed = System.currentTimeMillis() - started

                    result.onSuccess { answer ->
                        _status.value = AssistantStatus.Answered(answer, elapsed, false)
                        updateOverlay(true, !answer.isUncertain, answer.suggestedAnswer, (answer.confidence * 100).toInt())
                        if (cfg.saveHistory) {
                            app.database.historyDao().insert(
                                AnswerHistoryEntity(
                                    fingerprint = question.fingerprint,
                                    question = answer.question,
                                    optionsJson = JSONObject(answer.detectedOptions).toString(),
                                    suggestedAnswer = answer.suggestedAnswer,
                                    answerText = answer.answerText,
                                    confidence = answer.confidence,
                                    explanation = answer.explanation,
                                    isUncertain = answer.isUncertain,
                                    provider = cfg.provider.displayName,
                                    model = cfg.model,
                                    latencyMs = elapsed,
                                    fromCache = false
                                )
                            )
                            app.database.historyDao().trimToLimit(cfg.retentionLimit)
                        }
                    }.onFailure { err ->
                        _status.value = AssistantStatus.Error(err.message ?: "Request failed")
                    }
                }
            } finally {
                bitmap.recycle()
            }
        }
    }

    private fun providerFor(type: AiProviderType): AiProvider = when (type) {
        AiProviderType.GEMINI -> GeminiProvider()
        AiProviderType.OPENAI_COMPATIBLE, AiProviderType.CUSTOM -> OpenAiCompatibleProvider()
        AiProviderType.ANTHROPIC -> AnthropicProvider()
    }

    private fun updateOverlay(active: Boolean, hasQuestion: Boolean, answer: String = "", confidence: Int = 0) {
        val intent = Intent(getApplication(), OverlayService::class.java).apply {
            action = OverlayService.ACTION_UPDATE
            putExtra(OverlayService.EXTRA_ACTIVE, active)
            putExtra(OverlayService.EXTRA_HAS_QUESTION, hasQuestion)
            putExtra(OverlayService.EXTRA_ANSWER, answer)
            putExtra(OverlayService.EXTRA_CONFIDENCE, confidence)
        }
        getApplication<Application>().startService(intent)
    }

    override fun onCleared() {
        FrameBus.setListener(null)
        ocrEngine.close()
        super.onCleared()
    }
}