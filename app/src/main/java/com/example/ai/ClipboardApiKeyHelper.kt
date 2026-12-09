package com.example.ai

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Frictionless 1-tap Gemini API key onboarding:
 * opens Google AI Studio key creation page and safely detects copied API keys
 * from the system clipboard when the user returns.
 */
object ClipboardApiKeyHelper {

    private const val AI_STUDIO_API_KEY_URL = "https://aistudio.google.com/app/apikey"
    private val GEMINI_KEY_REGEX = Regex("\\b(AIza[0-9A-Za-z_-]{30,45})\\b")

    fun openGetFreeApiKeyPage(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AI_STUDIO_API_KEY_URL)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun extractGeminiKeyFromClipboard(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return null
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        val text = clip.getItemAt(0).coerceToText(context)?.toString()?.trim().orEmpty()
        if (text.isEmpty()) return null
        return GEMINI_KEY_REGEX.find(text)?.groupValues?.getOrNull(1)
    }
}
