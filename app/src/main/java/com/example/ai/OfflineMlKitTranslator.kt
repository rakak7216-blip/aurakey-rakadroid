package com.example.ai

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Offline ML Kit Translation fallback (English <-> Bengali).
 * Automatically kicks in when no Gemini API key is configured, the device is offline,
 * or Gemini 2.5 Flash hits the 10-second timeout.
 */
object OfflineMlKitTranslator {

    private val bengaliScriptRegex = Regex("[\\u0980-\\u09FF]")

    suspend fun translateEnBn(inputText: String): Result<String> = withContext(Dispatchers.IO) {
        val clean = inputText.trim()
        if (clean.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Type or select text to translate."))
        }

        val isBengali = bengaliScriptRegex.containsMatchIn(clean)
        val sourceLang = if (isBengali) TranslateLanguage.BENGALI else TranslateLanguage.ENGLISH
        val targetLang = if (isBengali) TranslateLanguage.ENGLISH else TranslateLanguage.BENGALI

        val options = TranslatorOptions.Builder()
            .setSourceLanguage(sourceLang)
            .setTargetLanguage(targetLang)
            .build()
        val translator = Translation.getClient(options)

        try {
            withTimeout(12_000L) {
                val conditions = DownloadConditions.Builder().build()
                translator.downloadModelIfNeeded(conditions).awaitTask()
                val translated = translator.translate(clean).awaitTask().trim()
                if (translated.isEmpty()) {
                    Result.failure(IllegalStateException("Offline ML Kit translator returned empty output."))
                } else {
                    Result.success(translated)
                }
            }
        } catch (e: Exception) {
            val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Offline translation model unavailable (${e::class.simpleName})"
            Result.failure(IllegalStateException(detail, e))
        } finally {
            runCatching { translator.close() }
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exc ->
            if (cont.isActive) cont.resumeWithException(exc)
        }
        addOnCanceledListener {
            cont.cancel()
        }
    }
}
