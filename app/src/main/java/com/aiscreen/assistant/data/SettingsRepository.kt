package com.aiscreen.assistant.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aiscreen.assistant.domain.AiConfig
import com.aiscreen.assistant.domain.AiProviderType
import com.aiscreen.assistant.domain.ExplanationLanguage
import com.aiscreen.assistant.domain.FlashAnimation
import com.aiscreen.assistant.domain.FlashPosition
import com.aiscreen.assistant.domain.FlashShape
import com.aiscreen.assistant.domain.OcrLanguageMode
import com.aiscreen.assistant.domain.OverlayMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "assistant_settings")

class SettingsRepository(private val context: Context) {

    val configFlow: Flow<AiConfig> = context.dataStore.data.map { p ->
        val provider = runCatching {
            AiProviderType.valueOf(p[PROVIDER] ?: AiProviderType.GEMINI.name)
        }.getOrDefault(AiProviderType.GEMINI)

        val language = runCatching {
            OcrLanguageMode.valueOf(p[LANGUAGE_MODE] ?: OcrLanguageMode.BILINGUAL.name)
        }.getOrDefault(OcrLanguageMode.BILINGUAL)

        val expLang = runCatching {
            ExplanationLanguage.valueOf(p[EXP_LANGUAGE] ?: ExplanationLanguage.AUTO.name)
        }.getOrDefault(ExplanationLanguage.AUTO)

        val overlayMode = runCatching {
            OverlayMode.valueOf(p[OVERLAY_MODE] ?: OverlayMode.FULL.name)
        }.getOrDefault(OverlayMode.FULL)

        val flashShape = runCatching {
            FlashShape.valueOf(p[FLASH_SHAPE] ?: FlashShape.CIRCLE.name)
        }.getOrDefault(FlashShape.CIRCLE)

        val flashPos = runCatching {
            FlashPosition.valueOf(p[FLASH_POS] ?: FlashPosition.TOP_CENTER.name)
        }.getOrDefault(FlashPosition.TOP_CENTER)

        val flashAnim = runCatching {
            FlashAnimation.valueOf(p[FLASH_ANIM] ?: FlashAnimation.PULSE.name)
        }.getOrDefault(FlashAnimation.PULSE)

        AiConfig(
            provider = provider,
            model = p[MODEL] ?: provider.defaultModel,
            baseUrl = p[BASE_URL] ?: provider.defaultBaseUrl,
            temperature = p[TEMPERATURE] ?: 0.1f,
            maxTokens = p[MAX_TOKENS] ?: 384,
            timeoutMs = p[TIMEOUT_MS] ?: 20_000L,
            captureIntervalMs = p[CAPTURE_INTERVAL_MS] ?: 950L,
            frameDiffThresholdPct = p[FRAME_DIFF_PCT] ?: 1.2f,
            languageMode = language,
            explanationLanguage = expLang,
            overlayMode = overlayMode,
            overlayColorHex = p[OVERLAY_COLOR_HEX] ?: "#38BDF8",
            overlayOpacity = (p[OVERLAY_OPACITY] ?: 0.90f).coerceIn(0.15f, 1.0f),
            flashDurationMs = (p[FLASH_DURATION_MS] ?: 2_400L).coerceIn(600L, 6_000L),
            flashSizeDp = (p[FLASH_SIZE_DP] ?: 64).coerceIn(40, 96),
            flashShape = flashShape,
            flashPosition = flashPos,
            flashOffsetYDp = (p[FLASH_OFFSET_Y_DP] ?: 88).coerceIn(12, 280),
            flashAnimation = flashAnim,
            flashShowConfidence = p[FLASH_SHOW_CONF] ?: false,
            flashShowGlow = p[FLASH_SHOW_GLOW] ?: true,
            hapticOnAnswer = p[HAPTIC_ON_ANSWER] ?: true,
            confidenceThreshold = p[CONFIDENCE_THRESHOLD] ?: 0.65,
            autoMinimizeWhenIdle = p[AUTO_MINIMIZE] ?: true,
            retentionLimit = p[RETENTION_LIMIT] ?: 50,
            enableCache = p[ENABLE_CACHE] ?: true,
            saveHistory = p[SAVE_HISTORY] ?: true
        )
    }

    suspend fun saveConfig(config: AiConfig) {
        context.dataStore.edit { p ->
            p[PROVIDER] = config.provider.name
            p[MODEL] = config.model.trim()
            p[BASE_URL] = config.baseUrl.trim()
            p[TEMPERATURE] = config.temperature.coerceIn(0f, 1f)
            p[MAX_TOKENS] = config.maxTokens.coerceIn(128, 2048)
            p[TIMEOUT_MS] = config.timeoutMs.coerceIn(3_000L, 45_000L)
            p[CAPTURE_INTERVAL_MS] = config.captureIntervalMs.coerceIn(650L, 10_000L)
            p[FRAME_DIFF_PCT] = config.frameDiffThresholdPct.coerceIn(0.4f, 20f)
            p[LANGUAGE_MODE] = config.languageMode.name
            p[EXP_LANGUAGE] = config.explanationLanguage.name
            p[OVERLAY_MODE] = config.overlayMode.name
            p[OVERLAY_COLOR_HEX] = config.overlayColorHex
            p[OVERLAY_OPACITY] = config.overlayOpacity.coerceIn(0.15f, 1.0f)
            p[FLASH_DURATION_MS] = config.flashDurationMs.coerceIn(600L, 6_000L)
            p[FLASH_SIZE_DP] = config.flashSizeDp.coerceIn(40, 96)
            p[FLASH_SHAPE] = config.flashShape.name
            p[FLASH_POS] = config.flashPosition.name
            p[FLASH_OFFSET_Y_DP] = config.flashOffsetYDp.coerceIn(12, 280)
            p[FLASH_ANIM] = config.flashAnimation.name
            p[FLASH_SHOW_CONF] = config.flashShowConfidence
            p[FLASH_SHOW_GLOW] = config.flashShowGlow
            p[HAPTIC_ON_ANSWER] = config.hapticOnAnswer
            p[CONFIDENCE_THRESHOLD] = config.confidenceThreshold.coerceIn(0.3, 0.95)
            p[AUTO_MINIMIZE] = config.autoMinimizeWhenIdle
            p[RETENTION_LIMIT] = config.retentionLimit.coerceIn(5, 250)
            p[ENABLE_CACHE] = config.enableCache
            p[SAVE_HISTORY] = config.saveHistory
        }
    }

    companion object {
        private val PROVIDER = stringPreferencesKey("provider")
        private val MODEL = stringPreferencesKey("model")
        private val BASE_URL = stringPreferencesKey("base_url")
        private val TEMPERATURE = floatPreferencesKey("temperature")
        private val MAX_TOKENS = intPreferencesKey("max_tokens")
        private val TIMEOUT_MS = longPreferencesKey("timeout_ms")
        private val CAPTURE_INTERVAL_MS = longPreferencesKey("capture_interval_ms")
        private val FRAME_DIFF_PCT = floatPreferencesKey("frame_diff_pct")
        private val LANGUAGE_MODE = stringPreferencesKey("language_mode")
        private val EXP_LANGUAGE = stringPreferencesKey("exp_language")
        private val OVERLAY_MODE = stringPreferencesKey("overlay_mode")
        private val OVERLAY_COLOR_HEX = stringPreferencesKey("overlay_color_hex")
        private val OVERLAY_OPACITY = floatPreferencesKey("overlay_opacity")
        private val FLASH_DURATION_MS = longPreferencesKey("flash_duration_ms")
        private val FLASH_SIZE_DP = intPreferencesKey("flash_size_dp")
        private val FLASH_SHAPE = stringPreferencesKey("flash_shape")
        private val FLASH_POS = stringPreferencesKey("flash_pos")
        private val FLASH_OFFSET_Y_DP = intPreferencesKey("flash_offset_y_dp")
        private val FLASH_ANIM = stringPreferencesKey("flash_anim")
        private val FLASH_SHOW_CONF = booleanPreferencesKey("flash_show_conf")
        private val FLASH_SHOW_GLOW = booleanPreferencesKey("flash_show_glow")
        private val HAPTIC_ON_ANSWER = booleanPreferencesKey("haptic_on_answer")
        private val CONFIDENCE_THRESHOLD = doublePreferencesKey("confidence_threshold")
        private val AUTO_MINIMIZE = booleanPreferencesKey("auto_minimize")
        private val RETENTION_LIMIT = intPreferencesKey("retention_limit")
        private val ENABLE_CACHE = booleanPreferencesKey("enable_cache")
        private val SAVE_HISTORY = booleanPreferencesKey("save_history")
    }
}