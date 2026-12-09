package com.example.ime

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiTextAction
import com.example.ai.ClipboardApiKeyHelper
import com.example.ai.GeminiKeyboardAssistant
import com.example.audio.HybridVoiceRecognizer
import com.example.audio.MechanicalSoundEngine
import com.example.audio.VoiceTextFormatter
import com.example.data.model.ClipboardEntry
import com.example.data.model.KeySpec
import com.example.data.model.KeyType
import com.example.data.model.KeyboardLanguageLayout
import com.example.data.model.KeyboardLayer
import com.example.data.model.ShiftState
import com.example.data.repository.AuraSettings
import com.example.data.repository.ClipboardHistoryRepository
import com.example.data.repository.EmojiHistoryRepository
import com.example.data.repository.KeymapRepository
import com.example.data.repository.SettingsRepository
import com.example.haptics.HapticFeedbackEngine
import com.example.phonetic.AvroPhoneticEngine
import com.example.ui.picker.KeyboardWallpaperPickerActivity
import com.example.ui.picker.WallpaperHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class InternalFocusTarget {
    NONE,
    API_KEY,
    LANGUAGE_SEARCH,
    EMOJI_SEARCH
}

data class TouchRippleState(
    val x: Float = 0f,
    val y: Float = 0f,
    val triggerTimeMs: Long = 0L
)

data class KeyboardUiState(
    val layouts: List<KeyboardLanguageLayout> = emptyList(),
    val activeLayout: KeyboardLanguageLayout? = null,
    val activeLayer: KeyboardLayer = KeyboardLayer.DEFAULT,
    val shiftState: ShiftState = ShiftState.OFF,
    val settings: AuraSettings = AuraSettings(),
    val composingRoman: String = "",
    val avroCandidates: List<String> = emptyList(),
    val isRecordingVoice: Boolean = false,
    val partialVoiceText: String = "",
    val voiceLocaleOverride: String? = null,
    val waveformLevels: List<Float> = List(24) { 0.10f },
    val isAiBusy: Boolean = false,
    val activeAiAction: AiTextAction? = null,
    val aiStatusMessage: String? = null,
    val isErrorStatus: Boolean = false,
    val canUndoAi: Boolean = false,
    val hasRecordPermission: Boolean = false,
    val touchRipple: TouchRippleState = TouchRippleState(),
    val internalFocusTarget: InternalFocusTarget = InternalFocusTarget.NONE,
    val internalApiKeyDraft: String = "",
    val languageSearchDraft: String = "",
    val emojiSearchDraft: String = "",
    val recentEmojis: List<String> = emptyList(),
    val clipboardEntries: List<ClipboardEntry> = emptyList()
) {
    val activeVoiceLocale: String
        get() = voiceLocaleOverride
            ?: HybridVoiceRecognizer.normalizeVoiceLocale(activeLayout?.localeTag ?: "en-US")

    val voiceLocaleBadge: String
        get() = if (activeVoiceLocale.startsWith("bn", ignoreCase = true)) "BN" else "EN"
}

class KeyboardViewModel(application: Application) : AndroidViewModel(application) {

    private val keymapRepository = KeymapRepository(application)
    private val settingsRepository = SettingsRepository(application)
    private val clipboardRepository = ClipboardHistoryRepository(application)
    private val emojiRepository = EmojiHistoryRepository(application)
    private val soundEngine = MechanicalSoundEngine(application)
    private val hapticEngine = HapticFeedbackEngine(application)
    private val voiceRecognizer = HybridVoiceRecognizer(application)
    private val geminiAssistant = GeminiKeyboardAssistant()

    private var currentInputConnection: InputConnection? = null
    private var currentEditorInfo: EditorInfo? = null
    private var lastShiftTapMs = 0L
    private var statusDismissJob: Job? = null

    private val icBridge = InputConnectionBridge(
        inputConnectionProvider = { currentInputConnection },
        editorInfoProvider = { currentEditorInfo }
    )

    private val _uiState = MutableStateFlow(
        KeyboardUiState(hasRecordPermission = voiceRecognizer.hasRecordPermission())
    )
    val uiState: StateFlow<KeyboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val loadedLayouts = keymapRepository.loadAvailableLayouts()
            _uiState.update { state ->
                val active = loadedLayouts.find { it.id == state.settings.activeLanguageId }
                    ?: loadedLayouts.firstOrNull()
                state.copy(layouts = loadedLayouts, activeLayout = active)
            }
        }

        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { newSettings ->
                _uiState.update { state ->
                    val active = state.layouts.find { it.id == newSettings.activeLanguageId }
                        ?: state.layouts.firstOrNull { it.id in newSettings.enabledLanguageIds }
                        ?: state.layouts.firstOrNull()
                    val apiDraft = if (state.internalFocusTarget == InternalFocusTarget.API_KEY) {
                        state.internalApiKeyDraft
                    } else {
                        newSettings.geminiApiKey
                    }
                    state.copy(
                        settings = newSettings,
                        activeLayout = active,
                        internalApiKeyDraft = apiDraft
                    )
                }
            }
        }

        viewModelScope.launch {
            voiceRecognizer.isListening.collect { listening ->
                _uiState.update { it.copy(isRecordingVoice = listening) }
            }
        }

        viewModelScope.launch {
            voiceRecognizer.partialTranscript.collect { partial ->
                _uiState.update { it.copy(partialVoiceText = partial) }
            }
        }

        viewModelScope.launch {
            voiceRecognizer.waveformLevels.collect { levels ->
                _uiState.update { it.copy(waveformLevels = levels) }
            }
        }

        viewModelScope.launch {
            clipboardRepository.entriesFlow.collect { entries ->
                _uiState.update { it.copy(clipboardEntries = entries) }
            }
        }

        viewModelScope.launch {
            emojiRepository.recentEmojisFlow.collect { recents ->
                _uiState.update { it.copy(recentEmojis = recents) }
            }
        }
    }

    fun attachInputConnection(ic: InputConnection?, editorInfo: EditorInfo?) {
        currentInputConnection = ic
        currentEditorInfo = editorInfo
        clearAvroComposing(commitPending = false)
        refreshPermissions()
        checkClipboardAndImportApiKeyIfNeeded(openBrowserIfMissing = false)
        onSystemPrimaryClipChanged()
    }

    fun refreshPermissions() {
        _uiState.update {
            it.copy(
                hasRecordPermission = voiceRecognizer.hasRecordPermission(),
                canUndoAi = icBridge.canUndo()
            )
        }
    }

    fun checkClipboardAndImportApiKeyIfNeeded(openBrowserIfMissing: Boolean) {
        if (_uiState.value.settings.geminiApiKey.isNotBlank()) return
        val ctx = getApplication<Application>()
        val clipboardKey = ClipboardApiKeyHelper.extractGeminiKeyFromClipboard(ctx)
        if (!clipboardKey.isNullOrBlank()) {
            viewModelScope.launch {
                settingsRepository.setGeminiApiKey(clipboardKey)
                _uiState.update { it.copy(internalApiKeyDraft = clipboardKey) }
                showStatus("Gemini API key auto-saved from clipboard!", isError = false)
            }
        } else if (openBrowserIfMissing) {
            ClipboardApiKeyHelper.openGetFreeApiKeyPage(ctx)
            showStatus("Copy your AIza… key in browser, then switch back", isError = false)
        }
    }

    fun onKeyDown(keySpec: KeySpec, touchX: Float, touchY: Float, hostView: View?) {
        val s = _uiState.value.settings
        if (s.soundEnabled) {
            soundEngine.playKeyDown(keySpec.type, s.soundVolume)
        }
        if (s.hapticEnabled) {
            hapticEngine.triggerKeyDown(keySpec.type, s.hapticStrength, hostView)
        }
        _uiState.update {
            it.copy(
                touchRipple = TouchRippleState(
                    x = touchX,
                    y = touchY,
                    triggerTimeMs = SystemClock.uptimeMillis()
                )
            )
        }
    }

    fun onKeyUp(keySpec: KeySpec, hostView: View?) {
        val s = _uiState.value.settings
        if (s.soundEnabled) {
            soundEngine.playKeyUp(s.soundVolume)
        }
        if (s.hapticEnabled) {
            hapticEngine.triggerKeyUp(s.hapticStrength, hostView)
        }
        handleKeyAction(keySpec, hostView)
    }

    fun onLongPressCharacterCommit(character: String, hostView: View?) {
        val s = _uiState.value.settings
        if (s.hapticEnabled) {
            hapticEngine.triggerKeyDown(KeyType.CHAR, s.hapticStrength, hostView)
        }
        if (_uiState.value.internalFocusTarget == InternalFocusTarget.NONE &&
            _uiState.value.composingRoman.isNotEmpty()
        ) {
            commitCurrentAvroCandidate(trailingText = "")
        }
        commitTextTargetAware(character)
        consumeOneShotShift()
    }

    fun onRepeatBackspace(hostView: View?) {
        val s = _uiState.value.settings
        if (s.soundEnabled) {
            soundEngine.playKeyDown(KeyType.BACKSPACE, s.soundVolume * 0.7f)
        }
        if (s.hapticEnabled) {
            hapticEngine.triggerTick(hostView)
        }
        deleteBackwardTargetAware()
    }

    fun switchLanguageByDelta(direction: Int, hostView: View?) {
        val state = _uiState.value
        val enabledLayouts = state.layouts.filter { it.id in state.settings.enabledLanguageIds }
            .ifEmpty { state.layouts }
        if (enabledLayouts.size <= 1) return

        val currentIdx = enabledLayouts.indexOfFirst { it.id == state.activeLayout?.id }.coerceAtLeast(0)
        val nextIdx = (currentIdx + direction + enabledLayouts.size) % enabledLayouts.size
        if (state.settings.hapticEnabled) {
            hapticEngine.triggerTick(hostView)
        }
        applySelectedLanguage(enabledLayouts[nextIdx])
    }

    fun selectLanguageById(languageId: String) {
        val target = _uiState.value.layouts.find { it.id == languageId } ?: return
        applySelectedLanguage(target)
    }

    fun toggleLanguageEnabled(languageId: String, enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.toggleLanguageEnabled(languageId, enabled)
        }
    }

    private fun applySelectedLanguage(layout: KeyboardLanguageLayout) {
        clearAvroComposing(commitPending = true)
        _uiState.update {
            it.copy(
                activeLayout = layout,
                activeLayer = KeyboardLayer.DEFAULT,
                shiftState = ShiftState.OFF
            )
        }
        viewModelScope.launch {
            settingsRepository.setActiveLanguageId(layout.id)
        }
    }

    fun onSelectAvroCandidate(candidate: String) {
        if (_uiState.value.internalFocusTarget != InternalFocusTarget.NONE) return
        icBridge.commitText(candidate)
        _uiState.update { it.copy(composingRoman = "", avroCandidates = emptyList()) }
    }

    private fun handleKeyAction(keySpec: KeySpec, hostView: View?) {
        val state = _uiState.value
        val isExternalTarget = state.internalFocusTarget == InternalFocusTarget.NONE
        val isPhoneticActive = isExternalTarget && state.activeLayout?.isPhonetic == true &&
            (state.activeLayer == KeyboardLayer.DEFAULT || state.activeLayer == KeyboardLayer.SHIFT)

        when (keySpec.type) {
            KeyType.CHAR -> {
                if (isPhoneticActive && keySpec.code.length == 1 && keySpec.code[0].isLetterOrDigit()) {
                    appendAvroRomanChar(keySpec.code)
                } else {
                    if (isExternalTarget && state.composingRoman.isNotEmpty()) {
                        commitCurrentAvroCandidate(trailingText = "")
                    }
                    commitTextTargetAware(keySpec.code)
                }
                consumeOneShotShift()
            }

            KeyType.PUNCTUATION -> {
                if (isExternalTarget && state.composingRoman.isNotEmpty()) {
                    commitCurrentAvroCandidate(trailingText = keySpec.code)
                } else {
                    commitTextTargetAware(keySpec.code)
                }
                consumeOneShotShift()
            }

            KeyType.SPACE -> {
                if (isExternalTarget && state.composingRoman.isNotEmpty()) {
                    commitCurrentAvroCandidate(trailingText = " ")
                } else {
                    commitTextTargetAware(" ")
                }
                consumeOneShotShift()
            }

            KeyType.ENTER -> {
                if (!isExternalTarget) {
                    doneInternalInput()
                } else {
                    if (state.composingRoman.isNotEmpty()) {
                        commitCurrentAvroCandidate(trailingText = "")
                    }
                    icBridge.performEnter()
                }
            }

            KeyType.BACKSPACE -> deleteBackwardTargetAware()
            KeyType.GLOBE -> switchLanguageByDelta(1, hostView)
            KeyType.SHIFT -> toggleShift()
            KeyType.MODE -> {
                if (isExternalTarget && state.composingRoman.isNotEmpty()) {
                    commitCurrentAvroCandidate(trailingText = "")
                }
                when (keySpec.code) {
                    "SYMBOLS" -> _uiState.update {
                        it.copy(activeLayer = KeyboardLayer.SYMBOLS, shiftState = ShiftState.OFF)
                    }
                    "SYMBOLS_EXT" -> _uiState.update {
                        it.copy(activeLayer = KeyboardLayer.SYMBOLS_EXT, shiftState = ShiftState.OFF)
                    }
                    "ALPHA" -> _uiState.update {
                        it.copy(activeLayer = KeyboardLayer.DEFAULT, shiftState = ShiftState.OFF)
                    }
                }
            }
        }
    }

    private fun appendAvroRomanChar(ch: String) {
        val updatedRoman = _uiState.value.composingRoman + ch
        val conversion = AvroPhoneticEngine.convert(updatedRoman)
        icBridge.setComposingText(conversion.primary)
        _uiState.update {
            it.copy(
                composingRoman = updatedRoman,
                avroCandidates = conversion.candidates
            )
        }
    }

    private fun commitCurrentAvroCandidate(trailingText: String) {
        val state = _uiState.value
        val candidate = state.avroCandidates.firstOrNull() ?: state.composingRoman
        if (candidate.isNotEmpty()) {
            icBridge.commitText(candidate + trailingText)
        } else if (trailingText.isNotEmpty()) {
            icBridge.commitText(trailingText)
        }
        _uiState.update { it.copy(composingRoman = "", avroCandidates = emptyList()) }
    }

    private fun clearAvroComposing(commitPending: Boolean) {
        val state = _uiState.value
        if (state.composingRoman.isNotEmpty()) {
            if (commitPending) {
                commitCurrentAvroCandidate(trailingText = "")
            } else {
                icBridge.finishComposingText()
                _uiState.update { it.copy(composingRoman = "", avroCandidates = emptyList()) }
            }
        }
    }

    private fun commitTextTargetAware(text: String) {
        when (_uiState.value.internalFocusTarget) {
            InternalFocusTarget.API_KEY -> {
                _uiState.update { it.copy(internalApiKeyDraft = it.internalApiKeyDraft + text) }
            }
            InternalFocusTarget.LANGUAGE_SEARCH -> {
                _uiState.update { it.copy(languageSearchDraft = it.languageSearchDraft + text) }
            }
            InternalFocusTarget.EMOJI_SEARCH -> {
                _uiState.update { it.copy(emojiSearchDraft = it.emojiSearchDraft + text) }
            }
            InternalFocusTarget.NONE -> {
                icBridge.commitText(text)
            }
        }
    }

    private fun deleteBackwardTargetAware() {
        val state = _uiState.value
        when (state.internalFocusTarget) {
            InternalFocusTarget.API_KEY -> {
                _uiState.update { s ->
                    val cur = s.internalApiKeyDraft
                    if (cur.isEmpty()) return@update s
                    val idx = cur.offsetByCodePoints(cur.length, -1)
                    s.copy(internalApiKeyDraft = cur.substring(0, idx))
                }
            }
            InternalFocusTarget.LANGUAGE_SEARCH -> {
                _uiState.update { s ->
                    val cur = s.languageSearchDraft
                    if (cur.isEmpty()) return@update s
                    val idx = cur.offsetByCodePoints(cur.length, -1)
                    s.copy(languageSearchDraft = cur.substring(0, idx))
                }
            }
            InternalFocusTarget.EMOJI_SEARCH -> {
                _uiState.update { s ->
                    val cur = s.emojiSearchDraft
                    if (cur.isEmpty()) return@update s
                    val idx = cur.offsetByCodePoints(cur.length, -1)
                    s.copy(emojiSearchDraft = cur.substring(0, idx))
                }
            }
            InternalFocusTarget.NONE -> {
                if (state.composingRoman.isNotEmpty()) {
                    val trimmed = state.composingRoman.dropLast(1)
                    if (trimmed.isEmpty()) {
                        icBridge.commitText("")
                        _uiState.update { it.copy(composingRoman = "", avroCandidates = emptyList()) }
                    } else {
                        val conversion = AvroPhoneticEngine.convert(trimmed)
                        icBridge.setComposingText(conversion.primary)
                        _uiState.update {
                            it.copy(
                                composingRoman = trimmed,
                                avroCandidates = conversion.candidates
                            )
                        }
                    }
                } else {
                    icBridge.deleteBackward()
                }
            }
        }
    }

    // --- Internal Focus Handler (prevents stacked IME windows) ---

    fun focusInternalTarget(target: InternalFocusTarget) {
        _uiState.update { state ->
            state.copy(
                internalFocusTarget = target,
                internalApiKeyDraft = if (target == InternalFocusTarget.API_KEY) {
                    state.settings.geminiApiKey
                } else {
                    state.internalApiKeyDraft
                }
            )
        }
    }

    fun doneInternalInput() {
        val currentTarget = _uiState.value.internalFocusTarget
        val apiDraft = _uiState.value.internalApiKeyDraft.trim()
        _uiState.update { it.copy(internalFocusTarget = InternalFocusTarget.NONE) }

        if (currentTarget == InternalFocusTarget.API_KEY) {
            viewModelScope.launch {
                settingsRepository.setGeminiApiKey(apiDraft)
                showStatus(if (apiDraft.isEmpty()) "API key cleared" else "API key saved", isError = false)
            }
        }
    }

    fun pasteIntoInternalApiKey() {
        val ctx = getApplication<Application>()
        val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val pasted = clipboard?.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(ctx)
            ?.toString()
            ?.trim()
            .orEmpty()

        if (pasted.isNotEmpty()) {
            _uiState.update { it.copy(internalApiKeyDraft = pasted) }
            viewModelScope.launch {
                settingsRepository.setGeminiApiKey(pasted)
                showStatus("Pasted & saved API key", isError = false)
            }
        } else {
            showStatus("Clipboard is empty", isError = true)
        }
    }

    fun clearInternalInput(target: InternalFocusTarget) {
        when (target) {
            InternalFocusTarget.API_KEY -> {
                _uiState.update { it.copy(internalApiKeyDraft = "") }
                viewModelScope.launch { settingsRepository.setGeminiApiKey("") }
            }
            InternalFocusTarget.LANGUAGE_SEARCH -> {
                _uiState.update { it.copy(languageSearchDraft = "") }
            }
            InternalFocusTarget.EMOJI_SEARCH -> {
                _uiState.update { it.copy(emojiSearchDraft = "") }
            }
            InternalFocusTarget.NONE -> Unit
        }
    }

    private fun toggleShift() {
        val now = SystemClock.uptimeMillis()
        val isDoubleTap = (now - lastShiftTapMs) < 350L
        lastShiftTapMs = now

        _uiState.update { state ->
            val nextShift = when {
                isDoubleTap && state.shiftState == ShiftState.ONCE -> ShiftState.CAPS_LOCK
                state.shiftState == ShiftState.OFF -> ShiftState.ONCE
                else -> ShiftState.OFF
            }
            val nextLayer = if (nextShift == ShiftState.OFF) KeyboardLayer.DEFAULT else KeyboardLayer.SHIFT
            state.copy(shiftState = nextShift, activeLayer = nextLayer)
        }
    }

    private fun consumeOneShotShift() {
        _uiState.update { state ->
            if (state.shiftState == ShiftState.ONCE && state.activeLayer == KeyboardLayer.SHIFT) {
                state.copy(shiftState = ShiftState.OFF, activeLayer = KeyboardLayer.DEFAULT)
            } else {
                state
            }
        }
    }

    // --- Live In-Keyboard Theme Studio & Wallpaper Mutators ---

    fun setThemePresetId(presetId: String) {
        viewModelScope.launch { settingsRepository.setThemePresetId(presetId) }
    }

    fun setCustomAccentHex(accentHex: Long) {
        viewModelScope.launch { settingsRepository.setCustomAccentHex(accentHex) }
    }

    fun setCustomKeyTintHex(tintHex: Long) {
        viewModelScope.launch { settingsRepository.setCustomKeyTintHex(tintHex) }
    }

    fun setGlassOpacity(opacity: Float) {
        viewModelScope.launch { settingsRepository.setGlassOpacity(opacity) }
    }

    fun setKeyHeightDp(heightDp: Float) {
        viewModelScope.launch { settingsRepository.setKeyHeightDp(heightDp) }
    }

    fun setKeyGapDp(gapDp: Float) {
        viewModelScope.launch { settingsRepository.setKeyGapDp(gapDp) }
    }

    fun setKeyCornerRadiusDp(radiusDp: Float) {
        viewModelScope.launch { settingsRepository.setKeyCornerRadiusDp(radiusDp) }
    }

    fun launchWallpaperPicker() {
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, KeyboardWallpaperPickerActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
    }

    fun clearWallpaper() {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            WallpaperHelper.clearWallpaper(ctx)
            settingsRepository.setWallpaperPath("")
            showStatus("Wallpaper cleared", isError = false)
        }
    }

    fun setWallpaperOpacity(opacity: Float) {
        viewModelScope.launch { settingsRepository.setWallpaperOpacity(opacity) }
    }

    fun setWallpaperBlurDp(blurDp: Float) {
        viewModelScope.launch { settingsRepository.setWallpaperBlurDp(blurDp) }
    }

    fun setWallpaperDimAlpha(dimAlpha: Float) {
        viewModelScope.launch { settingsRepository.setWallpaperDimAlpha(dimAlpha) }
    }

    fun setShowEmojiButton(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowEmojiButton(show) }
    }

    // --- 2-Stage Hybrid AI & SpeechRecognizer Voice Pipeline ---

    fun toggleVoiceLocale() {
        _uiState.update { state ->
            val current = state.activeVoiceLocale
            val next = if (current.startsWith("bn", ignoreCase = true)) "en-US" else "bn-BD"
            state.copy(voiceLocaleOverride = next)
        }
    }

    fun triggerAiTextAction(action: AiTextAction) {
        val state = _uiState.value
        if (state.isAiBusy) return
        clearAvroComposing(commitPending = true)

        val context = icBridge.readContextForAi()
        if (context.text.isBlank()) {
            showStatus("Type or select text first.", isError = true)
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAiBusy = true,
                    activeAiAction = action,
                    aiStatusMessage = null,
                    isErrorStatus = false
                )
            }

            val result = geminiAssistant.runTextAction(
                apiKey = _uiState.value.settings.geminiApiKey,
                action = action,
                inputText = context.text
            )

            result.onSuccess { outcome ->
                icBridge.applyAiReplacement(context, outcome.text)
                _uiState.update {
                    it.copy(
                        isAiBusy = false,
                        activeAiAction = null,
                        canUndoAi = icBridge.canUndo()
                    )
                }
                showStatus("${outcome.sourceLabel} applied", isError = false)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isAiBusy = false, activeAiAction = null)
                }
                val readable = err.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "AI request failed (${err::class.simpleName})"
                showStatus(readable, isError = true)
            }
        }
    }

    fun undoLastAiAction() {
        if (icBridge.undoLastAiEdit()) {
            _uiState.update { it.copy(canUndoAi = icBridge.canUndo()) }
            showStatus("Reverted AI edit", isError = false)
        }
    }

    fun startVoiceCapture(): Boolean {
        clearAvroComposing(commitPending = true)
        val localeTag = _uiState.value.activeVoiceLocale
        val s = _uiState.value.settings
        if (s.hapticEnabled) {
            hapticEngine.triggerKeyDown(KeyType.SPACE, s.hapticStrength, null)
        }

        val started = voiceRecognizer.startListening(
            localeTag = localeTag,
            onAutoCompleted = { result ->
                // Handles automatic end-of-speech completion on tap-to-speak
                handleVoiceTranscriptResult(result, localeTag)
            }
        )

        started.onFailure { err ->
            showStatus(err.localizedMessage ?: "Unable to start SpeechRecognizer", isError = true)
        }
        return started.isSuccess
    }

    fun finishVoiceCaptureAndTranscribe() {
        val localeTag = _uiState.value.activeVoiceLocale
        viewModelScope.launch {
            val result = voiceRecognizer.stopAndAwaitTranscript()
            handleVoiceTranscriptResult(result, localeTag)
        }
    }

    // --- Built-in Clipboard Manager ---

    fun onSystemPrimaryClipChanged() {
        val text = clipboardRepository.readCurrentClipboardText() ?: return
        viewModelScope.launch {
            clipboardRepository.addClip(text)
        }
    }

    fun pasteClipboardEntry(entry: ClipboardEntry, hostView: View? = null) {
        val s = _uiState.value.settings
        if (s.soundEnabled) {
            soundEngine.playKeyDown(KeyType.CHAR, s.soundVolume)
        }
        if (s.hapticEnabled) {
            hapticEngine.triggerTick(hostView)
        }
        if (_uiState.value.internalFocusTarget == InternalFocusTarget.NONE &&
            _uiState.value.composingRoman.isNotEmpty()
        ) {
            commitCurrentAvroCandidate(trailingText = "")
        }
        commitTextTargetAware(entry.text)
    }

    fun copyCurrentFieldToClipboard(hostView: View? = null) {
        val state = _uiState.value
        val s = state.settings
        if (s.hapticEnabled) {
            hapticEngine.triggerTick(hostView)
        }
        if (state.internalFocusTarget == InternalFocusTarget.NONE && state.composingRoman.isNotEmpty()) {
            commitCurrentAvroCandidate(trailingText = "")
        }

        val textToCopy = when (state.internalFocusTarget) {
            InternalFocusTarget.API_KEY -> state.internalApiKeyDraft
            InternalFocusTarget.LANGUAGE_SEARCH -> state.languageSearchDraft
            InternalFocusTarget.EMOJI_SEARCH -> state.emojiSearchDraft
            InternalFocusTarget.NONE -> icBridge.readContextForAi().text
        }.trim()

        if (textToCopy.isEmpty()) {
            showStatus("No text in current field to copy", isError = false)
            return
        }

        val copied = clipboardRepository.copyTextToSystemClipboard(textToCopy)
        viewModelScope.launch {
            clipboardRepository.addClip(textToCopy)
        }
        showStatus(
            if (copied) "Copied field text to clipboard" else "Saved field text to history",
            isError = false
        )
    }

    fun togglePinClipboardEntry(entryId: String) {
        viewModelScope.launch {
            clipboardRepository.togglePin(entryId)
        }
    }

    fun deleteClipboardEntry(entryId: String) {
        viewModelScope.launch {
            clipboardRepository.deleteEntry(entryId)
        }
    }

    fun clearUnpinnedClipboard() {
        viewModelScope.launch {
            clipboardRepository.clearUnpinned()
        }
    }

    // --- Built-in Emoji Picker ---

    fun onEmojiSelected(emoji: String, hostView: View? = null) {
        val s = _uiState.value.settings
        if (s.soundEnabled) {
            soundEngine.playKeyDown(KeyType.CHAR, s.soundVolume)
        }
        if (s.hapticEnabled) {
            hapticEngine.triggerTick(hostView)
        }
        if (_uiState.value.composingRoman.isNotEmpty()) {
            commitCurrentAvroCandidate(trailingText = "")
        }
        icBridge.commitText(emoji)
        viewModelScope.launch {
            emojiRepository.recordEmojiUsed(emoji)
        }
    }

    fun onEmojiPickerBackspace(hostView: View? = null) {
        val s = _uiState.value.settings
        if (s.soundEnabled) {
            soundEngine.playKeyDown(KeyType.BACKSPACE, s.soundVolume * 0.7f)
        }
        if (s.hapticEnabled) {
            hapticEngine.triggerTick(hostView)
        }
        deleteBackwardTargetAware()
    }

    fun clearRecentEmojis() {
        viewModelScope.launch {
            emojiRepository.clearRecent()
        }
    }

    private fun handleVoiceTranscriptResult(result: Result<String>, localeTag: String) {
        viewModelScope.launch {
            result.onSuccess { rawTranscript ->
                if (rawTranscript.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isAiBusy = false,
                            isRecordingVoice = false,
                            partialVoiceText = ""
                        )
                    }
                    return@onSuccess
                }

                val surrounding = icBridge.readVoiceContextHint()
                val cleaned = VoiceTextFormatter.cleanTranscript(
                    rawTranscript = rawTranscript,
                    textBeforeCursor = surrounding,
                    localeTag = localeTag
                )
                icBridge.commitVoiceTranscript(cleaned)
                _uiState.update {
                    it.copy(
                        isAiBusy = false,
                        isRecordingVoice = false,
                        partialVoiceText = "",
                        canUndoAi = icBridge.canUndo()
                    )
                }
                showStatus("Done", isError = false)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAiBusy = false,
                        isRecordingVoice = false,
                        partialVoiceText = ""
                    )
                }
                val msg = err.localizedMessage?.takeIf {
                    it.isNotBlank() && !it.contains("unexpected", ignoreCase = true)
                } ?: "Voice recognition unavailable"
                showStatus(msg, isError = true)
            }
        }
    }

    fun onWindowHidden() {
        clearAvroComposing(commitPending = true)
        if (_uiState.value.isRecordingVoice) {
            voiceRecognizer.cancelListening()
        }
        if (_uiState.value.internalFocusTarget != InternalFocusTarget.NONE) {
            _uiState.update { it.copy(internalFocusTarget = InternalFocusTarget.NONE) }
        }
    }

    fun dismissStatus() {
        statusDismissJob?.cancel()
        _uiState.update { it.copy(aiStatusMessage = null, isErrorStatus = false) }
    }

    private fun showStatus(message: String, isError: Boolean) {
        statusDismissJob?.cancel()
        _uiState.update { it.copy(aiStatusMessage = message, isErrorStatus = isError) }
        statusDismissJob = viewModelScope.launch {
            delay(if (isError) 4500L else 2400L)
            _uiState.update { it.copy(aiStatusMessage = null, isErrorStatus = false) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
        voiceRecognizer.release()
    }
}
