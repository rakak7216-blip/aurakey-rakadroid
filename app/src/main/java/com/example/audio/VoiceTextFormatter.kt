package com.example.audio

/**
 * Fast, 100% offline local transcript formatter applied immediately after
 * Android SpeechRecognizer finishes capturing speech (zero network/cloud API calls).
 */
object VoiceTextFormatter {

    private val sentenceEndChars = setOf('.', '!', '?', '।', '\n')
    private val noLeadingSpaceTrailingChars = setOf('(', '[', '{', '"', '\'', '/', '\n')
    private val standaloneIRegex = Regex("\\bi\\b")

    fun cleanTranscript(
        rawTranscript: String,
        textBeforeCursor: String,
        localeTag: String = "en-US"
    ): String {
        val collapsed = rawTranscript
            .trim()
            .replace(Regex("\\s+"), " ")
        if (collapsed.isEmpty()) return ""

        val normalizedWords = if (!localeTag.startsWith("bn", ignoreCase = true)) {
            collapsed.replace(standaloneIRegex, "I")
        } else {
            collapsed
        }

        val trimmedBefore = textBeforeCursor.trimEnd { it == ' ' || it == '\t' }
        val shouldCapitalize = textBeforeCursor.isEmpty() ||
            trimmedBefore.isEmpty() ||
            trimmedBefore.last() in sentenceEndChars

        val cased = if (shouldCapitalize) {
            capitalizeFirstLetter(normalizedWords)
        } else {
            normalizedWords
        }

        val needsLeadingSpace = textBeforeCursor.isNotEmpty() &&
            !textBeforeCursor.last().isWhitespace() &&
            textBeforeCursor.last() !in noLeadingSpaceTrailingChars

        return if (needsLeadingSpace) " $cased" else cased
    }

    private fun capitalizeFirstLetter(text: String): String {
        val idx = text.indexOfFirst { it.isLetter() }
        if (idx < 0) return text
        val ch = text[idx]
        if (!ch.isLowerCase()) return text
        return buildString(text.length) {
            append(text, 0, idx)
            append(ch.titlecaseChar())
            append(text, idx + 1, text.length)
        }
    }
}
