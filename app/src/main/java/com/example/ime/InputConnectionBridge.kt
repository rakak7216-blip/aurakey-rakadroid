package com.example.ime

import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection

data class AiTextContext(
    val text: String,
    val isSelection: Boolean,
    val beforeLength: Int,
    val afterLength: Int
)

data class UndoSnapshot(
    val previousText: String,
    val replacedLength: Int
)

/**
 * Atomic bridge over Android InputConnection for committing characters, reliable
 * Backspace deletion across all apps (including WebViews & selected text), IME actions,
 * and AI text replacement/undo.
 */
class InputConnectionBridge(
    private val inputConnectionProvider: () -> InputConnection?,
    private val editorInfoProvider: () -> EditorInfo?
) {

    private var lastUndoSnapshot: UndoSnapshot? = null

    fun canUndo(): Boolean = lastUndoSnapshot != null

    fun commitText(text: String) {
        val ic = inputConnectionProvider() ?: return
        ic.beginBatchEdit()
        ic.commitText(text, 1)
        ic.endBatchEdit()
    }

    fun setComposingText(text: String) {
        val ic = inputConnectionProvider() ?: return
        ic.beginBatchEdit()
        ic.setComposingText(text, 1)
        ic.endBatchEdit()
    }

    fun finishComposingText() {
        val ic = inputConnectionProvider() ?: return
        ic.finishComposingText()
    }

    /**
     * Reliably deletes selected text or the character/surrogate-pair before the cursor.
     * Uses deleteSurroundingText(1, 0) with surrogate awareness and falls back to
     * KeyEvent.KEYCODE_DEL for WebViews, games, or custom editors where surrounding deletion fails.
     */
    fun deleteBackward() {
        val ic = inputConnectionProvider() ?: return
        ic.beginBatchEdit()
        try {
            val selected = ic.getSelectedText(0)
            if (!selected.isNullOrEmpty()) {
                val cleared = ic.commitText("", 1)
                if (!cleared) {
                    sendDelKeyEvent(ic)
                }
                return
            }

            val before = ic.getTextBeforeCursor(2, 0)
            if (!before.isNullOrEmpty()) {
                val deleteCount = if (
                    before.length >= 2 &&
                    Character.isLowSurrogate(before[before.length - 1]) &&
                    Character.isHighSurrogate(before[before.length - 2])
                ) {
                    2
                } else {
                    1
                }
                val deleted = ic.deleteSurroundingText(deleteCount, 0)
                if (!deleted) {
                    sendDelKeyEvent(ic)
                }
            } else {
                // Fallback for editors where getTextBeforeCursor returns null/empty (e.g. terminal/WebView)
                sendDelKeyEvent(ic)
            }
        } finally {
            ic.endBatchEdit()
        }
    }

    private fun sendDelKeyEvent(ic: InputConnection) {
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
    }

    fun performEnter() {
        val ic = inputConnectionProvider() ?: return
        val editorInfo = editorInfoProvider()
        val imeAction = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
            ?: EditorInfo.IME_ACTION_NONE
        val isMultiLine = (editorInfo?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE != 0

        if (!isMultiLine && imeAction != EditorInfo.IME_ACTION_NONE && imeAction != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(imeAction)
        } else if (isMultiLine || imeAction == EditorInfo.IME_ACTION_NONE) {
            ic.commitText("\n", 1)
        } else {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    fun readContextForAi(): AiTextContext {
        val ic = inputConnectionProvider()
            ?: return AiTextContext("", isSelection = false, beforeLength = 0, afterLength = 0)

        val selected = ic.getSelectedText(0)?.toString().orEmpty()
        if (selected.isNotEmpty()) {
            return AiTextContext(
                text = selected,
                isSelection = true,
                beforeLength = 0,
                afterLength = 0
            )
        }

        val before = ic.getTextBeforeCursor(2000, 0)?.toString().orEmpty()
        val after = ic.getTextAfterCursor(500, 0)?.toString().orEmpty()
        if (before.isNotEmpty() || after.isNotEmpty()) {
            return AiTextContext(
                text = before + after,
                isSelection = false,
                beforeLength = before.length,
                afterLength = after.length
            )
        }

        val extracted = ic.getExtractedText(ExtractedTextRequest(), 0)?.text?.toString().orEmpty()
        return AiTextContext(
            text = extracted,
            isSelection = false,
            beforeLength = extracted.length,
            afterLength = 0
        )
    }

    fun readVoiceContextHint(): String {
        val ic = inputConnectionProvider() ?: return ""
        return ic.getTextBeforeCursor(400, 0)?.toString().orEmpty()
    }

    fun applyAiReplacement(context: AiTextContext, newText: String) {
        val ic = inputConnectionProvider() ?: return
        lastUndoSnapshot = UndoSnapshot(
            previousText = context.text,
            replacedLength = newText.length
        )

        ic.beginBatchEdit()
        if (context.isSelection) {
            ic.commitText(newText, 1)
        } else {
            if (context.beforeLength > 0 || context.afterLength > 0) {
                ic.deleteSurroundingText(context.beforeLength, context.afterLength)
            }
            ic.commitText(newText, 1)
        }
        ic.endBatchEdit()
    }

    fun commitVoiceTranscript(transcript: String) {
        val ic = inputConnectionProvider() ?: return
        val before = ic.getTextBeforeCursor(1, 0)?.toString().orEmpty()
        val needsLeadingSpace = before.isNotEmpty() &&
            !before[0].isWhitespace() &&
            !transcript.startsWith(" ")
        val finalCommit = if (needsLeadingSpace) " $transcript" else transcript

        lastUndoSnapshot = UndoSnapshot(
            previousText = "",
            replacedLength = finalCommit.length
        )
        ic.beginBatchEdit()
        ic.commitText(finalCommit, 1)
        ic.endBatchEdit()
    }

    fun undoLastAiEdit(): Boolean {
        val snapshot = lastUndoSnapshot ?: return false
        val ic = inputConnectionProvider() ?: return false
        ic.beginBatchEdit()
        ic.deleteSurroundingText(snapshot.replacedLength, 0)
        if (snapshot.previousText.isNotEmpty()) {
            ic.commitText(snapshot.previousText, 1)
        }
        ic.endBatchEdit()
        lastUndoSnapshot = null
        return true
    }
}
