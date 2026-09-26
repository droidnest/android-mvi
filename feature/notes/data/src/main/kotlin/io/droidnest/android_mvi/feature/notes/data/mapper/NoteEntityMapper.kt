package io.droidnest.android_mvi.feature.notes.data.mapper

import io.droidnest.android_mvi.feature.notes.data.local.entity.NoteEntity
import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId

fun NoteEntity.toDomain(): Note = Note(
    id = NoteId(id),
    title = title,
    createdAtMillis = createdAtMillis,
)
