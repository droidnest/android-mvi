package io.droidnest.android_mvi.feature.notes.presentation.mapper

import io.droidnest.android_mvi.core.presentation.format.DateTimeTextFormatter
import io.droidnest.android_mvi.feature.notes.domain.model.Note
import io.droidnest.android_mvi.feature.notes.presentation.model.NoteUiModel

fun Note.toUiModel(dateTimeTextFormatter: DateTimeTextFormatter): NoteUiModel = NoteUiModel(
    id = id.value,
    title = title,
    createdAt = dateTimeTextFormatter.format(createdAtMillis),
)
