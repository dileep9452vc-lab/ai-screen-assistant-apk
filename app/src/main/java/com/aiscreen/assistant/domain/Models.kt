package com.aiscreen.assistant.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class AiProviderType(val displayName: String, val defaultBaseUrl: String, val defaultModel: String) {
    GEMINI("Google Gemini", "https://generativelanguage.googleapis.com/v1beta", "gemini-2.5-flash-lite"),
    OPENAI_COMPATIBLE("OpenAI-Compatible", "https://api.openai.com/v1", "gpt-4o-mini"),
    ANTHROPIC("Anthropic Claude", "https://api.anthropic.com/v1", "claude-3-5-haiku-latest"),
    CUSTOM("Custom Endpoint", "https://example.com/v1", "custom-model")
}

enum class OcrLanguageMode(val label: String) {
    AUTO("Auto"),
    ENGLISH("English"),
    HINDI("Hindi"),
    BILINGUAL("Hindi + English")
}

enum class OverlayMode(val label: String) {
    FULL("Full"),
    FLASH("Flash"),
    OFF("Off")
}

enum class FlashShape(val label: String) {
    CIRCLE("Circle"),
    SQUIRCLE("Squircle"),
    PILL("Pill"),
    MINIMAL("Minimal")
}

enum class FlashPosition(val label: String) {
    TOP_LEFT("TL"),
    TOP_CENTER("TC"),
    TOP_RIGHT("TR"),
    CENTER("C"),
    BOTTOM_LEFT("BL"),
    BOTTOM_CENTER("BC"),
    BOTTOM_RIGHT("BR")
}

enum class FlashAnimation(val label: String) {
    PULSE("Pulse"),
    FADE("Fade"),
    GLOW("Glow"),
    INSTANT("Instant")
}

enum class ExplanationLanguage(val label: String) {
    AUTO("Auto"),
    ENGLISH("English"),
    HINDI("Hindi")
}

object OverlayColorPresets {
    val ALL: List<Pair<String, String>> = listOf(
        "Cyan" to "#38BDF8",
        "Emerald" to "#22C55E",
        "Violet" to "#8B5CF6",
        "Amber" to "#F59E0B",
        "Rose" to "#F43F5E",
        "White" to "#F8FAFC",
        "Lime" to "#84CC16",
        "Stealth" to "#64748B"
    )
}

@Serializable
data class StructuredQuestion(
    val question: String,
    @SerialName("detected_options") val detectedOptions: Map<String, String> = emptyMap(),
    val language: String = "en",
    val isMath: Boolean = false,
    val fingerprint: String = ""
)

@Serializable
data class AssistantAnswer(
    val question: String = "",
    @SerialName("detected_options") val detectedOptions: Map<String, String> = emptyMap(),
    @SerialName("suggested_answer") val suggestedAnswer: String = "UNCERTAIN",
    @SerialName("answer_text") val answerText: String = "",
    val confidence: Double = 0.0,
    val explanation: String = "",
    @SerialName("is_uncertain") val isUncertain: Boolean = false
)

data class AiConfig(
    val provider: AiProviderType = AiProviderType.GEMINI,
    val model: String = provider.defaultModel,
    val baseUrl: String = provider.defaultBaseUrl,
    val temperature: Float = 0.1f,
    val maxTokens: Int = 384,
    val timeoutMs: Long = 20_000L,
    val captureIntervalMs: Long = 950L,
    val frameDiffThresholdPct: Float = 1.2f,
    val languageMode: OcrLanguageMode = OcrLanguageMode.BILINGUAL,
    val explanationLanguage: ExplanationLanguage = ExplanationLanguage.AUTO,
    val overlayMode: OverlayMode = OverlayMode.FULL,
    val overlayColorHex: String = "#38BDF8",
    val overlayOpacity: Float = 0.90f,
    val flashDurationMs: Long = 2_400L,
    val flashSizeDp: Int = 64,
    val flashShape: FlashShape = FlashShape.CIRCLE,
    val flashPosition: FlashPosition = FlashPosition.TOP_CENTER,
    val flashOffsetYDp: Int = 88,
    val flashAnimation: FlashAnimation = FlashAnimation.PULSE,
    val flashShowConfidence: Boolean = false,
    val flashShowGlow: Boolean = true,
    val hapticOnAnswer: Boolean = true,
    val confidenceThreshold: Double = 0.65,
    val autoMinimizeWhenIdle: Boolean = true,
    val retentionLimit: Int = 50,
    val enableCache: Boolean = true,
    val saveHistory: Boolean = true
)

sealed interface AssistantStatus {
    data object Idle : AssistantStatus
    data object Listening : AssistantStatus
    data object Analyzing : AssistantStatus
    data class Answered(val answer: AssistantAnswer, val latencyMs: Long, val fromCache: Boolean) : AssistantStatus
    data class Error(val message: String) : AssistantStatus
}