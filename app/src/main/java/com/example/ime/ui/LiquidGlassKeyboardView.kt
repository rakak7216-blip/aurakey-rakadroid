package com.example.ime.ui

import android.os.Build
import android.view.View
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.North
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.example.ai.AiTextAction
import com.example.data.model.ClipboardEntry
import com.example.data.model.KeySpec
import com.example.data.model.KeyType
import com.example.data.model.KeyboardLayer
import com.example.data.model.ShiftState
import com.example.ime.InternalFocusTarget
import com.example.ime.KeyboardUiState
import com.example.ui.picker.WallpaperHelper
import com.example.ui.theme.KeycapFontFamily
import com.example.ui.theme.LiquidEmerald
import com.example.ui.theme.LiquidRose
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ResolvedLiquidPalette
import com.example.ui.theme.rememberResolvedLiquidPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun LiquidGlassKeyboardView(
    state: KeyboardUiState,
    onKeyDown: (KeySpec, Float, Float, View?) -> Unit,
    onKeyUp: (KeySpec, View?) -> Unit,
    onLongPressCharacterCommit: (String, View?) -> Unit,
    onRepeatBackspace: (View?) -> Unit,
    onSwipeSpaceLanguage: (Int, View?) -> Unit,
    onSelectAvroCandidate: (String) -> Unit,
    onAiAction: (AiTextAction) -> Unit,
    onUndoAi: () -> Unit,
    onStartVoice: () -> Boolean,
    onStopVoice: () -> Unit,
    onToggleVoiceLocale: () -> Unit,
    onDismissStatus: () -> Unit,
    onGetFreeApiKey: () -> Unit,
    onOpenCompanionSetup: () -> Unit,
    onShowImePicker: () -> Unit,
    onHideKeyboard: () -> Unit,
    onSelectThemePreset: (String) -> Unit,
    onSelectAccentHex: (Long) -> Unit,
    onSelectKeyTintHex: (Long) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onKeyHeightChange: (Float) -> Unit,
    onKeyGapChange: (Float) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onWallpaperOpacityChange: (Float) -> Unit,
    onWallpaperBlurChange: (Float) -> Unit,
    onWallpaperDimChange: (Float) -> Unit,
    onToggleLanguageEnabled: (String, Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onFocusInternalTarget: (InternalFocusTarget) -> Unit,
    onDoneInternalInput: () -> Unit,
    onPasteInternalApiKey: () -> Unit,
    onClearInternalInput: (InternalFocusTarget) -> Unit,
    onPasteClipboardEntry: (ClipboardEntry, View?) -> Unit,
    onCopyCurrentField: (View?) -> Unit,
    onTogglePinClipboardEntry: (String) -> Unit,
    onDeleteClipboardEntry: (String) -> Unit,
    onClearUnpinnedClipboard: () -> Unit,
    onSelectEmoji: (String, View?) -> Unit,
    onEmojiPickerBackspace: (View?) -> Unit,
    onClearRecentEmojis: () -> Unit,
    onShowEmojiButtonChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = rememberResolvedLiquidPalette(state.settings)
    val hostView = LocalView.current

    var isThemeStudioOpen by remember { mutableStateOf(false) }
    var isAiMagicExpanded by remember { mutableStateOf(false) }
    var isClipboardOpen by remember { mutableStateOf(false) }
    var isEmojiPickerOpen by remember { mutableStateOf(false) }

    LaunchedEffect(state.settings.showEmojiButton) {
        if (!state.settings.showEmojiButton) {
            isEmojiPickerOpen = false
            if (state.internalFocusTarget == InternalFocusTarget.EMOJI_SEARCH) {
                onDoneInternalInput()
            }
        }
    }

    val activeLayout = state.activeLayout
    val rows = activeLayout?.layers?.get(state.activeLayer.key)
        ?: activeLayout?.layers?.get(KeyboardLayer.DEFAULT.key)
        ?: emptyList()
    val isBengaliScript = activeLayout?.localeTag?.startsWith("bn") == true
    val isPhonetic = activeLayout?.isPhonetic == true

    val keyHeight = state.settings.keyHeightDp.dp
    val keyGap = state.settings.keyGapDp.dp
    val cornerRadius = state.settings.keyCornerRadiusDp.dp

    val wallpaperBitmap by produceState<ImageBitmap?>(
        initialValue = null,
        state.settings.wallpaperPath,
        state.settings.wallpaperBlurDp
    ) {
        value = WallpaperHelper.loadWallpaperImageBitmap(
            context = context,
            path = state.settings.wallpaperPath,
            blurDp = state.settings.wallpaperBlurDp
        )
    }

    val effectiveBackdropOpacity = if (wallpaperBitmap != null) {
        (state.settings.glassOpacity * 0.48f).coerceIn(0.05f, 0.52f)
    } else {
        state.settings.glassOpacity
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
    ) {
        if (wallpaperBitmap != null) {
            val blurModifier = if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                state.settings.wallpaperBlurDp > 0.5f
            ) {
                Modifier.blur(state.settings.wallpaperBlurDp.dp)
            } else {
                Modifier
            }
            Image(
                bitmap = wallpaperBitmap!!,
                contentDescription = "Custom keyboard background",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(state.settings.wallpaperOpacity)
                    .then(blurModifier)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = state.settings.wallpaperDimAlpha))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassBackdrop(
                    palette = palette,
                    touchRipple = state.touchRipple,
                    glassOpacity = effectiveBackdropOpacity,
                    agslEnabled = state.settings.agslShaderEnabled
                )
                .navigationBarsPadding()
                .padding(bottom = 2.dp)
        ) {
            // Minimalist Top Pill Bar ([✨ AI] [😊] [📋] [🎤 Voice] [🎨 Theme])
            FloatingAiToolbar(
                palette = palette,
                isAiMagicExpanded = isAiMagicExpanded,
                showEmojiButton = state.settings.showEmojiButton,
                isEmojiOpen = isEmojiPickerOpen,
                isClipboardOpen = isClipboardOpen,
                clipboardCount = state.clipboardEntries.size,
                isThemeStudioOpen = isThemeStudioOpen,
                isAiBusy = state.isAiBusy,
                activeAiAction = state.activeAiAction,
                isRecordingVoice = state.isRecordingVoice,
                voiceLocaleLabel = state.voiceLocaleBadge,
                partialVoiceText = state.partialVoiceText,
                waveformLevels = state.waveformLevels,
                hasApiKey = state.settings.geminiApiKey.isNotBlank(),
                hasRecordPermission = state.hasRecordPermission,
                canUndoAi = state.canUndoAi,
                onToggleAiMagic = {
                    isAiMagicExpanded = !isAiMagicExpanded
                    if (isAiMagicExpanded) {
                        isClipboardOpen = false
                        isEmojiPickerOpen = false
                        if (isThemeStudioOpen) {
                            isThemeStudioOpen = false
                            if (state.internalFocusTarget != InternalFocusTarget.NONE) {
                                onDoneInternalInput()
                            }
                        }
                    }
                },
                onToggleEmoji = {
                    isEmojiPickerOpen = !isEmojiPickerOpen
                    if (isEmojiPickerOpen) {
                        isAiMagicExpanded = false
                        isClipboardOpen = false
                        if (isThemeStudioOpen) {
                            isThemeStudioOpen = false
                        }
                        if (state.internalFocusTarget != InternalFocusTarget.NONE &&
                            state.internalFocusTarget != InternalFocusTarget.EMOJI_SEARCH
                        ) {
                            onDoneInternalInput()
                        }
                    } else if (state.internalFocusTarget == InternalFocusTarget.EMOJI_SEARCH) {
                        onDoneInternalInput()
                    }
                },
                onToggleClipboard = {
                    isClipboardOpen = !isClipboardOpen
                    if (isClipboardOpen) {
                        isAiMagicExpanded = false
                        isEmojiPickerOpen = false
                        if (isThemeStudioOpen) {
                            isThemeStudioOpen = false
                        }
                        if (state.internalFocusTarget != InternalFocusTarget.NONE) {
                            onDoneInternalInput()
                        }
                    }
                },
                onToggleThemeStudio = {
                    isThemeStudioOpen = !isThemeStudioOpen
                    if (isThemeStudioOpen) {
                        isAiMagicExpanded = false
                        isClipboardOpen = false
                        isEmojiPickerOpen = false
                    }
                    if (!isThemeStudioOpen && state.internalFocusTarget != InternalFocusTarget.NONE) {
                        onDoneInternalInput()
                    }
                },
                onActionClick = onAiAction,
                onUndoClick = onUndoAi,
                onStartVoice = onStartVoice,
                onStopVoice = onStopVoice,
                onToggleVoiceLocale = onToggleVoiceLocale,
                onGetFreeApiKeyClick = onGetFreeApiKey,
                onGrantMicClick = onOpenCompanionSetup
            )

            // Live Offline Avro Bangla Phonetic Candidate Bar
            AvroCandidateSuggestionBar(
                palette = palette,
                romanBuffer = state.composingRoman,
                candidates = state.avroCandidates,
                isPhoneticMode = isPhonetic && !isEmojiPickerOpen && state.internalFocusTarget == InternalFocusTarget.NONE,
                onSelectCandidate = onSelectAvroCandidate
            )

            // Expandable Frosted-Glass Clipboard Manager Sheet
            AnimatedVisibility(
                visible = isClipboardOpen && !state.isRecordingVoice,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ClipboardHistorySheet(
                    palette = palette,
                    entries = state.clipboardEntries,
                    onPasteEntry = onPasteClipboardEntry,
                    onCopyCurrentField = onCopyCurrentField,
                    onTogglePin = onTogglePinClipboardEntry,
                    onDeleteEntry = onDeleteClipboardEntry,
                    onClearUnpinned = onClearUnpinnedClipboard,
                    onClose = { isClipboardOpen = false }
                )
            }

            // Expandable Customize Drawer (Themes, Color Picker, Photo Opacity/Dim, 16+ Languages, Size & Key)
            AnimatedVisibility(
                visible = isThemeStudioOpen,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ThemeStudioPanel(
                    settings = state.settings,
                    palette = palette,
                    allLayouts = state.layouts,
                    internalFocusTarget = state.internalFocusTarget,
                    internalApiKeyDraft = state.internalApiKeyDraft,
                    languageSearchDraft = state.languageSearchDraft,
                    onSelectPreset = onSelectThemePreset,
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
                    onFocusInternalTarget = onFocusInternalTarget,
                    onDoneInternalInput = onDoneInternalInput,
                    onPasteInternalApiKey = onPasteInternalApiKey,
                    onClearInternalInput = onClearInternalInput,
                    onGetFreeApiKey = onGetFreeApiKey,
                    onShowEmojiButtonChange = onShowEmojiButtonChange,
                    onClose = {
                        isThemeStudioOpen = false
                        if (state.internalFocusTarget != InternalFocusTarget.NONE) {
                            onDoneInternalInput()
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = state.aiStatusMessage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val statusColor = if (state.isErrorStatus) LiquidRose else LiquidEmerald
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor.copy(alpha = 0.14f))
                        .border(0.75.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onDismissStatus)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = state.aiStatusMessage.orEmpty(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                        color = palette.textPrimary,
                        maxLines = 2
                    )
                }
            }

            val showFullEmojiTab = isEmojiPickerOpen && state.internalFocusTarget != InternalFocusTarget.EMOJI_SEARCH
            val isSearchingEmojis = isEmojiPickerOpen && state.internalFocusTarget == InternalFocusTarget.EMOJI_SEARCH

            AnimatedVisibility(
                visible = isEmojiPickerOpen,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                EmojiPickerPanel(
                    palette = palette,
                    recentEmojis = state.recentEmojis,
                    searchQuery = state.emojiSearchDraft,
                    isSearchFocused = isSearchingEmojis,
                    onSelectEmoji = onSelectEmoji,
                    onBackspace = onEmojiPickerBackspace,
                    onClearRecent = onClearRecentEmojis,
                    onFocusSearch = { onFocusInternalTarget(InternalFocusTarget.EMOJI_SEARCH) },
                    onDoneSearch = onDoneInternalInput,
                    onClearSearch = { onClearInternalInput(InternalFocusTarget.EMOJI_SEARCH) },
                    onBackToKeys = {
                        isEmojiPickerOpen = false
                        if (state.internalFocusTarget == InternalFocusTarget.EMOJI_SEARCH) {
                            onDoneInternalInput()
                        }
                    }
                )
            }

            if (!showFullEmojiTab) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(keyGap)
                ) {
                    rows.forEachIndexed { rowIndex, rowSchema ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = if (rowIndex == 1 && rowSchema.keys.size == 9) 14.dp else 2.dp
                                ),
                            horizontalArrangement = Arrangement.spacedBy(keyGap),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowSchema.keys.forEach { keySpec ->
                                if (keySpec.type == KeyType.SPACE) {
                                    IosSpacebarGlassKey(
                                        keySpec = keySpec,
                                        palette = palette,
                                        languageLabel = activeLayout?.displayName ?: keySpec.label,
                                        isBengali = isBengaliScript,
                                        keyHeight = keyHeight,
                                        cornerRadius = cornerRadius,
                                        hostView = hostView,
                                        onKeyDown = onKeyDown,
                                        onKeyUp = onKeyUp,
                                        onSwipeLanguage = onSwipeSpaceLanguage,
                                        modifier = Modifier.weight(keySpec.weight)
                                    )
                                } else {
                                    IosGlassKeyCap(
                                        keySpec = keySpec,
                                        palette = palette,
                                        shiftState = state.shiftState,
                                        isBengali = isBengaliScript,
                                        isPhonetic = isPhonetic,
                                        keyHeight = keyHeight,
                                        cornerRadius = cornerRadius,
                                        hostView = hostView,
                                        onKeyDown = onKeyDown,
                                        onKeyUp = onKeyUp,
                                        onLongPressCommit = onLongPressCharacterCommit,
                                        onRepeatBackspace = onRepeatBackspace,
                                        modifier = Modifier.weight(keySpec.weight)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom utility strip: Input Method Picker on left + Language & Emoji tabs + Right-aligned Hide Chevron (˅)
            BottomUtilityStrip(
                palette = palette,
                languageShort = activeLayout?.shortLabel ?: "EN",
                showEmojiButton = state.settings.showEmojiButton,
                isEmojiOpen = isEmojiPickerOpen,
                onShowImePicker = onShowImePicker,
                onSwitchLanguage = { onSwipeSpaceLanguage(1, hostView) },
                onToggleEmojiTab = {
                    isEmojiPickerOpen = !isEmojiPickerOpen
                    if (isEmojiPickerOpen) {
                        isAiMagicExpanded = false
                        isClipboardOpen = false
                        isThemeStudioOpen = false
                        if (state.internalFocusTarget != InternalFocusTarget.NONE &&
                            state.internalFocusTarget != InternalFocusTarget.EMOJI_SEARCH
                        ) {
                            onDoneInternalInput()
                        }
                    } else if (state.internalFocusTarget == InternalFocusTarget.EMOJI_SEARCH) {
                        onDoneInternalInput()
                    }
                },
                onHideKeyboard = onHideKeyboard
            )
        }
    }
}

@Composable
private fun BottomUtilityStrip(
    palette: ResolvedLiquidPalette,
    languageShort: String,
    showEmojiButton: Boolean,
    isEmojiOpen: Boolean,
    onShowImePicker: () -> Unit,
    onSwitchLanguage: () -> Unit,
    onToggleEmojiTab: () -> Unit,
    onHideKeyboard: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .padding(horizontal = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .testTag("bottom_ime_switcher_button")
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onShowImePicker)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Keyboard,
                contentDescription = "Switch keyboard",
                tint = palette.textSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Switch IME",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = palette.textSecondary
            )
        }

        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .testTag("bottom_globe_button")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onSwitchLanguage)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = "Switch language",
                    tint = palette.accent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = languageShort,
                    fontFamily = NotoSansBengaliFontFamily,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.textSecondary
                )
            }

            if (showEmojiButton) {
                Row(
                    modifier = Modifier
                        .testTag("bottom_emoji_tab_button")
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isEmojiOpen) palette.accent.copy(alpha = 0.20f) else Color.Transparent
                        )
                        .border(
                            width = if (isEmojiOpen) 0.7.dp else 0.dp,
                            color = if (isEmojiOpen) palette.accent.copy(alpha = 0.55f) else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable(onClick = onToggleEmojiTab)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                        contentDescription = if (isEmojiOpen) "Back to keys" else "Emoji picker",
                        tint = if (isEmojiOpen) palette.accent else palette.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isEmojiOpen) "ABC" else "Emoji",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isEmojiOpen) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isEmojiOpen) palette.accent else palette.textSecondary
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .testTag("ime_hide_keyboard_button")
                .semantics { contentDescription = "Hide keyboard" }
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClick = onHideKeyboard),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Dismiss keyboard",
                tint = palette.textSecondary,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun IosGlassKeyCap(
    keySpec: KeySpec,
    palette: ResolvedLiquidPalette,
    shiftState: ShiftState,
    isBengali: Boolean,
    isPhonetic: Boolean,
    keyHeight: Dp,
    cornerRadius: Dp,
    hostView: View,
    onKeyDown: (KeySpec, Float, Float, View?) -> Unit,
    onKeyUp: (KeySpec, View?) -> Unit,
    onLongPressCommit: (String, View?) -> Unit,
    onRepeatBackspace: (View?) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    var showLongPressOptions by remember { mutableStateOf(false) }
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    val scope = rememberCoroutineScope()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 950f),
        label = "ios_key_scale_${keySpec.code}"
    )

    val pressElevation by animateDpAsState(
        targetValue = when {
            palette.isAmoled -> 0.dp
            isPressed -> 0.5.dp
            else -> 2.dp
        },
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 950f),
        label = "ios_key_elev_${keySpec.code}"
    )

    val isActionKey = keySpec.type != KeyType.CHAR && keySpec.type != KeyType.PUNCTUATION
    val isEnter = keySpec.type == KeyType.ENTER
    val isShiftActive = keySpec.type == KeyType.SHIFT && shiftState != ShiftState.OFF
    val shape = RoundedCornerShape(cornerRadius)

    val keyBackground = when {
        isEnter -> Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))
        isShiftActive -> Brush.linearGradient(
            listOf(palette.accent.copy(alpha = 0.28f), palette.accentSecondary.copy(alpha = 0.22f))
        )
        isPressed -> Brush.verticalGradient(listOf(palette.accent.copy(alpha = 0.24f), palette.keyCapBottom))
        isActionKey -> Brush.verticalGradient(listOf(palette.actionKeyTop, palette.actionKeyBottom))
        else -> Brush.verticalGradient(listOf(palette.keyCapTop, palette.keyCapBottom))
    }

    val keyBorder = when {
        isPressed || isShiftActive -> Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))
        isEnter -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), palette.accent))
        else -> Brush.verticalGradient(listOf(palette.keySpecularBorder, palette.keySubtleBorder))
    }

    val useBengaliFont = isBengali && (!isPhonetic || keySpec.type != KeyType.CHAR)

    Box(
        modifier = modifier
            .height(keyHeight)
            .onGloballyPositioned { coords ->
                rootOffset = coords.positionInRoot() + Offset(
                    coords.size.width / 2f,
                    coords.size.height / 2f
                )
            }
            .scale(pressScale)
            .shadow(
                elevation = pressElevation,
                shape = shape,
                ambientColor = palette.keyShadow,
                spotColor = palette.keyShadow
            )
            .clip(shape)
            .background(keyBackground)
            .border(width = if (palette.isAmoled) 0.9.dp else 0.8.dp, brush = keyBorder, shape = shape)
            .testTag("key_${keySpec.code}")
            .pointerInput(keySpec) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    onKeyDown(
                        keySpec,
                        rootOffset.x + down.position.x - size.width / 2f,
                        rootOffset.y,
                        hostView
                    )

                    var longPressTriggered = false
                    val longPressJob: Job? = when {
                        keySpec.type == KeyType.BACKSPACE -> scope.launch {
                            delay(360L)
                            longPressTriggered = true
                            while (true) {
                                onRepeatBackspace(hostView)
                                delay(46L)
                            }
                        }
                        keySpec.longPress.isNotEmpty() -> scope.launch {
                            delay(380L)
                            longPressTriggered = true
                            showLongPressOptions = true
                        }
                        else -> null
                    }

                    var releasedNormally = false
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null) {
                            releasedNormally = false
                            break
                        }
                        if (!change.pressed) {
                            releasedNormally = true
                            break
                        }
                    }

                    longPressJob?.cancel()
                    isPressed = false

                    if (releasedNormally && !longPressTriggered && !showLongPressOptions) {
                        onKeyUp(keySpec, hostView)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (!keySpec.secondaryLabel.isNullOrEmpty()) {
            Text(
                text = keySpec.secondaryLabel,
                fontSize = if (isPhonetic) 9.sp else 8.5.sp,
                color = if (isPhonetic) palette.accent.copy(alpha = 0.85f) else palette.textSecondary.copy(alpha = 0.72f),
                fontFamily = if (isBengali) NotoSansBengaliFontFamily else KeycapFontFamily,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 4.dp)
            )
        }

        val contentTint = if (isEnter) Color.White else if (isShiftActive) palette.accent else palette.textPrimary

        when (keySpec.type) {
            KeyType.BACKSPACE -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Backspace",
                tint = contentTint,
                modifier = Modifier.size(19.dp)
            )
            KeyType.SHIFT -> Icon(
                imageVector = if (shiftState == ShiftState.CAPS_LOCK) {
                    Icons.Rounded.KeyboardCapslock
                } else {
                    Icons.Rounded.North
                },
                contentDescription = "Shift",
                tint = contentTint,
                modifier = Modifier.size(19.dp)
            )
            KeyType.ENTER -> Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                contentDescription = "Enter",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            KeyType.GLOBE -> Icon(
                imageVector = Icons.Rounded.Language,
                contentDescription = "Switch keyboard language",
                tint = palette.accent,
                modifier = Modifier.size(19.dp)
            )
            else -> Text(
                text = keySpec.label,
                fontFamily = if (useBengaliFont) NotoSansBengaliFontFamily else KeycapFontFamily,
                fontWeight = if (isActionKey) FontWeight.Medium else FontWeight.Normal,
                fontSize = when {
                    keySpec.label.length > 2 -> 12.5.sp
                    useBengaliFont -> 18.5.sp
                    else -> 20.5.sp
                },
                color = contentTint,
                textAlign = TextAlign.Center
            )
        }

        if (isPressed && keySpec.type == KeyType.CHAR && !showLongPressOptions) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -126)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 46.dp, height = 52.dp)
                        .shadow(8.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.keyCapTop)
                        .border(0.9.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = keySpec.label,
                        fontFamily = if (useBengaliFont) NotoSansBengaliFontFamily else KeycapFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textPrimary
                    )
                }
            }
        }

        if (showLongPressOptions && keySpec.longPress.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -126),
                onDismissRequest = { showLongPressOptions = false }
            ) {
                Row(
                    modifier = Modifier
                        .shadow(10.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.toolbarSurface)
                        .border(1.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    keySpec.longPress.forEach { altChar ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.keyCapTop)
                                .clickable {
                                    showLongPressOptions = false
                                    onLongPressCommit(altChar, hostView)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = altChar,
                                fontFamily = if (isBengali) NotoSansBengaliFontFamily else KeycapFontFamily,
                                fontSize = 18.sp,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IosSpacebarGlassKey(
    keySpec: KeySpec,
    palette: ResolvedLiquidPalette,
    languageLabel: String,
    isBengali: Boolean,
    keyHeight: Dp,
    cornerRadius: Dp,
    hostView: View,
    onKeyDown: (KeySpec, Float, Float, View?) -> Unit,
    onKeyUp: (KeySpec, View?) -> Unit,
    onSwipeLanguage: (Int, View?) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    var rootOffset by remember { mutableStateOf(Offset.Zero) }
    val swipeThresholdPx = with(LocalDensity.current) { 52.dp.toPx() }
    val shape = RoundedCornerShape(cornerRadius)

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 950f),
        label = "ios_space_scale"
    )

    Box(
        modifier = modifier
            .height(keyHeight)
            .onGloballyPositioned { coords ->
                rootOffset = coords.positionInRoot() + Offset(
                    coords.size.width / 2f,
                    coords.size.height / 2f
                )
            }
            .scale(pressScale)
            .shadow(
                elevation = if (palette.isAmoled || isPressed) 0.dp else 2.dp,
                shape = shape,
                ambientColor = palette.keyShadow,
                spotColor = palette.keyShadow
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = if (isPressed) {
                        listOf(palette.accent.copy(alpha = 0.22f), palette.keyCapBottom)
                    } else {
                        listOf(palette.keyCapTop, palette.keyCapBottom)
                    }
                )
            )
            .border(
                width = if (palette.isAmoled) 0.9.dp else 0.8.dp,
                brush = Brush.verticalGradient(
                    colors = if (isPressed) {
                        listOf(palette.accent, palette.accentSecondary)
                    } else {
                        listOf(palette.keySpecularBorder, palette.keySubtleBorder)
                    }
                ),
                shape = shape
            )
            .testTag("key_SPACE")
            .pointerInput(keySpec) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    onKeyDown(keySpec, rootOffset.x, rootOffset.y, hostView)

                    var totalDx = 0f
                    var lastX = down.position.x
                    var didSwipe = false

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        val dx = change.position.x - lastX
                        lastX = change.position.x
                        totalDx += dx
                        if (!didSwipe && abs(totalDx) > swipeThresholdPx) {
                            didSwipe = true
                            onSwipeLanguage(if (totalDx > 0f) 1 else -1, hostView)
                        }
                    }

                    isPressed = false
                    if (!didSwipe) {
                        onKeyUp(keySpec, hostView)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = languageLabel,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "space_language_label"
        ) { label ->
            Text(
                text = label,
                fontFamily = if (isBengali) NotoSansBengaliFontFamily else KeycapFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textSecondary
            )
        }
    }
}
