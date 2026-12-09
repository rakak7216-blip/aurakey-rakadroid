package com.example.ime.ui

import android.graphics.RuntimeShader
import android.os.Build
import android.os.SystemClock
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import com.example.ime.TouchRippleState
import com.example.ui.theme.ResolvedLiquidPalette
import kotlinx.coroutines.delay

private const val IOS_LIQUID_GLASS_AGSL = """
    uniform float2 uResolution;
    uniform float2 uTouch;
    uniform float uRippleProgress;
    uniform float uTime;
    uniform float uOpacity;
    uniform float3 uTopColor;
    uniform float3 uBottomColor;
    uniform float3 uAccentColor;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(uResolution, float2(1.0));

        // Soft vertical translucent glass base with gentle caustic shimmer
        float wave = 0.04 * sin(uv.x * 4.5 + uTime * 0.6) * cos(uv.y * 3.5 - uTime * 0.45);
        half3 baseCol = mix(half3(uTopColor), half3(uBottomColor), half(clamp(uv.y + wave, 0.0, 1.0)));

        // Subtle iridescent ambient sheen
        float sheen = 0.5 + 0.5 * sin((uv.x + uv.y) * 3.14 + uTime * 0.35);
        baseCol = mix(baseCol, half3(uAccentColor), half(sheen * 0.055));

        // Interactive liquid-glass touch ripple
        if (uRippleProgress > 0.0 && uRippleProgress < 1.0) {
            float dist = distance(fragCoord, uTouch);
            float maxRadius = max(uResolution.x, uResolution.y) * 0.38;
            float ringRadius = uRippleProgress * maxRadius;
            float ring = exp(-abs(dist - ringRadius) * 0.042) * (1.0 - uRippleProgress);
            float glow = exp(-dist * 0.015) * (1.0 - uRippleProgress) * 0.65;
            baseCol += half3(uAccentColor) * half(ring * 0.38 + glow * 0.24);
        }

        // Crisp iOS-style top specular rim
        float rim = exp(-fragCoord.y * 0.32) * 0.22;
        baseCol += half3(1.0, 1.0, 1.0) * half(rim);

        return half4(baseCol, half(uOpacity));
    }
"""

/**
 * Applies a soft iOS-inspired translucent Liquid Glass backdrop driven by the live
 * ResolvedLiquidPalette. Uses AGSL RuntimeShader on Android 13+ and a smooth
 * multi-stop Compose gradient + radial glow fallback on older Android versions.
 */
fun Modifier.liquidGlassBackdrop(
    palette: ResolvedLiquidPalette,
    touchRipple: TouchRippleState,
    glassOpacity: Float,
    agslEnabled: Boolean
): Modifier = composed {
    val rippleAnim = remember { Animatable(1f) }

    LaunchedEffect(touchRipple.triggerTimeMs) {
        if (touchRipple.triggerTimeMs > 0L) {
            rippleAnim.snapTo(0f)
            rippleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = LinearEasing)
            )
        }
    }

    var shaderTime by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(agslEnabled) {
        if (agslEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val start = SystemClock.uptimeMillis()
            while (true) {
                shaderTime = ((SystemClock.uptimeMillis() - start) % 60_000L) / 1000f
                delay(32L)
            }
        }
    }

    if (agslEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        agslBackdropModifier(
            palette = palette,
            touchRipple = touchRipple,
            rippleProgress = rippleAnim.value,
            shaderTime = shaderTime,
            glassOpacity = glassOpacity
        )
    } else {
        fallbackBackdropModifier(
            palette = palette,
            touchRipple = touchRipple,
            rippleProgress = rippleAnim.value,
            glassOpacity = glassOpacity
        )
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun Modifier.agslBackdropModifier(
    palette: ResolvedLiquidPalette,
    touchRipple: TouchRippleState,
    rippleProgress: Float,
    shaderTime: Float,
    glassOpacity: Float
): Modifier {
    val shader = remember { RuntimeShader(IOS_LIQUID_GLASS_AGSL) }
    val shaderBrush = remember(shader) { ShaderBrush(shader) }

    return this.drawBehind {
        shader.setFloatUniform("uResolution", size.width, size.height)
        shader.setFloatUniform("uTouch", touchRipple.x, touchRipple.y)
        shader.setFloatUniform("uRippleProgress", rippleProgress)
        shader.setFloatUniform("uTime", shaderTime)
        shader.setFloatUniform("uOpacity", glassOpacity.coerceIn(0.05f, 0.98f))
        shader.setFloatUniform(
            "uTopColor",
            palette.backdropTop.red,
            palette.backdropTop.green,
            palette.backdropTop.blue
        )
        shader.setFloatUniform(
            "uBottomColor",
            palette.backdropBottom.red,
            palette.backdropBottom.green,
            palette.backdropBottom.blue
        )
        shader.setFloatUniform(
            "uAccentColor",
            palette.accent.red,
            palette.accent.green,
            palette.accent.blue
        )
        drawRect(brush = shaderBrush)
    }
}

private fun Modifier.fallbackBackdropModifier(
    palette: ResolvedLiquidPalette,
    touchRipple: TouchRippleState,
    rippleProgress: Float,
    glassOpacity: Float
): Modifier = this.drawBehind {
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.backdropTop.copy(alpha = glassOpacity),
                palette.backdropBottom.copy(alpha = (glassOpacity + 0.06f).coerceAtMost(0.98f))
            )
        )
    )

    // Subtle top specular highlight
    drawLine(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                palette.keySpecularBorder.copy(alpha = 0.7f),
                palette.accent.copy(alpha = 0.35f),
                palette.keySpecularBorder.copy(alpha = 0.7f),
                Color.Transparent
            )
        ),
        start = Offset(0f, 1f),
        end = Offset(size.width, 1f),
        strokeWidth = 2f
    )

    if (rippleProgress < 1f && touchRipple.triggerTimeMs > 0L) {
        val maxRadius = maxOf(size.width, size.height) * 0.38f
        val radius = (rippleProgress * maxRadius).coerceAtLeast(16f)
        val alpha = (1f - rippleProgress) * 0.25f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accent.copy(alpha = alpha),
                    palette.accentSecondary.copy(alpha = alpha * 0.4f),
                    Color.Transparent
                ),
                center = Offset(touchRipple.x, touchRipple.y),
                radius = radius
            ),
            radius = radius,
            center = Offset(touchRipple.x, touchRipple.y)
        )
    }
}
