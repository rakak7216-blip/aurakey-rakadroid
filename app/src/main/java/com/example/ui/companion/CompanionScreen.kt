package com.example.ui.companion

import android.os.Build
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ime.ui.HsvColorWheelPicker
import com.example.ime.ui.LiquidGlassKeyboardView
import com.example.ui.theme.CuratedAccentSwatches
import com.example.ui.theme.KeycapBorderSpecular
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.LiquidCyanGlow
import com.example.ui.theme.LiquidEmerald
import com.example.ui.theme.LiquidIndigo
import com.example.ui.theme.LiquidRose
import com.example.ui.theme.LiquidThemePreset
import com.example.ui.theme.LiquidViolet
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark

@Composable
fun CompanionScreen(
    uiState: CompanionUiState,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onGetFreeApiKey: () -> Unit,
    onPasteClipboardKey: () -> Unit,
    onApiKeyDraftChange: (String) -> Unit,
    onSaveApiKey: () -> Unit,
    onTestApiKey: () -> Unit,
    onSoundEnabledChange: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onHapticStrengthChange: (Float) -> Unit,
    onTestClickSound: (View?) -> Unit,
    onSelectThemePreset: (String) -> Unit,
    onSelectAccentHex: (Long) -> Unit,
    onSelectKeyTintHex: (Long) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onKeyHeightChange: (Float) -> Unit,
    onKeyGapChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onAgslShaderChange: (Boolean) -> Unit,
    onShowEmojiButtonChange: (Boolean) -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onWallpaperOpacityChange: (Float) -> Unit,
    onWallpaperBlurChange: (Float) -> Unit,
    onWallpaperDimChange: (Float) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleLanguageEnabled: (String, Boolean) -> Unit,
    onLanguageSearchQueryChange: (String) -> Unit,
    onSandboxTextChange: (String) -> Unit,
    onTogglePreviewKeyboard: (Boolean) -> Unit,
    viewModel: CompanionViewModel
) {
    val hostView = LocalView.current

    Scaffold(
        containerColor = ObsidianNight,
        bottomBar = {
            AnimatedVisibility(visible = uiState.showInAppPreviewKeyboard) {
                LiquidGlassKeyboardView(
                    state = uiState.previewState,
                    onKeyDown = viewModel::onPreviewKeyDown,
                    onKeyUp = viewModel::onPreviewKeyUp,
                    onLongPressCharacterCommit = viewModel::onPreviewLongPressCommit,
                    onRepeatBackspace = viewModel::onPreviewRepeatBackspace,
                    onSwipeSpaceLanguage = viewModel::onPreviewSwipeLanguage,
                    onSelectAvroCandidate = viewModel::onPreviewSelectAvroCandidate,
                    onAiAction = viewModel::onPreviewAiAction,
                    onUndoAi = viewModel::onPreviewUndoAi,
                    onStartVoice = viewModel::onPreviewStartVoice,
                    onStopVoice = viewModel::onPreviewStopVoice,
                    onToggleVoiceLocale = viewModel::onPreviewToggleVoiceLocale,
                    onDismissStatus = viewModel::dismissPreviewStatus,
                    onGetFreeApiKey = onGetFreeApiKey,
                    onOpenCompanionSetup = onRequestMicPermission,
                    onShowImePicker = onShowImePicker,
                    onHideKeyboard = { onTogglePreviewKeyboard(false) },
                    onSelectThemePreset = onSelectThemePreset,
                    onSelectAccentHex = onSelectAccentHex,
                    onSelectKeyTintHex = onSelectKeyTintHex,
                    onGlassOpacityChange = onGlassOpacityChange,
                    onKeyHeightChange = onKeyHeightChange,
                    onKeyGapChange = onKeyGapChange,
                    onCornerRadiusChange = onCornerRadiusChange,
                    onPickWallpaper = onPickWallpaper,
                    onClearWallpaper = onClearWallpaper,
                    onWallpaperOpacityChange = onWallpaperOpacityChange,
                    onWallpaperBlurChange = onWallpaperBlurChange,
                    onWallpaperDimChange = onWallpaperDimChange,
                    onToggleLanguageEnabled = onToggleLanguageEnabled,
                    onSelectLanguage = onSelectLanguage,
                    onFocusInternalTarget = viewModel::onPreviewFocusInternalTarget,
                    onDoneInternalInput = viewModel::onPreviewDoneInternalInput,
                    onPasteInternalApiKey = viewModel::onPreviewPasteInternalApiKey,
                    onClearInternalInput = viewModel::onPreviewClearInternalInput,
                    onPasteClipboardEntry = viewModel::onPreviewPasteClipboardEntry,
                    onCopyCurrentField = viewModel::onPreviewCopyCurrentField,
                    onTogglePinClipboardEntry = viewModel::onPreviewTogglePinClipboardEntry,
                    onDeleteClipboardEntry = viewModel::onPreviewDeleteClipboardEntry,
                    onClearUnpinnedClipboard = viewModel::onPreviewClearUnpinnedClipboard,
                    onSelectEmoji = viewModel::onPreviewEmojiSelected,
                    onEmojiPickerBackspace = viewModel::onPreviewEmojiBackspace,
                    onClearRecentEmojis = viewModel::onPreviewClearRecentEmojis,
                    onShowEmojiButtonChange = onShowEmojiButtonChange
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    HeroHeaderCard(uiState = uiState)
                }

                item {
                    SandboxPlaygroundCard(
                        sandboxText = uiState.sandboxText,
                        composingPreview = uiState.previewState.avroCandidates.firstOrNull().orEmpty(),
                        showPreview = uiState.showInAppPreviewKeyboard,
                        onSandboxTextChange = onSandboxTextChange,
                        onTogglePreview = onTogglePreviewKeyboard
                    )
                }

                item {
                    SystemSetupCard(
                        isImeEnabled = uiState.isImeEnabled,
                        isImeSelected = uiState.isImeSelected,
                        hasRecordPermission = uiState.hasRecordPermission,
                        onOpenImeSettings = onOpenImeSettings,
                        onShowImePicker = onShowImePicker,
                        onRequestMicPermission = onRequestMicPermission
                    )
                }

                item {
                    GeminiApiKeyCard(
                        apiKeyDraft = uiState.apiKeyDraft,
                        clipboardDetectedKey = uiState.clipboardDetectedKey,
                        isTesting = uiState.isTestingApiKey,
                        testResult = uiState.apiKeyTestResult,
                        isError = uiState.apiKeyTestError,
                        onGetFreeApiKey = onGetFreeApiKey,
                        onPasteClipboardKey = onPasteClipboardKey,
                        onDraftChange = onApiKeyDraftChange,
                        onSave = onSaveApiKey,
                        onTest = onTestApiKey
                    )
                }

                item {
                    LiveThemeCustomizerCard(
                        uiState = uiState,
                        onSelectPreset = onSelectThemePreset,
                        onSelectAccentHex = onSelectAccentHex,
                        onSelectKeyTintHex = onSelectKeyTintHex,
                        onGlassOpacityChange = onGlassOpacityChange,
                        onKeyHeightChange = onKeyHeightChange,
                        onKeyGapChange = onKeyGapChange,
                        onCornerRadiusChange = onCornerRadiusChange,
                        onAgslShaderChange = onAgslShaderChange,
                        onShowEmojiButtonChange = onShowEmojiButtonChange,
                        onPickWallpaper = onPickWallpaper,
                        onClearWallpaper = onClearWallpaper,
                        onWallpaperOpacityChange = onWallpaperOpacityChange,
                        onWallpaperBlurChange = onWallpaperBlurChange,
                        onWallpaperDimChange = onWallpaperDimChange,
                        onSelectLanguage = onSelectLanguage,
                        onToggleLanguageEnabled = onToggleLanguageEnabled,
                        onLanguageSearchQueryChange = onLanguageSearchQueryChange
                    )
                }

                item {
                    AudioAndHapticsCard(
                        uiState = uiState,
                        onSoundEnabledChange = onSoundEnabledChange,
                        onSoundVolumeChange = onSoundVolumeChange,
                        onHapticEnabledChange = onHapticEnabledChange,
                        onHapticStrengthChange = onHapticStrengthChange,
                        onTestClickSound = { onTestClickSound(hostView) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroHeaderCard(uiState: CompanionUiState) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(162.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, KeycapBorderSpecular, RoundedCornerShape(24.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_liquid_glass_hero_1796796056598),
            contentDescription = "AuraKey Liquid Glass aesthetic backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianNight.copy(alpha = 0.22f),
                            ObsidianNight.copy(alpha = 0.88f)
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "AuraKey",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimaryDark
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(LiquidCyan.copy(alpha = 0.20f))
                            .border(1.dp, LiquidCyanGlow.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Liquid Glass IME",
                            style = MaterialTheme.typography.labelSmall,
                            color = LiquidCyanGlow
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBadge(
                        label = if (uiState.isImeSelected) "Active IME" else if (uiState.isImeEnabled) "IME Enabled" else "IME Off",
                        active = uiState.isImeSelected || uiState.isImeEnabled
                    )
                    StatusBadge(
                        label = if (uiState.hasRecordPermission) "Mic Ready" else "Mic Needed",
                        active = uiState.hasRecordPermission
                    )
                    StatusBadge(
                        label = LiquidThemePreset.fromId(uiState.settings.themePresetId).displayName,
                        active = true
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(label: String, active: Boolean) {
    val color = if (active) LiquidEmerald else TextSecondaryDark
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(ObsidianElevated.copy(alpha = 0.82f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextPrimaryDark)
    }
}

@Composable
private fun SandboxPlaygroundCard(
    sandboxText: String,
    composingPreview: String,
    showPreview: Boolean,
    onSandboxTextChange: (String) -> Unit,
    onTogglePreview: (Boolean) -> Unit
) {
    GlassCard(
        title = "Live Keyboard & AI Sandbox",
        icon = Icons.Rounded.Keyboard,
        accent = LiquidCyan
    ) {
        if (showPreview) {
            val combined = if (composingPreview.isNotEmpty()) "$sandboxText[$composingPreview]" else sandboxText
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianElevated.copy(alpha = 0.72f))
                    .border(1.dp, LiquidCyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
                    .testTag("sandbox_text_field")
            ) {
                Text(
                    text = combined.ifEmpty { "Use the AuraKey keyboard below to type, backspace, or test AI…" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (combined.isEmpty()) TextSecondaryDark else TextPrimaryDark
                )
            }
        } else {
            OutlinedTextField(
                value = sandboxText,
                onValueChange = onSandboxTextChange,
                label = { Text("Tap to test your system AuraKey keyboard") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sandbox_text_field")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Interactive In-App Keyboard Preview",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondaryDark,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = showPreview,
                onCheckedChange = onTogglePreview,
                modifier = Modifier.testTag("toggle_preview_keyboard_switch")
            )
        }
    }
}

@Composable
private fun SystemSetupCard(
    isImeEnabled: Boolean,
    isImeSelected: Boolean,
    hasRecordPermission: Boolean,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
    onRequestMicPermission: () -> Unit
) {
    GlassCard(
        title = "Android IME & Permissions",
        icon = Icons.Rounded.SettingsInputComponent,
        accent = LiquidIndigo
    ) {
        Text(
            text = "Enable AuraKey in system Input Method settings to type across every Android app.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryDark
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenImeSettings,
                colors = ButtonDefaults.buttonColors(containerColor = LiquidCyan, contentColor = ObsidianNight),
                modifier = Modifier
                    .weight(1f)
                    .testTag("enable_ime_button")
            ) {
                Text(if (isImeEnabled) "IME Settings ✓" else "Enable AuraKey")
            }

            FilledTonalButton(
                onClick = onShowImePicker,
                modifier = Modifier
                    .weight(1f)
                    .testTag("select_ime_button")
            ) {
                Text(if (isImeSelected) "Active ✓" else "Switch IME")
            }
        }

        OutlinedButton(
            onClick = onRequestMicPermission,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("grant_mic_button")
        ) {
            Icon(
                imageVector = if (hasRecordPermission) Icons.Rounded.CheckCircle else Icons.Rounded.Mic,
                contentDescription = null,
                tint = if (hasRecordPermission) LiquidEmerald else LiquidCyan,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = if (hasRecordPermission) "Microphone Permission Granted" else "Grant Microphone for AI Voice Typing",
                color = TextPrimaryDark
            )
        }
    }
}

@Composable
private fun GeminiApiKeyCard(
    apiKeyDraft: String,
    clipboardDetectedKey: String?,
    isTesting: Boolean,
    testResult: String?,
    isError: Boolean,
    onGetFreeApiKey: () -> Unit,
    onPasteClipboardKey: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSave: () -> Unit,
    onTest: () -> Unit
) {
    var keyVisible by remember { mutableStateOf(false) }

    GlassCard(
        title = "Frictionless Gemini 2.5 Flash Setup",
        icon = Icons.Rounded.AutoAwesome,
        accent = LiquidViolet
    ) {
        Text(
            text = "Tap Get Free API Key, copy your key from Google AI Studio, and switch back — AuraKey auto-detects and saves it from your clipboard.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondaryDark
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onGetFreeApiKey,
                colors = ButtonDefaults.buttonColors(containerColor = LiquidCyan, contentColor = ObsidianNight),
                modifier = Modifier
                    .weight(1f)
                    .testTag("get_free_api_key_button")
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Get Free API Key")
            }

            if (!clipboardDetectedKey.isNullOrBlank()) {
                FilledTonalButton(
                    onClick = onPasteClipboardKey,
                    modifier = Modifier.testTag("paste_clipboard_key_button")
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Auto-Paste")
                }
            }
        }

        OutlinedTextField(
            value = apiKeyDraft,
            onValueChange = onDraftChange,
            label = { Text("Gemini API Key") },
            placeholder = { Text("AIza...") },
            singleLine = true,
            visualTransformation = if (keyVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { keyVisible = !keyVisible }) {
                    Icon(
                        imageVector = if (keyVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "Toggle API key visibility"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gemini_api_key_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onSave,
                modifier = Modifier
                    .weight(1f)
                    .testTag("save_api_key_button")
            ) {
                Text("Save Key")
            }

            OutlinedButton(
                onClick = onTest,
                enabled = !isTesting,
                modifier = Modifier
                    .weight(1f)
                    .testTag("test_api_key_button")
            ) {
                if (isTesting) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Text("Test Connection")
                }
            }
        }

        if (!testResult.isNullOrBlank()) {
            Text(
                text = testResult,
                style = MaterialTheme.typography.labelLarge,
                color = if (isError) LiquidRose else LiquidEmerald
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveThemeCustomizerCard(
    uiState: CompanionUiState,
    onSelectPreset: (String) -> Unit,
    onSelectAccentHex: (Long) -> Unit,
    onSelectKeyTintHex: (Long) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onKeyHeightChange: (Float) -> Unit,
    onKeyGapChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onAgslShaderChange: (Boolean) -> Unit,
    onShowEmojiButtonChange: (Boolean) -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onWallpaperOpacityChange: (Float) -> Unit,
    onWallpaperBlurChange: (Float) -> Unit,
    onWallpaperDimChange: (Float) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleLanguageEnabled: (String, Boolean) -> Unit,
    onLanguageSearchQueryChange: (String) -> Unit
) {
    val s = uiState.settings
    var editKeyTint by remember { mutableStateOf(false) }

    GlassCard(
        title = "Themes, Color Wheel & Wallpaper",
        icon = Icons.Rounded.Palette,
        accent = LiquidViolet
    ) {
        Text("Vibe Presets (OLED, Dark & Liquid Glass)", style = MaterialTheme.typography.titleMedium, color = TextPrimaryDark)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LiquidThemePreset.entries.forEach { preset ->
                val selected = s.themePresetId == preset.id
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) LiquidCyan.copy(alpha = 0.18f) else ObsidianElevated)
                        .border(
                            width = if (selected) 1.3.dp else 0.8.dp,
                            color = if (selected) LiquidCyanGlow else KeycapBorderSpecular,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectPreset(preset.id) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(preset.swatchPrimary, preset.swatchSecondary)))
                            .border(0.8.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                    )
                    Text(
                        text = preset.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimaryDark
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (editKeyTint) "Custom Key Tint" else "Custom Glow Accent",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimaryDark
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = !editKeyTint,
                    onClick = { editKeyTint = false },
                    label = { Text("Accent") }
                )
                FilterChip(
                    selected = editKeyTint,
                    onClick = { editKeyTint = true },
                    label = { Text("Key Tint") }
                )
            }
        }

        HsvColorWheelPicker(
            initialColorHex = if (editKeyTint) s.customKeyTintHex else s.customAccentHex,
            textColor = TextSecondaryDark,
            onColorSelected = { hex ->
                if (editKeyTint) onSelectKeyTintHex(hex) else onSelectAccentHex(hex)
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CuratedAccentSwatches.forEach { swatch ->
                val activeHex = if (editKeyTint) s.customKeyTintHex else s.customAccentHex
                val selected = activeHex == swatch.hex
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(swatch.color)
                        .border(
                            width = if (selected) 2.2.dp else 1.dp,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                            shape = CircleShape
                        )
                        .clickable {
                            if (editKeyTint) onSelectKeyTintHex(swatch.hex) else onSelectAccentHex(swatch.hex)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = swatch.name, tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }

        // Gallery Background Image Picker + Blur & Dim Controls
        Text("Gallery Background Wallpaper", style = MaterialTheme.typography.titleMedium, color = TextPrimaryDark)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onPickWallpaper,
                modifier = Modifier
                    .weight(1f)
                    .testTag("companion_pick_wallpaper_button")
            ) {
                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(if (s.wallpaperPath.isBlank()) "Pick Background Image" else "Change Wallpaper")
            }

            if (s.wallpaperPath.isNotBlank()) {
                OutlinedButton(
                    onClick = onClearWallpaper,
                    modifier = Modifier.testTag("companion_clear_wallpaper_button")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear wallpaper", modifier = Modifier.size(18.dp))
                }
            }
        }

        if (s.wallpaperPath.isNotBlank()) {
            Text("Image Opacity: ${(s.wallpaperOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
            Slider(value = s.wallpaperOpacity, onValueChange = onWallpaperOpacityChange, valueRange = 0f..1f)

            Text("Dark Dim Overlay: ${(s.wallpaperDimAlpha * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
            Slider(value = s.wallpaperDimAlpha, onValueChange = onWallpaperDimChange, valueRange = 0f..0.90f)

            Text("Wallpaper Blur: ${s.wallpaperBlurDp.toInt()} dp", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
            Slider(value = s.wallpaperBlurDp, onValueChange = onWallpaperBlurChange, valueRange = 0f..25f)
        }

        Text("Key Glass Opacity: ${(s.glassOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
        Slider(value = s.glassOpacity, onValueChange = onGlassOpacityChange, valueRange = 0.15f..0.96f)

        Text("Keyboard Key Height: ${s.keyHeightDp.toInt()} dp", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
        Slider(value = s.keyHeightDp, onValueChange = onKeyHeightChange, valueRange = 40f..60f)

        Text("Key Gap: ${s.keyGapDp.toInt()} dp", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
        Slider(value = s.keyGapDp, onValueChange = onKeyGapChange, valueRange = 2f..10f)

        Text("Key Corner Radius: ${s.keyCornerRadiusDp.toInt()} dp", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
        Slider(value = s.keyCornerRadiusDp, onValueChange = onCornerRadiusChange, valueRange = 4f..20f)

        SettingToggleRow(
            title = "AGSL RuntimeShader Ripples",
            subtitle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                "Android 13+ GPU shader active"
            } else {
                "Compose radial-glow fallback active"
            },
            checked = s.agslShaderEnabled,
            onCheckedChange = onAgslShaderChange,
            testTag = "toggle_agsl_switch"
        )

        SettingToggleRow(
            title = "Show Emoji Button",
            subtitle = "Show or hide the Emoji picker tab on the keyboard",
            checked = s.showEmojiButton,
            onCheckedChange = onShowEmojiButtonChange,
            testTag = "companion_toggle_emoji_switch"
        )

        Text("Multi-Language Manager (${uiState.layouts.size} Languages)", style = MaterialTheme.typography.titleMedium, color = TextPrimaryDark)
        OutlinedTextField(
            value = uiState.languageSearchQuery,
            onValueChange = onLanguageSearchQueryChange,
            label = { Text("Search languages (Bangla, Arabic, Japanese…)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("companion_language_search_input")
        )

        val filteredLayouts = remember(uiState.layouts, uiState.languageSearchQuery) {
            val q = uiState.languageSearchQuery.trim()
            if (q.isEmpty()) uiState.layouts
            else uiState.layouts.filter {
                it.displayName.contains(q, ignoreCase = true) ||
                    it.nativeName.contains(q, ignoreCase = true) ||
                    it.shortLabel.contains(q, ignoreCase = true) ||
                    it.id.contains(q, ignoreCase = true)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            filteredLayouts.forEach { layout ->
                val enabled = layout.id in s.enabledLanguageIds
                val active = layout.id == s.activeLanguageId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) LiquidCyan.copy(alpha = 0.16f) else ObsidianElevated.copy(alpha = 0.72f))
                        .border(
                            width = if (active) 1.1.dp else 0.7.dp,
                            color = if (active) LiquidCyanGlow else KeycapBorderSpecular.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectLanguage(layout.id) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = layout.displayName,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = TextPrimaryDark
                        )
                        Text(
                            text = buildString {
                                if (layout.nativeName.isNotBlank()) append(layout.nativeName) else append(layout.localeTag)
                                if (layout.isPhonetic) append(" • Avro Phonetic")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondaryDark
                        )
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { checked -> onToggleLanguageEnabled(layout.id, checked) },
                        enabled = !enabled || s.enabledLanguageIds.size > 1,
                        modifier = Modifier.testTag("companion_lang_switch_${layout.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioAndHapticsCard(
    uiState: CompanionUiState,
    onSoundEnabledChange: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onHapticStrengthChange: (Float) -> Unit,
    onTestClickSound: () -> Unit
) {
    val s = uiState.settings
    GlassCard(
        title = "120fps Clicky Audio & Hardware Haptics",
        icon = Icons.Rounded.VolumeUp,
        accent = LiquidCyanGlow
    ) {
        SettingToggleRow(
            title = "Mechanical Key-Down & Key-Up Clicks",
            subtitle = "Low-latency SoundPool WAV mixer with ±5% pitch variation",
            checked = s.soundEnabled,
            onCheckedChange = onSoundEnabledChange,
            testTag = "toggle_sound_switch"
        )
        if (s.soundEnabled) {
            Text("Click Volume: ${(s.soundVolume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
            Slider(value = s.soundVolume, onValueChange = onSoundVolumeChange)
        }

        SettingToggleRow(
            title = "Standard Android Hardware Haptics",
            subtitle = "Uses HapticFeedbackConstants (KEYBOARD_TAP / CLOCK_TICK) & VibratorManager",
            checked = s.hapticEnabled,
            onCheckedChange = onHapticEnabledChange,
            testTag = "toggle_haptics_switch"
        )
        if (s.hapticEnabled) {
            Text("Haptic Strength: ${(s.hapticStrength * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondaryDark)
            Slider(value = s.hapticStrength, onValueChange = onHapticStrengthChange, valueRange = 0.1f..1f)
        }

        FilledTonalButton(
            onClick = onTestClickSound,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("test_click_feedback_button")
        ) {
            Icon(Icons.Rounded.Vibration, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text("Test Mechanical Click + Haptic")
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) TextPrimaryDark else TextSecondaryDark
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondaryDark
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun GlassCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface.copy(alpha = 0.92f)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, KeycapBorderSpecular.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    color = TextPrimaryDark
                )
            }
            content()
        }
    }
}
