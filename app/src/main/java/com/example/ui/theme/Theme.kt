package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val AuraDarkColorScheme = darkColorScheme(
    primary = LiquidCyan,
    onPrimary = ObsidianNight,
    primaryContainer = ObsidianElevated,
    onPrimaryContainer = LiquidCyanGlow,
    secondary = LiquidIndigo,
    onSecondary = TextPrimaryDark,
    secondaryContainer = KeycapDark,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = LiquidViolet,
    onTertiary = TextPrimaryDark,
    background = ObsidianNight,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = KeycapBorderSubtle,
    error = LiquidRose
)

private val AuraLightColorScheme = lightColorScheme(
    primary = DeepCyan,
    onPrimary = MistSurface,
    primaryContainer = MistSurfaceVariant,
    onPrimaryContainer = DeepCyan,
    secondary = DeepIndigo,
    onSecondary = MistSurface,
    background = MistBackground,
    onBackground = TextPrimaryLight,
    surface = MistSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = MistSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    error = LiquidRose
)

@Composable
fun AuraKeyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> AuraDarkColorScheme
        else -> AuraLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
