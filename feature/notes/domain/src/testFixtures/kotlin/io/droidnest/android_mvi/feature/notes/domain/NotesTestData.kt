package io.droidnest.android_mvi.feature.notes.domain

import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.domain.model.NoteId

fun aNote(
    id: Long = 1,
    title: String = "note $id",
    createdAtMillis: Long = 1_000L * id,
) = Note(id = NoteId(id), title = title, createdAtMillis = createdAtMillis)
