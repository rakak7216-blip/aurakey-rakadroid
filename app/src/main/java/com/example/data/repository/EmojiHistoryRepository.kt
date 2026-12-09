package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.emojiHistoryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aurakey_emoji_history"
)

/**
 * Persistent Recent Emoji History store keeping up to 32 most recently used emojis
 * in MRU order across IME restarts.
 */
class EmojiHistoryRepository(private val context: Context) {

    private object Keys {
        val RECENT_EMOJIS_JSON = stringPreferencesKey("recent_emojis_json")
    }

    private val json = Json { ignoreUnknownKeys = true }

    val recentEmojisFlow: Flow<List<String>> = context.emojiHistoryDataStore.data.map { prefs ->
        decode(prefs[Keys.RECENT_EMOJIS_JSON])
    }

    suspend fun recordEmojiUsed(emoji: String) {
        if (emoji.isBlank()) return
        context.emojiHistoryDataStore.edit { prefs ->
            val current = decode(prefs[Keys.RECENT_EMOJIS_JSON])
            val updated = mergeRecentEmoji(current, emoji)
            prefs[Keys.RECENT_EMOJIS_JSON] = json.encodeToString(updated)
        }
    }

    suspend fun clearRecent() {
        context.emojiHistoryDataStore.edit { prefs ->
            prefs[Keys.RECENT_EMOJIS_JSON] = "[]"
        }
    }

    private fun decode(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
    }

    companion object {
        const val MAX_RECENT_EMOJIS = 32

        internal fun mergeRecentEmoji(current: List<String>, emoji: String): List<String> {
            return (listOf(emoji) + current.filterNot { it == emoji }).take(MAX_RECENT_EMOJIS)
        }
    }
}
