package com.example.ime.ui

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EmojiCatalog
import com.example.data.model.EmojiCategory
import com.example.ui.theme.ResolvedLiquidPalette

/**
 * In-keyboard iOS Liquid Glass Emoji Picker featuring dedicated category tabs
 * (Recent History + 9 curated Unicode categories), keyword search via AuraKey's
 * internal focus input (preventing duplicate IME windows), and instant 1-tap commit.
 */
@Composable
fun EmojiPickerPanel(
    palette: ResolvedLiquidPalette,
    recentEmojis: List<String>,
    searchQuery: String,
    isSearchFocused: Boolean,
    onSelectEmoji: (String, View?) -> Unit,
    onBackspace: (View?) -> Unit,
    onClearRecent: () -> Unit,
    onFocusSearch: () -> Unit,
    onDoneSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onBackToKeys: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hostView = LocalView.current

    var selectedCategory by remember {
        mutableStateOf(
            if (recentEmojis.isNotEmpty()) EmojiCategory.RECENT else EmojiCategory.SMILEYS
        )
    }

    val displayedEmojis = remember(selectedCategory, recentEmojis, searchQuery) {
        if (searchQuery.isNotBlank()) {
            EmojiCatalog.search(searchQuery)
        } else {
            EmojiCatalog.emojisForCategory(selectedCategory, recentEmojis)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.toolbarSurface.copy(alpha = 0.92f))
            .border(0.8.dp, palette.keySpecularBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Search Input + ABC Return + Backspace Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .testTag("emoji_back_to_abc_button")
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.actionKeyTop)
                    .border(0.75.dp, palette.keySpecularBorder, RoundedCornerShape(12.dp))
                    .clickable(onClick = onBackToKeys)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ABC",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    color = palette.accent
                )
            }

            InternalImeInputField(
                value = searchQuery,
                placeholder = "Search emojis (e.g. heart, laugh, bd)…",
                isFocused = isSearchFocused,
                isSecret = false,
                palette = palette,
                testTag = "emoji_search_field",
                onFocusRequest = onFocusSearch,
                onDoneClick = onDoneSearch,
                onPasteClick = onFocusSearch,
                onClearClick = onClearSearch,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .testTag("emoji_backspace_button")
                    .semantics { contentDescription = "Backspace" }
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.actionKeyTop)
                    .border(0.75.dp, palette.keySpecularBorder, RoundedCornerShape(12.dp))
                    .clickable { onBackspace(hostView) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Delete",
                    tint = palette.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (isSearchFocused) {
            // Compact Live Emoji Search Strip (keeps QWERTY keys visible right underneath!)
            if (displayedEmojis.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "No emojis match \"$searchQuery\"",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                }
            } else {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    itemsIndexed(
                        items = displayedEmojis,
                        key = { index, item -> "strip_${index}_${item.emoji}" }
                    ) { _, item ->
                        Box(
                            modifier = Modifier
                                .testTag("emoji_search_result_${item.emoji}")
                                .semantics { contentDescription = item.name }
                                .size(42.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(palette.keyCapTop.copy(alpha = 0.72f))
                                .border(0.6.dp, palette.keySubtleBorder, RoundedCornerShape(11.dp))
                                .clickable { onSelectEmoji(item.emoji, hostView) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.emoji,
                                fontSize = 23.sp
                            )
                        }
                    }
                }
            }
        } else {
            // Category Tabs Row (Recent + 9 Unicode Categories)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(EmojiCatalog.browsableCategories, key = { it.id }) { category ->
                        val active = searchQuery.isBlank() && selectedCategory == category
                        Row(
                            modifier = Modifier
                                .testTag("emoji_category_tab_${category.id}")
                                .semantics { contentDescription = "${category.title} emojis" }
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) palette.accent.copy(alpha = 0.22f)
                                    else palette.keyCapBottom.copy(alpha = 0.55f)
                                )
                                .border(
                                    width = if (active) 0.9.dp else 0.6.dp,
                                    color = if (active) palette.accent else palette.keySubtleBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (searchQuery.isNotBlank()) onClearSearch()
                                    selectedCategory = category
                                }
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = category.tabIcon,
                                fontSize = 14.sp
                            )
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (active) palette.accent else palette.textSecondary
                            )
                        }
                    }
                }

                if (selectedCategory == EmojiCategory.RECENT && recentEmojis.isNotEmpty() && searchQuery.isBlank()) {
                    Box(
                        modifier = Modifier
                            .testTag("emoji_clear_recent_button")
                            .semantics { contentDescription = "Clear recent emojis" }
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(palette.keyCapTop.copy(alpha = 0.7f))
                            .border(0.6.dp, palette.keySubtleBorder, CircleShape)
                            .clickable(onClick = onClearRecent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear recent",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Emoji Grid or Empty Recent State
            if (displayedEmojis.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.keyCapBottom.copy(alpha = 0.45f))
                        .border(0.6.dp, palette.keySubtleBorder, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) "No matching emojis" else "No recent emojis yet",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "Try another keyword like heart, happy, food, or flag"
                            } else {
                                "Emojis you tap appear here automatically"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = palette.textSecondary
                        )
                        if (searchQuery.isBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.accent.copy(alpha = 0.2f))
                                    .clickable { selectedCategory = EmojiCategory.SMILEYS }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "Browse Smileys",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.accent
                                )
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = PaddingValues(bottom = 2.dp)
                ) {
                    itemsIndexed(
                        items = displayedEmojis,
                        key = { index, item -> "${selectedCategory.id}_${index}_${item.emoji}" }
                    ) { _, item ->
                        Box(
                            modifier = Modifier
                                .testTag("emoji_item_${item.emoji}")
                                .semantics { contentDescription = item.name }
                                .height(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Transparent)
                                .clickable { onSelectEmoji(item.emoji, hostView) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.emoji,
                                fontSize = 24.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
