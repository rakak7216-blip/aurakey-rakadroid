package com.example.ime.ui

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Interactive HSV Hue Spectrum + Saturation/Value picker for real-time customization
 * of keyboard key tint and glow accent colors.
 */
@Composable
fun HsvColorWheelPicker(
    initialColorHex: Long,
    textColor: Color,
    onColorSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialHsv = remember(initialColorHex) {
        val hsv = FloatArray(3)
        if (initialColorHex != 0L) {
            AndroidColor.colorToHSV(Color(initialColorHex).toArgb(), hsv)
        } else {
            hsv[0] = 198f
            hsv[1] = 0.80f
            hsv[2] = 0.96f
        }
        hsv
    }

    var hue by remember(initialColorHex) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialColorHex) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialColorHex) { mutableFloatStateOf(initialHsv[2]) }

    fun emitColor(h: Float, s: Float, v: Float) {
        val argb = AndroidColor.HSVToColor(floatArrayOf(h, s, v))
        val unsignedHex = argb.toLong() and 0xFFFFFFFFL
        onColorSelected(unsignedHex)
    }

    val hueSpectrum = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000)
        )
    }

    val previewColor = remember(hue, saturation, value) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value)))
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(previewColor)
                    .border(1.2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
            )

            // Interactive Hue Spectrum Strip
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.8.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            hue = ((down.position.x / w).coerceIn(0f, 1f)) * 360f
                            emitColor(hue, saturation, value)

                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null || !change.pressed) break
                                hue = ((change.position.x / w).coerceIn(0f, 1f)) * 360f
                                emitColor(hue, saturation, value)
                            }
                        }
                    }
            ) {
                drawRect(brush = Brush.horizontalGradient(hueSpectrum))
                val thumbX = (hue / 360f).coerceIn(0f, 1f) * size.width
                drawCircle(
                    color = Color.White,
                    radius = size.height * 0.42f,
                    center = Offset(thumbX, size.height / 2f),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Saturation ${(saturation * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = textColor
                )
                Slider(
                    value = saturation,
                    onValueChange = {
                        saturation = it
                        emitColor(hue, saturation, value)
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = previewColor,
                        activeTrackColor = previewColor
                    ),
                    modifier = Modifier.height(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Brightness ${(value * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = textColor
                )
                Slider(
                    value = value,
                    onValueChange = {
                        value = it
                        emitColor(hue, saturation, value)
                    },
                    valueRange = 0.08f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = previewColor,
                        activeTrackColor = previewColor
                    ),
                    modifier = Modifier.height(24.dp)
                )
            }
        }
    }
}
