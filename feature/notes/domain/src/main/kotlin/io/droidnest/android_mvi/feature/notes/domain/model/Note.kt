package io.droidnest.android_mvi.feature.notes.domain.model

data class Note(
    val id: NoteId,
    val title: String,
    val createdAtMillis: Long,
)
