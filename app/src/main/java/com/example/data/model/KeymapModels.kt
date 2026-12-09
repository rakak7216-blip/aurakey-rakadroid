package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class KeyType {
    CHAR,
    SHIFT,
    BACKSPACE,
    MODE,
    GLOBE,
    SPACE,
    ENTER,
    PUNCTUATION
}

@Serializable
data class KeySpec(
    val code: String,
    val label: String,
    val secondaryLabel: String? = null,
    val type: KeyType = KeyType.CHAR,
    val weight: Float = 1.0f,
    val longPress: List<String> = emptyList()
)

@Serializable
data class KeyRowSchema(
    val keys: List<KeySpec>
)

@Serializable
data class KeyboardLanguageLayout(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val localeTag: String,
    val isRtl: Boolean = false,
    val isPhonetic: Boolean = false,
    val nativeName: String = "",
    val layers: Map<String, List<KeyRowSchema>>
)

enum class KeyboardLayer(val key: String) {
    DEFAULT("default"),
    SHIFT("shift"),
    SYMBOLS("symbols"),
    SYMBOLS_EXT("symbols_ext")
}

enum class ShiftState {
    OFF,
    ONCE,
    CAPS_LOCK
}
