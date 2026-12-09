package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.companion.CompanionScreen
import com.example.ui.companion.CompanionViewModel
import com.example.ui.theme.AuraKeyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AuraKeyTheme(darkTheme = true) {
                val vm: CompanionViewModel = viewModel()
                val uiState by vm.uiState.collectAsStateWithLifecycle()

                val micPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) {
                    vm.refreshSystemStatus()
                }

                LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                    vm.refreshSystemStatus()
                    vm.checkClipboardForApiKey()
                }

                CompanionScreen(
                    uiState = uiState,
                    onOpenImeSettings = {
                        startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                    },
                    onShowImePicker = {
                        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                        imm?.showInputMethodPicker()
                    },
                    onRequestMicPermission = {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    onGetFreeApiKey = vm::launchGetFreeApiKey,
                    onPasteClipboardKey = vm::pasteDetectedClipboardKey,
                    onApiKeyDraftChange = vm::updateApiKeyDraft,
                    onSaveApiKey = vm::saveApiKey,
                    onTestApiKey = vm::testGeminiConnection,
                    onSoundEnabledChange = vm::setSoundEnabled,
                    onSoundVolumeChange = vm::setSoundVolume,
                    onHapticEnabledChange = vm::setHapticEnabled,
                    onHapticStrengthChange = vm::setHapticStrength,
                    onTestClickSound = vm::testMechanicalFeedback,
                    onSelectThemePreset = vm::setThemePresetId,
                    onSelectAccentHex = vm::setCustomAccentHex,
                    onSelectKeyTintHex = vm::setCustomKeyTintHex,
                    onGlassOpacityChange = vm::setGlassOpacity,
                    onKeyHeightChange = vm::setKeyHeightDp,
                    onKeyGapChange = vm::setKeyGapDp,
                    onCornerRadiusChange = vm::setKeyCornerRadiusDp,
                    onAgslShaderChange = vm::setAgslShaderEnabled,
                    onShowEmojiButtonChange = vm::setShowEmojiButton,
                    onPickWallpaper = vm::launchWallpaperPicker,
                    onClearWallpaper = vm::clearWallpaper,
                    onWallpaperOpacityChange = vm::setWallpaperOpacity,
                    onWallpaperBlurChange = vm::setWallpaperBlurDp,
                    onWallpaperDimChange = vm::setWallpaperDimAlpha,
                    onSelectLanguage = vm::selectActiveLanguage,
                    onToggleLanguageEnabled = vm::toggleLanguageEnabled,
                    onLanguageSearchQueryChange = vm::updateLanguageSearchQuery,
                    onSandboxTextChange = vm::updateSandboxText,
                    onTogglePreviewKeyboard = vm::toggleInAppPreviewKeyboard,
                    viewModel = vm
                )
            }
        }
    }
}
