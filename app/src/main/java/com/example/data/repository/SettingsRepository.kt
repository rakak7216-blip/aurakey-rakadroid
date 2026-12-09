package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.LiquidThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.auraSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aurakey_settings"
)

val DEFAULT_ENABLED_LANGUAGES = setOf("en_qwerty", "bn_phonetic", "bn_provat")

data class AuraSettings(
    val geminiApiKey: String = "",
    val activeLanguageId: String = "en_qwerty",
    val enabledLanguageIds: Set<String> = DEFAULT_ENABLED_LANGUAGES,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.85f,
    val hapticEnabled: Boolean = true,
    val hapticStrength: Float = 0.8f,
    val themePresetId: String = LiquidThemePreset.ULTRA_AMOLED.id,
    val customAccentHex: Long = 0L,
    val customKeyTintHex: Long = 0L,
    val glassOpacity: Float = 0.78f,
    val keyHeightDp: Float = 48f,
    val keyGapDp: Float = 5f,
    val keyCornerRadiusDp: Float = 11f,
    val agslShaderEnabled: Boolean = true,
    val showEmojiButton: Boolean = true,
    val wallpaperPath: String = "",
    val wallpaperOpacity: Float = 1.0f,
    val wallpaperBlurDp: Float = 6f,
    val wallpaperDimAlpha: Float = 0.40f
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val ACTIVE_LANGUAGE_ID = stringPreferencesKey("active_language_id")
        val ENABLED_LANGUAGE_IDS = stringSetPreferencesKey("enabled_language_ids")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val HAPTIC_STRENGTH = floatPreferencesKey("haptic_strength")
        val THEME_PRESET_ID = stringPreferencesKey("theme_preset_id")
        val CUSTOM_ACCENT_HEX = longPreferencesKey("custom_accent_hex")
        val CUSTOM_KEY_TINT_HEX = longPreferencesKey("custom_key_tint_hex")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val KEY_HEIGHT_DP = floatPreferencesKey("key_height_dp")
        val KEY_GAP_DP = floatPreferencesKey("key_gap_dp")
        val KEY_CORNER_RADIUS_DP = floatPreferencesKey("key_corner_radius_dp")
        val AGSL_SHADER_ENABLED = booleanPreferencesKey("agsl_shader_enabled")
        val SHOW_EMOJI_BUTTON = booleanPreferencesKey("show_emoji_button")
        val WALLPAPER_PATH = stringPreferencesKey("wallpaper_path")
        val WALLPAPER_OPACITY = floatPreferencesKey("wallpaper_opacity")
        val WALLPAPER_BLUR_DP = floatPreferencesKey("wallpaper_blur_dp")
        val WALLPAPER_DIM_ALPHA = floatPreferencesKey("wallpaper_dim_alpha")
    }

    val settingsFlow: Flow<AuraSettings> = context.auraSettingsDataStore.data.map { prefs ->
        val enabled = prefs[Keys.ENABLED_LANGUAGE_IDS]
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_ENABLED_LANGUAGES
        val activeLang = prefs[Keys.ACTIVE_LANGUAGE_ID] ?: "en_qwerty"
        val resolvedActive = if (activeLang in enabled) activeLang else enabled.first()

        AuraSettings(
            geminiApiKey = prefs[Keys.GEMINI_API_KEY].orEmpty(),
            activeLanguageId = resolvedActive,
            enabledLanguageIds = enabled,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.85f,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            hapticStrength = prefs[Keys.HAPTIC_STRENGTH] ?: 0.8f,
            themePresetId = prefs[Keys.THEME_PRESET_ID] ?: LiquidThemePreset.ULTRA_AMOLED.id,
            customAccentHex = prefs[Keys.CUSTOM_ACCENT_HEX] ?: 0L,
            customKeyTintHex = prefs[Keys.CUSTOM_KEY_TINT_HEX] ?: 0L,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.78f,
            keyHeightDp = prefs[Keys.KEY_HEIGHT_DP] ?: 48f,
            keyGapDp = prefs[Keys.KEY_GAP_DP] ?: 5f,
            keyCornerRadiusDp = prefs[Keys.KEY_CORNER_RADIUS_DP] ?: 11f,
            agslShaderEnabled = prefs[Keys.AGSL_SHADER_ENABLED] ?: true,
            showEmojiButton = prefs[Keys.SHOW_EMOJI_BUTTON] ?: true,
            wallpaperPath = prefs[Keys.WALLPAPER_PATH].orEmpty(),
            wallpaperOpacity = prefs[Keys.WALLPAPER_OPACITY] ?: 1.0f,
            wallpaperBlurDp = prefs[Keys.WALLPAPER_BLUR_DP] ?: 6f,
            wallpaperDimAlpha = prefs[Keys.WALLPAPER_DIM_ALPHA] ?: 0.40f
        )
    }

    suspend fun setGeminiApiKey(apiKey: String) {
        context.auraSettingsDataStore.edit { it[Keys.GEMINI_API_KEY] = apiKey.trim() }
    }

    suspend fun setActiveLanguageId(languageId: String) {
        context.auraSettingsDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGE_IDS] ?: DEFAULT_ENABLED_LANGUAGES
            if (languageId !in current) {
                prefs[Keys.ENABLED_LANGUAGE_IDS] = current + languageId
            }
            prefs[Keys.ACTIVE_LANGUAGE_ID] = languageId
        }
    }

    suspend fun toggleLanguageEnabled(languageId: String, enabled: Boolean) {
        context.auraSettingsDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGE_IDS]?.toMutableSet()
                ?: DEFAULT_ENABLED_LANGUAGES.toMutableSet()
            if (enabled) {
                current.add(languageId)
            } else if (current.size > 1) {
                current.remove(languageId)
                if (prefs[Keys.ACTIVE_LANGUAGE_ID] == languageId) {
                    prefs[Keys.ACTIVE_LANGUAGE_ID] = current.first()
                }
            }
            prefs[Keys.ENABLED_LANGUAGE_IDS] = current
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.auraSettingsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.auraSettingsDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.auraSettingsDataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
    }

    suspend fun setHapticStrength(strength: Float) {
        context.auraSettingsDataStore.edit { it[Keys.HAPTIC_STRENGTH] = strength.coerceIn(0.1f, 1f) }
    }

    suspend fun setThemePresetId(presetId: String) {
        context.auraSettingsDataStore.edit { it[Keys.THEME_PRESET_ID] = presetId }
    }

    suspend fun setCustomAccentHex(accentHex: Long) {
        context.auraSettingsDataStore.edit { it[Keys.CUSTOM_ACCENT_HEX] = accentHex }
    }

    suspend fun setCustomKeyTintHex(tintHex: Long) {
        context.auraSettingsDataStore.edit { it[Keys.CUSTOM_KEY_TINT_HEX] = tintHex }
    }

    suspend fun setGlassOpacity(opacity: Float) {
        context.auraSettingsDataStore.edit { it[Keys.GLASS_OPACITY] = opacity.coerceIn(0.15f, 0.96f) }
    }

    suspend fun setKeyHeightDp(heightDp: Float) {
        context.auraSettingsDataStore.edit { it[Keys.KEY_HEIGHT_DP] = heightDp.coerceIn(40f, 60f) }
    }

    suspend fun setKeyGapDp(gapDp: Float) {
        context.auraSettingsDataStore.edit { it[Keys.KEY_GAP_DP] = gapDp.coerceIn(2f, 10f) }
    }

    suspend fun setKeyCornerRadiusDp(radiusDp: Float) {
        context.auraSettingsDataStore.edit { it[Keys.KEY_CORNER_RADIUS_DP] = radiusDp.coerceIn(4f, 20f) }
    }

    suspend fun setAgslShaderEnabled(enabled: Boolean) {
        context.auraSettingsDataStore.edit { it[Keys.AGSL_SHADER_ENABLED] = enabled }
    }

    suspend fun setShowEmojiButton(show: Boolean) {
        context.auraSettingsDataStore.edit { it[Keys.SHOW_EMOJI_BUTTON] = show }
    }

    suspend fun setWallpaperPath(path: String) {
        context.auraSettingsDataStore.edit { it[Keys.WALLPAPER_PATH] = path }
    }

    suspend fun setWallpaperOpacity(opacity: Float) {
        context.auraSettingsDataStore.edit { it[Keys.WALLPAPER_OPACITY] = opacity.coerceIn(0f, 1f) }
    }

    suspend fun setWallpaperBlurDp(blurDp: Float) {
        context.auraSettingsDataStore.edit { it[Keys.WALLPAPER_BLUR_DP] = blurDp.coerceIn(0f, 25f) }
    }

    suspend fun setWallpaperDimAlpha(dimAlpha: Float) {
        context.auraSettingsDataStore.edit { it[Keys.WALLPAPER_DIM_ALPHA] = dimAlpha.coerceIn(0f, 0.90f) }
    }
}
