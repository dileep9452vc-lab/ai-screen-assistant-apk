package com.aiscreen.assistant.ai

import com.aiscreen.assistant.domain.AiConfig
import com.aiscreen.assistant.domain.AssistantAnswer
import com.aiscreen.assistant.domain.StructuredQuestion
import kotlinx.serialization.json.Json

interface AiProvider {
    suspend fun solveQuestion(
        question: StructuredQuestion,
        config: AiConfig,
        apiKey: String
    ): Result<AssistantAnswer>
}

object AiJsonContract {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    val systemPrompt = """
        You are a concise, accurate educational screen assistant.
        Analyze the extracted question and options.
        Return ONLY valid JSON matching this schema:
        {
          "question": "cleaned question text",
          "detected_options": {"A": "...", "B": "...", "C": "...", "D": "..."},
          "suggested_answer": "A|B|C|D or short answer or UNCERTAIN",
          "answer_text": "exact text of the correct option",
          "confidence": 0.0 to 1.0,
          "explanation": "one short sentence explaining the answer",
          "is_uncertain": false
        }
        If the question or options are ambiguous or incomplete, set suggested_answer to "UNCERTAIN" and is_uncertain to true.
    """.trimIndent()

    fun buildUserPrompt(q: StructuredQuestion): String = buildString {
        appendLine("Language: ${q.language}")
        appendLine("Question: ${q.question}")
        if (q.detectedOptions.isNotEmpty()) {
            appendLine("Options:")
            q.detectedOptions.forEach { (k, v) -> appendLine("$k. $v") }
        }
    }

    fun parseAndValidate(rawJson: String, threshold: Double): AssistantAnswer {
        val cleaned = rawJson
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val parsed = json.decodeFromString(AssistantAnswer.serializer(), cleaned)
        val clamped = parsed.confidence.coerceIn(0.0, 1.0)
        val uncertain = parsed.isUncertain ||
            parsed.suggestedAnswer.equals("UNCERTAIN", ignoreCase = true) ||
            clamped < threshold
        return parsed.copy(confidence = clamped, isUncertain = uncertain)
    }
}