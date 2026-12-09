package com.example.ime.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ResolvedLiquidPalette

/**
 * Custom internal IME text input field that routes focus and keystrokes directly
 * to an in-IME state buffer WITHOUT invoking Android's TextInputService / BasicTextField.
 * This completely prevents a duplicate/stacked system keyboard window from opening
 * on top of the active IME.
 */
@Composable
fun InternalImeInputField(
    value: String,
    placeholder: String,
    isFocused: Boolean,
    isSecret: Boolean,
    palette: ResolvedLiquidPalette,
    testTag: String,
    onFocusRequest: () -> Unit,
    onDoneClick: () -> Unit,
    onPasteClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var revealSecret by remember { mutableStateOf(!isSecret) }
    val scrollState = rememberScrollState()

    LaunchedEffect(value) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val cursorAlpha by rememberInfiniteTransition(label = "internal_cursor").animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor_blink"
    )

    val displayedText = remember(value, isSecret, revealSecret) {
        if (isSecret && !revealSecret && value.isNotEmpty()) {
            val visiblePrefix = value.take(6)
            val maskedCount = (value.length - visiblePrefix.length).coerceAtLeast(0)
            visiblePrefix + "•".repeat(maskedCount)
        } else {
            value
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.keyCapBottom.copy(alpha = 0.85f))
            .border(
                width = if (isFocused) 1.3.dp else 0.75.dp,
                color = if (isFocused) palette.accent else palette.keySubtleBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .testTag(testTag)
            .clickable(onClick = onFocusRequest)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (displayedText.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = palette.textSecondary.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = displayedText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = palette.textPrimary,
                    maxLines = 1
                )
            }

            if (isFocused) {
                Spacer(modifier = Modifier.width(1.5.dp))
                Box(
                    modifier = Modifier
                        .width(1.8.dp)
                        .height(16.dp)
                        .alpha(cursorAlpha)
                        .background(palette.accent)
                )
            }
        }

        if (isSecret) {
            Icon(
                imageVector = if (revealSecret) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = "Toggle visibility",
                tint = palette.textSecondary,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { revealSecret = !revealSecret }
            )
        }

        Icon(
            imageVector = Icons.Rounded.ContentPaste,
            contentDescription = "Paste from clipboard",
            tint = palette.accent,
            modifier = Modifier
                .size(18.dp)
                .clickable(onClick = onPasteClick)
        )

        if (value.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear text",
                tint = palette.textSecondary,
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onClearClick)
            )
        }

        if (isFocused) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.accent.copy(alpha = 0.20f))
                    .clickable(onClick = onDoneClick)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Done editing",
                    tint = palette.accent,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}
