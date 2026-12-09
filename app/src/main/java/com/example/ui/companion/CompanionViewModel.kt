package com.example.ui.companion

import android.Manifest
import android.app.Application
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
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
import com.example.ime.InternalFocusTarget
import com.example.ime.KeyboardUiState
import com.example.ime.LiquidGlassImeService
import com.example.ime.TouchRippleState
import com.example.phonetic.AvroPhoneticEngine
import com.example.ui.picker.KeyboardWallpaperPickerActivity
import com.example.ui.picker.WallpaperHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CompanionUiState(
    val settings: AuraSettings = AuraSettings(),
    val layouts: List<KeyboardLanguageLayout> = emptyList(),
    val languageSearchQuery: String = "",
    val isImeEnabled: Boolean = false,
    val isImeSelected: Boolean = false,
    val hasRecordPermission: Boolean = false,
    val apiKeyDraft: String = "",
    val awaitingBrowserKeyReturn: Boolean = false,
    val clipboardDetectedKey: String? = null,
    val isTestingApiKey: Boolean = false,
    val apiKeyTestResult: String? = null,
    val apiKeyTestError: Boolean = false,
    val sandboxText: String = "Try typing here or switch to Bangla Phonetic (ami, kemon, bangla)!",
    val showInAppPreviewKeyboard: Boolean = true,
    val previewState: KeyboardUiState = KeyboardUiState()
)

class CompanionViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val clipboardRepository = ClipboardHistoryRepository(application)
    private val emojiRepository = EmojiHistoryRepository(application)
    private val keymapRepository = KeymapRepository(application)
    private val soundEngine = MechanicalSoundEngine(application)
    private val hapticEngine = HapticFeedbackEngine(application)
    private val voiceRecognizer = HybridVoiceRecognizer(application)
    private val geminiAssistant = GeminiKeyboardAssistant()

    private var lastShiftTapMs = 0L
    private var lastUndoPreviousText: String? = null
    private var apiKeyDraftInitialized = false

    private val _uiState = MutableStateFlow(CompanionUiState())
    val uiState: StateFlow<CompanionUiState> = _uiState.asStateFlow()

    init {
        refreshSystemStatus()

        viewModelScope.launch {
            val loadedLayouts = keymapRepository.loadAvailableLayouts()
            _uiState.update { state ->
                val active = loadedLayouts.find { it.id == state.settings.activeLanguageId }
                    ?: loadedLayouts.firstOrNull()
                state.copy(
                    layouts = loadedLayouts,
                    previewState = state.previewState.copy(
                        layouts = loadedLayouts,
                        activeLayout = active
                    )
                )
            }
        }

        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { newSettings ->
                _uiState.update { state ->
                    val draft = if (!apiKeyDraftInitialized) {
                        apiKeyDraftInitialized = true
                        newSettings.geminiApiKey
                    } else {
                        state.apiKeyDraft
                    }
                    val active = state.layouts.find { it.id == newSettings.activeLanguageId }
                        ?: state.layouts.firstOrNull { it.id in newSettings.enabledLanguageIds }
                        ?: state.layouts.firstOrNull()
                    val internalDraft = if (state.previewState.internalFocusTarget == InternalFocusTarget.API_KEY) {
                        state.previewState.internalApiKeyDraft
                    } else {
                        newSettings.geminiApiKey
                    }
                    state.copy(
                        settings = newSettings,
                        apiKeyDraft = draft,
                        previewState = state.previewState.copy(
                            settings = newSettings,
                            activeLayout = active,
                            internalApiKeyDraft = internalDraft
                        )
                    )
                }
            }
        }

        viewModelScope.launch {
            voiceRecognizer.isListening.collect { listening ->
                _uiState.update {
                    it.copy(previewState = it.previewState.copy(isRecordingVoice = listening))
                }
            }
        }

        viewModelScope.launch {
            voiceRecognizer.partialTranscript.collect { partial ->
                _uiState.update {
                    it.copy(previewState = it.previewState.copy(partialVoiceText = partial))
                }
            }
        }

        viewModelScope.launch {
            voiceRecognizer.waveformLevels.collect { levels ->
                _uiState.update {
                    it.copy(previewState = it.previewState.copy(waveformLevels = levels))
                }
            }
        }

        viewModelScope.launch {
            clipboardRepository.entriesFlow.collect { entries ->
                _uiState.update {
                    it.copy(previewState = it.previewState.copy(clipboardEntries = entries))
                }
            }
        }

        viewModelScope.launch {
            emojiRepository.recentEmojisFlow.collect { recents ->
                _uiState.update {
                    it.copy(previewState = it.previewState.copy(recentEmojis = recents))
                }
            }
        }
    }

    fun refreshSystemStatus() {
        val ctx = getApplication<Application>()
        val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val expectedComponent = ComponentName(ctx, LiquidGlassImeService::class.java)
        val expectedFlat = expectedComponent.flattenToShortString()
        val expectedFull = expectedComponent.flattenToString()

        val enabled = imm?.enabledInputMethodList?.any {
            it.component == expectedComponent || it.id == expectedFlat || it.id == expectedFull
        } == true

        val defaultIme = Settings.Secure.getString(
            ctx.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ).orEmpty()
        val selected = defaultIme == expectedFlat || defaultIme == expectedFull

        val micGranted = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        _uiState.update {
            it.copy(
                isImeEnabled = enabled,
                isImeSelected = selected,
                hasRecordPermission = micGranted,
                previewState = it.previewState.copy(hasRecordPermission = micGranted)
            )
        }
    }

    fun checkClipboardForApiKey() {
        val ctx = getApplication<Application>()
        val foundKey = ClipboardApiKeyHelper.extractGeminiKeyFromClipboard(ctx)
        val state = _uiState.value

        if (!foundKey.isNullOrBlank()) {
            if (state.awaitingBrowserKeyReturn || state.settings.geminiApiKey.isBlank()) {
                viewModelScope.launch {
                    settingsRepository.setGeminiApiKey(foundKey)
                    _uiState.update {
                        it.copy(
                            apiKeyDraft = foundKey,
                            awaitingBrowserKeyReturn = false,
                            clipboardDetectedKey = null,
                            apiKeyTestResult = "API key auto-imported from clipboard!",
                            apiKeyTestError = false
                        )
                    }
                }
            } else if (foundKey != state.settings.geminiApiKey) {
                _uiState.update { it.copy(clipboardDetectedKey = foundKey) }
            }
        } else {
            _uiState.update { it.copy(awaitingBrowserKeyReturn = false, clipboardDetectedKey = null) }
        }
    }

    fun launchGetFreeApiKey() {
        val ctx = getApplication<Application>()
        val existingClipboard = ClipboardApiKeyHelper.extractGeminiKeyFromClipboard(ctx)
        if (!existingClipboard.isNullOrBlank() && _uiState.value.settings.geminiApiKey.isBlank()) {
            viewModelScope.launch {
                settingsRepository.setGeminiApiKey(existingClipboard)
                _uiState.update {
                    it.copy(
                        apiKeyDraft = existingClipboard,
                        apiKeyTestResult = "API key auto-imported from clipboard!",
                        apiKeyTestError = false
                    )
                }
            }
            return
        }
        _uiState.update { it.copy(awaitingBrowserKeyReturn = true) }
        ClipboardApiKeyHelper.openGetFreeApiKeyPage(ctx)
    }

    fun pasteDetectedClipboardKey() {
        val key = _uiState.value.clipboardDetectedKey ?: return
        viewModelScope.launch {
            settingsRepository.setGeminiApiKey(key)
            _uiState.update {
                it.copy(
                    apiKeyDraft = key,
                    clipboardDetectedKey = null,
                    apiKeyTestResult = "Pasted & saved key from clipboard!",
                    apiKeyTestError = false
                )
            }
        }
    }

    fun updateApiKeyDraft(value: String) {
        _uiState.update { it.copy(apiKeyDraft = value, apiKeyTestResult = null) }
    }

    fun updateLanguageSearchQuery(query: String) {
        _uiState.update { it.copy(languageSearchQuery = query) }
    }

    fun saveApiKey() {
        val key = _uiState.value.apiKeyDraft.trim()
        viewModelScope.launch {
            settingsRepository.setGeminiApiKey(key)
            _uiState.update {
                it.copy(
                    apiKeyTestResult = if (key.isEmpty()) "API key cleared" else "API key saved",
                    apiKeyTestError = false
                )
            }
        }
    }

    fun testGeminiConnection() {
        val key = _uiState.value.apiKeyDraft.trim()
        viewModelScope.launch {
            settingsRepository.setGeminiApiKey(key)
            _uiState.update {
                it.copy(isTestingApiKey = true, apiKeyTestResult = null, apiKeyTestError = false)
            }
            val result = geminiAssistant.verifyApiKey(key)
            result.onSuccess { msg ->
                _uiState.update {
                    it.copy(isTestingApiKey = false, apiKeyTestResult = msg, apiKeyTestError = false)
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isTestingApiKey = false,
                        apiKeyTestResult = err.localizedMessage ?: "Connection test failed",
                        apiKeyTestError = true
                    )
                }
            }
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    }

    fun setSoundVolume(volume: Float) {
        viewModelScope.launch { settingsRepository.setSoundVolume(volume) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHapticEnabled(enabled) }
    }

    fun setHapticStrength(strength: Float) {
        viewModelScope.launch { settingsRepository.setHapticStrength(strength) }
    }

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

    fun setAgslShaderEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAgslShaderEnabled(enabled) }
    }

    fun setShowEmojiButton(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowEmojiButton(show) }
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

    fun selectActiveLanguage(languageId: String) {
        commitPreviewAvro(trailing = "")
        viewModelScope.launch { settingsRepository.setActiveLanguageId(languageId) }
    }

    fun toggleLanguageEnabled(languageId: String, enabled: Boolean) {
        viewModelScope.launch { settingsRepository.toggleLanguageEnabled(languageId, enabled) }
    }

    fun toggleInAppPreviewKeyboard(visible: Boolean) {
        _uiState.update { it.copy(showInAppPreviewKeyboard = visible) }
    }

    fun updateSandboxText(text: String) {
        _uiState.update { it.copy(sandboxText = text) }
    }

    fun testMechanicalFeedback(hostView: View? = null) {
        val s = _uiState.value.settings
        if (s.soundEnabled) soundEngine.playKeyDown(KeyType.CHAR, s.soundVolume)
        if (s.hapticEnabled) hapticEngine.triggerKeyDown(KeyType.CHAR, s.hapticStrength, hostView)
    }

    // --- Interactive In-App Keyboard Preview Handlers ---

    fun onPreviewKeyDown(keySpec: KeySpec, touchX: Float, touchY: Float, hostView: View?) {
        val s = _uiState.value.settings
        if (s.soundEnabled) soundEngine.playKeyDown(keySpec.type, s.soundVolume)
        if (s.hapticEnabled) hapticEngine.triggerKeyDown(keySpec.type, s.hapticStrength, hostView)
        _uiState.update {
            it.copy(
                previewState = it.previewState.copy(
                    touchRipple = TouchRippleState(touchX, touchY, SystemClock.uptimeMillis())
                )
            )
        }
    }

    fun onPreviewKeyUp(keySpec: KeySpec, hostView: View?) {
        val s = _uiState.value.settings
        if (s.soundEnabled) soundEngine.playKeyUp(s.soundVolume)
        if (s.hapticEnabled) hapticEngine.triggerKeyUp(s.hapticStrength, hostView)

        val p = _uiState.value.previewState
        val isExternalSandbox = p.internalFocusTarget == InternalFocusTarget.NONE
        val isPhonetic = isExternalSandbox && p.activeLayout?.isPhonetic == true &&
            (p.activeLayer == KeyboardLayer.DEFAULT || p.activeLayer == KeyboardLayer.SHIFT)

        when (keySpec.type) {
            KeyType.CHAR -> {
                if (isPhonetic && keySpec.code.length == 1 && keySpec.code[0].isLetterOrDigit()) {
                    val updatedRoman = p.composingRoman + keySpec.code
                    val res = AvroPhoneticEngine.convert(updatedRoman)
                    _uiState.update {
                        it.copy(
                            previewState = it.previewState.copy(
                                composingRoman = updatedRoman,
                                avroCandidates = res.candidates,
                                shiftState = if (p.shiftState == ShiftState.ONCE) ShiftState.OFF else p.shiftState,
                                activeLayer = if (p.shiftState == ShiftState.ONCE) KeyboardLayer.DEFAULT else p.activeLayer
                            )
                        )
                    }
                } else {
                    if (isExternalSandbox && p.composingRoman.isNotEmpty()) commitPreviewAvro("")
                    appendPreviewText(keySpec.code, consumeShift = true)
                }
            }
            KeyType.PUNCTUATION -> {
                if (isExternalSandbox && p.composingRoman.isNotEmpty()) {
                    commitPreviewAvro(keySpec.code)
                } else {
                    appendPreviewText(keySpec.code, consumeShift = true)
                }
            }
            KeyType.SPACE -> {
                if (isExternalSandbox && p.composingRoman.isNotEmpty()) {
                    commitPreviewAvro(" ")
                } else {
                    appendPreviewText(" ", consumeShift = true)
                }
            }
            KeyType.ENTER -> {
                if (!isExternalSandbox) {
                    onPreviewDoneInternalInput()
                } else {
                    if (p.composingRoman.isNotEmpty()) commitPreviewAvro("")
                    appendPreviewText("\n", consumeShift = false)
                }
            }
            KeyType.BACKSPACE -> deletePreviewBackward()
            KeyType.GLOBE -> onPreviewSwipeLanguage(1, hostView)
            KeyType.SHIFT -> togglePreviewShift()
            KeyType.MODE -> {
                if (isExternalSandbox && p.composingRoman.isNotEmpty()) commitPreviewAvro("")
                val layer = when (keySpec.code) {
                    "SYMBOLS" -> KeyboardLayer.SYMBOLS
                    "SYMBOLS_EXT" -> KeyboardLayer.SYMBOLS_EXT
                    else -> KeyboardLayer.DEFAULT
                }
                _uiState.update {
                    it.copy(
                        previewState = it.previewState.copy(
                            activeLayer = layer,
                            shiftState = ShiftState.OFF
                        )
                    )
                }
            }
        }
    }

    fun onPreviewSelectAvroCandidate(candidate: String) {
        _uiState.update { state ->
            state.copy(
                sandboxText = state.sandboxText + candidate,
                previewState = state.previewState.copy(composingRoman = "", avroCandidates = emptyList())
            )
        }
    }

    private fun commitPreviewAvro(trailing: String) {
        _uiState.update { state ->
            val p = state.previewState
            if (p.composingRoman.isEmpty()) return@update state
            val top = p.avroCandidates.firstOrNull() ?: p.composingRoman
            state.copy(
                sandboxText = state.sandboxText + top + trailing,
                previewState = p.copy(composingRoman = "", avroCandidates = emptyList())
            )
        }
    }

    fun onPreviewLongPressCommit(charText: String, hostView: View?) {
        val s = _uiState.value.settings
        if (s.hapticEnabled) hapticEngine.triggerKeyDown(KeyType.CHAR, s.hapticStrength, hostView)
        commitPreviewAvro("")
        appendPreviewText(charText, consumeShift = true)
    }

    fun onPreviewRepeatBackspace(hostView: View?) {
        val s = _uiState.value.settings
        if (s.soundEnabled) soundEngine.playKeyDown(KeyType.BACKSPACE, s.soundVolume * 0.7f)
        if (s.hapticEnabled) hapticEngine.triggerTick(hostView)
        deletePreviewBackward()
    }

    private fun deletePreviewBackward() {
        _uiState.update { state ->
            val p = state.previewState
            when (p.internalFocusTarget) {
                InternalFocusTarget.API_KEY -> {
                    val cur = p.internalApiKeyDraft
                    if (cur.isEmpty()) return@update state
                    val idx = cur.offsetByCodePoints(cur.length, -1)
                    state.copy(previewState = p.copy(internalApiKeyDraft = cur.substring(0, idx)))
                }
                InternalFocusTarget.LANGUAGE_SEARCH -> {
                    val cur = p.languageSearchDraft
                    if (cur.isEmpty()) return@update state
                    val idx = cur.offsetByCodePoints(cur.length, -1)
                    state.copy(previewState = p.copy(languageSearchDraft = cur.substring(0, idx)))
                }
                InternalFocusTarget.EMOJI_SEARCH -> {
                    val cur = p.emojiSearchDraft
                    if (cur.isEmpty()) return@update state
                    val idx = cur.offsetByCodePoints(cur.length, -1)
                    state.copy(previewState = p.copy(emojiSearchDraft = cur.substring(0, idx)))
                }
                InternalFocusTarget.NONE -> {
                    if (p.composingRoman.isNotEmpty()) {
                        val trimmed = p.composingRoman.dropLast(1)
                        val conv = AvroPhoneticEngine.convert(trimmed)
                        state.copy(
                            previewState = p.copy(
                                composingRoman = trimmed,
                                avroCandidates = conv.candidates
                            )
                        )
                    } else {
                        val current = state.sandboxText
                        if (current.isEmpty()) return@update state
                        val lastCodePointStart = current.offsetByCodePoints(current.length, -1)
                        state.copy(sandboxText = current.substring(0, lastCodePointStart))
                    }
                }
            }
        }
    }

    fun onPreviewFocusInternalTarget(target: InternalFocusTarget) {
        _uiState.update {
            it.copy(
                previewState = it.previewState.copy(
                    internalFocusTarget = target,
                    internalApiKeyDraft = if (target == InternalFocusTarget.API_KEY) {
                        it.settings.geminiApiKey
                    } else {
                        it.previewState.internalApiKeyDraft
                    }
                )
            )
        }
    }

    fun onPreviewDoneInternalInput() {
        val target = _uiState.value.previewState.internalFocusTarget
        val draft = _uiState.value.previewState.internalApiKeyDraft.trim()
        _uiState.update {
            it.copy(
                apiKeyDraft = if (target == InternalFocusTarget.API_KEY) draft else it.apiKeyDraft,
                previewState = it.previewState.copy(internalFocusTarget = InternalFocusTarget.NONE)
            )
        }
        if (target == InternalFocusTarget.API_KEY) {
            viewModelScope.launch {
                settingsRepository.setGeminiApiKey(draft)
                setPreviewStatus(if (draft.isEmpty()) "API key cleared" else "API key saved", isError = false)
            }
        }
    }

    fun onPreviewPasteInternalApiKey() {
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
            _uiState.update {
                it.copy(
                    apiKeyDraft = pasted,
                    previewState = it.previewState.copy(internalApiKeyDraft = pasted)
                )
            }
            viewModelScope.launch {
                settingsRepository.setGeminiApiKey(pasted)
                setPreviewStatus("Pasted & saved API key", isError = false)
            }
        }
    }

    fun onPreviewClearInternalInput(target: InternalFocusTarget) {
        when (target) {
            InternalFocusTarget.API_KEY -> {
                _uiState.update {
                    it.copy(
                        apiKeyDraft = "",
                        previewState = it.previewState.copy(internalApiKeyDraft = "")
                    )
                }
                viewModelScope.launch { settingsRepository.setGeminiApiKey("") }
            }
            InternalFocusTarget.LANGUAGE_SEARCH -> {
                _uiState.update {
                    it.copy(previewState = it.previewState.copy(languageSearchDraft = ""))
                }
            }
            InternalFocusTarget.EMOJI_SEARCH -> {
                _uiState.update {
                    it.copy(previewState = it.previewState.copy(emojiSearchDraft = ""))
                }
            }
            InternalFocusTarget.NONE -> Unit
        }
    }

    fun onPreviewSwipeLanguage(delta: Int, hostView: View?) {
        commitPreviewAvro("")
        val state = _uiState.value
        val enabledLayouts = state.layouts.filter { it.id in state.settings.enabledLanguageIds }
            .ifEmpty { state.layouts }
        if (enabledLayouts.size <= 1) return

        if (state.settings.hapticEnabled) hapticEngine.triggerTick(hostView)
        val currentIdx = enabledLayouts.indexOfFirst { it.id == state.previewState.activeLayout?.id }
            .coerceAtLeast(0)
        val next = enabledLayouts[(currentIdx + delta + enabledLayouts.size) % enabledLayouts.size]
        _uiState.update {
            it.copy(
                previewState = it.previewState.copy(
                    activeLayout = next,
                    activeLayer = KeyboardLayer.DEFAULT,
                    shiftState = ShiftState.OFF
                )
            )
        }
        viewModelScope.launch { settingsRepository.setActiveLanguageId(next.id) }
    }

    fun onPreviewToggleVoiceLocale() {
        _uiState.update { state ->
            val current = state.previewState.activeVoiceLocale
            val next = if (current.startsWith("bn", ignoreCase = true)) "en-US" else "bn-BD"
            state.copy(previewState = state.previewState.copy(voiceLocaleOverride = next))
        }
    }

    fun onPreviewAiAction(action: AiTextAction) {
        commitPreviewAvro("")
        val currentText = _uiState.value.sandboxText
        if (currentText.isBlank()) {
            setPreviewStatus("Type some text in the sandbox first.", isError = true)
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    previewState = it.previewState.copy(
                        isAiBusy = true,
                        activeAiAction = action,
                        aiStatusMessage = null
                    )
                )
            }
            val result = geminiAssistant.runTextAction(
                apiKey = _uiState.value.settings.geminiApiKey,
                action = action,
                inputText = currentText
            )
            result.onSuccess { outcome ->
                lastUndoPreviousText = currentText
                _uiState.update {
                    it.copy(
                        sandboxText = outcome.text,
                        previewState = it.previewState.copy(
                            isAiBusy = false,
                            activeAiAction = null,
                            canUndoAi = true
                        )
                    )
                }
                setPreviewStatus("${outcome.sourceLabel} applied", isError = false)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(previewState = it.previewState.copy(isAiBusy = false, activeAiAction = null))
                }
                setPreviewStatus(err.localizedMessage ?: "AI request failed", isError = true)
            }
        }
    }

    fun onPreviewUndoAi() {
        val prev = lastUndoPreviousText ?: return
        lastUndoPreviousText = null
        _uiState.update {
            it.copy(
                sandboxText = prev,
                previewState = it.previewState.copy(canUndoAi = false)
            )
        }
        setPreviewStatus("Reverted AI edit", isError = false)
    }

    fun onPreviewStartVoice(): Boolean {
        commitPreviewAvro("")
        val localeTag = _uiState.value.previewState.activeVoiceLocale
        val res = voiceRecognizer.startListening(
            localeTag = localeTag,
            onAutoCompleted = { transcriptResult ->
                handlePreviewVoiceResult(transcriptResult, localeTag)
            }
        )
        res.onFailure { err ->
            setPreviewStatus(err.localizedMessage ?: "Speech recognition unavailable", isError = true)
        }
        return res.isSuccess
    }

    fun onPreviewStopVoice() {
        val localeTag = _uiState.value.previewState.activeVoiceLocale
        viewModelScope.launch {
            val res = voiceRecognizer.stopAndAwaitTranscript()
            handlePreviewVoiceResult(res, localeTag)
        }
    }

    fun onPreviewPasteClipboardEntry(entry: ClipboardEntry, hostView: View? = null) {
        val s = _uiState.value.settings
        if (s.soundEnabled) soundEngine.playKeyDown(KeyType.CHAR, s.soundVolume)
        if (s.hapticEnabled) hapticEngine.triggerTick(hostView)
        commitPreviewAvro("")
        appendPreviewText(entry.text, consumeShift = false)
    }

    fun onPreviewCopyCurrentField(hostView: View? = null) {
        val state = _uiState.value
        val s = state.settings
        if (s.hapticEnabled) hapticEngine.triggerTick(hostView)
        commitPreviewAvro("")
        val textToCopy = when (state.previewState.internalFocusTarget) {
            InternalFocusTarget.API_KEY -> state.previewState.internalApiKeyDraft
            InternalFocusTarget.LANGUAGE_SEARCH -> state.previewState.languageSearchDraft
            InternalFocusTarget.EMOJI_SEARCH -> state.previewState.emojiSearchDraft
            InternalFocusTarget.NONE -> state.sandboxText
        }.trim()
        if (textToCopy.isEmpty()) {
            setPreviewStatus("No text in current field to copy", isError = false)
            return
        }
        clipboardRepository.copyTextToSystemClipboard(textToCopy)
        viewModelScope.launch { clipboardRepository.addClip(textToCopy) }
        setPreviewStatus("Copied field text to clipboard", isError = false)
    }

    fun onPreviewTogglePinClipboardEntry(entryId: String) {
        viewModelScope.launch { clipboardRepository.togglePin(entryId) }
    }

    fun onPreviewDeleteClipboardEntry(entryId: String) {
        viewModelScope.launch { clipboardRepository.deleteEntry(entryId) }
    }

    fun onPreviewClearUnpinnedClipboard() {
        viewModelScope.launch { clipboardRepository.clearUnpinned() }
    }

    fun onPreviewEmojiSelected(emoji: String, hostView: View? = null) {
        val s = _uiState.value.settings
        if (s.soundEnabled) soundEngine.playKeyDown(KeyType.CHAR, s.soundVolume)
        if (s.hapticEnabled) hapticEngine.triggerTick(hostView)
        commitPreviewAvro("")
        _uiState.update { it.copy(sandboxText = it.sandboxText + emoji) }
        viewModelScope.launch { emojiRepository.recordEmojiUsed(emoji) }
    }

    fun onPreviewEmojiBackspace(hostView: View? = null) {
        val s = _uiState.value.settings
        if (s.soundEnabled) soundEngine.playKeyDown(KeyType.BACKSPACE, s.soundVolume * 0.7f)
        if (s.hapticEnabled) hapticEngine.triggerTick(hostView)
        deletePreviewBackward()
    }

    fun onPreviewClearRecentEmojis() {
        viewModelScope.launch { emojiRepository.clearRecent() }
    }

    private fun handlePreviewVoiceResult(result: Result<String>, localeTag: String) {
        viewModelScope.launch {
            result.onSuccess { rawTranscript ->
                if (rawTranscript.isBlank()) {
                    _uiState.update {
                        it.copy(
                            previewState = it.previewState.copy(
                                isAiBusy = false,
                                isRecordingVoice = false,
                                partialVoiceText = ""
                            )
                        )
                    }
                    return@onSuccess
                }

                val cur = _uiState.value.sandboxText
                val cleaned = VoiceTextFormatter.cleanTranscript(
                    rawTranscript = rawTranscript,
                    textBeforeCursor = cur,
                    localeTag = localeTag
                )
                lastUndoPreviousText = cur
                val updated = cur + cleaned
                _uiState.update {
                    it.copy(
                        sandboxText = updated,
                        previewState = it.previewState.copy(
                            isAiBusy = false,
                            isRecordingVoice = false,
                            partialVoiceText = "",
                            canUndoAi = true
                        )
                    )
                }
                setPreviewStatus("Done", isError = false)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        previewState = it.previewState.copy(
                            isAiBusy = false,
                            isRecordingVoice = false,
                            partialVoiceText = ""
                        )
                    )
                }
                val msg = err.localizedMessage?.takeIf {
                    it.isNotBlank() && !it.contains("unexpected", ignoreCase = true)
                } ?: "Voice recognition unavailable"
                setPreviewStatus(msg, isError = true)
            }
        }
    }

    fun dismissPreviewStatus() {
        _uiState.update {
            it.copy(previewState = it.previewState.copy(aiStatusMessage = null, isErrorStatus = false))
        }
    }

    private fun setPreviewStatus(msg: String, isError: Boolean) {
        _uiState.update {
            it.copy(previewState = it.previewState.copy(aiStatusMessage = msg, isErrorStatus = isError))
        }
    }

    private fun appendPreviewText(text: String, consumeShift: Boolean) {
        _uiState.update { state ->
            val p = state.previewState
            val nextShift = if (consumeShift && p.shiftState == ShiftState.ONCE) ShiftState.OFF else p.shiftState
            val nextLayer = if (consumeShift && p.shiftState == ShiftState.ONCE) KeyboardLayer.DEFAULT else p.activeLayer
            when (p.internalFocusTarget) {
                InternalFocusTarget.API_KEY -> state.copy(
                    previewState = p.copy(
                        internalApiKeyDraft = p.internalApiKeyDraft + text,
                        shiftState = nextShift,
                        activeLayer = nextLayer
                    )
                )
                InternalFocusTarget.LANGUAGE_SEARCH -> state.copy(
                    previewState = p.copy(
                        languageSearchDraft = p.languageSearchDraft + text,
                        shiftState = nextShift,
                        activeLayer = nextLayer
                    )
                )
                InternalFocusTarget.EMOJI_SEARCH -> state.copy(
                    previewState = p.copy(
                        emojiSearchDraft = p.emojiSearchDraft + text,
                        shiftState = nextShift,
                        activeLayer = nextLayer
                    )
                )
                InternalFocusTarget.NONE -> state.copy(
                    sandboxText = state.sandboxText + text,
                    previewState = p.copy(shiftState = nextShift, activeLayer = nextLayer)
                )
            }
        }
    }

    private fun togglePreviewShift() {
        val now = SystemClock.uptimeMillis()
        val isDoubleTap = (now - lastShiftTapMs) < 350L
        lastShiftTapMs = now
        _uiState.update { state ->
            val p = state.previewState
            val nextShift = when {
                isDoubleTap && p.shiftState == ShiftState.ONCE -> ShiftState.CAPS_LOCK
                p.shiftState == ShiftState.OFF -> ShiftState.ONCE
                else -> ShiftState.OFF
            }
            val nextLayer = if (nextShift == ShiftState.OFF) KeyboardLayer.DEFAULT else KeyboardLayer.SHIFT
            state.copy(previewState = p.copy(shiftState = nextShift, activeLayer = nextLayer))
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
        voiceRecognizer.release()
    }
}
