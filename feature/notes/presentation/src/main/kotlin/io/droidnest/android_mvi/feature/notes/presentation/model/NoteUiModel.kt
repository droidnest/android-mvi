package io.droidnest.android_mvi.feature.notes.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class NoteUiModel(
    val id: Long,
    val title: String,
    val createdAt: String,
)
