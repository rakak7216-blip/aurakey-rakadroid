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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClipboardEntry
import com.example.data.repository.ClipboardHistoryRepository
import com.example.ui.theme.LiquidRose
import com.example.ui.theme.NotoSansBengaliFontFamily
import com.example.ui.theme.ResolvedLiquidPalette

/**
 * In-keyboard iOS-style Frosted Glass Clipboard Manager sheet.
 * Displays pinned and recent (up to 20) copied items in a responsive 2-column grid
 * with 1-tap Paste directly into currentInputConnection, Copy Current Field, Pin, and Delete.
 */
@Composable
fun ClipboardHistorySheet(
    palette: ResolvedLiquidPalette,
    entries: List<ClipboardEntry>,
    onPasteEntry: (ClipboardEntry, View?) -> Unit,
    onCopyCurrentField: (View?) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearUnpinned: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hostView = LocalView.current
    val hasUnpinned = entries.any { !it.isPinned }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(palette.toolbarSurface)
            .border(0.85.dp, palette.keySpecularBorder, RoundedCornerShape(20.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header Bar: Title + Count + Copy Field + Clear Unpinned + Close
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Clipboard",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    color = palette.textPrimary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.accent.copy(alpha = 0.16f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${entries.size}/${ClipboardHistoryRepository.MAX_HISTORY_ITEMS}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = palette.accent
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Copy Current Field button
                Row(
                    modifier = Modifier
                        .testTag("clipboard_copy_field_button")
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.accent.copy(alpha = 0.18f))
                        .border(0.75.dp, palette.accent.copy(alpha = 0.48f), RoundedCornerShape(12.dp))
                        .clickable { onCopyCurrentField(hostView) }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy current field",
                        tint = palette.accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Copy Field",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = palette.textPrimary
                    )
                }

                if (hasUnpinned) {
                    Box(
                        modifier = Modifier
                            .testTag("clipboard_clear_unpinned_button")
                            .semantics { contentDescription = "Clear unpinned clipboard items" }
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(palette.keyCapTop.copy(alpha = 0.7f))
                            .border(0.6.dp, palette.keySubtleBorder, CircleShape)
                            .clickable(onClick = onClearUnpinned),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear unpinned",
                            tint = palette.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .testTag("clipboard_close_button")
                        .semantics { contentDescription = "Close clipboard" }
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(palette.keyCapTop.copy(alpha = 0.7f))
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.keyCapBottom.copy(alpha = 0.55f))
                    .border(0.6.dp, palette.keySubtleBorder, RoundedCornerShape(14.dp))
                    .padding(vertical = 22.dp, horizontal = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPaste,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "Copied text appears here automatically (up to 20 items)",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier
                        .testTag("clipboard_empty_copy_field_button")
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))
                        )
                        .clickable { onCopyCurrentField(hostView) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Copy Current Field",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color.White
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp, max = 204.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(bottom = 2.dp)
            ) {
                items(entries, key = { it.id }) { entry ->
                    ClipboardGridCard(
                        entry = entry,
                        palette = palette,
                        onPaste = { onPasteEntry(entry, hostView) },
                        onTogglePin = { onTogglePin(entry.id) },
                        onDelete = { onDeleteEntry(entry.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipboardGridCard(
    entry: ClipboardEntry,
    palette: ResolvedLiquidPalette,
    onPaste: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val cardShape = RoundedCornerShape(14.dp)
    val cardBorder = if (entry.isPinned) {
        palette.accent.copy(alpha = 0.72f)
    } else {
        palette.keySpecularBorder
    }

    Column(
        modifier = Modifier
            .testTag("clipboard_item_${entry.id}")
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.keyCapTop.copy(alpha = 0.88f),
                        palette.keyCapBottom.copy(alpha = 0.82f)
                    )
                )
            )
            .border(
                width = if (entry.isPinned) 1.dp else 0.7.dp,
                color = cardBorder,
                shape = cardShape
            )
            .clickable(onClick = onPaste)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = entry.text,
            fontFamily = NotoSansBengaliFontFamily,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                lineHeight = 16.sp
            ),
            color = palette.textPrimary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.heightIn(min = 34.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .testTag("clipboard_paste_${entry.id}")
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.accent.copy(alpha = 0.16f))
                    .clickable(onClick = onPaste)
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Paste",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.accent
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .testTag("clipboard_pin_${entry.id}")
                        .semantics {
                            contentDescription = if (entry.isPinned) "Unpin clip" else "Pin clip"
                        }
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            if (entry.isPinned) palette.accent.copy(alpha = 0.20f)
                            else Color.Transparent
                        )
                        .clickable(onClick = onTogglePin),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = if (entry.isPinned) "Unpin" else "Pin",
                        tint = if (entry.isPinned) palette.accent else palette.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .testTag("clipboard_delete_${entry.id}")
                        .semantics { contentDescription = "Delete clip" }
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = LiquidRose.copy(alpha = 0.85f),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
