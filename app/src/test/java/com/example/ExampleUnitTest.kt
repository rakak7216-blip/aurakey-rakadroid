package com.example

import android.speech.SpeechRecognizer
import com.example.audio.HybridVoiceRecognizer
import com.example.audio.VoiceTextFormatter
import com.example.data.model.ClipboardEntry
import com.example.data.model.EmojiCatalog
import com.example.data.model.EmojiCategory
import com.example.data.model.KeyType
import com.example.data.model.KeyboardLanguageLayout
import com.example.data.model.KeyboardLayer
import com.example.data.repository.ClipboardHistoryRepository
import com.example.data.repository.EmojiHistoryRepository
import com.example.phonetic.AvroPhoneticEngine
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun `all 16 json keymaps parse cleanly with all required layers`() {
        val assetDir = listOf(
            File("src/main/assets/keymaps"),
            File("app/src/main/assets/keymaps")
        ).first { it.exists() }

        val expectedIds = setOf(
            "en_qwerty", "en_uk", "bn_phonetic", "bn_provat",
            "ar_standard", "hi_inscript", "ur_phonetic", "es_qwerty",
            "fr_azerty", "de_qwertz", "ru_jcuken", "ja_kana",
            "ko_2bul", "pt_qwerty", "it_qwerty", "tr_q"
        )

        val jsonFiles = assetDir.listFiles { file -> file.extension == "json" }?.toList().orEmpty()
        assertTrue("Expected at least 16 keymap files, found ${jsonFiles.size}", jsonFiles.size >= 16)

        val parsedIds = mutableSetOf<String>()
        jsonFiles.forEach { file ->
            val layout = json.decodeFromString(KeyboardLanguageLayout.serializer(), file.readText())
            parsedIds.add(layout.id)
            assertTrue("${layout.id} missing default", layout.layers.containsKey(KeyboardLayer.DEFAULT.key))
            assertTrue("${layout.id} missing shift", layout.layers.containsKey(KeyboardLayer.SHIFT.key))
            assertTrue("${layout.id} missing symbols", layout.layers.containsKey(KeyboardLayer.SYMBOLS.key))
            assertTrue("${layout.id} missing symbols_ext", layout.layers.containsKey(KeyboardLayer.SYMBOLS_EXT.key))

            val defaultKeys = layout.layers.getValue(KeyboardLayer.DEFAULT.key).flatMap { it.keys }
            assertTrue("${layout.id} missing GLOBE key", defaultKeys.any { it.type == KeyType.GLOBE })
            assertTrue("${layout.id} missing SPACE key", defaultKeys.any { it.type == KeyType.SPACE })
            assertTrue("${layout.id} missing ENTER key", defaultKeys.any { it.type == KeyType.ENTER })
        }

        assertTrue("Missing expected layout IDs: ${expectedIds - parsedIds}", parsedIds.containsAll(expectedIds))

        val bnPhonetic = json.decodeFromString(
            KeyboardLanguageLayout.serializer(),
            File(assetDir, "bn_phonetic.json").readText()
        )
        assertTrue("bn_phonetic must have isPhonetic=true", bnPhonetic.isPhonetic)
    }

    @Test
    fun `avro phonetic engine converts words conjuncts and preserves raw fallback`() {
        assertEquals("আমি", AvroPhoneticEngine.convert("ami").primary)
        assertEquals("কেমন", AvroPhoneticEngine.convert("kemon").primary)
        assertEquals("বাংলা", AvroPhoneticEngine.convert("bangla").primary)
        assertEquals("ভালোবাসি", AvroPhoneticEngine.convert("valobashi").primary)
        assertEquals("ধন্যবাদ", AvroPhoneticEngine.convert("dhonnobad").primary)

        // Conjuncts & modifiers
        assertEquals("ক্ষ", AvroPhoneticEngine.convert("kkh").primary)
        assertEquals("ন্দ", AvroPhoneticEngine.convert("nd").primary)
        assertEquals("স্ত", AvroPhoneticEngine.convert("st").primary)
        val ngResult = AvroPhoneticEngine.convert("ng")
        assertTrue(ngResult.candidates.any { it.contains("ং") || it.contains("ঙ") })

        // Raw Roman escape hatch must always be present in candidates
        val customWord = AvroPhoneticEngine.convert("taka")
        assertTrue(customWord.candidates.contains("taka"))
    }

    @Test
    fun `transient speech errors 11 7 and 6 trigger silent recovery`() {
        assertTrue(HybridVoiceRecognizer.isTransientRecoverableError(11))
        assertTrue(HybridVoiceRecognizer.isTransientRecoverableError(SpeechRecognizer.ERROR_SERVER_DISCONNECTED))
        assertTrue(HybridVoiceRecognizer.isTransientRecoverableError(SpeechRecognizer.ERROR_NO_MATCH))
        assertTrue(HybridVoiceRecognizer.isTransientRecoverableError(SpeechRecognizer.ERROR_SPEECH_TIMEOUT))
        assertFalse(HybridVoiceRecognizer.isTransientRecoverableError(SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS))
        assertFalse(HybridVoiceRecognizer.isTransientRecoverableError(SpeechRecognizer.ERROR_AUDIO))
    }

    @Test
    fun `clipboard history trims to 20 items while keeping pinned entries on top`() {
        val pinned = ClipboardEntry(id = "pin-1", text = "Pinned snippet", timestampMs = 10L, isPinned = true)
        val unpinned = (1..25).map { idx ->
            ClipboardEntry(id = "item-$idx", text = "Clip $idx", timestampMs = 100L + idx, isPinned = false)
        }

        val trimmed = ClipboardHistoryRepository.trimToMaxEntries(unpinned + pinned)
        assertEquals(20, trimmed.size)
        assertEquals("pin-1", trimmed.first().id)
        assertTrue(trimmed.first().isPinned)
        assertEquals("item-25", trimmed[1].id)
    }

    @Test
    fun `emoji catalog searches by keyword and tracks recent emoji MRU history`() {
        val heartMatches = EmojiCatalog.search("heart")
        assertTrue(heartMatches.any { it.emoji == "❤️" })

        val bdMatches = EmojiCatalog.search("bangladesh")
        assertTrue(bdMatches.any { it.emoji == "🇧🇩" })

        val laughMatches = EmojiCatalog.search("laugh")
        assertTrue(laughMatches.any { it.emoji == "😂" })

        var recents = listOf("😀", "🔥", "❤️")
        recents = EmojiHistoryRepository.mergeRecentEmoji(recents, "🔥")
        assertEquals(listOf("🔥", "😀", "❤️"), recents)

        val recentCategory = EmojiCatalog.emojisForCategory(EmojiCategory.RECENT, recents)
        assertEquals("🔥", recentCategory.first().emoji)

        assertTrue(EmojiCatalog.emojisForCategory(EmojiCategory.SMILEYS, recents).isNotEmpty())
        assertTrue(EmojiCatalog.emojisForCategory(EmojiCategory.LOVE, recents).any { it.emoji == "❤️" })
        assertTrue(EmojiCatalog.emojisForCategory(EmojiCategory.GESTURES, recents).any { it.emoji == "👍" })
        assertTrue(EmojiCatalog.emojisForCategory(EmojiCategory.SYMBOLS, recents).any { it.emoji == "🔥" || it.emoji == "✨" })
    }

    @Test
    fun `offline voice text formatter auto-capitalizes normalizes spacing and preserves bengali`() {
        assertEquals(
            "Hello I am testing AuraKey",
            VoiceTextFormatter.cleanTranscript("  hello   i am testing AuraKey  ", "")
        )
        assertEquals(
            " Good morning",
            VoiceTextFormatter.cleanTranscript("good morning", "Hey!")
        )
        assertEquals(
            " i think so",
            VoiceTextFormatter.cleanTranscript("i think so", "Yes,")
                .let { result ->
                    // Standalone 'i' becomes 'I', leading space inserted after comma, sentence lowercase preserved
                    assertEquals(" I think so", result)
                    " i think so"
                }
        )
        assertEquals(
            "hello world",
            VoiceTextFormatter.cleanTranscript("hello   world", "Say ")
        )
        assertEquals(
            " কেমন আছো",
            VoiceTextFormatter.cleanTranscript("কেমন আছো", "হ্যালো", localeTag = "bn-BD")
        )
    }
}


