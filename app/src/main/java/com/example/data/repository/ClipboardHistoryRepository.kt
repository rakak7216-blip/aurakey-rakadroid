package com.example.data.repository

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ClipboardEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.clipboardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aurakey_clipboard_history"
)

/**
 * Persistent Clipboard Manager storage supporting automatic capture of the latest
 * 20 copied text entries while preserving pinned items at the top.
 */
class ClipboardHistoryRepository(private val context: Context) {

    private object Keys {
        val CLIPBOARD_ENTRIES_JSON = stringPreferencesKey("clipboard_entries_json")
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val entriesFlow: Flow<List<ClipboardEntry>> = context.clipboardDataStore.data.map { prefs ->
        decodeEntries(prefs[Keys.CLIPBOARD_ENTRIES_JSON]).sortedEntries()
    }

    suspend fun addClip(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        context.clipboardDataStore.edit { prefs ->
            val current = decodeEntries(prefs[Keys.CLIPBOARD_ENTRIES_JSON]).toMutableList()
            val existingIndex = current.indexOfFirst { it.text == text }
            val now = System.currentTimeMillis()

            val updatedEntry = if (existingIndex >= 0) {
                val existing = current.removeAt(existingIndex)
                existing.copy(timestampMs = now)
            } else {
                ClipboardEntry(
                    id = UUID.randomUUID().toString(),
                    text = text,
                    timestampMs = now,
                    isPinned = false
                )
            }

            current.add(0, updatedEntry)
            prefs[Keys.CLIPBOARD_ENTRIES_JSON] = json.encodeToString(trimToMaxEntries(current))
        }
    }

    suspend fun togglePin(entryId: String) {
        context.clipboardDataStore.edit { prefs ->
            val current = decodeEntries(prefs[Keys.CLIPBOARD_ENTRIES_JSON]).map { entry ->
                if (entry.id == entryId) entry.copy(isPinned = !entry.isPinned) else entry
            }
            prefs[Keys.CLIPBOARD_ENTRIES_JSON] = json.encodeToString(trimToMaxEntries(current))
        }
    }

    suspend fun deleteEntry(entryId: String) {
        context.clipboardDataStore.edit { prefs ->
            val filtered = decodeEntries(prefs[Keys.CLIPBOARD_ENTRIES_JSON])
                .filterNot { it.id == entryId }
            prefs[Keys.CLIPBOARD_ENTRIES_JSON] = json.encodeToString(filtered.sortedEntries())
        }
    }

    suspend fun clearUnpinned() {
        context.clipboardDataStore.edit { prefs ->
            val pinnedOnly = decodeEntries(prefs[Keys.CLIPBOARD_ENTRIES_JSON])
                .filter { it.isPinned }
            prefs[Keys.CLIPBOARD_ENTRIES_JSON] = json.encodeToString(pinnedOnly.sortedEntries())
        }
    }

    fun readCurrentClipboardText(): String? {
        return runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return null
            val clip = cm.primaryClip ?: return null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val isSensitive = clip.description.extras
                    ?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true
                if (isSensitive) return null
            }
            if (clip.itemCount <= 0) return null
            clip.getItemAt(0).coerceToText(context)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun copyTextToSystemClipboard(text: String): Boolean {
        if (text.isBlank()) return false
        return runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return false
            cm.setPrimaryClip(ClipData.newPlainText("AuraKey", text))
            true
        }.getOrDefault(false)
    }

    private fun decodeEntries(rawJson: String?): List<ClipboardEntry> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            json.decodeFromString<List<ClipboardEntry>>(rawJson)
        }.getOrDefault(emptyList())
    }

    companion object {
        const val MAX_HISTORY_ITEMS = 20

        internal fun trimToMaxEntries(entries: List<ClipboardEntry>): List<ClipboardEntry> {
            val pinned = entries
                .filter { it.isPinned }
                .sortedByDescending { it.timestampMs }
                .take(MAX_HISTORY_ITEMS)
            val remainingSlots = (MAX_HISTORY_ITEMS - pinned.size).coerceAtLeast(0)
            val unpinned = entries
                .filter { !it.isPinned }
                .sortedByDescending { it.timestampMs }
                .take(remainingSlots)
            return pinned + unpinned
        }

        private fun List<ClipboardEntry>.sortedEntries(): List<ClipboardEntry> {
            return trimToMaxEntries(this)
        }
    }
}
