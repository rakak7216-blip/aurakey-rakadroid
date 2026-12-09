package com.example.ime

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.ime.ui.LiquidGlassKeyboardView
import com.example.ui.theme.AuraKeyTheme

/**
 * Custom InputMethodService bridging Jetpack Compose smoothly into the IME window.
 * Supports keepScreenOn during voice typing, ClipboardManager primary-clip history listener,
 * internal-focus text inputs without stacking keyboards, quick IME switcher, and
 * right-aligned requestHideSelf(0) dismiss chevron.
 */
class LiquidGlassImeService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    private lateinit var viewModel: KeyboardViewModel
    private var rootComposeView: ComposeView? = null
    private var clipboardManager: ClipboardManager? = null

    private val primaryClipListener = ClipboardManager.OnPrimaryClipChangedListener {
        if (::viewModel.isInitialized) {
            viewModel.onSystemPrimaryClipChanged()
        }
    }

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[KeyboardViewModel::class.java]

        clipboardManager = (getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.also { cm ->
            runCatching { cm.addPrimaryClipChangedListener(primaryClipListener) }
        }
    }

    override fun onCreateInputView(): View {
        attachTreeOwnersToWindowDecor()

        val composeView = ComposeView(this).apply {
            isHapticFeedbackEnabled = true
            setViewTreeLifecycleOwner(this@LiquidGlassImeService)
            setViewTreeViewModelStoreOwner(this@LiquidGlassImeService)
            setViewTreeSavedStateRegistryOwner(this@LiquidGlassImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                AuraKeyTheme(darkTheme = true) {
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                    // Keep display awake while SpeechRecognizer is actively listening
                    LaunchedEffect(uiState.isRecordingVoice) {
                        keepScreenOn = uiState.isRecordingVoice
                    }

                    DisposableEffect(Unit) {
                        onDispose {
                            keepScreenOn = false
                        }
                    }

                    LiquidGlassKeyboardView(
                        state = uiState,
                        onKeyDown = viewModel::onKeyDown,
                        onKeyUp = viewModel::onKeyUp,
                        onLongPressCharacterCommit = viewModel::onLongPressCharacterCommit,
                        onRepeatBackspace = viewModel::onRepeatBackspace,
                        onSwipeSpaceLanguage = viewModel::switchLanguageByDelta,
                        onSelectAvroCandidate = viewModel::onSelectAvroCandidate,
                        onAiAction = viewModel::triggerAiTextAction,
                        onUndoAi = viewModel::undoLastAiAction,
                        onStartVoice = viewModel::startVoiceCapture,
                        onStopVoice = viewModel::finishVoiceCaptureAndTranscribe,
                        onToggleVoiceLocale = viewModel::toggleVoiceLocale,
                        onDismissStatus = viewModel::dismissStatus,
                        onGetFreeApiKey = {
                            viewModel.checkClipboardAndImportApiKeyIfNeeded(openBrowserIfMissing = true)
                        },
                        onOpenCompanionSetup = ::launchCompanionApp,
                        onShowImePicker = ::showSystemImePicker,
                        onHideKeyboard = { requestHideSelf(0) },
                        onSelectThemePreset = viewModel::setThemePresetId,
                        onSelectAccentHex = viewModel::setCustomAccentHex,
                        onSelectKeyTintHex = viewModel::setCustomKeyTintHex,
                        onGlassOpacityChange = viewModel::setGlassOpacity,
                        onKeyHeightChange = viewModel::setKeyHeightDp,
                        onKeyGapChange = viewModel::setKeyGapDp,
                        onCornerRadiusChange = viewModel::setKeyCornerRadiusDp,
                        onPickWallpaper = viewModel::launchWallpaperPicker,
                        onClearWallpaper = viewModel::clearWallpaper,
                        onWallpaperOpacityChange = viewModel::setWallpaperOpacity,
                        onWallpaperBlurChange = viewModel::setWallpaperBlurDp,
                        onWallpaperDimChange = viewModel::setWallpaperDimAlpha,
                        onToggleLanguageEnabled = viewModel::toggleLanguageEnabled,
                        onSelectLanguage = viewModel::selectLanguageById,
                        onFocusInternalTarget = viewModel::focusInternalTarget,
                        onDoneInternalInput = viewModel::doneInternalInput,
                        onPasteInternalApiKey = viewModel::pasteIntoInternalApiKey,
                        onClearInternalInput = viewModel::clearInternalInput,
                        onPasteClipboardEntry = viewModel::pasteClipboardEntry,
                        onCopyCurrentField = viewModel::copyCurrentFieldToClipboard,
                        onTogglePinClipboardEntry = viewModel::togglePinClipboardEntry,
                        onDeleteClipboardEntry = viewModel::deleteClipboardEntry,
                        onClearUnpinnedClipboard = viewModel::clearUnpinnedClipboard,
                        onSelectEmoji = viewModel::onEmojiSelected,
                        onEmojiPickerBackspace = viewModel::onEmojiPickerBackspace,
                        onClearRecentEmojis = viewModel::clearRecentEmojis,
                        onShowEmojiButtonChange = viewModel::setShowEmojiButton
                    )
                }
            }
        }
        rootComposeView = composeView
        return composeView
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        attachTreeOwnersToWindowDecor()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        viewModel.attachInputConnection(currentInputConnection, editorInfo)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        rootComposeView?.keepScreenOn = false
        viewModel.onWindowHidden()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        rootComposeView?.keepScreenOn = false
        viewModel.onWindowHidden()
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onDestroy() {
        rootComposeView?.keepScreenOn = false
        rootComposeView = null
        runCatching {
            clipboardManager?.removePrimaryClipChangedListener(primaryClipListener)
        }
        clipboardManager = null
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun attachTreeOwnersToWindowDecor() {
        val decorView = window?.window?.decorView ?: return
        decorView.setViewTreeLifecycleOwner(this)
        decorView.setViewTreeViewModelStoreOwner(this)
        decorView.setViewTreeSavedStateRegistryOwner(this)
    }

    private fun showSystemImePicker() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }

    private fun launchCompanionApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }
}
