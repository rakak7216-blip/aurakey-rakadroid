package com.example.ai

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiKeyboardAssistant"
private const val MODEL_ID = "gemini-2.5-flash"
private const val AI_TIMEOUT_MS = 10_000L

enum class AiTextAction(val label: String) {
    FIX_GRAMMAR("Fix Grammar"),
    TRANSLATE("EN ↔ BN"),
    SMART_REPLY("Smart Reply")
}

data class AiActionOutcome(
    val text: String,
    val sourceLabel: String,
    val usedFallback: Boolean = false
)

/**
 * Stage 2 of the 2-Stage Hybrid Voice & AI Pipeline:
 * Sends ONLY lightweight clean text to gemini-2.5-flash with a strict 10-second timeout,
 * automatically falling back to offline ML Kit Translate (for EN <-> BN) or raw voice
 * transcripts if offline or without an API key, and never returning generic "Unexpected error".
 */
class GeminiKeyboardAssistant {

    private fun buildModel(
        apiKey: String,
        systemPrompt: String,
        temperature: Float = 0.25f
    ): GenerativeModel {
        return GenerativeModel(
            modelName = MODEL_ID,
            apiKey = apiKey.trim(),
            generationConfig = generationConfig {
                this.temperature = temperature
                maxOutputTokens = 1024
            },
            systemInstruction = content { text(systemPrompt) }
        )
    }

    suspend fun runTextAction(
        apiKey: String,
        action: AiTextAction,
        inputText: String
    ): Result<AiActionOutcome> = withContext(Dispatchers.IO) {
        val cleanInput = inputText.trim()
        if (cleanInput.isEmpty()) {
            return@withContext Result.failure(
                IllegalArgumentException("Type or select some text first.")
            )
        }

        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext handleNoKeyOrFallback(
                action = action,
                cleanInput = cleanInput,
                cloudFailure = IllegalStateException("No Gemini API key set — tap Key icon to add one.")
            )
        }

        val systemInstruction = when (action) {
            AiTextAction.FIX_GRAMMAR -> """
                You are an expert bilingual copy-editor inside a mobile keyboard.
                Fix spelling, grammar, punctuation, and awkward phrasing in the user's text while preserving the original meaning, tone, and language (English, Bengali, or Banglish).
                Output ONLY the corrected text with no explanations, quotes, or markdown.
            """.trimIndent()

            AiTextAction.TRANSLATE -> """
                You are a fluent English and Bengali translator inside a mobile keyboard.
                If the input is predominantly English (or romanized Banglish), translate it naturally into idiomatic Bengali (বাংলা).
                If the input is predominantly Bengali (বাংলা), translate it naturally into idiomatic English.
                Output ONLY the translated text with no explanations, labels, or markdown.
            """.trimIndent()

            AiTextAction.SMART_REPLY -> """
                You are an intelligent messaging assistant inside a mobile keyboard.
                Read the provided message or draft context and write one concise, natural, polite reply ready to send.
                Match the language of the context (English or Bengali).
                Output ONLY the reply text with no quotes, prefixes, or markdown.
            """.trimIndent()
        }

        try {
            val model = buildModel(cleanKey, systemInstruction)
            val response = withTimeout(AI_TIMEOUT_MS) {
                model.generateContent(cleanInput)
            }
            val output = response.text?.trim().orEmpty()
            if (output.isBlank()) {
                handleNoKeyOrFallback(
                    action = action,
                    cleanInput = cleanInput,
                    cloudFailure = IllegalStateException("Gemini 2.5 Flash returned an empty response.")
                )
            } else {
                Result.success(AiActionOutcome(text = output, sourceLabel = action.label))
            }
        } catch (tce: TimeoutCancellationException) {
            Log.w(TAG, "${action.name} timed out after 10s", tce)
            handleNoKeyOrFallback(
                action = action,
                cleanInput = cleanInput,
                cloudFailure = IllegalStateException("Gemini timed out after 10s — check internet connection", tce)
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "Text action ${action.name} failed", e)
            val readable = formatReadableError(e)
            handleNoKeyOrFallback(
                action = action,
                cleanInput = cleanInput,
                cloudFailure = IllegalStateException(readable, e)
            )
        }
    }

    suspend fun verifyApiKey(apiKey: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("API key cannot be empty."))
        }
        try {
            val model = buildModel(apiKey = cleanKey, systemPrompt = "Reply with OK only.")
            val response = withTimeout(AI_TIMEOUT_MS) {
                model.generateContent("Ping")
            }
            if (!response.text.isNullOrBlank()) {
                Result.success("Connected to $MODEL_ID")
            } else {
                Result.failure(IllegalStateException("Empty response from $MODEL_ID"))
            }
        } catch (tce: TimeoutCancellationException) {
            Result.failure(IllegalStateException("Timed out after 10s verifying Gemini API key", tce))
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "API key verification failed", e)
            Result.failure(IllegalStateException(formatReadableError(e), e))
        }
    }

    private suspend fun handleNoKeyOrFallback(
        action: AiTextAction,
        cleanInput: String,
        cloudFailure: Throwable
    ): Result<AiActionOutcome> {
        if (action == AiTextAction.TRANSLATE) {
            val offlineResult = OfflineMlKitTranslator.translateEnBn(cleanInput)
            offlineResult.onSuccess { translated ->
                return Result.success(
                    AiActionOutcome(
                        text = translated,
                        sourceLabel = "Offline ML Kit EN ↔ BN",
                        usedFallback = true
                    )
                )
            }
        }
        return Result.failure(cloudFailure)
    }

    private fun formatReadableError(e: Exception): String {
        val msg = e.localizedMessage?.trim().orEmpty()
        if (msg.isNotEmpty() && !msg.contains("unexpected", ignoreCase = true)) {
            return msg
        }
        val causeMsg = e.cause?.localizedMessage?.trim().orEmpty()
        if (causeMsg.isNotEmpty() && !causeMsg.contains("unexpected", ignoreCase = true)) {
            return causeMsg
        }
        return "${e::class.simpleName ?: "NetworkException"} communicating with $MODEL_ID"
    }
}
