package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ClipboardEntry(
    val id: String,
    val text: String,
    val timestampMs: Long,
    val isPinned: Boolean = false
)
