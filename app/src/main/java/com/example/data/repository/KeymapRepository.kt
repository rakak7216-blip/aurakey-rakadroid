package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.model.KeyboardLanguageLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private const val TAG = "KeymapRepository"
private const val KEYMAPS_DIR = "keymaps"

/**
 * Loads modular JSON keyboard layouts from assets/keymaps/ and caches them in memory.
 * Easily extensible: drop any new <lang>.json into assets/keymaps/ to register a new language.
 */
class KeymapRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private var cachedLayouts: List<KeyboardLanguageLayout>? = null

    suspend fun loadAvailableLayouts(): List<KeyboardLanguageLayout> = withContext(Dispatchers.IO) {
        cachedLayouts?.let { return@withContext it }

        val assetFiles = context.assets.list(KEYMAPS_DIR)
            ?.filter { it.endsWith(".json") }
            ?.sortedBy { if (it.startsWith("en_")) 0 else 1 }
            ?: emptyList()

        val loaded = assetFiles.mapNotNull { fileName ->
            runCatching {
                val raw = context.assets.open("$KEYMAPS_DIR/$fileName")
                    .bufferedReader()
                    .use { it.readText() }
                json.decodeFromString(KeyboardLanguageLayout.serializer(), raw)
            }.onFailure { err ->
                Log.e(TAG, "Failed to parse keymap $fileName", err)
            }.getOrNull()
        }

        val priorityOrder = listOf("en_qwerty", "en_uk", "bn_phonetic", "bn_provat")
        val sorted = loaded.sortedWith(
            compareBy<KeyboardLanguageLayout> { layout ->
                val idx = priorityOrder.indexOf(layout.id)
                if (idx >= 0) idx else Int.MAX_VALUE
            }.thenBy { it.displayName }
        )

        cachedLayouts = sorted
        sorted
    }

    fun parseCustomLayout(rawJson: String): Result<KeyboardLanguageLayout> = runCatching {
        json.decodeFromString(KeyboardLanguageLayout.serializer(), rawJson)
    }
}
