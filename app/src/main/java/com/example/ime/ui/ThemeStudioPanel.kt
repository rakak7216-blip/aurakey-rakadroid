package com.example.ime.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.KeyboardLanguageLayout
import com.example.data.repository.AuraSettings
import com.example.ime.InternalFocusTarget
import com.example.ui.theme.CuratedAccentSwatches
import com.example.ui.theme.LiquidThemePreset
import com.example.ui.theme.ResolvedLiquidPalette

enum class StudioTab(val title: String) {
    THEMES("Themes"),
    COLORS("Colors"),
    PHOTO("Photo"),
    LANGUAGES("Languages"),
    SIZE_AND_AI("Size & Key")
}

/**
 * Live in-keyboard Customize drawer featuring:
 * - Ultra AMOLED Dark, Normal Dark, and iOS Liquid Vibe presets + Key Glass Opacity
 * - Live HSV Color Picker for Glow Accent & Key Tint
 * - Photo Picker gallery background with Image Opacity (0-100%), Dark Dim Overlay (0-90%), Blur, & Glass Opacity
 * - Searchable Multi-Language Manager (15+ languages with toggle switches, powered by internal IME focus)
 * - Real-time Key Height, Key Gap, Corner Radius sliders + internal-focus API Key box
 */
@Composable
fun ThemeStudioPanel(
    settings: AuraSettings,
    palette: ResolvedLiquidPalette,
    allLayouts: List<KeyboardLanguageLayout>,
    internalFocusTarget: InternalFocusTarget,
    internalApiKeyDraft: String,
    languageSearchDraft: String,
    onSelectPreset: (String) -> Unit,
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
    onGetFreeApiKey: () -> Unit,
    onShowEmojiButtonChange: (Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(StudioTab.THEMES) }
    var colorTargetIndex by remember { mutableIntStateOf(0) } // 0 = Glow Accent, 1 = Key Tint

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.toolbarSurface)
            .border(0.8.dp, palette.keySpecularBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header + Studio Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
                StudioTab.entries.forEach { tab ->
                    val active = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .testTag("studio_tab_${tab.name}")
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) palette.accent.copy(alpha = 0.22f) else Color.Transparent)
                            .border(
                                width = 0.7.dp,
                                color = if (active) palette.accent else palette.keySubtleBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedTab = tab
                                if (tab != StudioTab.LANGUAGES && internalFocusTarget == InternalFocusTarget.LANGUAGE_SEARCH) {
                                    onDoneInternalInput()
                                }
                                if (tab != StudioTab.SIZE_AND_AI && internalFocusTarget == InternalFocusTarget.API_KEY) {
                                    onDoneInternalInput()
                                }
                            }
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (active) palette.accent else palette.textSecondary
                        )
                    }
                }
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(28.dp)
                    .testTag("theme_studio_close_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close Customize Drawer",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        when (selectedTab) {
            StudioTab.THEMES -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidThemePreset.entries.forEach { preset ->
                        val selected = settings.themePresetId == preset.id
                        Row(
                            modifier = Modifier
                                .testTag("theme_preset_${preset.id}")
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) palette.accent.copy(alpha = 0.16f)
                                    else palette.keyCapTop.copy(alpha = 0.5f)
                                )
                                .border(
                                    width = if (selected) 1.2.dp else 0.7.dp,
                                    color = if (selected) palette.accent else palette.keySubtleBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectPreset(preset.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(preset.swatchPrimary, preset.swatchSecondary)
                                        )
                                    )
                                    .border(0.7.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                            )
                            Text(
                                text = preset.displayName,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = palette.textPrimary
                            )
                        }
                    }
                }

                CompactStudioSlider(
                    label = "Key Glass Opacity: ${(settings.glassOpacity * 100).toInt()}%",
                    value = settings.glassOpacity,
                    range = 0.15f..0.96f,
                    accent = palette.accent,
                    textColor = palette.textSecondary,
                    onValueChange = onGlassOpacityChange
                )
            }

            StudioTab.COLORS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Glow Accent", "Key Tint").forEachIndexed { idx, label ->
                            val active = colorTargetIndex == idx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) palette.accent.copy(alpha = 0.2f) else Color.Transparent)
                                    .border(0.7.dp, if (active) palette.accent else palette.keySubtleBorder, RoundedCornerShape(10.dp))
                                    .clickable { colorTargetIndex = idx }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) palette.accent else palette.textSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (colorTargetIndex == 0) onSelectAccentHex(0L) else onSelectKeyTintHex(0L)
                            }
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset color", tint = palette.textSecondary, modifier = Modifier.size(14.dp))
                        Text("Reset", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }

                HsvColorWheelPicker(
                    initialColorHex = if (colorTargetIndex == 0) settings.customAccentHex else settings.customKeyTintHex,
                    textColor = palette.textSecondary,
                    onColorSelected = { hex ->
                        if (colorTargetIndex == 0) onSelectAccentHex(hex) else onSelectKeyTintHex(hex)
                    }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    CuratedAccentSwatches.forEach { swatch ->
                        val activeHex = if (colorTargetIndex == 0) settings.customAccentHex else settings.customKeyTintHex
                        val selected = activeHex == swatch.hex
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(swatch.color)
                                .border(
                                    width = if (selected) 2.dp else 0.8.dp,
                                    color = if (selected) palette.textPrimary else Color.White.copy(alpha = 0.45f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (colorTargetIndex == 0) onSelectAccentHex(swatch.hex) else onSelectKeyTintHex(swatch.hex)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = swatch.name, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }

            StudioTab.PHOTO -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_pick_wallpaper_button")
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accent.copy(alpha = 0.18f))
                            .border(0.8.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onPickWallpaper)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = palette.accent, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (settings.wallpaperPath.isBlank()) "Pick Gallery Image" else "Change Photo",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = palette.textPrimary
                        )
                    }

                    if (settings.wallpaperPath.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .testTag("studio_clear_wallpaper_button")
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.keyCapTop.copy(alpha = 0.7f))
                                .border(0.8.dp, palette.keySubtleBorder, RoundedCornerShape(12.dp))
                                .clickable(onClick = onClearWallpaper)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear wallpaper", tint = palette.textSecondary, modifier = Modifier.size(17.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactStudioSlider(
                        label = "Image Opacity ${(settings.wallpaperOpacity * 100).toInt()}%",
                        value = settings.wallpaperOpacity,
                        range = 0f..1f,
                        accent = palette.accent,
                        textColor = palette.textSecondary,
                        onValueChange = onWallpaperOpacityChange,
                        modifier = Modifier.weight(1f)
                    )
                    CompactStudioSlider(
                        label = "Dark Dim ${(settings.wallpaperDimAlpha * 100).toInt()}%",
                        value = settings.wallpaperDimAlpha,
                        range = 0f..0.90f,
                        accent = palette.accent,
                        textColor = palette.textSecondary,
                        onValueChange = onWallpaperDimChange,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactStudioSlider(
                        label = "Photo Blur ${settings.wallpaperBlurDp.toInt()}dp",
                        value = settings.wallpaperBlurDp,
                        range = 0f..25f,
                        accent = palette.accentSecondary,
                        textColor = palette.textSecondary,
                        onValueChange = onWallpaperBlurChange,
                        modifier = Modifier.weight(1f)
                    )
                    CompactStudioSlider(
                        label = "Key Glass ${(settings.glassOpacity * 100).toInt()}%",
                        value = settings.glassOpacity,
                        range = 0.15f..0.96f,
                        accent = palette.accentSecondary,
                        textColor = palette.textSecondary,
                        onValueChange = onGlassOpacityChange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            StudioTab.LANGUAGES -> {
                // Internal-focus search box (never spawns a stacked system keyboard!)
                InternalImeInputField(
                    value = languageSearchDraft,
                    placeholder = "Search ${allLayouts.size} languages (Bangla, Arabic, Japanese…)",
                    isFocused = internalFocusTarget == InternalFocusTarget.LANGUAGE_SEARCH,
                    isSecret = false,
                    palette = palette,
                    testTag = "internal_language_search_field",
                    onFocusRequest = { onFocusInternalTarget(InternalFocusTarget.LANGUAGE_SEARCH) },
                    onDoneClick = onDoneInternalInput,
                    onPasteClick = { onFocusInternalTarget(InternalFocusTarget.LANGUAGE_SEARCH) },
                    onClearClick = { onClearInternalInput(InternalFocusTarget.LANGUAGE_SEARCH) }
                )

                val filtered = remember(allLayouts, languageSearchDraft) {
                    val q = languageSearchDraft.trim()
                    if (q.isEmpty()) allLayouts
                    else allLayouts.filter {
                        it.displayName.contains(q, ignoreCase = true) ||
                            it.nativeName.contains(q, ignoreCase = true) ||
                            it.shortLabel.contains(q, ignoreCase = true) ||
                            it.id.contains(q, ignoreCase = true)
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 165.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(filtered, key = { it.id }) { layout ->
                        val isEnabled = layout.id in settings.enabledLanguageIds
                        val isActive = layout.id == settings.activeLanguageId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ime_lang_row_${layout.id}")
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isActive) palette.accent.copy(alpha = 0.16f)
                                    else palette.keyCapBottom.copy(alpha = 0.55f)
                                )
                                .border(
                                    width = if (isActive) 0.9.dp else 0.5.dp,
                                    color = if (isActive) palette.accent else palette.keySubtleBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onSelectLanguage(layout.id)
                                    if (internalFocusTarget == InternalFocusTarget.LANGUAGE_SEARCH) {
                                        onDoneInternalInput()
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = layout.displayName,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (layout.isPhonetic) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(palette.accent.copy(alpha = 0.2f))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "Avro",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = palette.accent
                                            )
                                        }
                                    }
                                }
                                if (layout.nativeName.isNotBlank() && layout.nativeName != layout.displayName) {
                                    Text(
                                        text = "${layout.nativeName} • ${layout.shortLabel}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = palette.textSecondary,
                                        maxLines = 1
                                    )
                                }
                            }

                            Switch(
                                checked = isEnabled,
                                onCheckedChange = { checked -> onToggleLanguageEnabled(layout.id, checked) },
                                enabled = !isEnabled || settings.enabledLanguageIds.size > 1,
                                modifier = Modifier.testTag("ime_lang_toggle_${layout.id}")
                            )
                        }
                    }
                }
            }

            StudioTab.SIZE_AND_AI -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactStudioSlider(
                        label = "Height ${settings.keyHeightDp.toInt()}dp",
                        value = settings.keyHeightDp,
                        range = 40f..60f,
                        accent = palette.accent,
                        textColor = palette.textSecondary,
                        onValueChange = onKeyHeightChange,
                        modifier = Modifier.weight(1f)
                    )
                    CompactStudioSlider(
                        label = "Gap ${settings.keyGapDp.toInt()}dp",
                        value = settings.keyGapDp,
                        range = 2f..10f,
                        accent = palette.accent,
                        textColor = palette.textSecondary,
                        onValueChange = onKeyGapChange,
                        modifier = Modifier.weight(1f)
                    )
                    CompactStudioSlider(
                        label = "Radius ${settings.keyCornerRadiusDp.toInt()}dp",
                        value = settings.keyCornerRadiusDp,
                        range = 4f..20f,
                        accent = palette.accent,
                        textColor = palette.textSecondary,
                        onValueChange = onCornerRadiusChange,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Internal-Focus API Key Input (never spawns a stacked IME window!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InternalImeInputField(
                        value = internalApiKeyDraft,
                        placeholder = "Tap to type/paste Gemini API Key…",
                        isFocused = internalFocusTarget == InternalFocusTarget.API_KEY,
                        isSecret = true,
                        palette = palette,
                        testTag = "internal_api_key_field",
                        onFocusRequest = { onFocusInternalTarget(InternalFocusTarget.API_KEY) },
                        onDoneClick = onDoneInternalInput,
                        onPasteClick = onPasteInternalApiKey,
                        onClearClick = { onClearInternalInput(InternalFocusTarget.API_KEY) },
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accent.copy(alpha = 0.16f))
                            .border(0.75.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onGetFreeApiKey)
                            .padding(horizontal = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = "Get Free API Key",
                            tint = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.keyCapBottom.copy(alpha = 0.45f))
                        .border(0.6.dp, palette.keySubtleBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Show Emoji Button",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = palette.textPrimary
                    )
                    Switch(
                        checked = settings.showEmojiButton,
                        onCheckedChange = onShowEmojiButtonChange,
                        modifier = Modifier.testTag("toggle_emoji_button_switch")
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStudioSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    textColor: Color,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = textColor,
            maxLines = 1
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = textColor.copy(alpha = 0.25f)
            ),
            modifier = Modifier.height(26.dp)
        )
    }
}
