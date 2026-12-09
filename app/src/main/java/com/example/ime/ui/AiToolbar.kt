package com.example.ime.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Quickreply
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiTextAction
import com.example.ui.theme.LiquidAmber
import com.example.ui.theme.LiquidRose
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ResolvedLiquidPalette

/**
 * Ultra-minimalist iOS Liquid Glass Top Pill Bar featuring only 3 core icons:
 * [ ✨ AI Magic ]  •  [ 🎤 Voice ]  •  [ 🎨 Customize ]
 * Tapping AI Magic expands Fix Grammar, Translate (EN <-> BN), and Smart Reply chips.
 */
@Composable
fun FloatingAiToolbar(
    palette: ResolvedLiquidPalette,
    isAiMagicExpanded: Boolean,
    showEmojiButton: Boolean,
    isEmojiOpen: Boolean,
    isClipboardOpen: Boolean,
    clipboardCount: Int,
    isThemeStudioOpen: Boolean,
    isAiBusy: Boolean,
    activeAiAction: AiTextAction?,
    isRecordingVoice: Boolean,
    voiceLocaleLabel: String,
    partialVoiceText: String,
    waveformLevels: List<Float>,
    hasApiKey: Boolean,
    hasRecordPermission: Boolean,
    canUndoAi: Boolean,
    onToggleAiMagic: () -> Unit,
    onToggleEmoji: () -> Unit,
    onToggleClipboard: () -> Unit,
    onToggleThemeStudio: () -> Unit,
    onActionClick: (AiTextAction) -> Unit,
    onUndoClick: () -> Unit,
    onStartVoice: () -> Boolean,
    onStopVoice: () -> Unit,
    onToggleVoiceLocale: () -> Unit,
    onGetFreeApiKeyClick: () -> Unit,
    onGrantMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(palette.toolbarSurface)
                .border(0.75.dp, palette.keySpecularBorder, RoundedCornerShape(22.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnimatedContent(
                targetState = isRecordingVoice,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "top_pill_content",
                modifier = Modifier.weight(1f)
            ) { listening ->
                if (listening) {
                    LiquidSoundwaveVisualizer(
                        palette = palette,
                        levels = waveformLevels,
                        voiceLocaleLabel = voiceLocaleLabel,
                        partialText = partialVoiceText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .padding(horizontal = 4.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // 1. [ ✨ AI ]
                        TopBarIconPill(
                            label = "AI",
                            icon = Icons.Rounded.AutoAwesome,
                            active = isAiMagicExpanded || isAiBusy,
                            isLoading = isAiBusy,
                            accent = palette.accent,
                            textPrimary = palette.textPrimary,
                            textSecondary = palette.textSecondary,
                            testTag = "toolbar_ai_magic_button",
                            onClick = onToggleAiMagic
                        )

                        // 2. [ 😊 Emoji ] (optional via Customize toggle)
                        if (showEmojiButton) {
                            EmojiToolbarIconButton(
                                palette = palette,
                                active = isEmojiOpen,
                                onClick = onToggleEmoji
                            )
                        }

                        // 3. [ 📋 Clipboard ]
                        ClipboardToolbarIconButton(
                            palette = palette,
                            active = isClipboardOpen,
                            itemCount = clipboardCount,
                            onClick = onToggleClipboard
                        )

                        // 4. [ 🎤 Voice ] (Hold-to-Speak + tap-to-speak)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .testTag("toolbar_voice_locale_pill")
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.keyCapTop.copy(alpha = 0.55f))
                                    .border(0.6.dp, palette.keySubtleBorder, RoundedCornerShape(10.dp))
                                    .clickable(onClick = onToggleVoiceLocale)
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = voiceLocaleLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = palette.accent
                                )
                            }

                            HoldToSpeakMicButton(
                                palette = palette,
                                isRecording = false,
                                isAiBusy = isAiBusy,
                                hasRecordPermission = hasRecordPermission,
                                onStartVoice = onStartVoice,
                                onStopVoice = onStopVoice,
                                onGrantMicClick = onGrantMicClick
                            )
                        }

                        // 5. [ 🎨 Theme ]
                        TopBarIconPill(
                            label = "Theme",
                            icon = Icons.Rounded.Palette,
                            active = isThemeStudioOpen,
                            isLoading = false,
                            accent = palette.accentSecondary,
                            textPrimary = palette.textPrimary,
                            textSecondary = palette.textSecondary,
                            testTag = "toolbar_theme_studio_button",
                            onClick = onToggleThemeStudio
                        )
                    }
                }
            }

            if (isRecordingVoice) {
                Spacer(modifier = Modifier.width(6.dp))
                HoldToSpeakMicButton(
                    palette = palette,
                    isRecording = true,
                    isAiBusy = isAiBusy,
                    hasRecordPermission = hasRecordPermission,
                    onStartVoice = onStartVoice,
                    onStopVoice = onStopVoice,
                    onGrantMicClick = onGrantMicClick
                )
            }
        }

        // Expanded AI Magic Drawer (Fix Grammar, Translate, Smart Reply)
        AnimatedVisibility(
            visible = isAiMagicExpanded && !isRecordingVoice,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToolbarPillChip(
                    label = "Fix Grammar",
                    icon = Icons.Rounded.AutoFixHigh,
                    accentColor = palette.accent,
                    textColor = palette.textPrimary,
                    isLoading = isAiBusy && activeAiAction == AiTextAction.FIX_GRAMMAR,
                    enabled = !isAiBusy,
                    onClick = { onActionClick(AiTextAction.FIX_GRAMMAR) },
                    testTag = "toolbar_fix_grammar_chip"
                )

                ToolbarPillChip(
                    label = "EN ↔ BN",
                    icon = Icons.Rounded.Translate,
                    accentColor = palette.accentSecondary,
                    textColor = palette.textPrimary,
                    isLoading = isAiBusy && activeAiAction == AiTextAction.TRANSLATE,
                    enabled = !isAiBusy,
                    onClick = { onActionClick(AiTextAction.TRANSLATE) },
                    testTag = "toolbar_translate_chip"
                )

                ToolbarPillChip(
                    label = "Smart Reply",
                    icon = Icons.Rounded.Quickreply,
                    accentColor = palette.accent,
                    textColor = palette.textPrimary,
                    isLoading = isAiBusy && activeAiAction == AiTextAction.SMART_REPLY,
                    enabled = !isAiBusy,
                    onClick = { onActionClick(AiTextAction.SMART_REPLY) },
                    testTag = "toolbar_smart_reply_chip"
                )

                if (canUndoAi) {
                    ToolbarPillChip(
                        label = "Undo",
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        accentColor = palette.accent,
                        textColor = palette.textPrimary,
                        isLoading = false,
                        enabled = !isAiBusy,
                        onClick = onUndoClick,
                        testTag = "toolbar_undo_ai_chip"
                    )
                }

                if (!hasApiKey) {
                    ToolbarPillChip(
                        label = "Get Free API Key",
                        icon = Icons.Rounded.Key,
                        accentColor = LiquidAmber,
                        textColor = palette.textPrimary,
                        isLoading = false,
                        onClick = onGetFreeApiKeyClick,
                        testTag = "toolbar_get_api_key_chip"
                    )
                }
            }
        }
    }
}

@Composable
fun AvroCandidateSuggestionBar(
    palette: ResolvedLiquidPalette,
    romanBuffer: String,
    candidates: List<String>,
    isPhoneticMode: Boolean,
    onSelectCandidate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = isPhoneticMode && (romanBuffer.isNotEmpty() || candidates.isNotEmpty())
    AnimatedVisibility(
        visible = visible || isPhoneticMode,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.toolbarSurface.copy(alpha = 0.86f))
                .border(0.6.dp, palette.keySubtleBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (romanBuffer.isEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.accent.copy(alpha = 0.16f))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "অভ্র",
                        fontFamily = NotoSansBengaliFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent
                    )
                }
                Text(
                    text = "Bangla Phonetic active — type e.g. ami, kemon, bangla",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.keyCapBottom.copy(alpha = 0.7f))
                        .border(0.6.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = romanBuffer,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = palette.accent
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    candidates.forEachIndexed { index, candidate ->
                        val isTop = index == 0
                        Box(
                            modifier = Modifier
                                .testTag("avro_candidate_$index")
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isTop) palette.accent.copy(alpha = 0.22f)
                                    else palette.keyCapTop.copy(alpha = 0.65f)
                                )
                                .border(
                                    width = if (isTop) 0.9.dp else 0.6.dp,
                                    color = if (isTop) palette.accent else palette.keySubtleBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectCandidate(candidate) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = candidate,
                                fontFamily = NotoSansBengaliFontFamily,
                                fontSize = 14.sp,
                                fontWeight = if (isTop) FontWeight.SemiBold else FontWeight.Normal,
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
private fun ClipboardToolbarIconButton(
    palette: ResolvedLiquidPalette,
    active: Boolean,
    itemCount: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag("toolbar_clipboard_button")
            .semantics { contentDescription = "Open clipboard history" }
            .height(34.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(if (active) palette.accent.copy(alpha = 0.20f) else Color.Transparent)
            .border(
                width = if (active) 0.9.dp else 0.dp,
                color = if (active) palette.accent.copy(alpha = 0.55f) else Color.Transparent,
                shape = RoundedCornerShape(17.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.ContentPaste,
            contentDescription = null,
            tint = if (active) palette.accent else palette.textSecondary,
            modifier = Modifier.size(16.dp)
        )
        if (itemCount > 0) {
            Text(
                text = itemCount.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = if (active) palette.accent else palette.textSecondary
            )
        }
    }
}

@Composable
private fun EmojiToolbarIconButton(
    palette: ResolvedLiquidPalette,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .testTag("toolbar_emoji_button")
            .semantics { contentDescription = "Open emoji picker" }
            .size(34.dp)
            .clip(CircleShape)
            .background(if (active) palette.accent.copy(alpha = 0.20f) else Color.Transparent)
            .border(
                width = if (active) 0.9.dp else 0.dp,
                color = if (active) palette.accent.copy(alpha = 0.55f) else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.SentimentSatisfiedAlt,
            contentDescription = null,
            tint = if (active) palette.accent else palette.textSecondary,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun TopBarIconPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    isLoading: Boolean,
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(testTag)
            .height(34.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(if (active) accent.copy(alpha = 0.20f) else Color.Transparent)
            .border(
                width = if (active) 0.9.dp else 0.dp,
                color = if (active) accent.copy(alpha = 0.55f) else Color.Transparent,
                shape = RoundedCornerShape(17.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(15.dp),
                strokeWidth = 2.dp,
                color = accent
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) accent else textSecondary,
                modifier = Modifier.size(17.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (active) textPrimary else textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun ToolbarPillChip(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    textColor: Color,
    isLoading: Boolean,
    enabled: Boolean = true,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .testTag(testTag)
            .height(30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(accentColor.copy(alpha = if (enabled) 0.14f else 0.06f))
            .border(
                width = 0.75.dp,
                color = accentColor.copy(alpha = 0.34f),
                shape = RoundedCornerShape(15.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(13.dp),
                strokeWidth = 1.8.dp,
                color = accentColor
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun HoldToSpeakMicButton(
    palette: ResolvedLiquidPalette,
    isRecording: Boolean,
    isAiBusy: Boolean,
    hasRecordPermission: Boolean,
    onStartVoice: () -> Boolean,
    onStopVoice: () -> Unit,
    onGrantMicClick: () -> Unit
) {
    val scale = animateFloatAsState(
        targetValue = if (isRecording) 1.14f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "mic_scale"
    )

    Box(
        modifier = Modifier
            .testTag("hold_to_speak_mic_button")
            .semantics {
                contentDescription = if (isRecording) {
                    "Stop voice typing"
                } else {
                    "Hold or tap to speak"
                }
            }
            .size(34.dp)
            .scale(scale.value)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = when {
                        isRecording -> listOf(LiquidRose, palette.accentSecondary)
                        !hasRecordPermission -> listOf(LiquidRose.copy(alpha = 0.75f), LiquidAmber)
                        else -> listOf(palette.accent, palette.accentSecondary)
                    }
                )
            )
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .pointerInput(isAiBusy, isRecording, hasRecordPermission) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!hasRecordPermission) {
                        waitForUpOrCancellation()
                        onGrantMicClick()
                        return@awaitEachGesture
                    }
                    if (isRecording) {
                        waitForUpOrCancellation()
                        onStopVoice()
                        return@awaitEachGesture
                    }
                    if (!isAiBusy) {
                        val started = onStartVoice()
                        val pressTime = System.currentTimeMillis()
                        val up = waitForUpOrCancellation()
                        val elapsed = System.currentTimeMillis() - pressTime
                        // Hold-to-speak (>400ms) commits on release; quick tap stays open until speech ends or second tap
                        if (started && up != null && elapsed > 400L) {
                            onStopVoice()
                        }
                    } else {
                        waitForUpOrCancellation()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (isAiBusy && !isRecording) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = Color.White
            )
        } else {
            Icon(
                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun LiquidSoundwaveVisualizer(
    palette: ResolvedLiquidPalette,
    levels: List<Float>,
    voiceLocaleLabel: String,
    partialText: String,
    modifier: Modifier = Modifier
) {
    val barBrush = Brush.horizontalGradient(
        colors = listOf(palette.accent, palette.accentSecondary, LiquidRose)
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = partialText.ifEmpty { "Listening ($voiceLocaleLabel)…" },
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
            color = palette.accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.55f)
        )

        Canvas(
            modifier = Modifier
                .weight(0.45f)
                .height(24.dp)
        ) {
            val count = levels.size.coerceAtLeast(1)
            val gap = 3.dp.toPx()
            val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2.2f)
            val centerY = size.height / 2f

            levels.forEachIndexed { idx, rawLevel ->
                val amplitude = rawLevel.coerceIn(0.10f, 1f)
                val barHeight = (size.height * amplitude).coerceAtLeast(3.dp.toPx())
                val x = idx * (barWidth + gap)
                val top = centerY - barHeight / 2f

                drawRoundRect(
                    brush = barBrush,
                    topLeft = Offset(x, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                )
            }
        }
    }
}
