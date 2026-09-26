package io.droidnest.android_mvi.feature.notes.data

import io.droidnest.android_mvi.feature.notes.data.local.entity.NoteEntity

fun aNoteEntity(
    id: Long = 1,
    title: String = "note $id",
    createdAtMillis: Long = 1_000L * id,
) = NoteEntity(id = id, title = title, createdAtMillis = createdAtMillis)
