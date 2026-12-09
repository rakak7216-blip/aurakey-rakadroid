package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import com.example.data.repository.AuraSettings

enum class LiquidThemePreset(
    val id: String,
    val displayName: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color
) {
    ULTRA_AMOLED(
        id = "ultra_amoled",
        displayName = "Ultra AMOLED",
        swatchPrimary = Color(0xFF000000),
        swatchSecondary = Color(0xFF38BDF8)
    ),
    NORMAL_DARK(
        id = "normal_dark",
        displayName = "Normal Dark",
        swatchPrimary = Color(0xFF121316),
        swatchSecondary = Color(0xFF60A5FA)
    ),
    FROSTED_CRYSTAL(
        id = "frosted_crystal",
        displayName = "Frosted Crystal",
        swatchPrimary = Color(0xFFEAF2FF),
        swatchSecondary = Color(0xFF0A84FF)
    ),
    SUNSET_LIQUID(
        id = "sunset_liquid",
        displayName = "Sunset Liquid",
        swatchPrimary = Color(0xFF231326),
        swatchSecondary = Color(0xFFFB7185)
    ),
    MINT_GLASS(
        id = "mint_glass",
        displayName = "Mint Glass",
        swatchPrimary = Color(0xFF0C2022),
        swatchSecondary = Color(0xFF34D399)
    ),
    DYNAMIC_WALLPAPER(
        id = "dynamic_wallpaper",
        displayName = "Dynamic Tint",
        swatchPrimary = Color(0xFF3B82F6),
        swatchSecondary = Color(0xFFA855F7)
    );

    companion object {
        fun fromId(id: String): LiquidThemePreset =
            entries.find { it.id == id } ?: ULTRA_AMOLED
    }
}

data class AccentSwatch(
    val name: String,
    val hex: Long, // 0L = preset default
    val color: Color
)

val CuratedAccentSwatches = listOf(
    AccentSwatch("Auto", 0L, Color(0xFF94A3B8)),
    AccentSwatch("Ice Cyan", 0xFF38BDF8, Color(0xFF38BDF8)),
    AccentSwatch("iOS Blue", 0xFF0A84FF, Color(0xFF0A84FF)),
    AccentSwatch("Indigo", 0xFF6366F1, Color(0xFF6366F1)),
    AccentSwatch("Coral", 0xFFFB7185, Color(0xFFFB7185)),
    AccentSwatch("Mint", 0xFF34D399, Color(0xFF34D399)),
    AccentSwatch("Amber", 0xFFFBBF24, Color(0xFFFBBF24)),
    AccentSwatch("Orchid", 0xFFC084FC, Color(0xFFC084FC))
)

data class ResolvedLiquidPalette(
    val preset: LiquidThemePreset,
    val isLight: Boolean,
    val isAmoled: Boolean,
    val backdropTop: Color,
    val backdropBottom: Color,
    val keyCapTop: Color,
    val keyCapBottom: Color,
    val actionKeyTop: Color,
    val actionKeyBottom: Color,
    val keySpecularBorder: Color,
    val keySubtleBorder: Color,
    val keyShadow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val toolbarSurface: Color
)

@Composable
fun rememberResolvedLiquidPalette(settings: AuraSettings): ResolvedLiquidPalette {
    val preset = LiquidThemePreset.fromId(settings.themePresetId)
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    val dynamicScheme = if (
        preset == LiquidThemePreset.DYNAMIC_WALLPAPER &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        null
    }

    return remember(
        preset,
        settings.customAccentHex,
        settings.customKeyTintHex,
        settings.glassOpacity,
        settings.wallpaperPath,
        systemDark,
        dynamicScheme
    ) {
        val base = when (preset) {
            LiquidThemePreset.ULTRA_AMOLED -> ResolvedLiquidPalette(
                preset = preset,
                isLight = false,
                isAmoled = true,
                backdropTop = Color(0xFF000000),
                backdropBottom = Color(0xFF000000),
                keyCapTop = Color(0xFF08090D),
                keyCapBottom = Color(0xFF030406),
                actionKeyTop = Color(0xFF06070A),
                actionKeyBottom = Color(0xFF020203),
                keySpecularBorder = Color(0x5538BDF8),
                keySubtleBorder = Color(0x2838BDF8),
                keyShadow = Color(0x00000000),
                textPrimary = Color(0xFFF8FAFC),
                textSecondary = Color(0xFF94A3B8),
                accent = Color(0xFF38BDF8),
                accentSecondary = Color(0xFF818CF8),
                toolbarSurface = Color(0xFF07080B)
            )

            LiquidThemePreset.NORMAL_DARK -> ResolvedLiquidPalette(
                preset = preset,
                isLight = false,
                isAmoled = false,
                backdropTop = Color(0xFF121316),
                backdropBottom = Color(0xFF0D0E11),
                keyCapTop = Color(0xE0272A32),
                keyCapBottom = Color(0xDB1E2027),
                actionKeyTop = Color(0xD91A1C22),
                actionKeyBottom = Color(0xD414161B),
                keySpecularBorder = Color(0x3DFFFFFF),
                keySubtleBorder = Color(0x1EFFFFFF),
                keyShadow = Color(0x45000000),
                textPrimary = Color(0xFFF1F5F9),
                textSecondary = Color(0xFF9CA3AF),
                accent = Color(0xFF60A5FA),
                accentSecondary = Color(0xFF818CF8),
                toolbarSurface = Color(0xDE1B1D23)
            )

            LiquidThemePreset.FROSTED_CRYSTAL -> ResolvedLiquidPalette(
                preset = preset,
                isLight = true,
                isAmoled = false,
                backdropTop = Color(0xFFE7EEF8),
                backdropBottom = Color(0xFFD6E0EE),
                keyCapTop = Color(0xF2FFFFFF),
                keyCapBottom = Color(0xE6F2F6FC),
                actionKeyTop = Color(0xDBC9D5E6),
                actionKeyBottom = Color(0xD1BAC8DC),
                keySpecularBorder = Color(0xFFFFFFFF),
                keySubtleBorder = Color(0x300F172A),
                keyShadow = Color(0x200F172A),
                textPrimary = Color(0xFF0F172A),
                textSecondary = Color(0xFF475569),
                accent = Color(0xFF0A84FF),
                accentSecondary = Color(0xFF5E5CE6),
                toolbarSurface = Color(0xDCFFFFFF)
            )

            LiquidThemePreset.SUNSET_LIQUID -> ResolvedLiquidPalette(
                preset = preset,
                isLight = false,
                isAmoled = false,
                backdropTop = Color(0xFF231326),
                backdropBottom = Color(0xFF130B18),
                keyCapTop = Color(0xCC3B2240),
                keyCapBottom = Color(0xC22C1931),
                actionKeyTop = Color(0xCC2A1730),
                actionKeyBottom = Color(0xC21F1024),
                keySpecularBorder = Color(0x55FDA4AF),
                keySubtleBorder = Color(0x24FDE68A),
                keyShadow = Color(0x4809040C),
                textPrimary = Color(0xFFFFF1F2),
                textSecondary = Color(0xFFE2B4C6),
                accent = Color(0xFFFB7185),
                accentSecondary = Color(0xFFFBBF24),
                toolbarSurface = Color(0xCC321B36)
            )

            LiquidThemePreset.MINT_GLASS -> ResolvedLiquidPalette(
                preset = preset,
                isLight = false,
                isAmoled = false,
                backdropTop = Color(0xFF0C2022),
                backdropBottom = Color(0xFF071315),
                keyCapTop = Color(0xCC1B3B3E),
                keyCapBottom = Color(0xC2132D30),
                actionKeyTop = Color(0xCC122B2E),
                actionKeyBottom = Color(0xC20D2023),
                keySpecularBorder = Color(0x556EE7B7),
                keySubtleBorder = Color(0x22A7F3D0),
                keyShadow = Color(0x45020A0A),
                textPrimary = Color(0xFFECFDF5),
                textSecondary = Color(0xFF99D5C9),
                accent = Color(0xFF34D399),
                accentSecondary = Color(0xFF22D3EE),
                toolbarSurface = Color(0xCC153134)
            )

            LiquidThemePreset.DYNAMIC_WALLPAPER -> {
                if (dynamicScheme != null) {
                    val light = !systemDark
                    ResolvedLiquidPalette(
                        preset = preset,
                        isLight = light,
                        isAmoled = false,
                        backdropTop = dynamicScheme.surfaceContainerLow,
                        backdropBottom = dynamicScheme.surfaceContainerLowest,
                        keyCapTop = if (light) Color.White.copy(alpha = 0.92f) else dynamicScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                        keyCapBottom = if (light) dynamicScheme.surface.copy(alpha = 0.88f) else dynamicScheme.surfaceContainer.copy(alpha = 0.88f),
                        actionKeyTop = dynamicScheme.secondaryContainer.copy(alpha = 0.82f),
                        actionKeyBottom = dynamicScheme.secondaryContainer.copy(alpha = 0.72f),
                        keySpecularBorder = if (light) Color.White else dynamicScheme.primary.copy(alpha = 0.45f),
                        keySubtleBorder = dynamicScheme.outlineVariant.copy(alpha = 0.4f),
                        keyShadow = Color.Black.copy(alpha = if (light) 0.12f else 0.35f),
                        textPrimary = dynamicScheme.onSurface,
                        textSecondary = dynamicScheme.onSurfaceVariant,
                        accent = dynamicScheme.primary,
                        accentSecondary = dynamicScheme.tertiary,
                        toolbarSurface = dynamicScheme.surfaceContainerHighest.copy(alpha = 0.88f)
                    )
                } else {
                    ResolvedLiquidPalette(
                        preset = preset,
                        isLight = false,
                        isAmoled = false,
                        backdropTop = Color(0xFF121316),
                        backdropBottom = Color(0xFF0A0B0E),
                        keyCapTop = Color(0xCC26324B),
                        keyCapBottom = Color(0xC21D273B),
                        actionKeyTop = Color(0xCC192235),
                        actionKeyBottom = Color(0xC2131A29),
                        keySpecularBorder = Color(0x4D93C5FD),
                        keySubtleBorder = Color(0x22FFFFFF),
                        keyShadow = Color(0x40000000),
                        textPrimary = Color(0xFFF1F5F9),
                        textSecondary = Color(0xFF94A3B8),
                        accent = Color(0xFF60A5FA),
                        accentSecondary = Color(0xFFC084FC),
                        toolbarSurface = Color(0xCC1B253A)
                    )
                }
            }
        }

        val withAccent = if (settings.customAccentHex != 0L) {
            val customAccent = Color(settings.customAccentHex)
            base.copy(
                accent = customAccent,
                keySpecularBorder = if (base.isAmoled) customAccent.copy(alpha = 0.45f) else base.keySpecularBorder,
                keySubtleBorder = if (base.isAmoled) customAccent.copy(alpha = 0.22f) else base.keySubtleBorder
            )
        } else {
            base
        }

        val withTint = if (settings.customKeyTintHex != 0L) {
            val tint = Color(settings.customKeyTintHex)
            withAccent.copy(
                keyCapTop = lerp(withAccent.keyCapTop, tint.copy(alpha = withAccent.keyCapTop.alpha), 0.55f),
                keyCapBottom = lerp(withAccent.keyCapBottom, tint.copy(alpha = withAccent.keyCapBottom.alpha), 0.65f),
                actionKeyTop = lerp(withAccent.actionKeyTop, tint.copy(alpha = withAccent.actionKeyTop.alpha), 0.45f),
                actionKeyBottom = lerp(withAccent.actionKeyBottom, tint.copy(alpha = withAccent.actionKeyBottom.alpha), 0.50f)
            )
        } else {
            withAccent
        }

        val hasWallpaper = settings.wallpaperPath.isNotBlank()
        val keyAlphaFactor = if (hasWallpaper) {
            settings.glassOpacity.coerceIn(0.16f, 0.94f)
        } else {
            (0.42f + settings.glassOpacity * 0.58f).coerceIn(0.35f, 1.0f)
        }

        withTint.copy(
            keyCapTop = withTint.keyCapTop.copy(alpha = (withTint.keyCapTop.alpha * keyAlphaFactor).coerceIn(0.14f, 0.98f)),
            keyCapBottom = withTint.keyCapBottom.copy(alpha = (withTint.keyCapBottom.alpha * keyAlphaFactor).coerceIn(0.12f, 0.96f)),
            actionKeyTop = withTint.actionKeyTop.copy(alpha = (withTint.actionKeyTop.alpha * keyAlphaFactor).coerceIn(0.14f, 0.96f)),
            actionKeyBottom = withTint.actionKeyBottom.copy(alpha = (withTint.actionKeyBottom.alpha * keyAlphaFactor).coerceIn(0.12f, 0.94f)),
            toolbarSurface = withTint.toolbarSurface.copy(alpha = (withTint.toolbarSurface.alpha * keyAlphaFactor.coerceAtLeast(0.55f)).coerceIn(0.35f, 0.95f))
        )
    }
}
